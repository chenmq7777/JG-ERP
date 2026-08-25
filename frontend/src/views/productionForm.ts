import type { CreateProcessReportPayload } from "../api/client";

export type ProcessTypeValue = "RAW_MATERIAL_PREP" | "DYEING" | "FINISHING";
export type FinishingSubProcessValue = "BRUSHING" | "FLEECING" | "LAMINATING" | "OTHER";

export type ProductionFormState = {
  taskNo: string;
  processType: ProcessTypeValue;
  finishingSubProcess: FinishingSubProcessValue | "";
  outsourceFactory: string;
  batchNo: string;
  inputQty: string;
  outputQty: string;
  processingFee: string;
  note: string;
};

export function buildProductionProcessSubmission(form: ProductionFormState): {
  taskNo: string;
  payload: CreateProcessReportPayload;
} {
  const taskNo = form.taskNo.trim();
  const note = form.note.trim();
  const outsourceFactory = form.outsourceFactory.trim();
  const batchNo = form.batchNo.trim();
  const inputQty = form.inputQty.trim();
  const outputQty = form.outputQty.trim();
  const processingFee = form.processingFee.trim();
  const requiresFinishingSubProcess = form.processType === "FINISHING";

  if (!taskNo) {
    throw new Error("请选择生产任务");
  }

  if (requiresFinishingSubProcess && !form.finishingSubProcess) {
    throw new Error("请选择后整理子工序");
  }

  if (!outsourceFactory) {
    throw new Error("请填写外协工厂");
  }

  if (!batchNo) {
    throw new Error("请填写缸号");
  }

  if (!note) {
    throw new Error("请填写工序备注");
  }

  validatePositiveNumber("投料数量", inputQty);
  validatePositiveNumber("产出数量", outputQty);
  validateNonNegativeNumber("加工费", processingFee);

  return {
    taskNo,
    payload: {
      processType: form.processType,
      finishingSubProcess: requiresFinishingSubProcess ? form.finishingSubProcess : undefined,
      outsourceFactory,
      batchNo,
      inputQty,
      outputQty,
      processingFee,
      note
    }
  };
}

function validatePositiveNumber(label: string, value: string) {
  const numericValue = Number(value);
  if (!value || !Number.isFinite(numericValue) || numericValue <= 0) {
    throw new Error(`${label}必须是大于 0 的数字`);
  }
}

function validateNonNegativeNumber(label: string, value: string) {
  const numericValue = Number(value);
  if (!value || !Number.isFinite(numericValue) || numericValue < 0) {
    throw new Error(`${label}必须是大于等于 0 的数字`);
  }
}
