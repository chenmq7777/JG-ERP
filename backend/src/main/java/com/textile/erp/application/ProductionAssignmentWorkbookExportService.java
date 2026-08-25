package com.textile.erp.application;

import com.textile.erp.domain.LossReview;
import com.textile.erp.domain.ProductionDemand;
import com.textile.erp.domain.SalesOrder;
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
public class ProductionAssignmentWorkbookExportService {

    public byte[] export(ProductionAssignmentWorkbookData data) {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            WorkbookStyles styles = new WorkbookStyles(workbook);

            writeInstructionSheet(workbook, styles, data);
            writeEmbryoDetailSheet(workbook, styles, data);

            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("导出任务下达工作簿失败", exception);
        }
    }

    private void writeInstructionSheet(
            XSSFWorkbook workbook,
            WorkbookStyles styles,
            ProductionAssignmentWorkbookData data) {
        var sheet = workbook.createSheet("加工指示单");

        writeText(sheet, 0, 0, "加工指示单", styles.title());

        writeText(sheet, 1, 0, "订单号", styles.label());
        writeText(sheet, 1, 1, data.salesOrder().orderNo(), styles.value());
        writeText(sheet, 1, 2, "客户", styles.label());
        writeText(sheet, 1, 3, data.salesOrder().customerCode(), styles.value());
        writeText(sheet, 1, 4, "业务员", styles.label());
        writeText(sheet, 1, 5, data.salesOrder().salesperson(), styles.value());
        writeText(sheet, 1, 6, "计划交期", styles.label());
        writeText(sheet, 1, 7, formatDate(data.salesOrder().deliveryDueDate()), styles.value());

        writeText(sheet, 2, 0, "加工指示单号", styles.label());
        writeText(sheet, 2, 1, data.instructionSheetNo(), styles.value());
        writeText(sheet, 2, 2, "投胚明细号", styles.label());
        writeText(sheet, 2, 3, data.embryoDetailNo(), styles.value());
        writeText(sheet, 2, 4, "损耗率", styles.label());
        writeNumber(sheet, 2, 5, DecimalSupport.two(data.lossRate()).doubleValue(), styles.number());
        writeText(sheet, 2, 6, "指定跟单员", styles.label());
        writeText(sheet, 2, 7, data.merchandiser(), styles.value());

        writeText(sheet, 3, 0, "核损耗单号", styles.label());
        writeText(sheet, 3, 1, data.lossReview() == null ? "" : data.lossReview().reviewNo(), styles.value());
        writeText(sheet, 3, 2, "核损耗人", styles.label());
        writeText(sheet, 3, 3, data.lossReview() == null ? "" : data.lossReview().reviewedBy(), styles.value());
        writeText(sheet, 3, 4, "核损耗时间", styles.label());
        writeText(sheet, 3, 5, formatDateTime(data.lossReview() == null ? null : data.lossReview().reviewedAt()), styles.value());
        writeText(sheet, 3, 6, "下达备注", styles.label());
        writeText(sheet, 3, 7, data.note(), styles.value());

        List<String> headers = List.of("物料编码", "产品名", "颜色", "色号", "订单数量(匹)", "单价(元/kg)");
        for (int index = 0; index < headers.size(); index++) {
            writeText(sheet, 4, index, headers.get(index), styles.header());
        }

        int rowIndex = 5;
        for (SalesOrder.Item item : data.salesOrder().items()) {
            for (SalesOrder.Color color : item.colors()) {
                writeText(sheet, rowIndex, 0, color.itemCode(), styles.value());
                writeText(sheet, rowIndex, 1, normalizeText(item.productName(), color.itemCode()), styles.value());
                writeText(sheet, rowIndex, 2, normalizeText(color.colorName(), ""), styles.value());
                writeText(sheet, rowIndex, 3, normalizeText(color.colorCode(), ""), styles.value());
                writeNumber(sheet, rowIndex, 4, DecimalSupport.two(color.orderedQty()).doubleValue(), styles.number());
                writeNumber(sheet, rowIndex, 5, DecimalSupport.two(color.unitPrice()).doubleValue(), styles.number());
                rowIndex++;
            }
        }

        autosize(sheet, 8);
    }

    private void writeEmbryoDetailSheet(
            XSSFWorkbook workbook,
            WorkbookStyles styles,
            ProductionAssignmentWorkbookData data) {
        var sheet = workbook.createSheet("投胚明细");

        writeText(sheet, 0, 0, "投胚明细", styles.title());

        writeText(sheet, 1, 0, "投胚明细号", styles.label());
        writeText(sheet, 1, 1, data.embryoDetailNo(), styles.value());
        writeText(sheet, 1, 2, "订单号", styles.label());
        writeText(sheet, 1, 3, data.salesOrder().orderNo(), styles.value());
        writeText(sheet, 1, 4, "加工指示单号", styles.label());
        writeText(sheet, 1, 5, data.instructionSheetNo(), styles.value());

        writeText(sheet, 2, 0, "核损耗单号", styles.label());
        writeText(sheet, 2, 1, data.lossReview() == null ? "" : data.lossReview().reviewNo(), styles.value());
        writeText(sheet, 2, 2, "损耗率", styles.label());
        writeNumber(sheet, 2, 3, DecimalSupport.two(data.lossRate()).doubleValue(), styles.number());
        writeText(sheet, 2, 4, "跟单员", styles.label());
        writeText(sheet, 2, 5, data.merchandiser(), styles.value());

        List<String> headers = List.of(
                "需求号",
                "物料编码",
                "仓库",
                "订单数量",
                "可用库存",
                "实际缺口",
                "计划投料");
        for (int index = 0; index < headers.size(); index++) {
            writeText(sheet, 4, index, headers.get(index), styles.header());
        }

        int rowIndex = 5;
        for (ProductionDemand demand : data.demands()) {
            writeText(sheet, rowIndex, 0, demand.demandNo(), styles.value());
            writeText(sheet, rowIndex, 1, demand.itemCode(), styles.value());
            writeText(sheet, rowIndex, 2, demand.warehouseCode(), styles.value());
            writeNumber(sheet, rowIndex, 3, DecimalSupport.two(demand.orderedQty()).doubleValue(), styles.number());
            writeNumber(sheet, rowIndex, 4, DecimalSupport.two(demand.inventoryQty()).doubleValue(), styles.number());
            writeNumber(sheet, rowIndex, 5, DecimalSupport.two(demand.shortageQty()).doubleValue(), styles.number());
            writeNumber(sheet, rowIndex, 6, plannedInputQty(demand.shortageQty(), data.lossRate()).doubleValue(), styles.number());
            rowIndex++;
        }

        autosize(sheet, 7);
    }

    private BigDecimal plannedInputQty(BigDecimal shortageQty, BigDecimal lossRate) {
        return DecimalSupport.two(shortageQty.multiply(BigDecimal.ONE.add(lossRate)));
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
            sheet.setColumnWidth(index, Math.min(currentWidth + 1024, 20 * 256));
        }
    }

    private String formatDate(LocalDate value) {
        return value == null ? "" : value.toString();
    }

    private String formatDateTime(LocalDateTime value) {
        return value == null ? "" : value.toString();
    }

    private String normalizeText(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value.trim();
    }

    public record ProductionAssignmentWorkbookData(
            SalesOrder salesOrder,
            LossReview lossReview,
            List<ProductionDemand> demands,
            BigDecimal lossRate,
            String instructionSheetNo,
            String embryoDetailNo,
            String merchandiser,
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
