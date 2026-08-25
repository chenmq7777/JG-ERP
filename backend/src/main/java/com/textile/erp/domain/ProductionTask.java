package com.textile.erp.domain;

import com.textile.erp.shared.DecimalSupport;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

public final class ProductionTask {

    public enum Status {
        CREATED,
        IN_PROGRESS,
        COMPLETED
    }

    private final String taskNo;
    private final String salesOrderNo;
    private final String itemCode;
    private final String merchandiser;
    private final BigDecimal shortageQty;
    private final BigDecimal lossRate;
    private final BigDecimal plannedInputQty;
    private final List<OutsourceProcessReport> processReports;
    private final List<ProcessReworkRecord> processReworks;
    private Status status;

    public ProductionTask(
            String taskNo,
            String salesOrderNo,
            String itemCode,
            String merchandiser,
            BigDecimal shortageQty,
            BigDecimal lossRate,
            BigDecimal plannedInputQty) {
        this(
                taskNo,
                salesOrderNo,
                itemCode,
                merchandiser,
                shortageQty,
                lossRate,
                plannedInputQty,
                List.of(),
                List.of(),
                Status.CREATED);
    }

    private ProductionTask(
            String taskNo,
            String salesOrderNo,
            String itemCode,
            String merchandiser,
            BigDecimal shortageQty,
            BigDecimal lossRate,
            BigDecimal plannedInputQty,
            List<OutsourceProcessReport> processReports,
            List<ProcessReworkRecord> processReworks,
            Status status) {
        this.taskNo = taskNo;
        this.salesOrderNo = salesOrderNo;
        this.itemCode = itemCode;
        this.merchandiser = merchandiser;
        this.shortageQty = DecimalSupport.two(shortageQty);
        this.lossRate = lossRate;
        this.plannedInputQty = DecimalSupport.two(plannedInputQty);
        this.processReports = new ArrayList<>(processReports);
        this.processReworks = new ArrayList<>(processReworks);
        this.status = status;
    }

    public static ProductionTask restore(
            String taskNo,
            String salesOrderNo,
            String itemCode,
            String merchandiser,
            BigDecimal shortageQty,
            BigDecimal lossRate,
            BigDecimal plannedInputQty,
            List<OutsourceProcessReport> processReports,
            List<ProcessReworkRecord> processReworks,
            Status status) {
        return new ProductionTask(
                taskNo,
                salesOrderNo,
                itemCode,
                merchandiser,
                shortageQty,
                lossRate,
                plannedInputQty,
                processReports,
                processReworks,
                status);
    }

    public String taskNo() {
        return taskNo;
    }

    public String salesOrderNo() {
        return salesOrderNo;
    }

    public String itemCode() {
        return itemCode;
    }

    public String merchandiser() {
        return merchandiser;
    }

    public BigDecimal shortageQty() {
        return shortageQty;
    }

    public BigDecimal lossRate() {
        return lossRate;
    }

    public BigDecimal plannedInputQty() {
        return plannedInputQty;
    }

    public Status status() {
        return status;
    }

    public List<OutsourceProcessReport> processReports() {
        return List.copyOf(processReports);
    }

    public List<ProcessReworkRecord> processReworks() {
        return List.copyOf(processReworks);
    }

    public void addProcessReport(OutsourceProcessReport report) {
        processReports.add(report);
        status = Status.IN_PROGRESS;
    }

    public OutsourceProcessReport updateProcessReportReconciliationStatus(
            String reportNo,
            ReconciliationStatus reconciliationStatus) {
        validateReconciliationStatusTransition(reportNo, reconciliationStatus);
        for (int index = 0; index < processReports.size(); index++) {
            OutsourceProcessReport report = processReports.get(index);
            if (!report.reportNo().equals(reportNo)) {
                continue;
            }

            OutsourceProcessReport updatedReport = new OutsourceProcessReport(
                    report.reportNo(),
                    report.processType(),
                    report.finishingSubProcess(),
                    report.outsourceFactory(),
                    report.batchNo(),
                    report.inputQty(),
                    report.outputQty(),
                    report.processingFee(),
                    reconciliationStatus,
                    report.note(),
                    report.reportedAt());
            processReports.set(index, updatedReport);
            return updatedReport;
        }
        throw new IllegalArgumentException("工序上报记录不存在: " + reportNo);
    }

    public ProcessReworkRecord createProcessRework(
            String reworkNo,
            String reportNo,
            BigDecimal reworkQty,
            String initiatedBy,
            String note,
            LocalDateTime initiatedAt) {
        OutsourceProcessReport report = findProcessReport(reportNo);
        BigDecimal normalizedReworkQty = DecimalSupport.two(reworkQty);
        if (normalizedReworkQty.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("返工数量必须大于 0");
        }
        if (normalizedReworkQty.compareTo(report.outputQty()) > 0) {
            throw new IllegalArgumentException("返工数量不能大于该工序产出数量");
        }
        if (inProgressReworkQty(reportNo).add(normalizedReworkQty).compareTo(report.outputQty()) > 0) {
            throw new IllegalArgumentException("返工数量累计后不能大于该工序产出数量");
        }

        ProcessReworkRecord reworkRecord = new ProcessReworkRecord(
                reworkNo,
                reportNo,
                normalizedReworkQty,
                ProcessReworkRecord.Status.IN_PROGRESS,
                initiatedBy,
                initiatedAt,
                "",
                null,
                note);
        processReworks.add(reworkRecord);
        updateProcessReportReconciliationStatus(reportNo, ReconciliationStatus.REWORK_IN_PROGRESS);
        return reworkRecord;
    }

    public ProcessReworkRecord markProcessReworkReturned(
            String reworkNo,
            String returnedBy,
            LocalDateTime returnedAt) {
        for (int index = 0; index < processReworks.size(); index++) {
            ProcessReworkRecord reworkRecord = processReworks.get(index);
            if (!reworkRecord.reworkNo().equals(reworkNo)) {
                continue;
            }
            ProcessReworkRecord returnedRecord = reworkRecord.markReturned(returnedBy, returnedAt);
            processReworks.set(index, returnedRecord);
            updateProcessReportReconciliationStatus(
                    returnedRecord.reportNo(),
                    hasInProgressRework(returnedRecord.reportNo())
                            ? ReconciliationStatus.REWORK_IN_PROGRESS
                            : ReconciliationStatus.PENDING_RECONCILIATION_AFTER_REWORK);
            return returnedRecord;
        }
        throw new IllegalArgumentException("返工记录不存在: " + reworkNo);
    }

    public BigDecimal reworkedQtyOf(String reportNo) {
        return processReworks.stream()
                .filter(rework -> rework.reportNo().equals(reportNo))
                .map(ProcessReworkRecord::reworkQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
    }

    public BigDecimal reworkedQtyOf(String reportNo, java.util.function.Predicate<ProcessReworkRecord> filter) {
        return processReworks.stream()
                .filter(rework -> rework.reportNo().equals(reportNo))
                .filter(filter)
                .map(ProcessReworkRecord::reworkQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
    }

    public BigDecimal pendingReworkQtyOf(String reportNo) {
        return processReworks.stream()
                .filter(rework -> rework.reportNo().equals(reportNo))
                .filter(rework -> rework.status() == ProcessReworkRecord.Status.IN_PROGRESS)
                .map(ProcessReworkRecord::reworkQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
    }

    public BigDecimal reconcilableOutputQtyOf(String reportNo) {
        OutsourceProcessReport report = findProcessReport(reportNo);
        return DecimalSupport.two(report.outputQty().subtract(pendingReworkQtyOf(reportNo)));
    }

    public void complete() {
        status = Status.COMPLETED;
    }

    private void validateReconciliationStatusTransition(String reportNo, ReconciliationStatus nextStatus) {
        OutsourceProcessReport currentReport = findProcessReport(reportNo);
        ReconciliationStatus currentStatus = currentReport.reconciliationStatus();
        if (nextStatus == ReconciliationStatus.REWORK_IN_PROGRESS
                || nextStatus == ReconciliationStatus.PENDING_RECONCILIATION_AFTER_REWORK) {
            return;
        }
        if (currentStatus == ReconciliationStatus.REWORK_IN_PROGRESS
                && nextStatus == ReconciliationStatus.RECONCILED) {
            throw new IllegalArgumentException("返工中的工序不能直接标记为已对账，请先登记返工回厂");
        }
    }

    private OutsourceProcessReport findProcessReport(String reportNo) {
        return processReports.stream()
                .filter(report -> report.reportNo().equals(reportNo))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("工序上报记录不存在: " + reportNo));
    }

    private BigDecimal inProgressReworkQty(String reportNo) {
        return processReworks.stream()
                .filter(rework -> rework.reportNo().equals(reportNo))
                .filter(rework -> rework.status() == ProcessReworkRecord.Status.IN_PROGRESS)
                .map(ProcessReworkRecord::reworkQty)
                .reduce(DecimalSupport.zero(), (left, right) -> DecimalSupport.two(left.add(right)));
    }

    private boolean hasInProgressRework(String reportNo) {
        return processReworks.stream()
                .filter(rework -> rework.reportNo().equals(reportNo))
                .anyMatch(rework -> rework.status() == ProcessReworkRecord.Status.IN_PROGRESS);
    }
}
