package com.textile.erp.infrastructure.persistence;

import com.fasterxml.jackson.core.type.TypeReference;
import com.textile.erp.domain.DeliveryAllocation;
import jakarta.persistence.Converter;
import java.util.List;

@Converter
public class DeliveryAllocationListJsonConverter extends JsonAttributeConverter<List<DeliveryAllocation>> {

    public DeliveryAllocationListJsonConverter() {
        super(new TypeReference<>() {
        });
    }
}
