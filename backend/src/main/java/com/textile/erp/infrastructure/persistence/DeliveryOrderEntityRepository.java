package com.textile.erp.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeliveryOrderEntityRepository extends JpaRepository<DeliveryOrderEntity, String> {

    Page<DeliveryOrderEntity> findAllByOrderByDeliveryDateDescDeliveryNoDesc(Pageable pageable);
}
