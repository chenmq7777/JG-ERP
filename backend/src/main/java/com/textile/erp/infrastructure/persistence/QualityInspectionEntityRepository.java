package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.QualityInspection;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QualityInspectionEntityRepository extends JpaRepository<QualityInspectionEntity, String> {

    Optional<QualityInspectionEntity> findByTaskNoAndStatus(String taskNo, QualityInspection.Status status);

    Page<QualityInspectionEntity> findAllByStatusOrderByInspectionDateDescInspectionNoDesc(
            QualityInspection.Status status,
            Pageable pageable);
}
