package com.textile.erp.infrastructure.persistence;

import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AcceptanceRecordEntityRepository extends JpaRepository<AcceptanceRecordEntity, String> {
    Page<AcceptanceRecordEntity> findAllByAcceptanceDateBetweenOrderByAcceptanceDateDescAcceptanceNoDesc(
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable);
}
