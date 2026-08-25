package com.textile.erp.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InvoiceReceiptRecord(
        String receiptNo,
        String vendorName,
        String relatedVoucherNo,
        LocalDate receiptDate,
        BigDecimal amount,
        String note) {
}
