package com.paws.api.model.converter;

import com.paws.api.model.enums.AppointmentStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class AppointmentStatusConverter implements AttributeConverter<AppointmentStatus, String> {
    @Override public String convertToDatabaseColumn(AppointmentStatus a) { return a == null ? null : a.getDb(); }
    @Override public AppointmentStatus convertToEntityAttribute(String db) { return db == null ? null : AppointmentStatus.from(db); }
}
