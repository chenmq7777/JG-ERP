import { describe, expect, it } from "vitest";
import {
  buildFinanceAcceptanceSubmission,
  buildFinanceInvoiceSubmission,
  buildFinanceInvoiceReceiptSubmission,
  buildFinancePaymentSubmission,
  buildFinanceReceiptSubmission
} from "./financeForms";

describe("finance form builders", () => {
  it("允许生成付款单载荷", () => {
    const submission = buildFinancePaymentSubmission({
      paymentNo: "PAY-001",
      vendorName: "外协加工厂",
      relatedVoucherNo: "AP-001",
      paymentDate: "2026-06-08",
      amount: "100",
      note: "支付加工费"
    });

    expect(submission.paymentNo).toBe("PAY-001");
    expect(submission.amount).toBe("100");
  });

  it("允许付款单号留空，由后端自动生成", () => {
    const submission = buildFinancePaymentSubmission({
      paymentNo: "",
      vendorName: "外协加工厂",
      relatedVoucherNo: "AP-001",
      paymentDate: "2026-06-08",
      amount: "100",
      note: "支付加工费"
    });

    expect(submission.paymentNo).toBeUndefined();
  });

  it("要求开票记录必须填写销售订单号", () => {
    expect(() =>
      buildFinanceInvoiceSubmission({
        invoiceNo: "INV-001",
        salesOrderNo: "",
        customerCode: "CUST-001",
        invoiceDate: "2026-06-08",
        amount: "500",
        note: "开票"
      })
    ).toThrowError("请填写销售订单号");
  });

  it("允许收款单号留空，由后端自动生成", () => {
    const submission = buildFinanceReceiptSubmission({
      receiptNo: "",
      customerCode: "CUST-001",
      relatedInvoiceNo: "INV-001",
      receiptDate: "2026-06-08",
      amount: "200",
      note: "客户回款"
    });

    expect(submission.receiptNo).toBeUndefined();
  });

  it("允许开票单号留空，由后端自动生成", () => {
    const submission = buildFinanceInvoiceSubmission({
      invoiceNo: "",
      salesOrderNo: "SO-001",
      customerCode: "CUST-001",
      invoiceDate: "2026-06-08",
      amount: "500",
      note: "开票"
    });

    expect(submission.invoiceNo).toBeUndefined();
  });

  it("要求承兑记录必须填写到期日", () => {
    expect(() =>
      buildFinanceAcceptanceSubmission({
        acceptanceNo: "ACC-001",
        customerCode: "CUST-001",
        relatedInvoiceNo: "INV-001",
        acceptanceDate: "2026-06-08",
        dueDate: "",
        amount: "80",
        note: "承兑"
      })
    ).toThrowError("请填写到期日");
  });

  it("允许承兑单号留空，由后端自动生成", () => {
    const submission = buildFinanceAcceptanceSubmission({
      acceptanceNo: "",
      customerCode: "CUST-001",
      relatedInvoiceNo: "INV-001",
      acceptanceDate: "2026-06-08",
      dueDate: "2026-07-08",
      amount: "80",
      note: "承兑"
    });

    expect(submission.acceptanceNo).toBeUndefined();
  });

  it("允许生成收票单载荷", () => {
    const submission = buildFinanceInvoiceReceiptSubmission({
      receiptNo: "IR-001",
      vendorName: "外协加工厂",
      relatedVoucherNo: "AP-001",
      receiptDate: "2026-06-08",
      amount: "100",
      note: "收供应商发票"
    });

    expect(submission.receiptNo).toBe("IR-001");
    expect(submission.relatedVoucherNo).toBe("AP-001");
  });

  it("允许收票单号留空，由后端自动生成", () => {
    const submission = buildFinanceInvoiceReceiptSubmission({
      receiptNo: "",
      vendorName: "外协加工厂",
      relatedVoucherNo: "AP-001",
      receiptDate: "2026-06-08",
      amount: "100",
      note: "收供应商发票"
    });

    expect(submission.receiptNo).toBeUndefined();
  });
});
