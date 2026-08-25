import { describe, expect, it } from "vitest";
import financeViewSource from "./FinanceView.vue?raw";
import financeReworkReturnSource from "./financeReworkReturn.ts?raw";

describe("FinanceView workbook export", () => {
  it("财务工作台应提供财务台账导出入口", () => {
    expect(financeViewSource).toContain("导出财务台账");
    expect(financeViewSource).toContain("exportFinanceWorkbenchWorkbook");
    expect(financeViewSource).toContain("downloadWorkbook");
  });

  it("财务工作台应提供成本台账打印入口", () => {
    expect(financeViewSource).toContain("打印成本台账");
    expect(financeViewSource).toContain("fetchFinanceWorkbenchPrintHtml");
    expect(financeViewSource).toContain("printCostLedger");
    expect(financeViewSource).toContain("openPrintWindow");
  });

  it("财务工作台应提供财务主台账打印入口", () => {
    expect(financeViewSource).toContain("打印财务主台账");
    expect(financeViewSource).toContain("fetchFinanceWorkbenchSummaryPrintHtml");
    expect(financeViewSource).toContain("printFinanceSummary");
    expect(financeViewSource).toContain("openPrintWindow");
  });

  it("财务工作台应提供内账汇总独立打印入口", () => {
    expect(financeViewSource).toContain("打印内账汇总");
    expect(financeViewSource).toContain("fetchFinanceInternalAccountSummaryPrintHtml");
    expect(financeViewSource).toContain("printInternalAccountSummary");
    expect(financeViewSource).toContain("openPrintWindow");
  });

  it("财务工作台应提供付款台账独立打印入口", () => {
    expect(financeViewSource).toContain("打印付款台账");
    expect(financeViewSource).toContain("fetchFinancePaymentPrintHtml");
    expect(financeViewSource).toContain("printPaymentLedger");
    expect(financeViewSource).toContain("openPrintWindow");
  });

  it("财务工作台应提供收票台账独立打印入口", () => {
    expect(financeViewSource).toContain("打印收票台账");
    expect(financeViewSource).toContain("fetchFinanceInvoiceReceiptPrintHtml");
    expect(financeViewSource).toContain("printInvoiceReceiptLedger");
    expect(financeViewSource).toContain("openPrintWindow");
  });

  it("财务工作台应提供收款台账独立打印入口", () => {
    expect(financeViewSource).toContain("打印收款台账");
    expect(financeViewSource).toContain("fetchFinanceReceiptPrintHtml");
    expect(financeViewSource).toContain("printReceiptLedger");
    expect(financeViewSource).toContain("openPrintWindow");
  });

  it("财务工作台应提供开票台账独立打印入口", () => {
    expect(financeViewSource).toContain("打印开票台账");
    expect(financeViewSource).toContain("fetchFinanceInvoicePrintHtml");
    expect(financeViewSource).toContain("printInvoiceLedger");
    expect(financeViewSource).toContain("openPrintWindow");
  });

  it("财务工作台应提供承兑台账独立打印入口", () => {
    expect(financeViewSource).toContain("打印承兑台账");
    expect(financeViewSource).toContain("fetchFinanceAcceptancePrintHtml");
    expect(financeViewSource).toContain("printAcceptanceLedger");
    expect(financeViewSource).toContain("openPrintWindow");
  });

  it("财务工作台应提供返工核销台账独立打印与导出入口", () => {
    expect(financeViewSource).toContain("打印返工核销台账");
    expect(financeViewSource).toContain("导出返工核销台账");
    expect(financeViewSource).toContain("fetchFinanceReworkSettlementPrintHtml");
    expect(financeViewSource).toContain("exportFinanceReworkSettlementWorkbook");
    expect(financeViewSource).toContain("printReworkSettlementLedger");
    expect(financeViewSource).toContain("exportReworkSettlementWorkbook");
  });

  it("财务工作台应提供付清清单导出入口", () => {
    expect(financeViewSource).toContain("导出付清清单");
    expect(financeViewSource).toContain("exportPaymentClearanceWorkbook");
    expect(financeViewSource).toContain("exportPaymentClearance");
  });

  it("财务工作台应提供收票录入与台账展示", () => {
    expect(financeViewSource).toContain("登记收票");
    expect(financeViewSource).toContain("收票台账");
    expect(financeViewSource).toContain("createFinanceInvoiceReceipt");
    expect(financeViewSource).toContain("submitInvoiceReceipt");
    expect(financeViewSource).toContain("可留空自动生成");
  });

  it("财务工作台应提供收票历史导入入口", () => {
    expect(financeViewSource).toContain("导入收票历史");
    expect(financeViewSource).toContain("importFinanceInvoiceReceipts");
    expect(financeViewSource).toContain("handleInvoiceReceiptImportChange");
  });

  it("财务工作台应提供付款收票历史导入入口", () => {
    expect(financeViewSource).toContain("导入付款收票历史");
    expect(financeViewSource).toContain("importFinancePaymentClearances");
    expect(financeViewSource).toContain("handlePaymentClearanceImportChange");
  });

  it("财务工作台应提供内账付款记录导入入口", () => {
    expect(financeViewSource).toContain("导入付款记录");
    expect(financeViewSource).toContain("importFinanceInternalAccountPayments");
    expect(financeViewSource).toContain("handleInternalPaymentImportChange");
  });

  it("财务工作台应提供原料采购记录导入与台账入口", () => {
    expect(financeViewSource).toContain("导入原料采购记录");
    expect(financeViewSource).toContain("importFinanceInternalAccountRawMaterialPurchases");
    expect(financeViewSource).toContain("handleRawMaterialPurchaseImportChange");
    expect(financeViewSource).toContain("原料采购台账");
  });

  it("财务页的原料采购台账应接入独立分页查询", () => {
    expect(financeViewSource).toContain("fetchFinanceRawMaterialPurchasesPage");
    expect(financeViewSource).toContain("rawMaterialPurchasesCurrentPage");
    expect(financeViewSource).toContain("rawMaterialPurchasesPageSize");
    expect(financeViewSource).toContain("rawMaterialPurchasesTotal");
  });

  it("财务工作台应提供坯布记录导入与台账入口", () => {
    expect(financeViewSource).toContain("导入坯布记录");
    expect(financeViewSource).toContain("importFinanceInternalAccountGreigeFabrics");
    expect(financeViewSource).toContain("handleGreigeFabricImportChange");
    expect(financeViewSource).toContain("坯布台账");
  });

  it("财务页的坯布台账应接入独立分页查询", () => {
    expect(financeViewSource).toContain("fetchFinanceGreigeFabricsPage");
    expect(financeViewSource).toContain("greigeFabricsCurrentPage");
    expect(financeViewSource).toContain("greigeFabricsPageSize");
    expect(financeViewSource).toContain("greigeFabricsTotal");
  });

  it("财务工作台应提供染色加工记录导入与台账入口", () => {
    expect(financeViewSource).toContain("导入染色加工记录");
    expect(financeViewSource).toContain("importFinanceInternalAccountDyeingProcessings");
    expect(financeViewSource).toContain("handleDyeingProcessingImportChange");
    expect(financeViewSource).toContain("染色加工台账");
  });

  it("财务页的染色加工台账应接入独立分页查询", () => {
    expect(financeViewSource).toContain("fetchFinanceDyeingProcessingsPage");
    expect(financeViewSource).toContain("dyeingProcessingsCurrentPage");
    expect(financeViewSource).toContain("dyeingProcessingsPageSize");
    expect(financeViewSource).toContain("dyeingProcessingsTotal");
  });

  it("财务工作台应提供后整理加工记录导入与台账入口", () => {
    expect(financeViewSource).toContain("导入后整理加工记录");
    expect(financeViewSource).toContain("importFinanceInternalAccountFinishingProcessings");
    expect(financeViewSource).toContain("handleFinishingProcessingImportChange");
    expect(financeViewSource).toContain("后整理加工台账");
  });

  it("财务页的后整理加工台账应接入独立分页查询", () => {
    expect(financeViewSource).toContain("fetchFinanceFinishingProcessingsPage");
    expect(financeViewSource).toContain("finishingProcessingsCurrentPage");
    expect(financeViewSource).toContain("finishingProcessingsPageSize");
    expect(financeViewSource).toContain("finishingProcessingsTotal");
  });

  it("财务工作台应提供复合加工记录导入与台账入口", () => {
    expect(financeViewSource).toContain("导入复合加工记录");
    expect(financeViewSource).toContain("importFinanceInternalAccountCompositeProcessings");
    expect(financeViewSource).toContain("handleCompositeProcessingImportChange");
    expect(financeViewSource).toContain("复合加工台账");
  });

  it("财务页的复合加工台账应接入独立分页查询", () => {
    expect(financeViewSource).toContain("fetchFinanceCompositeProcessingsPage");
    expect(financeViewSource).toContain("compositeProcessingsCurrentPage");
    expect(financeViewSource).toContain("compositeProcessingsPageSize");
    expect(financeViewSource).toContain("compositeProcessingsTotal");
  });

  it("财务工作台应提供内账收款记录导入入口", () => {
    expect(financeViewSource).toContain("导入收款记录");
    expect(financeViewSource).toContain("importFinanceInternalAccountReceipts");
    expect(financeViewSource).toContain("handleInternalReceiptImportChange");
  });

  it("财务工作台应提供内账承兑台账导入入口", () => {
    expect(financeViewSource).toContain("导入承兑台账");
    expect(financeViewSource).toContain("importFinanceInternalAccountAcceptances");
    expect(financeViewSource).toContain("handleInternalAcceptanceImportChange");
  });

  it("财务工作台应展示返工核销摘要与台账列表", () => {
    expect(financeViewSource).toContain("待返工核销");
    expect(financeViewSource).toContain("已核销返工");
    expect(financeViewSource).toContain("返工核销台账");
    expect(financeViewSource).toContain("workbench.reworkSettlements");
    expect(financeViewSource).toContain("待核销返工候选");
    expect(financeViewSource).toContain("当前期间暂无待核销返工候选");
    expect(financeViewSource).toContain("带入核销表单");
    expect(financeViewSource).toContain("applyPendingReworkCandidate");
  });

  it("财务页的返工核销台账应接入独立分页查询", () => {
    expect(financeViewSource).toContain("fetchFinanceReworkSettlementsPage");
    expect(financeViewSource).toContain("reworkSettlementCurrentPage");
    expect(financeViewSource).toContain("reworkSettlementPageSize");
    expect(financeViewSource).toContain("reworkSettlementTotal");
    expect(financeViewSource).toContain("handleReworkSettlementCurrentPageChange");
    expect(financeViewSource).toContain("handleReworkSettlementPageSizeChange");
  });

  it("财务工作台应为待核销返工候选提供工序与外协厂筛选及摘要统计", () => {
    expect(financeViewSource).toContain("待核销返工候选");
    expect(financeViewSource).toContain("fetchFinancePendingReworkCandidatesPage");
    expect(financeViewSource).toContain("pendingReworkCandidatesCurrentPage");
    expect(financeViewSource).toContain("pendingReworkCandidatesPageSize");
    expect(financeViewSource).toContain("pendingReworkCandidatesTotal");
    expect(financeViewSource).toContain("pendingReworkProcessFilter");
    expect(financeViewSource).toContain("pendingReworkFactoryFilter");
    expect(financeViewSource).toContain("filteredPendingReworkCandidates");
    expect(financeViewSource).toContain("候选条数");
    expect(financeViewSource).toContain("候选加工费合计");
  });

  it("财务工作台应为待核销返工候选提供加工费区间与发起时间筛选", () => {
    expect(financeViewSource).toContain("pendingReworkProcessingFeeMin");
    expect(financeViewSource).toContain("pendingReworkProcessingFeeMax");
    expect(financeViewSource).toContain("pendingReworkInitiatedDateStart");
    expect(financeViewSource).toContain("pendingReworkInitiatedDateEnd");
    expect(financeViewSource).toContain("最小加工费");
    expect(financeViewSource).toContain("最晚发起日期");
  });

  it("财务工作台应提供返工核销登记入口", () => {
    expect(financeViewSource).toContain("登记返工核销");
    expect(financeViewSource).toContain("createFinanceReworkSettlement");
    expect(financeViewSource).toContain("buildFinanceReworkSettlementSubmission");
    expect(financeViewSource).toContain("submitReworkSettlement");
    expect(financeViewSource).toContain("请选择待核销返工单号");
    expect(financeViewSource).toContain("可留空自动生成");
    expect(financeViewSource).toContain("pendingReworkCandidates.value");
    expect(financeViewSource).toContain("el-select");
    expect(financeViewSource).toContain("已选返工：");
    expect(financeViewSource).toContain("selectedPendingReworkCandidate");
    expect(financeViewSource).toContain("核销单号（可选）");
    expect(financeViewSource).toContain("可留空自动生成");
  });

  it("财务工作台应支持批量选择返工候选并批量登记核销", () => {
    expect(financeViewSource).toContain("selectedPendingReworkNos");
    expect(financeViewSource).toContain("togglePendingReworkSelection");
    expect(financeViewSource).toContain("submitSelectedPendingReworksBatch");
    expect(financeViewSource).toContain("批量登记核销");
  });

  it("财务工作台应展示返工批量核销结果摘要", () => {
    expect(financeViewSource).toContain("pendingReworkBatchSettlementResult");
    expect(financeViewSource).toContain("批量核销结果");
    expect(financeViewSource).toContain("成功条数");
    expect(financeViewSource).toContain("失败条数");
  });

  it("财务工作台应展示返工批量核销失败项摘要并支持重试", () => {
    expect(financeViewSource).toContain("pendingReworkBatchFailedItems");
    expect(financeViewSource).toContain("失败项");
    expect(financeViewSource).toContain("重试失败项");
    expect(financeViewSource).toContain("retryPendingReworkBatchFailures");
  });

  it("财务工作台应在返工核销后展示释放结果反馈", () => {
    expect(financeViewSource).toContain("pendingReworkReleaseFeedback");
    expect(financeViewSource).toContain("释放结果");
    expect(financeViewSource).toContain("refreshPendingReworkReleaseFeedback");
    expect(financeViewSource).toContain("fetchDeliveryWorkbench");
  });

  it("返工释放结果应抽到独立工具模块统一解析和组装", () => {
    expect(financeReworkReturnSource).toContain("readFinanceReworkReturnResult");
    expect(financeReworkReturnSource).toContain("formatFinanceReworkReturnMessage");
    expect(financeReworkReturnSource).toContain("getFinanceReworkReturnBadge");
    expect(financeReworkReturnSource).toContain("buildFinanceReworkReturnQuery");
  });

  it("财务工作台应根据来源查询参数展示准确的返工下钻提示", () => {
    expect(financeViewSource).toContain("pendingReworkSourceLabel");
    expect(financeViewSource).toContain('case "production"');
    expect(financeViewSource).toContain('case "delivery"');
    expect(financeViewSource).toContain('case "task-issuance"');
    expect(financeViewSource).toContain("来自生产页");
    expect(financeViewSource).toContain("来自理单页");
    expect(financeViewSource).toContain("来自老板页");
  });

  it("财务工作台应展示返工下钻来源与筛选摘要卡片", () => {
    expect(financeViewSource).toContain("pending-rework-context");
    expect(financeViewSource).toContain("当前来源");
    expect(financeViewSource).toContain("筛选摘要");
    expect(financeViewSource).toContain("pendingReworkFilterSummary");
  });

  it("财务工作台应根据来源展示推荐动作提示", () => {
    expect(financeViewSource).toContain("pendingReworkSuggestedAction");
    expect(financeViewSource).toContain("推荐动作");
    expect(financeViewSource).toContain("核销后回到老板页继续跟进");
    expect(financeViewSource).toContain("核销后回到理单页确认可发释放");
    expect(financeViewSource).toContain("核销后回到生产页继续对账");
  });

  it("财务工作台应支持从返工下钻视角返回来源页", () => {
    expect(financeViewSource).toContain("openPendingReworkSourcePage");
    expect(financeViewSource).toContain("返回来源页");
    expect(financeViewSource).toContain('path: "/delivery/available-batch-lots"');
    expect(financeViewSource).toContain('path: "/production/process-history"');
    expect(financeViewSource).toContain('path: "/task-issuance/issued-records"');
  });

  it("财务工作台应允许五类财务单据留空单号并交由后端自动生成", () => {
    expect(financeViewSource).toContain("paymentForm.paymentNo");
    expect(financeViewSource).toContain("receiptForm.receiptNo");
    expect(financeViewSource).toContain("invoiceReceiptForm.receiptNo");
    expect(financeViewSource).toContain("invoiceForm.invoiceNo");
    expect(financeViewSource).toContain("acceptanceForm.acceptanceNo");
    expect(financeViewSource).toContain("留空");
    expect(financeViewSource).toContain("自动生成");
  });

  it("财务工作台应支持付款从费用单候选中选择关联号", () => {
    expect(financeViewSource).toContain("selectablePaymentVoucherOptions");
    expect(financeViewSource).toContain("paymentForm.relatedVoucherNo");
    expect(financeViewSource).toContain('v-model="paymentForm.relatedVoucherNo"');
    expect(financeViewSource).toContain('v-for="row in selectablePaymentVoucherOptions"');
    expect(financeViewSource).toContain('row.voucherNo');
    expect(financeViewSource).toContain("关联费用单号");
  });

  it("财务工作台应支持收款和承兑从发票候选中选择关联号", () => {
    expect(financeViewSource).toContain("selectableReceivableInvoiceOptions");
    expect(financeViewSource).toContain("receiptForm.relatedInvoiceNo");
    expect(financeViewSource).toContain("acceptanceForm.relatedInvoiceNo");
    expect(financeViewSource).toContain('v-model="receiptForm.relatedInvoiceNo"');
    expect(financeViewSource).toContain('v-model="acceptanceForm.relatedInvoiceNo"');
    expect(financeViewSource).toContain('v-for="row in selectableReceivableInvoiceOptions"');
    expect(financeViewSource).toContain('row.invoiceNo');
    expect(financeViewSource).toContain("关联发票号");
  });

  it("财务工作台应支持开票从销售订单候选中选择并联动客户", () => {
    expect(financeViewSource).toContain("fetchSalesWorkbench");
    expect(financeViewSource).toContain("selectableSalesOrderOptions");
    expect(financeViewSource).toContain('v-model="invoiceForm.salesOrderNo"');
    expect(financeViewSource).toContain('v-for="row in selectableSalesOrderOptions"');
    expect(financeViewSource).toContain("applySalesOrderSelectionToInvoiceForm");
  });

  it("财务工作台应在费用审批单台账展示剩余可付款和付款状态", () => {
    expect(financeViewSource).toContain("剩余可付款");
    expect(financeViewSource).toContain("付款状态");
    expect(financeViewSource).toContain("calculateRemainingVoucherAmount");
    expect(financeViewSource).toContain("resolveExpenseVoucherPaymentStatus");
    expect(financeViewSource).toContain("filteredExpenseVoucherRows");
  });

  it("财务工作台应在费用审批单台账展示累计已付款和累计已收票", () => {
    expect(financeViewSource).toContain("累计已付款");
    expect(financeViewSource).toContain("累计已收票");
    expect(financeViewSource).toContain("calculatePaidAmountByVoucher");
    expect(financeViewSource).toContain("calculateInvoiceReceiptAmountByVoucher");
  });

  it("财务页的费用审批单台账应接入独立分页查询", () => {
    expect(financeViewSource).toContain("fetchFinanceExpenseVouchersPage");
    expect(financeViewSource).toContain("expenseVoucherCurrentPage");
    expect(financeViewSource).toContain("expenseVoucherPageSize");
    expect(financeViewSource).toContain("expenseVoucherTotal");
    expect(financeViewSource).toContain("handleExpenseVoucherCurrentPageChange");
    expect(financeViewSource).toContain("handleExpenseVoucherPageSizeChange");
  });

  it("财务工作台应支持按费用单付款状态筛选", () => {
    expect(financeViewSource).toContain("费用单状态筛选");
    expect(financeViewSource).toContain("expenseVoucherSettlementFilter");
    expect(financeViewSource).toContain('label="仅未付清"');
    expect(financeViewSource).toContain('label="仅已付清"');
  });

  it("财务工作台应在开票台账展示剩余应收和回款状态", () => {
    expect(financeViewSource).toContain("剩余应收");
    expect(financeViewSource).toContain("回款状态");
    expect(financeViewSource).toContain("calculateRemainingReceivableAmount");
    expect(financeViewSource).toContain("resolveInvoiceReceivableStatus");
    expect(financeViewSource).toContain("filteredInvoiceRows");
  });

  it("财务工作台应在开票台账展示累计已收款和累计已承兑", () => {
    expect(financeViewSource).toContain("累计已收款");
    expect(financeViewSource).toContain("累计已承兑");
    expect(financeViewSource).toContain("calculateReceiptAmountByInvoice");
    expect(financeViewSource).toContain("calculateAcceptanceAmountByInvoice");
  });  it("财务工作台应支持从费用单台账下钻查看关联付款与收票", () => {
    expect(financeViewSource).toContain("查看付款收票");
    expect(financeViewSource).toContain("selectedExpenseVoucherNo");
    expect(financeViewSource).toContain("filteredVoucherPayments");
    expect(financeViewSource).toContain("filteredVoucherInvoiceReceipts");
  });

  it("财务工作台应支持从开票台账下钻查看关联收款与承兑", () => {
    expect(financeViewSource).toContain("查看收款承兑");
    expect(financeViewSource).toContain("selectedInvoiceNo");
    expect(financeViewSource).toContain("filteredInvoiceReceipts");
    expect(financeViewSource).toContain("filteredInvoiceAcceptances");
  });  it("财务工作台应在当前选中行高亮费用单和发票联动来源", () => {
    expect(financeViewSource).toContain("is-linked-active");
    expect(financeViewSource).toContain("selectedExpenseVoucherNo === row.voucherNo");
    expect(financeViewSource).toContain("selectedInvoiceNo === row.invoiceNo");
  });

  it("财务工作台应在联动区标题展示当前查看对象摘要", () => {
    expect(financeViewSource).toContain("当前费用单：");
    expect(financeViewSource).toContain("当前发票：");
    expect(financeViewSource).toContain("联动笔数");
  });

  it("财务工作台应在费用单联动明细区展示付款与收票小计", () => {
    expect(financeViewSource).toContain("付款小计");
    expect(financeViewSource).toContain("收票小计");
    expect(financeViewSource).toContain("voucherPaymentTotal");
    expect(financeViewSource).toContain("voucherInvoiceReceiptTotal");
  });

  it("财务页的费用单联动明细应接入独立分页查询", () => {
    expect(financeViewSource).toContain("fetchFinanceVoucherLinksPage");
    expect(financeViewSource).toContain("voucherLinkCurrentPage");
    expect(financeViewSource).toContain("voucherLinkPageSize");
    expect(financeViewSource).toContain("voucherLinkTotal");
    expect(financeViewSource).toContain("handleVoucherLinkCurrentPageChange");
    expect(financeViewSource).toContain("handleVoucherLinkPageSizeChange");
  });

  it("财务工作台应在发票联动明细区展示收款与承兑小计，并支持清空当前选中", () => {
    expect(financeViewSource).toContain("收款小计");
    expect(financeViewSource).toContain("承兑小计");
    expect(financeViewSource).toContain("invoiceReceiptTotal");
    expect(financeViewSource).toContain("invoiceAcceptanceTotal");
    expect(financeViewSource).toContain("清空当前查看");
  });

  it("财务页的发票联动明细应接入独立分页查询", () => {
    expect(financeViewSource).toContain("fetchFinanceInvoiceLinksPage");
    expect(financeViewSource).toContain("invoiceLinkCurrentPage");
    expect(financeViewSource).toContain("invoiceLinkPageSize");
    expect(financeViewSource).toContain("invoiceLinkTotal");
    expect(financeViewSource).toContain("handleInvoiceLinkCurrentPageChange");
    expect(financeViewSource).toContain("handleInvoiceLinkPageSizeChange");
  });

  it("财务工作台应支持从收票台账回看关联费用单", () => {
    expect(financeViewSource).toContain("查看关联费用单");
    expect(financeViewSource).toContain("selectedExpenseVoucherNo");
  });

  it("财务工作台应支持从收款和承兑台账回看关联发票", () => {
    expect(financeViewSource).toContain("查看关联发票");
    expect(financeViewSource).toContain("selectedInvoiceNo");
  });

  it("财务工作台应支持按开票回款状态筛选", () => {
    expect(financeViewSource).toContain("开票状态筛选");
    expect(financeViewSource).toContain("invoiceSettlementFilter");
    expect(financeViewSource).toContain('label="仅未结清"');
    expect(financeViewSource).toContain('label="仅已结清"');
  });

  it("财务工作台应在收票台账展示剩余可收票和收票状态", () => {
    expect(financeViewSource).toContain("剩余可收票");
    expect(financeViewSource).toContain("收票状态");
    expect(financeViewSource).toContain("calculateRemainingInvoiceReceiptAmount");
    expect(financeViewSource).toContain("resolveInvoiceReceiptStatus");
    expect(financeViewSource).toContain("filteredInvoiceReceiptRows");
  });

  it("财务工作台应支持按收票状态筛选", () => {
    expect(financeViewSource).toContain("收票状态筛选");
    expect(financeViewSource).toContain("invoiceReceiptSettlementFilter");
    expect(financeViewSource).toContain('label="仅未收齐"');
    expect(financeViewSource).toContain('label="仅已收齐"');
  });

  it("财务工作台应在承兑台账展示剩余应收和承兑结清状态", () => {
    expect(financeViewSource).toContain("承兑后剩余应收");
    expect(financeViewSource).toContain("承兑结清状态");
    expect(financeViewSource).toContain("resolveAcceptanceReceivableStatus");
    expect(financeViewSource).toContain("filteredAcceptanceRows");
  });

  it("财务工作台应支持按承兑结清状态筛选", () => {
    expect(financeViewSource).toContain("承兑状态筛选");
    expect(financeViewSource).toContain("acceptanceSettlementFilter");
    expect(financeViewSource).toContain('label="仅未结清"');
    expect(financeViewSource).toContain('label="仅已结清"');
  });

  it("财务工作台应在收款台账展示剩余应收和回款结清状态", () => {
    expect(financeViewSource).toContain("收款后剩余应收");
    expect(financeViewSource).toContain("收款结清状态");
    expect(financeViewSource).toContain("resolveReceiptReceivableStatus");
    expect(financeViewSource).toContain("filteredReceiptRows");
  });

  it("财务工作台应支持按收款结清状态筛选", () => {
    expect(financeViewSource).toContain("收款状态筛选");
    expect(financeViewSource).toContain("receiptSettlementFilter");
    expect(financeViewSource).toContain('label="仅未结清"');
    expect(financeViewSource).toContain('label="仅已结清"');
  });

  it("财务工作台应支持通过路由查询自动聚焦待核销返工候选", () => {
    expect(financeViewSource).toContain("useRoute");
    expect(financeViewSource).toContain("pending-rework");
    expect(financeViewSource).toContain("focusReworkCandidateFromRoute");
    expect(financeViewSource).toContain("reworkSettlementForm.reworkNo");
  });

  it("财务工作台应支持根据 batchNo 自动命中待核销返工候选", () => {
    expect(financeViewSource).toContain("route.query.batchNo");
    expect(financeViewSource).toContain("row.batchNo");
    expect(financeViewSource).toContain("find(");
    expect(financeViewSource).toContain("applyPendingReworkCandidate");
  });

  it("财务工作台应支持待核销返工候选筛选，并承接路由下钻筛选词", () => {
    expect(financeViewSource).toContain("候选筛选");
    expect(financeViewSource).toContain("pendingReworkFilterKeyword");
    expect(financeViewSource).toContain("filteredPendingReworkCandidates");
    expect(financeViewSource).toContain("route.query.reworkNo");
    expect(financeViewSource).toContain("route.query.batchNo");
  });

  it("财务工作台应对来自理单页的返工候选高亮并提示来源", () => {
    expect(financeViewSource).toContain("来自理单页");
    expect(financeViewSource).toContain("is-focused");
    expect(financeViewSource).toContain("isPendingReworkCandidateFocused(row)");
  });

  it("财务工作台应支持按路由点名的返工候选行高亮", () => {
    expect(financeViewSource).toContain("focusedPendingReworkCandidateKey");
    expect(financeViewSource).toContain("isPendingReworkCandidateFocused");
    expect(financeViewSource).toContain("route.query.reworkNo");
    expect(financeViewSource).toContain("route.query.batchNo");
  });

  it("财务工作台应展示订单利润汇总与单笔利润明细", () => {
    expect(financeViewSource).toContain("订单利润汇总");
    expect(financeViewSource).toContain("单笔利润明细");
    expect(financeViewSource).toContain("orderProfitRows");
    expect(financeViewSource).toContain("filteredOrderProfitRows");
    expect(financeViewSource).toContain("orderProfitFilterKeyword");
    expect(financeViewSource).toContain("订单利润筛选：订单号 / 客户");
    expect(financeViewSource).toContain("selectedOrderProfitDetail");
    expect(financeViewSource).toContain("fetchFinanceOrderProfitPage");
    expect(financeViewSource).toContain("selectOrderProfit");
    expect(financeViewSource).toContain("rawMaterialCost");
    expect(financeViewSource).toContain("greigeFabricCost");
    expect(financeViewSource).toContain("dyeingCost");
    expect(financeViewSource).toContain("expenseVendors");
    expect(financeViewSource).toContain("receiptAmount");
    expect(financeViewSource).toContain("acceptanceAmount");
    expect(financeViewSource).toContain("outstandingReceivable");
    expect(financeViewSource).toContain("查看利润明细");
    expect(financeViewSource).toContain("查看订单利润");
    expect(financeViewSource).toContain("打印明细");
    expect(financeViewSource).toContain("导出明细");
    expect(financeViewSource).toContain("printSelectedOrderProfitDetail");
    expect(financeViewSource).toContain("exportSelectedOrderProfitDetail");
  });

  it("财务页的订单利润汇总应接入独立分页查询", () => {
    expect(financeViewSource).toContain("fetchFinanceOrderProfitPage");
    expect(financeViewSource).toContain("orderProfitCurrentPage");
    expect(financeViewSource).toContain("orderProfitPageSize");
    expect(financeViewSource).toContain("orderProfitTotal");
    expect(financeViewSource).toContain("el-pagination");
  });

  it("财务工作台的待核销返工候选区应作为下钻滚动锚点", () => {
    const partnerShareIndex = financeViewSource.indexOf("合伙人分成");
    const pendingReworkAnchorIndex = financeViewSource.indexOf('ref="pendingReworkSectionRef"');
    const pendingReworkTitleIndex = financeViewSource.indexOf("待核销返工候选");

    expect(partnerShareIndex).toBeGreaterThan(-1);
    expect(pendingReworkAnchorIndex).toBeGreaterThan(partnerShareIndex);
    expect(pendingReworkTitleIndex).toBeGreaterThan(pendingReworkAnchorIndex);
  });

  it("财务工作台应监听路由变化并重复执行返工候选聚焦", () => {
    expect(financeViewSource).toContain("watch(");
    expect(financeViewSource).toContain("() => route.fullPath");
    expect(financeViewSource).toContain("void focusReworkCandidateFromRoute()");
  });

  it("返工核销入口应受独立权限控制", () => {
    expect(financeViewSource).toContain("canManageReworkSettlement");
    expect(financeViewSource).toContain('authStore.permissions.includes("finance:rework-settlement:create")');
    expect(financeViewSource).toContain('v-if="canManageReworkSettlement"');
  });

  it("财务页二级子路由应控制区块显示，而不是所有菜单共用同一整页", () => {
    expect(financeViewSource).toContain('const activeChildPath = computed(() => route.path)');
    expect(financeViewSource).toContain('showOverview');
    expect(financeViewSource).toContain('showCreatePayment');
    expect(financeViewSource).toContain('showCreateReceipt');
    expect(financeViewSource).toContain('showInternalAccountSummary');
    expect(financeViewSource).toContain('showReworkSettlements');
    expect(financeViewSource).toContain('v-if="showInternalAccountSummary"');
    expect(financeViewSource).toContain('v-if="showPendingReworkCandidates"');
    expect(financeViewSource).toContain('v-if="showExpenseVouchers"');
    expect(financeViewSource).toContain('v-if="showReworkSettlements"');
  });

  it("财务页应把汇总区和各台账区块绑定到各自的二级子页开关", () => {
    expect(financeViewSource).toContain('v-if="showPartnerShares"');
    expect(financeViewSource).toContain('v-if="showOrderProfitSummary"');
    expect(financeViewSource).toContain('v-if="showOrderProfitDetail"');
    expect(financeViewSource).toContain('v-if="showPayments"');
    expect(financeViewSource).toContain('v-if="showRawMaterialPurchases"');
    expect(financeViewSource).toContain('v-if="showGreigeFabrics"');
    expect(financeViewSource).toContain('v-if="showDyeingProcessings"');
    expect(financeViewSource).toContain('v-if="showReceipts"');
    expect(financeViewSource).toContain('v-if="showFinishingProcessings"');
    expect(financeViewSource).toContain('v-if="showCompositeProcessings"');
    expect(financeViewSource).toContain('v-if="showInvoiceReceipts"');
    expect(financeViewSource).toContain('v-if="showInvoices"');
    expect(financeViewSource).toContain('v-if="showAcceptances"');
    expect(financeViewSource).toContain('v-if="showVoucherLinks"');
    expect(financeViewSource).toContain('v-if="showInvoiceLinks"');
  });

  it("财务页的付款台账应接入独立分页查询", () => {
    expect(financeViewSource).toContain("fetchFinancePaymentsPage");
    expect(financeViewSource).toContain("paymentsCurrentPage");
    expect(financeViewSource).toContain("paymentsPageSize");
    expect(financeViewSource).toContain("paymentsTotal");
    expect(financeViewSource).toContain("el-pagination");
  });

  it("财务页的收款/收票/开票/承兑台账应接入独立分页查询", () => {
    expect(financeViewSource).toContain("fetchFinanceReceiptsPage");
    expect(financeViewSource).toContain("fetchFinanceInvoiceReceiptsPage");
    expect(financeViewSource).toContain("fetchFinanceInvoicesPage");
    expect(financeViewSource).toContain("fetchFinanceAcceptancesPage");
    expect(financeViewSource).toContain("receiptsCurrentPage");
    expect(financeViewSource).toContain("invoiceReceiptsCurrentPage");
    expect(financeViewSource).toContain("invoicesCurrentPage");
    expect(financeViewSource).toContain("acceptancesCurrentPage");
  });
});
