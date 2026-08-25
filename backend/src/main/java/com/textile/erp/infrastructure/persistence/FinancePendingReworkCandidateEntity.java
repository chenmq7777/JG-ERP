package com.textile.erp.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "finance_pending_rework_candidates")
public class FinancePendingReworkCandidateEntity {

    @Id
    @Column(name = "rework_no", nullable = false, length = 64)
    private String reworkNo;

    @Column(name = "task_no", nullable = false, length = 64)
    private String taskNo;

    @Column(name = "report_no", nullable = false, length = 64)
    private String reportNo;

    @Column(name = "process_type", nullable = false, length = 32)
    private String processType;

    @Column(name = "finishing_sub_process", length = 32)
    private String finishingSubProcess;

    @Column(name = "outsource_factory", nullable = false, length = 128)
    private String outsourceFactory;

    @Column(name = "batch_no", nullable = false, length = 64)
    private String batchNo;

    @Column(name = "rework_qty", nullable = false, precision = 18, scale = 2)
    private BigDecimal reworkQty;

    @Column(name = "processing_fee", nullable = false, precision = 18, scale = 2)
    private BigDecimal processingFee;

    @Column(name = "initiated_at", nullable = false)
    private LocalDateTime initiatedAt;

    @Column(name = "note", nullable = false, length = 255)
    private String note;

    protected FinancePendingReworkCandidateEntity() {
    }

    public static FinancePendingReworkCandidateEntity create(
            String reworkNo,
            String taskNo,
            String reportNo,
            String processType,
            String finishingSubProcess,
            String outsourceFactory,
            String batchNo,
            BigDecimal reworkQty,
            BigDecimal processingFee,
            LocalDateTime initiatedAt,
            String note) {
        FinancePendingReworkCandidateEntity entity = new FinancePendingReworkCandidateEntity();
        entity.reworkNo = reworkNo;
        entity.taskNo = taskNo;
        entity.reportNo = reportNo;
        entity.processType = processType;
        entity.finishingSubProcess = finishingSubProcess;
        entity.outsourceFactory = outsourceFactory;
        entity.batchNo = batchNo;
        entity.reworkQty = reworkQty;
        entity.processingFee = processingFee;
        entity.initiatedAt = initiatedAt;
        entity.note = note;
        return entity;
    }

    public String getReworkNo() {
        return reworkNo;
    }

    public String getTaskNo() {
        return taskNo;
    }

    public String getReportNo() {
        return reportNo;
    }

    public String getProcessType() {
        return processType;
    }

    public String getFinishingSubProcess() {
        return finishingSubProcess;
    }

    public String getOutsourceFactory() {
        return outsourceFactory;
    }

    public String getBatchNo() {
        return batchNo;
    }

    public BigDecimal getReworkQty() {
        return reworkQty;
    }

    public BigDecimal getProcessingFee() {
        return processingFee;
    }

    public LocalDateTime getInitiatedAt() {
        return initiatedAt;
    }

    public String getNote() {
        return note;
    }
}
