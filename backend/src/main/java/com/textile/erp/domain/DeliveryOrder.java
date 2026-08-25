package com.textile.erp.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DeliveryOrder(
        String deliveryNo,
        String salesOrderNo,
        String itemCode,
        LocalDate deliveryDate,
        List<DeliveryAllocation> allocations,
        BigDecimal totalQuantity,
        BigDecimal totalRevenue,
        BigDecimal totalCost,
        Status status) {

    public enum Status {
        CREATED,
        PARTIALLY_SHIPPED,
        COMPLETED
    }
}
