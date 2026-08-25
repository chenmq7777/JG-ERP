package com.textile.erp.application;

import com.textile.erp.domain.ReconciliationStatus;
import com.textile.erp.shared.DecimalSupport;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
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
public class DyeingReturnReconciliationWorkbookExportService {

    public byte[] export(DyeingReturnReconciliationWorkbookData data) {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            WorkbookStyles styles = new WorkbookStyles(workbook);
            writeSheet(workbook, styles, data);
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("导出回厂对账单失败", exception);
        }
    }

    private void writeSheet(
            XSSFWorkbook workbook,
            WorkbookStyles styles,
            DyeingReturnReconciliationWorkbookData data) {
        var sheet = workbook.createSheet("回厂对账单");

        writeText(sheet, 0, 0, "回厂对账单", styles.title());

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
        writeText(sheet, 3, 4, "缸号", styles.label());
        writeText(sheet, 3, 5, data.batchNo(), styles.value());
        writeText(sheet, 3, 6, "外协工厂", styles.label());
        writeText(sheet, 3, 7, data.outsourceFactory(), styles.value());

        List<String> headers = List.of(
                "序号",
                "回厂日期",
                "上报单号",
                "缸号",
                "投料数量",
                "回厂数量",
                "可对账产出",
                "返工中数量",
                "累计返工数量",
                "加工费",
                "单价(元/kg)",
                "对账状态",
                "返工明细",
                "备注");
        for (int index = 0; index < headers.size(); index++) {
            writeText(sheet, 4, index, headers.get(index), styles.header());
        }

        int rowIndex = 5;
        for (int index = 0; index < data.rows().size(); index++) {
            DyeingReturnReconciliationRow row = data.rows().get(index);
            writeText(sheet, rowIndex, 0, String.valueOf(index + 1), styles.value());
            writeText(sheet, rowIndex, 1, formatDateTimeAsDate(row.reportedAt()), styles.value());
            writeText(sheet, rowIndex, 2, row.reportNo(), styles.value());
            writeText(sheet, rowIndex, 3, normalizeText(row.batchNo()), styles.value());
            writeNumber(sheet, rowIndex, 4, DecimalSupport.two(row.inputQty()).doubleValue(), styles.number());
            writeNumber(sheet, rowIndex, 5, DecimalSupport.two(row.outputQty()).doubleValue(), styles.number());
            writeNumber(sheet, rowIndex, 6, DecimalSupport.two(row.reconcilableOutputQty()).doubleValue(), styles.number());
            writeNumber(sheet, rowIndex, 7, DecimalSupport.two(row.pendingReworkQty()).doubleValue(), styles.number());
            writeNumber(sheet, rowIndex, 8, DecimalSupport.two(row.totalReworkQty()).doubleValue(), styles.number());
            writeNumber(sheet, rowIndex, 9, DecimalSupport.two(row.processingFee()).doubleValue(), styles.number());
            writeNumber(sheet, rowIndex, 10, unitPrice(row).doubleValue(), styles.number());
            writeText(sheet, rowIndex, 11, row.reconciliationStatus().displayLabel(), styles.value());
            writeText(sheet, rowIndex, 12, normalizeText(row.reworkSummary()), styles.value());
            writeText(sheet, rowIndex, 13, normalizeText(row.note()), styles.value());
            rowIndex++;
        }

        if (data.rows().isEmpty()) {
            writeText(sheet, 5, 0, "当前暂无染色工序上报", styles.value());
        }

        autosize(sheet, 14);
    }

    private BigDecimal unitPrice(DyeingReturnReconciliationRow row) {
        BigDecimal outputQty = DecimalSupport.two(row.outputQty());
        if (outputQty.compareTo(DecimalSupport.zero()) <= 0) {
            return DecimalSupport.zero();
        }
        return DecimalSupport.two(row.processingFee().divide(outputQty, 2, RoundingMode.HALF_UP));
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

    private String formatDateTimeAsDate(LocalDateTime value) {
        return value == null ? "" : value.toLocalDate().toString();
    }

    private String normalizeText(String value) {
        return value == null ? "" : value.trim();
    }

    public record DyeingReturnReconciliationWorkbookData(
            String taskNo,
            String salesOrderNo,
            String customerCode,
            LocalDate orderDate,
            LocalDate deliveryDueDate,
            String productName,
            String colorDisplay,
            String merchandiser,
            String batchNo,
            String outsourceFactory,
            List<DyeingReturnReconciliationRow> rows) {
    }

    public record DyeingReturnReconciliationRow(
            String reportNo,
            LocalDateTime reportedAt,
            String batchNo,
            BigDecimal inputQty,
            BigDecimal outputQty,
            BigDecimal reconcilableOutputQty,
            BigDecimal pendingReworkQty,
            BigDecimal totalReworkQty,
            BigDecimal processingFee,
            ReconciliationStatus reconciliationStatus,
            String reworkSummary,
            String note) {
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
