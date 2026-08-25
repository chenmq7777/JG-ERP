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
import static org.hamcrest.Matchers.is;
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
class PermissionAuthorizationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void should_authorize_workflow_and_admin_apis_by_permission_code() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        createRoleWithPermissions(adminToken, "SALES_CREATOR", "销售录入员", "只允许创建自己的销售单", List.of("sales-order:create"));
        createRoleWithPermissions(adminToken, "ACCOUNT_AUDITOR", "账号审核员", "允许查看待审核用户", List.of("account:user:pending:list"));
        createRoleWithPermissions(adminToken, "RBAC_AUDITOR", "权限审计员", "允许查看角色与权限树", List.of("role:list", "permission:tree:view"));

        approvePendingUser(adminToken, "13800138101", "业务员乙", List.of("SALES_CREATOR"), List.of());
        approvePendingUser(adminToken, "13800138102", "审核员乙", List.of("ACCOUNT_AUDITOR"), List.of());
        approvePendingUser(adminToken, "13800138103", "权限员乙", List.of("RBAC_AUDITOR"), List.of());
        registerPendingUser("13800138109", "Pass@1234");

        String salesCreatorToken = loginWithPassword("13800138101", "Pass@1234").accessToken();
        String accountAuditorToken = loginWithPassword("13800138102", "Pass@1234").accessToken();
        String rbacAuditorToken = loginWithPassword("13800138103", "Pass@1234").accessToken();

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesCreatorToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-PERM-001",
                                  "customerCode": "CUST-001",
                                  "salesperson": "业务员乙",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-FABRIC-001",
                                      "orderedQty": 100,
                                      "unitPrice": 50
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.salesperson", is("业务员乙")));

        mockMvc.perform(get("/api/dashboard/summary")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesCreatorToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.salesOrders", is(1)))
                .andExpect(jsonPath("$.productionTasks", is(0)))
                .andExpect(jsonPath("$.journalEntries", is(0)))
                .andExpect(jsonPath("$.batchLots", is(0)));

        mockMvc.perform(get("/api/admin/users/pending")
                        .header(HttpHeaders.AUTHORIZATION, bearer(accountAuditorToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].phone", hasItem("13800138109")));

        mockMvc.perform(get("/api/admin/roles")
                        .header(HttpHeaders.AUTHORIZATION, bearer(rbacAuditorToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", hasItem("SALES_CREATOR")));

        mockMvc.perform(get("/api/admin/permissions/tree")
                        .header(HttpHeaders.AUTHORIZATION, bearer(rbacAuditorToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].code", hasItem("dashboard:menu")));
    }

    @Test
    void should_deny_requests_when_required_permission_is_missing() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        createRoleWithPermissions(adminToken, "SALES_ROUTE_ONLY", "销售只读", "没有创建销售单权限", List.of("sales-order:route"));
        approvePendingUser(adminToken, "13800138104", "业务员丙", List.of("SALES_ROUTE_ONLY"), List.of());
        String limitedToken = loginWithPassword("13800138104", "Pass@1234").accessToken();

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(limitedToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-PERM-002",
                                  "customerCode": "CUST-001",
                                  "salesperson": "业务员丙",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-FABRIC-001",
                                      "orderedQty": 100,
                                      "unitPrice": 50
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code", is("PERMISSION_DENIED")));

        mockMvc.perform(get("/api/admin/users/pending")
                        .header(HttpHeaders.AUTHORIZATION, bearer(limitedToken)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code", is("PERMISSION_DENIED")));
    }

    @Test
    void should_authorize_managed_user_listing_and_assignment_updates_by_permission_code() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        createRoleWithPermissions(adminToken, "ACCOUNT_MANAGER", "账号管理员", "允许管理已激活账号",
                List.of("account:user:list", "account:user:update"));

        approvePendingUser(adminToken, "13800138105", "账号管理员乙", List.of("ACCOUNT_MANAGER"), List.of());
        registerPendingUser("13800138106", "Pass@1234");
        Long managedUserId = pendingUserId(adminToken, "13800138106");
        mockMvc.perform(post("/api/admin/users/{userId}/approve", managedUserId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "displayName": "被改绑用户",
                                  "roleCodes": ["SALES"],
                                  "warehouseCodes": ["WH-FG"]
                                }
                                """))
                .andExpect(status().isOk());

        String accountManagerToken = loginWithPassword("13800138105", "Pass@1234").accessToken();

        mockMvc.perform(get("/api/admin/users")
                        .header(HttpHeaders.AUTHORIZATION, bearer(accountManagerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].phone", hasItem("13800138106")));

        mockMvc.perform(put("/api/admin/users/{userId}/assignment", managedUserId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(accountManagerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "displayName": "被改绑用户-更新",
                                  "roleCodes": ["FINANCE"],
                                  "warehouseCodes": ["WH-ALT"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName", is("被改绑用户-更新")))
                .andExpect(jsonPath("$.warehouseCodes[0]", is("WH-ALT")));
    }

    @Test
    void should_authorize_disabling_and_enabling_managed_user_by_permission_code() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        createRoleWithPermissions(adminToken, "ACCOUNT_STATUS_MANAGER", "账号状态管理员", "允许停用与启用账号",
                List.of("account:user:disable", "account:user:enable"));
        approvePendingUser(adminToken, "13800138107", "状态管理员乙", List.of("ACCOUNT_STATUS_MANAGER"), List.of());

        registerPendingUser("13800138108", "Pass@1234");
        Long managedUserId = pendingUserId(adminToken, "13800138108");
        mockMvc.perform(post("/api/admin/users/{userId}/approve", managedUserId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "displayName": "状态目标用户",
                                  "roleCodes": ["SALES"],
                                  "warehouseCodes": []
                                }
                                """))
                .andExpect(status().isOk());

        String statusManagerToken = loginWithPassword("13800138107", "Pass@1234").accessToken();

        mockMvc.perform(post("/api/admin/users/{userId}/disable", managedUserId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(statusManagerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("DISABLED")));

        mockMvc.perform(post("/api/admin/users/{userId}/enable", managedUserId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(statusManagerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("ACTIVE")));
    }

    private void createRoleWithPermissions(
            String adminToken,
            String roleCode,
            String roleName,
            String description,
            List<String> permissionCodes) throws Exception {
        mockMvc.perform(post("/api/admin/roles")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "%s",
                                  "name": "%s",
                                  "description": "%s"
                                }
                                """.formatted(roleCode, roleName, description)))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/api/admin/roles/{roleCode}/permissions", roleCode)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "permissionCodes": %s
                                }
                                """.formatted(objectMapper.writeValueAsString(permissionCodes))))
                .andExpect(status().isOk());
    }

    private void approvePendingUser(
            String adminToken,
            String phone,
            String displayName,
            List<String> roleCodes,
            List<String> warehouseCodes) throws Exception {
        registerPendingUser(phone, "Pass@1234");
        Long userId = pendingUserId(adminToken, phone);
        mockMvc.perform(post("/api/admin/users/{userId}/approve", userId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "displayName": "%s",
                                  "roleCodes": %s,
                                  "warehouseCodes": %s
                                }
                                """.formatted(
                                        displayName,
                                        objectMapper.writeValueAsString(roleCodes),
                                        objectMapper.writeValueAsString(warehouseCodes))))
                .andExpect(status().isOk());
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
