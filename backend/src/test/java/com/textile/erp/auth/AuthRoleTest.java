package com.textile.erp.auth;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SuppressWarnings("removal")
class AuthRoleTest {

    @Test
    void should_validate_builtin_boss_and_clerk_role_codes() {
        assertTrue(AuthRole.isValid("BOSS"));
        assertTrue(AuthRole.isValid("CLERK"));
    }

    @Test
    void should_convert_builtin_boss_and_clerk_codes_to_role_values() {
        Set<String> roleCodes = AuthRole.fromCodes(List.of("BOSS", "CLERK"))
                .stream()
                .map(Enum::name)
                .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));

        assertEquals(Set.of("BOSS", "CLERK"), roleCodes);
    }
}
