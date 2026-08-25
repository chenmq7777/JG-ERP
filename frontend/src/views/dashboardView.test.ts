import { describe, expect, it } from "vitest";
import dashboardViewSource from "./DashboardView.vue?raw";

describe("DashboardView real work items", () => {
  it("首页应消费真实待办和阶段状态，而不是只保留占位提醒", () => {
    expect(dashboardViewSource).toContain("workflowStages");
    expect(dashboardViewSource).toContain("todoItems");
    expect(dashboardViewSource).not.toContain("正式环境应接入待办接口");
  });

  it("首页不应再保留开发态 demo fallback", () => {
    expect(dashboardViewSource).not.toContain("demoSummary");
    expect(dashboardViewSource).not.toContain('"demo"');
    expect(dashboardViewSource).not.toContain("开发示例数据");
  });
});
