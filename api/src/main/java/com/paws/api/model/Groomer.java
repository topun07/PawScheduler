package com.paws.api.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

@Entity
@Table(name = "groomers")
public class Groomer {

    @Column(name = "work_start_hour")
    private Integer workStartHour;

    @Column(name = "work_end_hour")
    private Integer workEndHour;

    @Id
    @Column(length = 64)
    private String id;                   // String ID to match your project

    @NotBlank
    @Column(nullable = false, length = 120)
    private String name;

    @Min(1)
    @Column(nullable = false)
    private int maxConcurrent = 1;       // how many pets at once

    @Min(0)
    @Column(nullable = false)
    private int breakBetweenMin = 0;     // minutes between appointments

    public Groomer() {}

    /** Auto-generate an ID if not provided */
    @PrePersist
    public void ensureId() {
        if (this.id == null || this.id.isBlank()) {
            this.id = UUID.randomUUID().toString();
        }
    }

    // Getters & Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getMaxConcurrent() { return maxConcurrent; }
    public void setMaxConcurrent(int maxConcurrent) { this.maxConcurrent = maxConcurrent; }

    public int getBreakBetweenMin() { return breakBetweenMin; }
    public void setBreakBetweenMin(int breakBetweenMin) { this.breakBetweenMin = breakBetweenMin; }

    public Integer getWorkStartHour() { return workStartHour; }
    public void setWorkStartHour(Integer workStartHour) { this.workStartHour = workStartHour; }

    public Integer getWorkEndHour() { return workEndHour; }
    public void setWorkEndHour(Integer workEndHour) { this.workEndHour = workEndHour; }
}
