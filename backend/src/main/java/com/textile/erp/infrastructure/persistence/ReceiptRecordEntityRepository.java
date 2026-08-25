package com.textile.erp.infrastructure.persistence;

import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReceiptRecordEntityRepository extends JpaRepository<ReceiptRecordEntity, String> {
    interface InvoiceLinkProjection {
        String getLinkType();

        String getDocumentNo();

        String getRelatedInvoiceNo();

        LocalDate getLinkDate();
    }

    Page<ReceiptRecordEntity> findAllByReceiptDateBetweenOrderByReceiptDateDescReceiptNoDesc(
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable);

    @Query(
            value = """
                    select t.link_type as linkType,
                           t.document_no as documentNo,
                           t.related_invoice_no as relatedInvoiceNo,
                           t.link_date as linkDate
                    from (
                        select 'RECEIPT' as link_type,
                               rr.receipt_no as document_no,
                               rr.related_invoice_no as related_invoice_no,
                               rr.receipt_date as link_date
                        from receipt_records rr
                        where rr.related_invoice_no = :invoiceNo
                          and rr.receipt_date between :startDate and :endDate
                        union all
                        select 'ACCEPTANCE' as link_type,
                               ar.acceptance_no as document_no,
                               ar.related_invoice_no as related_invoice_no,
                               ar.acceptance_date as link_date
                        from acceptance_records ar
                        where ar.related_invoice_no = :invoiceNo
                          and ar.acceptance_date between :startDate and :endDate
                    ) t
                    order by t.link_date desc, t.document_no desc
                    """,
            countQuery = """
                    select count(*)
                    from (
                        select rr.receipt_no as document_no
                        from receipt_records rr
                        where rr.related_invoice_no = :invoiceNo
                          and rr.receipt_date between :startDate and :endDate
                        union all
                        select ar.acceptance_no as document_no
                        from acceptance_records ar
                        where ar.related_invoice_no = :invoiceNo
                          and ar.acceptance_date between :startDate and :endDate
                    ) t
                    """,
            nativeQuery = true)
    Page<InvoiceLinkProjection> findInvoiceLinks(
            @Param("invoiceNo") String invoiceNo,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            Pageable pageable);
}
