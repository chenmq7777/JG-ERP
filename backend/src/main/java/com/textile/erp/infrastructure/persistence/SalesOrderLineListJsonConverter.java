package com.textile.erp.infrastructure.persistence;

import com.fasterxml.jackson.core.type.TypeReference;
import com.textile.erp.domain.SalesOrder;
import jakarta.persistence.Converter;
import java.util.List;

@Converter
public class SalesOrderLineListJsonConverter extends JsonAttributeConverter<List<SalesOrder.Line>> {

    public SalesOrderLineListJsonConverter() {
        super(new TypeReference<>() {
        });
    }
}
