package com.textile.erp.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FinishingProcessingRecord(
        String recordNo,
        LocalDate recordDate,
        String vendorName,
        String specification,
        String colorComposition,
        int quantityPieces,
        BigDecimal weightKg,
        BigDecimal unitPrice,
        BigDecimal amount,
        String orderNo,
        String note) {
}
