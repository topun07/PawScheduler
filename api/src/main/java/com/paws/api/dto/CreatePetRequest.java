package com.paws.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

public class CreatePetRequest {
    @NotNull
    public UUID customerId;
    @NotBlank
    public String name;
    public String breed;
    public Double weightLbs;
    public LocalDate birthdate;
    public String notes;
}
