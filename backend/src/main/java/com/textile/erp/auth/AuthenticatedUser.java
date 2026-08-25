package com.textile.erp.auth;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public record AuthenticatedUser(
        Long id,
        String phone,
        String displayName,
        AccountStatus status,
        Set<String> roleCodes,
        Set<String> permissionCodes,
        Set<String> warehouseCodes,
        boolean superAdmin) {

    public AuthenticatedUser {
        roleCodes = immutableLinkedHashSet(roleCodes);
        permissionCodes = immutableLinkedHashSet(permissionCodes);
        warehouseCodes = immutableLinkedHashSet(warehouseCodes);
    }

    public boolean hasPermission(String code) {
        return superAdmin || permissionCodes.contains(code);
    }

    public boolean hasAnyPermission(String... expectedCodes) {
        if (superAdmin) {
            return true;
        }
        for (String expectedCode : expectedCodes) {
            if (permissionCodes.contains(expectedCode)) {
                return true;
            }
        }
        return false;
    }

    private static <T> Set<T> immutableLinkedHashSet(Set<T> values) {
        return Collections.unmodifiableSet(new LinkedHashSet<>(values));
    }
}
