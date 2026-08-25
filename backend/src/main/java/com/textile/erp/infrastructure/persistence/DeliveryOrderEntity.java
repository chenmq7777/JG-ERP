package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.DeliveryAllocation;
import com.textile.erp.domain.DeliveryOrder;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "delivery_orders")
public class DeliveryOrderEntity {

    @Id
    @Column(name = "delivery_no", nullable = false, length = 64)
    private String deliveryNo;

    @Column(name = "sales_order_no", nullable = false, length = 64)
    private String salesOrderNo;

    @Column(name = "item_code", length = 64)
    private String itemCode;

    @Column(name = "delivery_date", nullable = false)
    private LocalDate deliveryDate;

    @Convert(converter = DeliveryAllocationListJsonConverter.class)
    @Column(name = "allocations_json", nullable = false, columnDefinition = "longtext")
    private List<DeliveryAllocation> allocations;

    @Column(name = "total_quantity", nullable = false, precision = 18, scale = 2)
    private BigDecimal totalQuantity;

    @Column(name = "total_revenue", nullable = false, precision = 18, scale = 2)
    private BigDecimal totalRevenue;

    @Column(name = "total_cost", nullable = false, precision = 18, scale = 2)
    private BigDecimal totalCost;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private DeliveryOrder.Status status;

    protected DeliveryOrderEntity() {
    }

    static DeliveryOrderEntity fromDomain(DeliveryOrder deliveryOrder) {
        DeliveryOrderEntity entity = new DeliveryOrderEntity();
        entity.deliveryNo = deliveryOrder.deliveryNo();
        entity.salesOrderNo = deliveryOrder.salesOrderNo();
        entity.itemCode = deliveryOrder.itemCode();
        entity.deliveryDate = deliveryOrder.deliveryDate();
        entity.allocations = deliveryOrder.allocations();
        entity.totalQuantity = deliveryOrder.totalQuantity();
        entity.totalRevenue = deliveryOrder.totalRevenue();
        entity.totalCost = deliveryOrder.totalCost();
        entity.status = deliveryOrder.status();
        return entity;
    }

    public DeliveryOrder toDomain() {
        return new DeliveryOrder(
                deliveryNo,
                salesOrderNo,
                itemCode == null ? "" : itemCode,
                deliveryDate,
                allocations == null ? List.of() : List.copyOf(allocations),
                totalQuantity,
                totalRevenue,
                totalCost,
                status);
    }
}
