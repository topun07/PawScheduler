package com.paws.api.repo;

import com.paws.api.model.GroomingAppointment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GroomingAppointmentRepository extends JpaRepository<GroomingAppointment, UUID> {

    // >>> CRITICAL: UUID for groomerId so JDBC binds as uuid (fixes your failure)
    List<GroomingAppointment> findAllByGroomerIdAndScheduledAtBetweenOrderByScheduledAt(
            UUID groomerId,
            OffsetDateTime startInclusive,
            OffsetDateTime endInclusive
    );

    // ------------ Field-based finders (match entity property names) ------------
    List<GroomingAppointment> findByCustomerId(UUID customerId);
    List<GroomingAppointment> findByPetId(UUID petId);

    List<GroomingAppointment> findByPetIdAndScheduledAtAfterOrderByScheduledAtAsc(
            UUID petId, OffsetDateTime after);
    List<GroomingAppointment> findByCustomerIdAndScheduledAtAfterOrderByScheduledAtAsc(
            UUID customerId, OffsetDateTime after);

    // Window queries used by services
    List<GroomingAppointment> findByScheduledAtBetween(OffsetDateTime start, OffsetDateTime end);
    List<GroomingAppointment> findByScheduledAtBetweenOrderByScheduledAtAsc(OffsetDateTime start, OffsetDateTime end);

    List<GroomingAppointment> findByGroomerIdAndScheduledAtBetween(UUID groomerId, OffsetDateTime start, OffsetDateTime end);
    //List<GroomingAppointment> findByGroomerIdAndScheduledAtBetweenOrderByScheduledAtAsc(UUID groomerId, OffsetDateTime start, OffsetDateTime end);
    List<GroomingAppointment> findByGroomerIdAndScheduledAtBetweenOrderByScheduledAtAsc(java.util.UUID groomerId, java.time.OffsetDateTime start, java.time.OffsetDateTime end);


    // -------- Paged variants (used by the service/controller) --------
    Page<GroomingAppointment> findAll(Pageable pageable);

    Page<GroomingAppointment> findByCustomerId(UUID customerId, Pageable pageable);

    Page<GroomingAppointment> findByPetId(UUID petId, Pageable pageable);

    Page<GroomingAppointment> findByScheduledAtBetween(OffsetDateTime start,
                                                       OffsetDateTime end,
                                                       Pageable pageable);

    Page<GroomingAppointment> findByCustomerIdAndScheduledAtAfter(UUID customerId,
                                                                  OffsetDateTime after,
                                                                  Pageable pageable);

    // ------------ Temporary bridges for old relation-style callers ------------
    // These prevent Spring Data from trying to derive queries on 'pet'/'customer'
    default List<GroomingAppointment> findByPet_IdAndScheduledAtAfterOrderByScheduledAtAsc(
            UUID petId, OffsetDateTime after) {
        return findByPetIdAndScheduledAtAfterOrderByScheduledAtAsc(petId, after);
    }
    default List<GroomingAppointment> findByCustomer_IdAndScheduledAtAfterOrderByScheduledAtAsc(
            UUID customerId, OffsetDateTime after) {
        return findByCustomerIdAndScheduledAtAfterOrderByScheduledAtAsc(customerId, after);
    }

    // ------------ Convenience overloads if callers pass LocalDateTime ------------
    default List<GroomingAppointment> findByScheduledAtBetween(LocalDateTime start, LocalDateTime end) {
        return findByScheduledAtBetween(start.atOffset(ZoneOffset.UTC), end.atOffset(ZoneOffset.UTC));
    }
    default List<GroomingAppointment> findByGroomerIdAndScheduledAtBetween(UUID groomerId, LocalDateTime start, LocalDateTime end) {
        return findByGroomerIdAndScheduledAtBetween(groomerId, start.atOffset(ZoneOffset.UTC), end.atOffset(ZoneOffset.UTC));
    }
    default List<GroomingAppointment> findByScheduledAtBetweenOrderByScheduledAtAsc(LocalDateTime start, LocalDateTime end) {
        return findByScheduledAtBetweenOrderByScheduledAtAsc(start.atOffset(ZoneOffset.UTC), end.atOffset(ZoneOffset.UTC));
    }
    default List<GroomingAppointment> findByGroomerIdAndScheduledAtBetweenOrderByScheduledAtAsc(UUID groomerId, LocalDateTime start, LocalDateTime end) {
        return findByGroomerIdAndScheduledAtBetweenOrderByScheduledAtAsc(groomerId, start.atOffset(ZoneOffset.UTC), end.atOffset(ZoneOffset.UTC));
    }

    @Query(value = """
        select exists (
          select 1
          from grooming_appointments ga
          where ga.groomer_id = :groomerId
            and ga.scheduled_at < :endTime
            and (ga.scheduled_at + (ga.desired_minutes || ' minutes')::interval) > :startTime
        )
        """, nativeQuery = true)
    boolean overlaps(@Param("groomerId") UUID groomerId,
                     @Param("startTime") OffsetDateTime startTime,
                     @Param("endTime")   OffsetDateTime endTime);
}
