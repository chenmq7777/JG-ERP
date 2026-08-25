package com.textile.erp.application;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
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
public class DeliveryOrderWorkbookExportService {

    public byte[] export(DeliveryOrderWorkbookData data) {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            WorkbookStyles styles = new WorkbookStyles(workbook);
            writeDeliverySheet(workbook, styles, data);
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("导出客户出货单工作簿失败", exception);
        }
    }

    private void writeDeliverySheet(
            XSSFWorkbook workbook,
            WorkbookStyles styles,
            DeliveryOrderWorkbookData data) {
        var sheet = workbook.createSheet("客户出货单");

        writeText(sheet, 0, 0, "客户出货单", styles.title());

        writeText(sheet, 1, 0, "发货单号", styles.label());
        writeText(sheet, 1, 1, data.deliveryNo(), styles.value());
        writeText(sheet, 1, 2, "订单号", styles.label());
        writeText(sheet, 1, 3, data.orderNo(), styles.value());
        writeText(sheet, 1, 4, "客户", styles.label());
        writeText(sheet, 1, 5, data.customerName(), styles.value());
        writeText(sheet, 1, 6, "发货日期", styles.label());
        writeText(sheet, 1, 7, data.createdAt(), styles.value());

        writeText(sheet, 2, 0, "物料编码", styles.label());
        writeText(sheet, 2, 1, data.itemCode(), styles.value());
        writeText(sheet, 2, 2, "品名", styles.label());
        writeText(sheet, 2, 3, data.productName(), styles.value());
        writeText(sheet, 2, 4, "颜色", styles.label());
        writeText(sheet, 2, 5, data.colorName(), styles.value());
        writeText(sheet, 2, 6, "色号", styles.label());
        writeText(sheet, 2, 7, data.colorCode(), styles.value());

        writeText(sheet, 3, 0, "下单日期", styles.label());
        writeText(sheet, 3, 1, data.orderDate(), styles.value());
        writeText(sheet, 3, 2, "计划交期", styles.label());
        writeText(sheet, 3, 3, data.deliveryDueDate(), styles.value());
        writeText(sheet, 3, 4, "实际交期", styles.label());
        writeText(sheet, 3, 5, data.actualDeliveryDate(), styles.value());
        writeText(sheet, 3, 6, "状态", styles.label());
        writeText(sheet, 3, 7, data.status(), styles.value());

        writeText(sheet, 4, 0, "订单重量(kg)", styles.label());
        writeNumber(sheet, 4, 1, data.orderWeightKg(), styles.number());
        writeText(sheet, 4, 2, "订单金额", styles.label());
        writeNumber(sheet, 4, 3, data.orderAmount(), styles.number());
        writeText(sheet, 4, 4, "发货数量", styles.label());
        writeNumber(sheet, 4, 5, data.totalQty(), styles.number());
        writeText(sheet, 4, 6, "订单备注", styles.label());
        writeText(sheet, 4, 7, data.remark(), styles.value());

        writeText(sheet, 5, 0, "发货收入", styles.label());
        writeNumber(sheet, 5, 1, data.totalRevenue(), styles.number());
        writeText(sheet, 5, 2, "发货成本", styles.label());
        writeNumber(sheet, 5, 3, data.totalCost(), styles.number());

        List<String> headers = List.of("缸号", "仓库", "品名", "发货数量");
        for (int index = 0; index < headers.size(); index++) {
            writeText(sheet, 5, 4 + index, headers.get(index), styles.header());
        }

        int rowIndex = 6;
        for (DeliveryAllocationWorkbookRow allocation : data.allocations()) {
            writeText(sheet, rowIndex, 0, allocation.batchNo(), styles.value());
            writeText(sheet, rowIndex, 1, allocation.warehouseCode(), styles.value());
            writeText(sheet, rowIndex, 2, allocation.productName(), styles.value());
            writeNumber(sheet, rowIndex, 3, allocation.quantity(), styles.number());
            rowIndex++;
        }

        autosize(sheet, 8);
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

    private void writeNumber(
            org.apache.poi.ss.usermodel.Sheet sheet,
            int rowIndex,
            int columnIndex,
            String value,
            CellStyle style) {
        Cell cell = getCell(sheet, rowIndex, columnIndex);
        cell.setCellValue(parseNumber(value));
        cell.setCellStyle(style);
    }

    private double parseNumber(String value) {
        if (value == null || value.isBlank()) {
            return 0D;
        }
        return Double.parseDouble(value);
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
            sheet.setColumnWidth(index, Math.min(currentWidth + 1024, 22 * 256));
        }
    }

    public record DeliveryOrderWorkbookData(
            String deliveryNo,
            String orderNo,
            String customerName,
            String orderDate,
            String deliveryDueDate,
            String createdAt,
            String actualDeliveryDate,
            String itemCode,
            String productName,
            String colorName,
            String colorCode,
            String orderWeightKg,
            String orderAmount,
            String remark,
            String totalQty,
            String totalRevenue,
            String totalCost,
            String status,
            List<DeliveryAllocationWorkbookRow> allocations) {
    }

    public record DeliveryAllocationWorkbookRow(
            String batchNo,
            String warehouseCode,
            String productName,
            String quantity) {
    }

    private record WorkbookStyles(
            CellStyle title,
            CellStyle header,
            CellStyle label,
            CellStyle value,
            CellStyle number) {

        private WorkbookStyles(XSSFWorkbook workbook) {
            this(createTitleStyle(workbook),
                    createHeaderStyle(workbook),
                    createLabelStyle(workbook),
                    createValueStyle(workbook),
                    createNumberStyle(workbook));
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

        private static CellStyle createNumberStyle(XSSFWorkbook workbook) {
            CellStyle style = workbook.createCellStyle();
            style.setDataFormat(workbook.createDataFormat().getFormat("0.00"));
            return style;
        }
    }
}
