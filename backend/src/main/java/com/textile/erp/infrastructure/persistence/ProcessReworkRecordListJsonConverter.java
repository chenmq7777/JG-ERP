package com.textile.erp.infrastructure.persistence;

import com.fasterxml.jackson.core.type.TypeReference;
import com.textile.erp.domain.ProcessReworkRecord;
import jakarta.persistence.Converter;
import java.util.List;

@Converter
public class ProcessReworkRecordListJsonConverter extends JsonAttributeConverter<List<ProcessReworkRecord>> {

    public ProcessReworkRecordListJsonConverter() {
        super(new TypeReference<>() {
        });
    }
}
