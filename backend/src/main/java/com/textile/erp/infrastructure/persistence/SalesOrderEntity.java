package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.SalesOrder;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Entity
@Table(name = "sales_orders")
public class SalesOrderEntity {

    @Id
    @Column(name = "order_no", nullable = false, length = 64)
    private String orderNo;

    @Column(name = "customer_code", nullable = false, length = 64)
    private String customerCode;

    @Column(name = "salesperson", nullable = false, length = 64)
    private String salesperson;

    @Column(name = "order_date")
    private LocalDate orderDate;

    @Column(name = "delivery_due_date")
    private LocalDate deliveryDueDate;

    @Column(name = "order_weight_kg", precision = 18, scale = 2)
    private BigDecimal orderWeightKg;

    @Column(name = "order_amount", precision = 18, scale = 2)
    private BigDecimal orderAmount;

    @Column(name = "remark", length = 255)
    private String remark;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private SalesOrder.Status status;

    @Convert(converter = SalesOrderLineListJsonConverter.class)
    @Column(name = "lines_json", nullable = false, columnDefinition = "longtext")
    private List<SalesOrder.Line> lines;

    @Convert(converter = DeliveredQuantitiesJsonConverter.class)
    @Column(name = "delivered_quantities_json", nullable = false, columnDefinition = "longtext")
    private Map<String, BigDecimal> deliveredQuantities;

    @Column(name = "actual_delivery_date")
    private LocalDate actualDeliveryDate;

    @Column(name = "planned_by", length = 64)
    private String plannedBy;

    @Column(name = "planning_note", length = 255)
    private String planningNote;

    @Column(name = "planned_at")
    private LocalDateTime plannedAt;

    protected SalesOrderEntity() {
    }

    static SalesOrderEntity fromDomain(SalesOrder salesOrder) {
        SalesOrderEntity entity = new SalesOrderEntity();
        entity.orderNo = salesOrder.orderNo();
        entity.customerCode = salesOrder.customerCode();
        entity.salesperson = salesOrder.salesperson();
        entity.orderDate = salesOrder.orderDate();
        entity.deliveryDueDate = salesOrder.deliveryDueDate();
        entity.orderWeightKg = salesOrder.orderWeightKg();
        entity.orderAmount = salesOrder.orderAmount();
        entity.remark = salesOrder.remark();
        entity.status = salesOrder.status();
        entity.lines = salesOrder.lines();
        entity.deliveredQuantities = salesOrder.deliveredQuantities();
        entity.actualDeliveryDate = salesOrder.actualDeliveryDate();
        entity.plannedBy = salesOrder.plannedBy();
        entity.planningNote = salesOrder.planningNote();
        entity.plannedAt = salesOrder.plannedAt();
        return entity;
    }

    public SalesOrder toDomain() {
        return SalesOrder.restore(
                orderNo,
                orderDate,
                customerCode,
                salesperson,
                deliveryDueDate,
                orderWeightKg,
                orderAmount,
                remark,
                lines == null ? List.of() : lines,
                deliveredQuantities == null ? Map.of() : deliveredQuantities,
                status,
                actualDeliveryDate,
                plannedBy,
                planningNote,
                plannedAt);
    }
}
