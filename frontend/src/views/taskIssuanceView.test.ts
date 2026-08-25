import { describe, expect, it } from "vitest";
import taskIssuanceViewSource from "./TaskIssuanceView.vue?raw";

describe("TaskIssuanceView workflow copy", () => {
  it("任务下达页应展示订单日期和计划交期，方便老板核损耗", () => {
    expect(taskIssuanceViewSource).toContain("下单日期");
    expect(taskIssuanceViewSource).toContain("计划交期");
    expect(taskIssuanceViewSource).toContain("selectedOrder.orderDate");
    expect(taskIssuanceViewSource).toContain("selectedOrder.deliveryDueDate");
  });

  it("任务下达页应先登记老板核损耗，再允许正式下达", () => {
    expect(taskIssuanceViewSource).toContain("登记老板核损耗");
    expect(taskIssuanceViewSource).toContain("必须先登记老板核损耗后才能正式下达");
    expect(taskIssuanceViewSource).toContain("currentLossReview");
    expect(taskIssuanceViewSource).toContain("lossReviewNo");
  });

  it("任务下达页应支持导出加工指示单与投胚明细工作簿", () => {
    expect(taskIssuanceViewSource).toContain("导出加工指示单");
    expect(taskIssuanceViewSource).toContain("exportProductionAssignmentWorkbook");
    expect(taskIssuanceViewSource).toContain("submitAssignmentExport");
  });

  it("任务下达页应支持打印加工指示单与投胚明细", () => {
    expect(taskIssuanceViewSource).toContain("打印加工指示单");
    expect(taskIssuanceViewSource).toContain("fetchProductionAssignmentPrintHtml");
    expect(taskIssuanceViewSource).toContain("submitAssignmentPrint");
    expect(taskIssuanceViewSource).toContain("openPrintWindow");
  });

  it("任务下达页应支持导出颜色库存汇总工作簿", () => {
    expect(taskIssuanceViewSource).toContain("导出颜色库存汇总");
    expect(taskIssuanceViewSource).toContain("exportColorInventorySummaryWorkbook");
    expect(taskIssuanceViewSource).toContain("submitColorSummaryExport");
  });

  it("任务下达页应支持打印颜色库存汇总", () => {
    expect(taskIssuanceViewSource).toContain("打印颜色库存汇总");
    expect(taskIssuanceViewSource).toContain("fetchColorInventorySummaryPrintHtml");
    expect(taskIssuanceViewSource).toContain("submitColorSummaryPrint");
    expect(taskIssuanceViewSource).toContain("openPrintWindow");
  });

  it("任务下达页应支持导出坯布明细工作簿", () => {
    expect(taskIssuanceViewSource).toContain("导出坯布明细");
    expect(taskIssuanceViewSource).toContain("exportGreigeFabricWorkbook");
    expect(taskIssuanceViewSource).toContain("submitGreigeFabricExport");
  });

  it("任务下达页应支持打印坯布明细", () => {
    expect(taskIssuanceViewSource).toContain("打印坯布明细");
    expect(taskIssuanceViewSource).toContain("fetchGreigeFabricPrintHtml");
    expect(taskIssuanceViewSource).toContain("submitGreigeFabricPrint");
    expect(taskIssuanceViewSource).toContain("openPrintWindow");
  });

  it("任务下达页应支持导出原料采购明细工作簿", () => {
    expect(taskIssuanceViewSource).toContain("导出原料采购明细");
    expect(taskIssuanceViewSource).toContain("exportRawMaterialPurchaseWorkbook");
    expect(taskIssuanceViewSource).toContain("submitRawMaterialPurchaseExport");
  });

  it("任务下达页应支持导出老板追踪清单", () => {
    expect(taskIssuanceViewSource).toContain("导出老板追踪清单");
    expect(taskIssuanceViewSource).toContain("exportBossTrackingBoard");
    expect(taskIssuanceViewSource).toContain("boss-task-tracking.csv");
    expect(taskIssuanceViewSource).toContain("text/csv;charset=utf-8");
    expect(taskIssuanceViewSource).toContain("关联任务数");
    expect(taskIssuanceViewSource).toContain("任务状态分布");
    expect(taskIssuanceViewSource).toContain("订单级累计产出");
    expect(taskIssuanceViewSource).toContain("异常提示摘要");
    expect(taskIssuanceViewSource).toContain("关联任务明细摘要");
  });

  it("任务下达页应支持打印老板追踪清单", () => {
    expect(taskIssuanceViewSource).toContain("打印老板追踪清单");
    expect(taskIssuanceViewSource).toContain("printBossTrackingBoard");
    expect(taskIssuanceViewSource).toContain("老板追踪清单");
    expect(taskIssuanceViewSource).toContain("openPrintWindow");
    expect(taskIssuanceViewSource).toContain("buildIssuedAssignmentOrderTaskSummary");
    expect(taskIssuanceViewSource).toContain("getIssuedAssignmentPrimaryTaskLabel(assignment)");
    expect(taskIssuanceViewSource).toContain("getIssuedAssignmentStatusLabel(assignment)");
    expect(taskIssuanceViewSource).toContain("异常提示摘要");
    expect(taskIssuanceViewSource).toContain("关联任务明细摘要");
  });

  it("任务下达页应支持打印原料采购明细", () => {
    expect(taskIssuanceViewSource).toContain("打印原料采购明细");
    expect(taskIssuanceViewSource).toContain("fetchRawMaterialPurchasePrintHtml");
    expect(taskIssuanceViewSource).toContain("submitRawMaterialPurchasePrint");
    expect(taskIssuanceViewSource).toContain("openPrintWindow");
  });

  it("任务下达页应支持选中已下达记录并回看下达详情", () => {
    expect(taskIssuanceViewSource).toContain("下达详情");
    expect(taskIssuanceViewSource).toContain("selectedIssuedAssignmentNo");
    expect(taskIssuanceViewSource).toContain("selectedIssuedAssignment");
    expect(taskIssuanceViewSource).toContain("selectIssuedAssignment");
  });

  it("任务下达页应把下达详情展示成正式留档视图", () => {
    expect(taskIssuanceViewSource).toContain("下达单据留档");
    expect(taskIssuanceViewSource).toContain("issued-assignment-sheet");
    expect(taskIssuanceViewSource).toContain("issued-assignment-summary");
    expect(taskIssuanceViewSource).toContain("加工指示单号");
    expect(taskIssuanceViewSource).toContain("投胚明细号");
    expect(taskIssuanceViewSource).toContain("下达备注");
  });

  it("任务下达页应支持在已下达详情中重开单据打印与导出入口", () => {
    expect(taskIssuanceViewSource).toContain("重打加工指示单");
    expect(taskIssuanceViewSource).toContain("重导加工指示单");
    expect(taskIssuanceViewSource).toContain("重打颜色库存汇总");
    expect(taskIssuanceViewSource).toContain("重导颜色库存汇总");
    expect(taskIssuanceViewSource).toContain("重打坯布明细");
    expect(taskIssuanceViewSource).toContain("重导坯布明细");
    expect(taskIssuanceViewSource).toContain("重打原料采购明细");
    expect(taskIssuanceViewSource).toContain("重导原料采购明细");
  });

  it("任务下达页应在选中已下达记录后复用详情上下文驱动单据重打重导", () => {
    expect(taskIssuanceViewSource).toContain("selectedIssuedAssignment");
    expect(taskIssuanceViewSource).toContain("selectIssuedAssignment");
    expect(taskIssuanceViewSource).toContain("selectedOrderNo.value = matchedAssignment.salesOrderNo");
    expect(taskIssuanceViewSource).toContain("syncFormsWithSelectedOrder");
  });

  it("任务下达页应把详情区单据操作与下游跳转收束到统一操作区", () => {
    expect(taskIssuanceViewSource).toContain("issued-assignment-actions");
    expect(taskIssuanceViewSource).toContain("issued-assignment-action-group");
    expect(taskIssuanceViewSource).toContain("重打加工指示单");
    expect(taskIssuanceViewSource).toContain("重导加工指示单");
    expect(taskIssuanceViewSource).toContain("去生产跟单");
    expect(taskIssuanceViewSource).toContain("去仓库质检");
    expect(taskIssuanceViewSource).toContain("去理单发货");
    expect(taskIssuanceViewSource).toContain("去财务核销");
  });

  it("任务下达页应支持从已下达详情下钻到财务返工核销", () => {
    expect(taskIssuanceViewSource).toContain("openIssuedAssignmentFinanceTracking");
    expect(taskIssuanceViewSource).toContain("pendingReworkSettlementStatus === 'PENDING'");
    expect(taskIssuanceViewSource).toContain("pendingReworkSettlementStatus === 'IN_PROGRESS'");
    expect(taskIssuanceViewSource).toContain('path: "/finance/pending-rework-candidates"');
    expect(taskIssuanceViewSource).toContain('source: "task-issuance"');
  });

  it("任务下达页应支持展示来自财务返工核销的回跳提示", () => {
    expect(taskIssuanceViewSource).toContain("useRoute");
    expect(taskIssuanceViewSource).toContain("finance-rework");
    expect(taskIssuanceViewSource).toContain("来自财务返工核销");
  });

  it("任务下达页应展示当前订单的待核销返工锁定批次列表", () => {
    expect(taskIssuanceViewSource).toContain("issuedAssignmentPendingReworkLots");
    expect(taskIssuanceViewSource).toContain("待核销返工批次");
    expect(taskIssuanceViewSource).toContain("lot.pendingReworkNo");
    expect(taskIssuanceViewSource).toContain("lot.batchNo");
    expect(taskIssuanceViewSource).toContain("lot.processType");
    expect(taskIssuanceViewSource).toContain("lot.outsourceFactory");
  });

  it("任务下达页应为详情操作区分组提供独立卡片样式", () => {
    expect(taskIssuanceViewSource).toContain(".issued-assignment-action-group");
    expect(taskIssuanceViewSource).toContain("border: 1px solid");
    expect(taskIssuanceViewSource).toContain("border-radius: 12px");
    expect(taskIssuanceViewSource).toContain("padding: 12px 14px");
  });

  it("任务下达页应支持按关键字筛选已下达记录", () => {
    expect(taskIssuanceViewSource).toContain("筛选已下达记录");
    expect(taskIssuanceViewSource).toContain("issuedAssignmentKeyword");
    expect(taskIssuanceViewSource).toContain("filteredIssuedAssignments");
  });

  it("任务下达页的已下达记录应接入独立分页查询", () => {
    expect(taskIssuanceViewSource).toContain("fetchProductionAssignmentIssuedRecordsPage");
    expect(taskIssuanceViewSource).toContain("issuedAssignmentsTotal");
    expect(taskIssuanceViewSource).toContain("issuedAssignmentsCurrentPage");
    expect(taskIssuanceViewSource).toContain("issuedAssignmentsPageSize");
    expect(taskIssuanceViewSource).toContain("el-pagination");
  });

  it("任务下达页的待核损耗订单与已核损耗待下达应接入独立分页查询", () => {
    expect(taskIssuanceViewSource).toContain("fetchProductionAssignmentPendingOrdersPage");
    expect(taskIssuanceViewSource).toContain("pendingLossReviewTotal");
    expect(taskIssuanceViewSource).toContain("pendingLossReviewCurrentPage");
    expect(taskIssuanceViewSource).toContain("pendingLossReviewPageSize");
    expect(taskIssuanceViewSource).toContain("readyToIssueTotal");
    expect(taskIssuanceViewSource).toContain("readyToIssueCurrentPage");
    expect(taskIssuanceViewSource).toContain("readyToIssuePageSize");
    expect(taskIssuanceViewSource).toContain("handlePendingLossReviewCurrentPageChange");
    expect(taskIssuanceViewSource).toContain("handleReadyToIssueCurrentPageChange");
  });

  it("任务下达页的缺口明细应接入独立分页查询", () => {
    expect(taskIssuanceViewSource).toContain("fetchProductionAssignmentDemandsPage");
    expect(taskIssuanceViewSource).toContain("demandsCurrentPage");
    expect(taskIssuanceViewSource).toContain("demandsPageSize");
    expect(taskIssuanceViewSource).toContain("demandsTotal");
    expect(taskIssuanceViewSource).toContain("handleDemandsCurrentPageChange");
    expect(taskIssuanceViewSource).toContain("handleDemandsPageSizeChange");
  });

  it("任务下达页应支持已下达记录高级筛选", () => {
    expect(taskIssuanceViewSource).toContain("issuedAssignmentFilters");
    expect(taskIssuanceViewSource).toContain("跟单员筛选");
    expect(taskIssuanceViewSource).toContain("下达人筛选");
    expect(taskIssuanceViewSource).toContain("仅看当前订单");
    expect(taskIssuanceViewSource).toContain("issuedMerchandiserOptions");
    expect(taskIssuanceViewSource).toContain("issuedByOptions");
  });

  it("任务下达页应在选中已下达记录时联动订单上下文", () => {
    expect(taskIssuanceViewSource).toContain("selectIssuedAssignment");
    expect(taskIssuanceViewSource).toContain("selectedOrderNo.value = matchedAssignment.salesOrderNo");
    expect(taskIssuanceViewSource).toContain("syncFormsWithSelectedOrder");
  });

  it("任务下达页应展示已下达记录关联的生产任务追踪字段", () => {
    expect(taskIssuanceViewSource).toContain("任务号");
    expect(taskIssuanceViewSource).toContain("任务状态");
    expect(taskIssuanceViewSource).toContain("getIssuedAssignmentPrimaryTaskLabel");
    expect(taskIssuanceViewSource).toContain("getIssuedAssignmentStatusLabel");
  });

  it("任务下达页应支持按任务状态继续追踪已下达记录", () => {
    expect(taskIssuanceViewSource).toContain("任务状态筛选");
    expect(taskIssuanceViewSource).toContain("仅看未完工");
    expect(taskIssuanceViewSource).toContain("issuedTaskStatusOptions");
    expect(taskIssuanceViewSource).toContain("issuedAssignmentFilters.taskStatus");
    expect(taskIssuanceViewSource).toContain("issuedAssignmentFilters.onlyActiveTasks");
    expect(taskIssuanceViewSource).toContain("getIssuedAssignmentTaskStatuses");
  });

  it("任务下达页应支持从已下达记录跳转到后续执行环节", () => {
    expect(taskIssuanceViewSource).toContain("useRouter");
    expect(taskIssuanceViewSource).toContain("去生产跟单");
    expect(taskIssuanceViewSource).toContain("去仓库质检");
    expect(taskIssuanceViewSource).toContain("去理单发货");
    expect(taskIssuanceViewSource).toContain('path: "/production/tasks"');
    expect(taskIssuanceViewSource).toContain('path: "/inventory/pending-tasks"');
    expect(taskIssuanceViewSource).toContain('path: "/delivery/pending-orders"');
    expect(taskIssuanceViewSource).toContain("openProductionTracking");
    expect(taskIssuanceViewSource).toContain("openInventoryTracking");
    expect(taskIssuanceViewSource).toContain("orderNo: salesOrderNo");
  });

  it("任务下达页应在页内切换订单和已下达记录后回写 query", () => {
    expect(taskIssuanceViewSource).toContain("selectOrder");
    expect(taskIssuanceViewSource).toContain("selectIssuedAssignment");
    expect(taskIssuanceViewSource).toContain("updateRoutePendingOrdersState");
    expect(taskIssuanceViewSource).toContain("updateRouteIssuedAssignmentsState");
    expect(taskIssuanceViewSource).toContain("assignmentNo: selectedIssuedAssignmentNo.value || undefined");
    expect(taskIssuanceViewSource).toContain("orderNo: selectedOrderNo.value || undefined");
  });

  it("任务下达页应回收已下达记录的后续执行进度摘要", () => {
    expect(taskIssuanceViewSource).toContain("issuedAssignmentExecutionSummary");
    expect(taskIssuanceViewSource).toContain("生产执行");
    expect(taskIssuanceViewSource).toContain("仓库进度");
    expect(taskIssuanceViewSource).toContain("发货进度");
    expect(taskIssuanceViewSource).toContain("fetchProductionWorkbench");
    expect(taskIssuanceViewSource).toContain("fetchInventoryWorkbench");
    expect(taskIssuanceViewSource).toContain("fetchDeliveryWorkbench");
    expect(taskIssuanceViewSource).toContain("Promise.all([");
  });

  it("任务下达页应展示订单级关联任务汇总", () => {
    expect(taskIssuanceViewSource).toContain("issuedAssignmentOrderTaskSummary");
    expect(taskIssuanceViewSource).toContain("关联任务数");
    expect(taskIssuanceViewSource).toContain("任务状态分布");
    expect(taskIssuanceViewSource).toContain("订单级累计产出");
    expect(taskIssuanceViewSource).toContain("关联任务号");
    expect(taskIssuanceViewSource).toContain("复制任务摘要");
    expect(taskIssuanceViewSource).toContain("copyIssuedAssignmentTaskSummary");
    expect(taskIssuanceViewSource).toContain("issuedAssignmentOrderTaskSummary.tasks");
    expect(taskIssuanceViewSource).toContain("openRelatedProductionTracking");
    expect(taskIssuanceViewSource).toContain("openRelatedInventoryTracking");
    expect(taskIssuanceViewSource).toContain("assignment.tasks && assignment.tasks.length > 0");
    expect(taskIssuanceViewSource).toContain("status: task.taskStatus");
    expect(taskIssuanceViewSource).toContain("等${tasks.length}条");
  });

  it("任务下达页应展示当前责任与最近动作", () => {
    expect(taskIssuanceViewSource).toContain("issuedAssignmentOwnership");
    expect(taskIssuanceViewSource).toContain("当前责任");
    expect(taskIssuanceViewSource).toContain("责任说明");
    expect(taskIssuanceViewSource).toContain("最近动作");
    expect(taskIssuanceViewSource).toContain("卡点停留");
    expect(taskIssuanceViewSource).toContain("风险等级");
    expect(taskIssuanceViewSource).toContain("issuedAssignmentRisk");
    expect(taskIssuanceViewSource).toContain("buildIssuedAssignmentRisk");
    expect(taskIssuanceViewSource).toContain("getStallHours");
    expect(taskIssuanceViewSource).toContain("getIssuedAssignmentOwnership");
    expect(taskIssuanceViewSource).toContain("formatStallDuration");
    expect(taskIssuanceViewSource).toContain("pickLatestTimestamp");
    expect(taskIssuanceViewSource).toContain("生产累计产出");
    expect(taskIssuanceViewSource).toContain("已发");
  });

  it("任务下达页应支持按风险等级筛选并显示风险徽标", () => {
    expect(taskIssuanceViewSource).toContain("riskLevel");
    expect(taskIssuanceViewSource).toContain("风险等级");
    expect(taskIssuanceViewSource).toContain("高风险");
    expect(taskIssuanceViewSource).toContain("需催办");
    expect(taskIssuanceViewSource).toContain("risk-pill-danger");
    expect(taskIssuanceViewSource).toContain("risk-pill-warning");
    expect(taskIssuanceViewSource).toContain("risk-pill-info");
    expect(taskIssuanceViewSource).toContain("risk-pill-success");
  });

  it("任务下达页应展示老板视角风险汇总", () => {
    expect(taskIssuanceViewSource).toContain("issuedAssignmentRiskSummary");
    expect(taskIssuanceViewSource).toContain("高风险");
    expect(taskIssuanceViewSource).toContain("需催办");
    expect(taskIssuanceViewSource).toContain("跟进中");
    expect(taskIssuanceViewSource).toContain("已收口");
    expect(taskIssuanceViewSource).toContain("issued-assignment-risk-summary");
    expect(taskIssuanceViewSource).toContain("toggleRiskLevelFilter");
    expect(taskIssuanceViewSource).toContain("is-active-filter");
    expect(taskIssuanceViewSource).toContain("onlyExecutionAlerts = true");
  });

  it("任务下达页应展示已下达记录的流程断点提示", () => {
    expect(taskIssuanceViewSource).toContain("issuedAssignmentExecutionAlerts");
    expect(taskIssuanceViewSource).toContain("待工序上报");
    expect(taskIssuanceViewSource).toContain("待登记质检");
    expect(taskIssuanceViewSource).toContain("待正式入库");
    expect(taskIssuanceViewSource).toContain("待安排发货");
    expect(taskIssuanceViewSource).toContain("流程已收口");
    expect(taskIssuanceViewSource).toContain("parseDecimal");
  });

  it("任务下达页应支持基于现有工作台字段提示异常组合", () => {
    expect(taskIssuanceViewSource).toContain("issuedAssignmentAnomalies");
    expect(taskIssuanceViewSource).toContain("buildIssuedAssignmentAnomalies");
    expect(taskIssuanceViewSource).toContain("多任务订单需复核");
    expect(taskIssuanceViewSource).toContain("下达后长期无上报");
    expect(taskIssuanceViewSource).toContain("生产完成但待质检");
    expect(taskIssuanceViewSource).toContain("生产完成但待入库");
    expect(taskIssuanceViewSource).toContain("已可发但长期未发货");
    expect(taskIssuanceViewSource).toContain("availableBatchLots");
    expect(taskIssuanceViewSource).toContain("availableQty");
  });

  it("任务下达页应支持按流程断点筛选并高亮已下达记录", () => {
    expect(taskIssuanceViewSource).toContain("onlyExecutionAlerts");
    expect(taskIssuanceViewSource).toContain("仅看有流程断点");
    expect(taskIssuanceViewSource).toContain("executionAlertType");
    expect(taskIssuanceViewSource).toContain("流程断点类型");
    expect(taskIssuanceViewSource).toContain("sortMode");
    expect(taskIssuanceViewSource).toContain("排序方式");
    expect(taskIssuanceViewSource).toContain("按流程断点优先级");
    expect(taskIssuanceViewSource).toContain("按下达时间倒序");
    expect(taskIssuanceViewSource).toContain("当前卡点");
    expect(taskIssuanceViewSource).toContain("hasExecutionAlertType");
    expect(taskIssuanceViewSource).toContain("hasExecutionAlerts");
    expect(taskIssuanceViewSource).toContain("getPrimaryExecutionAlertLabel");
    expect(taskIssuanceViewSource).toContain("compareExecutionAlerts");
    expect(taskIssuanceViewSource).toContain("buildIssuedAssignmentExecutionAlerts");
    expect(taskIssuanceViewSource).toContain("has-execution-alerts");
  });

  it("任务下达页二级子路由应控制区块显示，而不是所有菜单共用同一整页", () => {
    expect(taskIssuanceViewSource).toContain('const activeChildPath = computed(() => route.path)');
    expect(taskIssuanceViewSource).toContain("showOverview");
    expect(taskIssuanceViewSource).toContain("showPendingLossReview");
    expect(taskIssuanceViewSource).toContain("showReadyToIssue");
    expect(taskIssuanceViewSource).toContain("showDemands");
    expect(taskIssuanceViewSource).toContain("showIssuedRecords");
    expect(taskIssuanceViewSource).toContain("showAssignmentDetail");
    expect(taskIssuanceViewSource).toContain("showOrderContext");
    expect(taskIssuanceViewSource).toContain("showRegisterLossReview");
    expect(taskIssuanceViewSource).toContain("showCreateAssignment");
  });
});
