package com.paws.api.dto;

import java.time.LocalTime;

public class TimeWindow {
    private LocalTime start;
    private LocalTime end;

    public TimeWindow() {}
    public TimeWindow(LocalTime start, LocalTime end) {
        this.start = start;
        this.end = end;
    }
    public LocalTime getStart() { return start; }
    public void setStart(LocalTime start) { this.start = start; }
    public LocalTime getEnd() { return end; }
    public void setEnd(LocalTime end) { this.end = end; }
}
