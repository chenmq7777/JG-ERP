import { describe, expect, it } from "vitest";
import salesOrdersViewSource from "./SalesOrdersView.vue?raw";

describe("SalesOrdersView workflow copy", () => {
  it("销售页不再直接承载老板下达任务动作", () => {
    expect(salesOrdersViewSource).not.toContain("确认订单并生成任务");
    expect(salesOrdersViewSource).not.toContain("buildSalesOrderConfirmationSubmission");
    expect(salesOrdersViewSource).toContain("前往任务下达工作台");
  });

  it("销售页应采集订单日期、交期、产品名、颜色和色号", () => {
    expect(salesOrdersViewSource).toContain("下单日期");
    expect(salesOrdersViewSource).toContain("计划交期");
    expect(salesOrdersViewSource).toContain("订单重量(kg)");
    expect(salesOrdersViewSource).toContain("订单金额");
    expect(salesOrdersViewSource).toContain("订单备注");
    expect(salesOrdersViewSource).toContain("实际交期");
    expect(salesOrdersViewSource).toContain("款式号");
    expect(salesOrdersViewSource).toContain("品名");
    expect(salesOrdersViewSource).toContain("颜色");
    expect(salesOrdersViewSource).toContain("色号");
  });

  it("销售页应提供客户订单总表 Excel 导入入口", () => {
    expect(salesOrdersViewSource).toContain("Excel导入");
    expect(salesOrdersViewSource).toContain("客户订单总表.xlsx");
  });

  it("销售页应提供客户订单总表导出入口", () => {
    expect(salesOrdersViewSource).toContain("导出订单总表");
    expect(salesOrdersViewSource).toContain("exportSalesWorkbenchWorkbook");
    expect(salesOrdersViewSource).toContain("downloadWorkbook");
  });

  it("销售页应切换为后端分页查询并渲染分页控件", () => {
    expect(salesOrdersViewSource).toContain("fetchSalesOrdersPage");
    expect(salesOrdersViewSource).toContain("pageSize");
    expect(salesOrdersViewSource).toContain("currentPage");
    expect(salesOrdersViewSource).toContain("el-pagination");
  });

  it("销售页前往任务下达时应携带当前订单号作为上下文 query", () => {
    expect(salesOrdersViewSource).toContain("selectedPendingAssignmentOrder");
    expect(salesOrdersViewSource).toContain('path: "/task-issuance/order-context"');
    expect(salesOrdersViewSource).toContain("query:");
    expect(salesOrdersViewSource).toContain("orderNo: selectedPendingAssignmentOrder.value?.orderNo");
  });
});
