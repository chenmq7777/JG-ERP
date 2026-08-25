package com.textile.erp.infrastructure.persistence;

import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FinishingProcessingRecordEntityRepository extends JpaRepository<FinishingProcessingRecordEntity, String> {
    Page<FinishingProcessingRecordEntity> findAllByRecordDateBetweenOrderByRecordDateDescRecordNoDesc(
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable);
}
