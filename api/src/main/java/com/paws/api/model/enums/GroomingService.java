package com.paws.api.model.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum GroomingService {
    FULL_GROOM("full_groom"),
    BATH_AND_BRUSH("bath_and_brush"),
    NAILS("nails"),
    BATH("bath"),
    TEETH("teeth"),
    EARS("ears");

    private final String db;
    GroomingService(String db) { this.db = db; }
    @JsonValue public String getDb() { return db; }

    @JsonCreator
    public static GroomingService from(String value) {
        if (value == null) return null;
        String norm = value.trim().toLowerCase().replace('-', '_');
        for (var s : values()) if (s.db.equals(norm)) return s;
        throw new IllegalArgumentException("Unknown service: " + value);
    }
}
