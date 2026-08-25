package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.InvoiceReceiptRecord;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "invoice_receipt_records")
public class InvoiceReceiptRecordEntity {

    @Id
    @Column(name = "receipt_no", nullable = false, length = 64)
    private String receiptNo;

    @Column(name = "vendor_name", nullable = false, length = 128)
    private String vendorName;

    @Column(name = "related_voucher_no", nullable = false, length = 64)
    private String relatedVoucherNo;

    @Column(name = "receipt_date", nullable = false)
    private LocalDate receiptDate;

    @Column(name = "amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;

    @Column(name = "note", nullable = false, length = 255)
    private String note;

    protected InvoiceReceiptRecordEntity() {
    }

    static InvoiceReceiptRecordEntity fromDomain(InvoiceReceiptRecord record) {
        InvoiceReceiptRecordEntity entity = new InvoiceReceiptRecordEntity();
        entity.receiptNo = record.receiptNo();
        entity.vendorName = record.vendorName();
        entity.relatedVoucherNo = record.relatedVoucherNo();
        entity.receiptDate = record.receiptDate();
        entity.amount = record.amount();
        entity.note = record.note();
        return entity;
    }

    public InvoiceReceiptRecord toDomain() {
        return new InvoiceReceiptRecord(receiptNo, vendorName, relatedVoucherNo, receiptDate, amount, note);
    }
}
