package com.textile.erp.application;

import com.textile.erp.api.ApiException;
import com.textile.erp.domain.APVoucher;
import com.textile.erp.domain.AcceptanceRecord;
import com.textile.erp.domain.ARInvoice;
import com.textile.erp.domain.BatchInbound;
import com.textile.erp.domain.BatchLot;
import com.textile.erp.domain.CompositeProcessingRecord;
import com.textile.erp.domain.DeliveryAllocation;
import com.textile.erp.domain.DeliveryOrder;
import com.textile.erp.domain.DyeingProcessingRecord;
import com.textile.erp.domain.FinishingProcessingRecord;
import com.textile.erp.domain.ExpenseCategory;
import com.textile.erp.domain.FinishingSubProcess;
import com.textile.erp.domain.GreigeFabricRecord;
import com.textile.erp.domain.InvoiceRecord;
import com.textile.erp.domain.InvoiceReceiptRecord;
import com.textile.erp.domain.JournalEntry;
import com.textile.erp.domain.JournalLine;
import com.textile.erp.domain.LossReview;
import com.textile.erp.domain.OutsourceProcessReport;
import com.textile.erp.domain.PartnerShareRule;
import com.textile.erp.domain.PaymentRecord;
import com.textile.erp.domain.ProcessReworkRecord;
import com.textile.erp.domain.ProductionAssignment;
import com.textile.erp.domain.ProductionAssignmentIssueResult;
import com.textile.erp.domain.ProcessType;
import com.textile.erp.domain.ProfitShareStatement;
import com.textile.erp.domain.ProductionDemand;
import com.textile.erp.domain.ProductionPlanConfirmation;
import com.textile.erp.domain.QualityInspection;
import com.textile.erp.domain.ProductionTask;
import com.textile.erp.domain.RawMaterialPurchaseRecord;
import com.textile.erp.domain.ReconciliationStatus;
import com.textile.erp.domain.ReworkSettlementRecord;
import com.textile.erp.domain.ReceiptRecord;
import com.textile.erp.domain.SalesOrder;
import com.textile.erp.domain.StockLedgerEntry;
import com.textile.erp.infrastructure.persistence.FinancePendingReworkCandidateEntity;
import com.textile.erp.shared.DecimalSupport;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;

public class TextileErpFacade {

    private final TextileErpStore store;

    public TextileErpFacade() {
        this(new InMemoryTextileErpStore());
    }

    public TextileErpFacade(TextileErpStore store) {
        this.store = Objects.requireNonNull(store, "store");
    }

    public void definePartnerShareRule(String partnerName, BigDecimal ratio) {
        Objects.requireNonNull(partnerName, "partnerName");
        Objects.requireNonNull(ratio, "ratio");
        store.savePartnerShareRule(new PartnerShareRule(partnerName, ratio));
    }

    public void registerOpeningBatch(
            String itemCode,
            String warehouseCode,
            String batchNo,
            BigDecimal quantity,
            BigDecimal unitCost) {
        store.saveBatchLot(new BatchLot(batchNo, itemCode, warehouseCode, DecimalSupport.two(unitCost)));
        postStock(itemCode, warehouseCode, batchNo, quantity, unitCost, "OPENING_BALANCE", batchNo);
    }

    public SalesOrder createSalesOrder(
            String orderNo,
            String customerCode,
            String salesperson,
            List<SalesOrder.Item> items) {
        return createSalesOrder(orderNo, LocalDate.now(), customerCode, salesperson, null, null, null, "", items);
    }

    public SalesOrder createSalesOrder(
            String orderNo,
            LocalDate orderDate,
            String customerCode,
            String salesperson,
            LocalDate deliveryDueDate,
            List<SalesOrder.Item> items) {
        return createSalesOrder(orderNo, orderDate, customerCode, salesperson, deliveryDueDate, null, null, "", items);
    }

    public SalesOrder createSalesOrder(
            String orderNo,
            LocalDate orderDate,
            String customerCode,
            String salesperson,
            LocalDate deliveryDueDate,
            String remark,
            List<SalesOrder.Item> items) {
        return createSalesOrder(orderNo, orderDate, customerCode, salesperson, deliveryDueDate, null, null, remark, items);
    }

    public SalesOrder createSalesOrder(
            String orderNo,
            LocalDate orderDate,
            String customerCode,
            String salesperson,
            LocalDate deliveryDueDate,
            BigDecimal orderWeightKg,
            BigDecimal orderAmount,
            String remark,
            List<SalesOrder.Item> items) {
        SalesOrder salesOrder = new SalesOrder(
                orderNo,
                orderDate,
                customerCode,
                salesperson,
                deliveryDueDate,
                orderWeightKg,
                orderAmount,
                remark,
                items);
        store.saveSalesOrder(salesOrder);
        return salesOrder;
    }

    public SalesOrder confirmPlanning(String orderNo, String plannedBy, String planningNote) {
        SalesOrder salesOrder = getSalesOrder(orderNo);
        ensureSalesOrderPlannable(salesOrder);
        ensureSalesOrderHasShortage(salesOrder);
        salesOrder.markPlanned(plannedBy, planningNote, LocalDateTime.now());
        store.saveSalesOrder(salesOrder);
        return salesOrder;
    }

    public ProductionPlanConfirmation confirmSalesOrder(String orderNo, BigDecimal lossRate, String merchandiser) {
        SalesOrder salesOrder = getSalesOrder(orderNo);
        ensureSalesOrderReadyForAssignment(salesOrder);
        salesOrder.confirm();
        store.saveSalesOrder(salesOrder);

        List<ProductionDemand> demands = buildProductionDemands(salesOrder);
        List<ProductionTask> tasks = new ArrayList<>();
        long taskSequence = store.countProductionTasks() + 1;

        for (ProductionDemand demand : demands) {
            BigDecimal shortageQty = demand.shortageQty();
            if (shortageQty.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal plannedInputQty = DecimalSupport.two(shortageQty.multiply(BigDecimal.ONE.add(lossRate)));
                ProductionTask task = new ProductionTask(
                        "PT-%03d".formatted(taskSequence++),
                        orderNo,
                        demand.itemCode(),
                        merchandiser,
                        shortageQty,
                        lossRate,
                        plannedInputQty);
                store.saveProductionTask(task);
                tasks.add(task);
            }
        }

        return new ProductionPlanConfirmation(List.copyOf(demands), List.copyOf(tasks));
    }

    public LossReview createLossReview(String orderNo, BigDecimal lossRate, String reviewedBy, String note) {
        SalesOrder salesOrder = getSalesOrder(orderNo);
        ensureSalesOrderReadyForAssignment(salesOrder);
        ensureSalesOrderHasShortage(salesOrder);
        LossReview review = new LossReview(
                nextLossReviewNo(),
                orderNo,
                reviewedBy,
                DecimalSupport.two(lossRate),
                sumShortageQty(buildProductionDemands(salesOrder)),
                note,
                LocalDateTime.now());
        store.saveLossReview(review);
        return review;
    }

    public ProductionAssignmentIssueResult createProductionAssignment(
            String orderNo,
            String lossReviewNo,
            String instructionSheetNo,
            String embryoDetailNo,
            String issuedBy,
            BigDecimal lossRate,
            String merchandiser,
            String note) {
        BigDecimal effectiveLossRate = resolveAssignmentLossRate(orderNo, lossReviewNo, lossRate);
        ProductionPlanConfirmation confirmation = confirmSalesOrder(orderNo, effectiveLossRate, merchandiser);
        ProductionAssignment assignment = new ProductionAssignment(
                nextProductionAssignmentNo(),
                orderNo,
                normalizeOptionalText(lossReviewNo),
                instructionSheetNo,
                embryoDetailNo,
                issuedBy,
                merchandiser,
                effectiveLossRate,
                sumShortageQty(confirmation.demands()),
                sumPlannedInputQty(confirmation.tasks()),
                note,
                LocalDateTime.now());
        store.saveProductionAssignment(assignment);
        return new ProductionAssignmentIssueResult(assignment, confirmation.demands(), confirmation.tasks());
    }

    public void reportProcess(
            String taskNo,
            ProcessType processType,
            FinishingSubProcess finishingSubProcess,
            String outsourceFactory,
            String batchNo,
            BigDecimal inputQty,
            BigDecimal outputQty,
            BigDecimal processingFee,
            String note) {
        ProductionTask task = getTask(taskNo);
        validateProcessReport(processType, finishingSubProcess);
        task.addProcessReport(new OutsourceProcessReport(
                nextReportNo(),
                processType,
                processType == ProcessType.FINISHING ? finishingSubProcess : null,
                outsourceFactory,
                batchNo,
                DecimalSupport.two(inputQty),
                DecimalSupport.two(outputQty),
                DecimalSupport.two(processingFee),
                ReconciliationStatus.PENDING,
                note,
                LocalDateTime.now()));
        store.saveProductionTask(task);
    }

    public ProductionTask loadProductionTask(String taskNo) {
        return getTask(taskNo);
    }

    public OutsourceProcessReport updateProcessReportReconciliationStatus(
            String taskNo,
            String reportNo,
            ReconciliationStatus reconciliationStatus) {
        ProductionTask task = getTask(taskNo);
        OutsourceProcessReport updatedReport =
                task.updateProcessReportReconciliationStatus(reportNo, reconciliationStatus);
        store.saveProductionTask(task);
        return updatedReport;
    }

    public ProcessReworkRecord createProcessRework(
            String taskNo,
            String reportNo,
            BigDecimal reworkQty,
            String initiatedBy,
            String note) {
        ProductionTask task = getTask(taskNo);
        ProcessReworkRecord reworkRecord = task.createProcessRework(
                nextProcessReworkNo(),
                reportNo,
                reworkQty,
                initiatedBy,
                note,
                LocalDateTime.now());
        store.saveProductionTask(task);
        return reworkRecord;
    }

    public ProcessReworkRecord returnProcessRework(
            String taskNo,
            String reworkNo,
            String returnedBy) {
        ProductionTask task = getTask(taskNo);
        ProcessReworkRecord reworkRecord = task.markProcessReworkReturned(
                reworkNo,
                returnedBy,
                LocalDateTime.now());
        store.saveProductionTask(task);
        FinancePendingReworkCandidateEntity candidate = buildFinancePendingReworkCandidate(task, reworkRecord);
        if (candidate != null) {
            store.saveFinancePendingReworkCandidate(candidate);
        }
        return reworkRecord;
    }

    public APVoucher approveExpense(
            String taskNo,
            ExpenseCategory category,
            String vendorName,
            BigDecimal amount,
            String note) {
        getTask(taskNo);
        APVoucher voucher = new APVoucher(
                nextApNo(),
                taskNo,
                category,
                vendorName,
                LocalDate.now(),
                DecimalSupport.two(amount),
                note);
        store.saveApVoucher(voucher);
        store.saveJournalEntry(new JournalEntry(
                nextJournalNo(),
                voucher.accountingDate(),
                "AP_VOUCHER",
                voucher.voucherNo(),
                List.of(
                        new JournalLine(expenseAccountOf(category), voucher.amount(), DecimalSupport.zero(), note),
                        new JournalLine("2202-应付账款", DecimalSupport.zero(), voucher.amount(), vendorName))));
        return voucher;
    }

    public APVoucher saveLegacyApVoucher(APVoucher voucher) {
        store.saveApVoucher(voucher);
        store.saveJournalEntry(new JournalEntry(
                nextJournalNo(),
                voucher.accountingDate(),
                "AP_VOUCHER",
                voucher.voucherNo(),
                List.of(
                        new JournalLine(expenseAccountOf(voucher.category()), voucher.amount(), DecimalSupport.zero(), voucher.note()),
                        new JournalLine("2202-应付账款", DecimalSupport.zero(), voucher.amount(), voucher.vendorName()))));
        return voucher;
    }

    public PaymentRecord recordPayment(
            String paymentNo,
            String vendorName,
            String relatedVoucherNo,
            LocalDate paymentDate,
            BigDecimal amount,
            String note) {
        validatePaymentAmountWithinVoucherBalance(relatedVoucherNo, amount);
        String resolvedPaymentNo = paymentNo == null || paymentNo.isBlank()
                ? nextPaymentNo()
                : paymentNo.trim();
        PaymentRecord record = new PaymentRecord(
                resolvedPaymentNo,
                vendorName,
                relatedVoucherNo,
                paymentDate,
                DecimalSupport.two(amount),
                note);
        store.savePaymentRecord(record);
        store.saveJournalEntry(new JournalEntry(
                nextJournalNo(),
                paymentDate,
                "PAYMENT_RECORD",
                resolvedPaymentNo,
                List.of(
                        new JournalLine("2202-应付账款", record.amount(), DecimalSupport.zero(), vendorName),
                new JournalLine("1002-银行存款", DecimalSupport.zero(), record.amount(), note))));
        return record;
    }

    public RawMaterialPurchaseRecord recordRawMaterialPurchase(
            String purchaseNo,
            LocalDate purchaseDate,
            String supplierName,
            String specification,
            int quantityPieces,
            BigDecimal weightKg,
            BigDecimal unitPrice,
            BigDecimal amount,
            String orderNo,
            String note) {
        RawMaterialPurchaseRecord record = new RawMaterialPurchaseRecord(
                purchaseNo,
                purchaseDate,
                supplierName,
                specification,
                quantityPieces,
                DecimalSupport.two(weightKg),
                DecimalSupport.two(unitPrice),
                DecimalSupport.two(amount),
                orderNo,
                note);
        store.saveRawMaterialPurchaseRecord(record);
        return record;
    }

    public GreigeFabricRecord recordGreigeFabric(
            String recordNo,
            LocalDate recordDate,
            String vendorName,
            String specification,
            int packageCount,
            BigDecimal weightKg,
            BigDecimal unitPrice,
            BigDecimal amount,
            String orderNo,
            String note) {
        GreigeFabricRecord record = new GreigeFabricRecord(
                recordNo,
                recordDate,
                vendorName,
                specification,
                packageCount,
                DecimalSupport.two(weightKg),
                DecimalSupport.two(unitPrice),
                DecimalSupport.two(amount),
                orderNo,
                note);
        store.saveGreigeFabricRecord(record);
        return record;
    }

    public DyeingProcessingRecord recordDyeingProcessing(
            String recordNo,
            LocalDate recordDate,
            String vendorName,
            String fabricName,
            String colorWithStyleNo,
            int packageCount,
            BigDecimal weightKg,
            BigDecimal unitPrice,
            BigDecimal amount,
            String orderNo,
            String note) {
        DyeingProcessingRecord record = new DyeingProcessingRecord(
                recordNo,
                recordDate,
                vendorName,
                fabricName,
                colorWithStyleNo,
                packageCount,
                DecimalSupport.two(weightKg),
                DecimalSupport.two(unitPrice),
                DecimalSupport.two(amount),
                orderNo,
                note);
        store.saveDyeingProcessingRecord(record);
        return record;
    }

    public FinishingProcessingRecord recordFinishingProcessing(
            String recordNo,
            LocalDate recordDate,
            String vendorName,
            String specification,
            String colorComposition,
            int quantityPieces,
            BigDecimal weightKg,
            BigDecimal unitPrice,
            BigDecimal amount,
            String orderNo,
            String note) {
        FinishingProcessingRecord record = new FinishingProcessingRecord(
                recordNo,
                recordDate,
                vendorName,
                specification,
                colorComposition,
                quantityPieces,
                DecimalSupport.two(weightKg),
                unitPrice == null ? null : unitPrice.stripTrailingZeros().scale() < 0
                        ? unitPrice.setScale(0)
                        : unitPrice.stripTrailingZeros(),
                DecimalSupport.two(amount),
                orderNo,
                note);
        store.saveFinishingProcessingRecord(record);
        return record;
    }

    public CompositeProcessingRecord recordCompositeProcessing(
            String recordNo,
            LocalDate recordDate,
            String vendorName,
            String specification,
            String compositeMethod,
            BigDecimal quantity,
            String unit,
            BigDecimal unitPrice,
            BigDecimal amount,
            String orderNo,
            String note) {
        CompositeProcessingRecord record = new CompositeProcessingRecord(
                recordNo,
                recordDate,
                vendorName,
                specification,
                compositeMethod,
                DecimalSupport.two(quantity),
                unit,
                DecimalSupport.three(unitPrice),
                DecimalSupport.two(amount),
                orderNo,
                note);
        store.saveCompositeProcessingRecord(record);
        return record;
    }

    public InvoiceReceiptRecord recordInvoiceReceipt(
            String receiptNo,
            String vendorName,
            String relatedVoucherNo,
            LocalDate receiptDate,
            BigDecimal amount,
            String note) {
        validateInvoiceReceiptAmountWithinVoucherBalance(relatedVoucherNo, amount);
        String resolvedReceiptNo = receiptNo == null || receiptNo.isBlank()
                ? nextInvoiceReceiptNo()
                : receiptNo.trim();
        InvoiceReceiptRecord record = new InvoiceReceiptRecord(
                resolvedReceiptNo,
                vendorName,
                relatedVoucherNo,
                receiptDate,
                DecimalSupport.two(amount),
                note);
        store.saveInvoiceReceiptRecord(record);
        return record;
    }

    public ReceiptRecord recordReceipt(
            String receiptNo,
            String customerCode,
            String relatedInvoiceNo,
            LocalDate receiptDate,
            BigDecimal amount,
            String note) {
        validateReceivableAmountWithinInvoiceBalance(relatedInvoiceNo, amount, "收款金额");
        String resolvedReceiptNo = receiptNo == null || receiptNo.isBlank()
                ? nextReceiptNo()
                : receiptNo.trim();
        ReceiptRecord record = new ReceiptRecord(
                resolvedReceiptNo,
                customerCode,
                relatedInvoiceNo,
                receiptDate,
                DecimalSupport.two(amount),
                note);
        store.saveReceiptRecord(record);
        store.saveJournalEntry(new JournalEntry(
                nextJournalNo(),
                receiptDate,
                "RECEIPT_RECORD",
                resolvedReceiptNo,
                List.of(
                        new JournalLine("1002-银行存款", record.amount(), DecimalSupport.zero(), customerCode),
                        new JournalLine("1122-应收账款", DecimalSupport.zero(), record.amount(), note))));
        return record;
    }

    public InvoiceRecord recordInvoice(
            String invoiceNo,
            String salesOrderNo,
            String customerCode,
            LocalDate invoiceDate,
            BigDecimal amount,
            String note) {
        SalesOrder salesOrder = getSalesOrder(salesOrderNo);
        validateInvoiceAmountWithinSalesOrderBalance(salesOrder, amount);
        String resolvedInvoiceNo = invoiceNo == null || invoiceNo.isBlank()
                ? nextInvoiceNo()
                : invoiceNo.trim();
        InvoiceRecord record = new InvoiceRecord(
                resolvedInvoiceNo,
                salesOrderNo,
                customerCode,
                invoiceDate,
                DecimalSupport.two(amount),
                note);
        store.saveInvoiceRecord(record);
        return record;
    }

    public AcceptanceRecord recordAcceptance(
            String acceptanceNo,
            String customerCode,
            String relatedInvoiceNo,
            LocalDate acceptanceDate,
            LocalDate dueDate,
            BigDecimal amount,
            String note) {
        validateReceivableAmountWithinInvoiceBalance(relatedInvoiceNo, amount, "承兑金额");
        String resolvedAcceptanceNo = acceptanceNo == null || acceptanceNo.isBlank()
                ? nextAcceptanceNo()
                : acceptanceNo.trim();
        AcceptanceRecord record = new AcceptanceRecord(
                resolvedAcceptanceNo,
                customerCode,
                relatedInvoiceNo,
                acceptanceDate,
                dueDate,
                DecimalSupport.two(amount),
                note);
        store.saveAcceptanceRecord(record);
        store.saveJournalEntry(new JournalEntry(
                nextJournalNo(),
                acceptanceDate,
                "ACCEPTANCE_RECORD",
                resolvedAcceptanceNo,
                List.of(
                        new JournalLine("1123-应收票据", record.amount(), DecimalSupport.zero(), customerCode),
                        new JournalLine("1122-应收账款", DecimalSupport.zero(), record.amount(), note))));
        return record;
    }

    public ReworkSettlementRecord recordReworkSettlement(
            String settlementNo,
            String reworkNo,
            LocalDate settlementDate,
            String settledBy,
            String note) {
        String effectiveSettlementNo = normalizeOptionalText(settlementNo).isBlank()
                ? nextReworkSettlementNo()
                : normalizeOptionalText(settlementNo);
        if (store.listReworkSettlementRecords().stream()
                .anyMatch(record -> record.settlementNo().equals(effectiveSettlementNo))) {
            throw new IllegalArgumentException("返工核销单号已存在: " + effectiveSettlementNo);
        }
        if (store.listReworkSettlementRecords().stream()
                .anyMatch(record -> record.reworkNo().equals(reworkNo))) {
            throw new IllegalArgumentException("返工记录已完成财务核销: " + reworkNo);
        }

        for (ProductionTask task : store.listProductionTasks()) {
            ProcessReworkRecord rework = task.processReworks().stream()
                    .filter(candidate -> candidate.reworkNo().equals(reworkNo))
                    .findFirst()
                    .orElse(null);
            if (rework == null) {
                continue;
            }
            if (rework.status() != ProcessReworkRecord.Status.RETURNED) {
                throw new IllegalArgumentException("返工记录尚未回厂，不能进行财务核销: " + reworkNo);
            }

            OutsourceProcessReport report = task.processReports().stream()
                    .filter(candidate -> candidate.reportNo().equals(rework.reportNo()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("返工对应工序不存在: " + reworkNo));

            if (report.outputQty().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("返工对应工序产出数量必须大于 0");
            }

            BigDecimal proportionalFee = DecimalSupport.two(
                    report.processingFee()
                            .multiply(rework.reworkQty())
                            .divide(report.outputQty(), 2, java.math.RoundingMode.HALF_UP));

            ReworkSettlementRecord record = new ReworkSettlementRecord(
                    effectiveSettlementNo,
                    reworkNo,
                    task.taskNo(),
                    report.reportNo(),
                    report.processType(),
                    report.finishingSubProcess(),
                    report.outsourceFactory(),
                    report.batchNo(),
                    rework.reworkQty(),
                    proportionalFee,
                    settlementDate,
                    settledBy,
                    note);
            store.saveReworkSettlementRecord(record);
            task.updateProcessReportReconciliationStatus(
                    report.reportNo(),
                    resolveReconciliationStatusAfterSettlement(task, report.reportNo()));
            store.saveProductionTask(task);
            store.deleteFinancePendingReworkCandidate(reworkNo);
            return record;
        }

        throw new IllegalArgumentException("返工记录不存在: " + reworkNo);
    }

    public QualityInspection createQualityInspection(
            String taskNo,
            String warehouseCode,
            BigDecimal receivedQty,
            BigDecimal passedQty,
            BigDecimal failedQty,
            String inspectedBy) {
        ProductionTask task = getTask(taskNo);
        ensureTaskReadyForInspection(task);
        validateInspectionQty(receivedQty, passedQty, failedQty);

        QualityInspection existingInspection = store.findPendingQualityInspectionByTaskNo(taskNo);
        if (existingInspection != null) {
            throw new IllegalArgumentException("当前任务已有待入库质检记录");
        }

        QualityInspection inspection = new QualityInspection(
                nextQualityInspectionNo(),
                taskNo,
                warehouseCode,
                task.itemCode(),
                LocalDate.now(),
                DecimalSupport.two(receivedQty),
                DecimalSupport.two(passedQty),
                DecimalSupport.two(failedQty),
                inspectedBy == null ? "" : inspectedBy.trim(),
                QualityInspection.Status.PENDING_INBOUND);
        store.saveQualityInspection(inspection);
        return inspection;
    }

    public BatchInbound receiveInboundFromInspection(
            String inspectionNo,
            String batchNo,
            BigDecimal unitCost) {
        QualityInspection inspection = getQualityInspection(inspectionNo);
        if (inspection.status() != QualityInspection.Status.PENDING_INBOUND) {
            throw new IllegalArgumentException("质检记录已完成入库");
        }

        ProductionTask task = getTask(inspection.taskNo());
        BatchInbound inbound = new BatchInbound(
                nextInboundNo(),
                inspection.inspectionNo(),
                inspection.taskNo(),
                inspection.warehouseCode(),
                batchNo,
                inspection.itemCode(),
                LocalDate.now(),
                inspection.receivedQty(),
                inspection.passedQty(),
                inspection.failedQty(),
                DecimalSupport.two(unitCost));

        store.saveBatchInbound(inbound);
        store.saveBatchLot(new BatchLot(batchNo, inspection.itemCode(), inspection.warehouseCode(), DecimalSupport.two(unitCost)));
        postStock(
                inspection.itemCode(),
                inspection.warehouseCode(),
                batchNo,
                inspection.passedQty(),
                unitCost,
                "BATCH_INBOUND",
                inbound.inboundNo());

        task.complete();
        store.saveProductionTask(task);
        store.saveQualityInspection(inspection.markInbounded());

        BigDecimal inventoryAmount = DecimalSupport.two(inspection.passedQty().multiply(unitCost));
        store.saveJournalEntry(new JournalEntry(
                nextJournalNo(),
                inbound.inboundDate(),
                "BATCH_INBOUND",
                inbound.inboundNo(),
                List.of(
                        new JournalLine("1401-库存商品", inventoryAmount, DecimalSupport.zero(), "缸号入库"),
                        new JournalLine("1405-委外在制", DecimalSupport.zero(), inventoryAmount, "委外转库存"))));
        return inbound;
    }

    public BatchInbound receiveAndInspect(
            String taskNo,
            String warehouseCode,
            String batchNo,
            BigDecimal receivedQty,
            BigDecimal passedQty,
            BigDecimal failedQty,
            BigDecimal unitCost) {
        return receiveAndInspect(taskNo, warehouseCode, batchNo, receivedQty, passedQty, failedQty, unitCost, "");
    }

    public BatchInbound receiveAndInspect(
            String taskNo,
            String warehouseCode,
            String batchNo,
            BigDecimal receivedQty,
            BigDecimal passedQty,
            BigDecimal failedQty,
            BigDecimal unitCost,
            String inspectedBy) {
        QualityInspection inspection = createQualityInspection(
                taskNo,
                warehouseCode,
                receivedQty,
                passedQty,
                failedQty,
                inspectedBy);
        return receiveInboundFromInspection(inspection.inspectionNo(), batchNo, unitCost);
    }

    public DeliveryOrder createDeliveryOrder(
            String deliveryNo,
            String salesOrderNo,
            String itemCode,
            List<DeliveryAllocation> allocations) {
        return createDeliveryOrders(List.of(
                new DeliveryOrderCreation(deliveryNo, salesOrderNo, itemCode, allocations)))
                .get(0);
    }

    public List<DeliveryOrder> createDeliveryOrders(List<DeliveryOrderCreation> deliveries) {
        return createDeliveryOrders("", deliveries);
    }

    public List<DeliveryOrder> createDeliveryOrders(String requestNo, List<DeliveryOrderCreation> deliveries) {
        if (deliveries == null || deliveries.isEmpty()) {
            throw new IllegalArgumentException("发货明细不能为空");
        }

        String normalizedRequestNo = normalizeOptionalText(requestNo);
        String payloadFingerprint = buildBatchDeliveryPayloadFingerprint(deliveries);
        if (!normalizedRequestNo.isBlank()) {
            BatchDeliveryRequestRecord existingRecord = store.findBatchDeliveryRequestRecord(normalizedRequestNo);
            if (existingRecord != null) {
                if (!existingRecord.payloadFingerprint().equals(payloadFingerprint)) {
                    throw new IllegalArgumentException("同一批量请求号不能重复提交不同发货内容");
                }
                return existingRecord.deliveryNos().stream()
                        .map(deliveryNo -> {
                            DeliveryOrder deliveryOrder = store.findDeliveryOrder(deliveryNo);
                            if (deliveryOrder == null) {
                                throw new IllegalStateException("批量发货幂等记录缺少发货单: " + deliveryNo);
                            }
                            return deliveryOrder;
                        })
                        .toList();
            }
        }

        AtomicLong nextAutoSequence = new AtomicLong(store.countDeliveryOrders() + 1);
        Set<String> reservedDeliveryNos = new LinkedHashSet<>();
        List<DeliveryOrder> createdOrders = new ArrayList<>();
        for (DeliveryOrderCreation delivery : deliveries) {
            String effectiveDeliveryNo = resolveDeliveryOrderNo(
                    delivery.deliveryNo(),
                    reservedDeliveryNos,
                    nextAutoSequence);
            createdOrders.add(createDeliveryOrderInternal(
                    effectiveDeliveryNo,
                    delivery.salesOrderNo(),
                    delivery.itemCode(),
                    delivery.allocations()));
        }
        if (!normalizedRequestNo.isBlank()) {
            store.saveBatchDeliveryRequestRecord(new BatchDeliveryRequestRecord(
                    normalizedRequestNo,
                    payloadFingerprint,
                    createdOrders.stream()
                            .map(DeliveryOrder::deliveryNo)
                            .toList()));
        }
        return List.copyOf(createdOrders);
    }

    private String buildBatchDeliveryPayloadFingerprint(List<DeliveryOrderCreation> deliveries) {
        String canonicalPayload = deliveries.stream()
                .map(delivery -> delivery.deliveryNo() + "|"
                        + delivery.salesOrderNo() + "|"
                        + delivery.itemCode() + "|"
                        + delivery.allocations().stream()
                                .map(allocation -> allocation.batchNo() + ":" + allocation.quantity().toPlainString())
                                .collect(Collectors.joining(",")))
                .collect(Collectors.joining(";"));
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(canonicalPayload.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            for (byte value : hash) {
                builder.append(String.format("%02x", value));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 not available", exception);
        }
    }


    private DeliveryOrder createDeliveryOrderInternal(
            String deliveryNo,
            String salesOrderNo,
            String itemCode,
            List<DeliveryAllocation> allocations) {
        SalesOrder salesOrder = getSalesOrder(salesOrderNo);
        if (!isDeliverable(salesOrder)) {
            throw new IllegalArgumentException("销售订单未进入可发货状态");
        }
        SalesOrder.Color color = salesOrder.items().stream()
                .flatMap(item -> item.colors().stream())
                .filter(candidate -> candidate.itemCode().equals(itemCode))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("销售订单缺少物料 " + itemCode));
        BigDecimal deliveredQty = DecimalSupport.two(salesOrder.deliveredQuantities()
                .getOrDefault(itemCode, DecimalSupport.zero()));
        BigDecimal pendingQty = DecimalSupport.two(color.orderedQty().subtract(deliveredQty));
        BigDecimal requestedQty = allocations.stream()
                .map(DeliveryAllocation::quantity)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
        if (requestedQty.compareTo(pendingQty) > 0) {
            throw new IllegalArgumentException("本次发货数量不能超过订单待发数量");
        }

        BigDecimal shippedQty = DecimalSupport.zero();
        BigDecimal totalCost = DecimalSupport.zero();
        for (DeliveryAllocation allocation : allocations) {
            BatchLot batchLot = store.findBatchLot(allocation.batchNo());
            if (batchLot == null) {
                throw new IllegalArgumentException("缸号不存在: " + allocation.batchNo());
            }
            if (!itemCode.equals(batchLot.itemCode())) {
                throw new IllegalArgumentException("缸号物料与销售订单不一致: " + allocation.batchNo());
            }

            BigDecimal availableQty = getBatchAvailableQty(allocation.batchNo());
            BigDecimal deliverableQty = getBatchDeliverableQty(allocation.batchNo());
            if (deliverableQty.compareTo(allocation.quantity()) < 0) {
                if (availableQty.compareTo(allocation.quantity()) >= 0) {
                    throw new IllegalArgumentException("缸号可发数量不足，存在返工占用: " + allocation.batchNo());
                }
                throw new IllegalArgumentException("缸号库存不足: " + allocation.batchNo());
            }

            postStock(
                    batchLot.itemCode(),
                    batchLot.warehouseCode(),
                    batchLot.batchNo(),
                    allocation.quantity().negate(),
                    batchLot.unitCost(),
                    "DELIVERY_ORDER",
                    deliveryNo);
            shippedQty = DecimalSupport.two(shippedQty.add(allocation.quantity()));
            totalCost = DecimalSupport.two(totalCost.add(allocation.quantity().multiply(batchLot.unitCost())));
        }

        BigDecimal totalRevenue = DecimalSupport.two(shippedQty.multiply(color.unitPrice()));
        salesOrder.registerDelivery(itemCode, shippedQty, LocalDate.now());
        store.saveSalesOrder(salesOrder);

        DeliveryOrder.Status status = shippedQty.compareTo(pendingQty) >= 0
                ? DeliveryOrder.Status.COMPLETED
                : DeliveryOrder.Status.PARTIALLY_SHIPPED;
        DeliveryOrder deliveryOrder = new DeliveryOrder(
                deliveryNo,
                salesOrderNo,
                itemCode,
                LocalDate.now(),
                List.copyOf(allocations),
                shippedQty,
                totalRevenue,
                totalCost,
                status);
        store.saveDeliveryOrder(deliveryOrder);

        ARInvoice arInvoice = new ARInvoice(nextArNo(), salesOrderNo, salesOrder.customerCode(), LocalDate.now(), totalRevenue);
        store.saveArInvoice(arInvoice);
        store.saveJournalEntry(new JournalEntry(
                nextJournalNo(),
                LocalDate.now(),
                "DELIVERY_ORDER",
                deliveryNo,
                List.of(
                        new JournalLine("1122-应收账款", totalRevenue, DecimalSupport.zero(), "发货确认"),
                        new JournalLine("6001-主营业务收入", DecimalSupport.zero(), totalRevenue, "销售收入"),
                        new JournalLine("6401-主营业务成本", totalCost, DecimalSupport.zero(), "结转成本"),
                        new JournalLine("1401-库存商品", DecimalSupport.zero(), totalCost, "出库结转"))));
        return deliveryOrder;
    }

    private String resolveDeliveryOrderNo(
            String requestedDeliveryNo,
            Set<String> reservedDeliveryNos,
            AtomicLong nextAutoSequence) {
        String normalizedDeliveryNo = normalizeOptionalText(requestedDeliveryNo);
        if (!normalizedDeliveryNo.isBlank()) {
            if (reservedDeliveryNos.contains(normalizedDeliveryNo)) {
                throw new IllegalArgumentException("发货单号重复: " + normalizedDeliveryNo);
            }
            if (store.findDeliveryOrder(normalizedDeliveryNo) != null) {
                throw new IllegalArgumentException("发货单号已存在: " + normalizedDeliveryNo);
            }
            reservedDeliveryNos.add(normalizedDeliveryNo);
            return normalizedDeliveryNo;
        }

        while (true) {
            String candidate = "DO-%03d".formatted(nextAutoSequence.getAndIncrement());
            if (reservedDeliveryNos.contains(candidate)) {
                continue;
            }
            if (store.findDeliveryOrder(candidate) != null) {
                continue;
            }
            reservedDeliveryNos.add(candidate);
            return candidate;
        }
    }

    public ProfitShareStatement generateProfitShareStatement(String period) {
        BigDecimal totalRevenue = store.listArInvoices().stream()
                .filter(invoice -> period.equals(String.valueOf(invoice.invoiceDate().getYear())))
                .map(ARInvoice::amount)
                .reduce(DecimalSupport.zero(), BigDecimal::add);

        BigDecimal totalCost = store.listJournalEntries().stream()
                .filter(entry -> "DELIVERY_ORDER".equals(entry.sourceType())
                        && period.equals(String.valueOf(entry.accountingDate().getYear())))
                .flatMap(entry -> entry.lines().stream())
                .filter(line -> "6401-主营业务成本".equals(line.accountCode()))
                .map(JournalLine::debit)
                .reduce(DecimalSupport.zero(), BigDecimal::add);

        BigDecimal totalExpense = store.listApVouchers().stream()
                .filter(voucher -> period.equals(String.valueOf(voucher.accountingDate().getYear())))
                .map(APVoucher::amount)
                .reduce(DecimalSupport.zero(), BigDecimal::add);

        BigDecimal netProfit = DecimalSupport.two(totalRevenue.subtract(totalCost).subtract(totalExpense));
        Map<String, BigDecimal> shares = new LinkedHashMap<>();
        for (PartnerShareRule shareRule : store.listPartnerShareRules()) {
            shares.put(shareRule.partnerName(), DecimalSupport.two(netProfit.multiply(shareRule.ratio())));
        }

        return new ProfitShareStatement(
                period,
                DecimalSupport.two(totalRevenue),
                DecimalSupport.two(totalCost),
                DecimalSupport.two(totalExpense),
                netProfit,
                Map.copyOf(shares));
    }

    public BigDecimal getBatchAvailableQty(String batchNo) {
        return DecimalSupport.two(store.sumBatchQty(batchNo));
    }

    public BigDecimal getBatchPendingReworkQty(String batchNo) {
        return store.listProductionTasks().stream()
                .flatMap(task -> task.processReports().stream()
                        .filter(report -> report.batchNo().equals(batchNo))
                        .filter(report -> report.reconciliationStatus() != ReconciliationStatus.RECONCILED)
                        .map(report -> task.reworkedQtyOf(
                                report.reportNo(),
                                rework -> isDeliveryBlockingRework(rework))))
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
    }

    public BigDecimal getBatchDeliverableQty(String batchNo) {
        BigDecimal availableQty = getBatchAvailableQty(batchNo);
        BigDecimal pendingReworkQty = getBatchPendingReworkQty(batchNo);
        BigDecimal deliverableQty = DecimalSupport.two(availableQty.subtract(pendingReworkQty));
        return deliverableQty.compareTo(BigDecimal.ZERO) < 0 ? DecimalSupport.zero() : deliverableQty;
    }

    public String getBatchDeliveryLockReason(String batchNo) {
        if (getBatchPendingReworkQty(batchNo).compareTo(BigDecimal.ZERO) <= 0) {
            return "NONE";
        }

        boolean pendingReconciliationAfterRework = false;
        for (ProductionTask task : store.listProductionTasks()) {
            for (OutsourceProcessReport report : task.processReports()) {
                if (!batchNo.equals(report.batchNo())) {
                    continue;
                }
                if (report.reconciliationStatus() == ReconciliationStatus.RECONCILED) {
                    continue;
                }

                boolean hasInProgressRework = task.processReworks().stream()
                        .filter(rework -> rework.reportNo().equals(report.reportNo()))
                        .anyMatch(rework -> rework.status() == ProcessReworkRecord.Status.IN_PROGRESS);
                if (hasInProgressRework) {
                    return ReconciliationStatus.REWORK_IN_PROGRESS.name();
                }

                boolean hasReturnedUnsettledRework = task.processReworks().stream()
                        .filter(rework -> rework.reportNo().equals(report.reportNo()))
                        .anyMatch(rework -> rework.status() == ProcessReworkRecord.Status.RETURNED
                                && !isReworkSettled(rework.reworkNo()));
                if (hasReturnedUnsettledRework) {
                    pendingReconciliationAfterRework = true;
                }
            }
        }

        return pendingReconciliationAfterRework
                ? ReconciliationStatus.PENDING_RECONCILIATION_AFTER_REWORK.name()
                : "NONE";
    }

    public BigDecimal getItemAvailableQty(String itemCode, String warehouseCode) {
        return DecimalSupport.two(store.sumItemQty(itemCode, warehouseCode));
    }

    public List<ProductionDemand> previewProductionDemands(String orderNo) {
        return buildProductionDemands(getSalesOrder(orderNo));
    }

    public List<JournalEntry> listJournalEntries() {
        return store.listJournalEntries();
    }

    public List<APVoucher> listApVouchers() {
        return store.listApVouchers();
    }

    public List<PaymentRecord> listPaymentRecords() {
        return store.listPaymentRecords();
    }

    public List<ProductionTask> listProductionTasks() {
        return store.listProductionTasks();
    }

    public List<InvoiceReceiptRecord> listInvoiceReceiptRecords() {
        return store.listInvoiceReceiptRecords();
    }

    public List<RawMaterialPurchaseRecord> listRawMaterialPurchaseRecords() {
        return store.listRawMaterialPurchaseRecords();
    }

    public List<GreigeFabricRecord> listGreigeFabricRecords() {
        return store.listGreigeFabricRecords();
    }

    public List<DyeingProcessingRecord> listDyeingProcessingRecords() {
        return store.listDyeingProcessingRecords();
    }

    public List<FinishingProcessingRecord> listFinishingProcessingRecords() {
        return store.listFinishingProcessingRecords();
    }

    public List<CompositeProcessingRecord> listCompositeProcessingRecords() {
        return store.listCompositeProcessingRecords();
    }

    public List<ReceiptRecord> listReceiptRecords() {
        return store.listReceiptRecords();
    }

    public List<InvoiceRecord> listInvoiceRecords() {
        return store.listInvoiceRecords();
    }

    public LossReview latestLossReview(String salesOrderNo) {
        return store.findLatestLossReviewBySalesOrderNo(salesOrderNo);
    }

    public List<AcceptanceRecord> listAcceptanceRecords() {
        return store.listAcceptanceRecords();
    }

    public List<ReworkSettlementRecord> listReworkSettlementRecords() {
        return store.listReworkSettlementRecords();
    }

    public List<FinancePendingReworkCandidateEntity> listFinancePendingReworkCandidates() {
        return store.listFinancePendingReworkCandidates();
    }

    public int salesOrderCount() {
        return Math.toIntExact(store.countSalesOrders());
    }

    public int productionTaskCount() {
        return Math.toIntExact(store.countProductionTasks());
    }

    public int journalEntryCount() {
        return Math.toIntExact(store.countJournalEntries());
    }

    public int totalBatchCount() {
        return Math.toIntExact(store.countBatchLots());
    }

    private SalesOrder getSalesOrder(String orderNo) {
        SalesOrder salesOrder = store.findSalesOrder(orderNo);
        if (salesOrder == null) {
            throw new IllegalArgumentException("销售订单不存在: " + orderNo);
        }
        return salesOrder;
    }

    private ProductionTask getTask(String taskNo) {
        ProductionTask task = store.findProductionTask(taskNo);
        if (task == null) {
            throw new IllegalArgumentException("生产任务不存在: " + taskNo);
        }
        return task;
    }

    private QualityInspection getQualityInspection(String inspectionNo) {
        QualityInspection inspection = store.findQualityInspection(inspectionNo);
        if (inspection == null) {
            throw new IllegalArgumentException("质检记录不存在: " + inspectionNo);
        }
        return inspection;
    }

    private LossReview getLossReview(String reviewNo) {
        LossReview review = store.findLossReview(reviewNo);
        if (review == null) {
            throw new IllegalArgumentException("核损耗记录不存在: " + reviewNo);
        }
        return review;
    }

    private boolean isDeliverable(SalesOrder salesOrder) {
        return salesOrder.status() == SalesOrder.Status.CONFIRMED
                || salesOrder.status() == SalesOrder.Status.PARTIALLY_SHIPPED;
    }

    private void validateProcessReport(ProcessType processType, FinishingSubProcess finishingSubProcess) {
        if (processType == ProcessType.FINISHING && finishingSubProcess == null) {
            throw new IllegalArgumentException("后整理工序必须选择子工序");
        }
        if (processType != ProcessType.FINISHING && finishingSubProcess != null) {
            throw new IllegalArgumentException("仅后整理工序可以填写子工序");
        }
    }

    private void validateInspectionQty(
            BigDecimal receivedQty,
            BigDecimal passedQty,
            BigDecimal failedQty) {
        if (DecimalSupport.two(passedQty.add(failedQty)).compareTo(DecimalSupport.two(receivedQty)) != 0) {
            throw new IllegalArgumentException("质检数量必须等于收货数量");
        }
    }

    private void ensureSalesOrderPlannable(SalesOrder salesOrder) {
        if (salesOrder.status() != SalesOrder.Status.DRAFT) {
            throw new IllegalArgumentException("销售订单当前状态不能重复理单确认");
        }
    }

    private void ensureSalesOrderHasShortage(SalesOrder salesOrder) {
        BigDecimal totalShortageQty = buildProductionDemands(salesOrder).stream()
                .map(ProductionDemand::shortageQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
        if (totalShortageQty.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("销售订单当前无待生产缺口");
        }
    }

    private void ensureSalesOrderReadyForAssignment(SalesOrder salesOrder) {
        if (salesOrder.status() == SalesOrder.Status.DRAFT) {
            throw new IllegalArgumentException("销售订单尚未完成理单确认");
        }
        if (salesOrder.status() != SalesOrder.Status.PLANNED) {
            throw new IllegalArgumentException("销售订单已确认，不能重复下达任务");
        }
    }

    private void ensureTaskReadyForInspection(ProductionTask task) {
        if (task.status() == ProductionTask.Status.COMPLETED) {
            throw new IllegalArgumentException("生产任务已完结，不能重复质检");
        }
        BigDecimal reportedOutputQty = task.processReports().stream()
                .map(OutsourceProcessReport::outputQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
        if (reportedOutputQty.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("生产任务尚未报出可回厂产出");
        }
    }

    private List<ProductionDemand> buildProductionDemands(SalesOrder salesOrder) {
        List<ProductionDemand> demands = new ArrayList<>();
        long demandSequence = store.countProductionTasks() + 1;

        for (SalesOrder.Item item : salesOrder.items()) {
            for (SalesOrder.Color color : item.colors()) {
                BigDecimal inventoryQty = min(color.orderedQty(), getItemAvailableQty(color.itemCode(), "WH-FG"));
                BigDecimal shortageQty = DecimalSupport.two(color.orderedQty().subtract(inventoryQty));
                demands.add(new ProductionDemand(
                        "PD-%03d".formatted(demandSequence++),
                        salesOrder.orderNo(),
                        color.itemCode(),
                        "WH-FG",
                        DecimalSupport.two(color.orderedQty()),
                        DecimalSupport.two(inventoryQty),
                        shortageQty));
            }
        }

        return List.copyOf(demands);
    }

    private BigDecimal min(BigDecimal left, BigDecimal right) {
        return left.compareTo(right) <= 0 ? left : right;
    }

    private void postStock(
            String itemCode,
            String warehouseCode,
            String batchNo,
            BigDecimal quantity,
            BigDecimal unitCost,
            String referenceType,
            String referenceNo) {
        store.appendStockLedgerEntry(new StockLedgerEntry(
                nextLedgerNo(),
                itemCode,
                warehouseCode,
                batchNo,
                DecimalSupport.two(quantity),
                DecimalSupport.two(unitCost),
                referenceType,
                referenceNo,
                LocalDateTime.now()));
    }

    private String expenseAccountOf(ExpenseCategory category) {
        return switch (category) {
            case PROCESSING -> "6402-委外加工费";
            case LOGISTICS -> "6601-物流费用";
            case OTHER -> "6602-其他费用";
        };
    }

    private String nextReportNo() {
        return "PR-%03d".formatted(store.countProcessReports() + 1);
    }

    private String nextPaymentNo() {
        return "PAY-%03d".formatted(store.listPaymentRecords().size() + 1);
    }

    private String nextInvoiceReceiptNo() {
        return "IR-%03d".formatted(store.listInvoiceReceiptRecords().size() + 1);
    }

    private String nextReceiptNo() {
        return "REC-%03d".formatted(store.listReceiptRecords().size() + 1);
    }

    private String nextInvoiceNo() {
        return "INV-%03d".formatted(store.listInvoiceRecords().size() + 1);
    }

    private boolean isReworkSettled(String reworkNo) {
        return store.listReworkSettlementRecords().stream()
                .anyMatch(record -> record.reworkNo().equals(reworkNo));
    }

    private FinancePendingReworkCandidateEntity buildFinancePendingReworkCandidate(
            ProductionTask task,
            ProcessReworkRecord reworkRecord) {
        if (reworkRecord.status() != ProcessReworkRecord.Status.RETURNED) {
            return null;
        }
        OutsourceProcessReport report = task.processReports().stream()
                .filter(candidate -> candidate.reportNo().equals(reworkRecord.reportNo()))
                .findFirst()
                .orElse(null);
        if (report == null || report.outputQty().compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        BigDecimal proportionalFee = DecimalSupport.two(
                report.processingFee()
                        .multiply(reworkRecord.reworkQty())
                        .divide(report.outputQty(), 2, java.math.RoundingMode.HALF_UP));

        return FinancePendingReworkCandidateEntity.create(
                reworkRecord.reworkNo(),
                task.taskNo(),
                report.reportNo(),
                report.processType().name(),
                report.finishingSubProcess() == null ? "" : report.finishingSubProcess().name(),
                report.outsourceFactory(),
                report.batchNo(),
                DecimalSupport.two(reworkRecord.reworkQty()),
                proportionalFee,
                reworkRecord.initiatedAt(),
                reworkRecord.note());
    }

    private boolean isDeliveryBlockingRework(ProcessReworkRecord rework) {
        if (rework.status() == ProcessReworkRecord.Status.IN_PROGRESS) {
            return true;
        }
        return rework.status() == ProcessReworkRecord.Status.RETURNED && !isReworkSettled(rework.reworkNo());
    }

    private ReconciliationStatus resolveReconciliationStatusAfterSettlement(ProductionTask task, String reportNo) {
        OutsourceProcessReport currentReport = task.processReports().stream()
                .filter(report -> report.reportNo().equals(reportNo))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("工序上报记录不存在: " + reportNo));
        if (currentReport.reconciliationStatus() == ReconciliationStatus.RECONCILED) {
            return ReconciliationStatus.RECONCILED;
        }

        boolean hasInProgressRework = task.processReworks().stream()
                .filter(rework -> rework.reportNo().equals(reportNo))
                .anyMatch(rework -> rework.status() == ProcessReworkRecord.Status.IN_PROGRESS);
        if (hasInProgressRework) {
            return ReconciliationStatus.REWORK_IN_PROGRESS;
        }

        boolean hasPendingReturnedRework = task.processReworks().stream()
                .filter(rework -> rework.reportNo().equals(reportNo))
                .filter(rework -> rework.status() == ProcessReworkRecord.Status.RETURNED)
                .anyMatch(rework -> !isReworkSettled(rework.reworkNo()));
        if (hasPendingReturnedRework) {
            return ReconciliationStatus.PENDING_RECONCILIATION_AFTER_REWORK;
        }

        return ReconciliationStatus.RECONCILED;
    }

    private String nextAcceptanceNo() {
        return "ACC-%03d".formatted(store.listAcceptanceRecords().size() + 1);
    }

    private void validatePaymentAmountWithinVoucherBalance(String relatedVoucherNo, BigDecimal amount) {
        APVoucher voucher = store.listApVouchers().stream()
                .filter(candidate -> candidate.voucherNo().equals(relatedVoucherNo))
                .findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "关联费用单不存在: " + relatedVoucherNo));
        BigDecimal paidAmount = store.listPaymentRecords().stream()
                .filter(record -> record.relatedVoucherNo().equals(relatedVoucherNo))
                .map(PaymentRecord::amount)
                .reduce(DecimalSupport.zero(), BigDecimal::add);
        BigDecimal remainingAmount = voucher.amount().subtract(paidAmount);
        if (amount.compareTo(remainingAmount) > 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST",
                    "付款金额不能超过剩余可付款金额 " + DecimalSupport.two(remainingAmount));
        }
    }

    private void validateInvoiceReceiptAmountWithinVoucherBalance(String relatedVoucherNo, BigDecimal amount) {
        APVoucher voucher = store.listApVouchers().stream()
                .filter(candidate -> candidate.voucherNo().equals(relatedVoucherNo))
                .findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "关联费用单不存在: " + relatedVoucherNo));
        BigDecimal receivedInvoiceAmount = store.listInvoiceReceiptRecords().stream()
                .filter(record -> record.relatedVoucherNo().equals(relatedVoucherNo))
                .map(InvoiceReceiptRecord::amount)
                .reduce(DecimalSupport.zero(), BigDecimal::add);
        BigDecimal remainingAmount = voucher.amount().subtract(receivedInvoiceAmount);
        if (amount.compareTo(remainingAmount) > 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST",
                    "收票金额不能超过剩余可收票金额 " + DecimalSupport.two(remainingAmount));
        }
    }

    private void validateReceivableAmountWithinInvoiceBalance(String relatedInvoiceNo, BigDecimal amount, String label) {
        InvoiceRecord invoice = store.listInvoiceRecords().stream()
                .filter(candidate -> candidate.invoiceNo().equals(relatedInvoiceNo))
                .findFirst()
                .orElseThrow(() -> new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "INVALID_REQUEST",
                        "关联发票不存在: " + relatedInvoiceNo));
        BigDecimal receivedAmount = store.listReceiptRecords().stream()
                .filter(record -> record.relatedInvoiceNo().equals(relatedInvoiceNo))
                .map(ReceiptRecord::amount)
                .reduce(DecimalSupport.zero(), BigDecimal::add);
        BigDecimal acceptanceAmount = store.listAcceptanceRecords().stream()
                .filter(record -> record.relatedInvoiceNo().equals(relatedInvoiceNo))
                .map(AcceptanceRecord::amount)
                .reduce(DecimalSupport.zero(), BigDecimal::add);
        BigDecimal remainingAmount = invoice.amount().subtract(receivedAmount).subtract(acceptanceAmount);
        if (amount.compareTo(remainingAmount) > 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST",
                    label + "不能超过剩余应收金额 " + DecimalSupport.two(remainingAmount));
        }
    }

    private void validateInvoiceAmountWithinSalesOrderBalance(SalesOrder salesOrder, BigDecimal amount) {
        BigDecimal orderAmount = salesOrder.orderAmount() == null
                ? salesOrder.items().stream()
                        .flatMap(item -> item.colors().stream())
                        .map(color -> color.orderedQty().multiply(color.unitPrice()))
                        .reduce(DecimalSupport.zero(), BigDecimal::add)
                : salesOrder.orderAmount();
        BigDecimal issuedAmount = store.listInvoiceRecords().stream()
                .filter(record -> record.salesOrderNo().equals(salesOrder.orderNo()))
                .map(InvoiceRecord::amount)
                .reduce(DecimalSupport.zero(), BigDecimal::add);
        BigDecimal remainingAmount = orderAmount.subtract(issuedAmount);
        if (amount.compareTo(remainingAmount) > 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST",
                    "开票金额不能超过剩余可开票金额 " + DecimalSupport.two(remainingAmount));
        }
    }

    private String nextProcessReworkNo() {
        return "RW-%03d".formatted(store.countProcessReworks() + 1);
    }

    private String nextReworkSettlementNo() {
        return "RWS-%03d".formatted(store.listReworkSettlementRecords().size() + 1);
    }

    private String nextInboundNo() {
        return "IN-%03d".formatted(store.countBatchInbounds() + 1);
    }

    private String nextQualityInspectionNo() {
        return "QC-%03d".formatted(store.countQualityInspections() + 1);
    }

    private String nextLossReviewNo() {
        return "LR-%03d".formatted(store.countLossReviews() + 1);
    }

    private String nextProductionAssignmentNo() {
        return "PA-%03d".formatted(store.countProductionAssignments() + 1);
    }

    private String nextJournalNo() {
        return "JE-%03d".formatted(store.countJournalEntries() + 1);
    }

    private String nextArNo() {
        return "AR-%03d".formatted(store.countArInvoices() + 1);
    }

    private String nextApNo() {
        return "AP-%03d".formatted(store.countApVouchers() + 1);
    }

    private String nextLedgerNo() {
        return "SLE-%03d".formatted(store.countStockLedgerEntries() + 1);
    }

    private BigDecimal sumShortageQty(List<ProductionDemand> demands) {
        return demands.stream()
                .map(ProductionDemand::shortageQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
    }

    private BigDecimal sumPlannedInputQty(List<ProductionTask> tasks) {
        return tasks.stream()
                .map(ProductionTask::plannedInputQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
    }

    private BigDecimal resolveAssignmentLossRate(String orderNo, String lossReviewNo, BigDecimal lossRate) {
        if (lossReviewNo == null || lossReviewNo.isBlank()) {
            if (lossRate == null) {
                throw new IllegalArgumentException("下达生产任务时必须提供损耗率");
            }
            return DecimalSupport.two(lossRate);
        }

        LossReview review = getLossReview(lossReviewNo.trim());
        if (!review.salesOrderNo().equals(orderNo)) {
            throw new IllegalArgumentException("核损耗记录不属于当前销售订单");
        }

        LossReview latestReview = store.findLatestLossReviewBySalesOrderNo(orderNo);
        if (latestReview != null && !latestReview.reviewNo().equals(review.reviewNo())) {
            throw new IllegalArgumentException("请使用最新核损耗记录下达生产任务");
        }

        if (lossRate != null && DecimalSupport.two(lossRate).compareTo(review.lossRate()) != 0) {
            throw new IllegalArgumentException("下达损耗率必须与最新核损耗记录一致");
        }
        return review.lossRate();
    }

    private String normalizeOptionalText(String value) {
        if (value == null) {
            return "";
        }
        return value.trim();
    }

    public record DeliveryOrderCreation(
            String deliveryNo,
            String salesOrderNo,
            String itemCode,
            List<DeliveryAllocation> allocations) {

        public DeliveryOrderCreation {
            allocations = List.copyOf(allocations);
        }
    }
}
