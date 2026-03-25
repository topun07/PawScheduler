package com.paws.api.model;

import com.paws.api.model.converter.AppointmentStatusConverter;
import com.paws.api.model.converter.GroomingServiceConverter;
import com.paws.api.model.enums.AppointmentStatus;
import com.paws.api.model.enums.GroomingService;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import org.hibernate.annotations.UuidGenerator;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "grooming_appointments")
public class GroomingAppointment {

    /* ------------ Identity & FKs (UUID) ------------ */
    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(name = "id", nullable = false, updatable = false, columnDefinition = "uuid")
    private UUID id;

    @NotNull
    @Column(name = "customer_id", nullable = false, columnDefinition = "uuid")
    private UUID customerId;

    @NotNull
    @Column(name = "pet_id", nullable = false, columnDefinition = "uuid")
    private UUID petId;

    @Column(name = "groomer_id", columnDefinition = "uuid")
    private UUID groomerId;

    /* ------------ Scheduling ------------ */
    @NotNull
    @Column(name = "scheduled_at", nullable = false, columnDefinition = "timestamptz")
    private OffsetDateTime scheduledAt;

    @Positive
    @Column(name = "desired_minutes")
    private Integer desiredMinutes;

    /* ------------ Enums (via converters) ------------ */
    @Convert(converter = GroomingServiceConverter.class)
    @Column(name = "service", nullable = false, columnDefinition = "grooming_service")
    private GroomingService service;

    @Convert(converter = AppointmentStatusConverter.class)
    @Column(name = "status", nullable = false, columnDefinition = "appointment_status")
    private AppointmentStatus status = AppointmentStatus.SCHEDULED;

    /* ------------ Misc ------------ */
    @Column(name = "notes", length = 200)
    private String notes;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    /* ------------ Getters / Setters ------------ */

    public UUID getId() {
        return id;
    }
    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getCustomerId() {
        return customerId;
    }
    public void setCustomerId(UUID customerId) {
        this.customerId = customerId;
    }

    public UUID getPetId() {
        return petId;
    }
    public void setPetId(UUID petId) {
        this.petId = petId;
    }

    public UUID getGroomerId() {
        return groomerId;
    }
    public void setGroomerId(UUID groomerId) {
        this.groomerId = groomerId;
    }

    public OffsetDateTime getScheduledAt() {
        return scheduledAt;
    }
    public void setScheduledAt(OffsetDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
    }

    public Integer getDesiredMinutes() {
        return desiredMinutes;
    }
    public void setDesiredMinutes(Integer desiredMinutes) {
        this.desiredMinutes = desiredMinutes;
    }

    public GroomingService getService() {
        return service;
    }
    public void setService(GroomingService service) {
        this.service = service;
    }

    public AppointmentStatus getStatus() {
        return status;
    }
    public void setStatus(AppointmentStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }
    public void setNotes(String notes) {
        this.notes = notes;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
