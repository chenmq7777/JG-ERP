package com.textile.erp.domain;

import java.math.BigDecimal;

public record BatchLot(
        String batchNo,
        String itemCode,
        String warehouseCode,
        BigDecimal unitCost) {
}
