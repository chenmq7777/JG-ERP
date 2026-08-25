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
import java.math.BigDecimal;
import java.util.List;

public interface TextileErpStore {

    void savePartnerShareRule(PartnerShareRule rule);

    List<PartnerShareRule> listPartnerShareRules();

    void saveSalesOrder(SalesOrder salesOrder);

    SalesOrder findSalesOrder(String orderNo);

    long countSalesOrders();

    void saveProductionTask(ProductionTask task);

    ProductionTask findProductionTask(String taskNo);

    List<ProductionTask> listProductionTasks();

    long countProductionTasks();

    long countProcessReports();

    long countProcessReworks();

    void saveProductionAssignment(ProductionAssignment assignment);

    long countProductionAssignments();

    void saveLossReview(LossReview review);

    LossReview findLossReview(String reviewNo);

    LossReview findLatestLossReviewBySalesOrderNo(String salesOrderNo);

    long countLossReviews();

    void saveBatchLot(BatchLot batchLot);

    BatchLot findBatchLot(String batchNo);

    long countBatchLots();

    void appendStockLedgerEntry(StockLedgerEntry entry);

    BigDecimal sumBatchQty(String batchNo);

    BigDecimal sumItemQty(String itemCode, String warehouseCode);

    long countStockLedgerEntries();

    void saveJournalEntry(JournalEntry entry);

    List<JournalEntry> listJournalEntries();

    long countJournalEntries();

    void saveApVoucher(APVoucher voucher);

    List<APVoucher> listApVouchers();

    long countApVouchers();

    void saveArInvoice(ARInvoice invoice);

    List<ARInvoice> listArInvoices();

    long countArInvoices();

    void savePaymentRecord(PaymentRecord record);

    List<PaymentRecord> listPaymentRecords();

    void saveRawMaterialPurchaseRecord(RawMaterialPurchaseRecord record);

    List<RawMaterialPurchaseRecord> listRawMaterialPurchaseRecords();

    void saveGreigeFabricRecord(GreigeFabricRecord record);

    List<GreigeFabricRecord> listGreigeFabricRecords();

    void saveDyeingProcessingRecord(DyeingProcessingRecord record);

    List<DyeingProcessingRecord> listDyeingProcessingRecords();

    void saveFinishingProcessingRecord(FinishingProcessingRecord record);

    List<FinishingProcessingRecord> listFinishingProcessingRecords();

    void saveCompositeProcessingRecord(CompositeProcessingRecord record);

    List<CompositeProcessingRecord> listCompositeProcessingRecords();

    void saveInvoiceReceiptRecord(InvoiceReceiptRecord record);

    List<InvoiceReceiptRecord> listInvoiceReceiptRecords();

    void saveReceiptRecord(ReceiptRecord record);

    List<ReceiptRecord> listReceiptRecords();

    void saveInvoiceRecord(InvoiceRecord record);

    List<InvoiceRecord> listInvoiceRecords();

    void saveAcceptanceRecord(AcceptanceRecord record);

    List<AcceptanceRecord> listAcceptanceRecords();

    void saveReworkSettlementRecord(ReworkSettlementRecord record);

    List<ReworkSettlementRecord> listReworkSettlementRecords();

    void saveFinancePendingReworkCandidate(FinancePendingReworkCandidateEntity candidate);

    void deleteFinancePendingReworkCandidate(String reworkNo);

    List<FinancePendingReworkCandidateEntity> listFinancePendingReworkCandidates();

    void saveQualityInspection(QualityInspection inspection);

    QualityInspection findQualityInspection(String inspectionNo);

    QualityInspection findPendingQualityInspectionByTaskNo(String taskNo);

    long countQualityInspections();

    void saveBatchInbound(BatchInbound inbound);

    long countBatchInbounds();


    BatchDeliveryRequestRecord findBatchDeliveryRequestRecord(String requestNo);

    void saveBatchDeliveryRequestRecord(BatchDeliveryRequestRecord record);

    DeliveryOrder findDeliveryOrder(String deliveryNo);

    long countDeliveryOrders();

    void saveDeliveryOrder(DeliveryOrder deliveryOrder);
}
