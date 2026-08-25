package com.textile.erp.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RawMaterialPurchaseRecord(
        String purchaseNo,
        LocalDate purchaseDate,
        String supplierName,
        String specification,
        int quantityPieces,
        BigDecimal weightKg,
        BigDecimal unitPrice,
        BigDecimal amount,
        String orderNo,
        String note) {
}
