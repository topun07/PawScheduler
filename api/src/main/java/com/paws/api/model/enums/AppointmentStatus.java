package com.paws.api.model.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum AppointmentStatus {
    SCHEDULED("scheduled"),
    IN_PROGRESS("in_progress"),
    DONE("done"),
    CANCELED("canceled");

    private final String db;
    AppointmentStatus(String db) { this.db = db; }
    @JsonValue public String getDb() { return db; }

    @JsonCreator
    public static AppointmentStatus from(String value) {
        if (value == null) return null;
        String norm = value.trim().toLowerCase().replace('-', '_');
        for (var s : values()) if (s.db.equals(norm)) return s;
        throw new IllegalArgumentException("Unknown status: " + value);
    }
}

