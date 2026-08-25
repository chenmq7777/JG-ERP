import type {
  CreateFinanceAcceptancePayload,
  CreateFinanceInvoicePayload,
  CreateFinanceInvoiceReceiptPayload,
  CreateFinancePaymentPayload,
  CreateFinanceReworkSettlementPayload,
  CreateFinanceReceiptPayload
} from "../api/client";

export type FinancePaymentFormState = CreateFinancePaymentPayload;

export type FinanceReceiptFormState = CreateFinanceReceiptPayload;

export type FinanceInvoiceReceiptFormState = CreateFinanceInvoiceReceiptPayload;

export type FinanceInvoiceFormState = CreateFinanceInvoicePayload;

export type FinanceAcceptanceFormState = CreateFinanceAcceptancePayload;

export type FinanceReworkSettlementFormState = CreateFinanceReworkSettlementPayload;

export function buildFinancePaymentSubmission(
  form: FinancePaymentFormState
): CreateFinancePaymentPayload {
  const paymentNo = optionalText(form.paymentNo);
  const vendorName = requireText("供应商", form.vendorName);
  const relatedVoucherNo = requireText("关联费用单号", form.relatedVoucherNo);
  const paymentDate = requireText("付款日期", form.paymentDate);
  const amount = requirePositiveNumber("付款金额", form.amount);
  const note = requireText("付款备注", form.note);

  return {
    paymentNo,
    vendorName,
    relatedVoucherNo,
    paymentDate,
    amount,
    note
  };
}

export function buildFinanceReceiptSubmission(
  form: FinanceReceiptFormState
): CreateFinanceReceiptPayload {
  const receiptNo = optionalText(form.receiptNo);
  const customerCode = requireText("客户编码", form.customerCode);
  const relatedInvoiceNo = requireText("关联发票号", form.relatedInvoiceNo);
  const receiptDate = requireText("收款日期", form.receiptDate);
  const amount = requirePositiveNumber("收款金额", form.amount);
  const note = requireText("收款备注", form.note);

  return {
    receiptNo,
    customerCode,
    relatedInvoiceNo,
    receiptDate,
    amount,
    note
  };
}

export function buildFinanceInvoiceReceiptSubmission(
  form: FinanceInvoiceReceiptFormState
): CreateFinanceInvoiceReceiptPayload {
  const receiptNo = optionalText(form.receiptNo);
  const vendorName = requireText("供应商", form.vendorName);
  const relatedVoucherNo = requireText("关联费用单号", form.relatedVoucherNo);
  const receiptDate = requireText("收票日期", form.receiptDate);
  const amount = requirePositiveNumber("收票金额", form.amount);
  const note = requireText("备注", form.note);
  return {
    receiptNo,
    vendorName,
    relatedVoucherNo,
    receiptDate,
    amount,
    note
  };
}

export function buildFinanceInvoiceSubmission(
  form: FinanceInvoiceFormState
): CreateFinanceInvoicePayload {
  const invoiceNo = optionalText(form.invoiceNo);
  const salesOrderNo = requireText("销售订单号", form.salesOrderNo);
  const customerCode = requireText("客户编码", form.customerCode);
  const invoiceDate = requireText("开票日期", form.invoiceDate);
  const amount = requirePositiveNumber("开票金额", form.amount);
  const note = requireText("开票备注", form.note);

  return {
    invoiceNo,
    salesOrderNo,
    customerCode,
    invoiceDate,
    amount,
    note
  };
}

export function buildFinanceAcceptanceSubmission(
  form: FinanceAcceptanceFormState
): CreateFinanceAcceptancePayload {
  const acceptanceNo = optionalText(form.acceptanceNo);
  const customerCode = requireText("客户编码", form.customerCode);
  const relatedInvoiceNo = requireText("关联发票号", form.relatedInvoiceNo);
  const acceptanceDate = requireText("承兑日期", form.acceptanceDate);
  const dueDate = requireText("到期日", form.dueDate);
  const amount = requirePositiveNumber("承兑金额", form.amount);
  const note = requireText("承兑备注", form.note);

  return {
    acceptanceNo,
    customerCode,
    relatedInvoiceNo,
    acceptanceDate,
    dueDate,
    amount,
    note
  };
}

export function buildFinanceReworkSettlementSubmission(
  form: FinanceReworkSettlementFormState
): CreateFinanceReworkSettlementPayload {
  const settlementNo = (form.settlementNo ?? "").trim();
  const reworkNo = requireText("返工单号", form.reworkNo);
  const settlementDate = requireText("核销日期", form.settlementDate);
  const note = requireText("返工核销备注", form.note);

  return {
    settlementNo: settlementNo || undefined,
    reworkNo,
    settlementDate,
    note
  };
}

function requireText(label: string, value: string) {
  const normalized = value.trim();
  if (!normalized) {
    throw new Error(`请填写${label}`);
  }
  return normalized;
}

function optionalText(value: string | undefined) {
  const normalized = (value ?? "").trim();
  return normalized || undefined;
}

function requirePositiveNumber(label: string, value: string) {
  const normalized = value.trim();
  const numericValue = Number(normalized);
  if (!normalized || !Number.isFinite(numericValue) || numericValue <= 0) {
    throw new Error(`${label}必须是大于 0 的数字`);
  }
  return normalized;
}
