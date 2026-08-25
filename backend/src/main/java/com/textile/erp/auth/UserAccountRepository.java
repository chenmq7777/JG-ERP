package com.textile.erp.auth;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

interface UserAccountRepository extends JpaRepository<UserAccountEntity, Long> {

    Optional<UserAccountEntity> findByPhone(String phone);

    boolean existsByPhone(String phone);

    List<UserAccountEntity> findByStatusOrderByCreatedAtAsc(AccountStatus status);

    List<UserAccountEntity> findByStatusNotOrderByCreatedAtAsc(AccountStatus status);

    Page<UserAccountEntity> findByStatus(AccountStatus status, Pageable pageable);

    Page<UserAccountEntity> findByStatusNot(AccountStatus status, Pageable pageable);
}
