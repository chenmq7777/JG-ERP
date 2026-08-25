package com.textile.erp.domain;

import com.textile.erp.shared.DecimalSupport;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ReworkSettlementRecord(
        String settlementNo,
        String reworkNo,
        String taskNo,
        String reportNo,
        ProcessType processType,
        FinishingSubProcess finishingSubProcess,
        String outsourceFactory,
        String batchNo,
        BigDecimal reworkQty,
        BigDecimal processingFee,
        LocalDate settlementDate,
        String settledBy,
        String note) {

    public ReworkSettlementRecord {
        reworkQty = reworkQty == null ? DecimalSupport.zero() : DecimalSupport.two(reworkQty);
        processingFee = processingFee == null ? DecimalSupport.zero() : DecimalSupport.two(processingFee);
        outsourceFactory = normalizeText(outsourceFactory);
        batchNo = normalizeText(batchNo);
        settledBy = normalizeText(settledBy);
        note = normalizeText(note);
    }

    private static String normalizeText(String value) {
        return value == null ? "" : value.trim();
    }
}
