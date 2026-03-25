package com.paws.api.model.converter;

import com.paws.api.model.enums.GroomingService;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class GroomingServiceConverter implements AttributeConverter<GroomingService, String> {
    @Override public String convertToDatabaseColumn(GroomingService a) { return a == null ? null : a.getDb(); }
    @Override public GroomingService convertToEntityAttribute(String db) { return db == null ? null : GroomingService.from(db); }
}
