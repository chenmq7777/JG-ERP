package com.textile.erp.infrastructure.persistence;

import com.fasterxml.jackson.core.type.TypeReference;
import jakarta.persistence.Converter;
import java.math.BigDecimal;
import java.util.Map;

@Converter
public class DeliveredQuantitiesJsonConverter extends JsonAttributeConverter<Map<String, BigDecimal>> {

    public DeliveredQuantitiesJsonConverter() {
        super(new TypeReference<>() {
        });
    }
}
