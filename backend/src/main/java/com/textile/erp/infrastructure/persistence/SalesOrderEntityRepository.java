package com.textile.erp.infrastructure.persistence;

import com.textile.erp.domain.SalesOrder;
import java.util.Collection;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SalesOrderEntityRepository extends JpaRepository<SalesOrderEntity, String> {

    interface OrderProfitOrderNoProjection {
        String getOrderNo();
    }

    long countBySalesperson(String salesperson);

    Optional<SalesOrderEntity> findTopByOrderNoStartingWithOrderByOrderNoDesc(String prefix);

    Page<SalesOrderEntity> findAllByOrderByOrderDateDescOrderNoDesc(Pageable pageable);

    Page<SalesOrderEntity> findAllByStatusOrderByOrderDateDescOrderNoDesc(SalesOrder.Status status, Pageable pageable);

    @Query("""
            select so
            from SalesOrderEntity so
            where so.status in :statuses
            order by so.orderDate desc, so.orderNo desc
            """)
    Page<SalesOrderEntity> findAllByStatusInForDeliveryWorkbench(
            @Param("statuses") Collection<SalesOrder.Status> statuses,
            Pageable pageable);

    @Query("""
            select so
            from SalesOrderEntity so
            where so.status = :status
              and not exists (
                select lr.reviewNo
                from LossReviewEntity lr
                where lr.salesOrderNo = so.orderNo
              )
            order by so.orderDate desc, so.orderNo desc
            """)
    Page<SalesOrderEntity> findDeliveryPlanningOrders(
            @Param("status") SalesOrder.Status status,
            Pageable pageable);

    @Query("""
            select so
            from SalesOrderEntity so
            where so.status = :status
              and not exists (
                select lr.reviewNo
                from LossReviewEntity lr
                where lr.salesOrderNo = so.orderNo
              )
            order by so.orderDate desc, so.orderNo desc
            """)
    Page<SalesOrderEntity> findPendingLossReviewOrders(
            @Param("status") SalesOrder.Status status,
            Pageable pageable);

    @Query("""
            select so
            from SalesOrderEntity so
            where so.status = :status
              and exists (
                select lr.reviewNo
                from LossReviewEntity lr
                where lr.salesOrderNo = so.orderNo
              )
            order by so.orderDate desc, so.orderNo desc
            """)
    Page<SalesOrderEntity> findReadyToIssueOrders(
            @Param("status") SalesOrder.Status status,
            Pageable pageable);

    @Query(
            value = """
                    select t.order_no as orderNo
                    from (
                        select ir.sales_order_no as order_no
                        from invoice_records ir
                        where ir.invoice_date between :startDate and :endDate
                        union
                        select rmp.order_no as order_no
                        from raw_material_purchase_records rmp
                        where rmp.purchase_date between :startDate and :endDate
                        union
                        select gf.order_no as order_no
                        from greige_fabric_records gf
                        where gf.record_date between :startDate and :endDate
                        union
                        select dp.order_no as order_no
                        from dyeing_processing_records dp
                        where dp.record_date between :startDate and :endDate
                        union
                        select fp.order_no as order_no
                        from finishing_processing_records fp
                        where fp.record_date between :startDate and :endDate
                        union
                        select cp.order_no as order_no
                        from composite_processing_records cp
                        where cp.record_date between :startDate and :endDate
                        union
                        select pt.sales_order_no as order_no
                        from ap_vouchers av
                        join production_tasks pt on pt.task_no = av.task_no
                        where av.accounting_date between :startDate and :endDate
                    ) t
                    where t.order_no is not null and t.order_no <> ''
                    order by t.order_no desc
                    """,
            countQuery = """
                    select count(*)
                    from (
                        select ir.sales_order_no as order_no
                        from invoice_records ir
                        where ir.invoice_date between :startDate and :endDate
                        union
                        select rmp.order_no as order_no
                        from raw_material_purchase_records rmp
                        where rmp.purchase_date between :startDate and :endDate
                        union
                        select gf.order_no as order_no
                        from greige_fabric_records gf
                        where gf.record_date between :startDate and :endDate
                        union
                        select dp.order_no as order_no
                        from dyeing_processing_records dp
                        where dp.record_date between :startDate and :endDate
                        union
                        select fp.order_no as order_no
                        from finishing_processing_records fp
                        where fp.record_date between :startDate and :endDate
                        union
                        select cp.order_no as order_no
                        from composite_processing_records cp
                        where cp.record_date between :startDate and :endDate
                        union
                        select pt.sales_order_no as order_no
                        from ap_vouchers av
                        join production_tasks pt on pt.task_no = av.task_no
                        where av.accounting_date between :startDate and :endDate
                    ) t
                    where t.order_no is not null and t.order_no <> ''
                    """,
            nativeQuery = true)
    Page<OrderProfitOrderNoProjection> findOrderProfitOrderNos(
            @Param("startDate") java.time.LocalDate startDate,
            @Param("endDate") java.time.LocalDate endDate,
            Pageable pageable);
}
