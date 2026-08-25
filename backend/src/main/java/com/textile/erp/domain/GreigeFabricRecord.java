package com.textile.erp.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record GreigeFabricRecord(
        String recordNo,
        LocalDate recordDate,
        String vendorName,
        String specification,
        int packageCount,
        BigDecimal weightKg,
        BigDecimal unitPrice,
        BigDecimal amount,
        String orderNo,
        String note) {
}
