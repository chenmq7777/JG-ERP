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
import java.util.List;
import java.util.Map;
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
public class GreigeFabricWorkbookExportService {

    public byte[] export(GreigeFabricWorkbookData data) {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            WorkbookStyles styles = new WorkbookStyles(workbook);
            writeSheet(workbook, styles, data);
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("导出坯布明细工作簿失败", exception);
        }
    }

    private void writeSheet(
            XSSFWorkbook workbook,
            WorkbookStyles styles,
            GreigeFabricWorkbookData data) {
        var sheet = workbook.createSheet("胚布-胚布厂");

        writeText(sheet, 0, 0, "胚布-胚布厂", styles.title());
        writeText(sheet, 0, 4, "当前系统口径", styles.label());
        writeText(sheet, 0, 5, "当前仅导出日期、品名、数量、重量、客户；价格、金额、染厂、付款情况暂留空。", styles.value());

        writeText(sheet, 1, 0, "日期", styles.header());
        writeText(sheet, 1, 1, "品名", styles.header());
        writeText(sheet, 1, 2, "坯布", styles.header());
        writeText(sheet, 1, 4, "价格", styles.header());
        writeText(sheet, 1, 5, "金额", styles.header());
        writeText(sheet, 1, 6, "染厂", styles.header());
        writeText(sheet, 1, 7, "客户", styles.header());
        writeText(sheet, 1, 8, "付款情况", styles.header());

        writeText(sheet, 2, 2, "数量", styles.header());
        writeText(sheet, 2, 3, "重量（KG)", styles.header());

        int rowIndex = 3;
        for (GreigeFabricWorkbookRow row : buildRows(data)) {
            writeText(sheet, rowIndex, 0, formatDate(data.salesOrder().orderDate()), styles.value());
            writeText(sheet, rowIndex, 1, row.productName(), styles.value());
            writeNumber(sheet, rowIndex, 2, row.shortageQty().doubleValue(), styles.number());
            writeNumber(sheet, rowIndex, 3, row.plannedInputQty().doubleValue(), styles.number());
            writeText(sheet, rowIndex, 4, "", styles.value());
            writeText(sheet, rowIndex, 5, "", styles.value());
            writeText(sheet, rowIndex, 6, "", styles.value());
            writeText(sheet, rowIndex, 7, data.salesOrder().customerCode(), styles.value());
            writeText(sheet, rowIndex, 8, "", styles.value());
            rowIndex++;
        }

        autosize(sheet, 9);
    }

    private List<GreigeFabricWorkbookRow> buildRows(GreigeFabricWorkbookData data) {
        Map<String, List<ProductionDemand>> demandsByItemCode = new LinkedHashMap<>();
        for (ProductionDemand demand : data.demands()) {
            demandsByItemCode.computeIfAbsent(demand.itemCode(), ignored -> new ArrayList<>()).add(demand);
        }

        List<GreigeFabricWorkbookRow> rows = new ArrayList<>();
        for (SalesOrder.Item item : data.salesOrder().items()) {
            for (SalesOrder.Color color : item.colors()) {
                ProductionDemand demand = pollDemand(demandsByItemCode, color.itemCode());
                BigDecimal shortageQty = demand == null
                        ? DecimalSupport.two(color.orderedQty())
                        : DecimalSupport.two(demand.shortageQty());
                rows.add(new GreigeFabricWorkbookRow(
                        normalizeText(item.productName(), color.itemCode()),
                        shortageQty,
                        plannedInputQty(shortageQty, data.lossReview().lossRate())));
            }
        }
        return rows;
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

    private String normalizeText(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value.trim();
    }

    public record GreigeFabricWorkbookData(
            SalesOrder salesOrder,
            LossReview lossReview,
            List<ProductionDemand> demands) {
    }

    private record GreigeFabricWorkbookRow(
            String productName,
            BigDecimal shortageQty,
            BigDecimal plannedInputQty) {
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
