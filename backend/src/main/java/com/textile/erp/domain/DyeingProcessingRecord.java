package com.textile.erp.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DyeingProcessingRecord(
        String recordNo,
        LocalDate recordDate,
        String vendorName,
        String fabricName,
        String colorWithStyleNo,
        int packageCount,
        BigDecimal weightKg,
        BigDecimal unitPrice,
        BigDecimal amount,
        String orderNo,
        String note) {
}
