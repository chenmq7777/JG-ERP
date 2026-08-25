package com.textile.erp.config;

import com.textile.erp.application.TextileErpFacade;
import com.textile.erp.application.TextileErpStore;
import com.textile.erp.domain.APVoucher;
import com.textile.erp.domain.AcceptanceRecord;
import com.textile.erp.domain.BatchInbound;
import com.textile.erp.domain.CompositeProcessingRecord;
import com.textile.erp.domain.DeliveryAllocation;
import com.textile.erp.domain.DeliveryOrder;
import com.textile.erp.domain.DyeingProcessingRecord;
import com.textile.erp.domain.ExpenseCategory;
import com.textile.erp.domain.FinishingProcessingRecord;
import com.textile.erp.domain.FinishingSubProcess;
import com.textile.erp.domain.InvoiceRecord;
import com.textile.erp.domain.InvoiceReceiptRecord;
import com.textile.erp.domain.LossReview;
import com.textile.erp.domain.PaymentRecord;
import com.textile.erp.domain.ProductionAssignmentIssueResult;
import com.textile.erp.domain.ProcessType;
import com.textile.erp.domain.ProductionPlanConfirmation;
import com.textile.erp.domain.QualityInspection;
import com.textile.erp.domain.ReceiptRecord;
import com.textile.erp.domain.ReworkSettlementRecord;
import com.textile.erp.domain.SalesOrder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SpringTextileErpFacade extends TextileErpFacade {

    public SpringTextileErpFacade(TextileErpStore store) {
        super(store);
    }

    @Override
    @Transactional
    public void definePartnerShareRule(String partnerName, BigDecimal ratio) {
        super.definePartnerShareRule(partnerName, ratio);
    }

    @Override
    @Transactional
    public void registerOpeningBatch(
            String itemCode,
            String warehouseCode,
            String batchNo,
            BigDecimal quantity,
            BigDecimal unitCost) {
        super.registerOpeningBatch(itemCode, warehouseCode, batchNo, quantity, unitCost);
    }

    @Override
    @Transactional
    public SalesOrder createSalesOrder(
            String orderNo,
            String customerCode,
            String salesperson,
            List<SalesOrder.Item> items) {
        return super.createSalesOrder(orderNo, customerCode, salesperson, items);
    }

    @Transactional
    public SalesOrder createSalesOrder(
            String orderNo,
            LocalDate orderDate,
            String customerCode,
            String salesperson,
            LocalDate deliveryDueDate,
            List<SalesOrder.Item> items) {
        return super.createSalesOrder(orderNo, orderDate, customerCode, salesperson, deliveryDueDate, items);
    }

    @Transactional
    public SalesOrder createSalesOrder(
            String orderNo,
            LocalDate orderDate,
            String customerCode,
            String salesperson,
            LocalDate deliveryDueDate,
            String remark,
            List<SalesOrder.Item> items) {
        return super.createSalesOrder(orderNo, orderDate, customerCode, salesperson, deliveryDueDate, remark, items);
    }

    @Override
    @Transactional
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
        return super.createSalesOrder(
                orderNo,
                orderDate,
                customerCode,
                salesperson,
                deliveryDueDate,
                orderWeightKg,
                orderAmount,
                remark,
                items);
    }

    @Override
    @Transactional
    public SalesOrder confirmPlanning(String orderNo, String plannedBy, String planningNote) {
        return super.confirmPlanning(orderNo, plannedBy, planningNote);
    }

    @Override
    @Transactional
    public ProductionPlanConfirmation confirmSalesOrder(String orderNo, BigDecimal lossRate, String merchandiser) {
        return super.confirmSalesOrder(orderNo, lossRate, merchandiser);
    }

    @Override
    @Transactional
    public LossReview createLossReview(String orderNo, BigDecimal lossRate, String reviewedBy, String note) {
        return super.createLossReview(orderNo, lossRate, reviewedBy, note);
    }

    @Override
    @Transactional
    public ProductionAssignmentIssueResult createProductionAssignment(
            String orderNo,
            String lossReviewNo,
            String instructionSheetNo,
            String embryoDetailNo,
            String issuedBy,
            BigDecimal lossRate,
            String merchandiser,
            String note) {
        return super.createProductionAssignment(
                orderNo,
                lossReviewNo,
                instructionSheetNo,
                embryoDetailNo,
                issuedBy,
                lossRate,
                merchandiser,
                note);
    }

    @Override
    @Transactional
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
        super.reportProcess(
                taskNo,
                processType,
                finishingSubProcess,
                outsourceFactory,
                batchNo,
                inputQty,
                outputQty,
                processingFee,
                note);
    }

    @Override
    @Transactional
    public APVoucher approveExpense(
            String taskNo,
            ExpenseCategory category,
            String vendorName,
            BigDecimal amount,
            String note) {
        return super.approveExpense(taskNo, category, vendorName, amount, note);
    }

    @Override
    @Transactional
    public PaymentRecord recordPayment(
            String paymentNo,
            String vendorName,
            String relatedVoucherNo,
            LocalDate paymentDate,
            BigDecimal amount,
            String note) {
        return super.recordPayment(paymentNo, vendorName, relatedVoucherNo, paymentDate, amount, note);
    }

    @Override
    @Transactional
    public InvoiceReceiptRecord recordInvoiceReceipt(
            String receiptNo,
            String vendorName,
            String relatedVoucherNo,
            LocalDate receiptDate,
            BigDecimal amount,
            String note) {
        return super.recordInvoiceReceipt(receiptNo, vendorName, relatedVoucherNo, receiptDate, amount, note);
    }

    @Override
    @Transactional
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
        return super.recordDyeingProcessing(
                recordNo,
                recordDate,
                vendorName,
                fabricName,
                colorWithStyleNo,
                packageCount,
                weightKg,
                unitPrice,
                amount,
                orderNo,
                note);
    }

    @Override
    @Transactional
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
        return super.recordFinishingProcessing(
                recordNo,
                recordDate,
                vendorName,
                specification,
                colorComposition,
                quantityPieces,
                weightKg,
                unitPrice,
                amount,
                orderNo,
                note);
    }

    @Override
    @Transactional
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
        return super.recordCompositeProcessing(
                recordNo,
                recordDate,
                vendorName,
                specification,
                compositeMethod,
                quantity,
                unit,
                unitPrice,
                amount,
                orderNo,
                note);
    }

    @Override
    @Transactional
    public ReceiptRecord recordReceipt(
            String receiptNo,
            String customerCode,
            String relatedInvoiceNo,
            LocalDate receiptDate,
            BigDecimal amount,
            String note) {
        return super.recordReceipt(receiptNo, customerCode, relatedInvoiceNo, receiptDate, amount, note);
    }

    @Override
    @Transactional
    public InvoiceRecord recordInvoice(
            String invoiceNo,
            String salesOrderNo,
            String customerCode,
            LocalDate invoiceDate,
            BigDecimal amount,
            String note) {
        return super.recordInvoice(invoiceNo, salesOrderNo, customerCode, invoiceDate, amount, note);
    }

    @Override
    @Transactional
    public AcceptanceRecord recordAcceptance(
            String acceptanceNo,
            String customerCode,
            String relatedInvoiceNo,
            LocalDate acceptanceDate,
            LocalDate dueDate,
            BigDecimal amount,
            String note) {
        return super.recordAcceptance(
                acceptanceNo,
                customerCode,
                relatedInvoiceNo,
                acceptanceDate,
                dueDate,
                amount,
                note);
    }

    @Transactional
    public ReworkSettlementRecord recordReworkSettlement(
            String settlementNo,
            String reworkNo,
            LocalDate settlementDate,
            String settledBy,
            String note) {
        return super.recordReworkSettlement(settlementNo, reworkNo, settlementDate, settledBy, note);
    }

    @Transactional
    public QualityInspection createQualityInspection(
            String taskNo,
            String warehouseCode,
            BigDecimal receivedQty,
            BigDecimal passedQty,
            BigDecimal failedQty,
            String inspectedBy) {
        return super.createQualityInspection(taskNo, warehouseCode, receivedQty, passedQty, failedQty, inspectedBy);
    }

    @Transactional
    public BatchInbound receiveInboundFromInspection(
            String inspectionNo,
            String batchNo,
            BigDecimal unitCost) {
        return super.receiveInboundFromInspection(inspectionNo, batchNo, unitCost);
    }

    @Override
    @Transactional
    public BatchInbound receiveAndInspect(
            String taskNo,
            String warehouseCode,
            String batchNo,
            BigDecimal receivedQty,
            BigDecimal passedQty,
            BigDecimal failedQty,
            BigDecimal unitCost) {
        return super.receiveAndInspect(taskNo, warehouseCode, batchNo, receivedQty, passedQty, failedQty, unitCost);
    }

    @Transactional
    public BatchInbound receiveAndInspect(
            String taskNo,
            String warehouseCode,
            String batchNo,
            BigDecimal receivedQty,
            BigDecimal passedQty,
            BigDecimal failedQty,
            BigDecimal unitCost,
            String inspectedBy) {
        return super.receiveAndInspect(
                taskNo,
                warehouseCode,
                batchNo,
                receivedQty,
                passedQty,
                failedQty,
                unitCost,
                inspectedBy);
    }

    @Override
    @Transactional
    public DeliveryOrder createDeliveryOrder(
            String deliveryNo,
            String salesOrderNo,
            String itemCode,
            List<DeliveryAllocation> allocations) {
        return super.createDeliveryOrder(deliveryNo, salesOrderNo, itemCode, allocations);
    }

    @Transactional
    public List<DeliveryOrder> createDeliveryOrders(List<DeliveryOrderCreation> deliveries) {
        return super.createDeliveryOrders(deliveries);
    }

    @Transactional
    public List<DeliveryOrder> createDeliveryOrders(String requestNo, List<DeliveryOrderCreation> deliveries) {
        return super.createDeliveryOrders(requestNo, deliveries);
    }
}
