import type { CreateSalesOrderPayload } from "../api/client";

export type SalesOrderFormState = CreateSalesOrderPayload;

export function buildSalesOrderSubmission(
  form: SalesOrderFormState
): CreateSalesOrderPayload {
  const orderNo = requireText("订单号", form.orderNo);
  const orderDate = requireText("下单日期", form.orderDate);
  const customerCode = requireText("客户编码", form.customerCode);
  const salesperson = requireText("业务员", form.salesperson);
  const deliveryDueDate = requireText("计划交期", form.deliveryDueDate);
  const orderWeightKg = normalizeOptionalPositiveNumber("订单重量(kg)", form.orderWeightKg);
  const orderAmount = normalizeOptionalPositiveNumber("订单金额", form.orderAmount);
  const remark = normalizeOptionalText(form.remark);

  if (form.lines.length === 0) {
    throw new Error("请至少填写一条订单明细");
  }

  const lines = form.lines.map((line, index) => ({
    itemCode: requireText(`第 ${index + 1} 行物料编码`, line.itemCode),
    productName: requireText(`第 ${index + 1} 行产品名`, line.productName),
    colorName: requireText(`第 ${index + 1} 行颜色`, line.colorName),
    colorCode: requireText(`第 ${index + 1} 行色号`, line.colorCode),
    orderedQty: requirePositiveNumber(`第 ${index + 1} 行下单数量`, line.orderedQty),
    unitPrice: requirePositiveNumber(`第 ${index + 1} 行单价`, line.unitPrice)
  }));

  return {
    orderNo,
    orderDate,
    customerCode,
    salesperson,
    deliveryDueDate,
    orderWeightKg,
    orderAmount,
    remark,
    lines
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

function normalizeOptionalText(value: string) {
  return value.trim();
}

function normalizeOptionalPositiveNumber(label: string, value: string) {
  const normalized = value.trim();
  if (!normalized) {
    return "";
  }
  const numericValue = Number(normalized);
  if (!Number.isFinite(numericValue) || numericValue <= 0) {
    throw new Error(`${label}必须是大于 0 的数字`);
  }
  return normalized;
}
