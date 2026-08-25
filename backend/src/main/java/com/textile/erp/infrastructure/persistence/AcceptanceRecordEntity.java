package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.AcceptanceRecord;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "acceptance_records")
public class AcceptanceRecordEntity {

    @Id
    @Column(name = "acceptance_no", nullable = false, length = 64)
    private String acceptanceNo;

    @Column(name = "customer_code", nullable = false, length = 64)
    private String customerCode;

    @Column(name = "related_invoice_no", nullable = false, length = 64)
    private String relatedInvoiceNo;

    @Column(name = "acceptance_date", nullable = false)
    private LocalDate acceptanceDate;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;

    @Column(name = "note", nullable = false, length = 255)
    private String note;

    protected AcceptanceRecordEntity() {
    }

    static AcceptanceRecordEntity fromDomain(AcceptanceRecord record) {
        AcceptanceRecordEntity entity = new AcceptanceRecordEntity();
        entity.acceptanceNo = record.acceptanceNo();
        entity.customerCode = record.customerCode();
        entity.relatedInvoiceNo = record.relatedInvoiceNo();
        entity.acceptanceDate = record.acceptanceDate();
        entity.dueDate = record.dueDate();
        entity.amount = record.amount();
        entity.note = record.note();
        return entity;
    }

    public AcceptanceRecord toDomain() {
        return new AcceptanceRecord(acceptanceNo, customerCode, relatedInvoiceNo, acceptanceDate, dueDate, amount, note);
    }
}
