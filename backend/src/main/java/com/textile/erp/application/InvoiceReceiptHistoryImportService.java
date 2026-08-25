package com.textile.erp.application;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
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
public class InvoiceReceiptHistoryImportService {

    private static final String HEADER_PAYMENT_DATE = "付款日期";
    private static final String HEADER_VENDOR_NAME = "收款抬头";
    private static final String HEADER_AMOUNT = "付款金额";
    private static final String HEADER_CATEGORY = "分类";
    private static final String HEADER_INVOICE_STATUS = "是否已开票";
    private static final String HEADER_NOTE = "备注";

    private static final List<String> REQUIRED_HEADERS = List.of(
            HEADER_PAYMENT_DATE,
            HEADER_VENDOR_NAME,
            HEADER_AMOUNT,
            HEADER_INVOICE_STATUS);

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

    private static final Set<String> POSITIVE_INVOICE_MARKERS = Set.of(
            "已开",
            "已开票",
            "是",
            "y",
            "yes",
            "true",
            "1");

    private final DataFormatter dataFormatter = new DataFormatter(Locale.CHINA);

    public InvoiceReceiptHistoryImportParseResult parse(InputStream inputStream) throws IOException {
        return parseInternal(inputStream, true);
    }

    public InvoiceReceiptHistoryImportParseResult parseIncludingUninvoiced(InputStream inputStream) throws IOException {
        return parseInternal(inputStream, false);
    }

    private InvoiceReceiptHistoryImportParseResult parseInternal(InputStream inputStream, boolean invoiceOnly)
            throws IOException {
        try (Workbook workbook = WorkbookFactory.create(inputStream)) {
            List<Sheet> targetSheets = findTargetSheets(workbook);
            List<ImportedInvoiceReceiptHistoryRow> receipts = new ArrayList<>();
            int totalRows = 0;
            String firstSheetName = targetSheets.get(0).getSheetName();

            for (Sheet sheet : targetSheets) {
                HeaderDefinition header = findHeader(sheet);
                for (int rowIndex = header.rowIndex() + 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                    Row row = sheet.getRow(rowIndex);
                    if (row == null || isBlankRow(row, header.columns())) {
                        continue;
                    }
                    totalRows++;

                    String invoiceStatus = readText(row, header.columns().get(HEADER_INVOICE_STATUS));
                    if (invoiceOnly && !isInvoiceMarked(invoiceStatus)) {
                        continue;
                    }

                    LocalDate receiptDate = requireDate(
                            row,
                            header.columns().get(HEADER_PAYMENT_DATE),
                            rowIndex,
                            HEADER_PAYMENT_DATE);
                    String vendorName = requireText(
                            row,
                            header.columns().get(HEADER_VENDOR_NAME),
                            rowIndex,
                            HEADER_VENDOR_NAME);
                    BigDecimal amount = requireDecimal(
                            row,
                            header.columns().get(HEADER_AMOUNT),
                            rowIndex,
                            HEADER_AMOUNT).abs();
                    String category = readText(row, header.columns().get(HEADER_CATEGORY));
                    String note = readText(row, header.columns().get(HEADER_NOTE));

                    receipts.add(new ImportedInvoiceReceiptHistoryRow(
                            sheet.getSheetName(),
                            rowIndex + 1,
                            receiptDate,
                            vendorName,
                            amount,
                            category,
                            invoiceStatus,
                            note));
                }
            }

            if (totalRows == 0) {
                throw new IllegalArgumentException("Excel 中没有可读取的付款收票历史数据");
            }

            return new InvoiceReceiptHistoryImportParseResult(
                    firstSheetName,
                    totalRows,
                    List.copyOf(receipts));
        } catch (IllegalArgumentException exception) {
            throw exception;
        } catch (IOException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new IllegalArgumentException("无法解析付款收票历史 Excel 模板");
        }
    }

    private List<Sheet> findTargetSheets(Workbook workbook) {
        List<Sheet> matchedSheets = new ArrayList<>();
        for (int sheetIndex = 0; sheetIndex < workbook.getNumberOfSheets(); sheetIndex++) {
            Sheet sheet = workbook.getSheetAt(sheetIndex);
            if (containsRequiredHeaders(sheet)) {
                matchedSheets.add(sheet);
            }
        }
        if (matchedSheets.isEmpty()) {
            throw new IllegalArgumentException("Excel 模板缺少付款收票历史表头");
        }
        return List.copyOf(matchedSheets);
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
        throw new IllegalArgumentException("Excel 模板缺少付款收票历史表头");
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

    private boolean isInvoiceMarked(String value) {
        return isInvoiceMarkedValue(value);
    }

    public static boolean isInvoiceMarkedValue(String value) {
        String normalized = value == null ? "" : value.trim();
        if (normalized.isBlank()) {
            return false;
        }
        String lowered = normalized.toLowerCase(Locale.ROOT);
        if (POSITIVE_INVOICE_MARKERS.contains(lowered)) {
            return true;
        }
        return POSITIVE_INVOICE_MARKERS.contains(normalized);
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
            return new BigDecimal(text.replace(",", ""));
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

    public record InvoiceReceiptHistoryImportParseResult(
            String sheetName,
            int totalRows,
            List<ImportedInvoiceReceiptHistoryRow> receipts) {
    }

    public record ImportedInvoiceReceiptHistoryRow(
            String sheetName,
            int sourceRowNo,
            LocalDate receiptDate,
            String vendorName,
            BigDecimal amount,
            String category,
            String invoiceStatus,
            String remark) {
    }
}
