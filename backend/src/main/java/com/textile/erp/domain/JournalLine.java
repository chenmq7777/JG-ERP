package com.textile.erp.domain;

import java.math.BigDecimal;

public record JournalLine(
        String accountCode,
        BigDecimal debit,
        BigDecimal credit,
        String summary) {
}
