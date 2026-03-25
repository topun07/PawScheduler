package com.paws.api.config;

import com.paws.api.dto.TimeWindow;     // ✅ use the DTO type everywhere
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Component
@ConfigurationProperties(prefix = "grooming.availability")
public class GroomingAvailabilityProperties {

    /** IANA time zone id, e.g. "America/Chicago" (defaults to UTC). */
    private String zone = "UTC";

    /** Default business hours start (local time in the configured zone). */
    private LocalTime dayStart = LocalTime.of(9, 0);

    /** Default business hours end (local time in the configured zone). */
    private LocalTime dayEnd = LocalTime.of(17, 0);

    /** Cleanup minutes to add after a FULL_GROOM (default 10). */
    private Integer cleanupFullGroomMinutes = 10;

    /** Optional earliest bookable start (local time); null means no clipping. */
    private LocalTime earliestStart;

    /** Optional daily blackout windows (local time pairs). */
    private List<TimeWindow> blackoutTimes = List.of();

    /** Optional whole-day blackouts (YYYY-MM-DD). */
    private List<LocalDate> blackoutDates = List.of();

    // --- getters / setters ---

    public String getZone() {
        return zone;
    }
    public void setZone(String zone) {
        this.zone = zone;
    }

    public LocalTime getDayStart() {
        return dayStart;
    }
    public void setDayStart(LocalTime dayStart) {
        this.dayStart = dayStart;
    }

    public LocalTime getDayEnd() {
        return dayEnd;
    }
    public void setDayEnd(LocalTime dayEnd) {
        this.dayEnd = dayEnd;
    }

    public Integer getCleanupFullGroomMinutes() {
        return cleanupFullGroomMinutes;
    }
    public void setCleanupFullGroomMinutes(Integer cleanupFullGroomMinutes) {
        this.cleanupFullGroomMinutes = cleanupFullGroomMinutes;
    }

    public LocalTime getEarliestStart() {
        return earliestStart;
    }
    public void setEarliestStart(LocalTime earliestStart) {
        this.earliestStart = earliestStart;
    }

    public List<TimeWindow> getBlackoutTimes() {
        return blackoutTimes;
    }
    public void setBlackoutTimes(List<TimeWindow> blackoutTimes) {
        this.blackoutTimes = blackoutTimes;
    }

    public List<LocalDate> getBlackoutDates() {
        return blackoutDates;
    }
    public void setBlackoutDates(List<LocalDate> blackoutDates) {
        this.blackoutDates = blackoutDates;
    }
}
