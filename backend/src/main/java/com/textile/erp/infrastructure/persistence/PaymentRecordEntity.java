package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.PaymentRecord;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "payment_records")
public class PaymentRecordEntity {

    @Id
    @Column(name = "payment_no", nullable = false, length = 64)
    private String paymentNo;

    @Column(name = "vendor_name", nullable = false, length = 128)
    private String vendorName;

    @Column(name = "related_voucher_no", nullable = false, length = 64)
    private String relatedVoucherNo;

    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;

    @Column(name = "amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;

    @Column(name = "note", nullable = false, length = 255)
    private String note;

    protected PaymentRecordEntity() {
    }

    static PaymentRecordEntity fromDomain(PaymentRecord record) {
        PaymentRecordEntity entity = new PaymentRecordEntity();
        entity.paymentNo = record.paymentNo();
        entity.vendorName = record.vendorName();
        entity.relatedVoucherNo = record.relatedVoucherNo();
        entity.paymentDate = record.paymentDate();
        entity.amount = record.amount();
        entity.note = record.note();
        return entity;
    }

    public PaymentRecord toDomain() {
        return new PaymentRecord(paymentNo, vendorName, relatedVoucherNo, paymentDate, amount, note);
    }
}
