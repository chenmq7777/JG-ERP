package com.textile.erp.auth;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class BuiltInPermissionCatalog {

    private static final List<BuiltInPermission> PERMISSIONS = List.of(
            BuiltInPermission.menu("dashboard:menu", "工作台菜单", "dashboard", null, "/", "DashboardPage", "dashboard", 10, "工作台菜单"),
            BuiltInPermission.route("dashboard:route", "工作台路由", "dashboard", "dashboard:menu", "/", "DashboardPage", 11, "工作台访问权限"),

            BuiltInPermission.menu("sales-order:menu", "销售单菜单", "sales-order", null, "/sales", "SalesOrderPage", "shopping-cart", 20, "销售单菜单"),
            BuiltInPermission.route("sales-order:route", "销售单路由", "sales-order", "sales-order:menu", "/sales", "SalesOrderPage", 21, "销售单访问权限"),
            BuiltInPermission.button("sales-order:create", "创建销售单", "sales-order", "sales-order:route", "POST", "/api/sales-orders", 22, "创建销售单"),

            BuiltInPermission.menu("production-assignment:menu", "任务下达菜单", "production-assignment", null, "/task-issuance", "TaskIssuancePage", "clipboard", 24, "老板任务下达菜单"),
            BuiltInPermission.route("production-assignment:route", "任务下达路由", "production-assignment", "production-assignment:menu", "/task-issuance", "TaskIssuancePage", 25, "任务下达访问权限"),
            BuiltInPermission.api("production-assignment:workbench:view", "查看任务下达工作台", "production-assignment", "production-assignment:route", "GET", "/api/production-assignment-workbench", 26, "查看任务下达工作台"),
            BuiltInPermission.button("production-assignment:create", "下达生产任务", "production-assignment", "production-assignment:route", "POST", "/api/sales-orders/*/production-assignments", 27, "下达生产任务"),

            BuiltInPermission.menu("production-task:menu", "生产任务菜单", "production-task", null, "/production", "ProductionTaskPage", "factory", 30, "生产任务菜单"),
            BuiltInPermission.route("production-task:route", "生产任务路由", "production-task", "production-task:menu", "/production", "ProductionTaskPage", 31, "生产任务访问权限"),
            BuiltInPermission.button("production-task:report-process", "上报生产进度", "production-task", "production-task:route", "POST", "/api/production-tasks/*/process-reports", 32, "上报生产进度"),

            BuiltInPermission.menu("inventory:menu", "库存菜单", "inventory", null, "/inventory", "InventoryPage", "boxes", 40, "库存菜单"),
            BuiltInPermission.route("inventory:route", "库存路由", "inventory", "inventory:menu", "/inventory", "InventoryPage", 41, "库存访问权限"),
            BuiltInPermission.button("inventory:opening-batch:create", "创建期初批次", "inventory", "inventory:route", "POST", "/api/inventory/opening-batches", 42, "创建期初批次"),
            BuiltInPermission.button("inventory:inbound", "库存入库", "inventory", "inventory:route", "POST", "/api/production-tasks/*/inbounds", 43, "库存入库"),
            BuiltInPermission.menu("delivery:menu", "发货菜单", "delivery", null, "/delivery", "DeliveryPage", "van", 45, "发货菜单"),
            BuiltInPermission.route("delivery:route", "发货路由", "delivery", "delivery:menu", "/delivery", "DeliveryPage", 46, "发货访问权限"),
            BuiltInPermission.api("delivery:workbench:view", "查看发货工作台", "delivery", "delivery:route", "GET", "/api/delivery-workbench", 47, "查看发货工作台"),
            BuiltInPermission.button("delivery-order:create", "创建发货单", "delivery", "delivery:route", "POST", "/api/delivery-orders", 48, "创建发货单"),

            BuiltInPermission.menu("finance:menu", "财务菜单", "finance", null, "/finance", "FinancePage", "wallet", 50, "财务菜单"),
            BuiltInPermission.route("finance:route", "财务路由", "finance", "finance:menu", "/finance", "FinancePage", 51, "财务访问权限"),
            BuiltInPermission.button("finance:expense:approve", "审批费用单", "finance", "finance:route", "POST", "/api/production-tasks/*/expenses", 52, "审批费用单"),
            BuiltInPermission.api("finance:profit-share:view", "查看分成利润", "finance", "finance:route", "GET", "/api/reports/profit-share/*", 53, "查看分成利润"),
            BuiltInPermission.api("finance:workbench:view", "查看财务工作台", "finance", "finance:route", "GET", "/api/finance-workbench", 54, "查看财务工作台"),
            BuiltInPermission.button("finance:payment:create", "登记付款", "finance", "finance:route", "POST", "/api/finance/payments", 55, "登记付款"),
            BuiltInPermission.button("finance:invoice-receipt:create", "登记收票", "finance", "finance:route", "POST", "/api/finance/invoice-receipts", 56, "登记收票"),
            BuiltInPermission.button("finance:receipt:create", "登记收款", "finance", "finance:route", "POST", "/api/finance/receipts", 57, "登记收款"),
            BuiltInPermission.button("finance:invoice:create", "登记开票", "finance", "finance:route", "POST", "/api/finance/invoices", 58, "登记开票"),
            BuiltInPermission.button("finance:acceptance:create", "登记承兑", "finance", "finance:route", "POST", "/api/finance/acceptances", 59, "登记承兑"),
            BuiltInPermission.button("finance:rework-settlement:create", "登记返工核销", "finance", "finance:route", "POST", "/api/finance/rework-settlements", 60, "登记返工核销"),

            BuiltInPermission.menu("account:menu", "账号菜单", "account", null, "/accounts", "AccountPage", "users", 60, "账号菜单"),
            BuiltInPermission.route("account:route", "账号路由", "account", "account:menu", "/accounts", "AccountPage", 61, "账号访问权限"),
            BuiltInPermission.api("account:user:pending:list", "查看待审批用户", "account", "account:route", "GET", "/api/admin/users/pending", 62, "查看待审批用户"),
            BuiltInPermission.button("account:user:approve", "审批用户", "account", "account:route", "POST", "/api/admin/users/*/approve", 63, "审批用户"),
            BuiltInPermission.button("account:user:reject", "驳回用户", "account", "account:route", "POST", "/api/admin/users/*/reject", 64, "驳回用户"),
            BuiltInPermission.button("account:user:disable", "停用用户", "account", "account:route", "POST", "/api/admin/users/*/disable", 65, "停用用户"),
            BuiltInPermission.api("account:user:list", "查看已管理账号", "account", "account:route", "GET", "/api/admin/users", 66, "查看已管理账号"),
            BuiltInPermission.button("account:user:update", "更新账号角色", "account", "account:route", "PUT", "/api/admin/users/*/assignment", 67, "更新账号角色"),
            BuiltInPermission.button("account:user:enable", "启用用户", "account", "account:route", "POST", "/api/admin/users/*/enable", 68, "启用用户"),

            BuiltInPermission.menu("role:menu", "角色菜单", "role", "account:menu", "/roles", "RolePage", "shield", 70, "角色菜单"),
            BuiltInPermission.route("role:route", "角色路由", "role", "role:menu", "/roles", "RolePage", 71, "角色访问权限"),
            BuiltInPermission.api("role:list", "查看角色列表", "role", "role:route", "GET", "/api/admin/roles", 72, "查看角色列表"),
            BuiltInPermission.button("role:create", "创建角色", "role", "role:route", "POST", "/api/admin/roles", 73, "创建角色"),
            BuiltInPermission.button("role:update", "更新角色", "role", "role:route", "PUT", "/api/admin/roles/*", 74, "更新角色"),
            BuiltInPermission.button("role:assign-permissions", "分配角色权限", "role", "role:route", "PUT", "/api/admin/roles/*/permissions", 75, "分配角色权限"),
            BuiltInPermission.button("role:delete", "删除角色", "role", "role:route", "DELETE", "/api/admin/roles/*", 76, "删除角色"),
            BuiltInPermission.api("permission:tree:view", "查看权限树", "role", "role:route", "GET", "/api/admin/permissions/tree", 77, "查看权限树"));

    private static final Set<String> PERMISSION_CODES = validatePermissions();
    private static final Map<String, Set<String>> ROLE_PERMISSIONS = buildRolePermissions();

    private BuiltInPermissionCatalog() {
    }

    public static List<BuiltInPermission> permissions() {
        return PERMISSIONS;
    }

    public static Set<String> permissionCodes() {
        return PERMISSION_CODES;
    }

    public static Map<String, Set<String>> rolePermissions() {
        return ROLE_PERMISSIONS;
    }

    public static Set<String> roleCodes() {
        return ROLE_PERMISSIONS.keySet();
    }

    public static void validateCatalog() {
        // 通过类初始化触发目录自校验，供启动链路或测试显式调用。
    }

    private static Set<String> validatePermissions() {
        LinkedHashSet<String> knownCodes = new LinkedHashSet<>();
        for (BuiltInPermission permission : PERMISSIONS) {
            if (!knownCodes.add(permission.code())) {
                throw new IllegalStateException("内置权限编码重复: " + permission.code());
            }
            if (permission.parentCode() != null && !knownCodes.contains(permission.parentCode())) {
                throw new IllegalStateException("内置权限父节点未声明或顺序错误: " + permission.code() + " -> " + permission.parentCode());
            }
        }
        return Collections.unmodifiableSet(knownCodes);
    }

    private static Map<String, Set<String>> buildRolePermissions() {
        LinkedHashMap<String, Set<String>> mappings = new LinkedHashMap<>();
        mappings.put("ADMIN", permissionCodes());
        mappings.put("SALES", orderedSetOf(
                "dashboard:menu",
                "dashboard:route",
                "sales-order:menu",
                "sales-order:route",
                "sales-order:create"));
        mappings.put("MERCHANDISER", orderedSetOf(
                "dashboard:menu",
                "dashboard:route",
                "sales-order:menu",
                "sales-order:route",
                "production-task:menu",
                "production-task:route",
                "production-task:report-process"));
        mappings.put("WAREHOUSE", orderedSetOf(
                "dashboard:menu",
                "dashboard:route",
                "inventory:menu",
                "inventory:route",
                "inventory:opening-batch:create",
                "inventory:inbound"));
        mappings.put("CLERK", orderedSetOf(
                "dashboard:menu",
                "dashboard:route",
                "delivery:menu",
                "delivery:route",
                "delivery:workbench:view",
                "delivery-order:create"));
        mappings.put("BOSS", orderedSetOf(
                "dashboard:menu",
                "dashboard:route",
                "production-assignment:menu",
                "production-assignment:route",
                "production-assignment:workbench:view",
                "production-assignment:create"));
        mappings.put("FINANCE", orderedSetOf(
                "dashboard:menu",
                "dashboard:route",
                "finance:menu",
                "finance:route",
                "finance:expense:approve",
                "finance:profit-share:view",
                "finance:workbench:view",
                "finance:payment:create",
                "finance:invoice-receipt:create",
                "finance:receipt:create",
                "finance:invoice:create",
                "finance:acceptance:create",
                "finance:rework-settlement:create"));
        for (Map.Entry<String, Set<String>> entry : mappings.entrySet()) {
            for (String permissionCode : entry.getValue()) {
                if (!PERMISSION_CODES.contains(permissionCode)) {
                    throw new IllegalStateException("角色权限映射引用了未知权限: " + entry.getKey() + " -> " + permissionCode);
                }
            }
        }
        return Collections.unmodifiableMap(mappings);
    }

    private static Set<String> orderedSetOf(String... values) {
        LinkedHashSet<String> items = new LinkedHashSet<>();
        java.util.Collections.addAll(items, values);
        return Collections.unmodifiableSet(items);
    }

    public record BuiltInPermission(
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
            String status) {

        public static BuiltInPermission menu(
                String code,
                String name,
                String module,
                String parentCode,
                String routePath,
                String componentKey,
                String icon,
                Integer sort,
                String description) {
            return new BuiltInPermission(
                    code,
                    name,
                    PermissionType.MENU,
                    module,
                    parentCode,
                    routePath,
                    componentKey,
                    icon,
                    null,
                    null,
                    sort,
                    true,
                    true,
                    true,
                    description,
                    "ACTIVE");
        }

        public static BuiltInPermission route(
                String code,
                String name,
                String module,
                String parentCode,
                String routePath,
                String componentKey,
                Integer sort,
                String description) {
            return new BuiltInPermission(
                    code,
                    name,
                    PermissionType.ROUTE,
                    module,
                    parentCode,
                    routePath,
                    componentKey,
                    null,
                    null,
                    null,
                    sort,
                    false,
                    true,
                    true,
                    description,
                    "ACTIVE");
        }

        public static BuiltInPermission button(
                String code,
                String name,
                String module,
                String parentCode,
                String apiMethod,
                String apiPattern,
                Integer sort,
                String description) {
            return new BuiltInPermission(
                    code,
                    name,
                    PermissionType.BUTTON,
                    module,
                    parentCode,
                    null,
                    null,
                    null,
                    apiMethod,
                    apiPattern,
                    sort,
                    false,
                    true,
                    true,
                    description,
                    "ACTIVE");
        }

        public static BuiltInPermission api(
                String code,
                String name,
                String module,
                String parentCode,
                String apiMethod,
                String apiPattern,
                Integer sort,
                String description) {
            return new BuiltInPermission(
                    code,
                    name,
                    PermissionType.API,
                    module,
                    parentCode,
                    null,
                    null,
                    null,
                    apiMethod,
                    apiPattern,
                    sort,
                    false,
                    true,
                    true,
                    description,
                    "ACTIVE");
        }

        public PermissionEntity toEntity(LocalDateTime now) {
            return PermissionEntity.create(
                    code,
                    name,
                    permissionType,
                    module,
                    parentCode,
                    routePath,
                    componentKey,
                    icon,
                    apiMethod,
                    apiPattern,
                    sort,
                    visible,
                    enabled,
                    system,
                    description,
                    status,
                    now);
        }
    }
}
