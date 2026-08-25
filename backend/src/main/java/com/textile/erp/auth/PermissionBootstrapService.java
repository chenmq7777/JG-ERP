package com.textile.erp.auth;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class PermissionBootstrapService implements ApplicationRunner {

    private final AuthRoleRepository authRoles;
    private final PermissionRepository permissions;
    private final RolePermissionRepository rolePermissions;

    public PermissionBootstrapService(
            AuthRoleRepository authRoles,
            PermissionRepository permissions,
            RolePermissionRepository rolePermissions) {
        this.authRoles = authRoles;
        this.permissions = permissions;
        this.rolePermissions = rolePermissions;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        bootstrapPermissions();
        bootstrapRolePermissions();
    }

    private void bootstrapPermissions() {
        for (BuiltInPermissionCatalog.BuiltInPermission permission : BuiltInPermissionCatalog.permissions()) {
            if (permissions.existsByCode(permission.code())) {
                continue;
            }
            try {
                permissions.saveAndFlush(permission.toEntity(LocalDateTime.now()));
            } catch (DataIntegrityViolationException ex) {
                if (!permissions.existsByCode(permission.code())) {
                    throw ex;
                }
            }
        }
    }

    private void bootstrapRolePermissions() {
        Set<String> existingRoleCodes = authRoles.findAllByRoleCodeIn(BuiltInPermissionCatalog.roleCodes()).stream()
                .map(AuthRoleEntity::getRoleCode)
                .collect(Collectors.toSet());

        for (Map.Entry<String, Set<String>> entry : BuiltInPermissionCatalog.rolePermissions().entrySet()) {
            if (!existingRoleCodes.contains(entry.getKey())) {
                continue;
            }
            for (String permissionCode : entry.getValue()) {
                if (!rolePermissions.existsByRoleCodeAndPermissionCode(entry.getKey(), permissionCode)) {
                    try {
                        rolePermissions.saveAndFlush(RolePermissionEntity.of(entry.getKey(), permissionCode));
                    } catch (DataIntegrityViolationException ex) {
                        if (!rolePermissions.existsByRoleCodeAndPermissionCode(entry.getKey(), permissionCode)) {
                            throw ex;
                        }
                    }
                }
            }
        }
    }
}
