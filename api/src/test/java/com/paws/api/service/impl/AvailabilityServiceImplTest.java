package com.paws.api.service.impl;

import com.paws.api.dto.AvailabilitySlot;
import com.paws.api.model.GroomingAppointment;
import com.paws.api.repo.GroomerRepository;
import com.paws.api.repo.GroomingAppointmentRepository;
import com.paws.api.service.AvailabilityService;
import com.paws.api.service.AvailabilityServiceImpl;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.time.*;
import java.util.UUID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@org.springframework.stereotype.Service
@org.springframework.transaction.annotation.Transactional(readOnly = true)
@lombok.RequiredArgsConstructor           // <<— generates the constructor
public class AvailabilityServiceImpl implements AvailabilityService {

    private final GroomerRepository groomerRepo;          // <<— field names/types matter
    private final GroomingAppointmentRepository appointmentRepo;

    private GroomingAppointment appt(UUID id, OffsetDateTime start, Integer minutes) {
        GroomingAppointment a = new GroomingAppointment();
        a.setId(id);
        a.setScheduledAt(start);
        a.setDesiredMinutes(minutes);
        return a;
    }

    @Test
    void returns_30min_slots_with_overlaps_merged() {
        var groomerId = UUID.randomUUID();
        var date = LocalDate.of(2025, 9, 12);
        var zone = ZoneId.of("America/Chicago");
        var dayStart = LocalTime.of(9, 0);
        var dayEnd   = LocalTime.of(12, 0);

        // Busy: [09:30-10:30] and [10:15-11:00] => merged [09:30-11:00]
        var s1 = date.atTime(9, 30).atZone(zone).toOffsetDateTime();
        var s2 = date.atTime(10, 15).atZone(zone).toOffsetDateTime();
        var a1 = appt(UUID.randomUUID(), s1, 60);
        var a2 = appt(UUID.randomUUID(), s2, 45);

        var startOfDay = date.atTime(dayStart).atZone(zone).toOffsetDateTime();
        var endOfDay   = date.atTime(dayEnd).atZone(zone).toOffsetDateTime();
        when(appointmentRepo.findByGroomerIdAndScheduledAtBetweenOrderByScheduledAtAsc(groomerId, startOfDay, endOfDay))
                .thenReturn(List.of(a1, a2));

        List<AvailabilitySlot> slots = service.findAvailability(
                groomerId,
                date,
                30,                        // slotMinutes
                dayStart,
                dayEnd,
                zone,                      // ZoneId
                10,                        // cleanupFullGroomMinutes
                List.of(),                 // blackoutTimes
                null                       // earliestStart
        );


        // Free windows: [09:00-09:30] and [11:00-12:00] => slots:
        // [09:00-09:30], [11:00-11:30], [11:30-12:00]
        assertThat(slots).hasSize(3);
        assertThat(slots.get(0).getStart()).isEqualTo(startOfDay);
        assertThat(slots.get(0).getEnd()).isEqualTo(startOfDay.plusMinutes(30));
        assertThat(slots.get(1).getStart()).isEqualTo(date.atTime(11, 0).atZone(zone).toOffsetDateTime());
        assertThat(slots.get(1).getEnd()).isEqualTo(date.atTime(11, 30).atZone(zone).toOffsetDateTime());
        assertThat(slots.get(2).getStart()).isEqualTo(date.atTime(11, 30).atZone(zone).toOffsetDateTime());
        assertThat(slots.get(2).getEnd()).isEqualTo(date.atTime(12, 0).atZone(zone).toOffsetDateTime());
    }

    @Test
    void respects_business_bounds_and_skips_partial_slot() {
        var groomerId = UUID.randomUUID();
        var date = LocalDate.of(2025, 9, 12);
        var zone = ZoneId.of("UTC");
        var dayStart = LocalTime.of(8, 0);
        var dayEnd   = LocalTime.of(9, 10); // 70 minutes: only two 30-min slots fit

        // No appts that morning
        var startOfDay = date.atTime(dayStart).atZone(zone).toOffsetDateTime();
        var endOfDay   = date.atTime(dayEnd).atZone(zone).toOffsetDateTime();
        when(appointmentRepo.findByGroomerIdAndScheduledAtBetweenOrderByScheduledAtAsc(groomerId, startOfDay, endOfDay))
                .thenReturn(List.of());

        List<AvailabilitySlot> slots = service.findAvailability(
                groomerId,
                date,
                30,                        // slotMinutes
                dayStart,
                dayEnd,
                zone,
                10,                        // cleanup cleanupFullGroomMinutes (or 0/ null if you want)
                List.of(),                 // no blackouts
                null                       // earliestStart
        );


        // [08:00-09:10) -> 30-min slots: [08:00-08:30], [08:30-09:00]; 10-min remainder is ignored
        assertThat(slots).hasSize(2);
        assertThat(slots.get(0).getStart()).isEqualTo(startOfDay);
        assertThat(slots.get(0).getEnd()).isEqualTo(startOfDay.plusMinutes(30));
        assertThat(slots.get(1).getStart()).isEqualTo(startOfDay.plusMinutes(30));
        assertThat(slots.get(1).getEnd()).isEqualTo(startOfDay.plusMinutes(60));
    }
}
