package com.textile.erp.auth;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface UserWarehouseScopeRepository extends JpaRepository<UserWarehouseScopeEntity, Long> {

    List<UserWarehouseScopeEntity> findByUserId(Long userId);

    void deleteByUserId(Long userId);
}
