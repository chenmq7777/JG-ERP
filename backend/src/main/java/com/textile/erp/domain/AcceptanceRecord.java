package com.textile.erp.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AcceptanceRecord(
        String acceptanceNo,
        String customerCode,
        String relatedInvoiceNo,
        LocalDate acceptanceDate,
        LocalDate dueDate,
        BigDecimal amount,
        String note) {
}
