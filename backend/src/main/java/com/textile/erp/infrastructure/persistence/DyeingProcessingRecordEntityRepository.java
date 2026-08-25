package com.textile.erp.infrastructure.persistence;

import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DyeingProcessingRecordEntityRepository extends JpaRepository<DyeingProcessingRecordEntity, String> {
    Page<DyeingProcessingRecordEntity> findAllByRecordDateBetweenOrderByRecordDateDescRecordNoDesc(
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable);
}
