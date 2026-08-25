export type FinanceReworkReleasedState = "RELEASED" | "PENDING";

export interface FinanceReworkReturnResult {
  orderNo?: string;
  taskNo?: string;
  batchNo: string;
  releasedState: FinanceReworkReleasedState;
  releasedAvailableQty: string;
  releasedPendingReworkNo: string;
}

export interface FinanceReworkReturnBadge {
  label: "已释放" | "仍占用";
  tone: "released" | "pending";
}

const FINANCE_REWORK_RETURN_STORAGE_KEY = "textile-erp-finance-rework-return";

export function readFinanceReworkReturnResult(query: Record<string, unknown>): FinanceReworkReturnResult | null {
  if (query.source !== "finance-rework") {
    return null;
  }
  const orderNo = normalizeQueryValue(query.orderNo);
  const taskNo = normalizeQueryValue(query.taskNo);
  const batchNo = normalizeQueryValue(query.batchNo);
  const releasedState = normalizeQueryValue(query.releasedState);
  if (!batchNo || (releasedState !== "RELEASED" && releasedState !== "PENDING")) {
    const persisted = readPersistedFinanceReworkReturnResult();
    if (!persisted) {
      return null;
    }
    if (orderNo && persisted.orderNo && persisted.orderNo !== orderNo) {
      return null;
    }
    if (taskNo && persisted.taskNo && persisted.taskNo !== taskNo) {
      return null;
    }
    return persisted;
  }
  return {
    orderNo: orderNo || undefined,
    taskNo: taskNo || undefined,
    batchNo,
    releasedState,
    releasedAvailableQty: normalizeQueryValue(query.releasedAvailableQty),
    releasedPendingReworkNo: normalizeQueryValue(query.releasedPendingReworkNo)
  };
}

export function formatFinanceReworkReturnMessage(result: FinanceReworkReturnResult): string {
  if (result.releasedState === "RELEASED") {
    return `${result.batchNo} 已解除返工占用，当前可发数量 ${result.releasedAvailableQty || "—"}。`;
  }
  return `${result.batchNo} 仍存在返工占用，待复核返工 ${result.releasedPendingReworkNo || "未知"}，当前可发数量 ${result.releasedAvailableQty || "—"}。`;
}

export function getFinanceReworkReturnBadge(
  result: FinanceReworkReturnResult | null
): FinanceReworkReturnBadge | null {
  if (!result) {
    return null;
  }
  if (result.releasedState === "RELEASED") {
    return { label: "已释放", tone: "released" };
  }
  return { label: "仍占用", tone: "pending" };
}

export function buildFinanceReworkReturnQuery(input: {
  orderNo?: string;
  taskNo?: string;
  batchNo: string;
  releasedState: string;
  releasedAvailableQty: string;
  releasedPendingReworkNo: string;
}) {
  return {
    ...(input.orderNo ? { orderNo: input.orderNo } : {}),
    ...(input.taskNo ? { taskNo: input.taskNo } : {}),
    source: "finance-rework",
    batchNo: input.batchNo,
    releasedState: input.releasedState,
    releasedAvailableQty: input.releasedAvailableQty,
    releasedPendingReworkNo: input.releasedPendingReworkNo
  };
}

export function persistFinanceReworkReturnResult(result: FinanceReworkReturnResult | null) {
  if (typeof sessionStorage === "undefined") {
    return;
  }
  if (!result) {
    sessionStorage.removeItem(FINANCE_REWORK_RETURN_STORAGE_KEY);
    return;
  }
  sessionStorage.setItem(FINANCE_REWORK_RETURN_STORAGE_KEY, JSON.stringify(result));
}

export function readPersistedFinanceReworkReturnResult(): FinanceReworkReturnResult | null {
  if (typeof sessionStorage === "undefined") {
    return null;
  }
  try {
    const raw = sessionStorage.getItem(FINANCE_REWORK_RETURN_STORAGE_KEY);
    if (!raw) {
      return null;
    }
    const parsed = JSON.parse(raw) as Partial<FinanceReworkReturnResult>;
    if (
      typeof parsed.batchNo !== "string" ||
      (parsed.releasedState !== "RELEASED" && parsed.releasedState !== "PENDING")
    ) {
      return null;
    }
    return {
      orderNo: typeof parsed.orderNo === "string" ? parsed.orderNo : undefined,
      taskNo: typeof parsed.taskNo === "string" ? parsed.taskNo : undefined,
      batchNo: parsed.batchNo,
      releasedState: parsed.releasedState,
      releasedAvailableQty: typeof parsed.releasedAvailableQty === "string" ? parsed.releasedAvailableQty : "",
      releasedPendingReworkNo: typeof parsed.releasedPendingReworkNo === "string" ? parsed.releasedPendingReworkNo : ""
    };
  } catch {
    return null;
  }
}

export function clearPersistedFinanceReworkReturnResult() {
  if (typeof sessionStorage === "undefined") {
    return;
  }
  sessionStorage.removeItem(FINANCE_REWORK_RETURN_STORAGE_KEY);
}

function normalizeQueryValue(value: unknown) {
  return typeof value === "string" ? value.trim() : "";
}
