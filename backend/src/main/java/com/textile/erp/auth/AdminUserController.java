package com.textile.erp.auth;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.textile.erp.api.PageResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import java.util.Set;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AuthorizationService authorizationService;
    private final AdminUserService adminUserService;

    public AdminUserController(AuthorizationService authorizationService, AdminUserService adminUserService) {
        this.authorizationService = authorizationService;
        this.adminUserService = adminUserService;
    }

    @GetMapping("/pending")
    public List<PendingUserView> listPendingUsers() {
        authorizationService.requirePermission("account:user:pending:list");
        return adminUserService.listPendingUsers();
    }

    @GetMapping("/pending/page")
    public PageResponse<PendingUserView> listPendingUsersPage(
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "1") int page,
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission("account:user:pending:list");
        return adminUserService.listPendingUsersPage(page, size);
    }

    @GetMapping
    public List<ManagedUserView> listManagedUsers() {
        authorizationService.requirePermission("account:user:list");
        return adminUserService.listManagedUsers();
    }

    @GetMapping("/page")
    public PageResponse<ManagedUserView> listManagedUsersPage(
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "1") int page,
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission("account:user:list");
        return adminUserService.listManagedUsersPage(page, size);
    }

    @PostMapping("/{userId}/approve")
    public ManagedUserView approveUser(@PathVariable Long userId, @Valid @RequestBody ApproveUserRequest request) {
        authorizationService.requirePermission("account:user:approve");
        return adminUserService.approveUser(
                userId,
                request.displayName(),
                request.roleCodes(),
                request.warehouseCodes());
    }

    @PostMapping("/{userId}/reject")
    public ManagedUserView rejectUser(@PathVariable Long userId) {
        authorizationService.requirePermission("account:user:reject");
        return adminUserService.rejectUser(userId);
    }

    @PostMapping("/{userId}/disable")
    public ManagedUserView disableUser(@PathVariable Long userId) {
        authorizationService.requirePermission("account:user:disable");
        return adminUserService.disableUser(userId);
    }

    @PostMapping("/{userId}/enable")
    public ManagedUserView enableUser(@PathVariable Long userId) {
        authorizationService.requirePermission("account:user:enable");
        return adminUserService.enableUser(userId);
    }

    @PutMapping("/{userId}/assignment")
    public ManagedUserView updateUserAssignment(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserAssignmentRequest request) {
        authorizationService.requirePermission("account:user:update");
        return adminUserService.updateUserAssignment(
                userId,
                request.displayName(),
                request.roleCodes(),
                request.warehouseCodes());
    }

    public record ApproveUserRequest(
            @NotBlank(message = "显示名称不能为空") String displayName,
            @JsonAlias("roles")
            @NotEmpty(message = "至少分配一个角色") Set<String> roleCodes,
            Set<String> warehouseCodes) {

        public Set<String> roleCodes() {
            return roleCodes == null ? Set.of() : roleCodes;
        }

        public Set<String> warehouseCodes() {
            return warehouseCodes == null ? Set.of() : warehouseCodes;
        }
    }

    public record UpdateUserAssignmentRequest(
            @NotBlank(message = "显示名称不能为空") String displayName,
            @JsonAlias("roles")
            @NotEmpty(message = "至少分配一个角色") Set<String> roleCodes,
            Set<String> warehouseCodes) {

        public Set<String> roleCodes() {
            return roleCodes == null ? Set.of() : roleCodes;
        }

        public Set<String> warehouseCodes() {
            return warehouseCodes == null ? Set.of() : warehouseCodes;
        }
    }
}
