package com.textile.erp.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Set;
import com.textile.erp.api.PageResponse;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/admin")
public class RoleAdminController {

    private final AuthorizationService authorizationService;
    private final RoleAdminService roleAdminService;

    public RoleAdminController(AuthorizationService authorizationService, RoleAdminService roleAdminService) {
        this.authorizationService = authorizationService;
        this.roleAdminService = roleAdminService;
    }

    @GetMapping("/roles")
    public List<RoleAdminService.RoleDetailsView> listRoles() {
        authorizationService.requirePermission("role:list");
        return roleAdminService.listRoles();
    }

    @GetMapping("/roles/page")
    public PageResponse<RoleAdminService.RoleDetailsView> listRolesPage(
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "1") int page,
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "20") int size) {
        authorizationService.requirePermission("role:list");
        return roleAdminService.listRolesPage(page, size);
    }

    @PostMapping("/roles")
    @ResponseStatus(HttpStatus.CREATED)
    public RoleAdminService.RoleDetailsView createRole(@Valid @RequestBody CreateRoleRequest request) {
        authorizationService.requirePermission("role:create");
        return roleAdminService.createRole(request.code(), request.name(), request.description());
    }

    @PutMapping("/roles/{roleCode}")
    public RoleAdminService.RoleDetailsView updateRole(
            @PathVariable String roleCode,
            @Valid @RequestBody UpdateRoleRequest request) {
        authorizationService.requirePermission("role:update");
        return roleAdminService.updateRole(roleCode, request.name(), request.description(), request.status());
    }

    @DeleteMapping("/roles/{roleCode}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRole(@PathVariable String roleCode) {
        authorizationService.requirePermission("role:delete");
        roleAdminService.deleteRole(roleCode);
    }

    @PutMapping("/roles/{roleCode}/permissions")
    public RoleAdminService.RoleDetailsView replaceRolePermissions(
            @PathVariable String roleCode,
            @RequestBody ReplaceRolePermissionsRequest request) {
        authorizationService.requirePermission("role:assign-permissions");
        return roleAdminService.replaceRolePermissions(roleCode, request.permissionCodes());
    }

    @GetMapping("/permissions/tree")
    public List<RoleAdminService.PermissionTreeNodeView> getPermissionTree() {
        authorizationService.requirePermission("permission:tree:view");
        return roleAdminService.getPermissionTree();
    }

    public record CreateRoleRequest(
            @NotBlank(message = "角色编码不能为空") String code,
            @NotBlank(message = "角色名称不能为空") String name,
            @NotBlank(message = "角色描述不能为空") String description) {
    }

    public record UpdateRoleRequest(
            @NotBlank(message = "角色名称不能为空") String name,
            @NotBlank(message = "角色描述不能为空") String description,
            @NotBlank(message = "角色状态不能为空") String status) {
    }

    public record ReplaceRolePermissionsRequest(Set<String> permissionCodes) {

        public Set<String> permissionCodes() {
            return permissionCodes == null ? Set.of() : permissionCodes;
        }
    }
}
