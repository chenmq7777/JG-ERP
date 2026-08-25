package com.textile.erp.infrastructure.persistence;

import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRecordEntityRepository extends JpaRepository<InvoiceRecordEntity, String> {
    Page<InvoiceRecordEntity> findAllByInvoiceDateBetweenOrderByInvoiceDateDescInvoiceNoDesc(
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable);
}
