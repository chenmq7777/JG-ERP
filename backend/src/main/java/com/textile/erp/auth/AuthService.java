package com.textile.erp.auth;

import com.textile.erp.api.ApiException;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final Map<String, Integer> BUILT_IN_PERMISSION_ORDER = buildBuiltInPermissionOrder();

    private final UserAccountRepository userAccounts;
    private final UserRoleRepository userRoles;
    private final UserWarehouseScopeRepository warehouseScopes;
    private final SmsVerificationCodeRepository smsCodes;
    private final AuthSessionRepository authSessions;
    private final AuthRoleRepository authRoles;
    private final PermissionRepository permissions;
    private final RolePermissionRepository rolePermissions;
    private final TokenCodec tokenCodec;
    private final PasswordEncoder passwordEncoder;
    private final AuthProperties authProperties;

    public AuthService(
            UserAccountRepository userAccounts,
            UserRoleRepository userRoles,
            UserWarehouseScopeRepository warehouseScopes,
            SmsVerificationCodeRepository smsCodes,
            AuthSessionRepository authSessions,
            AuthRoleRepository authRoles,
            PermissionRepository permissions,
            RolePermissionRepository rolePermissions,
            TokenCodec tokenCodec,
            PasswordEncoder passwordEncoder,
            AuthProperties authProperties) {
        this.userAccounts = userAccounts;
        this.userRoles = userRoles;
        this.warehouseScopes = warehouseScopes;
        this.smsCodes = smsCodes;
        this.authSessions = authSessions;
        this.authRoles = authRoles;
        this.permissions = permissions;
        this.rolePermissions = rolePermissions;
        this.tokenCodec = tokenCodec;
        this.passwordEncoder = passwordEncoder;
        this.authProperties = authProperties;
    }

    @Transactional
    public SmsSendResult sendSmsCode(String rawPhone, SmsScene scene) {
        String phone = PhoneNumberNormalizer.normalize(rawPhone);
        validateSmsEligibility(phone, scene);

        LocalDateTime now = LocalDateTime.now();
        smsCodes.findTopByPhoneAndSceneOrderBySentAtDesc(phone, scene).ifPresent(code -> {
            LocalDateTime nextAllowedTime = code.getSentAt().plus(authProperties.getSms().getCooldown());
            if (nextAllowedTime.isAfter(now)) {
                throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "SMS_COOLDOWN", "验证码发送过于频繁");
            }
        });

        String debugCode = "%06d".formatted((int) (Math.random() * 1_000_000));
        SmsVerificationCodeEntity entity = SmsVerificationCodeEntity.issue(
                phone,
                scene,
                tokenCodec.sha256(debugCode),
                scene.name(),
                now,
                now.plus(authProperties.getSms().getCodeTtl()));
        smsCodes.save(entity);

        if (authProperties.getSms().isTestMode()) {
            log.info("测试验证码 phone={}, scene={}, code={}", phone, scene, debugCode);
        }
        return new SmsSendResult((int) authProperties.getSms().getCooldown().getSeconds(),
                authProperties.getSms().isTestMode() ? debugCode : null);
    }

    @Transactional
    public RegisteredUserView register(String rawPhone, String smsCode, String password) {
        String phone = PhoneNumberNormalizer.normalize(rawPhone);
        validatePassword(password);
        if (userAccounts.existsByPhone(phone)) {
            throw new ApiException(HttpStatus.CONFLICT, "PHONE_ALREADY_REGISTERED", "手机号已注册");
        }
        verifySmsCode(phone, SmsScene.REGISTER, smsCode);

        UserAccountEntity account = UserAccountEntity.pendingRegistration(
                phone,
                passwordEncoder.encode(password),
                LocalDateTime.now());
        UserAccountEntity saved = userAccounts.save(account);
        return new RegisteredUserView(saved.getId(), saved.getPhone(), saved.getStatus().name());
    }

    @Transactional
    public AuthPayload loginWithPassword(String rawPhone, String password) {
        String phone = PhoneNumberNormalizer.normalize(rawPhone);
        UserAccountEntity account = userAccounts.findByPhone(phone)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "手机号或密码错误"));
        ensureActive(account);
        if (!passwordEncoder.matches(password, account.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "手机号或密码错误");
        }
        return issueLoginPayload(account);
    }

    @Transactional
    public AuthPayload loginWithSms(String rawPhone, String smsCode) {
        String phone = PhoneNumberNormalizer.normalize(rawPhone);
        UserAccountEntity account = userAccounts.findByPhone(phone)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "验证码登录失败"));
        ensureActive(account);
        verifySmsCode(phone, SmsScene.LOGIN, smsCode);
        return issueLoginPayload(account);
    }

    @Transactional
    public AuthPayload refresh(String refreshToken) {
        String refreshHash = tokenCodec.sha256(refreshToken);
        AuthSessionEntity session = authSessions.findByRefreshTokenHash(refreshHash)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "SESSION_INVALID", "登录态已失效"));
        if (session.getRevokedAt() != null || session.getRefreshExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "SESSION_INVALID", "登录态已失效");
        }

        UserAccountEntity account = userAccounts.findById(session.getUserId())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "SESSION_INVALID", "登录态已失效"));
        ensureActive(account);

        SessionTokens tokens = rotateSession(session);
        account.setLastLoginAt(LocalDateTime.now());
        userAccounts.save(account);
        return new AuthPayload(
                tokens.accessToken(),
                tokens.accessExpiresAt(),
                tokens.refreshToken(),
                tokens.refreshExpiresAt(),
                toUserProfile(account));
    }

    @Transactional
    public void logout(String accessToken, String refreshToken) {
        AuthSessionEntity session = null;
        if (accessToken != null && !accessToken.isBlank()) {
            session = authSessions.findByAccessTokenHash(tokenCodec.sha256(accessToken)).orElse(null);
        }
        if (session == null && refreshToken != null && !refreshToken.isBlank()) {
            session = authSessions.findByRefreshTokenHash(tokenCodec.sha256(refreshToken)).orElse(null);
        }
        if (session != null) {
            session.setRevokedAt(LocalDateTime.now());
            authSessions.save(session);
        }
    }

    @Transactional(readOnly = true)
    public AuthenticatedUser authenticateAccessToken(String accessToken) {
        AuthSessionEntity session = authSessions.findByAccessTokenHash(tokenCodec.sha256(accessToken))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "未登录或登录已失效"));
        if (session.getRevokedAt() != null || session.getAccessExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "未登录或登录已失效");
        }

        UserAccountEntity account = userAccounts.findById(session.getUserId())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "未登录或登录已失效"));
        ensureActive(account);
        return toAuthenticatedUser(account);
    }

    @Transactional(readOnly = true)
    public UserProfileView currentUser(AuthenticatedUser currentUser) {
        UserAccountEntity account = userAccounts.findById(currentUser.id())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "未登录或登录已失效"));
        return toUserProfile(account);
    }

    private void validateSmsEligibility(String phone, SmsScene scene) {
        if (scene == SmsScene.REGISTER) {
            if (userAccounts.existsByPhone(phone)) {
                throw new ApiException(HttpStatus.CONFLICT, "PHONE_ALREADY_REGISTERED", "手机号已注册");
            }
            return;
        }

        UserAccountEntity account = userAccounts.findByPhone(phone)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ACCOUNT_NOT_FOUND", "账号不存在"));
        ensureActive(account);
    }

    private void verifySmsCode(String phone, SmsScene scene, String rawCode) {
        SmsVerificationCodeEntity code = smsCodes.findTopByPhoneAndSceneOrderBySentAtDesc(phone, scene)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "SMS_CODE_INVALID", "验证码无效"));
        if (code.getConsumedAt() != null || code.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "SMS_CODE_EXPIRED", "验证码已过期");
        }
        if (!tokenCodec.sha256(rawCode).equals(code.getCodeHash())) {
            code.setFailedAttempts(code.getFailedAttempts() + 1);
            smsCodes.save(code);
            throw new ApiException(HttpStatus.BAD_REQUEST, "SMS_CODE_INVALID", "验证码无效");
        }
        code.setConsumedAt(LocalDateTime.now());
        smsCodes.save(code);
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < 8) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_PASSWORD", "密码长度至少为 8 位");
        }
    }

    private void ensureActive(UserAccountEntity account) {
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCOUNT_NOT_ACTIVE", "账号尚未激活");
        }
    }

    private AuthPayload issueLoginPayload(UserAccountEntity account) {
        SessionTokens tokens = createSession(account.getId());
        account.setLastLoginAt(LocalDateTime.now());
        userAccounts.save(account);
        return new AuthPayload(
                tokens.accessToken(),
                tokens.accessExpiresAt(),
                tokens.refreshToken(),
                tokens.refreshExpiresAt(),
                toUserProfile(account));
    }

    private SessionTokens createSession(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        String accessToken = tokenCodec.generateToken();
        String refreshToken = tokenCodec.generateToken();
        LocalDateTime accessExpiresAt = now.plus(authProperties.getAccessTokenTtl());
        LocalDateTime refreshExpiresAt = now.plus(authProperties.getRefreshTokenTtl());

        authSessions.save(AuthSessionEntity.issue(
                userId,
                tokenCodec.sha256(accessToken),
                tokenCodec.sha256(refreshToken),
                now,
                accessExpiresAt,
                refreshExpiresAt));
        return new SessionTokens(accessToken, refreshToken, accessExpiresAt, refreshExpiresAt);
    }

    private SessionTokens rotateSession(AuthSessionEntity session) {
        LocalDateTime now = LocalDateTime.now();
        String accessToken = tokenCodec.generateToken();
        String refreshToken = tokenCodec.generateToken();
        LocalDateTime accessExpiresAt = now.plus(authProperties.getAccessTokenTtl());
        LocalDateTime refreshExpiresAt = now.plus(authProperties.getRefreshTokenTtl());

        session.setAccessTokenHash(tokenCodec.sha256(accessToken));
        session.setRefreshTokenHash(tokenCodec.sha256(refreshToken));
        session.setAccessExpiresAt(accessExpiresAt);
        session.setRefreshExpiresAt(refreshExpiresAt);
        authSessions.save(session);
        return new SessionTokens(accessToken, refreshToken, accessExpiresAt, refreshExpiresAt);
    }

    private UserProfileView toUserProfile(UserAccountEntity account) {
        AuthContext authContext = loadAuthContext(account.getId());
        return new UserProfileView(
                account.getId(),
                account.getPhone(),
                account.getDisplayName(),
                account.getStatus().name(),
                authContext.roleSummaries(),
                authContext.permissionCodes(),
                authContext.warehouseCodes(),
                authContext.superAdmin());
    }

    private AuthenticatedUser toAuthenticatedUser(UserAccountEntity account) {
        AuthContext authContext = loadAuthContext(account.getId());
        return new AuthenticatedUser(
                account.getId(),
                account.getPhone(),
                account.getDisplayName(),
                account.getStatus(),
                authContext.roleCodes(),
                authContext.permissionCodes(),
                authContext.warehouseCodes(),
                authContext.superAdmin());
    }

    private Set<String> loadRoleCodes(Long userId) {
        return userRoles.findByUserId(userId).stream()
                .map(UserRoleEntity::getRoleCode)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Set<String> loadWarehouseCodes(Long userId) {
        return warehouseScopes.findByUserId(userId).stream()
                .map(UserWarehouseScopeEntity::getWarehouseCode)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private AuthContext loadAuthContext(Long userId) {
        Set<String> roleCodes = loadRoleCodes(userId);
        Set<String> warehouseCodes = loadWarehouseCodes(userId);
        Map<String, AuthRoleEntity> roleEntities = authRoles.findAllByRoleCodeIn(roleCodes).stream()
                .collect(Collectors.toMap(AuthRoleEntity::getRoleCode, Function.identity()));
        boolean superAdmin = roleCodes.stream()
                .map(roleEntities::get)
                .filter(java.util.Objects::nonNull)
                .anyMatch(AuthRoleEntity::isSuperAdminRole);
        Set<RoleSummaryView> roleSummaries = toRoleSummaries(roleCodes, roleEntities);
        Set<String> permissionCodes = superAdmin
                ? loadAllPermissionCodes()
                : loadRolePermissionCodes(roleCodes);
        return new AuthContext(roleCodes, roleSummaries, permissionCodes, warehouseCodes, superAdmin);
    }

    private Set<RoleSummaryView> toRoleSummaries(Set<String> roleCodes, Map<String, AuthRoleEntity> roleEntities) {
        LinkedHashSet<RoleSummaryView> roleSummaries = new LinkedHashSet<>();
        for (String roleCode : roleCodes) {
            AuthRoleEntity roleEntity = roleEntities.get(roleCode);
            String roleName = roleEntity != null ? roleEntity.getRoleName() : roleCode;
            roleSummaries.add(new RoleSummaryView(roleCode, roleName));
        }
        return roleSummaries;
    }

    private Set<String> loadRolePermissionCodes(Set<String> roleCodes) {
        LinkedHashSet<String> aggregatedCodes = new LinkedHashSet<>();
        for (String roleCode : roleCodes) {
            rolePermissions.findByRoleCode(roleCode).stream()
                    .map(RolePermissionEntity::getPermissionCode)
                    .forEach(aggregatedCodes::add);
        }
        return orderPermissionCodes(aggregatedCodes);
    }

    private Set<String> loadAllPermissionCodes() {
        return permissions.findAll().stream()
                .map(PermissionEntity::getCode)
                .collect(Collectors.collectingAndThen(
                        Collectors.toCollection(LinkedHashSet::new),
                        this::orderPermissionCodes));
    }

    private Set<String> orderPermissionCodes(Set<String> permissionCodes) {
        return permissionCodes.stream()
                .sorted((left, right) -> {
                    Integer leftOrder = BUILT_IN_PERMISSION_ORDER.get(left);
                    Integer rightOrder = BUILT_IN_PERMISSION_ORDER.get(right);
                    if (leftOrder != null && rightOrder != null) {
                        return Integer.compare(leftOrder, rightOrder);
                    }
                    if (leftOrder != null) {
                        return -1;
                    }
                    if (rightOrder != null) {
                        return 1;
                    }
                    return left.compareTo(right);
                })
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private static Map<String, Integer> buildBuiltInPermissionOrder() {
        java.util.LinkedHashMap<String, Integer> orderedIndexes = new java.util.LinkedHashMap<>();
        int index = 0;
        for (String permissionCode : BuiltInPermissionCatalog.permissionCodes()) {
            orderedIndexes.put(permissionCode, index++);
        }
        return orderedIndexes;
    }

    private record AuthContext(
            Set<String> roleCodes,
            Set<RoleSummaryView> roleSummaries,
            Set<String> permissionCodes,
            Set<String> warehouseCodes,
            boolean superAdmin) {
    }
}
