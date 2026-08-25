import { describe, expect, it } from "vitest";
import clientSource from "../api/client.ts?raw";
import viewSource from "./ProductionBoardView.vue?raw";

describe("ProductionBoardView", () => {
  it("展示工序阶段并调用 process-stages 接口", () => {
    expect(clientSource).toContain("fetchProductionTaskProcessStages");
    expect(clientSource).toContain('/production-tasks/${encodeURIComponent(taskNo)}/process-stages');
    expect(viewSource).toContain("工序阶段");
    expect(viewSource).toContain("selectedTaskStages");
    expect(viewSource).toContain("stage.status");
  });

  it("应展示并提交外协工厂与缸号字段", () => {
    expect(clientSource).toContain("outsourceFactory");
    expect(clientSource).toContain("batchNo");
    expect(viewSource).toContain("外协工厂");
    expect(viewSource).toContain("缸号");
    expect(viewSource).toContain("report.outsourceFactory");
    expect(viewSource).toContain("report.batchNo");
  });

  it("应支持按生产任务导出染色工艺单", () => {
    expect(clientSource).toContain("exportDyeingProcessWorkbook");
    expect(clientSource).toContain('/production-tasks/${encodeURIComponent(taskNo)}/dyeing-process-workbook');
    expect(viewSource).toContain("导出染色工艺单");
    expect(viewSource).toContain("submitDyeingWorkbookExport");
  });

  it("应支持按生产任务打印染色工艺单", () => {
    expect(clientSource).toContain("fetchDyeingProcessPrintHtml");
    expect(clientSource).toContain('/production-tasks/${encodeURIComponent(taskNo)}/dyeing-process-print');
    expect(viewSource).toContain("打印染色工艺单");
    expect(viewSource).toContain("submitDyeingWorkbookPrint");
    expect(viewSource).toContain("openPrintWindow");
  });

  it("应支持按生产任务导出染厂出货明细", () => {
    expect(clientSource).toContain("exportDyeingShipmentWorkbook");
    expect(clientSource).toContain('/production-tasks/${encodeURIComponent(taskNo)}/dyeing-shipment-workbook');
    expect(viewSource).toContain("导出染厂出货明细");
    expect(viewSource).toContain("submitDyeingShipmentWorkbookExport");
  });

  it("应支持按生产任务打印染厂出货明细", () => {
    expect(clientSource).toContain("fetchDyeingShipmentPrintHtml");
    expect(clientSource).toContain('/production-tasks/${encodeURIComponent(taskNo)}/dyeing-shipment-print');
    expect(viewSource).toContain("打印染厂出货明细");
    expect(viewSource).toContain("submitDyeingShipmentWorkbookPrint");
    expect(viewSource).toContain("openPrintWindow");
  });

  it("应支持按生产任务导出染厂过程表", () => {
    expect(clientSource).toContain("exportDyeingProcessTrackingWorkbook");
    expect(clientSource).toContain(
      '/production-tasks/${encodeURIComponent(taskNo)}/dyeing-process-tracking-workbook'
    );
    expect(viewSource).toContain("导出染厂过程表");
    expect(viewSource).toContain("submitDyeingProcessTrackingWorkbookExport");
  });

  it("应支持按生产任务打印染厂过程表", () => {
    expect(clientSource).toContain("fetchDyeingProcessTrackingPrintHtml");
    expect(clientSource).toContain(
      '/production-tasks/${encodeURIComponent(taskNo)}/dyeing-process-tracking-print'
    );
    expect(viewSource).toContain("打印染厂过程表");
    expect(viewSource).toContain("submitDyeingProcessTrackingWorkbookPrint");
    expect(viewSource).toContain("openPrintWindow");
  });

  it("应支持按生产任务导出回厂对账单", () => {
    expect(clientSource).toContain("exportDyeingReturnReconciliationWorkbook");
    expect(clientSource).toContain(
      '/production-tasks/${encodeURIComponent(taskNo)}/dyeing-return-reconciliation-workbook'
    );
    expect(viewSource).toContain("导出回厂对账单");
    expect(viewSource).toContain("submitDyeingReturnReconciliationWorkbookExport");
  });

  it("应支持按生产任务打印回厂对账单", () => {
    expect(clientSource).toContain("fetchDyeingReturnReconciliationPrintHtml");
    expect(clientSource).toContain(
      '/production-tasks/${encodeURIComponent(taskNo)}/dyeing-return-reconciliation-print'
    );
    expect(viewSource).toContain("打印回厂对账单");
    expect(viewSource).toContain("submitDyeingReturnReconciliationWorkbookPrint");
    expect(viewSource).toContain("openPrintWindow");
  });

  it("应支持在生产工作台更新回厂对账状态", () => {
    expect(clientSource).toContain("updateProcessReportReconciliationStatus");
    expect(clientSource).toContain(
      '/production-tasks/${encodeURIComponent(taskNo)}/process-reports/${encodeURIComponent(reportNo)}/reconciliation-status'
    );
    expect(clientSource).toContain("reconciliationStatus");
    expect(viewSource).toContain("report.reconciliationStatus");
    expect(viewSource).toContain("markReportReconciled");
    expect(viewSource).toContain("标记已对账");
  });

  it("应支持展示更细回厂对账状态标签", () => {
    expect(viewSource).toContain('case "PARTIALLY_RECONCILED"');
    expect(viewSource).toContain('case "REWORK_IN_PROGRESS"');
    expect(viewSource).toContain('case "PENDING_RECONCILIATION_AFTER_REWORK"');
    expect(viewSource).toContain("部分对账");
    expect(viewSource).toContain("返工中");
    expect(viewSource).toContain("待重对账");
  });

  it("应支持按对账状态和外协工厂筛选工序历史", () => {
    expect(viewSource).toContain("对账状态筛选");
    expect(viewSource).toContain("外协工厂筛选");
    expect(viewSource).toContain("缸号筛选");
    expect(viewSource).toContain("reportFilters");
    expect(viewSource).toContain("filteredTaskReports");
  });

  it("应支持撤销已对账状态", () => {
    expect(viewSource).toContain("撤销对账");
    expect(viewSource).toContain("toggleReportReconciliationStatus");
    expect(viewSource).toContain("reconciliationStatus: nextStatus");
  });

  it("应避免把返工中的记录纳入批量标记已对账", () => {
    expect(viewSource).toContain('report.reconciliationStatus !== "RECONCILED"');
    expect(viewSource).toContain('report.reconciliationStatus !== "PARTIALLY_RECONCILED"');
    expect(viewSource).toContain('report.reconciliationStatus !== "REWORK_IN_PROGRESS"');
  });

  it("应允许待重对账记录重新标记已对账", () => {
    expect(viewSource).toContain("isReportConsideredReconciled");
    expect(viewSource).toContain('report.reconciliationStatus === "PENDING_RECONCILIATION_AFTER_REWORK"');
    expect(viewSource).toContain('const nextStatus = isReportConsideredReconciled(report) ? "PENDING" : "RECONCILED"');
  });

  it("应支持批量更新回厂对账状态", () => {
    expect(viewSource).toContain("selectedReportNos");
    expect(viewSource).toContain("toggleAllFilteredReportsReconciliationStatus");
    expect(viewSource).toContain("selectedPendingReports.value");
    expect(viewSource).toContain("selectedReconciledReports.value");
    expect(viewSource).toContain("全选当前筛选结果");
    expect(viewSource).toContain("批量标记已对账");
    expect(viewSource).toContain("批量撤销对账");
    expect(viewSource).toContain("Promise.all");
  });

  it("应支持按待返工处理和待重对账释放聚焦工序记录", () => {
    expect(viewSource).toContain("reportFocus");
    expect(viewSource).toContain("聚焦处理");
    expect(viewSource).toContain("待返工处理");
    expect(viewSource).toContain("待重对账释放");
    expect(viewSource).toContain("focusedTaskReports");
    expect(viewSource).toContain('reportFocus.value === "PENDING_REWORK_RETURN"');
    expect(viewSource).toContain('reportFocus.value === "PENDING_RECONCILIATION"');
  });

  it("应支持批量登记返工回厂", () => {
    expect(viewSource).toContain("selectedReturnableReports");
    expect(viewSource).toContain("returnableFocusedReports");
    expect(viewSource).toContain("markAllSelectedReworksReturned");
    expect(viewSource).toContain("批量返工回厂");
    expect(viewSource).toContain("Promise.all");
    expect(viewSource).toContain("已批量登记");
  });

  it("应在批量处理失败时保留待重试记录并提示部分成功结果", () => {
    expect(viewSource).toContain("failedBulkReportNos");
    expect(viewSource).toContain("bulkActionNotice");
    expect(viewSource).toContain("failedBulkReports");
    expect(viewSource).toContain("重试失败项");
    expect(viewSource).toContain("Promise.allSettled");
    expect(viewSource).toContain("部分成功");
  });

  it("应支持发起返工与登记返工回厂", () => {
    expect(clientSource).toContain("createProcessRework");
    expect(clientSource).toContain("returnProcessRework");
    expect(clientSource).toContain("/process-reports/${encodeURIComponent(reportNo)}/reworks");
    expect(clientSource).toContain("/process-reworks/${encodeURIComponent(reworkNo)}/return");
    expect(viewSource).toContain("发起返工");
    expect(viewSource).toContain("返工回厂");
    expect(viewSource).toContain("submitProcessRework");
    expect(viewSource).toContain("markLatestReworkReturned");
  });

  it("应支持从已回厂返工记录下钻到财务返工核销", () => {
    expect(viewSource).toContain("去财务核销");
    expect(viewSource).toContain("openFinanceReworkSettlement");
    expect(viewSource).toContain("openFinanceReworkSettlementForReport");
    expect(viewSource).toContain("latestReturnedRework");
    expect(viewSource).toContain("router.push");
    expect(viewSource).toContain('authStore.permissions.includes("finance:route")');
    expect(viewSource).toContain("processType");
    expect(viewSource).toContain("factory");
    expect(viewSource).toContain("dateStart");
    expect(viewSource).toContain("dateEnd");
  });

  it("应展示返工扣减后的可对账产出与返工明细", () => {
    expect(clientSource).toContain("reconcilableOutputQty");
    expect(clientSource).toContain("totalReworkQty");
    expect(clientSource).toContain("pendingReworkQty");
    expect(clientSource).toContain("processReworks");
    expect(viewSource).toContain("可对账产出");
    expect(viewSource).toContain("累计返工");
    expect(viewSource).toContain("返工中");
    expect(viewSource).toContain("rework-history");
    expect(viewSource).toContain("formatReworkStatus");
  });

  it("应提示返工回厂后待重对账期间仍占用发货可发数量", () => {
    expect(viewSource).toContain("返工回厂后会进入待重对账");
    expect(viewSource).toContain("待重对账期间仍占用发货可发数量");
    expect(viewSource).toContain("重对账完成后才会释放");
  });

  it("应支持按 orderNo 聚焦当前订单任务范围", () => {
    expect(viewSource).toContain("activeOrderFocus");
    expect(viewSource).toContain("当前聚焦订单");
    expect(viewSource).toContain("visibleTasks");
    expect(viewSource).toContain("task.salesOrderNo === activeOrderFocus.value");
    expect(viewSource).toContain("聚焦任务数");
    expect(viewSource).toContain("聚焦订单累计产出");
  });

  it("应支持展示来自财务返工核销的回跳提示", () => {
    expect(viewSource).toContain("finance-rework");
    expect(viewSource).toContain("来自财务返工核销");
  });

  it("生产页的生产任务应接入独立分页查询", () => {
    expect(clientSource).toContain("fetchProductionTasksPage");
    expect(viewSource).toContain("tasksCurrentPage");
    expect(viewSource).toContain("tasksPageSize");
    expect(viewSource).toContain("tasksTotal");
    expect(viewSource).toContain("handleTasksCurrentPageChange");
    expect(viewSource).toContain("handleTasksPageSizeChange");
  });

  it("生产页二级子路由应控制区块显示，而不是所有菜单共用同一整页", () => {
    expect(viewSource).toContain('const activeChildPath = computed(() => route.path)');
    expect(viewSource).toContain('showOverview');
    expect(viewSource).toContain('showTasks');
    expect(viewSource).toContain('showProcessStages');
    expect(viewSource).toContain('showProcessHistory');
    expect(viewSource).toContain('showCreateProcessReport');
    expect(viewSource).toContain('v-if="showTasks"');
    expect(viewSource).toContain('v-if="showProcessStages"');
  });

  it("生产页应把任务分页状态同步到 URL query", () => {
    expect(viewSource).toContain("router.replace");
    expect(viewSource).toContain("tasksPage");
    expect(viewSource).toContain("tasksSize");
  });
});
