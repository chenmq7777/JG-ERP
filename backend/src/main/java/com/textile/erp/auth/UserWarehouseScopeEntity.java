package com.textile.erp.auth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "user_warehouse_scopes")
public class UserWarehouseScopeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "warehouse_code", nullable = false, length = 64)
    private String warehouseCode;

    protected UserWarehouseScopeEntity() {
    }

    static UserWarehouseScopeEntity of(Long userId, String warehouseCode) {
        UserWarehouseScopeEntity entity = new UserWarehouseScopeEntity();
        entity.userId = userId;
        entity.warehouseCode = warehouseCode;
        return entity;
    }

    public String getWarehouseCode() {
        return warehouseCode;
    }
}
