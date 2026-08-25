package com.textile.erp.auth;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolePermissionRepository extends JpaRepository<RolePermissionEntity, Long> {

    List<RolePermissionEntity> findByRoleCode(String roleCode);

    boolean existsByRoleCodeAndPermissionCode(String roleCode, String permissionCode);

    void deleteByRoleCode(String roleCode);
}
