package com.textile.erp.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LossReview(
        String reviewNo,
        String salesOrderNo,
        String reviewedBy,
        BigDecimal lossRate,
        BigDecimal totalShortageQty,
        String note,
        LocalDateTime reviewedAt) {
}
