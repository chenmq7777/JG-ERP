package com.textile.erp.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.textile.erp.shared.DecimalSupport;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OutsourceProcessReport(
        String reportNo,
        ProcessType processType,
        FinishingSubProcess finishingSubProcess,
        String outsourceFactory,
        String batchNo,
        BigDecimal inputQty,
        BigDecimal outputQty,
        BigDecimal processingFee,
        ReconciliationStatus reconciliationStatus,
        String note,
        LocalDateTime reportedAt) {

    public OutsourceProcessReport {
        BigDecimal normalizedOutputQty = normalizeQuantity(outputQty);
        BigDecimal normalizedInputQty = normalizeQuantity(inputQty == null ? normalizedOutputQty : inputQty);
        inputQty = normalizedInputQty;
        outputQty = normalizedOutputQty;
        processingFee = processingFee == null ? DecimalSupport.zero() : DecimalSupport.two(processingFee);
        finishingSubProcess = processType == ProcessType.FINISHING ? finishingSubProcess : null;
        outsourceFactory = normalizeText(outsourceFactory);
        batchNo = normalizeText(batchNo);
        reconciliationStatus = reconciliationStatus == null ? ReconciliationStatus.PENDING : reconciliationStatus;
    }

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public static OutsourceProcessReport fromJson(
            @JsonProperty("reportNo") String reportNo,
            @JsonProperty("processType") ProcessType processType,
            @JsonProperty("finishingSubProcess") FinishingSubProcess finishingSubProcess,
            @JsonProperty("outsourceFactory") String outsourceFactory,
            @JsonProperty("batchNo") String batchNo,
            @JsonProperty("inputQty") BigDecimal inputQty,
            @JsonProperty("outputQty") BigDecimal outputQty,
            @JsonProperty("processingFee") BigDecimal processingFee,
            @JsonProperty("reconciliationStatus") ReconciliationStatus reconciliationStatus,
            @JsonProperty("note") String note,
            @JsonProperty("reportedAt") LocalDateTime reportedAt,
            @JsonProperty("completedQty") BigDecimal completedQty) {
        BigDecimal normalizedOutputQty = outputQty == null ? completedQty : outputQty;
        BigDecimal normalizedInputQty = inputQty == null ? normalizedOutputQty : inputQty;
        return new OutsourceProcessReport(
                reportNo,
                processType,
                finishingSubProcess,
                outsourceFactory,
                batchNo,
                normalizedInputQty,
                normalizedOutputQty,
                processingFee,
                reconciliationStatus,
                note,
                reportedAt);
    }

    private static BigDecimal normalizeQuantity(BigDecimal value) {
        return value == null ? DecimalSupport.zero() : DecimalSupport.two(value);
    }

    private static String normalizeText(String value) {
        return value == null ? "" : value.trim();
    }
}
