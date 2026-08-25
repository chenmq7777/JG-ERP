import { describe, expect, it } from "vitest";
import {
  flattenNavigationSections,
  flattenNavigationTree,
  findModuleNavigation,
  navigationSections,
  resolvePageMeta
} from "./navigation";

describe("layout navigation", () => {
  it("按分组暴露首页、业务和系统菜单", () => {
    expect(navigationSections.map((section) => section.title)).toEqual([
      "Overview",
      "Business",
      "System"
    ]);
  });

  it("为每个分组暴露稳定的菜单项结构", () => {
    expect(
      navigationSections.map((section) => ({
        title: section.title,
        items: section.items.map((item) => item.to)
      }))
    ).toEqual([
      { title: "Overview", items: ["/overview"] },
      {
        title: "Business",
        items: ["/sales", "/task-issuance", "/production", "/inventory", "/delivery", "/finance"]
      },
      { title: "System", items: ["/accounts", "/roles"] }
    ]);
  });

  it("能把分组扁平化成现有权限过滤所需的菜单数组", () => {
    expect(flattenNavigationSections(navigationSections).map((item) => item.to)).toEqual([
      "/overview",
      "/sales",
      "/task-issuance",
      "/production",
      "/inventory",
      "/delivery",
      "/finance",
      "/accounts",
      "/roles"
    ]);
  });

  it("支持按传入的分组列表扁平化菜单", () => {
    expect(flattenNavigationSections(navigationSections.slice(1, 2)).map((item) => item.to)).toEqual([
      "/sales",
      "/task-issuance",
      "/production",
      "/inventory",
      "/delivery",
      "/finance"
    ]);
  });

  it("为模块暴露完整的二级子导航树", () => {
    const salesModule = findModuleNavigation("/sales/orders");
    expect(salesModule?.label).toBe("销售订单");
    expect(salesModule?.to).toBe("/sales");
    expect(salesModule?.children?.map((child) => child.to)).toEqual([
      "/sales/overview",
      "/sales/orders",
      "/sales/create",
      "/sales/task-collaboration"
    ]);

    const financeModule = findModuleNavigation("/finance/rework-settlements");
    expect(financeModule?.to).toBe("/finance");
    expect(financeModule?.children?.map((child) => child.to)).toContain("/finance/rework-settlements");
    expect(flattenNavigationTree(financeModule?.children ?? []).length).toBeGreaterThanOrEqual(10);
  });

  it("统一解析页面标题、描述与分组眉标", () => {
    expect(resolvePageMeta("/overview").title).toBe("经营总览");
    expect(resolvePageMeta("/sales/orders").description).toBe(
      "查看订单执行列表、客户、数量和状态。"
    );
    expect(resolvePageMeta("/task-issuance/overview").title).toBe("任务下达总览");
    expect(resolvePageMeta("/task-issuance/overview").description).toBe(
      "汇总任务下达工作台指标和待办入口。"
    );
    expect(resolvePageMeta("/delivery/delivery-orders").title).toBe("已建发货单");
    expect(resolvePageMeta("/delivery/overview").description).toBe(
      "汇总理单发货工作台指标和入口。"
    );
    expect(resolvePageMeta("/accounts/overview").eyebrow).toBe("System");
    expect(resolvePageMeta("/roles/roles").title).toBe("角色列表");
  });

  it("为未登记页面保留路由 meta 标题并回退默认描述", () => {
    expect(resolvePageMeta("/custom", { title: "临时页面" })).toEqual({
      title: "临时页面",
      description: "围绕接单、外协、入库、发货、核算的一体化流程",
      eyebrow: "Workspace"
    });
  });

  it("优先使用路由 meta 标题，避免壳层文案与路由配置漂移", () => {
    expect(resolvePageMeta("/sales", { title: "销售订单工作台" }).title).toBe("销售订单工作台");
  });
});
