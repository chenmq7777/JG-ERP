package com.textile.erp.application;

import com.textile.erp.domain.APVoucher;
import com.textile.erp.domain.AcceptanceRecord;
import com.textile.erp.domain.ARInvoice;
import com.textile.erp.domain.BatchInbound;
import com.textile.erp.domain.BatchLot;
import com.textile.erp.domain.CompositeProcessingRecord;
import com.textile.erp.domain.DeliveryOrder;
import com.textile.erp.domain.DyeingProcessingRecord;
import com.textile.erp.domain.FinishingProcessingRecord;
import com.textile.erp.domain.GreigeFabricRecord;
import com.textile.erp.domain.InvoiceRecord;
import com.textile.erp.domain.InvoiceReceiptRecord;
import com.textile.erp.domain.JournalEntry;
import com.textile.erp.domain.LossReview;
import com.textile.erp.domain.PartnerShareRule;
import com.textile.erp.domain.PaymentRecord;
import com.textile.erp.domain.ProductionAssignment;
import com.textile.erp.domain.QualityInspection;
import com.textile.erp.domain.ProductionTask;
import com.textile.erp.domain.RawMaterialPurchaseRecord;
import com.textile.erp.domain.ReworkSettlementRecord;
import com.textile.erp.domain.ReceiptRecord;
import com.textile.erp.domain.SalesOrder;
import com.textile.erp.domain.StockLedgerEntry;
import com.textile.erp.infrastructure.persistence.FinancePendingReworkCandidateEntity;
import com.textile.erp.shared.DecimalSupport;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class InMemoryTextileErpStore implements TextileErpStore {

    private final Map<String, SalesOrder> salesOrders = new LinkedHashMap<>();
    private final Map<String, ProductionTask> productionTasks = new LinkedHashMap<>();
    private final Map<String, ProductionAssignment> productionAssignments = new LinkedHashMap<>();
    private final Map<String, LossReview> lossReviews = new LinkedHashMap<>();
    private final Map<String, BatchLot> batchLots = new LinkedHashMap<>();
    private final List<StockLedgerEntry> stockLedgerEntries = new ArrayList<>();
    private final List<JournalEntry> journalEntries = new ArrayList<>();
    private final List<APVoucher> apVouchers = new ArrayList<>();
    private final List<ARInvoice> arInvoices = new ArrayList<>();
    private final Map<String, PaymentRecord> paymentRecords = new LinkedHashMap<>();
    private final Map<String, RawMaterialPurchaseRecord> rawMaterialPurchaseRecords = new LinkedHashMap<>();
    private final Map<String, GreigeFabricRecord> greigeFabricRecords = new LinkedHashMap<>();
    private final Map<String, DyeingProcessingRecord> dyeingProcessingRecords = new LinkedHashMap<>();
    private final Map<String, FinishingProcessingRecord> finishingProcessingRecords = new LinkedHashMap<>();
    private final Map<String, CompositeProcessingRecord> compositeProcessingRecords = new LinkedHashMap<>();
    private final Map<String, InvoiceReceiptRecord> invoiceReceiptRecords = new LinkedHashMap<>();
    private final Map<String, ReceiptRecord> receiptRecords = new LinkedHashMap<>();
    private final Map<String, InvoiceRecord> invoiceRecords = new LinkedHashMap<>();
    private final Map<String, AcceptanceRecord> acceptanceRecords = new LinkedHashMap<>();
    private final Map<String, ReworkSettlementRecord> reworkSettlementRecords = new LinkedHashMap<>();
    private final Map<String, FinancePendingReworkCandidateEntity> financePendingReworkCandidates = new LinkedHashMap<>();
    private final Map<String, PartnerShareRule> shareRules = new LinkedHashMap<>();
    private final Map<String, QualityInspection> qualityInspections = new LinkedHashMap<>();
    private final Map<String, BatchInbound> batchInbounds = new LinkedHashMap<>();
    private final Map<String, BatchDeliveryRequestRecord> batchDeliveryRequestRecords = new LinkedHashMap<>();
    private final Map<String, DeliveryOrder> deliveryOrders = new LinkedHashMap<>();

    @Override
    public void savePartnerShareRule(PartnerShareRule rule) {
        shareRules.put(rule.partnerName(), rule);
    }

    @Override
    public List<PartnerShareRule> listPartnerShareRules() {
        return List.copyOf(shareRules.values());
    }

    @Override
    public void saveSalesOrder(SalesOrder salesOrder) {
        salesOrders.put(salesOrder.orderNo(), salesOrder);
    }

    @Override
    public SalesOrder findSalesOrder(String orderNo) {
        return salesOrders.get(orderNo);
    }

    @Override
    public long countSalesOrders() {
        return salesOrders.size();
    }

    @Override
    public void saveProductionTask(ProductionTask task) {
        productionTasks.put(task.taskNo(), task);
    }

    @Override
    public ProductionTask findProductionTask(String taskNo) {
        return productionTasks.get(taskNo);
    }

    @Override
    public List<ProductionTask> listProductionTasks() {
        return List.copyOf(productionTasks.values());
    }

    @Override
    public long countProductionTasks() {
        return productionTasks.size();
    }

    @Override
    public long countProcessReports() {
        return productionTasks.values().stream()
                .mapToLong(task -> task.processReports().size())
                .sum();
    }

    @Override
    public long countProcessReworks() {
        return productionTasks.values().stream()
                .mapToLong(task -> task.processReworks().size())
                .sum();
    }

    @Override
    public void saveProductionAssignment(ProductionAssignment assignment) {
        productionAssignments.put(assignment.assignmentNo(), assignment);
    }

    @Override
    public long countProductionAssignments() {
        return productionAssignments.size();
    }

    @Override
    public void saveLossReview(LossReview review) {
        lossReviews.put(review.reviewNo(), review);
    }

    @Override
    public LossReview findLossReview(String reviewNo) {
        return lossReviews.get(reviewNo);
    }

    @Override
    public LossReview findLatestLossReviewBySalesOrderNo(String salesOrderNo) {
        return lossReviews.values().stream()
                .filter(review -> review.salesOrderNo().equals(salesOrderNo))
                .sorted((left, right) -> {
                    int comparedAt = right.reviewedAt().compareTo(left.reviewedAt());
                    if (comparedAt != 0) {
                        return comparedAt;
                    }
                    return right.reviewNo().compareTo(left.reviewNo());
                })
                .findFirst()
                .orElse(null);
    }

    @Override
    public long countLossReviews() {
        return lossReviews.size();
    }

    @Override
    public void saveBatchLot(BatchLot batchLot) {
        batchLots.put(batchLot.batchNo(), batchLot);
    }

    @Override
    public BatchLot findBatchLot(String batchNo) {
        return batchLots.get(batchNo);
    }

    @Override
    public long countBatchLots() {
        return batchLots.size();
    }

    @Override
    public void appendStockLedgerEntry(StockLedgerEntry entry) {
        stockLedgerEntries.add(entry);
    }

    @Override
    public BigDecimal sumBatchQty(String batchNo) {
        return DecimalSupport.two(stockLedgerEntries.stream()
                .filter(entry -> entry.batchNo().equals(batchNo))
                .map(StockLedgerEntry::qtyChange)
                .reduce(DecimalSupport.zero(), BigDecimal::add));
    }

    @Override
    public BigDecimal sumItemQty(String itemCode, String warehouseCode) {
        return DecimalSupport.two(stockLedgerEntries.stream()
                .filter(entry -> entry.itemCode().equals(itemCode) && entry.warehouseCode().equals(warehouseCode))
                .map(StockLedgerEntry::qtyChange)
                .reduce(DecimalSupport.zero(), BigDecimal::add));
    }

    @Override
    public long countStockLedgerEntries() {
        return stockLedgerEntries.size();
    }

    @Override
    public void saveJournalEntry(JournalEntry entry) {
        journalEntries.add(entry);
    }

    @Override
    public List<JournalEntry> listJournalEntries() {
        return List.copyOf(journalEntries);
    }

    @Override
    public long countJournalEntries() {
        return journalEntries.size();
    }

    @Override
    public void saveApVoucher(APVoucher voucher) {
        apVouchers.add(voucher);
    }

    @Override
    public List<APVoucher> listApVouchers() {
        return List.copyOf(apVouchers);
    }

    @Override
    public long countApVouchers() {
        return apVouchers.size();
    }

    @Override
    public void saveArInvoice(ARInvoice invoice) {
        arInvoices.add(invoice);
    }

    @Override
    public List<ARInvoice> listArInvoices() {
        return List.copyOf(arInvoices);
    }

    @Override
    public long countArInvoices() {
        return arInvoices.size();
    }

    @Override
    public void savePaymentRecord(PaymentRecord record) {
        paymentRecords.put(record.paymentNo(), record);
    }

    @Override
    public List<PaymentRecord> listPaymentRecords() {
        return List.copyOf(paymentRecords.values());
    }

    @Override
    public void saveRawMaterialPurchaseRecord(RawMaterialPurchaseRecord record) {
        rawMaterialPurchaseRecords.put(record.purchaseNo(), record);
    }

    @Override
    public List<RawMaterialPurchaseRecord> listRawMaterialPurchaseRecords() {
        return List.copyOf(rawMaterialPurchaseRecords.values());
    }

    @Override
    public void saveGreigeFabricRecord(GreigeFabricRecord record) {
        greigeFabricRecords.put(record.recordNo(), record);
    }

    @Override
    public List<GreigeFabricRecord> listGreigeFabricRecords() {
        return List.copyOf(greigeFabricRecords.values());
    }

    @Override
    public void saveDyeingProcessingRecord(DyeingProcessingRecord record) {
        dyeingProcessingRecords.put(record.recordNo(), record);
    }

    @Override
    public List<DyeingProcessingRecord> listDyeingProcessingRecords() {
        return List.copyOf(dyeingProcessingRecords.values());
    }

    @Override
    public void saveFinishingProcessingRecord(FinishingProcessingRecord record) {
        finishingProcessingRecords.put(record.recordNo(), record);
    }

    @Override
    public List<FinishingProcessingRecord> listFinishingProcessingRecords() {
        return List.copyOf(finishingProcessingRecords.values());
    }

    @Override
    public void saveCompositeProcessingRecord(CompositeProcessingRecord record) {
        compositeProcessingRecords.put(record.recordNo(), record);
    }

    @Override
    public List<CompositeProcessingRecord> listCompositeProcessingRecords() {
        return List.copyOf(compositeProcessingRecords.values());
    }

    @Override
    public void saveInvoiceReceiptRecord(InvoiceReceiptRecord record) {
        invoiceReceiptRecords.put(record.receiptNo(), record);
    }

    @Override
    public List<InvoiceReceiptRecord> listInvoiceReceiptRecords() {
        return List.copyOf(invoiceReceiptRecords.values());
    }

    @Override
    public void saveReceiptRecord(ReceiptRecord record) {
        receiptRecords.put(record.receiptNo(), record);
    }

    @Override
    public List<ReceiptRecord> listReceiptRecords() {
        return List.copyOf(receiptRecords.values());
    }

    @Override
    public void saveInvoiceRecord(InvoiceRecord record) {
        invoiceRecords.put(record.invoiceNo(), record);
    }

    @Override
    public List<InvoiceRecord> listInvoiceRecords() {
        return List.copyOf(invoiceRecords.values());
    }

    @Override
    public void saveAcceptanceRecord(AcceptanceRecord record) {
        acceptanceRecords.put(record.acceptanceNo(), record);
    }

    @Override
    public List<AcceptanceRecord> listAcceptanceRecords() {
        return List.copyOf(acceptanceRecords.values());
    }

    @Override
    public void saveReworkSettlementRecord(ReworkSettlementRecord record) {
        reworkSettlementRecords.put(record.settlementNo(), record);
    }

    @Override
    public List<ReworkSettlementRecord> listReworkSettlementRecords() {
        return List.copyOf(reworkSettlementRecords.values());
    }

    @Override
    public void saveFinancePendingReworkCandidate(FinancePendingReworkCandidateEntity candidate) {
        financePendingReworkCandidates.put(candidate.getReworkNo(), candidate);
    }

    @Override
    public void deleteFinancePendingReworkCandidate(String reworkNo) {
        financePendingReworkCandidates.remove(reworkNo);
    }

    @Override
    public List<FinancePendingReworkCandidateEntity> listFinancePendingReworkCandidates() {
        return List.copyOf(financePendingReworkCandidates.values());
    }

    @Override
    public void saveQualityInspection(QualityInspection inspection) {
        qualityInspections.put(inspection.inspectionNo(), inspection);
    }

    @Override
    public QualityInspection findQualityInspection(String inspectionNo) {
        return qualityInspections.get(inspectionNo);
    }

    @Override
    public QualityInspection findPendingQualityInspectionByTaskNo(String taskNo) {
        return qualityInspections.values().stream()
                .filter(inspection -> inspection.taskNo().equals(taskNo))
                .filter(inspection -> inspection.status() == QualityInspection.Status.PENDING_INBOUND)
                .findFirst()
                .orElse(null);
    }

    @Override
    public long countQualityInspections() {
        return qualityInspections.size();
    }

    @Override
    public void saveBatchInbound(BatchInbound inbound) {
        batchInbounds.put(inbound.inboundNo(), inbound);
    }

    @Override
    public long countBatchInbounds() {
        return batchInbounds.size();
    }

    @Override
    public BatchDeliveryRequestRecord findBatchDeliveryRequestRecord(String requestNo) {
        return batchDeliveryRequestRecords.get(requestNo);
    }

    @Override
    public void saveBatchDeliveryRequestRecord(BatchDeliveryRequestRecord record) {
        batchDeliveryRequestRecords.put(record.requestNo(), record);
    }

    public DeliveryOrder findDeliveryOrder(String deliveryNo) {
        return deliveryOrders.get(deliveryNo);
    }

    @Override
    public long countDeliveryOrders() {
        return deliveryOrders.size();
    }

    @Override
    public void saveDeliveryOrder(DeliveryOrder deliveryOrder) {
        deliveryOrders.put(deliveryOrder.deliveryNo(), deliveryOrder);
    }
}
