package com.textile.erp.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.textile.erp.shared.DecimalSupport;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProcessReworkRecord(
        String reworkNo,
        String reportNo,
        BigDecimal reworkQty,
        Status status,
        String initiatedBy,
        LocalDateTime initiatedAt,
        String returnedBy,
        LocalDateTime returnedAt,
        String note) {

    public enum Status {
        IN_PROGRESS,
        RETURNED
    }

    public ProcessReworkRecord {
        reworkQty = reworkQty == null ? DecimalSupport.zero() : DecimalSupport.two(reworkQty);
        status = status == null ? Status.IN_PROGRESS : status;
        initiatedBy = normalizeText(initiatedBy);
        returnedBy = normalizeText(returnedBy);
        note = normalizeText(note);
    }

    @JsonCreator(mode = JsonCreator.Mode.PROPERTIES)
    public static ProcessReworkRecord fromJson(
            @JsonProperty("reworkNo") String reworkNo,
            @JsonProperty("reportNo") String reportNo,
            @JsonProperty("reworkQty") BigDecimal reworkQty,
            @JsonProperty("status") Status status,
            @JsonProperty("initiatedBy") String initiatedBy,
            @JsonProperty("initiatedAt") LocalDateTime initiatedAt,
            @JsonProperty("returnedBy") String returnedBy,
            @JsonProperty("returnedAt") LocalDateTime returnedAt,
            @JsonProperty("note") String note) {
        return new ProcessReworkRecord(
                reworkNo,
                reportNo,
                reworkQty,
                status,
                initiatedBy,
                initiatedAt,
                returnedBy,
                returnedAt,
                note);
    }

    public ProcessReworkRecord markReturned(String operator, LocalDateTime operatedAt) {
        if (status == Status.RETURNED) {
            return this;
        }
        return new ProcessReworkRecord(
                reworkNo,
                reportNo,
                reworkQty,
                Status.RETURNED,
                initiatedBy,
                initiatedAt,
                operator,
                operatedAt,
                note);
    }

    private static String normalizeText(String value) {
        return value == null ? "" : value.trim();
    }
}
