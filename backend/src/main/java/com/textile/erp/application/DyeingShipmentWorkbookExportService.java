package com.textile.erp.application;

import com.textile.erp.domain.OutsourceProcessReport;
import com.textile.erp.shared.DecimalSupport;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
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
public class DyeingShipmentWorkbookExportService {

    public byte[] export(DyeingShipmentWorkbookData data) {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            WorkbookStyles styles = new WorkbookStyles(workbook);
            writeSheet(workbook, styles, data);
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("导出染厂出货明细失败", exception);
        }
    }

    private void writeSheet(
            XSSFWorkbook workbook,
            WorkbookStyles styles,
            DyeingShipmentWorkbookData data) {
        var sheet = workbook.createSheet("染色-染厂出货明细表");

        writeText(sheet, 0, 0, "染厂出货明细", styles.title());
        writeText(sheet, 0, 1, "当前按染色工序上报导出，匹数暂缺，金额按染色加工费口径展示。", styles.value());

        List<String> headers = List.of(
                "出货日期",
                "品名",
                "颜色",
                "缸号",
                "匹数",
                "净重 (kg)",
                "单价 (元/kg)",
                "金额 (元)",
                "外协工厂",
                "客户/款号 (主)",
                "备用款号",
                "批号/工单");
        for (int index = 0; index < headers.size(); index++) {
            writeText(sheet, 1, index, headers.get(index), styles.header());
        }

        int rowIndex = 2;
        for (OutsourceProcessReport report : data.dyeingReports()) {
            writeText(sheet, rowIndex, 0, formatDate(report.reportedAt()), styles.value());
            writeText(sheet, rowIndex, 1, data.productName(), styles.value());
            writeText(sheet, rowIndex, 2, data.colorDisplay(), styles.value());
            writeText(sheet, rowIndex, 3, normalizeText(report.batchNo()), styles.value());
            writeText(sheet, rowIndex, 4, "", styles.value());
            writeNumber(sheet, rowIndex, 5, DecimalSupport.two(report.outputQty()).doubleValue(), styles.number());
            writeNumber(sheet, rowIndex, 6, unitPrice(report).doubleValue(), styles.number());
            writeNumber(sheet, rowIndex, 7, DecimalSupport.two(report.processingFee()).doubleValue(), styles.number());
            writeText(sheet, rowIndex, 8, normalizeText(report.outsourceFactory()), styles.value());
            writeText(sheet, rowIndex, 9, data.customerCode(), styles.value());
            writeText(sheet, rowIndex, 10, data.itemCode(), styles.value());
            writeText(sheet, rowIndex, 11, data.taskNo() + " / " + report.reportNo(), styles.value());
            rowIndex++;
        }

        if (data.dyeingReports().isEmpty()) {
            writeText(sheet, 2, 0, "当前暂无染色工序上报", styles.value());
        }

        autosize(sheet, 12);
    }

    private BigDecimal unitPrice(OutsourceProcessReport report) {
        BigDecimal outputQty = DecimalSupport.two(report.outputQty());
        if (outputQty.compareTo(DecimalSupport.zero()) <= 0) {
            return DecimalSupport.zero();
        }
        return DecimalSupport.two(report.processingFee().divide(outputQty, 2, RoundingMode.HALF_UP));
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
            double value,
            CellStyle style) {
        Cell cell = getCell(sheet, rowIndex, columnIndex);
        cell.setCellValue(value);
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
            sheet.setColumnWidth(index, Math.min(currentWidth + 1024, 28 * 256));
        }
    }

    private String formatDate(LocalDateTime value) {
        return value == null ? "" : value.toLocalDate().toString();
    }

    private String normalizeText(String value) {
        return value == null ? "" : value.trim();
    }

    public record DyeingShipmentWorkbookData(
            String taskNo,
            String salesOrderNo,
            String customerCode,
            String productName,
            String colorDisplay,
            String itemCode,
            List<OutsourceProcessReport> dyeingReports) {
    }

    private record WorkbookStyles(
            CellStyle title,
            CellStyle header,
            CellStyle value,
            CellStyle number) {

        private WorkbookStyles(XSSFWorkbook workbook) {
            this(createTitleStyle(workbook),
                    createHeaderStyle(workbook),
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
