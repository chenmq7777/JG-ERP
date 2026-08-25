package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.CompositeProcessingRecord;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "composite_processing_records")
public class CompositeProcessingRecordEntity {

    @Id
    @Column(name = "record_no", nullable = false, length = 64)
    private String recordNo;

    @Column(name = "record_date", nullable = false)
    private LocalDate recordDate;

    @Column(name = "vendor_name", nullable = false, length = 128)
    private String vendorName;

    @Column(name = "specification", nullable = false, length = 128)
    private String specification;

    @Column(name = "composite_method", nullable = false, length = 128)
    private String compositeMethod;

    @Column(name = "quantity", nullable = false, precision = 18, scale = 2)
    private BigDecimal quantity;

    @Column(name = "unit", nullable = false, length = 32)
    private String unit;

    @Column(name = "unit_price", nullable = false, precision = 18, scale = 3)
    private BigDecimal unitPrice;

    @Column(name = "amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;

    @Column(name = "order_no", nullable = false, length = 64)
    private String orderNo;

    @Column(name = "note", nullable = false, length = 255)
    private String note;

    protected CompositeProcessingRecordEntity() {
    }

    static CompositeProcessingRecordEntity fromDomain(CompositeProcessingRecord record) {
        CompositeProcessingRecordEntity entity = new CompositeProcessingRecordEntity();
        entity.recordNo = record.recordNo();
        entity.recordDate = record.recordDate();
        entity.vendorName = record.vendorName();
        entity.specification = record.specification();
        entity.compositeMethod = record.compositeMethod();
        entity.quantity = record.quantity();
        entity.unit = record.unit();
        entity.unitPrice = record.unitPrice();
        entity.amount = record.amount();
        entity.orderNo = record.orderNo();
        entity.note = record.note();
        return entity;
    }

    public CompositeProcessingRecord toDomain() {
        return new CompositeProcessingRecord(
                recordNo,
                recordDate,
                vendorName,
                specification,
                compositeMethod,
                quantity,
                unit,
                unitPrice,
                amount,
                orderNo,
                note);
    }
}
