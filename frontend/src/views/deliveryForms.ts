import type {
  CreateDeliveryOrderBatchPayload,
  CreateDeliveryOrderPayload
} from "../api/client";

export type DeliveryOrderFormState = {
  deliveryNo: string;
  orderLineKey: string;
  allocations: Array<{
    batchNo: string;
    quantity: string;
  }>;
};

export type DeliveryPendingOrderOption = {
  orderNo: string;
  itemCode: string;
  pendingQty: string;
};

export type DeliveryBatchLotOption = {
  batchNo: string;
  itemCode: string;
  availableQty: string;
  inboundAt?: string | null;
};

export type DeliveryAllocationSortMode = "BATCH_NO_ASC" | "INBOUND_AT_ASC";
export type DeliveryBatchDraftSplitMode = "ONE_BATCH_PER_LOT" | "MERGE_BY_LIMIT" | "BALANCE_BY_TARGET_COUNT" | "LIMIT_BY_TARGET_QTY";
export type DeliveryDraftOrderLineStatus = "NOT_STARTED" | "IN_PROGRESS" | "COMPLETED";
export type DeliveryDraftAllocation = {
  batchNo: string;
  quantity: string;
};
export type DeliveryBatchDraftState = {
  batchDraftKey: string;
  batchDraftVersion: number;
  label: string;
  lastSubmitStatus?: "FAILED" | null;
  lastSubmitMessage?: string;
  deliveryNo?: string;
  allocations: DeliveryDraftAllocation[];
};
export type DeliveryDraftOrderLineState = {
  orderLineKey: string;
  batchLotOrderFilter: string;
  activeBatchDraftKey?: string;
  batchDrafts?: DeliveryBatchDraftState[];
  deliveryNo?: string;
  allocations: DeliveryDraftAllocation[];
};
export type DeliveryDraftSnapshot = {
  draftKey: string;
  draftVersion: number;
  isPrimary: boolean;
  orderNo: string;
  productName: string;
  colorName: string | null;
  pendingQty: string;
  itemCode: string;
  batchLotOrderFilter: string;
  deliveryNo: string;
  label: string;
  allocations: DeliveryDraftAllocation[];
  submittedOrderLineCount: number;
  orderLineKeys: string[];
  activeOrderLineKey: string;
  orderLineDrafts: DeliveryDraftOrderLineState[];
};

type DeliveryDraftOrderContainer = {
  orderLineKeys: string[];
  activeOrderLineKey: string;
  orderLineDrafts: DeliveryDraftOrderLineState[];
};

type DeliveryDraftVersionLike = {
  draftKey: string;
  draftVersion: number;
  isPrimary: boolean;
  orderLineKey: string;
};

export function calculateDeliveryQuickFill(input: {
  availableQty: string;
  pendingQty: string;
  allocatedQty: number;
  currentAllocationQty: string;
}) {
  const availableQty = Number(input.availableQty);
  const pendingQty = Number(input.pendingQty);
  const currentAllocationQty = Number(input.currentAllocationQty.trim());
  const effectiveCurrentAllocationQty =
    Number.isFinite(currentAllocationQty) && currentAllocationQty > 0
      ? currentAllocationQty
      : 0;
  const remainingPendingQtyValue = Math.max(
    pendingQty - (input.allocatedQty - effectiveCurrentAllocationQty),
    0
  );
  const fillQuantity = Math.min(availableQty, remainingPendingQtyValue);
  const normalizedFillQuantity =
    Number.isFinite(fillQuantity) && fillQuantity > 0 ? fillQuantity : 0;

  return {
    quantity: normalizedFillQuantity.toFixed(2),
    hasRemainingPendingQty: remainingPendingQtyValue - normalizedFillQuantity > 0
  };
}

export function buildSuggestedDeliveryAllocations(
  pendingQty: string,
  availableBatchLots: DeliveryBatchLotOption[],
  sortMode: DeliveryAllocationSortMode = "BATCH_NO_ASC"
) {
  let remainingQty = Number(pendingQty);
  if (!Number.isFinite(remainingQty) || remainingQty <= 0) {
    return [];
  }

  const sortedBatchLots = [...availableBatchLots].sort((left, right) => {
    if (sortMode === "INBOUND_AT_ASC") {
      const leftInbound = Date.parse(left.inboundAt ?? "");
      const rightInbound = Date.parse(right.inboundAt ?? "");
      const leftHasInbound = Number.isFinite(leftInbound);
      const rightHasInbound = Number.isFinite(rightInbound);

      if (leftHasInbound && rightHasInbound && leftInbound !== rightInbound) {
        return leftInbound - rightInbound;
      }
      if (leftHasInbound !== rightHasInbound) {
        return leftHasInbound ? -1 : 1;
      }
    }

    return left.batchNo.localeCompare(right.batchNo, "zh-Hans-CN");
  });

  const allocations: Array<{ batchNo: string; quantity: string }> = [];
  for (const batchLot of sortedBatchLots) {
    const availableQty = Number(batchLot.availableQty);
    if (!Number.isFinite(availableQty) || availableQty <= 0) {
      continue;
    }

    const allocationQty = Math.min(availableQty, remainingQty);
    if (allocationQty <= 0) {
      continue;
    }

    allocations.push({
      batchNo: batchLot.batchNo,
      quantity: allocationQty.toFixed(2)
    });
    remainingQty -= allocationQty;
    if (remainingQty <= 0) {
      break;
    }
  }

  return allocations;
}

export function buildDeliveryOrderKey(orderNo: string, itemCode: string) {
  return `${orderNo.trim()}::${itemCode.trim()}`;
}

export function resolveDeliveryDraftOrderNos(input: { orderNo: string; orderLineKeys: string[] }) {
  const orderNos = input.orderLineKeys
    .map((orderLineKey) => orderLineKey.split("::")[0]?.trim() ?? "")
    .filter((orderNo) => orderNo.length > 0);
  if (orderNos.length === 0) {
    return [input.orderNo.trim()].filter((orderNo) => orderNo.length > 0);
  }
  return [...new Set(orderNos)];
}

export function summarizeDeliveryDraftOrderNos(input: { orderNo: string; orderLineKeys: string[] }) {
  const orderNos = resolveDeliveryDraftOrderNos(input);
  if (orderNos.length <= 1) {
    return orderNos[0] ?? input.orderNo.trim();
  }
  return `${orderNos[0]} 等 ${orderNos.length} 个订单`;
}

export function summarizeDeliveryDraftPendingOrderMetrics<
  T extends {
    orderNo: string;
    itemCode: string;
    pendingQty: string;
    customerName?: string;
    orderQty?: string;
    shippedQty?: string;
  }
>(
  draft: { orderNo: string; orderLineKeys: string[] },
  pendingOrders: T[]
) {
  const matchedOrders = resolveDeliveryDraftMatchedOrders(draft, pendingOrders);
  if (matchedOrders.length === 0) {
    return {
      customerSummary: "",
      orderQty: "",
      shippedQty: "",
      pendingQty: ""
    };
  }

  const customerNames = [...new Set(matchedOrders.map((order) => order.customerName?.trim() ?? "").filter(Boolean))];
  const orderQty = matchedOrders.reduce((sum, order) => sum + Number(order.orderQty ?? "0"), 0);
  const shippedQty = matchedOrders.reduce((sum, order) => sum + Number(order.shippedQty ?? "0"), 0);
  const pendingQty = matchedOrders.reduce((sum, order) => sum + Number(order.pendingQty ?? "0"), 0);

  return {
    customerSummary:
      customerNames.length <= 1
        ? (customerNames[0] ?? "")
        : `${customerNames[0]} 等 ${customerNames.length} 个客户`,
    orderQty: orderQty.toFixed(2),
    shippedQty: shippedQty.toFixed(2),
    pendingQty: pendingQty.toFixed(2)
  };
}

export function summarizeDeliveryDraftPendingOrderMeta<
  T extends {
    orderNo: string;
    itemCode: string;
    pendingQty: string;
    deliveryDueDate?: string | null;
    status?: string;
    remark?: string;
  }
>(
  draft: { orderNo: string; orderLineKeys: string[] },
  pendingOrders: T[]
) {
  const matchedOrders = resolveDeliveryDraftMatchedOrders(draft, pendingOrders);
  if (matchedOrders.length === 0) {
    return {
      deliveryDueDate: null,
      status: "",
      remark: ""
    };
  }

  const dueDates = matchedOrders
    .map((order) => order.deliveryDueDate?.trim() ?? "")
    .filter((value) => value.length > 0)
    .sort();
  const statuses = [...new Set(matchedOrders.map((order) => order.status?.trim() ?? "").filter(Boolean))];
  const remarks = [...new Set(matchedOrders.map((order) => order.remark?.trim() ?? "").filter(Boolean))];

  return {
    deliveryDueDate: dueDates[0] ?? null,
    status: statuses.length <= 1 ? (statuses[0] ?? "—") : "多订单混合",
    remark: remarks.length <= 1 ? (remarks[0] ?? "—") : "多订单汇总"
  };
}

export function summarizeDeliveryDraftProductMeta<
  T extends {
    orderNo: string;
    itemCode: string;
    pendingQty: string;
    productName?: string;
    colorName?: string | null;
  }
>(
  draft: { orderNo: string; orderLineKeys: string[] },
  pendingOrders: T[]
) {
  const matchedOrders = resolveDeliveryDraftMatchedOrders(draft, pendingOrders);

  const productNames = [...new Set(matchedOrders.map((order) => order.productName?.trim() ?? "").filter(Boolean))];
  const colorNames = [...new Set(matchedOrders.map((order) => order.colorName?.trim() ?? "").filter(Boolean))];

  return {
    productSummary: productNames.length <= 1 ? (productNames[0] ?? "") : "多款混合",
    colorSummary: colorNames.length <= 1 ? (colorNames[0] ?? "") : "多颜色混合"
  };
}

export function summarizeDeliveryDraftAllocationSummary<
  T extends {
    orderNo: string;
    orderLineKeys: string[];
    orderLineDrafts: Array<{
      orderLineKey: string;
      batchDrafts?: Array<{ batchDraftKey: string }>;
    }>;
  },
  U extends DeliveryPendingOrderOption,
  V extends DeliveryBatchLotOption
>(draft: T, pendingOrders: U[], availableBatchLots: V[]) {
  const matchedOrders = resolveDeliveryDraftMatchedOrders(draft, pendingOrders);
  const totalPendingQty = matchedOrders.reduce((sum, order) => sum + Number(order.pendingQty ?? "0"), 0);

  const availableQtyByOrderLineKey = draft.orderLineKeys.reduce((sum, orderLineKey) => {
    const pendingOrder = findDeliveryPendingOrderByKey(pendingOrders, orderLineKey);
    if (!pendingOrder) {
      return sum;
    }
    const orderLineAvailableQty = availableBatchLots
      .filter((lot) => lot.itemCode === pendingOrder.itemCode)
      .reduce((lotSum, lot) => lotSum + Number(lot.availableQty ?? "0"), 0);
    return sum + orderLineAvailableQty;
  }, 0);

  const totalBatchDraftCount = draft.orderLineDrafts.reduce((sum, orderLine) => {
    const batchDraftCount = orderLine.batchDrafts?.length ?? 0;
    return sum + (batchDraftCount > 0 ? batchDraftCount : 1);
  }, 0);

  return {
    totalPendingQty: totalPendingQty.toFixed(2),
    totalAvailableQty: availableQtyByOrderLineKey.toFixed(2),
    totalBatchDraftCount: String(totalBatchDraftCount)
  };
}

export function summarizeDeliveryDraftCoverage<
  T extends {
    orderNo: string;
    orderLineKeys: string[];
    orderLineDrafts: Array<{
      orderLineKey: string;
      allocations: DeliveryDraftAllocation[];
      batchDrafts?: Array<{ allocations: DeliveryDraftAllocation[] }>;
    }>;
  },
  U extends DeliveryPendingOrderOption
>(draft: T, pendingOrders: U[]) {
  let uncoveredOrderLineCount = 0;
  let insufficientOrderLineCount = 0;
  let totalAllocatedQty = 0;
  let totalUncoveredQty = 0;

  for (const orderLineKey of draft.orderLineKeys) {
    const pendingOrder = findDeliveryPendingOrderByKey(pendingOrders, orderLineKey);
    if (!pendingOrder) {
      continue;
    }

    const pendingQty = Number(pendingOrder.pendingQty ?? "0");
    const orderLine = draft.orderLineDrafts.find((item) => item.orderLineKey === orderLineKey);
    const sourceAllocations = orderLine?.batchDrafts?.length
      ? orderLine.batchDrafts.flatMap((batchDraft) => batchDraft.allocations)
      : (orderLine?.allocations ?? []);
    const allocatedQty = sourceAllocations.reduce((sum, allocation) => {
      const quantity = Number(allocation.quantity?.trim() ?? "");
      if (!Number.isFinite(quantity) || quantity <= 0) {
        return sum;
      }
      return sum + quantity;
    }, 0);

    totalAllocatedQty += allocatedQty;
    const uncoveredQty = Math.max(pendingQty - allocatedQty, 0);
    totalUncoveredQty += uncoveredQty;

    if (allocatedQty <= 0) {
      uncoveredOrderLineCount += 1;
      insufficientOrderLineCount += 1;
      continue;
    }

    if (allocatedQty < pendingQty) {
      uncoveredOrderLineCount += 1;
      insufficientOrderLineCount += 1;
    }
  }

  return {
    uncoveredOrderLineCount: String(uncoveredOrderLineCount),
    insufficientOrderLineCount: String(insufficientOrderLineCount),
    totalAllocatedQty: totalAllocatedQty.toFixed(2),
    totalUncoveredQty: totalUncoveredQty.toFixed(2)
  };
}

export function summarizeDeliveryDraftOrderLineCoverage<
  T extends {
    allocations: DeliveryDraftAllocation[];
    batchDrafts?: Array<{ allocations: DeliveryDraftAllocation[] }>;
  },
  U extends DeliveryPendingOrderOption
>(orderLine: T, pendingOrder: U | null) {
  const pendingQty = Number(pendingOrder?.pendingQty ?? "0");
  const sourceAllocations = orderLine.batchDrafts?.length
    ? orderLine.batchDrafts.flatMap((batchDraft) => batchDraft.allocations)
    : orderLine.allocations;
  const allocatedQty = sourceAllocations.reduce((sum, allocation) => {
    const quantity = Number(allocation.quantity?.trim() ?? "");
    if (!Number.isFinite(quantity) || quantity <= 0) {
      return sum;
    }
    return sum + quantity;
  }, 0);
  const readyBatchCount = (orderLine.batchDrafts ?? []).filter(
    (batchDraft) => getDeliveryDraftOrderLineStatus(batchDraft) === "COMPLETED"
  ).length;
  const totalBatchCount = orderLine.batchDrafts?.length ?? 1;
  const uncoveredQty = Math.max(pendingQty - allocatedQty, 0);
  const coverageRate = pendingQty > 0
    ? `${Math.max(0, Math.min(100, Math.round((allocatedQty / pendingQty) * 100)))}%`
    : "0%";

  return {
    allocatedQty: allocatedQty.toFixed(2),
    uncoveredQty: uncoveredQty.toFixed(2),
    readyBatchCount: String(readyBatchCount),
    totalBatchCount: String(totalBatchCount),
    coverageRate
  };
}

export function summarizeDeliveryDraftUnreadyOrderLines<
  T extends {
    orderLineKeys: string[];
    orderLineDrafts: DeliveryDraftOrderLineState[];
  },
  U extends DeliveryPendingOrderOption
>(draft: T, pendingOrders: U[]) {
  const labels = draft.orderLineKeys.filter((orderLineKey) => {
    const orderLine = draft.orderLineDrafts.find((item) => item.orderLineKey === orderLineKey);
    if (!orderLine) {
      return true;
    }
    const coverage = summarizeDeliveryDraftOrderLineCoverage(
      orderLine,
      findDeliveryPendingOrderByKey(pendingOrders, orderLineKey)
    );
    return Number(coverage.readyBatchCount) === 0;
  });

  return {
    count: String(labels.length),
    labels
  };
}

export function summarizeDeliveryDraftOrderLineBatchRatios<
  T extends {
    batchDrafts?: Array<{
      label: string;
      allocations: DeliveryDraftAllocation[];
    }>;
  },
  U extends DeliveryPendingOrderOption
>(orderLine: T, pendingOrder: U | null) {
  const pendingQty = Number(pendingOrder?.pendingQty ?? "0");
  return (orderLine.batchDrafts ?? []).map((batchDraft) => {
    const allocatedQty = batchDraft.allocations.reduce((sum, allocation) => {
      const quantity = Number(allocation.quantity?.trim() ?? "");
      if (!Number.isFinite(quantity) || quantity <= 0) {
        return sum;
      }
      return sum + quantity;
    }, 0);
    const ratio = pendingQty > 0
      ? `${Math.max(0, Math.min(100, Math.round((allocatedQty / pendingQty) * 100)))}%`
      : "0%";
    return `${batchDraft.label} ${ratio}`;
  });
}

export function summarizeDeliveryDraftOrderLineBatchRatioHighlights<
  T extends {
    batchDrafts?: Array<{
      label: string;
      allocations: DeliveryDraftAllocation[];
    }>;
  },
  U extends DeliveryPendingOrderOption
>(orderLine: T, pendingOrder: U | null) {
  const ratios = summarizeDeliveryDraftOrderLineBatchRatios(orderLine, pendingOrder);
  let dominantBatchLabel = "";
  let dominantBatchRatio = "0%";
  let dominantValue = -1;
  let zeroRatioBatchCount = 0;

  ratios.forEach((entry) => {
    const match = entry.match(/^(.*)\s+(\d+%)$/);
    if (!match) {
      return;
    }
    const label = match[1];
    const ratio = match[2];
    const numericValue = Number(ratio.replace("%", ""));
    if (numericValue === 0) {
      zeroRatioBatchCount += 1;
    }
    if (numericValue > dominantValue) {
      dominantValue = numericValue;
      dominantBatchLabel = label;
      dominantBatchRatio = ratio;
    }
  });

  return {
    dominantBatchLabel,
    dominantBatchRatio,
    zeroRatioBatchCount: String(zeroRatioBatchCount)
  };
}

export function buildDeliveryDraftOrderLineBatchRatioItems<
  T extends {
    batchDrafts?: Array<{
      label: string;
      allocations: DeliveryDraftAllocation[];
    }>;
  },
  U extends DeliveryPendingOrderOption
>(orderLine: T, pendingOrder: U | null) {
  const highlights = summarizeDeliveryDraftOrderLineBatchRatioHighlights(orderLine, pendingOrder);
  return summarizeDeliveryDraftOrderLineBatchRatios(orderLine, pendingOrder)
    .map((entry) => {
      const match = entry.match(/^(.*)\s+(\d+%)$/);
      const label = match?.[1] ?? entry;
      const ratio = match?.[2] ?? "0%";
      return {
        label,
        ratio,
        isDominant: label === highlights.dominantBatchLabel,
        isZeroRatio: ratio === "0%"
      };
    })
    .sort((left, right) => {
      const leftRatio = Number(left.ratio.replace("%", ""));
      const rightRatio = Number(right.ratio.replace("%", ""));
      if (leftRatio !== rightRatio) {
        return rightRatio - leftRatio;
      }
      return left.label.localeCompare(right.label, "zh-Hans-CN");
    });
}

export function sortDeliveryDraftOrderLinesByPriority<
  T extends DeliveryDraftOrderLineState,
  U extends DeliveryPendingOrderOption
>(orderLineDrafts: T[], pendingOrders: U[]) {
  return [...orderLineDrafts].sort((left, right) => {
    const leftPendingOrder = findDeliveryPendingOrderByKey(pendingOrders, left.orderLineKey);
    const rightPendingOrder = findDeliveryPendingOrderByKey(pendingOrders, right.orderLineKey);
    const leftCoverage = summarizeDeliveryDraftOrderLineCoverage(left, leftPendingOrder);
    const rightCoverage = summarizeDeliveryDraftOrderLineCoverage(right, rightPendingOrder);
    const leftReady = Number(leftCoverage.readyBatchCount);
    const rightReady = Number(rightCoverage.readyBatchCount);

    if (leftReady === 0 && rightReady > 0) {
      return -1;
    }
    if (rightReady === 0 && leftReady > 0) {
      return 1;
    }

    const leftUncovered = Number(leftCoverage.uncoveredQty);
    const rightUncovered = Number(rightCoverage.uncoveredQty);
    if (leftUncovered !== rightUncovered) {
      return rightUncovered - leftUncovered;
    }

    return left.orderLineKey.localeCompare(right.orderLineKey, "zh-Hans-CN");
  });
}

export function groupDeliveryDraftOrderLinesByPriority<
  T extends DeliveryDraftOrderLineState,
  U extends DeliveryPendingOrderOption
>(orderLineDrafts: T[], pendingOrders: U[]) {
  const sortedItems = sortDeliveryDraftOrderLinesByPriority(orderLineDrafts, pendingOrders);
  const groups = [
    { key: "UNREADY", items: [] as T[] },
    { key: "PARTIAL", items: [] as T[] },
    { key: "READY", items: [] as T[] }
  ];

  sortedItems.forEach((orderLine) => {
    const pendingOrder = findDeliveryPendingOrderByKey(pendingOrders, orderLine.orderLineKey);
    const coverage = summarizeDeliveryDraftOrderLineCoverage(orderLine, pendingOrder);
    const readyCount = Number(coverage.readyBatchCount);
    const uncoveredQty = Number(coverage.uncoveredQty);
    if (readyCount === 0) {
      groups[0].items.push(orderLine);
      return;
    }
    if (uncoveredQty > 0) {
      groups[1].items.push(orderLine);
      return;
    }
    groups[2].items.push(orderLine);
  });

  return groups.filter((group) => group.items.length > 0);
}

export function summarizeDeliveryDraftOrderLineGroup<
  T extends DeliveryDraftOrderLineState,
  U extends DeliveryPendingOrderOption
>(orderLineDrafts: T[], pendingOrders: U[]) {
  let totalUncoveredQty = 0;
  let totalReadyBatchCount = 0;

  orderLineDrafts.forEach((orderLine) => {
    const pendingOrder = findDeliveryPendingOrderByKey(pendingOrders, orderLine.orderLineKey);
    const coverage = summarizeDeliveryDraftOrderLineCoverage(orderLine, pendingOrder);
    totalUncoveredQty += Number(coverage.uncoveredQty);
    totalReadyBatchCount += Number(coverage.readyBatchCount);
  });

  return {
    orderLineCount: String(orderLineDrafts.length),
    totalUncoveredQty: totalUncoveredQty.toFixed(2),
    totalReadyBatchCount: String(totalReadyBatchCount)
  };
}

function resolveDeliveryDraftMatchedOrders<T extends DeliveryPendingOrderOption>(
  draft: { orderNo: string; orderLineKeys: string[] },
  pendingOrders: T[]
) {
  return draft.orderLineKeys
    .map((orderLineKey) => findDeliveryPendingOrderByKey(pendingOrders, orderLineKey))
    .filter((order): order is T => Boolean(order));
}

export function createDeliveryDraftKey(orderLineKey: string, draftVersion: number) {
  return `${orderLineKey.trim()}::v${draftVersion}`;
}

export function getNextDeliveryDraftVersion(
  draftOrderLineKeys: string[],
  targetOrderLineKey: string
) {
  return (
    draftOrderLineKeys
      .filter((orderLineKey) => orderLineKey === targetOrderLineKey)
      .length + 1
  );
}

export function buildDeliveryBatchDraftKey(orderLineKey: string, batchDraftVersion: number) {
  return `${orderLineKey.trim()}::batch${batchDraftVersion}`;
}

export function buildDefaultDeliveryBatchDraftLabel(orderLineKey: string, batchDraftVersion: number) {
  return `${orderLineKey.trim()} 发货批次 ${batchDraftVersion}`;
}

export function createEmptyDeliveryBatchDraft(input: {
  orderLineKey: string;
  batchDraftVersion: number;
  deliveryNo?: string;
  allocations?: DeliveryDraftAllocation[];
}): DeliveryBatchDraftState {
  return {
    batchDraftKey: buildDeliveryBatchDraftKey(input.orderLineKey, input.batchDraftVersion),
    batchDraftVersion: input.batchDraftVersion,
    label: buildDefaultDeliveryBatchDraftLabel(input.orderLineKey, input.batchDraftVersion),
    lastSubmitStatus: null,
    lastSubmitMessage: "",
    deliveryNo: input.deliveryNo ?? "",
    allocations: input.allocations?.map((allocation) => ({ ...allocation })) ?? [{ batchNo: "", quantity: "" }]
  };
}

function cloneDeliveryDraftAllocations(allocations: DeliveryDraftAllocation[]) {
  return allocations.map((allocation) => ({ ...allocation }));
}

function cloneDeliveryBatchDraft(batchDraft: DeliveryBatchDraftState): DeliveryBatchDraftState {
  return {
    ...batchDraft,
    allocations: cloneDeliveryDraftAllocations(batchDraft.allocations)
  };
}

function normalizeDeliveryDraftOrderLineState(orderLine: DeliveryDraftOrderLineState) {
  const existingBatchDrafts = orderLine.batchDrafts?.length
    ? orderLine.batchDrafts.map((batchDraft) => cloneDeliveryBatchDraft(batchDraft))
    : [
        {
          ...createEmptyDeliveryBatchDraft({ orderLineKey: orderLine.orderLineKey, batchDraftVersion: 1 }),
          deliveryNo: orderLine.deliveryNo ?? "",
          allocations: cloneDeliveryDraftAllocations(orderLine.allocations)
        }
      ];
  const activeBatchDraftKey = orderLine.activeBatchDraftKey?.trim() || existingBatchDrafts[0].batchDraftKey;
  const activeBatchDraft =
    existingBatchDrafts.find((batchDraft) => batchDraft.batchDraftKey === activeBatchDraftKey) ?? existingBatchDrafts[0];
  return {
    ...orderLine,
    activeBatchDraftKey,
    batchDrafts: existingBatchDrafts,
    deliveryNo: activeBatchDraft.deliveryNo ?? "",
    allocations: cloneDeliveryDraftAllocations(activeBatchDraft.allocations)
  };
}

export function duplicateDeliveryBatchDraft(input: {
  source: DeliveryBatchDraftState;
  orderLineKey: string;
  nextBatchDraftVersion: number;
}): DeliveryBatchDraftState {
  return {
    batchDraftKey: buildDeliveryBatchDraftKey(input.orderLineKey, input.nextBatchDraftVersion),
    batchDraftVersion: input.nextBatchDraftVersion,
    label: buildDefaultDeliveryBatchDraftLabel(input.orderLineKey, input.nextBatchDraftVersion),
    lastSubmitStatus: null,
    lastSubmitMessage: "",
    deliveryNo: input.source.deliveryNo ?? "",
    allocations: input.source.allocations.map((allocation) => ({ ...allocation }))
  };
}

export function buildSuggestedDeliveryBatchDrafts(input: {
  orderLineKey: string;
  pendingQty: string;
  availableBatchLots: DeliveryBatchLotOption[];
  sortMode?: DeliveryAllocationSortMode;
  splitMode?: DeliveryBatchDraftSplitMode;
  maxBatchCount?: number;
  targetQtyPerBatch?: number | string;
}) {
  const suggestedAllocations = buildSuggestedDeliveryAllocations(input.pendingQty, input.availableBatchLots, input.sortMode);
  const splitMode = input.splitMode ?? "ONE_BATCH_PER_LOT";
  const parsedMaxBatchCount = Number(input.maxBatchCount);
  const maxBatchCount = Number.isFinite(parsedMaxBatchCount) ? Math.max(1, Math.floor(parsedMaxBatchCount)) : 1;
  const parsedTargetQtyPerBatch = Number(input.targetQtyPerBatch);
  const targetQtyPerBatch = Number.isFinite(parsedTargetQtyPerBatch) && parsedTargetQtyPerBatch > 0
    ? parsedTargetQtyPerBatch
    : 0;

  let allocationGroups: DeliveryDraftAllocation[][];
  if (splitMode === "MERGE_BY_LIMIT" && suggestedAllocations.length > maxBatchCount) {
    const groupSize = Math.ceil(suggestedAllocations.length / maxBatchCount);
    allocationGroups = [];
    for (let index = 0; index < suggestedAllocations.length; index += groupSize) {
      allocationGroups.push(
        suggestedAllocations.slice(index, index + groupSize).map((allocation) => ({
          batchNo: allocation.batchNo,
          quantity: allocation.quantity
        }))
      );
    }
  } else if (splitMode === "BALANCE_BY_TARGET_COUNT" && suggestedAllocations.length > maxBatchCount) {
    allocationGroups = [];
    const totalQty = suggestedAllocations.reduce((sum, allocation) => sum + Number(allocation.quantity), 0);
    const targetQtyPerBatch = totalQty / maxBatchCount;
    let currentGroup: DeliveryDraftAllocation[] = [];
    let currentGroupQty = 0;

    suggestedAllocations.forEach((allocation, index) => {
      const allocationQty = Number(allocation.quantity);
      const remainingAllocations = suggestedAllocations.length - index;
      const remainingGroups = maxBatchCount - allocationGroups.length;
      currentGroup.push({
        batchNo: allocation.batchNo,
        quantity: allocation.quantity
      });
      currentGroupQty += allocationQty;

      const shouldCloseGroup =
        allocationGroups.length < maxBatchCount - 1 &&
        (currentGroupQty >= targetQtyPerBatch || remainingAllocations <= remainingGroups - 1);
      if (shouldCloseGroup) {
        allocationGroups.push(currentGroup);
        currentGroup = [];
        currentGroupQty = 0;
      }
    });

    if (currentGroup.length > 0) {
      allocationGroups.push(currentGroup);
    }
  } else if (splitMode === "LIMIT_BY_TARGET_QTY" && targetQtyPerBatch > 0) {
    allocationGroups = [];
    let currentGroup: DeliveryDraftAllocation[] = [];
    let currentGroupQty = 0;

    suggestedAllocations.forEach((allocation) => {
      let remainingQty = Number(allocation.quantity);
      if (!Number.isFinite(remainingQty) || remainingQty <= 0) {
        return;
      }

      while (remainingQty > 0) {
        if (currentGroupQty > 0 && currentGroupQty >= targetQtyPerBatch) {
          allocationGroups.push(currentGroup);
          currentGroup = [];
          currentGroupQty = 0;
        }

        const remainingCapacity = currentGroupQty === 0
          ? targetQtyPerBatch
          : Math.max(targetQtyPerBatch - currentGroupQty, 0);
        const allocationQty = currentGroupQty === 0
          ? Math.min(remainingQty, targetQtyPerBatch)
          : Math.min(remainingQty, remainingCapacity);

        currentGroup.push({
          batchNo: allocation.batchNo,
          quantity: allocationQty.toFixed(2)
        });
        currentGroupQty += allocationQty;
        remainingQty -= allocationQty;

        if (currentGroupQty >= targetQtyPerBatch) {
          allocationGroups.push(currentGroup);
          currentGroup = [];
          currentGroupQty = 0;
        }
      }
    });

    if (currentGroup.length > 0) {
      allocationGroups.push(currentGroup);
    }
  } else {
    allocationGroups = suggestedAllocations.map((allocation) => [
      {
        batchNo: allocation.batchNo,
        quantity: allocation.quantity
      }
    ]);
  }

  return allocationGroups.map(
    (allocations, index) =>
      createEmptyDeliveryBatchDraft({
        orderLineKey: input.orderLineKey,
        batchDraftVersion: index + 1,
        allocations
      })
  );
}

export function buildDefaultDeliveryDraftLabel(orderNo: string, draftVersion: number) {
  return `${orderNo.trim()} 发货草稿 V${draftVersion}`;
}

export function isPrimaryDeliveryDraftVersion(draftVersion: number) {
  return draftVersion === 1;
}

export function findPreferredDeliveryDraftKey<
  T extends { draftKey: string; draftVersion: number; isPrimary: boolean }
>(drafts: T[]) {
  const preferredDraft = [...drafts].sort((left, right) => {
    if (left.isPrimary !== right.isPrimary) {
      return left.isPrimary ? -1 : 1;
    }
    return left.draftVersion - right.draftVersion;
  })[0];

  return preferredDraft?.draftKey ?? "";
}

export function resolvePreferredDeliveryDraftsForBatch<
  T extends DeliveryDraftVersionLike & Partial<{ orderLineKeys: string[] }>
>(drafts: T[]) {
  const sortedDrafts = [...drafts].sort((left, right) => {
    if (left.isPrimary !== right.isPrimary) {
      return left.isPrimary ? -1 : 1;
    }
    return left.draftVersion - right.draftVersion;
  });

  const coveredOrderLineKeys = new Set<string>();
  const preferredDrafts: T[] = [];
  for (const draft of sortedDrafts) {
    const relatedOrderLineKeys = draft.orderLineKeys?.length
      ? draft.orderLineKeys
      : [draft.orderLineKey];
    if (relatedOrderLineKeys.some((orderLineKey) => coveredOrderLineKeys.has(orderLineKey))) {
      continue;
    }
    preferredDrafts.push(draft);
    for (const orderLineKey of relatedOrderLineKeys) {
      coveredOrderLineKeys.add(orderLineKey);
    }
  }

  return preferredDrafts;
}

export function buildDuplicatedDeliveryDraft<T extends DeliveryDraftSnapshot>(input: {
  source: T;
  nextDraftVersion: number;
}) {
  const source = input.source;
  return {
    ...source,
    draftKey: createDeliveryDraftKey(
      buildDeliveryOrderKey(source.orderNo, source.itemCode),
      input.nextDraftVersion
    ),
    draftVersion: input.nextDraftVersion,
    isPrimary: false,
    label: buildDefaultDeliveryDraftLabel(source.orderNo, input.nextDraftVersion),
    orderLineKeys: [...source.orderLineKeys],
    submittedOrderLineCount: source.submittedOrderLineCount,
    activeOrderLineKey: source.activeOrderLineKey,
    orderLineDrafts: source.orderLineDrafts.map((orderLine) => normalizeDeliveryDraftOrderLineState(orderLine)),
    allocations: source.allocations.map((allocation) => ({ ...allocation }))
  };
}


export function upsertDeliveryDraftOrderLine<T extends DeliveryDraftOrderContainer>(
  draft: T,
  input: {
    orderLineKey: string;
    deliveryNo?: string;
    batchLotOrderFilter: string;
    allocations: DeliveryDraftAllocation[];
  }
) {
  const orderLineKey = input.orderLineKey.trim();
  if (!orderLineKey) {
    return draft;
  }

  const normalizedOrderLineDrafts = draft.orderLineDrafts.map((orderLine) => normalizeDeliveryDraftOrderLineState(orderLine));
  const existingOrderLine = normalizedOrderLineDrafts.find((orderLine) => orderLine.orderLineKey === orderLineKey);
  const batchDraft = {
    ...createEmptyDeliveryBatchDraft({ orderLineKey, batchDraftVersion: 1 }),
    deliveryNo: input.deliveryNo ?? "",
    allocations: cloneDeliveryDraftAllocations(input.allocations)
  };
  const nextOrderLineState: DeliveryDraftOrderLineState = existingOrderLine
    ? (() => {
        const activeBatchDraft = resolveActiveDeliveryBatchDraft(existingOrderLine);
        const nextBatchDrafts = activeBatchDraft
          ? existingOrderLine.batchDrafts.map((currentBatchDraft) =>
              currentBatchDraft.batchDraftKey === activeBatchDraft.batchDraftKey
                ? {
                    ...currentBatchDraft,
                    deliveryNo: input.deliveryNo ?? "",
                    allocations: cloneDeliveryDraftAllocations(input.allocations)
                  }
                : cloneDeliveryBatchDraft(currentBatchDraft)
            )
          : [batchDraft];
        return normalizeDeliveryDraftOrderLineState({
          ...existingOrderLine,
          batchLotOrderFilter: input.batchLotOrderFilter,
          activeBatchDraftKey: activeBatchDraft?.batchDraftKey ?? batchDraft.batchDraftKey,
          batchDrafts: nextBatchDrafts
        });
      })()
    : {
        orderLineKey,
        batchLotOrderFilter: input.batchLotOrderFilter,
        activeBatchDraftKey: batchDraft.batchDraftKey,
        batchDrafts: [batchDraft],
        deliveryNo: batchDraft.deliveryNo,
        allocations: cloneDeliveryDraftAllocations(batchDraft.allocations)
      };

  return {
    ...draft,
    orderLineKeys: existingOrderLine ? [...draft.orderLineKeys] : [...draft.orderLineKeys, orderLineKey],
    activeOrderLineKey: orderLineKey,
    orderLineDrafts: existingOrderLine
      ? normalizedOrderLineDrafts.map((orderLine) =>
          orderLine.orderLineKey === orderLineKey ? nextOrderLineState : orderLine
        )
      : [...draft.orderLineDrafts, nextOrderLineState]
  };
}

export function resolveActiveDeliveryDraftOrderLine<T extends DeliveryDraftOrderContainer>(draft: T) {
  const activeOrderLineKey = draft.activeOrderLineKey.trim();
  const activeOrderLine =
    draft.orderLineDrafts.find((orderLine) => orderLine.orderLineKey === activeOrderLineKey) ??
    draft.orderLineDrafts[0] ??
    null;
  return activeOrderLine ? normalizeDeliveryDraftOrderLineState(activeOrderLine) : null;
}

export function resolveActiveDeliveryBatchDraft(orderLine: DeliveryDraftOrderLineState | null) {
  if (!orderLine) {
    return null;
  }
  const activeBatchDraftKey = orderLine.activeBatchDraftKey?.trim() ?? "";
  return (
    (orderLine.batchDrafts ?? []).find((batchDraft) => batchDraft.batchDraftKey === activeBatchDraftKey) ??
    (orderLine.batchDrafts ?? [])[0] ??
    null
  );
}


export function completeDeliveryDraftOrderLine<T extends DeliveryDraftSnapshot>(draft: T) {
  const activeOrderLine = resolveActiveDeliveryDraftOrderLine(draft);
  if (!activeOrderLine) {
    return null;
  }

  const remainingOrderLineDrafts = draft.orderLineDrafts
    .map((orderLine) => normalizeDeliveryDraftOrderLineState(orderLine))
    .filter((orderLine) => orderLine.orderLineKey !== activeOrderLine.orderLineKey);
  if (remainingOrderLineDrafts.length === 0) {
    return null;
  }

  const nextActiveOrderLine = remainingOrderLineDrafts[0];
  const nextActiveBatchDraft = resolveActiveDeliveryBatchDraft(nextActiveOrderLine);
  return {
    ...draft,
    batchLotOrderFilter: nextActiveOrderLine.batchLotOrderFilter,
    deliveryNo: nextActiveBatchDraft?.deliveryNo ?? "",
    allocations:
      nextActiveBatchDraft?.allocations.map((allocation) => ({ ...allocation })) ??
      [{ batchNo: "", quantity: "" }],
    submittedOrderLineCount: draft.submittedOrderLineCount + 1,
    orderLineKeys: remainingOrderLineDrafts.map((orderLine) => orderLine.orderLineKey),
    activeOrderLineKey: nextActiveOrderLine.orderLineKey,
    orderLineDrafts: remainingOrderLineDrafts.map((orderLine) => ({
      ...orderLine,
      batchDrafts: orderLine.batchDrafts.map((batchDraft) => ({
        ...batchDraft,
        allocations: batchDraft.allocations.map((allocation) => ({ ...allocation }))
      })),
      allocations: orderLine.allocations.map((allocation) => ({ ...allocation }))
    }))
  };
}

export function resetDeliveryDraftActiveOrderLine<T extends DeliveryDraftSnapshot>(draft: T) {
  const activeOrderLine = resolveActiveDeliveryDraftOrderLine(draft);
  const activeBatchDraft = resolveActiveDeliveryBatchDraft(activeOrderLine);
  if (!activeOrderLine || !activeBatchDraft) {
    return draft;
  }

  const resetBatchDraft = {
    ...activeBatchDraft,
    deliveryNo: "",
    allocations: [{ batchNo: "", quantity: "" }]
  };
  return {
    ...draft,
    deliveryNo: resetBatchDraft.deliveryNo,
    batchLotOrderFilter: activeOrderLine.batchLotOrderFilter,
    allocations: resetBatchDraft.allocations.map((allocation) => ({ ...allocation })),
    orderLineDrafts: draft.orderLineDrafts
      .map((rawOrderLine) => normalizeDeliveryDraftOrderLineState(rawOrderLine))
      .map((orderLine) =>
        orderLine.orderLineKey === activeOrderLine.orderLineKey
          ? {
              ...orderLine,
              deliveryNo: resetBatchDraft.deliveryNo,
              allocations: resetBatchDraft.allocations.map((allocation) => ({ ...allocation })),
              batchDrafts: orderLine.batchDrafts.map((batchDraft) =>
                batchDraft.batchDraftKey === resetBatchDraft.batchDraftKey
                  ? {
                      ...resetBatchDraft,
                      allocations: resetBatchDraft.allocations.map((allocation) => ({ ...allocation }))
                    }
                  : {
                      ...batchDraft,
                      allocations: batchDraft.allocations.map((allocation) => ({ ...allocation }))
                    }
              )
            }
          : {
              ...orderLine,
              batchDrafts: orderLine.batchDrafts.map((batchDraft) => ({
                ...batchDraft,
                allocations: batchDraft.allocations.map((allocation) => ({ ...allocation }))
              })),
              allocations: orderLine.allocations.map((allocation) => ({ ...allocation }))
            }
      )
  };
}


export function resolveDeliveryDraftPendingOrder<
  T extends DeliveryDraftOrderContainer,
  U extends DeliveryPendingOrderOption & {
    productName?: string;
    colorName?: string | null;
    remark?: string;
  }
>(draft: T, pendingOrders: U[]) {
  const activeOrderLine = resolveActiveDeliveryDraftOrderLine(draft);
  if (!activeOrderLine) {
    return null;
  }

  return findDeliveryPendingOrderByKey(pendingOrders, activeOrderLine.orderLineKey);
}

export function getDeliveryDraftOrderLineStatus(input: {
  allocations: Array<{ batchNo: string; quantity: string }>;
}): DeliveryDraftOrderLineStatus {
  const hasBatchNo = input.allocations.some((allocation) => allocation.batchNo.trim().length > 0);
  const hasQuantity = input.allocations.some((allocation) => allocation.quantity.trim().length > 0);

  if (!hasBatchNo && !hasQuantity) {
    return "NOT_STARTED";
  }
  if (hasBatchNo && hasQuantity) {
    return "COMPLETED";
  }
  return "IN_PROGRESS";
}

export function summarizeDeliveryBatchDraft(input: {
  pendingQty: string;
  allocations: Array<{ batchNo: string; quantity: string }>;
}) {
  const pendingQty = Number(input.pendingQty);
  const allocatedQty = input.allocations.reduce((sum, allocation) => {
    const quantity = Number(allocation.quantity.trim());
    if (!Number.isFinite(quantity) || quantity <= 0) {
      return sum;
    }
    return sum + quantity;
  }, 0);
  const normalizedAllocatedQty = Number.isFinite(allocatedQty) ? allocatedQty : 0;
  const normalizedPendingQty = Number.isFinite(pendingQty) ? pendingQty : 0;
  return {
    allocatedQty: normalizedAllocatedQty.toFixed(2),
    remainingQty: Math.max(normalizedPendingQty - normalizedAllocatedQty, 0).toFixed(2),
    isReady: normalizedAllocatedQty > 0 && normalizedAllocatedQty <= normalizedPendingQty
  };
}

export function summarizeDeliveryDraftProgress(input: {
  submittedOrderLineCount: number;
  orderLineDrafts: Array<{ allocations: Array<{ batchNo: string; quantity: string }> }>;
}) {
  const statusSummary = input.orderLineDrafts.reduce(
    (summary, orderLine) => {
      switch (getDeliveryDraftOrderLineStatus(orderLine)) {
        case "COMPLETED":
          summary.completedOrderLines += 1;
          break;
        case "IN_PROGRESS":
          summary.inProgressOrderLines += 1;
          break;
        case "NOT_STARTED":
        default:
          summary.notStartedOrderLines += 1;
          break;
      }
      return summary;
    },
    {
      notStartedOrderLines: 0,
      inProgressOrderLines: 0,
      completedOrderLines: 0
    }
  );

  return {
    totalOrderLines: input.orderLineDrafts.length,
    submittedOrderLines: input.submittedOrderLineCount,
    pendingOrderLines: input.orderLineDrafts.length,
    ...statusSummary
  };
}

export function syncDeliveryDraftSnapshots<
  T extends DeliveryDraftSnapshot & Partial<{
    customerName: string;
    orderQty: string;
    shippedQty: string;
    deliveryDueDate: string | null;
    remark: string;
    status: string;
  }>,
  U extends DeliveryPendingOrderOption & {
    customerName?: string;
    productName?: string;
    colorName?: string | null;
    orderQty?: string;
    shippedQty?: string;
    deliveryDueDate?: string | null;
    remark?: string;
    status?: string;
  }
>(drafts: T[], pendingOrders: U[]) {
  return drafts.map((draft) => {
    const matchedOrder = findDeliveryPendingOrderByKey(
      pendingOrders,
      buildDeliveryOrderKey(draft.orderNo, draft.itemCode)
    );
    if (!matchedOrder) {
      return draft;
    }

    return {
      ...draft,
      orderNo: matchedOrder.orderNo,
      itemCode: matchedOrder.itemCode,
      customerName: matchedOrder.customerName ?? draft.customerName,
      productName: matchedOrder.productName ?? draft.productName,
      colorName: matchedOrder.colorName ?? draft.colorName,
      pendingQty: matchedOrder.pendingQty,
      orderQty: matchedOrder.orderQty ?? draft.orderQty,
      shippedQty: matchedOrder.shippedQty ?? draft.shippedQty,
      deliveryDueDate: matchedOrder.deliveryDueDate ?? draft.deliveryDueDate,
      remark: matchedOrder.remark ?? draft.remark,
      status: matchedOrder.status ?? draft.status
    };
  });
}

export function findDeliveryPendingOrderByKey<T extends DeliveryPendingOrderOption>(
  pendingOrders: T[],
  orderLineKey: string
): T | null {
  return (
    pendingOrders.find(
      (order) => buildDeliveryOrderKey(order.orderNo, order.itemCode) === orderLineKey
    ) ?? null
  );
}

type DeliveryOrderSubmissionInput = {
  deliveryNo?: string;
  orderLineKey: string;
  allocations: Array<{
    batchNo: string;
    quantity: string;
  }>;
};

export function buildDeliveryOrderSubmission(
  form: DeliveryOrderFormState,
  pendingOrders: DeliveryPendingOrderOption[],
  availableBatchLots: DeliveryBatchLotOption[]
): CreateDeliveryOrderPayload {
  return buildDeliveryOrderSubmissionInput(form, pendingOrders, availableBatchLots);
}

export function buildSingleDeliveryRequestNo(input: {
  orderLineKey: string;
  deliveryNo?: string;
  allocations?: Array<{ batchNo: string; quantity: string }>;
}) {
  return `REQ-SINGLE-${buildStableRequestHash(
    [
      input.orderLineKey.trim(),
      normalizeOptionalText(input.deliveryNo ?? ""),
      serializeDeliveryAllocations(input.allocations ?? [])
    ].join("|")
  )}`;
}

export function buildDeliveryDraftBatchRequestNo(input: {
  orderNo: string;
  lines: Array<{
    itemCode: string;
    deliveryNo?: string;
    allocations: Array<{ batchNo: string; quantity: string }>;
  }>;
}) {
  const normalizedLines = input.lines
    .map((line) =>
      [
        line.itemCode.trim(),
        normalizeOptionalText(line.deliveryNo ?? ""),
        serializeDeliveryAllocations(line.allocations)
      ].join("|")
    )
    .sort();
  return `REQ-BATCH-${buildStableRequestHash([input.orderNo.trim(), ...normalizedLines].join("||"))}`;
}

export function buildDeliveryDraftBatchSubmission(
  draft: {
    orderNo: string;
    orderLineDrafts: DeliveryDraftOrderLineState[];
  },
  pendingOrders: DeliveryPendingOrderOption[],
  availableBatchLots: DeliveryBatchLotOption[]
): CreateDeliveryOrderBatchPayload {
  if (draft.orderLineDrafts.length === 0) {
    throw new Error("当前草稿没有可提交的订单行");
  }

  const lines = draft.orderLineDrafts.map((orderLine) => normalizeDeliveryDraftOrderLineState(orderLine)).map((orderLine) => {
    if (getDeliveryDraftOrderLineStatus(orderLine) !== "COMPLETED") {
      throw new Error("当前草稿仍有订单行未完成分配");
    }

    const submission = buildDeliveryOrderSubmissionInput(
      {
        deliveryNo: orderLine.deliveryNo,
        orderLineKey: orderLine.orderLineKey,
        allocations: orderLine.allocations
      },
      pendingOrders,
      availableBatchLots
    );
    if (submission.orderNo !== draft.orderNo) {
      throw new Error("当前草稿仅支持同一订单下的多条订单行");
    }

    return submission.deliveryNo
      ? {
          deliveryNo: submission.deliveryNo,
          itemCode: submission.itemCode,
          allocations: submission.allocations
        }
      : {
          itemCode: submission.itemCode,
          allocations: submission.allocations
        };
  });

  return {
    requestNo: buildDeliveryDraftBatchRequestNo({ orderNo: draft.orderNo, lines }),
    orderNo: draft.orderNo,
    lines
  };
}

export function buildDeliveryDraftBatchSubmissions(
  draft: {
    orderNo: string;
    orderLineDrafts: DeliveryDraftOrderLineState[];
  },
  pendingOrders: DeliveryPendingOrderOption[],
  availableBatchLots: DeliveryBatchLotOption[]
) {
  if (draft.orderLineDrafts.length === 0) {
    throw new Error("当前草稿没有可提交的订单行");
  }

  const groupedLines = new Map<string, CreateDeliveryOrderBatchPayload["lines"]>();
  draft.orderLineDrafts
    .map((orderLine) => normalizeDeliveryDraftOrderLineState(orderLine))
    .forEach((orderLine) => {
      if (getDeliveryDraftOrderLineStatus(orderLine) !== "COMPLETED") {
        throw new Error("当前草稿仍有订单行未完成分配");
      }

      const submission = buildDeliveryOrderSubmissionInput(
        {
          deliveryNo: orderLine.deliveryNo,
          orderLineKey: orderLine.orderLineKey,
          allocations: orderLine.allocations
        },
        pendingOrders,
        availableBatchLots
      );

      const lines = groupedLines.get(submission.orderNo) ?? [];
      lines.push(
        submission.deliveryNo
          ? {
              deliveryNo: submission.deliveryNo,
              itemCode: submission.itemCode,
              allocations: submission.allocations
            }
          : {
              itemCode: submission.itemCode,
              allocations: submission.allocations
            }
      );
      groupedLines.set(submission.orderNo, lines);
    });

  return [...groupedLines.entries()].map(([orderNo, lines]) => ({
    requestNo: buildDeliveryDraftBatchRequestNo({ orderNo, lines }),
    orderNo,
    lines
  }));
}

export function buildDeliveryOrderLineBatchSubmissionPlan(
  orderLine: DeliveryDraftOrderLineState,
  pendingOrders: DeliveryPendingOrderOption[],
  availableBatchLots: DeliveryBatchLotOption[]
) {
  const normalizedOrderLine = normalizeDeliveryDraftOrderLineState(orderLine);
  return normalizedOrderLine.batchDrafts
    .filter((batchDraft) => getDeliveryDraftOrderLineStatus(batchDraft) === "COMPLETED")
    .map((batchDraft) => ({
      batchDraftKey: batchDraft.batchDraftKey,
      payload: buildDeliveryOrderSubmissionInput(
        {
          deliveryNo: batchDraft.deliveryNo,
          orderLineKey: normalizedOrderLine.orderLineKey,
          allocations: batchDraft.allocations
        },
        pendingOrders,
        availableBatchLots
      )
    }));
}

export function retainDeliveryDraftOrderLines<T extends DeliveryDraftSnapshot>(
  draft: T,
  failedOrderLineKeys: Set<string>
) {
  const remainingOrderLineDrafts = draft.orderLineDrafts
    .map((orderLine) => normalizeDeliveryDraftOrderLineState(orderLine))
    .flatMap((orderLine) => {
      if (failedOrderLineKeys.has(orderLine.orderLineKey)) {
        return [orderLine];
      }

      const activeBatchDraft = resolveActiveDeliveryBatchDraft(orderLine);
      const remainingBatchDrafts =
        activeBatchDraft && orderLine.batchDrafts.length > 1
          ? orderLine.batchDrafts.filter((batchDraft) => batchDraft.batchDraftKey !== activeBatchDraft.batchDraftKey)
          : [];
      if (remainingBatchDrafts.length === 0) {
        return [];
      }

      return [
        normalizeDeliveryDraftOrderLineState({
          ...orderLine,
          activeBatchDraftKey: remainingBatchDrafts[0].batchDraftKey,
          batchDrafts: remainingBatchDrafts
        })
      ];
    });
  if (remainingOrderLineDrafts.length === 0) {
    return null;
  }

  const nextActiveOrderLine = remainingOrderLineDrafts[0];
  const nextActiveBatchDraft = resolveActiveDeliveryBatchDraft(nextActiveOrderLine);
  const succeededOrderLineCount = draft.orderLineDrafts.filter((orderLine) => {
    if (failedOrderLineKeys.has(orderLine.orderLineKey)) {
      return false;
    }
    const normalizedOrderLine = normalizeDeliveryDraftOrderLineState(orderLine);
    const activeBatchDraft = resolveActiveDeliveryBatchDraft(normalizedOrderLine);
    return !(activeBatchDraft && normalizedOrderLine.batchDrafts.length > 1);
  }).length;

  return {
    ...draft,
    deliveryNo: nextActiveBatchDraft?.deliveryNo ?? nextActiveOrderLine.deliveryNo ?? "",
    batchLotOrderFilter: nextActiveOrderLine.batchLotOrderFilter,
    allocations:
      nextActiveBatchDraft?.allocations.map((allocation) => ({ ...allocation })) ??
      nextActiveOrderLine.allocations.map((allocation) => ({ ...allocation })),
    submittedOrderLineCount: draft.submittedOrderLineCount + succeededOrderLineCount,
    orderLineKeys: remainingOrderLineDrafts.map((orderLine) => orderLine.orderLineKey),
    activeOrderLineKey: nextActiveOrderLine.orderLineKey,
    orderLineDrafts: remainingOrderLineDrafts.map((orderLine) => ({
      ...orderLine,
      batchDrafts: orderLine.batchDrafts.map((batchDraft) => ({
        ...batchDraft,
        allocations: batchDraft.allocations.map((allocation) => ({ ...allocation }))
      })),
      allocations: orderLine.allocations.map((allocation) => ({ ...allocation }))
    }))
  };
}

export function retainDeliveryDraftAfterOrderLineBatchSubmission<T extends DeliveryDraftSnapshot>(
  draft: T,
  submittedOrderLineKey: string,
  failedBatchDraftKeys: Set<string> = new Set()
) {
  const normalizedOrderLineDrafts = draft.orderLineDrafts.map((orderLine) =>
    normalizeDeliveryDraftOrderLineState(orderLine)
  );
  const remainingOrderLineDrafts = normalizedOrderLineDrafts.flatMap((orderLine) => {
    if (orderLine.orderLineKey !== submittedOrderLineKey) {
      return [orderLine];
    }

    const activeBatchDraft = resolveActiveDeliveryBatchDraft(orderLine);
    const remainingBatchDrafts = orderLine.batchDrafts.filter((batchDraft) =>
      batchDraft.batchDraftKey === activeBatchDraft?.batchDraftKey
        ? failedBatchDraftKeys.has(batchDraft.batchDraftKey)
        : true
    );
    if (remainingBatchDrafts.length === 0) {
      return [];
    }

    return [
      normalizeDeliveryDraftOrderLineState({
        ...orderLine,
        activeBatchDraftKey: remainingBatchDrafts[0].batchDraftKey,
        batchDrafts: remainingBatchDrafts
      })
    ];
  });

  if (remainingOrderLineDrafts.length === 0) {
    return null;
  }

  const nextActiveOrderLine =
    remainingOrderLineDrafts.find((orderLine) => orderLine.orderLineKey === submittedOrderLineKey)
    ?? remainingOrderLineDrafts[0];
  const nextActiveBatchDraft = resolveActiveDeliveryBatchDraft(nextActiveOrderLine);

  return {
    ...draft,
    deliveryNo: nextActiveBatchDraft?.deliveryNo ?? nextActiveOrderLine.deliveryNo ?? "",
    batchLotOrderFilter: nextActiveOrderLine.batchLotOrderFilter,
    allocations:
      nextActiveBatchDraft?.allocations.map((allocation) => ({ ...allocation })) ??
      nextActiveOrderLine.allocations.map((allocation) => ({ ...allocation })),
    submittedOrderLineCount:
      draft.submittedOrderLineCount + (failedBatchDraftKeys.size === 0 ? 1 : 0),
    orderLineKeys: remainingOrderLineDrafts.map((orderLine) => orderLine.orderLineKey),
    activeOrderLineKey: nextActiveOrderLine.orderLineKey,
    orderLineDrafts: remainingOrderLineDrafts.map((orderLine) => ({
      ...orderLine,
      batchDrafts: orderLine.batchDrafts.map((batchDraft) => ({
        ...batchDraft,
        allocations: batchDraft.allocations.map((allocation) => ({ ...allocation }))
      })),
      allocations: orderLine.allocations.map((allocation) => ({ ...allocation }))
    }))
  };
}

function buildDeliveryOrderSubmissionInput(
  input: DeliveryOrderSubmissionInput,
  pendingOrders: DeliveryPendingOrderOption[],
  availableBatchLots: DeliveryBatchLotOption[]
): CreateDeliveryOrderPayload {
  const deliveryNo = normalizeOptionalText(input.deliveryNo ?? "");
  const orderLineKey = requireText("待发订单行", input.orderLineKey);
  const selectedOrder = findDeliveryPendingOrderByKey(pendingOrders, orderLineKey);
  if (!selectedOrder) {
    throw new Error("请选择待发订单");
  }

  const allocations = input.allocations
    .map((allocation) => ({
      batchNo: allocation.batchNo.trim(),
      quantity: allocation.quantity.trim()
    }))
    .filter((allocation) => allocation.batchNo.length > 0 || allocation.quantity.length > 0);

  if (allocations.length === 0) {
    throw new Error("请至少填写一条缸号分配");
  }

  const totalQuantity = allocations.reduce((sum, allocation) => sum + Number(allocation.quantity), 0);
  if (totalQuantity > Number(selectedOrder.pendingQty)) {
    throw new Error("本次发货数量不能超过订单待发数量");
  }

  const selectedBatchNos = new Set<string>();
  for (const allocation of allocations) {
    if (!allocation.batchNo || !allocation.quantity) {
      throw new Error("每条缸号分配都需要填写缸号和数量");
    }

    requirePositiveNumber("发货数量", allocation.quantity);
    if (selectedBatchNos.has(allocation.batchNo)) {
      throw new Error("同一缸号不能重复分配");
    }
    selectedBatchNos.add(allocation.batchNo);

    const batchLot = availableBatchLots.find((item) => item.batchNo === allocation.batchNo);
    if (!batchLot) {
      throw new Error(`请选择有效的可发缸号：${allocation.batchNo}`);
    }
    if (batchLot.itemCode !== selectedOrder.itemCode) {
      throw new Error(`缸号 ${allocation.batchNo} 与当前订单物料不匹配`);
    }
    if (Number(allocation.quantity) > Number(batchLot.availableQty)) {
      throw new Error(
        `缸号 ${allocation.batchNo} 的发货数量不能超过当前可发数量 ${batchLot.availableQty}`
      );
    }
  }

  const submission: CreateDeliveryOrderPayload = {
    requestNo: buildSingleDeliveryRequestNo({ orderLineKey, deliveryNo, allocations }),
    orderNo: selectedOrder.orderNo,
    itemCode: selectedOrder.itemCode,
    allocations
  };
  if (deliveryNo) {
    submission.deliveryNo = deliveryNo;
  }
  return submission;
}

function requireText(label: string, value: string) {
  const normalized = value.trim();
  if (!normalized) {
    throw new Error(`请填写${label}`);
  }
  return normalized;
}

function normalizeOptionalText(value: string) {
  return value.trim();
}

function requirePositiveNumber(label: string, value: string) {
  const normalized = value.trim();
  const numericValue = Number(normalized);
  if (!normalized || !Number.isFinite(numericValue) || numericValue <= 0) {
    throw new Error(`${label}必须是大于 0 的数字`);
  }
  return normalized;
}

function serializeDeliveryAllocations(allocations: Array<{ batchNo: string; quantity: string }>) {
  return allocations
    .map((allocation) => `${allocation.batchNo.trim()}:${allocation.quantity.trim()}`)
    .join(",");
}

function buildStableRequestHash(seed: string) {
  let hash = 2166136261;
  for (let index = 0; index < seed.length; index += 1) {
    hash ^= seed.charCodeAt(index);
    hash = Math.imul(hash, 16777619);
  }
  return (hash >>> 0).toString(16).padStart(8, "0");
}
