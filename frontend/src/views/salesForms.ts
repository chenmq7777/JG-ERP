import type { CreateSalesOrderPayload } from "../api/client";

export type SalesOrderFormState = CreateSalesOrderPayload;

export function buildSalesOrderSubmission(
  form: SalesOrderFormState
): CreateSalesOrderPayload {
  const orderDate = requireText("下单日期", form.orderDate);
  const customerCode = requireText("客户编码", form.customerCode);
  const salesperson = requireText("业务员", form.salesperson);
  const deliveryDueDate = requireText("计划交期", form.deliveryDueDate);
  const orderWeightKg = normalizeOptionalPositiveNumber("订单重量(kg)", form.orderWeightKg);
  const orderAmount = normalizeOptionalPositiveNumber("订单金额", form.orderAmount);
  const remark = normalizeOptionalText(form.remark);

  if (form.items.length === 0) {
    throw new Error("请至少填写一款订单明细");
  }

  const items = form.items.map((item, itemIndex) => {
    if (item.colors.length === 0) {
      throw new Error(`第 ${itemIndex + 1} 款至少填写一个颜色`);
    }
    return {
      styleNo: requireText(`第 ${itemIndex + 1} 款款式号`, item.styleNo),
      fabricType: normalizeOptionalText(item.fabricType),
      yarnSpec: normalizeOptionalText(item.yarnSpec),
      process: normalizeOptionalText(item.process),
      productName: requireText(`第 ${itemIndex + 1} 款品名`, item.productName),
      colors: item.colors.map((color, colorIndex) => ({
        itemCode: requireText(`第 ${itemIndex + 1} 款第 ${colorIndex + 1} 个颜色物料编码`, color.itemCode),
        colorName: requireText(`第 ${itemIndex + 1} 款第 ${colorIndex + 1} 个颜色名称`, color.colorName),
        colorCode: requireText(`第 ${itemIndex + 1} 款第 ${colorIndex + 1} 个色号`, color.colorCode),
        orderedQty: requirePositiveNumber(`第 ${itemIndex + 1} 款第 ${colorIndex + 1} 个颜色下单数量`, color.orderedQty),
        unitPrice: requirePositiveNumber(`第 ${itemIndex + 1} 款第 ${colorIndex + 1} 个颜色单价`, color.unitPrice)
      }))
    };
  });

  return {
    orderDate,
    customerCode,
    salesperson,
    deliveryDueDate,
    orderWeightKg,
    orderAmount,
    remark,
    items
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
