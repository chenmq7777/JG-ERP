package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.StockLedgerEntry;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_ledger_entries")
public class StockLedgerEntryEntity {

    @Id
    @Column(name = "entry_no", nullable = false, length = 64)
    private String entryNo;

    @Column(name = "item_code", nullable = false, length = 64)
    private String itemCode;

    @Column(name = "warehouse_code", nullable = false, length = 64)
    private String warehouseCode;

    @Column(name = "batch_no", nullable = false, length = 64)
    private String batchNo;

    @Column(name = "qty_change", nullable = false, precision = 18, scale = 2)
    private BigDecimal qtyChange;

    @Column(name = "unit_cost", nullable = false, precision = 18, scale = 2)
    private BigDecimal unitCost;

    @Column(name = "reference_type", nullable = false, length = 64)
    private String referenceType;

    @Column(name = "reference_no", nullable = false, length = 64)
    private String referenceNo;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected StockLedgerEntryEntity() {
    }

    static StockLedgerEntryEntity fromDomain(StockLedgerEntry entry) {
        StockLedgerEntryEntity entity = new StockLedgerEntryEntity();
        entity.entryNo = entry.entryNo();
        entity.itemCode = entry.itemCode();
        entity.warehouseCode = entry.warehouseCode();
        entity.batchNo = entry.batchNo();
        entity.qtyChange = entry.qtyChange();
        entity.unitCost = entry.unitCost();
        entity.referenceType = entry.referenceType();
        entity.referenceNo = entry.referenceNo();
        entity.createdAt = entry.createdAt();
        return entity;
    }
}
