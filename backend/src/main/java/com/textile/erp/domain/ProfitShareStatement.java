package com.textile.erp.domain;

import java.math.BigDecimal;
import java.util.Map;

public record ProfitShareStatement(
        String period,
        BigDecimal totalRevenue,
        BigDecimal totalCost,
        BigDecimal totalExpense,
        BigDecimal netProfit,
        Map<String, BigDecimal> partnerShares) {
}
