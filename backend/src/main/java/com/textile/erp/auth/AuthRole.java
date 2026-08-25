package com.textile.erp.auth;

import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

@Deprecated(forRemoval = true)
public enum AuthRole {
    ADMIN,
    SALES,
    MERCHANDISER,
    WAREHOUSE,
    CLERK,
    BOSS,
    FINANCE;

    public static Set<AuthRole> fromCodes(Collection<String> codes) {
        Set<AuthRole> roles = new LinkedHashSet<>();
        for (String code : codes) {
            roles.add(AuthRole.valueOf(code));
        }
        return Set.copyOf(roles);
    }

    public static Set<String> toCodes(Collection<AuthRole> roles) {
        return roles.stream().map(Enum::name).collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));
    }

    public static boolean isValid(String code) {
        return Arrays.stream(values()).anyMatch(role -> role.name().equals(code));
    }
}
