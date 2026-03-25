package com.paws.api.service;

import com.paws.api.dto.AvailabilitySlot;
import com.paws.api.dto.CreateAppointmentRequest;
import com.paws.api.model.GroomingAppointment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

public interface GroomingService {
    GroomingAppointment create(CreateAppointmentRequest req);

    // non-paged (keep if used elsewhere)
    List<GroomingAppointment> listAll();
    List<GroomingAppointment> listByCustomer(UUID customerId);
    List<GroomingAppointment> listByPet(UUID petId);
    List<GroomingAppointment> listByRange(OffsetDateTime start, OffsetDateTime end);
    List<GroomingAppointment> listUpcomingForCustomer(UUID customerId, OffsetDateTime after);
    List<GroomingAppointment> listUpcomingForPet(UUID petId, OffsetDateTime after);

    // paged
    Page<GroomingAppointment> listAll(Pageable pageable);
    Page<GroomingAppointment> listByCustomer(UUID customerId, Pageable pageable);
    Page<GroomingAppointment> listByPet(UUID petId, Pageable pageable);
    Page<GroomingAppointment> listByRange(OffsetDateTime start, OffsetDateTime end, Pageable pageable);
    Page<GroomingAppointment> listUpcomingForCustomer(UUID customerId, OffsetDateTime after, Pageable pageable);

    GroomingAppointment get(UUID id);
    GroomingAppointment reschedule(UUID id, OffsetDateTime newStart);
    GroomingAppointment updateStatus(UUID id, String status);
    GroomingAppointment complete(UUID id);
    GroomingAppointment cancel(UUID id, UUID groomerId);

    java.util.List<AvailabilitySlot> findAvailability(
            java.util.UUID groomerId,
            LocalDate date,
            int slotMinutes,
            LocalTime dayStart,
            LocalTime dayEnd,
            ZoneId zoneId
    );

    void delete(UUID id);
}
