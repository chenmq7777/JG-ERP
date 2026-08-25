package com.textile.erp.auth;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthRoleRepository extends JpaRepository<AuthRoleEntity, String> {

    Optional<AuthRoleEntity> findByRoleCode(String roleCode);

    boolean existsByRoleCode(String roleCode);

    List<AuthRoleEntity> findAllByRoleCodeIn(Collection<String> roleCodes);

    Page<AuthRoleEntity> findAllByOrderByCreatedAtAscRoleCodeAsc(Pageable pageable);
}
