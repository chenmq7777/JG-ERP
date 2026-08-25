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
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

@Service
public class RawMaterialPurchaseWorkbookExportService {

    public byte[] export(RawMaterialPurchaseWorkbookData data) {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            WorkbookStyles styles = new WorkbookStyles(workbook);
            writeSheet(workbook, styles, data);
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("导出原料采购明细工作簿失败", exception);
        }
    }

    private void writeSheet(
            XSSFWorkbook workbook,
            WorkbookStyles styles,
            RawMaterialPurchaseWorkbookData data) {
        var sheet = workbook.createSheet("原料采购明细");

        List<String> headers = List.of(
                "日期",
                "原料名称",
                "规格",
                "数量 (kg)",
                "单价 (元/kg)",
                "金额 (元)",
                "批号",
                "订单号",
                "加工厂",
                "运费说明",
                "客户/款号");
        for (int index = 0; index < headers.size(); index++) {
            writeText(sheet, 0, index, headers.get(index), styles.header());
        }

        int rowIndex = 1;
        for (RawMaterialPurchaseWorkbookRow row : buildRows(data)) {
            writeText(sheet, rowIndex, 0, formatDate(data.salesOrder().orderDate()), styles.value());
            writeText(sheet, rowIndex, 1, row.materialName(), styles.value());
            writeText(sheet, rowIndex, 2, "", styles.value());
            writeNumber(sheet, rowIndex, 3, row.quantityKg().doubleValue(), styles.number());
            writeText(sheet, rowIndex, 4, "", styles.value());
            writeText(sheet, rowIndex, 5, "", styles.value());
            writeText(sheet, rowIndex, 6, "", styles.value());
            writeText(sheet, rowIndex, 7, data.salesOrder().orderNo(), styles.value());
            writeText(sheet, rowIndex, 8, "", styles.value());
            writeText(sheet, rowIndex, 9, "", styles.value());
            writeText(sheet, rowIndex, 10, row.customerStyleRef(), styles.value());
            rowIndex++;
        }

        autosize(sheet, headers.size());
    }

    private List<RawMaterialPurchaseWorkbookRow> buildRows(RawMaterialPurchaseWorkbookData data) {
        Map<String, List<ProductionDemand>> demandsByItemCode = new LinkedHashMap<>();
        for (ProductionDemand demand : data.demands()) {
            demandsByItemCode.computeIfAbsent(demand.itemCode(), ignored -> new ArrayList<>()).add(demand);
        }

        List<RawMaterialPurchaseWorkbookRow> rows = new ArrayList<>();
        for (SalesOrder.Item item : data.salesOrder().items()) {
            for (SalesOrder.Color color : item.colors()) {
                ProductionDemand demand = pollDemand(demandsByItemCode, color.itemCode());
                BigDecimal shortageQty = demand == null
                        ? DecimalSupport.two(color.orderedQty())
                        : DecimalSupport.two(demand.shortageQty());
                rows.add(new RawMaterialPurchaseWorkbookRow(
                        normalizeText(item.productName(), color.itemCode()),
                        plannedInputQty(shortageQty, data.lossReview().lossRate()),
                        data.salesOrder().customerCode() + "/" + color.itemCode()));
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

    public record RawMaterialPurchaseWorkbookData(
            SalesOrder salesOrder,
            LossReview lossReview,
            List<ProductionDemand> demands) {
    }

    private record RawMaterialPurchaseWorkbookRow(
            String materialName,
            BigDecimal quantityKg,
            String customerStyleRef) {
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
