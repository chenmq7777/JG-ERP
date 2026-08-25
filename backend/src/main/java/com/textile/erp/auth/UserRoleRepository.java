package com.textile.erp.auth;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRoleRepository extends JpaRepository<UserRoleEntity, Long> {

    List<UserRoleEntity> findByUserId(Long userId);

    boolean existsByRoleCode(String roleCode);

    boolean existsByUserIdAndRoleCode(Long userId, String roleCode);

    void deleteByUserId(Long userId);
}
