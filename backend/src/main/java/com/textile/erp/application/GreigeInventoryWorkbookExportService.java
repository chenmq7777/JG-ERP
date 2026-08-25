package com.textile.erp.application;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

@Service
public class GreigeInventoryWorkbookExportService {

    public byte[] export(GreigeInventoryWorkbookData data) {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            WorkbookStyles styles = new WorkbookStyles(workbook);
            writeSheet(workbook, styles, data);
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("导出胚布库存工作簿失败", exception);
        }
    }

    private void writeSheet(
            XSSFWorkbook workbook,
            WorkbookStyles styles,
            GreigeInventoryWorkbookData data) {
        var sheet = workbook.createSheet("胚布库存");

        List<String> headers = List.of(
                "入库日期",
                "坯布品名/规格",
                "批次号",
                "供应商批次号",
                "匹数",
                "重量 (kg)",
                "单价 (元/kg)",
                "金额 (元)",
                "入库单号",
                "供应商（胚布厂）",
                "存放位置",
                "状态",
                "出库匹数",
                "出库重量",
                "剩余匹数",
                "剩余重量",
                "备注");

        for (int index = 0; index < headers.size(); index++) {
            writeText(sheet, 0, index, headers.get(index), styles.header());
        }

        int rowIndex = 1;
        for (GreigeInventoryWorkbookRow row : data.rows()) {
            writeText(sheet, rowIndex, 0, row.inboundDate(), styles.value());
            writeText(sheet, rowIndex, 1, row.productName(), styles.value());
            writeText(sheet, rowIndex, 2, row.batchNo(), styles.value());
            writeText(sheet, rowIndex, 3, row.supplierBatchNo(), styles.value());
            writeOptionalNumber(sheet, rowIndex, 4, row.rollCount(), styles.number());
            writeOptionalNumber(sheet, rowIndex, 5, row.weightKg(), styles.number());
            writeOptionalNumber(sheet, rowIndex, 6, row.unitCost(), styles.number());
            writeOptionalNumber(sheet, rowIndex, 7, row.amount(), styles.number());
            writeText(sheet, rowIndex, 8, row.inboundNo(), styles.value());
            writeText(sheet, rowIndex, 9, row.supplierName(), styles.value());
            writeText(sheet, rowIndex, 10, row.storageLocation(), styles.value());
            writeText(sheet, rowIndex, 11, row.status(), styles.value());
            writeOptionalNumber(sheet, rowIndex, 12, row.outboundRollCount(), styles.number());
            writeOptionalNumber(sheet, rowIndex, 13, row.outboundWeightKg(), styles.number());
            writeOptionalNumber(sheet, rowIndex, 14, row.remainingRollCount(), styles.number());
            writeOptionalNumber(sheet, rowIndex, 15, row.remainingWeightKg(), styles.number());
            writeText(sheet, rowIndex, 16, row.note(), styles.value());
            rowIndex++;
        }

        autosize(sheet, headers.size());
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

    private void writeOptionalNumber(
            org.apache.poi.ss.usermodel.Sheet sheet,
            int rowIndex,
            int columnIndex,
            BigDecimal value,
            CellStyle style) {
        Cell cell = getCell(sheet, rowIndex, columnIndex);
        if (value != null) {
            cell.setCellValue(value.doubleValue());
        } else {
            cell.setCellValue("");
        }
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

    public record GreigeInventoryWorkbookData(List<GreigeInventoryWorkbookRow> rows) {
    }

    public record GreigeInventoryWorkbookRow(
            String inboundDate,
            String productName,
            String batchNo,
            String supplierBatchNo,
            BigDecimal rollCount,
            BigDecimal weightKg,
            BigDecimal unitCost,
            BigDecimal amount,
            String inboundNo,
            String supplierName,
            String storageLocation,
            String status,
            BigDecimal outboundRollCount,
            BigDecimal outboundWeightKg,
            BigDecimal remainingRollCount,
            BigDecimal remainingWeightKg,
            String note) {
    }

    private record WorkbookStyles(
            CellStyle header,
            CellStyle value,
            CellStyle number) {

        private WorkbookStyles(XSSFWorkbook workbook) {
            this(createHeaderStyle(workbook),
                    createValueStyle(workbook),
                    createNumberStyle(workbook));
        }

        private static CellStyle createHeaderStyle(XSSFWorkbook workbook) {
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
