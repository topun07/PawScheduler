package com.paws.api.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "boarding_reservations")
public class BoardingReservation {

    @Id
    @Column(length = 64)
    private String id; // keep as String to match your project (e.g., "BR123")

    @Column(nullable = false, length = 64)
    private String petId;

    @Column(nullable = false, length = 64)
    private String customerId;

    @Column(nullable = false)
    private LocalDate dropOffDate;

    @Column(nullable = false)
    private LocalDate pickUpDate;

    @Column(length = 1000)
    private String notes;

    @Column(nullable = false, length = 32)
    private String status; // reserved, checked_in, checked_out, canceled

    public BoardingReservation() {}

    /** Optional: auto-generate an ID if none was provided */
    @PrePersist
    public void ensureId() {
        if (this.id == null || this.id.isBlank()) {
            this.id = UUID.randomUUID().toString();
        }
    }

    // getters & setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPetId() { return petId; }
    public void setPetId(String petId) { this.petId = petId; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public LocalDate getDropOffDate() { return dropOffDate; }
    public void setDropOffDate(LocalDate dropOffDate) { this.dropOffDate = dropOffDate; }

    public LocalDate getPickUpDate() { return pickUpDate; }
    public void setPickUpDate(LocalDate pickUpDate) { this.pickUpDate = pickUpDate; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
