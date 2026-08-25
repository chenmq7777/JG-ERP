package com.textile.erp;

import com.textile.erp.application.TextileErpFacade;
import com.textile.erp.domain.BatchInbound;
import com.textile.erp.domain.DeliveryAllocation;
import com.textile.erp.domain.DeliveryOrder;
import com.textile.erp.domain.ExpenseCategory;
import com.textile.erp.domain.LossReview;
import com.textile.erp.domain.ProcessType;
import com.textile.erp.domain.ProfitShareStatement;
import com.textile.erp.domain.ProductionAssignmentIssueResult;
import com.textile.erp.domain.ProductionTask;
import com.textile.erp.domain.QualityInspection;
import com.textile.erp.domain.SalesOrder;
import java.math.BigDecimal;
import java.util.List;

public final class TextileErpWorkflowTest {

    public static void main(String[] args) {
        TextileErpFacade facade = new TextileErpFacade();

        facade.definePartnerShareRule("合伙人A", new BigDecimal("0.60"));
        facade.definePartnerShareRule("合伙人B", new BigDecimal("0.40"));
        facade.registerOpeningBatch("SKU-FABRIC-001", "WH-FG", "BATCH-OPEN-001", new BigDecimal("40"), new BigDecimal("18"));

        SalesOrder salesOrder = facade.createSalesOrder(
                "SO-001",
                "CUST-001",
                "业务员A",
                List.of(new SalesOrder.Item(
                        "SKU-FABRIC-001",
                        "",
                        "",
                        "",
                        "",
                        List.of(new SalesOrder.Color(
                                "SKU-FABRIC-001",
                                "",
                                "",
                                new BigDecimal("100"),
                                new BigDecimal("50"),
                                null)))));

        facade.confirmPlanning(salesOrder.orderNo(), "理单员A", "已核对库存缺口");

        LossReview review = facade.createLossReview(
                salesOrder.orderNo(),
                new BigDecimal("0.08"),
                "老板A",
                "老板已完成核损耗");

        if (salesOrder.status() != SalesOrder.Status.PLANNED) {
            throw new AssertionError("核损耗留痕后订单仍应保持待下达状态");
        }

        ProductionAssignmentIssueResult assignment = facade.createProductionAssignment(
                salesOrder.orderNo(),
                review.reviewNo(),
                "INS-001",
                "EMB-001",
                "老板A",
                review.lossRate(),
                "跟单员A",
                "老板已正式下达");

        assertDecimal("现货库存应优先抵扣", assignment.demands().get(0).inventoryQty(), "40");
        assertDecimal("缺口数量应转生产", assignment.demands().get(0).shortageQty(), "60");
        assertDecimal("投料量应计入损耗", assignment.tasks().get(0).plannedInputQty(), "64.80");

        ProductionTask task = assignment.tasks().get(0);
        facade.reportProcess(
                task.taskNo(),
                ProcessType.RAW_MATERIAL_PREP,
                null,
                "前处理厂A",
                "RAW-001",
                new BigDecimal("60"),
                new BigDecimal("60"),
                new BigDecimal("300"),
                "前处理完成");
        facade.reportProcess(
                task.taskNo(),
                ProcessType.DYEING,
                null,
                "染厂A",
                "DYE-001",
                new BigDecimal("60"),
                new BigDecimal("60"),
                new BigDecimal("600"),
                "染色完成");

        facade.approveExpense(task.taskNo(), ExpenseCategory.PROCESSING, "外协加工厂A", new BigDecimal("900"), "委外加工费");
        facade.approveExpense(task.taskNo(), ExpenseCategory.LOGISTICS, "物流公司A", new BigDecimal("100"), "回厂运费");

        QualityInspection inspection = facade.createQualityInspection(
                task.taskNo(),
                "WH-FG",
                new BigDecimal("60"),
                new BigDecimal("55"),
                new BigDecimal("5"),
                "仓管A");

        if (inspection.status() != QualityInspection.Status.PENDING_INBOUND) {
            throw new AssertionError("质检记录创建后应处于待入库状态");
        }

        BatchInbound inbound = facade.receiveInboundFromInspection(
                inspection.inspectionNo(),
                "BATCH-NEW-001",
                new BigDecimal("24"));

        assertDecimal("合格数必须独立入库", inbound.passedQty(), "55");
        assertDecimal("不合格数应被保留", inbound.failedQty(), "5");
        assertDecimal("新缸号库存应等于合格数", facade.getBatchAvailableQty("BATCH-NEW-001"), "55");

        DeliveryOrder deliveryOrder = facade.createDeliveryOrder(
                "DO-001",
                salesOrder.orderNo(),
                "SKU-FABRIC-001",
                List.of(
                        new DeliveryAllocation("BATCH-OPEN-001", new BigDecimal("40")),
                        new DeliveryAllocation("BATCH-NEW-001", new BigDecimal("50"))));

        assertDecimal("出货收入应按订单单价汇总", deliveryOrder.totalRevenue(), "4500");
        assertDecimal("发货后新缸号库存应回写", facade.getBatchAvailableQty("BATCH-NEW-001"), "5");
        assertDecimal("发货后全局库存应正确结余", facade.getItemAvailableQty("SKU-FABRIC-001", "WH-FG"), "5");

        ProfitShareStatement statement = facade.generateProfitShareStatement("2026");
        assertDecimal("净利润应可追溯计算", statement.netProfit(), "1580");
        assertDecimal("合伙人A分成错误", statement.partnerShares().get("合伙人A"), "948");
        assertDecimal("合伙人B分成错误", statement.partnerShares().get("合伙人B"), "632");

        ProfitShareStatement emptyStatement = facade.generateProfitShareStatement("2025");
        assertDecimal("跨期利润不应混入当前报表", emptyStatement.netProfit(), "0");

        if (facade.listJournalEntries().size() != 4) {
            throw new AssertionError("应生成 4 张财务凭证，实际为 " + facade.listJournalEntries().size());
        }
    }

    private static void assertDecimal(String message, BigDecimal actual, String expected) {
        BigDecimal expectedValue = new BigDecimal(expected);
        if (actual.compareTo(expectedValue) != 0) {
            throw new AssertionError(message + "，期望 " + expectedValue + "，实际 " + actual);
        }
    }
}
