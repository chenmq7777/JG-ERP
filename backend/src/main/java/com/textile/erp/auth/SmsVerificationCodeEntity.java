package com.textile.erp.auth;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "sms_verification_codes")
public class SmsVerificationCodeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "phone", nullable = false, length = 32)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "scene", nullable = false, length = 32)
    private SmsScene scene;

    @Column(name = "code_hash", nullable = false, length = 128)
    private String codeHash;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "sent_at", nullable = false)
    private LocalDateTime sentAt;

    @Column(name = "consumed_at")
    private LocalDateTime consumedAt;

    @Column(name = "failed_attempts", nullable = false)
    private int failedAttempts;

    @Column(name = "purpose", nullable = false, length = 64)
    private String purpose;

    protected SmsVerificationCodeEntity() {
    }

    static SmsVerificationCodeEntity issue(
            String phone,
            SmsScene scene,
            String codeHash,
            String purpose,
            LocalDateTime sentAt,
            LocalDateTime expiresAt) {
        SmsVerificationCodeEntity entity = new SmsVerificationCodeEntity();
        entity.phone = phone;
        entity.scene = scene;
        entity.codeHash = codeHash;
        entity.purpose = purpose;
        entity.sentAt = sentAt;
        entity.expiresAt = expiresAt;
        entity.failedAttempts = 0;
        return entity;
    }

    public String getPhone() {
        return phone;
    }

    public SmsScene getScene() {
        return scene;
    }

    public String getCodeHash() {
        return codeHash;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public LocalDateTime getConsumedAt() {
        return consumedAt;
    }

    public void setConsumedAt(LocalDateTime consumedAt) {
        this.consumedAt = consumedAt;
    }

    public int getFailedAttempts() {
        return failedAttempts;
    }

    public void setFailedAttempts(int failedAttempts) {
        this.failedAttempts = failedAttempts;
    }
}
