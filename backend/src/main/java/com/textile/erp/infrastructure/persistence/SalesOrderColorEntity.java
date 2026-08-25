package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.SalesOrder;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "sales_order_colors")
public class SalesOrderColorEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "item_id", nullable = false)
    private Long itemId;

    @Column(name = "item_code", nullable = false, length = 64)
    private String itemCode;

    @Column(name = "color_name", length = 64)
    private String colorName;

    @Column(name = "color_code", length = 64)
    private String colorCode;

    @Column(name = "ordered_qty", nullable = false, precision = 18, scale = 2)
    private BigDecimal orderedQty;

    @Column(name = "unit_price", nullable = false, precision = 18, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "dyeing_cost_total", nullable = false, precision = 18, scale = 2)
    private BigDecimal dyeingCostTotal;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    protected SalesOrderColorEntity() {
    }

    public static SalesOrderColorEntity fromDomain(Long itemId, SalesOrder.Color color, int sortOrder) {
        SalesOrderColorEntity entity = new SalesOrderColorEntity();
        entity.itemId = itemId;
        entity.itemCode = color.itemCode();
        entity.colorName = color.colorName();
        entity.colorCode = color.colorCode();
        entity.orderedQty = color.orderedQty();
        entity.unitPrice = color.unitPrice();
        entity.dyeingCostTotal = color.dyeingCostTotal();
        entity.sortOrder = sortOrder;
        return entity;
    }

    public Long itemId() {
        return itemId;
    }

    public SalesOrder.Color toDomain() {
        return new SalesOrder.Color(itemCode, colorName, colorCode, orderedQty, unitPrice, dyeingCostTotal);
    }
}
