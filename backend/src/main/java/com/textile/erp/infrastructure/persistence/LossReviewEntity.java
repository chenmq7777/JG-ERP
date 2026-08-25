package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.LossReview;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "loss_reviews")
public class LossReviewEntity {

    @Id
    @Column(name = "review_no", nullable = false, length = 64)
    private String reviewNo;

    @Column(name = "sales_order_no", nullable = false, length = 64)
    private String salesOrderNo;

    @Column(name = "reviewed_by", nullable = false, length = 64)
    private String reviewedBy;

    @Column(name = "loss_rate", nullable = false, precision = 10, scale = 4)
    private BigDecimal lossRate;

    @Column(name = "total_shortage_qty", nullable = false, precision = 18, scale = 2)
    private BigDecimal totalShortageQty;

    @Column(name = "note", nullable = false, length = 255)
    private String note;

    @Column(name = "reviewed_at", nullable = false)
    private LocalDateTime reviewedAt;

    protected LossReviewEntity() {
    }

    static LossReviewEntity fromDomain(LossReview review) {
        LossReviewEntity entity = new LossReviewEntity();
        entity.reviewNo = review.reviewNo();
        entity.salesOrderNo = review.salesOrderNo();
        entity.reviewedBy = review.reviewedBy();
        entity.lossRate = review.lossRate();
        entity.totalShortageQty = review.totalShortageQty();
        entity.note = review.note();
        entity.reviewedAt = review.reviewedAt();
        return entity;
    }

    public LossReview toDomain() {
        return new LossReview(
                reviewNo,
                salesOrderNo,
                reviewedBy,
                lossRate,
                totalShortageQty,
                note,
                reviewedAt);
    }
}
