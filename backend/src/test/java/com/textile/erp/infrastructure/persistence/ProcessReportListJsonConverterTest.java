package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.ProcessType;
import com.textile.erp.domain.ReconciliationStatus;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class ProcessReportListJsonConverterTest {

    private final ProcessReportListJsonConverter converter = new ProcessReportListJsonConverter();

    @Test
    void should_read_legacy_completed_qty_json_as_input_and_output_qty() {
        String legacyJson = """
                [
                  {
                    "reportNo": "PR-001",
                    "processType": "DYEING",
                    "completedQty": 100,
                    "processingFee": 380.5,
                    "note": "历史染色记录",
                    "reportedAt": "2026-06-08T12:00:00"
                  }
                ]
                """;

        List<com.textile.erp.domain.OutsourceProcessReport> reports = assertDoesNotThrow(
                () -> converter.convertToEntityAttribute(legacyJson));

        assertThat(reports).hasSize(1);
        assertThat(reports.get(0).processType()).isEqualTo(ProcessType.DYEING);
        assertThat(reports.get(0).inputQty()).hasToString("100.00");
        assertThat(reports.get(0).outputQty()).hasToString("100.00");
        assertThat(reports.get(0).processingFee()).hasToString("380.50");
        assertThat(reports.get(0).reconciliationStatus()).isEqualTo(ReconciliationStatus.PENDING);
    }

    @Test
    void should_read_reconciliation_status_from_json() {
        String json = """
                [
                  {
                    "reportNo": "PR-002",
                    "processType": "DYEING",
                    "inputQty": 120,
                    "outputQty": 118,
                    "processingFee": 410,
                    "reconciliationStatus": "RECONCILED",
                    "note": "已完成回厂对账",
                    "reportedAt": "2026-06-08T12:00:00"
                  }
                ]
                """;

        List<com.textile.erp.domain.OutsourceProcessReport> reports = assertDoesNotThrow(
                () -> converter.convertToEntityAttribute(json));

        assertThat(reports).hasSize(1);
        assertThat(reports.get(0).reconciliationStatus()).isEqualTo(ReconciliationStatus.RECONCILED);
    }
}
