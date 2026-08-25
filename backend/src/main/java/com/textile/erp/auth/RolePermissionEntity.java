package com.textile.erp.auth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "role_permissions")
public class RolePermissionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "role_code", nullable = false, length = 32)
    private String roleCode;

    @Column(name = "permission_code", nullable = false, length = 128)
    private String permissionCode;

    protected RolePermissionEntity() {
    }

    public static RolePermissionEntity of(String roleCode, String permissionCode) {
        RolePermissionEntity entity = new RolePermissionEntity();
        entity.roleCode = roleCode;
        entity.permissionCode = permissionCode;
        return entity;
    }

    public Long getId() {
        return id;
    }

    public String getRoleCode() {
        return roleCode;
    }

    public String getPermissionCode() {
        return permissionCode;
    }
}
