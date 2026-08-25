package com.textile.erp.auth;

import com.textile.erp.api.ApiException;
import com.textile.erp.api.PageResponse;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class RoleAdminService {

    private static final String ACTIVE_STATUS = "ACTIVE";
    private static final Set<String> ALLOWED_ROLE_STATUSES = Set.of("ACTIVE", "DISABLED");

    private final AuthRoleRepository authRoles;
    private final PermissionRepository permissions;
    private final RolePermissionRepository rolePermissions;
    private final UserRoleRepository userRoles;

    @PersistenceContext
    private EntityManager entityManager;

    public RoleAdminService(
            AuthRoleRepository authRoles,
            PermissionRepository permissions,
            RolePermissionRepository rolePermissions,
            UserRoleRepository userRoles) {
        this.authRoles = authRoles;
        this.permissions = permissions;
        this.rolePermissions = rolePermissions;
        this.userRoles = userRoles;
    }

    @Transactional
    public RoleDetailsView createRole(String roleCode, String roleName, String description) {
        String normalizedRoleCode = normalizeRequiredValue(roleCode, "INVALID_ROLE_CODE", "角色编码不能为空");
        String normalizedRoleName = normalizeRequiredValue(roleName, "INVALID_ROLE_NAME", "角色名称不能为空");
        String normalizedDescription = normalizeRequiredValue(description, "INVALID_ROLE_DESCRIPTION", "角色描述不能为空");
        if (authRoles.existsByRoleCode(normalizedRoleCode)) {
            throw new ApiException(HttpStatus.CONFLICT, "ROLE_CODE_CONFLICT", "角色编码已存在");
        }

        LocalDateTime now = LocalDateTime.now();
        entityManager.createNativeQuery("""
                        insert into auth_roles (
                            role_code,
                            role_name,
                            status,
                            description,
                            is_system,
                            is_super_admin_role,
                            created_at,
                            updated_at
                        ) values (?, ?, ?, ?, ?, ?, ?, ?)
                        """)
                .setParameter(1, normalizedRoleCode)
                .setParameter(2, normalizedRoleName)
                .setParameter(3, ACTIVE_STATUS)
                .setParameter(4, normalizedDescription)
                .setParameter(5, false)
                .setParameter(6, false)
                .setParameter(7, Timestamp.valueOf(now))
                .setParameter(8, Timestamp.valueOf(now))
                .executeUpdate();
        return getRole(normalizedRoleCode);
    }

    @Transactional
    public RoleDetailsView updateRole(String roleCode, String roleName, String description, String status) {
        AuthRoleEntity role = getRoleEntity(roleCode);
        if (role.isSystem()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "SYSTEM_ROLE_READ_ONLY", "系统内置角色不支持修改");
        }

        String normalizedRoleName = normalizeRequiredValue(roleName, "INVALID_ROLE_NAME", "角色名称不能为空");
        String normalizedDescription = normalizeRequiredValue(description, "INVALID_ROLE_DESCRIPTION", "角色描述不能为空");
        String normalizedStatus = normalizeStatus(status);
        entityManager.createNativeQuery("""
                        update auth_roles
                           set role_name = ?,
                               description = ?,
                               status = ?,
                               updated_at = ?
                         where role_code = ?
                        """)
                .setParameter(1, normalizedRoleName)
                .setParameter(2, normalizedDescription)
                .setParameter(3, normalizedStatus)
                .setParameter(4, Timestamp.valueOf(LocalDateTime.now()))
                .setParameter(5, role.getRoleCode())
                .executeUpdate();
        return getRole(role.getRoleCode());
    }

    @Transactional
    public void deleteRole(String roleCode) {
        AuthRoleEntity role = getRoleEntity(roleCode);
        assertRoleMutable(role, "系统内置角色不支持删除");
        if (userRoles.existsByRoleCode(role.getRoleCode())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "ROLE_IN_USE", "该角色已分配给用户，请先解绑后再删除");
        }

        rolePermissions.deleteByRoleCode(role.getRoleCode());
        authRoles.delete(role);
    }

    @Transactional
    public RoleDetailsView replaceRolePermissions(String roleCode, Set<String> permissionCodes) {
        AuthRoleEntity role = getRoleEntity(roleCode);
        assertRoleMutable(role, "系统内置角色权限不支持修改");
        LinkedHashSet<String> normalizedPermissionCodes = normalizePermissionCodes(permissionCodes);
        validatePermissionCodes(normalizedPermissionCodes);

        entityManager.createNativeQuery("delete from role_permissions where role_code = ?")
                .setParameter(1, role.getRoleCode())
                .executeUpdate();
        for (String permissionCode : normalizedPermissionCodes) {
            rolePermissions.save(RolePermissionEntity.of(role.getRoleCode(), permissionCode));
        }
        return getRole(role.getRoleCode());
    }

    @Transactional
    public List<RoleDetailsView> listRoles() {
        Map<String, List<String>> permissionCodesByRole = loadPermissionCodesByRole();
        Map<String, Integer> permissionOrder = loadPermissionOrder();
        return authRoles.findAll().stream()
                .sorted(Comparator.comparing(AuthRoleEntity::getCreatedAt).thenComparing(AuthRoleEntity::getRoleCode))
                .map(role -> toRoleDetails(
                        role,
                        permissionCodesByRole.getOrDefault(role.getRoleCode(), List.of()),
                        permissionOrder))
                .toList();
    }

    @Transactional
    public PageResponse<RoleDetailsView> listRolesPage(int page, int size) {
        Map<String, List<String>> permissionCodesByRole = loadPermissionCodesByRole();
        Map<String, Integer> permissionOrder = loadPermissionOrder();
        var pageResult = authRoles.findAllByOrderByCreatedAtAscRoleCodeAsc(PageRequest.of(page - 1, size));
        return new PageResponse<>(
                pageResult.getContent().stream()
                        .map(role -> toRoleDetails(
                                role,
                                permissionCodesByRole.getOrDefault(role.getRoleCode(), List.of()),
                                permissionOrder))
                        .toList(),
                page,
                size,
                pageResult.getTotalElements(),
                pageResult.getTotalPages());
    }

    @Transactional
    public List<PermissionTreeNodeView> getPermissionTree() {
        List<PermissionEntity> permissionEntities = permissions.findAll().stream()
                .sorted(Comparator.comparing(PermissionEntity::getSort).thenComparing(PermissionEntity::getCode))
                .toList();
        Map<String, PermissionTreeNodeView> nodes = new LinkedHashMap<>();
        Map<String, List<PermissionTreeNodeView>> childrenByParent = new LinkedHashMap<>();
        for (PermissionEntity permission : permissionEntities) {
            PermissionTreeNodeView node = new PermissionTreeNodeView(
                    permission.getCode(),
                    permission.getName(),
                    permission.getPermissionType().name(),
                    new ArrayList<>());
            nodes.put(permission.getCode(), node);
            childrenByParent.computeIfAbsent(permission.getParentCode(), key -> new ArrayList<>()).add(node);
        }
        for (PermissionEntity permission : permissionEntities) {
            PermissionTreeNodeView node = nodes.get(permission.getCode());
            node.children().addAll(childrenByParent.getOrDefault(permission.getCode(), List.of()));
        }
        return List.copyOf(childrenByParent.getOrDefault(null, List.of()));
    }

    private RoleDetailsView getRole(String roleCode) {
        Map<String, List<String>> permissionCodesByRole = loadPermissionCodesByRole();
        Map<String, Integer> permissionOrder = loadPermissionOrder();
        return toRoleDetails(
                getRoleEntity(roleCode),
                permissionCodesByRole.getOrDefault(roleCode, List.of()),
                permissionOrder);
    }

    private AuthRoleEntity getRoleEntity(String roleCode) {
        return authRoles.findByRoleCode(roleCode)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ROLE_NOT_FOUND", "角色不存在"));
    }

    private LinkedHashSet<String> normalizePermissionCodes(Set<String> permissionCodes) {
        if (permissionCodes == null) {
            return new LinkedHashSet<>();
        }
        return permissionCodes.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private void validatePermissionCodes(Set<String> permissionCodes) {
        Set<String> existingCodes = permissions.findAll().stream()
                .map(PermissionEntity::getCode)
                .collect(Collectors.toSet());
        List<String> invalidCodes = permissionCodes.stream()
                .filter(code -> !existingCodes.contains(code))
                .sorted()
                .toList();
        if (!invalidCodes.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_PERMISSION_CODES", "存在无效权限编码: " + String.join(", ", invalidCodes));
        }
    }

    private String normalizeRequiredValue(String value, String code, String message) {
        if (value == null || value.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, code, message);
        }
        return value.trim();
    }

    private String normalizeStatus(String status) {
        String normalizedStatus = normalizeRequiredValue(status, "INVALID_ROLE_STATUS", "角色状态不能为空").toUpperCase();
        if (!ALLOWED_ROLE_STATUSES.contains(normalizedStatus)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_ROLE_STATUS", "角色状态无效");
        }
        return normalizedStatus;
    }

    private void assertRoleMutable(AuthRoleEntity role, String message) {
        if (role.isSystem()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "SYSTEM_ROLE_READ_ONLY", message);
        }
    }

    private Map<String, List<String>> loadPermissionCodesByRole() {
        return rolePermissions.findAll().stream()
                .collect(Collectors.groupingBy(
                        RolePermissionEntity::getRoleCode,
                        LinkedHashMap::new,
                        Collectors.mapping(RolePermissionEntity::getPermissionCode, Collectors.toList())));
    }

    private Map<String, Integer> loadPermissionOrder() {
        LinkedHashMap<String, Integer> permissionOrder = new LinkedHashMap<>();
        int index = 0;
        for (PermissionEntity permission : permissions.findAll().stream()
                .sorted(Comparator.comparing(PermissionEntity::getSort).thenComparing(PermissionEntity::getCode))
                .toList()) {
            permissionOrder.put(permission.getCode(), index++);
        }
        return permissionOrder;
    }

    private RoleDetailsView toRoleDetails(
            AuthRoleEntity role,
            List<String> permissionCodes,
            Map<String, Integer> permissionOrder) {
        LinkedHashSet<String> orderedPermissionCodes = permissionCodes.stream()
                .sorted(permissionComparator(permissionOrder))
                .collect(Collectors.toCollection(LinkedHashSet::new));
        return new RoleDetailsView(
                role.getRoleCode(),
                role.getRoleName(),
                role.getDescription(),
                role.getStatus(),
                role.isSystem(),
                role.isSuperAdminRole(),
                orderedPermissionCodes);
    }

    private Comparator<String> permissionComparator(Map<String, Integer> permissionOrder) {
        return (left, right) -> {
            Integer leftOrder = permissionOrder.get(left);
            Integer rightOrder = permissionOrder.get(right);
            if (leftOrder != null && rightOrder != null) {
                return Integer.compare(leftOrder, rightOrder);
            }
            if (leftOrder != null) {
                return -1;
            }
            if (rightOrder != null) {
                return 1;
            }
            return left.compareTo(right);
        };
    }

    public record RoleDetailsView(
            String code,
            String name,
            String description,
            String status,
            boolean isSystem,
            boolean isSuperAdminRole,
            Set<String> permissionCodes) {

        public RoleDetailsView {
            permissionCodes = Collections.unmodifiableSet(new LinkedHashSet<>(permissionCodes));
        }
    }

    public record PermissionTreeNodeView(
            String code,
            String name,
            String type,
            List<PermissionTreeNodeView> children) {
    }
}
