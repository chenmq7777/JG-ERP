package com.textile.erp.infrastructure.persistence;

import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RawMaterialPurchaseRecordEntityRepository extends JpaRepository<RawMaterialPurchaseRecordEntity, String> {
    Page<RawMaterialPurchaseRecordEntity> findAllByPurchaseDateBetweenOrderByPurchaseDateDescPurchaseNoDesc(
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable);
}
