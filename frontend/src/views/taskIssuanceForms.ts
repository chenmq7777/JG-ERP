import type {
  CreateLossReviewPayload,
  CreateProductionAssignmentPayload
} from "../api/client";

export interface LossReviewFormState extends CreateLossReviewPayload {
  orderNo: string;
}

export interface TaskIssuanceFormState extends CreateProductionAssignmentPayload {
  orderNo: string;
}

export function buildLossReviewSubmission(form: LossReviewFormState): {
  orderNo: string;
  payload: CreateLossReviewPayload;
} {
  const orderNo = requireText("订单号", form.orderNo);
  const lossRate = requireNonNegativeNumber("损耗率", form.lossRate);
  const note = requireText("核损耗备注", form.note);

  return {
    orderNo,
    payload: {
      lossRate,
      note
    }
  };
}

export function buildTaskIssuanceSubmission(form: TaskIssuanceFormState): {
  orderNo: string;
  payload: CreateProductionAssignmentPayload;
} {
  const orderNo = requireText("订单号", form.orderNo);
  const instructionSheetNo = requireText("加工指示单号", form.instructionSheetNo);
  const embryoDetailNo = requireText("投胚明细号", form.embryoDetailNo);
  const merchandiser = requireText("跟单员", form.merchandiser);
  const lossRate = requireNonNegativeNumber("损耗率", form.lossRate);
  const note = requireText("备注", form.note);
  const lossReviewNo = form.lossReviewNo?.trim();

  return {
    orderNo,
    payload: {
      lossRate,
      lossReviewNo: lossReviewNo && lossReviewNo.length > 0 ? lossReviewNo : undefined,
      instructionSheetNo,
      embryoDetailNo,
      merchandiser,
      note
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

function requireNonNegativeNumber(label: string, value: string) {
  const normalized = value.trim();
  const numericValue = Number(normalized);
  if (!normalized || !Number.isFinite(numericValue) || numericValue < 0) {
    throw new Error(`${label}必须是大于等于 0 的数字`);
  }
  return normalized;
}
