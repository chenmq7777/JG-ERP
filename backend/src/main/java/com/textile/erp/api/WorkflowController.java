package com.textile.erp.api;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.textile.erp.application.ColorInventorySummaryWorkbookExportService;
import com.textile.erp.application.DeliveryOrderWorkbookExportService;
import com.textile.erp.application.DyeingProcessWorkbookExportService;
import com.textile.erp.application.DyeingProcessTrackingWorkbookExportService;
import com.textile.erp.application.DyeingReturnReconciliationWorkbookExportService;
import com.textile.erp.application.DyeingShipmentWorkbookExportService;
import com.textile.erp.application.FinanceWorkbenchWorkbookExportService;
import com.textile.erp.application.GreigeFabricWorkbookExportService;
import com.textile.erp.application.GreigeInventoryWorkbookExportService;
import com.textile.erp.application.InternalAccountAcceptanceImportService;
import com.textile.erp.application.InternalAccountCompositeProcessingImportService;
import com.textile.erp.application.InternalAccountDyeingProcessingImportService;
import com.textile.erp.application.InternalAccountFinishingProcessingImportService;
import com.textile.erp.application.InternalAccountGreigeFabricImportService;
import com.textile.erp.application.InternalAccountPaymentImportService;
import com.textile.erp.application.InternalAccountRawMaterialPurchaseImportService;
import com.textile.erp.application.InternalAccountReceiptImportService;
import com.textile.erp.application.InvoiceReceiptHistoryImportService;
import com.textile.erp.application.LegacyPaymentClearanceImportService;
import com.textile.erp.application.PaymentClearanceWorkbookExportService;
import com.textile.erp.application.ProductionAssignmentWorkbookExportService;
import com.textile.erp.application.RawMaterialPurchaseWorkbookExportService;
import com.textile.erp.application.SalesWorkbenchWorkbookExportService;
import com.textile.erp.application.SalesOrderExcelImportService;
import com.textile.erp.application.TextileErpFacade;
import com.textile.erp.application.TextileErpFacade.DeliveryOrderCreation;
import com.textile.erp.auth.AuthenticatedUser;
import com.textile.erp.auth.AuthorizationService;
import com.textile.erp.domain.APVoucher;
import com.textile.erp.domain.AcceptanceRecord;
import com.textile.erp.domain.BatchInbound;
import com.textile.erp.domain.BatchLot;
import com.textile.erp.domain.CompositeProcessingRecord;
import com.textile.erp.domain.Customer;
import com.textile.erp.domain.DeliveryAllocation;
import com.textile.erp.domain.DeliveryOrder;
import com.textile.erp.domain.DyeingProcessingRecord;
import com.textile.erp.domain.ExpenseCategory;
import com.textile.erp.domain.FinishingProcessingRecord;
import com.textile.erp.domain.FinishingSubProcess;
import com.textile.erp.domain.GreigeFabricRecord;
import com.textile.erp.domain.InvoiceRecord;
import com.textile.erp.domain.InvoiceReceiptRecord;
import com.textile.erp.domain.LossReview;
import com.textile.erp.domain.OutsourceProcessReport;
import com.textile.erp.domain.PaymentRecord;
import com.textile.erp.domain.ProcessReworkRecord;
import com.textile.erp.domain.ProcessType;
import com.textile.erp.domain.ProfitShareStatement;
import com.textile.erp.domain.ProductionAssignment;
import com.textile.erp.domain.ProductionAssignmentIssueResult;
import com.textile.erp.domain.ProductionDemand;
import com.textile.erp.domain.ProductionTask;
import com.textile.erp.domain.QualityInspection;
import com.textile.erp.domain.RawMaterialPurchaseRecord;
import com.textile.erp.domain.ReconciliationStatus;
import com.textile.erp.domain.ReceiptRecord;
import com.textile.erp.domain.ReworkSettlementRecord;
import com.textile.erp.domain.SalesOrder;
import com.textile.erp.infrastructure.persistence.BatchInboundEntityRepository;
import com.textile.erp.infrastructure.persistence.BatchInboundEntity;
import com.textile.erp.infrastructure.persistence.BatchLotEntity;
import com.textile.erp.infrastructure.persistence.BatchLotEntityRepository;
import com.textile.erp.infrastructure.persistence.DeliveryOrderEntity;
import com.textile.erp.infrastructure.persistence.DeliveryOrderEntityRepository;
import com.textile.erp.infrastructure.persistence.APVoucherEntity;
import com.textile.erp.infrastructure.persistence.APVoucherEntityRepository;
import com.textile.erp.infrastructure.persistence.LossReviewEntityRepository;
import com.textile.erp.infrastructure.persistence.ProductionAssignmentEntityRepository;
import com.textile.erp.infrastructure.persistence.ProductionTaskEntity;
import com.textile.erp.infrastructure.persistence.ProductionTaskEntityRepository;
import com.textile.erp.infrastructure.persistence.PaymentRecordEntity;
import com.textile.erp.infrastructure.persistence.PaymentRecordEntityRepository;
import com.textile.erp.infrastructure.persistence.ReceiptRecordEntity;
import com.textile.erp.infrastructure.persistence.ReceiptRecordEntityRepository;
import com.textile.erp.infrastructure.persistence.InvoiceReceiptRecordEntity;
import com.textile.erp.infrastructure.persistence.InvoiceReceiptRecordEntityRepository;
import com.textile.erp.infrastructure.persistence.InvoiceRecordEntity;
import com.textile.erp.infrastructure.persistence.InvoiceRecordEntityRepository;
import com.textile.erp.infrastructure.persistence.AcceptanceRecordEntity;
import com.textile.erp.infrastructure.persistence.AcceptanceRecordEntityRepository;
import com.textile.erp.infrastructure.persistence.RawMaterialPurchaseRecordEntity;
import com.textile.erp.infrastructure.persistence.RawMaterialPurchaseRecordEntityRepository;
import com.textile.erp.infrastructure.persistence.GreigeFabricRecordEntity;
import com.textile.erp.infrastructure.persistence.GreigeFabricRecordEntityRepository;
import com.textile.erp.infrastructure.persistence.DyeingProcessingRecordEntity;
import com.textile.erp.infrastructure.persistence.DyeingProcessingRecordEntityRepository;
import com.textile.erp.infrastructure.persistence.FinishingProcessingRecordEntity;
import com.textile.erp.infrastructure.persistence.FinishingProcessingRecordEntityRepository;
import com.textile.erp.infrastructure.persistence.CustomerEntity;
import com.textile.erp.infrastructure.persistence.CustomerRepository;
import com.textile.erp.infrastructure.persistence.CompositeProcessingRecordEntity;
import com.textile.erp.infrastructure.persistence.CompositeProcessingRecordEntityRepository;
import com.textile.erp.infrastructure.persistence.QualityInspectionEntity;
import com.textile.erp.infrastructure.persistence.QualityInspectionEntityRepository;
import com.textile.erp.infrastructure.persistence.ReworkSettlementRecordEntity;
import com.textile.erp.infrastructure.persistence.ReworkSettlementRecordEntityRepository;
import com.textile.erp.infrastructure.persistence.FinancePendingReworkCandidateEntity;
import com.textile.erp.infrastructure.persistence.FinancePendingReworkCandidateEntityRepository;
import com.textile.erp.infrastructure.persistence.SalesOrderColorEntity;
import com.textile.erp.infrastructure.persistence.SalesOrderColorEntityRepository;
import com.textile.erp.infrastructure.persistence.SalesOrderEntity;
import com.textile.erp.infrastructure.persistence.SalesOrderItemEntity;
import com.textile.erp.infrastructure.persistence.SalesOrderItemEntityRepository;
import com.textile.erp.infrastructure.persistence.SalesOrderEntityRepository;
import com.textile.erp.infrastructure.persistence.StockLedgerEntryEntityRepository;
import com.textile.erp.shared.DecimalSupport;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.HtmlUtils;

@RestController
@RequestMapping("/api")
public class WorkflowController {

    private static final int DYEING_PROCESSING_ORDER_NO_MAX_LENGTH = 64;
    private static final int DYEING_PROCESSING_NOTE_MAX_LENGTH = 255;
    private static final int FINISHING_PROCESSING_ORDER_NO_MAX_LENGTH = 64;
    private static final int FINISHING_PROCESSING_NOTE_MAX_LENGTH = 255;
    private static final int COMPOSITE_PROCESSING_ORDER_NO_MAX_LENGTH = 64;
    private static final int COMPOSITE_PROCESSING_NOTE_MAX_LENGTH = 255;

    private static final String SALES_ROUTE_PERMISSION = "sales-order:route";
    private static final String SALES_CREATE_PERMISSION = "sales-order:create";
    private static final String PRODUCTION_ROUTE_PERMISSION = "production-task:route";
    private static final String PRODUCTION_REPORT_PERMISSION = "production-task:report-process";
    private static final String PRODUCTION_ASSIGNMENT_ROUTE_PERMISSION = "production-assignment:route";
    private static final String FINANCE_ROUTE_PERMISSION = "finance:route";
    private static final String FINANCE_APPROVE_PERMISSION = "finance:expense:approve";
    private static final String FINANCE_PROFIT_SHARE_PERMISSION = "finance:profit-share:view";
    private static final String FINANCE_WORKBENCH_VIEW_PERMISSION = "finance:workbench:view";
    private static final String FINANCE_PAYMENT_CREATE_PERMISSION = "finance:payment:create";
    private static final String FINANCE_INVOICE_RECEIPT_CREATE_PERMISSION = "finance:invoice-receipt:create";
    private static final String FINANCE_RECEIPT_CREATE_PERMISSION = "finance:receipt:create";
    private static final String FINANCE_INVOICE_CREATE_PERMISSION = "finance:invoice:create";
    private static final String FINANCE_ACCEPTANCE_CREATE_PERMISSION = "finance:acceptance:create";
    private static final String FINANCE_REWORK_SETTLEMENT_CREATE_PERMISSION = "finance:rework-settlement:create";
    private static final String INVENTORY_ROUTE_PERMISSION = "inventory:route";
    private static final String INVENTORY_OPENING_BATCH_PERMISSION = "inventory:opening-batch:create";
    private static final String INVENTORY_INBOUND_PERMISSION = "inventory:inbound";
    private static final String DELIVERY_ROUTE_PERMISSION = "delivery:route";
    private static final String DELIVERY_WORKBENCH_VIEW_PERMISSION = "delivery:workbench:view";
    private static final String DELIVERY_ORDER_CREATE_PERMISSION = "delivery-order:create";
    private static final String PRODUCTION_ASSIGNMENT_WORKBENCH_VIEW_PERMISSION = "production-assignment:workbench:view";
    private static final String PRODUCTION_ASSIGNMENT_CREATE_PERMISSION = "production-assignment:create";

    private final TextileErpFacade facade;
    private final ColorInventorySummaryWorkbookExportService colorInventorySummaryWorkbookExportService;
    private final DeliveryOrderWorkbookExportService deliveryOrderWorkbookExportService;
    private final DyeingProcessWorkbookExportService dyeingProcessWorkbookExportService;
    private final DyeingProcessTrackingWorkbookExportService dyeingProcessTrackingWorkbookExportService;
    private final DyeingReturnReconciliationWorkbookExportService dyeingReturnReconciliationWorkbookExportService;
    private final DyeingShipmentWorkbookExportService dyeingShipmentWorkbookExportService;
    private final FinanceWorkbenchWorkbookExportService financeWorkbenchWorkbookExportService;
    private final GreigeFabricWorkbookExportService greigeFabricWorkbookExportService;
    private final GreigeInventoryWorkbookExportService greigeInventoryWorkbookExportService;
    private final PaymentClearanceWorkbookExportService paymentClearanceWorkbookExportService;
    private final ProductionAssignmentWorkbookExportService productionAssignmentWorkbookExportService;
    private final RawMaterialPurchaseWorkbookExportService rawMaterialPurchaseWorkbookExportService;
    private final SalesWorkbenchWorkbookExportService salesWorkbenchWorkbookExportService;
    private final SalesOrderExcelImportService salesOrderExcelImportService;
    private final InternalAccountAcceptanceImportService internalAccountAcceptanceImportService;
    private final InternalAccountCompositeProcessingImportService internalAccountCompositeProcessingImportService;
    private final InternalAccountDyeingProcessingImportService internalAccountDyeingProcessingImportService;
    private final InternalAccountFinishingProcessingImportService internalAccountFinishingProcessingImportService;
    private final InternalAccountGreigeFabricImportService internalAccountGreigeFabricImportService;
    private final InternalAccountPaymentImportService internalAccountPaymentImportService;
    private final InternalAccountRawMaterialPurchaseImportService internalAccountRawMaterialPurchaseImportService;
    private final InternalAccountReceiptImportService internalAccountReceiptImportService;
    private final InvoiceReceiptHistoryImportService invoiceReceiptHistoryImportService;
    private final LegacyPaymentClearanceImportService legacyPaymentClearanceImportService;
    private final AuthorizationService authorizationService;
    private final SalesOrderEntityRepository salesOrders;
    private final SalesOrderItemEntityRepository salesOrderItems;
    private final SalesOrderColorEntityRepository salesOrderColors;
    private final ProductionTaskEntityRepository productionTasks;
    private final ProductionAssignmentEntityRepository productionAssignments;
    private final LossReviewEntityRepository lossReviews;
    private final APVoucherEntityRepository apVouchers;
    private final PaymentRecordEntityRepository paymentRecords;
    private final ReceiptRecordEntityRepository receiptRecords;
    private final InvoiceReceiptRecordEntityRepository invoiceReceiptRecords;
    private final InvoiceRecordEntityRepository invoiceRecords;
    private final AcceptanceRecordEntityRepository acceptanceRecords;
    private final RawMaterialPurchaseRecordEntityRepository rawMaterialPurchaseRecords;
    private final GreigeFabricRecordEntityRepository greigeFabricRecords;
    private final DyeingProcessingRecordEntityRepository dyeingProcessingRecords;
    private final FinishingProcessingRecordEntityRepository finishingProcessingRecords;
    private final CompositeProcessingRecordEntityRepository compositeProcessingRecords;
    private final QualityInspectionEntityRepository qualityInspections;
    private final ReworkSettlementRecordEntityRepository reworkSettlementRecords;
    private final FinancePendingReworkCandidateEntityRepository financePendingReworkCandidates;
    private final BatchInboundEntityRepository batchInbounds;
    private final BatchLotEntityRepository batchLots;
    private final DeliveryOrderEntityRepository deliveryOrders;
    private final StockLedgerEntryEntityRepository stockLedgerEntries;
    private final CustomerRepository customers;

    public WorkflowController(
            TextileErpFacade facade,
            ColorInventorySummaryWorkbookExportService colorInventorySummaryWorkbookExportService,
            DeliveryOrderWorkbookExportService deliveryOrderWorkbookExportService,
            DyeingProcessWorkbookExportService dyeingProcessWorkbookExportService,
            DyeingProcessTrackingWorkbookExportService dyeingProcessTrackingWorkbookExportService,
            DyeingReturnReconciliationWorkbookExportService dyeingReturnReconciliationWorkbookExportService,
            DyeingShipmentWorkbookExportService dyeingShipmentWorkbookExportService,
            FinanceWorkbenchWorkbookExportService financeWorkbenchWorkbookExportService,
            GreigeFabricWorkbookExportService greigeFabricWorkbookExportService,
            GreigeInventoryWorkbookExportService greigeInventoryWorkbookExportService,
            PaymentClearanceWorkbookExportService paymentClearanceWorkbookExportService,
            ProductionAssignmentWorkbookExportService productionAssignmentWorkbookExportService,
            RawMaterialPurchaseWorkbookExportService rawMaterialPurchaseWorkbookExportService,
            SalesWorkbenchWorkbookExportService salesWorkbenchWorkbookExportService,
            SalesOrderExcelImportService salesOrderExcelImportService,
            InternalAccountAcceptanceImportService internalAccountAcceptanceImportService,
            InternalAccountCompositeProcessingImportService internalAccountCompositeProcessingImportService,
            InternalAccountDyeingProcessingImportService internalAccountDyeingProcessingImportService,
            InternalAccountFinishingProcessingImportService internalAccountFinishingProcessingImportService,
            InternalAccountGreigeFabricImportService internalAccountGreigeFabricImportService,
            InternalAccountPaymentImportService internalAccountPaymentImportService,
            InternalAccountRawMaterialPurchaseImportService internalAccountRawMaterialPurchaseImportService,
            InternalAccountReceiptImportService internalAccountReceiptImportService,
            InvoiceReceiptHistoryImportService invoiceReceiptHistoryImportService,
            LegacyPaymentClearanceImportService legacyPaymentClearanceImportService,
            AuthorizationService authorizationService,
            SalesOrderEntityRepository salesOrders,
            SalesOrderItemEntityRepository salesOrderItems,
            SalesOrderColorEntityRepository salesOrderColors,
            ProductionTaskEntityRepository productionTasks,
            ProductionAssignmentEntityRepository productionAssignments,
            LossReviewEntityRepository lossReviews,
            APVoucherEntityRepository apVouchers,
            PaymentRecordEntityRepository paymentRecords,
            ReceiptRecordEntityRepository receiptRecords,
            InvoiceReceiptRecordEntityRepository invoiceReceiptRecords,
            InvoiceRecordEntityRepository invoiceRecords,
            AcceptanceRecordEntityRepository acceptanceRecords,
            RawMaterialPurchaseRecordEntityRepository rawMaterialPurchaseRecords,
            GreigeFabricRecordEntityRepository greigeFabricRecords,
            DyeingProcessingRecordEntityRepository dyeingProcessingRecords,
            FinishingProcessingRecordEntityRepository finishingProcessingRecords,
            CompositeProcessingRecordEntityRepository compositeProcessingRecords,
            QualityInspectionEntityRepository qualityInspections,
            ReworkSettlementRecordEntityRepository reworkSettlementRecords,
            FinancePendingReworkCandidateEntityRepository financePendingReworkCandidates,
            BatchInboundEntityRepository batchInbounds,
            BatchLotEntityRepository batchLots,
            DeliveryOrderEntityRepository deliveryOrders,
            StockLedgerEntryEntityRepository stockLedgerEntries,
            CustomerRepository customers) {
        this.facade = facade;
        this.colorInventorySummaryWorkbookExportService = colorInventorySummaryWorkbookExportService;
        this.deliveryOrderWorkbookExportService = deliveryOrderWorkbookExportService;
        this.dyeingProcessWorkbookExportService = dyeingProcessWorkbookExportService;
        this.dyeingProcessTrackingWorkbookExportService = dyeingProcessTrackingWorkbookExportService;
        this.dyeingReturnReconciliationWorkbookExportService = dyeingReturnReconciliationWorkbookExportService;
        this.dyeingShipmentWorkbookExportService = dyeingShipmentWorkbookExportService;
        this.financeWorkbenchWorkbookExportService = financeWorkbenchWorkbookExportService;
        this.greigeFabricWorkbookExportService = greigeFabricWorkbookExportService;
        this.greigeInventoryWorkbookExportService = greigeInventoryWorkbookExportService;
        this.paymentClearanceWorkbookExportService = paymentClearanceWorkbookExportService;
        this.productionAssignmentWorkbookExportService = productionAssignmentWorkbookExportService;
        this.rawMaterialPurchaseWorkbookExportService = rawMaterialPurchaseWorkbookExportService;
        this.salesWorkbenchWorkbookExportService = salesWorkbenchWorkbookExportService;
        this.salesOrderExcelImportService = salesOrderExcelImportService;
        this.internalAccountAcceptanceImportService = internalAccountAcceptanceImportService;
        this.internalAccountCompositeProcessingImportService = internalAccountCompositeProcessingImportService;
        this.internalAccountDyeingProcessingImportService = internalAccountDyeingProcessingImportService;
        this.internalAccountFinishingProcessingImportService = internalAccountFinishingProcessingImportService;
        this.internalAccountGreigeFabricImportService = internalAccountGreigeFabricImportService;
        this.internalAccountPaymentImportService = internalAccountPaymentImportService;
        this.internalAccountRawMaterialPurchaseImportService = internalAccountRawMaterialPurchaseImportService;
        this.internalAccountReceiptImportService = internalAccountReceiptImportService;
        this.invoiceReceiptHistoryImportService = invoiceReceiptHistoryImportService;
        this.legacyPaymentClearanceImportService = legacyPaymentClearanceImportService;
        this.authorizationService = authorizationService;
        this.salesOrders = salesOrders;
        this.salesOrderItems = salesOrderItems;
        this.salesOrderColors = salesOrderColors;
        this.productionTasks = productionTasks;
        this.productionAssignments = productionAssignments;
        this.lossReviews = lossReviews;
        this.apVouchers = apVouchers;
        this.paymentRecords = paymentRecords;
        this.receiptRecords = receiptRecords;
        this.invoiceReceiptRecords = invoiceReceiptRecords;
        this.invoiceRecords = invoiceRecords;
        this.acceptanceRecords = acceptanceRecords;
        this.rawMaterialPurchaseRecords = rawMaterialPurchaseRecords;
        this.greigeFabricRecords = greigeFabricRecords;
        this.dyeingProcessingRecords = dyeingProcessingRecords;
        this.finishingProcessingRecords = finishingProcessingRecords;
        this.compositeProcessingRecords = compositeProcessingRecords;
        this.qualityInspections = qualityInspections;
        this.reworkSettlementRecords = reworkSettlementRecords;
        this.financePendingReworkCandidates = financePendingReworkCandidates;
        this.batchInbounds = batchInbounds;
        this.batchLots = batchLots;
        this.deliveryOrders = deliveryOrders;
        this.stockLedgerEntries = stockLedgerEntries;
        this.customers = customers;
    }

    private String resolveCustomerName(String code) {
        if (code == null || code.isBlank()) {
            return "";
        }
        return customers.findById(code)
                .map(CustomerEntity::toDomain)
                .map(Customer::name)
                .orElse(code);
    }

    private SalesOrder findSalesOrder(String orderNo) {
        return salesOrders.findById(orderNo)
                .map(entity -> entity.toDomain(loadSalesOrderItems(orderNo)))
                .orElse(null);
    }

    private SalesOrder requireSalesOrder(String orderNo) {
        SalesOrder salesOrder = findSalesOrder(orderNo);
        if (salesOrder == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "SALES_ORDER_NOT_FOUND", "销售订单不存在: " + orderNo);
        }
        return salesOrder;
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

    private String generateOrderNo() {
        String prefix = "SO-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-";
        return salesOrders.findTopByOrderNoStartingWithOrderByOrderNoDesc(prefix)
                .map(SalesOrderEntity::orderNo)
                .map(no -> nextOrderNo(prefix, no))
                .orElse(prefix + "001");
    }

    private String nextOrderNo(String prefix, String lastNo) {
        try {
            int seq = Integer.parseInt(lastNo.substring(prefix.length()));
            return prefix + String.format("%03d", seq + 1);
        } catch (NumberFormatException | IndexOutOfBoundsException exception) {
            return prefix + "001";
        }
    }

    @PostMapping("/inventory/opening-batches")
    @ResponseStatus(HttpStatus.CREATED)
    public void registerOpeningBatch(@Valid @RequestBody OpeningBatchRequest request) {
        authorizationService.requirePermission("inventory:opening-batch:create");
        authorizationService.assertWarehouseScope(request.warehouseCode());
        facade.registerOpeningBatch(
                request.itemCode(),
                request.warehouseCode(),
                request.batchNo(),
                request.quantity(),
                request.unitCost());
    }

    @PostMapping("/sales-orders")
    @ResponseStatus(HttpStatus.CREATED)
    public SalesOrderResponse createSalesOrder(@Valid @RequestBody CreateSalesOrderRequest request) {
        authorizationService.requirePermission("sales-order:create");
        authorizationService.assertSalespersonScope(request.salesperson());
        String orderNo = request.orderNo() == null || request.orderNo().isBlank()
                ? generateOrderNo()
                : request.orderNo().trim();
        List<SalesOrder.Item> items = request.items().stream()
                .map(item -> new SalesOrder.Item(
                        item.styleNo(),
                        item.fabricType(),
                        item.yarnSpec(),
                        item.process(),
                        item.productName(),
                        item.colors().stream()
                                .map(color -> new SalesOrder.Color(
                                        color.itemCode(),
                                        color.colorName(),
                                        color.colorCode(),
                                        color.orderedQty(),
                                        color.unitPrice(),
                                        null))
                                .toList()))
                .toList();
        SalesOrder salesOrder = facade.createSalesOrder(
                orderNo,
                request.orderDate(),
                request.customerCode(),
                request.salesperson(),
                request.deliveryDueDate(),
                request.orderWeightKg(),
                request.orderAmount(),
                request.remark(),
                items);
        return new SalesOrderResponse(
                salesOrder.orderNo(),
                salesOrder.orderDate() == null ? null : salesOrder.orderDate().toString(),
                salesOrder.customerCode(),
                resolveCustomerName(salesOrder.customerCode()),
                salesOrder.salesperson(),
                salesOrder.deliveryDueDate() == null ? null : salesOrder.deliveryDueDate().toString(),
                salesOrder.actualDeliveryDate() == null ? null : salesOrder.actualDeliveryDate().toString(),
                formatOptionalDecimal(salesOrder.orderWeightKg()),
                formatOptionalDecimal(salesOrder.orderAmount()),
                salesOrder.remark(),
                salesOrder.status(),
                salesOrder.items());
    }

    @PostMapping(value = "/sales-orders/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public SalesOrderImportResponse importSalesOrders(@RequestParam("file") MultipartFile file) throws Exception {
        authorizationService.requirePermission(SALES_CREATE_PERMISSION);
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "请上传客户订单总表 Excel 文件");
        }

        AuthenticatedUser currentUser = authorizationService.currentUser();
        List<SalesOrderExcelImportService.ImportedSalesOrder> importedOrders =
                salesOrderExcelImportService.parse(file.getInputStream(), currentUser.displayName());

        List<SalesOrderImportOrderResponse> createdOrders = new ArrayList<>();
        int importedLines = 0;
        for (SalesOrderExcelImportService.ImportedSalesOrder importedOrder : importedOrders) {
            if (salesOrders.existsById(importedOrder.orderNo())) {
                throw new ApiException(
                        HttpStatus.CONFLICT,
                        "SALES_ORDER_EXISTS",
                        "销售订单已存在，不能重复导入: " + importedOrder.orderNo());
            }
            SalesOrder salesOrder = facade.createSalesOrder(
                    importedOrder.orderNo(),
                    importedOrder.orderDate(),
                    importedOrder.customerCode(),
                    importedOrder.salesperson(),
                    importedOrder.deliveryDueDate(),
                    importedOrder.orderWeightKg(),
                    importedOrder.orderAmount(),
                    "",
                    importedOrder.items());
            importedLines += salesOrder.items().size();
            createdOrders.add(new SalesOrderImportOrderResponse(
                    salesOrder.orderNo(),
                    salesOrder.customerCode(),
                    salesOrder.items().size()));
        }

        return new SalesOrderImportResponse(createdOrders.size(), importedLines, createdOrders);
    }

    @GetMapping("/sales-workbench")
    public SalesWorkbenchResponse getSalesWorkbench() {
        authorizationService.requireAnyPermission(
                SALES_ROUTE_PERMISSION,
                SALES_CREATE_PERMISSION);
        return buildSalesWorkbench();
    }

    @GetMapping("/sales-orders/page")
    public PageResponse<SalesWorkbenchOrderResponse> getSalesOrdersPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requireAnyPermission(
                SALES_ROUTE_PERMISSION,
                SALES_CREATE_PERMISSION);
        var pageResult = salesOrders.findAllByOrderByOrderDateDescOrderNoDesc(PageRequest.of(page - 1, size));
        List<SalesWorkbenchOrderResponse> items = pageResult.getContent().stream()
                .map(entity -> findSalesOrder(entity.orderNo()))
                .map(order -> {
                    BigDecimal totalOrderedQty = order.items().stream()
                            .flatMap(item -> item.colors().stream())
                            .map(SalesOrder.Color::orderedQty)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal totalDeliveredQty = order.deliveredQuantities().values().stream()
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new SalesWorkbenchOrderResponse(
                            order.orderNo(),
                            order.orderDate() == null ? null : order.orderDate().toString(),
                            order.customerCode(),
                            resolveCustomerName(order.customerCode()),
                            order.salesperson(),
                            order.deliveryDueDate() == null ? null : order.deliveryDueDate().toString(),
                            order.actualDeliveryDate() == null ? null : order.actualDeliveryDate().toString(),
                            formatOptionalDecimal(order.orderWeightKg()),
                            formatOptionalDecimal(order.orderAmount()),
                            normalizeText(order.remark()),
                            order.items().isEmpty()
                                    ? ""
                                    : order.items().size() == 1
                                            ? formatItemSummary(order.items().get(0))
                                            : formatItemSummary(order.items().get(0)) + " 等 " + order.items().size() + " 款",
                            order.items().size(),
                            formatDecimal(totalOrderedQty),
                            formatDecimal(totalDeliveredQty),
                            normalizeText(order.plannedBy()),
                            formatDecimal(DecimalSupport.zero()),
                            formatDecimal(DecimalSupport.zero()),
                            order.status().name());
                })
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping(
            value = "/sales-workbench/workbook",
            produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public ResponseEntity<byte[]> exportSalesWorkbenchWorkbook() {
        authorizationService.requireAnyPermission(
                SALES_ROUTE_PERMISSION,
                SALES_CREATE_PERMISSION);
        AuthenticatedUser currentUser = authorizationService.currentUser();
        List<SalesOrder> visibleOrders = listVisibleSalesOrders(currentUser);
        Map<String, String> instructionSheetNosByOrderNo = buildInstructionSheetNosByOrderNo();
        List<SalesWorkbenchWorkbookExportService.SalesWorkbenchWorkbookRow> rows = new ArrayList<>();

        for (SalesOrder salesOrder : visibleOrders) {
            String instructionSheetNos = instructionSheetNosByOrderNo.getOrDefault(salesOrder.orderNo(), "");
            for (SalesOrder.Item item : salesOrder.items()) {
                for (SalesOrder.Color color : item.colors()) {
                    rows.add(new SalesWorkbenchWorkbookExportService.SalesWorkbenchWorkbookRow(
                            salesOrder.orderNo(),
                            salesOrder.orderDate() == null ? "" : salesOrder.orderDate().toString(),
                            salesOrder.customerCode(),
                            itemProductName(item),
                            normalizeText(color.colorName()),
                            normalizeText(color.colorCode()),
                            formatDecimal(color.orderedQty()),
                            formatOptionalDecimal(salesOrder.orderWeightKg()),
                            formatDecimal(color.unitPrice()),
                            formatOptionalDecimal(salesOrder.orderAmount()),
                            salesOrder.deliveryDueDate() == null ? "" : salesOrder.deliveryDueDate().toString(),
                            salesOrder.actualDeliveryDate() == null ? "" : salesOrder.actualDeliveryDate().toString(),
                            salesOrder.status().name(),
                            instructionSheetNos,
                            salesOrder.remark()));
                }
            }
        }

        byte[] workbookBytes = salesWorkbenchWorkbookExportService.export(rows);
        String fileName = "customer-sales-orders.xlsx";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentLength(workbookBytes.length)
                .body(workbookBytes);
    }

    @GetMapping("/production-assignment-workbench")
    public ProductionAssignmentWorkbenchResponse getProductionAssignmentWorkbench() {
        authorizationService.requirePermission(PRODUCTION_ASSIGNMENT_WORKBENCH_VIEW_PERMISSION);
        return buildProductionAssignmentWorkbench();
    }

    @GetMapping("/production-assignment-issued-records/page")
    public PageResponse<ProductionAssignmentRowResponse> getProductionAssignmentIssuedRecordsPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(PRODUCTION_ASSIGNMENT_WORKBENCH_VIEW_PERMISSION);
        Map<String, List<ProductionTask>> tasksByOrderNo = productionTasks.findAll(
                        Sort.by(Sort.Direction.ASC, "taskNo"))
                .stream()
                .map(entity -> entity.toDomain())
                .collect(Collectors.groupingBy(
                        ProductionTask::salesOrderNo,
                        LinkedHashMap::new,
                        Collectors.toList()));

        var pageResult = productionAssignments.findAllByOrderByIssuedAtDescAssignmentNoDesc(PageRequest.of(page - 1, size));
        List<ProductionAssignmentRowResponse> items = pageResult.getContent().stream()
                .map(entity -> entity.toDomain())
                .map(assignment -> toProductionAssignmentRowResponse(
                        assignment,
                        tasksByOrderNo.getOrDefault(assignment.salesOrderNo(), List.of())))
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping("/production-assignment-pending-orders/page")
    public PageResponse<ProductionAssignmentPendingOrderResponse> getProductionAssignmentPendingOrdersPage(
            @RequestParam String mode,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(PRODUCTION_ASSIGNMENT_WORKBENCH_VIEW_PERMISSION);
        var pageable = PageRequest.of(page - 1, size);
        var pageResult = switch (mode) {
            case "pending-loss-review" -> salesOrders.findPendingLossReviewOrders(SalesOrder.Status.PLANNED, pageable);
            case "ready-to-issue" -> salesOrders.findReadyToIssueOrders(SalesOrder.Status.PLANNED, pageable);
            default -> salesOrders.findAllByStatusOrderByOrderDateDescOrderNoDesc(SalesOrder.Status.PLANNED, pageable);
        };

        List<ProductionAssignmentPendingOrderResponse> items = pageResult.getContent().stream()
                .map(entity -> findSalesOrder(entity.orderNo()))
                .map(this::toProductionAssignmentPendingOrderResponse)
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping("/production-assignment-demands/page")
    public PageResponse<ProductionAssignmentDemandResponse> getProductionAssignmentDemandsPage(
            @RequestParam String orderNo,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(PRODUCTION_ASSIGNMENT_WORKBENCH_VIEW_PERMISSION);
        List<ProductionAssignmentDemandResponse> allItems = facade.previewProductionDemands(orderNo).stream()
                .map(this::toProductionAssignmentDemandResponse)
                .toList();
        int safePage = Math.max(page, 1);
        int safeSize = Math.max(size, 1);
        int fromIndex = Math.min((safePage - 1) * safeSize, allItems.size());
        int toIndex = Math.min(fromIndex + safeSize, allItems.size());
        List<ProductionAssignmentDemandResponse> items = allItems.subList(fromIndex, toIndex);
        int totalPages = allItems.isEmpty() ? 0 : (int) Math.ceil((double) allItems.size() / safeSize);
        return toPageResponse(safePage, safeSize, allItems.size(), totalPages, items);
    }

    @PostMapping(
            value = "/sales-orders/{orderNo}/production-assignment-workbook",
            produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public ResponseEntity<byte[]> exportProductionAssignmentWorkbook(
            @PathVariable String orderNo,
            @Valid @RequestBody CreateProductionAssignmentRequest request) {
        authorizationService.requirePermission(PRODUCTION_ASSIGNMENT_CREATE_PERMISSION);
        ProductionAssignmentWorkbookExportService.ProductionAssignmentWorkbookData workbookData =
                buildProductionAssignmentWorkbookData(orderNo, request, "导出");
        byte[] workbookBytes = productionAssignmentWorkbookExportService.export(workbookData);

        String fileName = orderNo + "-production-assignment.xlsx";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentLength(workbookBytes.length)
                .body(workbookBytes);
    }

    @PostMapping(
            value = "/sales-orders/{orderNo}/production-assignment-print",
            produces = "text/html;charset=UTF-8")
    public ResponseEntity<String> printProductionAssignment(
            @PathVariable String orderNo,
            @Valid @RequestBody CreateProductionAssignmentRequest request) {
        authorizationService.requirePermission(PRODUCTION_ASSIGNMENT_CREATE_PERMISSION);
        ProductionAssignmentWorkbookExportService.ProductionAssignmentWorkbookData workbookData =
                buildProductionAssignmentWorkbookData(orderNo, request, "打印");
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(buildProductionAssignmentPrintHtml(workbookData));
    }

    @GetMapping(
            value = "/sales-orders/{orderNo}/color-summary-workbook",
            produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public ResponseEntity<byte[]> exportColorInventorySummaryWorkbook(@PathVariable String orderNo) {
        authorizationService.requirePermission(PRODUCTION_ASSIGNMENT_CREATE_PERMISSION);
        ColorInventorySummaryWorkbookExportService.ColorInventorySummaryWorkbookData workbookData =
                buildColorInventorySummaryWorkbookData(orderNo);
        byte[] workbookBytes = colorInventorySummaryWorkbookExportService.export(workbookData);

        String fileName = orderNo + "-color-summary.xlsx";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentLength(workbookBytes.length)
                .body(workbookBytes);
    }

    @GetMapping(
            value = "/sales-orders/{orderNo}/color-summary-print",
            produces = "text/html;charset=UTF-8")
    public ResponseEntity<String> printColorInventorySummary(@PathVariable String orderNo) {
        authorizationService.requirePermission(PRODUCTION_ASSIGNMENT_CREATE_PERMISSION);
        ColorInventorySummaryWorkbookExportService.ColorInventorySummaryWorkbookData workbookData =
                buildColorInventorySummaryWorkbookData(orderNo);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(buildColorInventorySummaryPrintHtml(workbookData));
    }

    @GetMapping(
            value = "/sales-orders/{orderNo}/greige-fabric-workbook",
            produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public ResponseEntity<byte[]> exportGreigeFabricWorkbook(@PathVariable String orderNo) {
        authorizationService.requirePermission(PRODUCTION_ASSIGNMENT_CREATE_PERMISSION);
        GreigeFabricWorkbookExportService.GreigeFabricWorkbookData workbookData =
                buildGreigeFabricWorkbookData(orderNo);
        byte[] workbookBytes = greigeFabricWorkbookExportService.export(workbookData);

        String fileName = orderNo + "-greige-fabric.xlsx";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentLength(workbookBytes.length)
                .body(workbookBytes);
    }

    @GetMapping(
            value = "/sales-orders/{orderNo}/greige-fabric-print",
            produces = "text/html;charset=UTF-8")
    public ResponseEntity<String> printGreigeFabric(@PathVariable String orderNo) {
        authorizationService.requirePermission(PRODUCTION_ASSIGNMENT_CREATE_PERMISSION);
        GreigeFabricWorkbookExportService.GreigeFabricWorkbookData workbookData =
                buildGreigeFabricWorkbookData(orderNo);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(buildGreigeFabricPrintHtml(workbookData));
    }

    @GetMapping(
            value = "/sales-orders/{orderNo}/raw-material-purchase-workbook",
            produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public ResponseEntity<byte[]> exportRawMaterialPurchaseWorkbook(@PathVariable String orderNo) {
        authorizationService.requirePermission(PRODUCTION_ASSIGNMENT_CREATE_PERMISSION);
        RawMaterialPurchaseWorkbookExportService.RawMaterialPurchaseWorkbookData workbookData =
                buildRawMaterialPurchaseWorkbookData(orderNo);
        byte[] workbookBytes = rawMaterialPurchaseWorkbookExportService.export(workbookData);

        String fileName = orderNo + "-raw-material-purchase.xlsx";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentLength(workbookBytes.length)
                .body(workbookBytes);
    }

    @GetMapping(
            value = "/sales-orders/{orderNo}/raw-material-purchase-print",
            produces = "text/html;charset=UTF-8")
    public ResponseEntity<String> printRawMaterialPurchase(@PathVariable String orderNo) {
        authorizationService.requirePermission(PRODUCTION_ASSIGNMENT_CREATE_PERMISSION);
        RawMaterialPurchaseWorkbookExportService.RawMaterialPurchaseWorkbookData workbookData =
                buildRawMaterialPurchaseWorkbookData(orderNo);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(buildRawMaterialPurchasePrintHtml(workbookData));
    }

    @PostMapping("/sales-orders/{orderNo}/loss-reviews")
    @ResponseStatus(HttpStatus.CREATED)
    public LossReviewCreateResponse createLossReview(
            @PathVariable String orderNo,
            @Valid @RequestBody CreateLossReviewRequest request) {
        authorizationService.requirePermission(PRODUCTION_ASSIGNMENT_CREATE_PERMISSION);
        LossReview review = facade.createLossReview(
                orderNo,
                request.lossRate(),
                authorizationService.currentUser().displayName(),
                request.note());
        List<ProductionDemand> demands = facade.previewProductionDemands(orderNo);
        return new LossReviewCreateResponse(
                review.reviewNo(),
                review.salesOrderNo(),
                review.reviewedBy(),
                formatDecimal(review.lossRate()),
                formatDecimal(review.totalShortageQty()),
                review.note(),
                review.reviewedAt() == null ? null : review.reviewedAt().toString(),
                demands.stream()
                        .map(this::toProductionAssignmentDemandResponse)
                        .toList());
    }

    @PostMapping("/sales-orders/{orderNo}/planning-confirmations")
    @ResponseStatus(HttpStatus.CREATED)
    public PlanningConfirmationResponse confirmPlanning(
            @PathVariable String orderNo,
            @Valid @RequestBody CreatePlanningConfirmationRequest request) {
        authorizationService.requirePermission(DELIVERY_ORDER_CREATE_PERMISSION);
        SalesOrder salesOrder = facade.confirmPlanning(
                orderNo,
                authorizationService.currentUser().displayName(),
                request.note());
        List<ProductionDemand> demands = facade.previewProductionDemands(orderNo);
        BigDecimal shortageQty = demands.stream()
                .map(ProductionDemand::shortageQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
        return new PlanningConfirmationResponse(
                salesOrder.orderNo(),
                salesOrder.status().name(),
                salesOrder.plannedBy(),
                salesOrder.planningNote(),
                salesOrder.plannedAt() == null ? null : salesOrder.plannedAt().toString(),
                formatDecimal(shortageQty),
                demands.stream()
                        .map(this::toProductionAssignmentDemandResponse)
                        .toList());
    }

    @PostMapping("/sales-orders/{orderNo}/confirm")
    public void confirmSalesOrder(@PathVariable String orderNo) {
        throw new ApiException(
                HttpStatus.GONE,
                "LEGACY_API_REMOVED",
                "旧销售确认接口已下线，请先完成理单确认，再使用生产任务下达接口");
    }

    @PostMapping("/sales-orders/{orderNo}/production-assignments")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductionAssignmentIssueResponse createProductionAssignment(
            @PathVariable String orderNo,
            @Valid @RequestBody CreateProductionAssignmentRequest request) {
        authorizationService.requirePermission(PRODUCTION_ASSIGNMENT_CREATE_PERMISSION);
        ProductionAssignmentIssueResult result = facade.createProductionAssignment(
                orderNo,
                request.lossReviewNo(),
                request.instructionSheetNo(),
                request.embryoDetailNo(),
                authorizationService.currentUser().displayName(),
                request.lossRate(),
                request.merchandiser(),
                request.note());
        return new ProductionAssignmentIssueResponse(
                result.assignment().assignmentNo(),
                result.assignment().salesOrderNo(),
                normalizeText(result.assignment().lossReviewNo()),
                result.assignment().instructionSheetNo(),
                result.assignment().embryoDetailNo(),
                result.assignment().issuedBy(),
                result.assignment().merchandiser(),
                formatDecimal(result.assignment().lossRate()),
                formatDecimal(result.assignment().totalShortageQty()),
                formatDecimal(result.assignment().totalPlannedInputQty()),
                result.assignment().note(),
                result.assignment().issuedAt() == null ? null : result.assignment().issuedAt().toString(),
                result.demands().stream()
                        .map(this::toProductionAssignmentDemandResponse)
                        .toList(),
                result.tasks().stream()
                        .map(task -> new ProductionTaskResponse(
                                task.taskNo(),
                                task.salesOrderNo(),
                                task.itemCode(),
                                task.merchandiser(),
                                task.shortageQty(),
                                task.lossRate(),
                                task.plannedInputQty(),
                                task.status()))
                        .toList());
    }

    @PostMapping("/production-tasks/{taskNo}/process-reports")
    @ResponseStatus(HttpStatus.CREATED)
    public void reportProcess(
            @PathVariable String taskNo,
            @Valid @RequestBody ProcessReportRequest request) {
        authorizationService.requirePermission("production-task:report-process");
        authorizationService.assertTaskScope(taskNo);
        facade.reportProcess(
                taskNo,
                request.processType(),
                request.finishingSubProcess(),
                request.outsourceFactory(),
                request.batchNo(),
                request.inputQty(),
                request.outputQty(),
                request.processingFee(),
                request.note());
    }

    @PutMapping("/production-tasks/{taskNo}/process-reports/{reportNo}/reconciliation-status")
    public ProcessReportReconciliationStatusResponse updateProcessReportReconciliationStatus(
            @PathVariable String taskNo,
            @PathVariable String reportNo,
            @Valid @RequestBody UpdateProcessReportReconciliationStatusRequest request) {
        authorizationService.requirePermission("production-task:report-process");
        authorizationService.assertTaskScope(taskNo);
        OutsourceProcessReport updatedReport = facade.updateProcessReportReconciliationStatus(
                taskNo,
                reportNo,
                request.reconciliationStatus());
        return new ProcessReportReconciliationStatusResponse(
                updatedReport.reportNo(),
                updatedReport.reconciliationStatus().name());
    }

    @PostMapping("/production-tasks/{taskNo}/process-reports/{reportNo}/reworks")
    @ResponseStatus(HttpStatus.CREATED)
    public ProcessReworkResponse createProcessRework(
            @PathVariable String taskNo,
            @PathVariable String reportNo,
            @Valid @RequestBody CreateProcessReworkRequest request) {
        authorizationService.requirePermission(PRODUCTION_REPORT_PERMISSION);
        authorizationService.assertTaskScope(taskNo);
        ProcessReworkRecord reworkRecord = facade.createProcessRework(
                taskNo,
                reportNo,
                request.reworkQty(),
                authorizationService.currentUser().displayName(),
                request.note());
        return toProcessReworkResponse(reworkRecord);
    }

    @PutMapping("/production-tasks/{taskNo}/process-reworks/{reworkNo}/return")
    public ProcessReworkResponse returnProcessRework(
            @PathVariable String taskNo,
            @PathVariable String reworkNo) {
        authorizationService.requirePermission(PRODUCTION_REPORT_PERMISSION);
        authorizationService.assertTaskScope(taskNo);
        ProcessReworkRecord reworkRecord = facade.returnProcessRework(
                taskNo,
                reworkNo,
                authorizationService.currentUser().displayName());
        return toProcessReworkResponse(reworkRecord);
    }

    @GetMapping("/production-workbench")
    public ProductionWorkbenchResponse getProductionWorkbench() {
        authorizationService.requireAnyPermission(PRODUCTION_ROUTE_PERMISSION, PRODUCTION_REPORT_PERMISSION);
        return buildProductionWorkbench();
    }

    @GetMapping("/production-tasks/{taskNo}/process-stages")
    public ProductionTaskProcessStagesResponse getProductionTaskProcessStages(@PathVariable String taskNo) {
        authorizationService.requireAnyPermission(PRODUCTION_ROUTE_PERMISSION, PRODUCTION_REPORT_PERMISSION);
        authorizationService.assertTaskScope(taskNo);
        return buildProductionTaskProcessStages(taskNo);
    }

    @GetMapping(
            value = "/production-tasks/{taskNo}/dyeing-process-workbook",
            produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public ResponseEntity<byte[]> exportDyeingProcessWorkbook(@PathVariable String taskNo) {
        authorizationService.requireAnyPermission(PRODUCTION_ROUTE_PERMISSION, PRODUCTION_REPORT_PERMISSION);
        authorizationService.assertTaskScope(taskNo);
        DyeingProcessWorkbookExportService.DyeingProcessWorkbookData workbookData =
                buildDyeingProcessWorkbookData(taskNo);
        byte[] workbookBytes = dyeingProcessWorkbookExportService.export(workbookData);

        String fileName = taskNo + "-dyeing-process.xlsx";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentLength(workbookBytes.length)
                .body(workbookBytes);
    }

    @GetMapping(
            value = "/production-tasks/{taskNo}/dyeing-process-print",
            produces = "text/html;charset=UTF-8")
    public ResponseEntity<String> printDyeingProcess(@PathVariable String taskNo) {
        authorizationService.requireAnyPermission(PRODUCTION_ROUTE_PERMISSION, PRODUCTION_REPORT_PERMISSION);
        authorizationService.assertTaskScope(taskNo);

        DyeingProcessWorkbookExportService.DyeingProcessWorkbookData workbookData =
                buildDyeingProcessWorkbookData(taskNo);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(buildDyeingProcessPrintHtml(workbookData));
    }

    @GetMapping(
            value = "/production-tasks/{taskNo}/dyeing-shipment-workbook",
            produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public ResponseEntity<byte[]> exportDyeingShipmentWorkbook(@PathVariable String taskNo) {
        authorizationService.requireAnyPermission(PRODUCTION_ROUTE_PERMISSION, PRODUCTION_REPORT_PERMISSION);
        authorizationService.assertTaskScope(taskNo);

        DyeingShipmentWorkbookExportService.DyeingShipmentWorkbookData workbookData =
                buildDyeingShipmentWorkbookData(taskNo);
        byte[] workbookBytes = dyeingShipmentWorkbookExportService.export(workbookData);

        String fileName = taskNo + "-dyeing-shipment.xlsx";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentLength(workbookBytes.length)
                .body(workbookBytes);
    }

    @GetMapping(
            value = "/production-tasks/{taskNo}/dyeing-shipment-print",
            produces = "text/html;charset=UTF-8")
    public ResponseEntity<String> printDyeingShipment(@PathVariable String taskNo) {
        authorizationService.requireAnyPermission(PRODUCTION_ROUTE_PERMISSION, PRODUCTION_REPORT_PERMISSION);
        authorizationService.assertTaskScope(taskNo);

        DyeingShipmentWorkbookExportService.DyeingShipmentWorkbookData workbookData =
                buildDyeingShipmentWorkbookData(taskNo);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(buildDyeingShipmentPrintHtml(workbookData));
    }

    @GetMapping(
            value = "/production-tasks/{taskNo}/dyeing-process-tracking-workbook",
            produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public ResponseEntity<byte[]> exportDyeingProcessTrackingWorkbook(@PathVariable String taskNo) {
        authorizationService.requireAnyPermission(PRODUCTION_ROUTE_PERMISSION, PRODUCTION_REPORT_PERMISSION);
        authorizationService.assertTaskScope(taskNo);

        DyeingProcessTrackingWorkbookExportService.DyeingProcessTrackingWorkbookData workbookData =
                buildDyeingProcessTrackingWorkbookData(taskNo);
        byte[] workbookBytes = dyeingProcessTrackingWorkbookExportService.export(workbookData);

        String fileName = taskNo + "-dyeing-process-tracking.xlsx";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentLength(workbookBytes.length)
                .body(workbookBytes);
    }

    @GetMapping(
            value = "/production-tasks/{taskNo}/dyeing-process-tracking-print",
            produces = "text/html;charset=UTF-8")
    public ResponseEntity<String> printDyeingProcessTracking(@PathVariable String taskNo) {
        authorizationService.requireAnyPermission(PRODUCTION_ROUTE_PERMISSION, PRODUCTION_REPORT_PERMISSION);
        authorizationService.assertTaskScope(taskNo);

        DyeingProcessTrackingWorkbookExportService.DyeingProcessTrackingWorkbookData workbookData =
                buildDyeingProcessTrackingWorkbookData(taskNo);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(buildDyeingProcessTrackingPrintHtml(workbookData));
    }

    @GetMapping(
            value = "/production-tasks/{taskNo}/dyeing-return-reconciliation-workbook",
            produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public ResponseEntity<byte[]> exportDyeingReturnReconciliationWorkbook(@PathVariable String taskNo) {
        authorizationService.requireAnyPermission(PRODUCTION_ROUTE_PERMISSION, PRODUCTION_REPORT_PERMISSION);
        authorizationService.assertTaskScope(taskNo);

        DyeingReturnReconciliationWorkbookExportService.DyeingReturnReconciliationWorkbookData workbookData =
                buildDyeingReturnReconciliationWorkbookData(taskNo);
        byte[] workbookBytes = dyeingReturnReconciliationWorkbookExportService.export(workbookData);

        String fileName = taskNo + "-dyeing-return-reconciliation.xlsx";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentLength(workbookBytes.length)
                .body(workbookBytes);
    }

    @GetMapping(
            value = "/production-tasks/{taskNo}/dyeing-return-reconciliation-print",
            produces = "text/html;charset=UTF-8")
    public ResponseEntity<String> printDyeingReturnReconciliation(@PathVariable String taskNo) {
        authorizationService.requireAnyPermission(PRODUCTION_ROUTE_PERMISSION, PRODUCTION_REPORT_PERMISSION);
        authorizationService.assertTaskScope(taskNo);

        DyeingReturnReconciliationWorkbookExportService.DyeingReturnReconciliationWorkbookData workbookData =
                buildDyeingReturnReconciliationWorkbookData(taskNo);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(buildDyeingReturnReconciliationPrintHtml(workbookData));
    }

    @GetMapping("/inventory-workbench")
    public InventoryWorkbenchResponse getInventoryWorkbench() {
        authorizationService.requireAnyPermission(
                INVENTORY_ROUTE_PERMISSION,
                INVENTORY_OPENING_BATCH_PERMISSION,
                INVENTORY_INBOUND_PERMISSION);
        return buildInventoryWorkbench();
    }

    @GetMapping(
            value = "/inventory-workbench/greige-inventory-workbook",
            produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public ResponseEntity<byte[]> exportGreigeInventoryWorkbook() {
        authorizationService.requireAnyPermission(
                INVENTORY_ROUTE_PERMISSION,
                INVENTORY_OPENING_BATCH_PERMISSION,
                INVENTORY_INBOUND_PERMISSION);

        byte[] workbookBytes = greigeInventoryWorkbookExportService.export(
                new GreigeInventoryWorkbookExportService.GreigeInventoryWorkbookData(
                        buildGreigeInventoryWorkbookRows(authorizationService.currentUser())));

        String fileName = "greige-inventory.xlsx";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentLength(workbookBytes.length)
                .body(workbookBytes);
    }

    @PostMapping("/production-tasks/{taskNo}/quality-checks")
    @ResponseStatus(HttpStatus.CREATED)
    public QualityInspection createQualityInspection(
            @PathVariable String taskNo,
            @Valid @RequestBody CreateQualityInspectionRequest request) {
        authorizationService.requirePermission(INVENTORY_INBOUND_PERMISSION);
        authorizationService.assertWarehouseScope(request.warehouseCode());
        return facade.createQualityInspection(
                taskNo,
                request.warehouseCode(),
                request.receivedQty(),
                request.passedQty(),
                request.failedQty(),
                authorizationService.currentUser().displayName());
    }

    @PostMapping("/production-tasks/{taskNo}/expenses")
    @ResponseStatus(HttpStatus.CREATED)
    public APVoucher approveExpense(
            @PathVariable String taskNo,
            @Valid @RequestBody ApproveExpenseRequest request) {
        authorizationService.requirePermission("finance:expense:approve");
        return facade.approveExpense(taskNo, request.category(), request.vendorName(), request.amount(), request.note());
    }

    @PostMapping("/finance/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentRecord recordPayment(@Valid @RequestBody CreatePaymentRequest request) {
        authorizationService.requirePermission(FINANCE_PAYMENT_CREATE_PERMISSION);
        return facade.recordPayment(
                request.paymentNo(),
                request.vendorName(),
                request.relatedVoucherNo(),
                request.paymentDate(),
                request.amount(),
                request.note());
    }

    @GetMapping("/finance/payments/page")
    public PageResponse<FinancePaymentResponse> getFinancePaymentsPage(
            @RequestParam String period,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        java.time.LocalDate startDate = java.time.LocalDate.parse(resolvedPeriod + "-01-01");
        java.time.LocalDate endDate = java.time.LocalDate.parse(resolvedPeriod + "-12-31");
        var pageResult = paymentRecords.findAllByPaymentDateBetweenOrderByPaymentDateDescPaymentNoDesc(
                startDate,
                endDate,
                PageRequest.of(page - 1, size));
        List<FinancePaymentResponse> items = pageResult.getContent().stream()
                .map(PaymentRecordEntity::toDomain)
                .map(record -> new FinancePaymentResponse(
                        record.paymentNo(),
                        record.vendorName(),
                        record.relatedVoucherNo(),
                        record.paymentDate().toString(),
                        formatDecimal(record.amount()),
                        record.note()))
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping("/finance/receipts/page")
    public PageResponse<FinanceReceiptResponse> getFinanceReceiptsPage(
            @RequestParam String period,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        LocalDate startDate = LocalDate.parse(resolvedPeriod + "-01-01");
        LocalDate endDate = LocalDate.parse(resolvedPeriod + "-12-31");
        var pageResult = receiptRecords.findAllByReceiptDateBetweenOrderByReceiptDateDescReceiptNoDesc(
                startDate,
                endDate,
                PageRequest.of(page - 1, size));
        List<FinanceReceiptResponse> items = pageResult.getContent().stream()
                .map(ReceiptRecordEntity::toDomain)
                .map(record -> new FinanceReceiptResponse(
                        record.receiptNo(),
                        record.customerCode(),
                        resolveCustomerName(record.customerCode()),
                        record.relatedInvoiceNo(),
                        record.receiptDate().toString(),
                        formatDecimal(record.amount()),
                        record.note()))
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping("/finance/invoice-receipts/page")
    public PageResponse<FinanceInvoiceReceiptResponse> getFinanceInvoiceReceiptsPage(
            @RequestParam String period,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        LocalDate startDate = LocalDate.parse(resolvedPeriod + "-01-01");
        LocalDate endDate = LocalDate.parse(resolvedPeriod + "-12-31");
        var pageResult = invoiceReceiptRecords.findAllByReceiptDateBetweenOrderByReceiptDateDescReceiptNoDesc(
                startDate,
                endDate,
                PageRequest.of(page - 1, size));
        List<FinanceInvoiceReceiptResponse> items = pageResult.getContent().stream()
                .map(InvoiceReceiptRecordEntity::toDomain)
                .map(record -> new FinanceInvoiceReceiptResponse(
                        record.receiptNo(),
                        record.vendorName(),
                        record.relatedVoucherNo(),
                        record.receiptDate().toString(),
                        formatDecimal(record.amount()),
                        record.note()))
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping("/finance/invoices/page")
    public PageResponse<FinanceInvoiceResponse> getFinanceInvoicesPage(
            @RequestParam String period,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        LocalDate startDate = LocalDate.parse(resolvedPeriod + "-01-01");
        LocalDate endDate = LocalDate.parse(resolvedPeriod + "-12-31");
        var pageResult = invoiceRecords.findAllByInvoiceDateBetweenOrderByInvoiceDateDescInvoiceNoDesc(
                startDate,
                endDate,
                PageRequest.of(page - 1, size));
        List<FinanceInvoiceResponse> items = pageResult.getContent().stream()
                .map(InvoiceRecordEntity::toDomain)
                .map(record -> new FinanceInvoiceResponse(
                        record.invoiceNo(),
                        record.salesOrderNo(),
                        record.customerCode(),
                        resolveCustomerName(record.customerCode()),
                        record.invoiceDate().toString(),
                        formatDecimal(record.amount()),
                        record.note()))
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping("/finance/acceptances/page")
    public PageResponse<FinanceAcceptanceResponse> getFinanceAcceptancesPage(
            @RequestParam String period,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        LocalDate startDate = LocalDate.parse(resolvedPeriod + "-01-01");
        LocalDate endDate = LocalDate.parse(resolvedPeriod + "-12-31");
        var pageResult = acceptanceRecords.findAllByAcceptanceDateBetweenOrderByAcceptanceDateDescAcceptanceNoDesc(
                startDate,
                endDate,
                PageRequest.of(page - 1, size));
        List<FinanceAcceptanceResponse> items = pageResult.getContent().stream()
                .map(AcceptanceRecordEntity::toDomain)
                .map(record -> new FinanceAcceptanceResponse(
                        record.acceptanceNo(),
                        record.customerCode(),
                        resolveCustomerName(record.customerCode()),
                        record.relatedInvoiceNo(),
                        record.acceptanceDate().toString(),
                        record.dueDate().toString(),
                        formatDecimal(record.amount()),
                        record.note()))
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping("/finance/order-profits/page")
    public PageResponse<OrderProfitRowResponse> getFinanceOrderProfitsPage(
            @RequestParam String period,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        LocalDate startDate = LocalDate.parse(resolvedPeriod + "-01-01");
        LocalDate endDate = LocalDate.parse(resolvedPeriod + "-12-31");

        var pageResult = salesOrders.findOrderProfitOrderNos(
                startDate,
                endDate,
                PageRequest.of(page - 1, size));
        List<String> orderNos = pageResult.getContent().stream()
                .map(SalesOrderEntityRepository.OrderProfitOrderNoProjection::getOrderNo)
                .filter(orderNo -> orderNo != null && !orderNo.isBlank())
                .toList();

        List<OrderProfitRowResponse> items = buildOrderProfitRowsByOrderNos(
                orderNos,
                startDate,
                endDate);
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping("/finance/expense-vouchers/page")
    public PageResponse<FinanceExpenseVoucherResponse> getFinanceExpenseVouchersPage(
            @RequestParam String period,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        LocalDate startDate = LocalDate.parse(resolvedPeriod + "-01-01");
        LocalDate endDate = LocalDate.parse(resolvedPeriod + "-12-31");
        var pageResult = apVouchers.findAllByAccountingDateBetweenOrderByAccountingDateDescVoucherNoDesc(
                startDate,
                endDate,
                PageRequest.of(page - 1, size));
        List<FinanceExpenseVoucherResponse> items = pageResult.getContent().stream()
                .map(APVoucherEntity::toDomain)
                .map(voucher -> new FinanceExpenseVoucherResponse(
                        voucher.voucherNo(),
                        voucher.taskNo(),
                        voucher.category().name(),
                        voucher.vendorName(),
                        voucher.accountingDate().toString(),
                        formatDecimal(voucher.amount()),
                        voucher.note()))
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping("/finance/rework-settlements/page")
    public PageResponse<ReworkSettlementResponse> getFinanceReworkSettlementsPage(
            @RequestParam String period,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        LocalDate startDate = LocalDate.parse(resolvedPeriod + "-01-01");
        LocalDate endDate = LocalDate.parse(resolvedPeriod + "-12-31");
        var pageResult = reworkSettlementRecords.findAllBySettlementDateBetweenOrderBySettlementDateDescSettlementNoDesc(
                startDate,
                endDate,
                PageRequest.of(page - 1, size));
        List<ReworkSettlementResponse> items = pageResult.getContent().stream()
                .map(ReworkSettlementRecordEntity::toDomain)
                .map(this::toReworkSettlementResponse)
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping("/finance/pending-rework-candidates/page")
    public PageResponse<PendingReworkCandidateResponse> getFinancePendingReworkCandidatesPage(
            @RequestParam String period,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        LocalDate startDate = LocalDate.parse(resolvedPeriod + "-01-01");
        LocalDate endDate = LocalDate.parse(resolvedPeriod + "-12-31");
        var pageResult = financePendingReworkCandidates
                .findAllByInitiatedAtGreaterThanEqualAndInitiatedAtLessThanOrderByInitiatedAtDescReworkNoDesc(
                        startDate.atStartOfDay(),
                        endDate.plusDays(1L).atStartOfDay(),
                        PageRequest.of(page - 1, size));
        List<PendingReworkCandidateResponse> items = pageResult.getContent().stream()
                .map(this::toPendingReworkCandidateResponse)
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping("/finance/raw-material-purchases/page")
    public PageResponse<FinanceRawMaterialPurchaseResponse> getFinanceRawMaterialPurchasesPage(
            @RequestParam String period,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        LocalDate startDate = LocalDate.parse(resolvedPeriod + "-01-01");
        LocalDate endDate = LocalDate.parse(resolvedPeriod + "-12-31");
        var pageResult = rawMaterialPurchaseRecords.findAllByPurchaseDateBetweenOrderByPurchaseDateDescPurchaseNoDesc(
                startDate,
                endDate,
                PageRequest.of(page - 1, size));
        List<FinanceRawMaterialPurchaseResponse> items = pageResult.getContent().stream()
                .map(RawMaterialPurchaseRecordEntity::toDomain)
                .map(record -> new FinanceRawMaterialPurchaseResponse(
                        record.purchaseNo(),
                        record.purchaseDate().toString(),
                        record.supplierName(),
                        record.specification(),
                        String.valueOf(record.quantityPieces()),
                        formatDecimal(record.weightKg()),
                        formatDecimal(record.unitPrice()),
                        formatDecimal(record.amount()),
                        record.orderNo(),
                        record.note()))
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping("/finance/greige-fabrics/page")
    public PageResponse<FinanceGreigeFabricResponse> getFinanceGreigeFabricsPage(
            @RequestParam String period,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        LocalDate startDate = LocalDate.parse(resolvedPeriod + "-01-01");
        LocalDate endDate = LocalDate.parse(resolvedPeriod + "-12-31");
        var pageResult = greigeFabricRecords.findAllByRecordDateBetweenOrderByRecordDateDescRecordNoDesc(
                startDate,
                endDate,
                PageRequest.of(page - 1, size));
        List<FinanceGreigeFabricResponse> items = pageResult.getContent().stream()
                .map(GreigeFabricRecordEntity::toDomain)
                .map(record -> new FinanceGreigeFabricResponse(
                        record.recordNo(),
                        record.recordDate().toString(),
                        record.vendorName(),
                        record.specification(),
                        String.valueOf(record.packageCount()),
                        formatDecimal(record.weightKg()),
                        formatDecimal(record.unitPrice()),
                        formatDecimal(record.amount()),
                        record.orderNo(),
                        record.note()))
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping("/finance/dyeing-processings/page")
    public PageResponse<FinanceDyeingProcessingResponse> getFinanceDyeingProcessingsPage(
            @RequestParam String period,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        LocalDate startDate = LocalDate.parse(resolvedPeriod + "-01-01");
        LocalDate endDate = LocalDate.parse(resolvedPeriod + "-12-31");
        var pageResult = dyeingProcessingRecords.findAllByRecordDateBetweenOrderByRecordDateDescRecordNoDesc(
                startDate,
                endDate,
                PageRequest.of(page - 1, size));
        List<FinanceDyeingProcessingResponse> items = pageResult.getContent().stream()
                .map(DyeingProcessingRecordEntity::toDomain)
                .map(record -> new FinanceDyeingProcessingResponse(
                        record.recordNo(),
                        record.recordDate().toString(),
                        record.vendorName(),
                        record.fabricName(),
                        record.colorWithStyleNo(),
                        String.valueOf(record.packageCount()),
                        formatDecimal(record.weightKg()),
                        formatDecimal(record.unitPrice()),
                        formatDecimal(record.amount()),
                        record.orderNo(),
                        record.note()))
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping("/finance/finishing-processings/page")
    public PageResponse<FinanceFinishingProcessingResponse> getFinanceFinishingProcessingsPage(
            @RequestParam String period,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        LocalDate startDate = LocalDate.parse(resolvedPeriod + "-01-01");
        LocalDate endDate = LocalDate.parse(resolvedPeriod + "-12-31");
        var pageResult = finishingProcessingRecords.findAllByRecordDateBetweenOrderByRecordDateDescRecordNoDesc(
                startDate,
                endDate,
                PageRequest.of(page - 1, size));
        List<FinanceFinishingProcessingResponse> items = pageResult.getContent().stream()
                .map(FinishingProcessingRecordEntity::toDomain)
                .map(record -> new FinanceFinishingProcessingResponse(
                        record.recordDate().toString(),
                        record.vendorName(),
                        record.specification(),
                        record.colorComposition(),
                        String.valueOf(record.quantityPieces()),
                        formatDecimal(record.weightKg()),
                        formatFinishingUnitPrice(record.unitPrice()),
                        formatDecimal(record.amount()),
                        record.orderNo(),
                        record.note()))
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping("/finance/composite-processings/page")
    public PageResponse<FinanceCompositeProcessingResponse> getFinanceCompositeProcessingsPage(
            @RequestParam String period,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        LocalDate startDate = LocalDate.parse(resolvedPeriod + "-01-01");
        LocalDate endDate = LocalDate.parse(resolvedPeriod + "-12-31");
        var pageResult = compositeProcessingRecords.findAllByRecordDateBetweenOrderByRecordDateDescRecordNoDesc(
                startDate,
                endDate,
                PageRequest.of(page - 1, size));
        List<FinanceCompositeProcessingResponse> items = pageResult.getContent().stream()
                .map(CompositeProcessingRecordEntity::toDomain)
                .map(record -> new FinanceCompositeProcessingResponse(
                        record.recordDate().toString(),
                        record.vendorName(),
                        record.specification(),
                        record.compositeMethod(),
                        formatDecimal(record.quantity()),
                        record.unit(),
                        formatCompositeUnitPrice(record.unitPrice()),
                        formatDecimal(record.amount()),
                        record.orderNo(),
                        record.note()))
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping("/finance/voucher-links/page")
    public PageResponse<FinanceVoucherLinkResponse> getFinanceVoucherLinksPage(
            @RequestParam String period,
            @RequestParam String voucherNo,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        LocalDate startDate = LocalDate.parse(resolvedPeriod + "-01-01");
        LocalDate endDate = LocalDate.parse(resolvedPeriod + "-12-31");
        var pageResult = paymentRecords.findVoucherLinks(
                voucherNo,
                startDate,
                endDate,
                PageRequest.of(page - 1, size));
        List<FinanceVoucherLinkResponse> items = pageResult.getContent().stream()
                .map(row -> new FinanceVoucherLinkResponse(
                        row.getLinkType(),
                        row.getDocumentNo(),
                        row.getRelatedVoucherNo(),
                        row.getLinkDate().toString(),
                        resolveVoucherLinkAmount(row.getLinkType(), row.getDocumentNo())))
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping("/finance/invoice-links/page")
    public PageResponse<FinanceInvoiceLinkResponse> getFinanceInvoiceLinksPage(
            @RequestParam String period,
            @RequestParam String invoiceNo,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        LocalDate startDate = LocalDate.parse(resolvedPeriod + "-01-01");
        LocalDate endDate = LocalDate.parse(resolvedPeriod + "-12-31");
        var pageResult = receiptRecords.findInvoiceLinks(
                invoiceNo,
                startDate,
                endDate,
                PageRequest.of(page - 1, size));
        List<FinanceInvoiceLinkResponse> items = pageResult.getContent().stream()
                .map(row -> new FinanceInvoiceLinkResponse(
                        row.getLinkType(),
                        row.getDocumentNo(),
                        row.getRelatedInvoiceNo(),
                        row.getLinkDate().toString(),
                        resolveInvoiceLinkAmount(row.getLinkType(), row.getDocumentNo())))
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping("/inventory/inbounds/page")
    public PageResponse<InventoryWorkbenchInboundResponse> getInventoryInboundsPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(INVENTORY_ROUTE_PERMISSION);
        AuthenticatedUser currentUser = authorizationService.currentUser();
        var pageResult = batchInbounds.findAllByOrderByInboundDateDescInboundNoDesc(PageRequest.of(page - 1, size));
        List<InventoryWorkbenchInboundResponse> items = pageResult.getContent().stream()
                .map(BatchInboundEntity::toDomain)
                .filter(inbound -> shouldIncludeWarehouseRecord(currentUser, inbound.warehouseCode()))
                .map(inbound -> {
                    BigDecimal availableQty = DecimalSupport.two(stockLedgerEntries.sumQtyByBatchNo(inbound.batchNo()));
                    return new InventoryWorkbenchInboundResponse(
                            inbound.inboundNo(),
                            inbound.qualityInspectionNo(),
                            inbound.taskNo(),
                            inbound.batchNo(),
                            inbound.warehouseCode(),
                            inbound.itemCode(),
                            formatDecimal(inbound.receivedQty()),
                            formatDecimal(inbound.passedQty()),
                            formatDecimal(inbound.failedQty()),
                            formatDecimal(availableQty),
                            inbound.inboundDate() == null ? null : inbound.inboundDate().toString());
                })
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping("/inventory/quality-checks/page")
    public PageResponse<InventoryWorkbenchQualityCheckResponse> getInventoryQualityChecksPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(INVENTORY_ROUTE_PERMISSION);
        AuthenticatedUser currentUser = authorizationService.currentUser();
        var pageResult = qualityInspections.findAllByStatusOrderByInspectionDateDescInspectionNoDesc(
                QualityInspection.Status.PENDING_INBOUND,
                PageRequest.of(page - 1, size));
        List<InventoryWorkbenchQualityCheckResponse> items = pageResult.getContent().stream()
                .map(QualityInspectionEntity::toDomain)
                .filter(inspection -> shouldIncludeWarehouseRecord(currentUser, inspection.warehouseCode()))
                .map(inspection -> new InventoryWorkbenchQualityCheckResponse(
                        inspection.inspectionNo(),
                        inspection.taskNo(),
                        inspection.warehouseCode(),
                        inspection.itemCode(),
                        formatDecimal(inspection.receivedQty()),
                        formatDecimal(inspection.passedQty()),
                        formatDecimal(inspection.failedQty()),
                        inspection.inspectedBy(),
                        inspection.inspectionDate() == null ? null : inspection.inspectionDate().toString()))
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping("/inventory/pending-tasks/page")
    public PageResponse<InventoryWorkbenchPendingTaskResponse> getInventoryPendingTasksPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(INVENTORY_ROUTE_PERMISSION);
        var pageResult = productionTasks.findAllByOrderByTaskNoDesc(PageRequest.of(page - 1, size));
        Collection<String> tasksWithPendingQualityCheck = qualityInspections.findAll().stream()
                .map(QualityInspectionEntity::toDomain)
                .filter(inspection -> inspection.status() == QualityInspection.Status.PENDING_INBOUND)
                .map(QualityInspection::taskNo)
                .toList();
        List<InventoryWorkbenchPendingTaskResponse> items = pageResult.getContent().stream()
                .map(ProductionTaskEntity::toDomain)
                .filter(task -> task.status() != ProductionTask.Status.COMPLETED)
                .map(task -> new java.util.AbstractMap.SimpleEntry<>(task, sumTaskReportedOutputQty(task)))
                .filter(entry -> entry.getValue().compareTo(BigDecimal.ZERO) > 0)
                .filter(entry -> !tasksWithPendingQualityCheck.contains(entry.getKey().taskNo()))
                .map(entry -> new InventoryWorkbenchPendingTaskResponse(
                        entry.getKey().taskNo(),
                        entry.getKey().salesOrderNo(),
                        entry.getKey().itemCode(),
                        entry.getKey().merchandiser(),
                        entry.getKey().status().name(),
                        formatDecimal(entry.getKey().plannedInputQty()),
                        formatDecimal(entry.getValue())))
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping("/production-tasks/page")
    public PageResponse<ProductionWorkbenchTaskResponse> getProductionTasksPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(PRODUCTION_ROUTE_PERMISSION);
        var pageResult = productionTasks.findAllByOrderByTaskNoDesc(PageRequest.of(page - 1, size));
        List<ProductionWorkbenchTaskResponse> items = pageResult.getContent().stream()
                .map(ProductionTaskEntity::toDomain)
                .map(task -> {
                    BigDecimal totalInputQty = task.processReports().stream()
                            .map(OutsourceProcessReport::inputQty)
                            .reduce(DecimalSupport.zero(), BigDecimal::add);
                    BigDecimal totalOutputQty = task.processReports().stream()
                            .map(OutsourceProcessReport::outputQty)
                            .reduce(DecimalSupport.zero(), BigDecimal::add);
                    BigDecimal totalProcessingFee = task.processReports().stream()
                            .map(OutsourceProcessReport::processingFee)
                            .reduce(DecimalSupport.zero(), BigDecimal::add);
                    return new ProductionWorkbenchTaskResponse(
                            task.taskNo(),
                            task.salesOrderNo(),
                            task.itemCode(),
                            task.merchandiser(),
                            task.status().name(),
                            formatDecimal(task.plannedInputQty()),
                            formatDecimal(totalInputQty),
                            formatDecimal(totalOutputQty),
                            formatDecimal(totalProcessingFee),
                            List.of());
                })
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @PostMapping(value = "/finance/payments/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public InternalAccountPaymentImportResponse importInternalAccountPayments(@RequestParam("file") MultipartFile file)
            throws Exception {
        authorizationService.requirePermission(FINANCE_PAYMENT_CREATE_PERMISSION);
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "请上传内账付款记录 Excel 文件");
        }

        InternalAccountPaymentImportService.InternalAccountPaymentImportParseResult parsedResult =
                internalAccountPaymentImportService.parse(file.getInputStream());
        List<PaymentRecord> existingPayments = facade.listPaymentRecords();
        Set<String> knownSignatures = new LinkedHashSet<>();
        for (PaymentRecord payment : existingPayments) {
            knownSignatures.add(internalAccountPaymentBusinessSignature(
                    payment.vendorName(),
                    payment.paymentDate(),
                    payment.amount(),
                    extractInternalPaymentMethod(payment.note()),
                    extractInternalPaymentOrderNo(payment.note()),
                    extractInternalPaymentRemark(payment.note())));
        }

        List<InternalAccountPaymentImportRowResponse> importedRows = new ArrayList<>();
        int skippedRows = 0;
        int nextSequence = nextInternalAccountPaymentSequence(existingPayments);

        for (InternalAccountPaymentImportService.ImportedInternalAccountPaymentRow importedRow : parsedResult.payments()) {
            String signature = internalAccountPaymentBusinessSignature(
                    importedRow.vendorName(),
                    importedRow.paymentDate(),
                    importedRow.amount(),
                    importedRow.paymentMethod(),
                    importedRow.orderNo(),
                    importedRow.remark());
            if (knownSignatures.contains(signature)) {
                skippedRows++;
                continue;
            }

            String year = String.valueOf(importedRow.paymentDate().getYear());
            String paymentNo = "PAY-INNER-%s-%03d".formatted(year, nextSequence);
            String relatedVoucherNo = "INNER-PAY-%s-%03d".formatted(year, nextSequence);
            nextSequence++;

            PaymentRecord payment = facade.recordPayment(
                    paymentNo,
                    importedRow.vendorName(),
                    relatedVoucherNo,
                    importedRow.paymentDate(),
                    importedRow.amount(),
                    buildInternalAccountPaymentNote(importedRow));
            importedRows.add(new InternalAccountPaymentImportRowResponse(
                    payment.paymentNo(),
                    payment.vendorName(),
                    payment.relatedVoucherNo(),
                    payment.paymentDate().toString(),
                    formatDecimal(payment.amount()),
                    payment.note(),
                    importedRow.sourceRowNo()));
            knownSignatures.add(signature);
        }

        return new InternalAccountPaymentImportResponse(
                parsedResult.totalRows(),
                importedRows.size(),
                skippedRows,
                importedRows);
    }

    @PostMapping(value = "/finance/raw-material-purchases/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public InternalAccountRawMaterialPurchaseImportResponse importInternalAccountRawMaterialPurchases(
            @RequestParam("file") MultipartFile file) throws Exception {
        authorizationService.requirePermission(FINANCE_ROUTE_PERMISSION);
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "请上传内账原料采购记录 Excel 文件");
        }

        InternalAccountRawMaterialPurchaseImportService.InternalAccountRawMaterialPurchaseImportParseResult parsedResult =
                internalAccountRawMaterialPurchaseImportService.parse(file.getInputStream());
        List<RawMaterialPurchaseRecord> existingPurchases = facade.listRawMaterialPurchaseRecords();
        Set<String> knownSignatures = new LinkedHashSet<>();
        for (RawMaterialPurchaseRecord purchase : existingPurchases) {
            knownSignatures.add(internalAccountRawMaterialPurchaseBusinessSignature(
                    purchase.purchaseDate(),
                    purchase.supplierName(),
                    purchase.specification(),
                    purchase.quantityPieces(),
                    purchase.weightKg(),
                    purchase.unitPrice(),
                    purchase.amount(),
                    purchase.orderNo(),
                    extractInternalRawMaterialPurchaseRemark(purchase.note())));
        }

        List<InternalAccountRawMaterialPurchaseImportRowResponse> importedRows = new ArrayList<>();
        int skippedRows = 0;
        int nextSequence = nextInternalAccountRawMaterialPurchaseSequence(existingPurchases);

        for (InternalAccountRawMaterialPurchaseImportService.ImportedInternalAccountRawMaterialPurchaseRow importedRow
                : parsedResult.purchases()) {
            String signature = internalAccountRawMaterialPurchaseBusinessSignature(
                    importedRow.purchaseDate(),
                    importedRow.supplierName(),
                    importedRow.specification(),
                    importedRow.quantityPieces(),
                    importedRow.weightKg(),
                    importedRow.unitPrice(),
                    importedRow.amount(),
                    importedRow.orderNo(),
                    importedRow.remark());
            if (knownSignatures.contains(signature)) {
                skippedRows++;
                continue;
            }

            String year = String.valueOf(importedRow.purchaseDate().getYear());
            String purchaseNo = "RMP-INNER-%s-%03d".formatted(year, nextSequence);
            nextSequence++;

            RawMaterialPurchaseRecord purchase = facade.recordRawMaterialPurchase(
                    purchaseNo,
                    importedRow.purchaseDate(),
                    importedRow.supplierName(),
                    importedRow.specification(),
                    importedRow.quantityPieces(),
                    importedRow.weightKg(),
                    importedRow.unitPrice(),
                    importedRow.amount(),
                    importedRow.orderNo(),
                    buildInternalAccountRawMaterialPurchaseNote(importedRow));
            importedRows.add(new InternalAccountRawMaterialPurchaseImportRowResponse(
                    purchase.purchaseNo(),
                    purchase.purchaseDate().toString(),
                    purchase.supplierName(),
                    purchase.specification(),
                    String.valueOf(purchase.quantityPieces()),
                    formatDecimal(purchase.weightKg()),
                    formatDecimal(purchase.unitPrice()),
                    formatDecimal(purchase.amount()),
                    purchase.orderNo(),
                    purchase.note(),
                    importedRow.sourceRowNo()));
            knownSignatures.add(signature);
        }

        return new InternalAccountRawMaterialPurchaseImportResponse(
                parsedResult.totalRows(),
                importedRows.size(),
                skippedRows,
                importedRows);
    }

    @PostMapping(value = "/finance/greige-fabrics/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public InternalAccountGreigeFabricImportResponse importInternalAccountGreigeFabrics(
            @RequestParam("file") MultipartFile file) throws Exception {
        authorizationService.requirePermission(FINANCE_ROUTE_PERMISSION);
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "请上传内账坯布记录 Excel 文件");
        }

        InternalAccountGreigeFabricImportService.InternalAccountGreigeFabricImportParseResult parsedResult =
                internalAccountGreigeFabricImportService.parse(file.getInputStream());
        List<GreigeFabricRecord> existingRecords = facade.listGreigeFabricRecords();
        Set<String> knownSignatures = new LinkedHashSet<>();
        for (GreigeFabricRecord record : existingRecords) {
            knownSignatures.add(internalAccountGreigeFabricBusinessSignature(
                    record.recordDate(),
                    record.vendorName(),
                    record.specification(),
                    record.packageCount(),
                    record.weightKg(),
                    record.unitPrice(),
                    record.amount(),
                    record.orderNo(),
                    extractInternalGreigeFabricRemark(record.note())));
        }

        List<InternalAccountGreigeFabricImportRowResponse> importedRows = new ArrayList<>();
        int skippedRows = 0;
        int nextSequence = nextInternalAccountGreigeFabricSequence(existingRecords);

        for (InternalAccountGreigeFabricImportService.ImportedInternalAccountGreigeFabricRow importedRow
                : parsedResult.records()) {
            String signature = internalAccountGreigeFabricBusinessSignature(
                    importedRow.recordDate(),
                    importedRow.vendorName(),
                    importedRow.specification(),
                    importedRow.packageCount(),
                    importedRow.weightKg(),
                    importedRow.unitPrice(),
                    importedRow.amount(),
                    importedRow.orderNo(),
                    importedRow.remark());
            if (knownSignatures.contains(signature)) {
                skippedRows++;
                continue;
            }

            String year = String.valueOf(importedRow.recordDate().getYear());
            String recordNo = "GF-INNER-%s-%03d".formatted(year, nextSequence);
            nextSequence++;

            GreigeFabricRecord record = facade.recordGreigeFabric(
                    recordNo,
                    importedRow.recordDate(),
                    importedRow.vendorName(),
                    importedRow.specification(),
                    importedRow.packageCount(),
                    importedRow.weightKg(),
                    importedRow.unitPrice(),
                    importedRow.amount(),
                    importedRow.orderNo(),
                    buildInternalAccountGreigeFabricNote(importedRow));
            importedRows.add(new InternalAccountGreigeFabricImportRowResponse(
                    record.recordNo(),
                    record.recordDate().toString(),
                    record.vendorName(),
                    record.specification(),
                    String.valueOf(record.packageCount()),
                    formatDecimal(record.weightKg()),
                    formatDecimal(record.unitPrice()),
                    formatDecimal(record.amount()),
                    record.orderNo(),
                    record.note(),
                    importedRow.sourceRowNo()));
            knownSignatures.add(signature);
        }

        return new InternalAccountGreigeFabricImportResponse(
                parsedResult.totalRows(),
                importedRows.size(),
                skippedRows,
                importedRows);
    }

    @PostMapping(value = "/finance/dyeing-processings/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public InternalAccountDyeingProcessingImportResponse importInternalAccountDyeingProcessings(
            @RequestParam("file") MultipartFile file) throws Exception {
        authorizationService.requirePermission(FINANCE_ROUTE_PERMISSION);
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "请上传内账染色加工记录 Excel 文件");
        }

        InternalAccountDyeingProcessingImportService.InternalAccountDyeingProcessingImportParseResult parsedResult =
                internalAccountDyeingProcessingImportService.parse(file.getInputStream());
        List<DyeingProcessingRecord> existingRecords = facade.listDyeingProcessingRecords();
        Set<String> knownSignatures = new LinkedHashSet<>();
        Set<String> knownSourceKeys = new LinkedHashSet<>();
        for (DyeingProcessingRecord record : existingRecords) {
            knownSignatures.add(internalAccountDyeingProcessingBusinessSignature(
                    record.recordDate(),
                    record.vendorName(),
                    record.fabricName(),
                    record.colorWithStyleNo(),
                    record.packageCount(),
                    record.weightKg(),
                    record.unitPrice(),
                    record.amount(),
                    record.orderNo(),
                    extractInternalDyeingProcessingRemark(record.note())));
            String sourceKey = extractInternalDyeingProcessingSourceKey(record.note());
            if (!sourceKey.isBlank()) {
                knownSourceKeys.add(sourceKey);
            }
        }

        List<InternalAccountDyeingProcessingImportRowResponse> importedRows = new ArrayList<>();
        int skippedRows = 0;
        int nextSequence = nextInternalAccountDyeingProcessingSequence(existingRecords);

        for (InternalAccountDyeingProcessingImportService.ImportedInternalAccountDyeingProcessingRow importedRow
                : parsedResult.records()) {
            String signature = internalAccountDyeingProcessingBusinessSignature(
                    importedRow.recordDate(),
                    importedRow.vendorName(),
                    importedRow.fabricName(),
                    importedRow.colorWithStyleNo(),
                    importedRow.packageCount(),
                    importedRow.weightKg(),
                    importedRow.unitPrice(),
                    importedRow.amount(),
                    importedRow.orderNo(),
                    importedRow.remark());
            String sourceKey = internalAccountImportSourceKey(importedRow.sheetName(), importedRow.sourceRowNo());
            if (knownSignatures.contains(signature) || knownSourceKeys.contains(sourceKey)) {
                skippedRows++;
                continue;
            }

            String year = String.valueOf(importedRow.recordDate().getYear());
            String recordNo = "DP-INNER-%s-%03d".formatted(year, nextSequence);
            nextSequence++;
            String orderNo = requireMaxLength(
                    importedRow.orderNo(),
                    DYEING_PROCESSING_ORDER_NO_MAX_LENGTH,
                    "订单号",
                    importedRow.sourceRowNo());
            String note = buildInternalAccountDyeingProcessingNote(importedRow);

            DyeingProcessingRecord record = facade.recordDyeingProcessing(
                    recordNo,
                    importedRow.recordDate(),
                    importedRow.vendorName(),
                    importedRow.fabricName(),
                    importedRow.colorWithStyleNo(),
                    importedRow.packageCount(),
                    importedRow.weightKg(),
                    importedRow.unitPrice(),
                    importedRow.amount(),
                    orderNo,
                    note);
            importedRows.add(new InternalAccountDyeingProcessingImportRowResponse(
                    record.recordNo(),
                    record.recordDate().toString(),
                    record.vendorName(),
                    record.fabricName(),
                    record.colorWithStyleNo(),
                    String.valueOf(record.packageCount()),
                    formatDecimal(record.weightKg()),
                    formatDecimal(record.unitPrice()),
                    formatDecimal(record.amount()),
                    record.orderNo(),
                    record.note(),
                    importedRow.sourceRowNo()));
            knownSignatures.add(signature);
            knownSourceKeys.add(sourceKey);
        }

        return new InternalAccountDyeingProcessingImportResponse(
                parsedResult.totalRows(),
                importedRows.size(),
                skippedRows,
                importedRows);
    }

    @PostMapping(value = "/finance/finishing-processings/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public InternalAccountFinishingProcessingImportResponse importInternalAccountFinishingProcessings(
            @RequestParam("file") MultipartFile file) throws Exception {
        authorizationService.requirePermission(FINANCE_ROUTE_PERMISSION);
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "请上传内账后整理加工记录 Excel 文件");
        }

        InternalAccountFinishingProcessingImportService.InternalAccountFinishingProcessingImportParseResult parsedResult =
                internalAccountFinishingProcessingImportService.parse(file.getInputStream());
        List<FinishingProcessingRecord> existingRecords = facade.listFinishingProcessingRecords();
        Set<String> knownSignatures = new LinkedHashSet<>();
        Set<String> knownSourceKeys = new LinkedHashSet<>();
        for (FinishingProcessingRecord record : existingRecords) {
            knownSignatures.add(internalAccountFinishingProcessingBusinessSignature(
                    record.recordDate(),
                    record.vendorName(),
                    record.specification(),
                    record.colorComposition(),
                    record.quantityPieces(),
                    record.weightKg(),
                    record.unitPrice(),
                    record.amount(),
                    record.orderNo(),
                    extractInternalFinishingProcessingRemark(record.note())));
            String sourceKey = extractInternalFinishingProcessingSourceKey(record.note());
            if (!sourceKey.isBlank()) {
                knownSourceKeys.add(sourceKey);
            }
        }

        List<InternalAccountFinishingProcessingImportRowResponse> importedRows = new ArrayList<>();
        int skippedRows = 0;
        int nextSequence = nextInternalAccountFinishingProcessingSequence(existingRecords);

        for (InternalAccountFinishingProcessingImportService.ImportedInternalAccountFinishingProcessingRow importedRow
                : parsedResult.records()) {
            String signature = internalAccountFinishingProcessingBusinessSignature(
                    importedRow.recordDate(),
                    importedRow.vendorName(),
                    importedRow.specification(),
                    importedRow.colorComposition(),
                    importedRow.quantityPieces(),
                    importedRow.weightKg(),
                    importedRow.unitPrice(),
                    importedRow.amount(),
                    importedRow.orderNo(),
                    importedRow.remark());
            String sourceKey = internalAccountImportSourceKey(importedRow.sheetName(), importedRow.sourceRowNo());
            if (knownSignatures.contains(signature) || knownSourceKeys.contains(sourceKey)) {
                skippedRows++;
                continue;
            }

            String year = String.valueOf(importedRow.recordDate().getYear());
            String recordNo = "FP-INNER-%s-%03d".formatted(year, nextSequence);
            nextSequence++;
            String orderNo = requireMaxLength(
                    importedRow.orderNo(),
                    FINISHING_PROCESSING_ORDER_NO_MAX_LENGTH,
                    "订单号",
                    importedRow.sourceRowNo());
            String note = buildInternalAccountFinishingProcessingNote(importedRow);

            FinishingProcessingRecord record = facade.recordFinishingProcessing(
                    recordNo,
                    importedRow.recordDate(),
                    importedRow.vendorName(),
                    importedRow.specification(),
                    importedRow.colorComposition(),
                    importedRow.quantityPieces(),
                    importedRow.weightKg(),
                    importedRow.unitPrice(),
                    importedRow.amount(),
                    orderNo,
                    note);
            importedRows.add(new InternalAccountFinishingProcessingImportRowResponse(
                    record.recordNo(),
                    record.recordDate().toString(),
                    record.vendorName(),
                    record.specification(),
                    record.colorComposition(),
                    String.valueOf(record.quantityPieces()),
                    formatDecimal(record.weightKg()),
                    formatFinishingUnitPrice(record.unitPrice()),
                    formatDecimal(record.amount()),
                    record.orderNo(),
                    record.note(),
                    importedRow.sourceRowNo()));
            knownSignatures.add(signature);
            knownSourceKeys.add(sourceKey);
        }

        return new InternalAccountFinishingProcessingImportResponse(
                parsedResult.totalRows(),
                importedRows.size(),
                skippedRows,
                importedRows);
    }

    @PostMapping(value = "/finance/composite-processings/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public InternalAccountCompositeProcessingImportResponse importInternalAccountCompositeProcessings(
            @RequestParam("file") MultipartFile file) throws Exception {
        authorizationService.requirePermission(FINANCE_ROUTE_PERMISSION);
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "请上传内账复合加工记录 Excel 文件");
        }

        InternalAccountCompositeProcessingImportService.InternalAccountCompositeProcessingImportParseResult parsedResult =
                internalAccountCompositeProcessingImportService.parse(file.getInputStream());
        List<CompositeProcessingRecord> existingRecords = facade.listCompositeProcessingRecords();
        Set<String> knownSignatures = new LinkedHashSet<>();
        Set<String> knownSourceKeys = new LinkedHashSet<>();
        for (CompositeProcessingRecord record : existingRecords) {
            knownSignatures.add(internalAccountCompositeProcessingBusinessSignature(
                    record.recordDate(),
                    record.vendorName(),
                    record.specification(),
                    record.compositeMethod(),
                    record.quantity(),
                    record.unit(),
                    record.unitPrice(),
                    record.amount(),
                    record.orderNo(),
                    extractInternalCompositeProcessingRemark(record.note())));
            String sourceKey = extractInternalCompositeProcessingSourceKey(record.note());
            if (!sourceKey.isBlank()) {
                knownSourceKeys.add(sourceKey);
            }
        }

        List<InternalAccountCompositeProcessingImportRowResponse> importedRows = new ArrayList<>();
        int skippedRows = 0;
        int nextSequence = nextInternalAccountCompositeProcessingSequence(existingRecords);

        for (InternalAccountCompositeProcessingImportService.ImportedInternalAccountCompositeProcessingRow importedRow
                : parsedResult.records()) {
            String signature = internalAccountCompositeProcessingBusinessSignature(
                    importedRow.recordDate(),
                    importedRow.vendorName(),
                    importedRow.specification(),
                    importedRow.compositeMethod(),
                    importedRow.quantity(),
                    importedRow.unit(),
                    importedRow.unitPrice(),
                    importedRow.amount(),
                    importedRow.orderNo(),
                    importedRow.remark());
            String sourceKey = internalAccountImportSourceKey(importedRow.sheetName(), importedRow.sourceRowNo());
            if (knownSignatures.contains(signature) || knownSourceKeys.contains(sourceKey)) {
                skippedRows++;
                continue;
            }

            String year = String.valueOf(importedRow.recordDate().getYear());
            String recordNo = "CP-INNER-%s-%03d".formatted(year, nextSequence);
            nextSequence++;
            String orderNo = requireMaxLength(
                    importedRow.orderNo(),
                    COMPOSITE_PROCESSING_ORDER_NO_MAX_LENGTH,
                    "订单号",
                    importedRow.sourceRowNo());
            String note = buildInternalAccountCompositeProcessingNote(importedRow);

            CompositeProcessingRecord record = facade.recordCompositeProcessing(
                    recordNo,
                    importedRow.recordDate(),
                    importedRow.vendorName(),
                    importedRow.specification(),
                    importedRow.compositeMethod(),
                    importedRow.quantity(),
                    importedRow.unit(),
                    importedRow.unitPrice(),
                    importedRow.amount(),
                    orderNo,
                    note);
            importedRows.add(new InternalAccountCompositeProcessingImportRowResponse(
                    record.recordNo(),
                    record.recordDate().toString(),
                    record.vendorName(),
                    record.specification(),
                    record.compositeMethod(),
                    formatDecimal(record.quantity()),
                    record.unit(),
                    formatCompositeUnitPrice(record.unitPrice()),
                    formatDecimal(record.amount()),
                    record.orderNo(),
                    record.note(),
                    importedRow.sourceRowNo()));
            knownSignatures.add(signature);
            knownSourceKeys.add(sourceKey);
        }

        return new InternalAccountCompositeProcessingImportResponse(
                parsedResult.totalRows(),
                importedRows.size(),
                skippedRows,
                importedRows);
    }

    @PostMapping("/finance/invoice-receipts")
    @ResponseStatus(HttpStatus.CREATED)
    public InvoiceReceiptRecord recordInvoiceReceipt(@Valid @RequestBody CreateInvoiceReceiptRequest request) {
        authorizationService.requirePermission(FINANCE_INVOICE_RECEIPT_CREATE_PERMISSION);
        return facade.recordInvoiceReceipt(
                request.receiptNo(),
                request.vendorName(),
                request.relatedVoucherNo(),
                request.receiptDate(),
                request.amount(),
                request.note());
    }

    @PostMapping(value = "/finance/invoice-receipts/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public InvoiceReceiptImportResponse importInvoiceReceipts(@RequestParam("file") MultipartFile file) throws Exception {
        authorizationService.requirePermission(FINANCE_INVOICE_RECEIPT_CREATE_PERMISSION);
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "请上传付款收票历史 Excel 文件");
        }

        InvoiceReceiptHistoryImportService.InvoiceReceiptHistoryImportParseResult parsedResult =
                invoiceReceiptHistoryImportService.parse(file.getInputStream());
        List<InvoiceReceiptRecord> existingRecords = facade.listInvoiceReceiptRecords();
        Set<String> knownSignatures = new LinkedHashSet<>();
        for (InvoiceReceiptRecord record : existingRecords) {
            knownSignatures.add(invoiceReceiptBusinessSignature(
                    record.vendorName(),
                    record.receiptDate(),
                    record.amount(),
                    extractLegacyCategory(record.note()),
                    extractLegacyRemark(record.note())));
        }

        List<InvoiceReceiptImportRowResponse> importedRows = new ArrayList<>();
        int skippedRows = parsedResult.totalRows() - parsedResult.receipts().size();
        int nextSequence = nextLegacyInvoiceReceiptSequence(existingRecords);

        for (InvoiceReceiptHistoryImportService.ImportedInvoiceReceiptHistoryRow importedRow : parsedResult.receipts()) {
            String note = buildLegacyInvoiceReceiptNote(importedRow);
            String signature = invoiceReceiptBusinessSignature(
                    importedRow.vendorName(),
                    importedRow.receiptDate(),
                    importedRow.amount(),
                    importedRow.category(),
                    importedRow.remark());
            if (knownSignatures.contains(signature)) {
                skippedRows++;
                continue;
            }

            String year = String.valueOf(importedRow.receiptDate().getYear());
            String receiptNo = "IR-LEGACY-%s-%03d".formatted(year, nextSequence);
            String relatedVoucherNo = "LEGACY-CLEAR-%s-%03d".formatted(year, nextSequence);
            nextSequence++;

            InvoiceReceiptRecord record = facade.recordInvoiceReceipt(
                    receiptNo,
                    importedRow.vendorName(),
                    relatedVoucherNo,
                    importedRow.receiptDate(),
                    importedRow.amount(),
                    note);
            importedRows.add(new InvoiceReceiptImportRowResponse(
                    record.receiptNo(),
                    record.vendorName(),
                    record.relatedVoucherNo(),
                    record.receiptDate().toString(),
                    formatDecimal(record.amount()),
                    record.note(),
                    importedRow.sourceRowNo()));
            knownSignatures.add(signature);
        }

        return new InvoiceReceiptImportResponse(
                parsedResult.totalRows(),
                importedRows.size(),
                skippedRows,
                importedRows);
    }

    @PostMapping(value = "/finance/payment-clearances/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public LegacyPaymentClearanceImportResponse importLegacyPaymentClearances(@RequestParam("file") MultipartFile file)
            throws Exception {
        authorizationService.requirePermission(FINANCE_PAYMENT_CREATE_PERMISSION);
        authorizationService.requirePermission(FINANCE_INVOICE_RECEIPT_CREATE_PERMISSION);
        authorizationService.requirePermission(FINANCE_APPROVE_PERMISSION);
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "请上传付款收票历史 Excel 文件");
        }

        LegacyPaymentClearanceImportService.LegacyPaymentClearanceImportParseResult parsedResult =
                legacyPaymentClearanceImportService.parse(file.getInputStream());
        List<APVoucher> existingVouchers = facade.listApVouchers();
        List<PaymentRecord> existingPayments = facade.listPaymentRecords();
        List<InvoiceReceiptRecord> existingInvoiceReceipts = facade.listInvoiceReceiptRecords();

        Set<String> knownVoucherSignatures = new LinkedHashSet<>();
        for (APVoucher voucher : existingVouchers) {
            knownVoucherSignatures.add(legacyPaymentBusinessSignature(
                    voucher.vendorName(),
                    voucher.accountingDate(),
                    voucher.amount(),
                    extractLegacyCategory(voucher.note()),
                    extractLegacyRemark(voucher.note())));
        }

        Set<String> knownPaymentSignatures = new LinkedHashSet<>();
        for (PaymentRecord payment : existingPayments) {
            knownPaymentSignatures.add(legacyPaymentBusinessSignature(
                    payment.vendorName(),
                    payment.paymentDate(),
                    payment.amount(),
                    extractLegacyCategory(payment.note()),
                    extractLegacyRemark(payment.note())));
        }

        Set<String> knownReceiptSignatures = new LinkedHashSet<>();
        for (InvoiceReceiptRecord receipt : existingInvoiceReceipts) {
            knownReceiptSignatures.add(invoiceReceiptBusinessSignature(
                    receipt.vendorName(),
                    receipt.receiptDate(),
                    receipt.amount(),
                    extractLegacyCategory(receipt.note()),
                    extractLegacyRemark(receipt.note())));
        }

        int nextLegacySequence = nextLegacyPaymentClearanceSequence(existingVouchers, existingPayments, existingInvoiceReceipts);
        int importedVouchers = 0;
        int importedPayments = 0;
        int importedReceipts = 0;
        int skippedRows = 0;
        List<LegacyPaymentClearanceImportRowResponse> importedRows = new ArrayList<>();

        for (LegacyPaymentClearanceImportService.ImportedLegacyPaymentClearanceRow importedRow : parsedResult.rows()) {
            String year = String.valueOf(importedRow.paymentDate().getYear());
            int existingSequence = findExistingLegacyClearanceSequence(
                    importedRow.vendorName(),
                    importedRow.paymentDate(),
                    importedRow.amount(),
                    importedRow.category(),
                    importedRow.remark());
            int sequenceNumber = existingSequence > 0 ? existingSequence : nextLegacySequence;
            String sequence = "%03d".formatted(sequenceNumber);
            String voucherNote = buildLegacyPaymentClearanceVoucherNote(importedRow);
            String paymentNote = buildLegacyPaymentClearancePaymentNote(importedRow);
            String receiptNote = buildLegacyInvoiceReceiptNote(importedRow.sheetName(), importedRow.sourceRowNo(),
                    importedRow.category(), importedRow.invoiceStatus(), importedRow.remark());

            String voucherSignature = legacyPaymentBusinessSignature(
                    importedRow.vendorName(),
                    importedRow.paymentDate(),
                    importedRow.amount(),
                    importedRow.category(),
                    importedRow.remark());
            String paymentSignature = legacyPaymentBusinessSignature(
                    importedRow.vendorName(),
                    importedRow.paymentDate(),
                    importedRow.amount(),
                    importedRow.category(),
                    importedRow.remark());
            boolean invoiceMarked = isLegacyInvoiceMarked(importedRow.invoiceStatus());
            String receiptSignature = invoiceReceiptBusinessSignature(
                    importedRow.vendorName(),
                    importedRow.paymentDate(),
                    importedRow.amount(),
                    importedRow.category(),
                    importedRow.remark());

            boolean voucherExists = knownVoucherSignatures.contains(voucherSignature);
            boolean paymentExists = knownPaymentSignatures.contains(paymentSignature);
            boolean receiptExists = invoiceMarked && knownReceiptSignatures.contains(receiptSignature);
            if (voucherExists && paymentExists && (!invoiceMarked || receiptExists)) {
                skippedRows++;
                continue;
            }

            String voucherNo = "AP-LEGACY-%s-%s".formatted(year, sequence);
            String paymentNo = "PAY-LEGACY-%s-%s".formatted(year, sequence);
            String receiptNo = invoiceMarked ? "IR-LEGACY-%s-%s".formatted(year, sequence) : "";
            String taskNo = "TASK-LEGACY-%s-%s".formatted(year, sequence);

            APVoucher voucher = null;
            if (!voucherExists) {
                voucher = new APVoucher(
                        voucherNo,
                        taskNo,
                        importedRow.expenseCategory(),
                        importedRow.vendorName(),
                        importedRow.paymentDate(),
                        DecimalSupport.two(importedRow.amount()),
                        voucherNote);
                facade.saveLegacyApVoucher(voucher);
                importedVouchers++;
                knownVoucherSignatures.add(voucherSignature);
            } else {
                voucherNo = findExistingLegacyVoucherNo(
                        importedRow.vendorName(),
                        importedRow.paymentDate(),
                        importedRow.amount(),
                        importedRow.category(),
                        importedRow.remark());
            }

            PaymentRecord payment = null;
            if (!paymentExists) {
                payment = facade.recordPayment(
                        paymentNo,
                        importedRow.vendorName(),
                        voucherNo,
                        importedRow.paymentDate(),
                        importedRow.amount(),
                        paymentNote);
                importedPayments++;
                knownPaymentSignatures.add(paymentSignature);
            } else {
                paymentNo = findExistingLegacyPaymentNo(
                        importedRow.vendorName(),
                        importedRow.paymentDate(),
                        importedRow.amount(),
                        importedRow.category(),
                        importedRow.remark());
            }

            InvoiceReceiptRecord receipt = null;
            if (invoiceMarked && !receiptExists) {
                receipt = facade.recordInvoiceReceipt(
                        receiptNo,
                        importedRow.vendorName(),
                        voucherNo,
                        importedRow.paymentDate(),
                        importedRow.amount(),
                        receiptNote);
                importedReceipts++;
                knownReceiptSignatures.add(receiptSignature);
            } else if (invoiceMarked) {
                receiptNo = findExistingLegacyReceiptNo(
                        importedRow.vendorName(),
                        importedRow.paymentDate(),
                        importedRow.amount(),
                        importedRow.category(),
                        importedRow.remark());
            }

            String resolvedVoucherNo = voucher == null ? voucherNo : voucher.voucherNo();
            String resolvedPaymentNo = payment == null ? paymentNo : payment.paymentNo();
            String resolvedReceiptNo = receipt == null ? receiptNo : receipt.receiptNo();

            importedRows.add(new LegacyPaymentClearanceImportRowResponse(
                    importedRow.sourceRowNo(),
                    resolvedVoucherNo,
                    resolvedPaymentNo,
                    resolvedReceiptNo,
                    importedRow.vendorName(),
                    importedRow.expenseCategory().name(),
                    importedRow.paymentDate().toString(),
                    formatDecimal(importedRow.amount())));
            if (existingSequence == 0 && (!voucherExists || !paymentExists || (invoiceMarked && !receiptExists))) {
                nextLegacySequence++;
            }
        }

        return new LegacyPaymentClearanceImportResponse(
                parsedResult.totalRows(),
                importedVouchers,
                importedPayments,
                importedReceipts,
                skippedRows,
                importedRows);
    }

    @PostMapping("/finance/receipts")
    @ResponseStatus(HttpStatus.CREATED)
    public ReceiptRecord recordReceipt(@Valid @RequestBody CreateReceiptRequest request) {
        authorizationService.requirePermission(FINANCE_RECEIPT_CREATE_PERMISSION);
        return facade.recordReceipt(
                request.receiptNo(),
                request.customerCode(),
                request.relatedInvoiceNo(),
                request.receiptDate(),
                request.amount(),
                request.note());
    }

    @PostMapping(value = "/finance/receipts/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public InternalAccountReceiptImportResponse importInternalAccountReceipts(@RequestParam("file") MultipartFile file)
            throws Exception {
        authorizationService.requirePermission(FINANCE_RECEIPT_CREATE_PERMISSION);
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "请上传内账收款记录 Excel 文件");
        }

        InternalAccountReceiptImportService.InternalAccountReceiptImportParseResult parsedResult =
                internalAccountReceiptImportService.parse(file.getInputStream());
        List<ReceiptRecord> existingReceipts = facade.listReceiptRecords();
        Set<String> knownSignatures = new LinkedHashSet<>();
        for (ReceiptRecord receipt : existingReceipts) {
            knownSignatures.add(internalAccountReceiptBusinessSignature(
                    receipt.customerCode(),
                    receipt.receiptDate(),
                    receipt.amount(),
                    extractInternalReceiptMethod(receipt.note()),
                    extractInternalReceiptOrderNo(receipt.note()),
                    extractInternalReceiptRemark(receipt.note())));
        }

        List<InternalAccountReceiptImportRowResponse> importedRows = new ArrayList<>();
        int skippedRows = 0;
        int nextSequence = nextInternalAccountReceiptSequence(existingReceipts);

        for (InternalAccountReceiptImportService.ImportedInternalAccountReceiptRow importedRow : parsedResult.receipts()) {
            String signature = internalAccountReceiptBusinessSignature(
                    importedRow.customerCode(),
                    importedRow.receiptDate(),
                    importedRow.amount(),
                    importedRow.receiptMethod(),
                    importedRow.orderNo(),
                    importedRow.remark());
            if (knownSignatures.contains(signature)) {
                skippedRows++;
                continue;
            }

            String year = String.valueOf(importedRow.receiptDate().getYear());
            String receiptNo = "REC-INNER-%s-%03d".formatted(year, nextSequence);
            String relatedInvoiceNo = "INNER-REC-%s-%03d".formatted(year, nextSequence);
            nextSequence++;

            ReceiptRecord receipt = facade.recordReceipt(
                    receiptNo,
                    importedRow.customerCode(),
                    relatedInvoiceNo,
                    importedRow.receiptDate(),
                    importedRow.amount(),
                    buildInternalAccountReceiptNote(importedRow));
            importedRows.add(new InternalAccountReceiptImportRowResponse(
                    receipt.receiptNo(),
                    receipt.customerCode(),
                    receipt.relatedInvoiceNo(),
                    receipt.receiptDate().toString(),
                    formatDecimal(receipt.amount()),
                    receipt.note(),
                    importedRow.sourceRowNo()));
            knownSignatures.add(signature);
        }

        return new InternalAccountReceiptImportResponse(
                parsedResult.totalRows(),
                importedRows.size(),
                skippedRows,
                importedRows);
    }

    @PostMapping("/finance/invoices")
    @ResponseStatus(HttpStatus.CREATED)
    public InvoiceRecord recordInvoice(@Valid @RequestBody CreateInvoiceRequest request) {
        authorizationService.requirePermission(FINANCE_INVOICE_CREATE_PERMISSION);
        return facade.recordInvoice(
                request.invoiceNo(),
                request.salesOrderNo(),
                request.customerCode(),
                request.invoiceDate(),
                request.amount(),
                request.note());
    }

    @PostMapping("/finance/acceptances")
    @ResponseStatus(HttpStatus.CREATED)
    public AcceptanceRecord recordAcceptance(@Valid @RequestBody CreateAcceptanceRequest request) {
        authorizationService.requirePermission(FINANCE_ACCEPTANCE_CREATE_PERMISSION);
        return facade.recordAcceptance(
                request.acceptanceNo(),
                request.customerCode(),
                request.relatedInvoiceNo(),
                request.acceptanceDate(),
                request.dueDate(),
                request.amount(),
                request.note());
    }

    @PostMapping("/finance/rework-settlements")
    @ResponseStatus(HttpStatus.CREATED)
    public ReworkSettlementResponse recordReworkSettlement(
            @Valid @RequestBody CreateReworkSettlementRequest request) {
        authorizationService.requirePermission(FINANCE_REWORK_SETTLEMENT_CREATE_PERMISSION);
        ReworkSettlementRecord record = facade.recordReworkSettlement(
                request.settlementNo(),
                request.reworkNo(),
                request.settlementDate(),
                authorizationService.currentUser().displayName(),
                request.note());
        return toReworkSettlementResponse(record);
    }

    @PostMapping(value = "/finance/acceptances/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public InternalAccountAcceptanceImportResponse importInternalAccountAcceptances(
            @RequestParam("file") MultipartFile file) throws Exception {
        authorizationService.requirePermission(FINANCE_ACCEPTANCE_CREATE_PERMISSION);
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "请上传内账承兑汇票台账 Excel 文件");
        }

        InternalAccountAcceptanceImportService.InternalAccountAcceptanceImportParseResult parsedResult =
                internalAccountAcceptanceImportService.parse(file.getInputStream());
        List<AcceptanceRecord> existingAcceptances = facade.listAcceptanceRecords();
        Set<String> knownSignatures = new LinkedHashSet<>();
        for (AcceptanceRecord acceptance : existingAcceptances) {
            knownSignatures.add(internalAccountAcceptanceBusinessSignature(
                    acceptance.acceptanceDate(),
                    acceptance.dueDate(),
                    acceptance.customerCode(),
                    acceptance.amount(),
                    extractInternalAcceptanceBillNo(acceptance.note()),
                    extractInternalAcceptanceIssueBank(acceptance.note()),
                    extractInternalAcceptanceRemark(acceptance.note())));
        }

        List<InternalAccountAcceptanceImportRowResponse> importedRows = new ArrayList<>();
        int skippedRows = 0;
        int nextSequence = nextInternalAccountAcceptanceSequence(existingAcceptances);

        for (InternalAccountAcceptanceImportService.ImportedInternalAccountAcceptanceRow importedRow
                : parsedResult.acceptances()) {
            String signature = internalAccountAcceptanceBusinessSignature(
                    importedRow.acceptanceDate(),
                    importedRow.dueDate(),
                    importedRow.payerCompany(),
                    importedRow.amount(),
                    importedRow.billNo(),
                    importedRow.issueBank(),
                    importedRow.remark());
            if (knownSignatures.contains(signature)) {
                skippedRows++;
                continue;
            }

            String year = String.valueOf(importedRow.acceptanceDate().getYear());
            String acceptanceNo = "ACC-INNER-%s-%03d".formatted(year, nextSequence);
            String relatedInvoiceNo = "INNER-ACC-%s-%03d".formatted(year, nextSequence);
            nextSequence++;

            AcceptanceRecord acceptance = facade.recordAcceptance(
                    acceptanceNo,
                    importedRow.payerCompany(),
                    relatedInvoiceNo,
                    importedRow.acceptanceDate(),
                    importedRow.dueDate(),
                    importedRow.amount(),
                    buildInternalAccountAcceptanceNote(importedRow));
            importedRows.add(new InternalAccountAcceptanceImportRowResponse(
                    acceptance.acceptanceNo(),
                    acceptance.customerCode(),
                    acceptance.relatedInvoiceNo(),
                    acceptance.acceptanceDate().toString(),
                    acceptance.dueDate().toString(),
                    formatDecimal(acceptance.amount()),
                    acceptance.note(),
                    importedRow.sourceRowNo()));
            knownSignatures.add(signature);
        }

        return new InternalAccountAcceptanceImportResponse(
                parsedResult.totalRows(),
                importedRows.size(),
                skippedRows,
                importedRows);
    }

    @GetMapping("/finance-workbench")
    public FinanceWorkbenchResponse getFinanceWorkbench(@RequestParam(required = false) String period) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        return buildFinanceWorkbench(resolvePeriod(period));
    }

    @GetMapping(
            value = "/finance-workbench/workbook",
            produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public ResponseEntity<byte[]> exportFinanceWorkbenchWorkbook(@RequestParam(required = false) String period) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        FinanceWorkbenchResponse workbench = buildFinanceWorkbench(resolvedPeriod);
        byte[] workbookBytes = financeWorkbenchWorkbookExportService.export(
                new FinanceWorkbenchWorkbookExportService.FinanceWorkbenchWorkbookData(
                        resolvedPeriod,
                        new FinanceWorkbenchWorkbookExportService.FinanceWorkbenchSummaryWorkbookRow(
                                workbench.summary().approvedExpenseAmount(),
                                workbench.summary().paidAmount(),
                                workbench.summary().receivedAmount(),
                                workbench.summary().issuedInvoiceAmount(),
                                workbench.summary().acceptanceAmount(),
                                workbench.summary().outstandingPayableAmount(),
                                workbench.summary().outstandingReceivableAmount(),
                                workbench.summary().pendingReworkCount(),
                                workbench.summary().pendingReworkProcessingFee(),
                                workbench.summary().settledReworkCount(),
                                workbench.summary().settledReworkProcessingFee()),
                        new FinanceWorkbenchWorkbookExportService.InternalAccountSummaryWorkbookRow(
                                workbench.internalAccountSummary().totalRevenue(),
                                workbench.internalAccountSummary().totalCost(),
                                workbench.internalAccountSummary().totalExpense(),
                                workbench.internalAccountSummary().netProfit()),
                        workbench.partnerShares().stream()
                                .map(row -> new FinanceWorkbenchWorkbookExportService.FinancePartnerShareWorkbookRow(
                                        row.partnerName(),
                                        row.amount()))
                                .toList(),
                        workbench.expenseVouchers().stream()
                                .map(row -> new FinanceWorkbenchWorkbookExportService.FinanceExpenseVoucherWorkbookRow(
                                        row.voucherNo(),
                                        row.taskNo(),
                                        row.category(),
                                        row.vendorName(),
                                        row.accountingDate(),
                                        row.amount(),
                                        row.note()))
                                .toList(),
                        workbench.payments().stream()
                                .map(row -> new FinanceWorkbenchWorkbookExportService.FinancePaymentWorkbookRow(
                                        row.paymentNo(),
                                        row.vendorName(),
                                        row.relatedVoucherNo(),
                                        row.paymentDate(),
                                        row.amount(),
                                        row.note()))
                                .toList(),
                        workbench.rawMaterialPurchases().stream()
                                .map(row -> new FinanceWorkbenchWorkbookExportService.FinanceRawMaterialPurchaseWorkbookRow(
                                        row.purchaseNo(),
                                        row.purchaseDate(),
                                        row.supplierName(),
                                        row.specification(),
                                        row.quantityPieces(),
                                        row.weightKg(),
                                        row.unitPrice(),
                                        row.amount(),
                                        row.orderNo(),
                                        row.note()))
                                .toList(),
                        workbench.greigeFabrics().stream()
                                .map(row -> new FinanceWorkbenchWorkbookExportService.FinanceGreigeFabricWorkbookRow(
                                        row.recordNo(),
                                        row.recordDate(),
                                        row.vendorName(),
                                        row.specification(),
                                        row.packageCount(),
                                        row.weightKg(),
                                        row.unitPrice(),
                                        row.amount(),
                                        row.orderNo(),
                                        row.note()))
                                .toList(),
                        workbench.dyeingProcessings().stream()
                                .map(row -> new FinanceWorkbenchWorkbookExportService.FinanceDyeingProcessingWorkbookRow(
                                        row.recordNo(),
                                        row.recordDate(),
                                        row.vendorName(),
                                        row.fabricName(),
                                        row.colorWithStyleNo(),
                                        row.packageCount(),
                                        row.weightKg(),
                                        row.unitPrice(),
                                        row.amount(),
                                        row.orderNo(),
                                        row.note()))
                                .toList(),
                        workbench.finishingProcessings().stream()
                                .map(row -> new FinanceWorkbenchWorkbookExportService.FinanceFinishingProcessingWorkbookRow(
                                        row.recordDate(),
                                        row.vendorName(),
                                        row.specification(),
                                        row.colorComposition(),
                                        row.quantityPieces(),
                                        row.weightKg(),
                                        row.unitPrice(),
                                        row.amount(),
                                        row.orderNo(),
                                        row.note()))
                                .toList(),
                        workbench.compositeProcessings().stream()
                                .map(row -> new FinanceWorkbenchWorkbookExportService.FinanceCompositeProcessingWorkbookRow(
                                        row.recordDate(),
                                        row.vendorName(),
                                        row.specification(),
                                        row.compositeMethod(),
                                        row.quantity(),
                                        row.unit(),
                                        row.unitPrice(),
                                        row.amount(),
                                        row.orderNo(),
                                        row.note()))
                                .toList(),
                        workbench.invoiceReceipts().stream()
                                .map(row -> new FinanceWorkbenchWorkbookExportService.FinanceInvoiceReceiptWorkbookRow(
                                        row.receiptNo(),
                                        row.vendorName(),
                                        row.relatedVoucherNo(),
                                        row.receiptDate(),
                                        row.amount(),
                                        row.note()))
                                .toList(),
                        workbench.receipts().stream()
                                .map(row -> new FinanceWorkbenchWorkbookExportService.FinanceReceiptWorkbookRow(
                                        row.receiptNo(),
                                        row.customerCode(),
                                        row.relatedInvoiceNo(),
                                        row.receiptDate(),
                                        row.amount(),
                                        row.note()))
                                .toList(),
                        workbench.invoices().stream()
                                .map(row -> new FinanceWorkbenchWorkbookExportService.FinanceInvoiceWorkbookRow(
                                        row.invoiceNo(),
                                        row.salesOrderNo(),
                                        row.customerCode(),
                                        row.invoiceDate(),
                                        row.amount(),
                                        row.note()))
                                .toList(),
                        workbench.acceptances().stream()
                                .map(row -> new FinanceWorkbenchWorkbookExportService.FinanceAcceptanceWorkbookRow(
                                        row.acceptanceNo(),
                                        row.customerCode(),
                                        row.relatedInvoiceNo(),
                                        row.acceptanceDate(),
                                        row.dueDate(),
                                        row.amount(),
                                        row.note()))
                                .toList(),
                        workbench.orderProfitRows().stream()
                                .map(row -> new FinanceWorkbenchWorkbookExportService.OrderProfitWorkbookRow(
                                        row.orderNo(),
                                        row.customerCode(),
                                        row.revenue(),
                                        row.cost(),
                                        row.expense(),
                                        row.receiptAmount(),
                                        row.acceptanceAmount(),
                                        row.outstandingReceivable(),
                                        row.netProfit(),
                                        row.rawMaterialCost(),
                                        row.greigeFabricCost(),
                                        row.dyeingCost(),
                                        row.finishingCost(),
                                        row.compositeCost(),
                                        row.expenseVendors(),
                                        row.expenseSummary()))
                                .toList(),
                        workbench.reworkSettlements().stream()
                                .map(row -> new FinanceWorkbenchWorkbookExportService.ReworkSettlementWorkbookRow(
                                        row.settlementNo(),
                                        row.reworkNo(),
                                        row.taskNo(),
                                        row.reportNo(),
                                        row.processType(),
                                        row.finishingSubProcess(),
                                        row.outsourceFactory(),
                                        row.batchNo(),
                                        row.reworkQty(),
                                        row.processingFee(),
                                        row.settlementDate(),
                                        row.settledBy(),
                                        row.note()))
                                .toList()));

        String fileName = resolvedPeriod + "-finance-workbench.xlsx";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentLength(workbookBytes.length)
                .body(workbookBytes);
    }

    @GetMapping(
            value = "/finance-workbench/print",
            produces = "text/html;charset=UTF-8")
    public ResponseEntity<String> printFinanceWorkbench(@RequestParam(required = false) String period) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        FinanceWorkbenchResponse workbench = buildFinanceWorkbench(resolvedPeriod);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(buildFinanceWorkbenchPrintHtml(resolvedPeriod, workbench));
    }

    @GetMapping(
            value = "/finance-workbench/summary-print",
            produces = "text/html;charset=UTF-8")
    public ResponseEntity<String> printFinanceWorkbenchSummary(@RequestParam(required = false) String period) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        FinanceWorkbenchResponse workbench = buildFinanceWorkbench(resolvedPeriod);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(buildFinanceWorkbenchSummaryPrintHtml(resolvedPeriod, workbench));
    }

    @GetMapping(
            value = "/finance-workbench/internal-account-summary-print",
            produces = "text/html;charset=UTF-8")
    public ResponseEntity<String> printFinanceInternalAccountSummary(@RequestParam(required = false) String period) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        FinanceWorkbenchResponse workbench = buildFinanceWorkbench(resolvedPeriod);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(buildFinanceInternalAccountSummaryPrintHtml(resolvedPeriod, workbench));
    }

    @GetMapping(
            value = "/finance-workbench/payments-print",
            produces = "text/html;charset=UTF-8")
    public ResponseEntity<String> printFinancePaymentLedger(@RequestParam(required = false) String period) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        FinanceWorkbenchResponse workbench = buildFinanceWorkbench(resolvedPeriod);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(buildFinancePaymentLedgerPrintHtml(resolvedPeriod, workbench));
    }

    @GetMapping(
            value = "/finance-workbench/receipts-print",
            produces = "text/html;charset=UTF-8")
    public ResponseEntity<String> printFinanceReceiptLedger(@RequestParam(required = false) String period) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        FinanceWorkbenchResponse workbench = buildFinanceWorkbench(resolvedPeriod);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(buildFinanceReceiptLedgerPrintHtml(resolvedPeriod, workbench));
    }

    @GetMapping(
            value = "/finance-workbench/invoice-receipts-print",
            produces = "text/html;charset=UTF-8")
    public ResponseEntity<String> printFinanceInvoiceReceiptLedger(@RequestParam(required = false) String period) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        FinanceWorkbenchResponse workbench = buildFinanceWorkbench(resolvedPeriod);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(buildFinanceInvoiceReceiptLedgerPrintHtml(resolvedPeriod, workbench));
    }

    @GetMapping(
            value = "/finance-workbench/invoices-print",
            produces = "text/html;charset=UTF-8")
    public ResponseEntity<String> printFinanceInvoiceLedger(@RequestParam(required = false) String period) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        FinanceWorkbenchResponse workbench = buildFinanceWorkbench(resolvedPeriod);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(buildFinanceInvoiceLedgerPrintHtml(resolvedPeriod, workbench));
    }

    @GetMapping(
            value = "/finance-workbench/acceptances-print",
            produces = "text/html;charset=UTF-8")
    public ResponseEntity<String> printFinanceAcceptanceLedger(@RequestParam(required = false) String period) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        FinanceWorkbenchResponse workbench = buildFinanceWorkbench(resolvedPeriod);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(buildFinanceAcceptanceLedgerPrintHtml(resolvedPeriod, workbench));
    }

    @GetMapping(
            value = "/finance-workbench/rework-settlements-print",
            produces = "text/html;charset=UTF-8")
    public ResponseEntity<String> printFinanceReworkSettlementLedger(@RequestParam(required = false) String period) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        FinanceWorkbenchResponse workbench = buildFinanceWorkbench(resolvedPeriod);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(buildFinanceReworkSettlementLedgerPrintHtml(resolvedPeriod, workbench));
    }

    @GetMapping(
            value = "/finance-workbench/payment-clearance-workbook",
            produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public ResponseEntity<byte[]> exportPaymentClearanceWorkbook(@RequestParam(required = false) String period) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        byte[] workbookBytes = paymentClearanceWorkbookExportService.export(
                clearanceSheetName(resolvedPeriod),
                buildPaymentClearanceRows(resolvedPeriod));

        String fileName = resolvedPeriod + "-payment-clearance.xlsx";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentLength(workbookBytes.length)
                .body(workbookBytes);
    }

    @GetMapping(
            value = "/finance-workbench/rework-settlements-workbook",
            produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public ResponseEntity<byte[]> exportReworkSettlementWorkbook(@RequestParam(required = false) String period) {
        authorizationService.requirePermission(FINANCE_WORKBENCH_VIEW_PERMISSION);
        String resolvedPeriod = resolvePeriod(period);
        FinanceWorkbenchResponse workbench = buildFinanceWorkbench(resolvedPeriod);
        byte[] workbookBytes = financeWorkbenchWorkbookExportService.exportReworkSettlementLedger(
                workbench.reworkSettlements().stream()
                        .map(row -> new FinanceWorkbenchWorkbookExportService.ReworkSettlementWorkbookRow(
                                row.settlementNo(),
                                row.reworkNo(),
                                row.taskNo(),
                                row.reportNo(),
                                row.processType(),
                                row.finishingSubProcess(),
                                row.outsourceFactory(),
                                row.batchNo(),
                                row.reworkQty(),
                                row.processingFee(),
                                row.settlementDate(),
                                row.settledBy(),
                                row.note()))
                        .toList());

        String fileName = resolvedPeriod + "-rework-settlements.xlsx";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentLength(workbookBytes.length)
                .body(workbookBytes);
    }

    @PostMapping("/production-tasks/{taskNo}/inbounds")
    @ResponseStatus(HttpStatus.CREATED)
    public BatchInbound receiveInbound(
            @PathVariable String taskNo,
            @Valid @RequestBody ReceiveInboundRequest request) {
        authorizationService.requirePermission(INVENTORY_INBOUND_PERMISSION);
        authorizationService.assertWarehouseScope(request.warehouseCode());
        return facade.receiveAndInspect(
                taskNo,
                request.warehouseCode(),
                request.batchNo(),
                request.receivedQty(),
                request.passedQty(),
                request.failedQty(),
                request.unitCost(),
                authorizationService.currentUser().displayName());
    }

    @PostMapping("/quality-checks/{inspectionNo}/inbounds")
    @ResponseStatus(HttpStatus.CREATED)
    public BatchInbound receiveInboundFromQualityCheck(
            @PathVariable String inspectionNo,
            @Valid @RequestBody CreateInboundFromQualityInspectionRequest request) {
        authorizationService.requirePermission(INVENTORY_INBOUND_PERMISSION);
        QualityInspection inspection = qualityInspections.findById(inspectionNo)
                .map(entity -> entity.toDomain())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "QUALITY_INSPECTION_NOT_FOUND", "质检记录不存在"));
        authorizationService.assertWarehouseScope(inspection.warehouseCode());
        return facade.receiveInboundFromInspection(
                inspectionNo,
                request.batchNo(),
                request.unitCost());
    }

    @PostMapping("/delivery-orders")
    @ResponseStatus(HttpStatus.CREATED)
    public DeliveryOrder createDeliveryOrder(@Valid @RequestBody CreateDeliveryOrderRequest request) {
        authorizationService.requirePermission(DELIVERY_ORDER_CREATE_PERMISSION);
        authorizationService.assertBatchWarehouseScope(request.allocations().stream()
                .map(DeliveryAllocationRequest::batchNo)
                .toList());
        List<DeliveryAllocation> allocations = request.allocations().stream()
                .map(item -> new DeliveryAllocation(item.batchNo(), item.quantity()))
                .toList();
        return facade.createDeliveryOrders(
                request.requestNo(),
                List.of(new DeliveryOrderCreation(request.deliveryNo(), request.orderNo(), request.itemCode(), allocations)))
                .get(0);
    }

    @PostMapping("/delivery-orders/batch")
    @ResponseStatus(HttpStatus.CREATED)
    public List<DeliveryOrder> createDeliveryOrders(@Valid @RequestBody CreateDeliveryOrderBatchRequest request) {
        authorizationService.requirePermission(DELIVERY_ORDER_CREATE_PERMISSION);
        authorizationService.assertBatchWarehouseScope(request.lines().stream()
                .flatMap(line -> line.allocations().stream())
                .map(DeliveryAllocationRequest::batchNo)
                .toList());
        List<DeliveryOrderCreation> deliveries = request.lines().stream()
                .map(line -> new DeliveryOrderCreation(
                        line.deliveryNo(),
                        request.orderNo(),
                        line.itemCode(),
                        line.allocations().stream()
                                .map(item -> new DeliveryAllocation(item.batchNo(), item.quantity()))
                                .toList()))
                .toList();
        return facade.createDeliveryOrders(request.requestNo(), deliveries);
    }

    @GetMapping("/delivery-orders/{deliveryNo}")
    public DeliveryOrderDetailResponse getDeliveryOrderDetail(@PathVariable String deliveryNo) {
        authorizationService.requirePermission(DELIVERY_WORKBENCH_VIEW_PERMISSION);
        return buildDeliveryOrderDetailResponse(deliveryNo);
    }

    @GetMapping("/delivery/planning-orders/page")
    public PageResponse<DeliveryWorkbenchPlanningOrderResponse> getDeliveryPlanningOrdersPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(DELIVERY_WORKBENCH_VIEW_PERMISSION);
        var pageResult = salesOrders.findDeliveryPlanningOrders(
                SalesOrder.Status.DRAFT,
                PageRequest.of(page - 1, size));
        List<DeliveryWorkbenchPlanningOrderResponse> items = pageResult.getContent().stream()
                .map(entity -> findSalesOrder(entity.orderNo()))
                .map(this::toDeliveryWorkbenchPlanningOrderResponse)
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping("/delivery/demands/page")
    public PageResponse<ProductionAssignmentDemandResponse> getDeliveryDemandsPage(
            @RequestParam String orderNo,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(DELIVERY_WORKBENCH_VIEW_PERMISSION);
        List<ProductionAssignmentDemandResponse> allItems = facade.previewProductionDemands(orderNo).stream()
                .map(this::toProductionAssignmentDemandResponse)
                .toList();
        int safePage = Math.max(page, 1);
        int safeSize = Math.max(size, 1);
        int fromIndex = Math.min((safePage - 1) * safeSize, allItems.size());
        int toIndex = Math.min(fromIndex + safeSize, allItems.size());
        List<ProductionAssignmentDemandResponse> items = allItems.subList(fromIndex, toIndex);
        int totalPages = allItems.isEmpty() ? 0 : (int) Math.ceil((double) allItems.size() / safeSize);
        return toPageResponse(safePage, safeSize, allItems.size(), totalPages, items);
    }

    @GetMapping("/delivery-orders/page")
    public PageResponse<DeliveryWorkbenchDeliveryOrderResponse> getDeliveryOrdersPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(DELIVERY_WORKBENCH_VIEW_PERMISSION);
        var pageResult = deliveryOrders.findAllByOrderByDeliveryDateDescDeliveryNoDesc(PageRequest.of(page - 1, size));
        List<DeliveryWorkbenchDeliveryOrderResponse> items = pageResult.getContent().stream()
                .map(DeliveryOrderEntity::toDomain)
                .map(order -> {
                    SalesOrder salesOrder = findSalesOrder(order.salesOrderNo());
                    return new DeliveryWorkbenchDeliveryOrderResponse(
                            order.deliveryNo(),
                            order.salesOrderNo(),
                            salesOrder == null ? "" : salesOrder.customerCode(),
                            order.deliveryDate() == null ? null : order.deliveryDate().toString(),
                            formatDecimal(order.totalQuantity()),
                            order.status().name());
                })
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping("/delivery/production-tasks/page")
    public PageResponse<DeliveryWorkbenchProductionTaskResponse> getDeliveryProductionTasksPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(DELIVERY_WORKBENCH_VIEW_PERMISSION);
        var pageResult = productionTasks.findAllByOrderByTaskNoDesc(PageRequest.of(page - 1, size));
        List<DeliveryWorkbenchProductionTaskResponse> items = pageResult.getContent().stream()
                .map(ProductionTaskEntity::toDomain)
                .map(task -> new DeliveryWorkbenchProductionTaskResponse(
                        task.taskNo(),
                        task.salesOrderNo(),
                        task.itemCode(),
                        task.merchandiser(),
                        task.status().name(),
                        formatDecimal(task.plannedInputQty()),
                        formatDecimal(sumTaskReportedOutputQty(task)),
                        formatDecimal(sumTaskProcessingFee(task))))
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping("/delivery/available-batch-lots/page")
    public PageResponse<DeliveryWorkbenchBatchLotResponse> getDeliveryAvailableBatchLotsPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(DELIVERY_WORKBENCH_VIEW_PERMISSION);
        List<SalesOrder> allSalesOrders = salesOrders.findAll(Sort.by(Sort.Direction.ASC, "orderNo")).stream()
                .map(entity -> findSalesOrder(entity.orderNo()))
                .toList();
        Map<String, SalesOrder> salesOrderByNo = allSalesOrders.stream()
                .collect(Collectors.toMap(
                        SalesOrder::orderNo,
                        Function.identity(),
                        (left, right) -> left,
                        LinkedHashMap::new));
        List<ProductionTask> deliveryWorkbenchTasks = productionTasks.findAll(Sort.by(Sort.Direction.ASC, "taskNo")).stream()
                .map(ProductionTaskEntity::toDomain)
                .toList();
        Set<String> settledReworkNos = facade.listReworkSettlementRecords().stream()
                .map(ReworkSettlementRecord::reworkNo)
                .collect(Collectors.toSet());
        var pageResult = batchLots.findDeliveryAvailableBatchLots(PageRequest.of(page - 1, size));
        List<DeliveryWorkbenchBatchLotResponse> items = pageResult.getContent().stream()
                .map(BatchLotEntity::toDomain)
                .map(batchLot -> toDeliveryWorkbenchBatchLotResponse(
                        batchLot,
                        salesOrderByNo,
                        deliveryWorkbenchTasks,
                        settledReworkNos))
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping("/delivery/pending-orders/page")
    public PageResponse<DeliveryWorkbenchPendingOrderResponse> getDeliveryPendingOrdersPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission(DELIVERY_WORKBENCH_VIEW_PERMISSION);
        var pageResult = salesOrders.findAllByStatusInForDeliveryWorkbench(
                List.of(SalesOrder.Status.CONFIRMED, SalesOrder.Status.PARTIALLY_SHIPPED),
                PageRequest.of(page - 1, size));
        List<DeliveryWorkbenchPendingOrderResponse> items = pageResult.getContent().stream()
                .map(entity -> findSalesOrder(entity.orderNo()))
                .flatMap(order -> buildDeliveryWorkbenchPendingOrders(order).stream())
                .toList();
        return toPageResponse(page, size, pageResult.getTotalElements(), pageResult.getTotalPages(), items);
    }

    @GetMapping(
            value = "/delivery-orders/{deliveryNo}/workbook",
            produces = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public ResponseEntity<byte[]> exportDeliveryOrderWorkbook(@PathVariable String deliveryNo) {
        authorizationService.requirePermission(DELIVERY_WORKBENCH_VIEW_PERMISSION);
        DeliveryOrderDetailResponse detail = buildDeliveryOrderDetailResponse(deliveryNo);
        byte[] workbookBytes = deliveryOrderWorkbookExportService.export(
                new DeliveryOrderWorkbookExportService.DeliveryOrderWorkbookData(
                        detail.deliveryNo(),
                        detail.orderNo(),
                        detail.customerName(),
                        detail.orderDate(),
                        detail.deliveryDueDate(),
                        detail.createdAt(),
                        detail.actualDeliveryDate(),
                        detail.itemCode(),
                        detail.productName(),
                        detail.colorName(),
                        detail.colorCode(),
                        detail.orderWeightKg(),
                        detail.orderAmount(),
                        detail.remark(),
                        detail.totalQty(),
                        detail.totalRevenue(),
                        detail.totalCost(),
                        detail.status(),
                        detail.allocations().stream()
                                .map(allocation -> new DeliveryOrderWorkbookExportService.DeliveryAllocationWorkbookRow(
                                        allocation.batchNo(),
                                        allocation.warehouseCode(),
                                        allocation.productName(),
                                        allocation.quantity()))
                                .toList()));
        String fileName = deliveryNo + "-delivery-order.xlsx";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentLength(workbookBytes.length)
                .body(workbookBytes);
    }

    @GetMapping(
            value = "/delivery-orders/{deliveryNo}/print",
            produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> printDeliveryOrder(@PathVariable String deliveryNo) {
        authorizationService.requirePermission(DELIVERY_WORKBENCH_VIEW_PERMISSION);
        DeliveryOrderDetailResponse detail = buildDeliveryOrderDetailResponse(deliveryNo);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/html;charset=UTF-8"))
                .body(buildDeliveryOrderPrintHtml(detail));
    }

    @GetMapping("/delivery-workbench")
    public DeliveryWorkbenchResponse getDeliveryWorkbench() {
        authorizationService.requirePermission(DELIVERY_WORKBENCH_VIEW_PERMISSION);
        return buildDeliveryWorkbench();
    }

    @GetMapping("/reports/profit-share/{period}")
    public ProfitShareStatement getProfitShareStatement(@PathVariable String period) {
        authorizationService.requirePermission("finance:profit-share:view");
        return facade.generateProfitShareStatement(period);
    }

    @GetMapping("/dashboard/summary")
    public DashboardSummaryResponse getDashboardSummary() {
        AuthenticatedUser currentUser = authorizationService.currentUser();
        boolean canViewSalesSummary = currentUser.hasAnyPermission(
                SALES_ROUTE_PERMISSION,
                SALES_CREATE_PERMISSION);
        boolean canViewProductionAssignmentSummary = currentUser.hasAnyPermission(
                PRODUCTION_ASSIGNMENT_ROUTE_PERMISSION,
                PRODUCTION_ASSIGNMENT_WORKBENCH_VIEW_PERMISSION,
                PRODUCTION_ASSIGNMENT_CREATE_PERMISSION);
        boolean canViewProductionSummary = currentUser.hasAnyPermission(
                PRODUCTION_ROUTE_PERMISSION,
                PRODUCTION_REPORT_PERMISSION);
        boolean canViewFinanceSummary = currentUser.hasAnyPermission(
                FINANCE_ROUTE_PERMISSION,
                FINANCE_APPROVE_PERMISSION,
                FINANCE_PROFIT_SHARE_PERMISSION,
                FINANCE_WORKBENCH_VIEW_PERMISSION,
                FINANCE_PAYMENT_CREATE_PERMISSION,
                FINANCE_RECEIPT_CREATE_PERMISSION,
                FINANCE_INVOICE_CREATE_PERMISSION,
                FINANCE_ACCEPTANCE_CREATE_PERMISSION);
        boolean canViewDeliverySummary = currentUser.hasAnyPermission(
                DELIVERY_ROUTE_PERMISSION,
                DELIVERY_WORKBENCH_VIEW_PERMISSION,
                DELIVERY_ORDER_CREATE_PERMISSION);
        boolean canViewInventorySummary = currentUser.hasAnyPermission(
                INVENTORY_ROUTE_PERMISSION,
                INVENTORY_OPENING_BATCH_PERMISSION,
                INVENTORY_INBOUND_PERMISSION);

        SalesWorkbenchResponse salesWorkbench = canViewSalesSummary ? buildSalesWorkbench() : null;
        ProductionAssignmentWorkbenchResponse productionAssignmentWorkbench = canViewProductionAssignmentSummary
                ? buildProductionAssignmentWorkbench()
                : null;
        ProductionWorkbenchResponse productionWorkbench = canViewProductionSummary ? buildProductionWorkbench() : null;
        FinanceWorkbenchResponse financeWorkbench = canViewFinanceSummary ? buildFinanceWorkbench(resolvePeriod(null)) : null;
        DeliveryWorkbenchResponse deliveryWorkbench = canViewDeliverySummary ? buildDeliveryWorkbench() : null;
        InventoryWorkbenchResponse inventoryWorkbench = canViewInventorySummary ? buildInventoryWorkbench() : null;
        List<DashboardTodoItemResponse> todoItems = buildDashboardTodoItems(
                deliveryWorkbench,
                productionAssignmentWorkbench,
                productionWorkbench,
                inventoryWorkbench,
                financeWorkbench);
        List<DashboardWorkflowStageResponse> workflowStages = buildDashboardWorkflowStages(
                salesWorkbench,
                productionAssignmentWorkbench,
                productionWorkbench,
                inventoryWorkbench,
                deliveryWorkbench,
                financeWorkbench);

        if (currentUser.superAdmin()) {
            return new DashboardSummaryResponse(
                    facade.salesOrderCount(),
                    facade.productionTaskCount(),
                    facade.journalEntryCount(),
                    facade.totalBatchCount(),
                    sumVisibleBatchQty(null),
                    todoItems,
                    workflowStages);
        }

        int salesOrderCount = canViewSalesSummary
                ? salesWorkbench == null ? 0 : salesWorkbench.summary().totalOrders()
                : deliveryWorkbench != null ? deliveryWorkbench.summary().pendingOrders() : 0;
        int productionTaskCount = canViewProductionSummary
                ? productionWorkbench == null ? 0 : productionWorkbench.summary().activeTasks()
                : 0;
        int journalEntryCount = canViewFinanceSummary ? facade.journalEntryCount() : 0;
        int batchLotCount = canViewInventorySummary
                ? Math.toIntExact(batchLots.countByWarehouseCodeIn(currentUser.warehouseCodes()))
                : deliveryWorkbench != null ? deliveryWorkbench.summary().availableBatchLots() : 0;
        BigDecimal availableQty = canViewInventorySummary && !currentUser.warehouseCodes().isEmpty()
                ? sumVisibleBatchQty(currentUser.warehouseCodes())
                : deliveryWorkbench != null ? sumAvailableBatchQty(deliveryWorkbench.availableBatchLots()) : BigDecimal.ZERO;
        return new DashboardSummaryResponse(
                salesOrderCount,
                productionTaskCount,
                journalEntryCount,
                batchLotCount,
                availableQty,
                todoItems,
                workflowStages);
    }

    private DeliveryOrderDetailResponse buildDeliveryOrderDetailResponse(String deliveryNo) {
        DeliveryOrder deliveryOrder = deliveryOrders.findById(deliveryNo)
                .map(entity -> entity.toDomain())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "DELIVERY_ORDER_NOT_FOUND", "发货单不存在"));
        SalesOrder salesOrder = findSalesOrder(deliveryOrder.salesOrderNo());
        String detailItemCode = normalizeText(deliveryOrder.itemCode());
        if (detailItemCode.isBlank()) {
            detailItemCode = deliveryOrder.allocations().stream()
                    .map(DeliveryAllocation::batchNo)
                    .map(batchNo -> batchLots.findById(batchNo)
                            .map(entity -> entity.toDomain())
                            .orElse(null))
                    .filter(batchLot -> batchLot != null)
                    .map(BatchLot::itemCode)
                    .findFirst()
                    .orElse("");
        }
        SalesOrder.Item detailItem = salesOrder == null || detailItemCode.isBlank()
                ? null
                : findItemByItemCode(salesOrder, detailItemCode);
        String productName = detailItem == null ? detailItemCode : itemProductName(detailItem);
        SalesOrder.Color detailColor = detailItem == null ? null : findColor(detailItem, detailItemCode);
        List<DeliveryOrderAllocationDetailResponse> allocationDetails = deliveryOrder.allocations().stream()
                .map(allocation -> {
                    BatchLot batchLot = batchLots.findById(allocation.batchNo())
                            .map(entity -> entity.toDomain())
                            .orElse(null);
                    SalesOrder.Item allocationItem = salesOrder == null || batchLot == null
                            ? null
                            : findItemByItemCode(salesOrder, batchLot.itemCode());
                    return new DeliveryOrderAllocationDetailResponse(
                            allocation.batchNo(),
                            formatDecimal(allocation.quantity()),
                            batchLot == null ? "" : batchLot.warehouseCode(),
                            allocationItem == null ? (batchLot == null ? "" : batchLot.itemCode()) : itemProductName(allocationItem));
                })
                .toList();
        return new DeliveryOrderDetailResponse(
                deliveryOrder.deliveryNo(),
                deliveryOrder.salesOrderNo(),
                salesOrder == null ? "" : salesOrder.customerCode(),
                salesOrder == null || salesOrder.orderDate() == null
                        ? null
                        : salesOrder.orderDate().toString(),
                salesOrder == null || salesOrder.deliveryDueDate() == null
                        ? null
                        : salesOrder.deliveryDueDate().toString(),
                detailItemCode,
                productName,
                detailColor == null ? "" : detailColor.colorName(),
                detailColor == null ? "" : detailColor.colorCode(),
                deliveryOrder.deliveryDate() == null ? null : deliveryOrder.deliveryDate().toString(),
                salesOrder == null || salesOrder.actualDeliveryDate() == null
                        ? null
                        : salesOrder.actualDeliveryDate().toString(),
                salesOrder == null ? null : formatOptionalDecimal(salesOrder.orderWeightKg()),
                salesOrder == null ? null : formatOptionalDecimal(salesOrder.orderAmount()),
                salesOrder == null ? "" : salesOrder.remark(),
                formatDecimal(deliveryOrder.totalQuantity()),
                formatDecimal(deliveryOrder.totalRevenue()),
                formatDecimal(deliveryOrder.totalCost()),
                deliveryOrder.status().name(),
                allocationDetails);
    }

    private ProductionAssignmentWorkbookExportService.ProductionAssignmentWorkbookData buildProductionAssignmentWorkbookData(
            String orderNo,
            CreateProductionAssignmentRequest request,
            String actionLabel) {
        SalesOrder salesOrder = requireSalesOrder(orderNo);
        if (salesOrder.status() != SalesOrder.Status.PLANNED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "当前订单不在任务下达阶段");
        }

        LossReview latestLossReview = lossReviews
                .findTopBySalesOrderNoOrderByReviewedAtDescReviewNoDesc(orderNo)
                .map(entity -> entity.toDomain())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "请先登记最新老板核损耗"));
        if (!latestLossReview.reviewNo().equals(normalizeText(request.lossReviewNo()))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", actionLabel + "前请使用最新核损耗记录");
        }
        if (DecimalSupport.two(request.lossRate()).compareTo(latestLossReview.lossRate()) != 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", actionLabel + "损耗率必须与最新核损耗记录一致");
        }

        List<ProductionDemand> demands = facade.previewProductionDemands(orderNo);
        return new ProductionAssignmentWorkbookExportService.ProductionAssignmentWorkbookData(
                salesOrder,
                latestLossReview,
                demands,
                request.lossRate(),
                request.instructionSheetNo(),
                request.embryoDetailNo(),
                request.merchandiser(),
                request.note());
    }

    private ColorInventorySummaryWorkbookExportService.ColorInventorySummaryWorkbookData buildColorInventorySummaryWorkbookData(
            String orderNo) {
        SalesOrder salesOrder = requireSalesOrder(orderNo);
        if (salesOrder.status() != SalesOrder.Status.PLANNED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "当前订单不在任务下达阶段");
        }

        LossReview latestLossReview = lossReviews
                .findTopBySalesOrderNoOrderByReviewedAtDescReviewNoDesc(orderNo)
                .map(entity -> entity.toDomain())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "请先登记最新老板核损耗"));
        List<ProductionDemand> demands = facade.previewProductionDemands(orderNo);
        return new ColorInventorySummaryWorkbookExportService.ColorInventorySummaryWorkbookData(
                salesOrder,
                latestLossReview,
                demands);
    }

    private GreigeFabricWorkbookExportService.GreigeFabricWorkbookData buildGreigeFabricWorkbookData(
            String orderNo) {
        SalesOrder salesOrder = requireSalesOrder(orderNo);
        if (salesOrder.status() != SalesOrder.Status.PLANNED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "当前订单不在任务下达阶段");
        }

        LossReview latestLossReview = lossReviews
                .findTopBySalesOrderNoOrderByReviewedAtDescReviewNoDesc(orderNo)
                .map(entity -> entity.toDomain())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "请先登记最新老板核损耗"));
        List<ProductionDemand> demands = facade.previewProductionDemands(orderNo);
        return new GreigeFabricWorkbookExportService.GreigeFabricWorkbookData(
                salesOrder,
                latestLossReview,
                demands);
    }

    private RawMaterialPurchaseWorkbookExportService.RawMaterialPurchaseWorkbookData buildRawMaterialPurchaseWorkbookData(
            String orderNo) {
        SalesOrder salesOrder = requireSalesOrder(orderNo);
        if (salesOrder.status() != SalesOrder.Status.PLANNED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "当前订单不在任务下达阶段");
        }

        LossReview latestLossReview = lossReviews
                .findTopBySalesOrderNoOrderByReviewedAtDescReviewNoDesc(orderNo)
                .map(entity -> entity.toDomain())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "请先登记最新老板核损耗"));
        List<ProductionDemand> demands = facade.previewProductionDemands(orderNo);
        return new RawMaterialPurchaseWorkbookExportService.RawMaterialPurchaseWorkbookData(
                salesOrder,
                latestLossReview,
                demands);
    }

    private DyeingProcessWorkbookExportService.DyeingProcessWorkbookData buildDyeingProcessWorkbookData(String taskNo) {
        DyeingTaskExportContext context = loadDyeingTaskExportContext(taskNo);
        ProductionTask task = context.task();
        SalesOrder salesOrder = context.salesOrder();
        SalesOrder.Item item = context.item();
        SalesOrder.Color color = context.color();
        List<OutsourceProcessReport> dyeingReports = context.dyeingReports();

        BigDecimal totalInputQty = dyeingReports.stream()
                .map(OutsourceProcessReport::inputQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
        BigDecimal totalOutputQty = dyeingReports.stream()
                .map(OutsourceProcessReport::outputQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
        BigDecimal totalProcessingFee = dyeingReports.stream()
                .map(OutsourceProcessReport::processingFee)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
        OutsourceProcessReport latestReport = dyeingReports.isEmpty() ? null : dyeingReports.get(dyeingReports.size() - 1);

        return new DyeingProcessWorkbookExportService.DyeingProcessWorkbookData(
                task.taskNo(),
                task.salesOrderNo(),
                salesOrder.customerCode(),
                salesOrder.orderDate(),
                salesOrder.deliveryDueDate(),
                task.itemCode(),
                item == null ? task.itemCode() : itemProductName(item),
                color == null ? task.itemCode() : buildColorDisplay(color.colorName(), color.colorCode()),
                task.merchandiser(),
                latestReport == null ? "" : normalizeOptionalText(latestReport.outsourceFactory()),
                latestReport == null ? "" : normalizeOptionalText(latestReport.batchNo()),
                color == null ? task.shortageQty() : color.orderedQty(),
                totalInputQty,
                totalOutputQty,
                totalProcessingFee,
                latestReport == null ? "" : normalizeText(latestReport.note()),
                dyeingReports);
    }

    private DyeingShipmentWorkbookExportService.DyeingShipmentWorkbookData buildDyeingShipmentWorkbookData(String taskNo) {
        DyeingTaskExportContext context = loadDyeingTaskExportContext(taskNo);
        ProductionTask task = context.task();
        SalesOrder.Item item = context.item();
        SalesOrder.Color color = context.color();
        return new DyeingShipmentWorkbookExportService.DyeingShipmentWorkbookData(
                task.taskNo(),
                task.salesOrderNo(),
                context.salesOrder().customerCode(),
                item == null ? task.itemCode() : itemProductName(item),
                color == null ? task.itemCode() : buildColorDisplay(color.colorName(), color.colorCode()),
                task.itemCode(),
                context.dyeingReports());
    }

    private DyeingProcessTrackingWorkbookExportService.DyeingProcessTrackingWorkbookData buildDyeingProcessTrackingWorkbookData(
            String taskNo) {
        DyeingTaskExportContext context = loadDyeingTaskExportContext(taskNo);
        ProductionTask task = context.task();
        SalesOrder salesOrder = context.salesOrder();
        SalesOrder.Item item = context.item();
        SalesOrder.Color color = context.color();
        return new DyeingProcessTrackingWorkbookExportService.DyeingProcessTrackingWorkbookData(
                task.taskNo(),
                task.salesOrderNo(),
                salesOrder.customerCode(),
                salesOrder.orderDate(),
                salesOrder.deliveryDueDate(),
                item == null ? task.itemCode() : itemProductName(item),
                color == null ? task.itemCode() : buildColorDisplay(color.colorName(), color.colorCode()),
                task.merchandiser(),
                latestBatchNo(context.dyeingReports()),
                latestOutsourceFactory(context.dyeingReports()),
                context.dyeingReports());
    }

    private DyeingReturnReconciliationWorkbookExportService.DyeingReturnReconciliationWorkbookData
            buildDyeingReturnReconciliationWorkbookData(String taskNo) {
        DyeingTaskExportContext context = loadDyeingTaskExportContext(taskNo);
        ProductionTask task = context.task();
        SalesOrder salesOrder = context.salesOrder();
        SalesOrder.Item item = context.item();
        SalesOrder.Color color = context.color();
        return new DyeingReturnReconciliationWorkbookExportService.DyeingReturnReconciliationWorkbookData(
                task.taskNo(),
                task.salesOrderNo(),
                salesOrder.customerCode(),
                salesOrder.orderDate(),
                salesOrder.deliveryDueDate(),
                item == null ? task.itemCode() : itemProductName(item),
                color == null ? task.itemCode() : buildColorDisplay(color.colorName(), color.colorCode()),
                task.merchandiser(),
                latestBatchNo(context.dyeingReports()),
                latestOutsourceFactory(context.dyeingReports()),
                buildDyeingReturnReconciliationRows(task, context.dyeingReports()));
    }

    private String buildProductionAssignmentPrintHtml(
            ProductionAssignmentWorkbookExportService.ProductionAssignmentWorkbookData data) {
        StringBuilder html = new StringBuilder();
        BigDecimal totalOrderedQty = data.salesOrder().items().stream()
                .flatMap(item -> item.colors().stream())
                .map(SalesOrder.Color::orderedQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
        BigDecimal totalShortageQty = data.demands().stream()
                .map(ProductionDemand::shortageQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
        BigDecimal totalPlannedInputQty = data.demands().stream()
                .map(demand -> demand.shortageQty().multiply(BigDecimal.ONE.add(data.lossRate())))
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));

        html.append("""
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                  <meta charset="UTF-8" />
                  <title>任务下达打印</title>
                  <style>
                    body {
                      font-family: "Microsoft YaHei", "PingFang SC", sans-serif;
                      color: #1f2937;
                      margin: 24px;
                    }
                    .sheet {
                      max-width: 1180px;
                      margin: 0 auto;
                    }
                    .sheet-header {
                      display: flex;
                      justify-content: space-between;
                      align-items: flex-end;
                      border-bottom: 2px solid #111827;
                      padding-bottom: 12px;
                      margin-bottom: 20px;
                    }
                    .sheet-title {
                      margin: 0;
                      font-size: 28px;
                      letter-spacing: 2px;
                    }
                    .sheet-subtitle {
                      color: #6b7280;
                      margin-top: 6px;
                      font-size: 13px;
                    }
                    .sheet-status {
                      font-size: 13px;
                      padding: 6px 12px;
                      border: 1px solid #d1d5db;
                      border-radius: 999px;
                    }
                    .meta-grid {
                      display: grid;
                      grid-template-columns: repeat(3, minmax(0, 1fr));
                      gap: 12px;
                      margin-bottom: 18px;
                    }
                    .summary-grid {
                      display: grid;
                      grid-template-columns: repeat(4, minmax(0, 1fr));
                      gap: 12px;
                      margin-bottom: 24px;
                    }
                    .meta-item,
                    .summary-card {
                      border: 1px solid #d1d5db;
                      border-radius: 10px;
                      padding: 12px 14px;
                      background: #fafafa;
                    }
                    .summary-card {
                      background: #f8fafc;
                    }
                    .meta-label {
                      font-size: 12px;
                      color: #6b7280;
                      margin-bottom: 6px;
                    }
                    .meta-value {
                      font-size: 16px;
                      font-weight: 600;
                      word-break: break-word;
                    }
                    .section-card {
                      margin-bottom: 20px;
                    }
                    .section-title {
                      font-size: 16px;
                      margin: 0 0 10px;
                    }
                    .remark-box {
                      border: 1px solid #d1d5db;
                      border-radius: 10px;
                      padding: 12px 14px;
                      background: #fafafa;
                      margin-bottom: 20px;
                      line-height: 1.6;
                    }
                    table {
                      width: 100%%;
                      border-collapse: collapse;
                    }
                    th,
                    td {
                      border: 1px solid #d1d5db;
                      padding: 8px 10px;
                      text-align: left;
                      font-size: 12px;
                      vertical-align: top;
                    }
                    th {
                      background: #f3f4f6;
                    }
                    .empty-row {
                      color: #6b7280;
                    }
                    @media print {
                      body {
                        margin: 0;
                      }
                    }
                  </style>
                </head>
                <body>
                  <section class="sheet">
                    <header class="sheet-header">
                      <div>
                        <h1 class="sheet-title">任务下达打印</h1>
                        <div class="sheet-subtitle">老板任务下达口径，基于当前加工指示单与投胚明细草稿实时生成</div>
                      </div>
                      <div class="sheet-status">订单：__ORDER_NO__</div>
                    </header>
                    <section class="meta-grid">
                """.replace("__ORDER_NO__", escapeHtml(displayPrintValue(data.salesOrder().orderNo()))));
        appendPrintMetaItem(html, "加工指示单号", data.instructionSheetNo());
        appendPrintMetaItem(html, "投胚明细号", data.embryoDetailNo());
        appendPrintMetaItem(html, "客户", data.salesOrder().customerCode());
        appendPrintMetaItem(html, "业务员", data.salesOrder().salesperson());
        appendPrintMetaItem(html, "计划交期", data.salesOrder().deliveryDueDate() == null ? null : data.salesOrder().deliveryDueDate().toString());
        appendPrintMetaItem(html, "指定跟单员", data.merchandiser());
        appendPrintMetaItem(html, "核损耗单号", data.lossReview() == null ? null : data.lossReview().reviewNo());
        appendPrintMetaItem(html, "核损耗人", data.lossReview() == null ? null : data.lossReview().reviewedBy());
        appendPrintMetaItem(html, "核损耗时间", data.lossReview() == null || data.lossReview().reviewedAt() == null
                ? null
                : data.lossReview().reviewedAt().toString());
        html.append("""
                    </section>
                    <section class="summary-grid">
                """);
        appendPrintSummaryCard(html, "订单总数量", formatDecimal(totalOrderedQty));
        appendPrintSummaryCard(html, "生产缺口", formatDecimal(totalShortageQty));
        appendPrintSummaryCard(html, "损耗率", formatDecimal(DecimalSupport.two(data.lossRate())));
        appendPrintSummaryCard(html, "计划投料", formatDecimal(totalPlannedInputQty));
        html.append("""
                    </section>
                    <section class="section-card">
                      <h2 class="section-title">下达备注</h2>
                      <div class="remark-box">%s</div>
                    </section>
                """.formatted(escapeHtml(displayPrintValue(data.note()))));

        appendFinanceCostTable(
                html,
                "加工指示单",
                List.of("物料编码", "产品名", "颜色", "色号", "订单数量(匹)", "单价(元/kg)"),
                data.salesOrder().items().stream()
                        .flatMap(item -> item.colors().stream().map(color -> List.of(
                                color.itemCode(),
                                itemProductName(item),
                                normalizeText(color.colorName()),
                                normalizeText(color.colorCode()),
                                formatDecimal(color.orderedQty()),
                                formatDecimal(color.unitPrice()))))
                        .toList());

        appendFinanceCostTable(
                html,
                "投胚明细",
                List.of("需求号", "物料编码", "仓库", "订单数量", "可用库存", "实际缺口", "计划投料"),
                data.demands().stream()
                        .map(demand -> List.of(
                                demand.demandNo(),
                                demand.itemCode(),
                                demand.warehouseCode(),
                                formatDecimal(demand.orderedQty()),
                                formatDecimal(demand.inventoryQty()),
                                formatDecimal(demand.shortageQty()),
                                formatDecimal(DecimalSupport.two(
                                        demand.shortageQty().multiply(BigDecimal.ONE.add(data.lossRate()))))))
                        .toList());
        html.append("""
                  </section>
                </body>
                </html>
        """);
        return html.toString();
    }

    private String buildDyeingProcessPrintHtml(
            DyeingProcessWorkbookExportService.DyeingProcessWorkbookData data) {
        StringBuilder html = new StringBuilder();
        html.append("""
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                  <meta charset="UTF-8" />
                  <title>染色工艺单打印</title>
                  <style>
                    body {
                      font-family: "Microsoft YaHei", "PingFang SC", sans-serif;
                      color: #1f2937;
                      margin: 24px;
                      background: #f8fafc;
                    }
                    .sheet {
                      max-width: 1120px;
                      margin: 0 auto;
                    }
                    .sheet-header {
                      display: flex;
                      justify-content: space-between;
                      align-items: flex-start;
                      gap: 20px;
                      margin-bottom: 20px;
                    }
                    .sheet-title {
                      font-size: 28px;
                      font-weight: 700;
                      margin: 0;
                    }
                    .sheet-subtitle {
                      margin-top: 6px;
                      color: #475569;
                      font-size: 14px;
                    }
                    .sheet-status {
                      font-size: 14px;
                      color: #475569;
                    }
                    .meta-grid,
                    .summary-grid {
                      display: grid;
                      gap: 12px;
                      margin-bottom: 20px;
                    }
                    .meta-grid {
                      grid-template-columns: repeat(4, minmax(0, 1fr));
                    }
                    .summary-grid {
                      grid-template-columns: repeat(4, minmax(0, 1fr));
                    }
                    .meta-item,
                    .summary-card,
                    .section-card {
                      border: 1px solid #dbe3f0;
                      border-radius: 12px;
                      background: #ffffff;
                      padding: 14px 16px;
                    }
                    .meta-label,
                    .summary-label {
                      color: #64748b;
                      font-size: 13px;
                      margin-bottom: 6px;
                    }
                    .meta-value {
                      font-size: 16px;
                      font-weight: 600;
                      word-break: break-word;
                    }
                    .summary-value {
                      font-size: 20px;
                      font-weight: 700;
                    }
                    .section-title {
                      font-size: 18px;
                      margin: 0 0 12px;
                    }
                    .remark-box {
                      white-space: pre-wrap;
                      line-height: 1.7;
                    }
                    table {
                      width: 100%;
                      border-collapse: collapse;
                    }
                    th,
                    td {
                      border: 1px solid #dbe3f0;
                      padding: 10px 12px;
                      text-align: left;
                      font-size: 13px;
                      vertical-align: top;
                    }
                    th {
                      background: #eef4ff;
                      color: #1e3a8a;
                    }
                    .empty-row {
                      text-align: center;
                      color: #64748b;
                      padding: 24px 12px;
                    }
                    @media print {
                      body {
                        margin: 0;
                        background: #ffffff;
                      }
                      .sheet {
                        max-width: none;
                      }
                    }
                  </style>
                </head>
                <body>
                  <section class="sheet">
                    <header class="sheet-header">
                      <div>
                        <h1 class="sheet-title">染色工艺单打印</h1>
                        <div class="sheet-subtitle">按生产任务汇总染色工序累计数据与历史上报记录。</div>
                      </div>
                      <div class="sheet-status">打印口径：生产跟单工作台</div>
                    </header>
                    <section class="meta-grid">
                """);
        appendMetaItem(html, "任务号", data.taskNo());
        appendMetaItem(html, "订单号", data.salesOrderNo());
        appendMetaItem(html, "客户", data.customerCode());
        appendMetaItem(html, "跟单员", data.merchandiser());
        appendMetaItem(html, "品名", data.productName());
        appendMetaItem(html, "颜色", data.colorDisplay());
        appendMetaItem(html, "物料编码", data.itemCode());
        appendMetaItem(html, "外协工厂", data.outsourceFactory());
        appendMetaItem(html, "缸号", data.batchNo());
        appendMetaItem(html, "计划交期", data.deliveryDueDate() == null ? "" : data.deliveryDueDate().toString());
        html.append("""
                    </section>
                    <section class="summary-grid">
                """);
        appendSummaryCard(html, "订单数量", formatDecimal(DecimalSupport.two(data.orderedQty())));
        appendSummaryCard(html, "染色累计投料", formatDecimal(DecimalSupport.two(data.totalInputQty())));
        appendSummaryCard(html, "染色累计产出", formatDecimal(DecimalSupport.two(data.totalOutputQty())));
        appendSummaryCard(html, "染色累计加工费", formatDecimal(DecimalSupport.two(data.totalProcessingFee())));
        html.append("""
                    </section>
                    <section class="section-card">
                      <h2 class="section-title">最新备注</h2>
                      <div class="remark-box">
                """);
        html.append(HtmlUtils.htmlEscape(normalizeText(data.latestNote()).isEmpty() ? "—" : normalizeText(data.latestNote())));
        html.append("""
                      </div>
                    </section>
                    <section class="section-card">
                      <h2 class="section-title">染色工序历史</h2>
                      <table>
                        <thead>
                          <tr>
                            <th>上报单号</th>
                            <th>缸号</th>
                            <th>投料</th>
                            <th>产出</th>
                            <th>加工费</th>
                            <th>备注</th>
                            <th>上报时间</th>
                          </tr>
                        </thead>
                        <tbody>
                """);
        if (data.dyeingReports().isEmpty()) {
            html.append("""
                          <tr>
                            <td colspan="7" class="empty-row">当前暂无染色工序上报</td>
                          </tr>
                    """);
        } else {
            for (OutsourceProcessReport report : data.dyeingReports()) {
                html.append("<tr>");
                appendTableCell(html, report.reportNo());
                appendTableCell(html, normalizeOptionalText(report.batchNo()));
                appendTableCell(html, formatDecimal(DecimalSupport.two(report.inputQty())));
                appendTableCell(html, formatDecimal(DecimalSupport.two(report.outputQty())));
                appendTableCell(html, formatDecimal(DecimalSupport.two(report.processingFee())));
                appendTableCell(html, normalizeText(report.note()));
                appendTableCell(html, report.reportedAt() == null ? "" : report.reportedAt().toString());
                html.append("</tr>");
            }
        }
        html.append("""
                        </tbody>
                      </table>
                    </section>
                  </section>
                </body>
                </html>
        """);
        return html.toString();
    }

    private String buildGreigeFabricPrintHtml(
            GreigeFabricWorkbookExportService.GreigeFabricWorkbookData data) {
        StringBuilder html = new StringBuilder();
        List<List<String>> rows = buildGreigeFabricPrintRows(data);
        BigDecimal totalShortageQty = rows.stream()
                .map(row -> parseFormattedDecimal(row.get(2)))
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
        BigDecimal totalPlannedInputQty = rows.stream()
                .map(row -> parseFormattedDecimal(row.get(3)))
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));

        html.append("""
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                  <meta charset="UTF-8" />
                  <title>坯布明细打印</title>
                  <style>
                    body {
                      font-family: "Microsoft YaHei", "PingFang SC", sans-serif;
                      color: #1f2937;
                      margin: 24px;
                      background: #f8fafc;
                    }
                    .sheet {
                      max-width: 1080px;
                      margin: 0 auto;
                    }
                    .sheet-header {
                      display: flex;
                      justify-content: space-between;
                      align-items: flex-start;
                      margin-bottom: 20px;
                    }
                    .sheet-title {
                      font-size: 28px;
                      font-weight: 700;
                      margin: 0;
                    }
                    .sheet-subtitle {
                      margin-top: 6px;
                      color: #475569;
                      font-size: 14px;
                    }
                    .sheet-status {
                      font-size: 14px;
                      color: #475569;
                    }
                    .meta-grid,
                    .summary-grid {
                      display: grid;
                      gap: 12px;
                      margin-bottom: 20px;
                    }
                    .meta-grid {
                      grid-template-columns: repeat(4, minmax(0, 1fr));
                    }
                    .summary-grid {
                      grid-template-columns: repeat(4, minmax(0, 1fr));
                    }
                    .meta-item,
                    .summary-card,
                    .section-card {
                      border: 1px solid #dbe3f0;
                      border-radius: 12px;
                      background: #ffffff;
                      padding: 14px 16px;
                    }
                    .meta-label {
                      color: #64748b;
                      font-size: 13px;
                      margin-bottom: 6px;
                    }
                    .meta-value {
                      font-size: 16px;
                      font-weight: 600;
                    }
                    .section-title {
                      font-size: 18px;
                      margin: 0 0 12px;
                    }
                    .remark-box {
                      white-space: pre-wrap;
                      line-height: 1.7;
                    }
                    table {
                      width: 100%;
                      border-collapse: collapse;
                    }
                    th,
                    td {
                      border: 1px solid #dbe3f0;
                      padding: 10px 12px;
                      text-align: left;
                      vertical-align: top;
                      font-size: 14px;
                    }
                    th {
                      background: #eff6ff;
                      font-weight: 700;
                    }
                    @media print {
                      body {
                        margin: 0;
                        background: #ffffff;
                      }
                    }
                  </style>
                </head>
                <body>
                  <section class="sheet">
                    <header class="sheet-header">
                      <div>
                        <h1 class="sheet-title">坯布明细打印</h1>
                        <div class="sheet-subtitle">按任务下达前订单缺口与核损耗结果生成坯布投料明细</div>
                      </div>
                      <div class="sheet-status">订单：__ORDER_NO__</div>
                    </header>
                    <section class="meta-grid">
                """.replace("__ORDER_NO__", escapeHtml(displayPrintValue(data.salesOrder().orderNo()))));
        appendPrintMetaItem(html, "核损耗单号", data.lossReview().reviewNo());
        appendPrintMetaItem(html, "损耗率", formatDecimal(DecimalSupport.two(data.lossReview().lossRate())));
        appendPrintMetaItem(html, "下单日期", data.salesOrder().orderDate() == null ? null : data.salesOrder().orderDate().toString());
        appendPrintMetaItem(html, "客户", data.salesOrder().customerCode());
        appendPrintMetaItem(html, "业务员", data.salesOrder().salesperson());
        appendPrintMetaItem(html, "计划交期", data.salesOrder().deliveryDueDate() == null ? null : data.salesOrder().deliveryDueDate().toString());
        html.append("""
                    </section>
                    <section class="summary-grid">
                """);
        appendPrintSummaryCard(html, "坯布行数", String.valueOf(rows.size()));
        appendPrintSummaryCard(html, "实际缺口", formatDecimal(totalShortageQty));
        appendPrintSummaryCard(html, "计划投料", formatDecimal(totalPlannedInputQty));
        appendPrintSummaryCard(html, "打印时间", LocalDateTime.now().toString());
        html.append("""
                    </section>
                    <section>
                      <div class="remark-box">当前系统口径：按日期、品名、数量、重量、客户输出坯布明细，价格、金额、染厂、付款情况暂留空。</div>
                    </section>
                """);
        appendFinanceCostTable(
                html,
                "坯布明细",
                List.of("日期", "品名", "数量", "重量(KG)", "价格", "金额", "染厂", "客户", "付款情况"),
                rows);
        html.append("""
                  </section>
                </body>
                </html>
        """);
        return html.toString();
    }

    private String buildColorInventorySummaryPrintHtml(
            ColorInventorySummaryWorkbookExportService.ColorInventorySummaryWorkbookData data) {
        StringBuilder html = new StringBuilder();
        List<List<String>> rows = buildColorInventorySummaryPrintRows(data);
        BigDecimal totalOrderedQty = rows.stream()
                .map(row -> parseFormattedDecimal(row.get(4)))
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
        BigDecimal totalInventoryQty = rows.stream()
                .map(row -> parseFormattedDecimal(row.get(5)))
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
        BigDecimal totalShortageQty = rows.stream()
                .map(row -> parseFormattedDecimal(row.get(6)))
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
        BigDecimal totalPlannedInputQty = rows.stream()
                .map(row -> parseFormattedDecimal(row.get(7)))
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));

        html.append("""
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                  <meta charset="UTF-8" />
                  <title>颜色库存汇总打印</title>
                  <style>
                    body {
                      font-family: "Microsoft YaHei", "PingFang SC", sans-serif;
                      color: #1f2937;
                      margin: 24px;
                    }
                    .sheet {
                      max-width: 1180px;
                      margin: 0 auto;
                    }
                    .sheet-header {
                      display: flex;
                      justify-content: space-between;
                      align-items: flex-end;
                      border-bottom: 2px solid #111827;
                      padding-bottom: 12px;
                      margin-bottom: 20px;
                    }
                    .sheet-title {
                      margin: 0;
                      font-size: 28px;
                      letter-spacing: 2px;
                    }
                    .sheet-subtitle {
                      color: #6b7280;
                      margin-top: 6px;
                      font-size: 13px;
                    }
                    .sheet-status {
                      font-size: 13px;
                      padding: 6px 12px;
                      border: 1px solid #d1d5db;
                      border-radius: 999px;
                    }
                    .meta-grid {
                      display: grid;
                      grid-template-columns: repeat(3, minmax(0, 1fr));
                      gap: 12px;
                      margin-bottom: 18px;
                    }
                    .summary-grid {
                      display: grid;
                      grid-template-columns: repeat(4, minmax(0, 1fr));
                      gap: 12px;
                      margin-bottom: 24px;
                    }
                    .meta-item,
                    .summary-card {
                      border: 1px solid #d1d5db;
                      border-radius: 10px;
                      padding: 12px 14px;
                      background: #fafafa;
                    }
                    .summary-card {
                      background: #f8fafc;
                    }
                    .meta-label {
                      font-size: 12px;
                      color: #6b7280;
                      margin-bottom: 6px;
                    }
                    .meta-value {
                      font-size: 16px;
                      font-weight: 600;
                      word-break: break-word;
                    }
                    .remark-box {
                      border: 1px solid #d1d5db;
                      border-radius: 10px;
                      padding: 12px 14px;
                      background: #fafafa;
                      margin-bottom: 20px;
                      line-height: 1.6;
                    }
                    table {
                      width: 100%%;
                      border-collapse: collapse;
                    }
                    th,
                    td {
                      border: 1px solid #d1d5db;
                      padding: 8px 10px;
                      text-align: left;
                      font-size: 12px;
                      vertical-align: top;
                    }
                    th {
                      background: #f3f4f6;
                    }
                    .empty-row {
                      color: #6b7280;
                    }
                    @media print {
                      body {
                        margin: 0;
                      }
                    }
                  </style>
                </head>
                <body>
                  <section class="sheet">
                    <header class="sheet-header">
                      <div>
                        <h1 class="sheet-title">颜色库存汇总打印</h1>
                        <div class="sheet-subtitle">按订单颜色汇总订单数量、可用库存、实际缺口与计划投料</div>
                      </div>
                      <div class="sheet-status">订单：__ORDER_NO__</div>
                    </header>
                    <section class="meta-grid">
                """.replace("__ORDER_NO__", escapeHtml(displayPrintValue(data.salesOrder().orderNo()))));
        appendPrintMetaItem(html, "核损耗单号", data.lossReview().reviewNo());
        appendPrintMetaItem(html, "损耗率", formatDecimal(DecimalSupport.two(data.lossReview().lossRate())));
        appendPrintMetaItem(html, "下单日期", data.salesOrder().orderDate() == null ? null : data.salesOrder().orderDate().toString());
        appendPrintMetaItem(html, "客户", data.salesOrder().customerCode());
        appendPrintMetaItem(html, "业务员", data.salesOrder().salesperson());
        appendPrintMetaItem(html, "计划交期", data.salesOrder().deliveryDueDate() == null ? null : data.salesOrder().deliveryDueDate().toString());
        html.append("""
                    </section>
                    <section class="summary-grid">
                """);
        appendPrintSummaryCard(html, "订单数量", formatDecimal(totalOrderedQty));
        appendPrintSummaryCard(html, "可用库存", formatDecimal(totalInventoryQty));
        appendPrintSummaryCard(html, "实际缺口", formatDecimal(totalShortageQty));
        appendPrintSummaryCard(html, "计划投料", formatDecimal(totalPlannedInputQty));
        html.append("""
                    </section>
                    <section>
                      <div class="remark-box">当前系统口径：按订单颜色汇总订单数量、可用库存、实际缺口与计划投料。</div>
                    </section>
                """);

        appendFinanceCostTable(
                html,
                "产品名-颜色库存汇总表",
                List.of("下单日期", "产品名", "颜色（含色号）", "物料编码", "订单数量", "可用库存", "实际缺口", "计划投料"),
                rows);
        html.append("""
                  </section>
                </body>
                </html>
        """);
        return html.toString();
    }

    private List<List<String>> buildColorInventorySummaryPrintRows(
            ColorInventorySummaryWorkbookExportService.ColorInventorySummaryWorkbookData data) {
        Map<String, List<ProductionDemand>> demandsByItemCode = new LinkedHashMap<>();
        for (ProductionDemand demand : data.demands()) {
            demandsByItemCode.computeIfAbsent(demand.itemCode(), ignored -> new ArrayList<>()).add(demand);
        }

        LinkedHashMap<String, ColorInventoryPrintAccumulator> grouped = new LinkedHashMap<>();
        for (SalesOrder.Item item : data.salesOrder().items()) {
            for (SalesOrder.Color color : item.colors()) {
                ProductionDemand demand = pollColorInventoryDemand(demandsByItemCode, color.itemCode());
                BigDecimal inventoryQty = demand == null ? DecimalSupport.zero() : DecimalSupport.two(demand.inventoryQty());
                BigDecimal shortageQty = demand == null
                        ? DecimalSupport.two(color.orderedQty())
                        : DecimalSupport.two(demand.shortageQty());
                BigDecimal plannedInputQty = DecimalSupport.two(
                        shortageQty.multiply(BigDecimal.ONE.add(data.lossReview().lossRate())));
                String productName = itemProductName(item);
                String colorDisplay = joinColorInfo(normalizeText(color.colorName()), normalizeText(color.colorCode()));
                String groupKey = productName + "||" + colorDisplay;
                ColorInventoryPrintAccumulator summary = grouped.computeIfAbsent(
                        groupKey,
                        ignored -> new ColorInventoryPrintAccumulator(productName, colorDisplay));
                summary.addItemCode(color.itemCode());
                summary.addOrderedQty(color.orderedQty());
                summary.addInventoryQty(inventoryQty);
                summary.addShortageQty(shortageQty);
                summary.addPlannedInputQty(plannedInputQty);
            }
        }

        List<List<String>> rows = new ArrayList<>();
        String orderDate = data.salesOrder().orderDate() == null ? null : data.salesOrder().orderDate().toString();
        for (ColorInventoryPrintAccumulator summary : grouped.values()) {
            rows.add(List.of(
                    displayPrintValue(orderDate),
                    summary.productName(),
                    summary.colorDisplay(),
                    summary.itemCodes(),
                    formatDecimal(summary.orderedQty()),
                    formatDecimal(summary.inventoryQty()),
                    formatDecimal(summary.shortageQty()),
                    formatDecimal(summary.plannedInputQty())));
        }
        return rows;
    }

    private String buildRawMaterialPurchasePrintHtml(
            RawMaterialPurchaseWorkbookExportService.RawMaterialPurchaseWorkbookData data) {
        StringBuilder html = new StringBuilder();
        List<List<String>> rows = buildRawMaterialPurchasePrintRows(data);
        BigDecimal totalQuantityKg = rows.stream()
                .map(row -> parseFormattedDecimal(row.get(3)))
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));

        html.append("""
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                  <meta charset="UTF-8" />
                  <title>原料采购明细打印</title>
                  <style>
                    body {
                      font-family: "Microsoft YaHei", "PingFang SC", sans-serif;
                      color: #1f2937;
                      margin: 24px;
                      background: #f8fafc;
                    }
                    .sheet {
                      max-width: 1120px;
                      margin: 0 auto;
                    }
                    .sheet-header {
                      display: flex;
                      justify-content: space-between;
                      align-items: flex-start;
                      margin-bottom: 20px;
                    }
                    .sheet-title {
                      font-size: 28px;
                      font-weight: 700;
                      margin: 0;
                    }
                    .sheet-subtitle {
                      margin-top: 6px;
                      color: #475569;
                      font-size: 14px;
                    }
                    .sheet-status {
                      font-size: 14px;
                      color: #475569;
                    }
                    .meta-grid,
                    .summary-grid {
                      display: grid;
                      gap: 12px;
                      margin-bottom: 20px;
                    }
                    .meta-grid {
                      grid-template-columns: repeat(4, minmax(0, 1fr));
                    }
                    .summary-grid {
                      grid-template-columns: repeat(4, minmax(0, 1fr));
                    }
                    .meta-item,
                    .summary-card,
                    .section-card {
                      border: 1px solid #dbe3f0;
                      border-radius: 12px;
                      background: #ffffff;
                      padding: 14px 16px;
                    }
                    .meta-label {
                      color: #64748b;
                      font-size: 13px;
                      margin-bottom: 6px;
                    }
                    .meta-value {
                      font-size: 16px;
                      font-weight: 600;
                    }
                    .remark-box {
                      white-space: pre-wrap;
                      line-height: 1.7;
                    }
                    table {
                      width: 100%;
                      border-collapse: collapse;
                    }
                    th,
                    td {
                      border: 1px solid #dbe3f0;
                      padding: 10px 12px;
                      text-align: left;
                      vertical-align: top;
                      font-size: 14px;
                    }
                    th {
                      background: #eff6ff;
                      font-weight: 700;
                    }
                    @media print {
                      body {
                        margin: 0;
                        background: #ffffff;
                      }
                    }
                  </style>
                </head>
                <body>
                  <section class="sheet">
                    <header class="sheet-header">
                      <div>
                        <h1 class="sheet-title">原料采购明细打印</h1>
                        <div class="sheet-subtitle">按任务下达前订单缺口与核损耗结果生成原料采购计划明细</div>
                      </div>
                      <div class="sheet-status">订单：__ORDER_NO__</div>
                    </header>
                    <section class="meta-grid">
                """.replace("__ORDER_NO__", escapeHtml(displayPrintValue(data.salesOrder().orderNo()))));
        appendPrintMetaItem(html, "核损耗单号", data.lossReview().reviewNo());
        appendPrintMetaItem(html, "损耗率", formatDecimal(DecimalSupport.two(data.lossReview().lossRate())));
        appendPrintMetaItem(html, "下单日期", data.salesOrder().orderDate() == null ? null : data.salesOrder().orderDate().toString());
        appendPrintMetaItem(html, "客户", data.salesOrder().customerCode());
        appendPrintMetaItem(html, "业务员", data.salesOrder().salesperson());
        appendPrintMetaItem(html, "计划交期", data.salesOrder().deliveryDueDate() == null ? null : data.salesOrder().deliveryDueDate().toString());
        html.append("""
                    </section>
                    <section class="summary-grid">
                """);
        appendPrintSummaryCard(html, "原料行数", String.valueOf(rows.size()));
        appendPrintSummaryCard(html, "计划采购重量", formatDecimal(totalQuantityKg));
        appendPrintSummaryCard(html, "订单号", data.salesOrder().orderNo());
        appendPrintSummaryCard(html, "打印时间", LocalDateTime.now().toString());
        html.append("""
                    </section>
                    <section>
                      <div class="remark-box">当前系统口径：按日期、原料名称、数量、订单号、客户/款号输出原料采购明细，规格、单价、金额、批号、加工厂、运费说明暂留空。</div>
                    </section>
                """);
        appendFinanceCostTable(
                html,
                "原料采购明细",
                List.of("日期", "原料名称", "规格", "数量(KG)", "单价(元/KG)", "金额(元)", "批号", "订单号", "加工厂", "运费说明", "客户/款号"),
                rows);
        html.append("""
                  </section>
                </body>
                </html>
        """);
        return html.toString();
    }

    private String buildDyeingShipmentPrintHtml(
            DyeingShipmentWorkbookExportService.DyeingShipmentWorkbookData data) {
        StringBuilder html = new StringBuilder();
        BigDecimal totalOutputQty = data.dyeingReports().stream()
                .map(OutsourceProcessReport::outputQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
        BigDecimal totalProcessingFee = data.dyeingReports().stream()
                .map(OutsourceProcessReport::processingFee)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));

        html.append("""
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                  <meta charset="UTF-8" />
                  <title>染厂出货明细打印</title>
                  <style>
                    body {
                      font-family: "Microsoft YaHei", "PingFang SC", sans-serif;
                      color: #1f2937;
                      margin: 24px;
                      background: #f8fafc;
                    }
                    .sheet {
                      max-width: 1120px;
                      margin: 0 auto;
                    }
                    .sheet-header {
                      display: flex;
                      justify-content: space-between;
                      align-items: flex-start;
                      gap: 20px;
                      margin-bottom: 20px;
                    }
                    .sheet-title {
                      font-size: 28px;
                      font-weight: 700;
                      margin: 0;
                    }
                    .sheet-subtitle {
                      margin-top: 6px;
                      color: #475569;
                      font-size: 14px;
                    }
                    .sheet-status {
                      font-size: 14px;
                      color: #475569;
                    }
                    .meta-grid,
                    .summary-grid {
                      display: grid;
                      gap: 12px;
                      margin-bottom: 18px;
                    }
                    .meta-grid {
                      grid-template-columns: repeat(4, minmax(0, 1fr));
                    }
                    .summary-grid {
                      grid-template-columns: repeat(4, minmax(0, 1fr));
                    }
                    .meta-item,
                    .summary-card {
                      background: #ffffff;
                      border: 1px solid #dbe4f0;
                      border-radius: 12px;
                      padding: 12px 14px;
                    }
                    .meta-label,
                    .summary-label {
                      font-size: 12px;
                      color: #64748b;
                      margin-bottom: 6px;
                    }
                    .meta-value,
                    .summary-value {
                      font-size: 16px;
                      font-weight: 600;
                    }
                    .remark-box {
                      margin-bottom: 16px;
                      padding: 12px 14px;
                      background: #eff6ff;
                      border: 1px solid #bfdbfe;
                      border-radius: 12px;
                      color: #1d4ed8;
                      font-size: 13px;
                    }
                    table {
                      width: 100%;
                      border-collapse: collapse;
                      background: #ffffff;
                    }
                    th,
                    td {
                      border: 1px solid #dbe4f0;
                      padding: 10px 12px;
                      font-size: 13px;
                      text-align: left;
                      vertical-align: top;
                    }
                    th {
                      background: #e2e8f0;
                      font-weight: 700;
                    }
                    @media print {
                      body {
                        margin: 0;
                        background: #ffffff;
                      }
                      .sheet {
                        max-width: none;
                      }
                    }
                  </style>
                </head>
                <body>
                  <section class="sheet">
                    <header class="sheet-header">
                      <div>
                        <h1 class="sheet-title">染厂出货明细打印</h1>
                        <div class="sheet-subtitle">按染色工序上报输出回厂/出货明细，匹数暂缺，金额沿用染色加工费口径。</div>
                      </div>
                      <div class="sheet-status">任务：__TASK_NO__</div>
                    </header>
                    <section class="meta-grid">
                """.replace("__TASK_NO__", escapeHtml(displayPrintValue(data.taskNo()))));
        appendMetaItem(html, "任务号", data.taskNo());
        appendMetaItem(html, "订单号", data.salesOrderNo());
        appendMetaItem(html, "客户", data.customerCode());
        appendMetaItem(html, "物料编码", data.itemCode());
        appendMetaItem(html, "品名", data.productName());
        appendMetaItem(html, "颜色", data.colorDisplay());
        appendMetaItem(html, "外协工厂", latestOutsourceFactory(data.dyeingReports()));
        appendMetaItem(html, "缸号", latestBatchNo(data.dyeingReports()));
        appendMetaItem(html, "染色上报笔数", String.valueOf(data.dyeingReports().size()));
        appendMetaItem(html, "打印时间", LocalDateTime.now().toString());
        html.append("""
                    </section>
                    <section class="summary-grid">
                """);
        appendSummaryCard(html, "累计净重(kg)", formatDecimal(totalOutputQty));
        appendSummaryCard(html, "累计金额(元)", formatDecimal(totalProcessingFee));
        appendSummaryCard(html, "客户/款号(主)", displayPrintValue(data.customerCode()));
        appendSummaryCard(html, "备用款号", displayPrintValue(data.itemCode()));
        html.append("""
                    </section>
                    <section>
                      <div class="remark-box">当前系统口径：每条染色上报生成一条出货明细，单价按“加工费 ÷ 产出数量”推算，批号/工单按“任务号 / 上报单号”展示。</div>
                    </section>
                    <section>
                      <table>
                        <thead>
                          <tr>
                            <th>出货日期</th>
                            <th>品名</th>
                            <th>颜色</th>
                            <th>匹数</th>
                            <th>净重 (kg)</th>
                            <th>单价 (元/kg)</th>
                            <th>金额 (元)</th>
                            <th>缸号</th>
                            <th>外协工厂</th>
                            <th>客户/款号 (主)</th>
                            <th>备用款号</th>
                            <th>批号/工单</th>
                            <th>备注</th>
                          </tr>
                        </thead>
                        <tbody>
                """);
        if (data.dyeingReports().isEmpty()) {
            html.append("<tr>");
            appendTableCell(html, "当前暂无染色工序上报");
            for (int index = 0; index < 10; index++) {
                appendTableCell(html, "—");
            }
            html.append("</tr>");
        } else {
            for (OutsourceProcessReport report : data.dyeingReports()) {
                BigDecimal outputQty = DecimalSupport.two(report.outputQty());
                BigDecimal unitPrice = outputQty.compareTo(DecimalSupport.zero()) <= 0
                        ? DecimalSupport.zero()
                        : DecimalSupport.two(report.processingFee().divide(outputQty, 2, java.math.RoundingMode.HALF_UP));
                html.append("<tr>");
                appendTableCell(html, report.reportedAt() == null ? null : report.reportedAt().toLocalDate().toString());
                appendTableCell(html, data.productName());
                appendTableCell(html, data.colorDisplay());
                appendTableCell(html, "");
                appendTableCell(html, formatDecimal(outputQty));
                appendTableCell(html, formatDecimal(unitPrice));
                appendTableCell(html, formatDecimal(DecimalSupport.two(report.processingFee())));
                appendTableCell(html, normalizeOptionalText(report.batchNo()));
                appendTableCell(html, normalizeOptionalText(report.outsourceFactory()));
                appendTableCell(html, data.customerCode());
                appendTableCell(html, data.itemCode());
                appendTableCell(html, data.taskNo() + " / " + report.reportNo());
                appendTableCell(html, report.note());
                html.append("</tr>");
            }
        }
        html.append("""
                        </tbody>
                      </table>
                    </section>
                  </section>
                </body>
                </html>
        """);
        return html.toString();
    }

    private String buildDyeingProcessTrackingPrintHtml(
            DyeingProcessTrackingWorkbookExportService.DyeingProcessTrackingWorkbookData data) {
        StringBuilder html = new StringBuilder();
        BigDecimal totalInputQty = data.dyeingReports().stream()
                .map(OutsourceProcessReport::inputQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
        BigDecimal totalOutputQty = data.dyeingReports().stream()
                .map(OutsourceProcessReport::outputQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
        BigDecimal totalProcessingFee = data.dyeingReports().stream()
                .map(OutsourceProcessReport::processingFee)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));

        html.append("""
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                  <meta charset="UTF-8" />
                  <title>染厂过程表打印</title>
                  <style>
                    body {
                      font-family: "Microsoft YaHei", "PingFang SC", sans-serif;
                      color: #1f2937;
                      margin: 24px;
                      background: #f8fafc;
                    }
                    .sheet {
                      max-width: 1180px;
                      margin: 0 auto;
                    }
                    .sheet-header {
                      display: flex;
                      justify-content: space-between;
                      align-items: flex-end;
                      border-bottom: 2px solid #111827;
                      padding-bottom: 12px;
                      margin-bottom: 20px;
                    }
                    .sheet-title {
                      margin: 0;
                      font-size: 28px;
                      letter-spacing: 2px;
                    }
                    .sheet-subtitle {
                      color: #6b7280;
                      margin-top: 6px;
                      font-size: 13px;
                    }
                    .meta-grid {
                      display: grid;
                      grid-template-columns: repeat(4, minmax(0, 1fr));
                      gap: 12px;
                      margin-bottom: 20px;
                    }
                    .meta-card {
                      background: #ffffff;
                      border: 1px solid #d1d5db;
                      border-radius: 10px;
                      padding: 12px;
                    }
                    .meta-label {
                      font-size: 12px;
                      color: #6b7280;
                      margin-bottom: 6px;
                    }
                    .meta-value {
                      font-size: 16px;
                      font-weight: 600;
                    }
                    table {
                      width: 100%;
                      border-collapse: collapse;
                      background: #ffffff;
                    }
                    th, td {
                      border: 1px solid #d1d5db;
                      padding: 10px 12px;
                      font-size: 13px;
                      text-align: left;
                      vertical-align: top;
                    }
                    th {
                      background: #e5e7eb;
                    }
                    .summary-grid {
                      display: grid;
                      grid-template-columns: repeat(3, minmax(0, 1fr));
                      gap: 12px;
                      margin-bottom: 20px;
                    }
                    .summary-card {
                      background: #ffffff;
                      border: 1px solid #d1d5db;
                      border-radius: 10px;
                      padding: 12px;
                    }
                    .summary-value {
                      font-size: 20px;
                      font-weight: 700;
                      margin-top: 6px;
                    }
                  </style>
                </head>
                <body>
                  <div class="sheet">
                    <div class="sheet-header">
                      <div>
                        <h1 class="sheet-title">染厂过程表打印</h1>
                        <div class="sheet-subtitle">按生产任务汇总当前染色工序上报，用于跟踪回厂过程与加工进度。</div>
                      </div>
                    </div>
                """);

        html.append("<div class=\"meta-grid\">");
        appendMetaItem(html, "任务号", data.taskNo());
        appendMetaItem(html, "订单号", data.salesOrderNo());
        appendMetaItem(html, "客户", data.customerCode());
        appendMetaItem(html, "计划交期", data.deliveryDueDate() == null ? "" : data.deliveryDueDate().toString());
        appendMetaItem(html, "品名", data.productName());
        appendMetaItem(html, "颜色", data.colorDisplay());
        appendMetaItem(html, "跟单员", data.merchandiser());
        appendMetaItem(html, "外协工厂", data.outsourceFactory());
        appendMetaItem(html, "缸号", data.batchNo());
        appendMetaItem(html, "下单日期", data.orderDate() == null ? "" : data.orderDate().toString());
        html.append("</div>");

        html.append("<div class=\"summary-grid\">");
        appendSummaryCard(html, "累计投料", formatDecimal(totalInputQty));
        appendSummaryCard(html, "累计产出", formatDecimal(totalOutputQty));
        appendSummaryCard(html, "累计加工费", formatDecimal(totalProcessingFee));
        html.append("</div>");

        html.append("""
                    <table>
                      <thead>
                        <tr>
                          <th>序号</th>
                          <th>上报单号</th>
                          <th>上报时间</th>
                          <th>投料数量</th>
                          <th>产出数量</th>
                          <th>加工费</th>
                          <th>备注</th>
                        </tr>
                      </thead>
                      <tbody>
                """);

        if (data.dyeingReports().isEmpty()) {
            html.append("""
                        <tr>
                          <td colspan="7">当前暂无染色工序上报</td>
                        </tr>
                    """);
        } else {
            int index = 1;
            for (OutsourceProcessReport report : data.dyeingReports()) {
                html.append("<tr>")
                        .append("<td>").append(index++).append("</td>")
                        .append("<td>").append(escapeHtml(report.reportNo())).append("</td>")
                        .append("<td>").append(escapeHtml(report.reportedAt() == null ? "" : report.reportedAt().toString())).append("</td>")
                        .append("<td>").append(escapeHtml(formatDecimal(report.inputQty()))).append("</td>")
                        .append("<td>").append(escapeHtml(formatDecimal(report.outputQty()))).append("</td>")
                        .append("<td>").append(escapeHtml(formatDecimal(report.processingFee()))).append("</td>")
                        .append("<td>").append(escapeHtml(normalizeText(report.note()))).append("</td>")
                        .append("</tr>");
            }
        }

        html.append("""
                      </tbody>
                    </table>
                  </div>
                </body>
                </html>
                """);
        return html.toString();
    }

    private String buildDyeingReturnReconciliationPrintHtml(
            DyeingReturnReconciliationWorkbookExportService.DyeingReturnReconciliationWorkbookData data) {
        StringBuilder html = new StringBuilder();
        BigDecimal totalInputQty = data.rows().stream()
                .map(DyeingReturnReconciliationWorkbookExportService.DyeingReturnReconciliationRow::inputQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
        BigDecimal totalOutputQty = data.rows().stream()
                .map(DyeingReturnReconciliationWorkbookExportService.DyeingReturnReconciliationRow::outputQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
        BigDecimal totalProcessingFee = data.rows().stream()
                .map(DyeingReturnReconciliationWorkbookExportService.DyeingReturnReconciliationRow::processingFee)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
        BigDecimal totalReconcilableOutputQty = data.rows().stream()
                .map(DyeingReturnReconciliationWorkbookExportService.DyeingReturnReconciliationRow::reconcilableOutputQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
        BigDecimal totalPendingReworkQty = data.rows().stream()
                .map(DyeingReturnReconciliationWorkbookExportService.DyeingReturnReconciliationRow::pendingReworkQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
        BigDecimal totalReworkQty = data.rows().stream()
                .map(DyeingReturnReconciliationWorkbookExportService.DyeingReturnReconciliationRow::totalReworkQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));

        html.append("""
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                  <meta charset="UTF-8" />
                  <title>回厂对账单打印</title>
                  <style>
                    body {
                      font-family: "Microsoft YaHei", "PingFang SC", sans-serif;
                      color: #1f2937;
                      margin: 24px;
                      background: #f8fafc;
                    }
                    .sheet {
                      max-width: 1180px;
                      margin: 0 auto;
                    }
                    .sheet-header {
                      display: flex;
                      justify-content: space-between;
                      align-items: flex-start;
                      gap: 20px;
                      margin-bottom: 20px;
                    }
                    .sheet-title {
                      font-size: 28px;
                      font-weight: 700;
                      margin: 0;
                    }
                    .sheet-subtitle {
                      margin-top: 6px;
                      color: #475569;
                      font-size: 14px;
                    }
                    .sheet-status {
                      font-size: 14px;
                      color: #475569;
                    }
                    .meta-grid,
                    .summary-grid {
                      display: grid;
                      gap: 12px;
                      margin-bottom: 18px;
                    }
                    .meta-grid {
                      grid-template-columns: repeat(4, minmax(0, 1fr));
                    }
                    .summary-grid {
                      grid-template-columns: repeat(4, minmax(0, 1fr));
                    }
                    .meta-item,
                    .summary-card {
                      background: #ffffff;
                      border: 1px solid #dbe4f0;
                      border-radius: 12px;
                      padding: 12px 14px;
                    }
                    .meta-label,
                    .summary-label {
                      font-size: 12px;
                      color: #64748b;
                      margin-bottom: 6px;
                    }
                    .meta-value,
                    .summary-value {
                      font-size: 16px;
                      font-weight: 600;
                    }
                    .remark-box {
                      margin-bottom: 16px;
                      padding: 12px 14px;
                      background: #eff6ff;
                      border: 1px solid #bfdbfe;
                      border-radius: 12px;
                      color: #1d4ed8;
                      font-size: 13px;
                    }
                    table {
                      width: 100%;
                      border-collapse: collapse;
                      background: #ffffff;
                    }
                    th,
                    td {
                      border: 1px solid #dbe4f0;
                      padding: 10px 12px;
                      font-size: 13px;
                      text-align: left;
                      vertical-align: top;
                    }
                    th {
                      background: #e2e8f0;
                      font-weight: 700;
                    }
                    @media print {
                      body {
                        margin: 0;
                        background: #ffffff;
                      }
                      .sheet {
                        max-width: none;
                      }
                    }
                  </style>
                </head>
                <body>
                  <section class="sheet">
                    <header class="sheet-header">
                      <div>
                        <h1 class="sheet-title">回厂对账单打印</h1>
                        <div class="sheet-subtitle">按染色工序上报汇总回厂数量与加工费，作为回厂对账的系统口径草稿。</div>
                      </div>
                      <div class="sheet-status">任务：__TASK_NO__</div>
                    </header>
                    <section class="meta-grid">
                """.replace("__TASK_NO__", escapeHtml(displayPrintValue(data.taskNo()))));
        appendMetaItem(html, "任务号", data.taskNo());
        appendMetaItem(html, "订单号", data.salesOrderNo());
        appendMetaItem(html, "客户", data.customerCode());
        appendMetaItem(html, "计划交期", data.deliveryDueDate() == null ? "" : data.deliveryDueDate().toString());
        appendMetaItem(html, "品名", data.productName());
        appendMetaItem(html, "颜色", data.colorDisplay());
        appendMetaItem(html, "跟单员", data.merchandiser());
        appendMetaItem(html, "外协工厂", data.outsourceFactory());
        appendMetaItem(html, "缸号", data.batchNo());
        appendMetaItem(html, "打印时间", LocalDateTime.now().toString());
        html.append("""
                    </section>
                    <section class="summary-grid">
                """);
        appendSummaryCard(html, "累计投料", formatDecimal(totalInputQty));
        appendSummaryCard(html, "累计回厂", formatDecimal(totalOutputQty));
        appendSummaryCard(html, "可对账产出", formatDecimal(totalReconcilableOutputQty));
        appendSummaryCard(html, "返工中数量", formatDecimal(totalPendingReworkQty));
        appendSummaryCard(html, "累计返工数量", formatDecimal(totalReworkQty));
        appendSummaryCard(html, "累计加工费", formatDecimal(totalProcessingFee));
        appendSummaryCard(html, "对账状态", summarizeReconciliationStatus(data.rows()));
        html.append("""
                    </section>
                    <section>
                      <div class="remark-box">当前系统口径：每条染色上报生成一条回厂对账明细，回厂数量沿用染色产出数量；可对账产出按“产出数量 - 返工中数量”计算；返工明细摘要按“返工单号/状态/数量/原因”展示。</div>
                    </section>
                    <section>
                      <table>
                        <thead>
                          <tr>
                            <th>序号</th>
                            <th>回厂日期</th>
                            <th>上报单号</th>
                            <th>缸号</th>
                            <th>投料数量</th>
                            <th>回厂数量</th>
                            <th>可对账产出</th>
                            <th>返工中数量</th>
                            <th>累计返工数量</th>
                            <th>加工费</th>
                            <th>单价(元/kg)</th>
                            <th>对账状态</th>
                            <th>返工明细</th>
                            <th>备注</th>
                          </tr>
                        </thead>
                        <tbody>
                """);
        if (data.rows().isEmpty()) {
            html.append("<tr>");
            appendTableCell(html, "当前暂无染色工序上报");
            for (int index = 0; index < 12; index++) {
                appendTableCell(html, "—");
            }
            html.append("</tr>");
        } else {
            for (int index = 0; index < data.rows().size(); index++) {
                DyeingReturnReconciliationWorkbookExportService.DyeingReturnReconciliationRow row = data.rows().get(index);
                BigDecimal outputQty = DecimalSupport.two(row.outputQty());
                BigDecimal unitPrice = outputQty.compareTo(DecimalSupport.zero()) <= 0
                        ? DecimalSupport.zero()
                        : DecimalSupport.two(row.processingFee().divide(outputQty, 2, java.math.RoundingMode.HALF_UP));
                html.append("<tr>");
                appendTableCell(html, String.valueOf(index + 1));
                appendTableCell(html, row.reportedAt() == null ? null : row.reportedAt().toLocalDate().toString());
                appendTableCell(html, row.reportNo());
                appendTableCell(html, row.batchNo());
                appendTableCell(html, formatDecimal(DecimalSupport.two(row.inputQty())));
                appendTableCell(html, formatDecimal(outputQty));
                appendTableCell(html, formatDecimal(DecimalSupport.two(row.reconcilableOutputQty())));
                appendTableCell(html, formatDecimal(DecimalSupport.two(row.pendingReworkQty())));
                appendTableCell(html, formatDecimal(DecimalSupport.two(row.totalReworkQty())));
                appendTableCell(html, formatDecimal(DecimalSupport.two(row.processingFee())));
                appendTableCell(html, formatDecimal(unitPrice));
                appendTableCell(html, row.reconciliationStatus().displayLabel());
                appendTableCell(html, row.reworkSummary());
                appendTableCell(html, row.note());
                html.append("</tr>");
            }
        }
        html.append("""
                        </tbody>
                      </table>
                    </section>
                  </section>
                </body>
                </html>
        """);
        return html.toString();
    }

    private List<DyeingReturnReconciliationWorkbookExportService.DyeingReturnReconciliationRow>
            buildDyeingReturnReconciliationRows(ProductionTask task, List<OutsourceProcessReport> dyeingReports) {
        List<DyeingReturnReconciliationWorkbookExportService.DyeingReturnReconciliationRow> rows = new ArrayList<>();
        for (OutsourceProcessReport report : dyeingReports) {
            rows.add(new DyeingReturnReconciliationWorkbookExportService.DyeingReturnReconciliationRow(
                    report.reportNo(),
                    report.reportedAt(),
                    normalizeText(report.batchNo()),
                    DecimalSupport.two(report.inputQty()),
                    DecimalSupport.two(report.outputQty()),
                    task.reconcilableOutputQtyOf(report.reportNo()),
                    task.pendingReworkQtyOf(report.reportNo()),
                    task.reworkedQtyOf(report.reportNo()),
                    DecimalSupport.two(report.processingFee()),
                    report.reconciliationStatus(),
                    summarizeProcessReworks(task.processReworks(), report.reportNo()),
                    normalizeText(report.note())));
        }
        return rows;
    }

    private String summarizeProcessReworks(List<ProcessReworkRecord> processReworks, String reportNo) {
        Set<String> settledReworkNos = facade.listReworkSettlementRecords().stream()
                .map(ReworkSettlementRecord::reworkNo)
                .collect(java.util.stream.Collectors.toSet());
        return processReworks.stream()
                .filter(rework -> rework.reportNo().equals(reportNo))
                .map(rework -> "%s/%s/%s/%s".formatted(
                        rework.reworkNo(),
                        settledReworkNos.contains(rework.reworkNo())
                                ? "已核销"
                                : (rework.status() == ProcessReworkRecord.Status.RETURNED ? "已回厂" : "返工中"),
                        formatDecimal(rework.reworkQty()),
                        normalizeText(rework.note())))
                .reduce((left, right) -> left + "；" + right)
                .orElse("");
    }

    private String summarizeReconciliationStatus(
            List<DyeingReturnReconciliationWorkbookExportService.DyeingReturnReconciliationRow> rows) {
        if (rows.isEmpty()) {
            return "无记录";
        }
        boolean allReconciled = rows.stream()
                .allMatch(row -> row.reconciliationStatus() == com.textile.erp.domain.ReconciliationStatus.RECONCILED);
        if (allReconciled) {
            return "已对账";
        }
        boolean hasReworkInProgress = rows.stream()
                .anyMatch(row -> row.reconciliationStatus() == com.textile.erp.domain.ReconciliationStatus.REWORK_IN_PROGRESS);
        if (hasReworkInProgress) {
            return "返工中";
        }
        boolean hasPendingAfterRework = rows.stream()
                .anyMatch(row -> row.reconciliationStatus() == com.textile.erp.domain.ReconciliationStatus.PENDING_RECONCILIATION_AFTER_REWORK);
        if (hasPendingAfterRework) {
            return "待重对账";
        }
        boolean hasPartiallyReconciled = rows.stream()
                .anyMatch(row -> row.reconciliationStatus() == com.textile.erp.domain.ReconciliationStatus.PARTIALLY_RECONCILED);
        if (hasPartiallyReconciled) {
            return "部分对账";
        }
        return "待对账";
    }

    private ProcessReworkResponse toProcessReworkResponse(ProcessReworkRecord reworkRecord) {
        return new ProcessReworkResponse(
                reworkRecord.reworkNo(),
                reworkRecord.reportNo(),
                formatDecimal(reworkRecord.reworkQty()),
                reworkRecord.status().name(),
                facade.listReworkSettlementRecords().stream()
                        .anyMatch(record -> record.reworkNo().equals(reworkRecord.reworkNo()))
                        ? "SETTLED"
                        : "PENDING",
                normalizeOptionalText(reworkRecord.initiatedBy()),
                reworkRecord.initiatedAt() == null ? null : reworkRecord.initiatedAt().toString(),
                normalizeOptionalText(reworkRecord.returnedBy()),
                reworkRecord.returnedAt() == null ? null : reworkRecord.returnedAt().toString(),
                normalizeOptionalText(reworkRecord.note()));
    }

    private void appendMetaItem(StringBuilder html, String label, String value) {
        html.append("""
                  <div class="meta-item">
                    <div class="meta-label">
                """);
        html.append(HtmlUtils.htmlEscape(label));
        html.append("""
                    </div>
                    <div class="meta-value">
                """);
        html.append(HtmlUtils.htmlEscape(normalizeText(value).isEmpty() ? "—" : normalizeText(value)));
        html.append("""
                    </div>
                  </div>
                """);
    }

    private void appendSummaryCard(StringBuilder html, String label, String value) {
        html.append("""
                  <div class="summary-card">
                    <div class="summary-label">
                """);
        html.append(HtmlUtils.htmlEscape(label));
        html.append("""
                    </div>
                    <div class="summary-value">
                """);
        html.append(HtmlUtils.htmlEscape(normalizeText(value).isEmpty() ? "—" : normalizeText(value)));
        html.append("""
                    </div>
                  </div>
                """);
    }

    private void appendTableCell(StringBuilder html, String value) {
        html.append("<td>");
        html.append(HtmlUtils.htmlEscape(normalizeText(value).isEmpty() ? "—" : normalizeText(value)));
        html.append("</td>");
    }

    private List<List<String>> buildGreigeFabricPrintRows(
            GreigeFabricWorkbookExportService.GreigeFabricWorkbookData data) {
        Map<String, List<ProductionDemand>> demandsByItemCode = new LinkedHashMap<>();
        for (ProductionDemand demand : data.demands()) {
            demandsByItemCode.computeIfAbsent(demand.itemCode(), ignored -> new ArrayList<>()).add(demand);
        }

        List<List<String>> rows = new ArrayList<>();
        String orderDate = data.salesOrder().orderDate() == null ? null : data.salesOrder().orderDate().toString();
        for (SalesOrder.Item item : data.salesOrder().items()) {
            for (SalesOrder.Color color : item.colors()) {
                ProductionDemand demand = pollColorInventoryDemand(demandsByItemCode, color.itemCode());
                BigDecimal shortageQty = demand == null
                        ? DecimalSupport.two(color.orderedQty())
                        : DecimalSupport.two(demand.shortageQty());
                BigDecimal plannedInputQty = DecimalSupport.two(
                        shortageQty.multiply(BigDecimal.ONE.add(data.lossReview().lossRate())));
                rows.add(List.of(
                        displayPrintValue(orderDate),
                        displayPrintValue(item.productName()),
                        formatDecimal(shortageQty),
                        formatDecimal(plannedInputQty),
                        "—",
                        "—",
                        "—",
                        displayPrintValue(data.salesOrder().customerCode()),
                        "—"));
            }
        }
        return rows;
    }

    private List<List<String>> buildRawMaterialPurchasePrintRows(
            RawMaterialPurchaseWorkbookExportService.RawMaterialPurchaseWorkbookData data) {
        Map<String, List<ProductionDemand>> demandsByItemCode = new LinkedHashMap<>();
        for (ProductionDemand demand : data.demands()) {
            demandsByItemCode.computeIfAbsent(demand.itemCode(), ignored -> new ArrayList<>()).add(demand);
        }

        List<List<String>> rows = new ArrayList<>();
        String orderDate = data.salesOrder().orderDate() == null ? null : data.salesOrder().orderDate().toString();
        for (SalesOrder.Item item : data.salesOrder().items()) {
            for (SalesOrder.Color color : item.colors()) {
                ProductionDemand demand = pollColorInventoryDemand(demandsByItemCode, color.itemCode());
                BigDecimal shortageQty = demand == null
                        ? DecimalSupport.two(color.orderedQty())
                        : DecimalSupport.two(demand.shortageQty());
                BigDecimal plannedInputQty = DecimalSupport.two(
                        shortageQty.multiply(BigDecimal.ONE.add(data.lossReview().lossRate())));
                rows.add(List.of(
                        displayPrintValue(orderDate),
                        displayPrintValue(item.productName()),
                        "—",
                        formatDecimal(plannedInputQty),
                        "—",
                        "—",
                        "—",
                        displayPrintValue(data.salesOrder().orderNo()),
                        "—",
                        "—",
                        displayPrintValue(data.salesOrder().customerCode() + "/" + color.itemCode())));
            }
        }
        return rows;
    }

    private ProductionDemand pollColorInventoryDemand(
            Map<String, List<ProductionDemand>> demandsByItemCode,
            String itemCode) {
        List<ProductionDemand> demands = demandsByItemCode.get(itemCode);
        if (demands == null || demands.isEmpty()) {
            return null;
        }
        return demands.remove(0);
    }

    private String buildDeliveryOrderPrintHtml(DeliveryOrderDetailResponse detail) {
        StringBuilder html = new StringBuilder();
        html.append("""
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                  <meta charset="UTF-8" />
                  <title>打印发货单</title>
                  <style>
                    body {
                      font-family: "Microsoft YaHei", "PingFang SC", sans-serif;
                      color: #1f2937;
                      margin: 24px;
                    }
                    .sheet {
                      max-width: 980px;
                      margin: 0 auto;
                    }
                    .sheet-header {
                      display: flex;
                      justify-content: space-between;
                      align-items: flex-end;
                      border-bottom: 2px solid #111827;
                      padding-bottom: 12px;
                      margin-bottom: 20px;
                    }
                    .sheet-title {
                      margin: 0;
                      font-size: 28px;
                      letter-spacing: 2px;
                    }
                    .sheet-subtitle {
                      color: #6b7280;
                      margin-top: 6px;
                      font-size: 13px;
                    }
                    .sheet-status {
                      font-size: 13px;
                      padding: 6px 12px;
                      border: 1px solid #d1d5db;
                      border-radius: 999px;
                    }
                    .meta-grid {
                      display: grid;
                      grid-template-columns: repeat(3, minmax(0, 1fr));
                      gap: 12px;
                      margin-bottom: 18px;
                    }
                    .meta-item {
                      border: 1px solid #e5e7eb;
                      border-radius: 10px;
                      padding: 12px 14px;
                      min-height: 64px;
                    }
                    .meta-label {
                      font-size: 12px;
                      color: #6b7280;
                      margin-bottom: 6px;
                    }
                    .meta-value {
                      font-size: 16px;
                      font-weight: 600;
                      word-break: break-word;
                    }
                    .summary-grid {
                      display: grid;
                      grid-template-columns: repeat(4, minmax(0, 1fr));
                      gap: 12px;
                      margin-bottom: 20px;
                    }
                    .summary-card {
                      background: #f8fafc;
                      border: 1px solid #e2e8f0;
                      border-radius: 10px;
                      padding: 12px 14px;
                    }
                    .summary-card .meta-value {
                      font-size: 18px;
                    }
                    .section-title {
                      font-size: 16px;
                      margin: 0 0 10px;
                    }
                    .remark-box {
                      border: 1px solid #e5e7eb;
                      border-radius: 10px;
                      padding: 12px 14px;
                      background: #fafafa;
                      margin-bottom: 20px;
                      line-height: 1.6;
                    }
                    table {
                      width: 100%%;
                      border-collapse: collapse;
                    }
                    th,
                    td {
                      border: 1px solid #d1d5db;
                      padding: 10px 12px;
                      text-align: left;
                      font-size: 13px;
                    }
                    th {
                      background: #f3f4f6;
                    }
                    .align-right {
                      text-align: right;
                    }
                    @media print {
                      body {
                        margin: 0;
                      }
                    }
                  </style>
                </head>
                <body>
                  <section class="sheet">
                    <header class="sheet-header">
                      <div>
                        <h1 class="sheet-title">打印发货单</h1>
                        <div class="sheet-subtitle">理单员打印口径，复用系统发货单详情数据生成</div>
                      </div>
                      <div class="sheet-status">状态：__STATUS__</div>
                    </header>
                    <section class="meta-grid">
                """.replace("__STATUS__", escapeHtml(displayPrintValue(detail.status()))));
        appendPrintMetaItem(html, "发货单号", detail.deliveryNo());
        appendPrintMetaItem(html, "对应订单", detail.orderNo());
        appendPrintMetaItem(html, "客户", detail.customerName());
        appendPrintMetaItem(html, "发货日期", detail.createdAt());
        appendPrintMetaItem(html, "计划交期", detail.deliveryDueDate());
        appendPrintMetaItem(html, "实际交期", detail.actualDeliveryDate());
        appendPrintMetaItem(html, "物料编码", detail.itemCode());
        appendPrintMetaItem(html, "品名", detail.productName());
        appendPrintMetaItem(html, "颜色 / 色号", joinColorInfo(detail.colorName(), detail.colorCode()));
        html.append("""
                    </section>
                    <section class="summary-grid">
                """);
        appendPrintSummaryCard(html, "发货数量", detail.totalQty());
        appendPrintSummaryCard(html, "发货收入", detail.totalRevenue());
        appendPrintSummaryCard(html, "发货成本", detail.totalCost());
        appendPrintSummaryCard(html, "订单金额", detail.orderAmount());
        html.append("""
                    </section>
                    <section>
                      <h2 class="section-title">订单备注</h2>
                      <div class="remark-box">%s</div>
                    </section>
                    <section>
                      <h2 class="section-title">缸号分配</h2>
                      <table>
                        <thead>
                          <tr>
                            <th>缸号</th>
                            <th>仓库</th>
                            <th>品名</th>
                            <th class="align-right">发货数量</th>
                          </tr>
                        </thead>
                        <tbody>
                """.formatted(escapeHtml(displayPrintValue(detail.remark()))));
        if (detail.allocations().isEmpty()) {
            html.append("""
                          <tr>
                            <td colspan="4">暂无缸号分配明细</td>
                          </tr>
                    """);
        } else {
            for (DeliveryOrderAllocationDetailResponse allocation : detail.allocations()) {
                html.append("""
                          <tr>
                            <td>%s</td>
                            <td>%s</td>
                            <td>%s</td>
                            <td class="align-right">%s</td>
                          </tr>
                        """.formatted(
                        escapeHtml(displayPrintValue(allocation.batchNo())),
                        escapeHtml(displayPrintValue(allocation.warehouseCode())),
                        escapeHtml(displayPrintValue(allocation.productName())),
                        escapeHtml(displayPrintValue(allocation.quantity()))));
            }
        }
        html.append("""
                        </tbody>
                      </table>
                    </section>
                  </section>
                </body>
                </html>
        """);
        return html.toString();
    }

    private String buildFinanceWorkbenchPrintHtml(String period, FinanceWorkbenchResponse workbench) {
        StringBuilder html = new StringBuilder();
        html.append("""
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                  <meta charset="UTF-8" />
                  <title>财务成本台账打印</title>
                  <style>
                    body {
                      font-family: "Microsoft YaHei", "PingFang SC", sans-serif;
                      color: #1f2937;
                      margin: 24px;
                    }
                    .sheet {
                      max-width: 1180px;
                      margin: 0 auto;
                    }
                    .sheet-header {
                      display: flex;
                      justify-content: space-between;
                      align-items: flex-end;
                      border-bottom: 2px solid #111827;
                      padding-bottom: 12px;
                      margin-bottom: 20px;
                    }
                    .sheet-title {
                      margin: 0;
                      font-size: 28px;
                      letter-spacing: 2px;
                    }
                    .sheet-subtitle {
                      color: #6b7280;
                      margin-top: 6px;
                      font-size: 13px;
                    }
                    .sheet-status {
                      font-size: 13px;
                      padding: 6px 12px;
                      border: 1px solid #d1d5db;
                      border-radius: 999px;
                    }
                    .meta-grid {
                      display: grid;
                      grid-template-columns: repeat(3, minmax(0, 1fr));
                      gap: 12px;
                      margin-bottom: 18px;
                    }
                    .meta-item {
                      border: 1px solid #e5e7eb;
                      border-radius: 10px;
                      padding: 12px 14px;
                      min-height: 64px;
                    }
                    .meta-label {
                      font-size: 12px;
                      color: #6b7280;
                      margin-bottom: 6px;
                    }
                    .meta-value {
                      font-size: 16px;
                      font-weight: 600;
                      word-break: break-word;
                    }
                    .summary-grid {
                      display: grid;
                      grid-template-columns: repeat(4, minmax(0, 1fr));
                      gap: 12px;
                      margin-bottom: 24px;
                    }
                    .summary-card {
                      background: #f8fafc;
                      border: 1px solid #e2e8f0;
                      border-radius: 10px;
                      padding: 12px 14px;
                    }
                    .summary-card .meta-value {
                      font-size: 18px;
                    }
                    .section-title {
                      font-size: 16px;
                      margin: 0 0 10px;
                    }
                    .section-card {
                      margin-bottom: 20px;
                    }
                    table {
                      width: 100%%;
                      border-collapse: collapse;
                    }
                    th,
                    td {
                      border: 1px solid #d1d5db;
                      padding: 8px 10px;
                      text-align: left;
                      font-size: 12px;
                      vertical-align: top;
                    }
                    th {
                      background: #f3f4f6;
                    }
                    .align-right {
                      text-align: right;
                    }
                    .empty-row {
                      color: #6b7280;
                    }
                    @media print {
                      body {
                        margin: 0;
                      }
                    }
                  </style>
                </head>
                <body>
                  <section class="sheet">
                    <header class="sheet-header">
                      <div>
                        <h1 class="sheet-title">财务成本台账打印</h1>
                        <div class="sheet-subtitle">按财务工作台真实接口数据汇总当前期间五张成本子台账</div>
                      </div>
                      <div class="sheet-status">期间：__PERIOD__</div>
                    </header>
                    <section class="meta-grid">
                """.replace("__PERIOD__", escapeHtml(displayPrintValue(period))));
        appendPrintMetaItem(html, "收入", workbench.internalAccountSummary().totalRevenue());
        appendPrintMetaItem(html, "成本", workbench.internalAccountSummary().totalCost());
        appendPrintMetaItem(html, "费用", workbench.internalAccountSummary().totalExpense());
        appendPrintMetaItem(html, "净利润", workbench.internalAccountSummary().netProfit());
        appendPrintMetaItem(html, "应付余额", workbench.summary().outstandingPayableAmount());
        appendPrintMetaItem(html, "应收余额", workbench.summary().outstandingReceivableAmount());
        html.append("""
                    </section>
                    <section class="summary-grid">
                """);
        appendPrintSummaryCard(html, "原料采购", String.valueOf(workbench.rawMaterialPurchases().size()));
        appendPrintSummaryCard(html, "坯布记录", String.valueOf(workbench.greigeFabrics().size()));
        appendPrintSummaryCard(html, "染色加工", String.valueOf(workbench.dyeingProcessings().size()));
        appendPrintSummaryCard(html, "后整理 / 复合", workbench.finishingProcessings().size() + " / " + workbench.compositeProcessings().size());
        html.append("""
                    </section>
                """);
        appendFinanceCostTable(
                html,
                "原料采购台账",
                List.of("采购单号", "日期", "供应商", "规格", "件数", "重量(Kg)", "单价", "金额", "订单号", "备注"),
                workbench.rawMaterialPurchases().stream()
                        .map(row -> List.of(
                                row.purchaseNo(),
                                row.purchaseDate(),
                                row.supplierName(),
                                row.specification(),
                                row.quantityPieces(),
                                row.weightKg(),
                                row.unitPrice(),
                                row.amount(),
                                row.orderNo(),
                                row.note()))
                        .toList());
        appendFinanceCostTable(
                html,
                "坯布台账",
                List.of("记录号", "日期", "单位名称", "规格", "件/箱", "重量(Kg)", "单价", "金额", "订单号", "备注"),
                workbench.greigeFabrics().stream()
                        .map(row -> List.of(
                                row.recordNo(),
                                row.recordDate(),
                                row.vendorName(),
                                row.specification(),
                                row.packageCount(),
                                row.weightKg(),
                                row.unitPrice(),
                                row.amount(),
                                row.orderNo(),
                                row.note()))
                        .toList());
        appendFinanceCostTable(
                html,
                "染色加工台账",
                List.of("记录号", "日期", "染厂", "布种", "颜色+款号", "件数", "重量(Kg)", "单价", "金额", "订单号", "备注"),
                workbench.dyeingProcessings().stream()
                        .map(row -> List.of(
                                row.recordNo(),
                                row.recordDate(),
                                row.vendorName(),
                                row.fabricName(),
                                row.colorWithStyleNo(),
                                row.packageCount(),
                                row.weightKg(),
                                row.unitPrice(),
                                row.amount(),
                                row.orderNo(),
                                row.note()))
                        .toList());
        appendFinanceCostTable(
                html,
                "后整理加工台账",
                List.of("日期", "加工厂", "布种规格", "颜色/成分", "件数", "重量(Kg)", "加工单价", "加工费", "订单号", "备注"),
                workbench.finishingProcessings().stream()
                        .map(row -> List.of(
                                row.recordDate(),
                                row.vendorName(),
                                row.specification(),
                                row.colorComposition(),
                                row.quantityPieces(),
                                row.weightKg(),
                                row.unitPrice(),
                                row.amount(),
                                row.orderNo(),
                                row.note()))
                        .toList());
        appendFinanceCostTable(
                html,
                "复合加工台账",
                List.of("日期", "复合厂", "面料规格", "复合方式", "数量", "单位", "单价", "加工费", "订单号", "备注"),
                workbench.compositeProcessings().stream()
                        .map(row -> List.of(
                                row.recordDate(),
                                row.vendorName(),
                                row.specification(),
                                row.compositeMethod(),
                                row.quantity(),
                                row.unit(),
                                row.unitPrice(),
                                row.amount(),
                                row.orderNo(),
                                row.note()))
                        .toList());
        html.append("""
                  </section>
                </body>
                </html>
                """);
        return html.toString();
    }

    private String buildFinanceWorkbenchSummaryPrintHtml(String period, FinanceWorkbenchResponse workbench) {
        StringBuilder html = new StringBuilder();
        html.append("""
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                  <meta charset="UTF-8" />
                  <title>财务主台账打印</title>
                  <style>
                    body {
                      font-family: "Microsoft YaHei", "PingFang SC", sans-serif;
                      color: #1f2937;
                      margin: 24px;
                    }
                    .sheet {
                      max-width: 1180px;
                      margin: 0 auto;
                    }
                    .sheet-header {
                      display: flex;
                      justify-content: space-between;
                      align-items: flex-end;
                      border-bottom: 2px solid #111827;
                      padding-bottom: 12px;
                      margin-bottom: 20px;
                    }
                    .sheet-title {
                      margin: 0;
                      font-size: 28px;
                      letter-spacing: 2px;
                    }
                    .sheet-subtitle {
                      color: #6b7280;
                      margin-top: 6px;
                      font-size: 13px;
                    }
                    .sheet-status {
                      font-size: 13px;
                      padding: 6px 12px;
                      border: 1px solid #d1d5db;
                      border-radius: 999px;
                    }
                    .meta-grid {
                      display: grid;
                      grid-template-columns: repeat(3, minmax(0, 1fr));
                      gap: 12px;
                      margin-bottom: 18px;
                    }
                    .meta-item {
                      border: 1px solid #e5e7eb;
                      border-radius: 10px;
                      padding: 12px 14px;
                      min-height: 64px;
                    }
                    .meta-label {
                      font-size: 12px;
                      color: #6b7280;
                      margin-bottom: 6px;
                    }
                    .meta-value {
                      font-size: 16px;
                      font-weight: 600;
                      word-break: break-word;
                    }
                    .summary-grid {
                      display: grid;
                      grid-template-columns: repeat(4, minmax(0, 1fr));
                      gap: 12px;
                      margin-bottom: 24px;
                    }
                    .summary-card {
                      background: #f8fafc;
                      border: 1px solid #e2e8f0;
                      border-radius: 10px;
                      padding: 12px 14px;
                    }
                    .summary-card .meta-value {
                      font-size: 18px;
                    }
                    .section-title {
                      font-size: 16px;
                      margin: 0 0 10px;
                    }
                    .section-card {
                      margin-bottom: 20px;
                    }
                    table {
                      width: 100%%;
                      border-collapse: collapse;
                    }
                    th,
                    td {
                      border: 1px solid #d1d5db;
                      padding: 8px 10px;
                      text-align: left;
                      font-size: 12px;
                      vertical-align: top;
                    }
                    th {
                      background: #f3f4f6;
                    }
                    .empty-row {
                      color: #6b7280;
                    }
                    @media print {
                      body {
                        margin: 0;
                      }
                    }
                  </style>
                </head>
                <body>
                  <section class="sheet">
                    <header class="sheet-header">
                      <div>
                        <h1 class="sheet-title">财务主台账打印</h1>
                        <div class="sheet-subtitle">按财务工作台真实接口数据汇总当前期间主财务台账</div>
                      </div>
                      <div class="sheet-status">期间：__PERIOD__</div>
                    </header>
                    <section class="meta-grid">
                """.replace("__PERIOD__", escapeHtml(displayPrintValue(period))));
        appendPrintMetaItem(html, "已批费用", workbench.summary().approvedExpenseAmount());
        appendPrintMetaItem(html, "已付金额", workbench.summary().paidAmount());
        appendPrintMetaItem(html, "应付余额", workbench.summary().outstandingPayableAmount());
        appendPrintMetaItem(html, "已收金额", workbench.summary().receivedAmount());
        appendPrintMetaItem(html, "已开票", workbench.summary().issuedInvoiceAmount());
        appendPrintMetaItem(html, "应收余额", workbench.summary().outstandingReceivableAmount());
        appendPrintMetaItem(html, "待返工核销单数", String.valueOf(workbench.summary().pendingReworkCount()));
        appendPrintMetaItem(html, "待返工核销加工费", workbench.summary().pendingReworkProcessingFee());
        appendPrintMetaItem(html, "已核销返工单数", String.valueOf(workbench.summary().settledReworkCount()));
        appendPrintMetaItem(html, "已核销返工加工费", workbench.summary().settledReworkProcessingFee());
        html.append("""
                    </section>
                    <section class="summary-grid">
                """);
        appendPrintSummaryCard(html, "费用审批单", String.valueOf(workbench.expenseVouchers().size()));
        appendPrintSummaryCard(html, "付款 / 收票", workbench.payments().size() + " / " + workbench.invoiceReceipts().size());
        appendPrintSummaryCard(html, "收款 / 开票", workbench.receipts().size() + " / " + workbench.invoices().size());
        appendPrintSummaryCard(html, "承兑 / 分成", workbench.acceptances().size() + " / " + workbench.partnerShares().size());
        html.append("""
                    </section>
                """);
        appendFinanceCostTable(
                html,
                "内账汇总",
                List.of("期间", "收入", "成本", "费用", "净利润"),
                List.of(List.of(
                        workbench.internalAccountSummary().period(),
                        workbench.internalAccountSummary().totalRevenue(),
                        workbench.internalAccountSummary().totalCost(),
                        workbench.internalAccountSummary().totalExpense(),
                        workbench.internalAccountSummary().netProfit())));
        appendFinanceCostTable(
                html,
                "合伙人分成",
                List.of("合伙人", "分成金额"),
                workbench.partnerShares().stream()
                        .map(row -> List.of(
                                row.partnerName(),
                                row.amount()))
                        .toList());
        appendFinanceCostTable(
                html,
                "费用审批单",
                List.of("费用单号", "任务号", "类别", "供应商", "日期", "金额", "备注"),
                workbench.expenseVouchers().stream()
                        .map(row -> List.of(
                                row.voucherNo(),
                                row.taskNo(),
                                row.category(),
                                row.vendorName(),
                                row.accountingDate(),
                                row.amount(),
                                row.note()))
                        .toList());
        appendFinanceCostTable(
                html,
                "付款台账",
                List.of("付款单号", "供应商", "关联费用单", "日期", "金额", "备注"),
                workbench.payments().stream()
                        .map(row -> List.of(
                                row.paymentNo(),
                                row.vendorName(),
                                row.relatedVoucherNo(),
                                row.paymentDate(),
                                row.amount(),
                                row.note()))
                        .toList());
        appendFinanceCostTable(
                html,
                "收票台账",
                List.of("收票单号", "供应商", "关联费用单", "日期", "金额", "备注"),
                workbench.invoiceReceipts().stream()
                        .map(row -> List.of(
                                row.receiptNo(),
                                row.vendorName(),
                                row.relatedVoucherNo(),
                                row.receiptDate(),
                                row.amount(),
                                row.note()))
                        .toList());
        appendFinanceCostTable(
                html,
                "收款台账",
                List.of("收款单号", "客户编码", "关联发票号", "日期", "金额", "备注"),
                workbench.receipts().stream()
                        .map(row -> List.of(
                                row.receiptNo(),
                                row.customerCode(),
                                row.relatedInvoiceNo(),
                                row.receiptDate(),
                                row.amount(),
                                row.note()))
                        .toList());
        appendFinanceCostTable(
                html,
                "开票台账",
                List.of("发票号", "销售订单号", "客户编码", "日期", "金额", "备注"),
                workbench.invoices().stream()
                        .map(row -> List.of(
                                row.invoiceNo(),
                                row.salesOrderNo(),
                                row.customerCode(),
                                row.invoiceDate(),
                                row.amount(),
                                row.note()))
                        .toList());
        appendFinanceCostTable(
                html,
                "承兑台账",
                List.of("承兑单号", "客户编码", "关联发票号", "承兑日期", "到期日", "金额", "备注"),
                workbench.acceptances().stream()
                        .map(row -> List.of(
                                row.acceptanceNo(),
                                row.customerCode(),
                                row.relatedInvoiceNo(),
                                row.acceptanceDate(),
                                row.dueDate(),
                                row.amount(),
                                row.note()))
                        .toList());
        appendFinanceCostTable(
                html,
                "返工核销台账",
                List.of("核销单号", "返工单号", "任务号", "工序上报号", "工序", "后整理子工序", "外协厂", "缸号", "返工数量", "核销加工费", "核销日期", "核销人", "备注"),
                workbench.reworkSettlements().stream()
                        .map(row -> List.of(
                                row.settlementNo(),
                                row.reworkNo(),
                                row.taskNo(),
                                row.reportNo(),
                                row.processType(),
                                row.finishingSubProcess(),
                                row.outsourceFactory(),
                                row.batchNo(),
                                row.reworkQty(),
                                row.processingFee(),
                                row.settlementDate(),
                                row.settledBy(),
                                row.note()))
                        .toList());
        html.append("""
                  </section>
                </body>
                </html>
        """);
        return html.toString();
    }

    private String buildFinanceInternalAccountSummaryPrintHtml(String period, FinanceWorkbenchResponse workbench) {
        StringBuilder html = new StringBuilder();
        html.append("""
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                  <meta charset="UTF-8" />
                  <title>内账汇总打印</title>
                  <style>
                    body {
                      font-family: "Microsoft YaHei", "PingFang SC", sans-serif;
                      color: #1f2937;
                      margin: 24px;
                    }
                    .sheet {
                      max-width: 1180px;
                      margin: 0 auto;
                    }
                    .sheet-header {
                      display: flex;
                      justify-content: space-between;
                      align-items: flex-end;
                      gap: 24px;
                      margin-bottom: 20px;
                    }
                    .sheet-title {
                      font-size: 28px;
                      font-weight: 700;
                      margin: 0;
                    }
                    .sheet-subtitle {
                      margin-top: 8px;
                      color: #4b5563;
                      font-size: 14px;
                    }
                    .sheet-meta {
                      display: grid;
                      grid-template-columns: repeat(3, minmax(0, 1fr));
                      gap: 12px;
                      margin: 20px 0 24px;
                    }
                    .meta-card {
                      border: 1px solid #d1d5db;
                      border-radius: 12px;
                      padding: 12px 14px;
                      background: #f9fafb;
                    }
                    .meta-label {
                      color: #6b7280;
                      font-size: 12px;
                      margin-bottom: 6px;
                    }
                    .meta-value {
                      font-size: 20px;
                      font-weight: 700;
                    }
                    table {
                      width: 100%%;
                      border-collapse: collapse;
                      table-layout: fixed;
                    }
                    th, td {
                      border: 1px solid #d1d5db;
                      padding: 10px 12px;
                      text-align: left;
                      font-size: 13px;
                      vertical-align: top;
                      word-break: break-word;
                    }
                    th {
                      background: #f3f4f6;
                      font-weight: 700;
                    }
                    .empty-row {
                      text-align: center;
                      color: #6b7280;
                      padding: 24px 12px;
                    }
                    @media print {
                      body {
                        margin: 0;
                      }
                    }
                  </style>
                </head>
                <body>
                  <section class="sheet">
                    <header class="sheet-header">
                      <div>
                        <h1 class="sheet-title">内账汇总打印</h1>
                        <div class="sheet-subtitle">按财务工作台真实接口数据汇总当前期间内账结果</div>
                      </div>
                    </header>
                """);
        html.append("""
                    <div class="sheet-meta">
                      <div class="meta-card">
                        <div class="meta-label">统计期间</div>
                        <div class="meta-value">%s</div>
                      </div>
                      <div class="meta-card">
                        <div class="meta-label">净利润</div>
                        <div class="meta-value">%s</div>
                      </div>
                      <div class="meta-card">
                        <div class="meta-label">打印时间</div>
                        <div class="meta-value">%s</div>
                      </div>
                    </div>
                """.formatted(
                escapeHtml(period),
                escapeHtml(displayPrintValue(workbench.internalAccountSummary().netProfit())),
                escapeHtml(LocalDateTime.now().toString())));
        appendFinanceCostTable(
                html,
                "内账汇总",
                List.of("期间", "收入", "成本", "费用", "净利润"),
                List.of(List.of(
                        workbench.internalAccountSummary().period(),
                        workbench.internalAccountSummary().totalRevenue(),
                        workbench.internalAccountSummary().totalCost(),
                        workbench.internalAccountSummary().totalExpense(),
                        workbench.internalAccountSummary().netProfit())));
        html.append("""
                  </section>
                </body>
                </html>
        """);
        return html.toString();
    }

    private String buildFinancePaymentLedgerPrintHtml(String period, FinanceWorkbenchResponse workbench) {
        StringBuilder html = new StringBuilder();
        html.append("""
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                  <meta charset="UTF-8" />
                  <title>付款台账打印</title>
                  <style>
                    body {
                      font-family: "Microsoft YaHei", "PingFang SC", sans-serif;
                      color: #1f2937;
                      margin: 24px;
                    }
                    .sheet {
                      max-width: 1180px;
                      margin: 0 auto;
                    }
                    .sheet-header {
                      display: flex;
                      justify-content: space-between;
                      align-items: flex-end;
                      border-bottom: 2px solid #111827;
                      padding-bottom: 12px;
                      margin-bottom: 20px;
                    }
                    .sheet-title {
                      margin: 0;
                      font-size: 28px;
                      letter-spacing: 2px;
                    }
                    .sheet-subtitle {
                      color: #6b7280;
                      margin-top: 6px;
                      font-size: 13px;
                    }
                    .sheet-status {
                      font-size: 13px;
                      padding: 6px 12px;
                      border: 1px solid #d1d5db;
                      border-radius: 999px;
                    }
                    .meta-grid {
                      display: grid;
                      grid-template-columns: repeat(3, minmax(0, 1fr));
                      gap: 12px;
                      margin-bottom: 24px;
                    }
                    .meta-item {
                      border: 1px solid #e5e7eb;
                      border-radius: 10px;
                      padding: 12px 14px;
                      min-height: 64px;
                    }
                    .meta-label {
                      font-size: 12px;
                      color: #6b7280;
                      margin-bottom: 6px;
                    }
                    .meta-value {
                      font-size: 16px;
                      font-weight: 600;
                      word-break: break-word;
                    }
                    .section-title {
                      font-size: 16px;
                      margin: 0 0 10px;
                    }
                    .section-card {
                      margin-bottom: 20px;
                    }
                    table {
                      width: 100%;
                      border-collapse: collapse;
                    }
                    th,
                    td {
                      border: 1px solid #d1d5db;
                      padding: 8px 10px;
                      text-align: left;
                      font-size: 12px;
                      vertical-align: top;
                    }
                    th {
                      background: #f3f4f6;
                    }
                    .empty-row {
                      color: #6b7280;
                    }
                    @media print {
                      body {
                        margin: 0;
                      }
                    }
                  </style>
                </head>
                <body>
                  <section class="sheet">
                    <header class="sheet-header">
                      <div>
                        <h1 class="sheet-title">付款台账打印</h1>
                        <div class="sheet-subtitle">按财务工作台真实接口数据汇总当前期间付款台账</div>
                      </div>
                      <div class="sheet-status">期间：__PERIOD__</div>
                    </header>
                    <section class="meta-grid">
                """.replace("__PERIOD__", escapeHtml(displayPrintValue(period))));
        appendPrintMetaItem(html, "付款笔数", String.valueOf(workbench.payments().size()));
        appendPrintMetaItem(html, "已付金额", workbench.summary().paidAmount());
        appendPrintMetaItem(html, "应付余额", workbench.summary().outstandingPayableAmount());
        html.append("""
                    </section>
                """);
        appendFinanceCostTable(
                html,
                "付款台账",
                List.of("付款单号", "供应商", "关联费用单", "日期", "金额", "备注"),
                workbench.payments().stream()
                        .map(row -> List.of(
                                row.paymentNo(),
                                row.vendorName(),
                                row.relatedVoucherNo(),
                                row.paymentDate(),
                                row.amount(),
                                row.note()))
                        .toList());
        html.append("""
                  </section>
                </body>
                </html>
        """);
        return html.toString();
    }

    private String buildFinanceReceiptLedgerPrintHtml(String period, FinanceWorkbenchResponse workbench) {
        StringBuilder html = new StringBuilder();
        html.append("""
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                  <meta charset="UTF-8" />
                  <title>收款台账打印</title>
                  <style>
                    body {
                      font-family: "Microsoft YaHei", "PingFang SC", sans-serif;
                      color: #1f2937;
                      margin: 24px;
                    }
                    .sheet {
                      max-width: 1180px;
                      margin: 0 auto;
                    }
                    .sheet-header {
                      display: flex;
                      justify-content: space-between;
                      align-items: flex-end;
                      border-bottom: 2px solid #111827;
                      padding-bottom: 12px;
                      margin-bottom: 20px;
                    }
                    .sheet-title {
                      margin: 0;
                      font-size: 28px;
                      letter-spacing: 2px;
                    }
                    .sheet-subtitle {
                      color: #6b7280;
                      margin-top: 6px;
                      font-size: 13px;
                    }
                    .sheet-status {
                      font-size: 13px;
                      padding: 6px 12px;
                      border: 1px solid #d1d5db;
                      border-radius: 999px;
                    }
                    .meta-grid {
                      display: grid;
                      grid-template-columns: repeat(3, minmax(0, 1fr));
                      gap: 12px;
                      margin-bottom: 24px;
                    }
                    .meta-item {
                      border: 1px solid #e5e7eb;
                      border-radius: 10px;
                      padding: 12px 14px;
                      min-height: 64px;
                    }
                    .meta-label {
                      font-size: 12px;
                      color: #6b7280;
                      margin-bottom: 6px;
                    }
                    .meta-value {
                      font-size: 16px;
                      font-weight: 600;
                      word-break: break-word;
                    }
                    .section-title {
                      font-size: 16px;
                      margin: 0 0 10px;
                    }
                    .section-card {
                      margin-bottom: 20px;
                    }
                    table {
                      width: 100%;
                      border-collapse: collapse;
                    }
                    th,
                    td {
                      border: 1px solid #d1d5db;
                      padding: 8px 10px;
                      text-align: left;
                      font-size: 12px;
                      vertical-align: top;
                    }
                    th {
                      background: #f3f4f6;
                    }
                    .empty-row {
                      color: #6b7280;
                    }
                    @media print {
                      body {
                        margin: 0;
                      }
                    }
                  </style>
                </head>
                <body>
                  <section class="sheet">
                    <header class="sheet-header">
                      <div>
                        <h1 class="sheet-title">收款台账打印</h1>
                        <div class="sheet-subtitle">按财务工作台真实接口数据汇总当前期间收款台账</div>
                      </div>
                      <div class="sheet-status">期间：__PERIOD__</div>
                    </header>
                    <section class="meta-grid">
                """.replace("__PERIOD__", escapeHtml(displayPrintValue(period))));
        appendPrintMetaItem(html, "收款笔数", String.valueOf(workbench.receipts().size()));
        appendPrintMetaItem(html, "已收金额", workbench.summary().receivedAmount());
        appendPrintMetaItem(html, "应收余额", workbench.summary().outstandingReceivableAmount());
        html.append("""
                    </section>
                """);
        appendFinanceCostTable(
                html,
                "收款台账",
                List.of("收款单号", "客户编码", "关联发票号", "日期", "金额", "备注"),
                workbench.receipts().stream()
                        .map(row -> List.of(
                                row.receiptNo(),
                                row.customerCode(),
                                row.relatedInvoiceNo(),
                                row.receiptDate(),
                                row.amount(),
                                row.note()))
                        .toList());
        html.append("""
                  </section>
                </body>
                </html>
        """);
        return html.toString();
    }

    private String buildFinanceInvoiceReceiptLedgerPrintHtml(String period, FinanceWorkbenchResponse workbench) {
        StringBuilder html = new StringBuilder();
        html.append("""
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                  <meta charset="UTF-8" />
                  <title>收票台账打印</title>
                  <style>
                    body {
                      font-family: "Microsoft YaHei", "PingFang SC", sans-serif;
                      color: #1f2937;
                      margin: 24px;
                    }
                    .sheet {
                      max-width: 1180px;
                      margin: 0 auto;
                    }
                    .sheet-header {
                      display: flex;
                      justify-content: space-between;
                      align-items: flex-start;
                      gap: 16px;
                      margin-bottom: 20px;
                    }
                    .sheet-title {
                      font-size: 28px;
                      font-weight: 700;
                      margin: 0;
                    }
                    .sheet-subtitle {
                      margin-top: 6px;
                      color: #4b5563;
                      font-size: 14px;
                    }
                    .sheet-status {
                      font-size: 14px;
                      color: #111827;
                      background: #e5eefc;
                      padding: 8px 14px;
                      border-radius: 999px;
                    }
                    .meta-grid {
                      display: grid;
                      grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
                      gap: 12px;
                      margin-bottom: 20px;
                    }
                    .meta-item {
                      border: 1px solid #d1d5db;
                      border-radius: 12px;
                      padding: 12px 14px;
                      background: #f9fafb;
                    }
                    .meta-label {
                      font-size: 12px;
                      color: #6b7280;
                      margin-bottom: 6px;
                    }
                    .meta-value {
                      font-size: 16px;
                      font-weight: 600;
                      color: #111827;
                    }
                    .section-card {
                      border: 1px solid #d1d5db;
                      border-radius: 14px;
                      padding: 18px;
                      margin-bottom: 18px;
                      background: #ffffff;
                    }
                    .section-title {
                      font-size: 18px;
                      margin: 0 0 12px;
                    }
                    table {
                      width: 100%;
                      border-collapse: collapse;
                      font-size: 13px;
                    }
                    th, td {
                      border: 1px solid #d1d5db;
                      padding: 8px 10px;
                      text-align: left;
                      vertical-align: top;
                    }
                    th {
                      background: #eff6ff;
                    }
                  </style>
                </head>
                <body>
                  <section class="sheet">
                    <header class="sheet-header">
                      <div>
                        <h1 class="sheet-title">收票台账打印</h1>
                        <div class="sheet-subtitle">按财务工作台真实接口数据汇总当前期间收票台账</div>
                      </div>
                      <div class="sheet-status">期间：__PERIOD__</div>
                    </header>
                    <section class="meta-grid">
                """.replace("__PERIOD__", escapeHtml(displayPrintValue(period))));
        appendPrintMetaItem(html, "收票笔数", String.valueOf(workbench.invoiceReceipts().size()));
        appendPrintMetaItem(html, "收票金额", formatDecimal(sumInvoiceReceiptAmount(workbench.invoiceReceipts())));
        appendPrintMetaItem(html, "应付余额", workbench.summary().outstandingPayableAmount());
        html.append("""
                    </section>
                """);
        appendFinanceCostTable(
                html,
                "收票台账",
                List.of("收票单号", "供应商", "关联费用单", "日期", "金额", "备注"),
                workbench.invoiceReceipts().stream()
                        .map(row -> List.of(
                                row.receiptNo(),
                                row.vendorName(),
                                row.relatedVoucherNo(),
                                row.receiptDate(),
                                row.amount(),
                                row.note()))
                        .toList());
        html.append("""
                  </section>
                </body>
                </html>
        """);
        return html.toString();
    }

    private String buildFinanceInvoiceLedgerPrintHtml(String period, FinanceWorkbenchResponse workbench) {
        StringBuilder html = new StringBuilder();
        html.append("""
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                  <meta charset="UTF-8" />
                  <title>开票台账打印</title>
                  <style>
                    body {
                      font-family: "Microsoft YaHei", "PingFang SC", sans-serif;
                      color: #1f2937;
                      margin: 24px;
                    }
                    .sheet {
                      max-width: 1180px;
                      margin: 0 auto;
                    }
                    .sheet-header {
                      display: flex;
                      justify-content: space-between;
                      align-items: flex-end;
                      gap: 24px;
                      margin-bottom: 20px;
                    }
                    .sheet-title {
                      font-size: 28px;
                      font-weight: 700;
                      margin: 0;
                    }
                    .sheet-subtitle {
                      margin-top: 8px;
                      color: #4b5563;
                      font-size: 14px;
                    }
                    .sheet-meta {
                      display: grid;
                      grid-template-columns: repeat(3, minmax(0, 1fr));
                      gap: 12px;
                      margin: 20px 0 24px;
                    }
                    .meta-card {
                      border: 1px solid #d1d5db;
                      border-radius: 12px;
                      padding: 12px 14px;
                      background: #f9fafb;
                    }
                    .meta-label {
                      color: #6b7280;
                      font-size: 12px;
                      margin-bottom: 6px;
                    }
                    .meta-value {
                      font-size: 20px;
                      font-weight: 700;
                    }
                    table {
                      width: 100%%;
                      border-collapse: collapse;
                      table-layout: fixed;
                    }
                    th, td {
                      border: 1px solid #d1d5db;
                      padding: 10px 12px;
                      text-align: left;
                      font-size: 13px;
                      vertical-align: top;
                      word-break: break-word;
                    }
                    th {
                      background: #f3f4f6;
                      font-weight: 700;
                    }
                    .empty-row {
                      text-align: center;
                      color: #6b7280;
                      padding: 24px 12px;
                    }
                    @media print {
                      body {
                        margin: 0;
                      }
                      .sheet {
                        max-width: none;
                      }
                    }
                  </style>
                </head>
                <body>
                  <section class="sheet">
                    <header class="sheet-header">
                      <div>
                        <h1 class="sheet-title">开票台账打印</h1>
                        <div class="sheet-subtitle">按财务工作台真实接口数据汇总当前期间开票台账</div>
                      </div>
                      <div>统计期间：%s</div>
                    </header>
                """.formatted(escapeHtml(period)));
        html.append("<section class=\"sheet-meta\">");
        appendPrintMetaItem(html, "开票笔数", Integer.toString(workbench.invoices().size()));
        appendPrintMetaItem(html, "已开票", workbench.summary().issuedInvoiceAmount());
        appendPrintMetaItem(html, "应收余额", workbench.summary().outstandingReceivableAmount());
        html.append("</section>");
        appendFinanceCostTable(
                html,
                "开票台账",
                List.of("发票号", "销售订单号", "客户编码", "日期", "金额", "备注"),
                workbench.invoices().isEmpty()
                        ? List.of(List.of("当前期间暂无开票记录"))
                        : workbench.invoices().stream()
                                .map(row -> List.of(
                                        row.invoiceNo(),
                                        row.salesOrderNo(),
                                        row.customerCode(),
                                        row.invoiceDate(),
                                        row.amount(),
                                        row.note()))
                                .toList());
        html.append("""
                  </section>
                </body>
                </html>
        """);
        return html.toString();
    }

    private String buildFinanceAcceptanceLedgerPrintHtml(String period, FinanceWorkbenchResponse workbench) {
        StringBuilder html = new StringBuilder();
        html.append("""
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                  <meta charset="UTF-8" />
                  <title>承兑台账打印</title>
                  <style>
                    body {
                      font-family: "Microsoft YaHei", "PingFang SC", sans-serif;
                      color: #1f2937;
                      margin: 24px;
                    }
                    .sheet {
                      max-width: 1180px;
                      margin: 0 auto;
                    }
                    .sheet-header {
                      display: flex;
                      justify-content: space-between;
                      align-items: flex-end;
                      gap: 24px;
                      margin-bottom: 20px;
                    }
                    .sheet-title {
                      font-size: 28px;
                      font-weight: 700;
                      margin: 0;
                    }
                    .sheet-subtitle {
                      margin-top: 8px;
                      color: #4b5563;
                      font-size: 14px;
                    }
                    .sheet-meta {
                      display: grid;
                      grid-template-columns: repeat(3, minmax(0, 1fr));
                      gap: 12px;
                      margin: 20px 0 24px;
                    }
                    .meta-card {
                      border: 1px solid #d1d5db;
                      border-radius: 12px;
                      padding: 12px 14px;
                      background: #f9fafb;
                    }
                    .meta-label {
                      color: #6b7280;
                      font-size: 12px;
                      margin-bottom: 6px;
                    }
                    .meta-value {
                      font-size: 20px;
                      font-weight: 700;
                    }
                    table {
                      width: 100%%;
                      border-collapse: collapse;
                      table-layout: fixed;
                    }
                    th, td {
                      border: 1px solid #d1d5db;
                      padding: 10px 12px;
                      text-align: left;
                      font-size: 13px;
                      vertical-align: top;
                      word-break: break-word;
                    }
                    th {
                      background: #f3f4f6;
                      font-weight: 700;
                    }
                    .empty-row {
                      text-align: center;
                      color: #6b7280;
                      padding: 24px 12px;
                    }
                    @media print {
                      body {
                        margin: 0;
                      }
                    }
                  </style>
                </head>
                <body>
                  <section class="sheet">
                    <header class="sheet-header">
                      <div>
                        <h1 class="sheet-title">承兑台账打印</h1>
                        <div class="sheet-subtitle">按财务工作台真实接口数据汇总当前期间承兑台账</div>
                      </div>
                      <div class="sheet-status">期间：__PERIOD__</div>
                    </header>
                    <section class="sheet-meta">
                """.replace("__PERIOD__", escapeHtml(displayPrintValue(period))));
        appendPrintMetaCard(html, "承兑笔数", String.valueOf(workbench.acceptances().size()));
        appendPrintMetaCard(html, "承兑金额", workbench.summary().acceptanceAmount());
        appendPrintMetaCard(html, "应收余额", workbench.summary().outstandingReceivableAmount());
        html.append("""
                    </section>
                """);
        appendFinanceCostTable(
                html,
                "承兑台账",
                List.of("承兑单号", "客户编码", "关联发票号", "承兑日期", "到期日", "金额", "备注"),
                workbench.acceptances().stream()
                        .map(row -> List.of(
                                row.acceptanceNo(),
                                row.customerCode(),
                                row.relatedInvoiceNo(),
                                row.acceptanceDate(),
                                row.dueDate(),
                                row.amount(),
                                row.note()))
                        .toList());
        html.append("""
                  </section>
                </body>
                </html>
        """);
        return html.toString();
    }

    private String buildFinanceReworkSettlementLedgerPrintHtml(String period, FinanceWorkbenchResponse workbench) {
        StringBuilder html = new StringBuilder();
        html.append("""
                <!DOCTYPE html>
                <html lang="zh-CN">
                <head>
                  <meta charset="UTF-8" />
                  <title>返工核销台账打印</title>
                  <style>
                    body {
                      font-family: "Microsoft YaHei", "PingFang SC", sans-serif;
                      color: #1f2937;
                      margin: 24px;
                    }
                    .sheet {
                      max-width: 1280px;
                      margin: 0 auto;
                    }
                    .sheet-header {
                      display: flex;
                      justify-content: space-between;
                      align-items: flex-end;
                      gap: 24px;
                      margin-bottom: 20px;
                    }
                    .sheet-title {
                      font-size: 28px;
                      font-weight: 700;
                      margin: 0;
                    }
                    .sheet-subtitle {
                      margin-top: 8px;
                      color: #4b5563;
                      font-size: 14px;
                    }
                    .sheet-meta {
                      display: grid;
                      grid-template-columns: repeat(3, minmax(0, 1fr));
                      gap: 12px;
                      margin: 20px 0 24px;
                    }
                    .meta-card {
                      border: 1px solid #d1d5db;
                      border-radius: 12px;
                      padding: 12px 14px;
                      background: #f9fafb;
                    }
                    .meta-label {
                      color: #6b7280;
                      font-size: 12px;
                      margin-bottom: 6px;
                    }
                    .meta-value {
                      font-size: 20px;
                      font-weight: 700;
                    }
                    table {
                      width: 100%%;
                      border-collapse: collapse;
                      table-layout: fixed;
                    }
                    th, td {
                      border: 1px solid #d1d5db;
                      padding: 10px 12px;
                      text-align: left;
                      font-size: 13px;
                      vertical-align: top;
                      word-break: break-word;
                    }
                    th {
                      background: #f3f4f6;
                      font-weight: 700;
                    }
                    .empty-row {
                      text-align: center;
                      color: #6b7280;
                      padding: 24px 12px;
                    }
                    @media print {
                      body {
                        margin: 0;
                      }
                    }
                  </style>
                </head>
                <body>
                  <section class="sheet">
                    <header class="sheet-header">
                      <div>
                        <h1 class="sheet-title">返工核销台账打印</h1>
                        <div class="sheet-subtitle">按财务工作台真实接口数据汇总当前期间返工核销台账</div>
                      </div>
                      <div class="sheet-status">期间：__PERIOD__</div>
                    </header>
                    <section class="sheet-meta">
                """.replace("__PERIOD__", escapeHtml(displayPrintValue(period))));
        appendPrintMetaCard(html, "核销笔数", String.valueOf(workbench.reworkSettlements().size()));
        appendPrintMetaCard(html, "已核销返工单数", String.valueOf(workbench.summary().settledReworkCount()));
        appendPrintMetaCard(html, "已核销返工加工费", workbench.summary().settledReworkProcessingFee());
        html.append("""
                    </section>
                """);
        appendFinanceCostTable(
                html,
                "返工核销台账",
                List.of("核销单号", "返工单号", "任务号", "工序上报号", "工序", "后整理子工序", "外协厂", "缸号", "返工数量", "核销加工费", "核销日期", "核销人", "备注"),
                workbench.reworkSettlements().stream()
                        .map(row -> List.of(
                                row.settlementNo(),
                                row.reworkNo(),
                                row.taskNo(),
                                row.reportNo(),
                                row.processType(),
                                row.finishingSubProcess(),
                                row.outsourceFactory(),
                                row.batchNo(),
                                row.reworkQty(),
                                row.processingFee(),
                                row.settlementDate(),
                                row.settledBy(),
                                row.note()))
                        .toList());
        html.append("""
                  </section>
                </body>
                </html>
        """);
        return html.toString();
    }

    private void appendFinanceCostTable(
            StringBuilder html,
            String title,
            List<String> headers,
            List<List<String>> rows) {
        html.append("""
                    <section class="section-card">
                      <h2 class="section-title">%s</h2>
                      <table>
                        <thead>
                          <tr>
                """.formatted(escapeHtml(title)));
        for (String header : headers) {
            html.append("""
                            <th>%s</th>
                    """.formatted(escapeHtml(header)));
        }
        html.append("""
                          </tr>
                        </thead>
                        <tbody>
                """);
        if (rows.isEmpty()) {
            html.append("""
                          <tr class="empty-row">
                            <td colspan="%s">当前期间暂无记录</td>
                          </tr>
                    """.formatted(headers.size()));
        } else {
            for (List<String> row : rows) {
                html.append("<tr>");
                for (String cell : row) {
                    html.append("""
                            <td>%s</td>
                    """.formatted(escapeHtml(displayPrintValue(cell))));
                }
                html.append("</tr>");
            }
        }
        html.append("""
                        </tbody>
                      </table>
                    </section>
                """);
    }

    private void appendPrintMetaItem(StringBuilder html, String label, String value) {
        html.append("""
                    <article class="meta-item">
                      <div class="meta-label">%s</div>
                      <div class="meta-value">%s</div>
                    </article>
                """.formatted(
                escapeHtml(label),
                escapeHtml(displayPrintValue(value))));
    }

    private void appendPrintMetaCard(StringBuilder html, String label, String value) {
        html.append("""
                    <article class="meta-card">
                      <div class="meta-label">%s</div>
                      <div class="meta-value">%s</div>
                    </article>
                """.formatted(
                escapeHtml(label),
                escapeHtml(displayPrintValue(value))));
    }

    private void appendPrintSummaryCard(StringBuilder html, String label, String value) {
        html.append("""
                    <article class="summary-card">
                      <div class="meta-label">%s</div>
                      <div class="meta-value">%s</div>
                    </article>
                """.formatted(
                escapeHtml(label),
                escapeHtml(displayPrintValue(value))));
    }

    private String joinColorInfo(String colorName, String colorCode) {
        String name = displayPrintValue(colorName);
        String code = displayPrintValue(colorCode);
        if ("—".equals(name) && "—".equals(code)) {
            return "—";
        }
        if ("—".equals(code)) {
            return name;
        }
        if ("—".equals(name)) {
            return code;
        }
        return name + " / " + code;
    }

    private String displayPrintValue(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }

    private String escapeHtml(String value) {
        return HtmlUtils.htmlEscape(value);
    }

    private List<DashboardTodoItemResponse> buildDashboardTodoItems(
            DeliveryWorkbenchResponse deliveryWorkbench,
            ProductionAssignmentWorkbenchResponse productionAssignmentWorkbench,
            ProductionWorkbenchResponse productionWorkbench,
            InventoryWorkbenchResponse inventoryWorkbench,
            FinanceWorkbenchResponse financeWorkbench) {
        List<DashboardTodoItemResponse> items = new ArrayList<>();

        if (deliveryWorkbench != null && deliveryWorkbench.summary().planningOrders() > 0) {
            items.add(new DashboardTodoItemResponse(
                    "待理单",
                    String.valueOf(deliveryWorkbench.summary().planningOrders()),
                    "/delivery"));
        }
        if (productionAssignmentWorkbench != null
                && productionAssignmentWorkbench.summary().pendingLossReviews() > 0) {
            items.add(new DashboardTodoItemResponse(
                    "待核损耗",
                    String.valueOf(productionAssignmentWorkbench.summary().pendingLossReviews()),
                    "/task-issuance"));
        }
        if (productionAssignmentWorkbench != null
                && productionAssignmentWorkbench.summary().readyToIssueOrders() > 0) {
            items.add(new DashboardTodoItemResponse(
                    "待下达",
                    String.valueOf(productionAssignmentWorkbench.summary().readyToIssueOrders()),
                    "/task-issuance"));
        }
        if (productionWorkbench != null && productionWorkbench.summary().activeTasks() > 0) {
            items.add(new DashboardTodoItemResponse(
                    "待跟单",
                    String.valueOf(productionWorkbench.summary().activeTasks()),
                    "/production"));
        }
        if (inventoryWorkbench != null && inventoryWorkbench.summary().pendingTasks() > 0) {
            items.add(new DashboardTodoItemResponse(
                    "待入库",
                    String.valueOf(inventoryWorkbench.summary().pendingTasks()),
                    "/inventory"));
        }
        if (deliveryWorkbench != null && deliveryWorkbench.summary().pendingOrders() > 0) {
            items.add(new DashboardTodoItemResponse(
                    "待发货",
                    String.valueOf(deliveryWorkbench.summary().pendingOrders()),
                    "/delivery"));
        }
        if (financeWorkbench != null) {
            if (hasPositiveAmount(financeWorkbench.summary().outstandingPayableAmount())) {
                items.add(new DashboardTodoItemResponse(
                        "待付款",
                        financeWorkbench.summary().outstandingPayableAmount(),
                        "/finance"));
            }
            if (hasPositiveAmount(financeWorkbench.summary().outstandingReceivableAmount())) {
                items.add(new DashboardTodoItemResponse(
                        "待收款",
                        financeWorkbench.summary().outstandingReceivableAmount(),
                        "/finance"));
            }
        }

        return items;
    }

    private List<DashboardWorkflowStageResponse> buildDashboardWorkflowStages(
            SalesWorkbenchResponse salesWorkbench,
            ProductionAssignmentWorkbenchResponse productionAssignmentWorkbench,
            ProductionWorkbenchResponse productionWorkbench,
            InventoryWorkbenchResponse inventoryWorkbench,
            DeliveryWorkbenchResponse deliveryWorkbench,
            FinanceWorkbenchResponse financeWorkbench) {
        List<DashboardWorkflowStageResponse> stages = new ArrayList<>();

        if (salesWorkbench == null) {
            stages.add(new DashboardWorkflowStageResponse("销售接单", "无权限", "当前账号不负责销售接单"));
        } else if (salesWorkbench.summary().pendingConfirmationOrders() > 0) {
            stages.add(new DashboardWorkflowStageResponse(
                    "销售接单",
                    "待衔接",
                    "当前有 %d 张订单待进入理单或任务下达".formatted(salesWorkbench.summary().pendingConfirmationOrders())));
        } else if (salesWorkbench.summary().totalOrders() > 0) {
            stages.add(new DashboardWorkflowStageResponse(
                    "销售接单",
                    "已接单",
                    "当前共 %d 张销售订单已进入系统".formatted(salesWorkbench.summary().totalOrders())));
        } else {
            stages.add(new DashboardWorkflowStageResponse("销售接单", "空闲", "当前没有销售订单"));
        }

        int planningOrders = deliveryWorkbench == null ? 0 : deliveryWorkbench.summary().planningOrders();
        int pendingAssignments = productionAssignmentWorkbench == null ? 0 : productionAssignmentWorkbench.summary().pendingOrders();
        int pendingLossReviews = productionAssignmentWorkbench == null
                ? 0
                : productionAssignmentWorkbench.summary().pendingLossReviews();
        int readyToIssueOrders = productionAssignmentWorkbench == null
                ? 0
                : productionAssignmentWorkbench.summary().readyToIssueOrders();
        if (deliveryWorkbench == null && productionAssignmentWorkbench == null) {
            stages.add(new DashboardWorkflowStageResponse("理单与下达", "无权限", "当前账号不负责理单或任务下达"));
        } else if (planningOrders > 0) {
            stages.add(new DashboardWorkflowStageResponse(
                    "理单与下达",
                    "待理单",
                    "当前待理单 %d 单，待核损耗 %d 单，待下达 %d 单"
                            .formatted(planningOrders, pendingLossReviews, readyToIssueOrders)));
        } else if (pendingAssignments > 0) {
            stages.add(new DashboardWorkflowStageResponse(
                    "理单与下达",
                    pendingLossReviews > 0 ? "待核损耗" : "待下达",
                    "当前待核损耗 %d 单，待下达 %d 单".formatted(pendingLossReviews, readyToIssueOrders)));
        } else if (productionAssignmentWorkbench != null && productionAssignmentWorkbench.summary().issuedAssignments() > 0) {
            stages.add(new DashboardWorkflowStageResponse(
                    "理单与下达",
                    "已流转",
                    "当前已正式下达 %d 单生产任务".formatted(productionAssignmentWorkbench.summary().issuedAssignments())));
        } else {
            stages.add(new DashboardWorkflowStageResponse("理单与下达", "空闲", "当前没有待理单或待下达订单"));
        }

        if (productionWorkbench == null) {
            stages.add(new DashboardWorkflowStageResponse("外协跟单", "无权限", "当前账号不负责生产跟单"));
        } else if (productionWorkbench.summary().activeTasks() > 0) {
            stages.add(new DashboardWorkflowStageResponse(
                    "外协跟单",
                    "进行中",
                    "当前有 %d 个在产任务待跟进".formatted(productionWorkbench.summary().activeTasks())));
        } else if (!productionWorkbench.tasks().isEmpty()) {
            stages.add(new DashboardWorkflowStageResponse("外协跟单", "已完成", "当前没有在产任务，已留存历史工序记录"));
        } else {
            stages.add(new DashboardWorkflowStageResponse("外协跟单", "空闲", "当前没有生产任务"));
        }

        if (inventoryWorkbench == null) {
            stages.add(new DashboardWorkflowStageResponse("仓库质检", "无权限", "当前账号不负责仓库质检"));
        } else if (inventoryWorkbench.summary().pendingTasks() > 0) {
            stages.add(new DashboardWorkflowStageResponse(
                    "仓库质检",
                    "待入库",
                    "当前有 %d 个任务待仓库跟进".formatted(inventoryWorkbench.summary().pendingTasks())));
        } else if (!inventoryWorkbench.inbounds().isEmpty()) {
            stages.add(new DashboardWorkflowStageResponse(
                    "仓库质检",
                    "已入库",
                    "当前已登记 %d 笔入库记录".formatted(inventoryWorkbench.inbounds().size())));
        } else {
            stages.add(new DashboardWorkflowStageResponse("仓库质检", "空闲", "当前没有待入库任务"));
        }

        if (deliveryWorkbench == null) {
            stages.add(new DashboardWorkflowStageResponse("理单发货", "无权限", "当前账号不负责理单发货"));
        } else if (deliveryWorkbench.summary().pendingOrders() > 0) {
            stages.add(new DashboardWorkflowStageResponse(
                    "理单发货",
                    "待发货",
                    "当前有 %d 张订单待发货".formatted(deliveryWorkbench.summary().pendingOrders())));
        } else if (deliveryWorkbench.summary().createdDeliveryOrders() > 0) {
            stages.add(new DashboardWorkflowStageResponse(
                    "理单发货",
                    "已发货",
                    "当前已创建 %d 张发货单".formatted(deliveryWorkbench.summary().createdDeliveryOrders())));
        } else if (planningOrders > 0) {
            stages.add(new DashboardWorkflowStageResponse("理单发货", "待理单", "订单完成理单后才会进入待发货阶段"));
        } else {
            stages.add(new DashboardWorkflowStageResponse("理单发货", "空闲", "当前没有待发货订单"));
        }

        if (financeWorkbench == null) {
            stages.add(new DashboardWorkflowStageResponse("财务联动", "无权限", "当前账号不负责财务联动"));
        } else if (hasPositiveAmount(financeWorkbench.summary().outstandingPayableAmount())
                || hasPositiveAmount(financeWorkbench.summary().outstandingReceivableAmount())) {
            stages.add(new DashboardWorkflowStageResponse(
                    "财务联动",
                    "待结算",
                    "待付款 %s，待收款 %s".formatted(
                            financeWorkbench.summary().outstandingPayableAmount(),
                            financeWorkbench.summary().outstandingReceivableAmount())));
        } else if (!financeWorkbench.expenseVouchers().isEmpty()
                || !financeWorkbench.payments().isEmpty()
                || !financeWorkbench.invoiceReceipts().isEmpty()
                || !financeWorkbench.receipts().isEmpty()
                || !financeWorkbench.invoices().isEmpty()
                || !financeWorkbench.acceptances().isEmpty()) {
            stages.add(new DashboardWorkflowStageResponse("财务联动", "已联动", "本期已记录付款、收票、收款、开票或承兑"));
        } else {
            stages.add(new DashboardWorkflowStageResponse("财务联动", "空闲", "当前没有财务流转记录"));
        }

        return stages;
    }

    private SalesWorkbenchResponse buildSalesWorkbench() {
        AuthenticatedUser currentUser = authorizationService.currentUser();
        List<SalesOrder> allSalesOrders = listVisibleSalesOrders(currentUser);
        Map<String, SalesTaskAggregate> taskAggregateByOrderNo = buildSalesTaskAggregateByOrderNo(allSalesOrders);

        int confirmedOrders = 0;
        int pendingConfirmationOrders = 0;
        BigDecimal totalShortageQty = DecimalSupport.zero();
        List<SalesWorkbenchOrderResponse> orderRows = new ArrayList<>();

        for (SalesOrder salesOrder : allSalesOrders) {
            SalesTaskAggregate taskAggregate = taskAggregateByOrderNo.getOrDefault(
                    salesOrder.orderNo(),
                    new SalesTaskAggregate("", DecimalSupport.zero(), DecimalSupport.zero()));

            if (salesOrder.status() == SalesOrder.Status.CONFIRMED
                    || salesOrder.status() == SalesOrder.Status.PARTIALLY_SHIPPED
                    || salesOrder.status() == SalesOrder.Status.COMPLETED) {
                confirmedOrders++;
            } else {
                pendingConfirmationOrders++;
            }
            totalShortageQty = DecimalSupport.two(totalShortageQty.add(taskAggregate.shortageQty()));

            orderRows.add(new SalesWorkbenchOrderResponse(
                    salesOrder.orderNo(),
                    salesOrder.orderDate() == null ? null : salesOrder.orderDate().toString(),
                    salesOrder.customerCode(),
                    resolveCustomerName(salesOrder.customerCode()),
                    salesOrder.salesperson(),
                    salesOrder.deliveryDueDate() == null ? null : salesOrder.deliveryDueDate().toString(),
                    salesOrder.actualDeliveryDate() == null ? null : salesOrder.actualDeliveryDate().toString(),
                    formatOptionalDecimal(salesOrder.orderWeightKg()),
                    formatOptionalDecimal(salesOrder.orderAmount()),
                    salesOrder.remark(),
                    buildSalesItemSummary(salesOrder),
                    salesOrder.items().size(),
                    formatDecimal(sumOrderedQty(salesOrder)),
                    formatDecimal(sumDeliveredQty(salesOrder)),
                    taskAggregate.merchandiser(),
                    formatOptionalDecimal(taskAggregate.shortageQty()),
                    formatOptionalDecimal(taskAggregate.plannedInputQty()),
                    salesOrder.status().name()));
        }

        return new SalesWorkbenchResponse(
                new SalesWorkbenchSummaryResponse(
                        allSalesOrders.size(),
                        confirmedOrders,
                        pendingConfirmationOrders,
                        formatDecimal(totalShortageQty)),
                orderRows);
    }

    private List<SalesOrder> listVisibleSalesOrders(AuthenticatedUser currentUser) {
        return salesOrders.findAll(Sort.by(Sort.Direction.ASC, "orderNo")).stream()
                .map(entity -> findSalesOrder(entity.orderNo()))
                .filter(order -> shouldIncludeSalesOrder(currentUser, order))
                .toList();
    }

    private Map<String, String> buildInstructionSheetNosByOrderNo() {
        Map<String, List<String>> grouped = new LinkedHashMap<>();
        for (ProductionAssignment assignment : productionAssignments.findAll(
                        Sort.by(Sort.Direction.ASC, "issuedAt").and(Sort.by(Sort.Direction.ASC, "assignmentNo"))).stream()
                .map(entity -> entity.toDomain())
                .toList()) {
            grouped.computeIfAbsent(assignment.salesOrderNo(), ignored -> new ArrayList<>())
                    .add(assignment.instructionSheetNo());
        }
        Map<String, String> result = new LinkedHashMap<>();
        for (Map.Entry<String, List<String>> entry : grouped.entrySet()) {
            result.put(entry.getKey(), String.join("、", entry.getValue()));
        }
        return result;
    }

    private ProductionAssignmentWorkbenchResponse buildProductionAssignmentWorkbench() {
        List<ProductionAssignment> issuedAssignments = productionAssignments.findAll(
                        Sort.by(Sort.Direction.DESC, "issuedAt").and(Sort.by(Sort.Direction.DESC, "assignmentNo")))
                .stream()
                .map(entity -> entity.toDomain())
                .toList();
        Map<String, List<ProductionTask>> tasksByOrderNo = productionTasks.findAll(
                        Sort.by(Sort.Direction.ASC, "taskNo"))
                .stream()
                .map(entity -> entity.toDomain())
                .collect(Collectors.groupingBy(
                        ProductionTask::salesOrderNo,
                        LinkedHashMap::new,
                        Collectors.toList()));

        BigDecimal totalShortageQty = DecimalSupport.zero();
        int pendingLossReviews = 0;
        int readyToIssueOrders = 0;
        List<ProductionAssignmentPendingOrderResponse> pendingOrders = new ArrayList<>();

        for (SalesOrder salesOrder : salesOrders.findAll(Sort.by(Sort.Direction.ASC, "orderNo")).stream()
                .map(entity -> findSalesOrder(entity.orderNo()))
                .toList()) {
            if (salesOrder.status() != SalesOrder.Status.PLANNED) {
                continue;
            }

            List<ProductionDemand> demands = facade.previewProductionDemands(salesOrder.orderNo());
            BigDecimal shortageQty = demands.stream()
                    .map(ProductionDemand::shortageQty)
                    .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
            if (shortageQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            LossReview latestLossReview = lossReviews
                    .findTopBySalesOrderNoOrderByReviewedAtDescReviewNoDesc(salesOrder.orderNo())
                    .map(entity -> entity.toDomain())
                    .orElse(null);
            if (latestLossReview == null) {
                pendingLossReviews++;
            } else {
                readyToIssueOrders++;
            }
            totalShortageQty = DecimalSupport.two(totalShortageQty.add(shortageQty));
            pendingOrders.add(toProductionAssignmentPendingOrderResponse(
                    salesOrder,
                    latestLossReview,
                    demands,
                    shortageQty));
        }

        return new ProductionAssignmentWorkbenchResponse(
                new ProductionAssignmentWorkbenchSummaryResponse(
                        pendingOrders.size(),
                        pendingLossReviews,
                        readyToIssueOrders,
                        issuedAssignments.size(),
                        formatDecimal(totalShortageQty)),
                pendingOrders,
                issuedAssignments.stream()
                        .map(assignment -> toProductionAssignmentRowResponse(
                                assignment,
                                tasksByOrderNo.getOrDefault(assignment.salesOrderNo(), List.of())))
                        .toList());
    }

    private DeliveryWorkbenchResponse buildDeliveryWorkbench() {
        AuthenticatedUser currentUser = authorizationService.currentUser();
        List<SalesOrder> allSalesOrders = salesOrders.findAll(Sort.by(Sort.Direction.ASC, "orderNo")).stream()
                .map(entity -> findSalesOrder(entity.orderNo()))
                .toList();
        Map<String, SalesOrder> salesOrderByNo = new LinkedHashMap<>();
        List<DeliveryWorkbenchPlanningOrderResponse> planningOrders = new ArrayList<>();
        List<DeliveryWorkbenchPendingOrderResponse> pendingOrders = new ArrayList<>();
        Map<String, Integer> pendingOrderCountByItemCode = new LinkedHashMap<>();
        Map<String, String> uniquePendingOrderNoByItemCode = new LinkedHashMap<>();
        BigDecimal pendingShipmentQty = DecimalSupport.zero();

        for (SalesOrder salesOrder : allSalesOrders) {
            salesOrderByNo.put(salesOrder.orderNo(), salesOrder);
            if (salesOrder.status() == SalesOrder.Status.DRAFT) {
                DeliveryWorkbenchPlanningOrderResponse planningOrder = toDeliveryWorkbenchPlanningOrderResponse(salesOrder);
                if (new BigDecimal(planningOrder.shortageQty()).compareTo(BigDecimal.ZERO) > 0) {
                    planningOrders.add(planningOrder);
                }
            }
            if (!supportsDeliveryWorkbench(salesOrder) || salesOrder.items().isEmpty()) {
                continue;
            }

            for (SalesOrder.Item item : salesOrder.items()) {
                for (SalesOrder.Color color : item.colors()) {
                    BigDecimal shippedQty = DecimalSupport.two(salesOrder.deliveredQuantities()
                            .getOrDefault(color.itemCode(), DecimalSupport.zero()));
                    BigDecimal pendingQty = DecimalSupport.two(color.orderedQty().subtract(shippedQty));
                    if (pendingQty.compareTo(BigDecimal.ZERO) <= 0) {
                        continue;
                    }

                    pendingOrders.add(new DeliveryWorkbenchPendingOrderResponse(
                            salesOrder.orderNo(),
                            salesOrder.customerCode(),
                            color.itemCode(),
                            itemProductName(item),
                            normalizeText(color.colorName()),
                            formatDecimal(color.orderedQty()),
                            formatDecimal(shippedQty),
                            formatDecimal(pendingQty),
                            salesOrder.deliveryDueDate() == null ? null : salesOrder.deliveryDueDate().toString(),
                            salesOrder.remark(),
                            salesOrder.status().name()));
                    pendingOrderCountByItemCode.merge(color.itemCode(), 1, Integer::sum);
                    uniquePendingOrderNoByItemCode.putIfAbsent(color.itemCode(), salesOrder.orderNo());
                    pendingShipmentQty = DecimalSupport.two(pendingShipmentQty.add(pendingQty));
                }
            }
        }

        List<ProductionTask> deliveryWorkbenchTasks = productionTasks.findAll(Sort.by(Sort.Direction.ASC, "taskNo")).stream()
                .map(entity -> entity.toDomain())
                .toList();
        Set<String> settledReworkNos = facade.listReworkSettlementRecords().stream()
                .map(ReworkSettlementRecord::reworkNo)
                .collect(java.util.stream.Collectors.toSet());

        List<DeliveryWorkbenchBatchLotResponse> availableBatchLots = new ArrayList<>();
        int reworkInProgressLots = 0;
        int reworkPendingSettlementLots = 0;
        int reworkSettledLots = 0;
        for (BatchLot batchLot : batchLots.findAll(Sort.by(Sort.Direction.ASC, "batchNo")).stream()
                .map(entity -> entity.toDomain())
                .toList()) {
            BigDecimal stockQty = DecimalSupport.two(stockLedgerEntries.sumQtyByBatchNo(batchLot.batchNo()));
            if (stockQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            BigDecimal pendingReworkQty = facade.getBatchPendingReworkQty(batchLot.batchNo());
            BigDecimal availableQty = facade.getBatchDeliverableQty(batchLot.batchNo());
            if (availableQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            String orderNo = pendingOrderCountByItemCode.getOrDefault(batchLot.itemCode(), 0) == 1
                    ? uniquePendingOrderNoByItemCode.getOrDefault(batchLot.itemCode(), "")
                    : "";
            SalesOrder relatedOrder = orderNo.isBlank() ? null : salesOrderByNo.get(orderNo);
            SalesOrder.Item relatedItem = relatedOrder == null ? null : findItemByItemCode(relatedOrder, batchLot.itemCode());
            SalesOrder.Color relatedColor = relatedItem == null ? null : findColor(relatedItem, batchLot.itemCode());

            availableBatchLots.add(new DeliveryWorkbenchBatchLotResponse(
                    batchLot.batchNo(),
                    orderNo,
                    batchLot.itemCode(),
                    batchLot.warehouseCode(),
                    resolveBatchProcessType(batchLot.batchNo(), deliveryWorkbenchTasks),
                    resolveBatchOutsourceFactory(batchLot.batchNo(), deliveryWorkbenchTasks),
                    relatedItem == null ? batchLot.itemCode() : itemProductName(relatedItem),
                    relatedColor == null ? "" : normalizeText(relatedColor.colorName()),
                    formatDecimal(availableQty),
                    formatDecimal(stockQty),
                    formatDecimal(pendingReworkQty),
                    facade.getBatchDeliveryLockReason(batchLot.batchNo()),
                    resolvePendingReworkNo(batchLot.batchNo(), deliveryWorkbenchTasks, settledReworkNos),
                    resolvePendingReworkSettlementStatus(batchLot.batchNo(), deliveryWorkbenchTasks, settledReworkNos),
                    resolvePendingReworkReturnedAt(batchLot.batchNo(), deliveryWorkbenchTasks, settledReworkNos),
                    null));

            String settlementStatus = resolvePendingReworkSettlementStatus(batchLot.batchNo(), deliveryWorkbenchTasks, settledReworkNos);
            if ("IN_PROGRESS".equals(settlementStatus)) {
                reworkInProgressLots += 1;
            } else if ("PENDING".equals(settlementStatus)) {
                reworkPendingSettlementLots += 1;
            } else if ("SETTLED".equals(settlementStatus)) {
                reworkSettledLots += 1;
            }
        }

        List<DeliveryWorkbenchDeliveryOrderResponse> deliveryOrderRows = deliveryOrders.findAll(
                        Sort.by(Sort.Direction.DESC, "deliveryDate").and(Sort.by(Sort.Direction.DESC, "deliveryNo")))
                .stream()
                .map(entity -> entity.toDomain())
                .map(deliveryOrder -> {
                    SalesOrder salesOrder = salesOrderByNo.get(deliveryOrder.salesOrderNo());
                    return new DeliveryWorkbenchDeliveryOrderResponse(
                            deliveryOrder.deliveryNo(),
                            deliveryOrder.salesOrderNo(),
                            salesOrder == null ? "" : salesOrder.customerCode(),
                            deliveryOrder.deliveryDate() == null ? null : deliveryOrder.deliveryDate().toString(),
                            formatDecimal(deliveryOrder.totalQuantity()),
                            deliveryOrder.status().name());
                })
                .toList();

        List<DeliveryWorkbenchProductionTaskResponse> productionTaskRows = deliveryWorkbenchTasks.stream()
                .filter(task -> task.status() != ProductionTask.Status.COMPLETED)
                .filter(task -> shouldIncludeProductionTask(currentUser, task))
                .map(task -> {
                    TaskProcessSummary summary = summarizeTaskProcess(task);
                    return new DeliveryWorkbenchProductionTaskResponse(
                            task.taskNo(),
                            task.salesOrderNo(),
                            task.itemCode(),
                            task.merchandiser(),
                            task.status().name(),
                            formatDecimal(task.plannedInputQty()),
                            formatDecimal(summary.outputQty()),
                            formatDecimal(summary.processingFee()));
                })
                .toList();

        return new DeliveryWorkbenchResponse(
                new DeliveryWorkbenchSummaryResponse(
                        planningOrders.size(),
                        productionTaskRows.size(),
                        pendingOrders.size(),
                        availableBatchLots.size(),
                        deliveryOrderRows.size(),
                        formatDecimal(pendingShipmentQty),
                        reworkInProgressLots,
                        reworkPendingSettlementLots,
                        reworkSettledLots),
                planningOrders,
                productionTaskRows,
                pendingOrders,
                availableBatchLots,
                deliveryOrderRows);
    }

    private DeliveryWorkbenchPlanningOrderResponse toDeliveryWorkbenchPlanningOrderResponse(SalesOrder salesOrder) {
        List<ProductionDemand> demands = facade.previewProductionDemands(salesOrder.orderNo());
        BigDecimal shortageQty = demands.stream()
                .map(ProductionDemand::shortageQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
        return new DeliveryWorkbenchPlanningOrderResponse(
                salesOrder.orderNo(),
                salesOrder.customerCode(),
                salesOrder.salesperson(),
                salesOrder.remark(),
                buildSalesItemSummary(salesOrder),
                formatDecimal(sumOrderedQty(salesOrder)),
                formatDecimal(shortageQty),
                demands.stream()
                        .map(this::toProductionAssignmentDemandResponse)
                        .toList(),
                salesOrder.status().name());
    }

    private List<DeliveryWorkbenchPendingOrderResponse> buildDeliveryWorkbenchPendingOrders(SalesOrder salesOrder) {
        if (!supportsDeliveryWorkbench(salesOrder) || salesOrder.items().isEmpty()) {
            return List.of();
        }
        List<DeliveryWorkbenchPendingOrderResponse> items = new ArrayList<>();
        for (SalesOrder.Item item : salesOrder.items()) {
            for (SalesOrder.Color color : item.colors()) {
                BigDecimal shippedQty = DecimalSupport.two(salesOrder.deliveredQuantities()
                        .getOrDefault(color.itemCode(), DecimalSupport.zero()));
                BigDecimal pendingQty = DecimalSupport.two(color.orderedQty().subtract(shippedQty));
                if (pendingQty.compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }
                items.add(new DeliveryWorkbenchPendingOrderResponse(
                        salesOrder.orderNo(),
                        salesOrder.customerCode(),
                        color.itemCode(),
                        itemProductName(item),
                        normalizeText(color.colorName()),
                        formatDecimal(color.orderedQty()),
                        formatDecimal(shippedQty),
                        formatDecimal(pendingQty),
                        salesOrder.deliveryDueDate() == null ? null : salesOrder.deliveryDueDate().toString(),
                        salesOrder.remark(),
                        salesOrder.status().name()));
            }
        }
        return items;
    }

    private DeliveryWorkbenchBatchLotResponse toDeliveryWorkbenchBatchLotResponse(
            BatchLot batchLot,
            Map<String, SalesOrder> salesOrderByNo,
            List<ProductionTask> deliveryWorkbenchTasks,
            Set<String> settledReworkNos) {
        BigDecimal stockQty = DecimalSupport.two(stockLedgerEntries.sumQtyByBatchNo(batchLot.batchNo()));
        BigDecimal pendingReworkQty = facade.getBatchPendingReworkQty(batchLot.batchNo());
        BigDecimal availableQty = facade.getBatchDeliverableQty(batchLot.batchNo());
        String orderNo = resolveBatchOrderNo(batchLot.itemCode(), salesOrderByNo.values().stream().toList());
        SalesOrder relatedOrder = orderNo.isBlank() ? null : salesOrderByNo.get(orderNo);
        SalesOrder.Item relatedItem = relatedOrder == null ? null : findItemByItemCode(relatedOrder, batchLot.itemCode());
        SalesOrder.Color relatedColor = relatedItem == null ? null : findColor(relatedItem, batchLot.itemCode());
        return new DeliveryWorkbenchBatchLotResponse(
                batchLot.batchNo(),
                orderNo,
                batchLot.itemCode(),
                batchLot.warehouseCode(),
                relatedItem == null ? "" : resolveBatchProcessType(batchLot.batchNo(), deliveryWorkbenchTasks),
                relatedItem == null ? "" : resolveBatchOutsourceFactory(batchLot.batchNo(), deliveryWorkbenchTasks),
                relatedItem == null ? "" : itemProductName(relatedItem),
                relatedColor == null ? "" : normalizeText(relatedColor.colorName()),
                formatDecimal(availableQty),
                formatDecimal(stockQty),
                formatDecimal(pendingReworkQty),
                facade.getBatchDeliveryLockReason(batchLot.batchNo()),
                resolvePendingReworkNo(batchLot.batchNo(), deliveryWorkbenchTasks, settledReworkNos),
                resolvePendingReworkSettlementStatus(batchLot.batchNo(), deliveryWorkbenchTasks, settledReworkNos),
                resolvePendingReworkReturnedAt(batchLot.batchNo(), deliveryWorkbenchTasks, settledReworkNos),
                resolveBatchInboundAt(batchLot.batchNo()));
    }

    private ProductionWorkbenchResponse buildProductionWorkbench() {
        AuthenticatedUser currentUser = authorizationService.currentUser();
        List<ProductionTask> tasks = productionTasks.findAll(Sort.by(Sort.Direction.ASC, "taskNo")).stream()
                .map(entity -> entity.toDomain())
                .filter(task -> shouldIncludeProductionTask(currentUser, task))
                .toList();

        BigDecimal plannedInputQty = DecimalSupport.zero();
        BigDecimal reportedInputQty = DecimalSupport.zero();
        BigDecimal reportedOutputQty = DecimalSupport.zero();
        BigDecimal totalProcessingFee = DecimalSupport.zero();
        int activeTasks = 0;
        List<ProductionWorkbenchTaskResponse> taskRows = new ArrayList<>();

        for (ProductionTask task : tasks) {
            if (task.status() != ProductionTask.Status.COMPLETED) {
                activeTasks++;
            }
            plannedInputQty = DecimalSupport.two(plannedInputQty.add(task.plannedInputQty()));

            BigDecimal taskInputQty = DecimalSupport.zero();
            BigDecimal taskOutputQty = DecimalSupport.zero();
            BigDecimal taskProcessingFee = DecimalSupport.zero();
            List<ProductionWorkbenchProcessReportResponse> processReportRows = new ArrayList<>();

            for (OutsourceProcessReport report : task.processReports()) {
                taskInputQty = DecimalSupport.two(taskInputQty.add(report.inputQty()));
                taskOutputQty = DecimalSupport.two(taskOutputQty.add(report.outputQty()));
                taskProcessingFee = DecimalSupport.two(taskProcessingFee.add(report.processingFee()));
                BigDecimal totalReworkQty = task.reworkedQtyOf(report.reportNo());
                BigDecimal pendingReworkQty = task.pendingReworkQtyOf(report.reportNo());
                BigDecimal reconcilableOutputQty = task.reconcilableOutputQtyOf(report.reportNo());
                List<ProcessReworkResponse> processReworkRows = task.processReworks().stream()
                        .filter(rework -> rework.reportNo().equals(report.reportNo()))
                        .map(this::toProcessReworkResponse)
                        .toList();
                processReportRows.add(new ProductionWorkbenchProcessReportResponse(
                        report.reportNo(),
                        report.processType().name(),
                        report.finishingSubProcess() == null ? null : report.finishingSubProcess().name(),
                        report.reconciliationStatus().name(),
                        normalizeOptionalText(report.outsourceFactory()),
                        normalizeOptionalText(report.batchNo()),
                        formatDecimal(report.inputQty()),
                        formatDecimal(report.outputQty()),
                        formatDecimal(reconcilableOutputQty),
                        formatDecimal(totalReworkQty),
                        formatDecimal(pendingReworkQty),
                        formatDecimal(report.processingFee()),
                        report.note(),
                        report.reportedAt() == null ? null : report.reportedAt().toString(),
                        processReworkRows));
            }

            reportedInputQty = DecimalSupport.two(reportedInputQty.add(taskInputQty));
            reportedOutputQty = DecimalSupport.two(reportedOutputQty.add(taskOutputQty));
            totalProcessingFee = DecimalSupport.two(totalProcessingFee.add(taskProcessingFee));

            taskRows.add(new ProductionWorkbenchTaskResponse(
                    task.taskNo(),
                    task.salesOrderNo(),
                    task.itemCode(),
                    task.merchandiser(),
                    task.status().name(),
                    formatDecimal(task.plannedInputQty()),
                    formatDecimal(taskInputQty),
                    formatDecimal(taskOutputQty),
                    formatDecimal(taskProcessingFee),
                    processReportRows));
        }

        return new ProductionWorkbenchResponse(
                new ProductionWorkbenchSummaryResponse(
                        activeTasks,
                        formatDecimal(plannedInputQty),
                        formatDecimal(reportedInputQty),
                        formatDecimal(reportedOutputQty),
                        formatDecimal(totalProcessingFee)),
                taskRows);
    }

    private ProductionTaskProcessStagesResponse buildProductionTaskProcessStages(String taskNo) {
        ProductionTask task = facade.loadProductionTask(taskNo);
        return new ProductionTaskProcessStagesResponse(
                task.taskNo(),
                task.salesOrderNo(),
                task.itemCode(),
                buildProcessStageRows(task));
    }

    private List<ProductionTaskProcessStageResponse> buildProcessStageRows(ProductionTask task) {
        LinkedHashMap<ProcessType, ProcessStageAccumulator> mainStages = new LinkedHashMap<>();
        for (ProcessType processType : ProcessType.values()) {
            mainStages.put(processType, new ProcessStageAccumulator(stageLabel(processType), null));
        }

        LinkedHashMap<FinishingSubProcess, ProcessStageAccumulator> finishingStages = new LinkedHashMap<>();
        for (OutsourceProcessReport report : task.processReports()) {
            ProcessStageAccumulator mainStage = mainStages.get(report.processType());
            mainStage.add(report);

            if (report.processType() == ProcessType.FINISHING && report.finishingSubProcess() != null) {
                ProcessStageAccumulator finishingStage = finishingStages.computeIfAbsent(
                        report.finishingSubProcess(),
                        key -> new ProcessStageAccumulator(stageLabel(key), ProcessType.FINISHING.name()));
                finishingStage.add(report);
            }
        }

        boolean hasDyeing = mainStages.get(ProcessType.DYEING).reportCount > 0;
        boolean hasFinishing = mainStages.get(ProcessType.FINISHING).reportCount > 0;
        List<ProductionTaskProcessStageResponse> rows = new ArrayList<>();

        for (Map.Entry<ProcessType, ProcessStageAccumulator> entry : mainStages.entrySet()) {
            String status = switch (entry.getKey()) {
                case RAW_MATERIAL_PREP -> resolveMainStageStatus(
                        entry.getValue().reportCount,
                        hasDyeing || hasFinishing,
                        task.status());
                case DYEING -> resolveMainStageStatus(
                        entry.getValue().reportCount,
                        hasFinishing,
                        task.status());
                case FINISHING -> resolveFinalStageStatus(entry.getValue().reportCount, task.status());
            };
            rows.add(entry.getValue().toResponse(entry.getKey().name(), status));
        }

        for (Map.Entry<FinishingSubProcess, ProcessStageAccumulator> entry : finishingStages.entrySet()) {
            String status = resolveFinalStageStatus(entry.getValue().reportCount, task.status());
            rows.add(entry.getValue().toResponse(entry.getKey().name(), status));
        }

        return rows;
    }

    private InventoryWorkbenchResponse buildInventoryWorkbench() {
        AuthenticatedUser currentUser = authorizationService.currentUser();
        List<InventoryWorkbenchPendingTaskResponse> pendingTasks = new ArrayList<>();
        List<QualityInspection> pendingQualityChecks = qualityInspections.findAll(
                        Sort.by(Sort.Direction.DESC, "inspectionDate").and(Sort.by(Sort.Direction.DESC, "inspectionNo")))
                .stream()
                .map(entity -> entity.toDomain())
                .filter(inspection -> inspection.status() == QualityInspection.Status.PENDING_INBOUND)
                .filter(inspection -> shouldIncludeWarehouseRecord(currentUser, inspection.warehouseCode()))
                .toList();
        Collection<String> tasksWithPendingQualityCheck = pendingQualityChecks.stream()
                .map(QualityInspection::taskNo)
                .toList();

        for (ProductionTask task : productionTasks.findAll(Sort.by(Sort.Direction.ASC, "taskNo")).stream()
                .map(entity -> entity.toDomain())
                .toList()) {
            if (task.status() == ProductionTask.Status.COMPLETED) {
                continue;
            }
            BigDecimal reportedOutputQty = sumTaskReportedOutputQty(task);
            if (reportedOutputQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            if (tasksWithPendingQualityCheck.contains(task.taskNo())) {
                continue;
            }

            pendingTasks.add(new InventoryWorkbenchPendingTaskResponse(
                    task.taskNo(),
                    task.salesOrderNo(),
                    task.itemCode(),
                    task.merchandiser(),
                    task.status().name(),
                    formatDecimal(task.plannedInputQty()),
                    formatDecimal(reportedOutputQty)));
        }

        List<InventoryWorkbenchQualityCheckResponse> pendingQualityCheckRows = pendingQualityChecks.stream()
                .map(inspection -> new InventoryWorkbenchQualityCheckResponse(
                        inspection.inspectionNo(),
                        inspection.taskNo(),
                        inspection.warehouseCode(),
                        inspection.itemCode(),
                        formatDecimal(inspection.receivedQty()),
                        formatDecimal(inspection.passedQty()),
                        formatDecimal(inspection.failedQty()),
                        inspection.inspectedBy(),
                        inspection.inspectionDate() == null ? null : inspection.inspectionDate().toString()))
                .toList();

        BigDecimal totalReceivedQty = DecimalSupport.zero();
        BigDecimal totalPassedQty = DecimalSupport.zero();
        BigDecimal totalFailedQty = DecimalSupport.zero();
        List<InventoryWorkbenchInboundResponse> inboundRows = new ArrayList<>();

        for (BatchInbound inbound : batchInbounds.findAll(
                        Sort.by(Sort.Direction.DESC, "inboundDate").and(Sort.by(Sort.Direction.DESC, "inboundNo")))
                .stream()
                .map(entity -> entity.toDomain())
                .toList()) {
            if (!shouldIncludeWarehouseRecord(currentUser, inbound.warehouseCode())) {
                continue;
            }

            BigDecimal availableQty = DecimalSupport.two(stockLedgerEntries.sumQtyByBatchNo(inbound.batchNo()));
            totalReceivedQty = DecimalSupport.two(totalReceivedQty.add(inbound.receivedQty()));
            totalPassedQty = DecimalSupport.two(totalPassedQty.add(inbound.passedQty()));
            totalFailedQty = DecimalSupport.two(totalFailedQty.add(inbound.failedQty()));

            inboundRows.add(new InventoryWorkbenchInboundResponse(
                    inbound.inboundNo(),
                    inbound.qualityInspectionNo(),
                    inbound.taskNo(),
                    inbound.batchNo(),
                    inbound.warehouseCode(),
                    inbound.itemCode(),
                    formatDecimal(inbound.receivedQty()),
                    formatDecimal(inbound.passedQty()),
                    formatDecimal(inbound.failedQty()),
                    formatDecimal(availableQty),
                    inbound.inboundDate() == null ? null : inbound.inboundDate().toString()));
        }

        BigDecimal totalAvailableQty = DecimalSupport.zero();
        for (BatchLot batchLot : batchLots.findAll(Sort.by(Sort.Direction.ASC, "batchNo")).stream()
                .map(entity -> entity.toDomain())
                .toList()) {
            if (!shouldIncludeWarehouseRecord(currentUser, batchLot.warehouseCode())) {
                continue;
            }

            BigDecimal availableQty = DecimalSupport.two(stockLedgerEntries.sumQtyByBatchNo(batchLot.batchNo()));
            if (availableQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            totalAvailableQty = DecimalSupport.two(totalAvailableQty.add(availableQty));
        }

        return new InventoryWorkbenchResponse(
                new InventoryWorkbenchSummaryResponse(
                        pendingTasks.size(),
                        formatDecimal(totalReceivedQty),
                        formatDecimal(totalPassedQty),
                        formatDecimal(totalFailedQty),
                        formatDecimal(totalAvailableQty)),
                pendingTasks,
                pendingQualityCheckRows,
                inboundRows);
    }

    private ProductionAssignmentRowResponse toProductionAssignmentRowResponse(
            ProductionAssignment assignment,
            List<ProductionTask> relatedTasks) {
        ProductionTask task = relatedTasks.isEmpty() ? null : relatedTasks.get(0);
        return new ProductionAssignmentRowResponse(
                assignment.assignmentNo(),
                assignment.salesOrderNo(),
                normalizeText(assignment.lossReviewNo()),
                assignment.instructionSheetNo(),
                assignment.embryoDetailNo(),
                relatedTasks.stream()
                        .map(this::toProductionAssignmentWorkbenchTaskResponse)
                        .toList(),
                task == null ? "" : task.taskNo(),
                task == null ? "" : task.status().name(),
                assignment.issuedBy(),
                assignment.merchandiser(),
                formatDecimal(assignment.lossRate()),
                formatDecimal(assignment.totalShortageQty()),
                formatDecimal(assignment.totalPlannedInputQty()),
                assignment.note(),
                assignment.issuedAt() == null ? null : assignment.issuedAt().toString());
    }

    private ProductionAssignmentPendingOrderResponse toProductionAssignmentPendingOrderResponse(SalesOrder salesOrder) {
        List<ProductionDemand> demands = facade.previewProductionDemands(salesOrder.orderNo());
        BigDecimal shortageQty = demands.stream()
                .map(ProductionDemand::shortageQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
        LossReview latestLossReview = lossReviews
                .findTopBySalesOrderNoOrderByReviewedAtDescReviewNoDesc(salesOrder.orderNo())
                .map(entity -> entity.toDomain())
                .orElse(null);
        return toProductionAssignmentPendingOrderResponse(salesOrder, latestLossReview, demands, shortageQty);
    }

    private ProductionAssignmentPendingOrderResponse toProductionAssignmentPendingOrderResponse(
            SalesOrder salesOrder,
            LossReview latestLossReview,
            List<ProductionDemand> demands,
            BigDecimal shortageQty) {
        return new ProductionAssignmentPendingOrderResponse(
                salesOrder.orderNo(),
                salesOrder.orderDate() == null ? null : salesOrder.orderDate().toString(),
                salesOrder.customerCode(),
                resolveCustomerName(salesOrder.customerCode()),
                salesOrder.salesperson(),
                salesOrder.deliveryDueDate() == null ? null : salesOrder.deliveryDueDate().toString(),
                salesOrder.remark(),
                buildSalesItemSummary(salesOrder),
                formatDecimal(sumOrderedQty(salesOrder)),
                formatDecimal(sumDeliveredQty(salesOrder)),
                formatDecimal(shortageQty),
                salesOrder.plannedBy(),
                salesOrder.planningNote(),
                salesOrder.plannedAt() == null ? null : salesOrder.plannedAt().toString(),
                latestLossReview == null ? null : toLossReviewRowResponse(latestLossReview),
                demands.stream()
                        .map(this::toProductionAssignmentDemandResponse)
                        .toList());
    }

    private ProductionAssignmentWorkbenchTaskResponse toProductionAssignmentWorkbenchTaskResponse(ProductionTask task) {
        return new ProductionAssignmentWorkbenchTaskResponse(
                task.taskNo(),
                task.status().name(),
                task.itemCode(),
                task.merchandiser(),
                formatDecimal(task.plannedInputQty()),
                formatDecimal(sumTaskReportedInputQty(task)),
                formatDecimal(sumTaskReportedOutputQty(task)));
    }

    private List<GreigeInventoryWorkbookExportService.GreigeInventoryWorkbookRow> buildGreigeInventoryWorkbookRows(
            AuthenticatedUser currentUser) {
        Map<String, ProductionTask> tasksByNo = new LinkedHashMap<>();
        for (var entity : productionTasks.findAll()) {
            ProductionTask task = entity.toDomain();
            tasksByNo.put(task.taskNo(), task);
        }

        Map<String, SalesOrder> salesOrdersByNo = new LinkedHashMap<>();
        for (var entity : salesOrders.findAll()) {
            SalesOrder salesOrder = findSalesOrder(entity.orderNo());
            salesOrdersByNo.put(salesOrder.orderNo(), salesOrder);
        }

        List<GreigeInventoryWorkbookExportService.GreigeInventoryWorkbookRow> rows = new ArrayList<>();
        for (BatchInbound inbound : batchInbounds.findAll(
                        Sort.by(Sort.Direction.DESC, "inboundDate").and(Sort.by(Sort.Direction.DESC, "inboundNo")))
                .stream()
                .map(entity -> entity.toDomain())
                .toList()) {
            if (!shouldIncludeWarehouseRecord(currentUser, inbound.warehouseCode())) {
                continue;
            }

            BigDecimal remainingQty = DecimalSupport.two(stockLedgerEntries.sumQtyByBatchNo(inbound.batchNo()));
            if (remainingQty.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            BigDecimal outboundQty = DecimalSupport.two(inbound.passedQty().subtract(remainingQty));
            if (outboundQty.compareTo(BigDecimal.ZERO) < 0) {
                outboundQty = DecimalSupport.zero();
            }

            BigDecimal amount = DecimalSupport.two(inbound.passedQty().multiply(inbound.unitCost()));
            rows.add(new GreigeInventoryWorkbookExportService.GreigeInventoryWorkbookRow(
                    inbound.inboundDate() == null ? "" : inbound.inboundDate().toString(),
                    resolveInboundProductName(inbound, tasksByNo, salesOrdersByNo),
                    inbound.batchNo(),
                    "",
                    null,
                    DecimalSupport.two(inbound.passedQty()),
                    DecimalSupport.two(inbound.unitCost()),
                    amount,
                    inbound.inboundNo(),
                    "",
                    inbound.warehouseCode(),
                    "在库",
                    null,
                    outboundQty,
                    null,
                    remainingQty,
                    ""));
        }
        return rows;
    }

    private FinanceWorkbenchResponse buildFinanceWorkbench(String period) {
        ProfitShareStatement statement = facade.generateProfitShareStatement(period);

        List<APVoucher> expenseVouchers = facade.listApVouchers().stream()
                .filter(voucher -> inPeriod(voucher.accountingDate(), period))
                .sorted(Comparator
                        .comparing(APVoucher::accountingDate, Comparator.reverseOrder())
                        .thenComparing(APVoucher::voucherNo, Comparator.reverseOrder()))
                .toList();
        List<PaymentRecord> payments = facade.listPaymentRecords().stream()
                .filter(record -> inPeriod(record.paymentDate(), period))
                .sorted(Comparator
                        .comparing(PaymentRecord::paymentDate, Comparator.reverseOrder())
                        .thenComparing(PaymentRecord::paymentNo, Comparator.reverseOrder()))
                .toList();
        List<RawMaterialPurchaseRecord> rawMaterialPurchases = facade.listRawMaterialPurchaseRecords().stream()
                .filter(record -> inPeriod(record.purchaseDate(), period))
                .sorted(Comparator
                        .comparing(RawMaterialPurchaseRecord::purchaseDate, Comparator.reverseOrder())
                        .thenComparing(RawMaterialPurchaseRecord::purchaseNo, Comparator.reverseOrder()))
                .toList();
        List<GreigeFabricRecord> greigeFabrics = facade.listGreigeFabricRecords().stream()
                .filter(record -> inPeriod(record.recordDate(), period))
                .sorted(Comparator
                        .comparing(GreigeFabricRecord::recordDate, Comparator.reverseOrder())
                        .thenComparing(GreigeFabricRecord::recordNo, Comparator.reverseOrder()))
                .toList();
        List<DyeingProcessingRecord> dyeingProcessings = facade.listDyeingProcessingRecords().stream()
                .filter(record -> inPeriod(record.recordDate(), period))
                .sorted(Comparator
                        .comparing(DyeingProcessingRecord::recordDate, Comparator.reverseOrder())
                        .thenComparing(DyeingProcessingRecord::recordNo, Comparator.reverseOrder()))
                .toList();
        List<FinishingProcessingRecord> finishingProcessings = facade.listFinishingProcessingRecords().stream()
                .filter(record -> inPeriod(record.recordDate(), period))
                .sorted(Comparator
                        .comparing(FinishingProcessingRecord::recordDate, Comparator.reverseOrder())
                        .thenComparing(FinishingProcessingRecord::recordNo, Comparator.reverseOrder()))
                .toList();
        List<CompositeProcessingRecord> compositeProcessings = facade.listCompositeProcessingRecords().stream()
                .filter(record -> inPeriod(record.recordDate(), period))
                .sorted(Comparator
                        .comparing(CompositeProcessingRecord::recordDate, Comparator.reverseOrder())
                        .thenComparing(CompositeProcessingRecord::recordNo, Comparator.reverseOrder()))
                .toList();
        List<InvoiceReceiptRecord> invoiceReceipts = facade.listInvoiceReceiptRecords().stream()
                .filter(record -> inPeriod(record.receiptDate(), period))
                .sorted(Comparator
                        .comparing(InvoiceReceiptRecord::receiptDate, Comparator.reverseOrder())
                        .thenComparing(InvoiceReceiptRecord::receiptNo, Comparator.reverseOrder()))
                .toList();
        List<ReceiptRecord> receipts = facade.listReceiptRecords().stream()
                .filter(record -> inPeriod(record.receiptDate(), period))
                .sorted(Comparator
                        .comparing(ReceiptRecord::receiptDate, Comparator.reverseOrder())
                        .thenComparing(ReceiptRecord::receiptNo, Comparator.reverseOrder()))
                .toList();
        List<InvoiceRecord> invoices = facade.listInvoiceRecords().stream()
                .filter(record -> inPeriod(record.invoiceDate(), period))
                .sorted(Comparator
                        .comparing(InvoiceRecord::invoiceDate, Comparator.reverseOrder())
                        .thenComparing(InvoiceRecord::invoiceNo, Comparator.reverseOrder()))
                .toList();
        List<AcceptanceRecord> acceptances = facade.listAcceptanceRecords().stream()
                .filter(record -> inPeriod(record.acceptanceDate(), period))
                .sorted(Comparator
                        .comparing(AcceptanceRecord::acceptanceDate, Comparator.reverseOrder())
                        .thenComparing(AcceptanceRecord::acceptanceNo, Comparator.reverseOrder()))
                .toList();
        List<ReworkSettlementRecord> reworkSettlements = facade.listReworkSettlementRecords().stream()
                .filter(record -> inPeriod(record.settlementDate(), period))
                .sorted(Comparator
                        .comparing(ReworkSettlementRecord::settlementDate, Comparator.reverseOrder())
                        .thenComparing(ReworkSettlementRecord::settlementNo, Comparator.reverseOrder()))
                .toList();
        List<OrderProfitRowResponse> orderProfitRows = buildOrderProfitRows(
                expenseVouchers,
                rawMaterialPurchases,
                greigeFabrics,
                dyeingProcessings,
                finishingProcessings,
                compositeProcessings,
                receipts,
                invoices,
                acceptances);

        BigDecimal approvedExpenseAmount = sumExpenseVoucherAmount(expenseVouchers);
        BigDecimal paidAmount = sumPaymentAmount(payments);
        BigDecimal receivedAmount = sumReceiptAmount(receipts);
        BigDecimal issuedInvoiceAmount = sumInvoiceAmount(invoices);
        BigDecimal acceptanceAmount = sumAcceptanceAmount(acceptances);
        List<PendingReworkCandidateResponse> pendingReworkCandidates = buildPendingReworkCandidates(period);
        PendingReworkFinanceSummary pendingReworkFinanceSummary =
                summarizePendingReworkFinance(period, reworkSettlements);
        BigDecimal settledReworkProcessingFee = reworkSettlements.stream()
                .map(ReworkSettlementRecord::processingFee)
                .reduce(DecimalSupport.zero(), BigDecimal::add);

        return new FinanceWorkbenchResponse(
                new FinanceWorkbenchSummaryResponse(
                        formatDecimal(approvedExpenseAmount),
                        formatDecimal(paidAmount),
                        formatDecimal(receivedAmount),
                        formatDecimal(issuedInvoiceAmount),
                        formatDecimal(acceptanceAmount),
                        formatDecimal(approvedExpenseAmount.subtract(paidAmount)),
                        formatDecimal(issuedInvoiceAmount.subtract(receivedAmount).subtract(acceptanceAmount)),
                        pendingReworkFinanceSummary.pendingReworkCount(),
                        formatDecimal(pendingReworkFinanceSummary.pendingReworkProcessingFee()),
                        reworkSettlements.size(),
                        formatDecimal(settledReworkProcessingFee)),
                new InternalAccountSummaryResponse(
                        statement.period(),
                        formatDecimal(statement.totalRevenue()),
                        formatDecimal(statement.totalCost()),
                        formatDecimal(statement.totalExpense()),
                        formatDecimal(statement.netProfit())),
                statement.partnerShares().entrySet().stream()
                        .map(entry -> new FinancePartnerShareResponse(entry.getKey(), formatDecimal(entry.getValue())))
                        .toList(),
                expenseVouchers.stream()
                        .map(voucher -> new FinanceExpenseVoucherResponse(
                                voucher.voucherNo(),
                                voucher.taskNo(),
                                voucher.category().name(),
                                voucher.vendorName(),
                                voucher.accountingDate().toString(),
                                formatDecimal(voucher.amount()),
                                voucher.note()))
                        .toList(),
                payments.stream()
                        .map(record -> new FinancePaymentResponse(
                                record.paymentNo(),
                                record.vendorName(),
                                record.relatedVoucherNo(),
                                record.paymentDate().toString(),
                                formatDecimal(record.amount()),
                                record.note()))
                        .toList(),
                rawMaterialPurchases.stream()
                        .map(record -> new FinanceRawMaterialPurchaseResponse(
                                record.purchaseNo(),
                                record.purchaseDate().toString(),
                                record.supplierName(),
                                record.specification(),
                                String.valueOf(record.quantityPieces()),
                                formatDecimal(record.weightKg()),
                                formatDecimal(record.unitPrice()),
                                formatDecimal(record.amount()),
                                record.orderNo(),
                                record.note()))
                        .toList(),
                greigeFabrics.stream()
                        .map(record -> new FinanceGreigeFabricResponse(
                                record.recordNo(),
                                record.recordDate().toString(),
                                record.vendorName(),
                                record.specification(),
                                String.valueOf(record.packageCount()),
                                formatDecimal(record.weightKg()),
                                formatDecimal(record.unitPrice()),
                                formatDecimal(record.amount()),
                                record.orderNo(),
                                record.note()))
                        .toList(),
                dyeingProcessings.stream()
                        .map(record -> new FinanceDyeingProcessingResponse(
                                record.recordNo(),
                                record.recordDate().toString(),
                                record.vendorName(),
                                record.fabricName(),
                                record.colorWithStyleNo(),
                                String.valueOf(record.packageCount()),
                                formatDecimal(record.weightKg()),
                                formatDecimal(record.unitPrice()),
                                formatDecimal(record.amount()),
                                record.orderNo(),
                                record.note()))
                        .toList(),
                finishingProcessings.stream()
                        .map(record -> new FinanceFinishingProcessingResponse(
                                record.recordDate().toString(),
                                record.vendorName(),
                                record.specification(),
                                record.colorComposition(),
                                String.valueOf(record.quantityPieces()),
                                formatDecimal(record.weightKg()),
                                formatFinishingUnitPrice(record.unitPrice()),
                                formatDecimal(record.amount()),
                                record.orderNo(),
                                record.note()))
                        .toList(),
                compositeProcessings.stream()
                        .map(record -> new FinanceCompositeProcessingResponse(
                                record.recordDate().toString(),
                                record.vendorName(),
                                record.specification(),
                                record.compositeMethod(),
                                formatDecimal(record.quantity()),
                                record.unit(),
                                formatCompositeUnitPrice(record.unitPrice()),
                                formatDecimal(record.amount()),
                                record.orderNo(),
                                record.note()))
                        .toList(),
                invoiceReceipts.stream()
                        .map(record -> new FinanceInvoiceReceiptResponse(
                                record.receiptNo(),
                                record.vendorName(),
                                record.relatedVoucherNo(),
                                record.receiptDate().toString(),
                                formatDecimal(record.amount()),
                                record.note()))
                        .toList(),
                receipts.stream()
                        .map(record -> new FinanceReceiptResponse(
                                record.receiptNo(),
                                record.customerCode(),
                                resolveCustomerName(record.customerCode()),
                                record.relatedInvoiceNo(),
                                record.receiptDate().toString(),
                                formatDecimal(record.amount()),
                                record.note()))
                        .toList(),
                invoices.stream()
                        .map(record -> new FinanceInvoiceResponse(
                                record.invoiceNo(),
                                record.salesOrderNo(),
                                record.customerCode(),
                                resolveCustomerName(record.customerCode()),
                                record.invoiceDate().toString(),
                                formatDecimal(record.amount()),
                                record.note()))
                        .toList(),
                acceptances.stream()
                        .map(record -> new FinanceAcceptanceResponse(
                                record.acceptanceNo(),
                                record.customerCode(),
                                resolveCustomerName(record.customerCode()),
                                record.relatedInvoiceNo(),
                                record.acceptanceDate().toString(),
                                record.dueDate().toString(),
                                formatDecimal(record.amount()),
                                record.note()))
                        .toList(),
                orderProfitRows,
                reworkSettlements.stream()
                        .map(this::toReworkSettlementResponse)
                        .toList(),
                pendingReworkCandidates);
    }

    private List<OrderProfitRowResponse> buildOrderProfitRows(
            List<APVoucher> expenseVouchers,
            List<RawMaterialPurchaseRecord> rawMaterialPurchases,
            List<GreigeFabricRecord> greigeFabrics,
            List<DyeingProcessingRecord> dyeingProcessings,
            List<FinishingProcessingRecord> finishingProcessings,
            List<CompositeProcessingRecord> compositeProcessings,
            List<ReceiptRecord> receipts,
            List<InvoiceRecord> invoices,
            List<AcceptanceRecord> acceptances) {
        Map<String, String> taskOrderNoMap = facade.listProductionTasks().stream()
                .collect(Collectors.toMap(
                        ProductionTask::taskNo,
                        ProductionTask::salesOrderNo,
                        (left, right) -> left,
                        LinkedHashMap::new));

        LinkedHashSet<String> orderNos = new LinkedHashSet<>();
        invoices.forEach(record -> orderNos.add(record.salesOrderNo()));
        rawMaterialPurchases.forEach(record -> orderNos.add(record.orderNo()));
        greigeFabrics.forEach(record -> orderNos.add(record.orderNo()));
        dyeingProcessings.forEach(record -> orderNos.add(record.orderNo()));
        finishingProcessings.forEach(record -> orderNos.add(record.orderNo()));
        compositeProcessings.forEach(record -> orderNos.add(record.orderNo()));
        expenseVouchers.forEach(record -> {
            String orderNo = taskOrderNoMap.get(record.taskNo());
            if (orderNo != null && !orderNo.isBlank()) {
                orderNos.add(orderNo);
            }
        });

        return orderNos.stream()
                .filter(orderNo -> orderNo != null && !orderNo.isBlank())
                .map(orderNo -> {
                    SalesOrder salesOrder = findSalesOrder(orderNo);
                    BigDecimal revenue = invoices.stream()
                            .filter(record -> record.salesOrderNo().equals(orderNo))
                            .map(InvoiceRecord::amount)
                            .reduce(DecimalSupport.zero(), BigDecimal::add);
                    BigDecimal rawMaterialCost = rawMaterialPurchases.stream()
                            .filter(record -> record.orderNo().equals(orderNo))
                            .map(RawMaterialPurchaseRecord::amount)
                            .reduce(DecimalSupport.zero(), BigDecimal::add);
                    BigDecimal greigeFabricCost = greigeFabrics.stream()
                            .filter(record -> record.orderNo().equals(orderNo))
                            .map(GreigeFabricRecord::amount)
                            .reduce(DecimalSupport.zero(), BigDecimal::add);
                    BigDecimal dyeingCost = dyeingProcessings.stream()
                            .filter(record -> record.orderNo().equals(orderNo))
                            .map(DyeingProcessingRecord::amount)
                            .reduce(DecimalSupport.zero(), BigDecimal::add);
                    BigDecimal finishingCost = finishingProcessings.stream()
                            .filter(record -> record.orderNo().equals(orderNo))
                            .map(FinishingProcessingRecord::amount)
                            .reduce(DecimalSupport.zero(), BigDecimal::add);
                    BigDecimal compositeCost = compositeProcessings.stream()
                            .filter(record -> record.orderNo().equals(orderNo))
                            .map(CompositeProcessingRecord::amount)
                            .reduce(DecimalSupport.zero(), BigDecimal::add);
                    List<String> invoiceNos = invoices.stream()
                            .filter(record -> record.salesOrderNo().equals(orderNo))
                            .map(InvoiceRecord::invoiceNo)
                            .toList();
                    BigDecimal receiptAmount = receipts.stream()
                            .filter(record -> invoiceNos.contains(record.relatedInvoiceNo()))
                            .map(ReceiptRecord::amount)
                            .reduce(DecimalSupport.zero(), BigDecimal::add);
                    BigDecimal acceptanceAmount = acceptances.stream()
                            .filter(record -> invoiceNos.contains(record.relatedInvoiceNo()))
                            .map(AcceptanceRecord::amount)
                            .reduce(DecimalSupport.zero(), BigDecimal::add);
                    List<APVoucher> orderExpenseVouchers = expenseVouchers.stream()
                            .filter(record -> orderNo.equals(taskOrderNoMap.get(record.taskNo())))
                            .toList();
                    BigDecimal expense = orderExpenseVouchers.stream()
                            .map(APVoucher::amount)
                            .reduce(DecimalSupport.zero(), BigDecimal::add);
                    BigDecimal cost = DecimalSupport.two(rawMaterialCost
                            .add(greigeFabricCost)
                            .add(dyeingCost)
                            .add(finishingCost)
                            .add(compositeCost));
                    BigDecimal netProfit = DecimalSupport.two(revenue.subtract(cost).subtract(expense));
                    BigDecimal outstandingReceivable = DecimalSupport.two(
                            revenue.subtract(receiptAmount).subtract(acceptanceAmount).max(BigDecimal.ZERO));
                    String expenseSummary = orderExpenseVouchers.isEmpty()
                            ? "当前无费用审批单"
                            : orderExpenseVouchers.size() + " 条费用审批单";
                    String expenseVendors = orderExpenseVouchers.isEmpty()
                            ? "当前无费用审批单"
                            : orderExpenseVouchers.stream()
                                    .map(record -> record.vendorName() + " " + formatDecimal(record.amount()))
                                    .collect(Collectors.joining(" / "));
                    return new OrderProfitRowResponse(
                            orderNo,
                            salesOrder == null ? "—" : salesOrder.customerCode(),
                            salesOrder == null ? "" : resolveCustomerName(salesOrder.customerCode()),
                            formatDecimal(revenue),
                            formatDecimal(cost),
                            formatDecimal(expense),
                            formatDecimal(receiptAmount),
                            formatDecimal(acceptanceAmount),
                            formatDecimal(outstandingReceivable),
                            formatDecimal(netProfit),
                            formatDecimal(rawMaterialCost),
                            formatDecimal(greigeFabricCost),
                            formatDecimal(dyeingCost),
                            formatDecimal(finishingCost),
                            formatDecimal(compositeCost),
                            expenseVendors,
                            expenseSummary);
                })
                .toList();
    }

    private List<OrderProfitRowResponse> buildOrderProfitRowsByOrderNos(
            List<String> orderNos,
            LocalDate startDate,
            LocalDate endDate) {
        if (orderNos.isEmpty()) {
            return List.of();
        }

        Set<String> orderNoSet = new LinkedHashSet<>(orderNos);
        Map<String, String> taskOrderNoMap = facade.listProductionTasks().stream()
                .collect(Collectors.toMap(
                        ProductionTask::taskNo,
                        ProductionTask::salesOrderNo,
                        (left, right) -> left,
                        LinkedHashMap::new));

        List<APVoucher> expenseVouchers = facade.listApVouchers().stream()
                .filter(voucher -> inPeriod(voucher.accountingDate(), String.valueOf(startDate.getYear())))
                .filter(voucher -> orderNoSet.contains(taskOrderNoMap.get(voucher.taskNo())))
                .toList();
        List<RawMaterialPurchaseRecord> rawMaterialPurchases = facade.listRawMaterialPurchaseRecords().stream()
                .filter(record -> !record.orderNo().isBlank() && orderNoSet.contains(record.orderNo()))
                .filter(record -> !record.purchaseDate().isBefore(startDate) && !record.purchaseDate().isAfter(endDate))
                .toList();
        List<GreigeFabricRecord> greigeFabrics = facade.listGreigeFabricRecords().stream()
                .filter(record -> !record.orderNo().isBlank() && orderNoSet.contains(record.orderNo()))
                .filter(record -> !record.recordDate().isBefore(startDate) && !record.recordDate().isAfter(endDate))
                .toList();
        List<DyeingProcessingRecord> dyeingProcessings = facade.listDyeingProcessingRecords().stream()
                .filter(record -> !record.orderNo().isBlank() && orderNoSet.contains(record.orderNo()))
                .filter(record -> !record.recordDate().isBefore(startDate) && !record.recordDate().isAfter(endDate))
                .toList();
        List<FinishingProcessingRecord> finishingProcessings = facade.listFinishingProcessingRecords().stream()
                .filter(record -> !record.orderNo().isBlank() && orderNoSet.contains(record.orderNo()))
                .filter(record -> !record.recordDate().isBefore(startDate) && !record.recordDate().isAfter(endDate))
                .toList();
        List<CompositeProcessingRecord> compositeProcessings = facade.listCompositeProcessingRecords().stream()
                .filter(record -> !record.orderNo().isBlank() && orderNoSet.contains(record.orderNo()))
                .filter(record -> !record.recordDate().isBefore(startDate) && !record.recordDate().isAfter(endDate))
                .toList();
        List<ReceiptRecord> receipts = facade.listReceiptRecords().stream()
                .filter(record -> !record.receiptDate().isBefore(startDate) && !record.receiptDate().isAfter(endDate))
                .toList();
        List<InvoiceRecord> invoices = facade.listInvoiceRecords().stream()
                .filter(record -> orderNoSet.contains(record.salesOrderNo()))
                .filter(record -> !record.invoiceDate().isBefore(startDate) && !record.invoiceDate().isAfter(endDate))
                .toList();
        List<AcceptanceRecord> acceptances = facade.listAcceptanceRecords().stream()
                .filter(record -> !record.acceptanceDate().isBefore(startDate) && !record.acceptanceDate().isAfter(endDate))
                .toList();

        Map<String, OrderProfitRowResponse> rowsByOrderNo = buildOrderProfitRows(
                expenseVouchers,
                rawMaterialPurchases,
                greigeFabrics,
                dyeingProcessings,
                finishingProcessings,
                compositeProcessings,
                receipts,
                invoices,
                acceptances).stream()
                .collect(Collectors.toMap(
                        OrderProfitRowResponse::orderNo,
                        Function.identity(),
                        (left, right) -> left,
                        LinkedHashMap::new));

        return orderNos.stream()
                .map(rowsByOrderNo::get)
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    private List<PaymentClearanceWorkbookExportService.PaymentClearanceWorkbookRow> buildPaymentClearanceRows(String period) {
        List<APVoucher> expenseVouchers = facade.listApVouchers().stream()
                .filter(voucher -> inPeriod(voucher.accountingDate(), period))
                .sorted(Comparator
                        .comparing(APVoucher::accountingDate, Comparator.reverseOrder())
                        .thenComparing(APVoucher::voucherNo, Comparator.reverseOrder()))
                .toList();
        List<PaymentRecord> payments = facade.listPaymentRecords().stream()
                .filter(record -> inPeriod(record.paymentDate(), period))
                .sorted(Comparator
                        .comparing(PaymentRecord::paymentDate, Comparator.reverseOrder())
                        .thenComparing(PaymentRecord::paymentNo, Comparator.reverseOrder()))
                .toList();
        List<InvoiceReceiptRecord> invoiceReceipts = facade.listInvoiceReceiptRecords().stream()
                .filter(record -> inPeriod(record.receiptDate(), period))
                .sorted(Comparator
                        .comparing(InvoiceReceiptRecord::receiptDate, Comparator.reverseOrder())
                        .thenComparing(InvoiceReceiptRecord::receiptNo, Comparator.reverseOrder()))
                .toList();

        Map<String, List<PaymentRecord>> paymentsByVoucherNo = new LinkedHashMap<>();
        for (PaymentRecord payment : payments) {
            paymentsByVoucherNo.computeIfAbsent(payment.relatedVoucherNo(), ignored -> new ArrayList<>())
                    .add(payment);
        }
        Map<String, List<InvoiceReceiptRecord>> invoiceReceiptsByVoucherNo = new LinkedHashMap<>();
        for (InvoiceReceiptRecord invoiceReceipt : invoiceReceipts) {
            invoiceReceiptsByVoucherNo.computeIfAbsent(invoiceReceipt.relatedVoucherNo(), ignored -> new ArrayList<>())
                    .add(invoiceReceipt);
        }

        List<PaymentClearanceWorkbookExportService.PaymentClearanceWorkbookRow> rows = new ArrayList<>();
        for (APVoucher voucher : expenseVouchers) {
            List<PaymentRecord> relatedPayments = paymentsByVoucherNo.getOrDefault(voucher.voucherNo(), List.of());
            List<InvoiceReceiptRecord> relatedInvoiceReceipts =
                    invoiceReceiptsByVoucherNo.getOrDefault(voucher.voucherNo(), List.of());
            BigDecimal paidAmount = sumPaymentAmount(relatedPayments);
            BigDecimal unpaidAmount = voucher.amount().subtract(paidAmount);
            if (unpaidAmount.compareTo(BigDecimal.ZERO) < 0) {
                unpaidAmount = BigDecimal.ZERO;
            }

            rows.add(new PaymentClearanceWorkbookExportService.PaymentClearanceWorkbookRow(
                    voucher.accountingDate().toString(),
                    voucher.vendorName(),
                    voucher.voucherNo(),
                    voucher.category().name(),
                    voucher.taskNo(),
                    formatDecimal(voucher.amount()),
                    formatDecimal(paidAmount),
                    formatDecimal(unpaidAmount),
                    relatedPayments.isEmpty() ? "" : relatedPayments.get(0).paymentDate().toString(),
                    String.join(", ", relatedPayments.stream().map(PaymentRecord::paymentNo).toList()),
                    String.join(", ", relatedInvoiceReceipts.stream().map(InvoiceReceiptRecord::receiptNo).toList()),
                    unpaidAmount.compareTo(BigDecimal.ZERO) == 0 ? "已结清" : "未结清"));
        }
        return rows;
    }

    private String clearanceSheetName(String period) {
        String normalizedPeriod = period == null ? "" : period.trim();
        if (normalizedPeriod.length() >= 2) {
            normalizedPeriod = normalizedPeriod.substring(normalizedPeriod.length() - 2);
        }
        return normalizedPeriod + "年付款收票清单";
    }

    private int nextLegacyInvoiceReceiptSequence(List<InvoiceReceiptRecord> existingRecords) {
        int nextSequence = 1;
        for (InvoiceReceiptRecord record : existingRecords) {
            nextSequence = Math.max(nextSequence, parseLegacySequence(record.receiptNo()) + 1);
        }
        return nextSequence;
    }

    private int nextLegacyPaymentClearanceSequence(
            List<APVoucher> existingVouchers,
            List<PaymentRecord> existingPayments,
            List<InvoiceReceiptRecord> existingInvoiceReceipts) {
        int nextSequence = 1;
        for (APVoucher voucher : existingVouchers) {
            nextSequence = Math.max(nextSequence, parseLegacySequence(voucher.voucherNo()) + 1);
        }
        for (PaymentRecord payment : existingPayments) {
            nextSequence = Math.max(nextSequence, parseLegacySequence(payment.paymentNo()) + 1);
        }
        for (InvoiceReceiptRecord receipt : existingInvoiceReceipts) {
            nextSequence = Math.max(nextSequence, parseLegacySequence(receipt.receiptNo()) + 1);
        }
        return nextSequence;
    }

    private int nextInternalAccountPaymentSequence(List<PaymentRecord> existingPayments) {
        int nextSequence = 1;
        for (PaymentRecord payment : existingPayments) {
            nextSequence = Math.max(nextSequence, parseInternalAccountSequence(payment.paymentNo()) + 1);
        }
        return nextSequence;
    }

    private int nextInternalAccountRawMaterialPurchaseSequence(List<RawMaterialPurchaseRecord> existingPurchases) {
        int nextSequence = 1;
        for (RawMaterialPurchaseRecord purchase : existingPurchases) {
            nextSequence = Math.max(nextSequence, parseInternalAccountSequence(purchase.purchaseNo(), "RMP-INNER-") + 1);
        }
        return nextSequence;
    }

    private int nextInternalAccountGreigeFabricSequence(List<GreigeFabricRecord> existingRecords) {
        int nextSequence = 1;
        for (GreigeFabricRecord record : existingRecords) {
            nextSequence = Math.max(nextSequence, parseInternalAccountSequence(record.recordNo(), "GF-INNER-") + 1);
        }
        return nextSequence;
    }

    private int nextInternalAccountDyeingProcessingSequence(List<DyeingProcessingRecord> existingRecords) {
        int nextSequence = 1;
        for (DyeingProcessingRecord record : existingRecords) {
            nextSequence = Math.max(nextSequence, parseInternalAccountSequence(record.recordNo(), "DP-INNER-") + 1);
        }
        return nextSequence;
    }

    private int nextInternalAccountFinishingProcessingSequence(List<FinishingProcessingRecord> existingRecords) {
        int nextSequence = 1;
        for (FinishingProcessingRecord record : existingRecords) {
            nextSequence = Math.max(nextSequence, parseInternalAccountSequence(record.recordNo(), "FP-INNER-") + 1);
        }
        return nextSequence;
    }

    private int nextInternalAccountCompositeProcessingSequence(List<CompositeProcessingRecord> existingRecords) {
        int nextSequence = 1;
        for (CompositeProcessingRecord record : existingRecords) {
            nextSequence = Math.max(nextSequence, parseInternalAccountSequence(record.recordNo(), "CP-INNER-") + 1);
        }
        return nextSequence;
    }

    private int nextInternalAccountReceiptSequence(List<ReceiptRecord> existingReceipts) {
        int nextSequence = 1;
        for (ReceiptRecord receipt : existingReceipts) {
            nextSequence = Math.max(nextSequence, parseInternalAccountSequence(receipt.receiptNo()) + 1);
        }
        return nextSequence;
    }

    private int nextInternalAccountAcceptanceSequence(List<AcceptanceRecord> existingAcceptances) {
        int nextSequence = 1;
        for (AcceptanceRecord acceptance : existingAcceptances) {
            nextSequence = Math.max(nextSequence, parseInternalAccountSequence(acceptance.acceptanceNo()) + 1);
        }
        return nextSequence;
    }

    private int parseLegacySequence(String receiptNo) {
        if (receiptNo == null || !receiptNo.contains("-LEGACY-")) {
            return 0;
        }
        int lastHyphen = receiptNo.lastIndexOf('-');
        if (lastHyphen < 0 || lastHyphen >= receiptNo.length() - 1) {
            return 0;
        }
        try {
            return Integer.parseInt(receiptNo.substring(lastHyphen + 1));
        } catch (NumberFormatException exception) {
            return 0;
        }
    }

    private int parseInternalAccountSequence(String paymentNo) {
        return parseInternalAccountSequence(paymentNo, "PAY-INNER-");
    }

    private int parseInternalAccountSequence(String value, String prefix) {
        if (value == null || !value.startsWith(prefix)) {
            return 0;
        }
        int lastHyphen = value.lastIndexOf('-');
        if (lastHyphen < 0 || lastHyphen >= value.length() - 1) {
            return 0;
        }
        try {
            return Integer.parseInt(value.substring(lastHyphen + 1));
        } catch (NumberFormatException exception) {
            return 0;
        }
    }

    private String buildLegacyInvoiceReceiptNote(
            InvoiceReceiptHistoryImportService.ImportedInvoiceReceiptHistoryRow importedRow) {
        return buildLegacyInvoiceReceiptNote(
                importedRow.sheetName(),
                importedRow.sourceRowNo(),
                importedRow.category(),
                importedRow.invoiceStatus(),
                importedRow.remark());
    }

    private String buildLegacyInvoiceReceiptNote(
            String sheetName,
            int sourceRowNo,
            String category,
            String invoiceStatus,
            String remark) {
        List<String> noteParts = new ArrayList<>();
        noteParts.add("历史导入[" + sheetName + " 第" + sourceRowNo + "行]");
        if (!normalizeText(category).isBlank()) {
            noteParts.add("分类:" + category);
        }
        if (!normalizeText(invoiceStatus).isBlank()) {
            noteParts.add("开票:" + invoiceStatus);
        }
        if (!normalizeText(remark).isBlank()) {
            noteParts.add("备注:" + remark);
        }
        return String.join("；", noteParts);
    }

    private String buildLegacyPaymentClearanceVoucherNote(
            LegacyPaymentClearanceImportService.ImportedLegacyPaymentClearanceRow importedRow) {
        List<String> noteParts = new ArrayList<>();
        noteParts.add("历史导入费用[" + importedRow.sheetName() + " 第" + importedRow.sourceRowNo() + "行]");
        if (!normalizeText(importedRow.category()).isBlank()) {
            noteParts.add("分类:" + importedRow.category());
        }
        if (!normalizeText(importedRow.remark()).isBlank()) {
            noteParts.add("备注:" + importedRow.remark());
        }
        return String.join("；", noteParts);
    }

    private String buildLegacyPaymentClearancePaymentNote(
            LegacyPaymentClearanceImportService.ImportedLegacyPaymentClearanceRow importedRow) {
        List<String> noteParts = new ArrayList<>();
        noteParts.add("历史导入付款[" + importedRow.sheetName() + " 第" + importedRow.sourceRowNo() + "行]");
        if (!normalizeText(importedRow.category()).isBlank()) {
            noteParts.add("分类:" + importedRow.category());
        }
        if (!normalizeText(importedRow.invoiceStatus()).isBlank()) {
            noteParts.add("开票:" + importedRow.invoiceStatus());
        }
        if (!normalizeText(importedRow.remark()).isBlank()) {
            noteParts.add("备注:" + importedRow.remark());
        }
        return String.join("；", noteParts);
    }

    private String buildInternalAccountPaymentNote(
            InternalAccountPaymentImportService.ImportedInternalAccountPaymentRow importedRow) {
        List<String> noteParts = new ArrayList<>();
        noteParts.add("历史导入内账付款[" + importedRow.sheetName() + " 第" + importedRow.sourceRowNo() + "行]");
        if (!normalizeText(importedRow.paymentMethod()).isBlank()) {
            noteParts.add("付款方式:" + importedRow.paymentMethod());
        }
        if (!normalizeText(importedRow.orderNo()).isBlank()) {
            noteParts.add("订单号:" + importedRow.orderNo());
        }
        if (!normalizeText(importedRow.remark()).isBlank()) {
            noteParts.add("备注:" + importedRow.remark());
        }
        return String.join("；", noteParts);
    }

    private String buildInternalAccountRawMaterialPurchaseNote(
            InternalAccountRawMaterialPurchaseImportService.ImportedInternalAccountRawMaterialPurchaseRow importedRow) {
        List<String> noteParts = new ArrayList<>();
        noteParts.add("历史导入原料采购[" + importedRow.sheetName() + " 第" + importedRow.sourceRowNo() + "行]");
        if (!normalizeText(importedRow.remark()).isBlank()) {
            noteParts.add("备注:" + importedRow.remark());
        }
        return String.join("；", noteParts);
    }

    private String buildInternalAccountGreigeFabricNote(
            InternalAccountGreigeFabricImportService.ImportedInternalAccountGreigeFabricRow importedRow) {
        List<String> noteParts = new ArrayList<>();
        noteParts.add("历史导入坯布记录[" + importedRow.sheetName() + " 第" + importedRow.sourceRowNo() + "行]");
        if (!normalizeText(importedRow.remark()).isBlank()) {
            noteParts.add("备注:" + importedRow.remark());
        }
        return String.join("；", noteParts);
    }

    private String buildInternalAccountDyeingProcessingNote(
            InternalAccountDyeingProcessingImportService.ImportedInternalAccountDyeingProcessingRow importedRow) {
        List<String> noteParts = new ArrayList<>();
        noteParts.add("历史导入染色加工[" + importedRow.sheetName() + " 第" + importedRow.sourceRowNo() + "行]");
        if (!normalizeText(importedRow.remark()).isBlank()) {
            noteParts.add("备注:" + importedRow.remark());
        }
        return limitText(String.join("；", noteParts), DYEING_PROCESSING_NOTE_MAX_LENGTH);
    }

    private String buildInternalAccountFinishingProcessingNote(
            InternalAccountFinishingProcessingImportService.ImportedInternalAccountFinishingProcessingRow importedRow) {
        List<String> noteParts = new ArrayList<>();
        noteParts.add("历史导入后整理加工[" + importedRow.sheetName() + " 第" + importedRow.sourceRowNo() + "行]");
        if (!normalizeText(importedRow.remark()).isBlank()) {
            noteParts.add("备注:" + importedRow.remark());
        }
        return limitText(String.join("；", noteParts), FINISHING_PROCESSING_NOTE_MAX_LENGTH);
    }

    private String buildInternalAccountCompositeProcessingNote(
            InternalAccountCompositeProcessingImportService.ImportedInternalAccountCompositeProcessingRow importedRow) {
        List<String> noteParts = new ArrayList<>();
        noteParts.add("历史导入复合加工[" + importedRow.sheetName() + " 第" + importedRow.sourceRowNo() + "行]");
        if (!normalizeText(importedRow.remark()).isBlank()) {
            noteParts.add("备注:" + importedRow.remark());
        }
        return limitText(String.join("；", noteParts), COMPOSITE_PROCESSING_NOTE_MAX_LENGTH);
    }

    private String buildInternalAccountReceiptNote(
            InternalAccountReceiptImportService.ImportedInternalAccountReceiptRow importedRow) {
        List<String> noteParts = new ArrayList<>();
        noteParts.add("历史导入内账收款[" + importedRow.sheetName() + " 第" + importedRow.sourceRowNo() + "行]");
        if (!normalizeText(importedRow.receiptMethod()).isBlank()) {
            noteParts.add("收款方式:" + importedRow.receiptMethod());
        }
        if (!normalizeText(importedRow.orderNo()).isBlank()) {
            noteParts.add("订单号:" + importedRow.orderNo());
        }
        if (!normalizeText(importedRow.remark()).isBlank()) {
            noteParts.add("备注:" + importedRow.remark());
        }
        return String.join("；", noteParts);
    }

    private String buildInternalAccountAcceptanceNote(
            InternalAccountAcceptanceImportService.ImportedInternalAccountAcceptanceRow importedRow) {
        List<String> noteParts = new ArrayList<>();
        noteParts.add("历史导入内账承兑[" + importedRow.sheetName() + " 第" + importedRow.sourceRowNo() + "行]");
        noteParts.add("出票日期:" + importedRow.issueDate());
        noteParts.add("付款企业:" + importedRow.payerCompany());
        if (!normalizeText(importedRow.payerReceiptNo()).isBlank()) {
            noteParts.add("收据号(付):" + importedRow.payerReceiptNo());
        }
        if (!normalizeText(importedRow.receiverCompany()).isBlank()) {
            noteParts.add("收款企业:" + importedRow.receiverCompany());
        }
        if (!normalizeText(importedRow.receiverReceiptNo()).isBlank()) {
            noteParts.add("收据号(收):" + importedRow.receiverReceiptNo());
        }
        noteParts.add("票号:" + importedRow.billNo());
        if (!normalizeText(importedRow.issueBank()).isBlank()) {
            noteParts.add("出票银行:" + importedRow.issueBank());
        }
        if (!normalizeText(importedRow.remark()).isBlank()) {
            noteParts.add("备注:" + importedRow.remark());
        }
        return String.join("；", noteParts);
    }

    private String invoiceReceiptImportSignature(
            String vendorName,
            LocalDate receiptDate,
            BigDecimal amount,
            String note) {
        return normalizeText(vendorName)
                + "|"
                + (receiptDate == null ? "" : receiptDate)
                + "|"
                + formatDecimal(amount == null ? BigDecimal.ZERO : amount)
                + "|"
                + normalizeText(note);
    }

    private String invoiceReceiptBusinessSignature(
            String vendorName,
            LocalDate receiptDate,
            BigDecimal amount,
            String category,
            String remark) {
        return normalizeText(vendorName)
                + "|"
                + (receiptDate == null ? "" : receiptDate)
                + "|"
                + formatDecimal(amount == null ? BigDecimal.ZERO : amount)
                + "|"
                + normalizeText(category)
                + "|"
                + normalizeText(remark);
    }

    private String legacyPaymentBusinessSignature(
            String vendorName,
            LocalDate paymentDate,
            BigDecimal amount,
            String category,
            String remark) {
        return normalizeText(vendorName)
                + "|"
                + (paymentDate == null ? "" : paymentDate)
                + "|"
                + formatDecimal(amount == null ? BigDecimal.ZERO : amount)
                + "|"
                + normalizeText(category)
                + "|"
                + normalizeText(remark);
    }

    private String internalAccountPaymentBusinessSignature(
            String vendorName,
            LocalDate paymentDate,
            BigDecimal amount,
            String paymentMethod,
            String orderNo,
            String remark) {
        return normalizeText(vendorName)
                + "|"
                + (paymentDate == null ? "" : paymentDate)
                + "|"
                + formatDecimal(amount == null ? BigDecimal.ZERO : amount)
                + "|"
                + normalizeText(paymentMethod)
                + "|"
                + normalizeText(orderNo)
                + "|"
                + normalizeText(remark);
    }

    private String internalAccountRawMaterialPurchaseBusinessSignature(
            LocalDate purchaseDate,
            String supplierName,
            String specification,
            int quantityPieces,
            BigDecimal weightKg,
            BigDecimal unitPrice,
            BigDecimal amount,
            String orderNo,
            String remark) {
        return (purchaseDate == null ? "" : purchaseDate)
                + "|"
                + normalizeText(supplierName)
                + "|"
                + normalizeText(specification)
                + "|"
                + quantityPieces
                + "|"
                + formatDecimal(weightKg == null ? BigDecimal.ZERO : weightKg)
                + "|"
                + formatDecimal(unitPrice == null ? BigDecimal.ZERO : unitPrice)
                + "|"
                + formatDecimal(amount == null ? BigDecimal.ZERO : amount)
                + "|"
                + normalizeText(orderNo)
                + "|"
                + normalizeText(remark);
    }

    private String internalAccountGreigeFabricBusinessSignature(
            LocalDate recordDate,
            String vendorName,
            String specification,
            int packageCount,
            BigDecimal weightKg,
            BigDecimal unitPrice,
            BigDecimal amount,
            String orderNo,
            String remark) {
        return (recordDate == null ? "" : recordDate)
                + "|"
                + normalizeText(vendorName)
                + "|"
                + normalizeText(specification)
                + "|"
                + packageCount
                + "|"
                + formatDecimal(weightKg == null ? BigDecimal.ZERO : weightKg)
                + "|"
                + formatDecimal(unitPrice == null ? BigDecimal.ZERO : unitPrice)
                + "|"
                + formatDecimal(amount == null ? BigDecimal.ZERO : amount)
                + "|"
                + normalizeText(orderNo)
                + "|"
                + normalizeText(remark);
    }

    private String internalAccountDyeingProcessingBusinessSignature(
            LocalDate recordDate,
            String vendorName,
            String fabricName,
            String colorWithStyleNo,
            int packageCount,
            BigDecimal weightKg,
            BigDecimal unitPrice,
            BigDecimal amount,
            String orderNo,
            String remark) {
        return (recordDate == null ? "" : recordDate)
                + "|"
                + normalizeText(vendorName)
                + "|"
                + normalizeText(fabricName)
                + "|"
                + normalizeText(colorWithStyleNo)
                + "|"
                + packageCount
                + "|"
                + formatDecimal(weightKg == null ? BigDecimal.ZERO : weightKg)
                + "|"
                + formatDecimal(unitPrice == null ? BigDecimal.ZERO : unitPrice)
                + "|"
                + formatDecimal(amount == null ? BigDecimal.ZERO : amount)
                + "|"
                + normalizeText(orderNo)
                + "|"
                + normalizeText(remark);
    }

    private String internalAccountFinishingProcessingBusinessSignature(
            LocalDate recordDate,
            String vendorName,
            String specification,
            String colorComposition,
            int quantityPieces,
            BigDecimal weightKg,
            BigDecimal unitPrice,
            BigDecimal amount,
            String orderNo,
            String remark) {
        return (recordDate == null ? "" : recordDate)
                + "|"
                + normalizeText(vendorName)
                + "|"
                + normalizeText(specification)
                + "|"
                + normalizeText(colorComposition)
                + "|"
                + quantityPieces
                + "|"
                + formatDecimal(weightKg == null ? BigDecimal.ZERO : weightKg)
                + "|"
                + formatDecimal(unitPrice == null ? BigDecimal.ZERO : unitPrice)
                + "|"
                + formatDecimal(amount == null ? BigDecimal.ZERO : amount)
                + "|"
                + normalizeText(orderNo)
                + "|"
                + normalizeText(remark);
    }

    private String internalAccountCompositeProcessingBusinessSignature(
            LocalDate recordDate,
            String vendorName,
            String specification,
            String compositeMethod,
            BigDecimal quantity,
            String unit,
            BigDecimal unitPrice,
            BigDecimal amount,
            String orderNo,
            String remark) {
        return (recordDate == null ? "" : recordDate)
                + "|"
                + normalizeText(vendorName)
                + "|"
                + normalizeText(specification)
                + "|"
                + normalizeText(compositeMethod)
                + "|"
                + formatDecimal(quantity == null ? BigDecimal.ZERO : quantity)
                + "|"
                + normalizeText(unit)
                + "|"
                + formatCompositeUnitPrice(unitPrice)
                + "|"
                + formatDecimal(amount == null ? BigDecimal.ZERO : amount)
                + "|"
                + normalizeText(orderNo)
                + "|"
                + normalizeText(remark);
    }

    private String internalAccountReceiptBusinessSignature(
            String customerCode,
            LocalDate receiptDate,
            BigDecimal amount,
            String receiptMethod,
            String orderNo,
            String remark) {
        return normalizeText(customerCode)
                + "|"
                + (receiptDate == null ? "" : receiptDate)
                + "|"
                + formatDecimal(amount == null ? BigDecimal.ZERO : amount)
                + "|"
                + normalizeText(receiptMethod)
                + "|"
                + normalizeText(orderNo)
                + "|"
                + normalizeText(remark);
    }

    private String internalAccountAcceptanceBusinessSignature(
            LocalDate acceptanceDate,
            LocalDate dueDate,
            String customerCode,
            BigDecimal amount,
            String billNo,
            String issueBank,
            String remark) {
        return (acceptanceDate == null ? "" : acceptanceDate)
                + "|"
                + (dueDate == null ? "" : dueDate)
                + "|"
                + normalizeText(customerCode)
                + "|"
                + formatDecimal(amount == null ? BigDecimal.ZERO : amount)
                + "|"
                + normalizeText(billNo)
                + "|"
                + normalizeText(issueBank)
                + "|"
                + normalizeText(remark);
    }

    private boolean isLegacyInvoiceMarked(String value) {
        return InvoiceReceiptHistoryImportService.isInvoiceMarkedValue(value);
    }

    private int findExistingLegacyClearanceSequence(
            String vendorName,
            LocalDate paymentDate,
            BigDecimal amount,
            String category,
            String remark) {
        int voucherSequence = parseLegacySequence(findExistingLegacyVoucherNo(
                vendorName,
                paymentDate,
                amount,
                category,
                remark));
        if (voucherSequence > 0) {
            return voucherSequence;
        }
        int paymentSequence = parseLegacySequence(findExistingLegacyPaymentNo(
                vendorName,
                paymentDate,
                amount,
                category,
                remark));
        if (paymentSequence > 0) {
            return paymentSequence;
        }
        return parseLegacySequence(findExistingLegacyReceiptNo(
                vendorName,
                paymentDate,
                amount,
                category,
                remark));
    }

    private String findExistingLegacyVoucherNo(
            String vendorName,
            LocalDate paymentDate,
            BigDecimal amount,
            String category,
            String remark) {
        return facade.listApVouchers().stream()
                .filter(voucher -> normalizeText(voucher.vendorName()).equals(normalizeText(vendorName)))
                .filter(voucher -> paymentDate != null && paymentDate.equals(voucher.accountingDate()))
                .filter(voucher -> formatDecimal(voucher.amount()).equals(formatDecimal(amount)))
                .filter(voucher -> legacyContextMatches(voucher.note(), category, remark))
                .map(APVoucher::voucherNo)
                .findFirst()
                .orElse("");
    }

    private String findExistingLegacyPaymentNo(
            String vendorName,
            LocalDate paymentDate,
            BigDecimal amount,
            String category,
            String remark) {
        return facade.listPaymentRecords().stream()
                .filter(payment -> normalizeText(payment.vendorName()).equals(normalizeText(vendorName)))
                .filter(payment -> paymentDate != null && paymentDate.equals(payment.paymentDate()))
                .filter(payment -> formatDecimal(payment.amount()).equals(formatDecimal(amount)))
                .filter(payment -> legacyContextMatches(payment.note(), category, remark))
                .map(PaymentRecord::paymentNo)
                .findFirst()
                .orElse("");
    }

    private String findExistingLegacyReceiptNo(
            String vendorName,
            LocalDate receiptDate,
            BigDecimal amount,
            String category,
            String remark) {
        return facade.listInvoiceReceiptRecords().stream()
                .filter(receipt -> normalizeText(receipt.vendorName()).equals(normalizeText(vendorName)))
                .filter(receipt -> receiptDate != null && receiptDate.equals(receipt.receiptDate()))
                .filter(receipt -> formatDecimal(receipt.amount()).equals(formatDecimal(amount)))
                .filter(receipt -> legacyContextMatches(receipt.note(), category, remark))
                .map(InvoiceReceiptRecord::receiptNo)
                .findFirst()
                .orElse("");
    }

    private boolean legacyContextMatches(String note, String category, String remark) {
        return normalizeText(extractLegacyCategory(note)).equals(normalizeText(category))
                && normalizeText(extractLegacyRemark(note)).equals(normalizeText(remark));
    }

    private String extractLegacyCategory(String note) {
        return extractLegacyNoteValue(note, "分类:");
    }

    private String extractLegacyRemark(String note) {
        return extractLegacyNoteValue(note, "备注:");
    }

    private String extractInternalPaymentMethod(String note) {
        return extractInternalPaymentNoteValue(note, "付款方式:");
    }

    private String extractInternalRawMaterialPurchaseRemark(String note) {
        return extractInternalRawMaterialPurchaseNoteValue(note, "备注:");
    }

    private String extractInternalGreigeFabricRemark(String note) {
        return extractInternalGreigeFabricNoteValue(note, "备注:");
    }

    private String extractInternalDyeingProcessingRemark(String note) {
        return extractInternalDyeingProcessingNoteValue(note, "备注:");
    }

    private String extractInternalDyeingProcessingSourceKey(String note) {
        return extractBracketedImportSourceKey(note, "历史导入染色加工[", isInternalAccountDyeingProcessingImportNote(note));
    }

    private String extractInternalFinishingProcessingRemark(String note) {
        return extractInternalFinishingProcessingNoteValue(note, "备注:");
    }

    private String extractInternalFinishingProcessingSourceKey(String note) {
        return extractBracketedImportSourceKey(note, "历史导入后整理加工[", isInternalAccountFinishingProcessingImportNote(note));
    }

    private String extractInternalCompositeProcessingRemark(String note) {
        return extractInternalCompositeProcessingNoteValue(note, "备注:");
    }

    private String extractInternalCompositeProcessingSourceKey(String note) {
        return extractBracketedImportSourceKey(note, "历史导入复合加工[", isInternalAccountCompositeProcessingImportNote(note));
    }

    private String extractInternalPaymentOrderNo(String note) {
        return extractInternalPaymentNoteValue(note, "订单号:");
    }

    private String extractInternalPaymentRemark(String note) {
        return extractInternalPaymentNoteValue(note, "备注:");
    }

    private String extractInternalReceiptMethod(String note) {
        return extractInternalReceiptNoteValue(note, "收款方式:");
    }

    private String extractInternalReceiptOrderNo(String note) {
        return extractInternalReceiptNoteValue(note, "订单号:");
    }

    private String extractInternalReceiptRemark(String note) {
        return extractInternalReceiptNoteValue(note, "备注:");
    }

    private String extractInternalAcceptanceBillNo(String note) {
        return extractInternalAcceptanceNoteValue(note, "票号:");
    }

    private String extractInternalAcceptanceIssueBank(String note) {
        return extractInternalAcceptanceNoteValue(note, "出票银行:");
    }

    private String extractInternalAcceptanceRemark(String note) {
        return extractInternalAcceptanceNoteValue(note, "备注:");
    }

    private String extractInternalRawMaterialPurchaseNoteValue(String note, String prefix) {
        if (!isInternalAccountRawMaterialPurchaseImportNote(note)) {
            return "";
        }
        for (String part : note.split("；")) {
            String normalizedPart = normalizeText(part);
            if (normalizedPart.startsWith(prefix)) {
                return normalizeText(normalizedPart.substring(prefix.length()));
            }
        }
        return "";
    }

    private String extractInternalGreigeFabricNoteValue(String note, String prefix) {
        if (!isInternalAccountGreigeFabricImportNote(note)) {
            return "";
        }
        for (String part : note.split("；")) {
            String normalizedPart = normalizeText(part);
            if (normalizedPart.startsWith(prefix)) {
                return normalizeText(normalizedPart.substring(prefix.length()));
            }
        }
        return "";
    }

    private String extractInternalDyeingProcessingNoteValue(String note, String prefix) {
        if (!isInternalAccountDyeingProcessingImportNote(note)) {
            return "";
        }
        for (String part : note.split("；")) {
            String normalizedPart = normalizeText(part);
            if (normalizedPart.startsWith(prefix)) {
                return normalizeText(normalizedPart.substring(prefix.length()));
            }
        }
        return "";
    }

    private String extractInternalFinishingProcessingNoteValue(String note, String prefix) {
        if (!isInternalAccountFinishingProcessingImportNote(note)) {
            return "";
        }
        for (String part : note.split("；")) {
            String normalizedPart = normalizeText(part);
            if (normalizedPart.startsWith(prefix)) {
                return normalizeText(normalizedPart.substring(prefix.length()));
            }
        }
        return "";
    }

    private String extractInternalCompositeProcessingNoteValue(String note, String prefix) {
        if (!isInternalAccountCompositeProcessingImportNote(note)) {
            return "";
        }
        for (String part : note.split("；")) {
            String normalizedPart = normalizeText(part);
            if (normalizedPart.startsWith(prefix)) {
                return normalizeText(normalizedPart.substring(prefix.length()));
            }
        }
        return "";
    }

    private String extractLegacyNoteValue(String note, String prefix) {
        if (!isLegacyImportNote(note)) {
            return "";
        }
        for (String part : note.split("；")) {
            String normalizedPart = normalizeText(part);
            if (normalizedPart.startsWith(prefix)) {
                return normalizeText(normalizedPart.substring(prefix.length()));
            }
        }
        return "";
    }

    private String extractInternalPaymentNoteValue(String note, String prefix) {
        if (!isInternalAccountPaymentImportNote(note)) {
            return "";
        }
        for (String part : note.split("；")) {
            String normalizedPart = normalizeText(part);
            if (normalizedPart.startsWith(prefix)) {
                return normalizeText(normalizedPart.substring(prefix.length()));
            }
        }
        return "";
    }

    private String extractInternalReceiptNoteValue(String note, String prefix) {
        if (!isInternalAccountReceiptImportNote(note)) {
            return "";
        }
        for (String part : note.split("；")) {
            String normalizedPart = normalizeText(part);
            if (normalizedPart.startsWith(prefix)) {
                return normalizeText(normalizedPart.substring(prefix.length()));
            }
        }
        return "";
    }

    private String extractInternalAcceptanceNoteValue(String note, String prefix) {
        if (!isInternalAccountAcceptanceImportNote(note)) {
            return "";
        }
        for (String part : note.split("；")) {
            String normalizedPart = normalizeText(part);
            if (normalizedPart.startsWith(prefix)) {
                return normalizeText(normalizedPart.substring(prefix.length()));
            }
        }
        return "";
    }

    private boolean isInternalAccountRawMaterialPurchaseImportNote(String note) {
        return normalizeText(note).startsWith("历史导入原料采购[");
    }

    private boolean isInternalAccountGreigeFabricImportNote(String note) {
        return normalizeText(note).startsWith("历史导入坯布记录[");
    }

    private boolean isInternalAccountDyeingProcessingImportNote(String note) {
        return normalizeText(note).startsWith("历史导入染色加工[");
    }

    private boolean isInternalAccountFinishingProcessingImportNote(String note) {
        return normalizeText(note).startsWith("历史导入后整理加工[");
    }

    private boolean isInternalAccountCompositeProcessingImportNote(String note) {
        return normalizeText(note).startsWith("历史导入复合加工[");
    }

    private boolean isLegacyImportNote(String note) {
        String normalized = normalizeText(note);
        return normalized.startsWith("历史导入[")
                || normalized.startsWith("历史导入费用[")
                || normalized.startsWith("历史导入付款[");
    }

    private boolean isInternalAccountPaymentImportNote(String note) {
        return normalizeText(note).startsWith("历史导入内账付款[");
    }

    private boolean isInternalAccountReceiptImportNote(String note) {
        return normalizeText(note).startsWith("历史导入内账收款[");
    }

    private boolean isInternalAccountAcceptanceImportNote(String note) {
        return normalizeText(note).startsWith("历史导入内账承兑[");
    }

    private Map<String, SalesTaskAggregate> buildSalesTaskAggregateByOrderNo(List<SalesOrder> visibleOrders) {
        Map<String, SalesTaskAggregate> aggregates = new LinkedHashMap<>();
        Map<String, SalesOrder> visibleOrderByNo = visibleOrders.stream()
                .collect(java.util.stream.Collectors.toMap(
                        SalesOrder::orderNo,
                        order -> order,
                        (left, right) -> left,
                        LinkedHashMap::new));

        for (ProductionTask task : productionTasks.findAll(Sort.by(Sort.Direction.ASC, "taskNo")).stream()
                .map(entity -> entity.toDomain())
                .toList()) {
            if (!visibleOrderByNo.containsKey(task.salesOrderNo())) {
                continue;
            }
            SalesTaskAggregate current = aggregates.getOrDefault(
                    task.salesOrderNo(),
                    new SalesTaskAggregate("", DecimalSupport.zero(), DecimalSupport.zero()));
            String merchandiser = current.merchandiser().isBlank() ? task.merchandiser() : current.merchandiser();
            aggregates.put(
                    task.salesOrderNo(),
                    new SalesTaskAggregate(
                            merchandiser,
                            DecimalSupport.two(current.shortageQty().add(task.shortageQty())),
                            DecimalSupport.two(current.plannedInputQty().add(task.plannedInputQty()))));
        }

        return aggregates;
    }

    private boolean shouldIncludeSalesOrder(AuthenticatedUser currentUser, SalesOrder order) {
        if (currentUser.superAdmin()) {
            return true;
        }
        if (currentUser.hasPermission(SALES_CREATE_PERMISSION)) {
            return order.salesperson().equals(currentUser.displayName());
        }
        return false;
    }

    private String buildSalesItemSummary(SalesOrder order) {
        if (order.items().isEmpty()) {
            return "";
        }
        if (order.items().size() == 1) {
            return formatItemSummary(order.items().get(0));
        }
        return formatItemSummary(order.items().get(0)) + " 等 " + order.items().size() + " 款";
    }

    private SalesOrder.Item findItemByItemCode(SalesOrder order, String itemCode) {
        return order.items().stream()
                .filter(item -> item.colors().stream().anyMatch(color -> color.itemCode().equals(itemCode)))
                .findFirst()
                .orElse(order.items().isEmpty() ? null : order.items().get(0));
    }

    private SalesOrder.Color findColor(SalesOrder.Item item, String itemCode) {
        return item.colors().stream()
                .filter(color -> color.itemCode().equals(itemCode))
                .findFirst()
                .orElse(item.colors().isEmpty() ? null : item.colors().get(0));
    }

    private String formatItemSummary(SalesOrder.Item item) {
        String productName = itemProductName(item);
        if (item.colors().isEmpty()) {
            return productName;
        }
        SalesOrder.Color first = item.colors().get(0);
        String colorName = normalizeText(first.colorName());
        String colorCode = normalizeText(first.colorCode());
        if (colorName.isBlank()) {
            return productName;
        }
        if (colorCode.isBlank()) {
            return productName + " / " + colorName;
        }
        return productName + " / " + colorName + " (" + colorCode + ")";
    }

    private String itemProductName(SalesOrder.Item item) {
        String productName = normalizeText(item.productName());
        return productName.isBlank() ? item.styleNo() : productName;
    }

    private String buildColorDisplay(String colorName, String colorCode) {
        String normalizedColorName = normalizeText(colorName);
        String normalizedColorCode = normalizeText(colorCode);
        if (normalizedColorName.isBlank()) {
            return normalizedColorCode.isBlank() ? "" : normalizedColorCode;
        }
        if (normalizedColorCode.isBlank()) {
            return normalizedColorName;
        }
        return normalizedColorName + "（" + normalizedColorCode + "）";
    }

    private String resolveInboundProductName(
            BatchInbound inbound,
            Map<String, ProductionTask> tasksByNo,
            Map<String, SalesOrder> salesOrdersByNo) {
        ProductionTask task = tasksByNo.get(inbound.taskNo());
        if (task == null) {
            return inbound.itemCode();
        }

        SalesOrder salesOrder = salesOrdersByNo.get(task.salesOrderNo());
        if (salesOrder == null) {
            return task.itemCode();
        }

        SalesOrder.Item item = findItemByItemCode(salesOrder, inbound.itemCode());
        return item == null ? inbound.itemCode() : itemProductName(item);
    }

    private DyeingTaskExportContext loadDyeingTaskExportContext(String taskNo) {
        ProductionTask task = productionTasks.findById(taskNo)
                .map(entity -> entity.toDomain())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PRODUCTION_TASK_NOT_FOUND", "生产任务不存在: " + taskNo));
        SalesOrder salesOrder = requireSalesOrder(task.salesOrderNo());
        SalesOrder.Item item = findItemByItemCode(salesOrder, task.itemCode());
        SalesOrder.Color color = item == null ? null : findColor(item, task.itemCode());
        List<OutsourceProcessReport> dyeingReports = task.processReports().stream()
                .filter(report -> report.processType() == ProcessType.DYEING)
                .toList();
        return new DyeingTaskExportContext(task, salesOrder, item, color, dyeingReports);
    }

    private String normalizeText(String value) {
        return value == null ? "" : value.trim();
    }

    private String normalizeOptionalText(String value) {
        return value == null ? null : value.trim();
    }

    private String latestOutsourceFactory(List<OutsourceProcessReport> reports) {
        for (int index = reports.size() - 1; index >= 0; index--) {
            String outsourceFactory = normalizeText(reports.get(index).outsourceFactory());
            if (!outsourceFactory.isBlank()) {
                return outsourceFactory;
            }
        }
        return "";
    }

    private String latestBatchNo(List<OutsourceProcessReport> reports) {
        for (int index = reports.size() - 1; index >= 0; index--) {
            String batchNo = normalizeText(reports.get(index).batchNo());
            if (!batchNo.isBlank()) {
                return batchNo;
            }
        }
        return "";
    }

    private String internalAccountImportSourceKey(String sheetName, int sourceRowNo) {
        return normalizeText(sheetName) + " 第" + sourceRowNo + "行";
    }

    private String requireMaxLength(String value, int maxLength, String fieldName, int sourceRowNo) {
        String normalized = normalizeText(value);
        if (normalized.length() > maxLength) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_REQUEST",
                    "第 " + sourceRowNo + " 行的" + fieldName + "长度超过 " + maxLength + " 个字符");
        }
        return normalized;
    }

    private String limitText(String value, int maxLength) {
        String normalized = normalizeText(value);
        if (normalized.length() <= maxLength) {
            return normalized;
        }
        if (maxLength <= 3) {
            return normalized.substring(0, maxLength);
        }
        return normalized.substring(0, maxLength - 3) + "...";
    }

    private String extractBracketedImportSourceKey(String note, String prefix, boolean noteMatchesType) {
        if (!noteMatchesType) {
            return "";
        }
        String normalized = normalizeText(note);
        int startIndex = normalized.indexOf(prefix);
        if (startIndex < 0) {
            return "";
        }
        int contentStart = startIndex + prefix.length();
        int endIndex = normalized.indexOf(']', contentStart);
        if (endIndex < 0) {
            return "";
        }
        return normalizeText(normalized.substring(contentStart, endIndex));
    }

    private record DyeingTaskExportContext(
            ProductionTask task,
            SalesOrder salesOrder,
            SalesOrder.Item item,
            SalesOrder.Color color,
            List<OutsourceProcessReport> dyeingReports) {
    }

    private BigDecimal sumOrderedQty(SalesOrder order) {
        return order.items().stream()
                .flatMap(item -> item.colors().stream())
                .map(SalesOrder.Color::orderedQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
    }

    private BigDecimal sumDeliveredQty(SalesOrder order) {
        return order.deliveredQuantities().values().stream()
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
    }

    private boolean shouldIncludeProductionTask(AuthenticatedUser currentUser, ProductionTask task) {
        if (currentUser.superAdmin()) {
            return true;
        }
        if (currentUser.hasPermission(PRODUCTION_REPORT_PERMISSION)) {
            return task.merchandiser().equals(currentUser.displayName());
        }
        return true;
    }

    private boolean shouldIncludeWarehouseRecord(AuthenticatedUser currentUser, String warehouseCode) {
        return currentUser.superAdmin() || currentUser.warehouseCodes().contains(warehouseCode);
    }

    private boolean supportsDeliveryWorkbench(SalesOrder salesOrder) {
        return salesOrder.status() == SalesOrder.Status.CONFIRMED
                || salesOrder.status() == SalesOrder.Status.PARTIALLY_SHIPPED;
    }

    private BigDecimal sumAvailableBatchQty(List<DeliveryWorkbenchBatchLotResponse> availableBatchLots) {
        BigDecimal total = DecimalSupport.zero();
        for (DeliveryWorkbenchBatchLotResponse batchLot : availableBatchLots) {
            total = DecimalSupport.two(total.add(new BigDecimal(batchLot.availableQty())));
        }
        return total;
    }

    private String resolveVoucherLinkAmount(String linkType, String documentNo) {
        return switch (linkType) {
            case "PAYMENT" -> paymentRecords.findById(documentNo)
                    .map(PaymentRecordEntity::toDomain)
                    .map(record -> formatDecimal(record.amount()))
                    .orElse("0.00");
            case "INVOICE_RECEIPT" -> invoiceReceiptRecords.findById(documentNo)
                    .map(InvoiceReceiptRecordEntity::toDomain)
                    .map(record -> formatDecimal(record.amount()))
                    .orElse("0.00");
            default -> "0.00";
        };
    }

    private String resolveInvoiceLinkAmount(String linkType, String documentNo) {
        return switch (linkType) {
            case "RECEIPT" -> receiptRecords.findById(documentNo)
                    .map(ReceiptRecordEntity::toDomain)
                    .map(record -> formatDecimal(record.amount()))
                    .orElse("0.00");
            case "ACCEPTANCE" -> acceptanceRecords.findById(documentNo)
                    .map(AcceptanceRecordEntity::toDomain)
                    .map(record -> formatDecimal(record.amount()))
                    .orElse("0.00");
            default -> "0.00";
        };
    }

    private <T> PageResponse<T> toPageResponse(int page, int size, long total, int totalPages, List<T> items) {
        return new PageResponse<>(items, page, size, total, totalPages);
    }

    private String resolvePendingReworkNo(String batchNo, List<ProductionTask> tasks, Set<String> settledReworkNos) {
        return tasks.stream()
                .flatMap(task -> task.processReports().stream()
                        .filter(report -> batchNo.equals(report.batchNo()))
                        .flatMap(report -> task.processReworks().stream()
                                .filter(rework -> rework.reportNo().equals(report.reportNo()))))
                .sorted(Comparator.comparing(ProcessReworkRecord::initiatedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(ProcessReworkRecord::reworkNo)
                .findFirst()
                .orElse("");
    }

    private String resolveBatchOutsourceFactory(String batchNo, List<ProductionTask> tasks) {
        return tasks.stream()
                .flatMap(task -> task.processReports().stream()
                        .filter(report -> batchNo.equals(report.batchNo())))
                .sorted(Comparator.comparing(OutsourceProcessReport::reportedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(OutsourceProcessReport::outsourceFactory)
                .map(this::normalizeOptionalText)
                .filter(value -> !value.isBlank())
                .findFirst()
                .orElse("");
    }

    private String resolveBatchProcessType(String batchNo, List<ProductionTask> tasks) {
        return tasks.stream()
                .flatMap(task -> task.processReports().stream()
                        .filter(report -> batchNo.equals(report.batchNo())))
                .sorted(Comparator.comparing(OutsourceProcessReport::reportedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(OutsourceProcessReport::processType)
                .map(type -> type == null ? "" : type.name())
                .filter(value -> !value.isBlank())
                .findFirst()
                .orElse("");
    }

    private String resolvePendingReworkReturnedAt(String batchNo, List<ProductionTask> tasks, Set<String> settledReworkNos) {
        return tasks.stream()
                .flatMap(task -> task.processReports().stream()
                        .filter(report -> batchNo.equals(report.batchNo()))
                        .flatMap(report -> task.processReworks().stream()
                                .filter(rework -> rework.reportNo().equals(report.reportNo()))
                                .filter(rework -> rework.status() == ProcessReworkRecord.Status.RETURNED)))
                .sorted(Comparator.comparing(ProcessReworkRecord::returnedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(ProcessReworkRecord::returnedAt)
                .filter(java.util.Objects::nonNull)
                .map(LocalDateTime::toString)
                .findFirst()
                .orElse("");
    }

    private String resolvePendingReworkSettlementStatus(String batchNo, List<ProductionTask> tasks, Set<String> settledReworkNos) {
        return tasks.stream()
                .flatMap(task -> task.processReports().stream()
                        .filter(report -> batchNo.equals(report.batchNo()))
                        .flatMap(report -> task.processReworks().stream()
                                .filter(rework -> rework.reportNo().equals(report.reportNo()))))
                .sorted(Comparator.comparing(ProcessReworkRecord::returnedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(rework -> settledReworkNos.contains(rework.reworkNo())
                        ? "SETTLED"
                        : (rework.status() == ProcessReworkRecord.Status.IN_PROGRESS ? "IN_PROGRESS" : "PENDING"))
                .findFirst()
                .orElse("NONE");
    }

    private String resolveBatchOrderNo(String itemCode, List<SalesOrder> salesOrders) {
        List<String> matchedOrderNos = salesOrders.stream()
                .filter(this::supportsDeliveryWorkbench)
                .filter(order -> order.items().stream().flatMap(item -> item.colors().stream()).anyMatch(color -> itemCode.equals(color.itemCode())))
                .map(SalesOrder::orderNo)
                .distinct()
                .toList();
        return matchedOrderNos.size() == 1 ? matchedOrderNos.get(0) : "";
    }

    private String resolveBatchInboundAt(String batchNo) {
        return batchInbounds.findAll().stream()
                .map(BatchInboundEntity::toDomain)
                .filter(inbound -> batchNo.equals(inbound.batchNo()))
                .map(BatchInbound::inboundDate)
                .filter(java.util.Objects::nonNull)
                .max(LocalDate::compareTo)
                .map(LocalDate::toString)
                .orElse("");
    }

    private BigDecimal sumVisibleBatchQty(Collection<String> warehouseCodes) {
        BigDecimal total = DecimalSupport.zero();
        for (BatchLot batchLot : batchLots.findAll().stream()
                .map(entity -> entity.toDomain())
                .toList()) {
            if (warehouseCodes != null && !warehouseCodes.contains(batchLot.warehouseCode())) {
                continue;
            }
            total = DecimalSupport.two(total.add(DecimalSupport.two(stockLedgerEntries.sumQtyByBatchNo(batchLot.batchNo()))));
        }
        return total;
    }

    private TaskProcessSummary summarizeTaskProcess(ProductionTask task) {
        BigDecimal outputQty = DecimalSupport.zero();
        BigDecimal processingFee = DecimalSupport.zero();
        for (OutsourceProcessReport report : task.processReports()) {
            outputQty = DecimalSupport.two(outputQty.add(report.outputQty()));
            processingFee = DecimalSupport.two(processingFee.add(report.processingFee()));
        }
        return new TaskProcessSummary(outputQty, processingFee);
    }

    private BigDecimal sumTaskReportedOutputQty(ProductionTask task) {
        return task.processReports().stream()
                .map(OutsourceProcessReport::outputQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
    }

    private BigDecimal sumTaskProcessingFee(ProductionTask task) {
        return task.processReports().stream()
                .map(OutsourceProcessReport::processingFee)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
    }

    private BigDecimal sumTaskReportedInputQty(ProductionTask task) {
        return task.processReports().stream()
                .map(OutsourceProcessReport::inputQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
    }

    private String resolveMainStageStatus(int reportCount, boolean hasLaterStageReports, ProductionTask.Status taskStatus) {
        if (reportCount == 0) {
            return "PENDING";
        }
        if (hasLaterStageReports || taskStatus == ProductionTask.Status.COMPLETED) {
            return "COMPLETED";
        }
        return "IN_PROGRESS";
    }

    private String resolveFinalStageStatus(int reportCount, ProductionTask.Status taskStatus) {
        if (reportCount == 0) {
            return "PENDING";
        }
        return taskStatus == ProductionTask.Status.COMPLETED ? "COMPLETED" : "IN_PROGRESS";
    }

    private String stageLabel(ProcessType processType) {
        return switch (processType) {
            case RAW_MATERIAL_PREP -> "前处理";
            case DYEING -> "染色";
            case FINISHING -> "后整理";
        };
    }

    private String stageLabel(FinishingSubProcess finishingSubProcess) {
        return switch (finishingSubProcess) {
            case BRUSHING -> "磨毛";
            case FLEECING -> "摇粒";
            case LAMINATING -> "复合";
            case OTHER -> "其他";
        };
    }

    private BigDecimal sumExpenseVoucherAmount(List<APVoucher> vouchers) {
        return vouchers.stream()
                .map(APVoucher::amount)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
    }

    private BigDecimal sumPaymentAmount(List<PaymentRecord> records) {
        return records.stream()
                .map(PaymentRecord::amount)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
    }

    private BigDecimal sumReceiptAmount(List<ReceiptRecord> records) {
        return records.stream()
                .map(ReceiptRecord::amount)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
    }

    private BigDecimal sumInvoiceReceiptAmount(List<FinanceInvoiceReceiptResponse> records) {
        return records.stream()
                .map(FinanceInvoiceReceiptResponse::amount)
                .map(this::parseFormattedDecimal)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
    }

    private BigDecimal sumInvoiceAmount(List<InvoiceRecord> records) {
        return records.stream()
                .map(InvoiceRecord::amount)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
    }

    private BigDecimal sumAcceptanceAmount(List<AcceptanceRecord> records) {
        return records.stream()
                .map(AcceptanceRecord::amount)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
    }

    private BigDecimal parseFormattedDecimal(String value) {
        if (value == null || value.trim().isEmpty()) {
            return DecimalSupport.zero();
        }
        return DecimalSupport.two(new BigDecimal(value.trim()));
    }

    private boolean inPeriod(LocalDate date, String period) {
        return period.equals(String.valueOf(date.getYear()));
    }

    private boolean inPeriod(LocalDateTime dateTime, String period) {
        return dateTime != null && period.equals(String.valueOf(dateTime.getYear()));
    }

    private String resolvePeriod(String period) {
        return period == null || period.isBlank()
                ? String.valueOf(LocalDate.now().getYear())
                : period.trim();
    }

    private String formatDecimal(BigDecimal value) {
        return DecimalSupport.two(value).toPlainString();
    }

    private PendingReworkFinanceSummary summarizePendingReworkFinance(
            String period,
            List<ReworkSettlementRecord> reworkSettlements) {
        int pendingReworkCount = 0;
        BigDecimal pendingReworkProcessingFee = DecimalSupport.zero();
        Set<String> settledReworkNos = facade.listReworkSettlementRecords().stream()
                .map(ReworkSettlementRecord::reworkNo)
                .collect(java.util.stream.Collectors.toSet());
        for (ProductionTask task : facade.listProductionTasks()) {
            for (ProcessReworkRecord rework : task.processReworks()) {
                if (!inPeriod(rework.initiatedAt(), period) || settledReworkNos.contains(rework.reworkNo())) {
                    continue;
                }
                OutsourceProcessReport report = task.processReports().stream()
                        .filter(candidate -> candidate.reportNo().equals(rework.reportNo()))
                        .findFirst()
                        .orElse(null);
                if (report == null || report.outputQty().compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }
                BigDecimal proportionalFee = DecimalSupport.two(
                        report.processingFee()
                                .multiply(rework.reworkQty())
                                .divide(report.outputQty(), 2, java.math.RoundingMode.HALF_UP));
                pendingReworkCount += 1;
                pendingReworkProcessingFee = DecimalSupport.two(pendingReworkProcessingFee.add(proportionalFee));
            }
        }
        return new PendingReworkFinanceSummary(pendingReworkCount, pendingReworkProcessingFee);
    }

    private ReworkSettlementResponse toReworkSettlementResponse(ReworkSettlementRecord record) {
        return new ReworkSettlementResponse(
                record.settlementNo(),
                record.reworkNo(),
                record.taskNo(),
                record.reportNo(),
                record.processType().name(),
                record.finishingSubProcess() == null ? "" : record.finishingSubProcess().name(),
                record.outsourceFactory(),
                record.batchNo(),
                formatDecimal(record.reworkQty()),
                formatDecimal(record.processingFee()),
                record.settlementDate().toString(),
                record.settledBy(),
                record.note());
    }

    private List<PendingReworkCandidateResponse> buildPendingReworkCandidates(String period) {
        LocalDate startDate = LocalDate.parse(resolvePeriod(period) + "-01-01");
        LocalDate endDate = LocalDate.parse(resolvePeriod(period) + "-12-31");
        return financePendingReworkCandidates
                .findAllByInitiatedAtGreaterThanEqualAndInitiatedAtLessThanOrderByInitiatedAtDescReworkNoDesc(
                        startDate.atStartOfDay(),
                        endDate.plusDays(1L).atStartOfDay())
                .stream()
                .map(this::toPendingReworkCandidateResponse)
                .toList();
    }

    private PendingReworkCandidateResponse toPendingReworkCandidateResponse(
            FinancePendingReworkCandidateEntity candidate) {
        return new PendingReworkCandidateResponse(
                candidate.getReworkNo(),
                candidate.getTaskNo(),
                candidate.getReportNo(),
                candidate.getProcessType(),
                candidate.getFinishingSubProcess() == null ? "" : candidate.getFinishingSubProcess(),
                candidate.getOutsourceFactory(),
                candidate.getBatchNo(),
                formatDecimal(candidate.getReworkQty()),
                formatDecimal(candidate.getProcessingFee()),
                candidate.getInitiatedAt() == null ? "" : candidate.getInitiatedAt().toString(),
                candidate.getNote());
    }

    private String formatCompositeUnitPrice(BigDecimal value) {
        if (value == null) {
            return DecimalSupport.three(BigDecimal.ZERO).toPlainString();
        }
        return DecimalSupport.three(value).toPlainString();
    }

    private String formatFinishingUnitPrice(BigDecimal value) {
        if (value == null) {
            return BigDecimal.ZERO.toPlainString();
        }
        BigDecimal normalized = value.stripTrailingZeros();
        if (normalized.scale() < 0) {
            normalized = normalized.setScale(0);
        }
        return normalized.toPlainString();
    }

    private String formatOptionalDecimal(BigDecimal value) {
        if (value == null) {
            return "";
        }
        return value.compareTo(BigDecimal.ZERO) > 0 ? formatDecimal(value) : "";
    }

    private boolean hasPositiveAmount(String value) {
        return new BigDecimal(value).compareTo(BigDecimal.ZERO) > 0;
    }

    private ProductionAssignmentDemandResponse toProductionAssignmentDemandResponse(ProductionDemand demand) {
        return new ProductionAssignmentDemandResponse(
                demand.demandNo(),
                demand.salesOrderNo(),
                demand.itemCode(),
                demand.warehouseCode(),
                formatDecimal(demand.orderedQty()),
                formatDecimal(demand.inventoryQty()),
                formatDecimal(demand.shortageQty()));
    }

    private LossReviewRowResponse toLossReviewRowResponse(LossReview review) {
        return new LossReviewRowResponse(
                review.reviewNo(),
                review.salesOrderNo(),
                review.reviewedBy(),
                formatDecimal(review.lossRate()),
                formatDecimal(review.totalShortageQty()),
                review.note(),
                review.reviewedAt() == null ? null : review.reviewedAt().toString());
    }

    public record OpeningBatchRequest(
            @NotBlank String itemCode,
            @NotBlank String warehouseCode,
            @NotBlank String batchNo,
            @NotNull @DecimalMin("0.01") BigDecimal quantity,
            @NotNull @DecimalMin("0.01") BigDecimal unitCost) {
    }

    public record CreateSalesOrderRequest(
            String orderNo,
            LocalDate orderDate,
            @NotBlank String customerCode,
            @NotBlank String salesperson,
            LocalDate deliveryDueDate,
            @DecimalMin("0.01") BigDecimal orderWeightKg,
            @DecimalMin("0.01") BigDecimal orderAmount,
            String remark,
            @NotEmpty List<@Valid SalesOrderItemRequest> items) {
    }

    public record SalesOrderItemRequest(
            @NotBlank String styleNo,
            String fabricType,
            String yarnSpec,
            String process,
            String productName,
            @NotEmpty List<@Valid SalesOrderColorRequest> colors) {
    }

    public record SalesOrderColorRequest(
            @NotBlank String itemCode,
            String colorName,
            String colorCode,
            @NotNull @DecimalMin("0.01") BigDecimal orderedQty,
            @NotNull @DecimalMin("0.01") BigDecimal unitPrice) {
    }

    public record SalesOrderImportResponse(
            int importedOrders,
            int importedLines,
            List<SalesOrderImportOrderResponse> orders) {
    }

    public record SalesOrderImportOrderResponse(
            String orderNo,
            String customerCode,
            int lineCount) {
    }

    public record InvoiceReceiptImportResponse(
            int totalRows,
            int importedReceipts,
            int skippedRows,
            List<InvoiceReceiptImportRowResponse> receipts) {
    }

    public record InvoiceReceiptImportRowResponse(
            String receiptNo,
            String vendorName,
            String relatedVoucherNo,
            String receiptDate,
            String amount,
            String note,
            int sourceRowNo) {
    }

    public record InternalAccountPaymentImportResponse(
            int totalRows,
            int importedPayments,
            int skippedRows,
            List<InternalAccountPaymentImportRowResponse> payments) {
    }

    public record InternalAccountRawMaterialPurchaseImportResponse(
            int totalRows,
            int importedPurchases,
            int skippedRows,
            List<InternalAccountRawMaterialPurchaseImportRowResponse> purchases) {
    }

    public record InternalAccountGreigeFabricImportResponse(
            int totalRows,
            int importedRecords,
            int skippedRows,
            List<InternalAccountGreigeFabricImportRowResponse> records) {
    }

    public record InternalAccountDyeingProcessingImportResponse(
            int totalRows,
            int importedRecords,
            int skippedRows,
            List<InternalAccountDyeingProcessingImportRowResponse> records) {
    }

    public record InternalAccountFinishingProcessingImportResponse(
            int totalRows,
            int importedRecords,
            int skippedRows,
            List<InternalAccountFinishingProcessingImportRowResponse> records) {
    }

    public record InternalAccountCompositeProcessingImportResponse(
            int totalRows,
            int importedRecords,
            int skippedRows,
            List<InternalAccountCompositeProcessingImportRowResponse> records) {
    }

    public record InternalAccountPaymentImportRowResponse(
            String paymentNo,
            String vendorName,
            String relatedVoucherNo,
            String paymentDate,
            String amount,
            String note,
            int sourceRowNo) {
    }

    public record InternalAccountRawMaterialPurchaseImportRowResponse(
            String purchaseNo,
            String purchaseDate,
            String supplierName,
            String specification,
            String quantityPieces,
            String weightKg,
            String unitPrice,
            String amount,
            String orderNo,
            String note,
            int sourceRowNo) {
    }

    public record InternalAccountGreigeFabricImportRowResponse(
            String recordNo,
            String recordDate,
            String vendorName,
            String specification,
            String packageCount,
            String weightKg,
            String unitPrice,
            String amount,
            String orderNo,
            String note,
            int sourceRowNo) {
    }

    public record InternalAccountDyeingProcessingImportRowResponse(
            String recordNo,
            String recordDate,
            String vendorName,
            String fabricName,
            String colorWithStyleNo,
            String packageCount,
            String weightKg,
            String unitPrice,
            String amount,
            String orderNo,
            String note,
            int sourceRowNo) {
    }

    public record InternalAccountFinishingProcessingImportRowResponse(
            String recordNo,
            String recordDate,
            String vendorName,
            String specification,
            String colorComposition,
            String quantityPieces,
            String weightKg,
            String unitPrice,
            String amount,
            String orderNo,
            String note,
            int sourceRowNo) {
    }

    public record InternalAccountCompositeProcessingImportRowResponse(
            String recordNo,
            String recordDate,
            String vendorName,
            String specification,
            String compositeMethod,
            String quantity,
            String unit,
            String unitPrice,
            String amount,
            String orderNo,
            String note,
            int sourceRowNo) {
    }

    public record InternalAccountReceiptImportResponse(
            int totalRows,
            int importedReceipts,
            int skippedRows,
            List<InternalAccountReceiptImportRowResponse> receipts) {
    }

    public record InternalAccountReceiptImportRowResponse(
            String receiptNo,
            String customerCode,
            String relatedInvoiceNo,
            String receiptDate,
            String amount,
            String note,
            int sourceRowNo) {
    }

    public record InternalAccountAcceptanceImportResponse(
            int totalRows,
            int importedAcceptances,
            int skippedRows,
            List<InternalAccountAcceptanceImportRowResponse> acceptances) {
    }

    public record InternalAccountAcceptanceImportRowResponse(
            String acceptanceNo,
            String customerCode,
            String relatedInvoiceNo,
            String acceptanceDate,
            String dueDate,
            String amount,
            String note,
            int sourceRowNo) {
    }

    public record LegacyPaymentClearanceImportResponse(
            int totalRows,
            int importedVouchers,
            int importedPayments,
            int importedReceipts,
            int skippedRows,
            List<LegacyPaymentClearanceImportRowResponse> rows) {
    }

    public record LegacyPaymentClearanceImportRowResponse(
            int sourceRowNo,
            String voucherNo,
            String paymentNo,
            String receiptNo,
            String vendorName,
            String category,
            String paymentDate,
            String amount) {
    }

    public record CreatePlanningConfirmationRequest(
            @NotBlank String note) {
    }

    public record CreateLossReviewRequest(
            @NotNull @DecimalMin("0.00") BigDecimal lossRate,
            @NotBlank String note) {
    }

    public record CreateProductionAssignmentRequest(
            @NotNull @DecimalMin("0.00") BigDecimal lossRate,
            String lossReviewNo,
            @NotBlank String instructionSheetNo,
            @NotBlank String embryoDetailNo,
            @NotBlank String merchandiser,
            @NotBlank String note) {
    }

    public record ProcessReportRequest(
            @NotNull ProcessType processType,
            FinishingSubProcess finishingSubProcess,
            @NotBlank String outsourceFactory,
            @NotBlank String batchNo,
            @NotNull @DecimalMin("0.01") BigDecimal inputQty,
            @JsonAlias("completedQty") @NotNull @DecimalMin("0.01") BigDecimal outputQty,
            @NotNull @DecimalMin("0.00") BigDecimal processingFee,
            @NotBlank String note) {
    }

    public record UpdateProcessReportReconciliationStatusRequest(
            @NotNull ReconciliationStatus reconciliationStatus) {
    }

    public record ApproveExpenseRequest(
            @NotNull ExpenseCategory category,
            @NotBlank String vendorName,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            @NotBlank String note) {
    }

    public record CreatePaymentRequest(
            String paymentNo,
            @NotBlank String vendorName,
            @NotBlank String relatedVoucherNo,
            @NotNull LocalDate paymentDate,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            @NotBlank String note) {
    }

    public record CreateInvoiceReceiptRequest(
            String receiptNo,
            @NotBlank String vendorName,
            @NotBlank String relatedVoucherNo,
            @NotNull LocalDate receiptDate,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            @NotBlank String note) {
    }

    public record CreateReceiptRequest(
            String receiptNo,
            @NotBlank String customerCode,
            @NotBlank String relatedInvoiceNo,
            @NotNull LocalDate receiptDate,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            @NotBlank String note) {
    }

    public record CreateInvoiceRequest(
            String invoiceNo,
            @NotBlank String salesOrderNo,
            @NotBlank String customerCode,
            @NotNull LocalDate invoiceDate,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            @NotBlank String note) {
    }

    public record CreateAcceptanceRequest(
            String acceptanceNo,
            @NotBlank String customerCode,
            @NotBlank String relatedInvoiceNo,
            @NotNull LocalDate acceptanceDate,
            @NotNull LocalDate dueDate,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            @NotBlank String note) {
    }

    public record CreateReworkSettlementRequest(
            String settlementNo,
            @NotBlank String reworkNo,
            @NotNull LocalDate settlementDate,
            @NotBlank String note) {
    }

    public record CreateQualityInspectionRequest(
            @NotBlank String warehouseCode,
            @NotNull @DecimalMin("0.01") BigDecimal receivedQty,
            @NotNull @DecimalMin("0.00") BigDecimal passedQty,
            @NotNull @DecimalMin("0.00") BigDecimal failedQty) {
    }

    public record CreateInboundFromQualityInspectionRequest(
            @NotBlank String batchNo,
            @NotNull @DecimalMin("0.01") BigDecimal unitCost) {
    }

    public record ReceiveInboundRequest(
            @NotBlank String warehouseCode,
            @NotBlank String batchNo,
            @NotNull @DecimalMin("0.01") BigDecimal receivedQty,
            @NotNull @DecimalMin("0.00") BigDecimal passedQty,
            @NotNull @DecimalMin("0.00") BigDecimal failedQty,
            @NotNull @DecimalMin("0.01") BigDecimal unitCost) {
    }

    public record CreateDeliveryOrderRequest(
            String requestNo,
            String deliveryNo,
            @JsonAlias("salesOrderNo") @NotBlank String orderNo,
            @NotBlank String itemCode,
            @NotEmpty List<@Valid DeliveryAllocationRequest> allocations) {
    }

    public record CreateDeliveryOrderBatchRequest(
            String requestNo,
            @JsonAlias("salesOrderNo") @NotBlank String orderNo,
            @NotEmpty List<@Valid CreateDeliveryOrderBatchLineRequest> lines) {
    }

    public record CreateDeliveryOrderBatchLineRequest(
            String deliveryNo,
            @NotBlank String itemCode,
            @NotEmpty List<@Valid DeliveryAllocationRequest> allocations) {
    }

    public record DeliveryAllocationRequest(
            @NotBlank String batchNo,
            @NotNull @DecimalMin("0.01") BigDecimal quantity) {
    }

    public record DashboardSummaryResponse(
            int salesOrders,
            int productionTasks,
            int journalEntries,
            int batchLots,
            BigDecimal availableQty,
            List<DashboardTodoItemResponse> todoItems,
            List<DashboardWorkflowStageResponse> workflowStages) {
    }

    public record DashboardTodoItemResponse(
            String label,
            String value,
            String route) {
    }

    public record DashboardWorkflowStageResponse(
            String stage,
            String status,
            String summary) {
    }

    public record SalesOrderResponse(
            String orderNo,
            String orderDate,
            String customerCode,
            String customerName,
            String salesperson,
            String deliveryDueDate,
            String actualDeliveryDate,
            String orderWeightKg,
            String orderAmount,
            String remark,
            SalesOrder.Status status,
            List<SalesOrder.Item> items) {
    }

    public record PlanningConfirmationResponse(
            String orderNo,
            String status,
            String plannedBy,
            String note,
            String plannedAt,
            String shortageQty,
            List<ProductionAssignmentDemandResponse> demands) {
    }

    public record SalesWorkbenchResponse(
            SalesWorkbenchSummaryResponse summary,
            List<SalesWorkbenchOrderResponse> orders) {
    }

    public record ProductionAssignmentWorkbenchResponse(
            ProductionAssignmentWorkbenchSummaryResponse summary,
            List<ProductionAssignmentPendingOrderResponse> pendingOrders,
            List<ProductionAssignmentRowResponse> issuedAssignments) {
    }

    public record SalesWorkbenchSummaryResponse(
            int totalOrders,
            int confirmedOrders,
            int pendingConfirmationOrders,
            String totalShortageQty) {
    }

    public record ProductionAssignmentWorkbenchSummaryResponse(
            int pendingOrders,
            int pendingLossReviews,
            int readyToIssueOrders,
            int issuedAssignments,
            String totalShortageQty) {
    }

    public record SalesWorkbenchOrderResponse(
            String orderNo,
            String orderDate,
            String customerCode,
            String customerName,
            String salesperson,
            String deliveryDueDate,
            String actualDeliveryDate,
            String orderWeightKg,
            String orderAmount,
            String remark,
            String itemSummary,
            int lineCount,
            String totalOrderedQty,
            String totalDeliveredQty,
            String merchandiser,
            String shortageQty,
            String plannedInputQty,
            String status) {
    }

    public record ProductionAssignmentPendingOrderResponse(
            String orderNo,
            String orderDate,
            String customerCode,
            String customerName,
            String salesperson,
            String deliveryDueDate,
            String remark,
            String itemSummary,
            String totalOrderedQty,
            String totalDeliveredQty,
            String shortageQty,
            String plannedBy,
            String planningNote,
            String plannedAt,
            LossReviewRowResponse latestLossReview,
            List<ProductionAssignmentDemandResponse> demands) {
    }

    public record LossReviewCreateResponse(
            String reviewNo,
            String salesOrderNo,
            String reviewedBy,
            String lossRate,
            String totalShortageQty,
            String note,
            String reviewedAt,
            List<ProductionAssignmentDemandResponse> demands) {
    }

    public record ProductionAssignmentIssueResponse(
            String assignmentNo,
            String salesOrderNo,
            String lossReviewNo,
            String instructionSheetNo,
            String embryoDetailNo,
            String issuedBy,
            String merchandiser,
            String lossRate,
            String totalShortageQty,
            String totalPlannedInputQty,
            String note,
            String issuedAt,
            List<ProductionAssignmentDemandResponse> demands,
            List<ProductionTaskResponse> tasks) {
    }

    public record ProductionAssignmentRowResponse(
            String assignmentNo,
            String salesOrderNo,
            String lossReviewNo,
            String instructionSheetNo,
            String embryoDetailNo,
            List<ProductionAssignmentWorkbenchTaskResponse> tasks,
            String taskNo,
            String taskStatus,
            String issuedBy,
            String merchandiser,
            String lossRate,
            String totalShortageQty,
            String totalPlannedInputQty,
            String note,
            String issuedAt) {
    }

    public record ProductionAssignmentWorkbenchTaskResponse(
            String taskNo,
            String taskStatus,
            String itemCode,
            String merchandiser,
            String plannedInputQty,
            String totalInputQty,
            String totalOutputQty) {
    }

    public record LossReviewRowResponse(
            String reviewNo,
            String salesOrderNo,
            String reviewedBy,
            String lossRate,
            String totalShortageQty,
            String note,
            String reviewedAt) {
    }

    public record ProductionAssignmentDemandResponse(
            String demandNo,
            String salesOrderNo,
            String itemCode,
            String warehouseCode,
            String orderedQty,
            String inventoryQty,
            String shortageQty) {
    }

    public record ProductionTaskResponse(
            String taskNo,
            String salesOrderNo,
            String itemCode,
            String merchandiser,
            BigDecimal shortageQty,
            BigDecimal lossRate,
            BigDecimal plannedInputQty,
            com.textile.erp.domain.ProductionTask.Status status) {
    }

    public record DeliveryWorkbenchResponse(
            DeliveryWorkbenchSummaryResponse summary,
            List<DeliveryWorkbenchPlanningOrderResponse> planningOrders,
            List<DeliveryWorkbenchProductionTaskResponse> productionTasks,
            List<DeliveryWorkbenchPendingOrderResponse> pendingOrders,
            List<DeliveryWorkbenchBatchLotResponse> availableBatchLots,
            List<DeliveryWorkbenchDeliveryOrderResponse> deliveryOrders) {
    }

    public record InventoryWorkbenchResponse(
            InventoryWorkbenchSummaryResponse summary,
            List<InventoryWorkbenchPendingTaskResponse> pendingTasks,
            List<InventoryWorkbenchQualityCheckResponse> pendingQualityChecks,
            List<InventoryWorkbenchInboundResponse> inbounds) {
    }

    public record ProductionWorkbenchResponse(
            ProductionWorkbenchSummaryResponse summary,
            List<ProductionWorkbenchTaskResponse> tasks) {
    }

    public record FinanceWorkbenchResponse(
            FinanceWorkbenchSummaryResponse summary,
            InternalAccountSummaryResponse internalAccountSummary,
            List<FinancePartnerShareResponse> partnerShares,
            List<FinanceExpenseVoucherResponse> expenseVouchers,
            List<FinancePaymentResponse> payments,
            List<FinanceRawMaterialPurchaseResponse> rawMaterialPurchases,
            List<FinanceGreigeFabricResponse> greigeFabrics,
            List<FinanceDyeingProcessingResponse> dyeingProcessings,
            List<FinanceFinishingProcessingResponse> finishingProcessings,
            List<FinanceCompositeProcessingResponse> compositeProcessings,
            List<FinanceInvoiceReceiptResponse> invoiceReceipts,
            List<FinanceReceiptResponse> receipts,
            List<FinanceInvoiceResponse> invoices,
            List<FinanceAcceptanceResponse> acceptances,
            List<OrderProfitRowResponse> orderProfitRows,
            List<ReworkSettlementResponse> reworkSettlements,
            List<PendingReworkCandidateResponse> pendingReworkCandidates) {
    }

    public record ProductionWorkbenchSummaryResponse(
            int activeTasks,
            String plannedInputQty,
            String reportedInputQty,
            String reportedOutputQty,
            String totalProcessingFee) {
    }

    public record FinanceWorkbenchSummaryResponse(
            String approvedExpenseAmount,
            String paidAmount,
            String receivedAmount,
            String issuedInvoiceAmount,
            String acceptanceAmount,
            String outstandingPayableAmount,
            String outstandingReceivableAmount,
            int pendingReworkCount,
            String pendingReworkProcessingFee,
            int settledReworkCount,
            String settledReworkProcessingFee) {
    }

    public record InternalAccountSummaryResponse(
            String period,
            String totalRevenue,
            String totalCost,
            String totalExpense,
            String netProfit) {
    }

    public record FinancePartnerShareResponse(
            String partnerName,
            String amount) {
    }

    public record FinanceExpenseVoucherResponse(
            String voucherNo,
            String taskNo,
            String category,
            String vendorName,
            String accountingDate,
            String amount,
            String note) {
    }

    public record FinancePaymentResponse(
            String paymentNo,
            String vendorName,
            String relatedVoucherNo,
            String paymentDate,
            String amount,
            String note) {
    }

    public record FinanceRawMaterialPurchaseResponse(
            String purchaseNo,
            String purchaseDate,
            String supplierName,
            String specification,
            String quantityPieces,
            String weightKg,
            String unitPrice,
            String amount,
            String orderNo,
            String note) {
    }

    public record FinanceGreigeFabricResponse(
            String recordNo,
            String recordDate,
            String vendorName,
            String specification,
            String packageCount,
            String weightKg,
            String unitPrice,
            String amount,
            String orderNo,
            String note) {
    }

    public record FinanceDyeingProcessingResponse(
            String recordNo,
            String recordDate,
            String vendorName,
            String fabricName,
            String colorWithStyleNo,
            String packageCount,
            String weightKg,
            String unitPrice,
            String amount,
            String orderNo,
            String note) {
    }

    public record FinanceFinishingProcessingResponse(
            String recordDate,
            String vendorName,
            String specification,
            String colorComposition,
            String quantityPieces,
            String weightKg,
            String unitPrice,
            String amount,
            String orderNo,
            String note) {
    }

    public record FinanceCompositeProcessingResponse(
            String recordDate,
            String vendorName,
            String specification,
            String compositeMethod,
            String quantity,
            String unit,
            String unitPrice,
            String amount,
            String orderNo,
            String note) {
    }

    public record FinanceInvoiceReceiptResponse(
            String receiptNo,
            String vendorName,
            String relatedVoucherNo,
            String receiptDate,
            String amount,
            String note) {
    }

    public record FinanceReceiptResponse(
            String receiptNo,
            String customerCode,
            String customerName,
            String relatedInvoiceNo,
            String receiptDate,
            String amount,
            String note) {
    }

    public record FinanceInvoiceResponse(
            String invoiceNo,
            String salesOrderNo,
            String customerCode,
            String customerName,
            String invoiceDate,
            String amount,
            String note) {
    }

    public record FinanceAcceptanceResponse(
            String acceptanceNo,
            String customerCode,
            String customerName,
            String relatedInvoiceNo,
            String acceptanceDate,
            String dueDate,
            String amount,
            String note) {
    }

    public record FinanceVoucherLinkResponse(
            String linkType,
            String documentNo,
            String relatedVoucherNo,
            String linkDate,
            String amount) {
    }

    public record FinanceInvoiceLinkResponse(
            String linkType,
            String documentNo,
            String relatedInvoiceNo,
            String linkDate,
            String amount) {
    }

    public record OrderProfitRowResponse(
            String orderNo,
            String customerCode,
            String customerName,
            String revenue,
            String cost,
            String expense,
            String receiptAmount,
            String acceptanceAmount,
            String outstandingReceivable,
            String netProfit,
            String rawMaterialCost,
            String greigeFabricCost,
            String dyeingCost,
            String finishingCost,
            String compositeCost,
            String expenseVendors,
            String expenseSummary) {
    }

    public record ReworkSettlementResponse(
            String settlementNo,
            String reworkNo,
            String taskNo,
            String reportNo,
            String processType,
            String finishingSubProcess,
            String outsourceFactory,
            String batchNo,
            String reworkQty,
            String processingFee,
            String settlementDate,
            String settledBy,
            String note) {
    }

    public record PendingReworkCandidateResponse(
            String reworkNo,
            String taskNo,
            String reportNo,
            String processType,
            String finishingSubProcess,
            String outsourceFactory,
            String batchNo,
            String reworkQty,
            String processingFee,
            String initiatedAt,
            String note) {
    }

    private record SalesTaskAggregate(
            String merchandiser,
            BigDecimal shortageQty,
            BigDecimal plannedInputQty) {
    }

    private static final class ColorInventoryPrintAccumulator {

        private final String productName;
        private final String colorDisplay;
        private final Set<String> itemCodes = new LinkedHashSet<>();
        private BigDecimal orderedQty = DecimalSupport.zero();
        private BigDecimal inventoryQty = DecimalSupport.zero();
        private BigDecimal shortageQty = DecimalSupport.zero();
        private BigDecimal plannedInputQty = DecimalSupport.zero();

        private ColorInventoryPrintAccumulator(String productName, String colorDisplay) {
            this.productName = productName;
            this.colorDisplay = colorDisplay;
        }

        private void addItemCode(String itemCode) {
            itemCodes.add(itemCode);
        }

        private void addOrderedQty(BigDecimal value) {
            orderedQty = DecimalSupport.two(orderedQty.add(DecimalSupport.two(value)));
        }

        private void addInventoryQty(BigDecimal value) {
            inventoryQty = DecimalSupport.two(inventoryQty.add(DecimalSupport.two(value)));
        }

        private void addShortageQty(BigDecimal value) {
            shortageQty = DecimalSupport.two(shortageQty.add(DecimalSupport.two(value)));
        }

        private void addPlannedInputQty(BigDecimal value) {
            plannedInputQty = DecimalSupport.two(plannedInputQty.add(DecimalSupport.two(value)));
        }

        private String productName() {
            return productName;
        }

        private String colorDisplay() {
            return colorDisplay;
        }

        private String itemCodes() {
            return String.join("、", itemCodes);
        }

        private BigDecimal orderedQty() {
            return orderedQty;
        }

        private BigDecimal inventoryQty() {
            return inventoryQty;
        }

        private BigDecimal shortageQty() {
            return shortageQty;
        }

        private BigDecimal plannedInputQty() {
            return plannedInputQty;
        }
    }

    private record TaskProcessSummary(
            BigDecimal outputQty,
            BigDecimal processingFee) {
    }

    private final class ProcessStageAccumulator {
        private final String label;
        private final String parentStageCode;
        private int reportCount;
        private BigDecimal totalInputQty = DecimalSupport.zero();
        private BigDecimal totalOutputQty = DecimalSupport.zero();
        private BigDecimal totalProcessingFee = DecimalSupport.zero();
        private LocalDateTime latestReportedAt;

        private ProcessStageAccumulator(String label, String parentStageCode) {
            this.label = label;
            this.parentStageCode = parentStageCode;
        }

        private void add(OutsourceProcessReport report) {
            reportCount++;
            totalInputQty = DecimalSupport.two(totalInputQty.add(report.inputQty()));
            totalOutputQty = DecimalSupport.two(totalOutputQty.add(report.outputQty()));
            totalProcessingFee = DecimalSupport.two(totalProcessingFee.add(report.processingFee()));
            if (latestReportedAt == null || (report.reportedAt() != null && report.reportedAt().isAfter(latestReportedAt))) {
                latestReportedAt = report.reportedAt();
            }
        }

        private ProductionTaskProcessStageResponse toResponse(String stageCode, String status) {
            return new ProductionTaskProcessStageResponse(
                    stageCode,
                    parentStageCode,
                    label,
                    status,
                    formatDecimal(totalInputQty),
                    formatDecimal(totalOutputQty),
                    formatDecimal(totalProcessingFee),
                    latestReportedAt == null ? null : latestReportedAt.toString());
        }
    }

    public record ProductionWorkbenchTaskResponse(
            String taskNo,
            String salesOrderNo,
            String itemCode,
            String merchandiser,
            String status,
            String plannedInputQty,
            String totalInputQty,
            String totalOutputQty,
            String totalProcessingFee,
            List<ProductionWorkbenchProcessReportResponse> processReports) {
    }

    public record ProductionWorkbenchProcessReportResponse(
            String reportNo,
            String processType,
            String finishingSubProcess,
            String reconciliationStatus,
            String outsourceFactory,
            String batchNo,
            String inputQty,
            String outputQty,
            String reconcilableOutputQty,
            String totalReworkQty,
            String pendingReworkQty,
            String processingFee,
            String note,
            String reportedAt,
            List<ProcessReworkResponse> processReworks) {
    }

    public record ProcessReportReconciliationStatusResponse(
            String reportNo,
            String reconciliationStatus) {
    }

    public record CreateProcessReworkRequest(
            @NotNull @DecimalMin(value = "0.01") BigDecimal reworkQty,
            @NotBlank String note) {
    }

    public record ProcessReworkResponse(
            String reworkNo,
            String reportNo,
            String reworkQty,
            String status,
            String settlementStatus,
            String initiatedBy,
            String initiatedAt,
            String returnedBy,
            String returnedAt,
            String note) {
    }

    public record ProductionTaskProcessStagesResponse(
            String taskNo,
            String salesOrderNo,
            String itemCode,
            List<ProductionTaskProcessStageResponse> stages) {
    }

    public record ProductionTaskProcessStageResponse(
            String stageCode,
            String parentStageCode,
            String label,
            String status,
            String totalInputQty,
            String totalOutputQty,
            String totalProcessingFee,
            String latestReportedAt) {
    }

    public record DeliveryWorkbenchSummaryResponse(
            int planningOrders,
            int activeProductionTasks,
            int pendingOrders,
            int availableBatchLots,
            int createdDeliveryOrders,
            String pendingShipmentQty,
            int reworkInProgressLots,
            int reworkPendingSettlementLots,
            int reworkSettledLots) {
    }

    public record DeliveryWorkbenchPlanningOrderResponse(
            String orderNo,
            String customerName,
            String salesperson,
            String remark,
            String itemSummary,
            String orderQty,
            String shortageQty,
            List<ProductionAssignmentDemandResponse> demands,
            String status) {
    }

    public record DeliveryWorkbenchProductionTaskResponse(
            String taskNo,
            String salesOrderNo,
            String itemCode,
            String merchandiser,
            String status,
            String plannedInputQty,
            String reportedOutputQty,
            String totalProcessingFee) {
    }

    public record InventoryWorkbenchSummaryResponse(
            int pendingTasks,
            String totalReceivedQty,
            String totalPassedQty,
            String totalFailedQty,
            String totalAvailableQty) {
    }

    public record DeliveryWorkbenchPendingOrderResponse(
            String orderNo,
            String customerName,
            String itemCode,
            String productName,
            String colorName,
            String orderQty,
            String shippedQty,
            String pendingQty,
            String deliveryDueDate,
            String remark,
            String status) {
    }

    public record DeliveryWorkbenchBatchLotResponse(
            String batchNo,
            String orderNo,
            String itemCode,
            String warehouseCode,
            String processType,
            String outsourceFactory,
            String productName,
            String colorName,
            String availableQty,
            String stockQty,
            String pendingReworkQty,
            String deliveryLockReason,
            String pendingReworkNo,
            String pendingReworkSettlementStatus,
            String pendingReworkReturnedAt,
            String inboundAt) {
    }

    private record PendingReworkFinanceSummary(
            int pendingReworkCount,
            BigDecimal pendingReworkProcessingFee) {
    }

    public record InventoryWorkbenchPendingTaskResponse(
            String taskNo,
            String salesOrderNo,
            String itemCode,
            String merchandiser,
            String status,
            String plannedInputQty,
            String reportedOutputQty) {
    }

    public record InventoryWorkbenchQualityCheckResponse(
            String inspectionNo,
            String taskNo,
            String warehouseCode,
            String itemCode,
            String receivedQty,
            String passedQty,
            String failedQty,
            String inspectedBy,
            String inspectionDate) {
    }

    public record DeliveryWorkbenchDeliveryOrderResponse(
            String deliveryNo,
            String orderNo,
            String customerName,
            String createdAt,
            String totalQty,
            String status) {
    }

    public record DeliveryOrderDetailResponse(
            String deliveryNo,
            String orderNo,
            String customerName,
            String orderDate,
            String deliveryDueDate,
            String itemCode,
            String productName,
            String colorName,
            String colorCode,
            String createdAt,
            String actualDeliveryDate,
            String orderWeightKg,
            String orderAmount,
            String remark,
            String totalQty,
            String totalRevenue,
            String totalCost,
            String status,
            List<DeliveryOrderAllocationDetailResponse> allocations) {
    }

    public record DeliveryOrderAllocationDetailResponse(
            String batchNo,
            String quantity,
            String warehouseCode,
            String productName) {
    }

    public record InventoryWorkbenchInboundResponse(
            String inboundNo,
            String qualityInspectionNo,
            String taskNo,
            String batchNo,
            String warehouseCode,
            String itemCode,
            String receivedQty,
            String passedQty,
            String failedQty,
            String availableQty,
            String inboundDate) {
    }
}
