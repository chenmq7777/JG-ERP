package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.FinishingSubProcess;
import com.textile.erp.domain.ProcessType;
import com.textile.erp.domain.ReworkSettlementRecord;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "rework_settlement_records")
public class ReworkSettlementRecordEntity {

    @Id
    @Column(name = "settlement_no", nullable = false, length = 64)
    private String settlementNo;

    @Column(name = "rework_no", nullable = false, length = 64)
    private String reworkNo;

    @Column(name = "task_no", nullable = false, length = 64)
    private String taskNo;

    @Column(name = "report_no", nullable = false, length = 64)
    private String reportNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "process_type", nullable = false, length = 32)
    private ProcessType processType;

    @Enumerated(EnumType.STRING)
    @Column(name = "finishing_sub_process", length = 32)
    private FinishingSubProcess finishingSubProcess;

    @Column(name = "outsource_factory", nullable = false, length = 128)
    private String outsourceFactory;

    @Column(name = "batch_no", nullable = false, length = 64)
    private String batchNo;

    @Column(name = "rework_qty", nullable = false, precision = 18, scale = 2)
    private BigDecimal reworkQty;

    @Column(name = "processing_fee", nullable = false, precision = 18, scale = 2)
    private BigDecimal processingFee;

    @Column(name = "settlement_date", nullable = false)
    private LocalDate settlementDate;

    @Column(name = "settled_by", nullable = false, length = 128)
    private String settledBy;

    @Column(name = "note", nullable = false, length = 255)
    private String note;

    protected ReworkSettlementRecordEntity() {
    }

    static ReworkSettlementRecordEntity fromDomain(ReworkSettlementRecord record) {
        ReworkSettlementRecordEntity entity = new ReworkSettlementRecordEntity();
        entity.settlementNo = record.settlementNo();
        entity.reworkNo = record.reworkNo();
        entity.taskNo = record.taskNo();
        entity.reportNo = record.reportNo();
        entity.processType = record.processType();
        entity.finishingSubProcess = record.finishingSubProcess();
        entity.outsourceFactory = record.outsourceFactory();
        entity.batchNo = record.batchNo();
        entity.reworkQty = record.reworkQty();
        entity.processingFee = record.processingFee();
        entity.settlementDate = record.settlementDate();
        entity.settledBy = record.settledBy();
        entity.note = record.note();
        return entity;
    }

    public ReworkSettlementRecord toDomain() {
        return new ReworkSettlementRecord(
                settlementNo,
                reworkNo,
                taskNo,
                reportNo,
                processType,
                finishingSubProcess,
                outsourceFactory,
                batchNo,
                reworkQty,
                processingFee,
                settlementDate,
                settledBy,
                note);
    }
}
