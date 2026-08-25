package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.InvoiceRecord;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "invoice_records")
public class InvoiceRecordEntity {

    @Id
    @Column(name = "invoice_no", nullable = false, length = 64)
    private String invoiceNo;

    @Column(name = "sales_order_no", nullable = false, length = 64)
    private String salesOrderNo;

    @Column(name = "customer_code", nullable = false, length = 64)
    private String customerCode;

    @Column(name = "invoice_date", nullable = false)
    private LocalDate invoiceDate;

    @Column(name = "amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;

    @Column(name = "note", nullable = false, length = 255)
    private String note;

    protected InvoiceRecordEntity() {
    }

    static InvoiceRecordEntity fromDomain(InvoiceRecord record) {
        InvoiceRecordEntity entity = new InvoiceRecordEntity();
        entity.invoiceNo = record.invoiceNo();
        entity.salesOrderNo = record.salesOrderNo();
        entity.customerCode = record.customerCode();
        entity.invoiceDate = record.invoiceDate();
        entity.amount = record.amount();
        entity.note = record.note();
        return entity;
    }

    public InvoiceRecord toDomain() {
        return new InvoiceRecord(invoiceNo, salesOrderNo, customerCode, invoiceDate, amount, note);
    }
}
