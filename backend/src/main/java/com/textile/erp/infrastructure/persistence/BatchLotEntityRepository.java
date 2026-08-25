package com.textile.erp.infrastructure.persistence;

import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BatchLotEntityRepository extends JpaRepository<BatchLotEntity, String> {

    long countByWarehouseCodeIn(Collection<String> warehouseCodes);

    @Query("""
            select batch.warehouseCode
            from BatchLotEntity batch
            where batch.batchNo in :batchNos
            """)
    List<String> findWarehouseCodesByBatchNos(@Param("batchNos") Collection<String> batchNos);

    @Query(
            value = """
                    select b.*
                    from batch_lots b
                    join (
                        select sle.batch_no
                        from stock_ledger_entries sle
                        group by sle.batch_no
                        having sum(sle.qty_change) > 0
                    ) stocked on stocked.batch_no = b.batch_no
                    order by b.batch_no desc
                    """,
            countQuery = """
                    select count(*)
                    from (
                        select sle.batch_no
                        from stock_ledger_entries sle
                        group by sle.batch_no
                        having sum(sle.qty_change) > 0
                    ) stocked
                    """,
            nativeQuery = true)
    Page<BatchLotEntity> findDeliveryAvailableBatchLots(Pageable pageable);
}
