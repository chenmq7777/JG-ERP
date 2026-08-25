package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.ReceiptRecord;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "receipt_records")
public class ReceiptRecordEntity {

    @Id
    @Column(name = "receipt_no", nullable = false, length = 64)
    private String receiptNo;

    @Column(name = "customer_code", nullable = false, length = 64)
    private String customerCode;

    @Column(name = "related_invoice_no", nullable = false, length = 64)
    private String relatedInvoiceNo;

    @Column(name = "receipt_date", nullable = false)
    private LocalDate receiptDate;

    @Column(name = "amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;

    @Column(name = "note", nullable = false, length = 255)
    private String note;

    protected ReceiptRecordEntity() {
    }

    static ReceiptRecordEntity fromDomain(ReceiptRecord record) {
        ReceiptRecordEntity entity = new ReceiptRecordEntity();
        entity.receiptNo = record.receiptNo();
        entity.customerCode = record.customerCode();
        entity.relatedInvoiceNo = record.relatedInvoiceNo();
        entity.receiptDate = record.receiptDate();
        entity.amount = record.amount();
        entity.note = record.note();
        return entity;
    }

    public ReceiptRecord toDomain() {
        return new ReceiptRecord(receiptNo, customerCode, relatedInvoiceNo, receiptDate, amount, note);
    }
}
