package com.textile.erp.application;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

@Service
public class FinanceWorkbenchWorkbookExportService {

    public byte[] export(FinanceWorkbenchWorkbookData data) {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            WorkbookStyles styles = new WorkbookStyles(workbook);
            writeSummarySheet(workbook, styles, data);
            writeLedgerSheet(
                    workbook,
                    styles,
                    "费用审批单",
                    List.of("费用单号", "任务号", "类别", "供应商", "日期", "金额", "备注"),
                    data.expenseVouchers().stream()
                            .map(row -> rowValues(
                                    row.voucherNo(),
                                    row.taskNo(),
                                    row.category(),
                                    row.vendorName(),
                                    row.accountingDate(),
                                    row.amount(),
                                    row.note()))
                            .toList());
            writeLedgerSheet(
                    workbook,
                    styles,
                    "付款台账",
                    List.of("付款单号", "供应商", "关联费用单", "日期", "金额", "备注"),
                    data.payments().stream()
                            .map(row -> rowValues(
                                    row.paymentNo(),
                                    row.vendorName(),
                                    row.relatedVoucherNo(),
                                    row.paymentDate(),
                                    row.amount(),
                                    row.note()))
                            .toList());
            writeLedgerSheet(
                    workbook,
                    styles,
                    "原料采购台账",
                    List.of("采购单号", "日期", "供应商", "纱线规格", "件数", "重量(Kg)", "单价(元/Kg)", "金额(元)", "订单号", "备注"),
                    data.rawMaterialPurchases().stream()
                            .map(row -> rowValues(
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
            writeLedgerSheet(
                    workbook,
                    styles,
                    "坯布台账",
                    List.of("记录单号", "日期", "单位名称", "布种规格", "件/箱", "重量(Kg)", "单价(元/Kg)", "金额(元)", "订单号", "备注"),
                    data.greigeFabrics().stream()
                            .map(row -> rowValues(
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
            writeLedgerSheet(
                    workbook,
                    styles,
                    "染色加工台账",
                    List.of("记录单号", "日期", "染厂名称", "布种", "颜色+款号", "件数", "重量(Kg)", "染费单价", "加工费(元)", "订单号", "备注"),
                    data.dyeingProcessings().stream()
                            .map(row -> rowValues(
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
            writeLedgerSheet(
                    workbook,
                    styles,
                    "后整理加工台账",
                    List.of("日期", "加工厂", "布种规格", "颜色/成分", "件数", "重量(Kg)", "加工单价", "加工费(元)", "订单号", "备注"),
                    data.finishingProcessings().stream()
                            .map(row -> rowValues(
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
            writeLedgerSheet(
                    workbook,
                    styles,
                    "复合加工台账",
                    List.of("日期", "复合厂名称", "面料规格", "复合方式", "数量", "单位", "单价(元)", "加工费(元)", "订单号", "备注"),
                    data.compositeProcessings().stream()
                            .map(row -> rowValues(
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
            writeLedgerSheet(
                    workbook,
                    styles,
                    "收票台账",
                    List.of("收票单号", "供应商", "关联费用单", "日期", "金额", "备注"),
                    data.invoiceReceipts().stream()
                            .map(row -> rowValues(
                                    row.receiptNo(),
                                    row.vendorName(),
                                    row.relatedVoucherNo(),
                                    row.receiptDate(),
                                    row.amount(),
                                    row.note()))
                            .toList());
            writeLedgerSheet(
                    workbook,
                    styles,
                    "收款台账",
                    List.of("收款单号", "客户编码", "关联发票", "日期", "金额", "备注"),
                    data.receipts().stream()
                            .map(row -> rowValues(
                                    row.receiptNo(),
                                    row.customerCode(),
                                    row.relatedInvoiceNo(),
                                    row.receiptDate(),
                                    row.amount(),
                                    row.note()))
                            .toList());
            writeLedgerSheet(
                    workbook,
                    styles,
                    "开票台账",
                    List.of("发票号", "订单号", "客户编码", "日期", "金额", "备注"),
                    data.invoices().stream()
                            .map(row -> rowValues(
                                    row.invoiceNo(),
                                    row.salesOrderNo(),
                                    row.customerCode(),
                                    row.invoiceDate(),
                                    row.amount(),
                                    row.note()))
                            .toList());
            writeLedgerSheet(
                    workbook,
                    styles,
                    "承兑台账",
                    List.of("承兑单号", "客户编码", "关联发票", "承兑日期", "到期日", "金额", "备注"),
                    data.acceptances().stream()
                            .map(row -> rowValues(
                                    row.acceptanceNo(),
                                    row.customerCode(),
                                    row.relatedInvoiceNo(),
                                    row.acceptanceDate(),
                                    row.dueDate(),
                                    row.amount(),
                                    row.note()))
                            .toList());
            writeLedgerSheet(
                    workbook,
                    styles,
                    "订单利润汇总",
                    List.of("订单号", "客户", "收入", "成本", "费用", "已收款", "已承兑", "剩余应收", "净利润", "原料成本", "坯布成本", "染色成本", "后整理成本", "复合成本", "费用明细", "费用摘要"),
                    data.orderProfitRows().stream()
                            .map(row -> rowValues(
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
                            .toList());
            writeLedgerSheet(
                    workbook,
                    styles,
                    "返工核销台账",
                    List.of("核销单号", "返工单号", "任务号", "工序上报号", "工序", "后整理子工序", "外协厂", "缸号", "返工数量", "核销加工费", "核销日期", "核销人", "备注"),
                    data.reworkSettlements().stream()
                            .map(row -> rowValues(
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
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("导出财务工作台工作簿失败", exception);
        }
    }

    public byte[] exportReworkSettlementLedger(List<ReworkSettlementWorkbookRow> rows) {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            WorkbookStyles styles = new WorkbookStyles(workbook);
            writeLedgerSheet(
                    workbook,
                    styles,
                    "返工核销台账",
                    List.of("核销单号", "返工单号", "任务号", "工序上报号", "工序", "后整理子工序", "外协厂", "缸号", "返工数量", "核销加工费", "核销日期", "核销人", "备注"),
                    rows.stream()
                            .map(row -> rowValues(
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
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("导出返工核销台账工作簿失败", exception);
        }
    }

    private void writeSummarySheet(
            XSSFWorkbook workbook,
            WorkbookStyles styles,
            FinanceWorkbenchWorkbookData data) {
        var sheet = workbook.createSheet("内账汇总");

        writeText(sheet, 0, 0, "财务工作台导出", styles.title());
        writeText(sheet, 1, 0, "期间", styles.label());
        writeText(sheet, 1, 1, data.period(), styles.value());

        List<String> summaryHeaders = List.of(
                "已批费用",
                "已付金额",
                "应付余额",
                "已收金额",
                "开票金额",
                "承兑金额",
                "应收余额",
                "待返工核销单数",
                "待返工核销加工费",
                "已核销返工单数",
                "已核销返工加工费");
        List<String> summaryValues = List.of(
                data.summary().approvedExpenseAmount(),
                data.summary().paidAmount(),
                data.summary().outstandingPayableAmount(),
                data.summary().receivedAmount(),
                data.summary().issuedInvoiceAmount(),
                data.summary().acceptanceAmount(),
                data.summary().outstandingReceivableAmount(),
                String.valueOf(data.summary().pendingReworkCount()),
                data.summary().pendingReworkProcessingFee(),
                String.valueOf(data.summary().settledReworkCount()),
                data.summary().settledReworkProcessingFee());
        writeRow(sheet, 2, summaryHeaders, styles.header());
        writeRow(sheet, 3, summaryValues, styles.value());

        List<String> internalHeaders = List.of("收入", "成本", "费用", "净利润");
        List<String> internalValues = List.of(
                data.internalAccountSummary().totalRevenue(),
                data.internalAccountSummary().totalCost(),
                data.internalAccountSummary().totalExpense(),
                data.internalAccountSummary().netProfit());
        writeRow(sheet, 5, internalHeaders, styles.header());
        writeRow(sheet, 6, internalValues, styles.value());

        writeText(sheet, 8, 0, "合伙人分成", styles.label());
        writeRow(sheet, 9, List.of("合伙人", "分成金额"), styles.header());
        int rowIndex = 10;
        if (data.partnerShares().isEmpty()) {
            writeText(sheet, rowIndex, 0, "当前未配置合伙人分成规则", styles.value());
        } else {
            for (FinancePartnerShareWorkbookRow row : data.partnerShares()) {
                writeText(sheet, rowIndex, 0, row.partnerName(), styles.value());
                writeText(sheet, rowIndex, 1, row.amount(), styles.value());
                rowIndex++;
            }
        }

        autosize(sheet, 11);
    }

    private void writeLedgerSheet(
            XSSFWorkbook workbook,
            WorkbookStyles styles,
            String sheetName,
            List<String> headers,
            List<List<String>> rows) {
        var sheet = workbook.createSheet(sheetName);
        writeRow(sheet, 0, headers, styles.header());
        for (int index = 0; index < rows.size(); index++) {
            writeRow(sheet, index + 1, rows.get(index), styles.value());
        }
        autosize(sheet, headers.size());
    }

    private List<String> rowValues(String... values) {
        return Arrays.asList(values);
    }

    private void writeRow(
            org.apache.poi.ss.usermodel.Sheet sheet,
            int rowIndex,
            List<String> values,
            CellStyle style) {
        for (int columnIndex = 0; columnIndex < values.size(); columnIndex++) {
            writeText(sheet, rowIndex, columnIndex, values.get(columnIndex), style);
        }
    }

    private void writeText(
            org.apache.poi.ss.usermodel.Sheet sheet,
            int rowIndex,
            int columnIndex,
            String value,
            CellStyle style) {
        Cell cell = getCell(sheet, rowIndex, columnIndex);
        cell.setCellValue(value == null ? "" : value);
        cell.setCellStyle(style);
    }

    private Cell getCell(org.apache.poi.ss.usermodel.Sheet sheet, int rowIndex, int columnIndex) {
        var row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }
        var cell = row.getCell(columnIndex);
        return cell == null ? row.createCell(columnIndex) : cell;
    }

    private void autosize(org.apache.poi.ss.usermodel.Sheet sheet, int columnCount) {
        for (int index = 0; index < columnCount; index++) {
            sheet.autoSizeColumn(index);
            int currentWidth = sheet.getColumnWidth(index);
            sheet.setColumnWidth(index, Math.min(currentWidth + 1024, 24 * 256));
        }
    }

    public record FinanceWorkbenchWorkbookData(
            String period,
            FinanceWorkbenchSummaryWorkbookRow summary,
            InternalAccountSummaryWorkbookRow internalAccountSummary,
            List<FinancePartnerShareWorkbookRow> partnerShares,
            List<FinanceExpenseVoucherWorkbookRow> expenseVouchers,
            List<FinancePaymentWorkbookRow> payments,
            List<FinanceRawMaterialPurchaseWorkbookRow> rawMaterialPurchases,
            List<FinanceGreigeFabricWorkbookRow> greigeFabrics,
            List<FinanceDyeingProcessingWorkbookRow> dyeingProcessings,
            List<FinanceFinishingProcessingWorkbookRow> finishingProcessings,
            List<FinanceCompositeProcessingWorkbookRow> compositeProcessings,
            List<FinanceInvoiceReceiptWorkbookRow> invoiceReceipts,
            List<FinanceReceiptWorkbookRow> receipts,
            List<FinanceInvoiceWorkbookRow> invoices,
            List<FinanceAcceptanceWorkbookRow> acceptances,
            List<OrderProfitWorkbookRow> orderProfitRows,
            List<ReworkSettlementWorkbookRow> reworkSettlements) {
    }

    public record FinanceWorkbenchSummaryWorkbookRow(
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

    public record InternalAccountSummaryWorkbookRow(
            String totalRevenue,
            String totalCost,
            String totalExpense,
            String netProfit) {
    }

    public record FinancePartnerShareWorkbookRow(
            String partnerName,
            String amount) {
    }

    public record FinanceExpenseVoucherWorkbookRow(
            String voucherNo,
            String taskNo,
            String category,
            String vendorName,
            String accountingDate,
            String amount,
            String note) {
    }

    public record FinancePaymentWorkbookRow(
            String paymentNo,
            String vendorName,
            String relatedVoucherNo,
            String paymentDate,
            String amount,
            String note) {
    }

    public record FinanceRawMaterialPurchaseWorkbookRow(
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

    public record FinanceGreigeFabricWorkbookRow(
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

    public record FinanceDyeingProcessingWorkbookRow(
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

    public record FinanceFinishingProcessingWorkbookRow(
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

    public record FinanceCompositeProcessingWorkbookRow(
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

    public record FinanceInvoiceReceiptWorkbookRow(
            String receiptNo,
            String vendorName,
            String relatedVoucherNo,
            String receiptDate,
            String amount,
            String note) {
    }

    public record FinanceReceiptWorkbookRow(
            String receiptNo,
            String customerCode,
            String relatedInvoiceNo,
            String receiptDate,
            String amount,
            String note) {
    }

    public record FinanceInvoiceWorkbookRow(
            String invoiceNo,
            String salesOrderNo,
            String customerCode,
            String invoiceDate,
            String amount,
            String note) {
    }

    public record FinanceAcceptanceWorkbookRow(
            String acceptanceNo,
            String customerCode,
            String relatedInvoiceNo,
            String acceptanceDate,
            String dueDate,
            String amount,
            String note) {
    }

    public record OrderProfitWorkbookRow(
            String orderNo,
            String customerCode,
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

    public record ReworkSettlementWorkbookRow(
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

    private record WorkbookStyles(
            CellStyle title,
            CellStyle header,
            CellStyle label,
            CellStyle value) {

        private WorkbookStyles(XSSFWorkbook workbook) {
            this(createTitleStyle(workbook),
                    createHeaderStyle(workbook),
                    createLabelStyle(workbook),
                    createValueStyle(workbook));
        }

        private static CellStyle createTitleStyle(XSSFWorkbook workbook) {
            CellStyle style = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            font.setFontHeightInPoints((short) 14);
            style.setFont(font);
            style.setAlignment(HorizontalAlignment.CENTER);
            style.setVerticalAlignment(VerticalAlignment.CENTER);
            return style;
        }

        private static CellStyle createHeaderStyle(XSSFWorkbook workbook) {
            CellStyle style = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            style.setFont(font);
            style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            return style;
        }

        private static CellStyle createLabelStyle(XSSFWorkbook workbook) {
            CellStyle style = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            style.setFont(font);
            return style;
        }

        private static CellStyle createValueStyle(XSSFWorkbook workbook) {
            CellStyle style = workbook.createCellStyle();
            style.setWrapText(true);
            return style;
        }
    }
}
