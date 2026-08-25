package com.textile.erp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.List;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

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
class AuthApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void should_register_phone_user_and_block_login_until_reviewed() throws Exception {
        String phone = "13800138001";
        String registerCode = sendSms(phone, "REGISTER");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "phone": "%s",
                                  "smsCode": "%s",
                                  "password": "Pass@1234"
                                }
                                """.formatted(phone, registerCode)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("PENDING_REVIEW")))
                .andExpect(jsonPath("$.phone", is(phone)));

        mockMvc.perform(post("/api/auth/login/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "phone": "%s",
                                  "password": "Pass@1234"
                                }
                                """.formatted(phone)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code", is("ACCOUNT_NOT_ACTIVE")));
    }

    @Test
    void should_allow_admin_review_and_then_login_with_password_or_sms() throws Exception {
        String phone = "13800138002";
        registerPendingUser(phone, "Pass@1234");
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        mockMvc.perform(get("/api/admin/users/pending")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].phone", is(phone)));

        Long userId = pendingUserId(adminToken, phone);
        mockMvc.perform(post("/api/admin/users/{userId}/approve", userId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "displayName": "业务员甲",
                                  "roles": ["SALES"],
                                  "warehouseCodes": []
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("ACTIVE")))
                .andExpect(jsonPath("$.displayName", is("业务员甲")))
                .andExpect(jsonPath("$.roles[0]", is("SALES")));

        mockMvc.perform(post("/api/auth/login/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "phone": "%s",
                                  "password": "Pass@1234"
                                }
                                """.formatted(phone)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.status", is("ACTIVE")))
                .andExpect(jsonPath("$.user.roles", hasSize(1)))
                .andExpect(jsonPath("$.user.roles[*].code", hasItem("SALES")))
                .andExpect(jsonPath("$.user.roles[*].name", hasItem("销售")))
                .andExpect(jsonPath("$.user.permissions").isArray())
                .andExpect(jsonPath("$.user.permissions", hasItem("dashboard:menu")))
                .andExpect(jsonPath("$.user.permissions", hasItem("sales-order:create")))
                .andExpect(jsonPath("$.user.isSuperAdmin", is(false)))
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty());

        String loginCode = sendSms(phone, "LOGIN");
        mockMvc.perform(post("/api/auth/login/sms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "phone": "%s",
                                  "smsCode": "%s"
                                }
                                """.formatted(phone, loginCode)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.phone", is(phone)))
                .andExpect(jsonPath("$.user.roles", hasSize(1)))
                .andExpect(jsonPath("$.user.roles[*].code", hasItem("SALES")))
                .andExpect(jsonPath("$.user.permissions", hasItem("dashboard:menu")))
                .andExpect(jsonPath("$.user.permissions", hasItem("sales-order:create")))
                .andExpect(jsonPath("$.user.isSuperAdmin", is(false)))
                .andExpect(jsonPath("$.accessToken").isNotEmpty());
    }

    @Test
    void should_page_pending_and_managed_users_for_admin_console() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        registerPendingUser("13800990001", "Pass@1234");
        registerPendingUser("13800990002", "Pass@1234");
        registerPendingUser("13800990003", "Pass@1234");
        registerPendingUser("13800990004", "Pass@1234");
        Long userId1 = pendingUserId(adminToken, "13800990001");
        Long userId2 = pendingUserId(adminToken, "13800990002");

        mockMvc.perform(post("/api/admin/users/{userId}/approve", userId1)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "displayName": "审批员一",
                                  "roles": ["SALES"],
                                  "warehouseCodes": []
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/admin/users/{userId}/approve", userId2)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "displayName": "审批员二",
                                  "roles": ["FINANCE"],
                                  "warehouseCodes": []
                                }
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/admin/users/pending/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .queryParam("page", "1")
                        .queryParam("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page", is(1)))
                .andExpect(jsonPath("$.size", is(2)))
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.totalPages", is(1)))
                .andExpect(jsonPath("$.items", hasSize(2)));

        mockMvc.perform(get("/api/admin/users/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page", is(1)))
                .andExpect(jsonPath("$.size", is(1)))
                .andExpect(jsonPath("$.total", greaterThanOrEqualTo(3)))
                .andExpect(jsonPath("$.totalPages", greaterThanOrEqualTo(3)))
                .andExpect(jsonPath("$.items", hasSize(1)));
    }

    @Test
    void should_page_roles_for_role_admin_console() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        mockMvc.perform(post("/api/admin/roles")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "ROLE_PAGE_ALPHA",
                                  "name": "分页角色甲",
                                  "description": "分页角色甲"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/admin/roles")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "ROLE_PAGE_BETA",
                                  "name": "分页角色乙",
                                  "description": "分页角色乙"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/admin/roles/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .queryParam("page", "1")
                        .queryParam("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page", is(1)))
                .andExpect(jsonPath("$.size", is(2)))
                .andExpect(jsonPath("$.total", greaterThanOrEqualTo(3)))
                .andExpect(jsonPath("$.totalPages", greaterThanOrEqualTo(2)))
                .andExpect(jsonPath("$.items", hasSize(2)));
    }

    @Test
    void should_page_sales_orders_and_delivery_orders() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800991001", "业务员分页", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800991002", "理单员分页", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800991003", "老板分页", List.of("BOSS"), List.of());
        approvePendingUser(adminToken, "13800991004", "仓管分页", List.of("WAREHOUSE"), List.of("WH-FG"));

        LoginResponse salesLogin = loginWithPassword("13800991001", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800991002", "Pass@1234");
        loginWithPassword("13800991003", "Pass@1234");
        loginWithPassword("13800991004", "Pass@1234");

        createSalesOrderForPaging(salesLogin.accessToken(), "SO-PAGE-001", "分页客户A", "业务员分页");
        createSalesOrderForPaging(salesLogin.accessToken(), "SO-PAGE-002", "分页客户B", "业务员分页");
        createSalesOrderForPaging(salesLogin.accessToken(), "SO-PAGE-003", "分页客户C", "业务员分页");

        jdbcTemplate.update(
                """
                        insert into delivery_orders (
                            delivery_no,
                            sales_order_no,
                            item_code,
                            delivery_date,
                            allocations_json,
                            total_quantity,
                            total_revenue,
                            total_cost,
                            status
                        ) values (?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """,
                "DO-PAGE-001",
                "SO-PAGE-001",
                "SKU-SO-PAGE-001",
                java.sql.Date.valueOf("2026-06-21"),
                "[{\"batchNo\":\"BATCH-PAGE-001\",\"quantity\":30}]",
                30,
                1500,
                900,
                "CREATED");
        jdbcTemplate.update(
                """
                        insert into delivery_orders (
                            delivery_no,
                            sales_order_no,
                            item_code,
                            delivery_date,
                            allocations_json,
                            total_quantity,
                            total_revenue,
                            total_cost,
                            status
                        ) values (?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """,
                "DO-PAGE-002",
                "SO-PAGE-002",
                "SKU-SO-PAGE-002",
                java.sql.Date.valueOf("2026-06-22"),
                "[{\"batchNo\":\"BATCH-PAGE-002\",\"quantity\":30}]",
                30,
                1500,
                900,
                "CREATED");

        mockMvc.perform(get("/api/sales-orders/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .queryParam("page", "1")
                        .queryParam("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page", is(1)))
                .andExpect(jsonPath("$.size", is(2)))
                .andExpect(jsonPath("$.total", is(3)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items", hasSize(2)));

        mockMvc.perform(get("/api/delivery-orders/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken()))
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page", is(1)))
                .andExpect(jsonPath("$.size", is(1)))
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items", hasSize(1)));
    }

    @Test
    void should_page_delivery_planning_orders() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800991021", "业务员理单分页", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800991022", "理单员理单分页", List.of("CLERK"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800991021", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800991022", "Pass@1234");

        createSalesOrderForPaging(salesLogin.accessToken(), "SO-PLAN-PAGE-001", "理单分页客户A", "业务员理单分页");
        createSalesOrderForPaging(salesLogin.accessToken(), "SO-PLAN-PAGE-002", "理单分页客户B", "业务员理单分页");
        createSalesOrderForPaging(salesLogin.accessToken(), "SO-PLAN-PAGE-003", "理单分页客户C", "业务员理单分页");

        mockMvc.perform(get("/api/delivery/planning-orders/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken()))
                        .queryParam("page", "1")
                        .queryParam("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page", is(1)))
                .andExpect(jsonPath("$.size", is(2)))
                .andExpect(jsonPath("$.total", is(3)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andExpect(jsonPath("$.items[0].orderNo", is("SO-PLAN-PAGE-003")))
                .andExpect(jsonPath("$.items[0].customerName", is("理单分页客户C")))
                .andExpect(jsonPath("$.items[0].salesperson", is("业务员理单分页")))
                .andExpect(jsonPath("$.items[0].status", is("DRAFT")));
    }

    @Test
    void should_page_delivery_available_batch_lots() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800991031", "业务员缸号分页", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800991032", "理单员缸号分页", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800991033", "老板缸号分页", List.of("BOSS"), List.of());
        approvePendingUser(adminToken, "13800991034", "跟单员缸号分页", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800991035", "仓管缸号分页", List.of("WAREHOUSE"), List.of("WH-FG"));

        LoginResponse salesLogin = loginWithPassword("13800991031", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800991032", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800991033", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800991034", "Pass@1234");
        LoginResponse warehouseLogin = loginWithPassword("13800991035", "Pass@1234");

        createSalesOrderForPaging(salesLogin.accessToken(), "SO-LOT-PAGE-001", "缸号分页客户A", "业务员缸号分页");
        confirmPlanning(clerkLogin.accessToken(), "SO-LOT-PAGE-001", "缸号分页理单");

        MvcResult assignmentResult = mockMvc.perform(post("/api/sales-orders/SO-LOT-PAGE-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-LOT-PAGE-001",
                                  "embryoDetailNo": "EMB-LOT-PAGE-001",
                                  "merchandiser": "跟单员缸号分页",
                                  "note": "缸号分页正式下达"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        String taskNo = objectMapper.readTree(assignmentResult.getResponse().getContentAsString())
                .path("tasks")
                .get(0)
                .path("taskNo")
                .asText();

        mockMvc.perform(post("/api/production-tasks/{taskNo}/process-reports", taskNo)
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "绍兴染厂",
                                  "batchNo": "LOT-PAGE-001",
                                  "inputQty": 105,
                                  "outputQty": 100,
                                  "processingFee": 320,
                                  "note": "缸号分页上报"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/{taskNo}/quality-checks", taskNo)
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "warehouseCode": "WH-FG",
                                  "receivedQty": 100,
                                  "passedQty": 96,
                                  "failedQty": 4,
                                  "inspectedBy": "仓管缸号分页"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/quality-checks/{inspectionNo}/inbounds", "QC-001")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "batchNo": "LOT-PAGE-001",
                                  "unitCost": 24
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/delivery/available-batch-lots/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken()))
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page", is(1)))
                .andExpect(jsonPath("$.size", is(1)))
                .andExpect(jsonPath("$.total", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.totalPages", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].batchNo", is("LOT-PAGE-001")))
                .andExpect(jsonPath("$.items[0].warehouseCode", is("WH-FG")))
                .andExpect(jsonPath("$.items[0].availableQty", is("96.00")));
    }

    @Test
    void should_page_delivery_pending_orders() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800991041", "业务员待发分页", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800991042", "理单员待发分页", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800991043", "老板待发分页", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800991041", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800991042", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800991043", "Pass@1234");

        createSalesOrderForPaging(salesLogin.accessToken(), "SO-PENDING-PAGE-001", "待发分页客户A", "业务员待发分页");
        createSalesOrderForPaging(salesLogin.accessToken(), "SO-PENDING-PAGE-002", "待发分页客户B", "业务员待发分页");

        confirmPlanning(clerkLogin.accessToken(), "SO-PENDING-PAGE-001", "待发分页理单一");
        confirmPlanning(clerkLogin.accessToken(), "SO-PENDING-PAGE-002", "待发分页理单二");

        mockMvc.perform(post("/api/sales-orders/SO-PENDING-PAGE-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-PENDING-PAGE-001",
                                  "embryoDetailNo": "EMB-PENDING-PAGE-001",
                                  "merchandiser": "业务员待发分页",
                                  "note": "待发分页下达一"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/sales-orders/SO-PENDING-PAGE-002/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-PENDING-PAGE-002",
                                  "embryoDetailNo": "EMB-PENDING-PAGE-002",
                                  "merchandiser": "业务员待发分页",
                                  "note": "待发分页下达二"
                                }
                                """))
                .andExpect(status().isCreated());

        jdbcTemplate.update(
                """
                        update sales_orders
                        set status = 'CONFIRMED'
                        where order_no in (?, ?)
                        """,
                "SO-PENDING-PAGE-001",
                "SO-PENDING-PAGE-002");

        mockMvc.perform(get("/api/delivery/pending-orders/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken()))
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page", is(1)))
                .andExpect(jsonPath("$.size", is(1)))
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].orderNo", is("SO-PENDING-PAGE-002")))
                .andExpect(jsonPath("$.items[0].customerName", is("待发分页客户B")))
                .andExpect(jsonPath("$.items[0].pendingQty", is("100.00")));
    }

    @Test
    void should_page_delivery_production_tasks() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800991051", "业务员理单在产分页", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800991052", "理单员理单在产分页", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800991053", "老板理单在产分页", List.of("BOSS"), List.of());
        approvePendingUser(adminToken, "13800991054", "跟单员理单在产分页", List.of("MERCHANDISER"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800991051", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800991052", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800991053", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800991054", "Pass@1234");

        createSalesOrderForPaging(salesLogin.accessToken(), "SO-DELIVERY-PROD-001", "理单在产客户A", "业务员理单在产分页");
        createSalesOrderForPaging(salesLogin.accessToken(), "SO-DELIVERY-PROD-002", "理单在产客户B", "业务员理单在产分页");

        confirmPlanning(clerkLogin.accessToken(), "SO-DELIVERY-PROD-001", "理单在产分页理单一");
        confirmPlanning(clerkLogin.accessToken(), "SO-DELIVERY-PROD-002", "理单在产分页理单二");

        MvcResult assignmentResult1 = mockMvc.perform(post("/api/sales-orders/SO-DELIVERY-PROD-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-DELIVERY-PROD-001",
                                  "embryoDetailNo": "EMB-DELIVERY-PROD-001",
                                  "merchandiser": "跟单员理单在产分页",
                                  "note": "理单在产分页下达一"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        MvcResult assignmentResult2 = mockMvc.perform(post("/api/sales-orders/SO-DELIVERY-PROD-002/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-DELIVERY-PROD-002",
                                  "embryoDetailNo": "EMB-DELIVERY-PROD-002",
                                  "merchandiser": "跟单员理单在产分页",
                                  "note": "理单在产分页下达二"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        String taskNo1 = objectMapper.readTree(assignmentResult1.getResponse().getContentAsString())
                .path("tasks").get(0).path("taskNo").asText();
        String taskNo2 = objectMapper.readTree(assignmentResult2.getResponse().getContentAsString())
                .path("tasks").get(0).path("taskNo").asText();

        mockMvc.perform(post("/api/production-tasks/{taskNo}/process-reports", taskNo1)
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "绍兴染厂",
                                  "batchNo": "DELIVERY-PROD-LOT-001",
                                  "inputQty": 105,
                                  "outputQty": 100,
                                  "processingFee": 320,
                                  "note": "理单在产分页上报一"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/{taskNo}/process-reports", taskNo2)
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "嘉兴染厂",
                                  "batchNo": "DELIVERY-PROD-LOT-002",
                                  "inputQty": 86,
                                  "outputQty": 80,
                                  "processingFee": 260,
                                  "note": "理单在产分页上报二"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/delivery/production-tasks/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken()))
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page", is(1)))
                .andExpect(jsonPath("$.size", is(1)))
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].taskNo", is(taskNo2)))
                .andExpect(jsonPath("$.items[0].salesOrderNo", is("SO-DELIVERY-PROD-002")))
                .andExpect(jsonPath("$.items[0].reportedOutputQty", is("80.00")))
                .andExpect(jsonPath("$.items[0].totalProcessingFee", is("260.00")));
    }

    @Test
    void should_page_production_assignment_issued_records() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800992001", "业务员任务分页", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800992003", "理单员任务分页", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800992002", "老板任务分页", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800992001", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800992003", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800992002", "Pass@1234");

        createSalesOrderForPaging(salesLogin.accessToken(), "SO-ASSIGN-PAGE-001", "任务分页客户A", "业务员任务分页");
        createSalesOrderForPaging(salesLogin.accessToken(), "SO-ASSIGN-PAGE-002", "任务分页客户B", "业务员任务分页");
        createSalesOrderForPaging(salesLogin.accessToken(), "SO-ASSIGN-PAGE-003", "任务分页客户C", "业务员任务分页");

        confirmPlanning(clerkLogin.accessToken(), "SO-ASSIGN-PAGE-001", "已交老板下达");
        confirmPlanning(clerkLogin.accessToken(), "SO-ASSIGN-PAGE-002", "已交老板下达");
        confirmPlanning(clerkLogin.accessToken(), "SO-ASSIGN-PAGE-003", "已交老板下达");

        mockMvc.perform(post("/api/sales-orders/SO-ASSIGN-PAGE-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-ASSIGN-PAGE-001",
                                  "embryoDetailNo": "EMB-ASSIGN-PAGE-001",
                                  "merchandiser": "老板任务分页",
                                  "note": "分页测试下达一"
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/sales-orders/SO-ASSIGN-PAGE-002/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-ASSIGN-PAGE-002",
                                  "embryoDetailNo": "EMB-ASSIGN-PAGE-002",
                                  "merchandiser": "老板任务分页",
                                  "note": "分页测试下达二"
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/sales-orders/SO-ASSIGN-PAGE-003/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-ASSIGN-PAGE-003",
                                  "embryoDetailNo": "EMB-ASSIGN-PAGE-003",
                                  "merchandiser": "老板任务分页",
                                  "note": "分页测试下达三"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/production-assignment-issued-records/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken()))
                        .queryParam("page", "1")
                        .queryParam("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page", is(1)))
                .andExpect(jsonPath("$.size", is(2)))
                .andExpect(jsonPath("$.total", is(3)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items", hasSize(2)));
    }

    @Test
    void should_page_production_assignment_pending_orders_by_mode() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800994001", "业务员任务待办", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800994002", "理单员任务待办", List.of("CLERK"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800994001", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800994002", "Pass@1234");

        createSalesOrderForPaging(salesLogin.accessToken(), "SO-PENDING-PAGE-001", "待办客户A", "业务员任务待办");
        createSalesOrderForPaging(salesLogin.accessToken(), "SO-PENDING-PAGE-002", "待办客户B", "业务员任务待办");
        createSalesOrderForPaging(salesLogin.accessToken(), "SO-PENDING-PAGE-003", "待办客户C", "业务员任务待办");

        confirmPlanning(clerkLogin.accessToken(), "SO-PENDING-PAGE-001", "待核损耗理单一");
        confirmPlanning(clerkLogin.accessToken(), "SO-PENDING-PAGE-002", "待核损耗理单二");
        confirmPlanning(clerkLogin.accessToken(), "SO-PENDING-PAGE-003", "待核损耗理单三");

        mockMvc.perform(post("/api/sales-orders/SO-PENDING-PAGE-002/loss-reviews")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "note": "已核损耗二"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/sales-orders/SO-PENDING-PAGE-003/loss-reviews")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.06,
                                  "note": "已核损耗三"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/production-assignment-pending-orders/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .queryParam("mode", "pending-loss-review")
                        .queryParam("page", "1")
                        .queryParam("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(1)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].orderNo", is("SO-PENDING-PAGE-001")));

        mockMvc.perform(get("/api/production-assignment-pending-orders/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .queryParam("mode", "ready-to-issue")
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items", hasSize(1)));
    }

    @Test
    void should_page_finance_payments() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800993001", "业务员付款分页", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800993002", "理单员付款分页", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800993003", "老板付款分页", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800993001", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800993002", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800993003", "Pass@1234");

        createSalesOrderForPaging(salesLogin.accessToken(), "SO-FIN-PAGE-001", "付款分页客户A", "业务员付款分页");
        createSalesOrderForPaging(salesLogin.accessToken(), "SO-FIN-PAGE-002", "付款分页客户B", "业务员付款分页");

        confirmPlanning(clerkLogin.accessToken(), "SO-FIN-PAGE-001", "付款分页理单一");
        confirmPlanning(clerkLogin.accessToken(), "SO-FIN-PAGE-002", "付款分页理单二");

        MvcResult assignmentResult1 = mockMvc.perform(post("/api/sales-orders/SO-FIN-PAGE-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-FIN-PAGE-001",
                                  "embryoDetailNo": "EMB-FIN-PAGE-001",
                                  "merchandiser": "老板付款分页",
                                  "note": "付款分页下达一"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        MvcResult assignmentResult2 = mockMvc.perform(post("/api/sales-orders/SO-FIN-PAGE-002/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-FIN-PAGE-002",
                                  "embryoDetailNo": "EMB-FIN-PAGE-002",
                                  "merchandiser": "老板付款分页",
                                  "note": "付款分页下达二"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        String taskNo1 = objectMapper.readTree(assignmentResult1.getResponse().getContentAsString())
                .path("tasks")
                .get(0)
                .path("taskNo")
                .asText();
        String taskNo2 = objectMapper.readTree(assignmentResult2.getResponse().getContentAsString())
                .path("tasks")
                .get(0)
                .path("taskNo")
                .asText();

        mockMvc.perform(post("/api/production-tasks/{taskNo}/expenses", taskNo1)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "category": "PROCESSING",
                                  "vendorName": "付款分页供应商A",
                                  "amount": 300,
                                  "note": "费用单A"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/{taskNo}/expenses", taskNo2)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "category": "PROCESSING",
                                  "vendorName": "付款分页供应商B",
                                  "amount": 180,
                                  "note": "费用单B"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/payments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "paymentNo": "PAY-PAGE-001",
                                  "vendorName": "付款分页供应商A",
                                  "relatedVoucherNo": "AP-001",
                                  "paymentDate": "2026-06-10",
                                  "amount": 120,
                                  "note": "分页付款一"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/payments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "paymentNo": "PAY-PAGE-002",
                                  "vendorName": "付款分页供应商B",
                                  "relatedVoucherNo": "AP-002",
                                  "paymentDate": "2026-06-11",
                                  "amount": 90,
                                  "note": "分页付款二"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/finance/payments/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .queryParam("period", "2026")
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page", is(1)))
                .andExpect(jsonPath("$.size", is(1)))
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].paymentNo", is("PAY-PAGE-002")));
    }

    @Test
    void should_page_finance_receipts_invoice_receipts_invoices_and_acceptances() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        createSalesOrderForPaging(adminToken, "SO-FIN-LEDGER-001", "财务分页客户A", "系统管理员");
        createSalesOrderForPaging(adminToken, "SO-FIN-LEDGER-002", "财务分页客户B", "系统管理员");

        confirmPlanning(adminToken, "SO-FIN-LEDGER-001", "财务分页理单一");
        confirmPlanning(adminToken, "SO-FIN-LEDGER-002", "财务分页理单二");

        MvcResult assignmentResult1 = mockMvc.perform(post("/api/sales-orders/SO-FIN-LEDGER-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-FIN-LEDGER-001",
                                  "embryoDetailNo": "EMB-FIN-LEDGER-001",
                                  "merchandiser": "系统管理员",
                                  "note": "财务分页下达一"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        MvcResult assignmentResult2 = mockMvc.perform(post("/api/sales-orders/SO-FIN-LEDGER-002/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-FIN-LEDGER-002",
                                  "embryoDetailNo": "EMB-FIN-LEDGER-002",
                                  "merchandiser": "系统管理员",
                                  "note": "财务分页下达二"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        String taskNo1 = objectMapper.readTree(assignmentResult1.getResponse().getContentAsString())
                .path("tasks")
                .get(0)
                .path("taskNo")
                .asText();
        String taskNo2 = objectMapper.readTree(assignmentResult2.getResponse().getContentAsString())
                .path("tasks")
                .get(0)
                .path("taskNo")
                .asText();

        mockMvc.perform(post("/api/production-tasks/{taskNo}/expenses", taskNo1)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "category": "PROCESSING",
                                  "vendorName": "财务分页供应商A",
                                  "amount": 300,
                                  "note": "费用单A"
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/production-tasks/{taskNo}/expenses", taskNo2)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "category": "PROCESSING",
                                  "vendorName": "财务分页供应商B",
                                  "amount": 180,
                                  "note": "费用单B"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/invoice-receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiptNo": "IR-PAGE-001",
                                  "vendorName": "财务分页供应商A",
                                  "relatedVoucherNo": "AP-001",
                                  "receiptDate": "2026-06-10",
                                  "amount": 120,
                                  "note": "分页收票一"
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/finance/invoice-receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiptNo": "IR-PAGE-002",
                                  "vendorName": "财务分页供应商B",
                                  "relatedVoucherNo": "AP-002",
                                  "receiptDate": "2026-06-11",
                                  "amount": 80,
                                  "note": "分页收票二"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/invoices")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "invoiceNo": "INV-PAGE-001",
                                  "salesOrderNo": "SO-FIN-LEDGER-001",
                                  "customerCode": "财务分页客户A",
                                  "invoiceDate": "2026-06-10",
                                  "amount": 500,
                                  "note": "分页开票一"
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/finance/invoices")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "invoiceNo": "INV-PAGE-002",
                                  "salesOrderNo": "SO-FIN-LEDGER-002",
                                  "customerCode": "财务分页客户B",
                                  "invoiceDate": "2026-06-11",
                                  "amount": 320,
                                  "note": "分页开票二"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiptNo": "REC-PAGE-001",
                                  "customerCode": "财务分页客户A",
                                  "relatedInvoiceNo": "INV-PAGE-001",
                                  "receiptDate": "2026-06-12",
                                  "amount": 100,
                                  "note": "分页收款一"
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/finance/receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiptNo": "REC-PAGE-002",
                                  "customerCode": "财务分页客户B",
                                  "relatedInvoiceNo": "INV-PAGE-002",
                                  "receiptDate": "2026-06-13",
                                  "amount": 120,
                                  "note": "分页收款二"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/acceptances")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "acceptanceNo": "ACC-PAGE-001",
                                  "customerCode": "财务分页客户A",
                                  "relatedInvoiceNo": "INV-PAGE-001",
                                  "acceptanceDate": "2026-06-14",
                                  "dueDate": "2026-07-14",
                                  "amount": 50,
                                  "note": "分页承兑一"
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/finance/acceptances")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "acceptanceNo": "ACC-PAGE-002",
                                  "customerCode": "财务分页客户B",
                                  "relatedInvoiceNo": "INV-PAGE-002",
                                  "acceptanceDate": "2026-06-15",
                                  "dueDate": "2026-07-15",
                                  "amount": 30,
                                  "note": "分页承兑二"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/finance/invoice-receipts/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .queryParam("period", "2026")
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items[0].receiptNo", is("IR-PAGE-002")));

        mockMvc.perform(get("/api/finance/invoices/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .queryParam("period", "2026")
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items[0].invoiceNo", is("INV-PAGE-002")));

        mockMvc.perform(get("/api/finance/receipts/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .queryParam("period", "2026")
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items[0].receiptNo", is("REC-PAGE-002")));

        mockMvc.perform(get("/api/finance/acceptances/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .queryParam("period", "2026")
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items[0].acceptanceNo", is("ACC-PAGE-002")));
    }

    @Test
    void should_page_finance_order_profit_rows() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        createSalesOrderForPaging(adminToken, "SO-PROFIT-PAGE-001", "利润分页客户A", "系统管理员");
        createSalesOrderForPaging(adminToken, "SO-PROFIT-PAGE-002", "利润分页客户B", "系统管理员");

        confirmPlanning(adminToken, "SO-PROFIT-PAGE-001", "利润分页理单一");
        confirmPlanning(adminToken, "SO-PROFIT-PAGE-002", "利润分页理单二");

        MvcResult assignmentResult1 = mockMvc.perform(post("/api/sales-orders/SO-PROFIT-PAGE-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-PROFIT-PAGE-001",
                                  "embryoDetailNo": "EMB-PROFIT-PAGE-001",
                                  "merchandiser": "系统管理员",
                                  "note": "利润分页下达一"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        MvcResult assignmentResult2 = mockMvc.perform(post("/api/sales-orders/SO-PROFIT-PAGE-002/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-PROFIT-PAGE-002",
                                  "embryoDetailNo": "EMB-PROFIT-PAGE-002",
                                  "merchandiser": "系统管理员",
                                  "note": "利润分页下达二"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        String taskNo1 = objectMapper.readTree(assignmentResult1.getResponse().getContentAsString())
                .path("tasks")
                .get(0)
                .path("taskNo")
                .asText();
        String taskNo2 = objectMapper.readTree(assignmentResult2.getResponse().getContentAsString())
                .path("tasks")
                .get(0)
                .path("taskNo")
                .asText();

        mockMvc.perform(post("/api/production-tasks/{taskNo}/expenses", taskNo1)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "category": "PROCESSING",
                                  "vendorName": "利润分页供应商A",
                                  "amount": 300,
                                  "note": "利润费用单A"
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/production-tasks/{taskNo}/expenses", taskNo2)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "category": "PROCESSING",
                                  "vendorName": "利润分页供应商B",
                                  "amount": 180,
                                  "note": "利润费用单B"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/invoices")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "invoiceNo": "INV-PROFIT-PAGE-001",
                                  "salesOrderNo": "SO-PROFIT-PAGE-001",
                                  "customerCode": "利润分页客户A",
                                  "invoiceDate": "2026-06-10",
                                  "amount": 500,
                                  "note": "利润开票一"
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/finance/invoices")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "invoiceNo": "INV-PROFIT-PAGE-002",
                                  "salesOrderNo": "SO-PROFIT-PAGE-002",
                                  "customerCode": "利润分页客户B",
                                  "invoiceDate": "2026-06-11",
                                  "amount": 700,
                                  "note": "利润开票二"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiptNo": "REC-PROFIT-PAGE-001",
                                  "customerCode": "利润分页客户A",
                                  "relatedInvoiceNo": "INV-PROFIT-PAGE-001",
                                  "receiptDate": "2026-06-12",
                                  "amount": 120,
                                  "note": "利润收款一"
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/finance/acceptances")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "acceptanceNo": "ACC-PROFIT-PAGE-002",
                                  "customerCode": "利润分页客户B",
                                  "relatedInvoiceNo": "INV-PROFIT-PAGE-002",
                                  "acceptanceDate": "2026-06-13",
                                  "dueDate": "2026-08-13",
                                  "amount": 90,
                                  "note": "利润承兑二"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/finance/order-profits/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .queryParam("period", "2026")
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page", is(1)))
                .andExpect(jsonPath("$.size", is(1)))
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].orderNo", is("SO-PROFIT-PAGE-002")))
                .andExpect(jsonPath("$.items[0].customerCode", is("利润分页客户B")))
                .andExpect(jsonPath("$.items[0].revenue", is("700.00")))
                .andExpect(jsonPath("$.items[0].expense", is("180.00")))
                .andExpect(jsonPath("$.items[0].acceptanceAmount", is("90.00")))
                .andExpect(jsonPath("$.items[0].receiptAmount", is("0.00")));
    }

    @Test
    void should_page_finance_voucher_links() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800995001", "业务员联动分页", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800995002", "理单员联动分页", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800995003", "老板联动分页", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800995001", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800995002", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800995003", "Pass@1234");

        createSalesOrderForPaging(salesLogin.accessToken(), "SO-VOUCHER-LINK-001", "联动分页客户A", "业务员联动分页");
        confirmPlanning(clerkLogin.accessToken(), "SO-VOUCHER-LINK-001", "联动分页理单");

        MvcResult assignmentResult = mockMvc.perform(post("/api/sales-orders/SO-VOUCHER-LINK-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-VOUCHER-LINK-001",
                                  "embryoDetailNo": "EMB-VOUCHER-LINK-001",
                                  "merchandiser": "老板联动分页",
                                  "note": "费用单联动分页下达"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        String taskNo = objectMapper.readTree(assignmentResult.getResponse().getContentAsString())
                .path("tasks")
                .get(0)
                .path("taskNo")
                .asText();

        mockMvc.perform(post("/api/production-tasks/{taskNo}/expenses", taskNo)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "category": "PROCESSING",
                                  "vendorName": "联动分页供应商A",
                                  "amount": 300,
                                  "note": "联动费用单"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/payments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "paymentNo": "PAY-VOUCHER-LINK-001",
                                  "vendorName": "联动分页供应商A",
                                  "relatedVoucherNo": "AP-001",
                                  "paymentDate": "2026-06-10",
                                  "amount": 120,
                                  "note": "联动付款一"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/invoice-receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiptNo": "IR-VOUCHER-LINK-001",
                                  "vendorName": "联动分页供应商A",
                                  "relatedVoucherNo": "AP-001",
                                  "receiptDate": "2026-06-11",
                                  "amount": 90,
                                  "note": "联动收票一"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/finance/voucher-links/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .queryParam("period", "2026")
                        .queryParam("voucherNo", "AP-001")
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page", is(1)))
                .andExpect(jsonPath("$.size", is(1)))
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].linkType", is("INVOICE_RECEIPT")))
                .andExpect(jsonPath("$.items[0].documentNo", is("IR-VOUCHER-LINK-001")))
                .andExpect(jsonPath("$.items[0].relatedVoucherNo", is("AP-001")))
                .andExpect(jsonPath("$.items[0].amount", is("90.00")));
    }

    @Test
    void should_page_finance_invoice_links() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        createSalesOrderForPaging(adminToken, "SO-INVOICE-LINK-001", "发票联动客户A", "系统管理员");
        confirmPlanning(adminToken, "SO-INVOICE-LINK-001", "发票联动理单");

        mockMvc.perform(post("/api/finance/invoices")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "invoiceNo": "INV-INVOICE-LINK-001",
                                  "salesOrderNo": "SO-INVOICE-LINK-001",
                                  "customerCode": "发票联动客户A",
                                  "invoiceDate": "2026-06-10",
                                  "amount": 500,
                                  "note": "发票联动开票"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiptNo": "REC-INVOICE-LINK-001",
                                  "customerCode": "发票联动客户A",
                                  "relatedInvoiceNo": "INV-INVOICE-LINK-001",
                                  "receiptDate": "2026-06-11",
                                  "amount": 120,
                                  "note": "发票联动收款一"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/acceptances")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "acceptanceNo": "ACC-INVOICE-LINK-001",
                                  "customerCode": "发票联动客户A",
                                  "relatedInvoiceNo": "INV-INVOICE-LINK-001",
                                  "acceptanceDate": "2026-06-12",
                                  "dueDate": "2026-08-12",
                                  "amount": 80,
                                  "note": "发票联动承兑一"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/finance/invoice-links/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .queryParam("period", "2026")
                        .queryParam("invoiceNo", "INV-INVOICE-LINK-001")
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page", is(1)))
                .andExpect(jsonPath("$.size", is(1)))
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].linkType", is("ACCEPTANCE")))
                .andExpect(jsonPath("$.items[0].documentNo", is("ACC-INVOICE-LINK-001")))
                .andExpect(jsonPath("$.items[0].relatedInvoiceNo", is("INV-INVOICE-LINK-001")))
                .andExpect(jsonPath("$.items[0].amount", is("80.00")));
    }

    @Test
    void should_page_finance_expense_vouchers() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        createSalesOrderForPaging(adminToken, "SO-VOUCHER-PAGE-001", "费用单分页客户A", "系统管理员");
        createSalesOrderForPaging(adminToken, "SO-VOUCHER-PAGE-002", "费用单分页客户B", "系统管理员");
        confirmPlanning(adminToken, "SO-VOUCHER-PAGE-001", "费用单分页理单一");
        confirmPlanning(adminToken, "SO-VOUCHER-PAGE-002", "费用单分页理单二");

        mockMvc.perform(post("/api/sales-orders/SO-VOUCHER-PAGE-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-VOUCHER-PAGE-001",
                                  "embryoDetailNo": "EMB-VOUCHER-PAGE-001",
                                  "merchandiser": "系统管理员",
                                  "note": "费用单分页下达一"
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/sales-orders/SO-VOUCHER-PAGE-002/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-VOUCHER-PAGE-002",
                                  "embryoDetailNo": "EMB-VOUCHER-PAGE-002",
                                  "merchandiser": "系统管理员",
                                  "note": "费用单分页下达二"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/PT-001/expenses")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "category": "PROCESSING",
                                  "vendorName": "费用单分页供应商A",
                                  "amount": 300,
                                  "note": "费用单A"
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/production-tasks/PT-002/expenses")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "category": "PROCESSING",
                                  "vendorName": "费用单分页供应商B",
                                  "amount": 180,
                                  "note": "费用单B"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/finance/expense-vouchers/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .queryParam("period", "2026")
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page", is(1)))
                .andExpect(jsonPath("$.size", is(1)))
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].voucherNo", is("AP-002")))
                .andExpect(jsonPath("$.items[0].vendorName", is("费用单分页供应商B")))
                .andExpect(jsonPath("$.items[0].amount", is("180.00")));
    }

    @Test
    void should_page_finance_rework_settlements() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        createSalesOrderForPaging(adminToken, "SO-RWS-PAGE-001", "返工核销分页客户A", "系统管理员");
        confirmPlanning(adminToken, "SO-RWS-PAGE-001", "返工核销分页理单");

        mockMvc.perform(post("/api/sales-orders/SO-RWS-PAGE-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-RWS-PAGE-001",
                                  "embryoDetailNo": "EMB-RWS-PAGE-001",
                                  "merchandiser": "系统管理员",
                                  "note": "返工核销分页下达"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "染厂A",
                                  "batchNo": "RWS-LOT-001",
                                  "inputQty": 100,
                                  "outputQty": 90,
                                  "processingFee": 180,
                                  "note": "返工核销分页工序"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 5,
                                  "note": "返工一"
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(put("/api/production-tasks/PT-001/process-reworks/RW-001/return")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/finance/rework-settlements")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "settlementNo": "RWS-PAGE-001",
                                  "reworkNo": "RW-001",
                                  "settlementDate": "2026-06-20",
                                  "note": "返工核销一"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/finance/rework-settlements/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .queryParam("period", "2026")
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page", is(1)))
                .andExpect(jsonPath("$.size", is(1)))
                .andExpect(jsonPath("$.total", is(1)))
                .andExpect(jsonPath("$.totalPages", is(1)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].settlementNo", is("RWS-PAGE-001")))
                .andExpect(jsonPath("$.items[0].reworkNo", is("RW-001")))
                .andExpect(jsonPath("$.items[0].processingFee", is("10.00")));
    }

    @Test
    void should_page_finance_pending_rework_candidates() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        createSalesOrderForPaging(adminToken, "SO-PRC-PAGE-001", "返工候选分页客户A", "系统管理员");
        confirmPlanning(adminToken, "SO-PRC-PAGE-001", "返工候选分页理单");

        mockMvc.perform(post("/api/sales-orders/SO-PRC-PAGE-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-PRC-PAGE-001",
                                  "embryoDetailNo": "EMB-PRC-PAGE-001",
                                  "merchandiser": "系统管理员",
                                  "note": "返工候选分页下达"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "绍兴染整厂",
                                  "batchNo": "REC-LOT-02",
                                  "inputQty": 100,
                                  "outputQty": 100,
                                  "processingFee": 290,
                                  "note": "返工候选分页工序"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 12,
                                  "note": "返工候选一"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reworkNo", is("RW-001")));
        mockMvc.perform(put("/api/production-tasks/PT-001/process-reworks/RW-001/return")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 8,
                                  "note": "返工候选二"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reworkNo", is("RW-002")));
        mockMvc.perform(put("/api/production-tasks/PT-001/process-reworks/RW-002/return")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 6,
                                  "note": "已核销返工"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reworkNo", is("RW-003")));
        mockMvc.perform(put("/api/production-tasks/PT-001/process-reworks/RW-003/return")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/finance/rework-settlements")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "settlementNo": "RWS-PRC-PAGE-001",
                                  "reworkNo": "RW-003",
                                  "settlementDate": "2026-06-20",
                                  "note": "核销第三条返工"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reworkNo", is("RW-003")));

        mockMvc.perform(get("/api/finance/pending-rework-candidates/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .queryParam("period", "2026")
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page", is(1)))
                .andExpect(jsonPath("$.size", is(1)))
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].reworkNo", is("RW-002")))
                .andExpect(jsonPath("$.items[0].taskNo", is("PT-001")))
                .andExpect(jsonPath("$.items[0].reportNo", is("PR-001")))
                .andExpect(jsonPath("$.items[0].processType", is("DYEING")))
                .andExpect(jsonPath("$.items[0].outsourceFactory", is("绍兴染整厂")))
                .andExpect(jsonPath("$.items[0].batchNo", is("REC-LOT-02")))
                .andExpect(jsonPath("$.items[0].reworkQty", is("8.00")))
                .andExpect(jsonPath("$.items[0].processingFee", is("23.20")));

        mockMvc.perform(get("/api/finance/pending-rework-candidates/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .queryParam("period", "2026")
                        .queryParam("page", "2")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page", is(2)))
                .andExpect(jsonPath("$.size", is(1)))
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].reworkNo", is("RW-001")))
                .andExpect(jsonPath("$.items[0].processingFee", is("34.80")));
    }

    @Test
    void should_refresh_and_logout_tokens() throws Exception {
        LoginResponse adminLogin = loginWithPassword("13900000000", "Admin@123");

        mockMvc.perform(get("/api/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phone", is("13900000000")))
                .andExpect(jsonPath("$.roles", hasSize(1)))
                .andExpect(jsonPath("$.roles[*].code", hasItem("ADMIN")))
                .andExpect(jsonPath("$.roles[*].name", hasItem("系统管理员")))
                .andExpect(jsonPath("$.permissions").isArray())
                .andExpect(jsonPath("$.permissions", hasItem("dashboard:menu")))
                .andExpect(jsonPath("$.permissions", hasItem("dashboard:route")))
                .andExpect(jsonPath("$.permissions", hasItem("permission:tree:view")))
                .andExpect(jsonPath("$.isSuperAdmin", is(true)));

        MvcResult refreshResult = mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(adminLogin.refreshToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty())
                .andExpect(jsonPath("$.user.roles", hasSize(1)))
                .andExpect(jsonPath("$.user.roles[*].code", hasItem("ADMIN")))
                .andExpect(jsonPath("$.user.permissions", hasItem("dashboard:menu")))
                .andExpect(jsonPath("$.user.permissions", hasItem("permission:tree:view")))
                .andExpect(jsonPath("$.user.isSuperAdmin", is(true)))
                .andReturn();

        LoginResponse refreshed = readLoginResponse(refreshResult);

        mockMvc.perform(post("/api/auth/logout")
                        .header(HttpHeaders.AUTHORIZATION, bearer(refreshed.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(refreshed.refreshToken())))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, bearer(refreshed.accessToken())))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "refreshToken": "%s"
                                }
                                """.formatted(refreshed.refreshToken())))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code", is("SESSION_INVALID")));
    }

    @Test
    void should_enforce_role_based_access_and_data_scopes() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138003", "业务员甲", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138004", "跟单员甲", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138005", "仓库员甲", List.of("WAREHOUSE"), List.of("WH-FG"));
        approvePendingUser(adminToken, "13800138006", "财务甲", List.of("FINANCE"), List.of());
        approvePendingUser(adminToken, "13800138007", "理单员甲", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138008", "老板甲", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138003", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138004", "Pass@1234");
        LoginResponse warehouseLogin = loginWithPassword("13800138005", "Pass@1234");
        LoginResponse financeLogin = loginWithPassword("13800138006", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138007", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138008", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-AUTH-001",
                                  "customerCode": "CUST-001",
                                  "salesperson": "业务员甲",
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
                .andExpect(jsonPath("$.salesperson", is("业务员甲")));

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-AUTH-002",
                                  "customerCode": "CUST-001",
                                  "salesperson": "他人业务员",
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
                .andExpect(jsonPath("$.code", is("DATA_SCOPE_DENIED")));

        mockMvc.perform(post("/api/sales-orders/SO-AUTH-001/confirm")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "merchandiser": "跟单员甲"
                                }
                                """))
                .andExpect(status().isGone())
                .andExpect(jsonPath("$.code", is("LEGACY_API_REMOVED")))
                .andExpect(jsonPath("$.message", is("旧销售确认接口已下线，请先完成理单确认，再使用生产任务下达接口")));

        confirmPlanning(clerkLogin.accessToken(), "SO-AUTH-001", "理单员已核对缺口");

        mockMvc.perform(post("/api/sales-orders/SO-AUTH-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-AUTH-001",
                                  "embryoDetailNo": "EMB-AUTH-001",
                                  "merchandiser": "跟单员甲",
                                  "note": "老板甲正式下达"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks", hasSize(1)));

        mockMvc.perform(post("/api/inventory/opening-batches")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemCode": "SKU-FABRIC-001",
                                  "warehouseCode": "WH-FG",
                                  "batchNo": "BATCH-AUTH-001",
                                  "quantity": 20,
                                  "unitCost": 18
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/inventory/opening-batches")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemCode": "SKU-FABRIC-001",
                                  "warehouseCode": "WH-OTHER",
                                  "batchNo": "BATCH-AUTH-002",
                                  "quantity": 20,
                                  "unitCost": 18
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code", is("DATA_SCOPE_DENIED")));

        mockMvc.perform(get("/api/delivery-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.pendingOrders", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.summary.availableBatchLots", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.pendingOrders[*].orderNo", hasItem("SO-AUTH-001")))
                .andExpect(jsonPath("$.pendingOrders[?(@.orderNo=='SO-AUTH-001')].pendingQty", hasItem("100.00")))
                .andExpect(jsonPath("$.availableBatchLots[*].batchNo", hasItem("BATCH-AUTH-001")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='BATCH-AUTH-001')].orderNo", hasItem("SO-AUTH-001")))
                .andExpect(jsonPath("$.deliveryOrders[*].deliveryNo", not(hasItem("DO-AUTH-001"))));

        mockMvc.perform(post("/api/delivery-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deliveryNo": "DO-AUTH-001",
                                  "orderNo": "SO-AUTH-001",
                                  "itemCode": "SKU-FABRIC-001",
                                  "allocations": [
                                    {
                                      "batchNo": "BATCH-AUTH-001",
                                      "quantity": 10
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code", is("PERMISSION_DENIED")));

        mockMvc.perform(post("/api/delivery-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deliveryNo": "DO-AUTH-001",
                                  "orderNo": "SO-AUTH-001",
                                  "itemCode": "SKU-FABRIC-001",
                                  "allocations": [
                                    {
                                      "batchNo": "BATCH-AUTH-001",
                                      "quantity": 10
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.deliveryNo", is("DO-AUTH-001")))
                .andExpect(jsonPath("$.status", is("PARTIALLY_SHIPPED")));

        mockMvc.perform(get("/api/delivery-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.pendingOrders", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.summary.availableBatchLots", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.summary.createdDeliveryOrders", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.pendingOrders[?(@.orderNo=='SO-AUTH-001')].pendingQty", hasItem("90.00")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='BATCH-AUTH-001')].availableQty", hasItem("10.00")))
                .andExpect(jsonPath("$.deliveryOrders[*].deliveryNo", hasItem("DO-AUTH-001")))
                .andExpect(jsonPath("$.deliveryOrders[?(@.deliveryNo=='DO-AUTH-001')].orderNo", hasItem("SO-AUTH-001")));

        mockMvc.perform(get("/api/reports/profit-share/2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken())))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code", is("PERMISSION_DENIED")));

        mockMvc.perform(get("/api/reports/profit-share/2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.period", is("2026")));

        mockMvc.perform(get("/api/dashboard/summary")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.salesOrders", is(1)))
                .andExpect(jsonPath("$.productionTasks", is(0)));

        mockMvc.perform(get("/api/dashboard/summary")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.salesOrders", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.batchLots", greaterThanOrEqualTo(1)));
    }

    @Test
    void should_show_sales_workbench_and_order_confirmation_result() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138056", "业务员销售页", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138057", "跟单员销售页", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138058", "老板销售页", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138056", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138058", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-SALES-WORKBENCH-001",
                                  "orderDate": "2026-06-09",
                                  "customerCode": "CUST-SALES",
                                  "salesperson": "业务员销售页",
                                  "deliveryDueDate": "2026-06-30",
                                  "orderWeightKg": 320.5,
                                  "orderAmount": 5800,
                                  "remark": "客户要求先出黑色，再补奶白",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-SALES-001",
                                      "productName": "德绒布",
                                      "colorName": "黑色",
                                      "colorCode": "19-3911TCX",
                                      "orderedQty": 100,
                                      "unitPrice": 42
                                    },
                                    {
                                      "itemCode": "SKU-SALES-002",
                                      "productName": "摇粒绒",
                                      "colorName": "奶白",
                                      "colorCode": "11-0608TCX",
                                      "orderedQty": 50,
                                      "unitPrice": 38
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderWeightKg", is("320.50")))
                .andExpect(jsonPath("$.orderAmount", is("5800.00")));

        mockMvc.perform(get("/api/sales-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.totalOrders", is(1)))
                .andExpect(jsonPath("$.summary.pendingConfirmationOrders", is(1)))
                .andExpect(jsonPath("$.summary.confirmedOrders", is(0)))
                .andExpect(jsonPath("$.summary.totalShortageQty", is("0.00")))
                .andExpect(jsonPath("$.orders", hasSize(1)))
                .andExpect(jsonPath("$.orders[0].orderNo", is("SO-SALES-WORKBENCH-001")))
                .andExpect(jsonPath("$.orders[0].orderDate", is("2026-06-09")))
                .andExpect(jsonPath("$.orders[0].customerCode", is("CUST-SALES")))
                .andExpect(jsonPath("$.orders[0].orderWeightKg", is("320.50")))
                .andExpect(jsonPath("$.orders[0].orderAmount", is("5800.00")))
                .andExpect(jsonPath("$.orders[0].itemSummary", is("德绒布 / 黑色 (19-3911TCX) 等 2 款")))
                .andExpect(jsonPath("$.orders[0].totalOrderedQty", is("150.00")))
                .andExpect(jsonPath("$.orders[0].deliveryDueDate", is("2026-06-30")))
                .andExpect(jsonPath("$.orders[0].remark", is("客户要求先出黑色，再补奶白")))
                .andExpect(jsonPath("$.orders[0].status", is("DRAFT")))
                .andExpect(jsonPath("$.orders[0].shortageQty", is("")));

        confirmPlanning(adminToken, "SO-SALES-WORKBENCH-001", "理单已完成，待老板下达");

        mockMvc.perform(post("/api/sales-orders/SO-SALES-WORKBENCH-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-SALES-001",
                                  "embryoDetailNo": "EMB-SALES-001",
                                  "merchandiser": "跟单员销售页",
                                  "note": "老板销售页正式下达"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks", hasSize(2)));

        mockMvc.perform(get("/api/sales-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.totalOrders", is(1)))
                .andExpect(jsonPath("$.summary.pendingConfirmationOrders", is(0)))
                .andExpect(jsonPath("$.summary.confirmedOrders", is(1)))
                .andExpect(jsonPath("$.summary.totalShortageQty", is("150.00")))
                .andExpect(jsonPath("$.orders", hasSize(1)))
                .andExpect(jsonPath("$.orders[0].orderWeightKg", is("320.50")))
                .andExpect(jsonPath("$.orders[0].orderAmount", is("5800.00")))
                .andExpect(jsonPath("$.orders[0].status", is("CONFIRMED")))
                .andExpect(jsonPath("$.orders[0].remark", is("客户要求先出黑色，再补奶白")))
                .andExpect(jsonPath("$.orders[0].merchandiser", is("跟单员销售页")))
                .andExpect(jsonPath("$.orders[0].shortageQty", is("150.00")))
                .andExpect(jsonPath("$.orders[0].plannedInputQty", is("162.00")));
    }

    @Test
    void should_import_sales_orders_from_customer_order_excel() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138126", "业务员导入", List.of("SALES"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138126", "Pass@1234");
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "客户订单总表.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                sampleSalesOrderImportWorkbook());

        MockMultipartHttpServletRequestBuilder importRequest = multipart("/api/sales-orders/import")
                .file(file);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.importedOrders", is(2)))
                .andExpect(jsonPath("$.importedLines", is(3)))
                .andExpect(jsonPath("$.orders", hasSize(2)))
                .andExpect(jsonPath("$.orders[0].orderNo", is("SO-IMPORT-001")))
                .andExpect(jsonPath("$.orders[0].lineCount", is(2)))
                .andExpect(jsonPath("$.orders[1].orderNo", is("SO-IMPORT-002")))
                .andExpect(jsonPath("$.orders[1].lineCount", is(1)));

        mockMvc.perform(get("/api/sales-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.totalOrders", is(2)))
                .andExpect(jsonPath("$.orders", hasSize(2)))
                .andExpect(jsonPath("$.orders[0].orderNo", is("SO-IMPORT-001")))
                .andExpect(jsonPath("$.orders[0].customerCode", is("浙江客户A")))
                .andExpect(jsonPath("$.orders[0].orderWeightKg", is("320.50")))
                .andExpect(jsonPath("$.orders[0].orderAmount", is("5800.00")))
                .andExpect(jsonPath("$.orders[0].deliveryDueDate", is("2026-06-30")))
                .andExpect(jsonPath("$.orders[0].totalOrderedQty", is("150.00")))
                .andExpect(jsonPath("$.orders[0].itemSummary", is("DG-001 / 黑色 (19-3911TCX) 等 2 款")))
                .andExpect(jsonPath("$.orders[1].orderNo", is("SO-IMPORT-002")))
                .andExpect(jsonPath("$.orders[1].customerCode", is("江苏客户B")))
                .andExpect(jsonPath("$.orders[1].orderWeightKg", is("180.00")))
                .andExpect(jsonPath("$.orders[1].orderAmount", is("3240.00")))
                .andExpect(jsonPath("$.orders[1].deliveryDueDate", is("2026-07-02")))
                .andExpect(jsonPath("$.orders[1].itemSummary", is("YR-010 / 奶白 (11-0608TCX)")));
    }

    @Test
    void should_create_production_assignment_from_independent_workbench() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();


        approvePendingUser(adminToken, "13800138083", "业务员下达", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138084", "老板下达", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138083", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138084", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-ASSIGN-001",
                                  "orderDate": "2026-06-09",
                                  "customerCode": "CUST-ASSIGN",
                                  "salesperson": "业务员下达",
                                  "deliveryDueDate": "2026-06-25",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-ASSIGN-001",
                                      "productName": "空气层",
                                      "colorName": "雾灰",
                                      "colorCode": "17-1500TCX",
                                      "orderedQty": 100,
                                      "unitPrice": 45
                                    },
                                    {
                                      "itemCode": "SKU-ASSIGN-002",
                                      "productName": "摇粒绒",
                                      "colorName": "奶白",
                                      "colorCode": "11-0608TCX",
                                      "orderedQty": 80,
                                      "unitPrice": 42
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/production-assignment-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.pendingOrders", is(0)))
                .andExpect(jsonPath("$.summary.issuedAssignments", is(0)))
                .andExpect(jsonPath("$.summary.totalShortageQty", is("0.00")))
                .andExpect(jsonPath("$.pendingOrders", hasSize(0)))
                .andExpect(jsonPath("$.issuedAssignments", hasSize(0)));

        confirmPlanning(adminToken, "SO-ASSIGN-001", "理单已完成，允许老板下达");

        mockMvc.perform(get("/api/production-assignment-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.pendingOrders", is(1)))
                .andExpect(jsonPath("$.summary.issuedAssignments", is(0)))
                .andExpect(jsonPath("$.summary.totalShortageQty", is("180.00")))
                .andExpect(jsonPath("$.pendingOrders", hasSize(1)))
                .andExpect(jsonPath("$.pendingOrders[0].orderNo", is("SO-ASSIGN-001")))
                .andExpect(jsonPath("$.pendingOrders[0].orderDate", is("2026-06-09")))
                .andExpect(jsonPath("$.pendingOrders[0].deliveryDueDate", is("2026-06-25")))
                .andExpect(jsonPath("$.pendingOrders[0].itemSummary", org.hamcrest.Matchers.containsString("2")))
                .andExpect(jsonPath("$.pendingOrders[0].plannedBy", is("系统管理员")))
                .andExpect(jsonPath("$.pendingOrders[0].planningNote", is("理单已完成，允许老板下达")))
                .andExpect(jsonPath("$.pendingOrders[0].shortageQty", is("180.00")))
                .andExpect(jsonPath("$.pendingOrders[0].demands", hasSize(2)))
                .andExpect(jsonPath("$.pendingOrders[0].demands[0].itemCode", is("SKU-ASSIGN-001")))
                .andExpect(jsonPath("$.pendingOrders[0].demands[1].itemCode", is("SKU-ASSIGN-002")))
                .andExpect(jsonPath("$.issuedAssignments", hasSize(0)));

        mockMvc.perform(post("/api/sales-orders/SO-ASSIGN-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-001",
                                  "embryoDetailNo": "EMB-001",
                                  "merchandiser": "跟单员外协一组",
                                  "note": "老板确认后正式下达"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.assignmentNo", is("PA-001")))
                .andExpect(jsonPath("$.salesOrderNo", is("SO-ASSIGN-001")))
                .andExpect(jsonPath("$.instructionSheetNo", is("INS-001")))
                .andExpect(jsonPath("$.embryoDetailNo", is("EMB-001")))
                .andExpect(jsonPath("$.issuedBy", is("老板下达")))
                .andExpect(jsonPath("$.merchandiser", is("跟单员外协一组")))
                .andExpect(jsonPath("$.lossRate", is("0.08")))
                .andExpect(jsonPath("$.totalShortageQty", is("180.00")))
                .andExpect(jsonPath("$.totalPlannedInputQty", is("194.40")))
                .andExpect(jsonPath("$.tasks", hasSize(2)))
                .andExpect(jsonPath("$.tasks[0].taskNo", is("PT-001")))
                .andExpect(jsonPath("$.tasks[1].taskNo", is("PT-002")))
                .andExpect(jsonPath("$.tasks[0].plannedInputQty", is(108.00)))
                .andExpect(jsonPath("$.tasks[1].plannedInputQty", is(86.40)));

        mockMvc.perform(get("/api/production-assignment-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.pendingOrders", is(0)))
                .andExpect(jsonPath("$.summary.issuedAssignments", is(1)))
                .andExpect(jsonPath("$.summary.totalShortageQty", is("0.00")))
                .andExpect(jsonPath("$.pendingOrders", hasSize(0)))
                .andExpect(jsonPath("$.issuedAssignments", hasSize(1)))
                .andExpect(jsonPath("$.issuedAssignments[0].assignmentNo", is("PA-001")))
                .andExpect(jsonPath("$.issuedAssignments[0].salesOrderNo", is("SO-ASSIGN-001")))
                .andExpect(jsonPath("$.issuedAssignments[0].instructionSheetNo", is("INS-001")))
                .andExpect(jsonPath("$.issuedAssignments[0].embryoDetailNo", is("EMB-001")))
                .andExpect(jsonPath("$.issuedAssignments[0].merchandiser", is("跟单员外协一组")))
                .andExpect(jsonPath("$.issuedAssignments[0].lossRate", is("0.08")))
                .andExpect(jsonPath("$.issuedAssignments[0].tasks", hasSize(2)))
                .andExpect(jsonPath("$.issuedAssignments[0].tasks[0].taskNo", is("PT-001")))
                .andExpect(jsonPath("$.issuedAssignments[0].tasks[1].taskNo", is("PT-002")))
                .andExpect(jsonPath("$.issuedAssignments[0].tasks[0].taskStatus", is("CREATED")))
                .andExpect(jsonPath("$.issuedAssignments[0].tasks[0].totalInputQty", is("0.00")))
                .andExpect(jsonPath("$.issuedAssignments[0].tasks[0].totalOutputQty", is("0.00")))
                .andExpect(jsonPath("$.issuedAssignments[0].tasks[1].totalInputQty", is("0.00")))
                .andExpect(jsonPath("$.issuedAssignments[0].tasks[1].totalOutputQty", is("0.00")))
                .andExpect(jsonPath("$.issuedAssignments[0].taskNo", is("PT-001")))
                .andExpect(jsonPath("$.issuedAssignments[0].taskStatus", is("CREATED")));
    }

    @Test
    void should_allow_builtin_boss_role_to_issue_production_assignment() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138121", "业务员老板角色", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138122", "老板内置角色", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138121", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800138122", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-BOSS-001",
                                  "orderDate": "2026-06-09",
                                  "customerCode": "CUST-BOSS",
                                  "salesperson": "业务员老板角色",
                                  "deliveryDueDate": "2026-06-28",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-BOSS-001",
                                      "productName": "德绒双面布",
                                      "colorName": "咖灰",
                                      "colorCode": "18-1304TCX",
                                      "orderedQty": 120,
                                      "unitPrice": 48
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-BOSS-001", "理单完成，移交老板");

        mockMvc.perform(get("/api/production-assignment-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pendingOrders[0].orderNo", is("SO-BOSS-001")))
                .andExpect(jsonPath("$.pendingOrders[0].latestLossReview", nullValue()));

        mockMvc.perform(post("/api/sales-orders/SO-BOSS-001/loss-reviews")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "note": "老板已完成核损耗"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reviewNo", is("LR-001")))
                .andExpect(jsonPath("$.salesOrderNo", is("SO-BOSS-001")))
                .andExpect(jsonPath("$.lossRate", is("0.05")));

        mockMvc.perform(get("/api/production-assignment-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.pendingLossReviews", is(0)))
                .andExpect(jsonPath("$.summary.readyToIssueOrders", is(1)))
                .andExpect(jsonPath("$.pendingOrders[0].latestLossReview.reviewNo", is("LR-001")))
                .andExpect(jsonPath("$.pendingOrders[0].latestLossReview.lossRate", is("0.05")));

        mockMvc.perform(post("/api/sales-orders/SO-BOSS-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "lossReviewNo": "LR-001",
                                  "instructionSheetNo": "INS-BOSS-001",
                                  "embryoDetailNo": "EMB-BOSS-001",
                                  "merchandiser": "跟单员老板角色",
                                  "note": "老板内置角色正式下达"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.salesOrderNo", is("SO-BOSS-001")))
                .andExpect(jsonPath("$.lossReviewNo", is("LR-001")))
                .andExpect(jsonPath("$.issuedBy", is("老板内置角色")))
                .andExpect(jsonPath("$.tasks", hasSize(1)));
    }

    @Test
    void should_export_production_assignment_workbook_for_selected_order() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138150", "业务员导出", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138151", "理单员导出", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138152", "老板导出", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138150", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138151", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138152", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-EXPORT-001",
                                  "orderDate": "2026-06-09",
                                  "customerCode": "CUST-EXPORT",
                                  "salesperson": "业务员导出",
                                  "deliveryDueDate": "2026-06-30",
                                  "remark": "导出任务下达工作簿",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-EXPORT-001",
                                      "productName": "德绒面料",
                                      "colorName": "黑色",
                                      "colorCode": "19-3911TCX",
                                      "orderedQty": 120,
                                      "unitPrice": 38
                                    },
                                    {
                                      "itemCode": "SKU-EXPORT-002",
                                      "productName": "鸟眼布",
                                      "colorName": "深灰",
                                      "colorCode": "19-4104TCX",
                                      "orderedQty": 80,
                                      "unitPrice": 35
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(clerkLogin.accessToken(), "SO-EXPORT-001", "理单员已确认导出订单");

        mockMvc.perform(post("/api/sales-orders/SO-EXPORT-001/loss-reviews")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "note": "老板已确认 8% 损耗"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reviewNo", is("LR-001")));

        MvcResult exportResult = mockMvc.perform(post("/api/sales-orders/SO-EXPORT-001/production-assignment-workbook")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "lossReviewNo": "LR-001",
                                  "instructionSheetNo": "INS-EXPORT-001",
                                  "embryoDetailNo": "EMB-EXPORT-001",
                                  "merchandiser": "跟单员导出",
                                  "note": "导出加工指示单与投胚明细"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        org.hamcrest.Matchers.containsString("SO-EXPORT-001-production-assignment.xlsx")))
                .andReturn();

        try (var workbook = WorkbookFactory.create(
                new ByteArrayInputStream(exportResult.getResponse().getContentAsByteArray()))) {
            org.junit.jupiter.api.Assertions.assertEquals(2, workbook.getNumberOfSheets());
            org.junit.jupiter.api.Assertions.assertEquals("加工指示单", workbook.getSheetName(0));
            org.junit.jupiter.api.Assertions.assertEquals("投胚明细", workbook.getSheetName(1));

            Sheet instructionSheet = workbook.getSheetAt(0);
            org.junit.jupiter.api.Assertions.assertEquals("加工指示单", instructionSheet.getRow(0).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("SO-EXPORT-001", instructionSheet.getRow(1).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("INS-EXPORT-001", instructionSheet.getRow(2).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("跟单员导出", instructionSheet.getRow(2).getCell(7).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("SKU-EXPORT-001", instructionSheet.getRow(5).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("德绒面料", instructionSheet.getRow(5).getCell(1).getStringCellValue());

            Sheet embryoSheet = workbook.getSheetAt(1);
            org.junit.jupiter.api.Assertions.assertEquals("投胚明细", embryoSheet.getRow(0).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("EMB-EXPORT-001", embryoSheet.getRow(1).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("LR-001", embryoSheet.getRow(2).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("SKU-EXPORT-001", embryoSheet.getRow(5).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals(129.60, embryoSheet.getRow(5).getCell(6).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals("SKU-EXPORT-002", embryoSheet.getRow(6).getCell(1).getStringCellValue());
        }
    }

    @Test
    void should_render_production_assignment_printable_html_for_selected_order() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138153", "业务员打印", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138154", "理单员打印", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138155", "老板打印", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138153", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138154", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138155", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-PRINT-001",
                                  "orderDate": "2026-06-09",
                                  "customerCode": "CUST-PRINT",
                                  "salesperson": "业务员打印",
                                  "deliveryDueDate": "2026-06-30",
                                  "remark": "打印任务下达草稿",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-PRINT-001",
                                      "productName": "德绒面料",
                                      "colorName": "墨黑",
                                      "colorCode": "19-3911TCX",
                                      "orderedQty": 120,
                                      "unitPrice": 38
                                    },
                                    {
                                      "itemCode": "SKU-PRINT-002",
                                      "productName": "鸟眼布",
                                      "colorName": "深灰",
                                      "colorCode": "19-4104TCX",
                                      "orderedQty": 80,
                                      "unitPrice": 35
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-FINANCE-AUTO-001", "理单已完成，准备自动编号财务单据");

        MvcResult assignmentResult = mockMvc.perform(post("/api/sales-orders/SO-FINANCE-AUTO-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-FINANCE-AUTO-001",
                                  "embryoDetailNo": "EMB-FINANCE-AUTO-001",
                                  "merchandiser": "跟单员财务",
                                  "note": "老板财务正式下达"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks", hasSize(1)))
                .andReturn();

        String taskNo = objectMapper.readTree(assignmentResult.getResponse().getContentAsString())
                .path("tasks")
                .get(0)
                .path("taskNo")
                .asText();

        confirmPlanning(clerkLogin.accessToken(), "SO-PRINT-001", "理单员已确认打印订单");

        mockMvc.perform(post("/api/sales-orders/SO-PRINT-001/loss-reviews")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "note": "老板已确认打印口径损耗"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reviewNo", is("LR-001")));

        mockMvc.perform(post("/api/sales-orders/SO-PRINT-001/production-assignment-print")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "lossReviewNo": "LR-001",
                                  "instructionSheetNo": "INS-PRINT-001",
                                  "embryoDetailNo": "EMB-PRINT-001",
                                  "merchandiser": "跟单员打印",
                                  "note": "打印加工指示单与投胚明细"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, org.hamcrest.Matchers.containsString("text/html")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("任务下达打印")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("INS-PRINT-001")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("EMB-PRINT-001")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("跟单员打印")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("加工指示单")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("投胚明细")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("SKU-PRINT-001")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("德绒面料")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("129.60")));
    }

    @Test
    void should_export_color_inventory_summary_workbook() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138161", "业务员颜色导出", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138162", "仓管颜色导出", List.of("WAREHOUSE"), List.of("WH-FG"));
        approvePendingUser(adminToken, "13800138163", "理单员颜色导出", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138164", "老板颜色导出", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138161", "Pass@1234");
        LoginResponse warehouseLogin = loginWithPassword("13800138162", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138163", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138164", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-COLOR-EXPORT-001",
                                  "orderDate": "2026-06-09",
                                  "customerCode": "CUST-COLOR-EXPORT",
                                  "salesperson": "业务员颜色导出",
                                  "deliveryDueDate": "2026-06-30",
                                  "remark": "导出颜色库存汇总",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-COLOR-EXPORT-001",
                                      "productName": "德绒面料",
                                      "colorName": "黑色",
                                      "colorCode": "19-3911TCX",
                                      "orderedQty": 120,
                                      "unitPrice": 38
                                    },
                                    {
                                      "itemCode": "SKU-COLOR-EXPORT-002",
                                      "productName": "德绒面料",
                                      "colorName": "深灰色",
                                      "colorCode": "19-4104TCX",
                                      "orderedQty": 80,
                                      "unitPrice": 35
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/inventory/opening-batches")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemCode": "SKU-COLOR-EXPORT-001",
                                  "warehouseCode": "WH-FG",
                                  "batchNo": "BATCH-COLOR-001",
                                  "quantity": 20,
                                  "unitCost": 18
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/inventory/opening-batches")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemCode": "SKU-COLOR-EXPORT-002",
                                  "warehouseCode": "WH-FG",
                                  "batchNo": "BATCH-COLOR-002",
                                  "quantity": 10,
                                  "unitCost": 17
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(clerkLogin.accessToken(), "SO-COLOR-EXPORT-001", "理单员已确认颜色库存缺口");

        mockMvc.perform(post("/api/sales-orders/SO-COLOR-EXPORT-001/loss-reviews")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "note": "老板已确认 8% 损耗"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reviewNo", is("LR-001")));

        MvcResult exportResult = mockMvc.perform(get("/api/sales-orders/SO-COLOR-EXPORT-001/color-summary-workbook")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        org.hamcrest.Matchers.containsString("SO-COLOR-EXPORT-001-color-summary.xlsx")))
                .andReturn();

        try (var workbook = WorkbookFactory.create(
                new ByteArrayInputStream(exportResult.getResponse().getContentAsByteArray()))) {
            org.junit.jupiter.api.Assertions.assertEquals(1, workbook.getNumberOfSheets());
            org.junit.jupiter.api.Assertions.assertEquals("产品名-颜色库存汇总表", workbook.getSheetName(0));

            Sheet summarySheet = workbook.getSheetAt(0);
            org.junit.jupiter.api.Assertions.assertEquals(
                    "产品名-颜色库存汇总表",
                    summarySheet.getRow(0).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals(
                    "SO-COLOR-EXPORT-001",
                    summarySheet.getRow(1).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals(
                    "LR-001",
                    summarySheet.getRow(1).getCell(3).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals(
                    "颜色（含色号）",
                    summarySheet.getRow(4).getCell(2).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals(
                    "计划投料",
                    summarySheet.getRow(4).getCell(7).getStringCellValue());

            org.junit.jupiter.api.Assertions.assertEquals(
                    "黑色（19-3911TCX）",
                    summarySheet.getRow(5).getCell(2).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals(
                    120.00,
                    summarySheet.getRow(5).getCell(4).getNumericCellValue(),
                    0.001);
            org.junit.jupiter.api.Assertions.assertEquals(
                    20.00,
                    summarySheet.getRow(5).getCell(5).getNumericCellValue(),
                    0.001);
            org.junit.jupiter.api.Assertions.assertEquals(
                    100.00,
                    summarySheet.getRow(5).getCell(6).getNumericCellValue(),
                    0.001);
            org.junit.jupiter.api.Assertions.assertEquals(
                    108.00,
                    summarySheet.getRow(5).getCell(7).getNumericCellValue(),
                    0.001);

            org.junit.jupiter.api.Assertions.assertEquals(
                    "深灰色（19-4104TCX）",
                    summarySheet.getRow(6).getCell(2).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals(
                    10.00,
                    summarySheet.getRow(6).getCell(5).getNumericCellValue(),
                    0.001);
            org.junit.jupiter.api.Assertions.assertEquals(
                    70.00,
                    summarySheet.getRow(6).getCell(6).getNumericCellValue(),
                    0.001);
            org.junit.jupiter.api.Assertions.assertEquals(
                    75.60,
                    summarySheet.getRow(6).getCell(7).getNumericCellValue(),
                    0.001);
        }
    }

    @Test
    void should_render_color_inventory_summary_printable_html() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138165", "业务员颜色打印", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138166", "仓管颜色打印", List.of("WAREHOUSE"), List.of("WH-FG"));
        approvePendingUser(adminToken, "13800138167", "理单员颜色打印", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138168", "老板颜色打印", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138165", "Pass@1234");
        LoginResponse warehouseLogin = loginWithPassword("13800138166", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138167", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138168", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-COLOR-PRINT-001",
                                  "orderDate": "2026-06-09",
                                  "customerCode": "CUST-COLOR-PRINT",
                                  "salesperson": "业务员颜色打印",
                                  "deliveryDueDate": "2026-06-30",
                                  "remark": "打印颜色库存汇总",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-COLOR-PRINT-001",
                                      "productName": "德绒面料",
                                      "colorName": "黑色",
                                      "colorCode": "19-3911TCX",
                                      "orderedQty": 120,
                                      "unitPrice": 38
                                    },
                                    {
                                      "itemCode": "SKU-COLOR-PRINT-002",
                                      "productName": "德绒面料",
                                      "colorName": "深灰色",
                                      "colorCode": "19-4104TCX",
                                      "orderedQty": 80,
                                      "unitPrice": 35
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/inventory/opening-batches")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemCode": "SKU-COLOR-PRINT-001",
                                  "warehouseCode": "WH-FG",
                                  "batchNo": "BATCH-COLOR-PRINT-001",
                                  "quantity": 20,
                                  "unitCost": 18
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/inventory/opening-batches")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemCode": "SKU-COLOR-PRINT-002",
                                  "warehouseCode": "WH-FG",
                                  "batchNo": "BATCH-COLOR-PRINT-002",
                                  "quantity": 10,
                                  "unitCost": 17
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(clerkLogin.accessToken(), "SO-COLOR-PRINT-001", "理单员已确认颜色打印缺口");

        mockMvc.perform(post("/api/sales-orders/SO-COLOR-PRINT-001/loss-reviews")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "note": "老板已确认颜色打印损耗"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reviewNo", is("LR-001")));

        mockMvc.perform(get("/api/sales-orders/SO-COLOR-PRINT-001/color-summary-print")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, org.hamcrest.Matchers.containsString("text/html")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("颜色库存汇总打印")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("SO-COLOR-PRINT-001")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("LR-001")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("德绒面料")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("黑色 / 19-3911TCX")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("100.00")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("108.00")));
    }

    @Test
    void should_export_greige_fabric_workbook() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138171", "业务员坯布导出", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138172", "理单员坯布导出", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138173", "老板坯布导出", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138171", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138172", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138173", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-GREIGE-EXPORT-001",
                                  "orderDate": "2026-06-09",
                                  "customerCode": "CUST-GREIGE-EXPORT",
                                  "salesperson": "业务员坯布导出",
                                  "deliveryDueDate": "2026-06-30",
                                  "remark": "导出坯布明细",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-GREIGE-EXPORT-001",
                                      "productName": "德绒面料",
                                      "colorName": "黑色",
                                      "colorCode": "19-3911TCX",
                                      "orderedQty": 120,
                                      "unitPrice": 38
                                    },
                                    {
                                      "itemCode": "SKU-GREIGE-EXPORT-002",
                                      "productName": "鸟眼布",
                                      "colorName": "深灰",
                                      "colorCode": "19-4104TCX",
                                      "orderedQty": 80,
                                      "unitPrice": 35
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(clerkLogin.accessToken(), "SO-GREIGE-EXPORT-001", "理单员已确认坯布导出订单");

        mockMvc.perform(post("/api/sales-orders/SO-GREIGE-EXPORT-001/loss-reviews")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "note": "老板确认坯布投料损耗"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reviewNo", is("LR-001")));

        MvcResult exportResult = mockMvc.perform(get("/api/sales-orders/SO-GREIGE-EXPORT-001/greige-fabric-workbook")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        org.hamcrest.Matchers.containsString("SO-GREIGE-EXPORT-001-greige-fabric.xlsx")))
                .andReturn();

        try (var workbook = WorkbookFactory.create(
                new ByteArrayInputStream(exportResult.getResponse().getContentAsByteArray()))) {
            org.junit.jupiter.api.Assertions.assertEquals(1, workbook.getNumberOfSheets());
            org.junit.jupiter.api.Assertions.assertEquals("胚布-胚布厂", workbook.getSheetName(0));

            Sheet sheet = workbook.getSheetAt(0);
            org.junit.jupiter.api.Assertions.assertEquals("胚布-胚布厂", sheet.getRow(0).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("日期", sheet.getRow(1).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("数量", sheet.getRow(2).getCell(2).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("2026-06-09", sheet.getRow(3).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("德绒面料", sheet.getRow(3).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals(120.00, sheet.getRow(3).getCell(2).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals(129.60, sheet.getRow(3).getCell(3).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals("CUST-GREIGE-EXPORT", sheet.getRow(3).getCell(7).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("鸟眼布", sheet.getRow(4).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals(86.40, sheet.getRow(4).getCell(3).getNumericCellValue(), 0.001);
        }
    }

    @Test
    void should_render_greige_fabric_printable_html() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138174", "业务员坯布打印", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138175", "理单员坯布打印", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138176", "老板坯布打印", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138174", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138175", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138176", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-GREIGE-PRINT-001",
                                  "orderDate": "2026-06-10",
                                  "customerCode": "CUST-GREIGE-PRINT",
                                  "salesperson": "业务员坯布打印",
                                  "deliveryDueDate": "2026-06-28",
                                  "remark": "打印坯布明细",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-GREIGE-PRINT-001",
                                      "productName": "德绒面料",
                                      "colorName": "黑色",
                                      "colorCode": "19-3911TCX",
                                      "orderedQty": 120,
                                      "unitPrice": 45
                                    },
                                    {
                                      "itemCode": "SKU-GREIGE-PRINT-002",
                                      "productName": "鸟眼布",
                                      "colorName": "深灰",
                                      "colorCode": "19-4104TCX",
                                      "orderedQty": 80,
                                      "unitPrice": 39
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(clerkLogin.accessToken(), "SO-GREIGE-PRINT-001", "理单员已确认坯布打印订单");

        mockMvc.perform(post("/api/sales-orders/SO-GREIGE-PRINT-001/loss-reviews")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "note": "老板确认坯布打印损耗"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reviewNo", is("LR-001")));

        mockMvc.perform(get("/api/sales-orders/SO-GREIGE-PRINT-001/greige-fabric-print")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, org.hamcrest.Matchers.containsString("text/html")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("坯布明细打印")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("SO-GREIGE-PRINT-001")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("LR-001")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("德绒面料")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("鸟眼布")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("120.00")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("129.60")));
    }

    @Test
    void should_export_raw_material_purchase_workbook() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138181", "业务员原料导出", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138182", "理单员原料导出", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138183", "老板原料导出", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138181", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138182", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138183", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-RAW-EXPORT-001",
                                  "orderDate": "2026-06-09",
                                  "customerCode": "CUST-RAW-EXPORT",
                                  "salesperson": "业务员原料导出",
                                  "deliveryDueDate": "2026-06-30",
                                  "remark": "导出原料采购明细",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-RAW-EXPORT-001",
                                      "productName": "德绒面料",
                                      "colorName": "黑色",
                                      "colorCode": "19-3911TCX",
                                      "orderedQty": 120,
                                      "unitPrice": 38
                                    },
                                    {
                                      "itemCode": "SKU-RAW-EXPORT-002",
                                      "productName": "鸟眼布",
                                      "colorName": "深灰",
                                      "colorCode": "19-4104TCX",
                                      "orderedQty": 80,
                                      "unitPrice": 35
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(clerkLogin.accessToken(), "SO-RAW-EXPORT-001", "理单员已确认原料导出订单");

        mockMvc.perform(post("/api/sales-orders/SO-RAW-EXPORT-001/loss-reviews")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "note": "老板确认原料采购损耗"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reviewNo", is("LR-001")));

        MvcResult exportResult = mockMvc.perform(get("/api/sales-orders/SO-RAW-EXPORT-001/raw-material-purchase-workbook")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        org.hamcrest.Matchers.containsString("SO-RAW-EXPORT-001-raw-material-purchase.xlsx")))
                .andReturn();

        try (var workbook = WorkbookFactory.create(
                new ByteArrayInputStream(exportResult.getResponse().getContentAsByteArray()))) {
            org.junit.jupiter.api.Assertions.assertEquals(1, workbook.getNumberOfSheets());
            org.junit.jupiter.api.Assertions.assertEquals("原料采购明细", workbook.getSheetName(0));

            Sheet sheet = workbook.getSheetAt(0);
            org.junit.jupiter.api.Assertions.assertEquals("日期", sheet.getRow(0).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("原料名称", sheet.getRow(0).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("数量 (kg)", sheet.getRow(0).getCell(3).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("订单号", sheet.getRow(0).getCell(7).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("客户/款号", sheet.getRow(0).getCell(10).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("2026-06-09", sheet.getRow(1).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("德绒面料", sheet.getRow(1).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals(129.60, sheet.getRow(1).getCell(3).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals("SO-RAW-EXPORT-001", sheet.getRow(1).getCell(7).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals(
                    "CUST-RAW-EXPORT/SKU-RAW-EXPORT-001",
                    sheet.getRow(1).getCell(10).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("鸟眼布", sheet.getRow(2).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals(86.40, sheet.getRow(2).getCell(3).getNumericCellValue(), 0.001);
        }
    }

    @Test
    void should_render_raw_material_purchase_printable_html() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138184", "业务员原料打印", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138185", "理单员原料打印", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138186", "老板原料打印", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138184", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138185", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138186", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-RAW-PRINT-001",
                                  "orderDate": "2026-06-10",
                                  "customerCode": "CUST-RAW-PRINT",
                                  "salesperson": "业务员原料打印",
                                  "deliveryDueDate": "2026-06-28",
                                  "remark": "打印原料采购明细",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-RAW-PRINT-001",
                                      "productName": "德绒面料",
                                      "colorName": "黑色",
                                      "colorCode": "19-3911TCX",
                                      "orderedQty": 120,
                                      "unitPrice": 45
                                    },
                                    {
                                      "itemCode": "SKU-RAW-PRINT-002",
                                      "productName": "鸟眼布",
                                      "colorName": "深灰",
                                      "colorCode": "19-4104TCX",
                                      "orderedQty": 80,
                                      "unitPrice": 39
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(clerkLogin.accessToken(), "SO-RAW-PRINT-001", "理单员已确认原料打印订单");

        mockMvc.perform(post("/api/sales-orders/SO-RAW-PRINT-001/loss-reviews")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "note": "老板确认原料采购打印损耗"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reviewNo", is("LR-001")));

        mockMvc.perform(get("/api/sales-orders/SO-RAW-PRINT-001/raw-material-purchase-print")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, org.hamcrest.Matchers.containsString("text/html")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("原料采购明细打印")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("SO-RAW-PRINT-001")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("LR-001")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("德绒面料")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("CUST-RAW-PRINT/SKU-RAW-PRINT-001")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("129.60")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("86.40")));
    }

    @Test
    void should_export_greige_inventory_workbook() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138191", "业务员库存导出", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138192", "理单员库存导出", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138193", "老板库存导出", List.of("BOSS"), List.of());
        approvePendingUser(adminToken, "13800138194", "跟单员库存导出", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138195", "仓管库存导出", List.of("WAREHOUSE"), List.of("WH-FG"));

        LoginResponse salesLogin = loginWithPassword("13800138191", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138192", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138193", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138194", "Pass@1234");
        LoginResponse warehouseLogin = loginWithPassword("13800138195", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-GREIGE-INVENTORY-001",
                                  "orderDate": "2026-06-09",
                                  "customerCode": "CUST-GREIGE-INVENTORY",
                                  "salesperson": "业务员库存导出",
                                  "deliveryDueDate": "2026-06-30",
                                  "remark": "导出胚布库存",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-GREIGE-INVENTORY-001",
                                      "productName": "德绒拉毛布",
                                      "colorName": "黑色",
                                      "colorCode": "19-3911TCX",
                                      "orderedQty": 120,
                                      "unitPrice": 38
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(clerkLogin.accessToken(), "SO-GREIGE-INVENTORY-001", "理单员已确认库存导出订单");

        mockMvc.perform(post("/api/sales-orders/SO-GREIGE-INVENTORY-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-GREIGE-INVENTORY-001",
                                  "embryoDetailNo": "EMB-GREIGE-INVENTORY-001",
                                  "merchandiser": "跟单员库存导出",
                                  "note": "老板正式下达库存导出任务"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks[0].taskNo", is("PT-001")));

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "嘉兴染厂",
                                  "batchNo": "INV-LOT-001",
                                  "inputQty": 108,
                                  "outputQty": 100,
                                  "processingFee": 320,
                                  "note": "染色完成待回厂"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/PT-001/quality-checks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "warehouseCode": "WH-FG",
                                  "receivedQty": 60,
                                  "passedQty": 55,
                                  "failedQty": 5
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.inspectionNo", is("QC-001")));

        mockMvc.perform(post("/api/quality-checks/QC-001/inbounds")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "batchNo": "BATCH-GREIGE-INVENTORY-001",
                                  "unitCost": 24
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.inboundNo", is("IN-001")));

        mockMvc.perform(post("/api/delivery-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deliveryNo": "DO-GREIGE-INVENTORY-001",
                                  "orderNo": "SO-GREIGE-INVENTORY-001",
                                  "itemCode": "SKU-GREIGE-INVENTORY-001",
                                  "allocations": [
                                    {
                                      "batchNo": "BATCH-GREIGE-INVENTORY-001",
                                      "quantity": 15
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("PARTIALLY_SHIPPED")));

        MvcResult exportResult = mockMvc.perform(get("/api/inventory-workbench/greige-inventory-workbook")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        org.hamcrest.Matchers.containsString("greige-inventory.xlsx")))
                .andReturn();

        try (var workbook = WorkbookFactory.create(
                new ByteArrayInputStream(exportResult.getResponse().getContentAsByteArray()))) {
            org.junit.jupiter.api.Assertions.assertEquals(1, workbook.getNumberOfSheets());
            org.junit.jupiter.api.Assertions.assertEquals("胚布库存", workbook.getSheetName(0));

            Sheet sheet = workbook.getSheetAt(0);
            org.junit.jupiter.api.Assertions.assertEquals("入库日期", sheet.getRow(0).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("坯布品名/规格", sheet.getRow(0).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("批次号", sheet.getRow(0).getCell(2).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("德绒拉毛布", sheet.getRow(1).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("BATCH-GREIGE-INVENTORY-001", sheet.getRow(1).getCell(2).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals(55.00, sheet.getRow(1).getCell(5).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals(24.00, sheet.getRow(1).getCell(6).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals(1320.00, sheet.getRow(1).getCell(7).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals("IN-001", sheet.getRow(1).getCell(8).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals(15.00, sheet.getRow(1).getCell(13).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals(40.00, sheet.getRow(1).getCell(15).getNumericCellValue(), 0.001);
        }
    }

    @Test
    void should_export_sales_workbench_workbook() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138061", "业务员订单导出", List.of("SALES"), List.of());
        LoginResponse salesLogin = loginWithPassword("13800138061", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-SALES-EXPORT-001",
                                  "orderDate": "2026-06-09",
                                  "customerCode": "CUST-SALES-EXPORT",
                                  "salesperson": "业务员订单导出",
                                  "deliveryDueDate": "2026-06-30",
                                  "orderWeightKg": 320.5,
                                  "orderAmount": 5800,
                                  "remark": "优先生产黑色",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-SALES-EXPORT-001",
                                      "productName": "德绒面料",
                                      "colorName": "黑色",
                                      "colorCode": "19-3911TCX",
                                      "orderedQty": 120,
                                      "unitPrice": 18.5
                                    },
                                    {
                                      "itemCode": "SKU-SALES-EXPORT-002",
                                      "productName": "德绒面料",
                                      "colorName": "深灰色",
                                      "colorCode": "19-4104TCX",
                                      "orderedQty": 80,
                                      "unitPrice": 18.5
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-SALES-EXPORT-001", "理单完成，准备导出客户订单总表");

        mockMvc.perform(post("/api/sales-orders/SO-SALES-EXPORT-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.06,
                                  "instructionSheetNo": "INS-SALES-EXPORT-001",
                                  "embryoDetailNo": "EMB-SALES-EXPORT-001",
                                  "merchandiser": "跟单员订单导出",
                                  "note": "订单导出测试任务"
                                }
                                """))
                .andExpect(status().isCreated());

        MvcResult exportResult = mockMvc.perform(get("/api/sales-workbench/workbook")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        org.hamcrest.Matchers.containsString(".xlsx")))
                .andReturn();

        try (var workbook = WorkbookFactory.create(
                new ByteArrayInputStream(exportResult.getResponse().getContentAsByteArray()))) {
            org.junit.jupiter.api.Assertions.assertEquals(1, workbook.getNumberOfSheets());
            Sheet sheet = workbook.getSheetAt(0);
            org.junit.jupiter.api.Assertions.assertEquals("订单号", sheet.getRow(0).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("关联加工指示单号", sheet.getRow(0).getCell(13).getStringCellValue());

            org.junit.jupiter.api.Assertions.assertEquals("SO-SALES-EXPORT-001", sheet.getRow(1).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("2026-06-09", sheet.getRow(1).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("CUST-SALES-EXPORT", sheet.getRow(1).getCell(2).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("德绒面料", sheet.getRow(1).getCell(3).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("黑色", sheet.getRow(1).getCell(4).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("19-3911TCX", sheet.getRow(1).getCell(5).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("120.00", sheet.getRow(1).getCell(6).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("320.50", sheet.getRow(1).getCell(7).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("18.50", sheet.getRow(1).getCell(8).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("5800.00", sheet.getRow(1).getCell(9).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("2026-06-30", sheet.getRow(1).getCell(10).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("CONFIRMED", sheet.getRow(1).getCell(12).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("INS-SALES-EXPORT-001", sheet.getRow(1).getCell(13).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("优先生产黑色", sheet.getRow(1).getCell(14).getStringCellValue());

            org.junit.jupiter.api.Assertions.assertEquals("深灰色", sheet.getRow(2).getCell(4).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("19-4104TCX", sheet.getRow(2).getCell(5).getStringCellValue());
        }
    }

    @Test
    void should_reject_delivery_when_requested_qty_exceeds_pending_order_quantity() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138013", "业务员限额", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138014", "跟单员限额", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138015", "仓库员限额", List.of("WAREHOUSE"), List.of("WH-FG"));
        approvePendingUser(adminToken, "13800138016", "理单员限额", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138017", "老板限额", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138013", "Pass@1234");
        LoginResponse warehouseLogin = loginWithPassword("13800138015", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138016", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138017", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-DELIVERY-LIMIT-001",
                                  "customerCode": "CUST-001",
                                  "salesperson": "业务员限额",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-DELIVERY-LIMIT-001",
                                      "orderedQty": 100,
                                      "unitPrice": 50
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(clerkLogin.accessToken(), "SO-DELIVERY-LIMIT-001", "理单员确认后移交老板");

        mockMvc.perform(post("/api/sales-orders/SO-DELIVERY-LIMIT-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-DELIVERY-LIMIT-001",
                                  "embryoDetailNo": "EMB-DELIVERY-LIMIT-001",
                                  "merchandiser": "跟单员限额",
                                  "note": "老板限额正式下达"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/inventory/opening-batches")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemCode": "SKU-DELIVERY-LIMIT-001",
                                  "warehouseCode": "WH-FG",
                                  "batchNo": "BATCH-DELIVERY-LIMIT-001",
                                  "quantity": 200,
                                  "unitCost": 18
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/delivery-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deliveryNo": "DO-DELIVERY-LIMIT-001",
                                  "orderNo": "SO-DELIVERY-LIMIT-001",
                                  "itemCode": "SKU-DELIVERY-LIMIT-001",
                                  "allocations": [
                                    {
                                      "batchNo": "BATCH-DELIVERY-LIMIT-001",
                                      "quantity": 60
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/delivery-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deliveryNo": "DO-DELIVERY-LIMIT-002",
                                  "orderNo": "SO-DELIVERY-LIMIT-001",
                                  "itemCode": "SKU-DELIVERY-LIMIT-001",
                                  "allocations": [
                                    {
                                      "batchNo": "BATCH-DELIVERY-LIMIT-001",
                                      "quantity": 50
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("INVALID_REQUEST")))
                .andExpect(jsonPath("$.message", is("本次发货数量不能超过订单待发数量")));
    }

    @Test
    void should_show_delivery_order_detail_with_allocations_for_clerk() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138018", "业务员详情", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138019", "理单员详情", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138020", "老板详情", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138018", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138019", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138020", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-DELIVERY-DETAIL-001",
                                  "orderDate": "2026-06-09",
                                  "customerCode": "CUST-DETAIL-001",
                                  "salesperson": "业务员详情",
                                  "deliveryDueDate": "2026-06-30",
                                  "orderWeightKg": 88.80,
                                  "orderAmount": 1250,
                                  "remark": "客户要求整单齐色后一次发完",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-DELIVERY-DETAIL-001",
                                      "productName": "德绒布",
                                      "colorName": "黑色",
                                      "colorCode": "19-3911TCX",
                                      "orderedQty": 25,
                                      "unitPrice": 50
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(clerkLogin.accessToken(), "SO-DELIVERY-DETAIL-001", "理单员已完成发货前理单");

        mockMvc.perform(post("/api/sales-orders/SO-DELIVERY-DETAIL-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-DELIVERY-DETAIL-001",
                                  "embryoDetailNo": "EMB-DELIVERY-DETAIL-001",
                                  "merchandiser": "跟单员详情",
                                  "note": "老板详情正式下达"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/inventory/opening-batches")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemCode": "SKU-DELIVERY-DETAIL-001",
                                  "warehouseCode": "WH-FG",
                                  "batchNo": "BATCH-DELIVERY-DETAIL-001",
                                  "quantity": 40,
                                  "unitCost": 16
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/inventory/opening-batches")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemCode": "SKU-DELIVERY-DETAIL-001",
                                  "warehouseCode": "WH-FG",
                                  "batchNo": "BATCH-DELIVERY-DETAIL-002",
                                  "quantity": 30,
                                  "unitCost": 16
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/delivery-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pendingOrders[?(@.orderNo=='SO-DELIVERY-DETAIL-001')].productName", hasItem("德绒布")))
                .andExpect(jsonPath("$.pendingOrders[?(@.orderNo=='SO-DELIVERY-DETAIL-001')].colorName", hasItem("黑色")))
                .andExpect(jsonPath("$.pendingOrders[?(@.orderNo=='SO-DELIVERY-DETAIL-001')].deliveryDueDate", hasItem("2026-06-30")))
                .andExpect(jsonPath("$.pendingOrders[?(@.orderNo=='SO-DELIVERY-DETAIL-001')].remark", hasItem("客户要求整单齐色后一次发完")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='BATCH-DELIVERY-DETAIL-001')].productName", hasItem("德绒布")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='BATCH-DELIVERY-DETAIL-001')].colorName", hasItem("黑色")));

        mockMvc.perform(post("/api/delivery-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deliveryNo": "DO-DELIVERY-DETAIL-001",
                                  "orderNo": "SO-DELIVERY-DETAIL-001",
                                  "itemCode": "SKU-DELIVERY-DETAIL-001",
                                  "allocations": [
                                    {
                                      "batchNo": "BATCH-DELIVERY-DETAIL-001",
                                      "quantity": 10
                                    },
                                    {
                                      "batchNo": "BATCH-DELIVERY-DETAIL-002",
                                      "quantity": 15
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.deliveryNo", is("DO-DELIVERY-DETAIL-001")));

        mockMvc.perform(get("/api/delivery-orders/DO-DELIVERY-DETAIL-001")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken())))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code", is("PERMISSION_DENIED")));

        mockMvc.perform(get("/api/delivery-orders/DO-DELIVERY-DETAIL-001")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deliveryNo", is("DO-DELIVERY-DETAIL-001")))
                .andExpect(jsonPath("$.orderNo", is("SO-DELIVERY-DETAIL-001")))
                .andExpect(jsonPath("$.customerName", is("CUST-DETAIL-001")))
                .andExpect(jsonPath("$.orderDate", is("2026-06-09")))
                .andExpect(jsonPath("$.deliveryDueDate", is("2026-06-30")))
                .andExpect(jsonPath("$.itemCode", is("SKU-DELIVERY-DETAIL-001")))
                .andExpect(jsonPath("$.productName", is("德绒布")))
                .andExpect(jsonPath("$.colorName", is("黑色")))
                .andExpect(jsonPath("$.colorCode", is("19-3911TCX")))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andExpect(jsonPath("$.orderWeightKg", is("88.80")))
                .andExpect(jsonPath("$.orderAmount", is("1250.00")))
                .andExpect(jsonPath("$.remark", is("客户要求整单齐色后一次发完")))
                .andExpect(jsonPath("$.actualDeliveryDate", is(java.time.LocalDate.now().toString())))
                .andExpect(jsonPath("$.totalQty", is("25.00")))
                .andExpect(jsonPath("$.totalRevenue", is("1250.00")))
                .andExpect(jsonPath("$.totalCost", is("400.00")))
                .andExpect(jsonPath("$.status", is("COMPLETED")))
                .andExpect(jsonPath("$.allocations", hasSize(2)))
                .andExpect(jsonPath("$.allocations[*].batchNo", hasItem("BATCH-DELIVERY-DETAIL-001")))
                .andExpect(jsonPath("$.allocations[*].batchNo", hasItem("BATCH-DELIVERY-DETAIL-002")))
                .andExpect(jsonPath("$.allocations[?(@.batchNo=='BATCH-DELIVERY-DETAIL-001')].quantity", hasItem("10.00")))
                .andExpect(jsonPath("$.allocations[?(@.batchNo=='BATCH-DELIVERY-DETAIL-002')].quantity", hasItem("15.00")))
                .andExpect(jsonPath("$.allocations[?(@.batchNo=='BATCH-DELIVERY-DETAIL-001')].warehouseCode", hasItem("WH-FG")))
                .andExpect(jsonPath("$.allocations[?(@.batchNo=='BATCH-DELIVERY-DETAIL-001')].productName", hasItem("德绒布")));
    }

    @Test
    void should_export_delivery_order_workbook_for_clerk() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138023", "业务员导出发货", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138024", "理单员导出发货", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138025", "老板导出发货", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138023", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138024", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138025", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-DELIVERY-EXPORT-001",
                                  "orderDate": "2026-06-09",
                                  "customerCode": "CUST-EXPORT-DELIVERY",
                                  "salesperson": "业务员导出发货",
                                  "deliveryDueDate": "2026-06-30",
                                  "orderWeightKg": 66.60,
                                  "orderAmount": 1800,
                                  "remark": "导出客户出货单",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-DELIVERY-EXPORT-001",
                                      "productName": "罗纹布",
                                      "colorName": "藏青",
                                      "colorCode": "19-4024TCX",
                                      "orderedQty": 30,
                                      "unitPrice": 60
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(clerkLogin.accessToken(), "SO-DELIVERY-EXPORT-001", "理单员确认后准备导出发货单");

        mockMvc.perform(post("/api/sales-orders/SO-DELIVERY-EXPORT-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-DELIVERY-EXPORT-001",
                                  "embryoDetailNo": "EMB-DELIVERY-EXPORT-001",
                                  "merchandiser": "跟单员导出发货",
                                  "note": "老板导出发货正式下达"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/inventory/opening-batches")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemCode": "SKU-DELIVERY-EXPORT-001",
                                  "warehouseCode": "WH-FG",
                                  "batchNo": "BATCH-DELIVERY-EXPORT-001",
                                  "quantity": 20,
                                  "unitCost": 18
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/inventory/opening-batches")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemCode": "SKU-DELIVERY-EXPORT-001",
                                  "warehouseCode": "WH-FG",
                                  "batchNo": "BATCH-DELIVERY-EXPORT-002",
                                  "quantity": 20,
                                  "unitCost": 18
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/delivery-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deliveryNo": "DO-DELIVERY-EXPORT-001",
                                  "orderNo": "SO-DELIVERY-EXPORT-001",
                                  "itemCode": "SKU-DELIVERY-EXPORT-001",
                                  "allocations": [
                                    {
                                      "batchNo": "BATCH-DELIVERY-EXPORT-001",
                                      "quantity": 12
                                    },
                                    {
                                      "batchNo": "BATCH-DELIVERY-EXPORT-002",
                                      "quantity": 8
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        MvcResult exportResult = mockMvc.perform(get("/api/delivery-orders/DO-DELIVERY-EXPORT-001/workbook")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        org.hamcrest.Matchers.containsString("DO-DELIVERY-EXPORT-001-delivery-order.xlsx")))
                .andReturn();

        try (var workbook = WorkbookFactory.create(
                new ByteArrayInputStream(exportResult.getResponse().getContentAsByteArray()))) {
            org.junit.jupiter.api.Assertions.assertEquals(1, workbook.getNumberOfSheets());
            org.junit.jupiter.api.Assertions.assertEquals("客户出货单", workbook.getSheetName(0));

            Sheet deliverySheet = workbook.getSheetAt(0);
            org.junit.jupiter.api.Assertions.assertEquals("客户出货单", deliverySheet.getRow(0).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("DO-DELIVERY-EXPORT-001", deliverySheet.getRow(1).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("SO-DELIVERY-EXPORT-001", deliverySheet.getRow(1).getCell(3).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("CUST-EXPORT-DELIVERY", deliverySheet.getRow(1).getCell(5).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("罗纹布", deliverySheet.getRow(2).getCell(3).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("藏青", deliverySheet.getRow(2).getCell(5).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("19-4024TCX", deliverySheet.getRow(2).getCell(7).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("BATCH-DELIVERY-EXPORT-001", deliverySheet.getRow(6).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals(12.00, deliverySheet.getRow(6).getCell(3).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals("BATCH-DELIVERY-EXPORT-002", deliverySheet.getRow(7).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals(8.00, deliverySheet.getRow(7).getCell(3).getNumericCellValue(), 0.001);
        }
    }

    @Test
    void should_render_delivery_order_printable_html_for_clerk() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138211", "业务员打印发货", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138212", "理单员打印发货", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138213", "老板打印发货", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138211", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138212", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138213", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-DELIVERY-PRINT-001",
                                  "orderDate": "2026-06-09",
                                  "customerCode": "CUST-PRINT-DELIVERY",
                                  "salesperson": "业务员打印发货",
                                  "deliveryDueDate": "2026-06-30",
                                  "orderWeightKg": 48.60,
                                  "orderAmount": 960,
                                  "remark": "打印发货单核对用",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-DELIVERY-PRINT-001",
                                      "productName": "空气层",
                                      "colorName": "米白",
                                      "colorCode": "11-0608TCX",
                                      "orderedQty": 20,
                                      "unitPrice": 48
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(clerkLogin.accessToken(), "SO-DELIVERY-PRINT-001", "理单员确认后准备打印发货单");

        mockMvc.perform(post("/api/sales-orders/SO-DELIVERY-PRINT-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-DELIVERY-PRINT-001",
                                  "embryoDetailNo": "EMB-DELIVERY-PRINT-001",
                                  "merchandiser": "跟单员打印发货",
                                  "note": "老板打印发货正式下达"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/inventory/opening-batches")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemCode": "SKU-DELIVERY-PRINT-001",
                                  "warehouseCode": "WH-FG",
                                  "batchNo": "BATCH-DELIVERY-PRINT-001",
                                  "quantity": 25,
                                  "unitCost": 18
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/delivery-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deliveryNo": "DO-DELIVERY-PRINT-001",
                                  "orderNo": "SO-DELIVERY-PRINT-001",
                                  "itemCode": "SKU-DELIVERY-PRINT-001",
                                  "allocations": [
                                    {
                                      "batchNo": "BATCH-DELIVERY-PRINT-001",
                                      "quantity": 20
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/delivery-orders/DO-DELIVERY-PRINT-001/print")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken())))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code", is("PERMISSION_DENIED")));

        mockMvc.perform(get("/api/delivery-orders/DO-DELIVERY-PRINT-001/print")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        org.hamcrest.Matchers.containsString(MediaType.TEXT_HTML_VALUE)))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("打印发货单")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("DO-DELIVERY-PRINT-001")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("CUST-PRINT-DELIVERY")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("空气层")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("BATCH-DELIVERY-PRINT-001")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("20.00")));
    }

    @Test
    void should_show_real_dashboard_todo_items_for_clerk() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138021", "业务员首页", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138022", "理单员首页", List.of("CLERK"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138021", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138022", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-DASHBOARD-001",
                                  "customerCode": "CUST-DASHBOARD-001",
                                  "salesperson": "业务员首页",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-DASHBOARD-001",
                                      "orderedQty": 120,
                                      "unitPrice": 42
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/dashboard/summary")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.todoItems", hasSize(1)))
                .andExpect(jsonPath("$.todoItems[0].label", is("待理单")))
                .andExpect(jsonPath("$.todoItems[0].value", is("1")))
                .andExpect(jsonPath("$.todoItems[0].route", is("/delivery")))
                .andExpect(jsonPath("$.workflowStages[?(@.stage=='理单与下达')].status", hasItem("待理单")))
                .andExpect(jsonPath(
                        "$.workflowStages[?(@.stage=='理单与下达')].summary",
                        hasItem("当前待理单 1 单，待核损耗 0 单，待下达 0 单")));
    }

    @Test
    void should_sum_real_available_inventory_on_dashboard_summary() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138071", "仓库首页汇总", List.of("WAREHOUSE"), List.of("WH-FG"));
        LoginResponse warehouseLogin = loginWithPassword("13800138071", "Pass@1234");

        mockMvc.perform(post("/api/inventory/opening-batches")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemCode": "SKU-DASHBOARD-SUM-001",
                                  "warehouseCode": "WH-FG",
                                  "batchNo": "BATCH-DASHBOARD-SUM-001",
                                  "quantity": 10,
                                  "unitCost": 18
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/inventory/opening-batches")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemCode": "SKU-DASHBOARD-SUM-002",
                                  "warehouseCode": "WH-FG",
                                  "batchNo": "BATCH-DASHBOARD-SUM-002",
                                  "quantity": 15,
                                  "unitCost": 20
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/dashboard/summary")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.batchLots", is(2)))
                .andExpect(jsonPath("$.availableQty", is(25.00)));

        mockMvc.perform(get("/api/dashboard/summary")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.batchLots", is(2)))
                .andExpect(jsonPath("$.availableQty", is(25.00)));
    }

    @Test
    void should_allow_line_level_delivery_for_multi_line_sales_order() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138023", "业务员多行", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138024", "跟单员多行", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138025", "仓库员多行", List.of("WAREHOUSE"), List.of("WH-FG"));
        approvePendingUser(adminToken, "13800138026", "理单员多行", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138027", "老板多行", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138023", "Pass@1234");
        LoginResponse warehouseLogin = loginWithPassword("13800138025", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138026", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138027", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-MULTI-LINE-001",
                                  "customerCode": "CUST-002",
                                  "salesperson": "业务员多行",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-MULTI-LINE-001",
                                      "orderedQty": 60,
                                      "unitPrice": 50
                                    },
                                    {
                                      "itemCode": "SKU-MULTI-LINE-002",
                                      "orderedQty": 40,
                                      "unitPrice": 48
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(clerkLogin.accessToken(), "SO-MULTI-LINE-001", "理单员确认多款订单");

        mockMvc.perform(post("/api/sales-orders/SO-MULTI-LINE-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-MULTI-LINE-001",
                                  "embryoDetailNo": "EMB-MULTI-LINE-001",
                                  "merchandiser": "跟单员多行",
                                  "note": "老板多行正式下达"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/inventory/opening-batches")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemCode": "SKU-MULTI-LINE-001",
                                  "warehouseCode": "WH-FG",
                                  "batchNo": "BATCH-MULTI-LINE-001",
                                  "quantity": 80,
                                  "unitCost": 18
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/inventory/opening-batches")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemCode": "SKU-MULTI-LINE-002",
                                  "warehouseCode": "WH-FG",
                                  "batchNo": "BATCH-MULTI-LINE-002",
                                  "quantity": 50,
                                  "unitCost": 19
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/delivery-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pendingOrders[?(@.itemCode=='SKU-MULTI-LINE-001')].orderNo", hasItem("SO-MULTI-LINE-001")))
                .andExpect(jsonPath("$.pendingOrders[?(@.itemCode=='SKU-MULTI-LINE-001')].pendingQty", hasItem("60.00")))
                .andExpect(jsonPath("$.pendingOrders[?(@.itemCode=='SKU-MULTI-LINE-002')].orderNo", hasItem("SO-MULTI-LINE-001")))
                .andExpect(jsonPath("$.pendingOrders[?(@.itemCode=='SKU-MULTI-LINE-002')].pendingQty", hasItem("40.00")));

        mockMvc.perform(post("/api/delivery-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deliveryNo": "DO-MULTI-LINE-001",
                                  "orderNo": "SO-MULTI-LINE-001",
                                  "itemCode": "SKU-MULTI-LINE-001",
                                  "allocations": [
                                    {
                                      "batchNo": "BATCH-MULTI-LINE-001",
                                      "quantity": 60
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.salesOrderNo", is("SO-MULTI-LINE-001")))
                .andExpect(jsonPath("$.itemCode", is("SKU-MULTI-LINE-001")))
                .andExpect(jsonPath("$.status", is("COMPLETED")));

        mockMvc.perform(get("/api/delivery-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pendingOrders[?(@.itemCode=='SKU-MULTI-LINE-001')]", hasSize(0)))
                .andExpect(jsonPath("$.pendingOrders[?(@.itemCode=='SKU-MULTI-LINE-002')].pendingQty", hasItem("40.00")));

        mockMvc.perform(get("/api/sales-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orders[?(@.orderNo=='SO-MULTI-LINE-001')].status", hasItem("PARTIALLY_SHIPPED")))
                .andExpect(jsonPath("$.orders[?(@.orderNo=='SO-MULTI-LINE-001')].actualDeliveryDate", hasItem(nullValue())));

        mockMvc.perform(post("/api/delivery-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deliveryNo": "DO-MULTI-LINE-002",
                                  "orderNo": "SO-MULTI-LINE-001",
                                  "itemCode": "SKU-MULTI-LINE-002",
                                  "allocations": [
                                    {
                                      "batchNo": "BATCH-MULTI-LINE-002",
                                      "quantity": 40
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.salesOrderNo", is("SO-MULTI-LINE-001")))
                .andExpect(jsonPath("$.itemCode", is("SKU-MULTI-LINE-002")))
                .andExpect(jsonPath("$.status", is("COMPLETED")));

        mockMvc.perform(get("/api/sales-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orders[?(@.orderNo=='SO-MULTI-LINE-001')].status", hasItem("COMPLETED")))
                .andExpect(jsonPath("$.orders[?(@.orderNo=='SO-MULTI-LINE-001')].actualDeliveryDate", hasItem(LocalDate.now().toString())));
    }

    @Test
    void should_return_existing_delivery_order_when_single_delivery_request_no_repeats() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138043", "业务员单笔幂等", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138044", "跟单员单笔幂等", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138045", "仓库员单笔幂等", List.of("WAREHOUSE"), List.of("WH-FG"));
        approvePendingUser(adminToken, "13800138046", "理单员单笔幂等", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138047", "老板单笔幂等", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138043", "Pass@1234");
        LoginResponse warehouseLogin = loginWithPassword("13800138045", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138046", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138047", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-DELIVERY-SINGLE-IDEMPOTENT-001",
                                  "customerCode": "CUST-DELIVERY-SINGLE-IDEMPOTENT",
                                  "salesperson": "业务员单笔幂等",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-DELIVERY-SINGLE-IDEMPOTENT-001",
                                      "orderedQty": 30,
                                      "unitPrice": 46
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(clerkLogin.accessToken(), "SO-DELIVERY-SINGLE-IDEMPOTENT-001", "理单员确认单笔幂等订单");

        mockMvc.perform(post("/api/sales-orders/SO-DELIVERY-SINGLE-IDEMPOTENT-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-DELIVERY-SINGLE-IDEMPOTENT-001",
                                  "embryoDetailNo": "EMB-DELIVERY-SINGLE-IDEMPOTENT-001",
                                  "merchandiser": "跟单员单笔幂等",
                                  "note": "老板单笔幂等正式下达"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/inventory/opening-batches")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemCode": "SKU-DELIVERY-SINGLE-IDEMPOTENT-001",
                                  "warehouseCode": "WH-FG",
                                  "batchNo": "BATCH-DELIVERY-SINGLE-IDEMPOTENT-001",
                                  "quantity": 50,
                                  "unitCost": 18
                                }
                                """))
                .andExpect(status().isCreated());

        String requestBody = """
                {
                  "requestNo": "REQ-DELIVERY-SINGLE-001",
                  "orderNo": "SO-DELIVERY-SINGLE-IDEMPOTENT-001",
                  "itemCode": "SKU-DELIVERY-SINGLE-IDEMPOTENT-001",
                  "allocations": [
                    {
                      "batchNo": "BATCH-DELIVERY-SINGLE-IDEMPOTENT-001",
                      "quantity": 30
                    }
                  ]
                }
                """;

        mockMvc.perform(post("/api/delivery-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.deliveryNo", is("DO-001")))
                .andExpect(jsonPath("$.salesOrderNo", is("SO-DELIVERY-SINGLE-IDEMPOTENT-001")));

        mockMvc.perform(post("/api/delivery-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.deliveryNo", is("DO-001")))
                .andExpect(jsonPath("$.salesOrderNo", is("SO-DELIVERY-SINGLE-IDEMPOTENT-001")));
    }

    @Test
    void should_auto_generate_delivery_no_when_single_delivery_request_omits_it() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138028", "业务员自动发货单号", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138029", "跟单员自动发货单号", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138030", "仓库员自动发货单号", List.of("WAREHOUSE"), List.of("WH-FG"));
        approvePendingUser(adminToken, "13800138031", "理单员自动发货单号", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138032", "老板自动发货单号", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138028", "Pass@1234");
        LoginResponse warehouseLogin = loginWithPassword("13800138030", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138031", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138032", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-DELIVERY-AUTO-001",
                                  "customerCode": "CUST-DELIVERY-AUTO",
                                  "salesperson": "业务员自动发货单号",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-DELIVERY-AUTO-001",
                                      "orderedQty": 30,
                                      "unitPrice": 46
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(clerkLogin.accessToken(), "SO-DELIVERY-AUTO-001", "理单员确认自动发货单号订单");

        mockMvc.perform(post("/api/sales-orders/SO-DELIVERY-AUTO-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-DELIVERY-AUTO-001",
                                  "embryoDetailNo": "EMB-DELIVERY-AUTO-001",
                                  "merchandiser": "跟单员自动发货单号",
                                  "note": "老板自动发货单号正式下达"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/inventory/opening-batches")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemCode": "SKU-DELIVERY-AUTO-001",
                                  "warehouseCode": "WH-FG",
                                  "batchNo": "BATCH-DELIVERY-AUTO-001",
                                  "quantity": 50,
                                  "unitCost": 18
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/delivery-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-DELIVERY-AUTO-001",
                                  "itemCode": "SKU-DELIVERY-AUTO-001",
                                  "allocations": [
                                    {
                                      "batchNo": "BATCH-DELIVERY-AUTO-001",
                                      "quantity": 30
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.deliveryNo", is("DO-001")))
                .andExpect(jsonPath("$.salesOrderNo", is("SO-DELIVERY-AUTO-001")))
                .andExpect(jsonPath("$.itemCode", is("SKU-DELIVERY-AUTO-001")));
    }

    @Test
    void should_return_existing_delivery_orders_when_batch_delivery_request_no_repeats() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138038", "业务员批量幂等", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138039", "跟单员批量幂等", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138040", "仓库员批量幂等", List.of("WAREHOUSE"), List.of("WH-FG"));
        approvePendingUser(adminToken, "13800138041", "理单员批量幂等", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138042", "老板批量幂等", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138038", "Pass@1234");
        LoginResponse warehouseLogin = loginWithPassword("13800138040", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138041", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138042", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-DELIVERY-BATCH-IDEMPOTENT-001",
                                  "customerCode": "CUST-DELIVERY-BATCH-IDEMPOTENT",
                                  "salesperson": "业务员批量幂等",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-DELIVERY-BATCH-IDEMPOTENT-001",
                                      "orderedQty": 60,
                                      "unitPrice": 50
                                    },
                                    {
                                      "itemCode": "SKU-DELIVERY-BATCH-IDEMPOTENT-002",
                                      "orderedQty": 40,
                                      "unitPrice": 48
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(clerkLogin.accessToken(), "SO-DELIVERY-BATCH-IDEMPOTENT-001", "理单员确认批量幂等订单");

        mockMvc.perform(post("/api/sales-orders/SO-DELIVERY-BATCH-IDEMPOTENT-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-DELIVERY-BATCH-IDEMPOTENT-001",
                                  "embryoDetailNo": "EMB-DELIVERY-BATCH-IDEMPOTENT-001",
                                  "merchandiser": "跟单员批量幂等",
                                  "note": "老板批量幂等正式下达"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/inventory/opening-batches")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemCode": "SKU-DELIVERY-BATCH-IDEMPOTENT-001",
                                  "warehouseCode": "WH-FG",
                                  "batchNo": "BATCH-DELIVERY-BATCH-IDEMPOTENT-001",
                                  "quantity": 80,
                                  "unitCost": 18
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/inventory/opening-batches")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemCode": "SKU-DELIVERY-BATCH-IDEMPOTENT-002",
                                  "warehouseCode": "WH-FG",
                                  "batchNo": "BATCH-DELIVERY-BATCH-IDEMPOTENT-002",
                                  "quantity": 50,
                                  "unitCost": 19
                                }
                                """))
                .andExpect(status().isCreated());

        String requestBody = """
                {
                  "requestNo": "REQ-DELIVERY-BATCH-001",
                  "orderNo": "SO-DELIVERY-BATCH-IDEMPOTENT-001",
                  "lines": [
                    {
                      "itemCode": "SKU-DELIVERY-BATCH-IDEMPOTENT-001",
                      "allocations": [
                        {
                          "batchNo": "BATCH-DELIVERY-BATCH-IDEMPOTENT-001",
                          "quantity": 60
                        }
                      ]
                    },
                    {
                      "itemCode": "SKU-DELIVERY-BATCH-IDEMPOTENT-002",
                      "allocations": [
                        {
                          "batchNo": "BATCH-DELIVERY-BATCH-IDEMPOTENT-002",
                          "quantity": 40
                        }
                      ]
                    }
                  ]
                }
                """;

        mockMvc.perform(post("/api/delivery-orders/batch")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].deliveryNo", contains("DO-001", "DO-002")));

        mockMvc.perform(post("/api/delivery-orders/batch")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].deliveryNo", contains("DO-001", "DO-002")))
                .andExpect(jsonPath("$[*].salesOrderNo", everyItem(is("SO-DELIVERY-BATCH-IDEMPOTENT-001"))));

        mockMvc.perform(get("/api/sales-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orders[?(@.orderNo=='SO-DELIVERY-BATCH-IDEMPOTENT-001')].status", hasItem("COMPLETED")))
                .andExpect(jsonPath("$.orders[?(@.orderNo=='SO-DELIVERY-BATCH-IDEMPOTENT-001')].totalDeliveredQty", hasItem("100.00")));
    }

    @Test
    void should_create_delivery_orders_in_batch_for_multiple_order_lines() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138033", "业务员批量发货", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138034", "跟单员批量发货", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138035", "仓库员批量发货", List.of("WAREHOUSE"), List.of("WH-FG"));
        approvePendingUser(adminToken, "13800138036", "理单员批量发货", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138037", "老板批量发货", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138033", "Pass@1234");
        LoginResponse warehouseLogin = loginWithPassword("13800138035", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138036", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138037", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-DELIVERY-BATCH-001",
                                  "customerCode": "CUST-DELIVERY-BATCH",
                                  "salesperson": "业务员批量发货",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-DELIVERY-BATCH-001",
                                      "orderedQty": 60,
                                      "unitPrice": 50
                                    },
                                    {
                                      "itemCode": "SKU-DELIVERY-BATCH-002",
                                      "orderedQty": 40,
                                      "unitPrice": 48
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(clerkLogin.accessToken(), "SO-DELIVERY-BATCH-001", "理单员确认批量发货订单");

        mockMvc.perform(post("/api/sales-orders/SO-DELIVERY-BATCH-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-DELIVERY-BATCH-001",
                                  "embryoDetailNo": "EMB-DELIVERY-BATCH-001",
                                  "merchandiser": "跟单员批量发货",
                                  "note": "老板批量发货正式下达"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/inventory/opening-batches")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemCode": "SKU-DELIVERY-BATCH-001",
                                  "warehouseCode": "WH-FG",
                                  "batchNo": "BATCH-DELIVERY-BATCH-001",
                                  "quantity": 80,
                                  "unitCost": 18
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/inventory/opening-batches")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemCode": "SKU-DELIVERY-BATCH-002",
                                  "warehouseCode": "WH-FG",
                                  "batchNo": "BATCH-DELIVERY-BATCH-002",
                                  "quantity": 50,
                                  "unitCost": 19
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/delivery-orders/batch")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-DELIVERY-BATCH-001",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-DELIVERY-BATCH-001",
                                      "allocations": [
                                        {
                                          "batchNo": "BATCH-DELIVERY-BATCH-001",
                                          "quantity": 60
                                        }
                                      ]
                                    },
                                    {
                                      "itemCode": "SKU-DELIVERY-BATCH-002",
                                      "allocations": [
                                        {
                                          "batchNo": "BATCH-DELIVERY-BATCH-002",
                                          "quantity": 40
                                        }
                                      ]
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].deliveryNo", contains("DO-001", "DO-002")))
                .andExpect(jsonPath("$[*].salesOrderNo", everyItem(is("SO-DELIVERY-BATCH-001"))))
                .andExpect(jsonPath("$[*].status", everyItem(is("COMPLETED"))));

        mockMvc.perform(get("/api/sales-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orders[?(@.orderNo=='SO-DELIVERY-BATCH-001')].status", hasItem("COMPLETED")))
                .andExpect(jsonPath("$.orders[?(@.orderNo=='SO-DELIVERY-BATCH-001')].actualDeliveryDate", hasItem(LocalDate.now().toString())));
    }

    @Test
    void should_show_clerk_planning_and_production_context_on_delivery_workbench() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138073", "业务员理单", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138074", "跟单员理单", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138075", "理单员工作台", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138076", "老板理单", List.of("BOSS"), List.of());
        approvePendingUser(adminToken, "13800138077", "仓库员理单", List.of("WAREHOUSE"), List.of("WH-FG"));

        LoginResponse salesLogin = loginWithPassword("13800138073", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138074", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138075", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138076", "Pass@1234");
        LoginResponse warehouseLogin = loginWithPassword("13800138077", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-CLERK-PLAN-001",
                                  "customerCode": "CUST-CLERK-PLAN",
                                  "salesperson": "业务员理单",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-CLERK-PLAN-001",
                                      "orderedQty": 120,
                                      "unitPrice": 42
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-CLERK-PROD-001",
                                  "customerCode": "CUST-CLERK-PROD",
                                  "salesperson": "业务员理单",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-CLERK-PROD-001",
                                      "orderedQty": 80,
                                      "unitPrice": 45
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(clerkLogin.accessToken(), "SO-CLERK-PROD-001", "理单员已交老板下达");

        mockMvc.perform(post("/api/sales-orders/SO-CLERK-PROD-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-CLERK-001",
                                  "embryoDetailNo": "EMB-CLERK-001",
                                  "merchandiser": "跟单员理单",
                                  "note": "老板理单正式下达"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks", hasSize(1)))
                .andExpect(jsonPath("$.tasks[0].taskNo", is("PT-001")));

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "湖州染厂",
                                  "batchNo": "CLERK-LOT-001",
                                  "inputQty": 84,
                                  "outputQty": 72,
                                  "processingFee": 120,
                                  "note": "理单查看在产进度"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/inventory/opening-batches")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemCode": "SKU-CLERK-PROD-001",
                                  "warehouseCode": "WH-FG",
                                  "batchNo": "BATCH-CLERK-001",
                                  "quantity": 20,
                                  "unitCost": 19
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/delivery-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.planningOrders", is(1)))
                .andExpect(jsonPath("$.summary.activeProductionTasks", is(1)))
                .andExpect(jsonPath("$.planningOrders", hasSize(1)))
                .andExpect(jsonPath("$.planningOrders[0].orderNo", is("SO-CLERK-PLAN-001")))
                .andExpect(jsonPath("$.planningOrders[0].shortageQty", is("120.00")))
                .andExpect(jsonPath("$.planningOrders[0].demands", hasSize(1)))
                .andExpect(jsonPath("$.planningOrders[0].demands[0].itemCode", is("SKU-CLERK-PLAN-001")))
                .andExpect(jsonPath("$.productionTasks", hasSize(1)))
                .andExpect(jsonPath("$.productionTasks[0].taskNo", is("PT-001")))
                .andExpect(jsonPath("$.productionTasks[0].salesOrderNo", is("SO-CLERK-PROD-001")))
                .andExpect(jsonPath("$.productionTasks[0].reportedOutputQty", is("72.00")))
                .andExpect(jsonPath("$.pendingOrders[*].orderNo", hasItem("SO-CLERK-PROD-001")))
                .andExpect(jsonPath("$.availableBatchLots[*].batchNo", hasItem("BATCH-CLERK-001")));
    }

    @Test
    void should_require_clerk_planning_before_task_assignment() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138093", "业务员理单确认", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138094", "理单员理单确认", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138095", "老板理单确认", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138093", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138094", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138095", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-PLAN-001",
                                  "customerCode": "CUST-PLAN",
                                  "salesperson": "业务员理单确认",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-PLAN-001",
                                      "orderedQty": 100,
                                      "unitPrice": 50
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/production-assignment-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.pendingOrders", is(0)))
                .andExpect(jsonPath("$.pendingOrders", hasSize(0)));

        mockMvc.perform(post("/api/sales-orders/SO-PLAN-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-PLAN-001",
                                  "embryoDetailNo": "EMB-PLAN-001",
                                  "merchandiser": "跟单员理单确认",
                                  "note": "老板跳过理单直接下达"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("INVALID_REQUEST")))
                .andExpect(jsonPath("$.message", is("销售订单尚未完成理单确认")));

        mockMvc.perform(post("/api/sales-orders/SO-PLAN-001/planning-confirmations")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "note": "已核对库存缺口，允许老板下达"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderNo", is("SO-PLAN-001")))
                .andExpect(jsonPath("$.status", is("PLANNED")));

        mockMvc.perform(get("/api/delivery-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.planningOrders", is(0)))
                .andExpect(jsonPath("$.planningOrders", hasSize(0)));

        mockMvc.perform(get("/api/production-assignment-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.pendingOrders", is(1)))
                .andExpect(jsonPath("$.summary.pendingLossReviews", is(1)))
                .andExpect(jsonPath("$.summary.readyToIssueOrders", is(0)))
                .andExpect(jsonPath("$.pendingOrders", hasSize(1)))
                .andExpect(jsonPath("$.pendingOrders[0].orderNo", is("SO-PLAN-001")))
                .andExpect(jsonPath("$.pendingOrders[0].shortageQty", is("100.00")))
                .andExpect(jsonPath("$.pendingOrders[0].latestLossReview", nullValue()));
    }

    @Test
    void should_report_process_with_input_output_fee_and_show_on_production_workbench() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138033", "业务员工序", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138034", "跟单员工序", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138035", "老板工序", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138033", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138034", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138035", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-PROCESS-001",
                                  "customerCode": "CUST-PROCESS",
                                  "salesperson": "业务员工序",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-PROCESS-001",
                                      "orderedQty": 100,
                                      "unitPrice": 45
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-PROCESS-001", "理单已完成，进入老板下达");

        mockMvc.perform(post("/api/sales-orders/SO-PROCESS-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-PROCESS-001",
                                  "embryoDetailNo": "EMB-PROCESS-001",
                                  "merchandiser": "跟单员工序",
                                  "note": "老板工序正式下达"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks", hasSize(1)))
                .andExpect(jsonPath("$.tasks[0].taskNo", is("PT-001")));

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "FINISHING",
                                  "finishingSubProcess": "LAMINATING",
                                  "outsourceFactory": "绍兴复合厂",
                                  "batchNo": "BATCH-PROD-001",
                                  "inputQty": 108,
                                  "outputQty": 100,
                                  "processingFee": 380.5,
                                  "note": "复合完成"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/production-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.activeTasks", is(1)))
                .andExpect(jsonPath("$.summary.plannedInputQty", is("108.00")))
                .andExpect(jsonPath("$.summary.reportedInputQty", is("108.00")))
                .andExpect(jsonPath("$.summary.reportedOutputQty", is("100.00")))
                .andExpect(jsonPath("$.summary.totalProcessingFee", is("380.50")))
                .andExpect(jsonPath("$.tasks", hasSize(1)))
                .andExpect(jsonPath("$.tasks[0].taskNo", is("PT-001")))
                .andExpect(jsonPath("$.tasks[0].status", is("IN_PROGRESS")))
                .andExpect(jsonPath("$.tasks[0].plannedInputQty", is("108.00")))
                .andExpect(jsonPath("$.tasks[0].totalInputQty", is("108.00")))
                .andExpect(jsonPath("$.tasks[0].totalOutputQty", is("100.00")))
                .andExpect(jsonPath("$.tasks[0].totalProcessingFee", is("380.50")))
                .andExpect(jsonPath("$.tasks[0].processReports", hasSize(1)))
                .andExpect(jsonPath("$.tasks[0].processReports[0].processType", is("FINISHING")))
                .andExpect(jsonPath("$.tasks[0].processReports[0].finishingSubProcess", is("LAMINATING")))
                .andExpect(jsonPath("$.tasks[0].processReports[0].outsourceFactory", is("绍兴复合厂")))
                .andExpect(jsonPath("$.tasks[0].processReports[0].batchNo", is("BATCH-PROD-001")))
                .andExpect(jsonPath("$.tasks[0].processReports[0].inputQty", is("108.00")))
                .andExpect(jsonPath("$.tasks[0].processReports[0].outputQty", is("100.00")))
                .andExpect(jsonPath("$.tasks[0].processReports[0].processingFee", is("380.50")))
                .andExpect(jsonPath("$.tasks[0].processReports[0].note", is("复合完成")));
    }

    @Test
    void should_show_process_stage_breakdown_for_selected_task() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138043", "业务员阶段", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138044", "跟单员阶段", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138045", "老板阶段", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138043", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138044", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138045", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-PROCESS-STAGE-001",
                                  "customerCode": "CUST-PROCESS-STAGE",
                                  "salesperson": "业务员阶段",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-PROCESS-STAGE-001",
                                      "orderedQty": 100,
                                      "unitPrice": 45
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-PROCESS-STAGE-001", "理单已完成，进入工序阶段");

        mockMvc.perform(post("/api/sales-orders/SO-PROCESS-STAGE-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-PROCESS-STAGE-001",
                                  "embryoDetailNo": "EMB-PROCESS-STAGE-001",
                                  "merchandiser": "跟单员阶段",
                                  "note": "老板正式下达工序阶段任务"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks[0].taskNo", is("PT-001")));

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "RAW_MATERIAL_PREP",
                                  "outsourceFactory": "绍兴前处理厂",
                                  "batchNo": "PREP-LOT-001",
                                  "inputQty": 108,
                                  "outputQty": 105,
                                  "processingFee": 120,
                                  "note": "前处理完成"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "嘉兴染厂",
                                  "batchNo": "DYE-LOT-002",
                                  "inputQty": 105,
                                  "outputQty": 102,
                                  "processingFee": 240,
                                  "note": "染色完成"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "FINISHING",
                                  "finishingSubProcess": "LAMINATING",
                                  "outsourceFactory": "绍兴复合厂",
                                  "batchNo": "LAM-LOT-001",
                                  "inputQty": 102,
                                  "outputQty": 100,
                                  "processingFee": 380.5,
                                  "note": "复合进行中"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/production-tasks/PT-001/process-stages")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.taskNo", is("PT-001")))
                .andExpect(jsonPath("$.salesOrderNo", is("SO-PROCESS-STAGE-001")))
                .andExpect(jsonPath("$.itemCode", is("SKU-PROCESS-STAGE-001")))
                .andExpect(jsonPath("$.stages", hasSize(4)))
                .andExpect(jsonPath("$.stages[0].stageCode", is("RAW_MATERIAL_PREP")))
                .andExpect(jsonPath("$.stages[0].label", is("前处理")))
                .andExpect(jsonPath("$.stages[0].status", is("COMPLETED")))
                .andExpect(jsonPath("$.stages[0].totalInputQty", is("108.00")))
                .andExpect(jsonPath("$.stages[0].totalOutputQty", is("105.00")))
                .andExpect(jsonPath("$.stages[0].totalProcessingFee", is("120.00")))
                .andExpect(jsonPath("$.stages[1].stageCode", is("DYEING")))
                .andExpect(jsonPath("$.stages[1].label", is("染色")))
                .andExpect(jsonPath("$.stages[1].status", is("COMPLETED")))
                .andExpect(jsonPath("$.stages[1].totalInputQty", is("105.00")))
                .andExpect(jsonPath("$.stages[1].totalOutputQty", is("102.00")))
                .andExpect(jsonPath("$.stages[1].totalProcessingFee", is("240.00")))
                .andExpect(jsonPath("$.stages[2].stageCode", is("FINISHING")))
                .andExpect(jsonPath("$.stages[2].label", is("后整理")))
                .andExpect(jsonPath("$.stages[2].status", is("IN_PROGRESS")))
                .andExpect(jsonPath("$.stages[2].totalInputQty", is("102.00")))
                .andExpect(jsonPath("$.stages[2].totalOutputQty", is("100.00")))
                .andExpect(jsonPath("$.stages[2].totalProcessingFee", is("380.50")))
                .andExpect(jsonPath("$.stages[3].stageCode", is("LAMINATING")))
                .andExpect(jsonPath("$.stages[3].parentStageCode", is("FINISHING")))
                .andExpect(jsonPath("$.stages[3].label", is("复合")))
                .andExpect(jsonPath("$.stages[3].status", is("IN_PROGRESS")))
                .andExpect(jsonPath("$.stages[3].totalInputQty", is("102.00")))
                .andExpect(jsonPath("$.stages[3].totalOutputQty", is("100.00")))
                .andExpect(jsonPath("$.stages[3].totalProcessingFee", is("380.50")));
    }

    @Test
    void should_export_dyeing_process_workbook_for_selected_task() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138181", "业务员染单", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138182", "跟单员染单", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138183", "老板染单", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138181", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138182", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138183", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-DYE-EXPORT-001",
                                  "orderDate": "2026-06-09",
                                  "customerCode": "CUST-DYE-EXPORT",
                                  "salesperson": "业务员染单",
                                  "deliveryDueDate": "2026-06-30",
                                  "remark": "导出染色工艺单",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-DYE-EXPORT-001",
                                      "productName": "鸟眼布",
                                      "colorName": "黑色",
                                      "colorCode": "19-3911TCX",
                                      "orderedQty": 100,
                                      "unitPrice": 45
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-DYE-EXPORT-001", "理单已完成，准备导出染色工艺单");

        mockMvc.perform(post("/api/sales-orders/SO-DYE-EXPORT-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-DYE-EXPORT-001",
                                  "embryoDetailNo": "EMB-DYE-EXPORT-001",
                                  "merchandiser": "跟单员染单",
                                  "note": "老板正式下达染色任务"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks[0].taskNo", is("PT-001")));

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "嘉兴染厂",
                                  "batchNo": "DYE-001",
                                  "inputQty": 108,
                                  "outputQty": 102,
                                  "processingFee": 240,
                                  "note": "染色完成，等待后整理"
                                }
                                """))
                .andExpect(status().isCreated());

        MvcResult exportResult = mockMvc.perform(get("/api/production-tasks/PT-001/dyeing-process-workbook")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        org.hamcrest.Matchers.containsString("PT-001-dyeing-process.xlsx")))
                .andReturn();

        try (var workbook = WorkbookFactory.create(
                new ByteArrayInputStream(exportResult.getResponse().getContentAsByteArray()))) {
            org.junit.jupiter.api.Assertions.assertEquals(1, workbook.getNumberOfSheets());
            org.junit.jupiter.api.Assertions.assertEquals("染色-染厂-工艺单", workbook.getSheetName(0));

            Sheet sheet = workbook.getSheetAt(0);
            org.junit.jupiter.api.Assertions.assertEquals("染色-染厂-工艺单", sheet.getRow(0).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("PT-001", sheet.getRow(1).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("SO-DYE-EXPORT-001", sheet.getRow(1).getCell(3).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("鸟眼布", sheet.getRow(2).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("黑色（19-3911TCX）", sheet.getRow(2).getCell(3).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("跟单员染单", sheet.getRow(2).getCell(5).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("嘉兴染厂", sheet.getRow(3).getCell(3).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("DYE-001", sheet.getRow(3).getCell(5).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("染色累计投料", sheet.getRow(4).getCell(4).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("DYE-001", sheet.getRow(9).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals(108.00, sheet.getRow(5).getCell(4).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals(102.00, sheet.getRow(5).getCell(5).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals(240.00, sheet.getRow(5).getCell(6).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals("染色完成，等待后整理", sheet.getRow(5).getCell(7).getStringCellValue());
        }
    }

    @Test
    void should_render_dyeing_process_printable_html() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138187", "业务员染单打印", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138188", "跟单员染单打印", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138189", "老板染单打印", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138187", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138188", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138189", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-DYE-PRINT-001",
                                  "orderDate": "2026-06-09",
                                  "customerCode": "CUST-DYE-PRINT",
                                  "salesperson": "业务员染单打印",
                                  "deliveryDueDate": "2026-06-30",
                                  "remark": "打印染色工艺单",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-DYE-PRINT-001",
                                      "productName": "鸟眼布",
                                      "colorName": "黑色",
                                      "colorCode": "19-3911TCX",
                                      "orderedQty": 100,
                                      "unitPrice": 45
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-DYE-PRINT-001", "理单已完成，准备打印染色工艺单");

        mockMvc.perform(post("/api/sales-orders/SO-DYE-PRINT-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-DYE-PRINT-001",
                                  "embryoDetailNo": "EMB-DYE-PRINT-001",
                                  "merchandiser": "跟单员染单打印",
                                  "note": "老板正式下达染色打印任务"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks[0].taskNo", is("PT-001")));

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "绍兴染厂",
                                  "batchNo": "CYL-001",
                                  "inputQty": 108,
                                  "outputQty": 102,
                                  "processingFee": 240,
                                  "note": "染色完成，等待后整理"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/production-tasks/PT-001/dyeing-process-print")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, org.hamcrest.Matchers.containsString("text/html")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("染色工艺单打印")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("PT-001")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("SO-DYE-PRINT-001")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("CUST-DYE-PRINT")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("鸟眼布")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("绍兴染厂")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("CYL-001")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("108.00")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("102.00")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("240.00")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("染色完成，等待后整理")));
    }

    @Test
    void should_export_dyeing_shipment_workbook_for_selected_task() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138184", "业务员染出货", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138185", "跟单员染出货", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138186", "老板染出货", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138184", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138185", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138186", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-DYE-SHIP-001",
                                  "orderDate": "2026-06-09",
                                  "customerCode": "CUST-DYE-SHIP",
                                  "salesperson": "业务员染出货",
                                  "deliveryDueDate": "2026-07-05",
                                  "remark": "导出染厂出货明细",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-DYE-SHIP-001",
                                      "productName": "72F 三级鸟眼布",
                                      "colorName": "黑色",
                                      "colorCode": "19-3911TCX",
                                      "orderedQty": 100,
                                      "unitPrice": 46
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-DYE-SHIP-001", "理单完成，等待导出染厂出货明细");

        mockMvc.perform(post("/api/sales-orders/SO-DYE-SHIP-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-DYE-SHIP-001",
                                  "embryoDetailNo": "EMB-DYE-SHIP-001",
                                  "merchandiser": "跟单员染出货",
                                  "note": "老板下达染厂出货任务"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks[0].taskNo", is("PT-001")));

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "嘉兴染厂",
                                  "batchNo": "GH-2026-01",
                                  "inputQty": 108,
                                  "outputQty": 102,
                                  "processingFee": 240,
                                  "note": "染色完成，准备回厂"
                                }
                                """))
                .andExpect(status().isCreated());

        MvcResult exportResult = mockMvc.perform(get("/api/production-tasks/PT-001/dyeing-shipment-workbook")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        org.hamcrest.Matchers.containsString("PT-001-dyeing-shipment.xlsx")))
                .andReturn();

        try (var workbook = WorkbookFactory.create(
                new ByteArrayInputStream(exportResult.getResponse().getContentAsByteArray()))) {
            org.junit.jupiter.api.Assertions.assertEquals(1, workbook.getNumberOfSheets());
            org.junit.jupiter.api.Assertions.assertEquals("染色-染厂出货明细表", workbook.getSheetName(0));

            Sheet sheet = workbook.getSheetAt(0);
            org.junit.jupiter.api.Assertions.assertEquals("染厂出货明细", sheet.getRow(0).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("出货日期", sheet.getRow(1).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("72F 三级鸟眼布", sheet.getRow(2).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("黑色（19-3911TCX）", sheet.getRow(2).getCell(2).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("GH-2026-01", sheet.getRow(2).getCell(3).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals(102.00, sheet.getRow(2).getCell(5).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals(2.35, sheet.getRow(2).getCell(6).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals(240.00, sheet.getRow(2).getCell(7).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals("嘉兴染厂", sheet.getRow(2).getCell(8).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("CUST-DYE-SHIP", sheet.getRow(2).getCell(9).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("SKU-DYE-SHIP-001", sheet.getRow(2).getCell(10).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("PT-001 / PR-001", sheet.getRow(2).getCell(11).getStringCellValue());
        }
    }

    @Test
    void should_render_dyeing_shipment_printable_html() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138190", "业务员染出货打印", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138191", "跟单员染出货打印", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138192", "老板染出货打印", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138190", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138191", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138192", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-DYE-SHIP-PRINT-001",
                                  "orderDate": "2026-06-09",
                                  "customerCode": "CUST-DYE-SHIP-PRINT",
                                  "salesperson": "业务员染出货打印",
                                  "deliveryDueDate": "2026-07-05",
                                  "remark": "打印染厂出货明细",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-DYE-SHIP-PRINT-001",
                                      "productName": "72F 三级鸟眼布",
                                      "colorName": "黑色",
                                      "colorCode": "19-3911TCX",
                                      "orderedQty": 100,
                                      "unitPrice": 46
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-DYE-SHIP-PRINT-001", "理单完成，等待打印染厂出货明细");

        mockMvc.perform(post("/api/sales-orders/SO-DYE-SHIP-PRINT-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-DYE-SHIP-PRINT-001",
                                  "embryoDetailNo": "EMB-DYE-SHIP-PRINT-001",
                                  "merchandiser": "跟单员染出货打印",
                                  "note": "老板下达染厂出货打印任务"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks[0].taskNo", is("PT-001")));

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "绍兴染厂",
                                  "batchNo": "GH-2026-02",
                                  "inputQty": 108,
                                  "outputQty": 102,
                                  "processingFee": 240,
                                  "note": "染色完成，准备回厂"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/production-tasks/PT-001/dyeing-shipment-print")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, org.hamcrest.Matchers.containsString("text/html")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("染厂出货明细打印")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("PT-001")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("SO-DYE-SHIP-PRINT-001")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("CUST-DYE-SHIP-PRINT")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("72F 三级鸟眼布")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("黑色（19-3911TCX）")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("绍兴染厂")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("GH-2026-02")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("102.00")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("2.35")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("240.00")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("染色完成，准备回厂")));
    }

    @Test
    void should_export_dyeing_process_tracking_workbook_for_selected_task() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138193", "业务员染过程", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138194", "跟单员染过程", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138195", "老板染过程", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138193", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138194", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138195", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-DYE-TRACK-001",
                                  "orderDate": "2026-06-09",
                                  "customerCode": "CUST-DYE-TRACK",
                                  "salesperson": "业务员染过程",
                                  "deliveryDueDate": "2026-07-06",
                                  "remark": "导出染厂过程表",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-DYE-TRACK-001",
                                      "productName": "72F 三级鸟眼布",
                                      "colorName": "宝蓝",
                                      "colorCode": "18-3949TCX",
                                      "orderedQty": 120,
                                      "unitPrice": 47
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-DYE-TRACK-001", "理单完成，等待导出染厂过程表");

        mockMvc.perform(post("/api/sales-orders/SO-DYE-TRACK-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-DYE-TRACK-001",
                                  "embryoDetailNo": "EMB-DYE-TRACK-001",
                                  "merchandiser": "跟单员染过程",
                                  "note": "老板下达染厂过程任务"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks[0].taskNo", is("PT-001")));

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "湖州染厂",
                                  "batchNo": "TRACK-001",
                                  "inputQty": 128,
                                  "outputQty": 118,
                                  "processingFee": 312.5,
                                  "note": "染色完成，进入回厂跟踪"
                                }
                                """))
                .andExpect(status().isCreated());

        MvcResult exportResult = mockMvc.perform(get("/api/production-tasks/PT-001/dyeing-process-tracking-workbook")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        org.hamcrest.Matchers.containsString("PT-001-dyeing-process-tracking.xlsx")))
                .andReturn();

        try (var workbook = WorkbookFactory.create(
                new ByteArrayInputStream(exportResult.getResponse().getContentAsByteArray()))) {
            org.junit.jupiter.api.Assertions.assertEquals(1, workbook.getNumberOfSheets());
            org.junit.jupiter.api.Assertions.assertEquals("染厂过程表", workbook.getSheetName(0));

            Sheet sheet = workbook.getSheetAt(0);
            org.junit.jupiter.api.Assertions.assertEquals("染厂过程表", sheet.getRow(0).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("PT-001", sheet.getRow(1).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("SO-DYE-TRACK-001", sheet.getRow(1).getCell(3).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("72F 三级鸟眼布", sheet.getRow(2).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("宝蓝（18-3949TCX）", sheet.getRow(2).getCell(3).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("TRACK-001", sheet.getRow(3).getCell(5).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("湖州染厂", sheet.getRow(3).getCell(7).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("TRACK-001", sheet.getRow(5).getCell(3).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals(128.00, sheet.getRow(5).getCell(4).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals(118.00, sheet.getRow(5).getCell(5).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals(312.50, sheet.getRow(5).getCell(6).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals("染色完成，进入回厂跟踪", sheet.getRow(5).getCell(8).getStringCellValue());
        }
    }

    @Test
    void should_render_dyeing_process_tracking_printable_html() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138196", "业务员染过程打印", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138197", "跟单员染过程打印", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138198", "老板染过程打印", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138196", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138197", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138198", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-DYE-TRACK-PRINT-001",
                                  "orderDate": "2026-06-09",
                                  "customerCode": "CUST-DYE-TRACK-PRINT",
                                  "salesperson": "业务员染过程打印",
                                  "deliveryDueDate": "2026-07-06",
                                  "remark": "打印染厂过程表",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-DYE-TRACK-PRINT-001",
                                      "productName": "72F 三级鸟眼布",
                                      "colorName": "宝蓝",
                                      "colorCode": "18-3949TCX",
                                      "orderedQty": 120,
                                      "unitPrice": 47
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-DYE-TRACK-PRINT-001", "理单完成，等待打印染厂过程表");

        mockMvc.perform(post("/api/sales-orders/SO-DYE-TRACK-PRINT-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-DYE-TRACK-PRINT-001",
                                  "embryoDetailNo": "EMB-DYE-TRACK-PRINT-001",
                                  "merchandiser": "跟单员染过程打印",
                                  "note": "老板下达染厂过程打印任务"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks[0].taskNo", is("PT-001")));

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "湖州染厂",
                                  "batchNo": "TRACK-002",
                                  "inputQty": 128,
                                  "outputQty": 118,
                                  "processingFee": 312.5,
                                  "note": "染色完成，进入回厂跟踪"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/production-tasks/PT-001/dyeing-process-tracking-print")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, org.hamcrest.Matchers.containsString("text/html")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("染厂过程表打印")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("PT-001")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("SO-DYE-TRACK-PRINT-001")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("CUST-DYE-TRACK-PRINT")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("72F 三级鸟眼布")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("宝蓝（18-3949TCX）")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("湖州染厂")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("TRACK-002")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("128.00")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("118.00")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("312.50")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("染色完成，进入回厂跟踪")));
    }

    @Test
    void should_export_dyeing_return_reconciliation_workbook_for_selected_task() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138201", "业务员回厂对账", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138202", "跟单员回厂对账", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138203", "老板回厂对账", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138201", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138202", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138203", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-DYE-REC-001",
                                  "orderDate": "2026-06-10",
                                  "customerCode": "CUST-DYE-REC",
                                  "salesperson": "业务员回厂对账",
                                  "deliveryDueDate": "2026-07-08",
                                  "remark": "导出回厂对账单",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-DYE-REC-001",
                                      "productName": "72F 三级鸟眼布",
                                      "colorName": "深蓝",
                                      "colorCode": "19-4025TCX",
                                      "orderedQty": 130,
                                      "unitPrice": 48
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-DYE-REC-001", "理单完成，等待导出回厂对账单");

        mockMvc.perform(post("/api/sales-orders/SO-DYE-REC-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-DYE-REC-001",
                                  "embryoDetailNo": "EMB-DYE-REC-001",
                                  "merchandiser": "跟单员回厂对账",
                                  "note": "老板下达回厂对账任务"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks[0].taskNo", is("PT-001")));

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "绍兴染整厂",
                                  "batchNo": "REC-LOT-01",
                                  "inputQty": 138,
                                  "outputQty": 126,
                                  "processingFee": 365.4,
                                  "note": "首缸回厂，待与染厂对账"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 12,
                                  "note": "边中色差返工"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reworkNo", is("RW-001")))
                .andExpect(jsonPath("$.status", is("IN_PROGRESS")));

        MvcResult exportResult = mockMvc.perform(get("/api/production-tasks/PT-001/dyeing-return-reconciliation-workbook")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        org.hamcrest.Matchers.containsString("PT-001-dyeing-return-reconciliation.xlsx")))
                .andReturn();

        try (var workbook = WorkbookFactory.create(
                new ByteArrayInputStream(exportResult.getResponse().getContentAsByteArray()))) {
            org.junit.jupiter.api.Assertions.assertEquals(1, workbook.getNumberOfSheets());
            org.junit.jupiter.api.Assertions.assertEquals("回厂对账单", workbook.getSheetName(0));

            Sheet sheet = workbook.getSheetAt(0);
            org.junit.jupiter.api.Assertions.assertEquals("回厂对账单", sheet.getRow(0).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("PT-001", sheet.getRow(1).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("SO-DYE-REC-001", sheet.getRow(1).getCell(3).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("72F 三级鸟眼布", sheet.getRow(2).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("深蓝（19-4025TCX）", sheet.getRow(2).getCell(3).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("REC-LOT-01", sheet.getRow(3).getCell(5).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("绍兴染整厂", sheet.getRow(3).getCell(7).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("可对账产出", sheet.getRow(4).getCell(6).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("返工中数量", sheet.getRow(4).getCell(7).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("累计返工数量", sheet.getRow(4).getCell(8).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("返工明细", sheet.getRow(4).getCell(12).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("REC-LOT-01", sheet.getRow(5).getCell(3).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals(138.00, sheet.getRow(5).getCell(4).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals(126.00, sheet.getRow(5).getCell(5).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals(114.00, sheet.getRow(5).getCell(6).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals(12.00, sheet.getRow(5).getCell(7).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals(12.00, sheet.getRow(5).getCell(8).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals(365.40, sheet.getRow(5).getCell(9).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals("返工中", sheet.getRow(5).getCell(11).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("RW-001/返工中/12.00/边中色差返工", sheet.getRow(5).getCell(12).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("首缸回厂，待与染厂对账", sheet.getRow(5).getCell(13).getStringCellValue());
        }
    }

    @Test
    void should_render_dyeing_return_reconciliation_printable_html() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138204", "业务员回厂对账打印", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138205", "跟单员回厂对账打印", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138206", "老板回厂对账打印", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138204", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138205", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138206", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-DYE-REC-PRINT-001",
                                  "orderDate": "2026-06-10",
                                  "customerCode": "CUST-DYE-REC-PRINT",
                                  "salesperson": "业务员回厂对账打印",
                                  "deliveryDueDate": "2026-07-08",
                                  "remark": "打印回厂对账单",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-DYE-REC-PRINT-001",
                                      "productName": "72F 三级鸟眼布",
                                      "colorName": "深蓝",
                                      "colorCode": "19-4025TCX",
                                      "orderedQty": 130,
                                      "unitPrice": 48
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-DYE-REC-PRINT-001", "理单完成，等待打印回厂对账单");

        mockMvc.perform(post("/api/sales-orders/SO-DYE-REC-PRINT-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-DYE-REC-PRINT-001",
                                  "embryoDetailNo": "EMB-DYE-REC-PRINT-001",
                                  "merchandiser": "跟单员回厂对账打印",
                                  "note": "老板下达回厂对账打印任务"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks[0].taskNo", is("PT-001")));

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "绍兴染整厂",
                                  "batchNo": "REC-LOT-02",
                                  "inputQty": 138,
                                  "outputQty": 126,
                                  "processingFee": 365.4,
                                  "note": "首缸回厂，待与染厂对账"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 12,
                                  "note": "边中色差返工"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reworkNo", is("RW-001")))
                .andExpect(jsonPath("$.status", is("IN_PROGRESS")));

        mockMvc.perform(get("/api/production-tasks/PT-001/dyeing-return-reconciliation-print")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, org.hamcrest.Matchers.containsString("text/html")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("回厂对账单打印")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("PT-001")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("SO-DYE-REC-PRINT-001")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("CUST-DYE-REC-PRINT")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("72F 三级鸟眼布")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("深蓝（19-4025TCX）")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("绍兴染整厂")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("REC-LOT-02")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("138.00")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("126.00")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("可对账产出")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("返工中数量")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("累计返工数量")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("返工明细")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("114.00")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("12.00")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("365.40")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("返工中")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("RW-001/返工中/12.00/边中色差返工")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("首缸回厂，待与染厂对账")));
    }

    @Test
    void should_update_process_report_reconciliation_status_and_reflect_on_workbench() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138207", "业务员对账更新", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138208", "跟单员对账更新", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138209", "老板对账更新", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138207", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138208", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138209", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-DYE-REC-UPDATE-001",
                                  "orderDate": "2026-06-11",
                                  "customerCode": "CUST-DYE-REC-UPDATE",
                                  "salesperson": "业务员对账更新",
                                  "deliveryDueDate": "2026-07-10",
                                  "remark": "更新回厂对账状态",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-DYE-REC-UPDATE-001",
                                      "productName": "72F 三级鸟眼布",
                                      "colorName": "藏青",
                                      "colorCode": "19-4010TCX",
                                      "orderedQty": 132,
                                      "unitPrice": 49
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-DYE-REC-UPDATE-001", "理单完成，等待回厂对账");

        mockMvc.perform(post("/api/sales-orders/SO-DYE-REC-UPDATE-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-DYE-REC-UPDATE-001",
                                  "embryoDetailNo": "EMB-DYE-REC-UPDATE-001",
                                  "merchandiser": "跟单员对账更新",
                                  "note": "老板下达回厂对账更新任务"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks[0].taskNo", is("PT-001")));

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "绍兴染整厂",
                                  "batchNo": "REC-LOT-03",
                                  "inputQty": 140,
                                  "outputQty": 129,
                                  "processingFee": 388.8,
                                  "note": "首缸回厂，等待正式对账"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/production-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tasks[0].processReports[0].reconciliationStatus", is("PENDING")));

        mockMvc.perform(put("/api/production-tasks/PT-001/process-reports/PR-001/reconciliation-status")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reconciliationStatus": "RECONCILED"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reportNo", is("PR-001")))
                .andExpect(jsonPath("$.reconciliationStatus", is("RECONCILED")));

        mockMvc.perform(get("/api/production-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tasks[0].processReports[0].reportNo", is("PR-001")))
                .andExpect(jsonPath("$.tasks[0].processReports[0].reconciliationStatus", is("RECONCILED")));

        mockMvc.perform(get("/api/production-tasks/PT-001/dyeing-return-reconciliation-print")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("已对账")));
    }

    @Test
    void should_revert_process_report_reconciliation_status_to_pending() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138210", "业务员撤销对账", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138211", "跟单员撤销对账", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138212", "老板撤销对账", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138210", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138211", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138212", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-DYE-REC-REVERT-001",
                                  "orderDate": "2026-06-12",
                                  "customerCode": "CUST-DYE-REC-REVERT",
                                  "salesperson": "业务员撤销对账",
                                  "deliveryDueDate": "2026-07-12",
                                  "remark": "撤销回厂对账状态",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-DYE-REC-REVERT-001",
                                      "productName": "100D 单面绒",
                                      "colorName": "墨蓝",
                                      "colorCode": "19-4023TCX",
                                      "orderedQty": 145,
                                      "unitPrice": 51
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-DYE-REC-REVERT-001", "理单完成，允许撤销对账演练");

        mockMvc.perform(post("/api/sales-orders/SO-DYE-REC-REVERT-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.07,
                                  "instructionSheetNo": "INS-DYE-REC-REVERT-001",
                                  "embryoDetailNo": "EMB-DYE-REC-REVERT-001",
                                  "merchandiser": "跟单员撤销对账",
                                  "note": "老板下达撤销对账测试任务"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks[0].taskNo", is("PT-001")));

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "绍兴新染厂",
                                  "batchNo": "REC-LOT-04",
                                  "inputQty": 150,
                                  "outputQty": 141,
                                  "processingFee": 415.2,
                                  "note": "首次对账后发现账单有误，需要撤销"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/api/production-tasks/PT-001/process-reports/PR-001/reconciliation-status")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reconciliationStatus": "RECONCILED"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reconciliationStatus", is("RECONCILED")));

        mockMvc.perform(put("/api/production-tasks/PT-001/process-reports/PR-001/reconciliation-status")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reconciliationStatus": "PENDING"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reportNo", is("PR-001")))
                .andExpect(jsonPath("$.reconciliationStatus", is("PENDING")));

        mockMvc.perform(get("/api/production-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tasks[0].processReports[0].reportNo", is("PR-001")))
                .andExpect(jsonPath("$.tasks[0].processReports[0].reconciliationStatus", is("PENDING")));
    }

    @Test
    void should_update_process_report_to_granular_reconciliation_statuses() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138213", "业务员细对账", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138214", "跟单员细对账", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138215", "老板细对账", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138213", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138214", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138215", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-DYE-REC-GRANULAR-001",
                                  "orderDate": "2026-06-13",
                                  "customerCode": "CUST-DYE-REC-GRANULAR",
                                  "salesperson": "业务员细对账",
                                  "deliveryDueDate": "2026-07-13",
                                  "remark": "细回厂对账状态演练",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-DYE-REC-GRANULAR-001",
                                      "productName": "150D 珊瑚绒",
                                      "colorName": "雾灰",
                                      "colorCode": "17-1500TCX",
                                      "orderedQty": 168,
                                      "unitPrice": 53
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-DYE-REC-GRANULAR-001", "理单完成，进入细对账状态测试");

        mockMvc.perform(post("/api/sales-orders/SO-DYE-REC-GRANULAR-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.09,
                                  "instructionSheetNo": "INS-DYE-REC-GRANULAR-001",
                                  "embryoDetailNo": "EMB-DYE-REC-GRANULAR-001",
                                  "merchandiser": "跟单员细对账",
                                  "note": "老板下达细对账任务"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks[0].taskNo", is("PT-001")));

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "绍兴试样染厂",
                                  "batchNo": "REC-LOT-05",
                                  "inputQty": 170,
                                  "outputQty": 162,
                                  "processingFee": 436.8,
                                  "note": "先做部分对账，再转返工中"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/api/production-tasks/PT-001/process-reports/PR-001/reconciliation-status")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reconciliationStatus": "PARTIALLY_RECONCILED"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reconciliationStatus", is("PARTIALLY_RECONCILED")));

        mockMvc.perform(put("/api/production-tasks/PT-001/process-reports/PR-001/reconciliation-status")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reconciliationStatus": "REWORK_IN_PROGRESS"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reconciliationStatus", is("REWORK_IN_PROGRESS")));

        mockMvc.perform(put("/api/production-tasks/PT-001/process-reports/PR-001/reconciliation-status")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reconciliationStatus": "PENDING_RECONCILIATION_AFTER_REWORK"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reconciliationStatus", is("PENDING_RECONCILIATION_AFTER_REWORK")));

        mockMvc.perform(get("/api/production-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tasks[0].processReports[0].reportNo", is("PR-001")))
                .andExpect(jsonPath("$.tasks[0].processReports[0].reconciliationStatus", is("PENDING_RECONCILIATION_AFTER_REWORK")));
    }

    @Test
    void should_create_process_rework_and_reflect_reconcilable_output_on_workbench() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138216", "业务员返工", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138217", "跟单员返工", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138224", "理单员返工", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138218", "老板返工", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138216", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138224", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138217", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138218", "Pass@1234");

        prepareSingleTaskForReworkScenario(
                salesLogin.accessToken(),
                clerkLogin.accessToken(),
                merchLogin.accessToken(),
                issuerLogin.accessToken(),
                "SO-DYE-REWORK-001",
                "CUST-DYE-REWORK",
                "业务员返工",
                "理单员返工",
                "跟单员返工",
                "返工最小闭环");

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 12,
                                  "note": "边中色差，发起返工"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reworkNo", is("RW-001")))
                .andExpect(jsonPath("$.reportNo", is("PR-001")))
                .andExpect(jsonPath("$.reworkQty", is("12.00")))
                .andExpect(jsonPath("$.status", is("IN_PROGRESS")));

        mockMvc.perform(get("/api/production-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tasks[0].processReports[0].reconciliationStatus", is("REWORK_IN_PROGRESS")))
                .andExpect(jsonPath("$.tasks[0].processReports[0].outputQty", is("126.00")))
                .andExpect(jsonPath("$.tasks[0].processReports[0].reconcilableOutputQty", is("114.00")))
                .andExpect(jsonPath("$.tasks[0].processReports[0].totalReworkQty", is("12.00")))
                .andExpect(jsonPath("$.tasks[0].processReports[0].pendingReworkQty", is("12.00")))
                .andExpect(jsonPath("$.tasks[0].processReports[0].processReworks[0].status", is("IN_PROGRESS")))
                .andExpect(jsonPath("$.tasks[0].processReports[0].processReworks[0].settlementStatus", is("PENDING")));
    }

    @Test
    void should_reduce_delivery_batch_available_qty_by_pending_rework_and_block_over_delivery() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138230", "业务员返工发货", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138231", "跟单员返工发货", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138232", "理单员返工发货", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138233", "老板返工发货", List.of("BOSS"), List.of());
        approvePendingUser(adminToken, "13800138234", "仓管返工发货", List.of("WAREHOUSE"), List.of("WH-FG"));

        LoginResponse salesLogin = loginWithPassword("13800138230", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138232", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138231", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800138233", "Pass@1234");
        LoginResponse warehouseLogin = loginWithPassword("13800138234", "Pass@1234");

        prepareSingleTaskForReworkScenario(
                salesLogin.accessToken(),
                clerkLogin.accessToken(),
                merchLogin.accessToken(),
                bossLogin.accessToken(),
                "SO-DYE-REWORK-DELIVERY-001",
                "CUST-DYE-REWORK-DELIVERY",
                "业务员返工发货",
                "理单员返工发货",
                "跟单员返工发货",
                "返工占用发货库存");

        mockMvc.perform(post("/api/inventory/opening-batches")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "itemCode": "SKU-SO-DYE-REWORK-DELIVERY-001",
                                  "warehouseCode": "WH-FG",
                                  "batchNo": "REC-LOT-02",
                                  "quantity": 126,
                                  "unitCost": 18
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 12,
                                  "note": "回厂布先锁定返工数量"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/delivery-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.reworkInProgressLots", is(1)))
                .andExpect(jsonPath("$.summary.reworkPendingSettlementLots", is(0)))
                .andExpect(jsonPath("$.summary.reworkSettledLots", is(0)))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].stockQty", hasItem("126.00")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].pendingReworkQty", hasItem("12.00")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].availableQty", hasItem("114.00")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].deliveryLockReason", hasItem("REWORK_IN_PROGRESS")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].pendingReworkSettlementStatus", hasItem("PENDING")));

        mockMvc.perform(post("/api/delivery-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deliveryNo": "DO-REWORK-DELIVERY-001",
                                  "orderNo": "SO-DYE-REWORK-DELIVERY-001",
                                  "itemCode": "SKU-SO-DYE-REWORK-DELIVERY-001",
                                  "allocations": [
                                    {
                                      "batchNo": "REC-LOT-02",
                                      "quantity": 120
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("INVALID_REQUEST")))
                .andExpect(jsonPath("$.message", is("缸号可发数量不足，存在返工占用: REC-LOT-02")));

        mockMvc.perform(post("/api/delivery-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deliveryNo": "DO-REWORK-DELIVERY-002",
                                  "orderNo": "SO-DYE-REWORK-DELIVERY-001",
                                  "itemCode": "SKU-SO-DYE-REWORK-DELIVERY-001",
                                  "allocations": [
                                    {
                                      "batchNo": "REC-LOT-02",
                                      "quantity": 114
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.deliveryNo", is("DO-REWORK-DELIVERY-002")));
    }

    @Test
    void should_include_pending_rework_finance_summary_on_finance_workbench() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138235", "业务员返工财务", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138236", "跟单员返工财务", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138237", "理单员返工财务", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138238", "老板返工财务", List.of("BOSS"), List.of());
        approvePendingUser(adminToken, "13800138239", "财务返工财务", List.of("FINANCE"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138235", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138237", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138236", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800138238", "Pass@1234");
        LoginResponse financeLogin = loginWithPassword("13800138239", "Pass@1234");

        prepareSingleTaskForReworkScenario(
                salesLogin.accessToken(),
                clerkLogin.accessToken(),
                merchLogin.accessToken(),
                bossLogin.accessToken(),
                "SO-DYE-REWORK-FINANCE-001",
                "CUST-DYE-REWORK-FINANCE",
                "业务员返工财务",
                "理单员返工财务",
                "跟单员返工财务",
                "返工待核销加工费");

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 12,
                                  "note": "返工加工费待财务核销"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.pendingReworkCount", is(1)))
                .andExpect(jsonPath("$.summary.pendingReworkProcessingFee", is("34.80")));
    }

    @Test
    void should_record_rework_settlement_and_move_rework_from_pending_summary_to_finance_ledger() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138240", "业务员返工核销", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138241", "跟单员返工核销", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138242", "理单员返工核销", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138243", "老板返工核销", List.of("BOSS"), List.of());
        approvePendingUser(adminToken, "13800138244", "财务返工核销", List.of("FINANCE"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138240", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138242", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138241", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800138243", "Pass@1234");
        LoginResponse financeLogin = loginWithPassword("13800138244", "Pass@1234");

        prepareSingleTaskForReworkScenario(
                salesLogin.accessToken(),
                clerkLogin.accessToken(),
                merchLogin.accessToken(),
                bossLogin.accessToken(),
                "SO-DYE-REWORK-SETTLEMENT-001",
                "CUST-DYE-REWORK-SETTLEMENT",
                "业务员返工核销",
                "理单员返工核销",
                "跟单员返工核销",
                "返工正式财务核销");

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 12,
                                  "note": "返工加工费待正式核销"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/api/production-tasks/PT-001/process-reworks/RW-001/return")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reworkNo", is("RW-001")))
                .andExpect(jsonPath("$.status", is("RETURNED")));

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.pendingReworkCount", is(1)))
                .andExpect(jsonPath("$.summary.pendingReworkProcessingFee", is("34.80")));

        mockMvc.perform(post("/api/finance/rework-settlements")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "settlementNo": "RWS-2026-001",
                                  "reworkNo": "RW-001",
                                  "settlementDate": "2026-06-18",
                                  "note": "返工加工费已正式核销"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.settlementNo", is("RWS-2026-001")))
                .andExpect(jsonPath("$.reworkNo", is("RW-001")))
                .andExpect(jsonPath("$.taskNo", is("PT-001")))
                .andExpect(jsonPath("$.reportNo", is("PR-001")))
                .andExpect(jsonPath("$.processType", is("DYEING")))
                .andExpect(jsonPath("$.outsourceFactory", is("绍兴染整厂")))
                .andExpect(jsonPath("$.batchNo", is("REC-LOT-02")))
                .andExpect(jsonPath("$.reworkQty", is("12.00")))
                .andExpect(jsonPath("$.processingFee", is("34.80")))
                .andExpect(jsonPath("$.settlementDate", is("2026-06-18")))
                .andExpect(jsonPath("$.settledBy", is("财务返工核销")))
                .andExpect(jsonPath("$.note", is("返工加工费已正式核销")));

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.pendingReworkCount", is(0)))
                .andExpect(jsonPath("$.summary.pendingReworkProcessingFee", is("0.00")))
                .andExpect(jsonPath("$.summary.settledReworkCount", is(1)))
                .andExpect(jsonPath("$.summary.settledReworkProcessingFee", is("34.80")))
                .andExpect(jsonPath("$.reworkSettlements[0].settlementNo", is("RWS-2026-001")))
                .andExpect(jsonPath("$.reworkSettlements[0].reworkNo", is("RW-001")))
                .andExpect(jsonPath("$.reworkSettlements[0].processingFee", is("34.80")));

        mockMvc.perform(get("/api/production-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tasks[0].processReports[0].processReworks[0].reworkNo", is("RW-001")))
                .andExpect(jsonPath("$.tasks[0].processReports[0].processReworks[0].settlementStatus", is("SETTLED")));

        approvePendingUser(adminToken, "13800138245", "仓管返工核销", List.of("WAREHOUSE"), List.of("WH-FG"));
        LoginResponse warehouseLogin = loginWithPassword("13800138245", "Pass@1234");

        mockMvc.perform(post("/api/production-tasks/PT-001/quality-checks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "warehouseCode": "WH-FG",
                                  "receivedQty": 126,
                                  "passedQty": 126,
                                  "failedQty": 0
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.inspectionNo", is("QC-001")));

        mockMvc.perform(post("/api/quality-checks/QC-001/inbounds")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "batchNo": "REC-LOT-02",
                                  "unitCost": 21.5
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/delivery-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.reworkInProgressLots", is(0)))
                .andExpect(jsonPath("$.summary.reworkPendingSettlementLots", is(0)))
                .andExpect(jsonPath("$.summary.reworkSettledLots", is(1)))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].pendingReworkQty", hasItem("0.00")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].availableQty", hasItem("126.00")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].deliveryLockReason", hasItem("NONE")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].pendingReworkNo", hasItem("RW-001")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].pendingReworkSettlementStatus", hasItem("SETTLED")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].pendingReworkReturnedAt", hasItem("2026-06-20T10:00:00")));
    }

    @Test
    void should_show_settled_rework_status_in_dyeing_return_reconciliation_outputs() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138293", "业务员返工打印核销", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138294", "跟单员返工打印核销", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138295", "理单员返工打印核销", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138296", "老板返工打印核销", List.of("BOSS"), List.of());
        approvePendingUser(adminToken, "13800138297", "财务返工打印核销", List.of("FINANCE"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138293", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138295", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138294", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800138296", "Pass@1234");
        LoginResponse financeLogin = loginWithPassword("13800138297", "Pass@1234");

        prepareSingleTaskForReworkScenario(
                salesLogin.accessToken(),
                clerkLogin.accessToken(),
                merchLogin.accessToken(),
                bossLogin.accessToken(),
                "SO-DYE-REWORK-PRINT-SETTLED-001",
                "CUST-DYE-REWORK-PRINT-SETTLED",
                "业务员返工打印核销",
                "理单员返工打印核销",
                "跟单员返工打印核销",
                "已核销返工打印口径");

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 8,
                                  "note": "门幅偏差，返工处理"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reworkNo", is("RW-001")));

        mockMvc.perform(put("/api/production-tasks/PT-001/process-reworks/RW-001/return")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("RETURNED")));

        mockMvc.perform(post("/api/finance/rework-settlements")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "settlementNo": "RWS-PRINT-001",
                                  "reworkNo": "RW-001",
                                  "settlementDate": "2026-06-18",
                                  "note": "返工打印已核销"
                                }
                                """))
                .andExpect(status().isCreated());

        MvcResult workbookResult = mockMvc.perform(get("/api/production-tasks/PT-001/dyeing-return-reconciliation-workbook")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andReturn();

        try (var workbook = WorkbookFactory.create(new ByteArrayInputStream(workbookResult.getResponse().getContentAsByteArray()))) {
            Sheet sheet = workbook.getSheetAt(0);
            org.junit.jupiter.api.Assertions.assertEquals("RW-001/已核销/8.00/门幅偏差，返工处理", sheet.getRow(5).getCell(12).getStringCellValue());
        }

        mockMvc.perform(get("/api/production-tasks/PT-001/dyeing-return-reconciliation-print")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("RW-001/已核销/8.00/门幅偏差，返工处理")));
    }

    @Test
    void should_keep_unsettled_rework_hold_after_partially_settling_same_process_report() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138246", "业务员返工部分核销", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138247", "跟单员返工部分核销", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138248", "理单员返工部分核销", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138249", "老板返工部分核销", List.of("BOSS"), List.of());
        approvePendingUser(adminToken, "13800138250", "财务返工部分核销", List.of("FINANCE"), List.of());
        approvePendingUser(adminToken, "13800138251", "仓管返工部分核销", List.of("WAREHOUSE"), List.of("WH-FG"));

        LoginResponse salesLogin = loginWithPassword("13800138246", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138248", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138247", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800138249", "Pass@1234");
        LoginResponse financeLogin = loginWithPassword("13800138250", "Pass@1234");
        LoginResponse warehouseLogin = loginWithPassword("13800138251", "Pass@1234");

        prepareSingleTaskForReworkScenario(
                salesLogin.accessToken(),
                clerkLogin.accessToken(),
                merchLogin.accessToken(),
                bossLogin.accessToken(),
                "SO-DYE-REWORK-PARTIAL-SETTLEMENT-001",
                "CUST-DYE-REWORK-PARTIAL-SETTLEMENT",
                "业务员返工部分核销",
                "理单员返工部分核销",
                "跟单员返工部分核销",
                "同工序存在两条返工，仅核销其中一条");

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 10,
                                  "note": "第一条返工已回厂"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reworkNo", is("RW-001")));

        mockMvc.perform(put("/api/production-tasks/PT-001/process-reworks/RW-001/return")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("RETURNED")));

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 8,
                                  "note": "第二条返工已回厂"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reworkNo", is("RW-002")));

        mockMvc.perform(put("/api/production-tasks/PT-001/process-reworks/RW-002/return")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("RETURNED")));

        mockMvc.perform(post("/api/production-tasks/PT-001/quality-checks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "warehouseCode": "WH-FG",
                                  "receivedQty": 126,
                                  "passedQty": 126,
                                  "failedQty": 0
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.inspectionNo", is("QC-001")));

        mockMvc.perform(post("/api/quality-checks/QC-001/inbounds")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "batchNo": "REC-LOT-02",
                                  "unitCost": 21.5
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/rework-settlements")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "settlementNo": "RWS-2026-003",
                                  "reworkNo": "RW-001",
                                  "settlementDate": "2026-06-18",
                                  "note": "第一条返工核销"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.settlementNo", is("RWS-2026-003")))
                .andExpect(jsonPath("$.reworkNo", is("RW-001")));

        mockMvc.perform(get("/api/delivery-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].pendingReworkQty", hasItem("8.00")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].availableQty", hasItem("118.00")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].deliveryLockReason", hasItem("PENDING_RECONCILIATION_AFTER_REWORK")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].pendingReworkNo", hasItem("RW-002")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].pendingReworkSettlementStatus", hasItem("PENDING")));
    }

    @Test
    void should_reject_rework_settlement_when_rework_not_returned() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138245", "业务员返工未回厂核销", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138246", "跟单员返工未回厂核销", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138247", "理单员返工未回厂核销", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138248", "老板返工未回厂核销", List.of("BOSS"), List.of());
        approvePendingUser(adminToken, "13800138249", "财务返工未回厂核销", List.of("FINANCE"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138245", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138247", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138246", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800138248", "Pass@1234");
        LoginResponse financeLogin = loginWithPassword("13800138249", "Pass@1234");

        prepareSingleTaskForReworkScenario(
                salesLogin.accessToken(),
                clerkLogin.accessToken(),
                merchLogin.accessToken(),
                bossLogin.accessToken(),
                "SO-DYE-REWORK-SETTLEMENT-002",
                "CUST-DYE-REWORK-SETTLEMENT-002",
                "业务员返工未回厂核销",
                "理单员返工未回厂核销",
                "跟单员返工未回厂核销",
                "返工未回厂不得核销");

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 10,
                                  "note": "返工处理中，尚未回厂"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reworkNo", is("RW-001")))
                .andExpect(jsonPath("$.status", is("IN_PROGRESS")));

        mockMvc.perform(post("/api/finance/rework-settlements")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "settlementNo": "RWS-2026-002",
                                  "reworkNo": "RW-001",
                                  "settlementDate": "2026-06-18",
                                  "note": "返工未回厂尝试核销"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("INVALID_REQUEST")))
                .andExpect(jsonPath("$.message", is("返工记录尚未回厂，不能进行财务核销: RW-001")));
    }

    @Test
    void should_reject_duplicate_rework_settlement_no() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138250", "业务员返工重复核销单号", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138251", "跟单员返工重复核销单号", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138252", "理单员返工重复核销单号", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138253", "老板返工重复核销单号", List.of("BOSS"), List.of());
        approvePendingUser(adminToken, "13800138254", "财务返工重复核销单号", List.of("FINANCE"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138250", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138252", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138251", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800138253", "Pass@1234");
        LoginResponse financeLogin = loginWithPassword("13800138254", "Pass@1234");

        prepareSingleTaskForReworkScenario(
                salesLogin.accessToken(),
                clerkLogin.accessToken(),
                merchLogin.accessToken(),
                bossLogin.accessToken(),
                "SO-DYE-REWORK-SETTLEMENT-003",
                "CUST-DYE-REWORK-SETTLEMENT-003",
                "业务员返工重复核销单号",
                "理单员返工重复核销单号",
                "跟单员返工重复核销单号",
                "返工核销单号不可重复");

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 10,
                                  "note": "第一条返工已回厂"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reworkNo", is("RW-001")));

        mockMvc.perform(put("/api/production-tasks/PT-001/process-reworks/RW-001/return")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("RETURNED")));

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 8,
                                  "note": "第二条返工已回厂"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reworkNo", is("RW-002")));

        mockMvc.perform(put("/api/production-tasks/PT-001/process-reworks/RW-002/return")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("RETURNED")));

        mockMvc.perform(post("/api/finance/rework-settlements")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "settlementNo": "RWS-2026-003",
                                  "reworkNo": "RW-001",
                                  "settlementDate": "2026-06-18",
                                  "note": "第一条返工核销"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.settlementNo", is("RWS-2026-003")))
                .andExpect(jsonPath("$.reworkNo", is("RW-001")));

        mockMvc.perform(post("/api/finance/rework-settlements")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "settlementNo": "RWS-2026-003",
                                  "reworkNo": "RW-002",
                                  "settlementDate": "2026-06-18",
                                  "note": "第二条返工误用同一核销单号"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("INVALID_REQUEST")))
                .andExpect(jsonPath("$.message", is("返工核销单号已存在: RWS-2026-003")));
    }

    @Test
    void should_reject_rework_settlement_without_finance_rework_permission() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138268", "业务员返工权限校验", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138269", "跟单员返工权限校验", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138270", "理单员返工权限校验", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138271", "老板返工权限校验", List.of("BOSS"), List.of());
        approvePendingUser(adminToken, "13800138272", "财务返工权限校验", List.of("FINANCE"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138268", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138270", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138269", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800138271", "Pass@1234");
        LoginResponse financeLogin = loginWithPassword("13800138272", "Pass@1234");

        prepareSingleTaskForReworkScenario(
                salesLogin.accessToken(),
                clerkLogin.accessToken(),
                merchLogin.accessToken(),
                bossLogin.accessToken(),
                "SO-DYE-REWORK-PERMISSION-001",
                "CUST-DYE-REWORK-PERMISSION",
                "业务员返工权限校验",
                "理单员返工权限校验",
                "跟单员返工权限校验",
                "返工核销权限校验");

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 12,
                                  "note": "返工核销权限校验"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reworkNo", is("RW-001")));

        mockMvc.perform(put("/api/production-tasks/PT-001/process-reworks/RW-001/return")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("RETURNED")));

        mockMvc.perform(post("/api/finance/rework-settlements")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {
                                  "settlementNo": "RWS-2026-004",
                                  "reworkNo": "RW-001",
                                  "settlementDate": "2026-06-18",
                                  "note": "老板无返工核销权限"
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code", is("PERMISSION_DENIED")))
                .andExpect(jsonPath("$.message", is("没有访问该资源的权限")));

        mockMvc.perform(post("/api/finance/rework-settlements")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "settlementNo": "RWS-2026-004",
                                  "reworkNo": "RW-001",
                                  "settlementDate": "2026-06-18",
                                  "note": "财务有返工核销权限"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.settlementNo", is("RWS-2026-004")));
    }

    @Test
    void should_auto_generate_rework_settlement_no_when_not_provided() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138278", "业务员返工自动编号", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138279", "跟单员返工自动编号", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138280", "理单员返工自动编号", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138281", "老板返工自动编号", List.of("BOSS"), List.of());
        approvePendingUser(adminToken, "13800138282", "财务返工自动编号", List.of("FINANCE"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138278", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138280", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138279", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800138281", "Pass@1234");
        LoginResponse financeLogin = loginWithPassword("13800138282", "Pass@1234");

        prepareSingleTaskForReworkScenario(
                salesLogin.accessToken(),
                clerkLogin.accessToken(),
                merchLogin.accessToken(),
                bossLogin.accessToken(),
                "SO-DYE-REWORK-AUTO-NO-001",
                "CUST-DYE-REWORK-AUTO-NO",
                "业务员返工自动编号",
                "理单员返工自动编号",
                "跟单员返工自动编号",
                "返工核销自动编号");

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 12,
                                  "note": "返工核销自动编号"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reworkNo", is("RW-001")));

        mockMvc.perform(put("/api/production-tasks/PT-001/process-reworks/RW-001/return")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("RETURNED")));

        mockMvc.perform(post("/api/finance/rework-settlements")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkNo": "RW-001",
                                  "settlementDate": "2026-06-18",
                                  "note": "留空单号自动生成"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.settlementNo", is("RWS-001")))
                .andExpect(jsonPath("$.reworkNo", is("RW-001")));
    }

    @Test
    void should_exclude_cross_period_settled_rework_from_pending_summary() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138263", "业务员跨期返工核销", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138264", "跟单员跨期返工核销", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138265", "理单员跨期返工核销", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138266", "老板跨期返工核销", List.of("BOSS"), List.of());
        approvePendingUser(adminToken, "13800138267", "财务跨期返工核销", List.of("FINANCE"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138263", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138265", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138264", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800138266", "Pass@1234");
        LoginResponse financeLogin = loginWithPassword("13800138267", "Pass@1234");

        prepareSingleTaskForReworkScenario(
                salesLogin.accessToken(),
                clerkLogin.accessToken(),
                merchLogin.accessToken(),
                bossLogin.accessToken(),
                "SO-DYE-REWORK-CROSS-PERIOD-001",
                "CUST-DYE-REWORK-CROSS-PERIOD",
                "业务员跨期返工核销",
                "理单员跨期返工核销",
                "跟单员跨期返工核销",
                "跨期返工核销口径");

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 12,
                                  "note": "2026 发起返工"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reworkNo", is("RW-001")));

        mockMvc.perform(put("/api/production-tasks/PT-001/process-reworks/RW-001/return")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("RETURNED")));

        mockMvc.perform(post("/api/finance/rework-settlements")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "settlementNo": "RWS-2027-001",
                                  "reworkNo": "RW-001",
                                  "settlementDate": "2027-01-08",
                                  "note": "2027 核销 2026 返工"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.pendingReworkCount", is(0)))
                .andExpect(jsonPath("$.summary.pendingReworkProcessingFee", is("0.00")));

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2027")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.settledReworkCount", is(1)))
                .andExpect(jsonPath("$.summary.settledReworkProcessingFee", is("34.80")));
    }

    @Test
    void should_return_pending_rework_candidates_on_finance_workbench() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138273", "业务员返工候选列表", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138274", "跟单员返工候选列表", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138275", "理单员返工候选列表", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138276", "老板返工候选列表", List.of("BOSS"), List.of());
        approvePendingUser(adminToken, "13800138277", "财务返工候选列表", List.of("FINANCE"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138273", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138275", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138274", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800138276", "Pass@1234");
        LoginResponse financeLogin = loginWithPassword("13800138277", "Pass@1234");

        prepareSingleTaskForReworkScenario(
                salesLogin.accessToken(),
                clerkLogin.accessToken(),
                merchLogin.accessToken(),
                bossLogin.accessToken(),
                "SO-DYE-REWORK-CANDIDATE-001",
                "CUST-DYE-REWORK-CANDIDATE",
                "业务员返工候选列表",
                "理单员返工候选列表",
                "跟单员返工候选列表",
                "返工核销候选列表");

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 12,
                                  "note": "待核销候选返工"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reworkNo", is("RW-001")));

        mockMvc.perform(put("/api/production-tasks/PT-001/process-reworks/RW-001/return")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("RETURNED")));

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pendingReworkCandidates[0].reworkNo", is("RW-001")))
                .andExpect(jsonPath("$.pendingReworkCandidates[0].taskNo", is("PT-001")))
                .andExpect(jsonPath("$.pendingReworkCandidates[0].reportNo", is("PR-001")))
                .andExpect(jsonPath("$.pendingReworkCandidates[0].processType", is("DYEING")))
                .andExpect(jsonPath("$.pendingReworkCandidates[0].outsourceFactory", is("绍兴染整厂")))
                .andExpect(jsonPath("$.pendingReworkCandidates[0].batchNo", is("REC-LOT-02")))
                .andExpect(jsonPath("$.pendingReworkCandidates[0].reworkQty", is("12.00")))
                .andExpect(jsonPath("$.pendingReworkCandidates[0].processingFee", is("34.80")));
    }

    @Test
    void should_return_process_rework_and_require_reconciliation_after_rework() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138219", "业务员返工回厂", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138220", "跟单员返工回厂", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138225", "理单员返工回厂", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138221", "老板返工回厂", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138219", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138225", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138220", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138221", "Pass@1234");

        prepareSingleTaskForReworkScenario(
                salesLogin.accessToken(),
                clerkLogin.accessToken(),
                merchLogin.accessToken(),
                issuerLogin.accessToken(),
                "SO-DYE-REWORK-RETURN-001",
                "CUST-DYE-REWORK-RETURN",
                "业务员返工回厂",
                "理单员返工回厂",
                "跟单员返工回厂",
                "返工回厂待重对账");

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 8,
                                  "note": "门幅偏差，返工处理"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/api/production-tasks/PT-001/process-reworks/RW-001/return")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reworkNo", is("RW-001")))
                .andExpect(jsonPath("$.status", is("RETURNED")));

        mockMvc.perform(get("/api/production-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tasks[0].processReports[0].reconciliationStatus", is("PENDING_RECONCILIATION_AFTER_REWORK")))
                .andExpect(jsonPath("$.tasks[0].processReports[0].reconcilableOutputQty", is("126.00")))
                .andExpect(jsonPath("$.tasks[0].processReports[0].pendingReworkQty", is("0.00")))
                .andExpect(jsonPath("$.tasks[0].processReports[0].processReworks[0].status", is("RETURNED")))
                .andExpect(jsonPath("$.tasks[0].processReports[0].processReworks[0].settlementStatus", is("PENDING")));

        MvcResult exportResult = mockMvc.perform(get("/api/production-tasks/PT-001/dyeing-return-reconciliation-workbook")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andReturn();

        try (var workbook = WorkbookFactory.create(
                new ByteArrayInputStream(exportResult.getResponse().getContentAsByteArray()))) {
            Sheet sheet = workbook.getSheetAt(0);
            org.junit.jupiter.api.Assertions.assertEquals("REC-LOT-02", sheet.getRow(5).getCell(3).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals(126.00, sheet.getRow(5).getCell(6).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals(0.00, sheet.getRow(5).getCell(7).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals(8.00, sheet.getRow(5).getCell(8).getNumericCellValue(), 0.001);
            org.junit.jupiter.api.Assertions.assertEquals("待重对账", sheet.getRow(5).getCell(11).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("RW-001/已回厂/8.00/门幅偏差，返工处理", sheet.getRow(5).getCell(12).getStringCellValue());
        }

        mockMvc.perform(get("/api/production-tasks/PT-001/dyeing-return-reconciliation-print")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("缸号")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("REC-LOT-02")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("待重对账")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("RW-001/已回厂/8.00/门幅偏差，返工处理")));

        mockMvc.perform(put("/api/production-tasks/PT-001/process-reports/PR-001/reconciliation-status")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reconciliationStatus": "RECONCILED"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reconciliationStatus", is("RECONCILED")));
    }

    @Test
    void should_keep_delivery_batch_occupied_until_rework_reconciliation_is_closed() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138283", "业务员返工占用延续", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138284", "跟单员返工占用延续", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138285", "理单员返工占用延续", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138286", "老板返工占用延续", List.of("BOSS"), List.of());
        approvePendingUser(adminToken, "13800138287", "仓管返工占用延续", List.of("WAREHOUSE"), List.of("WH-FG"));

        LoginResponse salesLogin = loginWithPassword("13800138283", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138284", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138285", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800138286", "Pass@1234");
        LoginResponse warehouseLogin = loginWithPassword("13800138287", "Pass@1234");

        prepareSingleTaskForReworkScenario(
                salesLogin.accessToken(),
                clerkLogin.accessToken(),
                merchLogin.accessToken(),
                bossLogin.accessToken(),
                "SO-DYE-REWORK-HOLD-001",
                "CUST-DYE-REWORK-HOLD",
                "业务员返工占用延续",
                "理单员返工占用延续",
                "跟单员返工占用延续",
                "返工回厂后仍占用可发数量");

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 8,
                                  "note": "返工回厂后待重对账"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reworkNo", is("RW-001")));

        mockMvc.perform(put("/api/production-tasks/PT-001/process-reworks/RW-001/return")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("RETURNED")));

        mockMvc.perform(post("/api/production-tasks/PT-001/quality-checks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "warehouseCode": "WH-FG",
                                  "receivedQty": 126,
                                  "passedQty": 126,
                                  "failedQty": 0
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.inspectionNo", is("QC-001")));

        mockMvc.perform(post("/api/quality-checks/QC-001/inbounds")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "batchNo": "REC-LOT-02",
                                  "unitCost": 21.5
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/delivery-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.reworkInProgressLots", is(0)))
                .andExpect(jsonPath("$.summary.reworkPendingSettlementLots", is(1)))
                .andExpect(jsonPath("$.summary.reworkSettledLots", is(0)))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].pendingReworkQty", hasItem("8.00")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].availableQty", hasItem("118.00")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].deliveryLockReason", hasItem("PENDING_RECONCILIATION_AFTER_REWORK")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].pendingReworkNo", hasItem("RW-001")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].pendingReworkSettlementStatus", hasItem("PENDING")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].processType", hasItem("DYEING")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].outsourceFactory", hasItem("染厂A")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].pendingReworkReturnedAt", hasItem("2026-06-20T10:00:00")));
    }

    @Test
    void should_release_delivery_batch_after_rework_reconciliation_is_closed() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138288", "业务员返工占用释放", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138289", "跟单员返工占用释放", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138290", "理单员返工占用释放", List.of("CLERK"), List.of());
        approvePendingUser(adminToken, "13800138291", "老板返工占用释放", List.of("BOSS"), List.of());
        approvePendingUser(adminToken, "13800138292", "仓管返工占用释放", List.of("WAREHOUSE"), List.of("WH-FG"));

        LoginResponse salesLogin = loginWithPassword("13800138288", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138289", "Pass@1234");
        LoginResponse clerkLogin = loginWithPassword("13800138290", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800138291", "Pass@1234");
        LoginResponse warehouseLogin = loginWithPassword("13800138292", "Pass@1234");

        prepareSingleTaskForReworkScenario(
                salesLogin.accessToken(),
                clerkLogin.accessToken(),
                merchLogin.accessToken(),
                bossLogin.accessToken(),
                "SO-DYE-REWORK-RELEASE-001",
                "CUST-DYE-REWORK-RELEASE",
                "业务员返工占用释放",
                "理单员返工占用释放",
                "跟单员返工占用释放",
                "返工重对账完成后释放可发数量");

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 8,
                                  "note": "返工回厂后待重对账"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reworkNo", is("RW-001")));

        mockMvc.perform(put("/api/production-tasks/PT-001/process-reworks/RW-001/return")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("RETURNED")));

        mockMvc.perform(post("/api/production-tasks/PT-001/quality-checks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "warehouseCode": "WH-FG",
                                  "receivedQty": 126,
                                  "passedQty": 126,
                                  "failedQty": 0
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.inspectionNo", is("QC-001")));

        mockMvc.perform(post("/api/quality-checks/QC-001/inbounds")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "batchNo": "REC-LOT-02",
                                  "unitCost": 21.5
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/api/production-tasks/PT-001/process-reports/PR-001/reconciliation-status")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reconciliationStatus": "RECONCILED"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reconciliationStatus", is("RECONCILED")));

        mockMvc.perform(get("/api/delivery-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clerkLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].pendingReworkQty", hasItem("0.00")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].availableQty", hasItem("126.00")))
                .andExpect(jsonPath("$.availableBatchLots[?(@.batchNo=='REC-LOT-02')].deliveryLockReason", hasItem("NONE")));
    }

    @Test
    void should_receive_inbound_and_show_inventory_workbench() throws Exception {
        String expectedInboundDate = LocalDate.now().toString();
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138063", "业务员仓库", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138064", "跟单员仓库", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138065", "仓管仓库", List.of("WAREHOUSE"), List.of("WH-FG"));
        approvePendingUser(adminToken, "13800138066", "老板仓库", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138063", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138064", "Pass@1234");
        LoginResponse warehouseLogin = loginWithPassword("13800138065", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138066", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-INVENTORY-001",
                                  "customerCode": "CUST-INVENTORY",
                                  "salesperson": "业务员仓库",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-INVENTORY-001",
                                      "orderedQty": 100,
                                      "unitPrice": 45
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-INVENTORY-001", "理单已完成，等待老板下达");

        mockMvc.perform(post("/api/sales-orders/SO-INVENTORY-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-INVENTORY-001",
                                  "embryoDetailNo": "EMB-INVENTORY-001",
                                  "merchandiser": "跟单员仓库",
                                  "note": "老板仓库正式下达"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks", hasSize(1)))
                .andExpect(jsonPath("$.tasks[0].taskNo", is("PT-001")));

        mockMvc.perform(get("/api/inventory-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.pendingTasks", is(0)))
                .andExpect(jsonPath("$.pendingTasks", hasSize(0)));

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "嘉兴染厂",
                                  "batchNo": "INV-PENDING-001",
                                  "inputQty": 108,
                                  "outputQty": 100,
                                  "processingFee": 320,
                                  "note": "染色完成待回厂"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/inventory-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.pendingTasks", is(1)))
                .andExpect(jsonPath("$.summary.totalReceivedQty", is("0.00")))
                .andExpect(jsonPath("$.summary.totalPassedQty", is("0.00")))
                .andExpect(jsonPath("$.summary.totalFailedQty", is("0.00")))
                .andExpect(jsonPath("$.summary.totalAvailableQty", is("0.00")))
                .andExpect(jsonPath("$.pendingTasks", hasSize(1)))
                .andExpect(jsonPath("$.pendingQualityChecks", hasSize(0)))
                .andExpect(jsonPath("$.pendingTasks[0].taskNo", is("PT-001")))
                .andExpect(jsonPath("$.pendingTasks[0].salesOrderNo", is("SO-INVENTORY-001")))
                .andExpect(jsonPath("$.pendingTasks[0].status", is("IN_PROGRESS")))
                .andExpect(jsonPath("$.pendingTasks[0].reportedOutputQty", is("100.00")))
                .andExpect(jsonPath("$.inbounds", hasSize(0)));

        mockMvc.perform(post("/api/production-tasks/PT-001/inbounds")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "warehouseCode": "WH-FG",
                                  "batchNo": "BATCH-INVENTORY-001",
                                  "receivedQty": 60,
                                  "passedQty": 55,
                                  "failedQty": 5,
                                  "unitCost": 24
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.inboundNo", is("IN-001")));

        mockMvc.perform(get("/api/inventory-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.pendingTasks", is(0)))
                .andExpect(jsonPath("$.summary.totalReceivedQty", is("60.00")))
                .andExpect(jsonPath("$.summary.totalPassedQty", is("55.00")))
                .andExpect(jsonPath("$.summary.totalFailedQty", is("5.00")))
                .andExpect(jsonPath("$.summary.totalAvailableQty", is("55.00")))
                .andExpect(jsonPath("$.pendingTasks", hasSize(0)))
                .andExpect(jsonPath("$.pendingQualityChecks", hasSize(0)))
                .andExpect(jsonPath("$.inbounds", hasSize(1)))
                .andExpect(jsonPath("$.inbounds[0].inboundNo", is("IN-001")))
                .andExpect(jsonPath("$.inbounds[0].qualityInspectionNo", is("QC-001")))
                .andExpect(jsonPath("$.inbounds[0].taskNo", is("PT-001")))
                .andExpect(jsonPath("$.inbounds[0].batchNo", is("BATCH-INVENTORY-001")))
                .andExpect(jsonPath("$.inbounds[0].warehouseCode", is("WH-FG")))
                .andExpect(jsonPath("$.inbounds[0].itemCode", is("SKU-INVENTORY-001")))
                .andExpect(jsonPath("$.inbounds[0].receivedQty", is("60.00")))
                .andExpect(jsonPath("$.inbounds[0].passedQty", is("55.00")))
                .andExpect(jsonPath("$.inbounds[0].failedQty", is("5.00")))
                .andExpect(jsonPath("$.inbounds[0].availableQty", is("55.00")))
                .andExpect(jsonPath("$.inbounds[0].inboundDate", is(expectedInboundDate)));
    }

    @Test
    void should_page_inventory_inbounds() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800996001", "业务员入库分页", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800996002", "跟单员入库分页", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800996003", "仓管入库分页", List.of("WAREHOUSE"), List.of("WH-FG"));
        approvePendingUser(adminToken, "13800996004", "老板入库分页", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800996001", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800996002", "Pass@1234");
        LoginResponse warehouseLogin = loginWithPassword("13800996003", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800996004", "Pass@1234");

        createSalesOrderForPaging(salesLogin.accessToken(), "SO-INBOUND-PAGE-001", "入库分页客户A", "业务员入库分页");
        createSalesOrderForPaging(salesLogin.accessToken(), "SO-INBOUND-PAGE-002", "入库分页客户B", "业务员入库分页");

        confirmPlanning(adminToken, "SO-INBOUND-PAGE-001", "入库分页理单一");
        confirmPlanning(adminToken, "SO-INBOUND-PAGE-002", "入库分页理单二");

        mockMvc.perform(post("/api/sales-orders/SO-INBOUND-PAGE-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-INBOUND-PAGE-001",
                                  "embryoDetailNo": "EMB-INBOUND-PAGE-001",
                                  "merchandiser": "跟单员入库分页",
                                  "note": "正式入库分页下达一"
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/sales-orders/SO-INBOUND-PAGE-002/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-INBOUND-PAGE-002",
                                  "embryoDetailNo": "EMB-INBOUND-PAGE-002",
                                  "merchandiser": "跟单员入库分页",
                                  "note": "正式入库分页下达二"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "嘉兴染厂",
                                  "batchNo": "INBOUND-LOT-001",
                                  "inputQty": 108,
                                  "outputQty": 100,
                                  "processingFee": 320,
                                  "note": "入库分页回厂一"
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/production-tasks/PT-002/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "绍兴染厂",
                                  "batchNo": "INBOUND-LOT-002",
                                  "inputQty": 86,
                                  "outputQty": 80,
                                  "processingFee": 260,
                                  "note": "入库分页回厂二"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/PT-001/quality-checks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "warehouseCode": "WH-FG",
                                  "receivedQty": 60,
                                  "passedQty": 55,
                                  "failedQty": 5
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/production-tasks/PT-002/quality-checks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "warehouseCode": "WH-FG",
                                  "receivedQty": 50,
                                  "passedQty": 48,
                                  "failedQty": 2
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/quality-checks/QC-001/inbounds")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "batchNo": "BATCH-INBOUND-001",
                                  "unitCost": 24
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/quality-checks/QC-002/inbounds")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "batchNo": "BATCH-INBOUND-002",
                                  "unitCost": 26
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/inventory/inbounds/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page", is(1)))
                .andExpect(jsonPath("$.size", is(1)))
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].inboundNo", is("IN-002")))
                .andExpect(jsonPath("$.items[0].batchNo", is("BATCH-INBOUND-002")))
                .andExpect(jsonPath("$.items[0].availableQty", is("48.00")));
    }

    @Test
    void should_page_inventory_quality_checks() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800998001", "业务员质检分页", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800998002", "跟单员质检分页", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800998003", "仓管质检分页", List.of("WAREHOUSE"), List.of("WH-FG"));
        approvePendingUser(adminToken, "13800998004", "老板质检分页", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800998001", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800998002", "Pass@1234");
        LoginResponse warehouseLogin = loginWithPassword("13800998003", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800998004", "Pass@1234");

        createSalesOrderForPaging(salesLogin.accessToken(), "SO-QC-PAGE-001", "质检分页客户A", "业务员质检分页");
        createSalesOrderForPaging(salesLogin.accessToken(), "SO-QC-PAGE-002", "质检分页客户B", "业务员质检分页");

        confirmPlanning(adminToken, "SO-QC-PAGE-001", "质检分页理单一");
        confirmPlanning(adminToken, "SO-QC-PAGE-002", "质检分页理单二");

        mockMvc.perform(post("/api/sales-orders/SO-QC-PAGE-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-QC-PAGE-001",
                                  "embryoDetailNo": "EMB-QC-PAGE-001",
                                  "merchandiser": "跟单员质检分页",
                                  "note": "待入库质检分页下达一"
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/sales-orders/SO-QC-PAGE-002/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-QC-PAGE-002",
                                  "embryoDetailNo": "EMB-QC-PAGE-002",
                                  "merchandiser": "跟单员质检分页",
                                  "note": "待入库质检分页下达二"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "嘉兴染厂",
                                  "batchNo": "QC-LOT-001",
                                  "inputQty": 108,
                                  "outputQty": 100,
                                  "processingFee": 320,
                                  "note": "质检分页回厂一"
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/production-tasks/PT-002/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "绍兴染厂",
                                  "batchNo": "QC-LOT-002",
                                  "inputQty": 86,
                                  "outputQty": 80,
                                  "processingFee": 260,
                                  "note": "质检分页回厂二"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/PT-001/quality-checks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "warehouseCode": "WH-FG",
                                  "receivedQty": 60,
                                  "passedQty": 55,
                                  "failedQty": 5
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/production-tasks/PT-002/quality-checks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "warehouseCode": "WH-FG",
                                  "receivedQty": 50,
                                  "passedQty": 48,
                                  "failedQty": 2
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/inventory/quality-checks/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page", is(1)))
                .andExpect(jsonPath("$.size", is(1)))
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].inspectionNo", is("QC-002")))
                .andExpect(jsonPath("$.items[0].taskNo", is("PT-002")))
                .andExpect(jsonPath("$.items[0].passedQty", is("48.00")));
    }

    @Test
    void should_page_inventory_pending_tasks() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800999001", "业务员待收货分页", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800999002", "跟单员待收货分页", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800999003", "仓管待收货分页", List.of("WAREHOUSE"), List.of("WH-FG"));
        approvePendingUser(adminToken, "13800999004", "老板待收货分页", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800999001", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800999002", "Pass@1234");
        LoginResponse warehouseLogin = loginWithPassword("13800999003", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800999004", "Pass@1234");

        createSalesOrderForPaging(salesLogin.accessToken(), "SO-PENDING-TASK-001", "待收货分页客户A", "业务员待收货分页");
        createSalesOrderForPaging(salesLogin.accessToken(), "SO-PENDING-TASK-002", "待收货分页客户B", "业务员待收货分页");

        confirmPlanning(adminToken, "SO-PENDING-TASK-001", "待收货分页理单一");
        confirmPlanning(adminToken, "SO-PENDING-TASK-002", "待收货分页理单二");

        mockMvc.perform(post("/api/sales-orders/SO-PENDING-TASK-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-PENDING-TASK-001",
                                  "embryoDetailNo": "EMB-PENDING-TASK-001",
                                  "merchandiser": "跟单员待收货分页",
                                  "note": "待收货分页下达一"
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/sales-orders/SO-PENDING-TASK-002/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-PENDING-TASK-002",
                                  "embryoDetailNo": "EMB-PENDING-TASK-002",
                                  "merchandiser": "跟单员待收货分页",
                                  "note": "待收货分页下达二"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "嘉兴染厂",
                                  "batchNo": "PENDING-TASK-LOT-001",
                                  "inputQty": 108,
                                  "outputQty": 100,
                                  "processingFee": 320,
                                  "note": "待收货分页上报一"
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/production-tasks/PT-002/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "绍兴染厂",
                                  "batchNo": "PENDING-TASK-LOT-002",
                                  "inputQty": 86,
                                  "outputQty": 80,
                                  "processingFee": 260,
                                  "note": "待收货分页上报二"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/inventory/pending-tasks/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page", is(1)))
                .andExpect(jsonPath("$.size", is(1)))
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].taskNo", is("PT-002")))
                .andExpect(jsonPath("$.items[0].salesOrderNo", is("SO-PENDING-TASK-002")))
                .andExpect(jsonPath("$.items[0].reportedOutputQty", is("80.00")));
    }

    @Test
    void should_page_production_tasks() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800997001", "业务员生产分页", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800997002", "跟单员生产分页", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800997003", "老板生产分页", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800997001", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800997002", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800997003", "Pass@1234");

        createSalesOrderForPaging(salesLogin.accessToken(), "SO-PROD-PAGE-001", "生产分页客户A", "业务员生产分页");
        createSalesOrderForPaging(salesLogin.accessToken(), "SO-PROD-PAGE-002", "生产分页客户B", "业务员生产分页");

        confirmPlanning(adminToken, "SO-PROD-PAGE-001", "生产分页理单一");
        confirmPlanning(adminToken, "SO-PROD-PAGE-002", "生产分页理单二");

        mockMvc.perform(post("/api/sales-orders/SO-PROD-PAGE-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-PROD-PAGE-001",
                                  "embryoDetailNo": "EMB-PROD-PAGE-001",
                                  "merchandiser": "跟单员生产分页",
                                  "note": "生产任务分页下达一"
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/sales-orders/SO-PROD-PAGE-002/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.05,
                                  "instructionSheetNo": "INS-PROD-PAGE-002",
                                  "embryoDetailNo": "EMB-PROD-PAGE-002",
                                  "merchandiser": "跟单员生产分页",
                                  "note": "生产任务分页下达二"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "嘉兴染厂",
                                  "batchNo": "PROD-LOT-001",
                                  "inputQty": 108,
                                  "outputQty": 100,
                                  "processingFee": 320,
                                  "note": "生产分页上报一"
                                }
                                """))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/production-tasks/PT-002/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "绍兴染厂",
                                  "batchNo": "PROD-LOT-002",
                                  "inputQty": 86,
                                  "outputQty": 80,
                                  "processingFee": 260,
                                  "note": "生产分页上报二"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/production-tasks/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page", is(1)))
                .andExpect(jsonPath("$.size", is(1)))
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.items[0].taskNo", is("PT-002")))
                .andExpect(jsonPath("$.items[0].salesOrderNo", is("SO-PROD-PAGE-002")))
                .andExpect(jsonPath("$.items[0].totalOutputQty", is("80.00")))
                .andExpect(jsonPath("$.items[0].totalProcessingFee", is("260.00")));
    }

    @Test
    void should_split_quality_check_and_inbound_into_two_steps() throws Exception {
        String expectedInboundDate = LocalDate.now().toString();
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138073", "业务员质检", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138074", "跟单员质检", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138075", "仓管质检", List.of("WAREHOUSE"), List.of("WH-FG"));
        approvePendingUser(adminToken, "13800138076", "老板质检", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138073", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138074", "Pass@1234");
        LoginResponse warehouseLogin = loginWithPassword("13800138075", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138076", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-QUALITY-001",
                                  "customerCode": "CUST-QUALITY",
                                  "salesperson": "业务员质检",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-QUALITY-001",
                                      "orderedQty": 100,
                                      "unitPrice": 45
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-QUALITY-001", "理单已完成，等待老板下达");

        mockMvc.perform(post("/api/sales-orders/SO-QUALITY-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-QUALITY-001",
                                  "embryoDetailNo": "EMB-QUALITY-001",
                                  "merchandiser": "跟单员质检",
                                  "note": "老板质检正式下达"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks", hasSize(1)))
                .andExpect(jsonPath("$.tasks[0].taskNo", is("PT-001")));

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "嘉兴染厂",
                                  "batchNo": "QUALITY-LOT-001",
                                  "inputQty": 108,
                                  "outputQty": 100,
                                  "processingFee": 320,
                                  "note": "染色完成待回厂"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/PT-001/quality-checks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "warehouseCode": "WH-FG",
                                  "receivedQty": 60,
                                  "passedQty": 55,
                                  "failedQty": 5
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.inspectionNo", is("QC-001")))
                .andExpect(jsonPath("$.status", is("PENDING_INBOUND")));

        mockMvc.perform(get("/api/inventory-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.pendingTasks", is(0)))
                .andExpect(jsonPath("$.summary.totalReceivedQty", is("0.00")))
                .andExpect(jsonPath("$.summary.totalPassedQty", is("0.00")))
                .andExpect(jsonPath("$.summary.totalFailedQty", is("0.00")))
                .andExpect(jsonPath("$.summary.totalAvailableQty", is("0.00")))
                .andExpect(jsonPath("$.pendingTasks", hasSize(0)))
                .andExpect(jsonPath("$.pendingQualityChecks", hasSize(1)))
                .andExpect(jsonPath("$.pendingQualityChecks[0].inspectionNo", is("QC-001")))
                .andExpect(jsonPath("$.pendingQualityChecks[0].taskNo", is("PT-001")))
                .andExpect(jsonPath("$.pendingQualityChecks[0].warehouseCode", is("WH-FG")))
                .andExpect(jsonPath("$.pendingQualityChecks[0].receivedQty", is("60.00")))
                .andExpect(jsonPath("$.pendingQualityChecks[0].passedQty", is("55.00")))
                .andExpect(jsonPath("$.pendingQualityChecks[0].failedQty", is("5.00")))
                .andExpect(jsonPath("$.pendingQualityChecks[0].inspectedBy", is("仓管质检")))
                .andExpect(jsonPath("$.inbounds", hasSize(0)));

        mockMvc.perform(post("/api/quality-checks/QC-001/inbounds")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "batchNo": "BATCH-QUALITY-001",
                                  "unitCost": 24
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.inboundNo", is("IN-001")))
                .andExpect(jsonPath("$.qualityInspectionNo", is("QC-001")));

        mockMvc.perform(get("/api/inventory-workbench")
                        .header(HttpHeaders.AUTHORIZATION, bearer(warehouseLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.pendingTasks", is(0)))
                .andExpect(jsonPath("$.summary.totalReceivedQty", is("60.00")))
                .andExpect(jsonPath("$.summary.totalPassedQty", is("55.00")))
                .andExpect(jsonPath("$.summary.totalFailedQty", is("5.00")))
                .andExpect(jsonPath("$.summary.totalAvailableQty", is("55.00")))
                .andExpect(jsonPath("$.pendingTasks", hasSize(0)))
                .andExpect(jsonPath("$.pendingQualityChecks", hasSize(0)))
                .andExpect(jsonPath("$.inbounds", hasSize(1)))
                .andExpect(jsonPath("$.inbounds[0].inboundNo", is("IN-001")))
                .andExpect(jsonPath("$.inbounds[0].qualityInspectionNo", is("QC-001")))
                .andExpect(jsonPath("$.inbounds[0].taskNo", is("PT-001")))
                .andExpect(jsonPath("$.inbounds[0].batchNo", is("BATCH-QUALITY-001")))
                .andExpect(jsonPath("$.inbounds[0].warehouseCode", is("WH-FG")))
                .andExpect(jsonPath("$.inbounds[0].itemCode", is("SKU-QUALITY-001")))
                .andExpect(jsonPath("$.inbounds[0].receivedQty", is("60.00")))
                .andExpect(jsonPath("$.inbounds[0].passedQty", is("55.00")))
                .andExpect(jsonPath("$.inbounds[0].failedQty", is("5.00")))
                .andExpect(jsonPath("$.inbounds[0].availableQty", is("55.00")))
                .andExpect(jsonPath("$.inbounds[0].inboundDate", is(expectedInboundDate)));
    }

    @Test
    void should_reject_invalid_finishing_sub_process_combinations() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138043", "业务员校验", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138044", "跟单员校验", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138045", "老板校验", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138043", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138044", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138045", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-PROCESS-VALIDATION-001",
                                  "customerCode": "CUST-PROCESS",
                                  "salesperson": "业务员校验",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-PROCESS-VALIDATION-001",
                                      "orderedQty": 100,
                                      "unitPrice": 45
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-PROCESS-VALIDATION-001", "理单已完成，进入工序校验");

        MvcResult assignmentResult = mockMvc.perform(post("/api/sales-orders/SO-PROCESS-VALIDATION-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-PROCESS-VALIDATION-001",
                                  "embryoDetailNo": "EMB-PROCESS-VALIDATION-001",
                                  "merchandiser": "跟单员校验",
                                  "note": "老板校验正式下达"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks", hasSize(1)))
                .andReturn();

        String taskNo = objectMapper.readTree(assignmentResult.getResponse().getContentAsString())
                .path("tasks")
                .get(0)
                .path("taskNo")
                .asText();

        mockMvc.perform(post("/api/production-tasks/{taskNo}/process-reports", taskNo)
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "FINISHING",
                                  "outsourceFactory": "绍兴复合厂",
                                  "batchNo": "FIN-VALID-001",
                                  "inputQty": 108,
                                  "outputQty": 100,
                                  "processingFee": 0,
                                  "note": "后整理未选子工序"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("INVALID_REQUEST")))
                .andExpect(jsonPath("$.message", is("后整理工序必须选择子工序")));

        mockMvc.perform(post("/api/production-tasks/{taskNo}/process-reports", taskNo)
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "绍兴染厂",
                                  "batchNo": "DYE-VALID-001",
                                  "finishingSubProcess": "LAMINATING",
                                  "inputQty": 108,
                                  "outputQty": 100,
                                  "processingFee": 0,
                                  "note": "染色不应填写后整理子工序"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("INVALID_REQUEST")))
                .andExpect(jsonPath("$.message", is("仅后整理工序可以填写子工序")));
    }

    @Test
    void should_record_finance_documents_and_show_finance_workbench() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138053", "业务员财务", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138055", "财务员财务", List.of("FINANCE"), List.of());
        approvePendingUser(adminToken, "13800138056", "老板财务", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138053", "Pass@1234");
        LoginResponse financeLogin = loginWithPassword("13800138055", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138056", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-FINANCE-001",
                                  "customerCode": "CUST-FINANCE",
                                  "salesperson": "业务员财务",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-FINANCE-001",
                                      "orderedQty": 100,
                                      "unitPrice": 45
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-FINANCE-001", "理单已完成，进入财务联动");

        MvcResult assignmentResult = mockMvc.perform(post("/api/sales-orders/SO-FINANCE-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-FINANCE-001",
                                  "embryoDetailNo": "EMB-FINANCE-001",
                                  "merchandiser": "跟单员财务",
                                  "note": "老板财务正式下达"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks", hasSize(1)))
                .andReturn();

        String taskNo = objectMapper.readTree(assignmentResult.getResponse().getContentAsString())
                .path("tasks")
                .get(0)
                .path("taskNo")
                .asText();

        mockMvc.perform(post("/api/production-tasks/{taskNo}/expenses", taskNo)
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "category": "PROCESSING",
                                  "vendorName": "外协加工厂财务",
                                  "amount": 300,
                                  "note": "审批加工费"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/payments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "paymentNo": "PAY-001",
                                  "vendorName": "外协加工厂财务",
                                  "relatedVoucherNo": "AP-001",
                                  "paymentDate": "2026-06-08",
                                  "amount": 100,
                                  "note": "支付部分加工费"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/invoice-receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiptNo": "IR-001",
                                  "vendorName": "外协加工厂财务",
                                  "relatedVoucherNo": "AP-001",
                                  "receiptDate": "2026-06-08",
                                  "amount": 100,
                                  "note": "收到供应商发票"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/invoices")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "invoiceNo": "INV-001",
                                  "salesOrderNo": "SO-FINANCE-001",
                                  "customerCode": "CUST-FINANCE",
                                  "invoiceDate": "2026-06-08",
                                  "amount": 500,
                                  "note": "开票记录"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiptNo": "REC-001",
                                  "customerCode": "CUST-FINANCE",
                                  "relatedInvoiceNo": "INV-001",
                                  "receiptDate": "2026-06-08",
                                  "amount": 200,
                                  "note": "收到客户货款"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/acceptances")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "acceptanceNo": "ACC-001",
                                  "customerCode": "CUST-FINANCE",
                                  "relatedInvoiceNo": "INV-001",
                                  "acceptanceDate": "2026-06-08",
                                  "dueDate": "2026-12-08",
                                  "amount": 80,
                                  "note": "客户承兑"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.approvedExpenseAmount", is("300.00")))
                .andExpect(jsonPath("$.summary.paidAmount", is("100.00")))
                .andExpect(jsonPath("$.summary.receivedAmount", is("200.00")))
                .andExpect(jsonPath("$.summary.issuedInvoiceAmount", is("500.00")))
                .andExpect(jsonPath("$.summary.acceptanceAmount", is("80.00")))
                .andExpect(jsonPath("$.summary.outstandingPayableAmount", is("200.00")))
                .andExpect(jsonPath("$.summary.outstandingReceivableAmount", is("220.00")))
                .andExpect(jsonPath("$.internalAccountSummary.period", is("2026")))
                .andExpect(jsonPath("$.internalAccountSummary.totalExpense", is("300.00")))
                .andExpect(jsonPath("$.internalAccountSummary.netProfit", is("-300.00")))
                .andExpect(jsonPath("$.expenseVouchers", hasSize(1)))
                .andExpect(jsonPath("$.payments", hasSize(1)))
                .andExpect(jsonPath("$.invoiceReceipts", hasSize(1)))
                .andExpect(jsonPath("$.receipts", hasSize(1)))
                .andExpect(jsonPath("$.invoices", hasSize(1)))
                .andExpect(jsonPath("$.acceptances", hasSize(1)))
                .andExpect(jsonPath("$.payments[0].paymentNo", is("PAY-001")))
                .andExpect(jsonPath("$.invoiceReceipts[0].receiptNo", is("IR-001")))
                .andExpect(jsonPath("$.receipts[0].receiptNo", is("REC-001")))
                .andExpect(jsonPath("$.invoices[0].invoiceNo", is("INV-001")))
                .andExpect(jsonPath("$.acceptances[0].acceptanceNo", is("ACC-001")))
                .andExpect(jsonPath("$.orderProfitRows", hasSize(1)))
                .andExpect(jsonPath("$.orderProfitRows[0].orderNo", is("SO-FINANCE-001")))
                .andExpect(jsonPath("$.orderProfitRows[0].customerCode", is("CUST-FINANCE")))
                .andExpect(jsonPath("$.orderProfitRows[0].revenue", is("500.00")))
                .andExpect(jsonPath("$.orderProfitRows[0].expense", is("300.00")))
                .andExpect(jsonPath("$.orderProfitRows[0].receiptAmount", is("200.00")))
                .andExpect(jsonPath("$.orderProfitRows[0].acceptanceAmount", is("80.00")))
                .andExpect(jsonPath("$.orderProfitRows[0].outstandingReceivable", is("220.00")));
    }

    @Test
    void should_auto_generate_finance_document_numbers_when_number_fields_are_blank() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138053", "业务员财务", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138055", "财务员财务", List.of("FINANCE"), List.of());
        approvePendingUser(adminToken, "13800138056", "老板财务", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138053", "Pass@1234");
        LoginResponse financeLogin = loginWithPassword("13800138055", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138056", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-FINANCE-AUTO-001",
                                  "customerCode": "CUST-FINANCE-AUTO",
                                  "salesperson": "业务员财务",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-FINANCE-AUTO-001",
                                      "orderedQty": 100,
                                      "unitPrice": 45
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-FINANCE-AUTO-001", "理单已完成，准备自动编号财务单据");

        MvcResult assignmentResult = mockMvc.perform(post("/api/sales-orders/SO-FINANCE-AUTO-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-FINANCE-AUTO-001",
                                  "embryoDetailNo": "EMB-FINANCE-AUTO-001",
                                  "merchandiser": "跟单员财务",
                                  "note": "老板财务正式下达"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks", hasSize(1)))
                .andReturn();

        String taskNo = objectMapper.readTree(assignmentResult.getResponse().getContentAsString())
                .path("tasks")
                .get(0)
                .path("taskNo")
                .asText();

        mockMvc.perform(post("/api/production-tasks/{taskNo}/expenses", taskNo)
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "category": "PROCESSING",
                                  "vendorName": "外协加工厂财务",
                                  "amount": 300,
                                  "note": "审批加工费"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/invoices")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "invoiceNo": "",
                                  "salesOrderNo": "SO-FINANCE-AUTO-001",
                                  "customerCode": "CUST-FINANCE-AUTO",
                                  "invoiceDate": "2026-06-08",
                                  "amount": 500,
                                  "note": "开票记录"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.invoiceNo", is("INV-001")));

        mockMvc.perform(post("/api/finance/payments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "paymentNo": "",
                                  "vendorName": "外协加工厂财务",
                                  "relatedVoucherNo": "AP-001",
                                  "paymentDate": "2026-06-08",
                                  "amount": 100,
                                  "note": "支付部分加工费"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.paymentNo", is("PAY-001")));

        mockMvc.perform(post("/api/finance/invoice-receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiptNo": "",
                                  "vendorName": "外协加工厂财务",
                                  "relatedVoucherNo": "AP-001",
                                  "receiptDate": "2026-06-08",
                                  "amount": 100,
                                  "note": "收到供应商发票"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.receiptNo", is("IR-001")));

        mockMvc.perform(post("/api/finance/receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiptNo": "",
                                  "customerCode": "CUST-FINANCE-AUTO",
                                  "relatedInvoiceNo": "INV-001",
                                  "receiptDate": "2026-06-08",
                                  "amount": 200,
                                  "note": "收到客户货款"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.receiptNo", is("REC-001")));

        mockMvc.perform(post("/api/finance/acceptances")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "acceptanceNo": "",
                                  "customerCode": "CUST-FINANCE-AUTO",
                                  "relatedInvoiceNo": "INV-001",
                                  "acceptanceDate": "2026-06-08",
                                  "dueDate": "2026-12-08",
                                  "amount": 80,
                                  "note": "客户承兑"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.acceptanceNo", is("ACC-001")));
    }

    @Test
    void should_reject_finance_documents_when_amount_exceeds_remaining_balance() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138053", "业务员财务", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138054", "跟单员财务", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138055", "财务员财务", List.of("FINANCE"), List.of());
        approvePendingUser(adminToken, "13800138056", "老板财务", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138053", "Pass@1234");
        LoginResponse financeLogin = loginWithPassword("13800138055", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138056", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-FINANCE-LIMIT-001",
                                  "customerCode": "CUST-FINANCE-LIMIT",
                                  "salesperson": "业务员财务",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-FINANCE-LIMIT-001",
                                      "orderedQty": 100,
                                      "unitPrice": 8
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-FINANCE-LIMIT-001", "理单已完成，校验财务剩余额度");

        MvcResult assignmentResult = mockMvc.perform(post("/api/sales-orders/SO-FINANCE-LIMIT-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-FINANCE-LIMIT-001",
                                  "embryoDetailNo": "EMB-FINANCE-LIMIT-001",
                                  "merchandiser": "跟单员财务",
                                  "note": "老板财务正式下达"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks", hasSize(1)))
                .andReturn();

        String taskNo = objectMapper.readTree(assignmentResult.getResponse().getContentAsString())
                .path("tasks")
                .get(0)
                .path("taskNo")
                .asText();

        mockMvc.perform(post("/api/production-tasks/{taskNo}/expenses", taskNo)
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "category": "PROCESSING",
                                  "vendorName": "外协加工厂财务",
                                  "amount": 300,
                                  "note": "审批加工费"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/payments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "paymentNo": "PAY-LIMIT-001",
                                  "vendorName": "外协加工厂财务",
                                  "relatedVoucherNo": "AP-001",
                                  "paymentDate": "2026-06-08",
                                  "amount": 100,
                                  "note": "支付部分加工费"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/invoice-receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiptNo": "IR-LIMIT-001",
                                  "vendorName": "外协加工厂财务",
                                  "relatedVoucherNo": "AP-001",
                                  "receiptDate": "2026-06-08",
                                  "amount": 120,
                                  "note": "收到部分供应商发票"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/invoices")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "invoiceNo": "INV-LIMIT-001",
                                  "salesOrderNo": "SO-FINANCE-LIMIT-001",
                                  "customerCode": "CUST-FINANCE-LIMIT",
                                  "invoiceDate": "2026-06-08",
                                  "amount": 500,
                                  "note": "开票记录"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiptNo": "REC-LIMIT-001",
                                  "customerCode": "CUST-FINANCE-LIMIT",
                                  "relatedInvoiceNo": "INV-LIMIT-001",
                                  "receiptDate": "2026-06-08",
                                  "amount": 120,
                                  "note": "收到部分货款"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/acceptances")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "acceptanceNo": "ACC-LIMIT-001",
                                  "customerCode": "CUST-FINANCE-LIMIT",
                                  "relatedInvoiceNo": "INV-LIMIT-001",
                                  "acceptanceDate": "2026-06-08",
                                  "dueDate": "2026-12-08",
                                  "amount": 80,
                                  "note": "已承兑部分"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/payments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "paymentNo": "PAY-LIMIT-002",
                                  "vendorName": "外协加工厂财务",
                                  "relatedVoucherNo": "AP-001",
                                  "paymentDate": "2026-06-09",
                                  "amount": 250,
                                  "note": "超额付款"
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/finance/invoice-receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiptNo": "IR-LIMIT-002",
                                  "vendorName": "外协加工厂财务",
                                  "relatedVoucherNo": "AP-001",
                                  "receiptDate": "2026-06-09",
                                  "amount": 200,
                                  "note": "超额收票"
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/finance/receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiptNo": "REC-LIMIT-002",
                                  "customerCode": "CUST-FINANCE-LIMIT",
                                  "relatedInvoiceNo": "INV-LIMIT-001",
                                  "receiptDate": "2026-06-09",
                                  "amount": 400,
                                  "note": "超额收款"
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/finance/acceptances")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "acceptanceNo": "ACC-LIMIT-002",
                                  "customerCode": "CUST-FINANCE-LIMIT",
                                  "relatedInvoiceNo": "INV-LIMIT-001",
                                  "acceptanceDate": "2026-06-09",
                                  "dueDate": "2026-12-09",
                                  "amount": 400,
                                  "note": "超额承兑"
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/finance/invoices")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "invoiceNo": "INV-LIMIT-002",
                                  "salesOrderNo": "SO-FINANCE-LIMIT-001",
                                  "customerCode": "CUST-FINANCE-LIMIT",
                                  "invoiceDate": "2026-06-09",
                                  "amount": 400,
                                  "note": "超额开票"
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/finance/receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiptNo": "REC-LIMIT-INVALID",
                                  "customerCode": "CUST-FINANCE-LIMIT",
                                  "relatedInvoiceNo": "INV-NOT-EXISTS",
                                  "receiptDate": "2026-06-09",
                                  "amount": 10,
                                  "note": "无效发票号收款"
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/finance/acceptances")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "acceptanceNo": "ACC-LIMIT-INVALID",
                                  "customerCode": "CUST-FINANCE-LIMIT",
                                  "relatedInvoiceNo": "INV-NOT-EXISTS",
                                  "acceptanceDate": "2026-06-09",
                                  "dueDate": "2026-12-09",
                                  "amount": 10,
                                  "note": "无效发票号承兑"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void should_export_finance_workbench_workbook() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138057", "业务员财务导出", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138058", "跟单员财务导出", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138059", "财务员财务导出", List.of("FINANCE"), List.of());
        approvePendingUser(adminToken, "13800138060", "老板财务导出", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138057", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138058", "Pass@1234");
        LoginResponse financeLogin = loginWithPassword("13800138059", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138060", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-FINANCE-EXPORT-001",
                                  "customerCode": "CUST-FINANCE-EXPORT",
                                  "salesperson": "业务员财务导出",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-FINANCE-EXPORT-001",
                                      "orderedQty": 100,
                                      "unitPrice": 45
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-FINANCE-EXPORT-001", "理单已完成，准备导出财务台账");

        MvcResult assignmentResult = mockMvc.perform(post("/api/sales-orders/SO-FINANCE-EXPORT-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-FINANCE-EXPORT-001",
                                  "embryoDetailNo": "EMB-FINANCE-EXPORT-001",
                                  "merchandiser": "跟单员财务导出",
                                  "note": "老板财务导出正式下达"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks", hasSize(1)))
                .andReturn();

        String taskNo = objectMapper.readTree(assignmentResult.getResponse().getContentAsString())
                .path("tasks")
                .get(0)
                .path("taskNo")
                .asText();

        mockMvc.perform(post("/api/production-tasks/{taskNo}/expenses", taskNo)
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "category": "PROCESSING",
                                  "vendorName": "外协加工厂财务导出",
                                  "amount": 300,
                                  "note": "审批加工费导出"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/payments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "paymentNo": "PAY-EXPORT-001",
                                  "vendorName": "外协加工厂财务导出",
                                  "relatedVoucherNo": "AP-001",
                                  "paymentDate": "2026-06-08",
                                  "amount": 100,
                                  "note": "支付部分加工费导出"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/invoice-receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiptNo": "IR-EXPORT-001",
                                  "vendorName": "外协加工厂财务导出",
                                  "relatedVoucherNo": "AP-001",
                                  "receiptDate": "2026-06-08",
                                  "amount": 100,
                                  "note": "收供应商发票导出"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/invoices")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "invoiceNo": "INV-EXPORT-001",
                                  "salesOrderNo": "SO-FINANCE-EXPORT-001",
                                  "customerCode": "CUST-FINANCE-EXPORT",
                                  "invoiceDate": "2026-06-08",
                                  "amount": 500,
                                  "note": "开票记录导出"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/acceptances")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "acceptanceNo": "ACC-EXPORT-001",
                                  "customerCode": "CUST-FINANCE-EXPORT",
                                  "relatedInvoiceNo": "INV-EXPORT-001",
                                  "acceptanceDate": "2026-06-08",
                                  "dueDate": "2026-12-08",
                                  "amount": 80,
                                  "note": "客户承兑导出"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiptNo": "REC-EXPORT-001",
                                  "customerCode": "CUST-FINANCE-EXPORT",
                                  "relatedInvoiceNo": "INV-EXPORT-001",
                                  "receiptDate": "2026-06-08",
                                  "amount": 200,
                                  "note": "收到客户货款导出"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "财务导出染厂",
                                  "batchNo": "FIN-EXPORT-REWORK-001",
                                  "inputQty": 138,
                                  "outputQty": 126,
                                  "processingFee": 365.4,
                                  "note": "用于财务导出返工核销测试"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 12,
                                  "note": "财务导出待返工核销"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/api/production-tasks/PT-001/process-reworks/RW-001/return")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("RETURNED")));

        mockMvc.perform(post("/api/finance/rework-settlements")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "settlementNo": "RWS-EXPORT-001",
                                  "reworkNo": "RW-001",
                                  "settlementDate": "2026-06-18",
                                  "note": "财务导出已核销返工"
                                }
                                """))
                .andExpect(status().isCreated());

        importFinanceHistoryWorkbook(financeLogin.accessToken(), "/api/finance/raw-material-purchases/import",
                "内帐模板.xlsx", sampleInternalAccountRawMaterialPurchaseImportWorkbook());
        importFinanceHistoryWorkbook(financeLogin.accessToken(), "/api/finance/greige-fabrics/import",
                "内帐模板.xlsx", sampleInternalAccountGreigeFabricImportWorkbook());
        importFinanceHistoryWorkbook(financeLogin.accessToken(), "/api/finance/dyeing-processings/import",
                "内帐模板.xlsx", sampleInternalAccountDyeingProcessingImportWorkbook());
        importFinanceHistoryWorkbook(financeLogin.accessToken(), "/api/finance/finishing-processings/import",
                "内帐模板.xlsx", sampleInternalAccountFinishingProcessingImportWorkbook());
        importFinanceHistoryWorkbook(financeLogin.accessToken(), "/api/finance/composite-processings/import",
                "内帐模板.xlsx", sampleInternalAccountCompositeProcessingImportWorkbook());

        MvcResult exportResult = mockMvc.perform(get("/api/finance-workbench/workbook")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        org.hamcrest.Matchers.containsString("2026-finance-workbench.xlsx")))
                .andReturn();

        try (var workbook = WorkbookFactory.create(
                new ByteArrayInputStream(exportResult.getResponse().getContentAsByteArray()))) {
            org.junit.jupiter.api.Assertions.assertEquals(14, workbook.getNumberOfSheets());
            org.junit.jupiter.api.Assertions.assertEquals("内账汇总", workbook.getSheetName(0));
            org.junit.jupiter.api.Assertions.assertEquals("费用审批单", workbook.getSheetName(1));
            org.junit.jupiter.api.Assertions.assertEquals("付款台账", workbook.getSheetName(2));
            org.junit.jupiter.api.Assertions.assertEquals("原料采购台账", workbook.getSheetName(3));
            org.junit.jupiter.api.Assertions.assertEquals("坯布台账", workbook.getSheetName(4));
            org.junit.jupiter.api.Assertions.assertEquals("染色加工台账", workbook.getSheetName(5));
            org.junit.jupiter.api.Assertions.assertEquals("后整理加工台账", workbook.getSheetName(6));
            org.junit.jupiter.api.Assertions.assertEquals("复合加工台账", workbook.getSheetName(7));
            org.junit.jupiter.api.Assertions.assertEquals("收票台账", workbook.getSheetName(8));
            org.junit.jupiter.api.Assertions.assertEquals("收款台账", workbook.getSheetName(9));
            org.junit.jupiter.api.Assertions.assertEquals("开票台账", workbook.getSheetName(10));
            org.junit.jupiter.api.Assertions.assertEquals("承兑台账", workbook.getSheetName(11));
            org.junit.jupiter.api.Assertions.assertEquals("订单利润汇总", workbook.getSheetName(12));
            org.junit.jupiter.api.Assertions.assertEquals("返工核销台账", workbook.getSheetName(13));

            Sheet summarySheet = workbook.getSheet("内账汇总");
            org.junit.jupiter.api.Assertions.assertEquals("财务工作台导出", summarySheet.getRow(0).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("2026", summarySheet.getRow(1).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("300.00", summarySheet.getRow(3).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("220.00", summarySheet.getRow(3).getCell(6).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("待返工核销单数", summarySheet.getRow(2).getCell(7).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("待返工核销加工费", summarySheet.getRow(2).getCell(8).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("0", summarySheet.getRow(3).getCell(7).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("0.00", summarySheet.getRow(3).getCell(8).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("1", summarySheet.getRow(3).getCell(9).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("34.80", summarySheet.getRow(3).getCell(10).getStringCellValue());

            Sheet paymentSheet = workbook.getSheet("付款台账");
            org.junit.jupiter.api.Assertions.assertEquals("PAY-EXPORT-001", paymentSheet.getRow(1).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("外协加工厂财务导出", paymentSheet.getRow(1).getCell(1).getStringCellValue());

            Sheet rawMaterialSheet = workbook.getSheet("原料采购台账");
            org.junit.jupiter.api.Assertions.assertEquals("RMP-INNER-2026-002", rawMaterialSheet.getRow(1).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("坦兴", rawMaterialSheet.getRow(1).getCell(2).getStringCellValue());

            Sheet greigeSheet = workbook.getSheet("坯布台账");
            org.junit.jupiter.api.Assertions.assertEquals("GF-INNER-2026-002", greigeSheet.getRow(1).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("宏兴", greigeSheet.getRow(1).getCell(2).getStringCellValue());

            Sheet dyeingSheet = workbook.getSheet("染色加工台账");
            org.junit.jupiter.api.Assertions.assertEquals("DP-INNER-2026-002", dyeingSheet.getRow(1).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("泽平", dyeingSheet.getRow(1).getCell(2).getStringCellValue());

            Sheet finishingSheet = workbook.getSheet("后整理加工台账");
            org.junit.jupiter.api.Assertions.assertEquals("凯成后整", finishingSheet.getRow(1).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("3.5341", finishingSheet.getRow(1).getCell(6).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("1840.05", finishingSheet.getRow(1).getCell(7).getStringCellValue());

            Sheet compositeSheet = workbook.getSheet("复合加工台账");
            org.junit.jupiter.api.Assertions.assertEquals("恒升复合厂", compositeSheet.getRow(1).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("2.706", compositeSheet.getRow(1).getCell(6).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("1650.60", compositeSheet.getRow(1).getCell(7).getStringCellValue());

            Sheet orderProfitSheet = workbook.getSheet("订单利润汇总");
            org.junit.jupiter.api.Assertions.assertEquals("订单号", orderProfitSheet.getRow(0).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("收入", orderProfitSheet.getRow(0).getCell(2).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("净利润", orderProfitSheet.getRow(0).getCell(8).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("SO-FINANCE-EXPORT-001", orderProfitSheet.getRow(1).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("500.00", orderProfitSheet.getRow(1).getCell(2).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("300.00", orderProfitSheet.getRow(1).getCell(4).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("200.00", orderProfitSheet.getRow(1).getCell(5).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("80.00", orderProfitSheet.getRow(1).getCell(6).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("220.00", orderProfitSheet.getRow(1).getCell(7).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("200.00", orderProfitSheet.getRow(1).getCell(8).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("1 条费用审批单", orderProfitSheet.getRow(1).getCell(15).getStringCellValue());

            Sheet invoiceReceiptSheet = workbook.getSheet("收票台账");
            org.junit.jupiter.api.Assertions.assertEquals("IR-EXPORT-001", invoiceReceiptSheet.getRow(1).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("AP-001", invoiceReceiptSheet.getRow(1).getCell(2).getStringCellValue());

            Sheet receiptSheet = workbook.getSheet("收款台账");
            org.junit.jupiter.api.Assertions.assertEquals("REC-EXPORT-001", receiptSheet.getRow(1).getCell(0).getStringCellValue());

            Sheet invoiceSheet = workbook.getSheet("开票台账");
            org.junit.jupiter.api.Assertions.assertEquals("INV-EXPORT-001", invoiceSheet.getRow(1).getCell(0).getStringCellValue());

            Sheet acceptanceSheet = workbook.getSheet("承兑台账");
            org.junit.jupiter.api.Assertions.assertEquals("ACC-EXPORT-001", acceptanceSheet.getRow(1).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("2026-12-08", acceptanceSheet.getRow(1).getCell(4).getStringCellValue());

            Sheet reworkSettlementSheet = workbook.getSheet("返工核销台账");
            org.junit.jupiter.api.Assertions.assertEquals("RWS-EXPORT-001", reworkSettlementSheet.getRow(1).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("RW-001", reworkSettlementSheet.getRow(1).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("PT-001", reworkSettlementSheet.getRow(1).getCell(2).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("PR-001", reworkSettlementSheet.getRow(1).getCell(3).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("DYEING", reworkSettlementSheet.getRow(1).getCell(4).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("FIN-EXPORT-REWORK-001", reworkSettlementSheet.getRow(1).getCell(7).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("12.00", reworkSettlementSheet.getRow(1).getCell(8).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("34.80", reworkSettlementSheet.getRow(1).getCell(9).getStringCellValue());
        }
    }

    @Test
    void should_render_finance_workbench_summary_printable_html() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138230", "业务员财务主打印", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138231", "跟单员财务主打印", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138232", "财务员财务主打印", List.of("FINANCE"), List.of());
        approvePendingUser(adminToken, "13800138233", "老板财务主打印", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138230", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138231", "Pass@1234");
        LoginResponse financeLogin = loginWithPassword("13800138232", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138233", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-FINANCE-PRINT-001",
                                  "customerCode": "CUST-FINANCE-PRINT",
                                  "salesperson": "业务员财务主打印",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-FINANCE-PRINT-001",
                                      "orderedQty": 100,
                                      "unitPrice": 45
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-FINANCE-PRINT-001", "理单已完成，准备打印财务主台账");

        MvcResult assignmentResult = mockMvc.perform(post("/api/sales-orders/SO-FINANCE-PRINT-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-FINANCE-PRINT-001",
                                  "embryoDetailNo": "EMB-FINANCE-PRINT-001",
                                  "merchandiser": "跟单员财务主打印",
                                  "note": "老板财务主打印正式下达"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks", hasSize(1)))
                .andReturn();

        String taskNo = objectMapper.readTree(assignmentResult.getResponse().getContentAsString())
                .path("tasks")
                .get(0)
                .path("taskNo")
                .asText();

        mockMvc.perform(post("/api/production-tasks/{taskNo}/expenses", taskNo)
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "category": "PROCESSING",
                                  "vendorName": "外协加工厂财务主打印",
                                  "amount": 300,
                                  "note": "审批加工费主打印"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/payments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "paymentNo": "PAY-PRINT-001",
                                  "vendorName": "外协加工厂财务主打印",
                                  "relatedVoucherNo": "AP-001",
                                  "paymentDate": "2026-06-08",
                                  "amount": 100,
                                  "note": "支付部分加工费主打印"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/invoice-receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiptNo": "IR-PRINT-001",
                                  "vendorName": "外协加工厂财务主打印",
                                  "relatedVoucherNo": "AP-001",
                                  "receiptDate": "2026-06-08",
                                  "amount": 100,
                                  "note": "收到供应商发票主打印"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiptNo": "REC-PRINT-001",
                                  "customerCode": "CUST-FINANCE-PRINT",
                                  "relatedInvoiceNo": "INV-PRINT-001",
                                  "receiptDate": "2026-06-08",
                                  "amount": 200,
                                  "note": "收到客户货款主打印"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/invoices")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "invoiceNo": "INV-PRINT-001",
                                  "salesOrderNo": "SO-FINANCE-PRINT-001",
                                  "customerCode": "CUST-FINANCE-PRINT",
                                  "invoiceDate": "2026-06-08",
                                  "amount": 500,
                                  "note": "开票记录主打印"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/acceptances")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "acceptanceNo": "ACC-PRINT-001",
                                  "customerCode": "CUST-FINANCE-PRINT",
                                  "relatedInvoiceNo": "INV-PRINT-001",
                                  "acceptanceDate": "2026-06-08",
                                  "dueDate": "2026-12-08",
                                  "amount": 80,
                                  "note": "客户承兑主打印"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "财务主打印染厂",
                                  "batchNo": "FIN-PRINT-REWORK-001",
                                  "inputQty": 138,
                                  "outputQty": 126,
                                  "processingFee": 365.4,
                                  "note": "用于财务主打印返工核销测试"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 12,
                                  "note": "财务主打印待返工核销"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/api/production-tasks/PT-001/process-reworks/RW-001/return")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("RETURNED")));

        mockMvc.perform(post("/api/finance/rework-settlements")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "settlementNo": "RWS-PRINT-001",
                                  "reworkNo": "RW-001",
                                  "settlementDate": "2026-06-18",
                                  "note": "财务主打印已核销返工"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/finance-workbench/summary-print")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        org.hamcrest.Matchers.containsString(MediaType.TEXT_HTML_VALUE)))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("财务主台账打印")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("内账汇总")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("合伙人分成")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("费用审批单")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("付款台账")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("收票台账")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("收款台账")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("开票台账")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("承兑台账")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("返工核销台账")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("待返工核销单数")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("待返工核销加工费")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("已核销返工单数")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("已核销返工加工费")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("34.80")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("0")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("RWS-PRINT-001")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("PAY-PRINT-001")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("IR-PRINT-001")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("REC-PRINT-001")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("INV-PRINT-001")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("ACC-PRINT-001")));
    }

    @Test
    void should_render_finance_workbench_printable_html() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138229", "财务员打印台账", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138229", "Pass@1234");

        importFinanceHistoryWorkbook(financeLogin.accessToken(), "/api/finance/raw-material-purchases/import",
                "内帐模板.xlsx", sampleInternalAccountRawMaterialPurchaseImportWorkbook());
        importFinanceHistoryWorkbook(financeLogin.accessToken(), "/api/finance/greige-fabrics/import",
                "内帐模板.xlsx", sampleInternalAccountGreigeFabricImportWorkbook());
        importFinanceHistoryWorkbook(financeLogin.accessToken(), "/api/finance/dyeing-processings/import",
                "内帐模板.xlsx", sampleInternalAccountDyeingProcessingImportWorkbook());
        importFinanceHistoryWorkbook(financeLogin.accessToken(), "/api/finance/finishing-processings/import",
                "内帐模板.xlsx", sampleInternalAccountFinishingProcessingImportWorkbook());
        importFinanceHistoryWorkbook(financeLogin.accessToken(), "/api/finance/composite-processings/import",
                "内帐模板.xlsx", sampleInternalAccountCompositeProcessingImportWorkbook());

        mockMvc.perform(get("/api/finance-workbench/print")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        org.hamcrest.Matchers.containsString(MediaType.TEXT_HTML_VALUE)))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("财务成本台账打印")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("原料采购台账")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("坯布台账")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("染色加工台账")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("后整理加工台账")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("复合加工台账")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("3.5341")));
    }

    @Test
    void should_export_payment_clearance_workbook() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138201", "业务员结清导出", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138202", "财务员结清导出", List.of("FINANCE"), List.of());
        approvePendingUser(adminToken, "13800138203", "老板结清导出", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138201", "Pass@1234");
        LoginResponse financeLogin = loginWithPassword("13800138202", "Pass@1234");
        LoginResponse issuerLogin = loginWithPassword("13800138203", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-PAYMENT-CLEAR-001",
                                  "customerCode": "CUST-PAYMENT-CLEAR",
                                  "salesperson": "业务员结清导出",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-PAYMENT-CLEAR-001",
                                      "orderedQty": 100,
                                      "unitPrice": 45
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-PAYMENT-CLEAR-001", "理单完成，准备导出付清清单");

        MvcResult assignmentResult = mockMvc.perform(post("/api/sales-orders/SO-PAYMENT-CLEAR-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(issuerLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-PAYMENT-CLEAR-001",
                                  "embryoDetailNo": "EMB-PAYMENT-CLEAR-001",
                                  "merchandiser": "跟单员结清导出",
                                  "note": "老板结清导出正式下达"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks", hasSize(1)))
                .andReturn();

        String taskNo = objectMapper.readTree(assignmentResult.getResponse().getContentAsString())
                .path("tasks")
                .get(0)
                .path("taskNo")
                .asText();

        mockMvc.perform(post("/api/production-tasks/{taskNo}/expenses", taskNo)
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "category": "PROCESSING",
                                  "vendorName": "外协加工厂结清导出",
                                  "amount": 300,
                                  "note": "审批加工费结清导出"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/payments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "paymentNo": "PAY-CLEAR-001",
                                  "vendorName": "外协加工厂结清导出",
                                  "relatedVoucherNo": "AP-001",
                                  "paymentDate": "2026-06-08",
                                  "amount": 100,
                                  "note": "支付部分加工费结清导出"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/invoice-receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiptNo": "IR-CLEAR-001",
                                  "vendorName": "外协加工厂结清导出",
                                  "relatedVoucherNo": "AP-001",
                                  "receiptDate": "2026-06-08",
                                  "amount": 100,
                                  "note": "收到供应商发票结清导出"
                                }
                                """))
                .andExpect(status().isCreated());

        MvcResult exportResult = mockMvc.perform(get("/api/finance-workbench/payment-clearance-workbook")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        org.hamcrest.Matchers.containsString("2026-payment-clearance.xlsx")))
                .andReturn();

        try (var workbook = WorkbookFactory.create(
                new ByteArrayInputStream(exportResult.getResponse().getContentAsByteArray()))) {
            org.junit.jupiter.api.Assertions.assertEquals(1, workbook.getNumberOfSheets());
            org.junit.jupiter.api.Assertions.assertEquals("26年付款收票清单", workbook.getSheetName(0));

            Sheet sheet = workbook.getSheetAt(0);
            org.junit.jupiter.api.Assertions.assertEquals("费用日期", sheet.getRow(0).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("供应商", sheet.getRow(0).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("费用单号", sheet.getRow(0).getCell(2).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("外协加工厂结清导出", sheet.getRow(1).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("AP-001", sheet.getRow(1).getCell(2).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("300.00", sheet.getRow(1).getCell(5).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("100.00", sheet.getRow(1).getCell(6).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("200.00", sheet.getRow(1).getCell(7).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("PAY-CLEAR-001", sheet.getRow(1).getCell(9).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("IR-CLEAR-001", sheet.getRow(1).getCell(10).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("未结清", sheet.getRow(1).getCell(11).getStringCellValue());
        }
    }

    @Test
    void should_import_invoice_receipts_from_legacy_payment_clearance_workbook() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138204", "财务员收票导入", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138204", "Pass@1234");

        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                "付清清单(原表).xls",
                "application/vnd.ms-excel",
                sampleLegacyInvoiceReceiptImportWorkbook());
        MockMultipartHttpServletRequestBuilder importRequest = multipart("/api/finance/invoice-receipts/import")
                .file(importFile);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(3)))
                .andExpect(jsonPath("$.importedReceipts", is(2)))
                .andExpect(jsonPath("$.skippedRows", is(1)))
                .andExpect(jsonPath("$.receipts", hasSize(2)))
                .andExpect(jsonPath("$.receipts[0].receiptNo", is("IR-LEGACY-2026-001")))
                .andExpect(jsonPath("$.receipts[0].vendorName", is("织澜")))
                .andExpect(jsonPath("$.receipts[0].relatedVoucherNo", is("LEGACY-CLEAR-2026-001")))
                .andExpect(jsonPath("$.receipts[0].receiptDate", is("2026-04-28")))
                .andExpect(jsonPath("$.receipts[0].amount", is("43819.84")))
                .andExpect(jsonPath("$.receipts[1].receiptNo", is("IR-LEGACY-2026-002")))
                .andExpect(jsonPath("$.receipts[1].vendorName", is("泱泱")))
                .andExpect(jsonPath("$.receipts[1].relatedVoucherNo", is("LEGACY-CLEAR-2026-002")))
                .andExpect(jsonPath("$.receipts[1].receiptDate", is("2026-04-30")))
                .andExpect(jsonPath("$.receipts[1].amount", is("150000.00")));

        MockMultipartFile duplicateFile = new MockMultipartFile(
                "file",
                "付清清单(原表).xls",
                "application/vnd.ms-excel",
                sampleLegacyInvoiceReceiptImportWorkbook());
        MockMultipartHttpServletRequestBuilder duplicateImportRequest = multipart("/api/finance/invoice-receipts/import")
                .file(duplicateFile);
        duplicateImportRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(duplicateImportRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(3)))
                .andExpect(jsonPath("$.importedReceipts", is(0)))
                .andExpect(jsonPath("$.skippedRows", is(3)))
                .andExpect(jsonPath("$.receipts", hasSize(0)));

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.invoiceReceipts", hasSize(2)))
                .andExpect(jsonPath("$.invoiceReceipts[0].receiptNo", is("IR-LEGACY-2026-002")))
                .andExpect(jsonPath("$.invoiceReceipts[0].vendorName", is("泱泱")))
                .andExpect(jsonPath("$.invoiceReceipts[1].receiptNo", is("IR-LEGACY-2026-001")))
                .andExpect(jsonPath("$.invoiceReceipts[1].vendorName", is("织澜")));
    }

    @Test
    void should_import_legacy_payment_clearance_history_and_link_receipts() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138205", "财务员付清导入", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138205", "Pass@1234");

        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                "付清清单(原表).xls",
                "application/vnd.ms-excel",
                sampleLegacyInvoiceReceiptImportWorkbook());
        MockMultipartHttpServletRequestBuilder importRequest = multipart("/api/finance/payment-clearances/import")
                .file(importFile);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(3)))
                .andExpect(jsonPath("$.importedVouchers", is(3)))
                .andExpect(jsonPath("$.importedPayments", is(3)))
                .andExpect(jsonPath("$.importedReceipts", is(2)))
                .andExpect(jsonPath("$.skippedRows", is(0)))
                .andExpect(jsonPath("$.rows", hasSize(3)))
                .andExpect(jsonPath("$.rows[0].voucherNo", is("AP-LEGACY-2026-001")))
                .andExpect(jsonPath("$.rows[0].paymentNo", is("PAY-LEGACY-2026-001")))
                .andExpect(jsonPath("$.rows[0].receiptNo", is("IR-LEGACY-2026-001")))
                .andExpect(jsonPath("$.rows[1].voucherNo", is("AP-LEGACY-2026-002")))
                .andExpect(jsonPath("$.rows[1].paymentNo", is("PAY-LEGACY-2026-002")))
                .andExpect(jsonPath("$.rows[1].receiptNo").isEmpty())
                .andExpect(jsonPath("$.rows[2].voucherNo", is("AP-LEGACY-2026-003")))
                .andExpect(jsonPath("$.rows[2].paymentNo", is("PAY-LEGACY-2026-003")))
                .andExpect(jsonPath("$.rows[2].receiptNo", is("IR-LEGACY-2026-003")));

        MockMultipartFile duplicateFile = new MockMultipartFile(
                "file",
                "付清清单(原表).xls",
                "application/vnd.ms-excel",
                sampleLegacyInvoiceReceiptImportWorkbook());
        MockMultipartHttpServletRequestBuilder duplicateImportRequest = multipart("/api/finance/payment-clearances/import")
                .file(duplicateFile);
        duplicateImportRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(duplicateImportRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(3)))
                .andExpect(jsonPath("$.importedVouchers", is(0)))
                .andExpect(jsonPath("$.importedPayments", is(0)))
                .andExpect(jsonPath("$.importedReceipts", is(0)))
                .andExpect(jsonPath("$.skippedRows", is(3)))
                .andExpect(jsonPath("$.rows", hasSize(0)));

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expenseVouchers", hasSize(3)))
                .andExpect(jsonPath("$.payments", hasSize(3)))
                .andExpect(jsonPath("$.invoiceReceipts", hasSize(2)))
                .andExpect(jsonPath("$.expenseVouchers[0].voucherNo", is("AP-LEGACY-2026-003")))
                .andExpect(jsonPath("$.payments[0].paymentNo", is("PAY-LEGACY-2026-003")))
                .andExpect(jsonPath("$.invoiceReceipts[0].receiptNo", is("IR-LEGACY-2026-003")));

        MvcResult exportResult = mockMvc.perform(get("/api/finance-workbench/payment-clearance-workbook")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andReturn();

        try (var workbook = WorkbookFactory.create(
                new ByteArrayInputStream(exportResult.getResponse().getContentAsByteArray()))) {
            Sheet sheet = workbook.getSheetAt(0);
            org.junit.jupiter.api.Assertions.assertEquals("AP-LEGACY-2026-003", sheet.getRow(1).getCell(2).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("PAY-LEGACY-2026-003", sheet.getRow(1).getCell(9).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("IR-LEGACY-2026-003", sheet.getRow(1).getCell(10).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("AP-LEGACY-2026-002", sheet.getRow(2).getCell(2).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("", sheet.getRow(2).getCell(10).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("AP-LEGACY-2026-001", sheet.getRow(3).getCell(2).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("IR-LEGACY-2026-001", sheet.getRow(3).getCell(10).getStringCellValue());
        }
    }

    @Test
    void should_import_invoice_receipts_from_multiple_legacy_payment_clearance_sheets() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138209", "财务员多年度收票导入", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138209", "Pass@1234");

        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                "付清清单(原表).xls",
                "application/vnd.ms-excel",
                sampleLegacyInvoiceReceiptImportWorkbookWithMultipleYearSheets());
        MockMultipartHttpServletRequestBuilder importRequest = multipart("/api/finance/invoice-receipts/import")
                .file(importFile);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(5)))
                .andExpect(jsonPath("$.importedReceipts", is(4)))
                .andExpect(jsonPath("$.skippedRows", is(1)))
                .andExpect(jsonPath("$.receipts", hasSize(4)))
                .andExpect(jsonPath("$.receipts[0].receiptNo", is("IR-LEGACY-2025-001")))
                .andExpect(jsonPath("$.receipts[0].vendorName", is("华彩")))
                .andExpect(jsonPath("$.receipts[0].relatedVoucherNo", is("LEGACY-CLEAR-2025-001")))
                .andExpect(jsonPath("$.receipts[0].receiptDate", is("2025-12-28")))
                .andExpect(jsonPath("$.receipts[0].amount", is("120000.00")))
                .andExpect(jsonPath("$.receipts[1].receiptNo", is("IR-LEGACY-2025-002")))
                .andExpect(jsonPath("$.receipts[1].vendorName", is("润禾")))
                .andExpect(jsonPath("$.receipts[1].relatedVoucherNo", is("LEGACY-CLEAR-2025-002")))
                .andExpect(jsonPath("$.receipts[2].receiptNo", is("IR-LEGACY-2026-003")))
                .andExpect(jsonPath("$.receipts[2].vendorName", is("织澜")))
                .andExpect(jsonPath("$.receipts[3].receiptNo", is("IR-LEGACY-2026-004")))
                .andExpect(jsonPath("$.receipts[3].vendorName", is("泱泱")));

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2025")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.invoiceReceipts", hasSize(2)))
                .andExpect(jsonPath("$.invoiceReceipts[0].receiptNo", is("IR-LEGACY-2025-002")))
                .andExpect(jsonPath("$.invoiceReceipts[1].receiptNo", is("IR-LEGACY-2025-001")));

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.invoiceReceipts", hasSize(2)))
                .andExpect(jsonPath("$.invoiceReceipts[0].receiptNo", is("IR-LEGACY-2026-004")))
                .andExpect(jsonPath("$.invoiceReceipts[1].receiptNo", is("IR-LEGACY-2026-003")));
    }

    @Test
    void should_import_legacy_payment_clearance_history_from_multiple_sheets_and_remain_idempotent() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138210", "财务员多年度付清导入", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138210", "Pass@1234");

        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                "付清清单(原表).xls",
                "application/vnd.ms-excel",
                sampleLegacyInvoiceReceiptImportWorkbookWithMultipleYearSheets());
        MockMultipartHttpServletRequestBuilder importRequest = multipart("/api/finance/payment-clearances/import")
                .file(importFile);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(5)))
                .andExpect(jsonPath("$.importedVouchers", is(5)))
                .andExpect(jsonPath("$.importedPayments", is(5)))
                .andExpect(jsonPath("$.importedReceipts", is(4)))
                .andExpect(jsonPath("$.skippedRows", is(0)))
                .andExpect(jsonPath("$.rows", hasSize(5)))
                .andExpect(jsonPath("$.rows[0].voucherNo", is("AP-LEGACY-2025-001")))
                .andExpect(jsonPath("$.rows[0].paymentNo", is("PAY-LEGACY-2025-001")))
                .andExpect(jsonPath("$.rows[0].receiptNo", is("IR-LEGACY-2025-001")))
                .andExpect(jsonPath("$.rows[1].voucherNo", is("AP-LEGACY-2025-002")))
                .andExpect(jsonPath("$.rows[1].paymentNo", is("PAY-LEGACY-2025-002")))
                .andExpect(jsonPath("$.rows[1].receiptNo", is("IR-LEGACY-2025-002")))
                .andExpect(jsonPath("$.rows[2].voucherNo", is("AP-LEGACY-2026-003")))
                .andExpect(jsonPath("$.rows[2].paymentNo", is("PAY-LEGACY-2026-003")))
                .andExpect(jsonPath("$.rows[2].receiptNo", is("IR-LEGACY-2026-003")))
                .andExpect(jsonPath("$.rows[3].voucherNo", is("AP-LEGACY-2026-004")))
                .andExpect(jsonPath("$.rows[3].paymentNo", is("PAY-LEGACY-2026-004")))
                .andExpect(jsonPath("$.rows[3].receiptNo").isEmpty())
                .andExpect(jsonPath("$.rows[4].voucherNo", is("AP-LEGACY-2026-005")))
                .andExpect(jsonPath("$.rows[4].paymentNo", is("PAY-LEGACY-2026-005")))
                .andExpect(jsonPath("$.rows[4].receiptNo", is("IR-LEGACY-2026-005")));

        MockMultipartFile duplicateFile = new MockMultipartFile(
                "file",
                "付清清单(原表).xls",
                "application/vnd.ms-excel",
                sampleLegacyInvoiceReceiptImportWorkbookWithMultipleYearSheets());
        MockMultipartHttpServletRequestBuilder duplicateImportRequest = multipart("/api/finance/payment-clearances/import")
                .file(duplicateFile);
        duplicateImportRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(duplicateImportRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(5)))
                .andExpect(jsonPath("$.importedVouchers", is(0)))
                .andExpect(jsonPath("$.importedPayments", is(0)))
                .andExpect(jsonPath("$.importedReceipts", is(0)))
                .andExpect(jsonPath("$.skippedRows", is(5)))
                .andExpect(jsonPath("$.rows", hasSize(0)));

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2025")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expenseVouchers", hasSize(2)))
                .andExpect(jsonPath("$.payments", hasSize(2)))
                .andExpect(jsonPath("$.invoiceReceipts", hasSize(2)));

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expenseVouchers", hasSize(3)))
                .andExpect(jsonPath("$.payments", hasSize(3)))
                .andExpect(jsonPath("$.invoiceReceipts", hasSize(2)));
    }

    @Test
    void should_reuse_existing_legacy_clearance_sequence_when_invoice_status_turns_positive() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138211", "财务员结清补票", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138211", "Pass@1234");

        MockMultipartFile uninvoicedFile = new MockMultipartFile(
                "file",
                "付清清单(原表).xls",
                "application/vnd.ms-excel",
                sampleLegacyPaymentClearanceWorkbookForInvoiceStatusUpgrade(""));
        MockMultipartHttpServletRequestBuilder firstImportRequest = multipart("/api/finance/payment-clearances/import")
                .file(uninvoicedFile);
        firstImportRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(firstImportRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(1)))
                .andExpect(jsonPath("$.importedVouchers", is(1)))
                .andExpect(jsonPath("$.importedPayments", is(1)))
                .andExpect(jsonPath("$.importedReceipts", is(0)))
                .andExpect(jsonPath("$.skippedRows", is(0)))
                .andExpect(jsonPath("$.rows", hasSize(1)))
                .andExpect(jsonPath("$.rows[0].voucherNo", is("AP-LEGACY-2026-001")))
                .andExpect(jsonPath("$.rows[0].paymentNo", is("PAY-LEGACY-2026-001")))
                .andExpect(jsonPath("$.rows[0].receiptNo").isEmpty());

        MockMultipartFile invoicedFile = new MockMultipartFile(
                "file",
                "付清清单(原表).xls",
                "application/vnd.ms-excel",
                sampleLegacyPaymentClearanceWorkbookForInvoiceStatusUpgrade("已开"));
        MockMultipartHttpServletRequestBuilder secondImportRequest = multipart("/api/finance/payment-clearances/import")
                .file(invoicedFile);
        secondImportRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(secondImportRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(1)))
                .andExpect(jsonPath("$.importedVouchers", is(0)))
                .andExpect(jsonPath("$.importedPayments", is(0)))
                .andExpect(jsonPath("$.importedReceipts", is(1)))
                .andExpect(jsonPath("$.skippedRows", is(0)))
                .andExpect(jsonPath("$.rows", hasSize(1)))
                .andExpect(jsonPath("$.rows[0].voucherNo", is("AP-LEGACY-2026-001")))
                .andExpect(jsonPath("$.rows[0].paymentNo", is("PAY-LEGACY-2026-001")))
                .andExpect(jsonPath("$.rows[0].receiptNo", is("IR-LEGACY-2026-001")));

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expenseVouchers", hasSize(1)))
                .andExpect(jsonPath("$.payments", hasSize(1)))
                .andExpect(jsonPath("$.invoiceReceipts", hasSize(1)))
                .andExpect(jsonPath("$.invoiceReceipts[0].receiptNo", is("IR-LEGACY-2026-001")))
                .andExpect(jsonPath("$.invoiceReceipts[0].relatedVoucherNo", is("AP-LEGACY-2026-001")));
    }

    @Test
    void should_backfill_vouchers_and_payments_after_invoice_receipt_history_import() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138206", "财务员历史补录", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138206", "Pass@1234");

        MockMultipartFile receiptImportFile = new MockMultipartFile(
                "file",
                "付清清单(原表).xls",
                "application/vnd.ms-excel",
                sampleLegacyInvoiceReceiptImportWorkbook());
        MockMultipartHttpServletRequestBuilder receiptImportRequest = multipart("/api/finance/invoice-receipts/import")
                .file(receiptImportFile);
        receiptImportRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(receiptImportRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.importedReceipts", is(2)));

        MockMultipartFile paymentImportFile = new MockMultipartFile(
                "file",
                "付清清单(原表).xls",
                "application/vnd.ms-excel",
                sampleLegacyInvoiceReceiptImportWorkbook());
        MockMultipartHttpServletRequestBuilder paymentImportRequest = multipart("/api/finance/payment-clearances/import")
                .file(paymentImportFile);
        paymentImportRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(paymentImportRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.importedVouchers", is(3)))
                .andExpect(jsonPath("$.importedPayments", is(3)))
                .andExpect(jsonPath("$.importedReceipts", is(0)))
                .andExpect(jsonPath("$.skippedRows", is(0)));

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expenseVouchers", hasSize(3)))
                .andExpect(jsonPath("$.payments", hasSize(3)))
                .andExpect(jsonPath("$.invoiceReceipts", hasSize(2)));
    }

    @Test
    void should_not_duplicate_invoice_receipt_history_when_sheet_name_or_row_order_changes() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138207", "财务员幂等导入", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138207", "Pass@1234");

        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                "付清清单(原表).xls",
                "application/vnd.ms-excel",
                sampleLegacyInvoiceReceiptImportWorkbook());
        MockMultipartHttpServletRequestBuilder firstImportRequest = multipart("/api/finance/invoice-receipts/import")
                .file(importFile);
        firstImportRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(firstImportRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.importedReceipts", is(2)));

        MockMultipartFile reorderedFile = new MockMultipartFile(
                "file",
                "付清清单(原表).xls",
                "application/vnd.ms-excel",
                sampleLegacyInvoiceReceiptImportWorkbookWithMovedRows());
        MockMultipartHttpServletRequestBuilder secondImportRequest = multipart("/api/finance/invoice-receipts/import")
                .file(reorderedFile);
        secondImportRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(secondImportRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.importedReceipts", is(0)))
                .andExpect(jsonPath("$.skippedRows", is(3)));
    }

    @Test
    void should_not_import_invoice_receipts_for_non_positive_invoice_status_markers() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138208", "财务员开票状态校验", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138208", "Pass@1234");

        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                "付清清单(原表).xls",
                "application/vnd.ms-excel",
                sampleLegacyInvoiceReceiptImportWorkbookWithNegativeInvoiceStatuses());
        MockMultipartHttpServletRequestBuilder importRequest = multipart("/api/finance/invoice-receipts/import")
                .file(importFile);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(4)))
                .andExpect(jsonPath("$.importedReceipts", is(0)))
                .andExpect(jsonPath("$.skippedRows", is(4)))
                .andExpect(jsonPath("$.receipts", hasSize(0)));

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.invoiceReceipts", hasSize(0)));
    }

    @Test
    void should_keep_distinct_legacy_rows_with_same_vendor_date_and_amount_when_context_differs() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138212", "财务员同额多笔导入", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138212", "Pass@1234");

        MockMultipartFile receiptImportFile = new MockMultipartFile(
                "file",
                "付清清单(原表).xls",
                "application/vnd.ms-excel",
                sampleLegacyPaymentClearanceWorkbookWithSameAmountDifferentContext());
        MockMultipartHttpServletRequestBuilder receiptImportRequest = multipart("/api/finance/invoice-receipts/import")
                .file(receiptImportFile);
        receiptImportRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(receiptImportRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(2)))
                .andExpect(jsonPath("$.importedReceipts", is(2)))
                .andExpect(jsonPath("$.skippedRows", is(0)))
                .andExpect(jsonPath("$.receipts", hasSize(2)))
                .andExpect(jsonPath("$.receipts[0].receiptNo", is("IR-LEGACY-2026-001")))
                .andExpect(jsonPath("$.receipts[1].receiptNo", is("IR-LEGACY-2026-002")));

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.invoiceReceipts", hasSize(2)));

        MockMultipartFile clearanceImportFile = new MockMultipartFile(
                "file",
                "付清清单(原表).xls",
                "application/vnd.ms-excel",
                sampleLegacyPaymentClearanceWorkbookWithSameAmountDifferentContext());
        MockMultipartHttpServletRequestBuilder clearanceImportRequest = multipart("/api/finance/payment-clearances/import")
                .file(clearanceImportFile);
        clearanceImportRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(clearanceImportRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(2)))
                .andExpect(jsonPath("$.importedVouchers", is(2)))
                .andExpect(jsonPath("$.importedPayments", is(2)))
                .andExpect(jsonPath("$.importedReceipts", is(0)))
                .andExpect(jsonPath("$.skippedRows", is(0)))
                .andExpect(jsonPath("$.rows", hasSize(2)))
                .andExpect(jsonPath("$.rows[0].voucherNo", is("AP-LEGACY-2026-001")))
                .andExpect(jsonPath("$.rows[0].paymentNo", is("PAY-LEGACY-2026-001")))
                .andExpect(jsonPath("$.rows[0].receiptNo", is("IR-LEGACY-2026-001")))
                .andExpect(jsonPath("$.rows[1].voucherNo", is("AP-LEGACY-2026-002")))
                .andExpect(jsonPath("$.rows[1].paymentNo", is("PAY-LEGACY-2026-002")))
                .andExpect(jsonPath("$.rows[1].receiptNo", is("IR-LEGACY-2026-002")));

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expenseVouchers", hasSize(2)))
                .andExpect(jsonPath("$.payments", hasSize(2)))
                .andExpect(jsonPath("$.invoiceReceipts", hasSize(2)));
    }

    @Test
    void should_import_internal_account_payment_history_from_workbook() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138213", "财务员付款记录导入", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138213", "Pass@1234");

        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                "内帐模板.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                sampleInternalAccountPaymentImportWorkbook());
        MockMultipartHttpServletRequestBuilder importRequest = multipart("/api/finance/payments/import")
                .file(importFile);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(2)))
                .andExpect(jsonPath("$.importedPayments", is(2)))
                .andExpect(jsonPath("$.skippedRows", is(0)))
                .andExpect(jsonPath("$.payments", hasSize(2)))
                .andExpect(jsonPath("$.payments[0].paymentNo", is("PAY-INNER-2026-001")))
                .andExpect(jsonPath("$.payments[0].relatedVoucherNo", is("INNER-PAY-2026-001")))
                .andExpect(jsonPath("$.payments[0].note", is("历史导入内账付款[⑥ 付款记录 第3行]；付款方式:银行转账；订单号:DD2026-003；备注:首付款")))
                .andExpect(jsonPath("$.payments[1].paymentNo", is("PAY-INNER-2026-002")))
                .andExpect(jsonPath("$.payments[1].relatedVoucherNo", is("INNER-PAY-2026-002")))
                .andExpect(jsonPath("$.payments[1].note", is("历史导入内账付款[⑥ 付款记录 第4行]；付款方式:承兑；订单号:DD2026-004；备注:尾款")));

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(2)))
                .andExpect(jsonPath("$.importedPayments", is(0)))
                .andExpect(jsonPath("$.skippedRows", is(2)))
                .andExpect(jsonPath("$.payments", hasSize(0)));

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.paidAmount", is("22000.00")))
                .andExpect(jsonPath("$.payments", hasSize(2)))
                .andExpect(jsonPath("$.payments[0].paymentNo", is("PAY-INNER-2026-002")))
                .andExpect(jsonPath("$.payments[0].relatedVoucherNo", is("INNER-PAY-2026-002")))
                .andExpect(jsonPath("$.payments[1].paymentNo", is("PAY-INNER-2026-001")))
                .andExpect(jsonPath("$.payments[1].relatedVoucherNo", is("INNER-PAY-2026-001")));
    }

    @Test
    void should_render_finance_payment_ledger_printable_html() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138234", "财务员付款台账打印", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138234", "Pass@1234");

        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                "内帐模板.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                sampleInternalAccountPaymentImportWorkbook());
        MockMultipartHttpServletRequestBuilder importRequest = multipart("/api/finance/payments/import")
                .file(importFile);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/finance-workbench/payments-print")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        org.hamcrest.Matchers.containsString(MediaType.TEXT_HTML_VALUE)))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("付款台账打印")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("付款台账")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("PAY-INNER-2026-001")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("PAY-INNER-2026-002")));
    }

    @Test
    void should_render_finance_receipt_ledger_printable_html() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138235", "财务员收款台账打印", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138235", "Pass@1234");

        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                "内帐模板.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                sampleInternalAccountReceiptImportWorkbook());
        MockMultipartHttpServletRequestBuilder importRequest = multipart("/api/finance/receipts/import")
                .file(importFile);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/finance-workbench/receipts-print")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        org.hamcrest.Matchers.containsString(MediaType.TEXT_HTML_VALUE)))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("收款台账打印")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("收款台账")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("REC-INNER-2026-001")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("REC-INNER-2026-002")));
    }

    @Test
    void should_render_finance_invoice_receipt_ledger_printable_html() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138240", "财务员收票台账打印", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138240", "Pass@1234");

        mockMvc.perform(post("/api/finance/invoice-receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiptNo": "IR-PRINT-2026-001",
                                  "vendorName": "外协加工厂收票打印一",
                                  "relatedVoucherNo": "AP-PRINT-2026-001",
                                  "receiptDate": "2026-03-18",
                                  "amount": 100,
                                  "note": "首笔收票打印"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/invoice-receipts")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "receiptNo": "IR-PRINT-2026-002",
                                  "vendorName": "外协加工厂收票打印二",
                                  "relatedVoucherNo": "AP-PRINT-2026-002",
                                  "receiptDate": "2026-04-06",
                                  "amount": 280.50,
                                  "note": "第二笔收票打印"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/finance-workbench/invoice-receipts-print")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        org.hamcrest.Matchers.containsString(MediaType.TEXT_HTML_VALUE)))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("收票台账打印")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("收票台账")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("IR-PRINT-2026-001")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("IR-PRINT-2026-002")));
    }

    @Test
    void should_render_finance_invoice_ledger_printable_html() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138237", "业务员开票台账打印", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138236", "财务员开票台账打印", List.of("FINANCE"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138237", "Pass@1234");
        LoginResponse financeLogin = loginWithPassword("13800138236", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO2026-INV-001",
                                  "customerCode": "CUST-INV-001",
                                  "salesperson": "业务员开票台账打印",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-INV-001",
                                      "orderedQty": 100,
                                      "unitPrice": 128
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO2026-INV-002",
                                  "customerCode": "CUST-INV-002",
                                  "salesperson": "业务员开票台账打印",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-INV-002",
                                      "orderedQty": 200,
                                      "unitPrice": 128
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/invoices")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "invoiceNo": "INV-INNER-2026-001",
                                  "salesOrderNo": "SO2026-INV-001",
                                  "customerCode": "CUST-INV-001",
                                  "invoiceDate": "2026-03-18",
                                  "amount": 12800,
                                  "note": "三月首笔开票"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/finance/invoices")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "invoiceNo": "INV-INNER-2026-002",
                                  "salesOrderNo": "SO2026-INV-002",
                                  "customerCode": "CUST-INV-002",
                                  "invoiceDate": "2026-04-02",
                                  "amount": 25600,
                                  "note": "四月补开发票"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/finance-workbench/invoices-print")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        org.hamcrest.Matchers.containsString(MediaType.TEXT_HTML_VALUE)))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("开票台账打印")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("开票台账")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("INV-INNER-2026-001")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("INV-INNER-2026-002")));
    }

    @Test
    void should_render_finance_acceptance_ledger_printable_html() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138238", "财务员承兑台账打印", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138238", "Pass@1234");

        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                "内帐模板.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                sampleInternalAccountAcceptanceImportWorkbook());
        MockMultipartHttpServletRequestBuilder importRequest = multipart("/api/finance/acceptances/import")
                .file(importFile);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/finance-workbench/acceptances-print")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        org.hamcrest.Matchers.containsString(MediaType.TEXT_HTML_VALUE)))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("承兑台账打印")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("承兑台账")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("ACC-INNER-2026-001")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("ACC-INNER-2026-002")));
    }

    @Test
    void should_render_finance_rework_settlement_ledger_printable_html() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138255", "业务员返工核销台账打印", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138256", "跟单员返工核销台账打印", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138257", "财务员返工核销台账打印", List.of("FINANCE"), List.of());
        approvePendingUser(adminToken, "13800138258", "老板返工核销台账打印", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138255", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138256", "Pass@1234");
        LoginResponse financeLogin = loginWithPassword("13800138257", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800138258", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-FINANCE-REWORK-PRINT-001",
                                  "customerCode": "CUST-FINANCE-REWORK-PRINT",
                                  "salesperson": "业务员返工核销台账打印",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-FINANCE-REWORK-PRINT-001",
                                      "orderedQty": 100,
                                      "unitPrice": 45
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-FINANCE-REWORK-PRINT-001", "理单已完成，准备打印返工核销台账");

        mockMvc.perform(post("/api/sales-orders/SO-FINANCE-REWORK-PRINT-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-FINANCE-REWORK-PRINT-001",
                                  "embryoDetailNo": "EMB-FINANCE-REWORK-PRINT-001",
                                  "merchandiser": "跟单员返工核销台账打印",
                                  "note": "老板返工核销台账打印正式下达"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks", hasSize(1)));

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "返工核销打印染厂",
                                  "batchNo": "FIN-REWORK-PRINT-001",
                                  "inputQty": 138,
                                  "outputQty": 126,
                                  "processingFee": 365.4,
                                  "note": "用于返工核销打印测试"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 12,
                                  "note": "返工核销打印"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reworkNo", is("RW-001")));

        mockMvc.perform(put("/api/production-tasks/PT-001/process-reworks/RW-001/return")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("RETURNED")));

        mockMvc.perform(post("/api/finance/rework-settlements")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "settlementNo": "RWS-REWORK-PRINT-001",
                                  "reworkNo": "RW-001",
                                  "settlementDate": "2026-06-18",
                                  "note": "返工核销打印已核销"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/finance-workbench/rework-settlements-print")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        org.hamcrest.Matchers.containsString(MediaType.TEXT_HTML_VALUE)))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("返工核销台账打印")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("返工核销台账")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("RWS-REWORK-PRINT-001")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("RW-001")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("FIN-REWORK-PRINT-001")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("34.80")));
    }

    @Test
    void should_export_finance_rework_settlement_ledger_workbook() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();

        approvePendingUser(adminToken, "13800138259", "业务员返工核销导出", List.of("SALES"), List.of());
        approvePendingUser(adminToken, "13800138260", "跟单员返工核销导出", List.of("MERCHANDISER"), List.of());
        approvePendingUser(adminToken, "13800138261", "财务员返工核销导出", List.of("FINANCE"), List.of());
        approvePendingUser(adminToken, "13800138262", "老板返工核销导出", List.of("BOSS"), List.of());

        LoginResponse salesLogin = loginWithPassword("13800138259", "Pass@1234");
        LoginResponse merchLogin = loginWithPassword("13800138260", "Pass@1234");
        LoginResponse financeLogin = loginWithPassword("13800138261", "Pass@1234");
        LoginResponse bossLogin = loginWithPassword("13800138262", "Pass@1234");

        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "SO-FINANCE-REWORK-EXPORT-001",
                                  "customerCode": "CUST-FINANCE-REWORK-EXPORT",
                                  "salesperson": "业务员返工核销导出",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-FINANCE-REWORK-EXPORT-001",
                                      "orderedQty": 100,
                                      "unitPrice": 45
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated());

        confirmPlanning(adminToken, "SO-FINANCE-REWORK-EXPORT-001", "理单已完成，准备导出返工核销台账");

        mockMvc.perform(post("/api/sales-orders/SO-FINANCE-REWORK-EXPORT-001/production-assignments")
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-FINANCE-REWORK-EXPORT-001",
                                  "embryoDetailNo": "EMB-FINANCE-REWORK-EXPORT-001",
                                  "merchandiser": "跟单员返工核销导出",
                                  "note": "老板返工核销导出正式下达"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks", hasSize(1)));

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "返工核销导出染厂",
                                  "batchNo": "FIN-REWORK-EXPORT-001",
                                  "inputQty": 138,
                                  "outputQty": 126,
                                  "processingFee": 365.4,
                                  "note": "用于返工核销导出测试"
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports/PR-001/reworks")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "reworkQty": 12,
                                  "note": "返工核销导出"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reworkNo", is("RW-001")));

        mockMvc.perform(put("/api/production-tasks/PT-001/process-reworks/RW-001/return")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("RETURNED")));

        mockMvc.perform(post("/api/finance/rework-settlements")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "settlementNo": "RWS-REWORK-EXPORT-001",
                                  "reworkNo": "RW-001",
                                  "settlementDate": "2026-06-18",
                                  "note": "返工核销导出已核销"
                                }
                                """))
                .andExpect(status().isCreated());

        MvcResult exportResult = mockMvc.perform(get("/api/finance-workbench/rework-settlements-workbook")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        org.hamcrest.Matchers.containsString("2026-rework-settlements.xlsx")))
                .andReturn();

        try (var workbook = WorkbookFactory.create(
                new ByteArrayInputStream(exportResult.getResponse().getContentAsByteArray()))) {
            org.junit.jupiter.api.Assertions.assertEquals(1, workbook.getNumberOfSheets());
            org.junit.jupiter.api.Assertions.assertEquals("返工核销台账", workbook.getSheetName(0));

            Sheet sheet = workbook.getSheet("返工核销台账");
            org.junit.jupiter.api.Assertions.assertEquals("核销单号", sheet.getRow(0).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("RWS-REWORK-EXPORT-001", sheet.getRow(1).getCell(0).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("RW-001", sheet.getRow(1).getCell(1).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("PT-001", sheet.getRow(1).getCell(2).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("PR-001", sheet.getRow(1).getCell(3).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("DYEING", sheet.getRow(1).getCell(4).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("返工核销导出染厂", sheet.getRow(1).getCell(6).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("FIN-REWORK-EXPORT-001", sheet.getRow(1).getCell(7).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("12.00", sheet.getRow(1).getCell(8).getStringCellValue());
            org.junit.jupiter.api.Assertions.assertEquals("34.80", sheet.getRow(1).getCell(9).getStringCellValue());
        }
    }

    @Test
    void should_render_internal_account_summary_printable_html() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138239", "财务员内账汇总打印", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138239", "Pass@1234");

        MockMultipartFile paymentImportFile = new MockMultipartFile(
                "file",
                "内帐模板.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                sampleInternalAccountPaymentImportWorkbook());
        MockMultipartHttpServletRequestBuilder paymentImportRequest = multipart("/api/finance/payments/import")
                .file(paymentImportFile);
        paymentImportRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });
        mockMvc.perform(paymentImportRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated());

        MockMultipartFile receiptImportFile = new MockMultipartFile(
                "file",
                "内帐模板.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                sampleInternalAccountReceiptImportWorkbook());
        MockMultipartHttpServletRequestBuilder receiptImportRequest = multipart("/api/finance/receipts/import")
                .file(receiptImportFile);
        receiptImportRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });
        mockMvc.perform(receiptImportRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/finance-workbench/internal-account-summary-print")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        org.hamcrest.Matchers.containsString(MediaType.TEXT_HTML_VALUE)))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("内账汇总打印")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("内账汇总")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("2026")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString("0.00")));
    }

    @Test
    void should_import_internal_account_receipt_history_from_workbook() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138214", "财务员收款记录导入", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138214", "Pass@1234");

        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                "内帐模板.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                sampleInternalAccountReceiptImportWorkbook());
        MockMultipartHttpServletRequestBuilder importRequest = multipart("/api/finance/receipts/import")
                .file(importFile);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(2)))
                .andExpect(jsonPath("$.importedReceipts", is(2)))
                .andExpect(jsonPath("$.skippedRows", is(0)))
                .andExpect(jsonPath("$.receipts", hasSize(2)))
                .andExpect(jsonPath("$.receipts[0].receiptNo", is("REC-INNER-2026-001")))
                .andExpect(jsonPath("$.receipts[0].relatedInvoiceNo", is("INNER-REC-2026-001")))
                .andExpect(jsonPath("$.receipts[0].note", is("历史导入内账收款[⑦ 收款记录 第3行]；收款方式:银行转账；订单号:SO2026-003；备注:预收货款")))
                .andExpect(jsonPath("$.receipts[1].receiptNo", is("REC-INNER-2026-002")))
                .andExpect(jsonPath("$.receipts[1].relatedInvoiceNo", is("INNER-REC-2026-002")))
                .andExpect(jsonPath("$.receipts[1].note", is("历史导入内账收款[⑦ 收款记录 第4行]；收款方式:承兑；订单号:SO2026-004；备注:尾款到账")));

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(2)))
                .andExpect(jsonPath("$.importedReceipts", is(0)))
                .andExpect(jsonPath("$.skippedRows", is(2)))
                .andExpect(jsonPath("$.receipts", hasSize(0)));

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.receivedAmount", is("60000.00")))
                .andExpect(jsonPath("$.receipts", hasSize(2)))
                .andExpect(jsonPath("$.receipts[0].receiptNo", is("REC-INNER-2026-002")))
                .andExpect(jsonPath("$.receipts[0].relatedInvoiceNo", is("INNER-REC-2026-002")))
                .andExpect(jsonPath("$.receipts[1].receiptNo", is("REC-INNER-2026-001")))
                .andExpect(jsonPath("$.receipts[1].relatedInvoiceNo", is("INNER-REC-2026-001")));
    }

    @Test
    void should_import_internal_account_acceptance_history_from_workbook() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138215", "财务员承兑记录导入", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138215", "Pass@1234");

        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                "内帐模板.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                sampleInternalAccountAcceptanceImportWorkbook());
        MockMultipartHttpServletRequestBuilder importRequest = multipart("/api/finance/acceptances/import")
                .file(importFile);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(2)))
                .andExpect(jsonPath("$.importedAcceptances", is(2)))
                .andExpect(jsonPath("$.skippedRows", is(0)))
                .andExpect(jsonPath("$.acceptances", hasSize(2)))
                .andExpect(jsonPath("$.acceptances[0].acceptanceNo", is("ACC-INNER-2026-001")))
                .andExpect(jsonPath("$.acceptances[0].relatedInvoiceNo", is("INNER-ACC-2026-001")))
                .andExpect(jsonPath("$.acceptances[0].note", is("历史导入内账承兑[⑧ 承兑汇票台账 第3行]；出票日期:2026-05-09；付款企业:绍兴付款企业A；收据号(付):FK-001；收款企业:绍兴收款企业A；收据号(收):SK-001；票号:PH-001；出票银行:中国银行；备注:首张承兑")))
                .andExpect(jsonPath("$.acceptances[1].acceptanceNo", is("ACC-INNER-2026-002")))
                .andExpect(jsonPath("$.acceptances[1].relatedInvoiceNo", is("INNER-ACC-2026-002")))
                .andExpect(jsonPath("$.acceptances[1].note", is("历史导入内账承兑[⑧ 承兑汇票台账 第4行]；出票日期:2026-05-10；付款企业:湖州付款企业B；收据号(付):FK-002；收款企业:湖州收款企业B；收据号(收):SK-002；票号:PH-002；出票银行:工商银行；备注:第二张承兑")));

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(2)))
                .andExpect(jsonPath("$.importedAcceptances", is(0)))
                .andExpect(jsonPath("$.skippedRows", is(2)))
                .andExpect(jsonPath("$.acceptances", hasSize(0)));

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.summary.acceptanceAmount", is("75000.00")))
                .andExpect(jsonPath("$.acceptances", hasSize(2)))
                .andExpect(jsonPath("$.acceptances[0].acceptanceNo", is("ACC-INNER-2026-002")))
                .andExpect(jsonPath("$.acceptances[0].relatedInvoiceNo", is("INNER-ACC-2026-002")))
                .andExpect(jsonPath("$.acceptances[1].acceptanceNo", is("ACC-INNER-2026-001")))
                .andExpect(jsonPath("$.acceptances[1].relatedInvoiceNo", is("INNER-ACC-2026-001")));
    }

    @Test
    void should_import_internal_account_raw_material_purchase_history_from_workbook() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138216", "财务员原料采购导入", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138216", "Pass@1234");

        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                "内帐模板.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                sampleInternalAccountRawMaterialPurchaseImportWorkbook());
        MockMultipartHttpServletRequestBuilder importRequest = multipart("/api/finance/raw-material-purchases/import")
                .file(importFile);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(2)))
                .andExpect(jsonPath("$.importedPurchases", is(2)))
                .andExpect(jsonPath("$.skippedRows", is(0)))
                .andExpect(jsonPath("$.purchases", hasSize(2)))
                .andExpect(jsonPath("$.purchases[0].purchaseNo", is("RMP-INNER-2026-001")))
                .andExpect(jsonPath("$.purchases[0].supplierName", is("如鹏")))
                .andExpect(jsonPath("$.purchases[0].specification", is("T32S")))
                .andExpect(jsonPath("$.purchases[0].quantityPieces", is("3")))
                .andExpect(jsonPath("$.purchases[0].weightKg", is("75.00")))
                .andExpect(jsonPath("$.purchases[0].unitPrice", is("11.50")))
                .andExpect(jsonPath("$.purchases[0].amount", is("862.50")))
                .andExpect(jsonPath("$.purchases[0].orderNo", is("DD2026-001")))
                .andExpect(jsonPath("$.purchases[0].note", is("历史导入原料采购[① 原料采购记录 第3行]；备注:九同/信升")))
                .andExpect(jsonPath("$.purchases[1].purchaseNo", is("RMP-INNER-2026-002")))
                .andExpect(jsonPath("$.purchases[1].supplierName", is("坦兴")))
                .andExpect(jsonPath("$.purchases[1].specification", is("T40S")))
                .andExpect(jsonPath("$.purchases[1].quantityPieces", is("5")))
                .andExpect(jsonPath("$.purchases[1].weightKg", is("125.00")))
                .andExpect(jsonPath("$.purchases[1].unitPrice", is("12.40")))
                .andExpect(jsonPath("$.purchases[1].amount", is("1550.00")))
                .andExpect(jsonPath("$.purchases[1].orderNo", is("DD2026-002")))
                .andExpect(jsonPath("$.purchases[1].note", is("历史导入原料采购[① 原料采购记录 第4行]；备注:琨龙/顺龙")));

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(2)))
                .andExpect(jsonPath("$.importedPurchases", is(0)))
                .andExpect(jsonPath("$.skippedRows", is(2)))
                .andExpect(jsonPath("$.purchases", hasSize(0)));

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rawMaterialPurchases", hasSize(2)))
                .andExpect(jsonPath("$.rawMaterialPurchases[0].purchaseNo", is("RMP-INNER-2026-002")))
                .andExpect(jsonPath("$.rawMaterialPurchases[0].supplierName", is("坦兴")))
                .andExpect(jsonPath("$.rawMaterialPurchases[1].purchaseNo", is("RMP-INNER-2026-001")))
                .andExpect(jsonPath("$.rawMaterialPurchases[1].supplierName", is("如鹏")));
    }

    @Test
    void should_import_internal_account_greige_fabric_history_from_workbook() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138217", "财务员坯布导入", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138217", "Pass@1234");

        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                "内帐模板.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                sampleInternalAccountGreigeFabricImportWorkbook());
        MockMultipartHttpServletRequestBuilder importRequest = multipart("/api/finance/greige-fabrics/import")
                .file(importFile);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(2)))
                .andExpect(jsonPath("$.importedRecords", is(2)))
                .andExpect(jsonPath("$.skippedRows", is(0)))
                .andExpect(jsonPath("$.records", hasSize(2)))
                .andExpect(jsonPath("$.records[0].recordNo", is("GF-INNER-2026-001")))
                .andExpect(jsonPath("$.records[0].vendorName", is("侨泰克")))
                .andExpect(jsonPath("$.records[0].specification", is("75白+75阳")))
                .andExpect(jsonPath("$.records[0].packageCount", is("32")))
                .andExpect(jsonPath("$.records[0].weightKg", is("982.40")))
                .andExpect(jsonPath("$.records[0].unitPrice", is("1.50")))
                .andExpect(jsonPath("$.records[0].amount", is("1473.60")))
                .andExpect(jsonPath("$.records[0].orderNo", is("DD2026-003")))
                .andExpect(jsonPath("$.records[0].note", is("历史导入坯布记录[② 坯布记录 第3行]；备注:奥优/文景")))
                .andExpect(jsonPath("$.records[1].recordNo", is("GF-INNER-2026-002")))
                .andExpect(jsonPath("$.records[1].vendorName", is("宏兴")))
                .andExpect(jsonPath("$.records[1].specification", is("75黑丝")))
                .andExpect(jsonPath("$.records[1].packageCount", is("21")))
                .andExpect(jsonPath("$.records[1].weightKg", is("640.80")))
                .andExpect(jsonPath("$.records[1].unitPrice", is("1.62")))
                .andExpect(jsonPath("$.records[1].amount", is("1038.10")))
                .andExpect(jsonPath("$.records[1].orderNo", is("DD2026-004")))
                .andExpect(jsonPath("$.records[1].note", is("历史导入坯布记录[② 坯布记录 第4行]；备注:凯成/宏顺")));

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(2)))
                .andExpect(jsonPath("$.importedRecords", is(0)))
                .andExpect(jsonPath("$.skippedRows", is(2)))
                .andExpect(jsonPath("$.records", hasSize(0)));

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.greigeFabrics", hasSize(2)))
                .andExpect(jsonPath("$.greigeFabrics[0].recordNo", is("GF-INNER-2026-002")))
                .andExpect(jsonPath("$.greigeFabrics[0].vendorName", is("宏兴")))
                .andExpect(jsonPath("$.greigeFabrics[0].amount", is("1038.10")))
                .andExpect(jsonPath("$.greigeFabrics[1].recordNo", is("GF-INNER-2026-001")))
                .andExpect(jsonPath("$.greigeFabrics[1].vendorName", is("侨泰克")))
                .andExpect(jsonPath("$.greigeFabrics[1].amount", is("1473.60")));
    }

    @Test
    void should_import_internal_account_dyeing_processing_history_from_workbook() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138218", "财务员染色导入", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138218", "Pass@1234");

        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                "内帐模板.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                sampleInternalAccountDyeingProcessingImportWorkbook());
        MockMultipartHttpServletRequestBuilder importRequest = multipart("/api/finance/dyeing-processings/import")
                .file(importFile);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(2)))
                .andExpect(jsonPath("$.importedRecords", is(2)))
                .andExpect(jsonPath("$.skippedRows", is(0)))
                .andExpect(jsonPath("$.records", hasSize(2)))
                .andExpect(jsonPath("$.records[0].recordNo", is("DP-INNER-2026-001")))
                .andExpect(jsonPath("$.records[0].vendorName", is("绍肖")))
                .andExpect(jsonPath("$.records[0].fabricName", is("全涤德绒")))
                .andExpect(jsonPath("$.records[0].colorWithStyleNo", is("黑色SX6020")))
                .andExpect(jsonPath("$.records[0].packageCount", is("20")))
                .andExpect(jsonPath("$.records[0].weightKg", is("617.60")))
                .andExpect(jsonPath("$.records[0].unitPrice", is("8.00")))
                .andExpect(jsonPath("$.records[0].amount", is("4940.80")))
                .andExpect(jsonPath("$.records[0].orderNo", is("DD2026-003")))
                .andExpect(jsonPath("$.records[0].note", is("历史导入染色加工[③ 染色加工记录 第3行]；备注:绍肖/织界")))
                .andExpect(jsonPath("$.records[1].recordNo", is("DP-INNER-2026-002")))
                .andExpect(jsonPath("$.records[1].vendorName", is("泽平")))
                .andExpect(jsonPath("$.records[1].fabricName", is("全涤德绒")))
                .andExpect(jsonPath("$.records[1].colorWithStyleNo", is("白色SX6379")))
                .andExpect(jsonPath("$.records[1].packageCount", is("73")))
                .andExpect(jsonPath("$.records[1].weightKg", is("2169.10")))
                .andExpect(jsonPath("$.records[1].unitPrice", is("7.30")))
                .andExpect(jsonPath("$.records[1].amount", is("15834.43")))
                .andExpect(jsonPath("$.records[1].orderNo", is("DD2026-004")))
                .andExpect(jsonPath("$.records[1].note", is("历史导入染色加工[③ 染色加工记录 第4行]；备注:泽平/织界")));

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(2)))
                .andExpect(jsonPath("$.importedRecords", is(0)))
                .andExpect(jsonPath("$.skippedRows", is(2)))
                .andExpect(jsonPath("$.records", hasSize(0)));

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dyeingProcessings", hasSize(2)))
                .andExpect(jsonPath("$.dyeingProcessings[0].recordNo", is("DP-INNER-2026-002")))
                .andExpect(jsonPath("$.dyeingProcessings[0].vendorName", is("泽平")))
                .andExpect(jsonPath("$.dyeingProcessings[0].amount", is("15834.43")))
                .andExpect(jsonPath("$.dyeingProcessings[1].recordNo", is("DP-INNER-2026-001")))
                .andExpect(jsonPath("$.dyeingProcessings[1].vendorName", is("绍肖")))
                .andExpect(jsonPath("$.dyeingProcessings[1].amount", is("4940.80")));
    }

    @Test
    void should_import_internal_account_finishing_processing_history_from_workbook() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138226", "财务员后整理导入", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138226", "Pass@1234");

        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                "内帐模板.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                sampleInternalAccountFinishingProcessingImportWorkbook());
        MockMultipartHttpServletRequestBuilder importRequest = multipart("/api/finance/finishing-processings/import")
                .file(importFile);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(2)))
                .andExpect(jsonPath("$.importedRecords", is(2)))
                .andExpect(jsonPath("$.skippedRows", is(0)))
                .andExpect(jsonPath("$.records", hasSize(2)))
                .andExpect(jsonPath("$.records[0].recordNo", is("FP-INNER-2026-001")))
                .andExpect(jsonPath("$.records[0].vendorName", is("宏顺后整厂")))
                .andExpect(jsonPath("$.records[0].amount", is("2200.00")))
                .andExpect(jsonPath("$.records[1].recordNo", is("FP-INNER-2026-002")))
                .andExpect(jsonPath("$.records[1].vendorName", is("凯成后整")))
                .andExpect(jsonPath("$.records[1].unitPrice", is("3.5341")))
                .andExpect(jsonPath("$.records[1].amount", is("1840.05")));

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.finishingProcessings", hasSize(2)))
                .andExpect(jsonPath("$.finishingProcessings[0].vendorName", is("凯成后整")))
                .andExpect(jsonPath("$.finishingProcessings[0].unitPrice", is("3.5341")))
                .andExpect(jsonPath("$.finishingProcessings[0].amount", is("1840.05")))
                .andExpect(jsonPath("$.finishingProcessings[1].vendorName", is("宏顺后整厂")))
                .andExpect(jsonPath("$.finishingProcessings[1].amount", is("2200.00")));
    }

    @Test
    void should_import_internal_account_composite_processing_history_from_workbook() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138227", "财务员复合导入", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138227", "Pass@1234");

        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                "内帐模板.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                sampleInternalAccountCompositeProcessingImportWorkbook());
        MockMultipartHttpServletRequestBuilder importRequest = multipart("/api/finance/composite-processings/import")
                .file(importFile);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(2)))
                .andExpect(jsonPath("$.importedRecords", is(2)))
                .andExpect(jsonPath("$.skippedRows", is(0)))
                .andExpect(jsonPath("$.records", hasSize(2)))
                .andExpect(jsonPath("$.records[0].recordNo", is("CP-INNER-2026-001")))
                .andExpect(jsonPath("$.records[0].vendorName", is("嘉和复合")))
                .andExpect(jsonPath("$.records[0].amount", is("2300.00")))
                .andExpect(jsonPath("$.records[1].recordNo", is("CP-INNER-2026-002")))
                .andExpect(jsonPath("$.records[1].vendorName", is("恒升复合厂")))
                .andExpect(jsonPath("$.records[1].amount", is("1650.60")));

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.compositeProcessings", hasSize(2)))
                .andExpect(jsonPath("$.compositeProcessings[0].vendorName", is("恒升复合厂")))
                .andExpect(jsonPath("$.compositeProcessings[0].amount", is("1650.60")))
                .andExpect(jsonPath("$.compositeProcessings[1].vendorName", is("嘉和复合")))
                .andExpect(jsonPath("$.compositeProcessings[1].amount", is("2300.00")));
    }

    @Test
    void should_page_finance_raw_material_purchases() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138216", "财务员原料采购导入", List.of("FINANCE"), List.of());
        LoginResponse financeLogin = loginWithPassword("13800138216", "Pass@1234");

        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                "内帐模板.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                sampleInternalAccountRawMaterialPurchaseImportWorkbook());
        MockMultipartHttpServletRequestBuilder importRequest = multipart("/api/finance/raw-material-purchases/import")
                .file(importFile);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });
        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/finance/raw-material-purchases/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .queryParam("period", "2026")
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items[0].purchaseNo", is("RMP-INNER-2026-002")));
    }

    @Test
    void should_page_finance_greige_fabrics() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138217", "财务员坯布导入", List.of("FINANCE"), List.of());
        LoginResponse financeLogin = loginWithPassword("13800138217", "Pass@1234");

        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                "内帐模板.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                sampleInternalAccountGreigeFabricImportWorkbook());
        MockMultipartHttpServletRequestBuilder importRequest = multipart("/api/finance/greige-fabrics/import")
                .file(importFile);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });
        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/finance/greige-fabrics/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .queryParam("period", "2026")
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items[0].recordNo", is("GF-INNER-2026-002")));
    }

    @Test
    void should_page_finance_dyeing_processings() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138218", "财务员染色导入", List.of("FINANCE"), List.of());
        LoginResponse financeLogin = loginWithPassword("13800138218", "Pass@1234");

        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                "内帐模板.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                sampleInternalAccountDyeingProcessingImportWorkbook());
        MockMultipartHttpServletRequestBuilder importRequest = multipart("/api/finance/dyeing-processings/import")
                .file(importFile);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });
        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/finance/dyeing-processings/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .queryParam("period", "2026")
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items[0].recordNo", is("DP-INNER-2026-002")));
    }

    @Test
    void should_page_finance_finishing_processings() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138226", "财务员后整理导入", List.of("FINANCE"), List.of());
        LoginResponse financeLogin = loginWithPassword("13800138226", "Pass@1234");

        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                "内帐模板.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                sampleInternalAccountFinishingProcessingImportWorkbook());
        MockMultipartHttpServletRequestBuilder importRequest = multipart("/api/finance/finishing-processings/import")
                .file(importFile);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });
        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/finance/finishing-processings/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .queryParam("period", "2026")
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items[0].vendorName", is("凯成后整")));
    }

    @Test
    void should_page_finance_composite_processings() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138227", "财务员复合导入", List.of("FINANCE"), List.of());
        LoginResponse financeLogin = loginWithPassword("13800138227", "Pass@1234");

        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                "内帐模板.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                sampleInternalAccountCompositeProcessingImportWorkbook());
        MockMultipartHttpServletRequestBuilder importRequest = multipart("/api/finance/composite-processings/import")
                .file(importFile);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });
        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/finance/composite-processings/page")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken()))
                        .queryParam("period", "2026")
                        .queryParam("page", "1")
                        .queryParam("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", is(2)))
                .andExpect(jsonPath("$.totalPages", is(2)))
                .andExpect(jsonPath("$.items[0].vendorName", is("恒升复合厂")));
    }

    @Test
    void should_keep_dyeing_processing_import_atomic_when_later_row_breaks_persistence() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138224", "财务员染色原子", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138224", "Pass@1234");

        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                "内帐模板.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                sampleInternalAccountDyeingProcessingImportWorkbookWithOverlongOrderNo());
        MockMultipartHttpServletRequestBuilder importRequest = multipart("/api/finance/dyeing-processings/import")
                .file(importFile);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is("INVALID_REQUEST")));

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dyeingProcessings", hasSize(0)));
    }

    @Test
    void should_import_dyeing_processing_history_with_long_remark_without_note_overflow() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138225", "财务员染色备注", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138225", "Pass@1234");

        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                "内帐模板.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                sampleInternalAccountDyeingProcessingImportWorkbookWithLongRemark());
        MockMultipartHttpServletRequestBuilder importRequest = multipart("/api/finance/dyeing-processings/import")
                .file(importFile);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(1)))
                .andExpect(jsonPath("$.importedRecords", is(1)))
                .andExpect(jsonPath("$.records", hasSize(1)))
                .andExpect(jsonPath("$.records[0].recordNo", is("DP-INNER-2026-001")))
                .andExpect(jsonPath("$.records[0].note").isNotEmpty());

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dyeingProcessings", hasSize(1)))
                .andExpect(jsonPath("$.dyeingProcessings[0].recordNo", is("DP-INNER-2026-001")))
                .andExpect(jsonPath("$.dyeingProcessings[0].note").isNotEmpty());
    }

    @Test
    void should_skip_duplicate_dyeing_processing_import_with_long_truncated_remark() throws Exception {
        String adminToken = loginWithPassword("13900000000", "Admin@123").accessToken();
        approvePendingUser(adminToken, "13800138228", "财务员染色幂等", List.of("FINANCE"), List.of());

        LoginResponse financeLogin = loginWithPassword("13800138228", "Pass@1234");

        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                "内帐模板.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                sampleInternalAccountDyeingProcessingImportWorkbookWithLongRemark());
        MockMultipartHttpServletRequestBuilder importRequest = multipart("/api/finance/dyeing-processings/import")
                .file(importFile);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(1)))
                .andExpect(jsonPath("$.importedRecords", is(1)))
                .andExpect(jsonPath("$.skippedRows", is(0)))
                .andExpect(jsonPath("$.records", hasSize(1)));

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalRows", is(1)))
                .andExpect(jsonPath("$.importedRecords", is(0)))
                .andExpect(jsonPath("$.skippedRows", is(1)))
                .andExpect(jsonPath("$.records", hasSize(0)));

        mockMvc.perform(get("/api/finance-workbench")
                        .queryParam("period", "2026")
                        .header(HttpHeaders.AUTHORIZATION, bearer(financeLogin.accessToken())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dyeingProcessings", hasSize(1)));
    }

    private Long approvePendingUser(
            String adminToken,
            String phone,
            String displayName,
            List<String> roles,
            List<String> warehouseCodes) throws Exception {
        registerPendingUser(phone, "Pass@1234");
        Long userId = pendingUserId(adminToken, phone);
        mockMvc.perform(post("/api/admin/users/{userId}/approve", userId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "displayName": "%s",
                                  "roles": %s,
                                  "warehouseCodes": %s
                                }
                                """.formatted(
                                        displayName,
                                        objectMapper.writeValueAsString(roles),
                                        objectMapper.writeValueAsString(warehouseCodes))))
                .andExpect(status().isOk());
        return userId;
    }

    private void confirmPlanning(String accessToken, String orderNo, String note) throws Exception {
        mockMvc.perform(post("/api/sales-orders/{orderNo}/planning-confirmations", orderNo)
                        .header(HttpHeaders.AUTHORIZATION, bearer(accessToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "note": "%s"
                                }
                                """.formatted(note)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderNo", is(orderNo)))
                .andExpect(jsonPath("$.status", is("PLANNED")));
    }

    private void createSalesOrderForPaging(String accessToken, String orderNo, String customerCode, String salesperson)
            throws Exception {
        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(accessToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "%s",
                                  "orderDate": "2026-06-20",
                                  "customerCode": "%s",
                                  "salesperson": "%s",
                                  "deliveryDueDate": "2026-07-20",
                                  "remark": "分页测试订单",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-%s",
                                      "productName": "分页布种",
                                      "colorName": "黑色",
                                      "colorCode": "PAGE-BLK",
                                      "orderedQty": 100,
                                      "unitPrice": 50
                                    }
                                  ]
                                }
                                """.formatted(orderNo, customerCode, salesperson, orderNo)))
                .andExpect(status().isCreated());
    }

    private void prepareSingleTaskForReworkScenario(
            String salesAccessToken,
            String clerkAccessToken,
            String merchAccessToken,
            String bossAccessToken,
            String orderNo,
            String customerCode,
            String salesperson,
            String clerkDisplayName,
            String merchandiser,
            String remark) throws Exception {
        mockMvc.perform(post("/api/sales-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearer(salesAccessToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "orderNo": "%s",
                                  "orderDate": "2026-06-14",
                                  "customerCode": "%s",
                                  "salesperson": "%s",
                                  "deliveryDueDate": "2026-07-14",
                                  "remark": "%s",
                                  "lines": [
                                    {
                                      "itemCode": "SKU-%s",
                                      "productName": "72F 三级鸟眼布",
                                      "colorName": "深蓝",
                                      "colorCode": "19-4025TCX",
                                      "orderedQty": 132,
                                      "unitPrice": 49
                                    }
                                  ]
                                }
                                """.formatted(orderNo, customerCode, salesperson, remark, orderNo)))
                .andExpect(status().isCreated());

        confirmPlanning(clerkAccessToken, orderNo, "返工场景理单确认");

        mockMvc.perform(post("/api/sales-orders/{orderNo}/production-assignments", orderNo)
                        .header(HttpHeaders.AUTHORIZATION, bearer(bossAccessToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lossRate": 0.08,
                                  "instructionSheetNo": "INS-%s",
                                  "embryoDetailNo": "EMB-%s",
                                  "merchandiser": "%s",
                                  "note": "返工场景下达"
                                }
                                """.formatted(orderNo, orderNo, merchandiser)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks[0].taskNo", is("PT-001")));

        mockMvc.perform(post("/api/production-tasks/PT-001/process-reports")
                        .header(HttpHeaders.AUTHORIZATION, bearer(merchAccessToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "processType": "DYEING",
                                  "outsourceFactory": "绍兴染整厂",
                                  "batchNo": "REC-LOT-02",
                                  "inputQty": 138,
                                  "outputQty": 126,
                                  "processingFee": 365.4,
                                  "note": "首缸回厂，待与染厂对账"
                                }
                                """))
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
                .andExpect(header().exists("X-Debug-Sms-Code"))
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

    private void markProcessReportReconciliationStatus(String taskNo, String reconciliationStatus) throws Exception {
        String json = jdbcTemplate.queryForObject(
                "select process_reports_json from production_tasks where task_no = ?",
                String.class,
                taskNo);
        ArrayNode reports = (ArrayNode) objectMapper.readTree(json);
        ObjectNode firstReport = (ObjectNode) reports.get(0);
        firstReport.put("reconciliationStatus", reconciliationStatus);
        jdbcTemplate.update(
                "update production_tasks set process_reports_json = ? where task_no = ?",
                objectMapper.writeValueAsString(reports),
                taskNo);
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
        return readLoginResponse(result);
    }

    private LoginResponse readLoginResponse(MvcResult result) throws Exception {
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return new LoginResponse(
                root.get("accessToken").asText(),
                root.get("refreshToken").asText());
    }

    private String bearer(String accessToken) {
        return "Bearer " + accessToken;
    }

    private void importFinanceHistoryWorkbook(
            String accessToken,
            String endpoint,
            String fileName,
            byte[] workbookBytes) throws Exception {
        MockMultipartFile importFile = new MockMultipartFile(
                "file",
                fileName,
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                workbookBytes);
        MockMultipartHttpServletRequestBuilder importRequest = multipart(endpoint)
                .file(importFile);
        importRequest.with(request -> {
            request.setMethod("POST");
            return request;
        });

        mockMvc.perform(importRequest.header(HttpHeaders.AUTHORIZATION, bearer(accessToken)))
                .andExpect(status().isCreated());
    }

    private byte[] sampleLegacyInvoiceReceiptImportWorkbook() throws Exception {
        try (HSSFWorkbook workbook = new HSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            var sheet = workbook.createSheet("2026");
            var titleRow = sheet.createRow(0);
            titleRow.createCell(0).setCellValue("26年付款收票清单");

            var headerRow = sheet.createRow(1);
            headerRow.createCell(0).setCellValue("付款日期");
            headerRow.createCell(1).setCellValue("收款抬头");
            headerRow.createCell(2).setCellValue("付款金额");
            headerRow.createCell(3).setCellValue("分类");
            headerRow.createCell(4).setCellValue("是否已开票");
            headerRow.createCell(5).setCellValue("备注");

            var row2 = sheet.createRow(2);
            row2.createCell(0).setCellValue("26.04.28");
            row2.createCell(1).setCellValue("织澜");
            row2.createCell(2).setCellValue("-43819.84");
            row2.createCell(3).setCellValue("货款");
            row2.createCell(4).setCellValue("已开");
            row2.createCell(5).setCellValue("嘉蕴再生回款");

            var row3 = sheet.createRow(3);
            row3.createCell(0).setCellValue("26.04.29");
            row3.createCell(1).setCellValue("宇悦");
            row3.createCell(2).setCellValue("-200000");
            row3.createCell(3).setCellValue("货款");
            row3.createCell(5).setCellValue("承兑");

            var row4 = sheet.createRow(4);
            row4.createCell(0).setCellValue("26.04.30");
            row4.createCell(1).setCellValue("泱泱");
            row4.createCell(2).setCellValue("-150000");
            row4.createCell(3).setCellValue("加工费");
            row4.createCell(4).setCellValue("已开");

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private byte[] sampleLegacyInvoiceReceiptImportWorkbookWithMovedRows() throws Exception {
        try (HSSFWorkbook workbook = new HSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            var sheet = workbook.createSheet("2026-重排");
            var titleRow = sheet.createRow(0);
            titleRow.createCell(0).setCellValue("26年付款收票清单");

            var headerRow = sheet.createRow(1);
            headerRow.createCell(0).setCellValue("付款日期");
            headerRow.createCell(1).setCellValue("收款抬头");
            headerRow.createCell(2).setCellValue("付款金额");
            headerRow.createCell(3).setCellValue("分类");
            headerRow.createCell(4).setCellValue("是否已开票");
            headerRow.createCell(5).setCellValue("备注");

            sheet.createRow(2);

            var row3 = sheet.createRow(3);
            row3.createCell(0).setCellValue("26.04.30");
            row3.createCell(1).setCellValue("泱泱");
            row3.createCell(2).setCellValue("-150000");
            row3.createCell(3).setCellValue("加工费");
            row3.createCell(4).setCellValue("已开");

            var row4 = sheet.createRow(4);
            row4.createCell(0).setCellValue("26.04.28");
            row4.createCell(1).setCellValue("织澜");
            row4.createCell(2).setCellValue("-43819.84");
            row4.createCell(3).setCellValue("货款");
            row4.createCell(4).setCellValue("已开");
            row4.createCell(5).setCellValue("嘉蕴再生回款");

            var row5 = sheet.createRow(5);
            row5.createCell(0).setCellValue("26.04.29");
            row5.createCell(1).setCellValue("宇悦");
            row5.createCell(2).setCellValue("-200000");
            row5.createCell(3).setCellValue("货款");
            row5.createCell(5).setCellValue("承兑");

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private byte[] sampleLegacyInvoiceReceiptImportWorkbookWithMultipleYearSheets() throws Exception {
        try (HSSFWorkbook workbook = new HSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            var sheet2025 = workbook.createSheet("2025");
            var titleRow2025 = sheet2025.createRow(0);
            titleRow2025.createCell(0).setCellValue("25年付款收票清单");

            var headerRow2025 = sheet2025.createRow(1);
            headerRow2025.createCell(0).setCellValue("付款日期");
            headerRow2025.createCell(1).setCellValue("收款抬头");
            headerRow2025.createCell(2).setCellValue("付款金额");
            headerRow2025.createCell(3).setCellValue("分类");
            headerRow2025.createCell(4).setCellValue("是否已开票");
            headerRow2025.createCell(5).setCellValue("备注");

            var row2025_1 = sheet2025.createRow(2);
            row2025_1.createCell(0).setCellValue("25.12.28");
            row2025_1.createCell(1).setCellValue("华彩");
            row2025_1.createCell(2).setCellValue("-120000");
            row2025_1.createCell(3).setCellValue("货款");
            row2025_1.createCell(4).setCellValue("已开");
            row2025_1.createCell(5).setCellValue("25年末结清");

            var row2025_2 = sheet2025.createRow(3);
            row2025_2.createCell(0).setCellValue("25.12.29");
            row2025_2.createCell(1).setCellValue("润禾");
            row2025_2.createCell(2).setCellValue("-80000");
            row2025_2.createCell(3).setCellValue("加工费");
            row2025_2.createCell(4).setCellValue("是");

            var sheet2026 = workbook.createSheet("2026");
            var titleRow2026 = sheet2026.createRow(0);
            titleRow2026.createCell(0).setCellValue("26年付款收票清单");

            var headerRow2026 = sheet2026.createRow(1);
            headerRow2026.createCell(0).setCellValue("付款日期");
            headerRow2026.createCell(1).setCellValue("收款抬头");
            headerRow2026.createCell(2).setCellValue("付款金额");
            headerRow2026.createCell(3).setCellValue("分类");
            headerRow2026.createCell(4).setCellValue("是否已开票");
            headerRow2026.createCell(5).setCellValue("备注");

            var row2026_1 = sheet2026.createRow(2);
            row2026_1.createCell(0).setCellValue("26.04.28");
            row2026_1.createCell(1).setCellValue("织澜");
            row2026_1.createCell(2).setCellValue("-43819.84");
            row2026_1.createCell(3).setCellValue("货款");
            row2026_1.createCell(4).setCellValue("已开");
            row2026_1.createCell(5).setCellValue("嘉蕴再生回款");

            var row2026_2 = sheet2026.createRow(3);
            row2026_2.createCell(0).setCellValue("26.04.29");
            row2026_2.createCell(1).setCellValue("宇悦");
            row2026_2.createCell(2).setCellValue("-200000");
            row2026_2.createCell(3).setCellValue("货款");
            row2026_2.createCell(5).setCellValue("承兑");

            var row2026_3 = sheet2026.createRow(4);
            row2026_3.createCell(0).setCellValue("26.04.30");
            row2026_3.createCell(1).setCellValue("泱泱");
            row2026_3.createCell(2).setCellValue("-150000");
            row2026_3.createCell(3).setCellValue("加工费");
            row2026_3.createCell(4).setCellValue("已开");

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private byte[] sampleLegacyInvoiceReceiptImportWorkbookWithNegativeInvoiceStatuses() throws Exception {
        try (HSSFWorkbook workbook = new HSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            var sheet = workbook.createSheet("2026");
            var titleRow = sheet.createRow(0);
            titleRow.createCell(0).setCellValue("26年付款收票清单");

            var headerRow = sheet.createRow(1);
            headerRow.createCell(0).setCellValue("付款日期");
            headerRow.createCell(1).setCellValue("收款抬头");
            headerRow.createCell(2).setCellValue("付款金额");
            headerRow.createCell(3).setCellValue("分类");
            headerRow.createCell(4).setCellValue("是否已开票");
            headerRow.createCell(5).setCellValue("备注");

            var row2 = sheet.createRow(2);
            row2.createCell(0).setCellValue("26.05.01");
            row2.createCell(1).setCellValue("织澜");
            row2.createCell(2).setCellValue("-1000");
            row2.createCell(3).setCellValue("货款");
            row2.createCell(4).setCellValue("待开票");

            var row3 = sheet.createRow(3);
            row3.createCell(0).setCellValue("26.05.02");
            row3.createCell(1).setCellValue("宇悦");
            row3.createCell(2).setCellValue("-2000");
            row3.createCell(3).setCellValue("加工费");
            row3.createCell(4).setCellValue("false");

            var row4 = sheet.createRow(4);
            row4.createCell(0).setCellValue("26.05.03");
            row4.createCell(1).setCellValue("泱泱");
            row4.createCell(2).setCellValue("-3000");
            row4.createCell(3).setCellValue("货款");
            row4.createCell(4).setCellValue("0");

            var row5 = sheet.createRow(5);
            row5.createCell(0).setCellValue("26.05.04");
            row5.createCell(1).setCellValue("嘉蕴");
            row5.createCell(2).setCellValue("-4000");
            row5.createCell(3).setCellValue("加工费");
            row5.createCell(4).setCellValue("不开票");

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private byte[] sampleLegacyPaymentClearanceWorkbookForInvoiceStatusUpgrade(String invoiceStatus) throws Exception {
        try (HSSFWorkbook workbook = new HSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            var sheet = workbook.createSheet("2026");
            var titleRow = sheet.createRow(0);
            titleRow.createCell(0).setCellValue("26年付款收票清单");

            var headerRow = sheet.createRow(1);
            headerRow.createCell(0).setCellValue("付款日期");
            headerRow.createCell(1).setCellValue("收款抬头");
            headerRow.createCell(2).setCellValue("付款金额");
            headerRow.createCell(3).setCellValue("分类");
            headerRow.createCell(4).setCellValue("是否已开票");
            headerRow.createCell(5).setCellValue("备注");

            var row = sheet.createRow(2);
            row.createCell(0).setCellValue("26.05.06");
            row.createCell(1).setCellValue("盛宏");
            row.createCell(2).setCellValue("-52000");
            row.createCell(3).setCellValue("加工费");
            if (invoiceStatus != null && !invoiceStatus.isBlank()) {
                row.createCell(4).setCellValue(invoiceStatus);
            }
            row.createCell(5).setCellValue("补票场景");

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private byte[] sampleLegacyPaymentClearanceWorkbookWithSameAmountDifferentContext() throws Exception {
        try (HSSFWorkbook workbook = new HSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            var sheet = workbook.createSheet("2026");
            var titleRow = sheet.createRow(0);
            titleRow.createCell(0).setCellValue("26年付款收票清单");

            var headerRow = sheet.createRow(1);
            headerRow.createCell(0).setCellValue("付款日期");
            headerRow.createCell(1).setCellValue("收款抬头");
            headerRow.createCell(2).setCellValue("付款金额");
            headerRow.createCell(3).setCellValue("分类");
            headerRow.createCell(4).setCellValue("是否已开票");
            headerRow.createCell(5).setCellValue("备注");

            var row1 = sheet.createRow(2);
            row1.createCell(0).setCellValue("26.05.08");
            row1.createCell(1).setCellValue("同盛");
            row1.createCell(2).setCellValue("-5000");
            row1.createCell(3).setCellValue("加工费");
            row1.createCell(4).setCellValue("已开");
            row1.createCell(5).setCellValue("第一笔加工");

            var row2 = sheet.createRow(3);
            row2.createCell(0).setCellValue("26.05.08");
            row2.createCell(1).setCellValue("同盛");
            row2.createCell(2).setCellValue("-5000");
            row2.createCell(3).setCellValue("货款");
            row2.createCell(4).setCellValue("已开");
            row2.createCell(5).setCellValue("第二笔货款");

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private byte[] sampleInternalAccountPaymentImportWorkbook() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            var instructionSheet = workbook.createSheet("使用说明");
            instructionSheet.createRow(0).createCell(0).setCellValue("积高纺织 内帐模板 v2.0 —— 使用说明");

            var paymentSheet = workbook.createSheet("⑥ 付款记录");
            paymentSheet.createRow(0).createCell(0).setCellValue("⑥ 付款记录");

            var headerRow = paymentSheet.createRow(1);
            headerRow.createCell(0).setCellValue("日期");
            headerRow.createCell(1).setCellValue("收款方");
            headerRow.createCell(2).setCellValue("付款方式");
            headerRow.createCell(3).setCellValue("金额(元)");
            headerRow.createCell(4).setCellValue("对应订单号");
            headerRow.createCell(5).setCellValue("备注");

            var row1 = paymentSheet.createRow(2);
            row1.createCell(0).setCellValue("26.05.10");
            row1.createCell(1).setCellValue("绍肖");
            row1.createCell(2).setCellValue("银行转账");
            row1.createCell(3).setCellValue("12000");
            row1.createCell(4).setCellValue("DD2026-003");
            row1.createCell(5).setCellValue("首付款");

            var row2 = paymentSheet.createRow(3);
            row2.createCell(0).setCellValue("26.05.11");
            row2.createCell(1).setCellValue("泽平");
            row2.createCell(2).setCellValue("承兑");
            row2.createCell(3).setCellValue("10000");
            row2.createCell(4).setCellValue("DD2026-004");
            row2.createCell(5).setCellValue("尾款");

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private byte[] sampleInternalAccountReceiptImportWorkbook() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            var instructionSheet = workbook.createSheet("使用说明");
            instructionSheet.createRow(0).createCell(0).setCellValue("积高纺织 内帐模板 v2.0 —— 使用说明");

            var receiptSheet = workbook.createSheet("⑦ 收款记录");
            receiptSheet.createRow(0).createCell(0).setCellValue("⑦ 收款记录");

            var headerRow = receiptSheet.createRow(1);
            headerRow.createCell(0).setCellValue("日期");
            headerRow.createCell(1).setCellValue("付款方");
            headerRow.createCell(2).setCellValue("收款方式");
            headerRow.createCell(3).setCellValue("金额(元)");
            headerRow.createCell(4).setCellValue("对应订单号");
            headerRow.createCell(5).setCellValue("备注");

            var row1 = receiptSheet.createRow(2);
            row1.createCell(0).setCellValue("26.05.12");
            row1.createCell(1).setCellValue("绍兴柯桥客户A");
            row1.createCell(2).setCellValue("银行转账");
            row1.createCell(3).setCellValue("25000");
            row1.createCell(4).setCellValue("SO2026-003");
            row1.createCell(5).setCellValue("预收货款");

            var row2 = receiptSheet.createRow(3);
            row2.createCell(0).setCellValue("26.05.13");
            row2.createCell(1).setCellValue("湖州客户B");
            row2.createCell(2).setCellValue("承兑");
            row2.createCell(3).setCellValue("35000");
            row2.createCell(4).setCellValue("SO2026-004");
            row2.createCell(5).setCellValue("尾款到账");

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private byte[] sampleInternalAccountAcceptanceImportWorkbook() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            var instructionSheet = workbook.createSheet("使用说明");
            instructionSheet.createRow(0).createCell(0).setCellValue("积高纺织 内帐模板 v2.0 —— 使用说明");

            var acceptanceSheet = workbook.createSheet("⑧ 承兑汇票台账");
            acceptanceSheet.createRow(0).createCell(0).setCellValue("⑧ 承兑汇票台账");

            var headerRow = acceptanceSheet.createRow(1);
            headerRow.createCell(0).setCellValue("收票日期");
            headerRow.createCell(1).setCellValue("出票日期");
            headerRow.createCell(2).setCellValue("到期日期");
            headerRow.createCell(3).setCellValue("付款企业");
            headerRow.createCell(4).setCellValue("票面金额");
            headerRow.createCell(5).setCellValue("收据号(付)");
            headerRow.createCell(6).setCellValue("收款企业");
            headerRow.createCell(7).setCellValue("收据号(收)");
            headerRow.createCell(8).setCellValue("票号");
            headerRow.createCell(9).setCellValue("出票银行");
            headerRow.createCell(10).setCellValue("备注");

            var row1 = acceptanceSheet.createRow(2);
            row1.createCell(0).setCellValue("26.05.12");
            row1.createCell(1).setCellValue("26.05.09");
            row1.createCell(2).setCellValue("26.11.12");
            row1.createCell(3).setCellValue("绍兴付款企业A");
            row1.createCell(4).setCellValue("30000");
            row1.createCell(5).setCellValue("FK-001");
            row1.createCell(6).setCellValue("绍兴收款企业A");
            row1.createCell(7).setCellValue("SK-001");
            row1.createCell(8).setCellValue("PH-001");
            row1.createCell(9).setCellValue("中国银行");
            row1.createCell(10).setCellValue("首张承兑");

            var row2 = acceptanceSheet.createRow(3);
            row2.createCell(0).setCellValue("26.05.13");
            row2.createCell(1).setCellValue("26.05.10");
            row2.createCell(2).setCellValue("26.12.13");
            row2.createCell(3).setCellValue("湖州付款企业B");
            row2.createCell(4).setCellValue("45000");
            row2.createCell(5).setCellValue("FK-002");
            row2.createCell(6).setCellValue("湖州收款企业B");
            row2.createCell(7).setCellValue("SK-002");
            row2.createCell(8).setCellValue("PH-002");
            row2.createCell(9).setCellValue("工商银行");
            row2.createCell(10).setCellValue("第二张承兑");

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private byte[] sampleInternalAccountRawMaterialPurchaseImportWorkbook() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            var instructionSheet = workbook.createSheet("使用说明");
            instructionSheet.createRow(0).createCell(0).setCellValue("积高纺织 内帐模板 v2.0 —— 使用说明");

            var purchaseSheet = workbook.createSheet("① 原料采购记录");
            purchaseSheet.createRow(0).createCell(0).setCellValue("① 原料采购记录");

            var headerRow = purchaseSheet.createRow(1);
            headerRow.createCell(0).setCellValue("日期");
            headerRow.createCell(1).setCellValue("供应商");
            headerRow.createCell(2).setCellValue("纱线规格");
            headerRow.createCell(3).setCellValue("件数");
            headerRow.createCell(4).setCellValue("重量(Kg)");
            headerRow.createCell(5).setCellValue("单价(元/Kg)");
            headerRow.createCell(6).setCellValue("金额(元)");
            headerRow.createCell(7).setCellValue("订单号");
            headerRow.createCell(8).setCellValue("备注（加工厂/客户/款号）");

            var row1 = purchaseSheet.createRow(2);
            row1.createCell(0).setCellValue("26.01.10");
            row1.createCell(1).setCellValue("如鹏");
            row1.createCell(2).setCellValue("T32S");
            row1.createCell(3).setCellValue("3");
            row1.createCell(4).setCellValue("75");
            row1.createCell(5).setCellValue("11.5");
            row1.createCell(6).setCellValue("862.5");
            row1.createCell(7).setCellValue("DD2026-001");
            row1.createCell(8).setCellValue("九同/信升");

            var row2 = purchaseSheet.createRow(3);
            row2.createCell(0).setCellValue("26.01.12");
            row2.createCell(1).setCellValue("坦兴");
            row2.createCell(2).setCellValue("T40S");
            row2.createCell(3).setCellValue("5");
            row2.createCell(4).setCellValue("125");
            row2.createCell(5).setCellValue("12.4");
            row2.createCell(6).setCellValue("1550");
            row2.createCell(7).setCellValue("DD2026-002");
            row2.createCell(8).setCellValue("琨龙/顺龙");

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private byte[] sampleInternalAccountGreigeFabricImportWorkbook() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            var instructionSheet = workbook.createSheet("使用说明");
            instructionSheet.createRow(0).createCell(0).setCellValue("积高纺织 内帐模板 v2.0 —— 使用说明");

            var greigeFabricSheet = workbook.createSheet("② 坯布记录");
            greigeFabricSheet.createRow(0).createCell(0).setCellValue("② 坯布记录");

            var headerRow = greigeFabricSheet.createRow(1);
            headerRow.createCell(0).setCellValue("日期");
            headerRow.createCell(1).setCellValue("单位名称");
            headerRow.createCell(2).setCellValue("布种规格");
            headerRow.createCell(3).setCellValue("件/箱");
            headerRow.createCell(4).setCellValue("重量(Kg)");
            headerRow.createCell(5).setCellValue("单价(元/Kg)");
            headerRow.createCell(6).setCellValue("金额(元)");
            headerRow.createCell(7).setCellValue("订单号");
            headerRow.createCell(8).setCellValue("备注（加工厂/客户/款号）");

            var row1 = greigeFabricSheet.createRow(2);
            row1.createCell(0).setCellValue("26.03.05");
            row1.createCell(1).setCellValue("侨泰克");
            row1.createCell(2).setCellValue("75白+75阳");
            row1.createCell(3).setCellValue("32");
            row1.createCell(4).setCellValue("982.4");
            row1.createCell(5).setCellValue("1.5");
            row1.createCell(6).setCellValue("1473.6");
            row1.createCell(7).setCellValue("DD2026-003");
            row1.createCell(8).setCellValue("奥优/文景");

            var row2 = greigeFabricSheet.createRow(3);
            row2.createCell(0).setCellValue("26.03.08");
            row2.createCell(1).setCellValue("宏兴");
            row2.createCell(2).setCellValue("75黑丝");
            row2.createCell(3).setCellValue("21");
            row2.createCell(4).setCellValue("640.8");
            row2.createCell(5).setCellValue("1.62");
            row2.createCell(6).setCellValue("1038.1");
            row2.createCell(7).setCellValue("DD2026-004");
            row2.createCell(8).setCellValue("凯成/宏顺");

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private byte[] sampleInternalAccountDyeingProcessingImportWorkbook() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            var instructionSheet = workbook.createSheet("使用说明");
            instructionSheet.createRow(0).createCell(0).setCellValue("积高纺织 内帐模板 v2.0 —— 使用说明");

            var dyeingSheet = workbook.createSheet("③ 染色加工记录");
            dyeingSheet.createRow(0).createCell(0).setCellValue("③ 染色加工记录");

            var headerRow = dyeingSheet.createRow(1);
            headerRow.createCell(0).setCellValue("日期");
            headerRow.createCell(1).setCellValue("染厂名称");
            headerRow.createCell(2).setCellValue("布种");
            headerRow.createCell(3).setCellValue("颜色+款号");
            headerRow.createCell(4).setCellValue("件数");
            headerRow.createCell(5).setCellValue("重量(Kg)");
            headerRow.createCell(6).setCellValue("染费单价");
            headerRow.createCell(7).setCellValue("加工费(元)");
            headerRow.createCell(8).setCellValue("订单号");
            headerRow.createCell(9).setCellValue("备注（公司/客户）");

            var row1 = dyeingSheet.createRow(2);
            row1.createCell(0).setCellValue("26.03.10");
            row1.createCell(1).setCellValue("绍肖");
            row1.createCell(2).setCellValue("全涤德绒");
            row1.createCell(3).setCellValue("黑色SX6020");
            row1.createCell(4).setCellValue("20");
            row1.createCell(5).setCellValue("617.6");
            row1.createCell(6).setCellValue("8");
            row1.createCell(7).setCellValue("4940.8");
            row1.createCell(8).setCellValue("DD2026-003");
            row1.createCell(9).setCellValue("绍肖/织界");

            var row2 = dyeingSheet.createRow(3);
            row2.createCell(0).setCellValue("26.04.05");
            row2.createCell(1).setCellValue("泽平");
            row2.createCell(2).setCellValue("全涤德绒");
            row2.createCell(3).setCellValue("白色SX6379");
            row2.createCell(4).setCellValue("73");
            row2.createCell(5).setCellValue("2169.1");
            row2.createCell(6).setCellValue("7.3");
            row2.createCell(7).setCellValue("15834.43");
            row2.createCell(8).setCellValue("DD2026-004");
            row2.createCell(9).setCellValue("泽平/织界");

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private byte[] sampleInternalAccountFinishingProcessingImportWorkbook() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            var instructionSheet = workbook.createSheet("使用说明");
            instructionSheet.createRow(0).createCell(0).setCellValue("积高纺织 内帐模板 v2.0 —— 使用说明");

            var finishingSheet = workbook.createSheet("④ 后整理加工记录");
            finishingSheet.createRow(0).createCell(0).setCellValue("④ 后整理加工记录");

            var headerRow = finishingSheet.createRow(1);
            headerRow.createCell(0).setCellValue("日期");
            headerRow.createCell(1).setCellValue("加工厂");
            headerRow.createCell(2).setCellValue("布种规格");
            headerRow.createCell(3).setCellValue("颜色/成分");
            headerRow.createCell(4).setCellValue("件数");
            headerRow.createCell(5).setCellValue("重量(Kg)");
            headerRow.createCell(6).setCellValue("加工单价");
            headerRow.createCell(7).setCellValue("加工费(元)");
            headerRow.createCell(8).setCellValue("订单号");
            headerRow.createCell(9).setCellValue("备注（客户/款号）");

            var row1 = finishingSheet.createRow(2);
            row1.createCell(0).setCellValue("26.03.18");
            row1.createCell(1).setCellValue("宏顺后整厂");
            row1.createCell(2).setCellValue("全涤德绒 160cm");
            row1.createCell(3).setCellValue("黑色/100%涤");
            row1.createCell(4).setCellValue("20");
            row1.createCell(5).setCellValue("617.6");
            row1.createCell(6).setCellValue("3.56");
            row1.createCell(7).setCellValue("2200");
            row1.createCell(8).setCellValue("DD2026-003");
            row1.createCell(9).setCellValue("织界/SX6020");

            var row2 = finishingSheet.createRow(3);
            row2.createCell(0).setCellValue("26.04.08");
            row2.createCell(1).setCellValue("凯成后整");
            row2.createCell(2).setCellValue("全涤德绒 180cm");
            row2.createCell(3).setCellValue("白色/100%涤");
            row2.createCell(4).setCellValue("18");
            row2.createCell(5).setCellValue("520.6");
            row2.createCell(6).setCellValue("3.5341");
            row2.createCell(7).setCellValue("1840.05");
            row2.createCell(8).setCellValue("DD2026-004");
            row2.createCell(9).setCellValue("宏顺/SX6379");

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private byte[] sampleInternalAccountCompositeProcessingImportWorkbook() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            var instructionSheet = workbook.createSheet("使用说明");
            instructionSheet.createRow(0).createCell(0).setCellValue("积高纺织 内帐模板 v2.0 —— 使用说明");

            var compositeSheet = workbook.createSheet("⑤ 复合加工记录");
            compositeSheet.createRow(0).createCell(0).setCellValue("⑤ 复合加工记录");

            var headerRow = compositeSheet.createRow(1);
            headerRow.createCell(0).setCellValue("日期");
            headerRow.createCell(1).setCellValue("复合厂名称");
            headerRow.createCell(2).setCellValue("面料规格");
            headerRow.createCell(3).setCellValue("复合方式");
            headerRow.createCell(4).setCellValue("数量");
            headerRow.createCell(5).setCellValue("单位");
            headerRow.createCell(6).setCellValue("单价(元)");
            headerRow.createCell(7).setCellValue("加工费(元)");
            headerRow.createCell(8).setCellValue("订单号");
            headerRow.createCell(9).setCellValue("备注");

            var row1 = compositeSheet.createRow(2);
            row1.createCell(0).setCellValue("26.03.21");
            row1.createCell(1).setCellValue("嘉和复合");
            row1.createCell(2).setCellValue("德绒 160cm");
            row1.createCell(3).setCellValue("热熔复合");
            row1.createCell(4).setCellValue("920");
            row1.createCell(5).setCellValue("米");
            row1.createCell(6).setCellValue("2.5");
            row1.createCell(7).setCellValue("2300");
            row1.createCell(8).setCellValue("DD2026-005");
            row1.createCell(9).setCellValue("织界/SX6801");

            var row2 = compositeSheet.createRow(3);
            row2.createCell(0).setCellValue("26.04.11");
            row2.createCell(1).setCellValue("恒升复合厂");
            row2.createCell(2).setCellValue("摇粒绒 180cm");
            row2.createCell(3).setCellValue("火焰复合");
            row2.createCell(4).setCellValue("610");
            row2.createCell(5).setCellValue("米");
            row2.createCell(6).setCellValue("2.706");
            row2.createCell(7).setCellValue("1650.60");
            row2.createCell(8).setCellValue("DD2026-006");
            row2.createCell(9).setCellValue("恒裕/SX7022");

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private byte[] sampleInternalAccountDyeingProcessingImportWorkbookWithOverlongOrderNo() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            var instructionSheet = workbook.createSheet("使用说明");
            instructionSheet.createRow(0).createCell(0).setCellValue("积高纺织 内帐模板 v2.0 —— 使用说明");

            var dyeingSheet = workbook.createSheet("③ 染色加工记录");
            dyeingSheet.createRow(0).createCell(0).setCellValue("③ 染色加工记录");

            var headerRow = dyeingSheet.createRow(1);
            headerRow.createCell(0).setCellValue("日期");
            headerRow.createCell(1).setCellValue("染厂名称");
            headerRow.createCell(2).setCellValue("布种");
            headerRow.createCell(3).setCellValue("颜色+款号");
            headerRow.createCell(4).setCellValue("件数");
            headerRow.createCell(5).setCellValue("重量(Kg)");
            headerRow.createCell(6).setCellValue("染费单价");
            headerRow.createCell(7).setCellValue("加工费(元)");
            headerRow.createCell(8).setCellValue("订单号");
            headerRow.createCell(9).setCellValue("备注（公司/客户）");

            var row1 = dyeingSheet.createRow(2);
            row1.createCell(0).setCellValue("26.03.10");
            row1.createCell(1).setCellValue("绍肖");
            row1.createCell(2).setCellValue("全涤德绒");
            row1.createCell(3).setCellValue("黑色SX6020");
            row1.createCell(4).setCellValue("20");
            row1.createCell(5).setCellValue("617.6");
            row1.createCell(6).setCellValue("8");
            row1.createCell(7).setCellValue("4940.8");
            row1.createCell(8).setCellValue("DD2026-003");
            row1.createCell(9).setCellValue("绍肖/织界");

            var row2 = dyeingSheet.createRow(3);
            row2.createCell(0).setCellValue("26.04.05");
            row2.createCell(1).setCellValue("泽平");
            row2.createCell(2).setCellValue("全涤德绒");
            row2.createCell(3).setCellValue("白色SX6379");
            row2.createCell(4).setCellValue("73");
            row2.createCell(5).setCellValue("2169.1");
            row2.createCell(6).setCellValue("7.3");
            row2.createCell(7).setCellValue("15834.43");
            row2.createCell(8).setCellValue("DD2026-004-ORDER-NO-LONGER-THAN-SIXTY-FOUR-CHARS-TO-TRIGGER-VALIDATION");
            row2.createCell(9).setCellValue("泽平/织界");

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private byte[] sampleInternalAccountDyeingProcessingImportWorkbookWithLongRemark() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            var instructionSheet = workbook.createSheet("使用说明");
            instructionSheet.createRow(0).createCell(0).setCellValue("积高纺织 内帐模板 v2.0 —— 使用说明");

            var dyeingSheet = workbook.createSheet("③ 染色加工记录");
            dyeingSheet.createRow(0).createCell(0).setCellValue("③ 染色加工记录");

            var headerRow = dyeingSheet.createRow(1);
            headerRow.createCell(0).setCellValue("日期");
            headerRow.createCell(1).setCellValue("染厂名称");
            headerRow.createCell(2).setCellValue("布种");
            headerRow.createCell(3).setCellValue("颜色+款号");
            headerRow.createCell(4).setCellValue("件数");
            headerRow.createCell(5).setCellValue("重量(Kg)");
            headerRow.createCell(6).setCellValue("染费单价");
            headerRow.createCell(7).setCellValue("加工费(元)");
            headerRow.createCell(8).setCellValue("订单号");
            headerRow.createCell(9).setCellValue("备注（公司/客户）");

            var row1 = dyeingSheet.createRow(2);
            row1.createCell(0).setCellValue("26.06.01");
            row1.createCell(1).setCellValue("绍兴后整厂");
            row1.createCell(2).setCellValue("全涤摇粒绒");
            row1.createCell(3).setCellValue("米白HT8801");
            row1.createCell(4).setCellValue("18");
            row1.createCell(5).setCellValue("520.6");
            row1.createCell(6).setCellValue("7.8");
            row1.createCell(7).setCellValue("4060.68");
            row1.createCell(8).setCellValue("DD2026-099");
            row1.createCell(9).setCellValue("客户备注".repeat(100));

            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    private byte[] sampleSalesOrderImportWorkbook() throws Exception {
        String sheetXml = """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
                  <sheetData>
                    <row r="1">
                      <c r="A1" t="inlineStr"><is><t>订单号</t></is></c>
                      <c r="B1" t="inlineStr"><is><t>下单日期</t></is></c>
                      <c r="C1" t="inlineStr"><is><t>客户名称</t></is></c>
                      <c r="D1" t="inlineStr"><is><t>款号/产品名</t></is></c>
                      <c r="E1" t="inlineStr"><is><t>颜色</t></is></c>
                      <c r="F1" t="inlineStr"><is><t>色号</t></is></c>
                      <c r="G1" t="inlineStr"><is><t>订单数量 (匹)</t></is></c>
                      <c r="H1" t="inlineStr"><is><t>订单重量 (kg)</t></is></c>
                      <c r="I1" t="inlineStr"><is><t>单价 (元/kg)</t></is></c>
                      <c r="J1" t="inlineStr"><is><t>订单金额 (元)</t></is></c>
                      <c r="K1" t="inlineStr"><is><t>计划交期</t></is></c>
                    </row>
                    <row r="2">
                      <c r="A2" t="inlineStr"><is><t>SO-IMPORT-001</t></is></c>
                      <c r="B2" t="inlineStr"><is><t>2026-06-09</t></is></c>
                      <c r="C2" t="inlineStr"><is><t>浙江客户A</t></is></c>
                      <c r="D2" t="inlineStr"><is><t>DG-001</t></is></c>
                      <c r="E2" t="inlineStr"><is><t>黑色</t></is></c>
                      <c r="F2" t="inlineStr"><is><t>19-3911TCX</t></is></c>
                      <c r="G2"><v>100</v></c>
                      <c r="H2"><v>320.5</v></c>
                      <c r="I2"><v>42</v></c>
                      <c r="J2"><v>5800</v></c>
                      <c r="K2" t="inlineStr"><is><t>2026-06-30</t></is></c>
                    </row>
                    <row r="3">
                      <c r="A3" t="inlineStr"><is><t>SO-IMPORT-001</t></is></c>
                      <c r="B3" t="inlineStr"><is><t>2026-06-09</t></is></c>
                      <c r="C3" t="inlineStr"><is><t>浙江客户A</t></is></c>
                      <c r="D3" t="inlineStr"><is><t>DG-002</t></is></c>
                      <c r="E3" t="inlineStr"><is><t>深灰</t></is></c>
                      <c r="F3" t="inlineStr"><is><t>19-4104TCX</t></is></c>
                      <c r="G3"><v>50</v></c>
                      <c r="H3"><v>320.5</v></c>
                      <c r="I3"><v>39</v></c>
                      <c r="J3"><v>5800</v></c>
                      <c r="K3" t="inlineStr"><is><t>2026-06-30</t></is></c>
                    </row>
                    <row r="4">
                      <c r="A4" t="inlineStr"><is><t>SO-IMPORT-002</t></is></c>
                      <c r="B4" t="inlineStr"><is><t>2026-06-10</t></is></c>
                      <c r="C4" t="inlineStr"><is><t>江苏客户B</t></is></c>
                      <c r="D4" t="inlineStr"><is><t>YR-010</t></is></c>
                      <c r="E4" t="inlineStr"><is><t>奶白</t></is></c>
                      <c r="F4" t="inlineStr"><is><t>11-0608TCX</t></is></c>
                      <c r="G4"><v>80</v></c>
                      <c r="H4"><v>180</v></c>
                      <c r="I4"><v>40.5</v></c>
                      <c r="J4"><v>3240</v></c>
                      <c r="K4" t="inlineStr"><is><t>2026-07-02</t></is></c>
                    </row>
                  </sheetData>
                </worksheet>
                """;
        String workbookXml = """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"
                          xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
                  <sheets>
                    <sheet name="Sheet1" sheetId="1" r:id="rId1"/>
                  </sheets>
                </workbook>
                """;
        String workbookRelsXml = """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                  <Relationship Id="rId1"
                                Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet"
                                Target="worksheets/sheet1.xml"/>
                </Relationships>
                """;
        String rootRelsXml = """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                  <Relationship Id="rId1"
                                Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument"
                                Target="xl/workbook.xml"/>
                </Relationships>
                """;
        String contentTypesXml = """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
                  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
                  <Default Extension="xml" ContentType="application/xml"/>
                  <Override PartName="/xl/workbook.xml"
                            ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
                  <Override PartName="/xl/worksheets/sheet1.xml"
                            ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
                </Types>
                """;

        Map<String, String> entries = new LinkedHashMap<>();
        entries.put("[Content_Types].xml", contentTypesXml);
        entries.put("_rels/.rels", rootRelsXml);
        entries.put("xl/workbook.xml", workbookXml);
        entries.put("xl/_rels/workbook.xml.rels", workbookRelsXml);
        entries.put("xl/worksheets/sheet1.xml", sheetXml);

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        try (ZipOutputStream zipOutputStream = new ZipOutputStream(outputStream, StandardCharsets.UTF_8)) {
            for (Map.Entry<String, String> entry : entries.entrySet()) {
                zipOutputStream.putNextEntry(new ZipEntry(entry.getKey()));
                zipOutputStream.write(entry.getValue().getBytes(StandardCharsets.UTF_8));
                zipOutputStream.closeEntry();
            }
        }
        return outputStream.toByteArray();
    }

    private record LoginResponse(String accessToken, String refreshToken) {
    }
}
