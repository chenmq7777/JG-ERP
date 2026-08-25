package com.textile.erp.infrastructure.persistence;

import com.fasterxml.jackson.core.type.TypeReference;
import com.textile.erp.domain.JournalLine;
import jakarta.persistence.Converter;
import java.util.List;

@Converter
public class JournalLineListJsonConverter extends JsonAttributeConverter<List<JournalLine>> {

    public JournalLineListJsonConverter() {
        super(new TypeReference<>() {
        });
    }
}
