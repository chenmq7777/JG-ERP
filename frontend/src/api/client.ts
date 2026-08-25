import axios, { AxiosHeaders, type InternalAxiosRequestConfig } from "axios";
import type {
  AuthPayload,
  ManagedUser,
  PermissionTreeNode,
  PendingUser,
  RoleDetail,
  RoleCode,
  SmsScene,
  UserProfile
} from "../auth/types";

export const api = axios.create({
  baseURL: "/api",
  timeout: 10000
});

type AuthHooks = {
  getAccessToken: () => string | null;
  refreshSession: () => Promise<string | null>;
  clearAuth: () => void;
};

const authFreePaths = [
  "/auth/login/password",
  "/auth/login/sms",
  "/auth/register",
  "/auth/sms/send",
  "/auth/refresh"
];

let authHooks: AuthHooks = {
  getAccessToken: () => null,
  refreshSession: async () => null,
  clearAuth: () => undefined
};

let refreshingPromise: Promise<string | null> | null = null;

export function installAuthHooks(hooks: AuthHooks) {
  authHooks = hooks;
}

api.interceptors.request.use((config) => {
  const token = authHooks.getAccessToken();
  if (token) {
    if (config.headers && "set" in config.headers) {
      config.headers.set("Authorization", `Bearer ${token}`);
    } else {
      const currentHeaders = (config.headers ?? {}) as Record<string, string>;
      config.headers = new AxiosHeaders({
        ...currentHeaders,
        Authorization: `Bearer ${token}`
      });
    }
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  async (error) => {
    if (!axios.isAxiosError(error) || !error.config) {
      throw error;
    }

    const request = error.config as InternalAxiosRequestConfig & { _retry?: boolean };
    const path = request.url ?? "";
    const shouldSkip =
      request._retry ||
      error.response?.status !== 401 ||
      authFreePaths.some((item) => path.includes(item));

    if (shouldSkip) {
      throw error;
    }

    request._retry = true;
    refreshingPromise ??= authHooks.refreshSession().finally(() => {
      refreshingPromise = null;
    });

    const nextAccessToken = await refreshingPromise;
    if (!nextAccessToken) {
      authHooks.clearAuth();
      throw error;
    }

    if (request.headers && "set" in request.headers) {
      request.headers.set("Authorization", `Bearer ${nextAccessToken}`);
    } else {
      const currentHeaders = (request.headers ?? {}) as Record<string, string>;
      request.headers = new AxiosHeaders({
        ...currentHeaders,
        Authorization: `Bearer ${nextAccessToken}`
      });
    }

    return api.request(request);
  }
);

export interface DashboardSummary {
  salesOrders: number;
  productionTasks: number;
  journalEntries: number;
  batchLots: number;
  availableQty: string;
  todoItems: DashboardTodoItem[];
  workflowStages: DashboardWorkflowStage[];
}

export interface DashboardTodoItem {
  label: string;
  value: string;
  route: string;
}

export interface DashboardWorkflowStage {
  stage: string;
  status: string;
  summary: string;
}

export interface SalesWorkbenchSummary {
  totalOrders: number;
  confirmedOrders: number;
  pendingConfirmationOrders: number;
  totalShortageQty: string;
}

export interface SalesWorkbenchOrder {
  orderNo: string;
  orderDate: string | null;
  customerCode: string;
  customerName: string;
  salesperson: string;
  deliveryDueDate: string | null;
  actualDeliveryDate: string | null;
  orderWeightKg: string;
  orderAmount: string;
  remark: string;
  itemSummary: string;
  lineCount: number;
  totalOrderedQty: string;
  totalDeliveredQty: string;
  merchandiser: string;
  shortageQty: string;
  plannedInputQty: string;
  status: string;
}

export interface SalesWorkbenchData {
  summary: SalesWorkbenchSummary;
  orders: SalesWorkbenchOrder[];
}

export interface SalesOrderImportOrder {
  orderNo: string;
  customerCode: string;
  lineCount: number;
}

export interface SalesOrderImportResult {
  importedOrders: number;
  importedLines: number;
  orders: SalesOrderImportOrder[];
}

export interface ProductionAssignmentWorkbenchSummary {
  pendingOrders: number;
  pendingLossReviews: number;
  readyToIssueOrders: number;
  issuedAssignments: number;
  totalShortageQty: string;
}

export interface ProductionAssignmentDemand {
  demandNo: string;
  salesOrderNo: string;
  itemCode: string;
  warehouseCode: string;
  orderedQty: string;
  inventoryQty: string;
  shortageQty: string;
}

export interface LossReviewRecord {
  reviewNo: string;
  salesOrderNo: string;
  reviewedBy: string;
  lossRate: string;
  totalShortageQty: string;
  note: string;
  reviewedAt: string | null;
}

export interface ProductionAssignmentPendingOrder {
  orderNo: string;
  orderDate: string | null;
  customerCode: string;
  salesperson: string;
  deliveryDueDate: string | null;
  remark: string;
  itemSummary: string;
  totalOrderedQty: string;
  totalDeliveredQty: string;
  shortageQty: string;
  plannedBy: string;
  planningNote: string;
  plannedAt: string | null;
  latestLossReview: LossReviewRecord | null;
  demands: ProductionAssignmentDemand[];
}

export interface ProductionAssignmentIssuedRecord {
  assignmentNo: string;
  salesOrderNo: string;
  lossReviewNo: string;
  instructionSheetNo: string;
  embryoDetailNo: string;
  tasks: ProductionAssignmentWorkbenchTask[];
  taskNo: string;
  taskStatus: string;
  issuedBy: string;
  merchandiser: string;
  lossRate: string;
  totalShortageQty: string;
  totalPlannedInputQty: string;
  note: string;
  issuedAt: string | null;
}

export interface ProductionAssignmentWorkbenchTask {
  taskNo: string;
  taskStatus: string;
  itemCode: string;
  merchandiser: string;
  plannedInputQty: string;
  totalInputQty: string;
  totalOutputQty: string;
}

export interface ProductionAssignmentWorkbenchData {
  summary: ProductionAssignmentWorkbenchSummary;
  pendingOrders: ProductionAssignmentPendingOrder[];
  issuedAssignments: ProductionAssignmentIssuedRecord[];
}

export async function fetchProductionAssignmentPendingOrdersPage(
  mode: "pending-loss-review" | "ready-to-issue",
  params: PageQuery = {}
): Promise<PagedResult<ProductionAssignmentPendingOrder>> {
  const { data } = await api.get<PagedResult<ProductionAssignmentPendingOrder>>(
    "/production-assignment-pending-orders/page",
    {
      params: {
        mode,
        ...params
      }
    }
  );
  return data;
}

export async function fetchProductionAssignmentIssuedRecordsPage(
  params: PageQuery = {}
): Promise<PagedResult<ProductionAssignmentIssuedRecord>> {
  const { data } = await api.get<PagedResult<ProductionAssignmentIssuedRecord>>(
    "/production-assignment-issued-records/page",
    {
      params
    }
  );
  return data;
}

export async function fetchProductionAssignmentDemandsPage(
  params: PageQuery & { orderNo: string }
): Promise<PagedResult<ProductionAssignmentDemand>> {
  const { data } = await api.get<PagedResult<ProductionAssignmentDemand>>(
    "/production-assignment-demands/page",
    {
      params
    }
  );
  return data;
}

export interface DeliveryWorkbenchSummary {
  planningOrders: number;
  activeProductionTasks: number;
  pendingOrders: number;
  availableBatchLots: number;
  createdDeliveryOrders: number;
  pendingShipmentQty: string;
  reworkInProgressLots?: number;
  reworkPendingSettlementLots?: number;
  reworkSettledLots?: number;
}

export interface DeliveryWorkbenchPlanningOrder {
  orderNo: string;
  customerName: string;
  salesperson: string;
  remark: string;
  itemSummary: string;
  orderQty: string;
  shortageQty: string;
  demands: ProductionAssignmentDemand[];
  status: string;
}

export interface DeliveryWorkbenchProductionTask {
  taskNo: string;
  salesOrderNo: string;
  itemCode: string;
  merchandiser: string;
  status: string;
  plannedInputQty: string;
  reportedOutputQty: string;
  totalProcessingFee: string;
}

export interface DeliveryWorkbenchOrder {
  orderNo: string;
  customerName: string;
  itemCode: string;
  productName: string;
  colorName: string;
  orderQty: string;
  shippedQty: string;
  pendingQty: string;
  deliveryDueDate: string | null;
  remark: string;
  status: string;
}

export interface DeliveryWorkbenchBatchLot {
  batchNo: string;
  orderNo: string;
  itemCode: string;
  warehouseCode: string;
  processType: string;
  outsourceFactory: string;
  productName: string;
  colorName: string;
  availableQty: string;
  stockQty: string;
  pendingReworkQty: string;
  deliveryLockReason: string;
  pendingReworkNo: string;
  pendingReworkSettlementStatus?: string;
  pendingReworkReturnedAt: string | null;
  inboundAt: string | null;
}

export interface DeliveryWorkbenchDeliveryOrder {
  deliveryNo: string;
  orderNo: string;
  customerName: string;
  createdAt: string | null;
  totalQty: string;
  status: string;
}

export interface DeliveryOrderDetailAllocation {
  batchNo: string;
  quantity: string;
  warehouseCode: string;
  productName: string;
}

export interface DeliveryOrderDetail {
  deliveryNo: string;
  orderNo: string;
  customerName: string;
  orderDate: string | null;
  deliveryDueDate: string | null;
  itemCode: string;
  productName: string;
  colorName: string;
  colorCode: string;
  createdAt: string | null;
  actualDeliveryDate: string | null;
  orderWeightKg: string | null;
  orderAmount: string | null;
  remark: string;
  totalQty: string;
  totalRevenue: string;
  totalCost: string;
  status: string;
  allocations: DeliveryOrderDetailAllocation[];
}

export interface DeliveryWorkbenchData {
  summary: DeliveryWorkbenchSummary;
  planningOrders: DeliveryWorkbenchPlanningOrder[];
  productionTasks: DeliveryWorkbenchProductionTask[];
  pendingOrders: DeliveryWorkbenchOrder[];
  availableBatchLots: DeliveryWorkbenchBatchLot[];
  deliveryOrders: DeliveryWorkbenchDeliveryOrder[];
}

export interface InventoryWorkbenchSummary {
  pendingTasks: number;
  totalReceivedQty: string;
  totalPassedQty: string;
  totalFailedQty: string;
  totalAvailableQty: string;
}

export interface InventoryWorkbenchPendingTask {
  taskNo: string;
  salesOrderNo: string;
  itemCode: string;
  merchandiser: string;
  status: string;
  plannedInputQty: string;
  reportedOutputQty: string;
}

export interface InventoryWorkbenchQualityCheckRecord {
  inspectionNo: string;
  taskNo: string;
  warehouseCode: string;
  itemCode: string;
  receivedQty: string;
  passedQty: string;
  failedQty: string;
  inspectedBy: string;
  inspectionDate: string | null;
}

export interface InventoryWorkbenchInboundRecord {
  inboundNo: string;
  qualityInspectionNo: string;
  taskNo: string;
  batchNo: string;
  warehouseCode: string;
  itemCode: string;
  receivedQty: string;
  passedQty: string;
  failedQty: string;
  availableQty: string;
  inboundDate: string | null;
}

export interface InventoryWorkbenchData {
  summary: InventoryWorkbenchSummary;
  pendingTasks: InventoryWorkbenchPendingTask[];
  pendingQualityChecks: InventoryWorkbenchQualityCheckRecord[];
  inbounds: InventoryWorkbenchInboundRecord[];
}

export interface ProductionWorkbenchSummary {
  activeTasks: number;
  plannedInputQty: string;
  reportedInputQty: string;
  reportedOutputQty: string;
  totalProcessingFee: string;
}

export interface ProductionWorkbenchProcessReport {
  reportNo: string;
  processType: string;
  finishingSubProcess: string | null;
  reconciliationStatus: string;
  outsourceFactory: string | null;
  batchNo: string | null;
  inputQty: string;
  outputQty: string;
  reconcilableOutputQty: string;
  totalReworkQty: string;
  pendingReworkQty: string;
  processingFee: string;
  note: string;
  reportedAt: string | null;
  processReworks: ProcessReworkRecord[];
}

export interface UpdateProcessReportReconciliationStatusPayload {
  reconciliationStatus: string;
}

export interface ProcessReportReconciliationStatusResult {
  reportNo: string;
  reconciliationStatus: string;
}

export interface CreateProcessReworkPayload {
  reworkQty: string;
  note: string;
}

export interface ProcessReworkRecord {
  reworkNo: string;
  reportNo: string;
  reworkQty: string;
  status: string;
  settlementStatus?: string;
  initiatedBy: string;
  initiatedAt: string | null;
  returnedBy: string;
  returnedAt: string | null;
  note: string;
}

export interface ProductionWorkbenchTask {
  taskNo: string;
  salesOrderNo: string;
  itemCode: string;
  merchandiser: string;
  status: string;
  plannedInputQty: string;
  totalInputQty: string;
  totalOutputQty: string;
  totalProcessingFee: string;
  processReports: ProductionWorkbenchProcessReport[];
}

export interface ProductionWorkbenchData {
  summary: ProductionWorkbenchSummary;
  tasks: ProductionWorkbenchTask[];
}

export interface ProductionTaskProcessStage {
  stageCode: string;
  parentStageCode: string | null;
  label: string;
  status: string;
  totalInputQty: string;
  totalOutputQty: string;
  totalProcessingFee: string;
  latestReportedAt: string | null;
}

export interface ProductionTaskProcessStagesData {
  taskNo: string;
  salesOrderNo: string;
  itemCode: string;
  stages: ProductionTaskProcessStage[];
}

export interface FinanceWorkbenchSummary {
  approvedExpenseAmount: string;
  paidAmount: string;
  receivedAmount: string;
  issuedInvoiceAmount: string;
  acceptanceAmount: string;
  outstandingPayableAmount: string;
  outstandingReceivableAmount: string;
  pendingReworkCount?: number;
  pendingReworkProcessingFee?: string;
  settledReworkCount?: number;
  settledReworkProcessingFee?: string;
}

export interface ReworkSettlementRecord {
  settlementNo: string;
  reworkNo: string;
  taskNo: string;
  reportNo: string;
  processType: string;
  finishingSubProcess: string;
  outsourceFactory: string;
  batchNo: string;
  reworkQty: string;
  processingFee: string;
  settlementDate: string;
  settledBy: string;
  note: string;
}

export interface PendingReworkCandidate {
  reworkNo: string;
  taskNo: string;
  reportNo: string;
  processType: string;
  finishingSubProcess: string;
  outsourceFactory: string;
  batchNo: string;
  reworkQty: string;
  processingFee: string;
  initiatedAt: string;
  note: string;
}

export interface InternalAccountSummary {
  period: string;
  totalRevenue: string;
  totalCost: string;
  totalExpense: string;
  netProfit: string;
}

export interface FinancePartnerShare {
  partnerName: string;
  amount: string;
}

export interface FinanceExpenseVoucher {
  voucherNo: string;
  taskNo: string;
  category: string;
  vendorName: string;
  accountingDate: string;
  amount: string;
  note: string;
}

export interface FinancePaymentRecord {
  paymentNo: string;
  vendorName: string;
  relatedVoucherNo: string;
  paymentDate: string;
  amount: string;
  note: string;
}

export interface FinanceInvoiceReceiptRecord {
  receiptNo: string;
  vendorName: string;
  relatedVoucherNo: string;
  receiptDate: string;
  amount: string;
  note: string;
}

export interface FinanceInvoiceReceiptImportRecord {
  receiptNo: string;
  vendorName: string;
  relatedVoucherNo: string;
  receiptDate: string;
  amount: string;
  note: string;
  sourceRowNo: number;
}

export interface FinanceInvoiceReceiptImportResult {
  totalRows: number;
  importedReceipts: number;
  skippedRows: number;
  receipts: FinanceInvoiceReceiptImportRecord[];
}

export interface FinancePaymentClearanceImportRecord {
  sourceRowNo: number;
  voucherNo: string;
  paymentNo: string;
  receiptNo: string;
  vendorName: string;
  category: string;
  paymentDate: string;
  amount: string;
}

export interface FinancePaymentClearanceImportResult {
  totalRows: number;
  importedVouchers: number;
  importedPayments: number;
  importedReceipts: number;
  skippedRows: number;
  rows: FinancePaymentClearanceImportRecord[];
}

export interface FinanceInternalAccountPaymentImportRecord {
  paymentNo: string;
  vendorName: string;
  relatedVoucherNo: string;
  paymentDate: string;
  amount: string;
  note: string;
  sourceRowNo: number;
}

export interface FinanceInternalAccountPaymentImportResult {
  totalRows: number;
  importedPayments: number;
  skippedRows: number;
  payments: FinanceInternalAccountPaymentImportRecord[];
}

export interface FinanceInternalAccountReceiptImportRecord {
  receiptNo: string;
  customerCode: string;
  relatedInvoiceNo: string;
  receiptDate: string;
  amount: string;
  note: string;
  sourceRowNo: number;
}

export interface FinanceInternalAccountReceiptImportResult {
  totalRows: number;
  importedReceipts: number;
  skippedRows: number;
  receipts: FinanceInternalAccountReceiptImportRecord[];
}

export interface FinanceInternalAccountAcceptanceImportRecord {
  acceptanceNo: string;
  customerCode: string;
  relatedInvoiceNo: string;
  acceptanceDate: string;
  dueDate: string;
  amount: string;
  note: string;
  sourceRowNo: number;
}

export interface FinanceInternalAccountAcceptanceImportResult {
  totalRows: number;
  importedAcceptances: number;
  skippedRows: number;
  acceptances: FinanceInternalAccountAcceptanceImportRecord[];
}

export interface FinanceRawMaterialPurchaseRecord {
  purchaseNo: string;
  purchaseDate: string;
  supplierName: string;
  specification: string;
  quantityPieces: string;
  weightKg: string;
  unitPrice: string;
  amount: string;
  orderNo: string;
  note: string;
}

export interface FinanceInternalAccountRawMaterialPurchaseImportRecord {
  purchaseNo: string;
  purchaseDate: string;
  supplierName: string;
  specification: string;
  quantityPieces: string;
  weightKg: string;
  unitPrice: string;
  amount: string;
  orderNo: string;
  note: string;
  sourceRowNo: number;
}

export interface FinanceInternalAccountRawMaterialPurchaseImportResult {
  totalRows: number;
  importedPurchases: number;
  skippedRows: number;
  purchases: FinanceInternalAccountRawMaterialPurchaseImportRecord[];
}

export interface FinanceGreigeFabricRecord {
  recordNo: string;
  recordDate: string;
  vendorName: string;
  specification: string;
  packageCount: string;
  weightKg: string;
  unitPrice: string;
  amount: string;
  orderNo: string;
  note: string;
}

export interface FinanceDyeingProcessingRecord {
  recordNo: string;
  recordDate: string;
  vendorName: string;
  fabricName: string;
  colorWithStyleNo: string;
  packageCount: string;
  weightKg: string;
  unitPrice: string;
  amount: string;
  orderNo: string;
  note: string;
}

export interface FinanceFinishingProcessingRecord {
  recordDate: string;
  vendorName: string;
  specification: string;
  colorComposition: string;
  quantityPieces: string;
  weightKg: string;
  unitPrice: string;
  amount: string;
  orderNo: string;
  note: string;
}

export interface FinanceCompositeProcessingRecord {
  recordDate: string;
  vendorName: string;
  specification: string;
  compositeMethod: string;
  quantity: string;
  unit: string;
  unitPrice: string;
  amount: string;
  orderNo: string;
  note: string;
}

export interface FinanceInternalAccountGreigeFabricImportRecord {
  recordNo: string;
  recordDate: string;
  vendorName: string;
  specification: string;
  packageCount: string;
  weightKg: string;
  unitPrice: string;
  amount: string;
  orderNo: string;
  note: string;
  sourceRowNo: number;
}

export interface FinanceInternalAccountGreigeFabricImportResult {
  totalRows: number;
  importedRecords: number;
  skippedRows: number;
  records: FinanceInternalAccountGreigeFabricImportRecord[];
}

export interface FinanceInternalAccountDyeingProcessingImportRecord {
  recordNo: string;
  recordDate: string;
  vendorName: string;
  fabricName: string;
  colorWithStyleNo: string;
  packageCount: string;
  weightKg: string;
  unitPrice: string;
  amount: string;
  orderNo: string;
  note: string;
  sourceRowNo: number;
}

export interface FinanceInternalAccountDyeingProcessingImportResult {
  totalRows: number;
  importedRecords: number;
  skippedRows: number;
  records: FinanceInternalAccountDyeingProcessingImportRecord[];
}

export interface FinanceInternalAccountFinishingProcessingImportRecord {
  recordDate: string;
  vendorName: string;
  specification: string;
  colorComposition: string;
  quantityPieces: string;
  weightKg: string;
  unitPrice: string;
  amount: string;
  orderNo: string;
  note: string;
  sourceRowNo: number;
}

export interface FinanceInternalAccountFinishingProcessingImportResult {
  totalRows: number;
  importedRecords: number;
  skippedRows: number;
  records: FinanceInternalAccountFinishingProcessingImportRecord[];
}

export interface FinanceInternalAccountCompositeProcessingImportRecord {
  recordNo: string;
  recordDate: string;
  vendorName: string;
  specification: string;
  compositeMethod: string;
  quantity: string;
  unit: string;
  unitPrice: string;
  amount: string;
  orderNo: string;
  note: string;
  sourceRowNo: number;
}

export interface FinanceInternalAccountCompositeProcessingImportResult {
  totalRows: number;
  importedRecords: number;
  skippedRows: number;
  records: FinanceInternalAccountCompositeProcessingImportRecord[];
}

export interface FinanceReceiptRecord {
  receiptNo: string;
  customerCode: string;
  customerName: string;
  relatedInvoiceNo: string;
  receiptDate: string;
  amount: string;
  note: string;
}

export interface FinanceInvoiceRecord {
  invoiceNo: string;
  salesOrderNo: string;
  customerCode: string;
  customerName: string;
  invoiceDate: string;
  amount: string;
  note: string;
}

export interface FinanceAcceptanceRecord {
  acceptanceNo: string;
  customerCode: string;
  customerName: string;
  relatedInvoiceNo: string;
  acceptanceDate: string;
  dueDate: string;
  amount: string;
  note: string;
}

export interface FinanceVoucherLinkRow {
  linkType: "PAYMENT" | "INVOICE_RECEIPT";
  documentNo: string;
  relatedVoucherNo: string;
  linkDate: string;
  amount: string;
}

export interface FinanceInvoiceLinkRow {
  linkType: "RECEIPT" | "ACCEPTANCE";
  documentNo: string;
  relatedInvoiceNo: string;
  linkDate: string;
  amount: string;
}

export async function fetchFinanceExpenseVouchersPage(
  period: string,
  params: PageQuery = {}
): Promise<PagedResult<FinanceExpenseVoucher>> {
  const { data } = await api.get<PagedResult<FinanceExpenseVoucher>>("/finance/expense-vouchers/page", {
    params: {
      period,
      ...params
    }
  });
  return data;
}

export async function fetchFinanceReworkSettlementsPage(
  period: string,
  params: PageQuery = {}
): Promise<PagedResult<ReworkSettlementRecord>> {
  const { data } = await api.get<PagedResult<ReworkSettlementRecord>>("/finance/rework-settlements/page", {
    params: {
      period,
      ...params
    }
  });
  return data;
}

export async function fetchFinancePendingReworkCandidatesPage(
  period: string,
  params: PageQuery = {}
): Promise<PagedResult<PendingReworkCandidate>> {
  const { data } = await api.get<PagedResult<PendingReworkCandidate>>("/finance/pending-rework-candidates/page", {
    params: {
      period,
      ...params
    }
  });
  return data;
}

export async function fetchFinanceRawMaterialPurchasesPage(
  period: string,
  params: PageQuery = {}
): Promise<PagedResult<FinanceRawMaterialPurchaseRecord>> {
  const { data } = await api.get<PagedResult<FinanceRawMaterialPurchaseRecord>>("/finance/raw-material-purchases/page", {
    params: {
      period,
      ...params
    }
  });
  return data;
}

export async function fetchFinanceGreigeFabricsPage(
  period: string,
  params: PageQuery = {}
): Promise<PagedResult<FinanceGreigeFabricRecord>> {
  const { data } = await api.get<PagedResult<FinanceGreigeFabricRecord>>("/finance/greige-fabrics/page", {
    params: {
      period,
      ...params
    }
  });
  return data;
}

export async function fetchFinanceDyeingProcessingsPage(
  period: string,
  params: PageQuery = {}
): Promise<PagedResult<FinanceDyeingProcessingRecord>> {
  const { data } = await api.get<PagedResult<FinanceDyeingProcessingRecord>>("/finance/dyeing-processings/page", {
    params: {
      period,
      ...params
    }
  });
  return data;
}

export async function fetchFinanceFinishingProcessingsPage(
  period: string,
  params: PageQuery = {}
): Promise<PagedResult<FinanceFinishingProcessingRecord>> {
  const { data } = await api.get<PagedResult<FinanceFinishingProcessingRecord>>("/finance/finishing-processings/page", {
    params: {
      period,
      ...params
    }
  });
  return data;
}

export async function fetchFinanceCompositeProcessingsPage(
  period: string,
  params: PageQuery = {}
): Promise<PagedResult<FinanceCompositeProcessingRecord>> {
  const { data } = await api.get<PagedResult<FinanceCompositeProcessingRecord>>("/finance/composite-processings/page", {
    params: {
      period,
      ...params
    }
  });
  return data;
}

export interface FinanceOrderProfitRow {
  orderNo: string;
  customerCode: string;
  customerName: string;
  revenue: string;
  cost: string;
  expense: string;
  receiptAmount: string;
  acceptanceAmount: string;
  outstandingReceivable: string;
  netProfit: string;
  rawMaterialCost: string;
  greigeFabricCost: string;
  dyeingCost: string;
  finishingCost: string;
  compositeCost: string;
  expenseVendors: string;
  expenseSummary: string;
}

export interface FinanceWorkbenchData {
  summary: FinanceWorkbenchSummary;
  internalAccountSummary: InternalAccountSummary;
  partnerShares: FinancePartnerShare[];
  expenseVouchers: FinanceExpenseVoucher[];
  payments: FinancePaymentRecord[];
  rawMaterialPurchases: FinanceRawMaterialPurchaseRecord[];
  greigeFabrics: FinanceGreigeFabricRecord[];
  dyeingProcessings: FinanceDyeingProcessingRecord[];
  finishingProcessings: FinanceFinishingProcessingRecord[];
  compositeProcessings: FinanceCompositeProcessingRecord[];
  invoiceReceipts: FinanceInvoiceReceiptRecord[];
  receipts: FinanceReceiptRecord[];
  invoices: FinanceInvoiceRecord[];
  acceptances: FinanceAcceptanceRecord[];
  orderProfitRows?: FinanceOrderProfitRow[];
  reworkSettlements: ReworkSettlementRecord[];
  pendingReworkCandidates?: PendingReworkCandidate[];
}

export interface CreateProcessReportPayload {
  processType: string;
  finishingSubProcess?: string;
  outsourceFactory: string;
  batchNo: string;
  inputQty: string;
  outputQty: string;
  processingFee: string;
  note: string;
}

export interface SalesOrderColorPayload {
  itemCode: string;
  colorName: string;
  colorCode: string;
  orderedQty: string;
  unitPrice: string;
}

export interface SalesOrderItemPayload {
  styleNo: string;
  fabricType: string;
  yarnSpec: string;
  process: string;
  productName: string;
  colors: SalesOrderColorPayload[];
}

export interface Customer {
  code: string;
  name: string;
}

export interface CreateSalesOrderPayload {
  orderNo?: string;
  orderDate: string;
  customerCode: string;
  salesperson: string;
  deliveryDueDate: string;
  orderWeightKg: string;
  orderAmount: string;
  remark: string;
  items: SalesOrderItemPayload[];
}

export interface CreateProductionAssignmentPayload {
  lossRate: string;
  lossReviewNo?: string;
  instructionSheetNo: string;
  embryoDetailNo: string;
  merchandiser: string;
  note: string;
}

export interface CreateLossReviewPayload {
  lossRate: string;
  note: string;
}

export interface DeliveryOrderAllocationPayload {
  batchNo: string;
  quantity: string;
}

export interface CreateDeliveryOrderPayload {
  requestNo?: string;
  deliveryNo?: string;
  orderNo: string;
  itemCode: string;
  allocations: DeliveryOrderAllocationPayload[];
}

export interface CreateDeliveryOrderBatchLinePayload {
  deliveryNo?: string;
  itemCode: string;
  allocations: DeliveryOrderAllocationPayload[];
}

export interface CreateDeliveryOrderBatchPayload {
  requestNo: string;
  orderNo: string;
  lines: CreateDeliveryOrderBatchLinePayload[];
}

export interface CreatePlanningConfirmationPayload {
  note: string;
}

export interface PlanningConfirmationResult {
  orderNo: string;
  status: string;
  plannedBy: string;
  note: string;
  plannedAt: string | null;
  shortageQty: string;
  demands: ProductionAssignmentDemand[];
}

export interface LossReviewResult extends LossReviewRecord {
  demands: ProductionAssignmentDemand[];
}

export interface CreateInventoryInboundPayload {
  warehouseCode: string;
  batchNo: string;
  receivedQty: string;
  passedQty: string;
  failedQty: string;
  unitCost: string;
}

export interface CreateQualityInspectionPayload {
  warehouseCode: string;
  receivedQty: string;
  passedQty: string;
  failedQty: string;
}

export interface CreateInboundFromQualityInspectionPayload {
  batchNo: string;
  unitCost: string;
}

export interface CreateFinancePaymentPayload {
  paymentNo?: string;
  vendorName: string;
  relatedVoucherNo: string;
  paymentDate: string;
  amount: string;
  note: string;
}

export interface CreateFinanceReceiptPayload {
  receiptNo?: string;
  customerCode: string;
  relatedInvoiceNo: string;
  receiptDate: string;
  amount: string;
  note: string;
}

export interface CreateFinanceInvoiceReceiptPayload {
  receiptNo?: string;
  vendorName: string;
  relatedVoucherNo: string;
  receiptDate: string;
  amount: string;
  note: string;
}

export interface CreateFinanceInvoicePayload {
  invoiceNo?: string;
  salesOrderNo: string;
  customerCode: string;
  invoiceDate: string;
  amount: string;
  note: string;
}

export interface CreateFinanceAcceptancePayload {
  acceptanceNo?: string;
  customerCode: string;
  relatedInvoiceNo: string;
  acceptanceDate: string;
  dueDate: string;
  amount: string;
  note: string;
}

export interface CreateFinanceReworkSettlementPayload {
  settlementNo?: string;
  reworkNo: string;
  settlementDate: string;
  note: string;
}

export interface ProductionAssignmentIssueResult {
  assignmentNo: string;
  salesOrderNo: string;
  lossReviewNo: string;
  instructionSheetNo: string;
  embryoDetailNo: string;
  issuedBy: string;
  merchandiser: string;
  lossRate: string;
  totalShortageQty: string;
  totalPlannedInputQty: string;
  note: string;
  issuedAt: string | null;
  demands: ProductionAssignmentDemand[];
  tasks: Array<{
    taskNo: string;
    salesOrderNo: string;
    itemCode: string;
    merchandiser: string;
    shortageQty: number;
    lossRate: number;
    plannedInputQty: number;
    status: string;
  }>;
}

export interface DownloadedWorkbook {
  fileName: string;
  blob: Blob;
}

export interface PagedResult<T> {
  items: T[];
  page: number;
  size: number;
  total: number;
  totalPages: number;
}

export interface PageQuery {
  page?: number;
  size?: number;
}

export async function fetchDashboardSummary(): Promise<DashboardSummary> {
  const { data } = await api.get<DashboardSummary>("/dashboard/summary");
  return data;
}

export async function fetchSalesWorkbench(): Promise<SalesWorkbenchData> {
  const { data } = await api.get<SalesWorkbenchData>("/sales-workbench");
  return data;
}

export async function fetchSalesOrdersPage(
  params: PageQuery = {}
): Promise<PagedResult<SalesWorkbenchOrder>> {
  const { data } = await api.get<PagedResult<SalesWorkbenchOrder>>("/sales-orders/page", {
    params
  });
  return data;
}

export async function exportSalesWorkbenchWorkbook(): Promise<DownloadedWorkbook> {
  const response = await api.get<Blob>("/sales-workbench/workbook", {
    responseType: "blob"
  });
  return {
    fileName:
      readDownloadFileName(response.headers["content-disposition"]) ??
      "customer-sales-orders.xlsx",
    blob: response.data
  };
}

export async function fetchProductionAssignmentWorkbench(): Promise<ProductionAssignmentWorkbenchData> {
  const { data } = await api.get<ProductionAssignmentWorkbenchData>(
    "/production-assignment-workbench"
  );
  return data;
}

export async function fetchDeliveryWorkbench(): Promise<DeliveryWorkbenchData> {
  const { data } = await api.get<DeliveryWorkbenchData>("/delivery-workbench");
  return data;
}

export async function fetchDeliveryPlanningOrdersPage(
  params: PageQuery = {}
): Promise<PagedResult<DeliveryWorkbenchPlanningOrder>> {
  const { data } = await api.get<PagedResult<DeliveryWorkbenchPlanningOrder>>(
    "/delivery/planning-orders/page",
    {
      params
    }
  );
  return data;
}

export async function fetchDeliveryDemandsPage(
  params: PageQuery & { orderNo: string }
): Promise<PagedResult<ProductionAssignmentDemand>> {
  const { data } = await api.get<PagedResult<ProductionAssignmentDemand>>(
    "/delivery/demands/page",
    {
      params
    }
  );
  return data;
}

export async function fetchDeliveryPendingOrdersPage(
  params: PageQuery = {}
): Promise<PagedResult<DeliveryWorkbenchOrder>> {
  const { data } = await api.get<PagedResult<DeliveryWorkbenchOrder>>(
    "/delivery/pending-orders/page",
    {
      params
    }
  );
  return data;
}

export async function fetchDeliveryAvailableBatchLotsPage(
  params: PageQuery = {}
): Promise<PagedResult<DeliveryWorkbenchBatchLot>> {
  const { data } = await api.get<PagedResult<DeliveryWorkbenchBatchLot>>(
    "/delivery/available-batch-lots/page",
    {
      params
    }
  );
  return data;
}

export async function fetchDeliveryOrdersPage(
  params: PageQuery = {}
): Promise<PagedResult<DeliveryWorkbenchDeliveryOrder>> {
  const { data } = await api.get<PagedResult<DeliveryWorkbenchDeliveryOrder>>(
    "/delivery-orders/page",
    {
      params
    }
  );
  return data;
}

export async function fetchDeliveryProductionTasksPage(
  params: PageQuery = {}
): Promise<PagedResult<DeliveryWorkbenchProductionTask>> {
  const { data } = await api.get<PagedResult<DeliveryWorkbenchProductionTask>>(
    "/delivery/production-tasks/page",
    {
      params
    }
  );
  return data;
}

export async function fetchInventoryWorkbench(): Promise<InventoryWorkbenchData> {
  const { data } = await api.get<InventoryWorkbenchData>("/inventory-workbench");
  return data;
}

export async function fetchInventoryInboundsPage(
  params: PageQuery = {}
): Promise<PagedResult<InventoryWorkbenchInboundRecord>> {
  const { data } = await api.get<PagedResult<InventoryWorkbenchInboundRecord>>("/inventory/inbounds/page", {
    params
  });
  return data;
}

export async function fetchInventoryQualityChecksPage(
  params: PageQuery = {}
): Promise<PagedResult<InventoryWorkbenchQualityCheckRecord>> {
  const { data } = await api.get<PagedResult<InventoryWorkbenchQualityCheckRecord>>("/inventory/quality-checks/page", {
    params
  });
  return data;
}

export async function fetchInventoryPendingTasksPage(
  params: PageQuery = {}
): Promise<PagedResult<InventoryWorkbenchPendingTask>> {
  const { data } = await api.get<PagedResult<InventoryWorkbenchPendingTask>>("/inventory/pending-tasks/page", {
    params
  });
  return data;
}

export async function exportGreigeInventoryWorkbook(): Promise<DownloadedWorkbook> {
  const response = await api.get<Blob>("/inventory-workbench/greige-inventory-workbook", {
    responseType: "blob"
  });
  return {
    fileName:
      readDownloadFileName(response.headers["content-disposition"]) ??
      "greige-inventory.xlsx",
    blob: response.data
  };
}

export async function fetchProductionWorkbench(): Promise<ProductionWorkbenchData> {
  const { data } = await api.get<ProductionWorkbenchData>("/production-workbench");
  return data;
}

export async function fetchProductionTasksPage(
  params: PageQuery = {}
): Promise<PagedResult<ProductionWorkbenchTask>> {
  const { data } = await api.get<PagedResult<ProductionWorkbenchTask>>("/production-tasks/page", {
    params
  });
  return data;
}

export async function fetchProductionTaskProcessStages(
  taskNo: string
): Promise<ProductionTaskProcessStagesData> {
  const { data } = await api.get<ProductionTaskProcessStagesData>(
    `/production-tasks/${encodeURIComponent(taskNo)}/process-stages`
  );
  return data;
}

export async function exportDyeingProcessWorkbook(
  taskNo: string
): Promise<DownloadedWorkbook> {
  const response = await api.get<Blob>(
    `/production-tasks/${encodeURIComponent(taskNo)}/dyeing-process-workbook`,
    {
      responseType: "blob"
    }
  );
  return {
    fileName:
      readDownloadFileName(response.headers["content-disposition"]) ??
      `${taskNo}-dyeing-process.xlsx`,
    blob: response.data
  };
}

export async function fetchDyeingProcessPrintHtml(taskNo: string): Promise<string> {
  const response = await api.get<string>(
    `/production-tasks/${encodeURIComponent(taskNo)}/dyeing-process-print`,
    {
      responseType: "text"
    }
  );
  return response.data;
}

export async function exportDyeingShipmentWorkbook(
  taskNo: string
): Promise<DownloadedWorkbook> {
  const response = await api.get<Blob>(
    `/production-tasks/${encodeURIComponent(taskNo)}/dyeing-shipment-workbook`,
    {
      responseType: "blob"
    }
  );
  return {
    fileName:
      readDownloadFileName(response.headers["content-disposition"]) ??
      `${taskNo}-dyeing-shipment.xlsx`,
    blob: response.data
  };
}

export async function fetchDyeingShipmentPrintHtml(taskNo: string): Promise<string> {
  const response = await api.get<string>(
    `/production-tasks/${encodeURIComponent(taskNo)}/dyeing-shipment-print`,
    {
      responseType: "text"
    }
  );
  return response.data;
}

export async function exportDyeingProcessTrackingWorkbook(
  taskNo: string
): Promise<DownloadedWorkbook> {
  const response = await api.get<Blob>(
    `/production-tasks/${encodeURIComponent(taskNo)}/dyeing-process-tracking-workbook`,
    {
      responseType: "blob"
    }
  );
  return {
    fileName:
      readDownloadFileName(response.headers["content-disposition"]) ??
      `${taskNo}-dyeing-process-tracking.xlsx`,
    blob: response.data
  };
}

export async function fetchDyeingProcessTrackingPrintHtml(taskNo: string): Promise<string> {
  const response = await api.get<string>(
    `/production-tasks/${encodeURIComponent(taskNo)}/dyeing-process-tracking-print`,
    {
      responseType: "text"
    }
  );
  return response.data;
}

export async function exportDyeingReturnReconciliationWorkbook(
  taskNo: string
): Promise<DownloadedWorkbook> {
  const response = await api.get<Blob>(
    `/production-tasks/${encodeURIComponent(taskNo)}/dyeing-return-reconciliation-workbook`,
    {
      responseType: "blob"
    }
  );
  return {
    fileName:
      readDownloadFileName(response.headers["content-disposition"]) ??
      `${taskNo}-dyeing-return-reconciliation.xlsx`,
    blob: response.data
  };
}

export async function fetchDyeingReturnReconciliationPrintHtml(taskNo: string): Promise<string> {
  const response = await api.get<string>(
    `/production-tasks/${encodeURIComponent(taskNo)}/dyeing-return-reconciliation-print`,
    {
      responseType: "text"
    }
  );
  return response.data;
}

export async function fetchFinanceWorkbench(period: string): Promise<FinanceWorkbenchData> {
  const { data } = await api.get<FinanceWorkbenchData>("/finance-workbench", {
    params: { period }
  });
  return data;
}

export async function fetchFinancePaymentsPage(
  period: string,
  params: PageQuery = {}
): Promise<PagedResult<FinancePaymentRecord>> {
  const { data } = await api.get<PagedResult<FinancePaymentRecord>>("/finance/payments/page", {
    params: {
      period,
      ...params
    }
  });
  return data;
}

export async function fetchFinanceReceiptsPage(
  period: string,
  params: PageQuery = {}
): Promise<PagedResult<FinanceReceiptRecord>> {
  const { data } = await api.get<PagedResult<FinanceReceiptRecord>>("/finance/receipts/page", {
    params: {
      period,
      ...params
    }
  });
  return data;
}

export async function fetchFinanceInvoiceReceiptsPage(
  period: string,
  params: PageQuery = {}
): Promise<PagedResult<FinanceInvoiceReceiptRecord>> {
  const { data } = await api.get<PagedResult<FinanceInvoiceReceiptRecord>>("/finance/invoice-receipts/page", {
    params: {
      period,
      ...params
    }
  });
  return data;
}

export async function fetchFinanceInvoicesPage(
  period: string,
  params: PageQuery = {}
): Promise<PagedResult<FinanceInvoiceRecord>> {
  const { data } = await api.get<PagedResult<FinanceInvoiceRecord>>("/finance/invoices/page", {
    params: {
      period,
      ...params
    }
  });
  return data;
}

export async function fetchFinanceAcceptancesPage(
  period: string,
  params: PageQuery = {}
): Promise<PagedResult<FinanceAcceptanceRecord>> {
  const { data } = await api.get<PagedResult<FinanceAcceptanceRecord>>("/finance/acceptances/page", {
    params: {
      period,
      ...params
    }
  });
  return data;
}

export async function fetchFinanceOrderProfitPage(
  period: string,
  params: PageQuery = {}
): Promise<PagedResult<FinanceOrderProfitRow>> {
  const { data } = await api.get<PagedResult<FinanceOrderProfitRow>>("/finance/order-profits/page", {
    params: {
      period,
      ...params
    }
  });
  return data;
}

export async function fetchFinanceVoucherLinksPage(
  period: string,
  voucherNo: string,
  params: PageQuery = {}
): Promise<PagedResult<FinanceVoucherLinkRow>> {
  const { data } = await api.get<PagedResult<FinanceVoucherLinkRow>>("/finance/voucher-links/page", {
    params: {
      period,
      voucherNo,
      ...params
    }
  });
  return data;
}

export async function fetchFinanceInvoiceLinksPage(
  period: string,
  invoiceNo: string,
  params: PageQuery = {}
): Promise<PagedResult<FinanceInvoiceLinkRow>> {
  const { data } = await api.get<PagedResult<FinanceInvoiceLinkRow>>("/finance/invoice-links/page", {
    params: {
      period,
      invoiceNo,
      ...params
    }
  });
  return data;
}

export async function exportFinanceWorkbenchWorkbook(
  period: string
): Promise<DownloadedWorkbook> {
  const response = await api.get<Blob>("/finance-workbench/workbook", {
    params: { period },
    responseType: "blob"
  });
  return {
    fileName:
      readDownloadFileName(response.headers["content-disposition"]) ??
      `${period}-finance-workbench.xlsx`,
    blob: response.data
  };
}

export async function fetchFinanceWorkbenchPrintHtml(period: string): Promise<string> {
  const response = await api.get<string>("/finance-workbench/print", {
    params: { period },
    responseType: "text"
  });
  return response.data;
}

export async function fetchFinanceWorkbenchSummaryPrintHtml(period: string): Promise<string> {
  const response = await api.get<string>("/finance-workbench/summary-print", {
    params: { period },
    responseType: "text"
  });
  return response.data;
}

export async function fetchFinanceInternalAccountSummaryPrintHtml(
  period: string
): Promise<string> {
  const response = await api.get<string>("/finance-workbench/internal-account-summary-print", {
    params: { period },
    responseType: "text"
  });
  return response.data;
}

export async function fetchFinancePaymentPrintHtml(period: string): Promise<string> {
  const response = await api.get<string>("/finance-workbench/payments-print", {
    params: { period },
    responseType: "text"
  });
  return response.data;
}

export async function fetchFinanceReceiptPrintHtml(period: string): Promise<string> {
  const response = await api.get<string>("/finance-workbench/receipts-print", {
    params: { period },
    responseType: "text"
  });
  return response.data;
}

export async function fetchFinanceInvoiceReceiptPrintHtml(period: string): Promise<string> {
  const response = await api.get<string>("/finance-workbench/invoice-receipts-print", {
    params: { period },
    responseType: "text"
  });
  return response.data;
}

export async function fetchFinanceInvoicePrintHtml(period: string): Promise<string> {
  const response = await api.get<string>("/finance-workbench/invoices-print", {
    params: { period },
    responseType: "text"
  });
  return response.data;
}

export async function fetchFinanceAcceptancePrintHtml(period: string): Promise<string> {
  const response = await api.get<string>("/finance-workbench/acceptances-print", {
    params: { period },
    responseType: "text"
  });
  return response.data;
}

export async function fetchFinanceReworkSettlementPrintHtml(period: string): Promise<string> {
  const response = await api.get<string>("/finance-workbench/rework-settlements-print", {
    params: { period },
    responseType: "text"
  });
  return response.data;
}

export async function exportFinanceReworkSettlementWorkbook(
  period: string
): Promise<DownloadedWorkbook> {
  const response = await api.get<Blob>("/finance-workbench/rework-settlements-workbook", {
    params: { period },
    responseType: "blob"
  });
  return {
    fileName:
      readDownloadFileName(response.headers["content-disposition"]) ??
      `${period}-rework-settlements.xlsx`,
    blob: response.data
  };
}

export async function exportPaymentClearanceWorkbook(
  period: string
): Promise<DownloadedWorkbook> {
  const response = await api.get<Blob>("/finance-workbench/payment-clearance-workbook", {
    params: { period },
    responseType: "blob"
  });
  return {
    fileName:
      readDownloadFileName(response.headers["content-disposition"]) ??
      `${period}-payment-clearance.xlsx`,
    blob: response.data
  };
}

export async function createDeliveryOrder(payload: CreateDeliveryOrderPayload) {
  const { data } = await api.post("/delivery-orders", payload);
  return data;
}

export async function createDeliveryOrdersBatch(payload: CreateDeliveryOrderBatchPayload) {
  const { data } = await api.post("/delivery-orders/batch", payload);
  return data;
}

export async function fetchDeliveryOrderDetail(deliveryNo: string): Promise<DeliveryOrderDetail> {
  const { data } = await api.get<DeliveryOrderDetail>(
    `/delivery-orders/${encodeURIComponent(deliveryNo)}`
  );
  return data;
}

export async function fetchDeliveryOrderPrintHtml(deliveryNo: string): Promise<string> {
  const response = await api.get<string>(
    `/delivery-orders/${encodeURIComponent(deliveryNo)}/print`,
    {
      responseType: "text"
    }
  );
  return response.data;
}

export async function exportDeliveryOrderWorkbook(
  deliveryNo: string
): Promise<DownloadedWorkbook> {
  const response = await api.get<Blob>(
    `/delivery-orders/${encodeURIComponent(deliveryNo)}/workbook`,
    {
      responseType: "blob"
    }
  );
  return {
    fileName:
      readDownloadFileName(response.headers["content-disposition"]) ??
      `${deliveryNo}-delivery-order.xlsx`,
    blob: response.data
  };
}

export async function createPlanningConfirmation(
  orderNo: string,
  payload: CreatePlanningConfirmationPayload
) {
  const { data } = await api.post<PlanningConfirmationResult>(
    `/sales-orders/${encodeURIComponent(orderNo)}/planning-confirmations`,
    payload
  );
  return data;
}

export async function createLossReview(
  orderNo: string,
  payload: CreateLossReviewPayload
) {
  const { data } = await api.post<LossReviewResult>(
    `/sales-orders/${encodeURIComponent(orderNo)}/loss-reviews`,
    payload
  );
  return data;
}

export async function createSalesOrder(payload: CreateSalesOrderPayload) {
  const { data } = await api.post("/sales-orders", payload);
  return data;
}

export async function fetchCustomers(): Promise<Customer[]> {
  const { data } = await api.get<Customer[]>("/customers");
  return data;
}

export async function createCustomer(payload: {
  code: string;
  name: string;
  remark?: string;
}): Promise<Customer> {
  const { data } = await api.post<Customer>("/admin/customers", payload);
  return data;
}

export async function importSalesOrders(file: File): Promise<SalesOrderImportResult> {
  const formData = new FormData();
  formData.append("file", file);
  const { data } = await api.post<SalesOrderImportResult>("/sales-orders/import", formData);
  return data;
}

export async function createInventoryInbound(
  taskNo: string,
  payload: CreateInventoryInboundPayload
) {
  const { data } = await api.post(`/production-tasks/${encodeURIComponent(taskNo)}/inbounds`, payload);
  return data;
}

export async function createQualityInspection(
  taskNo: string,
  payload: CreateQualityInspectionPayload
) {
  const { data } = await api.post(
    `/production-tasks/${encodeURIComponent(taskNo)}/quality-checks`,
    payload
  );
  return data;
}

export async function createInboundFromQualityInspection(
  inspectionNo: string,
  payload: CreateInboundFromQualityInspectionPayload
) {
  const { data } = await api.post(
    `/quality-checks/${encodeURIComponent(inspectionNo)}/inbounds`,
    payload
  );
  return data;
}

export async function createProductionAssignment(
  orderNo: string,
  payload: CreateProductionAssignmentPayload
) {
  const { data } = await api.post<ProductionAssignmentIssueResult>(
    `/sales-orders/${encodeURIComponent(orderNo)}/production-assignments`,
    payload
  );
  return data;
}

export async function exportProductionAssignmentWorkbook(
  orderNo: string,
  payload: CreateProductionAssignmentPayload
): Promise<DownloadedWorkbook> {
  const response = await api.post<Blob>(
    `/sales-orders/${encodeURIComponent(orderNo)}/production-assignment-workbook`,
    payload,
    {
      responseType: "blob"
    }
  );
  return {
    fileName:
      readDownloadFileName(response.headers["content-disposition"]) ??
      `${orderNo}-production-assignment.xlsx`,
    blob: response.data
  };
}

export async function fetchProductionAssignmentPrintHtml(
  orderNo: string,
  payload: CreateProductionAssignmentPayload
): Promise<string> {
  const response = await api.post<string>(
    `/sales-orders/${encodeURIComponent(orderNo)}/production-assignment-print`,
    payload,
    {
      responseType: "text"
    }
  );
  return response.data;
}

export async function exportColorInventorySummaryWorkbook(
  orderNo: string
): Promise<DownloadedWorkbook> {
  const response = await api.get<Blob>(
    `/sales-orders/${encodeURIComponent(orderNo)}/color-summary-workbook`,
    {
      responseType: "blob"
    }
  );
  return {
    fileName:
      readDownloadFileName(response.headers["content-disposition"]) ??
      `${orderNo}-color-summary.xlsx`,
    blob: response.data
  };
}

export async function fetchColorInventorySummaryPrintHtml(orderNo: string): Promise<string> {
  const response = await api.get<string>(
    `/sales-orders/${encodeURIComponent(orderNo)}/color-summary-print`,
    {
      responseType: "text"
    }
  );
  return response.data;
}

export async function exportGreigeFabricWorkbook(
  orderNo: string
): Promise<DownloadedWorkbook> {
  const response = await api.get<Blob>(
    `/sales-orders/${encodeURIComponent(orderNo)}/greige-fabric-workbook`,
    {
      responseType: "blob"
    }
  );
  return {
    fileName:
      readDownloadFileName(response.headers["content-disposition"]) ??
      `${orderNo}-greige-fabric.xlsx`,
    blob: response.data
  };
}

export async function fetchGreigeFabricPrintHtml(orderNo: string): Promise<string> {
  const response = await api.get<string>(
    `/sales-orders/${encodeURIComponent(orderNo)}/greige-fabric-print`,
    {
      responseType: "text"
    }
  );
  return response.data;
}

export async function exportRawMaterialPurchaseWorkbook(
  orderNo: string
): Promise<DownloadedWorkbook> {
  const response = await api.get<Blob>(
    `/sales-orders/${encodeURIComponent(orderNo)}/raw-material-purchase-workbook`,
    {
      responseType: "blob"
    }
  );
  return {
    fileName:
      readDownloadFileName(response.headers["content-disposition"]) ??
      `${orderNo}-raw-material-purchase.xlsx`,
    blob: response.data
  };
}

export async function fetchRawMaterialPurchasePrintHtml(orderNo: string): Promise<string> {
  const response = await api.get<string>(
    `/sales-orders/${encodeURIComponent(orderNo)}/raw-material-purchase-print`,
    {
      responseType: "text"
    }
  );
  return response.data;
}

export async function createProcessReport(taskNo: string, payload: CreateProcessReportPayload) {
  const { data } = await api.post(`/production-tasks/${encodeURIComponent(taskNo)}/process-reports`, payload);
  return data;
}

export async function updateProcessReportReconciliationStatus(
  taskNo: string,
  reportNo: string,
  payload: UpdateProcessReportReconciliationStatusPayload
): Promise<ProcessReportReconciliationStatusResult> {
  const { data } = await api.put<ProcessReportReconciliationStatusResult>(
    `/production-tasks/${encodeURIComponent(taskNo)}/process-reports/${encodeURIComponent(reportNo)}/reconciliation-status`,
    payload
  );
  return data;
}

export async function createProcessRework(
  taskNo: string,
  reportNo: string,
  payload: CreateProcessReworkPayload
): Promise<ProcessReworkRecord> {
  const { data } = await api.post<ProcessReworkRecord>(
    `/production-tasks/${encodeURIComponent(taskNo)}/process-reports/${encodeURIComponent(reportNo)}/reworks`,
    payload
  );
  return data;
}

export async function returnProcessRework(
  taskNo: string,
  reworkNo: string
): Promise<ProcessReworkRecord> {
  const { data } = await api.put<ProcessReworkRecord>(
    `/production-tasks/${encodeURIComponent(taskNo)}/process-reworks/${encodeURIComponent(reworkNo)}/return`
  );
  return data;
}

export async function createFinancePayment(payload: CreateFinancePaymentPayload) {
  const { data } = await api.post("/finance/payments", payload);
  return data;
}

export async function importFinanceInternalAccountPayments(
  file: File
): Promise<FinanceInternalAccountPaymentImportResult> {
  const formData = new FormData();
  formData.append("file", file);
  const { data } = await api.post<FinanceInternalAccountPaymentImportResult>(
    "/finance/payments/import",
    formData
  );
  return data;
}

export async function importFinanceInternalAccountReceipts(
  file: File
): Promise<FinanceInternalAccountReceiptImportResult> {
  const formData = new FormData();
  formData.append("file", file);
  const { data } = await api.post<FinanceInternalAccountReceiptImportResult>(
    "/finance/receipts/import",
    formData
  );
  return data;
}

export async function importFinanceInternalAccountAcceptances(
  file: File
): Promise<FinanceInternalAccountAcceptanceImportResult> {
  const formData = new FormData();
  formData.append("file", file);
  const { data } = await api.post<FinanceInternalAccountAcceptanceImportResult>(
    "/finance/acceptances/import",
    formData
  );
  return data;
}

export async function importFinanceInternalAccountRawMaterialPurchases(
  file: File
): Promise<FinanceInternalAccountRawMaterialPurchaseImportResult> {
  const formData = new FormData();
  formData.append("file", file);
  const { data } = await api.post<FinanceInternalAccountRawMaterialPurchaseImportResult>(
    "/finance/raw-material-purchases/import",
    formData
  );
  return data;
}

export async function importFinanceInternalAccountGreigeFabrics(
  file: File
): Promise<FinanceInternalAccountGreigeFabricImportResult> {
  const formData = new FormData();
  formData.append("file", file);
  const { data } = await api.post<FinanceInternalAccountGreigeFabricImportResult>(
    "/finance/greige-fabrics/import",
    formData
  );
  return data;
}

export async function importFinanceInternalAccountDyeingProcessings(
  file: File
): Promise<FinanceInternalAccountDyeingProcessingImportResult> {
  const formData = new FormData();
  formData.append("file", file);
  const { data } = await api.post<FinanceInternalAccountDyeingProcessingImportResult>(
    "/finance/dyeing-processings/import",
    formData
  );
  return data;
}

export async function importFinanceInternalAccountFinishingProcessings(
  file: File
): Promise<FinanceInternalAccountFinishingProcessingImportResult> {
  const formData = new FormData();
  formData.append("file", file);
  const { data } = await api.post<FinanceInternalAccountFinishingProcessingImportResult>(
    "/finance/finishing-processings/import",
    formData
  );
  return data;
}

export async function importFinanceInternalAccountCompositeProcessings(
  file: File
): Promise<FinanceInternalAccountCompositeProcessingImportResult> {
  const formData = new FormData();
  formData.append("file", file);
  const { data } = await api.post<FinanceInternalAccountCompositeProcessingImportResult>(
    "/finance/composite-processings/import",
    formData
  );
  return data;
}

export async function createFinanceInvoiceReceipt(payload: CreateFinanceInvoiceReceiptPayload) {
  const { data } = await api.post("/finance/invoice-receipts", payload);
  return data;
}

export async function importFinanceInvoiceReceipts(
  file: File
): Promise<FinanceInvoiceReceiptImportResult> {
  const formData = new FormData();
  formData.append("file", file);
  const { data } = await api.post<FinanceInvoiceReceiptImportResult>(
    "/finance/invoice-receipts/import",
    formData
  );
  return data;
}

export async function importFinancePaymentClearances(
  file: File
): Promise<FinancePaymentClearanceImportResult> {
  const formData = new FormData();
  formData.append("file", file);
  const { data } = await api.post<FinancePaymentClearanceImportResult>(
    "/finance/payment-clearances/import",
    formData
  );
  return data;
}

export async function createFinanceReceipt(payload: CreateFinanceReceiptPayload) {
  const { data } = await api.post("/finance/receipts", payload);
  return data;
}

export async function createFinanceInvoice(payload: CreateFinanceInvoicePayload) {
  const { data } = await api.post("/finance/invoices", payload);
  return data;
}

export async function createFinanceAcceptance(payload: CreateFinanceAcceptancePayload) {
  const { data } = await api.post("/finance/acceptances", payload);
  return data;
}

export async function createFinanceReworkSettlement(
  payload: CreateFinanceReworkSettlementPayload
) {
  const { data } = await api.post("/finance/rework-settlements", payload);
  return data;
}

export async function fetchProfitShare(period: string) {
  const { data } = await api.get(`/reports/profit-share/${period}`);
  return data;
}

export async function sendSmsCodeApi(phone: string, scene: SmsScene) {
  const { data } = await api.post<{ cooldownSeconds: number }>("/auth/sms/send", { phone, scene });
  return data;
}

export async function registerAccountApi(phone: string, smsCode: string, password: string) {
  const { data } = await api.post("/auth/register", { phone, smsCode, password });
  return data;
}

export async function loginWithPasswordApi(phone: string, password: string) {
  const { data } = await api.post<AuthPayload>("/auth/login/password", { phone, password });
  return data;
}

export async function loginWithSmsApi(phone: string, smsCode: string) {
  const { data } = await api.post<AuthPayload>("/auth/login/sms", { phone, smsCode });
  return data;
}

export async function refreshAuthApi(refreshToken: string) {
  const { data } = await api.post<AuthPayload>("/auth/refresh", { refreshToken });
  return data;
}

export async function logoutApi(refreshToken: string | null, accessToken: string | null) {
  await api.post(
    "/auth/logout",
    { refreshToken },
    {
      headers: accessToken
        ? {
            Authorization: `Bearer ${accessToken}`
          }
        : undefined
    }
  );
}

export async function fetchCurrentUser() {
  const { data } = await api.get<UserProfile>("/auth/me");
  return data;
}

export async function fetchPendingUsers() {
  const { data } = await api.get<PendingUser[]>("/admin/users/pending");
  return data;
}

export async function fetchPendingUsersPage(
  params: PageQuery = {}
): Promise<PagedResult<PendingUser>> {
  const { data } = await api.get<PagedResult<PendingUser>>("/admin/users/pending/page", {
    params
  });
  return data;
}

export async function fetchManagedUsers() {
  const { data } = await api.get<ManagedUser[]>("/admin/users");
  return data;
}

export async function fetchManagedUsersPage(
  params: PageQuery = {}
): Promise<PagedResult<ManagedUser>> {
  const { data } = await api.get<PagedResult<ManagedUser>>("/admin/users/page", {
    params
  });
  return data;
}

export async function fetchRoles() {
  const { data } = await api.get<RoleDetail[]>("/admin/roles");
  return data;
}

export async function fetchRolesPage(
  params: PageQuery = {}
): Promise<PagedResult<RoleDetail>> {
  const { data } = await api.get<PagedResult<RoleDetail>>("/admin/roles/page", {
    params
  });
  return data;
}

export async function createRole(payload: {
  code: string;
  name: string;
  description: string;
}) {
  const { data } = await api.post<RoleDetail>("/admin/roles", payload);
  return data;
}

export async function updateRole(
  roleCode: string,
  payload: {
    name: string;
    description: string;
    status: string;
  }
) {
  const { data } = await api.put<RoleDetail>(`/admin/roles/${roleCode}`, payload);
  return data;
}

export async function assignRolePermissions(
  roleCode: string,
  permissionCodes: string[]
) {
  const { data } = await api.put<RoleDetail>(`/admin/roles/${roleCode}/permissions`, {
    permissionCodes
  });
  return data;
}

export async function fetchPermissionTree() {
  const { data } = await api.get<PermissionTreeNode[]>("/admin/permissions/tree");
  return data;
}

export async function deleteRole(roleCode: string) {
  await api.delete(`/admin/roles/${roleCode}`);
}

export async function approvePendingUser(
  userId: number,
  payload: {
    displayName: string;
    roleCodes: RoleCode[];
    warehouseCodes: string[];
  }
) {
  const { data } = await api.post<ManagedUser>(`/admin/users/${userId}/approve`, payload);
  return data;
}

export async function updateManagedUserAssignment(
  userId: number,
  payload: {
    displayName: string;
    roleCodes: RoleCode[];
    warehouseCodes: string[];
  }
) {
  const { data } = await api.put<ManagedUser>(`/admin/users/${userId}/assignment`, payload);
  return data;
}

export async function disableManagedUser(userId: number) {
  const { data } = await api.post<ManagedUser>(`/admin/users/${userId}/disable`);
  return data;
}

export async function enableManagedUser(userId: number) {
  const { data } = await api.post<ManagedUser>(`/admin/users/${userId}/enable`);
  return data;
}

export async function rejectPendingUser(userId: number) {
  const { data } = await api.post<ManagedUser>(`/admin/users/${userId}/reject`);
  return data;
}

function readDownloadFileName(contentDisposition: string | undefined) {
  if (!contentDisposition) {
    return null;
  }

  const utf8Match = contentDisposition.match(/filename\*=UTF-8''([^;]+)/i);
  if (utf8Match?.[1]) {
    return decodeURIComponent(utf8Match[1]);
  }

  const simpleMatch = contentDisposition.match(/filename=\"?([^\";]+)\"?/i);
  return simpleMatch?.[1] ?? null;
}
