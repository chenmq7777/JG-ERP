package com.textile.erp.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BatchInboundEntityRepository extends JpaRepository<BatchInboundEntity, String> {
    Page<BatchInboundEntity> findAllByOrderByInboundDateDescInboundNoDesc(Pageable pageable);
}
