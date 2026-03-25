package com.paws.api.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.UUID;

public class PetRequest {
    @NotNull(message = "customerId is required")
    private UUID customerId;

    @NotBlank(message = "name is required")
    private String name;

    private String breed;

    @Positive(message = "weightLbs must be > 0")
    private Double weightLbs;

    @PastOrPresent(message = "birthdate cannot be in the future")
    private LocalDate birthdate;

    @Size(max = 500, message = "notes must be <= 500 chars")
    private String notes;

    // getters/setters
    public UUID getCustomerId() { return customerId; }
    public void setCustomerId(UUID customerId) { this.customerId = customerId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }
    public Double getWeightLbs() { return weightLbs; }
    public void setWeightLbs(Double weightLbs) { this.weightLbs = weightLbs; }
    public LocalDate getBirthdate() { return birthdate; }
    public void setBirthdate(LocalDate birthdate) { this.birthdate = birthdate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
