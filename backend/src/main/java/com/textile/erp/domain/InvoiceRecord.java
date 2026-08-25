package com.textile.erp.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InvoiceRecord(
        String invoiceNo,
        String salesOrderNo,
        String customerCode,
        LocalDate invoiceDate,
        BigDecimal amount,
        String note) {
}
