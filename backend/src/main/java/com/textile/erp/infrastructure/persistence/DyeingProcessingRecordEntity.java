package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.DyeingProcessingRecord;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "dyeing_processing_records")
public class DyeingProcessingRecordEntity {

    @Id
    @Column(name = "record_no", nullable = false, length = 64)
    private String recordNo;

    @Column(name = "record_date", nullable = false)
    private LocalDate recordDate;

    @Column(name = "vendor_name", nullable = false, length = 128)
    private String vendorName;

    @Column(name = "fabric_name", nullable = false, length = 128)
    private String fabricName;

    @Column(name = "color_with_style_no", nullable = false, length = 128)
    private String colorWithStyleNo;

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

    protected DyeingProcessingRecordEntity() {
    }

    static DyeingProcessingRecordEntity fromDomain(DyeingProcessingRecord record) {
        DyeingProcessingRecordEntity entity = new DyeingProcessingRecordEntity();
        entity.recordNo = record.recordNo();
        entity.recordDate = record.recordDate();
        entity.vendorName = record.vendorName();
        entity.fabricName = record.fabricName();
        entity.colorWithStyleNo = record.colorWithStyleNo();
        entity.packageCount = record.packageCount();
        entity.weightKg = record.weightKg();
        entity.unitPrice = record.unitPrice();
        entity.amount = record.amount();
        entity.orderNo = record.orderNo();
        entity.note = record.note();
        return entity;
    }

    public DyeingProcessingRecord toDomain() {
        return new DyeingProcessingRecord(
                recordNo,
                recordDate,
                vendorName,
                fabricName,
                colorWithStyleNo,
                packageCount,
                weightKg,
                unitPrice,
                amount,
                orderNo,
                note);
    }
}
