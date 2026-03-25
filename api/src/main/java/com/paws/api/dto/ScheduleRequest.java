package com.paws.api.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public class ScheduleRequest {
    public String petId;
    public String customerId;
    public String groomerId;

    public OffsetDateTime preferredStart; // optional
    public LocalDate date;                // used if preferredStart is null
    public int desiredMinutes;
    public String service;
}
