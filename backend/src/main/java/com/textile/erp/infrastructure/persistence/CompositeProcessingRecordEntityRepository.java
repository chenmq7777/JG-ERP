package com.textile.erp.infrastructure.persistence;

import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompositeProcessingRecordEntityRepository extends JpaRepository<CompositeProcessingRecordEntity, String> {
    Page<CompositeProcessingRecordEntity> findAllByRecordDateBetweenOrderByRecordDateDescRecordNoDesc(
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable);
}
