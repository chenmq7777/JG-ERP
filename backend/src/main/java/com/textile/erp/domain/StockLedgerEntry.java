package com.textile.erp.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record StockLedgerEntry(
        String entryNo,
        String itemCode,
        String warehouseCode,
        String batchNo,
        BigDecimal qtyChange,
        BigDecimal unitCost,
        String referenceType,
        String referenceNo,
        LocalDateTime createdAt) {
}
