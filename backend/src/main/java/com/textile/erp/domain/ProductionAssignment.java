package com.textile.erp.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductionAssignment(
        String assignmentNo,
        String salesOrderNo,
        String lossReviewNo,
        String instructionSheetNo,
        String embryoDetailNo,
        String issuedBy,
        String merchandiser,
        BigDecimal lossRate,
        BigDecimal totalShortageQty,
        BigDecimal totalPlannedInputQty,
        String note,
        LocalDateTime issuedAt) {
}
