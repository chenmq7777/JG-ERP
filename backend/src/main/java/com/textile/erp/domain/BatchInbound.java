package com.textile.erp.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BatchInbound(
        String inboundNo,
        String qualityInspectionNo,
        String taskNo,
        String warehouseCode,
        String batchNo,
        String itemCode,
        LocalDate inboundDate,
        BigDecimal receivedQty,
        BigDecimal passedQty,
        BigDecimal failedQty,
        BigDecimal unitCost) {
}
