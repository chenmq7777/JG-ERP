// @vitest-environment jsdom

import { defineComponent } from "vue";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { shallowMount } from "@vue/test-utils";
import FinanceView from "./FinanceView.vue";

const { fetchFinanceWorkbench, fetchFinancePaymentsPage, fetchFinanceExpenseVouchersPage, fetchFinanceReceiptsPage, fetchFinanceInvoiceReceiptsPage, fetchFinanceInvoicesPage, fetchFinanceAcceptancesPage, fetchFinanceOrderProfitPage, fetchFinanceReworkSettlementsPage, fetchFinancePendingReworkCandidatesPage, fetchFinanceRawMaterialPurchasesPage, fetchFinanceGreigeFabricsPage, fetchFinanceDyeingProcessingsPage, fetchFinanceFinishingProcessingsPage, fetchFinanceCompositeProcessingsPage, fetchFinanceVoucherLinksPage, fetchFinanceInvoiceLinksPage, fetchSalesWorkbench, fetchCustomers, fetchProductionWorkbench, fetchDeliveryWorkbenchMock, createFinanceReworkSettlementMock, mockedRoute, mockedRouterReplace, mockedRouterPush } = vi.hoisted(() => ({
  fetchFinanceWorkbench: vi.fn(),
  fetchFinancePaymentsPage: vi.fn(),
  fetchFinanceExpenseVouchersPage: vi.fn(),
  fetchFinanceReceiptsPage: vi.fn(),
  fetchFinanceInvoiceReceiptsPage: vi.fn(),
  fetchFinanceInvoicesPage: vi.fn(),
  fetchFinanceAcceptancesPage: vi.fn(),
  fetchFinanceOrderProfitPage: vi.fn(),
  fetchFinanceReworkSettlementsPage: vi.fn(),
  fetchFinancePendingReworkCandidatesPage: vi.fn(),
  fetchFinanceRawMaterialPurchasesPage: vi.fn(),
  fetchFinanceGreigeFabricsPage: vi.fn(),
  fetchFinanceDyeingProcessingsPage: vi.fn(),
  fetchFinanceFinishingProcessingsPage: vi.fn(),
  fetchFinanceCompositeProcessingsPage: vi.fn(),
  fetchFinanceVoucherLinksPage: vi.fn(),
  fetchFinanceInvoiceLinksPage: vi.fn(),
  fetchSalesWorkbench: vi.fn(),
  fetchCustomers: vi.fn(),
  fetchProductionWorkbench: vi.fn(),
  fetchDeliveryWorkbenchMock: vi.fn(),
  createFinanceReworkSettlementMock: vi.fn(),
  mockedRouterReplace: vi.fn(),
  mockedRouterPush: vi.fn(),
  mockedRoute: {
    path: "/finance/overview",
    fullPath: "/finance?focus=pending-rework&batchNo=REC-LOT-02",
    query: {
      focus: "pending-rework",
      batchNo: "REC-LOT-02"
    } as Record<string, string>
  }
}));

vi.mock("../api/client", () => ({
  fetchFinanceWorkbench,
  fetchFinancePaymentsPage,
  fetchFinanceExpenseVouchersPage,
  fetchFinanceReceiptsPage,
  fetchFinanceInvoiceReceiptsPage,
  fetchFinanceInvoicesPage,
  fetchFinanceAcceptancesPage,
  fetchFinanceOrderProfitPage,
  fetchFinanceReworkSettlementsPage,
  fetchFinancePendingReworkCandidatesPage,
  fetchFinanceRawMaterialPurchasesPage,
  fetchFinanceGreigeFabricsPage,
  fetchFinanceDyeingProcessingsPage,
  fetchFinanceFinishingProcessingsPage,
  fetchFinanceCompositeProcessingsPage,
  fetchFinanceVoucherLinksPage,
  fetchFinanceInvoiceLinksPage,
  fetchSalesWorkbench,
  fetchCustomers,
  fetchProductionWorkbench,
  fetchDeliveryWorkbench: fetchDeliveryWorkbenchMock,
  createFinanceAcceptance: vi.fn(),
  createFinanceInvoice: vi.fn(),
  createFinanceInvoiceReceipt: vi.fn(),
  createFinancePayment: vi.fn(),
  createFinanceReworkSettlement: createFinanceReworkSettlementMock,
  createFinanceReceipt: vi.fn(),
  exportFinanceReworkSettlementWorkbook: vi.fn(),
  exportFinanceWorkbenchWorkbook: vi.fn(),
  exportPaymentClearanceWorkbook: vi.fn(),
  fetchFinanceAcceptancePrintHtml: vi.fn(),
  fetchFinanceInternalAccountSummaryPrintHtml: vi.fn(),
  fetchFinanceInvoicePrintHtml: vi.fn(),
  fetchFinanceInvoiceReceiptPrintHtml: vi.fn(),
  fetchFinancePaymentPrintHtml: vi.fn(),
  fetchFinanceReworkSettlementPrintHtml: vi.fn(),
  fetchFinanceReceiptPrintHtml: vi.fn(),
  fetchFinanceWorkbenchSummaryPrintHtml: vi.fn(),
  fetchFinanceWorkbenchPrintHtml: vi.fn(),
  importFinanceInternalAccountAcceptances: vi.fn(),
  importFinanceInternalAccountCompositeProcessings: vi.fn(),
  importFinanceInternalAccountDyeingProcessings: vi.fn(),
  importFinanceInternalAccountFinishingProcessings: vi.fn(),
  importFinanceInternalAccountGreigeFabrics: vi.fn(),
  importFinanceInternalAccountPayments: vi.fn(),
  importFinanceInternalAccountRawMaterialPurchases: vi.fn(),
  importFinanceInternalAccountReceipts: vi.fn(),
  importFinancePaymentClearances: vi.fn(),
  importFinanceInvoiceReceipts: vi.fn()
}));

vi.mock("../stores/auth", () => ({
  useAuthStore: () => ({
    isSuperAdmin: true,
    permissions: ["finance:route", "finance:rework-settlement:create"]
  })
}));

vi.mock("vue-router", () => ({
  useRoute: () => mockedRoute,
  useRouter: () => ({
    replace: mockedRouterReplace,
    push: mockedRouterPush
  })
}));

const ElInputStub = defineComponent({
  props: ["modelValue", "placeholder"],
  emits: ["update:modelValue"],
  template: "<input :value=\"modelValue\" :placeholder=\"placeholder\" @input=\"$emit('update:modelValue', $event.target.value)\" />"
});

const ElButtonStub = defineComponent({
  props: ["disabled", "type", "loading", "plain", "text"],
  template: "<button :disabled=\"disabled\"><slot /></button>"
});

const ElFormStub = defineComponent({
  template: "<form><slot /></form>"
});

const ElFormItemStub = defineComponent({
  template: "<div><slot /></div>"
});

const ElSelectStub = defineComponent({
  props: ["modelValue", "placeholder"],
  emits: ["update:modelValue"],
  template: "<select :value=\"modelValue\" :data-placeholder=\"placeholder\" @change=\"$emit('update:modelValue', $event.target.value)\"><slot /></select>"
});

const ElOptionStub = defineComponent({
  props: ["label", "value"],
  template: "<option :value=\"value\">{{ label }}</option>"
});

const ElPaginationStub = defineComponent({
  template: "<div><slot /></div>"
});

const flushPromises = () => new Promise((resolve) => setTimeout(resolve, 0));

const buildPagedResult = <T,>(items: T[]) => ({
  items,
  page: 1,
  size: 20,
  total: items.length,
  totalPages: 1
});

function setFinancePath(path: string, query: Record<string, string> = {}) {
  mockedRoute.path = path;
  mockedRoute.query = query;
  const queryString = new URLSearchParams(query).toString();
  mockedRoute.fullPath = queryString ? `${path}?${queryString}` : path;
}

describe("FinanceView runtime focus", () => {
  beforeEach(() => {
    vi.resetAllMocks();
    mockedRoute.path = "/finance/pending-rework-candidates";
    mockedRoute.fullPath = "/finance/pending-rework-candidates?focus=pending-rework&batchNo=REC-LOT-02";
    mockedRoute.query = {
      focus: "pending-rework",
      batchNo: "REC-LOT-02"
    };
    fetchFinanceWorkbench.mockResolvedValue({
      summary: {
        approvedExpenseAmount: "0.00",
        paidAmount: "0.00",
        receivedAmount: "0.00",
        issuedInvoiceAmount: "0.00",
        acceptanceAmount: "0.00",
        outstandingPayableAmount: "0.00",
        outstandingReceivableAmount: "0.00",
        pendingReworkCount: 1,
        pendingReworkProcessingFee: "22.00",
        settledReworkCount: 0,
        settledReworkProcessingFee: "0.00"
      },
      internalAccountSummary: {
        period: "2026",
        totalRevenue: "0.00",
        totalCost: "0.00",
        totalExpense: "0.00",
        netProfit: "0.00"
      },
      partnerShares: [],
      expenseVouchers: [
        {
          voucherNo: "AP-001",
          taskNo: "PT-001",
          category: "PROCESSING",
          vendorName: "染厂A",
          accountingDate: "2026-06-08",
          amount: "300.00",
          note: "审批加工费"
        },
        {
          voucherNo: "AP-999",
          taskNo: "PT-999",
          category: "PROCESSING",
          vendorName: "已结清染厂",
          accountingDate: "2026-06-07",
          amount: "100.00",
          note: "已结清费用单"
        }
      ],
      payments: [
        {
          paymentNo: "PAY-000",
          vendorName: "染厂A",
          relatedVoucherNo: "AP-001",
          paymentDate: "2026-06-07",
          amount: "50.00",
          note: "已付部分"
        },
        {
          paymentNo: "PAY-999",
          vendorName: "已结清染厂",
          relatedVoucherNo: "AP-999",
          paymentDate: "2026-06-07",
          amount: "100.00",
          note: "已全额付款"
        }
      ],
      rawMaterialPurchases: [],
      greigeFabrics: [],
      dyeingProcessings: [],
      finishingProcessings: [],
      compositeProcessings: [],
      invoiceReceipts: [
        {
          receiptNo: "IR-000",
          vendorName: "染厂A",
          relatedVoucherNo: "AP-001",
          receiptDate: "2026-06-07",
          amount: "120.00",
          note: "已收部分发票"
        },
        {
          receiptNo: "IR-999",
          vendorName: "已结清染厂",
          relatedVoucherNo: "AP-999",
          receiptDate: "2026-06-07",
          amount: "100.00",
          note: "已全额收票"
        }
      ],
      receipts: [
        {
          receiptNo: "REC-000",
          customerCode: "CUST-001",
          relatedInvoiceNo: "INV-001",
          receiptDate: "2026-06-07",
          amount: "120.00",
          note: "已收部分货款"
        },
        {
          receiptNo: "REC-999",
          customerCode: "CUST-999",
          relatedInvoiceNo: "INV-999",
          receiptDate: "2026-06-07",
          amount: "200.00",
          note: "已结清货款"
        }
      ],
      invoices: [
        {
          invoiceNo: "INV-001",
          salesOrderNo: "SO-001",
          customerCode: "CUST-001",
          invoiceDate: "2026-06-08",
          amount: "500.00",
          note: "开票记录"
        },
        {
          invoiceNo: "INV-999",
          salesOrderNo: "SO-999",
          customerCode: "CUST-999",
          invoiceDate: "2026-06-07",
          amount: "200.00",
          note: "已结清发票"
        }
      ],
      acceptances: [
        {
          acceptanceNo: "ACC-000",
          customerCode: "CUST-001",
          relatedInvoiceNo: "INV-001",
          acceptanceDate: "2026-06-07",
          dueDate: "2026-12-07",
          amount: "80.00",
          note: "已收部分承兑"
        },
        {
          acceptanceNo: "ACC-999",
          customerCode: "CUST-999",
          relatedInvoiceNo: "INV-999",
          acceptanceDate: "2026-06-07",
          dueDate: "2026-12-07",
          amount: "200.00",
          note: "已结清承兑"
        }
      ],
      reworkSettlements: [],
      pendingReworkCandidates: [
        {
          reworkNo: "RW-001",
          taskNo: "PT-001",
          processType: "DYEING",
          outsourceFactory: "染厂A",
          batchNo: "REC-LOT-02",
          reworkQty: "8.00",
          processingFee: "22.00",
          initiatedAt: "2026-06-19T10:00:00",
          note: "返工说明"
        }
      ]
    });
    fetchFinancePaymentsPage.mockResolvedValue({
      items: [
        {
          paymentNo: "PAY-000",
          vendorName: "染厂A",
          relatedVoucherNo: "AP-001",
          paymentDate: "2026-06-07",
          amount: "50.00",
          note: "已付部分"
        },
        {
          paymentNo: "PAY-999",
          vendorName: "已结清染厂",
          relatedVoucherNo: "AP-999",
          paymentDate: "2026-06-07",
          amount: "100.00",
          note: "已全额付款"
        }
      ],
      page: 1,
      size: 20,
      total: 2,
      totalPages: 1
    });
    fetchFinanceExpenseVouchersPage.mockResolvedValue(buildPagedResult([
      {
        voucherNo: "AP-001",
        taskNo: "PT-001",
        category: "PROCESSING",
        vendorName: "染厂A",
        accountingDate: "2026-06-08",
        amount: "300.00",
        note: "审批加工费"
      },
      {
        voucherNo: "AP-999",
        taskNo: "PT-999",
        category: "PROCESSING",
        vendorName: "已结清染厂",
        accountingDate: "2026-06-07",
        amount: "100.00",
        note: "已结清费用单"
      }
    ]));
    fetchFinanceReceiptsPage.mockResolvedValue(buildPagedResult([
      {
        receiptNo: "REC-000",
        customerCode: "CUST-001",
        relatedInvoiceNo: "INV-001",
        receiptDate: "2026-06-07",
        amount: "120.00",
        note: "已收部分货款"
      },
      {
        receiptNo: "REC-999",
        customerCode: "CUST-999",
        relatedInvoiceNo: "INV-999",
        receiptDate: "2026-06-07",
        amount: "200.00",
        note: "已结清货款"
      }
    ]));
    fetchFinanceInvoiceReceiptsPage.mockResolvedValue(buildPagedResult([
      {
        receiptNo: "IR-000",
        vendorName: "染厂A",
        relatedVoucherNo: "AP-001",
        receiptDate: "2026-06-07",
        amount: "120.00",
        note: "已收部分发票"
      },
      {
        receiptNo: "IR-999",
        vendorName: "已结清染厂",
        relatedVoucherNo: "AP-999",
        receiptDate: "2026-06-07",
        amount: "100.00",
        note: "已全额收票"
      }
    ]));
    fetchFinanceInvoicesPage.mockResolvedValue(buildPagedResult([
      {
        invoiceNo: "INV-001",
        salesOrderNo: "SO-001",
        customerCode: "CUST-001",
        invoiceDate: "2026-06-08",
        amount: "500.00",
        note: "已开票"
      },
      {
        invoiceNo: "INV-999",
        salesOrderNo: "SO-999",
        customerCode: "CUST-999",
        invoiceDate: "2026-06-07",
        amount: "200.00",
        note: "已结清发票"
      }
    ]));
    fetchFinanceAcceptancesPage.mockResolvedValue(buildPagedResult([
      {
        acceptanceNo: "ACC-000",
        customerCode: "CUST-001",
        relatedInvoiceNo: "INV-001",
        acceptanceDate: "2026-06-08",
        dueDate: "2026-07-08",
        amount: "80.00",
        note: "已承兑部分"
      },
      {
        acceptanceNo: "ACC-999",
        customerCode: "CUST-999",
        relatedInvoiceNo: "INV-999",
        acceptanceDate: "2026-06-07",
        dueDate: "2026-07-07",
        amount: "200.00",
        note: "已全额承兑"
      }
    ]));
    fetchFinanceOrderProfitPage.mockResolvedValue(buildPagedResult([
      {
        orderNo: "SO-001",
        customerCode: "CUST-001",
        revenue: "500.00",
        cost: "180.00",
        expense: "300.00",
        receiptAmount: "120.00",
        acceptanceAmount: "80.00",
        outstandingReceivable: "300.00",
        netProfit: "20.00",
        rawMaterialCost: "0.00",
        greigeFabricCost: "0.00",
        dyeingCost: "0.00",
        finishingCost: "0.00",
        compositeCost: "180.00",
        expenseVendors: "染厂A 300.00",
        expenseSummary: "1 条费用审批单"
      }
    ]));
    fetchFinanceReworkSettlementsPage.mockResolvedValue(buildPagedResult([
      {
        settlementNo: "RWS-001",
        reworkNo: "RW-001",
        taskNo: "PT-001",
        reportNo: "PR-001",
        processType: "DYEING",
        finishingSubProcess: "",
        outsourceFactory: "染厂A",
        batchNo: "REC-LOT-02",
        reworkQty: "8.00",
        processingFee: "22.00",
        settlementDate: "2026-06-20",
        settledBy: "财务甲",
        note: "核销"
      }
    ]));
    fetchFinancePendingReworkCandidatesPage.mockResolvedValue(buildPagedResult([
      {
        reworkNo: "RW-001",
        taskNo: "PT-001",
        reportNo: "PR-001",
        processType: "DYEING",
        finishingSubProcess: "",
        outsourceFactory: "染厂A",
        batchNo: "REC-LOT-02",
        reworkQty: "8.00",
        processingFee: "22.00",
        initiatedAt: "2026-06-19T10:00:00",
        note: "返工说明"
      }
    ]));
    fetchFinanceRawMaterialPurchasesPage.mockResolvedValue(buildPagedResult([]));
    fetchFinanceGreigeFabricsPage.mockResolvedValue(buildPagedResult([]));
    fetchFinanceDyeingProcessingsPage.mockResolvedValue(buildPagedResult([]));
    fetchFinanceFinishingProcessingsPage.mockResolvedValue(buildPagedResult([]));
    fetchFinanceCompositeProcessingsPage.mockResolvedValue(buildPagedResult([]));
    fetchFinanceVoucherLinksPage.mockResolvedValue(buildPagedResult([
      {
        linkType: "PAYMENT",
        documentNo: "PAY-000",
        relatedVoucherNo: "AP-001",
        linkDate: "2026-06-07",
        amount: "50.00"
      },
      {
        linkType: "INVOICE_RECEIPT",
        documentNo: "IR-000",
        relatedVoucherNo: "AP-001",
        linkDate: "2026-06-07",
        amount: "120.00"
      }
    ]));
    fetchFinanceInvoiceLinksPage.mockResolvedValue(buildPagedResult([
      {
        linkType: "RECEIPT",
        documentNo: "REC-000",
        relatedInvoiceNo: "INV-001",
        linkDate: "2026-06-07",
        amount: "120.00"
      },
      {
        linkType: "ACCEPTANCE",
        documentNo: "ACC-000",
        relatedInvoiceNo: "INV-001",
        linkDate: "2026-06-08",
        amount: "80.00"
      }
    ]));
    fetchSalesWorkbench.mockResolvedValue({
      summary: {
        totalOrders: 1,
        confirmedOrders: 1,
        pendingConfirmationOrders: 0,
        totalShortageQty: "0.00"
      },
      orders: [
        {
          orderNo: "SO-001",
          orderDate: "2026-06-08",
          customerCode: "CUST-001",
          salesperson: "业务员甲",
          deliveryDueDate: "2026-06-30",
          actualDeliveryDate: null,
          orderWeightKg: "100.00",
          orderAmount: "800.00",
          remark: "开票订单",
          itemSummary: "FAB-001",
          lineCount: 1,
          totalOrderedQty: "100.00",
          totalDeliveredQty: "0.00",
          merchandiser: "张三",
          shortageQty: "0.00",
          plannedInputQty: "0.00",
          status: "CONFIRMED"
        }
      ]
    });
    fetchProductionWorkbench.mockResolvedValue({
      summary: {
        activeTasks: 1,
        plannedInputQty: "21.60",
        reportedInputQty: "18.00",
        reportedOutputQty: "15.00",
        totalProcessingFee: "66.00"
      },
      tasks: [
        {
          taskNo: "PT-001",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001",
          merchandiser: "张三",
          status: "IN_PROGRESS",
          plannedInputQty: "21.60",
          totalInputQty: "18.00",
          totalOutputQty: "15.00",
          totalProcessingFee: "66.00",
          processReports: []
        },
        {
          taskNo: "PT-999",
          salesOrderNo: "SO-999",
          itemCode: "FAB-999",
          merchandiser: "李四",
          status: "COMPLETED",
          plannedInputQty: "10.00",
          totalInputQty: "10.00",
          totalOutputQty: "10.00",
          totalProcessingFee: "20.00",
          processReports: []
        }
      ]
    });
    fetchDeliveryWorkbenchMock.mockResolvedValue({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 1,
        availableBatchLots: 1,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "126.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户A",
          itemCode: "FAB-001",
          productName: "面料A",
          colorName: "黑色",
          orderQty: "126.00",
          shippedQty: "0.00",
          pendingQty: "126.00",
          deliveryDueDate: "2026-06-30",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "FAB-001",
          warehouseCode: "WH-FG",
          processType: "DYEING",
          outsourceFactory: "染厂A",
          productName: "面料A",
          colorName: "黑色",
          availableQty: "126.00",
          stockQty: "126.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          pendingReworkReturnedAt: null,
          inboundAt: null
        }
      ],
      deliveryOrders: []
    });
    createFinanceReworkSettlementMock.mockResolvedValue({
      settlementNo: "RWS-001",
      reworkNo: "RW-001",
      taskNo: "PT-001",
      reportNo: "PR-001",
      processType: "DYEING",
      finishingSubProcess: "",
      outsourceFactory: "染厂A",
      batchNo: "REC-LOT-02",
      reworkQty: "8.00",
      processingFee: "22.00",
      settlementDate: "2026-06-20",
      settledBy: "财务甲",
      note: "核销"
    });
    HTMLElement.prototype.scrollIntoView = vi.fn();
  });

  it("总览子页不应继续渲染登记付款和返工候选主区块", async () => {
    mockedRoute.path = "/finance/overview";

    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("财务总览");
    expect(wrapper.text()).not.toContain("RW-001");
    expect(wrapper.text()).not.toContain("AP-001");
    expect(wrapper.text()).not.toContain("INV-001");
  });

  it("应根据 batchNo 自动聚焦并带入返工候选", async () => {
    setFinancePath("/finance/create-rework-settlement", {
      focus: "pending-rework",
      batchNo: "REC-LOT-02"
    });
    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(fetchFinanceWorkbench).toHaveBeenCalled();
    expect(wrapper.text()).toContain("来自返工下钻");
    expect(wrapper.text()).toContain("已选返工：RW-001");
    expect((wrapper.vm as unknown as { reworkSettlementForm: { reworkNo: string } }).reworkSettlementForm.reworkNo).toBe("RW-001");
  });

  it("应独立读取付款台账分页数据", async () => {
    mockedRoute.path = "/finance/payments";
    mockedRoute.fullPath = "/finance/payments";
    mockedRoute.query = {};
    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(fetchFinancePaymentsPage).toHaveBeenCalledWith("2026", {
      page: 1,
      size: 20
    });
    expect(wrapper.text()).toContain("PAY-000");
  });

  it("应独立读取待核销返工候选分页数据", async () => {
    mockedRoute.path = "/finance/pending-rework-candidates";
    mockedRoute.fullPath = "/finance/pending-rework-candidates?focus=pending-rework&batchNo=REC-LOT-02";
    mockedRoute.query = {
      focus: "pending-rework",
      batchNo: "REC-LOT-02"
    };

    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(fetchFinancePendingReworkCandidatesPage).toHaveBeenCalledWith("2026", {
      page: 1,
      size: 20
    });
    expect(wrapper.text()).toContain("RW-001");
    expect(wrapper.text()).toContain("REC-LOT-02");
  });

  it("待核销返工候选在缺少点名 query 时应自动带入当前页首条", async () => {
    mockedRoute.path = "/finance/pending-rework-candidates";
    mockedRoute.fullPath = "/finance/pending-rework-candidates?focus=pending-rework";
    mockedRoute.query = {
      focus: "pending-rework"
    };

    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect((wrapper.vm as unknown as { reworkSettlementForm: { reworkNo: string } }).reworkSettlementForm.reworkNo).toBe("RW-001");
  });

  it("应支持按工序筛选待核销返工候选并联动摘要", async () => {
    mockedRoute.path = "/finance/pending-rework-candidates";
    mockedRoute.fullPath = "/finance/pending-rework-candidates";
    mockedRoute.query = {};
    fetchFinancePendingReworkCandidatesPage.mockResolvedValueOnce(buildPagedResult([
      {
        reworkNo: "RW-001",
        taskNo: "PT-001",
        reportNo: "PR-001",
        processType: "DYEING",
        finishingSubProcess: "",
        outsourceFactory: "染厂A",
        batchNo: "REC-LOT-02",
        reworkQty: "8.00",
        processingFee: "22.00",
        initiatedAt: "2026-06-19T10:00:00",
        note: "返工说明"
      },
      {
        reworkNo: "RW-002",
        taskNo: "PT-002",
        reportNo: "PR-002",
        processType: "FINISHING",
        finishingSubProcess: "",
        outsourceFactory: "后整理厂B",
        batchNo: "REC-LOT-03",
        reworkQty: "4.00",
        processingFee: "14.00",
        initiatedAt: "2026-06-20T10:00:00",
        note: "二次返工"
      }
    ]));

    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("候选条数：2");
    expect(wrapper.text()).toContain("候选加工费合计：36.00");

    const selects = wrapper.findAll("select");
    const processFilter = selects.find((node) =>
      node.attributes("data-placeholder")?.includes("工序筛选")
    );
    expect(processFilter).toBeTruthy();
    await processFilter!.setValue("DYEING");
    await flushPromises();

    expect(wrapper.text()).toContain("候选条数：1");
    expect(wrapper.text()).toContain("候选加工费合计：22.00");
    expect(wrapper.text()).toContain("RW-001");
  });

  it("应支持按外协厂筛选待核销返工候选并联动摘要", async () => {
    mockedRoute.path = "/finance/pending-rework-candidates";
    mockedRoute.fullPath = "/finance/pending-rework-candidates";
    mockedRoute.query = {};
    fetchFinancePendingReworkCandidatesPage.mockResolvedValueOnce(buildPagedResult([
      {
        reworkNo: "RW-001",
        taskNo: "PT-001",
        reportNo: "PR-001",
        processType: "DYEING",
        finishingSubProcess: "",
        outsourceFactory: "染厂A",
        batchNo: "REC-LOT-02",
        reworkQty: "8.00",
        processingFee: "22.00",
        initiatedAt: "2026-06-19T10:00:00",
        note: "返工说明"
      },
      {
        reworkNo: "RW-002",
        taskNo: "PT-002",
        reportNo: "PR-002",
        processType: "FINISHING",
        finishingSubProcess: "",
        outsourceFactory: "后整理厂B",
        batchNo: "REC-LOT-03",
        reworkQty: "4.00",
        processingFee: "14.00",
        initiatedAt: "2026-06-20T10:00:00",
        note: "二次返工"
      }
    ]));

    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("候选条数：2");
    expect(wrapper.text()).toContain("候选加工费合计：36.00");

    const selects = wrapper.findAll("select");
    const factoryFilter = selects.find((node) =>
      node.attributes("data-placeholder")?.includes("外协厂筛选")
    );
    expect(factoryFilter).toBeTruthy();
    await factoryFilter!.setValue("后整理厂B");
    await flushPromises();

    expect(wrapper.text()).toContain("候选条数：1");
    expect(wrapper.text()).toContain("候选加工费合计：14.00");
    expect(wrapper.text()).toContain("RW-002");
  });

  it("应支持按加工费区间筛选待核销返工候选并联动摘要", async () => {
    mockedRoute.path = "/finance/pending-rework-candidates";
    mockedRoute.fullPath = "/finance/pending-rework-candidates";
    mockedRoute.query = {};
    fetchFinancePendingReworkCandidatesPage.mockResolvedValueOnce(buildPagedResult([
      {
        reworkNo: "RW-001",
        taskNo: "PT-001",
        reportNo: "PR-001",
        processType: "DYEING",
        finishingSubProcess: "",
        outsourceFactory: "染厂A",
        batchNo: "REC-LOT-02",
        reworkQty: "8.00",
        processingFee: "22.00",
        initiatedAt: "2026-06-19T10:00:00",
        note: "返工说明"
      },
      {
        reworkNo: "RW-002",
        taskNo: "PT-002",
        reportNo: "PR-002",
        processType: "FINISHING",
        finishingSubProcess: "",
        outsourceFactory: "后整理厂B",
        batchNo: "REC-LOT-03",
        reworkQty: "4.00",
        processingFee: "14.00",
        initiatedAt: "2026-06-20T10:00:00",
        note: "二次返工"
      },
      {
        reworkNo: "RW-003",
        taskNo: "PT-003",
        reportNo: "PR-003",
        processType: "DYEING",
        finishingSubProcess: "",
        outsourceFactory: "染厂C",
        batchNo: "REC-LOT-04",
        reworkQty: "6.00",
        processingFee: "18.00",
        initiatedAt: "2026-06-21T10:00:00",
        note: "三次返工"
      }
    ]));

    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("候选条数：3");
    expect(wrapper.text()).toContain("候选加工费合计：54.00");

    const inputs = wrapper.findAll("input");
    const minFeeInput = inputs.find((node) =>
      node.attributes("placeholder")?.includes("最小加工费")
    );
    const maxFeeInput = inputs.find((node) =>
      node.attributes("placeholder")?.includes("最大加工费")
    );
    expect(minFeeInput).toBeTruthy();
    expect(maxFeeInput).toBeTruthy();

    await minFeeInput!.setValue("15");
    await maxFeeInput!.setValue("20");
    await flushPromises();

    const pendingReworkSectionHtml = wrapper.findAll(".panel")
      .find((node) => node.html().includes("待核销返工候选"))?.html() ?? "";

    expect(pendingReworkSectionHtml).toContain("候选条数：1");
    expect(pendingReworkSectionHtml).toContain("候选加工费合计：18.00");
    expect(pendingReworkSectionHtml).toContain("RW-003");
    expect(pendingReworkSectionHtml).not.toContain("RW-002</td>");
  });

  it("应支持按发起时间区间筛选待核销返工候选并联动摘要", async () => {
    mockedRoute.path = "/finance/pending-rework-candidates";
    mockedRoute.fullPath = "/finance/pending-rework-candidates";
    mockedRoute.query = {};
    fetchFinancePendingReworkCandidatesPage.mockResolvedValueOnce(buildPagedResult([
      {
        reworkNo: "RW-001",
        taskNo: "PT-001",
        reportNo: "PR-001",
        processType: "DYEING",
        finishingSubProcess: "",
        outsourceFactory: "染厂A",
        batchNo: "REC-LOT-02",
        reworkQty: "8.00",
        processingFee: "22.00",
        initiatedAt: "2026-06-19T10:00:00",
        note: "返工说明"
      },
      {
        reworkNo: "RW-002",
        taskNo: "PT-002",
        reportNo: "PR-002",
        processType: "FINISHING",
        finishingSubProcess: "",
        outsourceFactory: "后整理厂B",
        batchNo: "REC-LOT-03",
        reworkQty: "4.00",
        processingFee: "14.00",
        initiatedAt: "2026-06-20T10:00:00",
        note: "二次返工"
      },
      {
        reworkNo: "RW-003",
        taskNo: "PT-003",
        reportNo: "PR-003",
        processType: "DYEING",
        finishingSubProcess: "",
        outsourceFactory: "染厂C",
        batchNo: "REC-LOT-04",
        reworkQty: "6.00",
        processingFee: "18.00",
        initiatedAt: "2026-06-21T10:00:00",
        note: "三次返工"
      }
    ]));

    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("候选条数：3");
    expect(wrapper.text()).toContain("候选加工费合计：54.00");

    const inputs = wrapper.findAll("input");
    const startDateInput = inputs.find((node) =>
      node.attributes("placeholder")?.includes("最早发起日期")
    );
    const endDateInput = inputs.find((node) =>
      node.attributes("placeholder")?.includes("最晚发起日期")
    );
    expect(startDateInput).toBeTruthy();
    expect(endDateInput).toBeTruthy();

    await startDateInput!.setValue("2026-06-20");
    await endDateInput!.setValue("2026-06-20");
    await flushPromises();

    const pendingReworkSectionHtml = wrapper.findAll(".panel")
      .find((node) => node.html().includes("待核销返工候选"))?.html() ?? "";

    expect(pendingReworkSectionHtml).toContain("候选条数：1");
    expect(pendingReworkSectionHtml).toContain("候选加工费合计：14.00");
    expect(pendingReworkSectionHtml).toContain("RW-002");
    expect(pendingReworkSectionHtml).not.toContain("RW-001</td>");
    expect(pendingReworkSectionHtml).not.toContain("RW-003</td>");
  });

  it("应根据路由查询参数恢复待核销返工候选筛选状态", async () => {
    mockedRoute.path = "/finance/pending-rework-candidates";
    mockedRoute.fullPath = "/finance/pending-rework-candidates?focus=pending-rework&processType=DYEING&factory=染厂C&feeMin=18&feeMax=20&dateStart=2026-06-21&dateEnd=2026-06-21";
    mockedRoute.query = {
      focus: "pending-rework",
      processType: "DYEING",
      factory: "染厂C",
      feeMin: "18",
      feeMax: "20",
      dateStart: "2026-06-21",
      dateEnd: "2026-06-21"
    };
    fetchFinancePendingReworkCandidatesPage.mockResolvedValueOnce(buildPagedResult([
      {
        reworkNo: "RW-001",
        taskNo: "PT-001",
        reportNo: "PR-001",
        processType: "DYEING",
        finishingSubProcess: "",
        outsourceFactory: "染厂A",
        batchNo: "REC-LOT-02",
        reworkQty: "8.00",
        processingFee: "22.00",
        initiatedAt: "2026-06-19T10:00:00",
        note: "返工说明"
      },
      {
        reworkNo: "RW-002",
        taskNo: "PT-002",
        reportNo: "PR-002",
        processType: "FINISHING",
        finishingSubProcess: "",
        outsourceFactory: "后整理厂B",
        batchNo: "REC-LOT-03",
        reworkQty: "4.00",
        processingFee: "14.00",
        initiatedAt: "2026-06-20T10:00:00",
        note: "二次返工"
      },
      {
        reworkNo: "RW-003",
        taskNo: "PT-003",
        reportNo: "PR-003",
        processType: "DYEING",
        finishingSubProcess: "",
        outsourceFactory: "染厂C",
        batchNo: "REC-LOT-04",
        reworkQty: "6.00",
        processingFee: "18.00",
        initiatedAt: "2026-06-21T10:00:00",
        note: "三次返工"
      }
    ]));

    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const pendingReworkSectionHtml = wrapper.findAll(".panel")
      .find((node) => node.html().includes("待核销返工候选"))?.html() ?? "";

    expect(pendingReworkSectionHtml).toContain("候选条数：1");
    expect(pendingReworkSectionHtml).toContain("RW-003");
    expect(pendingReworkSectionHtml).not.toContain("RW-001</td>");
    expect(pendingReworkSectionHtml).not.toContain("RW-002</td>");
  });

  it("调整待核销返工候选筛选后应回写路由查询参数", async () => {
    mockedRoute.fullPath = "/finance?focus=pending-rework&batchNo=REC-LOT-02";
    mockedRoute.query = {
      focus: "pending-rework",
      batchNo: "REC-LOT-02"
    };
    fetchFinanceWorkbench.mockResolvedValueOnce({
      summary: {
        approvedExpenseAmount: "0.00",
        paidAmount: "0.00",
        receivedAmount: "0.00",
        issuedInvoiceAmount: "0.00",
        acceptanceAmount: "0.00",
        outstandingPayableAmount: "0.00",
        outstandingReceivableAmount: "0.00",
        pendingReworkCount: 3,
        pendingReworkProcessingFee: "54.00",
        settledReworkCount: 0,
        settledReworkProcessingFee: "0.00"
      },
      internalAccountSummary: {
        period: "2026",
        totalRevenue: "0.00",
        totalCost: "0.00",
        totalExpense: "0.00",
        netProfit: "0.00"
      },
      partnerShares: [],
      expenseVouchers: [],
      payments: [],
      rawMaterialPurchases: [],
      greigeFabrics: [],
      dyeingProcessings: [],
      finishingProcessings: [],
      compositeProcessings: [],
      invoiceReceipts: [],
      receipts: [],
      invoices: [],
      acceptances: [],
      reworkSettlements: [],
      pendingReworkCandidates: [
        {
          reworkNo: "RW-001",
          taskNo: "PT-001",
          processType: "DYEING",
          outsourceFactory: "染厂A",
          batchNo: "REC-LOT-02",
          reworkQty: "8.00",
          processingFee: "22.00",
          initiatedAt: "2026-06-19T10:00:00",
          note: "返工说明"
        },
        {
          reworkNo: "RW-003",
          taskNo: "PT-003",
          processType: "DYEING",
          outsourceFactory: "染厂C",
          batchNo: "REC-LOT-04",
          reworkQty: "6.00",
          processingFee: "18.00",
          initiatedAt: "2026-06-21T10:00:00",
          note: "三次返工"
        }
      ]
    });

    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const inputs = wrapper.findAll("input");
    const keywordInput = inputs.find((node) =>
      node.attributes("placeholder")?.includes("返工单号 / 缸号 / 外协厂")
    );
    const minFeeInput = inputs.find((node) =>
      node.attributes("placeholder")?.includes("最小加工费")
    );
    expect(keywordInput).toBeTruthy();
    expect(minFeeInput).toBeTruthy();

    await keywordInput!.setValue("RW-003");
    await minFeeInput!.setValue("18");
    await flushPromises();

    expect(mockedRouterReplace).toHaveBeenCalled();
    const routerCalls = mockedRouterReplace.mock.calls;
    const lastCall = routerCalls[routerCalls.length - 1]?.[0];
    expect(lastCall).toMatchObject({
      query: expect.objectContaining({
        focus: "pending-rework",
        keyword: "RW-003",
        feeMin: "18"
      })
    });
  });

  it("应在同页路由查询变化后重新聚焦返工候选", async () => {
    setFinancePath("/finance/create-rework-settlement", {
      focus: "pending-rework",
      batchNo: "REC-LOT-02"
    });
    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    setFinancePath("/finance/create-rework-settlement", {
      focus: "pending-rework",
      reworkNo: "RW-001"
    });
    await wrapper.vm.$nextTick();
    await flushPromises();

    expect(wrapper.text()).toContain("已选返工：RW-001");
    expect((wrapper.vm as unknown as { reworkSettlementForm: { reworkNo: string } }).reworkSettlementForm.reworkNo).toBe("RW-001");
  });

  it("应根据来源查询参数展示来自生产页的返工下钻提示", async () => {
    setFinancePath("/finance/create-rework-settlement", {
      focus: "pending-rework",
      source: "production",
      reworkNo: "RW-001"
    });

    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("来自生产页");
  });

  it("应根据来源查询参数展示来自老板页的返工下钻提示", async () => {
    setFinancePath("/finance/create-rework-settlement", {
      focus: "pending-rework",
      source: "task-issuance",
      reworkNo: "RW-001"
    });

    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("来自老板页");
  });

  it("应支持批量登记返工核销并展示结果摘要", async () => {
    setFinancePath("/finance/create-rework-settlement", {
      focus: "pending-rework",
      batchNo: "REC-LOT-02"
    });
    fetchFinanceWorkbench.mockResolvedValueOnce({
      summary: {
        approvedExpenseAmount: "0.00",
        paidAmount: "0.00",
        receivedAmount: "0.00",
        issuedInvoiceAmount: "0.00",
        acceptanceAmount: "0.00",
        outstandingPayableAmount: "0.00",
        outstandingReceivableAmount: "0.00",
        pendingReworkCount: 2,
        pendingReworkProcessingFee: "36.00",
        settledReworkCount: 0,
        settledReworkProcessingFee: "0.00"
      },
      internalAccountSummary: {
        period: "2026",
        totalRevenue: "0.00",
        totalCost: "0.00",
        totalExpense: "0.00",
        netProfit: "0.00"
      },
      partnerShares: [],
      expenseVouchers: [],
      payments: [],
      rawMaterialPurchases: [],
      greigeFabrics: [],
      dyeingProcessings: [],
      finishingProcessings: [],
      compositeProcessings: [],
      invoiceReceipts: [],
      receipts: [],
      invoices: [],
      acceptances: [],
      reworkSettlements: [],
      pendingReworkCandidates: [
        {
          reworkNo: "RW-001",
          taskNo: "PT-001",
          processType: "DYEING",
          outsourceFactory: "染厂A",
          batchNo: "REC-LOT-02",
          reworkQty: "8.00",
          processingFee: "22.00",
          initiatedAt: "2026-06-19T10:00:00",
          note: "返工说明"
        },
        {
          reworkNo: "RW-002",
          taskNo: "PT-002",
          processType: "FINISHING",
          outsourceFactory: "后整理厂B",
          batchNo: "REC-LOT-03",
          reworkQty: "4.00",
          processingFee: "14.00",
          initiatedAt: "2026-06-20T10:00:00",
          note: "二次返工"
        }
      ]
    });
    createFinanceReworkSettlementMock
      .mockResolvedValueOnce({
        settlementNo: "RWS-001",
        reworkNo: "RW-001",
        taskNo: "PT-001",
        reportNo: "PR-001",
        processType: "DYEING",
        finishingSubProcess: "",
        outsourceFactory: "染厂A",
        batchNo: "REC-LOT-02",
        reworkQty: "8.00",
        processingFee: "22.00",
        settlementDate: "2026-06-20",
        settledBy: "财务甲",
        note: "核销1"
      })
      .mockResolvedValueOnce({
        settlementNo: "RWS-002",
        reworkNo: "RW-002",
        taskNo: "PT-002",
        reportNo: "PR-002",
        processType: "FINISHING",
        finishingSubProcess: "",
        outsourceFactory: "后整理厂B",
        batchNo: "REC-LOT-03",
        reworkQty: "4.00",
        processingFee: "14.00",
        settlementDate: "2026-06-20",
        settledBy: "财务甲",
        note: "核销2"
      });

    fetchFinancePendingReworkCandidatesPage.mockResolvedValueOnce(buildPagedResult([
      {
        reworkNo: "RW-001",
        taskNo: "PT-001",
        reportNo: "PR-001",
        processType: "DYEING",
        finishingSubProcess: "",
        outsourceFactory: "染厂A",
        batchNo: "REC-LOT-02",
        reworkQty: "8.00",
        processingFee: "22.00",
        initiatedAt: "2026-06-19T10:00:00",
        note: "返工说明"
      },
      {
        reworkNo: "RW-002",
        taskNo: "PT-002",
        reportNo: "PR-002",
        processType: "FINISHING",
        finishingSubProcess: "",
        outsourceFactory: "后整理厂B",
        batchNo: "REC-LOT-03",
        reworkQty: "4.00",
        processingFee: "14.00",
        initiatedAt: "2026-06-20T10:00:00",
        note: "二次返工"
      }
    ]));
    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      selectedPendingReworkNos: string[];
      submitSelectedPendingReworksBatch: () => Promise<void>;
    };
    vm.selectedPendingReworkNos = ["RW-001", "RW-002"];
    await vm.submitSelectedPendingReworksBatch();
    await flushPromises();

    expect(createFinanceReworkSettlementMock).toHaveBeenCalledTimes(2);
    expect(wrapper.text()).toContain("批量核销结果");
    expect(wrapper.text()).toContain("成功条数");
    expect(wrapper.text()).toContain("2");
  });

  it("应支持展示批量核销失败项并重试失败项", async () => {
    setFinancePath("/finance/create-rework-settlement", {
      focus: "pending-rework",
      batchNo: "REC-LOT-02"
    });
    fetchFinanceWorkbench.mockResolvedValueOnce({
      summary: {
        approvedExpenseAmount: "0.00",
        paidAmount: "0.00",
        receivedAmount: "0.00",
        issuedInvoiceAmount: "0.00",
        acceptanceAmount: "0.00",
        outstandingPayableAmount: "0.00",
        outstandingReceivableAmount: "0.00",
        pendingReworkCount: 2,
        pendingReworkProcessingFee: "36.00",
        settledReworkCount: 0,
        settledReworkProcessingFee: "0.00"
      },
      internalAccountSummary: {
        period: "2026",
        totalRevenue: "0.00",
        totalCost: "0.00",
        totalExpense: "0.00",
        netProfit: "0.00"
      },
      partnerShares: [],
      expenseVouchers: [],
      payments: [],
      rawMaterialPurchases: [],
      greigeFabrics: [],
      dyeingProcessings: [],
      finishingProcessings: [],
      compositeProcessings: [],
      invoiceReceipts: [],
      receipts: [],
      invoices: [],
      acceptances: [],
      reworkSettlements: [],
      pendingReworkCandidates: [
        {
          reworkNo: "RW-001",
          taskNo: "PT-001",
          processType: "DYEING",
          outsourceFactory: "染厂A",
          batchNo: "REC-LOT-02",
          reworkQty: "8.00",
          processingFee: "22.00",
          initiatedAt: "2026-06-19T10:00:00",
          note: "返工说明"
        },
        {
          reworkNo: "RW-002",
          taskNo: "PT-002",
          processType: "FINISHING",
          outsourceFactory: "后整理厂B",
          batchNo: "REC-LOT-03",
          reworkQty: "4.00",
          processingFee: "14.00",
          initiatedAt: "2026-06-20T10:00:00",
          note: "二次返工"
        }
      ]
    });
    createFinanceReworkSettlementMock
      .mockResolvedValueOnce({
        settlementNo: "RWS-001",
        reworkNo: "RW-001",
        taskNo: "PT-001",
        reportNo: "PR-001",
        processType: "DYEING",
        finishingSubProcess: "",
        outsourceFactory: "染厂A",
        batchNo: "REC-LOT-02",
        reworkQty: "8.00",
        processingFee: "22.00",
        settlementDate: "2026-06-20",
        settledBy: "财务甲",
        note: "核销1"
      })
      .mockRejectedValueOnce(new Error("RW-002 核销失败"))
      .mockResolvedValueOnce({
        settlementNo: "RWS-002",
        reworkNo: "RW-002",
        taskNo: "PT-002",
        reportNo: "PR-002",
        processType: "FINISHING",
        finishingSubProcess: "",
        outsourceFactory: "后整理厂B",
        batchNo: "REC-LOT-03",
        reworkQty: "4.00",
        processingFee: "14.00",
        settlementDate: "2026-06-20",
        settledBy: "财务甲",
        note: "核销2"
      });

    fetchFinancePendingReworkCandidatesPage.mockResolvedValueOnce(buildPagedResult([
      {
        reworkNo: "RW-001",
        taskNo: "PT-001",
        reportNo: "PR-001",
        processType: "DYEING",
        finishingSubProcess: "",
        outsourceFactory: "染厂A",
        batchNo: "REC-LOT-02",
        reworkQty: "8.00",
        processingFee: "22.00",
        initiatedAt: "2026-06-19T10:00:00",
        note: "返工说明"
      },
      {
        reworkNo: "RW-002",
        taskNo: "PT-002",
        reportNo: "PR-002",
        processType: "FINISHING",
        finishingSubProcess: "",
        outsourceFactory: "后整理厂B",
        batchNo: "REC-LOT-03",
        reworkQty: "4.00",
        processingFee: "14.00",
        initiatedAt: "2026-06-20T10:00:00",
        note: "二次返工"
      }
    ]));
    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      selectedPendingReworkNos: string[];
      submitSelectedPendingReworksBatch: () => Promise<void>;
      retryPendingReworkBatchFailures: () => Promise<void>;
    };
    vm.selectedPendingReworkNos = ["RW-001", "RW-002"];
    await vm.submitSelectedPendingReworksBatch();
    await flushPromises();

    expect(wrapper.text()).toContain("失败项");
    expect(wrapper.text()).toContain("RW-002");
    expect(wrapper.text()).toContain("重试失败项");

    await vm.retryPendingReworkBatchFailures();
    await flushPromises();

    expect(createFinanceReworkSettlementMock).toHaveBeenCalledTimes(3);
    expect(wrapper.text()).toContain("失败条数");
    expect(wrapper.text()).toContain("0");
  });

  it("单笔返工核销后应展示已释放的可发反馈", async () => {
    setFinancePath("/finance/create-rework-settlement", {
      focus: "pending-rework",
      source: "delivery",
      reworkNo: "RW-001",
      batchNo: "REC-LOT-02",
      orderNo: "SO-001"
    });

    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      submitReworkSettlement: () => Promise<void>;
    };
    await vm.submitReworkSettlement();
    await flushPromises();
    await flushPromises();

    expect(fetchDeliveryWorkbenchMock).toHaveBeenCalled();
    expect(wrapper.text()).toContain("释放结果");
    expect(wrapper.text()).toContain("REC-LOT-02 已解除返工占用");
    expect(wrapper.text()).toContain("可发数量 126.00");
  });

  it("单笔返工核销后若仍被占用应提示回来源页复核", async () => {
    setFinancePath("/finance/create-rework-settlement", {
      focus: "pending-rework",
      source: "delivery",
      reworkNo: "RW-001",
      batchNo: "REC-LOT-02",
      orderNo: "SO-001"
    });
    fetchDeliveryWorkbenchMock.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 1,
        availableBatchLots: 1,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "118.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户A",
          itemCode: "FAB-001",
          productName: "面料A",
          colorName: "黑色",
          orderQty: "126.00",
          shippedQty: "0.00",
          pendingQty: "126.00",
          deliveryDueDate: "2026-06-30",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "FAB-001",
          warehouseCode: "WH-FG",
          processType: "DYEING",
          outsourceFactory: "染厂A",
          productName: "面料A",
          colorName: "黑色",
          availableQty: "118.00",
          stockQty: "126.00",
          pendingReworkQty: "8.00",
          deliveryLockReason: "PENDING_RECONCILIATION_AFTER_REWORK",
          pendingReworkNo: "RW-002",
          pendingReworkReturnedAt: "2026-06-20T10:00:00",
          inboundAt: null
        }
      ],
      deliveryOrders: []
    });

    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      submitReworkSettlement: () => Promise<void>;
    };
    await vm.submitReworkSettlement();
    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("释放结果");
    expect(wrapper.text()).toContain("REC-LOT-02 仍存在返工占用");
    expect(wrapper.text()).toContain("待复核返工 RW-002");
    expect(wrapper.text()).toContain("返回来源页");
  });

  it("生产页来源核销后不应把理单可发结果误当作生产释放结果", async () => {
    setFinancePath("/finance/create-rework-settlement", {
      focus: "pending-rework",
      source: "production",
      reworkNo: "RW-001",
      batchNo: "BATCH-001",
      orderNo: "SO-001",
      taskNo: "PT-001"
    });

    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      submitReworkSettlement: () => Promise<void>;
    };
    await vm.submitReworkSettlement();
    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("释放结果");
    expect(wrapper.text()).toContain("核销已完成，请回来源页继续复核释放结果");
    expect(wrapper.text()).not.toContain("已解除返工占用");
  });

  it("批量返工核销后应展示释放结果摘要", async () => {
    setFinancePath("/finance/create-rework-settlement", {
      focus: "pending-rework",
      source: "delivery",
      batchNo: "REC-LOT-02",
      orderNo: "SO-001"
    });
    fetchFinanceWorkbench.mockResolvedValueOnce({
      summary: {
        approvedExpenseAmount: "0.00",
        paidAmount: "0.00",
        receivedAmount: "0.00",
        issuedInvoiceAmount: "0.00",
        acceptanceAmount: "0.00",
        outstandingPayableAmount: "0.00",
        outstandingReceivableAmount: "0.00",
        pendingReworkCount: 2,
        pendingReworkProcessingFee: "36.00",
        settledReworkCount: 0,
        settledReworkProcessingFee: "0.00"
      },
      internalAccountSummary: {
        period: "2026",
        totalRevenue: "0.00",
        totalCost: "0.00",
        totalExpense: "0.00",
        netProfit: "0.00"
      },
      partnerShares: [],
      expenseVouchers: [],
      payments: [],
      rawMaterialPurchases: [],
      greigeFabrics: [],
      dyeingProcessings: [],
      finishingProcessings: [],
      compositeProcessings: [],
      invoiceReceipts: [],
      receipts: [],
      invoices: [],
      acceptances: [],
      reworkSettlements: [],
      pendingReworkCandidates: [
        {
          reworkNo: "RW-001",
          taskNo: "PT-001",
          processType: "DYEING",
          outsourceFactory: "染厂A",
          batchNo: "REC-LOT-02",
          reworkQty: "8.00",
          processingFee: "22.00",
          initiatedAt: "2026-06-19T10:00:00",
          note: "返工说明"
        },
        {
          reworkNo: "RW-002",
          taskNo: "PT-002",
          processType: "FINISHING",
          outsourceFactory: "后整理厂B",
          batchNo: "REC-LOT-03",
          reworkQty: "4.00",
          processingFee: "14.00",
          initiatedAt: "2026-06-20T10:00:00",
          note: "二次返工"
        }
      ]
    });

    fetchFinancePendingReworkCandidatesPage.mockResolvedValueOnce(buildPagedResult([
      {
        reworkNo: "RW-001",
        taskNo: "PT-001",
        reportNo: "PR-001",
        processType: "DYEING",
        finishingSubProcess: "",
        outsourceFactory: "染厂A",
        batchNo: "REC-LOT-02",
        reworkQty: "8.00",
        processingFee: "22.00",
        initiatedAt: "2026-06-19T10:00:00",
        note: "返工说明"
      },
      {
        reworkNo: "RW-002",
        taskNo: "PT-002",
        reportNo: "PR-002",
        processType: "FINISHING",
        finishingSubProcess: "",
        outsourceFactory: "后整理厂B",
        batchNo: "REC-LOT-03",
        reworkQty: "4.00",
        processingFee: "14.00",
        initiatedAt: "2026-06-20T10:00:00",
        note: "二次返工"
      }
    ]));
    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      selectedPendingReworkNos: string[];
      submitSelectedPendingReworksBatch: () => Promise<void>;
    };
    vm.selectedPendingReworkNos = ["RW-001", "RW-002"];
    await vm.submitSelectedPendingReworksBatch();
    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("释放结果");
    expect(wrapper.text()).toContain("已解除返工占用");
  });

  it("应展示返工下钻来源与筛选摘要卡片", async () => {
    setFinancePath("/finance/create-rework-settlement", {
      focus: "pending-rework",
      source: "task-issuance",
      reworkNo: "RW-001",
      factory: "染厂A",
      dateStart: "2026-06-19",
      dateEnd: "2026-06-19"
    });

    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("当前来源");
    expect(wrapper.text()).toContain("来自老板页");
    expect(wrapper.text()).toContain("筛选摘要");
    expect(wrapper.text()).toContain("返工单 RW-001");
    expect(wrapper.text()).toContain("外协厂 染厂A");
    expect(wrapper.text()).toContain("2026-06-19");
  });

  it("应根据老板页来源展示返工核销推荐动作", async () => {
    setFinancePath("/finance/create-rework-settlement", {
      focus: "pending-rework",
      source: "task-issuance",
      reworkNo: "RW-001"
    });

    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("推荐动作");
    expect(wrapper.text()).toContain("核销后回到老板页继续跟进");
  });

  it("应支持从老板页返工下钻视角返回来源页", async () => {
    setFinancePath("/finance/create-rework-settlement", {
      focus: "pending-rework",
      source: "task-issuance",
      reworkNo: "RW-001",
      batchNo: "REC-LOT-02",
      orderNo: "SO-001"
    });

    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const backButton = wrapper.findAll("button").find((button) => button.text().includes("返回来源页"));
    expect(backButton).toBeTruthy();

    await backButton!.trigger("click");

    expect(mockedRouterPush).toHaveBeenCalledWith({
      path: "/task-issuance/issued-records",
      query: {
        orderNo: "SO-001",
        source: "finance-rework",
        batchNo: "REC-LOT-02",
        releasedState: "",
        releasedAvailableQty: "",
        releasedPendingReworkNo: ""
      }
    });
  });

  it("返回理单页时应带回返工释放结果参数", async () => {
    mockedRoute.fullPath = "/finance?focus=pending-rework&source=delivery&reworkNo=RW-001&batchNo=REC-LOT-02&orderNo=SO-001";
    mockedRoute.query = {
      focus: "pending-rework",
      source: "delivery",
      reworkNo: "RW-001",
      batchNo: "REC-LOT-02",
      orderNo: "SO-001"
    };

    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      submitReworkSettlement: () => Promise<void>;
      openPendingReworkSourcePage: () => void;
    };
    await vm.submitReworkSettlement();
    await flushPromises();
    await flushPromises();

    vm.openPendingReworkSourcePage();

    expect(mockedRouterPush).toHaveBeenCalledWith({
      path: "/delivery/available-batch-lots",
      query: {
        orderNo: "SO-001",
        source: "finance-rework",
        batchNo: "REC-LOT-02",
        releasedState: "RELEASED",
        releasedAvailableQty: "126.00",
        releasedPendingReworkNo: ""
      }
    });
  });

  it("即使释放结果文案调整，返回来源页仍应使用结构化结果参数", async () => {
    mockedRoute.fullPath = "/finance?focus=pending-rework&source=delivery&reworkNo=RW-001&batchNo=REC-LOT-02&orderNo=SO-001";
    mockedRoute.query = {
      focus: "pending-rework",
      source: "delivery",
      reworkNo: "RW-001",
      batchNo: "REC-LOT-02",
      orderNo: "SO-001"
    };

    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      pendingReworkReleaseFeedback: {
        message: string;
        details: string[];
        result: {
          batchNo: string;
          releasedState: "RELEASED" | "PENDING";
          releasedAvailableQty: string;
          releasedPendingReworkNo: string;
        } | null;
      } | null;
      openPendingReworkSourcePage: () => void;
    };
    vm.pendingReworkReleaseFeedback = {
      message: "自定义释放结果文案，不应影响回跳参数",
      details: ["自定义明细"],
      result: {
        batchNo: "REC-LOT-02",
        releasedState: "RELEASED",
        releasedAvailableQty: "126.00",
        releasedPendingReworkNo: ""
      }
    };

    vm.openPendingReworkSourcePage();

    expect(mockedRouterPush).toHaveBeenCalledWith({
      path: "/delivery/available-batch-lots",
      query: {
        orderNo: "SO-001",
        source: "finance-rework",
        batchNo: "REC-LOT-02",
        releasedState: "RELEASED",
        releasedAvailableQty: "126.00",
        releasedPendingReworkNo: ""
      }
    });
  });

  it("应按老板页点名的返工候选行高亮对应目标", async () => {
    setFinancePath("/finance/pending-rework-candidates", {
      focus: "pending-rework",
      source: "task-issuance",
      reworkNo: "RW-002",
      batchNo: "REC-LOT-03"
    });
    fetchFinanceWorkbench.mockResolvedValueOnce({
      summary: {
        approvedExpenseAmount: "0.00",
        paidAmount: "0.00",
        receivedAmount: "0.00",
        issuedInvoiceAmount: "0.00",
        acceptanceAmount: "0.00",
        outstandingPayableAmount: "0.00",
        outstandingReceivableAmount: "0.00",
        pendingReworkCount: 2,
        pendingReworkProcessingFee: "36.00",
        settledReworkCount: 0,
        settledReworkProcessingFee: "0.00"
      },
      internalAccountSummary: {
        period: "2026",
        totalRevenue: "0.00",
        totalCost: "0.00",
        totalExpense: "0.00",
        netProfit: "0.00"
      },
      partnerShares: [],
      expenseVouchers: [],
      payments: [],
      rawMaterialPurchases: [],
      greigeFabrics: [],
      dyeingProcessings: [],
      finishingProcessings: [],
      compositeProcessings: [],
      invoiceReceipts: [],
      receipts: [],
      invoices: [],
      acceptances: [],
      reworkSettlements: [],
      pendingReworkCandidates: [
        {
          reworkNo: "RW-001",
          taskNo: "PT-001",
          processType: "DYEING",
          outsourceFactory: "染厂A",
          batchNo: "REC-LOT-02",
          reworkQty: "8.00",
          processingFee: "22.00",
          initiatedAt: "2026-06-19T10:00:00",
          note: "返工说明"
        },
        {
          reworkNo: "RW-002",
          taskNo: "PT-002",
          processType: "FINISHING",
          outsourceFactory: "后整理厂B",
          batchNo: "REC-LOT-03",
          reworkQty: "4.00",
          processingFee: "14.00",
          initiatedAt: "2026-06-20T10:00:00",
          note: "二次返工"
        }
      ]
    });

    fetchFinancePendingReworkCandidatesPage.mockResolvedValueOnce(buildPagedResult([
      {
        reworkNo: "RW-001",
        taskNo: "PT-001",
        reportNo: "PR-001",
        processType: "DYEING",
        finishingSubProcess: "",
        outsourceFactory: "染厂A",
        batchNo: "REC-LOT-02",
        reworkQty: "8.00",
        processingFee: "22.00",
        initiatedAt: "2026-06-19T10:00:00",
        note: "返工说明"
      },
      {
        reworkNo: "RW-002",
        taskNo: "PT-002",
        reportNo: "PR-002",
        processType: "FINISHING",
        finishingSubProcess: "",
        outsourceFactory: "后整理厂B",
        batchNo: "REC-LOT-03",
        reworkQty: "4.00",
        processingFee: "14.00",
        initiatedAt: "2026-06-20T10:00:00",
        note: "二次返工"
      }
    ]));
    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const focusedRows = wrapper.findAll("tr.is-focused");
    expect(focusedRows).toHaveLength(1);
    expect(focusedRows[0].text()).toContain("RW-002");
    expect(focusedRows[0].text()).toContain("REC-LOT-03");
  });

  it("应提供费用单与发票候选，供付款和收款/承兑表单直接选择关联号", async () => {
    setFinancePath("/finance/create-payment");
    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const selects = wrapper.findAll("select");
    const paymentVoucherSelect = selects.find((node) =>
      node.attributes("data-placeholder")?.includes("费用单号")
    );

    expect(paymentVoucherSelect?.html()).toContain("AP-001");
    expect(paymentVoucherSelect?.html()).not.toContain("AP-999");

    setFinancePath("/finance/create-receipt");
    const receiptWrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const invoiceSelects = receiptWrapper.findAll("select").filter((node) =>
      node.attributes("data-placeholder")?.includes("发票号")
    );
    expect(invoiceSelects.length).toBeGreaterThan(0);
    invoiceSelects.forEach((node) => {
      expect(node.html()).toContain("INV-001");
      expect(node.html()).not.toContain("INV-999");
    });
  });

  it("应在选择费用单和发票候选后自动回填供应商或客户字段", async () => {
    setFinancePath("/finance/create-payment");
    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const selects = wrapper.findAll("select");
    const paymentVoucherSelect = selects.find((node) => node.attributes("data-placeholder")?.includes("费用单号"));
    expect(paymentVoucherSelect).toBeDefined();

    await paymentVoucherSelect!.setValue("AP-001");
    await flushPromises();

    expect(wrapper.html()).toContain('value="染厂A"');

    setFinancePath("/finance/create-receipt");
    const receiptWrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const receiptInvoiceSelect = receiptWrapper.findAll("select").find((node) =>
      node.attributes("data-placeholder")?.includes("发票号")
    );
    expect(receiptInvoiceSelect).toBeDefined();
    await receiptInvoiceSelect!.setValue("INV-001");
    await flushPromises();
    expect(receiptWrapper.html()).toContain('value="CUST-001"');
  });

  it("应在选择候选后为付款收票收款承兑自动带出金额建议", async () => {
    setFinancePath("/finance/create-payment");
    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const selects = wrapper.findAll("select");
    const paymentVoucherSelect = selects.find((node) => node.attributes("data-placeholder")?.includes("费用单号"));
    expect(paymentVoucherSelect).toBeDefined();
    await paymentVoucherSelect!.setValue("AP-001");
    await flushPromises();

    expect(wrapper.html()).toContain('placeholder="例如 100" value="250.00"');

    setFinancePath("/finance/create-invoice-receipt");
    const invoiceReceiptWrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });
    await flushPromises();
    await flushPromises();
    const invoiceReceiptSelect = invoiceReceiptWrapper.findAll("select").find((node) =>
      node.attributes("data-placeholder")?.includes("费用单号")
    );
    expect(invoiceReceiptSelect).toBeDefined();
    await invoiceReceiptSelect!.setValue("AP-001");
    await flushPromises();
    expect(invoiceReceiptWrapper.html()).toContain('placeholder="例如 100" value="180.00"');

    setFinancePath("/finance/create-receipt");
    const receiptWrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });
    await flushPromises();
    await flushPromises();
    const receiptInvoiceSelect = receiptWrapper.findAll("select").find((node) =>
      node.attributes("data-placeholder")?.includes("发票号")
    );
    expect(receiptInvoiceSelect).toBeDefined();
    await receiptInvoiceSelect!.setValue("INV-001");
    await flushPromises();
    expect(receiptWrapper.html()).toContain('placeholder="例如 200" value="300.00"');

    setFinancePath("/finance/create-acceptance");
    const acceptanceWrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });
    await flushPromises();
    await flushPromises();
    const acceptanceInvoiceSelect = acceptanceWrapper.findAll("select").find((node) =>
      node.attributes("data-placeholder")?.includes("发票号")
    );
    expect(acceptanceInvoiceSelect).toBeDefined();
    await acceptanceInvoiceSelect!.setValue("INV-001");
    await flushPromises();
    expect(acceptanceWrapper.html()).toContain('placeholder="例如 80" value="300.00"');
  });

  it("应提供开票订单候选，并在选择订单后自动带出客户编码和金额建议", async () => {
    setFinancePath("/finance/create-invoice");
    fetchCustomers.mockResolvedValue([{ code: "CUST-001", name: "测试客户" }]);
    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const orderSelect = wrapper
      .findAll("select")
      .find((node) => node.attributes("data-placeholder")?.includes("销售订单"));

    expect(orderSelect).toBeDefined();
    expect(orderSelect!.html()).toContain("SO-001");

    await orderSelect!.setValue("SO-001");
    await flushPromises();

    const html = wrapper.html();
    expect(html).toContain('value="CUST-001"');
    expect(html).toContain('placeholder="例如 500" value="300.00"');
  });

  it("应在收款台账展示剩余应收与结清状态，并支持按状态筛选", async () => {
    setFinancePath("/finance/receipts");
    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("收款后剩余应收");
    expect(wrapper.text()).toContain("收款结清状态");
    expect(wrapper.text()).toContain("未结清");
    expect(wrapper.text()).toContain("已结清");

    const statusSelects = wrapper.findAll("select").filter((node) =>
      node.attributes("data-placeholder")?.includes("状态筛选")
    );
    const receiptStatusSelect = statusSelects.find((node) =>
      node.attributes("data-placeholder")?.includes("收款状态筛选")
    );
    expect(receiptStatusSelect).toBeDefined();

    await receiptStatusSelect!.setValue("OPEN");
    await flushPromises();

    const receiptSectionHtml = wrapper.findAll("article.panel").find((node) => node.text().includes("收款台账"))?.html() ?? "";
    expect(receiptSectionHtml).toContain("REC-000");
    expect(receiptSectionHtml).not.toContain("REC-999</td>");
  });

  it("应在收票台账和承兑台账展示剩余金额与结清状态，并支持按状态筛选", async () => {
    setFinancePath("/finance/invoice-receipts");
    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("剩余可收票");
    expect(wrapper.text()).toContain("收票状态");
    expect(wrapper.text()).toContain("未收齐");
    expect(wrapper.text()).toContain("已收齐");

    const statusSelects = wrapper.findAll("select").filter((node) =>
      node.attributes("data-placeholder")?.includes("状态筛选")
    );
    const invoiceReceiptStatusSelect = statusSelects.find((node) =>
      node.attributes("data-placeholder")?.includes("收票状态筛选")
    );
    expect(invoiceReceiptStatusSelect).toBeDefined();
    await invoiceReceiptStatusSelect!.setValue("SETTLED");
    await flushPromises();

    const invoiceReceiptSectionHtml = wrapper.findAll("article.panel").find((node) => node.text().includes("收票台账"))?.html() ?? "";
    expect(invoiceReceiptSectionHtml).toContain("IR-999");
    expect(invoiceReceiptSectionHtml).not.toContain("IR-000</td>");

    setFinancePath("/finance/acceptances");
    const acceptanceWrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });
    await flushPromises();
    await flushPromises();

    expect(acceptanceWrapper.text()).toContain("承兑后剩余应收");
    expect(acceptanceWrapper.text()).toContain("承兑结清状态");
    expect(acceptanceWrapper.text()).toContain("未结清");
    expect(acceptanceWrapper.text()).toContain("已结清");

    const acceptanceStatusSelect = acceptanceWrapper.findAll("select").find((node) =>
      node.attributes("data-placeholder")?.includes("承兑状态筛选")
    );
    expect(acceptanceStatusSelect).toBeDefined();
    await acceptanceStatusSelect!.setValue("OPEN");
    await flushPromises();

    const acceptanceSectionHtml = acceptanceWrapper.findAll("article.panel").find((node) => node.text().includes("承兑台账"))?.html() ?? "";
    expect(acceptanceSectionHtml).toContain("ACC-000");
    expect(acceptanceSectionHtml).not.toContain("ACC-999</td>");
  });

  it("应在联动明细区展示小计并支持清空当前查看", async () => {
    setFinancePath("/finance/expense-vouchers");
    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const buttons = wrapper.findAll("button");
    const voucherDrillButton = buttons.find((node) => node.text().includes("查看付款收票"));
    expect(voucherDrillButton).toBeDefined();

    setFinancePath("/finance/voucher-links", {
      voucherNo: "AP-001"
    });
    const voucherWrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });
    await flushPromises();
    await flushPromises();
    const voucherDetailSectionHtml = voucherWrapper.findAll("section.panel").find((node) => node.text().includes("费用单联动明细"))?.html() ?? "";
    expect(voucherDetailSectionHtml).toContain("付款小计");
    expect(voucherDetailSectionHtml).toContain("50.00");
    expect(voucherDetailSectionHtml).toContain("收票小计");
    expect(voucherDetailSectionHtml).toContain("120.00");

    setFinancePath("/finance/invoice-links", {
      invoiceNo: "INV-001"
    });
    const invoiceWrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });
    await flushPromises();
    await flushPromises();
    const invoiceDetailSectionHtml = invoiceWrapper.findAll("section.panel").find((node) => node.text().includes("发票联动明细"))?.html() ?? "";
    expect(invoiceDetailSectionHtml).toContain("收款小计");
    expect(invoiceDetailSectionHtml).toContain("120.00");
    expect(invoiceDetailSectionHtml).toContain("承兑小计");
    expect(invoiceDetailSectionHtml).toContain("80.00");

    const clearButton = invoiceWrapper.findAll("button").find((node) => node.text().includes("清空当前查看"));
    expect(clearButton).toBeDefined();
    await clearButton!.trigger("click");
    await flushPromises();
    expect(invoiceWrapper.text()).toContain("选择发票后查看收款/承兑联动");
  });

  it("应支持从收票、收款、承兑台账回看关联单据", async () => {
    setFinancePath("/finance/invoice-receipts");
    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("查看关联费用单");

    const buttons = wrapper.findAll("button");
    const voucherBackfillButton = buttons.find((node) => node.text().includes("查看关联费用单"));
    expect(voucherBackfillButton).toBeDefined();

    setFinancePath("/finance/voucher-links", {
      voucherNo: "AP-001"
    });
    const voucherWrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });
    await flushPromises();
    await flushPromises();
    expect(voucherWrapper.text()).toContain("当前费用单：AP-001");

    setFinancePath("/finance/invoice-links", {
      invoiceNo: "INV-001"
    });
    const receiptWrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });
    await flushPromises();
    await flushPromises();
    const invoiceLinkWrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });
    setFinancePath("/finance/invoice-links", {
      invoiceNo: "INV-001"
    });
    await flushPromises();
    await flushPromises();
    expect(invoiceLinkWrapper.text()).toContain("当前发票：INV-001");
  });

  it("应在当前选中行高亮并显示联动摘要", async () => {
    setFinancePath("/finance/expense-vouchers");
    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("查看付款收票");

    setFinancePath("/finance/invoice-links", {
      invoiceNo: "INV-001"
    });
    const invoiceWrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });
    await flushPromises();
    await flushPromises();
    expect(invoiceWrapper.text()).toContain("当前发票：INV-001");
    expect(invoiceWrapper.text()).toContain("联动笔数");
  });

  it("应支持从费用单和发票台账轻量下钻查看关联记录", async () => {
    setFinancePath("/finance/expense-vouchers");
    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    setFinancePath("/finance/voucher-links", {
      voucherNo: "AP-001"
    });
    const voucherLinkWrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });
    await flushPromises();
    await flushPromises();
    expect(voucherLinkWrapper.text()).toContain("当前费用单：AP-001");
    expect(voucherLinkWrapper.text()).toContain("PAY-000");
    expect(voucherLinkWrapper.text()).toContain("IR-000");

    setFinancePath("/finance/invoice-links", {
      invoiceNo: "INV-001"
    });
    const invoiceWrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });
    await flushPromises();
    await flushPromises();
    expect(invoiceWrapper.text()).toContain("当前发票：INV-001");
    expect(invoiceWrapper.text()).toContain("REC-000");
    expect(invoiceWrapper.text()).toContain("ACC-000");
  });

  it("应在费用审批单和开票台账展示累计联动金额", async () => {
    setFinancePath("/finance/expense-vouchers");
    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const expenseSectionHtml = wrapper.findAll(".panel").find((node) => node.html().includes("累计已付款"))?.html() ?? "";
    const invoiceSectionHtml = wrapper.findAll(".panel").find((node) => node.html().includes("开票台账"))?.html() ?? "";

    expect(expenseSectionHtml).toContain("累计已付款");
    expect(expenseSectionHtml).toContain("累计已收票");
    expect(expenseSectionHtml).toContain("50.00");
    expect(expenseSectionHtml).toContain("120.00");

    setFinancePath("/finance/invoices");
    const invoiceWrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });
    await flushPromises();
    await flushPromises();
    const invoiceSectionHtmlSecondary = invoiceWrapper.findAll(".panel").find((node) => node.html().includes("开票台账"))?.html() ?? "";
    expect(invoiceSectionHtmlSecondary).toContain("累计已收款");
    expect(invoiceSectionHtmlSecondary).toContain("累计已承兑");
    expect(invoiceSectionHtmlSecondary).toContain("120.00");
    expect(invoiceSectionHtmlSecondary).toContain("80.00");
  });

  it("应在费用审批单和开票台账展示剩余金额与结清状态，并支持按状态筛选", async () => {
    setFinancePath("/finance/expense-vouchers");
    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("剩余可付款");
    expect(wrapper.text()).toContain("付款状态");
    expect(wrapper.text()).toContain("未付清");
    expect(wrapper.text()).toContain("已付清");

    const statusSelects = wrapper.findAll("select").filter((node) =>
      node.attributes("data-placeholder")?.includes("状态筛选")
    );
    const expenseStatusSelect = statusSelects.find((node) =>
      node.attributes("data-placeholder")?.includes("费用单状态筛选")
    );
    expect(expenseStatusSelect).toBeDefined();

    await expenseStatusSelect!.setValue("OPEN");
    await flushPromises();

    const expenseSectionHtml = wrapper.findAll(".panel").find((node) => node.html().includes("累计已付款"))?.html() ?? "";
    expect(expenseSectionHtml).toContain("AP-001");
    expect(expenseSectionHtml).not.toContain("AP-999</td>");

    setFinancePath("/finance/invoices");
    const invoiceWrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });
    await flushPromises();
    await flushPromises();
    expect(invoiceWrapper.text()).toContain("剩余应收");
    expect(invoiceWrapper.text()).toContain("回款状态");
    expect(invoiceWrapper.text()).toContain("未结清");
    expect(invoiceWrapper.text()).toContain("已结清");
    const invoiceStatusSelectSecondary = invoiceWrapper.findAll("select").find((node) =>
      node.attributes("data-placeholder")?.includes("开票状态筛选")
    );
    expect(invoiceStatusSelectSecondary).toBeDefined();
    await invoiceStatusSelectSecondary!.setValue("SETTLED");
    await flushPromises();
    const invoiceSectionHtmlTertiary = invoiceWrapper.findAll(".panel").find((node) => node.html().includes("开票台账"))?.html() ?? "";
    expect(invoiceSectionHtmlTertiary).toContain("INV-999");
    expect(invoiceSectionHtmlTertiary).not.toContain("INV-001</td>");
  });

  it("应在金额超过剩余额度时禁用对应提交按钮", async () => {
    setFinancePath("/finance/create-payment");
    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const paymentVoucherSelect = wrapper.findAll("select").find((node) => node.attributes("data-placeholder")?.includes("费用单号"));
    expect(paymentVoucherSelect).toBeDefined();
    await paymentVoucherSelect!.setValue("AP-001");
    await flushPromises();

    const buttons = wrapper.findAll("button");
    const paymentButton = buttons.find((node) => node.text().includes("登记付款"));
    expect(paymentButton).toBeDefined();

    const resolveAmountInput = (buttonNode: NonNullable<typeof paymentButton>) => {
      const formElement = buttonNode.element.closest("form");
      if (!formElement) {
        return undefined;
      }
      return wrapper.findAll("input").find((node) => {
        const inputElement = node.element as HTMLInputElement;
        return formElement.contains(inputElement)
          && ["例如 100", "例如 200", "例如 500", "例如 80"].includes(node.attributes("placeholder") ?? "");
      });
    };

    const paymentAmountInput = resolveAmountInput(paymentButton!);
    expect(paymentAmountInput).toBeDefined();
    await paymentAmountInput!.setValue("260.00");
    await flushPromises();

    expect(wrapper.text()).toContain("付款金额已超过剩余可付款金额");
    expect(paymentButton!.attributes("disabled")).toBeDefined();
  });

  it("应展示订单利润汇总与单笔利润明细", async () => {
    setFinancePath("/finance/order-profit-summary");
    fetchFinanceWorkbench.mockResolvedValueOnce({
      summary: {
        approvedExpenseAmount: "300.00",
        paidAmount: "50.00",
        receivedAmount: "120.00",
        issuedInvoiceAmount: "500.00",
        acceptanceAmount: "80.00",
        outstandingPayableAmount: "250.00",
        outstandingReceivableAmount: "300.00",
        pendingReworkCount: 1,
        pendingReworkProcessingFee: "22.00",
        settledReworkCount: 0,
        settledReworkProcessingFee: "0.00"
      },
      internalAccountSummary: {
        period: "2026",
        totalRevenue: "500.00",
        totalCost: "180.00",
        totalExpense: "300.00",
        netProfit: "20.00"
      },
      partnerShares: [],
      expenseVouchers: [
        {
          voucherNo: "AP-001",
          taskNo: "PT-001",
          category: "PROCESSING",
          vendorName: "染厂A",
          accountingDate: "2026-06-08",
          amount: "300.00",
          note: "审批加工费"
        }
      ],
      payments: [],
      rawMaterialPurchases: [
        {
          purchaseNo: "RMP-001",
          purchaseDate: "2026-06-06",
          supplierName: "纱厂A",
          specification: "纱线40支",
          quantityPieces: "10",
          weightKg: "50.00",
          unitPrice: "2.00",
          amount: "100.00",
          orderNo: "SO-001",
          note: "原料"
        }
      ],
      greigeFabrics: [
        {
          recordNo: "GF-001",
          recordDate: "2026-06-07",
          vendorName: "坯布厂A",
          specification: "坯布A",
          packageCount: "5",
          weightKg: "40.00",
          unitPrice: "1.00",
          amount: "40.00",
          orderNo: "SO-001",
          note: "坯布"
        }
      ],
      dyeingProcessings: [
        {
          recordNo: "DP-001",
          recordDate: "2026-06-08",
          vendorName: "染厂A",
          fabricName: "法兰绒",
          colorWithStyleNo: "灰 / SO-001",
          packageCount: "5",
          weightKg: "40.00",
          unitPrice: "1.00",
          amount: "40.00",
          orderNo: "SO-001",
          note: "染色"
        }
      ],
      finishingProcessings: [],
      compositeProcessings: [],
      invoiceReceipts: [],
      receipts: [
        {
          receiptNo: "REC-001",
          customerCode: "CUST-001",
          relatedInvoiceNo: "INV-001",
          receiptDate: "2026-06-09",
          amount: "120.00",
          note: "收款"
        }
      ],
      invoices: [
        {
          invoiceNo: "INV-001",
          salesOrderNo: "SO-001",
          customerCode: "CUST-001",
          invoiceDate: "2026-06-08",
          amount: "500.00",
          note: "开票"
        }
      ],
      acceptances: [
        {
          acceptanceNo: "ACC-001",
          customerCode: "CUST-001",
          relatedInvoiceNo: "INV-001",
          acceptanceDate: "2026-06-09",
          dueDate: "2026-12-09",
          amount: "80.00",
          note: "承兑"
        }
      ],
      reworkSettlements: [],
      pendingReworkCandidates: []
    });
    fetchSalesWorkbench.mockResolvedValueOnce({
      summary: {
        totalOrders: 1,
        confirmedOrders: 1,
        pendingConfirmationOrders: 0,
        totalShortageQty: "0.00"
      },
      orders: [
        {
          orderNo: "SO-001",
          orderDate: "2026-06-08",
          customerCode: "CUST-001",
          salesperson: "业务员甲",
          deliveryDueDate: "2026-06-30",
          actualDeliveryDate: null,
          orderWeightKg: "100.00",
          orderAmount: "800.00",
          remark: "利润订单",
          itemSummary: "FAB-001",
          lineCount: 1,
          totalOrderedQty: "100.00",
          totalDeliveredQty: "0.00",
          merchandiser: "张三",
          shortageQty: "0.00",
          plannedInputQty: "0.00",
          status: "CONFIRMED"
        }
      ]
    });
    fetchFinanceRawMaterialPurchasesPage.mockResolvedValueOnce(buildPagedResult([
      {
        purchaseNo: "RMP-001",
        purchaseDate: "2026-06-06",
        supplierName: "纱厂A",
        specification: "纱线A",
        quantityPieces: "10",
        weightKg: "100.00",
        unitPrice: "0.60",
        amount: "60.00",
        orderNo: "SO-001",
        note: "原料"
      }
    ]));
    fetchFinanceGreigeFabricsPage.mockResolvedValueOnce(buildPagedResult([
      {
        recordNo: "GF-001",
        recordDate: "2026-06-07",
        vendorName: "坯布厂A",
        specification: "坯布A",
        packageCount: "5",
        weightKg: "40.00",
        unitPrice: "1.00",
        amount: "40.00",
        orderNo: "SO-001",
        note: "坯布"
      }
    ]));
    fetchFinanceDyeingProcessingsPage.mockResolvedValueOnce(buildPagedResult([
      {
        recordNo: "DP-001",
        recordDate: "2026-06-08",
        vendorName: "染厂A",
        fabricName: "法兰绒",
        colorWithStyleNo: "灰 / SO-001",
        packageCount: "5",
        weightKg: "40.00",
        unitPrice: "1.00",
        amount: "40.00",
        orderNo: "SO-001",
        note: "染色"
      }
    ]));
    fetchFinanceFinishingProcessingsPage.mockResolvedValueOnce(buildPagedResult([]));
    fetchFinanceCompositeProcessingsPage.mockResolvedValueOnce(buildPagedResult([]));

    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("订单利润汇总");
    expect(wrapper.text()).toContain("SO-001");
    expect(wrapper.text()).toContain("收入");
    expect(wrapper.text()).toContain("成本");
    expect(wrapper.text()).toContain("费用");
    expect(wrapper.text()).toContain("净利润");
    expect(wrapper.text()).toContain("已收款");
    expect(wrapper.text()).toContain("已承兑");
    expect(wrapper.text()).toContain("剩余应收");
    expect(wrapper.text()).toContain("120.00");
    expect(wrapper.text()).toContain("80.00");
    expect(wrapper.text()).toContain("300.00");
    expect(wrapper.text()).toContain("180.00");
    expect(wrapper.text()).toContain("300.00");
    expect(wrapper.text()).toContain("20.00");
    setFinancePath("/finance/order-profit-detail", { orderNo: "SO-001" });
    const detailWrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });
    await flushPromises();
    await flushPromises();
    expect(detailWrapper.text()).toContain("单笔利润明细");
    expect(detailWrapper.text()).toContain("染厂A");
  });

  it("应优先展示订单利润分页接口返回的利润汇总结果", async () => {
    setFinancePath("/finance/order-profit-summary");
    fetchFinanceWorkbench.mockResolvedValueOnce({
      summary: {
        approvedExpenseAmount: "0.00",
        paidAmount: "0.00",
        receivedAmount: "0.00",
        issuedInvoiceAmount: "0.00",
        acceptanceAmount: "0.00",
        outstandingPayableAmount: "0.00",
        outstandingReceivableAmount: "0.00",
        pendingReworkCount: 0,
        pendingReworkProcessingFee: "0.00",
        settledReworkCount: 0,
        settledReworkProcessingFee: "0.00"
      },
      internalAccountSummary: {
        period: "2026",
        totalRevenue: "0.00",
        totalCost: "0.00",
        totalExpense: "0.00",
        netProfit: "0.00"
      },
      partnerShares: [],
      expenseVouchers: [],
      payments: [],
      rawMaterialPurchases: [],
      greigeFabrics: [],
      dyeingProcessings: [],
      finishingProcessings: [],
      compositeProcessings: [],
      invoiceReceipts: [],
      receipts: [],
      invoices: [],
      acceptances: [],
      reworkSettlements: [],
      pendingReworkCandidates: []
    });
    fetchSalesWorkbench.mockResolvedValueOnce({
      summary: {
        totalOrders: 0,
        confirmedOrders: 0,
        pendingConfirmationOrders: 0,
        totalShortageQty: "0.00"
      },
      orders: []
    });
    fetchFinanceOrderProfitPage.mockResolvedValueOnce(buildPagedResult([
      {
        orderNo: "SO-BACKEND-001",
        customerCode: "CUST-BACKEND",
        revenue: "900.00",
        cost: "300.00",
        expense: "120.00",
        receiptAmount: "400.00",
        acceptanceAmount: "100.00",
        outstandingReceivable: "400.00",
        netProfit: "480.00",
        rawMaterialCost: "100.00",
        greigeFabricCost: "50.00",
        dyeingCost: "80.00",
        finishingCost: "40.00",
        compositeCost: "30.00",
        expenseVendors: "染厂A 120.00",
        expenseSummary: "1 条费用审批单"
      }
    ]));

    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(fetchFinanceOrderProfitPage).toHaveBeenCalled();
    expect(wrapper.text()).toContain("SO-BACKEND-001");
    expect(wrapper.text()).toContain("CUST-BACKEND");
    expect(wrapper.text()).toContain("900.00");
    expect(wrapper.text()).toContain("480.00");
    expect(wrapper.text()).toContain("400.00");
  });

  it("应支持按订单号或客户筛选订单利润汇总，并切换当前利润明细", async () => {
    setFinancePath("/finance/order-profit-summary");
    fetchFinanceWorkbench.mockResolvedValueOnce({
      summary: {
        approvedExpenseAmount: "0.00",
        paidAmount: "0.00",
        receivedAmount: "0.00",
        issuedInvoiceAmount: "0.00",
        acceptanceAmount: "0.00",
        outstandingPayableAmount: "0.00",
        outstandingReceivableAmount: "0.00",
        pendingReworkCount: 0,
        pendingReworkProcessingFee: "0.00",
        settledReworkCount: 0,
        settledReworkProcessingFee: "0.00"
      },
      internalAccountSummary: {
        period: "2026",
        totalRevenue: "0.00",
        totalCost: "0.00",
        totalExpense: "0.00",
        netProfit: "0.00"
      },
      partnerShares: [],
      expenseVouchers: [],
      payments: [],
      rawMaterialPurchases: [],
      greigeFabrics: [],
      dyeingProcessings: [],
      finishingProcessings: [],
      compositeProcessings: [],
      invoiceReceipts: [],
      receipts: [],
      invoices: [],
      acceptances: [],
      reworkSettlements: [],
      pendingReworkCandidates: []
    });
    fetchSalesWorkbench.mockResolvedValueOnce({
      summary: {
        totalOrders: 0,
        confirmedOrders: 0,
        pendingConfirmationOrders: 0,
        totalShortageQty: "0.00"
      },
      orders: []
    });
    fetchFinanceOrderProfitPage.mockResolvedValueOnce(buildPagedResult([
      {
        orderNo: "SO-BACKEND-001",
        customerCode: "CUST-BACKEND",
        revenue: "900.00",
        cost: "300.00",
        expense: "120.00",
        receiptAmount: "400.00",
        acceptanceAmount: "100.00",
        outstandingReceivable: "400.00",
        netProfit: "480.00",
        rawMaterialCost: "100.00",
        greigeFabricCost: "50.00",
        dyeingCost: "80.00",
        finishingCost: "40.00",
        compositeCost: "30.00",
        expenseVendors: "染厂A 120.00",
        expenseSummary: "1 条费用审批单"
      },
      {
        orderNo: "SO-BACKEND-002",
        customerCode: "CUST-SECOND",
        revenue: "600.00",
        cost: "250.00",
        expense: "50.00",
        receiptAmount: "100.00",
        acceptanceAmount: "0.00",
        outstandingReceivable: "500.00",
        netProfit: "300.00",
        rawMaterialCost: "90.00",
        greigeFabricCost: "60.00",
        dyeingCost: "50.00",
        finishingCost: "30.00",
        compositeCost: "20.00",
        expenseVendors: "后整理厂B 50.00",
        expenseSummary: "1 条费用审批单"
      }
    ]));

    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("SO-BACKEND-001");
    expect(wrapper.text()).toContain("SO-BACKEND-002");

    const filterInput = wrapper
      .findAll("input")
      .find((node) => node.attributes("placeholder")?.includes("订单号 / 客户"));
    expect(filterInput).toBeDefined();

    await filterInput!.setValue("SECOND");
    await flushPromises();

    expect(wrapper.text()).not.toContain("SO-BACKEND-001");
    expect(wrapper.text()).toContain("SO-BACKEND-002");
    const profitButton = wrapper.findAll("button").find((node) => node.text().includes("查看利润明细"));
    expect(profitButton).toBeDefined();
    await profitButton!.trigger("click");
    await flushPromises();

    fetchFinanceOrderProfitPage.mockResolvedValueOnce(buildPagedResult([
      {
        orderNo: "SO-BACKEND-002",
        customerCode: "CUST-SECOND",
        revenue: "600.00",
        cost: "250.00",
        expense: "50.00",
        receiptAmount: "100.00",
        acceptanceAmount: "0.00",
        outstandingReceivable: "500.00",
        netProfit: "300.00",
        rawMaterialCost: "90.00",
        greigeFabricCost: "60.00",
        dyeingCost: "50.00",
        finishingCost: "30.00",
        compositeCost: "20.00",
        expenseVendors: "后整理厂B 50.00",
        expenseSummary: "1 条费用审批单"
      }
    ]));
    setFinancePath("/finance/order-profit-detail", { orderNo: "SO-BACKEND-002" });
    const detailWrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });
    await flushPromises();
    await flushPromises();
    expect(detailWrapper.text()).toContain("当前查看 SO-BACKEND-002 的收入、成本、费用拆分。");
    expect(detailWrapper.text()).toContain("后整理厂B 50.00");
  });

  it("应独立读取订单利润汇总分页数据", async () => {
    mockedRoute.path = "/finance/order-profit-summary";
    mockedRoute.fullPath = "/finance/order-profit-summary";
    mockedRoute.query = {};
    fetchFinanceOrderProfitPage.mockResolvedValueOnce({
      items: [
        {
          orderNo: "SO-PROFIT-PAGE-002",
          customerCode: "CUST-PROFIT-B",
          revenue: "800.00",
          cost: "350.00",
          expense: "120.00",
          receiptAmount: "300.00",
          acceptanceAmount: "100.00",
          outstandingReceivable: "400.00",
          netProfit: "330.00",
          rawMaterialCost: "100.00",
          greigeFabricCost: "70.00",
          dyeingCost: "80.00",
          finishingCost: "50.00",
          compositeCost: "50.00",
          expenseVendors: "整理厂B 120.00",
          expenseSummary: "1 条费用审批单"
        }
      ],
      page: 1,
      size: 20,
      total: 2,
      totalPages: 1
    });
    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(fetchFinanceOrderProfitPage).toHaveBeenCalledWith("2026", {
      page: 1,
      size: 20
    });
    expect(wrapper.text()).toContain("订单利润汇总");
    expect(wrapper.text()).toContain("SO-PROFIT-PAGE-002");
    expect(wrapper.text()).toContain("CUST-PROFIT-B");
    expect(wrapper.text()).toContain("330.00");
  });

  it("应支持从开票台账联动到对应订单利润明细", async () => {
    mockedRoute.path = "/finance/invoices";
    mockedRoute.fullPath = "/finance/invoices";
    mockedRoute.query = {};
    fetchFinanceWorkbench.mockResolvedValueOnce({
      summary: {
        approvedExpenseAmount: "0.00",
        paidAmount: "0.00",
        receivedAmount: "0.00",
        issuedInvoiceAmount: "0.00",
        acceptanceAmount: "0.00",
        outstandingPayableAmount: "0.00",
        outstandingReceivableAmount: "0.00",
        pendingReworkCount: 0,
        pendingReworkProcessingFee: "0.00",
        settledReworkCount: 0,
        settledReworkProcessingFee: "0.00"
      },
      internalAccountSummary: {
        period: "2026",
        totalRevenue: "0.00",
        totalCost: "0.00",
        totalExpense: "0.00",
        netProfit: "0.00"
      },
      partnerShares: [],
      expenseVouchers: [],
      payments: [],
      rawMaterialPurchases: [],
      greigeFabrics: [],
      dyeingProcessings: [],
      finishingProcessings: [],
      compositeProcessings: [],
      invoiceReceipts: [],
      receipts: [],
      invoices: [
        {
          invoiceNo: "INV-BACKEND-001",
          salesOrderNo: "SO-BACKEND-001",
          customerCode: "CUST-BACKEND",
          invoiceDate: "2026-06-08",
          amount: "900.00",
          note: "开票A"
        },
        {
          invoiceNo: "INV-BACKEND-002",
          salesOrderNo: "SO-BACKEND-002",
          customerCode: "CUST-SECOND",
          invoiceDate: "2026-06-09",
          amount: "600.00",
          note: "开票B"
        }
      ],
      acceptances: [],
      reworkSettlements: [],
      pendingReworkCandidates: []
    });
    fetchSalesWorkbench.mockResolvedValueOnce({
      summary: {
        totalOrders: 0,
        confirmedOrders: 0,
        pendingConfirmationOrders: 0,
        totalShortageQty: "0.00"
      },
      orders: []
    });
    fetchFinanceOrderProfitPage.mockResolvedValueOnce(buildPagedResult([
      {
        orderNo: "SO-BACKEND-001",
        customerCode: "CUST-BACKEND",
        revenue: "900.00",
        cost: "300.00",
        expense: "120.00",
        receiptAmount: "400.00",
        acceptanceAmount: "100.00",
        outstandingReceivable: "400.00",
        netProfit: "480.00",
        rawMaterialCost: "100.00",
        greigeFabricCost: "50.00",
        dyeingCost: "80.00",
        finishingCost: "40.00",
        compositeCost: "30.00",
        expenseVendors: "染厂A 120.00",
        expenseSummary: "1 条费用审批单"
      },
      {
        orderNo: "SO-BACKEND-002",
        customerCode: "CUST-SECOND",
        revenue: "600.00",
        cost: "250.00",
        expense: "50.00",
        receiptAmount: "100.00",
        acceptanceAmount: "0.00",
        outstandingReceivable: "500.00",
        netProfit: "300.00",
        rawMaterialCost: "90.00",
        greigeFabricCost: "60.00",
        dyeingCost: "50.00",
        finishingCost: "30.00",
        compositeCost: "20.00",
        expenseVendors: "后整理厂B 50.00",
        expenseSummary: "1 条费用审批单"
      }
    ]));

    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const profitLinkButton = wrapper
      .findAll("button")
      .find((node) => node.text().includes("查看订单利润"));
    expect(profitLinkButton).toBeDefined();

    await profitLinkButton!.trigger("click");
    await flushPromises();

    expect(mockedRouterPush).toHaveBeenCalledWith({
      path: "/finance/order-profit-detail",
      query: expect.objectContaining({
        orderNo: "SO-001",
        orderProfitPage: "1",
        orderProfitSize: "20"
      })
    });
  });

  it("应为单笔利润明细提供打印和导出入口", async () => {
    setFinancePath("/finance/order-profit-detail");
    fetchFinanceWorkbench.mockResolvedValueOnce({
      summary: {
        approvedExpenseAmount: "0.00",
        paidAmount: "0.00",
        receivedAmount: "0.00",
        issuedInvoiceAmount: "0.00",
        acceptanceAmount: "0.00",
        outstandingPayableAmount: "0.00",
        outstandingReceivableAmount: "0.00",
        pendingReworkCount: 0,
        pendingReworkProcessingFee: "0.00",
        settledReworkCount: 0,
        settledReworkProcessingFee: "0.00"
      },
      internalAccountSummary: {
        period: "2026",
        totalRevenue: "0.00",
        totalCost: "0.00",
        totalExpense: "0.00",
        netProfit: "0.00"
      },
      partnerShares: [],
      expenseVouchers: [],
      payments: [],
      rawMaterialPurchases: [],
      greigeFabrics: [],
      dyeingProcessings: [],
      finishingProcessings: [],
      compositeProcessings: [],
      invoiceReceipts: [],
      receipts: [],
      invoices: [],
      acceptances: [],
      orderProfitRows: [
        {
          orderNo: "SO-BACKEND-001",
          customerCode: "CUST-BACKEND",
          revenue: "900.00",
          cost: "300.00",
          expense: "120.00",
          receiptAmount: "400.00",
          acceptanceAmount: "100.00",
          outstandingReceivable: "400.00",
          netProfit: "480.00",
          rawMaterialCost: "100.00",
          greigeFabricCost: "50.00",
          dyeingCost: "80.00",
          finishingCost: "40.00",
          compositeCost: "30.00",
          expenseVendors: "染厂A 120.00",
          expenseSummary: "1 条费用审批单"
        }
      ],
      reworkSettlements: [],
      pendingReworkCandidates: []
    });
    fetchSalesWorkbench.mockResolvedValueOnce({
      summary: {
        totalOrders: 0,
        confirmedOrders: 0,
        pendingConfirmationOrders: 0,
        totalShortageQty: "0.00"
      },
      orders: []
    });
    fetchProductionWorkbench.mockResolvedValueOnce({
      summary: {
        activeTasks: 0,
        plannedInputQty: "0.00",
        reportedInputQty: "0.00",
        reportedOutputQty: "0.00",
        totalProcessingFee: "0.00"
      },
      tasks: []
    });

    const wrapper = shallowMount(FinanceView, {
      global: {
        stubs: {
          "el-input": ElInputStub,
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("打印明细");
    expect(wrapper.text()).toContain("导出明细");
  });
});


