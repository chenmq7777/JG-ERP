package com.textile.erp.domain;

import java.math.BigDecimal;

public record ProductionDemand(
        String demandNo,
        String salesOrderNo,
        String itemCode,
        String warehouseCode,
        BigDecimal orderedQty,
        BigDecimal inventoryQty,
        BigDecimal shortageQty) {
}
