package com.textile.erp.application;

import com.textile.erp.domain.SalesOrder;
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
public class SalesOrderExcelImportService {

    private static final String HEADER_ORDER_NO = "订单号";
    private static final String HEADER_ORDER_DATE = "下单日期";
    private static final String HEADER_CUSTOMER_NAME = "客户名称";
    private static final String HEADER_PRODUCT = "款号/产品名";
    private static final String HEADER_COLOR_NAME = "颜色";
    private static final String HEADER_COLOR_CODE = "色号";
    private static final String HEADER_ORDERED_QTY = "订单数量(匹)";
    private static final String HEADER_ORDER_WEIGHT = "订单重量(kg)";
    private static final String HEADER_UNIT_PRICE = "单价(元/kg)";
    private static final String HEADER_ORDER_AMOUNT = "订单金额(元)";
    private static final String HEADER_DELIVERY_DUE_DATE = "计划交期";

    private static final List<String> REQUIRED_HEADERS = List.of(
            HEADER_ORDER_NO,
            HEADER_ORDER_DATE,
            HEADER_CUSTOMER_NAME,
            HEADER_PRODUCT,
            HEADER_COLOR_NAME,
            HEADER_COLOR_CODE,
            HEADER_ORDERED_QTY,
            HEADER_UNIT_PRICE,
            HEADER_DELIVERY_DUE_DATE);

    private static final List<DateTimeFormatter> DATE_FORMATTERS = List.of(
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("yyyy-M-d"),
            DateTimeFormatter.ofPattern("yyyy/M/d"),
            DateTimeFormatter.ofPattern("yyyy.M.d"),
            DateTimeFormatter.ofPattern("yy.M.d"),
            DateTimeFormatter.ofPattern("yy.MM.dd"));

    private static final List<DateTimeFormatter> DATE_TIME_FORMATTERS = List.of(
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy/M/d H:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-M-d H:mm:ss"));

    private final DataFormatter dataFormatter = new DataFormatter(Locale.CHINA);

    public List<ImportedSalesOrder> parse(InputStream inputStream, String salesperson) throws IOException {
        try (Workbook workbook = WorkbookFactory.create(inputStream)) {
            Sheet sheet = workbook.getNumberOfSheets() > 0 ? workbook.getSheetAt(0) : null;
            if (sheet == null) {
                throw new IllegalArgumentException("Excel 中没有可读取的工作表");
            }

            HeaderDefinition header = findHeader(sheet);
            Map<String, MutableImportedSalesOrder> groupedOrders = new LinkedHashMap<>();

            for (int rowIndex = header.rowIndex() + 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null || isBlankRow(row, header.columns())) {
                    continue;
                }

                String orderNo = requireText(row, header.columns().get(HEADER_ORDER_NO), rowIndex, HEADER_ORDER_NO);
                LocalDate orderDate = requireDate(row, header.columns().get(HEADER_ORDER_DATE), rowIndex, HEADER_ORDER_DATE);
                String customerName = requireText(row, header.columns().get(HEADER_CUSTOMER_NAME), rowIndex, HEADER_CUSTOMER_NAME);
                String productValue = requireText(row, header.columns().get(HEADER_PRODUCT), rowIndex, HEADER_PRODUCT);
                String colorName = requireText(row, header.columns().get(HEADER_COLOR_NAME), rowIndex, HEADER_COLOR_NAME);
                String colorCode = requireText(row, header.columns().get(HEADER_COLOR_CODE), rowIndex, HEADER_COLOR_CODE);
                BigDecimal orderedQty = requireDecimal(row, header.columns().get(HEADER_ORDERED_QTY), rowIndex, HEADER_ORDERED_QTY);
                BigDecimal unitPrice = requireDecimal(row, header.columns().get(HEADER_UNIT_PRICE), rowIndex, HEADER_UNIT_PRICE);
                LocalDate deliveryDueDate = requireDate(
                        row,
                        header.columns().get(HEADER_DELIVERY_DUE_DATE),
                        rowIndex,
                        HEADER_DELIVERY_DUE_DATE);
                BigDecimal orderWeight = readOptionalDecimal(row, header.columns().get(HEADER_ORDER_WEIGHT), rowIndex, HEADER_ORDER_WEIGHT);
                BigDecimal orderAmount = readOptionalDecimal(row, header.columns().get(HEADER_ORDER_AMOUNT), rowIndex, HEADER_ORDER_AMOUNT);

                MutableImportedSalesOrder importedOrder = groupedOrders.computeIfAbsent(
                        orderNo,
                        ignored -> new MutableImportedSalesOrder(
                                orderNo,
                                orderDate,
                                customerName,
                                salesperson,
                                deliveryDueDate,
                                orderWeight,
                                orderAmount));
                importedOrder.mergeOrderFields(orderDate, customerName, salesperson, deliveryDueDate, orderWeight, orderAmount, rowIndex);
                importedOrder.addColor(productValue, colorName, colorCode, orderedQty, unitPrice);
            }

            if (groupedOrders.isEmpty()) {
                throw new IllegalArgumentException("Excel 中没有可导入的订单数据");
            }

            return groupedOrders.values().stream()
                    .map(MutableImportedSalesOrder::toImportedSalesOrder)
                    .toList();
        } catch (IllegalArgumentException exception) {
            throw exception;
        } catch (IOException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new IllegalArgumentException("无法解析销售订单 Excel 模板");
        }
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
        throw new IllegalArgumentException("Excel 模板缺少销售订单导入表头");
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

    public record ImportedSalesOrder(
            String orderNo,
            LocalDate orderDate,
            String customerCode,
            String salesperson,
            LocalDate deliveryDueDate,
            BigDecimal orderWeightKg,
            BigDecimal orderAmount,
            List<SalesOrder.Item> items) {
    }

    private static final class MutableImportedSalesOrder {
        private final String orderNo;
        private LocalDate orderDate;
        private String customerCode;
        private String salesperson;
        private LocalDate deliveryDueDate;
        private BigDecimal orderWeightKg;
        private BigDecimal orderAmount;
        private final Map<String, List<SalesOrder.Color>> colorsByStyleNo = new LinkedHashMap<>();

        private MutableImportedSalesOrder(
                String orderNo,
                LocalDate orderDate,
                String customerCode,
                String salesperson,
                LocalDate deliveryDueDate,
                BigDecimal orderWeightKg,
                BigDecimal orderAmount) {
            this.orderNo = orderNo;
            this.orderDate = orderDate;
            this.customerCode = customerCode;
            this.salesperson = salesperson;
            this.deliveryDueDate = deliveryDueDate;
            this.orderWeightKg = orderWeightKg;
            this.orderAmount = orderAmount;
        }

        private void mergeOrderFields(
                LocalDate nextOrderDate,
                String nextCustomerCode,
                String nextSalesperson,
                LocalDate nextDeliveryDueDate,
                BigDecimal nextOrderWeightKg,
                BigDecimal nextOrderAmount,
                int rowIndex) {
            ensureSame(orderDate, nextOrderDate, "下单日期", rowIndex);
            ensureSame(customerCode, nextCustomerCode, "客户名称", rowIndex);
            ensureSame(salesperson, nextSalesperson, "业务员", rowIndex);
            ensureSame(deliveryDueDate, nextDeliveryDueDate, "计划交期", rowIndex);
            if (orderWeightKg == null) {
                orderWeightKg = nextOrderWeightKg;
            } else if (nextOrderWeightKg != null) {
                ensureSame(orderWeightKg, nextOrderWeightKg, "订单重量 (kg)", rowIndex);
            }
            if (orderAmount == null) {
                orderAmount = nextOrderAmount;
            } else if (nextOrderAmount != null) {
                ensureSame(orderAmount, nextOrderAmount, "订单金额 (元)", rowIndex);
            }
        }

        private void addColor(String styleNo, String colorName, String colorCode, BigDecimal orderedQty, BigDecimal unitPrice) {
            String itemCode = styleNo + "-" + colorCode;
            colorsByStyleNo.computeIfAbsent(styleNo, key -> new ArrayList<>())
                    .add(new SalesOrder.Color(itemCode, colorName, colorCode, orderedQty, unitPrice, null));
        }

        private ImportedSalesOrder toImportedSalesOrder() {
            List<SalesOrder.Item> items = colorsByStyleNo.entrySet().stream()
                    .map(entry -> new SalesOrder.Item(entry.getKey(), "", "", "", entry.getKey(), entry.getValue()))
                    .toList();
            return new ImportedSalesOrder(
                    orderNo,
                    orderDate,
                    customerCode,
                    salesperson,
                    deliveryDueDate,
                    orderWeightKg,
                    orderAmount,
                    items);
        }

        private void ensureSame(Object currentValue, Object nextValue, String fieldName, int rowIndex) {
            if (currentValue == null || nextValue == null) {
                return;
            }
            if (!currentValue.equals(nextValue)) {
                throw new IllegalArgumentException(
                        "第 " + (rowIndex + 1) + " 行的 " + fieldName + " 与同订单前序记录不一致");
            }
        }
    }
}
