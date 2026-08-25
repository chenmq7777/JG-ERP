package com.textile.erp.infrastructure.persistence;

import com.textile.erp.application.BatchDeliveryRequestRecord;
import com.textile.erp.application.TextileErpStore;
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
import com.textile.erp.shared.DecimalSupport;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Primary
@Repository
public class JpaTextileErpStore implements TextileErpStore {

    private final SalesOrderEntityRepository salesOrders;
    private final SalesOrderItemEntityRepository salesOrderItems;
    private final SalesOrderColorEntityRepository salesOrderColors;
    private final ProductionTaskEntityRepository productionTasks;
    private final ProductionAssignmentEntityRepository productionAssignments;
    private final LossReviewEntityRepository lossReviews;
    private final BatchLotEntityRepository batchLots;
    private final StockLedgerEntryEntityRepository stockLedgerEntries;
    private final JournalEntryEntityRepository journalEntries;
    private final APVoucherEntityRepository apVouchers;
    private final ARInvoiceEntityRepository arInvoices;
    private final PaymentRecordEntityRepository paymentRecords;
    private final RawMaterialPurchaseRecordEntityRepository rawMaterialPurchaseRecords;
    private final GreigeFabricRecordEntityRepository greigeFabricRecords;
    private final DyeingProcessingRecordEntityRepository dyeingProcessingRecords;
    private final FinishingProcessingRecordEntityRepository finishingProcessingRecords;
    private final CompositeProcessingRecordEntityRepository compositeProcessingRecords;
    private final InvoiceReceiptRecordEntityRepository invoiceReceiptRecords;
    private final ReceiptRecordEntityRepository receiptRecords;
    private final InvoiceRecordEntityRepository invoiceRecords;
    private final AcceptanceRecordEntityRepository acceptanceRecords;
    private final ReworkSettlementRecordEntityRepository reworkSettlementRecords;
    private final FinancePendingReworkCandidateEntityRepository financePendingReworkCandidates;
    private final PartnerShareRuleEntityRepository partnerShareRules;
    private final QualityInspectionEntityRepository qualityInspections;
    private final BatchInboundEntityRepository batchInbounds;
    private final BatchDeliveryRequestRecordEntityRepository batchDeliveryRequestRecords;
    private final DeliveryOrderEntityRepository deliveryOrders;

    public JpaTextileErpStore(
            SalesOrderEntityRepository salesOrders,
            SalesOrderItemEntityRepository salesOrderItems,
            SalesOrderColorEntityRepository salesOrderColors,
            ProductionTaskEntityRepository productionTasks,
            ProductionAssignmentEntityRepository productionAssignments,
            LossReviewEntityRepository lossReviews,
            BatchLotEntityRepository batchLots,
            StockLedgerEntryEntityRepository stockLedgerEntries,
            JournalEntryEntityRepository journalEntries,
            APVoucherEntityRepository apVouchers,
            ARInvoiceEntityRepository arInvoices,
            PaymentRecordEntityRepository paymentRecords,
            RawMaterialPurchaseRecordEntityRepository rawMaterialPurchaseRecords,
            GreigeFabricRecordEntityRepository greigeFabricRecords,
            DyeingProcessingRecordEntityRepository dyeingProcessingRecords,
            FinishingProcessingRecordEntityRepository finishingProcessingRecords,
            CompositeProcessingRecordEntityRepository compositeProcessingRecords,
            InvoiceReceiptRecordEntityRepository invoiceReceiptRecords,
            ReceiptRecordEntityRepository receiptRecords,
            InvoiceRecordEntityRepository invoiceRecords,
            AcceptanceRecordEntityRepository acceptanceRecords,
            ReworkSettlementRecordEntityRepository reworkSettlementRecords,
            FinancePendingReworkCandidateEntityRepository financePendingReworkCandidates,
            PartnerShareRuleEntityRepository partnerShareRules,
            QualityInspectionEntityRepository qualityInspections,
            BatchInboundEntityRepository batchInbounds,
            BatchDeliveryRequestRecordEntityRepository batchDeliveryRequestRecords,
            DeliveryOrderEntityRepository deliveryOrders) {
        this.salesOrders = salesOrders;
        this.salesOrderItems = salesOrderItems;
        this.salesOrderColors = salesOrderColors;
        this.productionTasks = productionTasks;
        this.productionAssignments = productionAssignments;
        this.lossReviews = lossReviews;
        this.batchLots = batchLots;
        this.stockLedgerEntries = stockLedgerEntries;
        this.journalEntries = journalEntries;
        this.apVouchers = apVouchers;
        this.arInvoices = arInvoices;
        this.paymentRecords = paymentRecords;
        this.rawMaterialPurchaseRecords = rawMaterialPurchaseRecords;
        this.greigeFabricRecords = greigeFabricRecords;
        this.dyeingProcessingRecords = dyeingProcessingRecords;
        this.finishingProcessingRecords = finishingProcessingRecords;
        this.compositeProcessingRecords = compositeProcessingRecords;
        this.invoiceReceiptRecords = invoiceReceiptRecords;
        this.receiptRecords = receiptRecords;
        this.invoiceRecords = invoiceRecords;
        this.acceptanceRecords = acceptanceRecords;
        this.reworkSettlementRecords = reworkSettlementRecords;
        this.financePendingReworkCandidates = financePendingReworkCandidates;
        this.partnerShareRules = partnerShareRules;
        this.qualityInspections = qualityInspections;
        this.batchInbounds = batchInbounds;
        this.batchDeliveryRequestRecords = batchDeliveryRequestRecords;
        this.deliveryOrders = deliveryOrders;
    }

    @Override
    public void savePartnerShareRule(PartnerShareRule rule) {
        partnerShareRules.save(PartnerShareRuleEntity.fromDomain(rule));
    }

    @Override
    public List<PartnerShareRule> listPartnerShareRules() {
        return partnerShareRules.findAll().stream()
                .map(PartnerShareRuleEntity::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public void saveSalesOrder(SalesOrder salesOrder) {
        salesOrders.save(SalesOrderEntity.fromDomain(salesOrder));
        replaceSalesOrderItems(salesOrder);
    }

    private void replaceSalesOrderItems(SalesOrder salesOrder) {
        List<SalesOrderItemEntity> existingItems = salesOrderItems.findByOrderNoOrderBySortOrderAscIdAsc(salesOrder.orderNo());
        List<Long> existingItemIds = existingItems.stream().map(SalesOrderItemEntity::id).toList();
        if (!existingItemIds.isEmpty()) {
            salesOrderColors.deleteByItemIdIn(existingItemIds);
            salesOrderItems.deleteByOrderNo(salesOrder.orderNo());
        }
        int itemSort = 0;
        for (SalesOrder.Item item : salesOrder.items()) {
            SalesOrderItemEntity itemEntity = salesOrderItems.save(
                    SalesOrderItemEntity.fromDomain(salesOrder.orderNo(), item, itemSort++));
            int colorSort = 0;
            for (SalesOrder.Color color : item.colors()) {
                salesOrderColors.save(SalesOrderColorEntity.fromDomain(itemEntity.id(), color, colorSort++));
            }
        }
    }

    @Override
    public SalesOrder findSalesOrder(String orderNo) {
        return salesOrders.findById(orderNo)
                .map(entity -> entity.toDomain(loadSalesOrderItems(orderNo)))
                .orElse(null);
    }

    private List<SalesOrder.Item> loadSalesOrderItems(String orderNo) {
        List<SalesOrderItemEntity> itemEntities = salesOrderItems.findByOrderNoOrderBySortOrderAscIdAsc(orderNo);
        if (itemEntities.isEmpty()) {
            return List.of();
        }
        List<Long> itemIds = itemEntities.stream().map(SalesOrderItemEntity::id).toList();
        Map<Long, List<SalesOrder.Color>> colorsByItemId = salesOrderColors
                .findByItemIdInOrderBySortOrderAscIdAsc(itemIds)
                .stream()
                .collect(Collectors.groupingBy(
                        SalesOrderColorEntity::itemId,
                        Collectors.mapping(SalesOrderColorEntity::toDomain, Collectors.toList())));
        List<SalesOrder.Item> items = new ArrayList<>();
        for (SalesOrderItemEntity itemEntity : itemEntities) {
            List<SalesOrder.Color> colors = colorsByItemId.getOrDefault(itemEntity.id(), List.of());
            items.add(new SalesOrder.Item(
                    itemEntity.styleNo(),
                    itemEntity.fabricType(),
                    itemEntity.yarnSpec(),
                    itemEntity.process(),
                    itemEntity.productName(),
                    colors));
        }
        return items;
    }

    @Override
    public long countSalesOrders() {
        return salesOrders.count();
    }

    @Override
    public void saveProductionTask(ProductionTask task) {
        productionTasks.save(ProductionTaskEntity.fromDomain(task));
    }

    @Override
    public ProductionTask findProductionTask(String taskNo) {
        return productionTasks.findById(taskNo)
                .map(ProductionTaskEntity::toDomain)
                .orElse(null);
    }

    @Override
    public List<ProductionTask> listProductionTasks() {
        return productionTasks.findAll().stream()
                .map(ProductionTaskEntity::toDomain)
                .toList();
    }

    @Override
    public long countProductionTasks() {
        return productionTasks.count();
    }

    @Override
    public long countProcessReports() {
        return productionTasks.findAll().stream()
                .map(ProductionTaskEntity::toDomain)
                .mapToLong(task -> task.processReports().size())
                .sum();
    }

    @Override
    public long countProcessReworks() {
        return productionTasks.findAll().stream()
                .map(ProductionTaskEntity::toDomain)
                .mapToLong(task -> task.processReworks().size())
                .sum();
    }

    @Override
    public void saveProductionAssignment(ProductionAssignment assignment) {
        productionAssignments.save(ProductionAssignmentEntity.fromDomain(assignment));
    }

    @Override
    public long countProductionAssignments() {
        return productionAssignments.count();
    }

    @Override
    public void saveLossReview(LossReview review) {
        lossReviews.save(LossReviewEntity.fromDomain(review));
    }

    @Override
    public LossReview findLossReview(String reviewNo) {
        return lossReviews.findById(reviewNo)
                .map(LossReviewEntity::toDomain)
                .orElse(null);
    }

    @Override
    public LossReview findLatestLossReviewBySalesOrderNo(String salesOrderNo) {
        return lossReviews.findTopBySalesOrderNoOrderByReviewedAtDescReviewNoDesc(salesOrderNo)
                .map(LossReviewEntity::toDomain)
                .orElse(null);
    }

    @Override
    public long countLossReviews() {
        return lossReviews.count();
    }

    @Override
    public void saveBatchLot(BatchLot batchLot) {
        batchLots.save(BatchLotEntity.fromDomain(batchLot));
    }

    @Override
    public BatchLot findBatchLot(String batchNo) {
        return batchLots.findById(batchNo)
                .map(BatchLotEntity::toDomain)
                .orElse(null);
    }

    @Override
    public long countBatchLots() {
        return batchLots.count();
    }

    @Override
    public void appendStockLedgerEntry(StockLedgerEntry entry) {
        stockLedgerEntries.save(StockLedgerEntryEntity.fromDomain(entry));
    }

    @Override
    public BigDecimal sumBatchQty(String batchNo) {
        return DecimalSupport.two(stockLedgerEntries.sumQtyByBatchNo(batchNo));
    }

    @Override
    public BigDecimal sumItemQty(String itemCode, String warehouseCode) {
        return DecimalSupport.two(stockLedgerEntries.sumQtyByItemAndWarehouse(itemCode, warehouseCode));
    }

    @Override
    public long countStockLedgerEntries() {
        return stockLedgerEntries.count();
    }

    @Override
    public void saveJournalEntry(JournalEntry entry) {
        journalEntries.save(JournalEntryEntity.fromDomain(entry));
    }

    @Override
    public List<JournalEntry> listJournalEntries() {
        return journalEntries.findAll().stream()
                .map(JournalEntryEntity::toDomain)
                .toList();
    }

    @Override
    public long countJournalEntries() {
        return journalEntries.count();
    }

    @Override
    public void saveApVoucher(APVoucher voucher) {
        apVouchers.save(APVoucherEntity.fromDomain(voucher));
    }

    @Override
    public List<APVoucher> listApVouchers() {
        return apVouchers.findAll().stream()
                .map(APVoucherEntity::toDomain)
                .toList();
    }

    @Override
    public long countApVouchers() {
        return apVouchers.count();
    }

    @Override
    public void saveArInvoice(ARInvoice invoice) {
        arInvoices.save(ARInvoiceEntity.fromDomain(invoice));
    }

    @Override
    public List<ARInvoice> listArInvoices() {
        return arInvoices.findAll().stream()
                .map(ARInvoiceEntity::toDomain)
                .toList();
    }

    @Override
    public long countArInvoices() {
        return arInvoices.count();
    }

    @Override
    public void savePaymentRecord(PaymentRecord record) {
        paymentRecords.save(PaymentRecordEntity.fromDomain(record));
    }

    @Override
    public List<PaymentRecord> listPaymentRecords() {
        return paymentRecords.findAll().stream()
                .map(PaymentRecordEntity::toDomain)
                .toList();
    }

    @Override
    public void saveRawMaterialPurchaseRecord(RawMaterialPurchaseRecord record) {
        rawMaterialPurchaseRecords.save(RawMaterialPurchaseRecordEntity.fromDomain(record));
    }

    @Override
    public List<RawMaterialPurchaseRecord> listRawMaterialPurchaseRecords() {
        return rawMaterialPurchaseRecords.findAll().stream()
                .map(RawMaterialPurchaseRecordEntity::toDomain)
                .toList();
    }

    @Override
    public void saveGreigeFabricRecord(GreigeFabricRecord record) {
        greigeFabricRecords.save(GreigeFabricRecordEntity.fromDomain(record));
    }

    @Override
    public List<GreigeFabricRecord> listGreigeFabricRecords() {
        return greigeFabricRecords.findAll().stream()
                .map(GreigeFabricRecordEntity::toDomain)
                .toList();
    }

    @Override
    public void saveDyeingProcessingRecord(DyeingProcessingRecord record) {
        dyeingProcessingRecords.save(DyeingProcessingRecordEntity.fromDomain(record));
    }

    @Override
    public List<DyeingProcessingRecord> listDyeingProcessingRecords() {
        return dyeingProcessingRecords.findAll().stream()
                .map(DyeingProcessingRecordEntity::toDomain)
                .toList();
    }

    @Override
    public void saveFinishingProcessingRecord(FinishingProcessingRecord record) {
        finishingProcessingRecords.save(FinishingProcessingRecordEntity.fromDomain(record));
    }

    @Override
    public List<FinishingProcessingRecord> listFinishingProcessingRecords() {
        return finishingProcessingRecords.findAll().stream()
                .map(FinishingProcessingRecordEntity::toDomain)
                .toList();
    }

    @Override
    public void saveCompositeProcessingRecord(CompositeProcessingRecord record) {
        compositeProcessingRecords.save(CompositeProcessingRecordEntity.fromDomain(record));
    }

    @Override
    public List<CompositeProcessingRecord> listCompositeProcessingRecords() {
        return compositeProcessingRecords.findAll().stream()
                .map(CompositeProcessingRecordEntity::toDomain)
                .toList();
    }

    @Override
    public void saveInvoiceReceiptRecord(InvoiceReceiptRecord record) {
        invoiceReceiptRecords.save(InvoiceReceiptRecordEntity.fromDomain(record));
    }

    @Override
    public List<InvoiceReceiptRecord> listInvoiceReceiptRecords() {
        return invoiceReceiptRecords.findAll().stream()
                .map(InvoiceReceiptRecordEntity::toDomain)
                .toList();
    }

    @Override
    public void saveReceiptRecord(ReceiptRecord record) {
        receiptRecords.save(ReceiptRecordEntity.fromDomain(record));
    }

    @Override
    public List<ReceiptRecord> listReceiptRecords() {
        return receiptRecords.findAll().stream()
                .map(ReceiptRecordEntity::toDomain)
                .toList();
    }

    @Override
    public void saveInvoiceRecord(InvoiceRecord record) {
        invoiceRecords.save(InvoiceRecordEntity.fromDomain(record));
    }

    @Override
    public List<InvoiceRecord> listInvoiceRecords() {
        return invoiceRecords.findAll().stream()
                .map(InvoiceRecordEntity::toDomain)
                .toList();
    }

    @Override
    public void saveAcceptanceRecord(AcceptanceRecord record) {
        acceptanceRecords.save(AcceptanceRecordEntity.fromDomain(record));
    }

    @Override
    public List<AcceptanceRecord> listAcceptanceRecords() {
        return acceptanceRecords.findAll().stream()
                .map(AcceptanceRecordEntity::toDomain)
                .toList();
    }

    @Override
    public void saveReworkSettlementRecord(ReworkSettlementRecord record) {
        reworkSettlementRecords.save(ReworkSettlementRecordEntity.fromDomain(record));
    }

    @Override
    public List<ReworkSettlementRecord> listReworkSettlementRecords() {
        return reworkSettlementRecords.findAll().stream()
                .map(ReworkSettlementRecordEntity::toDomain)
                .toList();
    }

    @Override
    public void saveFinancePendingReworkCandidate(FinancePendingReworkCandidateEntity candidate) {
        financePendingReworkCandidates.save(candidate);
    }

    @Override
    public void deleteFinancePendingReworkCandidate(String reworkNo) {
        financePendingReworkCandidates.deleteById(reworkNo);
    }

    @Override
    public List<FinancePendingReworkCandidateEntity> listFinancePendingReworkCandidates() {
        return financePendingReworkCandidates.findAll();
    }

    @Override
    public void saveQualityInspection(QualityInspection inspection) {
        qualityInspections.save(QualityInspectionEntity.fromDomain(inspection));
    }

    @Override
    public QualityInspection findQualityInspection(String inspectionNo) {
        return qualityInspections.findById(inspectionNo)
                .map(QualityInspectionEntity::toDomain)
                .orElse(null);
    }

    @Override
    public QualityInspection findPendingQualityInspectionByTaskNo(String taskNo) {
        return qualityInspections.findByTaskNoAndStatus(taskNo, QualityInspection.Status.PENDING_INBOUND)
                .map(QualityInspectionEntity::toDomain)
                .orElse(null);
    }

    @Override
    public long countQualityInspections() {
        return qualityInspections.count();
    }

    @Override
    public void saveBatchInbound(BatchInbound inbound) {
        batchInbounds.save(BatchInboundEntity.fromDomain(inbound));
    }

    @Override
    public long countBatchInbounds() {
        return batchInbounds.count();
    }

    @Override
    public BatchDeliveryRequestRecord findBatchDeliveryRequestRecord(String requestNo) {
        return batchDeliveryRequestRecords.findById(requestNo)
                .map(BatchDeliveryRequestRecordEntity::toDomain)
                .orElse(null);
    }

    @Override
    public void saveBatchDeliveryRequestRecord(BatchDeliveryRequestRecord record) {
        batchDeliveryRequestRecords.save(BatchDeliveryRequestRecordEntity.fromDomain(record));
    }

    public DeliveryOrder findDeliveryOrder(String deliveryNo) {
        return deliveryOrders.findById(deliveryNo)
                .map(DeliveryOrderEntity::toDomain)
                .orElse(null);
    }

    @Override
    public long countDeliveryOrders() {
        return deliveryOrders.count();
    }

    @Override
    public void saveDeliveryOrder(DeliveryOrder deliveryOrder) {
        deliveryOrders.save(DeliveryOrderEntity.fromDomain(deliveryOrder));
    }
}
