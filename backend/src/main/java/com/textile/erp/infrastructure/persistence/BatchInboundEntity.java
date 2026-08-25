package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.BatchInbound;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "batch_inbounds")
public class BatchInboundEntity {

    @Id
    @Column(name = "inbound_no", nullable = false, length = 64)
    private String inboundNo;

    @Column(name = "quality_inspection_no", nullable = false, length = 64)
    private String qualityInspectionNo;

    @Column(name = "task_no", nullable = false, length = 64)
    private String taskNo;

    @Column(name = "warehouse_code", nullable = false, length = 64)
    private String warehouseCode;

    @Column(name = "batch_no", nullable = false, length = 64)
    private String batchNo;

    @Column(name = "item_code", nullable = false, length = 64)
    private String itemCode;

    @Column(name = "inbound_date", nullable = false)
    private LocalDate inboundDate;

    @Column(name = "received_qty", nullable = false, precision = 18, scale = 2)
    private BigDecimal receivedQty;

    @Column(name = "passed_qty", nullable = false, precision = 18, scale = 2)
    private BigDecimal passedQty;

    @Column(name = "failed_qty", nullable = false, precision = 18, scale = 2)
    private BigDecimal failedQty;

    @Column(name = "unit_cost", nullable = false, precision = 18, scale = 2)
    private BigDecimal unitCost;

    protected BatchInboundEntity() {
    }

    static BatchInboundEntity fromDomain(BatchInbound inbound) {
        BatchInboundEntity entity = new BatchInboundEntity();
        entity.inboundNo = inbound.inboundNo();
        entity.qualityInspectionNo = inbound.qualityInspectionNo();
        entity.taskNo = inbound.taskNo();
        entity.warehouseCode = inbound.warehouseCode();
        entity.batchNo = inbound.batchNo();
        entity.itemCode = inbound.itemCode();
        entity.inboundDate = inbound.inboundDate();
        entity.receivedQty = inbound.receivedQty();
        entity.passedQty = inbound.passedQty();
        entity.failedQty = inbound.failedQty();
        entity.unitCost = inbound.unitCost();
        return entity;
    }

    public BatchInbound toDomain() {
        return new BatchInbound(
                inboundNo,
                qualityInspectionNo,
                taskNo,
                warehouseCode,
                batchNo,
                itemCode,
                inboundDate,
                receivedQty,
                passedQty,
                failedQty,
                unitCost);
    }
}
