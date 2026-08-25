package com.textile.erp.infrastructure.persistence;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalesOrderColorEntityRepository extends JpaRepository<SalesOrderColorEntity, Long> {

    List<SalesOrderColorEntity> findByItemIdInOrderBySortOrderAscIdAsc(Collection<Long> itemIds);

    void deleteByItemIdIn(Collection<Long> itemIds);
}
