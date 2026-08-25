package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.FinishingProcessingRecord;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "finishing_processing_records")
public class FinishingProcessingRecordEntity {

    @Id
    @Column(name = "record_no", nullable = false, length = 64)
    private String recordNo;

    @Column(name = "record_date", nullable = false)
    private LocalDate recordDate;

    @Column(name = "vendor_name", nullable = false, length = 128)
    private String vendorName;

    @Column(name = "specification", nullable = false, length = 128)
    private String specification;

    @Column(name = "color_composition", nullable = false, length = 128)
    private String colorComposition;

    @Column(name = "quantity_pieces", nullable = false)
    private int quantityPieces;

    @Column(name = "weight_kg", nullable = false, precision = 18, scale = 2)
    private BigDecimal weightKg;

    @Column(name = "unit_price", nullable = false, precision = 18, scale = 4)
    private BigDecimal unitPrice;

    @Column(name = "amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;

    @Column(name = "order_no", nullable = false, length = 64)
    private String orderNo;

    @Column(name = "note", nullable = false, length = 255)
    private String note;

    protected FinishingProcessingRecordEntity() {
    }

    static FinishingProcessingRecordEntity fromDomain(FinishingProcessingRecord record) {
        FinishingProcessingRecordEntity entity = new FinishingProcessingRecordEntity();
        entity.recordNo = record.recordNo();
        entity.recordDate = record.recordDate();
        entity.vendorName = record.vendorName();
        entity.specification = record.specification();
        entity.colorComposition = record.colorComposition();
        entity.quantityPieces = record.quantityPieces();
        entity.weightKg = record.weightKg();
        entity.unitPrice = record.unitPrice();
        entity.amount = record.amount();
        entity.orderNo = record.orderNo();
        entity.note = record.note();
        return entity;
    }

    public FinishingProcessingRecord toDomain() {
        return new FinishingProcessingRecord(
                recordNo,
                recordDate,
                vendorName,
                specification,
                colorComposition,
                quantityPieces,
                weightKg,
                unitPrice,
                amount,
                orderNo,
                note);
    }
}
