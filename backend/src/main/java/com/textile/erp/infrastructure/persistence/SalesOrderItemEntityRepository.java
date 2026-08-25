package com.textile.erp.infrastructure.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalesOrderItemEntityRepository extends JpaRepository<SalesOrderItemEntity, Long> {

    List<SalesOrderItemEntity> findByOrderNoOrderBySortOrderAscIdAsc(String orderNo);

    void deleteByOrderNo(String orderNo);
}
