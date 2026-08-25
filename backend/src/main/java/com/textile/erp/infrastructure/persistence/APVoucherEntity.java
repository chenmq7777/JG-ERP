package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.APVoucher;
import com.textile.erp.domain.ExpenseCategory;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "ap_vouchers")
public class APVoucherEntity {

    @Id
    @Column(name = "voucher_no", nullable = false, length = 64)
    private String voucherNo;

    @Column(name = "task_no", nullable = false, length = 64)
    private String taskNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 32)
    private ExpenseCategory category;

    @Column(name = "vendor_name", nullable = false, length = 128)
    private String vendorName;

    @Column(name = "accounting_date", nullable = false)
    private LocalDate accountingDate;

    @Column(name = "amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;

    @Column(name = "note", nullable = false, length = 255)
    private String note;

    protected APVoucherEntity() {
    }

    static APVoucherEntity fromDomain(APVoucher voucher) {
        APVoucherEntity entity = new APVoucherEntity();
        entity.voucherNo = voucher.voucherNo();
        entity.taskNo = voucher.taskNo();
        entity.category = voucher.category();
        entity.vendorName = voucher.vendorName();
        entity.accountingDate = voucher.accountingDate();
        entity.amount = voucher.amount();
        entity.note = voucher.note();
        return entity;
    }

    public APVoucher toDomain() {
        return new APVoucher(voucherNo, taskNo, category, vendorName, accountingDate, amount, note);
    }
}
