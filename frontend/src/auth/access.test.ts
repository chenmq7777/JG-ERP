import { describe, expect, it } from "vitest";
import {
  buildVisibleNavigation,
  canAccessRoute,
  normalizePhone,
  type NavigationItem,
  type RouteAccessContext,
  type RouteRequirement
} from "./access";
import routerSource from "../router/index.ts?raw";

const navItems: NavigationItem[] = [
  { label: "经营总览", to: "/overview", permissionCode: "dashboard:menu" },
  {
    label: "销售订单",
    to: "/sales/overview",
    permissionCode: "sales-order:menu",
    children: [
      { label: "销售总览", to: "/sales/overview", permissionCode: "sales-order:menu" },
      { label: "订单执行列表", to: "/sales/orders", permissionCode: "sales-order:menu" }
    ]
  },
  { label: "任务下达", to: "/task-issuance/overview", permissionCode: "production-assignment:menu" },
  { label: "生产跟单", to: "/production/overview", permissionCode: "production-task:menu" },
  { label: "仓库质检", to: "/inventory/overview", permissionCode: "inventory:menu" },
  { label: "理单发货", to: "/delivery/overview", permissionCode: "delivery:menu" },
  { label: "财务利润", to: "/finance/overview", permissionCode: "finance:menu" },
  { label: "账户审核", to: "/accounts/overview", permissionCode: "account:menu" },
  { label: "角色管理", to: "/roles/overview", permissionCode: "role:menu" }
];

describe("access helpers", () => {
  it("标准化大陆手机号并剔除非数字字符", () => {
    expect(normalizePhone("138-0013-8000")).toBe("13800138000");
    expect(normalizePhone(" 138 0013 8000 ")).toBe("13800138000");
  });

  it("拒绝非法手机号", () => {
    expect(() => normalizePhone("12345")).toThrow("手机号格式不正确");
  });

  it("未登录访问受保护路由时应跳转登录页", () => {
    const requirement: RouteRequirement = { requiresAuth: true, permissionCodes: ["sales-order:route"] };
    const context: RouteAccessContext = {
      isAuthenticated: false,
      isSuperAdmin: false,
      permissions: []
    };

    expect(canAccessRoute(requirement, context)).toEqual({
      allowed: false,
      redirectTo: "/login"
    });
  });

  it("已登录但无角色权限时应跳转无权限页", () => {
    const requirement: RouteRequirement = { requiresAuth: true, permissionCodes: ["finance:route"] };
    const context: RouteAccessContext = {
      isAuthenticated: true,
      isSuperAdmin: false,
      permissions: ["sales-order:route"]
    };

    expect(canAccessRoute(requirement, context)).toEqual({
      allowed: false,
      redirectTo: "/"
    });
  });

  it("超级管理员应看到全部菜单，普通用户只看到有权限菜单", () => {
    expect(
      buildVisibleNavigation(navItems, {
        isSuperAdmin: true,
        permissions: []
      }).map((item) => item.to)
    ).toEqual([
      "/overview",
      "/sales/overview",
      "/task-issuance/overview",
      "/production/overview",
      "/inventory/overview",
      "/delivery/overview",
      "/finance/overview",
      "/accounts/overview",
      "/roles/overview"
    ]);

    expect(
      buildVisibleNavigation(navItems, {
        isSuperAdmin: false,
        permissions: [
          "dashboard:menu",
          "sales-order:menu",
          "production-assignment:menu",
          "delivery:menu",
          "role:menu"
        ]
      }).map((item) => item.to)
    ).toEqual([
      "/overview",
      "/sales/overview",
      "/task-issuance/overview",
      "/delivery/overview",
      "/roles/overview"
    ]);
  });

  it("拥有任一路由权限即可访问路由", () => {
    const requirement: RouteRequirement = {
      requiresAuth: true,
      permissionCodes: ["role:route", "account:route"]
    };
    const context: RouteAccessContext = {
      isAuthenticated: true,
      isSuperAdmin: false,
      permissions: ["account:route"]
    };

    expect(canAccessRoute(requirement, context)).toEqual({
      allowed: true
    });
  });

  it("任务下达人拥有任务下达路由权限时可访问任务下达工作台", () => {
    const requirement: RouteRequirement = {
      requiresAuth: true,
      permissionCodes: ["production-assignment:route"]
    };
    const context: RouteAccessContext = {
      isAuthenticated: true,
      isSuperAdmin: false,
      permissions: ["production-assignment:route"]
    };

    expect(canAccessRoute(requirement, context)).toEqual({
      allowed: true
    });
  });

  it("理单员拥有发货路由权限时可访问发货工作台", () => {
    const requirement: RouteRequirement = {
      requiresAuth: true,
      permissionCodes: ["delivery:route"]
    };
    const context: RouteAccessContext = {
      isAuthenticated: true,
      isSuperAdmin: false,
      permissions: ["delivery:route"]
    };

    expect(canAccessRoute(requirement, context)).toEqual({
      allowed: true
    });
  });

  it("路由表应注册理单发货页面及其权限元数据", () => {
    expect(routerSource).toContain('path: "/delivery"');
    expect(routerSource).toContain('redirect: "/delivery/overview"');
    expect(routerSource).toContain('path: "delivery-orders"');
    expect(routerSource).toContain('authenticatedMeta("理单发货", ["delivery:route"], "delivery")');
  });

  it("路由表应注册任务下达页面及其权限元数据", () => {
    expect(routerSource).toContain('path: "/task-issuance"');
    expect(routerSource).toContain('redirect: "/task-issuance/overview"');
    expect(routerSource).toContain('path: "issued-records"');
    expect(routerSource).toContain(
      'authenticatedMeta("任务下达", ["production-assignment:route"], "task-issuance")'
    );
  });
});
