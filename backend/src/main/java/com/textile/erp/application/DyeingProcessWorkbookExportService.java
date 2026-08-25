package com.textile.erp.application;

import com.textile.erp.domain.OutsourceProcessReport;
import com.textile.erp.shared.DecimalSupport;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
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
public class DyeingProcessWorkbookExportService {

    public byte[] export(DyeingProcessWorkbookData data) {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            WorkbookStyles styles = new WorkbookStyles(workbook);
            writeSheet(workbook, styles, data);
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("导出染色工艺单失败", exception);
        }
    }

    private void writeSheet(
            XSSFWorkbook workbook,
            WorkbookStyles styles,
            DyeingProcessWorkbookData data) {
        var sheet = workbook.createSheet("染色-染厂-工艺单");

        writeText(sheet, 0, 0, "染色-染厂-工艺单", styles.title());

        writeText(sheet, 1, 0, "任务号", styles.label());
        writeText(sheet, 1, 1, data.taskNo(), styles.value());
        writeText(sheet, 1, 2, "订单号", styles.label());
        writeText(sheet, 1, 3, data.salesOrderNo(), styles.value());
        writeText(sheet, 1, 4, "客户", styles.label());
        writeText(sheet, 1, 5, data.customerCode(), styles.value());
        writeText(sheet, 1, 6, "计划交期", styles.label());
        writeText(sheet, 1, 7, formatDate(data.deliveryDueDate()), styles.value());

        writeText(sheet, 2, 0, "品名", styles.label());
        writeText(sheet, 2, 1, data.productName(), styles.value());
        writeText(sheet, 2, 2, "颜色", styles.label());
        writeText(sheet, 2, 3, data.colorDisplay(), styles.value());
        writeText(sheet, 2, 4, "跟单员", styles.label());
        writeText(sheet, 2, 5, data.merchandiser(), styles.value());
        writeText(sheet, 2, 6, "下单日期", styles.label());
        writeText(sheet, 2, 7, formatDate(data.orderDate()), styles.value());

        writeText(sheet, 3, 0, "物料编码", styles.label());
        writeText(sheet, 3, 1, data.itemCode(), styles.value());
        writeText(sheet, 3, 2, "外协工厂", styles.label());
        writeText(sheet, 3, 3, data.outsourceFactory(), styles.value());
        writeText(sheet, 3, 4, "缸号", styles.label());
        writeText(sheet, 3, 5, data.batchNo(), styles.value());
        writeText(sheet, 3, 6, "当前系统口径", styles.label());
        writeText(sheet, 3, 7, "导出任务与染色工序累计数据，规格与成分仍未建模。", styles.value());

        List<String> summaryHeaders = List.of(
                "序号",
                "品名",
                "颜色",
                "订单数量",
                "染色累计投料",
                "染色累计产出",
                "染色累计加工费",
                "最近备注");
        for (int index = 0; index < summaryHeaders.size(); index++) {
            writeText(sheet, 4, index, summaryHeaders.get(index), styles.header());
        }

        writeText(sheet, 5, 0, "1", styles.value());
        writeText(sheet, 5, 1, data.productName(), styles.value());
        writeText(sheet, 5, 2, data.colorDisplay(), styles.value());
        writeNumber(sheet, 5, 3, data.orderedQty().doubleValue(), styles.number());
        writeNumber(sheet, 5, 4, data.totalInputQty().doubleValue(), styles.number());
        writeNumber(sheet, 5, 5, data.totalOutputQty().doubleValue(), styles.number());
        writeNumber(sheet, 5, 6, data.totalProcessingFee().doubleValue(), styles.number());
        writeText(sheet, 5, 7, data.latestNote(), styles.value());

        writeText(sheet, 7, 0, "染色工序历史", styles.label());

        List<String> historyHeaders = List.of("上报单号", "缸号", "投料", "产出", "加工费", "备注", "上报时间");
        for (int index = 0; index < historyHeaders.size(); index++) {
            writeText(sheet, 8, index, historyHeaders.get(index), styles.header());
        }

        int rowIndex = 9;
        for (OutsourceProcessReport report : data.dyeingReports()) {
            writeText(sheet, rowIndex, 0, report.reportNo(), styles.value());
            writeText(sheet, rowIndex, 1, normalizeText(report.batchNo()), styles.value());
            writeNumber(sheet, rowIndex, 2, DecimalSupport.two(report.inputQty()).doubleValue(), styles.number());
            writeNumber(sheet, rowIndex, 3, DecimalSupport.two(report.outputQty()).doubleValue(), styles.number());
            writeNumber(sheet, rowIndex, 4, DecimalSupport.two(report.processingFee()).doubleValue(), styles.number());
            writeText(sheet, rowIndex, 5, normalizeText(report.note()), styles.value());
            writeText(sheet, rowIndex, 6, formatDateTime(report.reportedAt()), styles.value());
            rowIndex++;
        }

        if (data.dyeingReports().isEmpty()) {
            writeText(sheet, 9, 0, "当前暂无染色工序上报", styles.value());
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

    private String formatDate(LocalDate value) {
        return value == null ? "" : value.toString();
    }

    private String formatDateTime(LocalDateTime value) {
        return value == null ? "" : value.toString();
    }

    private String normalizeText(String value) {
        return value == null ? "" : value.trim();
    }

    public record DyeingProcessWorkbookData(
            String taskNo,
            String salesOrderNo,
            String customerCode,
            LocalDate orderDate,
            LocalDate deliveryDueDate,
            String itemCode,
            String productName,
            String colorDisplay,
            String merchandiser,
            String outsourceFactory,
            String batchNo,
            BigDecimal orderedQty,
            BigDecimal totalInputQty,
            BigDecimal totalOutputQty,
            BigDecimal totalProcessingFee,
            String latestNote,
            List<OutsourceProcessReport> dyeingReports) {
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
