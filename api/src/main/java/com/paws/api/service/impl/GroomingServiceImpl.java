package com.paws.api.service.impl;

import com.paws.api.dto.CreateAppointmentRequest;
import com.paws.api.model.GroomingAppointment;
import com.paws.api.model.enums.AppointmentStatus;
import com.paws.api.repo.*;
import com.paws.api.service.GroomingService;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.paws.api.dto.AvailabilitySlot;
import java.time.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.List;
import com.paws.api.repo.CustomerRepository;
import com.paws.api.repo.PetRepository;
import com.paws.api.repo.GroomingAppointmentRepository;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@Transactional
public class GroomingServiceImpl implements GroomingService {

    private final GroomingAppointmentRepository appointmentRepo;
    private final CustomerRepository            customerRepo;
    private final PetRepository                 petRepo;

    public GroomingServiceImpl(GroomingAppointmentRepository appointmentRepo,
                               CustomerRepository customerRepo,
                               PetRepository petRepo) {
        this.appointmentRepo = appointmentRepo;
        this.customerRepo    = customerRepo;
        this.petRepo         = petRepo;
    }

    /* -------------------- helpers -------------------- */

    private static OffsetDateTime endOf(OffsetDateTime start, Integer minutes) {
        int m = (minutes != null && minutes > 0) ? minutes : 60;
        return start.plusMinutes(m);
    }
    private static OffsetDateTime clamp(OffsetDateTime t, OffsetDateTime min, OffsetDateTime max) {
        if (t.isBefore(min)) return min;
        if (t.isAfter(max)) return max;
        return t;
    }

    private static java.util.List<AvailabilitySlot> splitIntoSlots(
            OffsetDateTime start, OffsetDateTime end, int slotMinutes
    ) {
        java.util.List<AvailabilitySlot> out = new ArrayList<>();
        OffsetDateTime cur = start;
        while (cur.isBefore(end)) {
            OffsetDateTime next = cur.plusMinutes(slotMinutes);
            if (next.isAfter(end)) break; // only full slots
            out.add(new AvailabilitySlot(cur, next));
            cur = next;
        }
        return out;
    }
    @Override
    @Transactional(readOnly = true)
    public java.util.List<AvailabilitySlot> findAvailability(
            java.util.UUID groomerId,
            LocalDate date,
            int slotMinutes,
            LocalTime dayStart,
            LocalTime dayEnd,
            ZoneId zoneId
    ) {
        if (slotMinutes <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "slotMinutes must be > 0");
        if (!dayEnd.isAfter(dayStart)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "dayEnd must be after dayStart");

        // Build the day's boundaries in the requested zone
        OffsetDateTime startOfDay = date.atTime(dayStart).atZone(zoneId).toOffsetDateTime();
        OffsetDateTime endOfDay   = date.atTime(dayEnd).atZone(zoneId).toOffsetDateTime();

        // Fetch busy appointments
        java.util.List<GroomingAppointment> appts =
                appointmentRepo.findByGroomerIdAndScheduledAtBetweenOrderByScheduledAtAsc(groomerId, startOfDay, endOfDay);

        // Convert to busy intervals [start, end)
        java.util.List<AvailabilitySlot> busy = new ArrayList<>();
        for (GroomingAppointment a : appts) {
            OffsetDateTime s = clamp(a.getScheduledAt(), startOfDay, endOfDay);
            Integer mins = a.getDesiredMinutes();
            int dur = (mins != null && mins > 0) ? mins : 60;
            OffsetDateTime e = clamp(a.getScheduledAt().plusMinutes(dur), startOfDay, endOfDay);
            if (!e.isAfter(s)) continue;
            busy.add(new AvailabilitySlot(s, e));
        }
        // Merge overlapping busy intervals
        busy.sort(Comparator.comparing(AvailabilitySlot::getStart));
        java.util.List<AvailabilitySlot> merged = new ArrayList<>();
        for (AvailabilitySlot b : busy) {
            if (merged.isEmpty()) { merged.add(b); continue; }
            AvailabilitySlot last = merged.get(merged.size()-1);
            if (!b.getStart().isAfter(last.getEnd())) {
                // overlap -> extend end
                OffsetDateTime newEnd = b.getEnd().isAfter(last.getEnd()) ? b.getEnd() : last.getEnd();
                merged.set(merged.size()-1, new AvailabilitySlot(last.getStart(), newEnd));
            } else {
                merged.add(b);
            }
        }

        // Compute free intervals
        java.util.List<AvailabilitySlot> free = new ArrayList<>();
        OffsetDateTime cur = startOfDay;
        for (AvailabilitySlot b : merged) {
            if (cur.isBefore(b.getStart())) {
                free.add(new AvailabilitySlot(cur, b.getStart()));
            }
            if (b.getEnd().isAfter(cur)) cur = b.getEnd();
        }
        if (cur.isBefore(endOfDay)) free.add(new AvailabilitySlot(cur, endOfDay));

        // Split free intervals into equal slots
        java.util.List<AvailabilitySlot> slots = new ArrayList<>();
        for (AvailabilitySlot f : free) {
            slots.addAll(splitIntoSlots(f.getStart(), f.getEnd(), slotMinutes));
        }
        return slots;
    }

    /** Prevent double-booking for the same groomer. */
    private void assertNoGroomerOverlap(UUID groomerId,
                                        OffsetDateTime start,
                                        OffsetDateTime end,
                                        UUID ignoreId) {
        if (groomerId == null) return; // unassigned → nothing to check

        // Search around the window to catch neighbors
        OffsetDateTime windowStart = start.minusHours(8);
        OffsetDateTime windowEnd   = end.plusHours(8);

        List<GroomingAppointment> neighbors =
                appointmentRepo.findByGroomerIdAndScheduledAtBetweenOrderByScheduledAtAsc(
                        groomerId, windowStart, windowEnd
                );

        boolean clash = neighbors.stream()
                .filter(a -> ignoreId == null || !a.getId().equals(ignoreId))
                .anyMatch(a -> {
                    OffsetDateTime aStart = a.getScheduledAt();
                    OffsetDateTime aEnd   = endOf(aStart, a.getDesiredMinutes());
                    // overlap if aStart < end && aEnd > start
                    return aStart.isBefore(end) && aEnd.isAfter(start);
                });

        if (clash) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Overlapping appointment for groomer");
        }
    }

    /* -------------------- commands & queries -------------------- */

    @Override
    @Transactional
    public GroomingAppointment create(CreateAppointmentRequest req) {
        // 1) Force all IDs to UUID so JDBC binds uuid, not varchar
        UUID customerId = toUuid(req.getCustomerId());
        UUID petId      = toUuid(req.getPetId());
        UUID groomerId  = toUuid(req.getGroomerId());

        // 2) Use these UUIDs for any repo calls (no Strings)
        if (!customerRepo.existsById(customerId)) {
            // optional: one-line fallback, in case something still binds wrong upstream
            if (!(customerRepo.existsByIdText(String.valueOf(req.getCustomerId())))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer not found");
            }
        }
        if (!petRepo.existsById(petId)) {
            if (!(petRepo.existsByIdText(String.valueOf(req.getPetId())))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pet not found");
            }
        }

        // 3) Compute times with request values
        OffsetDateTime start = req.getScheduledAt();
        int minutes = req.getDesiredMinutes();
        OffsetDateTime end = start.plusMinutes(minutes);

        // 4) Any overlap checks MUST use UUID groomerId
        // Example if you use a derived query like:
        // appointmentRepo.findAllByGroomerIdAndScheduledAtBetweenOrderByScheduledAt(groomerId, start, end)
        // or a boolean exists/overlaps query that takes groomerId:UUID.
        // Make sure the repository method signature parameter type is UUID.
        // e.g.,
        // boolean clash = appointmentRepo.overlaps(groomerId, start, end);
        // if (clash) throw new ResponseStatusException(HttpStatus.CONFLICT, "Appointment overlaps an existing booking");

        // 5) Build the entity using UUIDs (not raw DTO types)
        GroomingAppointment appt = new GroomingAppointment();
        appt.setCustomerId(customerId);
        appt.setPetId(petId);
        appt.setGroomerId(groomerId);
        appt.setScheduledAt(start);
        appt.setDesiredMinutes(minutes);
        appt.setService(req.getService());
        appt.setStatus(/* your default, e.g. */ AppointmentStatus.SCHEDULED);
        appt.setNotes(req.getNotes());

        // 6) Save
        try {
            return appointmentRepo.save(appt);
        } catch (DataIntegrityViolationException ex) {
            // keep your 409 mapper here if you added the exclusion constraint handling
            Throwable root = NestedExceptionUtils.getMostSpecificCause(ex);
            String msg = root != null ? root.getMessage() : "";
            if (msg.contains("ga_no_overlap_per_groomer") || "23P01".equals(sqlState(root))) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Appointment overlaps an existing booking");
            }
            throw ex;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroomingAppointment> listAll() {
        return appointmentRepo.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public GroomingAppointment get(UUID id) {
        return appointmentRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Appointment not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroomingAppointment> listByRange(OffsetDateTime start, OffsetDateTime end) {
        return appointmentRepo.findByScheduledAtBetweenOrderByScheduledAtAsc(start, end);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroomingAppointment> listByCustomer(UUID customerId) {
        return appointmentRepo.findByCustomerId(customerId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroomingAppointment> listByPet(UUID petId) {
        return appointmentRepo.findByPetId(petId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroomingAppointment> listUpcomingForCustomer(UUID customerId, OffsetDateTime after) {
        return appointmentRepo.findByCustomerIdAndScheduledAtAfterOrderByScheduledAtAsc(customerId, after);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroomingAppointment> listUpcomingForPet(UUID petId, OffsetDateTime after) {
        return appointmentRepo.findByPetIdAndScheduledAtAfterOrderByScheduledAtAsc(petId, after);
    }

    /* -------- paged variants (used by your paginated controllers) -------- */

    @Override
    @Transactional(readOnly = true)
    public Page<GroomingAppointment> listAll(Pageable pageable) {
        return appointmentRepo.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GroomingAppointment> listByCustomer(UUID customerId, Pageable pageable) {
        return appointmentRepo.findByCustomerId(customerId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GroomingAppointment> listByPet(UUID petId, Pageable pageable) {
        return appointmentRepo.findByPetId(petId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GroomingAppointment> listByRange(OffsetDateTime start, OffsetDateTime end, Pageable pageable) {
        return appointmentRepo.findByScheduledAtBetween(start, end, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<GroomingAppointment> listUpcomingForCustomer(UUID customerId, OffsetDateTime after, Pageable pageable) {
        return appointmentRepo.findByCustomerIdAndScheduledAtAfter(customerId, after, pageable);
    }

    /* -------------------- updates -------------------- */

    @Override
    public GroomingAppointment reschedule(UUID id, OffsetDateTime newStart) {
        GroomingAppointment a = get(id);
        OffsetDateTime newEnd = endOf(newStart, a.getDesiredMinutes());
        assertNoGroomerOverlap(a.getGroomerId(), newStart, newEnd, a.getId());
        a.setScheduledAt(newStart);
        return appointmentRepo.saveAndFlush(a);
    }

    @Override
    public GroomingAppointment updateStatus(UUID id, String status) {
        GroomingAppointment a = get(id);
        a.setStatus(AppointmentStatus.from(status)); // string → enum
        return appointmentRepo.saveAndFlush(a);
    }

    @Override
    public GroomingAppointment complete(UUID id) {
        GroomingAppointment a = get(id);
        a.setStatus(AppointmentStatus.DONE);
        return appointmentRepo.saveAndFlush(a);
    }

    @Override
    public GroomingAppointment cancel(UUID id, UUID groomerId) {
        GroomingAppointment a = get(id);
        if (groomerId != null) a.setGroomerId(groomerId);
        a.setStatus(AppointmentStatus.CANCELED);
        return appointmentRepo.saveAndFlush(a);
    }

    @Override
    public void delete(UUID id) {
        appointmentRepo.deleteById(id);
    }

    private static UUID toUuid(Object v) {
        if (v instanceof UUID u) return u;
        return UUID.fromString(String.valueOf(v));
    }
    private static String sqlState(Throwable t) {
        try {
            return (t instanceof java.sql.SQLException s) ? s.getSQLState() : null;
        } catch (Throwable ignore) { return null; }
    }
}
