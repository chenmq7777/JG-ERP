package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.ARInvoice;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "ar_invoices")
public class ARInvoiceEntity {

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

    protected ARInvoiceEntity() {
    }

    static ARInvoiceEntity fromDomain(ARInvoice invoice) {
        ARInvoiceEntity entity = new ARInvoiceEntity();
        entity.invoiceNo = invoice.invoiceNo();
        entity.salesOrderNo = invoice.salesOrderNo();
        entity.customerCode = invoice.customerCode();
        entity.invoiceDate = invoice.invoiceDate();
        entity.amount = invoice.amount();
        return entity;
    }

    ARInvoice toDomain() {
        return new ARInvoice(invoiceNo, salesOrderNo, customerCode, invoiceDate, amount);
    }
}
