// service/AvailabilityService.java
package com.paws.api.service;

import com.paws.api.dto.AvailabilitySlot;
import com.paws.api.dto.TimeWindow;
import java.time.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public interface AvailabilityService {

    /**
     * Core API your implementation already supports: returns concrete availability slots
     * (start/end pairs) using explicit business parameters.
     */
    List<AvailabilitySlot> findAvailability(
            UUID groomerId,
            LocalDate date,
            int slotMinutes,
            LocalTime dayStart,
            LocalTime dayEnd,
            ZoneId zoneId,
            int cleanupFullGroomMinutes,
            List<TimeWindow> blackoutTimes,
            LocalTime earliestStart // may be null
    );

    /**
     * Convenience overload to match GroomingController, returning only slot START times.
     * Uses sensible defaults so callers don't need to pass the full parameter set.
     *
     * Defaults:
     * - Hours: 08:00–17:00
     * - Zone: America/New_York
     * - Cleanup/Blackouts: none
     * - earliestStart: none
     */
    default List<OffsetDateTime> slotsForDay(UUID groomerId, LocalDate day, int slotMinutes) {
        List<AvailabilitySlot> slots = findAvailability(
                groomerId,
                day,
                slotMinutes,
                LocalTime.of(8, 0),
                LocalTime.of(17, 0),
                ZoneId.of("America/New_York"),
                0,
                List.of(),
                null
        );
        // map to start times to match controller's return type
        return slots.stream().map(AvailabilitySlot::getStart).toList();
    }
}
