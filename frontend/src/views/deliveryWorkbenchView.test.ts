import { describe, expect, it } from "vitest";
import deliveryWorkbenchViewSource from "./DeliveryWorkbenchView.vue?raw";

describe("DeliveryWorkbenchView clerk workspace copy", () => {
  it("理单页应同时承接待理单订单、理单确认、在产任务和发货执行", () => {
    expect(deliveryWorkbenchViewSource).toContain("待理单订单");
    expect(deliveryWorkbenchViewSource).toContain("确认理单");
    expect(deliveryWorkbenchViewSource).toContain("在产任务");
    expect(deliveryWorkbenchViewSource).toContain("创建发货单");
  });

  it("理单页应提供发货单详情与缸号分配明细回看入口", () => {
    expect(deliveryWorkbenchViewSource).toContain("发货单详情");
    expect(deliveryWorkbenchViewSource).toContain("缸号分配明细");
    expect(deliveryWorkbenchViewSource).toContain("物料编码");
    expect(deliveryWorkbenchViewSource).toContain("颜色");
    expect(deliveryWorkbenchViewSource).toContain("色号");
    expect(deliveryWorkbenchViewSource).toContain("计划交期");
    expect(deliveryWorkbenchViewSource).toContain("订单重量(kg)");
    expect(deliveryWorkbenchViewSource).toContain("订单金额");
    expect(deliveryWorkbenchViewSource).toContain("实际交期");
    expect(deliveryWorkbenchViewSource).toContain("订单备注");
    expect(deliveryWorkbenchViewSource).toContain("selectDeliveryOrder");
    expect(deliveryWorkbenchViewSource).toContain("fetchDeliveryOrderDetail");
  });

  it("理单页应展示返工占用后的缸号可发口径", () => {
    expect(deliveryWorkbenchViewSource).toContain("账面库存");
    expect(deliveryWorkbenchViewSource).toContain("返工占用");
    expect(deliveryWorkbenchViewSource).toContain("可发数量");
    expect(deliveryWorkbenchViewSource).toContain("返工占用后");
  });

  it("理单页应提示返工回厂后仍占用可发数量，待重对账完成后释放", () => {
    expect(deliveryWorkbenchViewSource).toContain("返工回厂后仍会占用可发数量");
    expect(deliveryWorkbenchViewSource).toContain("待重对账完成后释放");
  });

  it("理单页应承接后端返回的可发锁定原因字段", () => {
    expect(deliveryWorkbenchViewSource).toContain("deliveryLockReason");
    expect(deliveryWorkbenchViewSource).toContain("pendingReworkNo");
    expect(deliveryWorkbenchViewSource).toContain("返工单号");
    expect(deliveryWorkbenchViewSource).toContain("formatDeliveryLockReason");
  });

  it("理单页应展示返工锁定摘要和待释放提示", () => {
    expect(deliveryWorkbenchViewSource).toContain("锁定缸号数");
    expect(deliveryWorkbenchViewSource).toContain("返工中占用批次");
    expect(deliveryWorkbenchViewSource).toContain("待重对账批次");
    expect(deliveryWorkbenchViewSource).toContain("待释放可发数量");
    expect(deliveryWorkbenchViewSource).toContain("summarizeLockedBatchLots");
    expect(deliveryWorkbenchViewSource).toContain("PENDING_RECONCILIATION_AFTER_REWORK");
  });

  it("理单页应支持按锁定原因筛选可发缸号", () => {
    expect(deliveryWorkbenchViewSource).toContain("锁定筛选");
    expect(deliveryWorkbenchViewSource).toContain("deliveryLockReasonFilter");
    expect(deliveryWorkbenchViewSource).toContain("仅返工中占用");
    expect(deliveryWorkbenchViewSource).toContain("仅待重对账占用");
    expect(deliveryWorkbenchViewSource).toContain("filteredVisibleBatchLots");
  });

  it("理单页应提供返工锁定摘要的快捷筛选入口", () => {
    expect(deliveryWorkbenchViewSource).toContain("筛返工中占用");
    expect(deliveryWorkbenchViewSource).toContain("筛待重对账释放");
    expect(deliveryWorkbenchViewSource).toContain("applyDeliveryLockReasonFilter");
    expect(deliveryWorkbenchViewSource).toContain("REWORK_IN_PROGRESS");
    expect(deliveryWorkbenchViewSource).toContain("PENDING_RECONCILIATION_AFTER_REWORK");
  });

  it("理单页应支持从返工锁定提示下钻到财务返工核销", () => {
    expect(deliveryWorkbenchViewSource).toContain("去财务核销");
    expect(deliveryWorkbenchViewSource).toContain("openFinanceReworkSettlement");
    expect(deliveryWorkbenchViewSource).toContain("router.push");
    expect(deliveryWorkbenchViewSource).toContain("focus: \"pending-rework\"");
    expect(deliveryWorkbenchViewSource).toContain("canAccessFinanceRoute");
    expect(deliveryWorkbenchViewSource).toContain('authStore.permissions.includes("finance:route")');
    expect(deliveryWorkbenchViewSource).toContain("factory");
  });

  it("理单页应支持按 orderNo 展示当前聚焦订单摘要", () => {
    expect(deliveryWorkbenchViewSource).toContain("activeOrderFocus");
    expect(deliveryWorkbenchViewSource).toContain("当前聚焦订单");
    expect(deliveryWorkbenchViewSource).toContain("聚焦待发数量");
    expect(deliveryWorkbenchViewSource).toContain("聚焦可发缸号数");
  });

  it("理单页应支持展示来自财务返工核销的回跳提示", () => {
    expect(deliveryWorkbenchViewSource).toContain("finance-rework");
    expect(deliveryWorkbenchViewSource).toContain("来自财务返工核销");
  });

  it("理单页应在 orderNo 聚焦时收拢待理单订单和在产任务范围", () => {
    expect(deliveryWorkbenchViewSource).toContain("visiblePlanningOrders");
    expect(deliveryWorkbenchViewSource).toContain("visibleProductionTasks");
    expect(deliveryWorkbenchViewSource).toContain("order.orderNo === activeOrderFocus.value");
    expect(deliveryWorkbenchViewSource).toContain("task.salesOrderNo === activeOrderFocus.value");
  });

  it("理单页应支持在缸号行上携带 batchNo 下钻财务返工核销", () => {
    expect(deliveryWorkbenchViewSource).toContain("openFinanceReworkSettlement(");
    expect(deliveryWorkbenchViewSource).toContain("pendingReworkNo");
    expect(deliveryWorkbenchViewSource).toContain("batchNo");
    expect(deliveryWorkbenchViewSource).toContain("query:");
  });

  it("理单页下钻财务返工核销时应携带外协厂与返工回厂日期", () => {
    expect(deliveryWorkbenchViewSource).toContain("lot.processType");
    expect(deliveryWorkbenchViewSource).toContain("lot.outsourceFactory");
    expect(deliveryWorkbenchViewSource).toContain("lot.pendingReworkReturnedAt");
    expect(deliveryWorkbenchViewSource).toContain("processType:");
    expect(deliveryWorkbenchViewSource).toContain("factory:");
    expect(deliveryWorkbenchViewSource).toContain("dateStart:");
    expect(deliveryWorkbenchViewSource).toContain("dateEnd:");
  });

  it("理单页仅应对待重对账释放的缸号展示财务核销入口", () => {
    expect(deliveryWorkbenchViewSource).toContain("lot.deliveryLockReason === 'PENDING_RECONCILIATION_AFTER_REWORK'");
    expect(deliveryWorkbenchViewSource).not.toContain("lot.deliveryLockReason !== 'NONE'");
  });

  it("理单页应展示发货分配汇总与剩余待发提示", () => {
    expect(deliveryWorkbenchViewSource).toContain("已分配数量");
    expect(deliveryWorkbenchViewSource).toContain("剩余待发数量");
    expect(deliveryWorkbenchViewSource).toContain("allocatedQuantity");
    expect(deliveryWorkbenchViewSource).toContain("remainingPendingQty");
  });

  it("理单页应提供按可发数量快速带入入口", () => {
    expect(deliveryWorkbenchViewSource).toContain("带入可发");
    expect(deliveryWorkbenchViewSource).toContain("applyAvailableQuantity");
    expect(deliveryWorkbenchViewSource).toContain("findBatchLotOption");
  });

  it("理单页应按剩余待发数量裁剪快捷带入结果", () => {
    expect(deliveryWorkbenchViewSource).toContain("calculateDeliveryQuickFill");
    expect(deliveryWorkbenchViewSource).toContain("batchLot.availableQty");
  });

  it("理单页应提供一键重置缸号分配入口", () => {
    expect(deliveryWorkbenchViewSource).toContain("重置分配");
    expect(deliveryWorkbenchViewSource).toContain("resetAllocations");
  });

  it("理单页应在快捷带入后按需自动补出下一行空分配", () => {
    expect(deliveryWorkbenchViewSource).toContain("calculateDeliveryQuickFill");
    expect(deliveryWorkbenchViewSource).toContain("hasRemainingPendingQty");
    expect(deliveryWorkbenchViewSource).toContain("index === form.allocations.length - 1");
    expect(deliveryWorkbenchViewSource).toContain("addAllocationRow()");
  });

  it("理单页应提供整单智能分配入口", () => {
    expect(deliveryWorkbenchViewSource).toContain("智能分配");
    expect(deliveryWorkbenchViewSource).toContain("applySuggestedAllocations");
    expect(deliveryWorkbenchViewSource).toContain("buildSuggestedDeliveryAllocations");
  });

  it("理单页应提供智能分配排序规则切换", () => {
    expect(deliveryWorkbenchViewSource).toContain("allocationSortMode");
    expect(deliveryWorkbenchViewSource).toContain("智能分配规则");
    expect(deliveryWorkbenchViewSource).toContain("按缸号顺序");
    expect(deliveryWorkbenchViewSource).toContain("按先入库优先");
  });

  it("理单页应支持从待发订单快速带入到发货表单并聚焦可发缸号", () => {
    expect(deliveryWorkbenchViewSource).toContain("带入发货");
    expect(deliveryWorkbenchViewSource).toContain("selectPendingOrderForDelivery");
    expect(deliveryWorkbenchViewSource).toContain("batchLotOrderFilter");
    expect(deliveryWorkbenchViewSource).toContain("filteredVisibleBatchLots");
  });

  it("理单页应支持手工重排缸号分配行顺序", () => {
    expect(deliveryWorkbenchViewSource).toContain("上移");
    expect(deliveryWorkbenchViewSource).toContain("下移");
    expect(deliveryWorkbenchViewSource).toContain("moveAllocationRow");
    expect(deliveryWorkbenchViewSource).toContain("index === 0");
    expect(deliveryWorkbenchViewSource).toContain("index === form.allocations.length - 1");
  });

  it("理单页应支持批量清空已填写的分配行", () => {
    expect(deliveryWorkbenchViewSource).toContain("清空已填");
    expect(deliveryWorkbenchViewSource).toContain("clearFilledAllocations");
    expect(deliveryWorkbenchViewSource).toContain("filledAllocationCount");
  });

  it("理单页应支持把待发订单加入发货草稿池", () => {
    expect(deliveryWorkbenchViewSource).toContain("发货草稿池");
    expect(deliveryWorkbenchViewSource).toContain("加入草稿");
    expect(deliveryWorkbenchViewSource).toContain("deliveryDrafts");
    expect(deliveryWorkbenchViewSource).toContain("addPendingOrderDraft");
    expect(deliveryWorkbenchViewSource).toContain("getNextDeliveryDraftVersion");
    expect(deliveryWorkbenchViewSource).toContain("activateDeliveryDraft");
    expect(deliveryWorkbenchViewSource).toContain("removeDeliveryDraft");
  });

  it("理单页应在订单行下展示发货批次清单并支持切换批次", () => {
    expect(deliveryWorkbenchViewSource).toContain("发货批次清单");
    expect(deliveryWorkbenchViewSource).toContain("当前批次");
    expect(deliveryWorkbenchViewSource).toContain("batchDrafts");
    expect(deliveryWorkbenchViewSource).toContain("switchDraftBatch");
  });

  it("理单页应在批次清单中展示已分配待发剩余和可提交摘要", () => {
    expect(deliveryWorkbenchViewSource).toContain("已分配：");
    expect(deliveryWorkbenchViewSource).toContain("待发剩余：");
    expect(deliveryWorkbenchViewSource).toContain("可提交：");
    expect(deliveryWorkbenchViewSource).toContain("summarizeDraftBatch");
    expect(deliveryWorkbenchViewSource).toContain("summarizeDeliveryBatchDraft");
  });

  it("理单页应支持按当前订单行自动拆出多份发货批次草稿", () => {
    expect(deliveryWorkbenchViewSource).toContain("自动拆批");
    expect(deliveryWorkbenchViewSource).toContain("generateBatchDraftsFromSuggestion");
    expect(deliveryWorkbenchViewSource).toContain("buildSuggestedDeliveryAllocations");
  });

  it("理单页应支持切换自动拆批策略和设置最大批次数", () => {
    expect(deliveryWorkbenchViewSource).toContain("拆批策略");
    expect(deliveryWorkbenchViewSource).toContain("每缸一批");
    expect(deliveryWorkbenchViewSource).toContain("按最大批次数聚合");
    expect(deliveryWorkbenchViewSource).toContain("按目标批量均分");
    expect(deliveryWorkbenchViewSource).toContain("按单批目标数量上限");
    expect(deliveryWorkbenchViewSource).toContain("batchDraftSplitMode");
    expect(deliveryWorkbenchViewSource).toContain("batchDraftMaxCount");
    expect(deliveryWorkbenchViewSource).toContain("MERGE_BY_LIMIT");
    expect(deliveryWorkbenchViewSource).toContain("BALANCE_BY_TARGET_COUNT");
    expect(deliveryWorkbenchViewSource).toContain("LIMIT_BY_TARGET_QTY");
    expect(deliveryWorkbenchViewSource).toContain("单批目标上限");
  });

  it("理单页应支持对当前批次执行智能填充", () => {
    expect(deliveryWorkbenchViewSource).toContain("智能填充本批次");
    expect(deliveryWorkbenchViewSource).toContain("applySuggestedAllocationsToBatch");
    expect(deliveryWorkbenchViewSource).toContain("buildSuggestedDeliveryAllocations");
  });

  it("理单页应支持为当前订单行新增复制删除发货批次", () => {
    expect(deliveryWorkbenchViewSource).toContain("新增批次");
    expect(deliveryWorkbenchViewSource).toContain("复制批次");
    expect(deliveryWorkbenchViewSource).toContain("删除批次");
    expect(deliveryWorkbenchViewSource).toContain("appendDraftBatch");
    expect(deliveryWorkbenchViewSource).toContain("duplicateDraftBatch");
    expect(deliveryWorkbenchViewSource).toContain("removeDraftBatch");
  });
  it("理单页应支持草稿关联多条订单行并切换当前编辑订单行", () => {
    expect(deliveryWorkbenchViewSource).toContain("draft.orderLineKeys");
    expect(deliveryWorkbenchViewSource).toContain("draft.activeOrderLineKey");
    expect(deliveryWorkbenchViewSource).toContain("switchDraftOrderLine");
    expect(deliveryWorkbenchViewSource).toContain("追加订单行");
    expect(deliveryWorkbenchViewSource).toContain("加入当前订单全部待发行");
    expect(deliveryWorkbenchViewSource).toContain("appendAllPendingOrderLines");
    expect(deliveryWorkbenchViewSource).toContain("对全部订单行自动拆批");
    expect(deliveryWorkbenchViewSource).toContain("generateBatchDraftsForAllOrderLines");
    expect(deliveryWorkbenchViewSource).toContain("已提交订单行数");
    expect(deliveryWorkbenchViewSource).toContain("待处理订单行数");
  });

  it("理单页应在草稿卡片中展示订单行清单并提供逐行切换入口", () => {
    expect(deliveryWorkbenchViewSource).toContain("订单行清单");
    expect(deliveryWorkbenchViewSource).toContain("当前编辑");
    expect(deliveryWorkbenchViewSource).toContain("draft.orderLineDrafts");
    expect(deliveryWorkbenchViewSource).toContain("switchDraftOrderLine(draft.draftKey, orderLine.orderLineKey)");
    expect(deliveryWorkbenchViewSource).toContain("resolveDeliveryDraftPendingOrder");
    expect(deliveryWorkbenchViewSource).toContain("syncDeliveryDraftSnapshots");
  });

  it("理单页应在草稿订单行清单中展示未开始分配中已完成状态", () => {
    expect(deliveryWorkbenchViewSource).toContain("未开始");
    expect(deliveryWorkbenchViewSource).toContain("分配中");
    expect(deliveryWorkbenchViewSource).toContain("已完成");
    expect(deliveryWorkbenchViewSource).toContain("getDeliveryDraftOrderLineStatus");
    expect(deliveryWorkbenchViewSource).toContain("formatDraftOrderLineStatus");
  });

  it("理单页应在订单行清单中展示覆盖率与有效批次摘要", () => {
    expect(deliveryWorkbenchViewSource).toContain("累计已分配：");
    expect(deliveryWorkbenchViewSource).toContain("覆盖率：");
    expect(deliveryWorkbenchViewSource).toContain("有效批次：");
    expect(deliveryWorkbenchViewSource).toContain("缺口：");
    expect(deliveryWorkbenchViewSource).toContain("summarizeDraftOrderLineCoverage");
    expect(deliveryWorkbenchViewSource).toContain("summarizeDeliveryDraftOrderLineCoverage");
  });

  it("理单页应在订单行清单中展示批次占比摘要", () => {
    expect(deliveryWorkbenchViewSource).toContain("批次占比：");
    expect(deliveryWorkbenchViewSource).toContain("summarizeDraftOrderLineBatchRatios");
    expect(deliveryWorkbenchViewSource).toContain("summarizeDeliveryDraftOrderLineBatchRatios");
  });

  it("理单页应在订单行清单中展示主批次与零占比批次摘要", () => {
    expect(deliveryWorkbenchViewSource).toContain("主批次：");
    expect(deliveryWorkbenchViewSource).toContain("零占比批次：");
    expect(deliveryWorkbenchViewSource).toContain("summarizeDraftOrderLineBatchRatioHighlights");
    expect(deliveryWorkbenchViewSource).toContain("summarizeDeliveryDraftOrderLineBatchRatioHighlights");
  });

  it("理单页应以结构化列表展示批次占比并标记主批次与零占比", () => {
    expect(deliveryWorkbenchViewSource).toContain("buildDraftOrderLineBatchRatioItems");
    expect(deliveryWorkbenchViewSource).toContain("buildDeliveryDraftOrderLineBatchRatioItems");
    expect(deliveryWorkbenchViewSource).toContain("（主批次）");
    expect(deliveryWorkbenchViewSource).toContain("（零占比）");
  });

  it("理单页应为结构化批次占比列表提供独立视觉样式类", () => {
    expect(deliveryWorkbenchViewSource).toContain("delivery-draft-ratio-list");
    expect(deliveryWorkbenchViewSource).toContain("delivery-draft-ratio-chip");
    expect(deliveryWorkbenchViewSource).toContain("is-dominant");
    expect(deliveryWorkbenchViewSource).toContain("is-zero");
  });

  it("理单页应为批次占比标签渲染内嵌占比条", () => {
    expect(deliveryWorkbenchViewSource).toContain("delivery-draft-ratio-chip__bar");
    expect(deliveryWorkbenchViewSource).toContain("delivery-draft-ratio-chip__fill");
    expect(deliveryWorkbenchViewSource).toContain(":style=\"{ width:");
  });

  it("理单页应把批次占比标签拆成名称占比和状态三段结构", () => {
    expect(deliveryWorkbenchViewSource).toContain("delivery-draft-ratio-chip__label");
    expect(deliveryWorkbenchViewSource).toContain("delivery-draft-ratio-chip__value");
    expect(deliveryWorkbenchViewSource).toContain("delivery-draft-ratio-chip__state");
  });

  it("理单页应为批次占比标签提供固定栏宽与数值对齐样式", () => {
    expect(deliveryWorkbenchViewSource).toContain("min-width: 280px");
    expect(deliveryWorkbenchViewSource).toContain("justify-content: flex-end");
    expect(deliveryWorkbenchViewSource).toContain("min-width: 42px");
  });

  it("理单页应按问题优先级排序草稿订单行", () => {
    expect(deliveryWorkbenchViewSource).toContain("sortDraftOrderLinesByPriority");
    expect(deliveryWorkbenchViewSource).toContain("sortDeliveryDraftOrderLinesByPriority");
  });

  it("理单页应按待补齐部分覆盖已就绪三组分段展示订单行", () => {
    expect(deliveryWorkbenchViewSource).toContain("groupDraftOrderLines");
    expect(deliveryWorkbenchViewSource).toContain("groupDeliveryDraftOrderLinesByPriority");
    expect(deliveryWorkbenchViewSource).toContain("delivery-draft-order-line-group");
    expect(deliveryWorkbenchViewSource).toContain("delivery-draft-order-line-group__title");
    expect(deliveryWorkbenchViewSource).toContain("待补齐");
    expect(deliveryWorkbenchViewSource).toContain("部分覆盖");
    expect(deliveryWorkbenchViewSource).toContain("已就绪");
  });

  it("理单页应在分组标题中展示汇总并提供折叠展开入口", () => {
    expect(deliveryWorkbenchViewSource).toContain("summarizeDraftOrderLineGroup");
    expect(deliveryWorkbenchViewSource).toContain("summarizeDeliveryDraftOrderLineGroup");
    expect(deliveryWorkbenchViewSource).toContain("toggleDraftOrderLineGroup");
    expect(deliveryWorkbenchViewSource).toContain("展开");
    expect(deliveryWorkbenchViewSource).toContain("收起");
  });

  it("理单页应默认展开异常组并为分组标题提供风险徽标", () => {
    expect(deliveryWorkbenchViewSource).toContain("isDraftOrderLineGroupCollapsed");
    expect(deliveryWorkbenchViewSource).toContain("delivery-draft-order-line-group__badge");
    expect(deliveryWorkbenchViewSource).toContain("formatDraftOrderLineGroupBadge");
  });

  it("理单页应默认仅展开异常组并支持展开已就绪组", () => {
    expect(deliveryWorkbenchViewSource).toContain("collapsedDraftOrderLineGroups");
    expect(deliveryWorkbenchViewSource).toContain("isDraftOrderLineGroupCollapsed(draft.draftKey, group.key)");
    expect(deliveryWorkbenchViewSource).toContain("toggleDraftOrderLineGroup(draft.draftKey, group.key)");
  });

  it("理单页应默认折叠已就绪组", () => {
    expect(deliveryWorkbenchViewSource).toContain("groupKey !== \"READY\"");
    expect(deliveryWorkbenchViewSource).toContain("hasExceptionGroup");
  });

  it("理单页应为分组折叠状态保存显式展开记录", () => {
    expect(deliveryWorkbenchViewSource).toContain("\"collapsed\"");
    expect(deliveryWorkbenchViewSource).toContain("\"expanded\"");
  });

  it("理单页应在草稿切换和工作台刷新后清理无效分组折叠状态", () => {
    expect(deliveryWorkbenchViewSource).toContain("pruneDraftOrderLineGroupStates");
  });

  it("理单页应从本地存储恢复分组折叠状态", () => {
    expect(deliveryWorkbenchViewSource).toContain("localStorage");
    expect(deliveryWorkbenchViewSource).toContain("DELIVERY_DRAFT_GROUP_STATE_STORAGE_KEY");
  });

  it("理单页应在草稿移除和清理非主版本时主动清理分组状态", () => {
    expect(deliveryWorkbenchViewSource).toContain("removeDraftOrderLineGroupStates");
  });

  it("理单页应在草稿卡片中展示当前订单行的交期状态和备注", () => {
    expect(deliveryWorkbenchViewSource).toContain("草稿交期");
    expect(deliveryWorkbenchViewSource).toContain("草稿订单状态");
    expect(deliveryWorkbenchViewSource).toContain("草稿订单备注");
    expect(deliveryWorkbenchViewSource).toContain("summarizeDraftPendingMeta");
    expect(deliveryWorkbenchViewSource).toContain("summarizeDeliveryDraftPendingOrderMeta");
  });

  it("理单页应在草稿卡片中展示客户订单数量和已发数量", () => {
    expect(deliveryWorkbenchViewSource).toContain("草稿客户");
    expect(deliveryWorkbenchViewSource).toContain("草稿订单数量");
    expect(deliveryWorkbenchViewSource).toContain("草稿已发数量");
    expect(deliveryWorkbenchViewSource).toContain("summarizeDraftPendingMetrics");
    expect(deliveryWorkbenchViewSource).toContain("summarizeDeliveryDraftPendingOrderMetrics");
    expect(deliveryWorkbenchViewSource).toContain("总待发");
    expect(deliveryWorkbenchViewSource).toContain("总可发");
    expect(deliveryWorkbenchViewSource).toContain("总批次数");
  });

  it("理单页应在草稿卡片中展示可发不足预警与未覆盖提示", () => {
    expect(deliveryWorkbenchViewSource).toContain("累计已分配");
    expect(deliveryWorkbenchViewSource).toContain("未覆盖数量");
    expect(deliveryWorkbenchViewSource).toContain("未覆盖订单行");
    expect(deliveryWorkbenchViewSource).toContain("可发不足预警");
    expect(deliveryWorkbenchViewSource).toContain("summarizeDraftCoverage");
    expect(deliveryWorkbenchViewSource).toContain("summarizeDeliveryDraftCoverage");
    expect(deliveryWorkbenchViewSource).toContain("当前草稿仍有");
    expect(deliveryWorkbenchViewSource).toContain("请继续补齐分配或调整批次");
  });

  it("理单页应在草稿卡片中展示未就绪订单行提示", () => {
    expect(deliveryWorkbenchViewSource).toContain("未就绪订单行");
    expect(deliveryWorkbenchViewSource).toContain("summarizeDraftUnreadyOrderLines");
    expect(deliveryWorkbenchViewSource).toContain("summarizeDeliveryDraftUnreadyOrderLines");
    expect(deliveryWorkbenchViewSource).toContain("还没有形成可提交批次");
  });

  it("理单页应在跨订单草稿中展示物料和颜色汇总摘要", () => {
    expect(deliveryWorkbenchViewSource).toContain("summarizeDraftProductMeta");
    expect(deliveryWorkbenchViewSource).toContain("summarizeDeliveryDraftProductMeta");
  });

  it("理单页应为跨订单草稿展示混合订单摘要并按关联订单号参与筛选", () => {
    expect(deliveryWorkbenchViewSource).toContain("summarizeDeliveryDraftOrderNos");
    expect(deliveryWorkbenchViewSource).toContain("resolveDeliveryDraftOrderNos");
    expect(deliveryWorkbenchViewSource).toContain("draft.orderLineKeys.some");
  });

  it("理单页应提示草稿订单行已不在待发列表", () => {
    expect(deliveryWorkbenchViewSource).toContain("该草稿订单行已不在当前待发列表");
    expect(deliveryWorkbenchViewSource).toContain("!resolveDraftPendingOrder(draft)");
  });

  it("理单页在草稿订单行不在待发列表时仍应保留草稿快照字段作为摘要兜底", () => {
    expect(deliveryWorkbenchViewSource).toContain("summarizeDraftPendingMetrics(draft).orderQty || draft.orderQty");
    expect(deliveryWorkbenchViewSource).toContain("summarizeDraftPendingMetrics(draft).shippedQty || draft.shippedQty");
    expect(deliveryWorkbenchViewSource).toContain("summarizeDraftPendingMetrics(draft).pendingQty || draft.pendingQty");
    expect(deliveryWorkbenchViewSource).toContain("draft.deliveryDueDate");
    expect(deliveryWorkbenchViewSource).toContain("draft.remark");
    expect(deliveryWorkbenchViewSource).toContain("draft.status");
  });

  it("理单页应在重复追加订单行时给出覆盖当前订单行草稿的提示", () => {
    expect(deliveryWorkbenchViewSource).toContain("该订单行已存在于当前草稿");
    expect(deliveryWorkbenchViewSource).toContain("将覆盖当前订单行草稿");
    expect(deliveryWorkbenchViewSource).toContain("ElMessage.warning");
  });

  it("理单页应支持跨订单追加订单行并在提交时按订单拆分批量请求", () => {
    expect(deliveryWorkbenchViewSource).toContain("appendDraftOrderLine");
    expect(deliveryWorkbenchViewSource).not.toContain("当前草稿仅支持同一订单下的多条订单行");
    expect(deliveryWorkbenchViewSource).toContain("buildDeliveryDraftBatchSubmissions");
    expect(deliveryWorkbenchViewSource).toContain("for (const payload of payloads)");
    expect(deliveryWorkbenchViewSource).toContain("createDeliveryOrdersBatch(payload)");
  });

  it("理单页应在切换发货草稿时保存并恢复独立分配内容", () => {
    expect(deliveryWorkbenchViewSource).toContain("activeDeliveryDraftKey");
    expect(deliveryWorkbenchViewSource).toContain("syncActiveDeliveryDraft");
    expect(deliveryWorkbenchViewSource).toContain("applyDeliveryDraftToForm");
    expect(deliveryWorkbenchViewSource).toContain("deliveryNo");
    expect(deliveryWorkbenchViewSource).toContain("allocations");
  });

  it("理单页应在创建发货单后自动推进发货草稿池", () => {
    expect(deliveryWorkbenchViewSource).toContain("completeActiveDeliveryDraft");
    expect(deliveryWorkbenchViewSource).toContain("activeDeliveryDraftKey.value");
    expect(deliveryWorkbenchViewSource).toContain("findPreferredDeliveryDraftKey");
    expect(deliveryWorkbenchViewSource).toContain("submitDeliveryOrder");
  });

  it("理单页应在多订单行草稿提交后只完成当前订单行并自动切到下一条", () => {
    expect(deliveryWorkbenchViewSource).toContain("completeDeliveryDraftOrderLine");
    expect(deliveryWorkbenchViewSource).toContain("const completedDraft = completeDeliveryDraftOrderLine");
    expect(deliveryWorkbenchViewSource).toContain("removeDeliveryDraft(activeDeliveryDraftKey.value);");
    expect(deliveryWorkbenchViewSource).toContain("applyDeliveryDraftToForm(completedDraft.draftKey);");
  });

  it("理单页应在草稿自动推进成功时跳过整表单重置", () => {
    expect(deliveryWorkbenchViewSource).toContain("const hasAdvancedDraft = completeActiveDeliveryDraft()");
    expect(deliveryWorkbenchViewSource).toContain("if (!hasAdvancedDraft) {");
    expect(deliveryWorkbenchViewSource).toContain("resetForm();");
  });

  it("理单页应支持一键提交当前草稿中的多条订单行", () => {
    expect(deliveryWorkbenchViewSource).toContain("一键提交当前草稿");
    expect(deliveryWorkbenchViewSource).toContain("submitDeliveryDraftBatch");
    expect(deliveryWorkbenchViewSource).toContain("createDeliveryOrdersBatch");
    expect(deliveryWorkbenchViewSource).toContain("buildDeliveryDraftBatchSubmission");
  });

  it("理单页应提供当前订单行全部批次的一键提交能力", () => {
    expect(deliveryWorkbenchViewSource).toContain("submitCurrentOrderLineBatchDrafts");
    expect(deliveryWorkbenchViewSource).toContain("buildDeliveryOrderLineBatchSubmissionPlan");
    expect(deliveryWorkbenchViewSource).toContain("countReadyDraftBatches");
    expect(deliveryWorkbenchViewSource).toContain("提交当前订单行全部批次");
    expect(deliveryWorkbenchViewSource).toContain("{{ countReadyDraftBatches(orderLine) }}");
    expect(deliveryWorkbenchViewSource).toContain("可提交批次");
    expect(deliveryWorkbenchViewSource).toContain("已提交");
    expect(deliveryWorkbenchViewSource).toContain("个发货批次");
    expect(deliveryWorkbenchViewSource).toContain("orderLineBatchSubmissionResult");
    expect(deliveryWorkbenchViewSource).toContain("订单行批次提交结果");
    expect(deliveryWorkbenchViewSource).toContain("成功批次：");
    expect(deliveryWorkbenchViewSource).toContain("失败批次：");
    expect(deliveryWorkbenchViewSource).toContain("is-submit-failed");
    expect(deliveryWorkbenchViewSource).toContain("lastSubmitStatus");
    expect(deliveryWorkbenchViewSource).toContain("失败批次数");
    expect(deliveryWorkbenchViewSource).toContain("失败原因");
  });

  it("理单页应在草稿仍有未完成订单行时禁用批量提交按钮并给出提示", () => {
    expect(deliveryWorkbenchViewSource).toContain("hasPendingDraftOrderLines");
    expect(deliveryWorkbenchViewSource).toContain("当前草稿仍有订单行未完成分配");
    expect(deliveryWorkbenchViewSource).toContain(
      ':disabled="activeDeliveryDraftKey !== draft.draftKey || hasPendingDraftOrderLines(draft.orderLineDrafts)"'
    );
  });

  it("理单页应只在可重试错误时逐订单行回退提交并保留失败订单行", () => {
    expect(deliveryWorkbenchViewSource).toContain("canFallbackToLineLevelDelivery");
    expect(deliveryWorkbenchViewSource).toContain("!canFallbackToLineLevelDelivery(error)");
    expect(deliveryWorkbenchViewSource).toContain("for (const line of payload.lines)");
    expect(deliveryWorkbenchViewSource).toContain("await createDeliveryOrder({");
    expect(deliveryWorkbenchViewSource).toContain("failedOrderLineKeys");
    expect(deliveryWorkbenchViewSource).toContain("retainDeliveryDraftOrderLines");
    expect(deliveryWorkbenchViewSource).toContain("当前发货内容与已提交请求不一致，请刷新后重试");
    expect(deliveryWorkbenchViewSource).toContain("applyDeliveryDraftToForm(draftKey)");
  });

  it("理单页应在当前订单行仍有后续批次时保留草稿并推进到下一批次", () => {
    expect(deliveryWorkbenchViewSource).toContain("const remainingDraft = retainDeliveryDraftOrderLines(draft, new Set())");
    expect(deliveryWorkbenchViewSource).toContain("item.draftKey === draftKey ? remainingDraft : item");
    expect(deliveryWorkbenchViewSource).toContain("applyDeliveryDraftToForm(draftKey)");
  });

  it("理单页应支持跨订单批量提交可见草稿", () => {
    expect(deliveryWorkbenchViewSource).toContain("批量提交可见草稿");
    expect(deliveryWorkbenchViewSource).toContain("submitVisibleDeliveryDraftsBatch");
    expect(deliveryWorkbenchViewSource).toContain("resolvePreferredDeliveryDraftsForBatch");
    expect(deliveryWorkbenchViewSource).toContain("createDeliveryOrdersBatch");
    expect(deliveryWorkbenchViewSource).toContain("deliveryDraftBatchSubmissionResult");
    expect(deliveryWorkbenchViewSource).toContain("草稿批量提交结果");
    expect(deliveryWorkbenchViewSource).toContain("成功草稿：");
    expect(deliveryWorkbenchViewSource).toContain("失败草稿：");
  });

  it("理单页应展示发货草稿池当前活动项与数量统计", () => {
    expect(deliveryWorkbenchViewSource).toContain("发货草稿数");
    expect(deliveryWorkbenchViewSource).toContain("deliveryDraftCount");
    expect(deliveryWorkbenchViewSource).toContain("is-active");
    expect(deliveryWorkbenchViewSource).toContain("activeDeliveryDraftKey === draft.draftKey");
  });

  it("理单页应支持仅重置当前发货草稿内容", () => {
    expect(deliveryWorkbenchViewSource).toContain("重置当前草稿");
    expect(deliveryWorkbenchViewSource).toContain("resetActiveDeliveryDraft");
    expect(deliveryWorkbenchViewSource).toContain("activeDeliveryDraftKey");
    expect(deliveryWorkbenchViewSource).toContain("resetDeliveryDraftActiveOrderLine");
  });

  it("理单页应支持复制当前发货草稿为新版本", () => {
    expect(deliveryWorkbenchViewSource).toContain("复制草稿");
    expect(deliveryWorkbenchViewSource).toContain("duplicateActiveDeliveryDraft");
    expect(deliveryWorkbenchViewSource).toContain("createDeliveryDraftKey");
    expect(deliveryWorkbenchViewSource).toContain("draftVersion");
  });

  it("理单页应支持编辑发货草稿标签", () => {
    expect(deliveryWorkbenchViewSource).toContain("草稿标签");
    expect(deliveryWorkbenchViewSource).toContain("updateDeliveryDraftLabel");
    expect(deliveryWorkbenchViewSource).toContain("buildDefaultDeliveryDraftLabel");
    expect(deliveryWorkbenchViewSource).toContain("draft.label");
  });

  it("理单页应支持标记主版本发货草稿", () => {
    expect(deliveryWorkbenchViewSource).toContain("主版本");
    expect(deliveryWorkbenchViewSource).toContain("setPrimaryDeliveryDraft");
    expect(deliveryWorkbenchViewSource).toContain("isPrimaryDeliveryDraftVersion");
    expect(deliveryWorkbenchViewSource).toContain("draft.isPrimary");
  });

  it("理单页应在删除主版本草稿后为同订单行兜底新的主版本", () => {
    expect(deliveryWorkbenchViewSource).toContain("preferredDraftKey");
    expect(deliveryWorkbenchViewSource).toContain("sameOrderDrafts");
    expect(deliveryWorkbenchViewSource).toContain("findPreferredDeliveryDraftKey");
  });

  it("理单页应按主版本优先和版本号稳定展示草稿池", () => {
    expect(deliveryWorkbenchViewSource).toContain("sortedDeliveryDrafts");
    expect(deliveryWorkbenchViewSource).toContain("draft.isPrimary");
    expect(deliveryWorkbenchViewSource).toContain("left.draftVersion - right.draftVersion");
  });

  it("理单页应支持按草稿状态汇总排序", () => {
    expect(deliveryWorkbenchViewSource).toContain("draftSortMode");
    expect(deliveryWorkbenchViewSource).toContain("草稿排序");
    expect(deliveryWorkbenchViewSource).toContain("PENDING_DESC");
    expect(deliveryWorkbenchViewSource).toContain("IN_PROGRESS_DESC");
    expect(deliveryWorkbenchViewSource).toContain("sortedDeliveryDrafts");
  });

  it("理单页应支持按当前订单和主版本筛选发货草稿池", () => {
    expect(deliveryWorkbenchViewSource).toContain("draftsOnlyCurrentOrder");
    expect(deliveryWorkbenchViewSource).toContain("draftsOnlyPrimary");
    expect(deliveryWorkbenchViewSource).toContain("filteredDeliveryDrafts");
    expect(deliveryWorkbenchViewSource).toContain("draft.orderLineKeys.some");
    expect(deliveryWorkbenchViewSource).toContain("orderLineKey.startsWith(`${batchLotOrderFilter.value}::`)");
  });

  it("理单页应支持仅看待处理订单行过滤", () => {
    expect(deliveryWorkbenchViewSource).toContain("draftsOnlyPendingOrderLines");
    expect(deliveryWorkbenchViewSource).toContain("仅看待处理订单行");
    expect(deliveryWorkbenchViewSource).toContain("filterDraftOrderLines");
    expect(deliveryWorkbenchViewSource).toContain("getDeliveryDraftOrderLineStatus");
  });

  it("理单页应支持按订单行状态细分过滤草稿", () => {
    expect(deliveryWorkbenchViewSource).toContain("draftOrderLineStatusFilter");
    expect(deliveryWorkbenchViewSource).toContain("订单行状态");
    expect(deliveryWorkbenchViewSource).toContain("ALL");
    expect(deliveryWorkbenchViewSource).toContain("NOT_STARTED");
    expect(deliveryWorkbenchViewSource).toContain("IN_PROGRESS");
    expect(deliveryWorkbenchViewSource).toContain("COMPLETED");
  });

  it("理单页应支持一键清空草稿筛选", () => {
    expect(deliveryWorkbenchViewSource).toContain("清空筛选");
    expect(deliveryWorkbenchViewSource).toContain("resetDeliveryDraftFilters");
  });

  it("理单页应在订单行状态筛选后隐藏没有可见订单行的草稿卡片", () => {
    expect(deliveryWorkbenchViewSource).toContain("hasVisibleDraftOrderLines");
    expect(deliveryWorkbenchViewSource).toContain("hasVisibleDraftOrderLines(draft.orderLineDrafts)");
  });

  it("理单页应展示草稿订单行状态汇总统计", () => {
    expect(deliveryWorkbenchViewSource).toContain("未开始数");
    expect(deliveryWorkbenchViewSource).toContain("分配中数");
    expect(deliveryWorkbenchViewSource).toContain("已完成数");
    expect(deliveryWorkbenchViewSource).toContain("已提交数");
    expect(deliveryWorkbenchViewSource).toContain("summarizeDraftOrderLineStatuses");
  });

  it("理单页应按已提交订单行数展示草稿处理进度", () => {
    expect(deliveryWorkbenchViewSource).toContain("已提交订单行数");
    expect(deliveryWorkbenchViewSource).toContain("待处理订单行数");
    expect(deliveryWorkbenchViewSource).toContain("summarizeDeliveryDraftProgress");
  });

  it("理单页应使用草稿摘要块布局承载关键信息", () => {
    expect(deliveryWorkbenchViewSource).toContain("delivery-draft-summary");
    expect(deliveryWorkbenchViewSource).toContain("delivery-draft-summary__grid");
    expect(deliveryWorkbenchViewSource).toContain("delivery-draft-summary__item");
  });

  it("理单页应在切换待发订单或草稿时自动联动当前订单筛选", () => {
    expect(deliveryWorkbenchViewSource).toContain("draftsOnlyCurrentOrder.value = true");
    expect(deliveryWorkbenchViewSource).toContain("selectPendingOrderForDelivery");
    expect(deliveryWorkbenchViewSource).toContain("applyDeliveryDraftToForm");
  });

  it("理单页应在当前活动草稿被筛掉时自动回切到可见草稿", () => {
    expect(deliveryWorkbenchViewSource).toContain("filteredDeliveryDrafts");
    expect(deliveryWorkbenchViewSource).toContain("findPreferredDeliveryDraftKey");
    expect(deliveryWorkbenchViewSource).toContain("activeDeliveryDraftKey.value");
    expect(deliveryWorkbenchViewSource).toContain("applyDeliveryDraftToForm(preferredDraftKey)");
  });

  it("理单页应在待发订单已存在主版本草稿时直接回切该草稿", () => {
    expect(deliveryWorkbenchViewSource).toContain("existingPrimaryDraft");
    expect(deliveryWorkbenchViewSource).toContain("draft.orderLineKey === orderLineKey && draft.isPrimary");
    expect(deliveryWorkbenchViewSource).toContain("applyDeliveryDraftToForm(existingPrimaryDraft.draftKey)");
  });

  it("理单页应统一通过优先级函数决定草稿回选顺序", () => {
    expect(deliveryWorkbenchViewSource).toContain("findPreferredDeliveryDraftKey");
    expect(deliveryWorkbenchViewSource).toContain("preferredDraftKey");
    expect(deliveryWorkbenchViewSource).toContain("applyDeliveryDraftToForm(preferredDraftKey)");
  });

  it("理单页应支持批量清理非主版本草稿", () => {
    expect(deliveryWorkbenchViewSource).toContain("清理非主版本");
    expect(deliveryWorkbenchViewSource).toContain("clearNonPrimaryDrafts");
    expect(deliveryWorkbenchViewSource).toContain("draft.isPrimary");
    expect(deliveryWorkbenchViewSource).toContain("nonPrimaryDraftCount");
    expect(deliveryWorkbenchViewSource).toContain(":disabled=\"nonPrimaryDraftCount === 0\"");
  });

  it("理单页应支持基于主版本复制新批次草稿模板", () => {
    expect(deliveryWorkbenchViewSource).toContain("复制主版本模板");
    expect(deliveryWorkbenchViewSource).toContain("duplicatePrimaryDraftTemplate");
    expect(deliveryWorkbenchViewSource).toContain("primaryDraft");
  });

  it("理单页应优先基于当前筛选结果复制主版本模板", () => {
    expect(deliveryWorkbenchViewSource).toContain("filteredDeliveryDrafts.value.find((draft) => draft.isPrimary)");
    expect(deliveryWorkbenchViewSource).toContain("deliveryDrafts.value.find((draft) => draft.isPrimary)");
  });

  it("理单页应支持复制当前缸号分配行", () => {
    expect(deliveryWorkbenchViewSource).toContain("复制当前行");
    expect(deliveryWorkbenchViewSource).toContain("duplicateAllocationRow");
    expect(deliveryWorkbenchViewSource).toContain("index + 1");
  });

  it("理单页应展示当前行最大可填提示", () => {
    expect(deliveryWorkbenchViewSource).toContain("当前行最大可填");
    expect(deliveryWorkbenchViewSource).toContain("allocationMaxFillQty");
  });

  it("理单页应提供客户出货单导出入口", () => {
    expect(deliveryWorkbenchViewSource).toContain("导出客户出货单");
    expect(deliveryWorkbenchViewSource).toContain("exportDeliveryOrderWorkbook");
    expect(deliveryWorkbenchViewSource).toContain("downloadWorkbook");
  });

  it("理单页应提供打印发货单入口", () => {
    expect(deliveryWorkbenchViewSource).toContain("打印发货单");
    expect(deliveryWorkbenchViewSource).toContain("submitDeliveryPrint");
    expect(deliveryWorkbenchViewSource).toContain("fetchDeliveryOrderPrintHtml");
    expect(deliveryWorkbenchViewSource).toContain("openPrintWindow");
  });

  it("理单页应在写入打印文档前绑定打印回调，避免自动打印丢失", () => {
    const onloadIndex = deliveryWorkbenchViewSource.indexOf("printWindow.onload = () => {");
    const writeIndex = deliveryWorkbenchViewSource.indexOf("printWindow.document.write(html);");

    expect(onloadIndex).toBeGreaterThan(-1);
    expect(writeIndex).toBeGreaterThan(-1);
    expect(onloadIndex).toBeLessThan(writeIndex);
  });

  it("理单页二级子路由应控制区块显示，而不是所有菜单共用同一整页", () => {
    expect(deliveryWorkbenchViewSource).toContain('const activeChildPath = computed(() => route.path)');
    expect(deliveryWorkbenchViewSource).toContain("showOverview");
    expect(deliveryWorkbenchViewSource).toContain("showPlanningOrders");
    expect(deliveryWorkbenchViewSource).toContain("showDemands");
    expect(deliveryWorkbenchViewSource).toContain("showProductionTasks");
    expect(deliveryWorkbenchViewSource).toContain("showPendingOrders");
    expect(deliveryWorkbenchViewSource).toContain("showAvailableBatchLots");
    expect(deliveryWorkbenchViewSource).toContain("showDeliveryDraftPool");
    expect(deliveryWorkbenchViewSource).toContain("showConfirmPlanning");
    expect(deliveryWorkbenchViewSource).toContain("showCreateDeliveryOrder");
    expect(deliveryWorkbenchViewSource).toContain("showDeliveryOrders");
    expect(deliveryWorkbenchViewSource).toContain("showDeliveryOrderDetail");
  });

  it("理单页应把待发订单和可发缸号绑定到各自的二级子页开关", () => {
    expect(deliveryWorkbenchViewSource).toContain('<section v-if="showPendingOrders" class="panel">');
    expect(deliveryWorkbenchViewSource).toContain('<section v-if="showAvailableBatchLots" class="panel">');
  });

  it("理单页的已建发货单列表应接入独立分页查询", () => {
    expect(deliveryWorkbenchViewSource).toContain("fetchDeliveryOrdersPage");
    expect(deliveryWorkbenchViewSource).toContain("deliveryOrdersTotal");
    expect(deliveryWorkbenchViewSource).toContain("deliveryOrdersCurrentPage");
    expect(deliveryWorkbenchViewSource).toContain("deliveryOrdersPageSize");
    expect(deliveryWorkbenchViewSource).toContain("el-pagination");
  });

  it("理单页的在产任务列表应接入独立分页查询", () => {
    expect(deliveryWorkbenchViewSource).toContain("fetchDeliveryProductionTasksPage");
    expect(deliveryWorkbenchViewSource).toContain("productionTasksCurrentPage");
    expect(deliveryWorkbenchViewSource).toContain("productionTasksPageSize");
    expect(deliveryWorkbenchViewSource).toContain("productionTasksTotal");
    expect(deliveryWorkbenchViewSource).toContain("handleProductionTasksCurrentPageChange");
    expect(deliveryWorkbenchViewSource).toContain("handleProductionTasksPageSizeChange");
  });

  it("理单页的待理单订单列表应接入独立分页查询", () => {
    expect(deliveryWorkbenchViewSource).toContain("fetchDeliveryPlanningOrdersPage");
    expect(deliveryWorkbenchViewSource).toContain("planningOrdersCurrentPage");
    expect(deliveryWorkbenchViewSource).toContain("planningOrdersPageSize");
    expect(deliveryWorkbenchViewSource).toContain("planningOrdersTotal");
    expect(deliveryWorkbenchViewSource).toContain("handlePlanningOrdersCurrentPageChange");
    expect(deliveryWorkbenchViewSource).toContain("handlePlanningOrdersPageSizeChange");
  });

  it("理单页的缺口明细应接入独立分页查询", () => {
    expect(deliveryWorkbenchViewSource).toContain("fetchDeliveryDemandsPage");
    expect(deliveryWorkbenchViewSource).toContain("demandsCurrentPage");
    expect(deliveryWorkbenchViewSource).toContain("demandsPageSize");
    expect(deliveryWorkbenchViewSource).toContain("demandsTotal");
    expect(deliveryWorkbenchViewSource).toContain("handleDemandsCurrentPageChange");
    expect(deliveryWorkbenchViewSource).toContain("handleDemandsPageSizeChange");
  });

  it("理单页的可发缸号列表应接入独立分页查询", () => {
    expect(deliveryWorkbenchViewSource).toContain("fetchDeliveryAvailableBatchLotsPage");
    expect(deliveryWorkbenchViewSource).toContain("availableBatchLotsCurrentPage");
    expect(deliveryWorkbenchViewSource).toContain("availableBatchLotsPageSize");
    expect(deliveryWorkbenchViewSource).toContain("availableBatchLotsTotal");
    expect(deliveryWorkbenchViewSource).toContain("handleAvailableBatchLotsCurrentPageChange");
    expect(deliveryWorkbenchViewSource).toContain("handleAvailableBatchLotsPageSizeChange");
  });

  it("理单页的待发订单列表应接入独立分页查询", () => {
    expect(deliveryWorkbenchViewSource).toContain("fetchDeliveryPendingOrdersPage");
    expect(deliveryWorkbenchViewSource).toContain("pendingOrdersCurrentPage");
    expect(deliveryWorkbenchViewSource).toContain("pendingOrdersPageSize");
    expect(deliveryWorkbenchViewSource).toContain("pendingOrdersTotal");
    expect(deliveryWorkbenchViewSource).toContain("handlePendingOrdersCurrentPageChange");
    expect(deliveryWorkbenchViewSource).toContain("handlePendingOrdersPageSizeChange");
  });

  it("理单页应在页内切换订单和发货单详情后回写 query", () => {
    expect(deliveryWorkbenchViewSource).toContain("selectPlanningOrder");
    expect(deliveryWorkbenchViewSource).toContain("selectPendingOrderForDelivery");
    expect(deliveryWorkbenchViewSource).toContain("selectDeliveryOrder");
    expect(deliveryWorkbenchViewSource).toContain("updateRoutePlanningOrdersPageState");
    expect(deliveryWorkbenchViewSource).toContain("updateRoutePendingOrdersPageState");
    expect(deliveryWorkbenchViewSource).toContain("updateRouteDeliveryOrderState");
    expect(deliveryWorkbenchViewSource).toContain("orderNo:");
    expect(deliveryWorkbenchViewSource).toContain("deliveryNo: selectedDeliveryNo.value || undefined");
  });
});
