package com.paws.api.dto;

import com.paws.api.model.enums.AppointmentStatus;
import com.paws.api.model.enums.GroomingService;
import jakarta.validation.constraints.*;

import java.time.OffsetDateTime;
import java.util.UUID;

public class CreateAppointmentRequest {
    @NotNull(message = "customerId is required")
    private UUID customerId;

    @NotNull(message = "petId is required")
    private UUID petId;

    private UUID groomerId;

    @NotNull(message = "scheduledAt is required")
    private OffsetDateTime scheduledAt;

    @Positive(message = "desiredMinutes must be > 0")
    private Integer desiredMinutes;

    @NotNull(message = "service is required")
    private GroomingService service;          // <-- enum (remove old String field)

    private AppointmentStatus status;         // <-- enum (remove old String field)

    private String notes;

    // getters/setters
    public UUID getCustomerId() { return customerId; }
    public void setCustomerId(UUID customerId) { this.customerId = customerId; }

    public UUID getPetId() { return petId; }
    public void setPetId(UUID petId) { this.petId = petId; }

    public UUID getGroomerId() { return groomerId; }
    public void setGroomerId(UUID groomerId) { this.groomerId = groomerId; }

    public OffsetDateTime getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(OffsetDateTime scheduledAt) { this.scheduledAt = scheduledAt; }

    public Integer getDesiredMinutes() { return desiredMinutes; }
    public void setDesiredMinutes(Integer desiredMinutes) { this.desiredMinutes = desiredMinutes; }

    public GroomingService getService() { return service; }
    public void setService(GroomingService service) { this.service = service; }

    public AppointmentStatus getStatus() { return status; }
    public void setStatus(AppointmentStatus status) { this.status = status; }

    public String getNotes() {
        return notes;
    }
    public void setNotes(String notes) {
        this.notes = notes;
    }
}
