import { describe, expect, it } from "vitest";
import salesFormsSource from "./salesForms.ts?raw";
import clientSource from "../api/client.ts?raw";
import { buildSalesOrderSubmission } from "./salesForms";

describe("sales form builders", () => {
  it("允许生成多行销售订单载荷", () => {
    const submission = buildSalesOrderSubmission({
      orderNo: "SO-001",
      orderDate: "2026-06-09",
      customerCode: "CUST-001",
      salesperson: "业务员A",
      deliveryDueDate: "2026-06-30",
      orderWeightKg: "320.5",
      orderAmount: "5800",
      remark: "客户要求先出黑色",
      lines: [
        {
          itemCode: "SKU-001",
          productName: "德绒布",
          colorName: "黑色",
          colorCode: "19-3911TCX",
          orderedQty: "100",
          unitPrice: "50"
        },
        {
          itemCode: "SKU-002",
          productName: "摇粒绒",
          colorName: "奶白",
          colorCode: "11-0608TCX",
          orderedQty: "20",
          unitPrice: "45"
        }
      ]
    });

    expect(submission.orderDate).toBe("2026-06-09");
    expect(submission.deliveryDueDate).toBe("2026-06-30");
    expect(submission.orderWeightKg).toBe("320.5");
    expect(submission.orderAmount).toBe("5800");
    expect(submission.remark).toBe("客户要求先出黑色");
    expect(submission.lines).toHaveLength(2);
    expect(submission.lines[1].itemCode).toBe("SKU-002");
    expect(submission.lines[1].productName).toBe("摇粒绒");
    expect(submission.lines[1].colorName).toBe("奶白");
    expect(submission.lines[1].colorCode).toBe("11-0608TCX");
  });

  it("要求销售订单至少保留一行有效明细", () => {
    expect(() =>
      buildSalesOrderSubmission({
        orderNo: "SO-001",
        orderDate: "2026-06-09",
        customerCode: "CUST-001",
        salesperson: "业务员A",
        deliveryDueDate: "2026-06-30",
        orderWeightKg: "",
        orderAmount: "",
        remark: "",
        lines: []
      })
    ).toThrowError("请至少填写一条订单明细");
  });

  it("要求填写下单日期和计划交期", () => {
    expect(() =>
      buildSalesOrderSubmission({
        orderNo: "SO-001",
        orderDate: "",
        customerCode: "CUST-001",
        salesperson: "业务员A",
        deliveryDueDate: "",
        orderWeightKg: "",
        orderAmount: "",
        remark: "",
        lines: [
          {
            itemCode: "SKU-001",
            productName: "德绒布",
            colorName: "黑色",
            colorCode: "19-3911TCX",
            orderedQty: "100",
            unitPrice: "50"
          }
        ]
      })
    ).toThrowError("请填写下单日期");
  });

  it("要求每行填写产品名、颜色和色号", () => {
    expect(() =>
      buildSalesOrderSubmission({
        orderNo: "SO-001",
        orderDate: "2026-06-09",
        customerCode: "CUST-001",
        salesperson: "业务员A",
        deliveryDueDate: "2026-06-30",
        orderWeightKg: "",
        orderAmount: "",
        remark: "",
        lines: [
          {
            itemCode: "SKU-001",
            productName: "",
            colorName: "",
            colorCode: "",
            orderedQty: "100",
            unitPrice: "50"
          }
        ]
      })
    ).toThrowError("请填写第 1 行产品名");
  });

  it("允许订单备注为空，但提交时会自动去掉首尾空格", () => {
    const submission = buildSalesOrderSubmission({
      orderNo: "SO-001",
      orderDate: "2026-06-09",
      customerCode: "CUST-001",
      salesperson: "业务员A",
      deliveryDueDate: "2026-06-30",
      orderWeightKg: " 320.50 ",
      orderAmount: " 5800.00 ",
      remark: "  客户要求整单齐色后发货  ",
      lines: [
        {
          itemCode: "SKU-001",
          productName: "德绒布",
          colorName: "黑色",
          colorCode: "19-3911TCX",
          orderedQty: "100",
          unitPrice: "50"
        }
      ]
    });

    expect(submission.orderWeightKg).toBe("320.50");
    expect(submission.orderAmount).toBe("5800.00");
    expect(submission.remark).toBe("客户要求整单齐色后发货");
  });

  it("允许订单重量和金额为空，但填写时必须是大于 0 的数字", () => {
    expect(() =>
      buildSalesOrderSubmission({
        orderNo: "SO-001",
        orderDate: "2026-06-09",
        customerCode: "CUST-001",
        salesperson: "业务员A",
        deliveryDueDate: "2026-06-30",
        orderWeightKg: "0",
        orderAmount: "-1",
        remark: "",
        lines: [
          {
            itemCode: "SKU-001",
            productName: "德绒布",
            colorName: "黑色",
            colorCode: "19-3911TCX",
            orderedQty: "100",
            unitPrice: "50"
          }
        ]
      })
    ).toThrowError("订单重量(kg)必须是大于 0 的数字");
  });

  it("不再保留旧销售确认表单构建器和旧确认接口 client", () => {
    expect(salesFormsSource).not.toContain("buildSalesOrderConfirmationSubmission");
    expect(salesFormsSource).not.toContain("SalesOrderConfirmationFormState");
    expect(clientSource).not.toContain("export interface ConfirmSalesOrderPayload");
    expect(clientSource).not.toContain("export async function confirmSalesOrder");
  });

  it("提供销售订单 Excel 导入 client", () => {
    expect(clientSource).toContain("export async function importSalesOrders");
    expect(clientSource).toContain('"/sales-orders/import"');
  });
});
