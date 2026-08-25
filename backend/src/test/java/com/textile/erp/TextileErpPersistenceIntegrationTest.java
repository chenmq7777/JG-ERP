package com.textile.erp;

import com.textile.erp.application.TextileErpFacade;
import com.textile.erp.domain.DeliveryAllocation;
import com.textile.erp.domain.LossReview;
import com.textile.erp.domain.ProductionAssignmentIssueResult;
import com.textile.erp.domain.SalesOrder;
import com.textile.erp.infrastructure.persistence.LossReviewEntityRepository;
import com.textile.erp.infrastructure.persistence.SalesOrderColorEntity;
import com.textile.erp.infrastructure.persistence.SalesOrderColorEntityRepository;
import com.textile.erp.infrastructure.persistence.SalesOrderEntityRepository;
import com.textile.erp.infrastructure.persistence.SalesOrderItemEntity;
import com.textile.erp.infrastructure.persistence.SalesOrderItemEntityRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TextileErpPersistenceIntegrationTest {

    private static final String PERSISTENCE_TEST_DB_URL =
            "jdbc:h2:mem:textile_erp_persistence_test;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE";

    @Test
    void should_keep_sales_orders_tasks_and_stock_after_application_restart() {
        try (ConfigurableApplicationContext firstContext = bootContext()) {
            TextileErpFacade facade = firstContext.getBean(TextileErpFacade.class);
            seedMinimalWorkflow(facade);
        }

        try (ConfigurableApplicationContext secondContext = bootContext()) {
            TextileErpFacade facade = secondContext.getBean(TextileErpFacade.class);
            LossReviewEntityRepository lossReviews = secondContext.getBean(LossReviewEntityRepository.class);
            SalesOrderEntityRepository salesOrders = secondContext.getBean(SalesOrderEntityRepository.class);

            assertEquals(1, facade.salesOrderCount(), "重启后销售订单不应丢失");
            assertEquals(1, facade.productionTaskCount(), "重启后生产任务不应丢失");
            assertEquals(1, lossReviews.count(), "重启后老板核损耗记录不应丢失");
            assertEquals(
                    0,
                    facade.getItemAvailableQty("SKU-FABRIC-001", "WH-FG").compareTo(BigDecimal.ZERO),
                    "重启后库存流水应能还原库存余额");

            SalesOrderItemEntityRepository salesOrderItems = secondContext.getBean(SalesOrderItemEntityRepository.class);
            SalesOrderColorEntityRepository salesOrderColors = secondContext.getBean(SalesOrderColorEntityRepository.class);

            SalesOrder restored = salesOrders.findById("SO-PERSIST-001")
                    .orElseThrow(() -> new AssertionError("重启后销售订单记录不存在"))
                    .toDomain(loadItems("SO-PERSIST-001", salesOrderItems, salesOrderColors));
            assertEquals(LocalDate.parse("2026-06-09"), restored.orderDate(), "重启后下单日期不应丢失");
            assertEquals(LocalDate.parse("2026-06-30"), restored.deliveryDueDate(), "重启后计划交期不应丢失");
            assertEquals(new BigDecimal("320.50"), restored.orderWeightKg(), "重启后订单重量不应丢失");
            assertEquals(new BigDecimal("5800.00"), restored.orderAmount(), "重启后订单金额不应丢失");
            assertEquals("客户要求优先整单交付", restored.remark(), "重启后订单备注不应丢失");
            assertEquals(LocalDate.now(), restored.actualDeliveryDate(), "重启后实际交期不应丢失");
            assertEquals("德绒布", restored.items().get(0).productName(), "重启后产品名不应丢失");
            assertEquals("黑色", restored.items().get(0).colors().get(0).colorName(), "重启后颜色不应丢失");
            assertEquals("19-3911TCX", restored.items().get(0).colors().get(0).colorCode(), "重启后色号不应丢失");
            assertNotNull(restored.plannedAt(), "重启后理单时间不应丢失");
        }
    }

    private ConfigurableApplicationContext bootContext() {
        return new SpringApplicationBuilder(TextileErpApplication.class)
                .web(WebApplicationType.NONE)
                .profiles("test")
                .run("--spring.datasource.url=" + PERSISTENCE_TEST_DB_URL);
    }

    private List<SalesOrder.Item> loadItems(
            String orderNo,
            SalesOrderItemEntityRepository items,
            SalesOrderColorEntityRepository colors) {
        List<SalesOrderItemEntity> itemEntities = items.findByOrderNoOrderBySortOrderAscIdAsc(orderNo);
        if (itemEntities.isEmpty()) {
            return List.of();
        }
        List<Long> itemIds = itemEntities.stream().map(SalesOrderItemEntity::id).toList();
        Map<Long, List<SalesOrder.Color>> colorsByItemId = colors
                .findByItemIdInOrderBySortOrderAscIdAsc(itemIds)
                .stream()
                .collect(Collectors.groupingBy(
                        SalesOrderColorEntity::itemId,
                        Collectors.mapping(SalesOrderColorEntity::toDomain, Collectors.toList())));
        List<SalesOrder.Item> result = new ArrayList<>();
        for (SalesOrderItemEntity itemEntity : itemEntities) {
            result.add(new SalesOrder.Item(
                    itemEntity.styleNo(),
                    itemEntity.fabricType(),
                    itemEntity.yarnSpec(),
                    itemEntity.process(),
                    itemEntity.productName(),
                    colorsByItemId.getOrDefault(itemEntity.id(), List.of())));
        }
        return result;
    }

    private void seedMinimalWorkflow(TextileErpFacade facade) {
        facade.registerOpeningBatch(
                "SKU-FABRIC-001",
                "WH-FG",
                "BATCH-OPEN-001",
                new BigDecimal("40"),
                new BigDecimal("18"));

        SalesOrder salesOrder = facade.createSalesOrder(
                "SO-PERSIST-001",
                LocalDate.parse("2026-06-09"),
                "CUST-001",
                "业务员A",
                LocalDate.parse("2026-06-30"),
                new BigDecimal("320.50"),
                new BigDecimal("5800.00"),
                "客户要求优先整单交付",
                List.of(new SalesOrder.Item(
                        "SKU-FABRIC-001",
                        "",
                        "",
                        "",
                        "德绒布",
                        List.of(new SalesOrder.Color(
                                "SKU-FABRIC-001",
                                "黑色",
                                "19-3911TCX",
                                new BigDecimal("100"),
                                new BigDecimal("50"),
                                null)))));

        facade.confirmPlanning(salesOrder.orderNo(), "理单员A", "已核对库存缺口");

        LossReview review = facade.createLossReview(
                salesOrder.orderNo(),
                new BigDecimal("0.08"),
                "老板A",
                "老板已完成核损耗");

        ProductionAssignmentIssueResult assignment = facade.createProductionAssignment(
                salesOrder.orderNo(),
                review.reviewNo(),
                "INS-PERSIST-001",
                "EMB-PERSIST-001",
                "老板A",
                review.lossRate(),
                "跟单员A",
                "老板正式下达");

        assertEquals(1, assignment.tasks().size(), "应生成一张生产任务单");

        facade.registerOpeningBatch(
                "SKU-FABRIC-001",
                "WH-FG",
                "BATCH-OPEN-002",
                new BigDecimal("60"),
                new BigDecimal("18"));

        facade.createDeliveryOrder(
                "DO-PERSIST-001",
                salesOrder.orderNo(),
                "SKU-FABRIC-001",
                List.of(
                        new DeliveryAllocation("BATCH-OPEN-001", new BigDecimal("40")),
                        new DeliveryAllocation("BATCH-OPEN-002", new BigDecimal("60"))));
    }
}
