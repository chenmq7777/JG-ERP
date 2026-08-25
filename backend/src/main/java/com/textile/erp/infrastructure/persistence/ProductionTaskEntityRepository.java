package com.textile.erp.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductionTaskEntityRepository extends JpaRepository<ProductionTaskEntity, String> {

    long countByMerchandiser(String merchandiser);

    long countByTaskNoAndMerchandiser(String taskNo, String merchandiser);

    Page<ProductionTaskEntity> findAllByOrderByTaskNoDesc(Pageable pageable);
}
