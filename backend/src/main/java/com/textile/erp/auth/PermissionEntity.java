package com.textile.erp.auth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "permissions")
public class PermissionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, length = 128, unique = true)
    private String code;

    @Column(name = "permission_name", nullable = false, length = 128)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "permission_type", nullable = false, length = 32)
    private PermissionType permissionType;

    @Column(name = "module", nullable = false, length = 64)
    private String module;

    @Column(name = "parent_code", length = 128)
    private String parentCode;

    @Column(name = "route_path", length = 255)
    private String routePath;

    @Column(name = "component_key", length = 128)
    private String componentKey;

    @Column(name = "icon", length = 64)
    private String icon;

    @Column(name = "api_method", length = 16)
    private String apiMethod;

    @Column(name = "api_pattern", length = 255)
    private String apiPattern;

    @Column(name = "sort", nullable = false)
    private Integer sort;

    @Column(name = "visible", nullable = false)
    private boolean visible;

    @Column(name = "enabled", nullable = false)
    private boolean enabled;

    @Column(name = "is_system", nullable = false)
    private boolean system;

    @Column(name = "description", nullable = false, length = 255)
    private String description;

    @Column(name = "status", nullable = false, length = 32)
    private String status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected PermissionEntity() {
    }

    public static PermissionEntity create(
            String code,
            String name,
            PermissionType permissionType,
            String module,
            String parentCode,
            String routePath,
            String componentKey,
            String icon,
            String apiMethod,
            String apiPattern,
            Integer sort,
            boolean visible,
            boolean enabled,
            boolean system,
            String description,
            String status,
            LocalDateTime now) {
        PermissionEntity entity = new PermissionEntity();
        entity.code = code;
        entity.name = name;
        entity.permissionType = permissionType;
        entity.module = module;
        entity.parentCode = parentCode;
        entity.routePath = routePath;
        entity.componentKey = componentKey;
        entity.icon = icon;
        entity.apiMethod = apiMethod;
        entity.apiPattern = apiPattern;
        entity.sort = sort;
        entity.visible = visible;
        entity.enabled = enabled;
        entity.system = system;
        entity.description = description;
        entity.status = status;
        entity.createdAt = now;
        entity.updatedAt = now;
        return entity;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public PermissionType getPermissionType() {
        return permissionType;
    }

    public String getModule() {
        return module;
    }

    public String getParentCode() {
        return parentCode;
    }

    public String getRoutePath() {
        return routePath;
    }

    public String getComponentKey() {
        return componentKey;
    }

    public String getIcon() {
        return icon;
    }

    public String getApiMethod() {
        return apiMethod;
    }

    public String getApiPattern() {
        return apiPattern;
    }

    public Integer getSort() {
        return sort;
    }

    public boolean isVisible() {
        return visible;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public boolean isSystem() {
        return system;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
