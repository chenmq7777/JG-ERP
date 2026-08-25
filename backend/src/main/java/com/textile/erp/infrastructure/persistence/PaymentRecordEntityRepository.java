package com.textile.erp.infrastructure.persistence;

import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaymentRecordEntityRepository extends JpaRepository<PaymentRecordEntity, String> {
    interface VoucherLinkProjection {
        String getLinkType();

        String getDocumentNo();

        String getRelatedVoucherNo();

        LocalDate getLinkDate();
    }

    Page<PaymentRecordEntity> findAllByPaymentDateBetweenOrderByPaymentDateDescPaymentNoDesc(
            java.time.LocalDate startDate,
            java.time.LocalDate endDate,
            Pageable pageable);

    @Query(
            value = """
                    select t.link_type as linkType,
                           t.document_no as documentNo,
                           t.related_voucher_no as relatedVoucherNo,
                           t.link_date as linkDate
                    from (
                        select 'PAYMENT' as link_type,
                               pr.payment_no as document_no,
                               pr.related_voucher_no as related_voucher_no,
                               pr.payment_date as link_date
                        from payment_records pr
                        where pr.related_voucher_no = :voucherNo
                          and pr.payment_date between :startDate and :endDate
                        union all
                        select 'INVOICE_RECEIPT' as link_type,
                               irr.receipt_no as document_no,
                               irr.related_voucher_no as related_voucher_no,
                               irr.receipt_date as link_date
                        from invoice_receipt_records irr
                        where irr.related_voucher_no = :voucherNo
                          and irr.receipt_date between :startDate and :endDate
                    ) t
                    order by t.link_date desc, t.document_no desc
                    """,
            countQuery = """
                    select count(*)
                    from (
                        select pr.payment_no as document_no
                        from payment_records pr
                        where pr.related_voucher_no = :voucherNo
                          and pr.payment_date between :startDate and :endDate
                        union all
                        select irr.receipt_no as document_no
                        from invoice_receipt_records irr
                        where irr.related_voucher_no = :voucherNo
                          and irr.receipt_date between :startDate and :endDate
                    ) t
                    """,
            nativeQuery = true)
    Page<VoucherLinkProjection> findVoucherLinks(
            @Param("voucherNo") String voucherNo,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable);
}
