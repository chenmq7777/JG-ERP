package com.textile.erp.infrastructure.persistence;

import com.fasterxml.jackson.core.type.TypeReference;
import com.textile.erp.domain.OutsourceProcessReport;
import jakarta.persistence.Converter;
import java.util.List;

@Converter
public class ProcessReportListJsonConverter extends JsonAttributeConverter<List<OutsourceProcessReport>> {

    public ProcessReportListJsonConverter() {
        super(new TypeReference<>() {
        });
    }
}
