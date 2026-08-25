package com.textile.erp;

import com.textile.erp.auth.AuthRoleEntity;
import com.textile.erp.auth.AuthRoleRepository;
import com.textile.erp.auth.BuiltInPermissionCatalog;
import com.textile.erp.auth.PermissionEntity;
import com.textile.erp.auth.PermissionBootstrapService;
import com.textile.erp.auth.PermissionRepository;
import com.textile.erp.auth.PermissionType;
import com.textile.erp.auth.RolePermissionEntity;
import com.textile.erp.auth.RolePermissionRepository;
import com.textile.erp.auth.UserRoleEntity;
import com.textile.erp.auth.UserRoleRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "erp.auth.bootstrap-admin.phone=13900000000",
        "erp.auth.bootstrap-admin.password=Bootstrap123!",
        "erp.auth.bootstrap-admin.display-name=系统引导管理员"
})
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class RbacSchemaIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private AuthRoleRepository authRoleRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private RolePermissionRepository rolePermissionRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private PermissionBootstrapService permissionBootstrapService;

    @Test
    void should_extend_existing_roles_with_standard_metadata() {
        AuthRoleEntity adminRole = authRoleRepository.findByRoleCode("ADMIN")
                .orElseThrow(() -> new AssertionError("应保留 V2 既有 ADMIN 角色"));
        AuthRoleEntity clerkRole = authRoleRepository.findByRoleCode("CLERK")
                .orElseThrow(() -> new AssertionError("应新增理单员角色"));
        AuthRoleEntity bossRole = authRoleRepository.findByRoleCode("BOSS")
                .orElseThrow(() -> new AssertionError("应新增老板角色"));

        assertEquals("系统管理员", adminRole.getRoleName());
        assertEquals("ACTIVE", adminRole.getStatus());
        assertFalse(adminRole.getDescription().isBlank());
        assertTrue(adminRole.isSystem());
        assertTrue(adminRole.isSuperAdminRole());
        assertNotNull(adminRole.getCreatedAt());
        assertNotNull(adminRole.getUpdatedAt());
        assertTrue(authRoleRepository.existsByRoleCode("ADMIN"));

        assertEquals("理单员", clerkRole.getRoleName());
        assertEquals("ACTIVE", clerkRole.getStatus());
        assertFalse(clerkRole.getDescription().isBlank());
        assertTrue(clerkRole.isSystem());
        assertFalse(clerkRole.isSuperAdminRole());

        assertEquals("老板", bossRole.getRoleName());
        assertEquals("ACTIVE", bossRole.getStatus());
        assertFalse(bossRole.getDescription().isBlank());
        assertTrue(bossRole.isSystem());
        assertFalse(bossRole.isSuperAdminRole());
    }

    @Test
    void should_bootstrap_built_in_permissions_and_role_mappings() {
        BuiltInPermissionCatalog.validateCatalog();

        Set<String> requiredPermissionCodes = Set.of(
                "dashboard:menu",
                "dashboard:route",
                "sales-order:menu",
                "sales-order:route",
                "sales-order:create",
                "production-assignment:menu",
                "production-assignment:route",
                "production-assignment:workbench:view",
                "production-assignment:create",
                "production-task:menu",
                "production-task:route",
                "production-task:report-process",
                "inventory:menu",
                "inventory:route",
                "inventory:opening-batch:create",
                "inventory:inbound",
                "delivery:menu",
                "delivery:route",
                "delivery:workbench:view",
                "delivery-order:create",
                "finance:menu",
                "finance:route",
                "finance:expense:approve",
                "finance:workbench:view",
                "finance:payment:create",
                "finance:receipt:create",
                "finance:invoice:create",
                "finance:acceptance:create",
                "finance:rework-settlement:create",
                "finance:profit-share:view",
                "account:menu",
                "account:route",
                "account:user:pending:list",
                "account:user:approve",
                "account:user:reject",
                "account:user:disable",
                "role:menu",
                "role:route",
                "role:list",
                "role:create",
                "role:update",
                "role:assign-permissions",
                "permission:tree:view");
        for (String permissionCode : requiredPermissionCodes) {
            assertTrue(BuiltInPermissionCatalog.permissionCodes().contains(permissionCode), "catalog 缺少任务要求权限: " + permissionCode);
        }
        for (String permissionCode : BuiltInPermissionCatalog.permissionCodes()) {
            assertTrue(permissionRepository.existsByCode(permissionCode), "缺少内置权限: " + permissionCode);
        }

        Optional<PermissionEntity> dashboardMenu = permissionRepository.findByCode("dashboard:menu");
        Optional<PermissionEntity> dashboardRoute = permissionRepository.findByCode("dashboard:route");
        Optional<PermissionEntity> salesOrderCreate = permissionRepository.findByCode("sales-order:create");
        Optional<PermissionEntity> productionAssignmentWorkbench = permissionRepository.findByCode("production-assignment:workbench:view");
        Optional<PermissionEntity> productionAssignmentCreate = permissionRepository.findByCode("production-assignment:create");
        Optional<PermissionEntity> inventoryInbound = permissionRepository.findByCode("inventory:inbound");
        Optional<PermissionEntity> deliveryWorkbench = permissionRepository.findByCode("delivery:workbench:view");
        Optional<PermissionEntity> financeWorkbench = permissionRepository.findByCode("finance:workbench:view");
        Optional<PermissionEntity> assignPermissions = permissionRepository.findByCode("role:assign-permissions");

        assertTrue(dashboardMenu.isPresent());
        assertEquals(PermissionType.MENU, dashboardMenu.get().getPermissionType());
        assertEquals("/", dashboardMenu.get().getRoutePath());
        assertTrue(dashboardRoute.isPresent());
        assertEquals(PermissionType.ROUTE, dashboardRoute.get().getPermissionType());
        assertEquals("/", dashboardRoute.get().getRoutePath());
        assertTrue(salesOrderCreate.isPresent());
        assertEquals(PermissionType.BUTTON, salesOrderCreate.get().getPermissionType());
        assertEquals("/api/sales-orders", salesOrderCreate.get().getApiPattern());
        assertTrue(productionAssignmentWorkbench.isPresent());
        assertEquals(PermissionType.API, productionAssignmentWorkbench.get().getPermissionType());
        assertEquals("/api/production-assignment-workbench", productionAssignmentWorkbench.get().getApiPattern());
        assertTrue(productionAssignmentCreate.isPresent());
        assertEquals(PermissionType.BUTTON, productionAssignmentCreate.get().getPermissionType());
        assertEquals("/api/sales-orders/*/production-assignments", productionAssignmentCreate.get().getApiPattern());
        assertTrue(inventoryInbound.isPresent());
        assertEquals(PermissionType.BUTTON, inventoryInbound.get().getPermissionType());
        assertEquals("/api/production-tasks/*/inbounds", inventoryInbound.get().getApiPattern());
        assertTrue(deliveryWorkbench.isPresent());
        assertEquals(PermissionType.API, deliveryWorkbench.get().getPermissionType());
        assertEquals("/api/delivery-workbench", deliveryWorkbench.get().getApiPattern());
        assertTrue(financeWorkbench.isPresent());
        assertEquals(PermissionType.API, financeWorkbench.get().getPermissionType());
        assertEquals("/api/finance-workbench", financeWorkbench.get().getApiPattern());
        assertTrue(assignPermissions.isPresent());
        assertEquals(PermissionType.BUTTON, assignPermissions.get().getPermissionType());
        assertEquals("PUT", assignPermissions.get().getApiMethod());
        assertEquals("/api/admin/roles/*/permissions", assignPermissions.get().getApiPattern());
        assertTrue(rolePermissionRepository.existsByRoleCodeAndPermissionCode("SALES", "sales-order:create"));
        assertTrue(rolePermissionRepository.existsByRoleCodeAndPermissionCode("MERCHANDISER", "sales-order:menu"));
        assertTrue(rolePermissionRepository.existsByRoleCodeAndPermissionCode("MERCHANDISER", "sales-order:route"));
        assertFalse(rolePermissionRepository.existsByRoleCodeAndPermissionCode("MERCHANDISER", "sales-order:confirm"));
        assertTrue(rolePermissionRepository.existsByRoleCodeAndPermissionCode("MERCHANDISER", "production-task:report-process"));
        assertTrue(rolePermissionRepository.existsByRoleCodeAndPermissionCode("WAREHOUSE", "inventory:inbound"));
        assertFalse(rolePermissionRepository.existsByRoleCodeAndPermissionCode("WAREHOUSE", "delivery-order:create"));
        assertTrue(rolePermissionRepository.existsByRoleCodeAndPermissionCode("CLERK", "delivery:workbench:view"));
        assertTrue(rolePermissionRepository.existsByRoleCodeAndPermissionCode("CLERK", "delivery-order:create"));
        assertTrue(rolePermissionRepository.existsByRoleCodeAndPermissionCode("BOSS", "production-assignment:menu"));
        assertTrue(rolePermissionRepository.existsByRoleCodeAndPermissionCode("BOSS", "production-assignment:route"));
        assertTrue(rolePermissionRepository.existsByRoleCodeAndPermissionCode("BOSS", "production-assignment:workbench:view"));
        assertTrue(rolePermissionRepository.existsByRoleCodeAndPermissionCode("BOSS", "production-assignment:create"));
        assertTrue(rolePermissionRepository.existsByRoleCodeAndPermissionCode("FINANCE", "finance:expense:approve"));
        assertTrue(rolePermissionRepository.existsByRoleCodeAndPermissionCode("FINANCE", "finance:workbench:view"));
        assertTrue(rolePermissionRepository.existsByRoleCodeAndPermissionCode("FINANCE", "finance:payment:create"));
        assertTrue(rolePermissionRepository.existsByRoleCodeAndPermissionCode("FINANCE", "finance:receipt:create"));
        assertTrue(rolePermissionRepository.existsByRoleCodeAndPermissionCode("FINANCE", "finance:invoice:create"));
        assertTrue(rolePermissionRepository.existsByRoleCodeAndPermissionCode("FINANCE", "finance:acceptance:create"));
        assertTrue(rolePermissionRepository.existsByRoleCodeAndPermissionCode("FINANCE", "finance:rework-settlement:create"));
        assertTrue(rolePermissionRepository.existsByRoleCodeAndPermissionCode("FINANCE", "finance:profit-share:view"));

        Set<String> adminPermissionCodes = rolePermissionRepository.findByRoleCode("ADMIN").stream()
                .map(RolePermissionEntity::getPermissionCode)
                .collect(java.util.stream.Collectors.toSet());
        assertEquals(BuiltInPermissionCatalog.permissionCodes().size(), adminPermissionCodes.size());
        for (String permissionCode : BuiltInPermissionCatalog.permissionCodes()) {
            assertTrue(adminPermissionCodes.contains(permissionCode), "ADMIN 缺少权限: " + permissionCode);
        }
    }

    @Test
    void should_bootstrap_permissions_idempotently() throws Exception {
        long permissionCountBefore = permissionRepository.count();
        long rolePermissionCountBefore = rolePermissionRepository.count();

        permissionBootstrapService.run(new DefaultApplicationArguments(new String[0]));

        assertEquals(permissionCountBefore, permissionRepository.count());
        assertEquals(rolePermissionCountBefore, rolePermissionRepository.count());
    }

    @Test
    void should_support_permission_and_role_permission_repositories() {
        permissionRepository.saveAndFlush(PermissionEntity.create(
                "rbac.root",
                "RBAC根节点",
                PermissionType.MENU,
                "rbac",
                null,
                "/system/rbac",
                "RbacRootPage",
                "shield",
                null,
                null,
                1,
                true,
                true,
                true,
                "RBAC根权限",
                "ACTIVE",
                LocalDateTime.now()));

        PermissionEntity permission = PermissionEntity.create(
                "rbac.role.read",
                "查看角色",
                PermissionType.ROUTE,
                "rbac",
                "rbac.root",
                "/system/rbac/roles",
                "RbacRolePage",
                "lock",
                "GET",
                "/api/admin/rbac/roles/**",
                10,
                true,
                true,
                true,
                "读取角色权限模型",
                "ACTIVE",
                LocalDateTime.now());
        permissionRepository.saveAndFlush(permission);

        assertTrue(permissionRepository.existsByCode("rbac.role.read"));
        Optional<PermissionEntity> savedPermission = permissionRepository.findByCode("rbac.role.read");
        assertTrue(savedPermission.isPresent());
        assertEquals(PermissionType.ROUTE, savedPermission.get().getPermissionType());
        assertEquals("rbac", savedPermission.get().getModule());
        assertEquals("rbac.root", savedPermission.get().getParentCode());
        assertEquals("/system/rbac/roles", savedPermission.get().getRoutePath());
        assertEquals("RbacRolePage", savedPermission.get().getComponentKey());
        assertEquals("lock", savedPermission.get().getIcon());
        assertEquals("GET", savedPermission.get().getApiMethod());
        assertEquals("/api/admin/rbac/roles/**", savedPermission.get().getApiPattern());
        assertEquals(10, savedPermission.get().getSort());
        assertTrue(savedPermission.get().isVisible());
        assertTrue(savedPermission.get().isEnabled());
        assertTrue(savedPermission.get().isSystem());

        rolePermissionRepository.saveAndFlush(RolePermissionEntity.of("ADMIN", "rbac.role.read"));
        assertTrue(rolePermissionRepository.existsByRoleCodeAndPermissionCode("ADMIN", "rbac.role.read"));

        assertThrows(
                DataIntegrityViolationException.class,
                () -> permissionRepository.saveAndFlush(PermissionEntity.create(
                        "rbac.role.read",
                        "重复权限编码",
                        PermissionType.BUTTON,
                        "rbac",
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        99,
                        true,
                        true,
                        false,
                        "应命中唯一约束",
                        "ACTIVE",
                        LocalDateTime.now())));

        assertThrows(
                DataIntegrityViolationException.class,
                () -> rolePermissionRepository.saveAndFlush(RolePermissionEntity.of("ADMIN", "rbac.role.read")));

        assertThrows(
                DataIntegrityViolationException.class,
                () -> permissionRepository.saveAndFlush(PermissionEntity.create(
                        "rbac.invalid-child",
                        "非法父节点权限",
                        PermissionType.MENU,
                        "rbac",
                        "rbac.missing",
                        "/system/rbac/invalid",
                        "InvalidPermissionPage",
                        "warning",
                        null,
                        null,
                        100,
                        true,
                        true,
                        false,
                        "应命中父权限外键",
                        "ACTIVE",
                        LocalDateTime.now())));
    }

    @Test
    void should_allow_assigning_user_role_by_string_role_code() {
        jdbcTemplate.update(
                """
                        insert into user_accounts (
                            id, phone, password_hash, display_name, status, approved_at, disabled_at, created_at, last_login_at
                        ) values (?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """,
                1001L,
                "13900000001",
                "hash",
                "测试用户",
                "ACTIVE",
                LocalDateTime.now(),
                null,
                LocalDateTime.now(),
                null);
        userRoleRepository.save(UserRoleEntity.of(1001L, "ADMIN"));

        assertTrue(userRoleRepository.existsByUserIdAndRoleCode(1001L, "ADMIN"));
    }

    @Test
    void should_assign_string_admin_role_to_bootstrap_admin() {
        Long adminUserId = jdbcTemplate.queryForObject(
                "select id from user_accounts where phone = ?",
                Long.class,
                "13900000000");

        assertNotNull(adminUserId);
        assertTrue(userRoleRepository.existsByUserIdAndRoleCode(adminUserId, "ADMIN"));
        assertEquals("ACTIVE", jdbcTemplate.queryForObject(
                "select status from user_accounts where id = ?",
                String.class,
                adminUserId));
    }
}
