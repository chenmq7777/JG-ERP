# Textile-ERP Standard RBAC Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 将当前“固定角色 + 代码硬编码”的权限实现重构为标准 RBAC 轻量版，支持管理员新建角色、自定义分配权限，并用统一 permission 集合驱动后端 API、前端侧边栏、路由和按钮权限。

**Architecture:** 保留现有手机号登录、双 token、审核流和 `user_accounts` 主体，平滑升级现有 `auth_roles` / `user_roles` 物理表为标准 RBAC 的角色载体，新增 `permissions` / `role_permissions` 形成完整权限模型。前端不做全动态菜单配置，改为“代码预置资源 + 后端返回 permission 集合 + 前端按 permission 驱动展示”的轻量方案。

**Tech Stack:** Spring Boot 3.3、Spring Security、Spring Data JPA、Flyway、H2/MySQL、Vue 3、Pinia、Vue Router、Axios、Vitest

**Implementation note:** 当前工作区不是 Git 仓库，以下“提交”步骤统一替换为“检查点记录”，通过运行验证命令和列出关键符号确认阶段完成，而不是执行 `git commit`。

---

## File Structure

### Backend

**Create**

- `backend/src/main/resources/db/migration/V3__extend_standard_rbac.sql`
- `backend/src/main/java/com/textile/erp/auth/PermissionType.java`
- `backend/src/main/java/com/textile/erp/auth/PermissionEntity.java`
- `backend/src/main/java/com/textile/erp/auth/PermissionRepository.java`
- `backend/src/main/java/com/textile/erp/auth/RolePermissionEntity.java`
- `backend/src/main/java/com/textile/erp/auth/RolePermissionRepository.java`
- `backend/src/main/java/com/textile/erp/auth/BuiltInPermissionCatalog.java`
- `backend/src/main/java/com/textile/erp/auth/PermissionBootstrapService.java`
- `backend/src/main/java/com/textile/erp/auth/RoleAdminController.java`
- `backend/src/main/java/com/textile/erp/auth/RoleAdminService.java`
- `backend/src/test/java/com/textile/erp/RbacSchemaIntegrationTest.java`
- `backend/src/test/java/com/textile/erp/RbacAdminApiIntegrationTest.java`
- `backend/src/test/java/com/textile/erp/PermissionAuthorizationIntegrationTest.java`

**Modify**

- `backend/src/main/java/com/textile/erp/auth/AuthRoleEntity.java`
- `backend/src/main/java/com/textile/erp/auth/AuthRoleRepository.java`
- `backend/src/main/java/com/textile/erp/auth/UserRoleEntity.java`
- `backend/src/main/java/com/textile/erp/auth/UserRoleRepository.java`
- `backend/src/main/java/com/textile/erp/auth/AuthViews.java`
- `backend/src/main/java/com/textile/erp/auth/AuthenticatedUser.java`
- `backend/src/main/java/com/textile/erp/auth/AuthService.java`
- `backend/src/main/java/com/textile/erp/auth/BootstrapAdminInitializer.java`
- `backend/src/main/java/com/textile/erp/auth/TokenAuthenticationFilter.java`
- `backend/src/main/java/com/textile/erp/auth/AuthorizationService.java`
- `backend/src/main/java/com/textile/erp/auth/AdminUserController.java`
- `backend/src/main/java/com/textile/erp/auth/AdminUserService.java`
- `backend/src/main/java/com/textile/erp/api/WorkflowController.java`
- `backend/src/test/java/com/textile/erp/AuthApiIntegrationTest.java`

### Frontend

**Create**

- `frontend/src/auth/permissions.ts`
- `frontend/src/auth/resources.ts`
- `frontend/src/auth/permissions.test.ts`
- `frontend/src/views/RolesView.vue`

**Modify**

- `frontend/src/auth/types.ts`
- `frontend/src/auth/access.ts`
- `frontend/src/auth/access.test.ts`
- `frontend/src/stores/auth.ts`
- `frontend/src/api/client.ts`
- `frontend/src/router/index.ts`
- `frontend/src/router/route-meta.d.ts`
- `frontend/src/App.vue`
- `frontend/src/views/UserAccountsView.vue`
- `frontend/src/views/AuthView.vue`

---

### Task 1: 升级 RBAC 表结构并建立最小实体层

**Files:**
- Create: `backend/src/main/resources/db/migration/V3__extend_standard_rbac.sql`
- Create: `backend/src/main/java/com/textile/erp/auth/PermissionType.java`
- Create: `backend/src/main/java/com/textile/erp/auth/PermissionEntity.java`
- Create: `backend/src/main/java/com/textile/erp/auth/PermissionRepository.java`
- Create: `backend/src/main/java/com/textile/erp/auth/RolePermissionEntity.java`
- Create: `backend/src/main/java/com/textile/erp/auth/RolePermissionRepository.java`
- Create: `backend/src/test/java/com/textile/erp/RbacSchemaIntegrationTest.java`
- Modify: `backend/src/main/java/com/textile/erp/auth/AuthRoleEntity.java`
- Modify: `backend/src/main/java/com/textile/erp/auth/AuthRoleRepository.java`
- Modify: `backend/src/main/java/com/textile/erp/auth/UserRoleEntity.java`
- Modify: `backend/src/main/java/com/textile/erp/auth/UserRoleRepository.java`

- [ ] **Step 1: 写出失败的 RBAC 表结构集成测试**

```java
package com.textile.erp;

import com.textile.erp.auth.AuthRoleEntity;
import com.textile.erp.auth.AuthRoleRepository;
import com.textile.erp.auth.PermissionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
class RbacSchemaIntegrationTest {

    @Autowired
    private AuthRoleRepository authRoleRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Test
    void should_expose_mutable_role_metadata_columns() {
        AuthRoleEntity admin = authRoleRepository.findById("ADMIN").orElseThrow();
        assertTrue(admin.isSystem());
        assertTrue(admin.isSuperAdminRole());
        assertFalse(admin.getStatus().isBlank());
    }

    @Test
    void should_create_permission_tables() {
        assertTrue(permissionRepository.count() >= 0);
    }
}
```

- [ ] **Step 2: 运行测试，确认当前实现缺少新表/新字段**

Run: `mvn -Dtest=RbacSchemaIntegrationTest test`  
Expected: FAIL，报 `PermissionRepository` 缺失、`auth_roles` 缺少新字段或 Flyway 未创建新表。

- [ ] **Step 3: 编写 V3 迁移并补齐最小实体**

```sql
-- V3__extend_standard_rbac.sql
alter table auth_roles add column status varchar(32) not null default 'ACTIVE';
alter table auth_roles add column description varchar(255) null;
alter table auth_roles add column is_system boolean not null default true;
alter table auth_roles add column is_super_admin_role boolean not null default false;
alter table auth_roles add column created_at timestamp null;
alter table auth_roles add column updated_at timestamp null;

update auth_roles
set is_super_admin_role = case when role_code = 'ADMIN' then true else false end,
    created_at = coalesce(created_at, current_timestamp),
    updated_at = coalesce(updated_at, current_timestamp);

create table if not exists permissions (
    id bigint not null auto_increment primary key,
    code varchar(128) not null,
    name varchar(128) not null,
    type varchar(32) not null,
    module varchar(64) not null,
    parent_code varchar(128) null,
    route_path varchar(255) null,
    component_key varchar(128) null,
    icon varchar(64) null,
    api_method varchar(16) null,
    api_pattern varchar(255) null,
    sort int not null default 0,
    visible boolean not null default true,
    enabled boolean not null default true,
    is_system boolean not null default true,
    created_at timestamp not null,
    updated_at timestamp not null,
    unique key uk_permissions_code (code)
);

create table if not exists role_permissions (
    id bigint not null auto_increment primary key,
    role_code varchar(32) not null,
    permission_code varchar(128) not null,
    unique key uk_role_permissions_role_permission (role_code, permission_code),
    constraint fk_role_permissions_role foreign key (role_code) references auth_roles (role_code),
    constraint fk_role_permissions_permission foreign key (permission_code) references permissions (code)
);
```

```java
public enum PermissionType {
    MENU,
    ROUTE,
    BUTTON,
    API
}
```

```java
@Entity
@Table(name = "permissions")
public class PermissionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, unique = true, length = 128)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 32)
    private PermissionType type;
}
```

```java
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
}
```

```java
@Entity
@Table(name = "auth_roles")
public class AuthRoleEntity {
    @Id
    @Column(name = "role_code", nullable = false, length = 32)
    private String roleCode;

    @Column(name = "role_name", nullable = false, length = 64)
    private String roleName;

    @Column(name = "status", nullable = false, length = 32)
    private String status;

    @Column(name = "is_system", nullable = false)
    private boolean system;

    @Column(name = "is_super_admin_role", nullable = false)
    private boolean superAdminRole;
}
```

- [ ] **Step 4: 再次运行表结构测试**

Run: `mvn -Dtest=RbacSchemaIntegrationTest test`  
Expected: PASS

- [ ] **Step 5: 记录检查点**

Run: `rg -n "class PermissionEntity|class RolePermissionEntity|enum PermissionType" "E:/ERP/textile-erp/backend/src/main/java/com/textile/erp/auth"`  
Expected: 返回 3 个新符号定义，确认最小 RBAC 实体层已落地。

### Task 2: 预置内置 permission 目录并把超级管理员升级为全权限角色

**Files:**
- Create: `backend/src/main/java/com/textile/erp/auth/BuiltInPermissionCatalog.java`
- Create: `backend/src/main/java/com/textile/erp/auth/PermissionBootstrapService.java`
- Modify: `backend/src/main/java/com/textile/erp/auth/BootstrapAdminInitializer.java`
- Modify: `backend/src/main/java/com/textile/erp/auth/AuthRoleRepository.java`
- Create: `backend/src/test/java/com/textile/erp/RbacSchemaIntegrationTest.java`

- [ ] **Step 1: 扩展失败测试，先描述系统必须预置的权限**

```java
@Test
void should_bootstrap_builtin_permissions_and_admin_role_assignments() {
    assertTrue(permissionRepository.existsByCode("dashboard:menu"));
    assertTrue(permissionRepository.existsByCode("sales-order:create"));
    assertTrue(permissionRepository.existsByCode("role:assign-permissions"));
}
```

- [ ] **Step 2: 运行测试，确认当前没有预置权限**

Run: `mvn -Dtest=RbacSchemaIntegrationTest test`  
Expected: FAIL，提示 `existsByCode(...)` 返回 false。

- [ ] **Step 3: 实现权限目录和启动同步**

```java
public final class BuiltInPermissionCatalog {

    private BuiltInPermissionCatalog() {
    }

    public static List<PermissionSeed> all() {
        return List.of(
                PermissionSeed.menu("dashboard:menu", "经营总览菜单", "dashboard", "/", "DashboardView"),
                PermissionSeed.route("dashboard:route", "经营总览路由", "dashboard", "/"),
                PermissionSeed.button("sales-order:create", "新建销售订单", "sales-order"),
                PermissionSeed.api("sales-order:create", "新建销售订单接口", "sales-order", "POST", "/api/sales-orders"),
                PermissionSeed.menu("role:menu", "角色管理菜单", "system", "/roles", "RolesView"),
                PermissionSeed.route("role:route", "角色管理路由", "system", "/roles"),
                PermissionSeed.button("role:create", "新建角色", "system"),
                PermissionSeed.button("role:assign-permissions", "分配角色权限", "system")
        );
    }
}
```

```java
@Component
public class PermissionBootstrapService implements ApplicationRunner {

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        for (PermissionSeed seed : BuiltInPermissionCatalog.all()) {
            PermissionEntity entity = permissions.findByCode(seed.code()).orElseGet(PermissionEntity::new);
            entity.apply(seed);
            permissions.save(entity);
        }
    }
}
```

```java
if (!roleCodes.contains("ADMIN")) {
    userRoles.save(UserRoleEntity.of(admin.getId(), "ADMIN"));
}
```

- [ ] **Step 4: 运行测试，确认系统权限会被预置**

Run: `mvn -Dtest=RbacSchemaIntegrationTest test`  
Expected: PASS

- [ ] **Step 5: 记录检查点**

Run: `rg -n "dashboard:menu|role:assign-permissions|class PermissionBootstrapService" "E:/ERP/textile-erp/backend/src/main/java/com/textile/erp/auth"`  
Expected: 返回权限目录和启动同步实现。

### Task 3: 扩展认证返回与当前用户上下文，承载 roles 与 permissions

**Files:**
- Modify: `backend/src/main/java/com/textile/erp/auth/AuthViews.java`
- Modify: `backend/src/main/java/com/textile/erp/auth/AuthenticatedUser.java`
- Modify: `backend/src/main/java/com/textile/erp/auth/AuthService.java`
- Modify: `backend/src/main/java/com/textile/erp/auth/TokenAuthenticationFilter.java`
- Modify: `backend/src/test/java/com/textile/erp/AuthApiIntegrationTest.java`

- [ ] **Step 1: 先写认证回包失败测试，要求返回 permissions 和超级管理员标记**

```java
mockMvc.perform(post("/api/auth/login/password")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
                {
                  "phone": "13900000000",
                  "password": "Admin@123"
                }
                """))
    .andExpect(status().isOk())
    .andExpect(jsonPath("$.user.roles[0].code", is("ADMIN")))
    .andExpect(jsonPath("$.user.permissions").isArray())
    .andExpect(jsonPath("$.user.permissions", hasItem("dashboard:menu")))
    .andExpect(jsonPath("$.user.isSuperAdmin", is(true)));
```

- [ ] **Step 2: 运行现有认证测试，确认当前结构不满足要求**

Run: `mvn -Dtest=AuthApiIntegrationTest test`  
Expected: FAIL，提示 `roles[0].code`、`permissions`、`isSuperAdmin` 不存在。

- [ ] **Step 3: 修改认证视图与 principal 结构**

```java
record RoleSummaryView(String code, String name) {
}

record UserProfileView(
        Long id,
        String phone,
        String displayName,
        String status,
        Set<RoleSummaryView> roles,
        Set<String> permissions,
        Set<String> warehouseCodes,
        boolean isSuperAdmin) {
}
```

```java
public record AuthenticatedUser(
        Long id,
        String phone,
        String displayName,
        AccountStatus status,
        Set<String> roleCodes,
        Set<String> permissionCodes,
        Set<String> warehouseCodes,
        boolean superAdmin) {

    public boolean hasPermission(String code) {
        return superAdmin || permissionCodes.contains(code);
    }
}
```

```java
UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
        authenticatedUser,
        null,
        authenticatedUser.permissionCodes().stream()
                .map(code -> new SimpleGrantedAuthority("PERM_" + code))
                .collect(Collectors.toSet()));
```

- [ ] **Step 4: 运行认证测试，确认返回结构升级成功**

Run: `mvn -Dtest=AuthApiIntegrationTest test`  
Expected: PASS

- [ ] **Step 5: 记录检查点**

Run: `rg -n "permissionCodes|isSuperAdmin|RoleSummaryView" "E:/ERP/textile-erp/backend/src/main/java/com/textile/erp/auth"`  
Expected: 返回新的认证视图与 principal 字段。

### Task 4: 实现角色管理、权限树和用户角色分配后台 API

**Files:**
- Create: `backend/src/main/java/com/textile/erp/auth/RoleAdminService.java`
- Create: `backend/src/main/java/com/textile/erp/auth/RoleAdminController.java`
- Modify: `backend/src/main/java/com/textile/erp/auth/AdminUserController.java`
- Modify: `backend/src/main/java/com/textile/erp/auth/AdminUserService.java`
- Create: `backend/src/test/java/com/textile/erp/RbacAdminApiIntegrationTest.java`

- [ ] **Step 1: 写失败的后台管理 API 测试**

```java
mockMvc.perform(get("/api/admin/roles")
        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
    .andExpect(status().isOk())
    .andExpect(jsonPath("$").isArray());

mockMvc.perform(post("/api/admin/roles")
        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
                {
                  "code": "SALES_MANAGER",
                  "name": "销售主管",
                  "description": "负责销售审批"
                }
                """))
    .andExpect(status().isCreated())
    .andExpect(jsonPath("$.code", is("SALES_MANAGER")));
```

```java
mockMvc.perform(put("/api/admin/roles/SALES_MANAGER/permissions")
        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
                {
                  "permissionCodes": ["dashboard:menu", "sales-order:menu", "sales-order:route", "sales-order:create"]
                }
                """))
    .andExpect(status().isOk());
```

- [ ] **Step 2: 运行后台管理 API 测试，确认接口尚不存在**

Run: `mvn -Dtest=RbacAdminApiIntegrationTest test`  
Expected: FAIL，报 404 或 DTO 不匹配。

- [ ] **Step 3: 实现角色管理和授权服务**

```java
@RestController
@RequestMapping("/api/admin/roles")
public class RoleAdminController {

    @GetMapping
    public List<RoleView> listRoles() { ... }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoleView createRole(@Valid @RequestBody CreateRoleRequest request) { ... }

    @PutMapping("/{roleCode}")
    public RoleView updateRole(@PathVariable String roleCode, @Valid @RequestBody UpdateRoleRequest request) { ... }

    @PutMapping("/{roleCode}/permissions")
    public RolePermissionAssignmentView assignPermissions(
            @PathVariable String roleCode,
            @Valid @RequestBody AssignRolePermissionsRequest request) { ... }
}
```

```java
@GetMapping("/permissions/tree")
public List<PermissionTreeNodeView> listPermissionTree() {
    authorizationService.requirePermission("role:assign-permissions");
    return roleAdminService.listPermissionTree();
}
```

```java
public record ApproveUserRequest(
        @NotBlank String displayName,
        @NotEmpty Set<String> roleCodes,
        Set<String> warehouseCodes) {
}
```

- [ ] **Step 4: 运行后台管理 API 测试**

Run: `mvn -Dtest=RbacAdminApiIntegrationTest test`  
Expected: PASS

- [ ] **Step 5: 记录检查点**

Run: `rg -n "RequestMapping\\(\"/api/admin/roles\"\\)|permissions/tree|roleCodes" "E:/ERP/textile-erp/backend/src/main/java/com/textile/erp/auth"`  
Expected: 返回角色管理、权限树和用户角色分配相关接口。

### Task 5: 将后端业务鉴权从固定角色切换为 permission code

**Files:**
- Modify: `backend/src/main/java/com/textile/erp/auth/AuthorizationService.java`
- Modify: `backend/src/main/java/com/textile/erp/auth/AdminUserController.java`
- Modify: `backend/src/main/java/com/textile/erp/api/WorkflowController.java`
- Create: `backend/src/test/java/com/textile/erp/PermissionAuthorizationIntegrationTest.java`

- [ ] **Step 1: 写失败测试，要求接口按 permission code 放行或拒绝**

```java
mockMvc.perform(post("/api/sales-orders")
        .header(HttpHeaders.AUTHORIZATION, bearer(salesCreateUserToken))
        .contentType(MediaType.APPLICATION_JSON)
        .content(validSalesOrderJson))
    .andExpect(status().isCreated());

mockMvc.perform(post("/api/sales-orders")
        .header(HttpHeaders.AUTHORIZATION, bearer(noSalesCreatePermissionToken))
        .contentType(MediaType.APPLICATION_JSON)
        .content(validSalesOrderJson))
    .andExpect(status().isForbidden())
    .andExpect(jsonPath("$.code", is("PERMISSION_DENIED")));
```

- [ ] **Step 2: 运行鉴权测试，确认当前只支持角色判断**

Run: `mvn -Dtest=PermissionAuthorizationIntegrationTest test`  
Expected: FAIL，返回 `ROLE_DENIED` 或因为缺少 permission API 无法构造测试用户。

- [ ] **Step 3: 实现 permission-based 授权服务并替换控制器调用**

```java
public void requirePermission(String permissionCode) {
    AuthenticatedUser user = currentUser();
    if (!user.hasPermission(permissionCode)) {
        throw new ApiException(HttpStatus.FORBIDDEN, "PERMISSION_DENIED", "没有访问该资源的权限");
    }
}

public void requireAnyPermission(String... permissionCodes) {
    for (String permissionCode : permissionCodes) {
        if (currentUser().hasPermission(permissionCode)) {
            return;
        }
    }
    throw new ApiException(HttpStatus.FORBIDDEN, "PERMISSION_DENIED", "没有访问该资源的权限");
}
```

```java
authorizationService.requirePermission("inventory:opening-batch:create");
authorizationService.requirePermission("sales-order:create");
authorizationService.requirePermission("sales-order:confirm");
authorizationService.requirePermission("production-task:report-process");
authorizationService.requirePermission("finance:profit-share:view");
```

- [ ] **Step 4: 运行权限鉴权测试**

Run: `mvn -Dtest=PermissionAuthorizationIntegrationTest test`  
Expected: PASS

- [ ] **Step 5: 记录检查点**

Run: `rg -n "requirePermission\\(\" \"E:/ERP/textile-erp/backend/src/main/java/com/textile/erp"`  
Expected: `WorkflowController` 和后台管理控制器里不再出现新的固定角色硬编码入口。

### Task 6: 调整前端用户态与访问工具，消费 roles + permissions

**Files:**
- Create: `frontend/src/auth/permissions.ts`
- Create: `frontend/src/auth/permissions.test.ts`
- Modify: `frontend/src/auth/types.ts`
- Modify: `frontend/src/stores/auth.ts`
- Modify: `frontend/src/api/client.ts`
- Modify: `frontend/src/auth/access.ts`
- Modify: `frontend/src/auth/access.test.ts`

- [ ] **Step 1: 先写前端权限工具失败测试**

```ts
import { describe, expect, it } from "vitest";
import { hasPermission, hasAnyPermission, buildPermissionSet } from "./permissions";

describe("permissions", () => {
  it("treats super admin as all-permission user", () => {
    expect(hasPermission({ isSuperAdmin: true, permissions: [] }, "sales-order:create")).toBe(true);
  });

  it("builds unique permission sets from backend payload", () => {
    expect(buildPermissionSet(["dashboard:menu", "dashboard:menu", "role:create"])).toEqual([
      "dashboard:menu",
      "role:create"
    ]);
  });
});
```

- [ ] **Step 2: 运行前端测试，确认新工具尚不存在**

Run: `npx vitest run src/auth/permissions.test.ts`  
Expected: FAIL，提示模块或函数不存在。

- [ ] **Step 3: 改造类型和状态结构**

```ts
export interface RoleSummary {
  code: string;
  name: string;
}

export interface UserProfile {
  id: number;
  phone: string;
  displayName: string | null;
  status: AccountStatus;
  roles: RoleSummary[];
  permissions: string[];
  warehouseCodes: string[];
  isSuperAdmin: boolean;
}
```

```ts
export function hasPermission(
  context: { isSuperAdmin: boolean; permissions: string[] },
  permissionCode: string
) {
  return context.isSuperAdmin || context.permissions.includes(permissionCode);
}
```

```ts
getters: {
  roleCodes: (state) => state.user?.roles.map((role) => role.code) ?? [],
  permissions: (state) => state.user?.permissions ?? [],
  isSuperAdmin: (state) => state.user?.isSuperAdmin ?? false
}
```

- [ ] **Step 4: 运行前端权限工具测试和现有访问测试**

Run: `npx vitest run src/auth/access.test.ts src/auth/permissions.test.ts`  
Expected: PASS

- [ ] **Step 5: 记录检查点**

Run: `rg -n "permissions: string\\[\\]|isSuperAdmin|RoleSummary" "E:/ERP/textile-erp/frontend/src"`  
Expected: 返回新的前端用户态字段和工具函数。

### Task 7: 将前端侧边栏与路由守卫切换为 permission 驱动

**Files:**
- Create: `frontend/src/auth/resources.ts`
- Modify: `frontend/src/router/index.ts`
- Modify: `frontend/src/router/route-meta.d.ts`
- Modify: `frontend/src/App.vue`
- Modify: `frontend/src/auth/access.ts`

- [ ] **Step 1: 写失败测试，要求菜单和路由按 permission 而不是 role 工作**

```ts
import { buildVisibleNavigation, canAccessRoute } from "./access";

it("shows menu when menu permission exists", () => {
  const items = [{ label: "角色管理", to: "/roles", permissionCode: "role:menu" }];
  const result = buildVisibleNavigation(items, { isSuperAdmin: false, permissions: ["role:menu"] });
  expect(result).toHaveLength(1);
});

it("denies route when route permission is missing", () => {
  const result = canAccessRoute(
    { requiresAuth: true, permissionCodes: ["role:route"] },
    { isAuthenticated: true, isSuperAdmin: false, permissions: [] }
  );
  expect(result.allowed).toBe(false);
});
```

- [ ] **Step 2: 运行测试，确认现有 access 工具只支持角色**

Run: `npx vitest run src/auth/access.test.ts`  
Expected: FAIL，提示 `permissionCodes`、`permissionCode` 等结构不存在。

- [ ] **Step 3: 建立前端资源注册表并切换路由元数据**

```ts
export interface NavigationResource {
  label: string;
  to: string;
  permissionCode: string;
}

export const navigationResources: NavigationResource[] = [
  { label: "经营总览", to: "/", permissionCode: "dashboard:menu" },
  { label: "销售订单", to: "/sales", permissionCode: "sales-order:menu" },
  { label: "生产跟单", to: "/production", permissionCode: "production-task:menu" },
  { label: "仓库质检", to: "/inventory", permissionCode: "inventory:menu" },
  { label: "财务利润", to: "/finance", permissionCode: "finance:menu" },
  { label: "账户审核", to: "/accounts", permissionCode: "account:menu" },
  { label: "角色管理", to: "/roles", permissionCode: "role:menu" }
];
```

```ts
routes: [
  {
    path: "/roles",
    component: () => import("../views/RolesView.vue"),
    meta: { requiresAuth: true, permissionCodes: ["role:route"], title: "角色管理" }
  }
]
```

```ts
export interface RouteRequirement {
  requiresAuth: boolean;
  permissionCodes: string[];
}
```

- [ ] **Step 4: 运行前端访问测试**

Run: `npx vitest run src/auth/access.test.ts src/auth/permissions.test.ts`  
Expected: PASS

- [ ] **Step 5: 记录检查点**

Run: `rg -n "permissionCode|permissionCodes|/roles" "E:/ERP/textile-erp/frontend/src"`  
Expected: 返回资源注册表、路由元数据和新的角色管理入口。

### Task 8: 新增角色管理页，并把用户审核页改为动态角色分配

**Files:**
- Create: `frontend/src/views/RolesView.vue`
- Modify: `frontend/src/api/client.ts`
- Modify: `frontend/src/views/UserAccountsView.vue`
- Modify: `frontend/src/views/AuthView.vue`

- [ ] **Step 1: 写失败测试，先锁定角色列表 API 客户端和动态角色选项模型**

```ts
import { describe, expect, it } from "vitest";
import type { RoleSummary } from "../auth/types";

describe("role dto shape", () => {
  it("supports dynamic role option rendering", () => {
    const roles: RoleSummary[] = [{ code: "SALES_MANAGER", name: "销售主管" }];
    expect(roles[0].code).toBe("SALES_MANAGER");
  });
});
```

- [ ] **Step 2: 运行前端测试，确认现有类型不足以支撑动态角色**

Run: `npx vitest run src/auth/permissions.test.ts`  
Expected: FAIL 或需要修改类型导出。

- [ ] **Step 3: 增加角色管理 API 和角色管理页**

```ts
export interface RoleDetail {
  code: string;
  name: string;
  description: string | null;
  status: string;
  isSystem: boolean;
  isSuperAdminRole: boolean;
  permissionCodes: string[];
}

export async function fetchRoles() {
  const { data } = await api.get<RoleDetail[]>("/admin/roles");
  return data;
}

export async function createRole(payload: {
  code: string;
  name: string;
  description: string;
}) {
  const { data } = await api.post<RoleDetail>("/admin/roles", payload);
  return data;
}

export async function assignRolePermissions(roleCode: string, permissionCodes: string[]) {
  const { data } = await api.put<RoleDetail>(`/admin/roles/${roleCode}/permissions`, {
    permissionCodes
  });
  return data;
}
```

```vue
<template>
  <div class="grid">
    <section class="panel">
      <h2>角色管理</h2>
      <el-button @click="openCreateDialog">新建角色</el-button>
      <el-table :data="roles">
        <el-table-column prop="name" label="角色名称" />
        <el-table-column prop="code" label="角色编码" />
        <el-table-column prop="status" label="状态" />
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button @click="openPermissionDrawer(row)">分配权限</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>
```

```ts
const roleOptions = ref<RoleSummary[]>([]);
onMounted(async () => {
  roleOptions.value = await fetchRoles();
});
```

- [ ] **Step 4: 运行前端测试与构建**

Run: `npm test`  
Expected: PASS

Run: `npm run build`  
Expected: PASS

- [ ] **Step 5: 记录检查点**

Run: `rg -n "fetchRoles|assignRolePermissions|RolesView" "E:/ERP/textile-erp/frontend/src"`  
Expected: 返回角色管理页、角色 API 和用户审核页动态角色选项。

### Task 9: 全量回归、联调冒烟与旧角色逻辑清理

**Files:**
- Modify: `backend/src/main/java/com/textile/erp/auth/AuthRole.java`
- Modify: `backend/src/test/java/com/textile/erp/AuthApiIntegrationTest.java`
- Modify: `frontend/src/App.vue`
- Modify: `frontend/src/router/index.ts`
- Test: `backend/src/test/java/com/textile/erp/RbacSchemaIntegrationTest.java`
- Test: `backend/src/test/java/com/textile/erp/RbacAdminApiIntegrationTest.java`
- Test: `backend/src/test/java/com/textile/erp/PermissionAuthorizationIntegrationTest.java`
- Test: `frontend/src/auth/access.test.ts`
- Test: `frontend/src/auth/permissions.test.ts`

- [ ] **Step 1: 清理残留的固定角色硬编码入口**

```java
@Deprecated(forRemoval = true)
public enum AuthRole {
    ADMIN,
    SALES,
    MERCHANDISER,
    WAREHOUSE,
    FINANCE
}
```

```java
// 删除所有新的 AuthRole 依赖，仅保留迁移兼容或测试夹具使用
```

- [ ] **Step 2: 跑后端全量测试**

Run: `mvn test`  
Expected: PASS，至少包括：
- `AuthApiIntegrationTest`
- `RbacSchemaIntegrationTest`
- `RbacAdminApiIntegrationTest`
- `PermissionAuthorizationIntegrationTest`

- [ ] **Step 3: 跑前端全量测试与构建**

Run: `npm test`  
Expected: PASS

Run: `npm run build`  
Expected: PASS

- [ ] **Step 4: 做本地冒烟联调**

Run: `Invoke-WebRequest -Uri "http://localhost:8082/api/auth/login/password" -Method Post -ContentType "application/json" -Body '{"phone":"13900000000","password":"Admin@123"}' -SkipHttpErrorCheck`

Expected: `200`，返回 `roles`、`permissions`、`isSuperAdmin`

Run: `Invoke-WebRequest -Uri "http://localhost:5174/api/auth/me" -Headers @{ Authorization = "Bearer <accessToken>" } -SkipHttpErrorCheck`

Expected: `200`，返回当前用户 permission 集合

- [ ] **Step 5: 记录最终检查点**

Run: `rg -n "requirePermission\\(|permissionCodes|role:menu|sales-order:create" "E:/ERP/textile-erp/backend" "E:/ERP/textile-erp/frontend/src"`  
Expected: 前后端都能搜到统一的 permission 驱动痕迹，且不再新增新的基于固定角色的菜单/路由判断。

---

## Self-Review

### Spec coverage

本计划覆盖了设计文档中的全部核心要求：

1. `user + role + permission + user_role + role_permission`
   - 由 Task 1、Task 2、Task 3 落地
2. 管理员可新建角色并分配 permission
   - 由 Task 4、Task 8 落地
3. 统一 `permission` 表，支持 `MENU / ROUTE / BUTTON / API`
   - 由 Task 1、Task 2、Task 7 落地
4. 前端侧边栏、路由、按钮 permission 驱动
   - 由 Task 6、Task 7、Task 8 落地
5. 后端接口 permission 校验
   - 由 Task 5 落地
6. 保持现有手机号认证闭环
   - 由 Task 3 落地
7. 当前不实现数据权限
   - 整个计划未引入数据权限表或规则

### Placeholder scan

已检查并移除以下风险：

1. 没有 `TBD`、`TODO`、`implement later`
2. 每个任务都给出了明确文件路径
3. 每个测试步骤都给出了实际命令
4. 每个实现步骤都给出了最小代码骨架

### Type consistency

全计划统一使用以下命名：

1. `permissionCodes`
2. `RoleSummary`
3. `isSuperAdmin`
4. `requirePermission(...)`
5. `BuiltInPermissionCatalog`

未在后续任务中改名或混用。
