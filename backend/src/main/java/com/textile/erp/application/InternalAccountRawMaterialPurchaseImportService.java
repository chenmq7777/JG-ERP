package com.textile.erp.application;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Service;

@Service
public class InternalAccountRawMaterialPurchaseImportService {

    private static final String HEADER_PURCHASE_DATE = "日期";
    private static final String HEADER_SUPPLIER_NAME = "供应商";
    private static final String HEADER_SPECIFICATION = "纱线规格";
    private static final String HEADER_QUANTITY_PIECES = "件数";
    private static final String HEADER_WEIGHT_KG = "重量(Kg)";
    private static final String HEADER_UNIT_PRICE = "单价(元/Kg)";
    private static final String HEADER_AMOUNT = "金额(元)";
    private static final String HEADER_ORDER_NO = "订单号";
    private static final String HEADER_NOTE = "备注（加工厂/客户/款号）";

    private static final String KEY_PURCHASE_DATE = "日期";
    private static final String KEY_SUPPLIER_NAME = "供应商";
    private static final String KEY_SPECIFICATION = "纱线规格";
    private static final String KEY_QUANTITY_PIECES = "件数";
    private static final String KEY_WEIGHT_KG = "重量(kg)";
    private static final String KEY_UNIT_PRICE = "单价(元/kg)";
    private static final String KEY_AMOUNT = "金额(元)";
    private static final String KEY_ORDER_NO = "订单号";
    private static final String KEY_NOTE = "备注（加工厂/客户/款号）";

    private static final List<String> REQUIRED_HEADERS = List.of(
            KEY_PURCHASE_DATE,
            KEY_SUPPLIER_NAME,
            KEY_SPECIFICATION,
            KEY_QUANTITY_PIECES,
            KEY_WEIGHT_KG,
            KEY_UNIT_PRICE,
            KEY_AMOUNT,
            KEY_ORDER_NO);

    private static final List<DateTimeFormatter> DATE_FORMATTERS = List.of(
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("yyyy-M-d"),
            DateTimeFormatter.ofPattern("yyyy/M/d"),
            DateTimeFormatter.ofPattern("yyyy.M.d"),
            DateTimeFormatter.ofPattern("yy-M-d"),
            DateTimeFormatter.ofPattern("yy/M/d"),
            DateTimeFormatter.ofPattern("yy.M.d"),
            DateTimeFormatter.ofPattern("yy.MM.dd"));

    private static final List<DateTimeFormatter> DATE_TIME_FORMATTERS = List.of(
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy/M/d H:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy.M.d H:mm:ss"),
            DateTimeFormatter.ofPattern("yy.M.d H:mm:ss"));

    private final DataFormatter dataFormatter = new DataFormatter(Locale.CHINA);

    public InternalAccountRawMaterialPurchaseImportParseResult parse(InputStream inputStream) throws IOException {
        try (Workbook workbook = WorkbookFactory.create(inputStream)) {
            Sheet targetSheet = findTargetSheet(workbook);
            HeaderDefinition header = findHeader(targetSheet);
            List<ImportedInternalAccountRawMaterialPurchaseRow> purchases = new ArrayList<>();
            int totalRows = 0;

            for (int rowIndex = header.rowIndex() + 1; rowIndex <= targetSheet.getLastRowNum(); rowIndex++) {
                Row row = targetSheet.getRow(rowIndex);
                if (row == null || isBlankRow(row, header.columns())) {
                    continue;
                }
                totalRows++;

                LocalDate purchaseDate = requireDate(
                        row,
                        header.columns().get(KEY_PURCHASE_DATE),
                        rowIndex,
                        HEADER_PURCHASE_DATE);
                String supplierName = requireText(
                        row,
                        header.columns().get(KEY_SUPPLIER_NAME),
                        rowIndex,
                        HEADER_SUPPLIER_NAME);
                String specification = requireText(
                        row,
                        header.columns().get(KEY_SPECIFICATION),
                        rowIndex,
                        HEADER_SPECIFICATION);
                int quantityPieces = requireInteger(
                        row,
                        header.columns().get(KEY_QUANTITY_PIECES),
                        rowIndex,
                        HEADER_QUANTITY_PIECES);
                BigDecimal weightKg = requireDecimal(
                        row,
                        header.columns().get(KEY_WEIGHT_KG),
                        rowIndex,
                        HEADER_WEIGHT_KG);
                BigDecimal unitPrice = requireDecimal(
                        row,
                        header.columns().get(KEY_UNIT_PRICE),
                        rowIndex,
                        HEADER_UNIT_PRICE);
                BigDecimal amount = requireDecimal(
                        row,
                        header.columns().get(KEY_AMOUNT),
                        rowIndex,
                        HEADER_AMOUNT).abs();
                String orderNo = requireText(
                        row,
                        header.columns().get(KEY_ORDER_NO),
                        rowIndex,
                        HEADER_ORDER_NO);
                String note = readText(row, header.columns().get(KEY_NOTE));

                purchases.add(new ImportedInternalAccountRawMaterialPurchaseRow(
                        targetSheet.getSheetName(),
                        rowIndex + 1,
                        purchaseDate,
                        supplierName,
                        specification,
                        quantityPieces,
                        weightKg,
                        unitPrice,
                        amount,
                        orderNo,
                        note));
            }

            if (totalRows == 0) {
                throw new IllegalArgumentException("Excel 中没有可读取的原料采购记录");
            }

            return new InternalAccountRawMaterialPurchaseImportParseResult(
                    targetSheet.getSheetName(),
                    totalRows,
                    List.copyOf(purchases));
        } catch (IllegalArgumentException exception) {
            throw exception;
        } catch (IOException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new IllegalArgumentException("无法解析内账原料采购记录 Excel 模板");
        }
    }

    private Sheet findTargetSheet(Workbook workbook) {
        for (int sheetIndex = 0; sheetIndex < workbook.getNumberOfSheets(); sheetIndex++) {
            Sheet sheet = workbook.getSheetAt(sheetIndex);
            if (containsRequiredHeaders(sheet)) {
                return sheet;
            }
        }
        throw new IllegalArgumentException("Excel 模板缺少原料采购记录表头");
    }

    private boolean containsRequiredHeaders(Sheet sheet) {
        int lastRowIndex = Math.min(sheet.getLastRowNum(), 10);
        for (int rowIndex = 0; rowIndex <= lastRowIndex; rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) {
                continue;
            }
            Map<String, Integer> columns = new LinkedHashMap<>();
            for (Cell cell : row) {
                String headerName = normalizeHeader(dataFormatter.formatCellValue(cell));
                if (!headerName.isBlank()) {
                    columns.put(headerName, cell.getColumnIndex());
                }
            }
            if (columns.keySet().containsAll(REQUIRED_HEADERS)) {
                return true;
            }
        }
        return false;
    }

    private HeaderDefinition findHeader(Sheet sheet) {
        int lastRowIndex = Math.min(sheet.getLastRowNum(), 10);
        for (int rowIndex = 0; rowIndex <= lastRowIndex; rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            if (row == null) {
                continue;
            }
            Map<String, Integer> columns = new LinkedHashMap<>();
            for (Cell cell : row) {
                String headerName = normalizeHeader(dataFormatter.formatCellValue(cell));
                if (!headerName.isBlank()) {
                    columns.put(headerName, cell.getColumnIndex());
                }
            }
            if (columns.keySet().containsAll(REQUIRED_HEADERS)) {
                return new HeaderDefinition(rowIndex, columns);
            }
        }
        throw new IllegalArgumentException("Excel 模板缺少原料采购记录表头");
    }

    private boolean isBlankRow(Row row, Map<String, Integer> headerColumns) {
        for (Integer columnIndex : headerColumns.values()) {
            Cell cell = row.getCell(columnIndex);
            if (cell != null && !normalizeText(dataFormatter.formatCellValue(cell)).isBlank()) {
                return false;
            }
        }
        return true;
    }

    private String requireText(Row row, Integer columnIndex, int rowIndex, String headerName) {
        String value = readText(row, columnIndex);
        if (value.isBlank()) {
            throw new IllegalArgumentException("第 " + (rowIndex + 1) + " 行缺少 " + headerName);
        }
        return value;
    }

    private LocalDate requireDate(Row row, Integer columnIndex, int rowIndex, String headerName) {
        LocalDate value = readDate(row, columnIndex, rowIndex, headerName);
        if (value == null) {
            throw new IllegalArgumentException("第 " + (rowIndex + 1) + " 行缺少 " + headerName);
        }
        return value;
    }

    private int requireInteger(Row row, Integer columnIndex, int rowIndex, String headerName) {
        BigDecimal value = requireDecimal(row, columnIndex, rowIndex, headerName);
        try {
            return value.intValueExact();
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("第 " + (rowIndex + 1) + " 行的 " + headerName + " 不是有效整数");
        }
    }

    private BigDecimal requireDecimal(Row row, Integer columnIndex, int rowIndex, String headerName) {
        BigDecimal value = readOptionalDecimal(row, columnIndex, rowIndex, headerName);
        if (value == null) {
            throw new IllegalArgumentException("第 " + (rowIndex + 1) + " 行缺少 " + headerName);
        }
        return value;
    }

    private String readText(Row row, Integer columnIndex) {
        if (columnIndex == null) {
            return "";
        }
        Cell cell = row.getCell(columnIndex);
        return cell == null ? "" : normalizeText(dataFormatter.formatCellValue(cell));
    }

    private LocalDate readDate(Row row, Integer columnIndex, int rowIndex, String headerName) {
        if (columnIndex == null) {
            return null;
        }
        Cell cell = row.getCell(columnIndex);
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return null;
        }
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getLocalDateTimeCellValue().toLocalDate();
        }

        String text = normalizeText(dataFormatter.formatCellValue(cell));
        if (text.isBlank()) {
            return null;
        }
        for (DateTimeFormatter formatter : DATE_FORMATTERS) {
            try {
                return LocalDate.parse(text, formatter);
            } catch (DateTimeParseException ignored) {
                // 继续尝试其他格式
            }
        }
        for (DateTimeFormatter formatter : DATE_TIME_FORMATTERS) {
            try {
                return LocalDateTime.parse(text, formatter).toLocalDate();
            } catch (DateTimeParseException ignored) {
                // 继续尝试其他格式
            }
        }
        throw new IllegalArgumentException("第 " + (rowIndex + 1) + " 行的 " + headerName + " 不是有效日期");
    }

    private BigDecimal readOptionalDecimal(Row row, Integer columnIndex, int rowIndex, String headerName) {
        if (columnIndex == null) {
            return null;
        }
        Cell cell = row.getCell(columnIndex);
        if (cell == null || cell.getCellType() == CellType.BLANK) {
            return null;
        }
        String text = normalizeText(dataFormatter.formatCellValue(cell));
        if (text.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(text.replace(",", "").replace("−", "-"));
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("第 " + (rowIndex + 1) + " 行的 " + headerName + " 不是有效数字");
        }
    }

    private String normalizeText(String value) {
        return value == null ? "" : value.trim();
    }

    private String normalizeHeader(String value) {
        return normalizeText(value).replaceAll("\\s+", "").toLowerCase(Locale.ROOT);
    }

    private record HeaderDefinition(int rowIndex, Map<String, Integer> columns) {
    }

    public record InternalAccountRawMaterialPurchaseImportParseResult(
            String sheetName,
            int totalRows,
            List<ImportedInternalAccountRawMaterialPurchaseRow> purchases) {
    }

    public record ImportedInternalAccountRawMaterialPurchaseRow(
            String sheetName,
            int sourceRowNo,
            LocalDate purchaseDate,
            String supplierName,
            String specification,
            int quantityPieces,
            BigDecimal weightKg,
            BigDecimal unitPrice,
            BigDecimal amount,
            String orderNo,
            String remark) {
    }
}
