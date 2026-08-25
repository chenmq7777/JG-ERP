package com.textile.erp.application;

import com.textile.erp.domain.LossReview;
import com.textile.erp.domain.ProductionDemand;
import com.textile.erp.domain.SalesOrder;
import com.textile.erp.shared.DecimalSupport;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
public class ColorInventorySummaryWorkbookExportService {

    public byte[] export(ColorInventorySummaryWorkbookData data) {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            WorkbookStyles styles = new WorkbookStyles(workbook);
            writeSummarySheet(workbook, styles, data);
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("导出颜色库存汇总工作簿失败", exception);
        }
    }

    private void writeSummarySheet(
            XSSFWorkbook workbook,
            WorkbookStyles styles,
            ColorInventorySummaryWorkbookData data) {
        var sheet = workbook.createSheet("产品名-颜色库存汇总表");

        writeText(sheet, 0, 0, "产品名-颜色库存汇总表", styles.title());

        writeText(sheet, 1, 0, "订单号", styles.label());
        writeText(sheet, 1, 1, data.salesOrder().orderNo(), styles.value());
        writeText(sheet, 1, 2, "核损耗单号", styles.label());
        writeText(sheet, 1, 3, data.lossReview().reviewNo(), styles.value());
        writeText(sheet, 1, 4, "损耗率", styles.label());
        writeNumber(sheet, 1, 5, DecimalSupport.two(data.lossReview().lossRate()).doubleValue(), styles.number());
        writeText(sheet, 1, 6, "下单日期", styles.label());
        writeText(sheet, 1, 7, formatDate(data.salesOrder().orderDate()), styles.value());

        writeText(
                sheet,
                2,
                0,
                "当前系统口径：按订单颜色汇总订单数量、可用库存、实际缺口与计划投料。",
                styles.value());

        List<String> headers = List.of(
                "下单日期",
                "产品名",
                "颜色（含色号）",
                "物料编码",
                "订单数量",
                "可用库存",
                "实际缺口",
                "计划投料");
        for (int index = 0; index < headers.size(); index++) {
            writeText(sheet, 4, index, headers.get(index), styles.header());
        }

        int rowIndex = 5;
        for (ColorInventorySummaryRow row : buildRows(data)) {
            writeText(sheet, rowIndex, 0, formatDate(data.salesOrder().orderDate()), styles.value());
            writeText(sheet, rowIndex, 1, row.productName(), styles.value());
            writeText(sheet, rowIndex, 2, row.colorDisplay(), styles.value());
            writeText(sheet, rowIndex, 3, row.itemCodes(), styles.value());
            writeNumber(sheet, rowIndex, 4, row.orderedQty().doubleValue(), styles.number());
            writeNumber(sheet, rowIndex, 5, row.inventoryQty().doubleValue(), styles.number());
            writeNumber(sheet, rowIndex, 6, row.shortageQty().doubleValue(), styles.number());
            writeNumber(sheet, rowIndex, 7, row.plannedInputQty().doubleValue(), styles.number());
            rowIndex++;
        }

        autosize(sheet, headers.size());
    }

    private List<ColorInventorySummaryRow> buildRows(ColorInventorySummaryWorkbookData data) {
        Map<String, List<ProductionDemand>> demandsByItemCode = new LinkedHashMap<>();
        for (ProductionDemand demand : data.demands()) {
            demandsByItemCode.computeIfAbsent(demand.itemCode(), ignored -> new ArrayList<>()).add(demand);
        }

        LinkedHashMap<ColorSummaryKey, ColorSummaryAccumulator> grouped = new LinkedHashMap<>();
        for (SalesOrder.Item item : data.salesOrder().items()) {
            for (SalesOrder.Color color : item.colors()) {
                ProductionDemand demand = pollDemand(demandsByItemCode, color.itemCode());
                BigDecimal inventoryQty = demand == null ? DecimalSupport.zero() : DecimalSupport.two(demand.inventoryQty());
                BigDecimal shortageQty = demand == null
                        ? DecimalSupport.two(color.orderedQty())
                        : DecimalSupport.two(demand.shortageQty());
                BigDecimal plannedInputQty = plannedInputQty(shortageQty, data.lossReview().lossRate());

                ColorSummaryKey key = new ColorSummaryKey(
                        normalizeText(item.productName(), color.itemCode()),
                        buildColorDisplay(color.colorName(), color.colorCode()));
                ColorSummaryAccumulator summary = grouped.computeIfAbsent(key, ignored -> new ColorSummaryAccumulator(
                        normalizeText(item.productName(), color.itemCode()),
                        buildColorDisplay(color.colorName(), color.colorCode())));
                summary.addItemCode(color.itemCode());
                summary.addOrderedQty(color.orderedQty());
                summary.addInventoryQty(inventoryQty);
                summary.addShortageQty(shortageQty);
                summary.addPlannedInputQty(plannedInputQty);
            }
        }

        return grouped.values().stream()
                .map(summary -> new ColorInventorySummaryRow(
                        summary.productName(),
                        summary.colorDisplay(),
                        summary.itemCodes(),
                        summary.orderedQty(),
                        summary.inventoryQty(),
                        summary.shortageQty(),
                        summary.plannedInputQty()))
                .toList();
    }

    private ProductionDemand pollDemand(Map<String, List<ProductionDemand>> demandsByItemCode, String itemCode) {
        List<ProductionDemand> demands = demandsByItemCode.get(itemCode);
        if (demands == null || demands.isEmpty()) {
            return null;
        }
        return demands.remove(0);
    }

    private BigDecimal plannedInputQty(BigDecimal shortageQty, BigDecimal lossRate) {
        return DecimalSupport.two(shortageQty.multiply(BigDecimal.ONE.add(lossRate)));
    }

    private String buildColorDisplay(String colorName, String colorCode) {
        String normalizedColorName = normalizeText(colorName, "未命名颜色");
        String normalizedColorCode = normalizeText(colorCode, "");
        if (normalizedColorCode.isBlank()) {
            return normalizedColorName;
        }
        return normalizedColorName + "（" + normalizedColorCode + "）";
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
            sheet.setColumnWidth(index, Math.min(currentWidth + 1024, 24 * 256));
        }
    }

    private String formatDate(LocalDate value) {
        return value == null ? "" : value.toString();
    }

    private String normalizeText(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value.trim();
    }

    public record ColorInventorySummaryWorkbookData(
            SalesOrder salesOrder,
            LossReview lossReview,
            List<ProductionDemand> demands) {
    }

    private record ColorInventorySummaryRow(
            String productName,
            String colorDisplay,
            String itemCodes,
            BigDecimal orderedQty,
            BigDecimal inventoryQty,
            BigDecimal shortageQty,
            BigDecimal plannedInputQty) {
    }

    private record ColorSummaryKey(String productName, String colorDisplay) {
    }

    private static final class ColorSummaryAccumulator {

        private final String productName;
        private final String colorDisplay;
        private final Set<String> itemCodes = new LinkedHashSet<>();
        private BigDecimal orderedQty = DecimalSupport.zero();
        private BigDecimal inventoryQty = DecimalSupport.zero();
        private BigDecimal shortageQty = DecimalSupport.zero();
        private BigDecimal plannedInputQty = DecimalSupport.zero();

        private ColorSummaryAccumulator(String productName, String colorDisplay) {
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
