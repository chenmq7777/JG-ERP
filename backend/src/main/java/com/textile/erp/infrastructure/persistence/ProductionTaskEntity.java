package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.OutsourceProcessReport;
import com.textile.erp.domain.ProcessReworkRecord;
import com.textile.erp.domain.ProductionTask;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.List;

@Entity
@Table(name = "production_tasks")
public class ProductionTaskEntity {

    @Id
    @Column(name = "task_no", nullable = false, length = 64)
    private String taskNo;

    @Column(name = "sales_order_no", nullable = false, length = 64)
    private String salesOrderNo;

    @Column(name = "item_code", nullable = false, length = 64)
    private String itemCode;

    @Column(name = "merchandiser", nullable = false, length = 64)
    private String merchandiser;

    @Column(name = "shortage_qty", nullable = false, precision = 18, scale = 2)
    private BigDecimal shortageQty;

    @Column(name = "loss_rate", nullable = false, precision = 10, scale = 4)
    private BigDecimal lossRate;

    @Column(name = "planned_input_qty", nullable = false, precision = 18, scale = 2)
    private BigDecimal plannedInputQty;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private ProductionTask.Status status;

    @Convert(converter = ProcessReportListJsonConverter.class)
    @Column(name = "process_reports_json", nullable = false, columnDefinition = "longtext")
    private List<OutsourceProcessReport> processReports;

    @Convert(converter = ProcessReworkRecordListJsonConverter.class)
    @Column(name = "process_reworks_json", nullable = false, columnDefinition = "longtext")
    private List<ProcessReworkRecord> processReworks;

    protected ProductionTaskEntity() {
    }

    static ProductionTaskEntity fromDomain(ProductionTask task) {
        ProductionTaskEntity entity = new ProductionTaskEntity();
        entity.taskNo = task.taskNo();
        entity.salesOrderNo = task.salesOrderNo();
        entity.itemCode = task.itemCode();
        entity.merchandiser = task.merchandiser();
        entity.shortageQty = task.shortageQty();
        entity.lossRate = task.lossRate();
        entity.plannedInputQty = task.plannedInputQty();
        entity.status = task.status();
        entity.processReports = task.processReports();
        entity.processReworks = task.processReworks();
        return entity;
    }

    public ProductionTask toDomain() {
        return ProductionTask.restore(
                taskNo,
                salesOrderNo,
                itemCode,
                merchandiser,
                shortageQty,
                lossRate,
                plannedInputQty,
                processReports == null ? List.of() : processReports,
                processReworks == null ? List.of() : processReworks,
                status);
    }
}
