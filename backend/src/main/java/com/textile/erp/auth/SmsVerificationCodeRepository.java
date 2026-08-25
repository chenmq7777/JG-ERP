package com.textile.erp.auth;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface SmsVerificationCodeRepository extends JpaRepository<SmsVerificationCodeEntity, Long> {

    Optional<SmsVerificationCodeEntity> findTopByPhoneAndSceneOrderBySentAtDesc(String phone, SmsScene scene);
}
