package com.textile.erp.auth;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

record SmsSendResult(int cooldownSeconds, String debugCode) {
}

record RegisteredUserView(Long id, String phone, String status) {
}

record RoleSummaryView(String code, String name) {
}

record UserProfileView(
        Long id,
        String phone,
        String displayName,
        String status,
        Set<RoleSummaryView> roles,
        Set<String> permissions,
        Set<String> warehouseCodes,
        boolean isSuperAdmin) {

    UserProfileView {
        roles = immutableLinkedHashSet(roles);
        permissions = immutableLinkedHashSet(permissions);
        warehouseCodes = immutableLinkedHashSet(warehouseCodes);
    }

    private static <T> Set<T> immutableLinkedHashSet(Set<T> values) {
        return Collections.unmodifiableSet(new LinkedHashSet<>(values));
    }
}

record AuthPayload(
        String accessToken,
        LocalDateTime accessTokenExpiresAt,
        String refreshToken,
        LocalDateTime refreshTokenExpiresAt,
        UserProfileView user) {
}

record PendingUserView(Long id, String phone, String status, LocalDateTime createdAt) {
}

record ManagedUserView(
        Long id,
        String phone,
        String displayName,
        String status,
        Set<String> roles,
        Set<String> warehouseCodes) {
}

record SessionTokens(
        String accessToken,
        String refreshToken,
        LocalDateTime accessExpiresAt,
        LocalDateTime refreshExpiresAt) {
}
