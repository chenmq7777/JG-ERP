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
public class PaymentClearanceWorkbookExportService {

    public byte[] export(String sheetName, List<PaymentClearanceWorkbookRow> rows) {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            WorkbookStyles styles = new WorkbookStyles(workbook);
            var sheet = workbook.createSheet(sheetName);

            writeRow(
                    sheet,
                    0,
                    List.of(
                            "费用日期",
                            "供应商",
                            "费用单号",
                            "费用类别",
                            "任务号",
                            "应付金额",
                            "已付金额",
                            "未付金额",
                            "最近付款日期",
                            "付款单号",
                            "收票单号",
                            "结清状态"),
                    styles.header());

            for (int index = 0; index < rows.size(); index++) {
                PaymentClearanceWorkbookRow row = rows.get(index);
                writeRow(
                        sheet,
                        index + 1,
                        rowValues(
                                row.accountingDate(),
                                row.vendorName(),
                                row.voucherNo(),
                                row.category(),
                                row.taskNo(),
                                row.payableAmount(),
                                row.paidAmount(),
                                row.unpaidAmount(),
                                row.latestPaymentDate(),
                                row.paymentNos(),
                                row.receiptReference(),
                                row.clearanceStatus()),
                        styles.value());
            }

            autosize(sheet, 12);
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("导出付清清单失败", exception);
        }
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

    public record PaymentClearanceWorkbookRow(
            String accountingDate,
            String vendorName,
            String voucherNo,
            String category,
            String taskNo,
            String payableAmount,
            String paidAmount,
            String unpaidAmount,
            String latestPaymentDate,
            String paymentNos,
            String receiptReference,
            String clearanceStatus) {
    }

    private record WorkbookStyles(CellStyle header, CellStyle value) {

        private WorkbookStyles(XSSFWorkbook workbook) {
            this(createHeaderStyle(workbook), createValueStyle(workbook));
        }

        private static CellStyle createHeaderStyle(XSSFWorkbook workbook) {
            CellStyle style = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            style.setFont(font);
            style.setAlignment(HorizontalAlignment.CENTER);
            style.setVerticalAlignment(VerticalAlignment.CENTER);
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
