package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.QualityInspection;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "quality_inspections")
public class QualityInspectionEntity {

    @Id
    @Column(name = "inspection_no", nullable = false, length = 64)
    private String inspectionNo;

    @Column(name = "task_no", nullable = false, length = 64)
    private String taskNo;

    @Column(name = "warehouse_code", nullable = false, length = 64)
    private String warehouseCode;

    @Column(name = "item_code", nullable = false, length = 64)
    private String itemCode;

    @Column(name = "inspection_date", nullable = false)
    private LocalDate inspectionDate;

    @Column(name = "received_qty", nullable = false, precision = 18, scale = 2)
    private BigDecimal receivedQty;

    @Column(name = "passed_qty", nullable = false, precision = 18, scale = 2)
    private BigDecimal passedQty;

    @Column(name = "failed_qty", nullable = false, precision = 18, scale = 2)
    private BigDecimal failedQty;

    @Column(name = "inspected_by", nullable = false, length = 64)
    private String inspectedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private QualityInspection.Status status;

    protected QualityInspectionEntity() {
    }

    static QualityInspectionEntity fromDomain(QualityInspection inspection) {
        QualityInspectionEntity entity = new QualityInspectionEntity();
        entity.inspectionNo = inspection.inspectionNo();
        entity.taskNo = inspection.taskNo();
        entity.warehouseCode = inspection.warehouseCode();
        entity.itemCode = inspection.itemCode();
        entity.inspectionDate = inspection.inspectionDate();
        entity.receivedQty = inspection.receivedQty();
        entity.passedQty = inspection.passedQty();
        entity.failedQty = inspection.failedQty();
        entity.inspectedBy = inspection.inspectedBy();
        entity.status = inspection.status();
        return entity;
    }

    public QualityInspection toDomain() {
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
                status);
    }
}
