package com.textile.erp.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReceiptRecord(
        String receiptNo,
        String customerCode,
        String relatedInvoiceNo,
        LocalDate receiptDate,
        BigDecimal amount,
        String note) {
}
