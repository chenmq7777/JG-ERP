package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.GreigeFabricRecord;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "greige_fabric_records")
public class GreigeFabricRecordEntity {

    @Id
    @Column(name = "record_no", nullable = false, length = 64)
    private String recordNo;

    @Column(name = "record_date", nullable = false)
    private LocalDate recordDate;

    @Column(name = "vendor_name", nullable = false, length = 128)
    private String vendorName;

    @Column(name = "specification", nullable = false, length = 128)
    private String specification;

    @Column(name = "package_count", nullable = false)
    private int packageCount;

    @Column(name = "weight_kg", nullable = false, precision = 18, scale = 2)
    private BigDecimal weightKg;

    @Column(name = "unit_price", nullable = false, precision = 18, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;

    @Column(name = "order_no", nullable = false, length = 64)
    private String orderNo;

    @Column(name = "note", nullable = false, length = 255)
    private String note;

    protected GreigeFabricRecordEntity() {
    }

    static GreigeFabricRecordEntity fromDomain(GreigeFabricRecord record) {
        GreigeFabricRecordEntity entity = new GreigeFabricRecordEntity();
        entity.recordNo = record.recordNo();
        entity.recordDate = record.recordDate();
        entity.vendorName = record.vendorName();
        entity.specification = record.specification();
        entity.packageCount = record.packageCount();
        entity.weightKg = record.weightKg();
        entity.unitPrice = record.unitPrice();
        entity.amount = record.amount();
        entity.orderNo = record.orderNo();
        entity.note = record.note();
        return entity;
    }

    public GreigeFabricRecord toDomain() {
        return new GreigeFabricRecord(
                recordNo,
                recordDate,
                vendorName,
                specification,
                packageCount,
                weightKg,
                unitPrice,
                amount,
                orderNo,
                note);
    }
}
