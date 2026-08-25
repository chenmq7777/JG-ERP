package com.textile.erp.auth;

import com.textile.erp.api.ApiException;
import com.textile.erp.api.PageResponse;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminUserService {

    private final UserAccountRepository userAccounts;
    private final UserRoleRepository userRoles;
    private final UserWarehouseScopeRepository warehouseScopes;
    private final AuthSessionRepository authSessions;
    private final AuthRoleRepository authRoles;

    public AdminUserService(
            UserAccountRepository userAccounts,
            UserRoleRepository userRoles,
            UserWarehouseScopeRepository warehouseScopes,
            AuthSessionRepository authSessions,
            AuthRoleRepository authRoles) {
        this.userAccounts = userAccounts;
        this.userRoles = userRoles;
        this.warehouseScopes = warehouseScopes;
        this.authSessions = authSessions;
        this.authRoles = authRoles;
    }

    @Transactional(readOnly = true)
    public List<PendingUserView> listPendingUsers() {
        return userAccounts.findByStatusOrderByCreatedAtAsc(AccountStatus.PENDING_REVIEW).stream()
                .map(user -> new PendingUserView(
                        user.getId(),
                        user.getPhone(),
                        user.getStatus().name(),
                        user.getCreatedAt()))
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<PendingUserView> listPendingUsersPage(int page, int size) {
        var pageResult = userAccounts.findByStatus(
                AccountStatus.PENDING_REVIEW,
                PageRequest.of(page - 1, size, org.springframework.data.domain.Sort.by("createdAt").ascending()));
        return new PageResponse<>(
                pageResult.getContent().stream()
                        .map(user -> new PendingUserView(
                                user.getId(),
                                user.getPhone(),
                                user.getStatus().name(),
                                user.getCreatedAt()))
                        .toList(),
                page,
                size,
                pageResult.getTotalElements(),
                pageResult.getTotalPages());
    }

    @Transactional(readOnly = true)
    public List<ManagedUserView> listManagedUsers() {
        return userAccounts.findByStatusNotOrderByCreatedAtAsc(AccountStatus.PENDING_REVIEW).stream()
                .map(user -> toManagedUser(user, loadRoles(user.getId()), loadWarehouses(user.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public PageResponse<ManagedUserView> listManagedUsersPage(int page, int size) {
        var pageResult = userAccounts.findByStatusNot(
                AccountStatus.PENDING_REVIEW,
                PageRequest.of(page - 1, size, org.springframework.data.domain.Sort.by("createdAt").ascending()));
        return new PageResponse<>(
                pageResult.getContent().stream()
                        .map(user -> toManagedUser(user, loadRoles(user.getId()), loadWarehouses(user.getId())))
                        .toList(),
                page,
                size,
                pageResult.getTotalElements(),
                pageResult.getTotalPages());
    }

    @Transactional
    public ManagedUserView approveUser(Long userId, String displayName, Set<String> roleCodes, Set<String> warehouseCodes) {
        String normalizedDisplayName = normalizeDisplayName(displayName, "审核时必须填写显示名称");
        LinkedHashSet<String> normalizedRoleCodes = normalizeRoleCodes(roleCodes);
        LinkedHashSet<String> normalizedWarehouseCodes = normalizeWarehouseCodes(warehouseCodes);
        validateRoleCodes(normalizedRoleCodes);

        UserAccountEntity user = userAccounts.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "用户不存在"));
        user.setDisplayName(normalizedDisplayName);
        user.setStatus(AccountStatus.ACTIVE);
        user.setApprovedAt(LocalDateTime.now());
        user.setDisabledAt(null);
        userAccounts.save(user);

        replaceRoles(userId, normalizedRoleCodes);
        replaceWarehouses(userId, normalizedWarehouseCodes);
        return toManagedUser(user, normalizedRoleCodes, normalizedWarehouseCodes);
    }

    @Transactional
    public ManagedUserView updateUserAssignment(Long userId, String displayName, Set<String> roleCodes, Set<String> warehouseCodes) {
        String normalizedDisplayName = normalizeDisplayName(displayName, "更新账号时必须填写显示名称");
        LinkedHashSet<String> normalizedRoleCodes = normalizeRoleCodes(roleCodes);
        LinkedHashSet<String> normalizedWarehouseCodes = normalizeWarehouseCodes(warehouseCodes);
        validateRoleCodes(normalizedRoleCodes);

        UserAccountEntity user = requireManagedUser(userId);
        assertUserMutable(userId);

        user.setDisplayName(normalizedDisplayName);
        userAccounts.save(user);
        replaceRoles(userId, normalizedRoleCodes);
        replaceWarehouses(userId, normalizedWarehouseCodes);
        return toManagedUser(user, normalizedRoleCodes, normalizedWarehouseCodes);
    }

    @Transactional
    public ManagedUserView rejectUser(Long userId) {
        UserAccountEntity user = userAccounts.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "用户不存在"));
        user.setStatus(AccountStatus.REJECTED);
        userAccounts.save(user);
        revokeUserSessions(userId);
        return toManagedUser(user, loadRoles(userId), loadWarehouses(userId));
    }

    @Transactional
    public ManagedUserView disableUser(Long userId) {
        UserAccountEntity user = requireManagedUser(userId);
        assertUserMutable(userId);
        if (user.getStatus() != AccountStatus.ACTIVE) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_USER_STATUS", "只有激活账号才可停用");
        }
        user.setStatus(AccountStatus.DISABLED);
        user.setDisabledAt(LocalDateTime.now());
        userAccounts.save(user);
        revokeUserSessions(userId);
        return toManagedUser(user, loadRoles(userId), loadWarehouses(userId));
    }

    @Transactional
    public ManagedUserView enableUser(Long userId) {
        UserAccountEntity user = requireManagedUser(userId);
        assertUserMutable(userId);
        if (user.getStatus() != AccountStatus.DISABLED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_USER_STATUS", "只有停用账号才可启用");
        }
        user.setStatus(AccountStatus.ACTIVE);
        user.setDisabledAt(null);
        userAccounts.save(user);
        return toManagedUser(user, loadRoles(userId), loadWarehouses(userId));
    }

    private void replaceRoles(Long userId, Set<String> roleCodes) {
        userRoles.deleteByUserId(userId);
        userRoles.flush();
        roleCodes.forEach(roleCode -> userRoles.save(UserRoleEntity.of(userId, roleCode)));
    }

    private void replaceWarehouses(Long userId, Set<String> warehouseCodes) {
        warehouseScopes.deleteByUserId(userId);
        warehouseScopes.flush();
        warehouseCodes.forEach(code -> warehouseScopes.save(UserWarehouseScopeEntity.of(userId, code)));
    }

    private void revokeUserSessions(Long userId) {
        authSessions.findByUserIdAndRevokedAtIsNull(userId).forEach(session -> session.setRevokedAt(LocalDateTime.now()));
    }

    private ManagedUserView toManagedUser(UserAccountEntity user, Set<String> roleCodes, Set<String> warehouseCodes) {
        return new ManagedUserView(
                user.getId(),
                user.getPhone(),
                user.getDisplayName(),
                user.getStatus().name(),
                roleCodes,
                warehouseCodes);
    }

    private UserAccountEntity requireManagedUser(Long userId) {
        UserAccountEntity user = userAccounts.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "用户不存在"));
        if (user.getStatus() == AccountStatus.PENDING_REVIEW) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "USER_NOT_MANAGED", "待审核用户请通过审核流程分配角色");
        }
        return user;
    }

    private void assertUserMutable(Long userId) {
        Set<String> roleCodes = loadRoles(userId);
        boolean protectedUser = authRoles.findAllByRoleCodeIn(roleCodes).stream()
                .anyMatch(AuthRoleEntity::isSuperAdminRole);
        if (protectedUser) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "SYSTEM_USER_READ_ONLY", "系统管理员账号不支持修改状态或角色");
        }
    }

    private Set<String> loadRoles(Long userId) {
        return userRoles.findByUserId(userId).stream()
                .map(UserRoleEntity::getRoleCode)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Set<String> loadWarehouses(Long userId) {
        return warehouseScopes.findByUserId(userId).stream()
                .map(UserWarehouseScopeEntity::getWarehouseCode)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private String normalizeDisplayName(String displayName, String message) {
        if (displayName == null || displayName.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_DISPLAY_NAME", message);
        }
        return displayName.trim();
    }

    private LinkedHashSet<String> normalizeRoleCodes(Set<String> roleCodes) {
        if (roleCodes == null || roleCodes.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_ROLE_ASSIGNMENT", "至少要分配一个角色");
        }
        return roleCodes.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(code -> !code.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private LinkedHashSet<String> normalizeWarehouseCodes(Set<String> warehouseCodes) {
        if (warehouseCodes == null) {
            return new LinkedHashSet<>();
        }
        return warehouseCodes.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(code -> !code.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private void validateRoleCodes(Set<String> roleCodes) {
        List<String> existingRoleCodes = authRoles.findAllByRoleCodeIn(roleCodes).stream()
                .map(AuthRoleEntity::getRoleCode)
                .toList();
        LinkedHashSet<String> missingRoleCodes = roleCodes.stream()
                .filter(code -> !existingRoleCodes.contains(code))
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (!missingRoleCodes.isEmpty()) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_ROLE_ASSIGNMENT",
                    "存在无效角色编码: " + String.join(", ", missingRoleCodes));
        }
    }
}
