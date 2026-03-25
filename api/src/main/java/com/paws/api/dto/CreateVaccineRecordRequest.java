package com.paws.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

public class CreateVaccineRecordRequest {
    @NotNull public UUID petId;
    @NotBlank public String vaccineType;
    @NotNull public LocalDate administeredOn;
    public LocalDate expiresOn;
    public String clinic;
    public String notes;
}
