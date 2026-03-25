// src/main/java/com/paws/api/model/AppointmentStatusHistory.java
package com.paws.api.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "appointment_status_history")
public class AppointmentStatusHistory {
    @Id @Column(length = 64) private String id;
    @Column(nullable = false, length = 64) private String appointmentId;
    @Column(nullable = false, length = 32) private String status;
    @Column(length = 200) private String note;
    @Column(nullable = false) private Instant changedAt;

    @PrePersist void ensure() {
        if (id == null || id.isBlank()) id = UUID.randomUUID().toString();
        if (changedAt == null) changedAt = Instant.now();
    }

    // getters/setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getAppointmentId() { return appointmentId; }
    public void setAppointmentId(String appointmentId) { this.appointmentId = appointmentId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public Instant getChangedAt() { return changedAt; }
    public void setChangedAt(Instant changedAt) { this.changedAt = changedAt; }
}
