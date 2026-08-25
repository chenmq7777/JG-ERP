package com.textile.erp.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PaymentRecord(
        String paymentNo,
        String vendorName,
        String relatedVoucherNo,
        LocalDate paymentDate,
        BigDecimal amount,
        String note) {
}
