package com.textile.erp.domain;

import java.math.BigDecimal;

public record DeliveryAllocation(
        String batchNo,
        BigDecimal quantity) {
}
