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
public class InternalAccountAcceptanceImportService {

    private static final String HEADER_ACCEPTANCE_DATE = "收票日期";
    private static final String HEADER_ISSUE_DATE = "出票日期";
    private static final String HEADER_DUE_DATE = "到期日期";
    private static final String HEADER_PAYER_COMPANY = "付款企业";
    private static final String HEADER_AMOUNT = "票面金额";
    private static final String HEADER_PAYER_RECEIPT_NO = "收据号(付)";
    private static final String HEADER_RECEIVER_COMPANY = "收款企业";
    private static final String HEADER_RECEIVER_RECEIPT_NO = "收据号(收)";
    private static final String HEADER_BILL_NO = "票号";
    private static final String HEADER_ISSUE_BANK = "出票银行";
    private static final String HEADER_NOTE = "备注";

    private static final List<String> REQUIRED_HEADERS = List.of(
            HEADER_ACCEPTANCE_DATE,
            HEADER_ISSUE_DATE,
            HEADER_DUE_DATE,
            HEADER_PAYER_COMPANY,
            HEADER_AMOUNT,
            HEADER_BILL_NO);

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

    public InternalAccountAcceptanceImportParseResult parse(InputStream inputStream) throws IOException {
        try (Workbook workbook = WorkbookFactory.create(inputStream)) {
            Sheet targetSheet = findTargetSheet(workbook);
            HeaderDefinition header = findHeader(targetSheet);
            List<ImportedInternalAccountAcceptanceRow> acceptances = new ArrayList<>();
            int totalRows = 0;

            for (int rowIndex = header.rowIndex() + 1; rowIndex <= targetSheet.getLastRowNum(); rowIndex++) {
                Row row = targetSheet.getRow(rowIndex);
                if (row == null || isBlankRow(row, header.columns())) {
                    continue;
                }
                totalRows++;

                LocalDate acceptanceDate = requireDate(
                        row,
                        header.columns().get(HEADER_ACCEPTANCE_DATE),
                        rowIndex,
                        HEADER_ACCEPTANCE_DATE);
                LocalDate issueDate = requireDate(
                        row,
                        header.columns().get(HEADER_ISSUE_DATE),
                        rowIndex,
                        HEADER_ISSUE_DATE);
                LocalDate dueDate = requireDate(
                        row,
                        header.columns().get(HEADER_DUE_DATE),
                        rowIndex,
                        HEADER_DUE_DATE);
                String payerCompany = requireText(
                        row,
                        header.columns().get(HEADER_PAYER_COMPANY),
                        rowIndex,
                        HEADER_PAYER_COMPANY);
                BigDecimal amount = requireDecimal(
                        row,
                        header.columns().get(HEADER_AMOUNT),
                        rowIndex,
                        HEADER_AMOUNT).abs();
                String payerReceiptNo = readText(row, header.columns().get(HEADER_PAYER_RECEIPT_NO));
                String receiverCompany = readText(row, header.columns().get(HEADER_RECEIVER_COMPANY));
                String receiverReceiptNo = readText(row, header.columns().get(HEADER_RECEIVER_RECEIPT_NO));
                String billNo = requireText(
                        row,
                        header.columns().get(HEADER_BILL_NO),
                        rowIndex,
                        HEADER_BILL_NO);
                String issueBank = readText(row, header.columns().get(HEADER_ISSUE_BANK));
                String note = readText(row, header.columns().get(HEADER_NOTE));

                acceptances.add(new ImportedInternalAccountAcceptanceRow(
                        targetSheet.getSheetName(),
                        rowIndex + 1,
                        acceptanceDate,
                        issueDate,
                        dueDate,
                        payerCompany,
                        amount,
                        payerReceiptNo,
                        receiverCompany,
                        receiverReceiptNo,
                        billNo,
                        issueBank,
                        note));
            }

            if (totalRows == 0) {
                throw new IllegalArgumentException("Excel 中没有可读取的承兑记录");
            }

            return new InternalAccountAcceptanceImportParseResult(
                    targetSheet.getSheetName(),
                    totalRows,
                    List.copyOf(acceptances));
        } catch (IllegalArgumentException exception) {
            throw exception;
        } catch (IOException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new IllegalArgumentException("无法解析内账承兑汇票台账 Excel 模板");
        }
    }

    private Sheet findTargetSheet(Workbook workbook) {
        for (int sheetIndex = 0; sheetIndex < workbook.getNumberOfSheets(); sheetIndex++) {
            Sheet sheet = workbook.getSheetAt(sheetIndex);
            if (containsRequiredHeaders(sheet)) {
                return sheet;
            }
        }
        throw new IllegalArgumentException("Excel 模板缺少承兑汇票台账表头");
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
        throw new IllegalArgumentException("Excel 模板缺少承兑汇票台账表头");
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
                // continue
            }
        }
        for (DateTimeFormatter formatter : DATE_TIME_FORMATTERS) {
            try {
                return LocalDateTime.parse(text, formatter).toLocalDate();
            } catch (DateTimeParseException ignored) {
                // continue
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

    public record InternalAccountAcceptanceImportParseResult(
            String sheetName,
            int totalRows,
            List<ImportedInternalAccountAcceptanceRow> acceptances) {
    }

    public record ImportedInternalAccountAcceptanceRow(
            String sheetName,
            int sourceRowNo,
            LocalDate acceptanceDate,
            LocalDate issueDate,
            LocalDate dueDate,
            String payerCompany,
            BigDecimal amount,
            String payerReceiptNo,
            String receiverCompany,
            String receiverReceiptNo,
            String billNo,
            String issueBank,
            String remark) {
    }
}
