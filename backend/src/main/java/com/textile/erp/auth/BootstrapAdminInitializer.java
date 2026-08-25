package com.textile.erp.auth;

import java.time.LocalDateTime;
import java.util.Set;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class BootstrapAdminInitializer implements ApplicationRunner {

    private static final String ADMIN_ROLE_CODE = "ADMIN";

    private final AuthProperties authProperties;
    private final UserAccountRepository userAccounts;
    private final UserRoleRepository userRoles;
    private final PasswordEncoder passwordEncoder;

    public BootstrapAdminInitializer(
            AuthProperties authProperties,
            UserAccountRepository userAccounts,
            UserRoleRepository userRoles,
            PasswordEncoder passwordEncoder) {
        this.authProperties = authProperties;
        this.userAccounts = userAccounts;
        this.userRoles = userRoles;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String phone = authProperties.getBootstrapAdmin().getPhone();
        String password = authProperties.getBootstrapAdmin().getPassword();
        if (phone == null || phone.isBlank() || password == null || password.isBlank()) {
            return;
        }

        String normalizedPhone = PhoneNumberNormalizer.normalize(phone);
        UserAccountEntity admin = userAccounts.findByPhone(normalizedPhone)
                .orElseGet(() -> userAccounts.save(UserAccountEntity.activeBootstrapAdmin(
                        normalizedPhone,
                        passwordEncoder.encode(password),
                        authProperties.getBootstrapAdmin().getDisplayName(),
                        LocalDateTime.now())));

        boolean shouldUpdate = false;
        if (admin.getDisplayName() == null || admin.getDisplayName().isBlank()) {
            admin.setDisplayName(authProperties.getBootstrapAdmin().getDisplayName());
            shouldUpdate = true;
        }
        if (admin.getStatus() != AccountStatus.ACTIVE) {
            admin.setStatus(AccountStatus.ACTIVE);
            shouldUpdate = true;
        }
        if (admin.getApprovedAt() == null) {
            admin.setApprovedAt(LocalDateTime.now());
            shouldUpdate = true;
        }
        if (shouldUpdate) {
            userAccounts.save(admin);
        }

        Set<String> roleCodes = userRoles.findByUserId(admin.getId()).stream()
                .map(UserRoleEntity::getRoleCode)
                .collect(java.util.stream.Collectors.toSet());
        if (!roleCodes.contains(ADMIN_ROLE_CODE)) {
            userRoles.save(UserRoleEntity.of(admin.getId(), ADMIN_ROLE_CODE));
        }
    }
}
