package com.textile.erp.infrastructure.persistence;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LossReviewEntityRepository extends JpaRepository<LossReviewEntity, String> {

    Optional<LossReviewEntity> findTopBySalesOrderNoOrderByReviewedAtDescReviewNoDesc(String salesOrderNo);
}
