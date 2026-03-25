package com.paws.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class RescheduleRequest {
    @NotNull
    private LocalDateTime start;
    @NotNull @Min(1)
    private Integer desiredMinutes;

    public LocalDateTime getStart() { return start; }
    public void setStart(LocalDateTime start) { this.start = start; }
    public Integer getDesiredMinutes() { return desiredMinutes; }
    public void setDesiredMinutes(Integer desiredMinutes) { this.desiredMinutes = desiredMinutes; }
}
