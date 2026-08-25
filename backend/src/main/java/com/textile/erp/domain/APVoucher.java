package com.textile.erp.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record APVoucher(
        String voucherNo,
        String taskNo,
        ExpenseCategory category,
        String vendorName,
        LocalDate accountingDate,
        BigDecimal amount,
        String note) {
}
