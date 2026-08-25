package com.textile.erp.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CompositeProcessingRecord(
        String recordNo,
        LocalDate recordDate,
        String vendorName,
        String specification,
        String compositeMethod,
        BigDecimal quantity,
        String unit,
        BigDecimal unitPrice,
        BigDecimal amount,
        String orderNo,
        String note) {
}
