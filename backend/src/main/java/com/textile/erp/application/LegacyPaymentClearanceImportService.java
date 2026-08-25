package com.textile.erp.application;

import com.textile.erp.domain.ExpenseCategory;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class LegacyPaymentClearanceImportService {

    private final InvoiceReceiptHistoryImportService invoiceReceiptHistoryImportService;

    public LegacyPaymentClearanceImportService(InvoiceReceiptHistoryImportService invoiceReceiptHistoryImportService) {
        this.invoiceReceiptHistoryImportService = invoiceReceiptHistoryImportService;
    }

    public LegacyPaymentClearanceImportParseResult parse(InputStream inputStream) throws IOException {
        InvoiceReceiptHistoryImportService.InvoiceReceiptHistoryImportParseResult parsed =
                invoiceReceiptHistoryImportService.parseIncludingUninvoiced(inputStream);

        List<ImportedLegacyPaymentClearanceRow> rows = new ArrayList<>();
        for (InvoiceReceiptHistoryImportService.ImportedInvoiceReceiptHistoryRow row : parsed.receipts()) {
            rows.add(new ImportedLegacyPaymentClearanceRow(
                    row.sheetName(),
                    row.sourceRowNo(),
                    row.receiptDate(),
                    row.vendorName(),
                    row.amount(),
                    toExpenseCategory(row.category()),
                    row.category(),
                    row.invoiceStatus(),
                    row.remark()));
        }
        return new LegacyPaymentClearanceImportParseResult(parsed.sheetName(), parsed.totalRows(), List.copyOf(rows));
    }

    private ExpenseCategory toExpenseCategory(String category) {
        String normalized = category == null ? "" : category.trim();
        if (normalized.contains("加工")) {
            return ExpenseCategory.PROCESSING;
        }
        if (normalized.contains("运") || normalized.contains("物流")) {
            return ExpenseCategory.LOGISTICS;
        }
        return ExpenseCategory.OTHER;
    }

    public record LegacyPaymentClearanceImportParseResult(
            String sheetName,
            int totalRows,
            List<ImportedLegacyPaymentClearanceRow> rows) {
    }

    public record ImportedLegacyPaymentClearanceRow(
            String sheetName,
            int sourceRowNo,
            LocalDate paymentDate,
            String vendorName,
            BigDecimal amount,
            ExpenseCategory expenseCategory,
            String category,
            String invoiceStatus,
            String remark) {
    }
}
