package com.textile.erp.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record QualityInspection(
        String inspectionNo,
        String taskNo,
        String warehouseCode,
        String itemCode,
        LocalDate inspectionDate,
        BigDecimal receivedQty,
        BigDecimal passedQty,
        BigDecimal failedQty,
        String inspectedBy,
        Status status) {

    public enum Status {
        PENDING_INBOUND,
        INBOUNDED
    }

    public QualityInspection markInbounded() {
        return new QualityInspection(
                inspectionNo,
                taskNo,
                warehouseCode,
                itemCode,
                inspectionDate,
                receivedQty,
                passedQty,
                failedQty,
                inspectedBy,
                Status.INBOUNDED);
    }
}
