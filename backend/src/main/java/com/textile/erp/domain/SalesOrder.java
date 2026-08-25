package com.textile.erp.domain;

import com.textile.erp.shared.DecimalSupport;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class SalesOrder {

    public record Item(
            String styleNo,
            String fabricType,
            String yarnSpec,
            String process,
            String productName,
            List<Color> colors) {

        public Item {
            styleNo = styleNo == null ? "" : styleNo;
            fabricType = fabricType == null ? "" : fabricType;
            yarnSpec = yarnSpec == null ? "" : yarnSpec;
            process = process == null ? "" : process;
            productName = productName == null ? "" : productName;
            colors = colors == null ? List.of() : List.copyOf(colors);
        }
    }

    public record Color(
            String itemCode,
            String colorName,
            String colorCode,
            BigDecimal orderedQty,
            BigDecimal unitPrice,
            BigDecimal dyeingCostTotal) {

        public Color {
            colorName = colorName == null ? "" : colorName;
            colorCode = colorCode == null ? "" : colorCode;
            dyeingCostTotal = dyeingCostTotal == null ? DecimalSupport.zero() : dyeingCostTotal;
        }
    }

    public enum Status {
        DRAFT,
        PLANNED,
        CONFIRMED,
        PARTIALLY_SHIPPED,
        COMPLETED
    }

    private final String orderNo;
    private final LocalDate orderDate;
    private final String customerCode;
    private final String salesperson;
    private final LocalDate deliveryDueDate;
    private final BigDecimal orderWeightKg;
    private final BigDecimal orderAmount;
    private final String remark;
    private final List<Item> items;
    private final Map<String, BigDecimal> deliveredQuantities;
    private LocalDate actualDeliveryDate;
    private String plannedBy;
    private String planningNote;
    private LocalDateTime plannedAt;
    private Status status;

    public SalesOrder(String orderNo, String customerCode, String salesperson, List<Item> items) {
        this(orderNo, LocalDate.now(), customerCode, salesperson, null, "", items);
    }

    public SalesOrder(
            String orderNo,
            LocalDate orderDate,
            String customerCode,
            String salesperson,
            LocalDate deliveryDueDate,
            List<Item> items) {
        this(orderNo, orderDate, customerCode, salesperson, deliveryDueDate, "", items);
    }

    public SalesOrder(
            String orderNo,
            LocalDate orderDate,
            String customerCode,
            String salesperson,
            LocalDate deliveryDueDate,
            String remark,
            List<Item> items) {
        this(orderNo, orderDate, customerCode, salesperson, deliveryDueDate, null, null, remark, items);
    }

    public SalesOrder(
            String orderNo,
            LocalDate orderDate,
            String customerCode,
            String salesperson,
            LocalDate deliveryDueDate,
            BigDecimal orderWeightKg,
            BigDecimal orderAmount,
            String remark,
            List<Item> items) {
        this(
                orderNo,
                orderDate,
                customerCode,
                salesperson,
                deliveryDueDate,
                orderWeightKg,
                orderAmount,
                remark,
                items,
                Map.of(),
                Status.DRAFT,
                null,
                null,
                null,
                null);
    }

    private SalesOrder(
            String orderNo,
            LocalDate orderDate,
            String customerCode,
            String salesperson,
            LocalDate deliveryDueDate,
            BigDecimal orderWeightKg,
            BigDecimal orderAmount,
            String remark,
            List<Item> items,
            Map<String, BigDecimal> deliveredQuantities,
            Status status,
            LocalDate actualDeliveryDate,
            String plannedBy,
            String planningNote,
            LocalDateTime plannedAt) {
        this.orderNo = orderNo;
        this.orderDate = orderDate;
        this.customerCode = customerCode;
        this.salesperson = salesperson;
        this.deliveryDueDate = deliveryDueDate;
        this.orderWeightKg = normalizeOptionalDecimal(orderWeightKg);
        this.orderAmount = normalizeOptionalDecimal(orderAmount);
        this.remark = remark == null ? "" : remark.trim();
        this.items = List.copyOf(items);
        this.deliveredQuantities = new HashMap<>(deliveredQuantities);
        this.status = status;
        this.actualDeliveryDate = actualDeliveryDate;
        this.plannedBy = plannedBy;
        this.planningNote = planningNote;
        this.plannedAt = plannedAt;
    }

    public static SalesOrder restore(
            String orderNo,
            LocalDate orderDate,
            String customerCode,
            String salesperson,
            LocalDate deliveryDueDate,
            BigDecimal orderWeightKg,
            BigDecimal orderAmount,
            String remark,
            List<Item> items,
            Map<String, BigDecimal> deliveredQuantities,
            Status status,
            LocalDate actualDeliveryDate,
            String plannedBy,
            String planningNote,
            LocalDateTime plannedAt) {
        return new SalesOrder(
                orderNo,
                orderDate,
                customerCode,
                salesperson,
                deliveryDueDate,
                orderWeightKg,
                orderAmount,
                remark,
                items,
                deliveredQuantities,
                status,
                actualDeliveryDate,
                plannedBy,
                planningNote,
                plannedAt);
    }

    public String orderNo() {
        return orderNo;
    }

    public LocalDate orderDate() {
        return orderDate;
    }

    public String customerCode() {
        return customerCode;
    }

    public String salesperson() {
        return salesperson;
    }

    public LocalDate deliveryDueDate() {
        return deliveryDueDate;
    }

    public BigDecimal orderWeightKg() {
        return orderWeightKg;
    }

    public BigDecimal orderAmount() {
        return orderAmount;
    }

    public String remark() {
        return remark;
    }

    public List<Item> items() {
        return items;
    }

    public Status status() {
        return status;
    }

    public Map<String, BigDecimal> deliveredQuantities() {
        return Map.copyOf(deliveredQuantities);
    }

    public LocalDate actualDeliveryDate() {
        return actualDeliveryDate;
    }

    public String plannedBy() {
        return plannedBy;
    }

    public String planningNote() {
        return planningNote;
    }

    public LocalDateTime plannedAt() {
        return plannedAt;
    }

    public void markPlanned(String plannedBy, String planningNote, LocalDateTime plannedAt) {
        if (status != Status.DRAFT) {
            throw new IllegalArgumentException("销售订单当前状态不能重复理单确认");
        }
        this.status = Status.PLANNED;
        this.plannedBy = plannedBy;
        this.planningNote = planningNote;
        this.plannedAt = plannedAt;
    }

    public void confirm() {
        this.status = Status.CONFIRMED;
    }

    public void registerDelivery(String itemCode, BigDecimal quantity, LocalDate deliveredAt) {
        BigDecimal delivered = deliveredQuantities.getOrDefault(itemCode, DecimalSupport.zero());
        deliveredQuantities.put(itemCode, DecimalSupport.two(delivered.add(quantity)));
        findColor(itemCode);

        boolean fullyDelivered = items.stream()
                .flatMap(item -> item.colors().stream())
                .allMatch(color -> deliveredQuantities
                        .getOrDefault(color.itemCode(), DecimalSupport.zero())
                        .compareTo(color.orderedQty()) >= 0);
        if (fullyDelivered) {
            this.status = Status.COMPLETED;
            this.actualDeliveryDate = deliveredAt;
            return;
        }
        this.status = Status.PARTIALLY_SHIPPED;
        this.actualDeliveryDate = null;
    }

    public BigDecimal unitPriceOf(String itemCode) {
        return findColor(itemCode).unitPrice();
    }

    private Color findColor(String itemCode) {
        return items.stream()
                .flatMap(item -> item.colors().stream())
                .filter(color -> color.itemCode().equals(itemCode))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("销售订单缺少物料 " + itemCode));
    }

    private BigDecimal normalizeOptionalDecimal(BigDecimal value) {
        return value == null ? null : DecimalSupport.two(value);
    }
}
