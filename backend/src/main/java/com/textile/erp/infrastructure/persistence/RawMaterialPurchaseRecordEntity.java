package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.RawMaterialPurchaseRecord;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "raw_material_purchase_records")
public class RawMaterialPurchaseRecordEntity {

    @Id
    @Column(name = "purchase_no", nullable = false, length = 64)
    private String purchaseNo;

    @Column(name = "purchase_date", nullable = false)
    private LocalDate purchaseDate;

    @Column(name = "supplier_name", nullable = false, length = 128)
    private String supplierName;

    @Column(name = "specification", nullable = false, length = 128)
    private String specification;

    @Column(name = "quantity_pieces", nullable = false)
    private int quantityPieces;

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

    protected RawMaterialPurchaseRecordEntity() {
    }

    static RawMaterialPurchaseRecordEntity fromDomain(RawMaterialPurchaseRecord record) {
        RawMaterialPurchaseRecordEntity entity = new RawMaterialPurchaseRecordEntity();
        entity.purchaseNo = record.purchaseNo();
        entity.purchaseDate = record.purchaseDate();
        entity.supplierName = record.supplierName();
        entity.specification = record.specification();
        entity.quantityPieces = record.quantityPieces();
        entity.weightKg = record.weightKg();
        entity.unitPrice = record.unitPrice();
        entity.amount = record.amount();
        entity.orderNo = record.orderNo();
        entity.note = record.note();
        return entity;
    }

    public RawMaterialPurchaseRecord toDomain() {
        return new RawMaterialPurchaseRecord(
                purchaseNo,
                purchaseDate,
                supplierName,
                specification,
                quantityPieces,
                weightKg,
                unitPrice,
                amount,
                orderNo,
                note);
    }
}
