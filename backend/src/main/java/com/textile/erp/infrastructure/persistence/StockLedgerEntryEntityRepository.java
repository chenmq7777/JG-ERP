package com.textile.erp.infrastructure.persistence;

import java.util.Collection;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StockLedgerEntryEntityRepository extends JpaRepository<StockLedgerEntryEntity, String> {

    @Query("select coalesce(sum(entry.qtyChange), 0) from StockLedgerEntryEntity entry where entry.batchNo = :batchNo")
    BigDecimal sumQtyByBatchNo(@Param("batchNo") String batchNo);

    @Query("""
            select coalesce(sum(entry.qtyChange), 0)
            from StockLedgerEntryEntity entry
            where entry.itemCode = :itemCode and entry.warehouseCode = :warehouseCode
            """)
    BigDecimal sumQtyByItemAndWarehouse(
            @Param("itemCode") String itemCode,
            @Param("warehouseCode") String warehouseCode);

    @Query("""
            select coalesce(sum(entry.qtyChange), 0)
            from StockLedgerEntryEntity entry
            where entry.itemCode = :itemCode and entry.warehouseCode in :warehouseCodes
            """)
    BigDecimal sumQtyByItemAndWarehouses(
            @Param("itemCode") String itemCode,
            @Param("warehouseCodes") Collection<String> warehouseCodes);
}
