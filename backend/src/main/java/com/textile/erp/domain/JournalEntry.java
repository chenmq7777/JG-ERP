package com.textile.erp.domain;

import java.time.LocalDate;
import java.util.List;

public record JournalEntry(
        String entryNo,
        LocalDate accountingDate,
        String sourceType,
        String sourceNo,
        List<JournalLine> lines) {
}
