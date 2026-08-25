package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.SalesOrder;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "sales_order_items")
public class SalesOrderItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "order_no", nullable = false, length = 64)
    private String orderNo;

    @Column(name = "style_no", nullable = false, length = 64)
    private String styleNo;

    @Column(name = "fabric_type", length = 64)
    private String fabricType;

    @Column(name = "yarn_spec", length = 64)
    private String yarnSpec;

    @Column(name = "process", length = 64)
    private String process;

    @Column(name = "product_name", length = 128)
    private String productName;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    protected SalesOrderItemEntity() {
    }

    public static SalesOrderItemEntity fromDomain(String orderNo, SalesOrder.Item item, int sortOrder) {
        SalesOrderItemEntity entity = new SalesOrderItemEntity();
        entity.orderNo = orderNo;
        entity.styleNo = item.styleNo();
        entity.fabricType = item.fabricType();
        entity.yarnSpec = item.yarnSpec();
        entity.process = item.process();
        entity.productName = item.productName();
        entity.sortOrder = sortOrder;
        return entity;
    }

    public Long id() {
        return id;
    }

    public String styleNo() {
        return styleNo;
    }

    public String fabricType() {
        return fabricType;
    }

    public String yarnSpec() {
        return yarnSpec;
    }

    public String process() {
        return process;
    }

    public String productName() {
        return productName;
    }
}
