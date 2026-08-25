import { describe, expect, it } from "vitest";
import inventoryViewSource from "./InventoryView.vue?raw";

describe("InventoryView workflow copy", () => {
  it("仓库页应提供胚布库存导出入口", () => {
    expect(inventoryViewSource).toContain("导出胚布库存");
    expect(inventoryViewSource).toContain("exportGreigeInventoryWorkbook");
    expect(inventoryViewSource).toContain("submitGreigeInventoryExport");
  });

  it("仓库页应支持按 orderNo 聚焦当前订单任务范围", () => {
    expect(inventoryViewSource).toContain("activeOrderFocus");
    expect(inventoryViewSource).toContain("当前聚焦订单");
    expect(inventoryViewSource).toContain("visiblePendingTasks");
    expect(inventoryViewSource).toContain("task.salesOrderNo === activeOrderFocus.value");
    expect(inventoryViewSource).toContain("聚焦任务数");
    expect(inventoryViewSource).toContain("聚焦订单累计产出");
  });

  it("仓库页二级子路由应控制区块显示，而不是所有菜单共用同一整页", () => {
    expect(inventoryViewSource).toContain('const activeChildPath = computed(() => route.path)');
    expect(inventoryViewSource).toContain('showOverview');
    expect(inventoryViewSource).toContain('showPendingTasks');
    expect(inventoryViewSource).toContain('showPendingQualityChecks');
    expect(inventoryViewSource).toContain('showInbounds');
    expect(inventoryViewSource).toContain('showCreateQualityCheck');
    expect(inventoryViewSource).toContain('showCreateInbound');
    expect(inventoryViewSource).toContain('v-if="showPendingTasks"');
    expect(inventoryViewSource).toContain('canManageInventory && showCreateInbound');
  });

  it("仓库页的正式入库记录应接入独立分页查询", () => {
    expect(inventoryViewSource).toContain("fetchInventoryInboundsPage");
    expect(inventoryViewSource).toContain("inboundsCurrentPage");
    expect(inventoryViewSource).toContain("inboundsPageSize");
    expect(inventoryViewSource).toContain("inboundsTotal");
    expect(inventoryViewSource).toContain("handleInboundsCurrentPageChange");
    expect(inventoryViewSource).toContain("handleInboundsPageSizeChange");
  });

  it("仓库页的待入库质检记录应接入独立分页查询", () => {
    expect(inventoryViewSource).toContain("fetchInventoryQualityChecksPage");
    expect(inventoryViewSource).toContain("qualityChecksCurrentPage");
    expect(inventoryViewSource).toContain("qualityChecksPageSize");
    expect(inventoryViewSource).toContain("qualityChecksTotal");
    expect(inventoryViewSource).toContain("handleQualityChecksCurrentPageChange");
    expect(inventoryViewSource).toContain("handleQualityChecksPageSizeChange");
  });

  it("仓库页的待收货生产任务应接入独立分页查询", () => {
    expect(inventoryViewSource).toContain("fetchInventoryPendingTasksPage");
    expect(inventoryViewSource).toContain("pendingTasksCurrentPage");
    expect(inventoryViewSource).toContain("pendingTasksPageSize");
    expect(inventoryViewSource).toContain("pendingTasksTotal");
    expect(inventoryViewSource).toContain("handlePendingTasksCurrentPageChange");
    expect(inventoryViewSource).toContain("handlePendingTasksPageSizeChange");
  });

  it("仓库页应把分页状态同步到 URL query", () => {
    expect(inventoryViewSource).toContain("router.replace");
    expect(inventoryViewSource).toContain("pendingTasksPage");
    expect(inventoryViewSource).toContain("pendingTasksSize");
    expect(inventoryViewSource).toContain("qualityChecksPage");
    expect(inventoryViewSource).toContain("qualityChecksSize");
    expect(inventoryViewSource).toContain("inboundsPage");
    expect(inventoryViewSource).toContain("inboundsSize");
  });

  it("仓库页应根据 inspectionNo query 恢复当前质检记录", () => {
    expect(inventoryViewSource).toContain("route.query.inspectionNo");
    expect(inventoryViewSource).toContain("inboundForm.inspectionNo");
  });
});
