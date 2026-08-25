package com.textile.erp.infrastructure.persistence;

import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReworkSettlementRecordEntityRepository extends JpaRepository<ReworkSettlementRecordEntity, String> {
    Page<ReworkSettlementRecordEntity> findAllBySettlementDateBetweenOrderBySettlementDateDescSettlementNoDesc(
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable);
}
