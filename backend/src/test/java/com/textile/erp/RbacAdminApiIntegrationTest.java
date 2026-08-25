package com.textile.erp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@TestPropertySource(properties = {
        "erp.auth.access-token-ttl=PT15M",
        "erp.auth.refresh-token-ttl=P7D",
        "erp.auth.sms.code-ttl=PT5M",
        "erp.auth.sms.cooldown=PT1M",
        "erp.auth.sms.test-mode=true",
        "erp.auth.bootstrap-admin.phone=13900000000",
        "erp.auth.bootstrap-admin.password=Admin@123",
        "erp.auth.bootstrap-admin.display-name=系统管理员"
})
class RbacAdminApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void should_manage_roles_permissions_and_dynamic_role_assignment() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        mockMvc.perform(get("/api/admin/roles")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", hasItem("ADMIN")))
                .andExpect(jsonPath("$[*].permissionCodes").isArray());

        mockMvc.perform(post("/api/admin/roles")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "SALES_MANAGER",
                                  "name": "销售主管",
                                  "description": "负责销售审批"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code", is("SALES_MANAGER")))
                .andExpect(jsonPath("$.name", is("销售主管")))
                .andExpect(jsonPath("$.description", is("负责销售审批")))
                .andExpect(jsonPath("$.status", is("ACTIVE")))
                .andExpect(jsonPath("$.isSystem", is(false)))
                .andExpect(jsonPath("$.isSuperAdminRole", is(false)))
                .andExpect(jsonPath("$.permissionCodes", hasSize(0)));

        mockMvc.perform(put("/api/admin/roles/{roleCode}/permissions", "SALES_MANAGER")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "permissionCodes": [
                                    "dashboard:menu",
                                    "dashboard:route",
                                    "production-assignment:menu",
                                    "production-assignment:route",
                                    "production-assignment:create"
                                  ]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is("SALES_MANAGER")))
                .andExpect(jsonPath("$.permissionCodes", hasItem("production-assignment:create")));

        mockMvc.perform(get("/api/admin/permissions/tree")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", hasItem("dashboard:menu")))
                .andExpect(jsonPath("$[0].children[0].code", is("dashboard:route")));

        registerPendingUser("13800138009", "Pass@1234");
        Long userId = pendingUserId(adminToken, "13800138009");
        mockMvc.perform(post("/api/admin/users/{userId}/approve", userId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "displayName": "销售主管甲",
                                  "roleCodes": ["SALES_MANAGER"],
                                  "warehouseCodes": []
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("ACTIVE")))
                .andExpect(jsonPath("$.roles[0]", is("SALES_MANAGER")));

        mockMvc.perform(post("/api/auth/login/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "phone": "13800138009",
                                  "password": "Pass@1234"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.roles[*].code", hasItem("SALES_MANAGER")))
                .andExpect(jsonPath("$.user.permissions", hasItem("production-assignment:create")))
                .andExpect(jsonPath("$.user.isSuperAdmin", is(false)));
    }

    @Test
    void should_reject_unknown_permission_codes_when_assigning_role_permissions() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        createRole(adminToken, "SALES_MANAGER_INVALID", "销售主管-校验", "用于校验非法权限");

        mockMvc.perform(put("/api/admin/roles/{roleCode}/permissions", "SALES_MANAGER_INVALID")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "permissionCodes": [
                                    "dashboard:menu",
                                    "permission:not-exists"
                                  ]
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("INVALID_PERMISSION_CODES")));
    }

    @Test
    void should_reject_assigning_permissions_to_system_role() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        mockMvc.perform(put("/api/admin/roles/{roleCode}/permissions", "ADMIN")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "permissionCodes": [
                                    "dashboard:menu"
                                  ]
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("SYSTEM_ROLE_READ_ONLY")));
    }

    @Test
    void should_accept_legacy_roles_field_when_approving_user() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        createRole(adminToken, "LEGACY_ROLE", "兼容角色", "验证旧字段兼容");
        registerPendingUser("13800138010", "Pass@1234");
        Long userId = pendingUserId(adminToken, "13800138010");

        mockMvc.perform(post("/api/admin/users/{userId}/approve", userId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "displayName": "兼容用户",
                                  "roles": ["LEGACY_ROLE"],
                                  "warehouseCodes": []
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roles[0]", is("LEGACY_ROLE")));

        mockMvc.perform(post("/api/auth/login/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "phone": "13800138010",
                                  "password": "Pass@1234"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.roles[*].code", hasItem("LEGACY_ROLE")));
    }

    @Test
    void should_delete_custom_role_when_not_assigned_to_any_user() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        createRole(adminToken, "TEMP_DELETE_ROLE", "临时删除角色", "用于验证删除能力");

        mockMvc.perform(delete("/api/admin/roles/{roleCode}", "TEMP_DELETE_ROLE")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/admin/roles")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", org.hamcrest.Matchers.not(hasItem("TEMP_DELETE_ROLE"))));
    }

    @Test
    void should_reject_deleting_custom_role_when_role_is_assigned() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        createRole(adminToken, "IN_USE_ROLE", "占用角色", "用于验证删除前必须解绑");
        registerPendingUser("13800138011", "Pass@1234");
        Long userId = pendingUserId(adminToken, "13800138011");

        mockMvc.perform(post("/api/admin/users/{userId}/approve", userId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "displayName": "占用用户",
                                  "roleCodes": ["IN_USE_ROLE"],
                                  "warehouseCodes": []
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/admin/roles/{roleCode}", "IN_USE_ROLE")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("ROLE_IN_USE")));
    }

    @Test
    void should_reject_deleting_system_role() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        mockMvc.perform(delete("/api/admin/roles/{roleCode}", "ADMIN")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("SYSTEM_ROLE_READ_ONLY")));
    }

    @Test
    void should_list_managed_users_and_update_assignments_to_release_role_bindings() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        createRole(adminToken, "ROLE_TO_RELEASE", "待解绑角色", "用于验证角色解绑");
        createRole(adminToken, "ROLE_SUCCESSOR", "替代角色", "用于验证角色改绑");
        registerPendingUser("13800138012", "Pass@1234");
        Long userId = pendingUserId(adminToken, "13800138012");

        mockMvc.perform(post("/api/admin/users/{userId}/approve", userId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "displayName": "改绑用户",
                                  "roleCodes": ["ROLE_TO_RELEASE"],
                                  "warehouseCodes": ["WH-FG"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roles[0]", is("ROLE_TO_RELEASE")));

        mockMvc.perform(get("/api/admin/users")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].phone", hasItem("13800138012")));

        mockMvc.perform(put("/api/admin/users/{userId}/assignment", userId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "displayName": "改绑用户-已更新",
                                  "roleCodes": ["ROLE_SUCCESSOR"],
                                  "warehouseCodes": ["WH-ALT"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName", is("改绑用户-已更新")))
                .andExpect(jsonPath("$.roles[0]", is("ROLE_SUCCESSOR")))
                .andExpect(jsonPath("$.warehouseCodes[0]", is("WH-ALT")));

        mockMvc.perform(delete("/api/admin/roles/{roleCode}", "ROLE_TO_RELEASE")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isNoContent());
    }

    @Test
    void should_disable_and_reenable_managed_user_login() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        registerPendingUser("13800138013", "Pass@1234");
        Long userId = pendingUserId(adminToken, "13800138013");

        mockMvc.perform(post("/api/admin/users/{userId}/approve", userId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "displayName": "停用测试用户",
                                  "roleCodes": ["SALES"],
                                  "warehouseCodes": []
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("ACTIVE")));

        mockMvc.perform(post("/api/admin/users/{userId}/disable", userId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("DISABLED")));

        mockMvc.perform(post("/api/auth/login/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "phone": "13800138013",
                                  "password": "Pass@1234"
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code", is("ACCOUNT_NOT_ACTIVE")));

        mockMvc.perform(post("/api/admin/users/{userId}/enable", userId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("ACTIVE")));

        mockMvc.perform(post("/api/auth/login/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "phone": "13800138013",
                                  "password": "Pass@1234"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.phone", is("13800138013")));
    }

    @Test
    void should_update_assignment_when_retaining_existing_role_and_warehouse_scope() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        createRole(adminToken, "WAREHOUSE_PLUS", "仓库扩展角色", "用于验证保留原仓库权限时的改绑");
        registerPendingUser("13800138014", "Pass@1234");
        Long userId = pendingUserId(adminToken, "13800138014");

        mockMvc.perform(post("/api/admin/users/{userId}/approve", userId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "displayName": "仓库测试用户",
                                  "roleCodes": ["WAREHOUSE"],
                                  "warehouseCodes": ["WH-FG"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roles[0]", is("WAREHOUSE")))
                .andExpect(jsonPath("$.warehouseCodes[0]", is("WH-FG")));

        mockMvc.perform(put("/api/admin/users/{userId}/assignment", userId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "displayName": "仓库测试用户-更新",
                                  "roleCodes": ["WAREHOUSE", "WAREHOUSE_PLUS"],
                                  "warehouseCodes": ["WH-FG"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName", is("仓库测试用户-更新")))
                .andExpect(jsonPath("$.roles", hasItem("WAREHOUSE")))
                .andExpect(jsonPath("$.roles", hasItem("WAREHOUSE_PLUS")))
                .andExpect(jsonPath("$.warehouseCodes[0]", is("WH-FG")));
    }

    private void createRole(String adminToken, String code, String name, String description) throws Exception {
        mockMvc.perform(post("/api/admin/roles")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "%s",
                                  "name": "%s",
                                  "description": "%s"
                                }
                                """.formatted(code, name, description)))
                .andExpect(status().isCreated());
    }

    private void registerPendingUser(String phone, String password) throws Exception {
        String code = sendSms(phone, "REGISTER");
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "phone": "%s",
                                  "smsCode": "%s",
                                  "password": "%s"
                                }
                                """.formatted(phone, code, password)))
                .andExpect(status().isCreated());
    }

    private String sendSms(String phone, String scene) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/sms/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "phone": "%s",
                                  "scene": "%s"
                                }
                                """.formatted(phone, scene)))
                .andExpect(status().isOk())
                .andReturn();
        return result.getResponse().getHeader("X-Debug-Sms-Code");
    }

    private Long pendingUserId(String adminToken, String phone) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/admin/users/pending")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        for (JsonNode node : root) {
            if (phone.equals(node.get("phone").asText())) {
                return node.get("id").asLong();
            }
        }
        throw new AssertionError("未找到待审核用户: " + phone);
    }

    private LoginResponse loginWithPassword(String phone, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "phone": "%s",
                                  "password": "%s"
                                }
                                """.formatted(phone, password)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return new LoginResponse(root.get("accessToken").asText(), root.get("refreshToken").asText());
    }

    private String bearer(String accessToken) {
        return "Bearer " + accessToken;
    }

    private record LoginResponse(String accessToken, String refreshToken) {
    }
}
