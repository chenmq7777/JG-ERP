package com.textile.erp.infrastructure.persistence;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface FinancePendingReworkCandidateEntityRepository
        extends JpaRepository<FinancePendingReworkCandidateEntity, String>,
        JpaSpecificationExecutor<FinancePendingReworkCandidateEntity> {

    List<FinancePendingReworkCandidateEntity>
    findAllByInitiatedAtGreaterThanEqualAndInitiatedAtLessThanOrderByInitiatedAtDescReworkNoDesc(
            LocalDateTime start,
            LocalDateTime endExclusive);

    Page<FinancePendingReworkCandidateEntity>
    findAllByInitiatedAtGreaterThanEqualAndInitiatedAtLessThanOrderByInitiatedAtDescReworkNoDesc(
            LocalDateTime start,
            LocalDateTime endExclusive,
            Pageable pageable);
}
