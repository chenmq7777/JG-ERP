import type {
  CreateInboundFromQualityInspectionPayload,
  CreateInventoryInboundPayload,
  CreateQualityInspectionPayload
} from "../api/client";

export type InventoryInboundFormState = CreateInventoryInboundPayload & {
  taskNo: string;
};

export type QualityInspectionFormState = CreateQualityInspectionPayload & {
  taskNo: string;
};

export type InboundFromQualityInspectionFormState = CreateInboundFromQualityInspectionPayload & {
  inspectionNo: string;
};

export function buildInventoryInboundSubmission(form: InventoryInboundFormState): {
  taskNo: string;
  payload: CreateInventoryInboundPayload;
} {
  const taskNo = requireText("生产任务", form.taskNo);
  const warehouseCode = requireText("仓库编码", form.warehouseCode);
  const batchNo = requireText("缸号", form.batchNo);
  const receivedQty = requirePositiveNumber("收货数量", form.receivedQty);
  const passedQty = requireNonNegativeNumber("合格数量", form.passedQty);
  const failedQty = requireNonNegativeNumber("不合格数量", form.failedQty);
  const unitCost = requirePositiveNumber("单位成本", form.unitCost);

  const receivedValue = Number(receivedQty);
  const passedValue = Number(passedQty);
  const failedValue = Number(failedQty);
  if (Math.abs(receivedValue - passedValue - failedValue) > 0.000001) {
    throw new Error("合格数量与不合格数量之和必须等于收货数量");
  }

  return {
    taskNo,
    payload: {
      warehouseCode,
      batchNo,
      receivedQty,
      passedQty,
      failedQty,
      unitCost
    }
  };
}

export function buildQualityInspectionSubmission(form: QualityInspectionFormState): {
  taskNo: string;
  payload: CreateQualityInspectionPayload;
} {
  const taskNo = requireText("生产任务", form.taskNo);
  const warehouseCode = requireText("仓库编码", form.warehouseCode);
  const receivedQty = requirePositiveNumber("收货数量", form.receivedQty);
  const passedQty = requireNonNegativeNumber("合格数量", form.passedQty);
  const failedQty = requireNonNegativeNumber("不合格数量", form.failedQty);

  const receivedValue = Number(receivedQty);
  const passedValue = Number(passedQty);
  const failedValue = Number(failedQty);
  if (Math.abs(receivedValue - passedValue - failedValue) > 0.000001) {
    throw new Error("合格数量与不合格数量之和必须等于收货数量");
  }

  return {
    taskNo,
    payload: {
      warehouseCode,
      receivedQty,
      passedQty,
      failedQty
    }
  };
}

export function buildInboundFromQualityInspectionSubmission(form: InboundFromQualityInspectionFormState): {
  inspectionNo: string;
  payload: CreateInboundFromQualityInspectionPayload;
} {
  const inspectionNo = requireText("质检记录", form.inspectionNo);
  const batchNo = requireText("缸号", form.batchNo);
  const unitCost = requirePositiveNumber("单位成本", form.unitCost);

  return {
    inspectionNo,
    payload: {
      batchNo,
      unitCost
    }
  };
}

function requireText(label: string, value: string) {
  const normalized = value.trim();
  if (!normalized) {
    throw new Error(`请填写${label}`);
  }
  return normalized;
}

function requirePositiveNumber(label: string, value: string) {
  const normalized = value.trim();
  const numericValue = Number(normalized);
  if (!normalized || !Number.isFinite(numericValue) || numericValue <= 0) {
    throw new Error(`${label}必须是大于 0 的数字`);
  }
  return normalized;
}

function requireNonNegativeNumber(label: string, value: string) {
  const normalized = value.trim();
  const numericValue = Number(normalized);
  if (!normalized || !Number.isFinite(numericValue) || numericValue < 0) {
    throw new Error(`${label}必须是大于等于 0 的数字`);
  }
  return normalized;
}
