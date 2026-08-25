package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.ProductionAssignment;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "production_assignments")
public class ProductionAssignmentEntity {

    @Id
    @Column(name = "assignment_no", nullable = false, length = 64)
    private String assignmentNo;

    @Column(name = "sales_order_no", nullable = false, length = 64)
    private String salesOrderNo;

    @Column(name = "loss_review_no", nullable = false, length = 64)
    private String lossReviewNo;

    @Column(name = "instruction_sheet_no", nullable = false, length = 64)
    private String instructionSheetNo;

    @Column(name = "embryo_detail_no", nullable = false, length = 64)
    private String embryoDetailNo;

    @Column(name = "issued_by", nullable = false, length = 64)
    private String issuedBy;

    @Column(name = "merchandiser", nullable = false, length = 64)
    private String merchandiser;

    @Column(name = "loss_rate", nullable = false, precision = 10, scale = 4)
    private BigDecimal lossRate;

    @Column(name = "total_shortage_qty", nullable = false, precision = 18, scale = 2)
    private BigDecimal totalShortageQty;

    @Column(name = "total_planned_input_qty", nullable = false, precision = 18, scale = 2)
    private BigDecimal totalPlannedInputQty;

    @Column(name = "note", nullable = false, length = 255)
    private String note;

    @Column(name = "issued_at", nullable = false)
    private LocalDateTime issuedAt;

    protected ProductionAssignmentEntity() {
    }

    static ProductionAssignmentEntity fromDomain(ProductionAssignment assignment) {
        ProductionAssignmentEntity entity = new ProductionAssignmentEntity();
        entity.assignmentNo = assignment.assignmentNo();
        entity.salesOrderNo = assignment.salesOrderNo();
        entity.lossReviewNo = assignment.lossReviewNo();
        entity.instructionSheetNo = assignment.instructionSheetNo();
        entity.embryoDetailNo = assignment.embryoDetailNo();
        entity.issuedBy = assignment.issuedBy();
        entity.merchandiser = assignment.merchandiser();
        entity.lossRate = assignment.lossRate();
        entity.totalShortageQty = assignment.totalShortageQty();
        entity.totalPlannedInputQty = assignment.totalPlannedInputQty();
        entity.note = assignment.note();
        entity.issuedAt = assignment.issuedAt();
        return entity;
    }

    public ProductionAssignment toDomain() {
        return new ProductionAssignment(
                assignmentNo,
                salesOrderNo,
                lossReviewNo,
                instructionSheetNo,
                embryoDetailNo,
                issuedBy,
                merchandiser,
                lossRate,
                totalShortageQty,
                totalPlannedInputQty,
                note,
                issuedAt);
    }
}
