package com.paws.api.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

import jakarta.validation.constraints.*;

public class GroomingRequestDto {

    @NotNull private String petId;
    @NotNull private String customerId;
    @NotNull private String groomerId;
    @NotNull  private java.time.LocalDateTime start;
    @NotBlank private String service;
    @NotNull @Min(1) private Integer desiredMinutes;

    // getters & setters
    public String getPetId() { return petId; }
    public void setPetId(String petId) { this.petId = petId; }
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getGroomerId() { return groomerId; }
    public void setGroomerId(String groomerId) { this.groomerId = groomerId; }
    public LocalDateTime getStart() { return start; }
    public void setStart(LocalDateTime start) { this.start = start; }
    public String getService() { return service; }
    public void setService(String service) { this.service = service; }
    public Integer getDesiredMinutes() { return desiredMinutes; }
    public void setDesiredMinutes(Integer desiredMinutes) { this.desiredMinutes = desiredMinutes; }
}
