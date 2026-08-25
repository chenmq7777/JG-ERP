package com.textile.erp.application;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

@Service
public class SalesWorkbenchWorkbookExportService {

    public byte[] export(List<SalesWorkbenchWorkbookRow> rows) {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            WorkbookStyles styles = new WorkbookStyles(workbook);
            var sheet = workbook.createSheet("Sheet1");

            List<String> headers = List.of(
                    "订单号",
                    "下单日期",
                    "客户名称",
                    "款号/产品名",
                    "颜色",
                    "色号",
                    "订单数量 (匹)",
                    "订单重量 (kg)",
                    "单价 (元/kg)",
                    "订单金额 (元)",
                    "计划交期",
                    "实际交期",
                    "当前状态",
                    "关联加工指示单号",
                    "备注");
            writeRow(sheet, 0, headers, styles.header());

            for (int index = 0; index < rows.size(); index++) {
                SalesWorkbenchWorkbookRow row = rows.get(index);
                writeRow(sheet, index + 1, List.of(
                        row.orderNo(),
                        row.orderDate(),
                        row.customerCode(),
                        row.productName(),
                        row.colorName(),
                        row.colorCode(),
                        row.orderedQty(),
                        row.orderWeightKg(),
                        row.unitPrice(),
                        row.orderAmount(),
                        row.deliveryDueDate(),
                        row.actualDeliveryDate(),
                        row.status(),
                        row.instructionSheetNos(),
                        row.remark()), styles.value());
            }

            autosize(sheet, headers.size());
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("导出客户订单总表工作簿失败", exception);
        }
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
            sheet.setColumnWidth(index, Math.min(currentWidth + 1024, 26 * 256));
        }
    }

    public record SalesWorkbenchWorkbookRow(
            String orderNo,
            String orderDate,
            String customerCode,
            String productName,
            String colorName,
            String colorCode,
            String orderedQty,
            String orderWeightKg,
            String unitPrice,
            String orderAmount,
            String deliveryDueDate,
            String actualDeliveryDate,
            String status,
            String instructionSheetNos,
            String remark) {
    }

    private record WorkbookStyles(
            CellStyle header,
            CellStyle value) {

        private WorkbookStyles(XSSFWorkbook workbook) {
            this(createHeaderStyle(workbook), createValueStyle(workbook));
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

        private static CellStyle createValueStyle(XSSFWorkbook workbook) {
            CellStyle style = workbook.createCellStyle();
            style.setWrapText(true);
            return style;
        }
    }
}
