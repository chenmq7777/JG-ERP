package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.BatchLot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "batch_lots")
public class BatchLotEntity {

    @Id
    @Column(name = "batch_no", nullable = false, length = 64)
    private String batchNo;

    @Column(name = "item_code", nullable = false, length = 64)
    private String itemCode;

    @Column(name = "warehouse_code", nullable = false, length = 64)
    private String warehouseCode;

    @Column(name = "unit_cost", nullable = false, precision = 18, scale = 2)
    private BigDecimal unitCost;

    protected BatchLotEntity() {
    }

    static BatchLotEntity fromDomain(BatchLot batchLot) {
        BatchLotEntity entity = new BatchLotEntity();
        entity.batchNo = batchLot.batchNo();
        entity.itemCode = batchLot.itemCode();
        entity.warehouseCode = batchLot.warehouseCode();
        entity.unitCost = batchLot.unitCost();
        return entity;
    }

    public BatchLot toDomain() {
        return new BatchLot(batchNo, itemCode, warehouseCode, unitCost);
    }
}
