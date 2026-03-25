package com.paws.api.service;

import com.paws.api.dto.AvailabilitySlot;
import com.paws.api.dto.TimeWindow;
import com.paws.api.model.Groomer;
import com.paws.api.model.GroomingAppointment;
import com.paws.api.repo.GroomerRepository;
import com.paws.api.repo.GroomingAppointmentRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;


/**
 * Minimal, boot-safe implementation of AvailabilityService.
 * - Annotated with @Service so Spring creates a bean.
 * - Lives under com.paws.api.*, so it’s picked up by @SpringBootApplication in PawsApplication.
 * - Injects repos (even if not yet used) so wiring is valid with your domain.
 * - Returns a non-null list, preventing NPEs in controllers that map to start times.
 *
 * You can replace the TODO with your actual scheduling logic later.
 */

@Service
@Profile({"dev","default","postgres","prod"}) // optional; include "dev" since you're running dev
public class AvailabilityServiceImpl implements AvailabilityService {

    private final GroomerRepository groomerRepo;
    private final GroomingAppointmentRepository appointmentRepo;

    public AvailabilityServiceImpl(GroomerRepository groomerRepo,
                                   GroomingAppointmentRepository appointmentRepo) {
        this.groomerRepo = groomerRepo;
        this.appointmentRepo = appointmentRepo;
    }

    @Override
    public List<AvailabilitySlot> findAvailability(
            UUID groomerId,
            LocalDate date,
            int slotMinutes,
            LocalTime dayStart,
            LocalTime dayEnd,
            ZoneId zoneId,
            int cleanupFullGroomMinutes,
            List<TimeWindow> blackoutTimes,
            LocalTime earliestStart
    ) {
        // ---- basic validation ------------------------------------------------

        if (groomerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "groomerId is required");
        }
        if (date == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "date is required");
        }
        if (slotMinutes <= 0 || slotMinutes > 480) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "slotMinutes must be between 1 and 480");
        }
        if (dayStart == null) dayStart = LocalTime.of(8, 0);
        if (dayEnd == null) dayEnd = LocalTime.of(17, 0);
        if (zoneId == null) zoneId = ZoneId.of("America/New_York");
        if (!dayEnd.isAfter(dayStart)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Invalid working hours window");
        }

        // ---- 👇 THIS IS THE PART YOU ASKED FOR (groomer lookup) -------------
        Groomer groomer = groomerRepo.findById(groomerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Groomer not found"));

        // Respect groomer settings when present; otherwise keep provided defaults
        int startHour     = Optional.ofNullable(groomer.getWorkStartHour()).orElse(dayStart.getHour());
        int endHour       = Optional.ofNullable(groomer.getWorkEndHour()).orElse(dayEnd.getHour());
        int breakMin      = Optional.ofNullable(groomer.getBreakBetweenMin()).orElse(0);
        int maxConcurrent = Optional.ofNullable(groomer.getMaxConcurrent()).orElse(1);

        OffsetDateTime windowStart = date.atTime(startHour, 0).atZone(zoneId).toOffsetDateTime();
        OffsetDateTime windowEnd   = date.atTime(endHour,   0).atZone(zoneId).toOffsetDateTime();

        if (earliestStart != null) {
            OffsetDateTime es = date.atTime(earliestStart).atZone(zoneId).toOffsetDateTime();
            if (es.isAfter(windowStart)) windowStart = es;
        }
        if (!windowEnd.isAfter(windowStart)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Working window collapsed");
        }

        // ---- load existing appts around the window (with break buffer) -------
        List<GroomingAppointment> appts =
                appointmentRepo.findByGroomerIdAndScheduledAtBetweenOrderByScheduledAtAsc(
                        groomerId,
                        windowStart.minusMinutes(breakMin),
                        windowEnd.plusMinutes(breakMin)
                );


        // ---- collect blackout intervals -------------------------------------
        List<Interval> blocked = new ArrayList<>();

        // Appointments (add break buffers on both ends)
        for (GroomingAppointment a : appts) {
            OffsetDateTime aStart = a.getScheduledAt().minusMinutes(breakMin);
            int base = Optional.ofNullable(a.getDesiredMinutes()).orElse(0);
            // If you want extra cleanup for certain services, add here:
            int cleanup = Optional.ofNullable(cleanupFullGroomMinutes).orElse(0);
            OffsetDateTime aEnd = a.getScheduledAt().plusMinutes(base + breakMin + cleanup);

            // clip to window and add
            if (aEnd.isAfter(windowStart) && aStart.isBefore(windowEnd)) {
                blocked.add(new Interval(max(aStart, windowStart), min(aEnd, windowEnd)));
            }
        }

// Custom blackout times (TimeWindow holds LocalTime start/end)
        if (blackoutTimes != null) {
            for (TimeWindow tw : blackoutTimes) {
                if (tw == null || tw.getStart() == null || tw.getEnd() == null) continue;

                LocalTime sTime = tw.getStart();
                LocalTime eTime = tw.getEnd();

                // Map the local times onto the selected date in the business zone
                OffsetDateTime s = date.atTime(sTime).atZone(zoneId).toOffsetDateTime();
                OffsetDateTime e = date.atTime(eTime).atZone(zoneId).toOffsetDateTime();

                // Handle overnight windows, e.g. 22:00 → 02:00
                if (!e.isAfter(s)) {
                    e = e.plusDays(1);
                }

                // Clip to the working window and add to blocked intervals
                if (e.isAfter(windowStart) && s.isBefore(windowEnd)) {
                    blocked.add(new Interval(
                            max(s, windowStart),
                            min(e, windowEnd)
                    ));
                }
            }
        }



        // ---- merge overlaps so we can skip fast ------------------------------
        List<Interval> merged = merge(blocked);

        // ---- generate candidate slots ----------------------------------------
        Duration step = Duration.ofMinutes(slotMinutes);
        List<AvailabilitySlot> out = new ArrayList<>();
        for (OffsetDateTime t = windowStart; !t.plus(step).isAfter(windowEnd); t = t.plus(step)) {
            OffsetDateTime tEnd = t.plus(step);

            // skip quick if inside any merged blocked interval
            if (intersectsAny(t, tEnd, merged)) continue;

            // enforce concurrency: count raw appt overlaps (without buffers)
            int overlaps = 0;
            for (GroomingAppointment a : appts) {
                OffsetDateTime s = a.getScheduledAt();
                OffsetDateTime e = s.plusMinutes(Optional.ofNullable(a.getDesiredMinutes()).orElse(0));
                if (intersects(t, tEnd, s, e)) {
                    overlaps++;
                    if (overlaps >= maxConcurrent) break;
                }
            }
            if (overlaps < maxConcurrent) {
                out.add(new AvailabilitySlot(t, tEnd));
            }
        }

        // (optional) de-dup / sort
        return out;
    }

    // -------------------------------------------------------------------------
    // helpers
    private static class Interval {
        OffsetDateTime s, e;
        Interval(OffsetDateTime s, OffsetDateTime e) { this.s = s; this.e = e; }
    }

    private static boolean intersectsAny(OffsetDateTime s, OffsetDateTime e, List<Interval> intervals) {
        for (Interval iv : intervals) {
            if (intersects(s, e, iv.s, iv.e)) return true;
        }
        return false;
    }

    private static boolean intersects(OffsetDateTime aS, OffsetDateTime aE,
                                      OffsetDateTime bS, OffsetDateTime bE) {
        // [aS, aE) ∩ [bS, bE) ≠ ∅
        return !aE.isBefore(bS) && !aS.isAfter(bE);
    }

    private static OffsetDateTime max(OffsetDateTime a, OffsetDateTime b) {
        return a.isAfter(b) ? a : b;
    }

    private static OffsetDateTime min(OffsetDateTime a, OffsetDateTime b) {
        return a.isBefore(b) ? a : b;
    }

    private static List<Interval> merge(List<Interval> src) {
        if (src.isEmpty()) return List.of();
        List<Interval> list = new ArrayList<>(src);
        list.sort(Comparator.comparing(iv -> iv.s));
        List<Interval> out = new ArrayList<>();
        for (Interval iv : list) {
            if (out.isEmpty() || iv.s.isAfter(out.get(out.size() - 1).e)) {
                out.add(new Interval(iv.s, iv.e));
            } else {
                Interval last = out.get(out.size() - 1);
                if (iv.e.isAfter(last.e)) last.e = iv.e;
            }
        }
        return out;
    }
 }
