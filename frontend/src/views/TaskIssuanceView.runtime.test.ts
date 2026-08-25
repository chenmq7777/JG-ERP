// @vitest-environment jsdom

import { defineComponent } from "vue";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { shallowMount } from "@vue/test-utils";
import TaskIssuanceView from "./TaskIssuanceView.vue";

const {
  fetchProductionAssignmentWorkbench,
  fetchProductionAssignmentDemandsPage,
  fetchProductionAssignmentPendingOrdersPage,
  fetchProductionAssignmentIssuedRecordsPage,
  fetchProductionWorkbench,
  fetchInventoryWorkbench,
  fetchDeliveryWorkbench,
  routerPush,
  routerReplace,
  mockedRoute
} = vi.hoisted(() => ({
  fetchProductionAssignmentWorkbench: vi.fn(),
  fetchProductionAssignmentDemandsPage: vi.fn(),
  fetchProductionAssignmentPendingOrdersPage: vi.fn(),
  fetchProductionAssignmentIssuedRecordsPage: vi.fn(),
  fetchProductionWorkbench: vi.fn(),
  fetchInventoryWorkbench: vi.fn(),
  fetchDeliveryWorkbench: vi.fn(),
  routerPush: vi.fn(),
  routerReplace: vi.fn(),
  mockedRoute: {
    path: "/task-issuance/overview",
    query: {
      source: ""
    } as Record<string, string>
  }
}));

vi.mock("../api/client", () => ({
  fetchProductionAssignmentWorkbench,
  fetchProductionAssignmentDemandsPage,
  fetchProductionAssignmentPendingOrdersPage,
  fetchProductionAssignmentIssuedRecordsPage,
  fetchProductionWorkbench,
  fetchInventoryWorkbench,
  fetchDeliveryWorkbench,
  createLossReview: vi.fn(),
  createProductionAssignment: vi.fn(),
  exportProductionAssignmentWorkbook: vi.fn(),
  fetchProductionAssignmentPrintHtml: vi.fn(),
  exportColorInventorySummaryWorkbook: vi.fn(),
  fetchColorInventorySummaryPrintHtml: vi.fn(),
  exportGreigeFabricWorkbook: vi.fn(),
  fetchGreigeFabricPrintHtml: vi.fn(),
  exportRawMaterialPurchaseWorkbook: vi.fn(),
  fetchRawMaterialPurchasePrintHtml: vi.fn()
}));

vi.mock("../stores/auth", () => ({
  useAuthStore: () => ({
    isSuperAdmin: true,
    permissions: [
      "production-assignment:create",
      "production-task:route",
      "inventory:route",
      "delivery:route"
    ]
  })
}));

vi.mock("vue-router", () => ({
  useRoute: () => mockedRoute,
  useRouter: () => ({
    push: routerPush,
    replace: routerReplace
  })
}));

const ElButtonStub = defineComponent({
  emits: ["click"],
  template: "<button @click=\"$emit('click')\"><slot /></button>"
});

const ElSelectStub = defineComponent({
  template: "<div><slot /></div>"
});

const ElOptionStub = defineComponent({
  template: "<option />"
});

const ElInputStub = defineComponent({
  props: ["modelValue", "placeholder"],
  template: "<input :value=\"modelValue\" :placeholder=\"placeholder\" />"
});

const ElFormStub = defineComponent({
  template: "<form><slot /></form>"
});

const ElFormItemStub = defineComponent({
  template: "<div><slot /></div>"
});

const ElSwitchStub = defineComponent({
  template: "<div><slot /></div>"
});

const ElPaginationStub = defineComponent({
  template: "<div><slot /></div>"
});

const flushPromises = () => new Promise((resolve) => setTimeout(resolve, 0));

function mountTaskIssuanceView() {
  return shallowMount(TaskIssuanceView, {
    global: {
      stubs: {
        "el-button": ElButtonStub,
        "el-select": ElSelectStub,
        "el-option": ElOptionStub,
        "el-input": ElInputStub,
        "el-form": ElFormStub,
        "el-form-item": ElFormItemStub,
        "el-switch": ElSwitchStub,
        "el-pagination": ElPaginationStub
      }
    }
  });
}

const buildIssuedAssignmentsPage = (items: Array<Record<string, unknown>>) => ({
  items,
  page: 1,
  size: 20,
  total: items.length,
  totalPages: 1
});

const buildPendingOrdersPage = (items: Array<Record<string, unknown>>) => ({
  items,
  page: 1,
  size: 20,
  total: items.length,
  totalPages: 1
});

const buildDemandsPage = (items: Array<Record<string, unknown>>) => ({
  items,
  page: 1,
  size: 20,
  total: items.length,
  totalPages: 1
});

describe("TaskIssuanceView runtime follow-up navigation", () => {
  beforeEach(() => {
    vi.clearAllMocks();
    mockedRoute.path = "/task-issuance/assignment-detail";
    mockedRoute.query = {
      source: ""
    };
    fetchProductionAssignmentDemandsPage.mockResolvedValue(
      buildDemandsPage([
        {
          demandNo: "DEM-001",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001",
          warehouseCode: "WH-RAW",
          orderedQty: "100.00",
          inventoryQty: "80.00",
          shortageQty: "20.00"
        }
      ])
    );
    fetchProductionAssignmentPendingOrdersPage
      .mockResolvedValueOnce(buildPendingOrdersPage([
        {
          orderNo: "SO-010",
          orderDate: "2026-06-20",
          customerCode: "CUS-010",
          salesperson: "业务甲",
          deliveryDueDate: "2026-06-25",
          remark: "",
          itemSummary: "待核订单",
          totalOrderedQty: "100.00",
          totalDeliveredQty: "0.00",
          shortageQty: "20.00",
          plannedBy: "理单员甲",
          planningNote: "待下达",
          plannedAt: "2026-06-20T10:00:00",
          latestLossReview: null,
          demands: []
        }
      ]))
      .mockResolvedValueOnce(buildPendingOrdersPage([
        {
          orderNo: "SO-001",
          orderDate: "2026-06-20",
          customerCode: "CUS-001",
          salesperson: "业务甲",
          deliveryDueDate: "2026-06-25",
          remark: "",
          itemSummary: "法兰绒 / 灰",
          totalOrderedQty: "100.00",
          totalDeliveredQty: "0.00",
          shortageQty: "20.00",
          plannedBy: "理单员甲",
          planningNote: "待下达",
          plannedAt: "2026-06-20T10:00:00",
          latestLossReview: {
            reviewNo: "LR-001",
            lossRate: "0.08",
            note: "正常损耗",
            reviewedBy: "老板",
            reviewedAt: "2026-06-20T11:00:00"
          },
          demands: []
        }
      ]));
    fetchProductionAssignmentIssuedRecordsPage.mockResolvedValue(buildIssuedAssignmentsPage([
      {
        assignmentNo: "PA-001",
        salesOrderNo: "SO-001",
        lossReviewNo: "LR-001",
        instructionSheetNo: "INS-001",
        embryoDetailNo: "EMB-001",
        tasks: [
          {
            taskNo: "PT-001",
            taskStatus: "IN_PROGRESS",
            itemCode: "FAB-001",
            merchandiser: "张三",
            plannedInputQty: "21.60",
            totalInputQty: "18.00",
            totalOutputQty: "15.00"
          },
          {
            taskNo: "PT-003",
            taskStatus: "CREATED",
            itemCode: "FAB-001-B",
            merchandiser: "王五",
            plannedInputQty: "20.50",
            totalInputQty: "0.00",
            totalOutputQty: "0.00"
          }
        ],
        taskNo: "PT-001",
        taskStatus: "IN_PROGRESS",
        issuedBy: "老板",
        merchandiser: "张三",
        lossRate: "0.08",
        totalShortageQty: "20.00",
        totalPlannedInputQty: "21.60",
        note: "先走染色",
        issuedAt: "2026-06-20T12:00:00"
      },
      {
        assignmentNo: "PA-002",
        salesOrderNo: "SO-002",
        lossReviewNo: "LR-002",
        instructionSheetNo: "INS-002",
        embryoDetailNo: "EMB-002",
        tasks: [
          {
            taskNo: "PT-002",
            taskStatus: "COMPLETED",
            itemCode: "FAB-002",
            merchandiser: "李四",
            plannedInputQty: "10.50",
            totalInputQty: "10.50",
            totalOutputQty: "10.00"
          }
        ],
        taskNo: "PT-002",
        taskStatus: "COMPLETED",
        issuedBy: "老板",
        merchandiser: "李四",
        lossRate: "0.05",
        totalShortageQty: "10.00",
        totalPlannedInputQty: "10.50",
        note: "已完成",
        issuedAt: "2026-06-20T13:00:00"
      }
    ]));
    fetchProductionAssignmentWorkbench.mockResolvedValue({
      summary: {
        pendingOrders: 1,
        pendingLossReviews: 0,
        readyToIssueOrders: 0,
        issuedAssignments: 1,
        totalShortageQty: "20.00"
      },
      pendingOrders: [
        {
          orderNo: "SO-001",
          orderDate: "2026-06-20",
          customerCode: "CUS-001",
          salesperson: "业务甲",
          deliveryDueDate: "2026-06-25",
          remark: "",
          itemSummary: "法兰绒 / 灰",
          totalOrderedQty: "100.00",
          totalDeliveredQty: "0.00",
          shortageQty: "20.00",
          plannedBy: "理单员甲",
          planningNote: "待下达",
          plannedAt: "2026-06-20T10:00:00",
          latestLossReview: {
            reviewNo: "LR-001",
            lossRate: "0.08",
            note: "正常损耗",
            reviewedBy: "老板",
            reviewedAt: "2026-06-20T11:00:00"
          },
          demands: []
        }
      ],
      issuedAssignments: [
        {
          assignmentNo: "PA-001",
          salesOrderNo: "SO-001",
          lossReviewNo: "LR-001",
          instructionSheetNo: "INS-001",
          embryoDetailNo: "EMB-001",
          tasks: [
            {
              taskNo: "PT-001",
              taskStatus: "IN_PROGRESS",
              itemCode: "FAB-001",
              merchandiser: "张三",
              plannedInputQty: "21.60",
              totalInputQty: "18.00",
              totalOutputQty: "15.00"
            },
            {
              taskNo: "PT-003",
              taskStatus: "CREATED",
              itemCode: "FAB-001-B",
              merchandiser: "王五",
              plannedInputQty: "20.50",
              totalInputQty: "0.00",
              totalOutputQty: "0.00"
            }
          ],
          taskNo: "PT-001",
          taskStatus: "IN_PROGRESS",
          issuedBy: "老板",
          merchandiser: "张三",
          lossRate: "0.08",
          totalShortageQty: "20.00",
          totalPlannedInputQty: "21.60",
          note: "先走染色",
          issuedAt: "2026-06-20T12:00:00"
        },
        {
          assignmentNo: "PA-002",
          salesOrderNo: "SO-002",
          lossReviewNo: "LR-002",
          instructionSheetNo: "INS-002",
          embryoDetailNo: "EMB-002",
          tasks: [
            {
              taskNo: "PT-002",
              taskStatus: "COMPLETED",
              itemCode: "FAB-002",
              merchandiser: "李四",
              plannedInputQty: "10.50",
              totalInputQty: "10.50",
              totalOutputQty: "10.00"
            }
          ],
          taskNo: "PT-002",
          taskStatus: "COMPLETED",
          issuedBy: "老板",
          merchandiser: "李四",
          lossRate: "0.05",
          totalShortageQty: "10.00",
          totalPlannedInputQty: "10.50",
          note: "已完成",
          issuedAt: "2026-06-20T13:00:00"
        }
      ]
    });
    fetchProductionWorkbench.mockResolvedValue({
      summary: {
        activeTasks: 1,
        plannedInputQty: "21.60",
        reportedInputQty: "18.00",
        reportedOutputQty: "15.00",
        totalProcessingFee: "66.00"
      },
      tasks: [
        {
          taskNo: "PT-001",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001",
          merchandiser: "张三",
          status: "IN_PROGRESS",
          plannedInputQty: "21.60",
          totalInputQty: "18.00",
          totalOutputQty: "15.00",
          totalProcessingFee: "66.00",
          processReports: []
        },
        {
          taskNo: "PT-002",
          salesOrderNo: "SO-002",
          itemCode: "FAB-002",
          merchandiser: "李四",
          status: "COMPLETED",
          plannedInputQty: "10.50",
          totalInputQty: "10.50",
          totalOutputQty: "10.00",
          totalProcessingFee: "20.00",
          processReports: []
        }
      ]
    });
    fetchInventoryWorkbench.mockResolvedValue({
      summary: {
        pendingTasks: 1,
        totalReceivedQty: "10.00",
        totalPassedQty: "10.00",
        totalFailedQty: "0.00",
        totalAvailableQty: "10.00"
      },
      pendingTasks: [
        {
          taskNo: "PT-001",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001",
          merchandiser: "张三",
          status: "IN_PROGRESS",
          plannedInputQty: "21.60",
          reportedOutputQty: "15.00"
        }
      ],
      pendingQualityChecks: [],
      inbounds: [
        {
          inboundNo: "INB-002",
          taskNo: "PT-002",
          warehouseCode: "WH-FG",
          batchNo: "LOT-002",
          itemCode: "FAB-002",
          inboundDate: "2026-06-20T13:30:00",
          receivedQty: "10.00",
          passedQty: "10.00",
          failedQty: "0.00",
          unitCost: "20.00"
        }
      ]
    });
    fetchDeliveryWorkbench.mockResolvedValue({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 1,
        pendingOrders: 1,
        availableBatchLots: 1,
        createdDeliveryOrders: 1,
        pendingShipmentQty: "15.00",
        reworkInProgressLots: 1,
        reworkPendingSettlementLots: 0,
        reworkSettledLots: 0
      },
      planningOrders: [],
      productionTasks: [
        {
          taskNo: "PT-001",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001",
          merchandiser: "张三",
          status: "IN_PROGRESS",
          plannedInputQty: "21.60",
          reportedOutputQty: "15.00",
          totalProcessingFee: "66.00"
        }
      ],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          itemCode: "FAB-001",
          productName: "法兰绒",
          colorName: "灰",
          orderQty: "100.00",
          shippedQty: "20.00",
          pendingQty: "80.00",
          deliveryDueDate: "2026-06-25",
          remark: "",
          status: "PARTIALLY_SHIPPED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "FAB-001",
          warehouseCode: "WH-FG",
          processType: "DYEING",
          outsourceFactory: "染厂A",
          productName: "法兰绒",
          colorName: "灰",
          availableQty: "18.00",
          stockQty: "20.00",
          pendingReworkQty: "2.00",
          deliveryLockReason: "PENDING_RECONCILIATION_AFTER_REWORK",
          pendingReworkNo: "RW-001",
          pendingReworkSettlementStatus: "IN_PROGRESS",
          pendingReworkReturnedAt: "2026-06-19T10:30:00",
          inboundAt: "2026-06-19T10:00:00"
        }
      ],
      deliveryOrders: [
        {
          deliveryNo: "DO-001",
          orderNo: "SO-002",
          customerName: "客户乙",
          createdAt: "2026-06-20T14:00:00",
          totalQty: "10.00",
          status: "CREATED"
        }
      ]
    });
  });

  it("总览子页不应继续渲染待核损耗和已下达记录主区块", async () => {
    mockedRoute.path = "/task-issuance/overview";

    const wrapper = shallowMount(TaskIssuanceView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-switch": ElSwitchStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("任务下达总览");
    expect(wrapper.text()).not.toContain("PA-001");
    expect(wrapper.text()).not.toContain("PA-002");
    expect(wrapper.text()).not.toContain("SO-010");
  });

  it("选中已下达记录后应显示单据重打与重导入口", async () => {
    mockedRoute.path = "/task-issuance/assignment-detail";
    const wrapper = mountTaskIssuanceView();

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("重打加工指示单");
    expect(wrapper.text()).toContain("重导加工指示单");
    expect(wrapper.text()).toContain("重打颜色库存汇总");
    expect(wrapper.text()).toContain("重导颜色库存汇总");
    expect(wrapper.text()).toContain("重打坯布明细");
    expect(wrapper.text()).toContain("重导坯布明细");
    expect(wrapper.text()).toContain("重打原料采购明细");
    expect(wrapper.text()).toContain("重导原料采购明细");
  });

  it("应独立读取已下达记录分页数据", async () => {
    mockedRoute.path = "/task-issuance/issued-records";
    const wrapper = mountTaskIssuanceView();

    await flushPromises();
    await flushPromises();

    expect(fetchProductionAssignmentIssuedRecordsPage).toHaveBeenCalledWith({
      page: 1,
      size: 20
    });
    expect(wrapper.text()).toContain("PA-001");
  });

  it("应分别读取待核损耗订单与已核损耗待下达分页数据", async () => {
    mockedRoute.path = "/task-issuance/pending-loss-review";
    const wrapper = mountTaskIssuanceView();

    await flushPromises();
    await flushPromises();

    expect(fetchProductionAssignmentPendingOrdersPage).toHaveBeenNthCalledWith(1, "pending-loss-review", {
      page: 1,
      size: 20
    });
    expect(fetchProductionAssignmentPendingOrdersPage).toHaveBeenNthCalledWith(2, "ready-to-issue", {
      page: 1,
      size: 20
    });
    expect(wrapper.text()).toContain("SO-010");
    expect(wrapper.text()).not.toContain("SO-001");
  });

  it("缺口明细子页应独立读取分页数据", async () => {
    mockedRoute.path = "/task-issuance/demands";
    mockedRoute.query.orderNo = "SO-001";

    const wrapper = mountTaskIssuanceView();

    await flushPromises();
    await flushPromises();

    expect(fetchProductionAssignmentDemandsPage).toHaveBeenCalledWith({
      orderNo: "SO-001",
      page: 1,
      size: 20
    });
    expect(wrapper.text()).toContain("DEM-001");
    expect(wrapper.text()).toContain("FAB-001");
  });

  it("待核损耗子页应使用独立的页码参数", async () => {
    mockedRoute.path = "/task-issuance/pending-loss-review";
    mockedRoute.query.pendingLossReviewPage = "2";
    mockedRoute.query.pendingLossReviewSize = "10";

    const wrapper = mountTaskIssuanceView();

    await flushPromises();
    await flushPromises();

    expect(fetchProductionAssignmentPendingOrdersPage).toHaveBeenNthCalledWith(1, "pending-loss-review", {
      page: 2,
      size: 10
    });
    expect(fetchProductionAssignmentPendingOrdersPage).toHaveBeenNthCalledWith(2, "ready-to-issue", {
      page: 1,
      size: 20
    });
    expect(wrapper.text()).toContain("待核损耗订单");
  });

  it("已核损耗待下达子页应使用独立的页码参数", async () => {
    mockedRoute.path = "/task-issuance/ready-to-issue";
    mockedRoute.query.readyToIssuePage = "3";
    mockedRoute.query.readyToIssueSize = "5";

    const wrapper = mountTaskIssuanceView();

    await flushPromises();
    await flushPromises();

    expect(fetchProductionAssignmentPendingOrdersPage).toHaveBeenNthCalledWith(1, "pending-loss-review", {
      page: 1,
      size: 20
    });
    expect(fetchProductionAssignmentPendingOrdersPage).toHaveBeenNthCalledWith(2, "ready-to-issue", {
      page: 3,
      size: 5
    });
    expect(wrapper.text()).toContain("已核损耗待下达");
  });

  it("切换待下达订单时应把 orderNo 回写到 URL query", async () => {
    const wrapper = shallowMount(TaskIssuanceView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-switch": ElSwitchStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as { selectOrder: (orderNo: string) => void };
    vm.selectOrder("SO-001");
    await flushPromises();

    expect(routerReplace).toHaveBeenCalledWith({
      query: expect.objectContaining({
        orderNo: "SO-001"
      })
    });
  });

  it("切换已下达记录时应进入下达详情子页并带上 assignmentNo 和 orderNo", async () => {
    const wrapper = shallowMount(TaskIssuanceView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-switch": ElSwitchStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as { selectIssuedAssignment: (assignmentNo: string) => void };
    vm.selectIssuedAssignment("PA-001");
    await flushPromises();

    expect(routerPush).toHaveBeenCalledWith({
      path: "/task-issuance/assignment-detail",
      query: expect.objectContaining({
        assignmentNo: "PA-001",
        orderNo: "SO-001",
        issuedPage: "1",
        issuedSize: "20"
      })
    });
  });

  it("应展示来自财务返工核销的回跳提示", async () => {
    mockedRoute.query.source = "finance-rework";
    mockedRoute.path = "/task-issuance/assignment-detail";
    const wrapper = mountTaskIssuanceView();

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("来自财务返工核销");
  });

  it("应展示来自财务返工核销的释放结果提示", async () => {
    mockedRoute.query.source = "finance-rework";
    mockedRoute.query.batchNo = "REC-LOT-02";
    mockedRoute.query.releasedState = "RELEASED";
    mockedRoute.query.releasedAvailableQty = "18.00";
    mockedRoute.query.releasedPendingReworkNo = "";
    mockedRoute.path = "/task-issuance/assignment-detail";
    const wrapper = mountTaskIssuanceView();

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("REC-LOT-02 已解除返工占用");
    expect(wrapper.text()).toContain("当前可发数量 18.00");
  });

  it("待核销返工批次应展示真实返工核销状态字段", async () => {
    mockedRoute.path = "/task-issuance/assignment-detail";
    const wrapper = mountTaskIssuanceView();

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("返工中");
  });

  it("应展示待核销返工批次状态摘要", async () => {
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 1,
        pendingOrders: 1,
        availableBatchLots: 2,
        createdDeliveryOrders: 1,
        pendingShipmentQty: "15.00"
      },
      planningOrders: [],
      productionTasks: [
        {
          taskNo: "PT-001",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001",
          merchandiser: "张三",
          status: "IN_PROGRESS",
          plannedInputQty: "21.60",
          reportedOutputQty: "15.00",
          totalProcessingFee: "66.00"
        }
      ],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          itemCode: "FAB-001",
          productName: "法兰绒",
          colorName: "灰",
          orderQty: "100.00",
          shippedQty: "20.00",
          pendingQty: "80.00",
          deliveryDueDate: "2026-06-25",
          remark: "",
          status: "PARTIALLY_SHIPPED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "FAB-001",
          warehouseCode: "WH-FG",
          processType: "DYEING",
          outsourceFactory: "染厂A",
          productName: "法兰绒",
          colorName: "灰",
          availableQty: "18.00",
          stockQty: "20.00",
          pendingReworkQty: "2.00",
          deliveryLockReason: "PENDING_RECONCILIATION_AFTER_REWORK",
          pendingReworkNo: "RW-001",
          pendingReworkSettlementStatus: "PENDING",
          pendingReworkReturnedAt: "2026-06-19T10:30:00",
          inboundAt: "2026-06-19T10:00:00"
        },
        {
          batchNo: "REC-LOT-03",
          orderNo: "SO-001",
          itemCode: "FAB-001",
          warehouseCode: "WH-FG",
          processType: "FINISHING",
          outsourceFactory: "后整理厂B",
          productName: "法兰绒",
          colorName: "灰",
          availableQty: "12.00",
          stockQty: "14.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "RW-002",
          pendingReworkSettlementStatus: "SETTLED",
          pendingReworkReturnedAt: "2026-06-20T11:00:00",
          inboundAt: "2026-06-20T10:20:00"
        }
      ],
      deliveryOrders: []
    });

    mockedRoute.path = "/task-issuance/assignment-detail";
    const wrapper = mountTaskIssuanceView();

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("返工状态摘要");
    expect(wrapper.text()).toContain("返工中 0");
    expect(wrapper.text()).toContain("未核销 1");
    expect(wrapper.text()).toContain("已核销 1");
  });

  it("老板页应优先展示后端返回的返工状态汇总字段", async () => {
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 1,
        pendingOrders: 1,
        availableBatchLots: 2,
        createdDeliveryOrders: 1,
        pendingShipmentQty: "15.00",
        reworkInProgressLots: 2,
        reworkPendingSettlementLots: 3,
        reworkSettledLots: 4
      },
      planningOrders: [],
      productionTasks: [
        {
          taskNo: "PT-001",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001",
          merchandiser: "张三",
          status: "IN_PROGRESS",
          plannedInputQty: "21.60",
          reportedOutputQty: "15.00",
          totalProcessingFee: "66.00"
        }
      ],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          itemCode: "FAB-001",
          productName: "法兰绒",
          colorName: "灰",
          orderQty: "100.00",
          shippedQty: "20.00",
          pendingQty: "80.00",
          deliveryDueDate: "2026-06-25",
          remark: "",
          status: "PARTIALLY_SHIPPED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "FAB-001",
          warehouseCode: "WH-FG",
          processType: "DYEING",
          outsourceFactory: "染厂A",
          productName: "法兰绒",
          colorName: "灰",
          availableQty: "18.00",
          stockQty: "20.00",
          pendingReworkQty: "2.00",
          deliveryLockReason: "PENDING_RECONCILIATION_AFTER_REWORK",
          pendingReworkNo: "RW-001",
          pendingReworkSettlementStatus: "PENDING",
          pendingReworkReturnedAt: "2026-06-19T10:30:00",
          inboundAt: "2026-06-19T10:00:00"
        }
      ],
      deliveryOrders: []
    });

    mockedRoute.path = "/task-issuance/assignment-detail";
    const wrapper = mountTaskIssuanceView();

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("返工中 2");
    expect(wrapper.text()).toContain("未核销 3");
    expect(wrapper.text()).toContain("已核销 4");
    expect(wrapper.text()).toContain("返工状态");
    expect(wrapper.text()).toContain("2 / 3 / 4");
  });

  it("应高亮来自财务返工核销的目标返工批次", async () => {
    mockedRoute.query.source = "finance-rework";
    mockedRoute.query.batchNo = "REC-LOT-03";
    mockedRoute.query.releasedState = "PENDING";
    mockedRoute.query.releasedAvailableQty = "12.00";
    mockedRoute.query.releasedPendingReworkNo = "RW-002";

    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 1,
        pendingOrders: 1,
        availableBatchLots: 2,
        createdDeliveryOrders: 1,
        pendingShipmentQty: "15.00"
      },
      planningOrders: [],
      productionTasks: [
        {
          taskNo: "PT-001",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001",
          merchandiser: "张三",
          status: "IN_PROGRESS",
          plannedInputQty: "21.60",
          reportedOutputQty: "15.00",
          totalProcessingFee: "66.00"
        }
      ],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          itemCode: "FAB-001",
          productName: "法兰绒",
          colorName: "灰",
          orderQty: "100.00",
          shippedQty: "20.00",
          pendingQty: "80.00",
          deliveryDueDate: "2026-06-25",
          remark: "",
          status: "PARTIALLY_SHIPPED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "FAB-001",
          warehouseCode: "WH-FG",
          processType: "DYEING",
          outsourceFactory: "染厂A",
          productName: "法兰绒",
          colorName: "灰",
          availableQty: "18.00",
          stockQty: "20.00",
          pendingReworkQty: "2.00",
          deliveryLockReason: "PENDING_RECONCILIATION_AFTER_REWORK",
          pendingReworkNo: "RW-001",
          pendingReworkReturnedAt: "2026-06-19T10:30:00",
          inboundAt: "2026-06-19T10:00:00"
        },
        {
          batchNo: "REC-LOT-03",
          orderNo: "SO-001",
          itemCode: "FAB-001",
          warehouseCode: "WH-FG",
          processType: "FINISHING",
          outsourceFactory: "后整理厂B",
          productName: "法兰绒",
          colorName: "灰",
          availableQty: "12.00",
          stockQty: "14.00",
          pendingReworkQty: "2.00",
          deliveryLockReason: "PENDING_RECONCILIATION_AFTER_REWORK",
          pendingReworkNo: "RW-002",
          pendingReworkReturnedAt: "2026-06-20T11:00:00",
          inboundAt: "2026-06-20T10:20:00"
        }
      ],
      deliveryOrders: [
        {
          deliveryNo: "DO-001",
          orderNo: "SO-002",
          customerName: "客户乙",
          createdAt: "2026-06-20T14:00:00",
          totalQty: "10.00",
          status: "CREATED"
        }
      ]
    });

    mockedRoute.path = "/task-issuance/assignment-detail";
    const wrapper = mountTaskIssuanceView();

    await flushPromises();
    await flushPromises();

    expect(wrapper.html()).toContain("is-finance-release-target");
    expect(wrapper.text()).toContain("RW-002 / REC-LOT-03 / FINISHING / 后整理厂B");
    expect(wrapper.text()).toContain("仍占用");
    expect(wrapper.html()).toContain("finance-release-pill--pending");
  });

  it("点击已下达记录后应保留详情区单据操作上下文", async () => {
    mockedRoute.path = "/task-issuance/assignment-detail";
    const wrapper = mountTaskIssuanceView();

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("PA-001");
    expect(wrapper.text()).toContain("INS-001");
    expect(wrapper.text()).toContain("EMB-001");
    expect(wrapper.text()).toContain("重打加工指示单");
    expect(wrapper.text()).toContain("重导原料采购明细");
  });

  it("选中已下达记录后应在同一详情操作区看到单据重打重导与下游跳转入口", async () => {
    mockedRoute.path = "/task-issuance/assignment-detail";
    const wrapper = mountTaskIssuanceView();

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("重打加工指示单");
    expect(wrapper.text()).toContain("重导加工指示单");
    expect(wrapper.text()).toContain("去生产跟单");
    expect(wrapper.text()).toContain("去仓库质检");
    expect(wrapper.text()).toContain("去理单发货");
  });

  it("应从已下达记录跳到生产、仓库和理单页", async () => {
    mockedRoute.path = "/task-issuance/assignment-detail";
    const wrapper = shallowMount(TaskIssuanceView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-switch": ElSwitchStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const buttons = wrapper.findAll("button");
    const productionButton = buttons.find((button) => button.text().includes("去生产跟单"));
    const inventoryButton = buttons.find((button) => button.text().includes("去仓库质检"));
    const deliveryButton = buttons.find((button) => button.text().includes("去理单发货"));

    expect(productionButton).toBeTruthy();
    expect(inventoryButton).toBeTruthy();
    expect(deliveryButton).toBeTruthy();

    await productionButton!.trigger("click");
    await inventoryButton!.trigger("click");
    await deliveryButton!.trigger("click");

    expect(routerPush).toHaveBeenNthCalledWith(1, {
      path: "/production/tasks",
      query: {
        taskNo: "PT-001",
        orderNo: "SO-001",
        source: "task-issuance"
      }
    });
    expect(routerPush).toHaveBeenNthCalledWith(2, {
      path: "/inventory/pending-tasks",
      query: {
        taskNo: "PT-001",
        orderNo: "SO-001",
        source: "task-issuance"
      }
    });
    expect(routerPush).toHaveBeenNthCalledWith(3, {
      path: "/delivery/pending-orders",
      query: {
        orderNo: "SO-001",
        source: "task-issuance"
      }
    });
  });

  it("应从已下达详情跳到财务返工核销页并带上下钻上下文", async () => {
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 1,
        pendingOrders: 1,
        availableBatchLots: 1,
        createdDeliveryOrders: 1,
        pendingShipmentQty: "15.00"
      },
      planningOrders: [],
      productionTasks: [
        {
          taskNo: "PT-001",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001",
          merchandiser: "张三",
          status: "IN_PROGRESS",
          plannedInputQty: "21.60",
          reportedOutputQty: "15.00",
          totalProcessingFee: "66.00"
        }
      ],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          itemCode: "FAB-001",
          productName: "法兰绒",
          colorName: "灰",
          orderQty: "100.00",
          shippedQty: "20.00",
          pendingQty: "80.00",
          deliveryDueDate: "2026-06-25",
          remark: "",
          status: "PARTIALLY_SHIPPED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "FAB-001",
          warehouseCode: "WH-FG",
          processType: "DYEING",
          outsourceFactory: "染厂A",
          productName: "法兰绒",
          colorName: "灰",
          availableQty: "18.00",
          stockQty: "20.00",
          pendingReworkQty: "2.00",
          deliveryLockReason: "PENDING_RECONCILIATION_AFTER_REWORK",
          pendingReworkNo: "RW-001",
          pendingReworkReturnedAt: "2026-06-19T10:30:00",
          inboundAt: "2026-06-19T10:00:00"
        },
        {
          batchNo: "REC-LOT-03",
          orderNo: "SO-001",
          itemCode: "FAB-001",
          warehouseCode: "WH-FG",
          processType: "FINISHING",
          outsourceFactory: "后整理厂B",
          productName: "法兰绒",
          colorName: "灰",
          availableQty: "12.00",
          stockQty: "14.00",
          pendingReworkQty: "2.00",
          deliveryLockReason: "PENDING_RECONCILIATION_AFTER_REWORK",
          pendingReworkNo: "RW-002",
          pendingReworkReturnedAt: "2026-06-20T11:00:00",
          inboundAt: "2026-06-20T10:20:00"
        }
      ],
      deliveryOrders: [
        {
          deliveryNo: "DO-001",
          orderNo: "SO-002",
          customerName: "客户乙",
          createdAt: "2026-06-20T14:00:00",
          totalQty: "10.00",
          status: "CREATED"
        }
      ]
    });

    mockedRoute.path = "/task-issuance/assignment-detail";
    const wrapper = mountTaskIssuanceView();

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("待核销返工批次");
    expect(wrapper.text()).toContain("RW-001 / REC-LOT-02 / DYEING / 染厂A");
    expect(wrapper.text()).toContain("RW-002 / REC-LOT-03 / FINISHING / 后整理厂B");

    const financeButtons = wrapper.findAll("button").filter((button) => button.text().includes("去财务核销"));
    expect(financeButtons.length).toBeGreaterThan(1);

    await financeButtons[financeButtons.length - 1].trigger("click");

    expect(routerPush).toHaveBeenCalledWith({
      path: "/finance/pending-rework-candidates",
      query: {
        focus: "pending-rework",
        source: "task-issuance",
        orderNo: "SO-001",
        reworkNo: "RW-002",
        batchNo: "REC-LOT-03",
        processType: "FINISHING",
        factory: "后整理厂B",
        dateStart: "2026-06-20",
        dateEnd: "2026-06-20"
      }
    });
  });

  it("详情追踪入口应优先使用 tasks 集合中的首条任务", async () => {
    fetchProductionAssignmentIssuedRecordsPage.mockResolvedValueOnce(buildIssuedAssignmentsPage([
      {
        assignmentNo: "PA-001",
        salesOrderNo: "SO-001",
        lossReviewNo: "LR-001",
        instructionSheetNo: "INS-001",
        embryoDetailNo: "EMB-001",
        tasks: [
          {
            taskNo: "PT-009",
            taskStatus: "CREATED",
            itemCode: "FAB-009",
            merchandiser: "外协九组",
            plannedInputQty: "30.00",
            totalInputQty: "0.00",
            totalOutputQty: "0.00"
          }
        ],
        taskNo: "PT-001",
        taskStatus: "IN_PROGRESS",
        issuedBy: "老板",
        merchandiser: "张三",
        lossRate: "0.08",
        totalShortageQty: "20.00",
        totalPlannedInputQty: "21.60",
        note: "先走染色",
        issuedAt: "2026-06-20T12:00:00"
      }
    ]));
    fetchProductionAssignmentWorkbench.mockResolvedValueOnce({
      summary: {
        pendingOrders: 1,
        pendingLossReviews: 0,
        readyToIssueOrders: 0,
        issuedAssignments: 1,
        totalShortageQty: "20.00"
      },
      pendingOrders: [
        {
          orderNo: "SO-001",
          orderDate: "2026-06-20",
          customerCode: "CUS-001",
          salesperson: "业务甲",
          deliveryDueDate: "2026-06-25",
          remark: "",
          itemSummary: "法兰绒 / 灰",
          totalOrderedQty: "100.00",
          totalDeliveredQty: "0.00",
          shortageQty: "20.00",
          plannedBy: "理单员甲",
          planningNote: "待下达",
          plannedAt: "2026-06-20T10:00:00",
          latestLossReview: {
            reviewNo: "LR-001",
            lossRate: "0.08",
            note: "正常损耗",
            reviewedBy: "老板",
            reviewedAt: "2026-06-20T11:00:00"
          },
          demands: []
        }
      ],
      issuedAssignments: [
        {
          assignmentNo: "PA-001",
          salesOrderNo: "SO-001",
          lossReviewNo: "LR-001",
          instructionSheetNo: "INS-001",
          embryoDetailNo: "EMB-001",
          tasks: [
            {
              taskNo: "PT-009",
              taskStatus: "CREATED",
              itemCode: "FAB-009",
              merchandiser: "外协九组",
              plannedInputQty: "30.00",
              totalInputQty: "0.00",
              totalOutputQty: "0.00"
            }
          ],
          taskNo: "PT-001",
          taskStatus: "IN_PROGRESS",
          issuedBy: "老板",
          merchandiser: "张三",
          lossRate: "0.08",
          totalShortageQty: "20.00",
          totalPlannedInputQty: "21.60",
          note: "先走染色",
          issuedAt: "2026-06-20T12:00:00"
        }
      ]
    });

    mockedRoute.path = "/task-issuance/assignment-detail";
    const wrapper = mountTaskIssuanceView();

    await flushPromises();
    await flushPromises();

    const buttons = wrapper.findAll("button");
    const productionButton = buttons.find((button) => button.text().includes("去生产跟单"));
    const inventoryButton = buttons.find((button) => button.text().includes("去仓库质检"));

    expect(productionButton).toBeTruthy();
    expect(inventoryButton).toBeTruthy();

    await productionButton!.trigger("click");
    await inventoryButton!.trigger("click");

    expect(routerPush).toHaveBeenNthCalledWith(1, {
      path: "/production/tasks",
      query: {
        taskNo: "PT-009",
        orderNo: "SO-001",
        source: "task-issuance"
      }
    });
    expect(routerPush).toHaveBeenNthCalledWith(2, {
      path: "/inventory/pending-tasks",
      query: {
        taskNo: "PT-009",
        orderNo: "SO-001",
        source: "task-issuance"
      }
    });
  });

  it("应展示导出老板追踪清单入口", async () => {
    const wrapper = shallowMount(TaskIssuanceView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-switch": ElSwitchStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("导出老板追踪清单");
  });

  it("应展示打印老板追踪清单入口", async () => {
    const wrapper = shallowMount(TaskIssuanceView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-switch": ElSwitchStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("打印老板追踪清单");
  });

  it("应展示复制任务摘要入口", async () => {
    mockedRoute.path = "/task-issuance/assignment-detail";
    const wrapper = mountTaskIssuanceView();

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("复制任务摘要");
  });

  it("应在下达详情中展示后续执行进度摘要", async () => {
    mockedRoute.path = "/task-issuance/assignment-detail";
    const wrapper = mountTaskIssuanceView();

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("生产执行");
    expect(wrapper.text()).toContain("IN_PROGRESS");
    expect(wrapper.text()).toContain("累计投料 18.00 / 累计产出 15.00");
    expect(wrapper.text()).toContain("仓库进度");
    expect(wrapper.text()).toContain("待登记质检");
    expect(wrapper.text()).toContain("待质检 1 / 待入库 0");
    expect(wrapper.text()).toContain("发货进度");
    expect(wrapper.text()).toContain("待安排发货");
    expect(wrapper.text()).toContain("已发 20.00 / 待发 80.00");
  });

  it("应在下达详情中展示订单级关联任务汇总", async () => {
    fetchProductionWorkbench.mockResolvedValueOnce({
      summary: {
        activeTasks: 2,
        plannedInputQty: "42.10",
        reportedInputQty: "18.00",
        reportedOutputQty: "15.00",
        totalProcessingFee: "66.00"
      },
      tasks: [
        {
          taskNo: "PT-001",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001",
          merchandiser: "张三",
          status: "IN_PROGRESS",
          plannedInputQty: "21.60",
          totalInputQty: "18.00",
          totalOutputQty: "15.00",
          totalProcessingFee: "66.00",
          processReports: []
        },
        {
          taskNo: "PT-003",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001-B",
          merchandiser: "王五",
          status: "CREATED",
          plannedInputQty: "20.50",
          totalInputQty: "0.00",
          totalOutputQty: "0.00",
          totalProcessingFee: "0.00",
          processReports: []
        }
      ]
    });

    mockedRoute.path = "/task-issuance/assignment-detail";
    const wrapper = mountTaskIssuanceView();

    await flushPromises();
    await flushPromises();

    (
      wrapper.vm as unknown as { selectedIssuedAssignmentNo: string }
    ).selectedIssuedAssignmentNo = "PA-001";
    await flushPromises();

    expect(wrapper.text()).toContain("关联任务数");
    expect(wrapper.text()).toContain("2");
    expect(wrapper.text()).toContain("任务状态分布");
    expect(wrapper.text()).toContain("IN_PROGRESS×1 / CREATED×1");
    expect(wrapper.text()).toContain("订单级累计产出");
    expect(wrapper.text()).toContain("15.00");
  });

  it("订单级聚合后应按全部关联任务判断待工序上报", async () => {
    fetchProductionWorkbench.mockResolvedValueOnce({
      summary: {
        activeTasks: 2,
        plannedInputQty: "42.10",
        reportedInputQty: "18.00",
        reportedOutputQty: "15.00",
        totalProcessingFee: "66.00"
      },
      tasks: [
        {
          taskNo: "PT-001",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001",
          merchandiser: "张三",
          status: "IN_PROGRESS",
          plannedInputQty: "21.60",
          totalInputQty: "18.00",
          totalOutputQty: "15.00",
          totalProcessingFee: "66.00",
          processReports: []
        },
        {
          taskNo: "PT-003",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001-B",
          merchandiser: "王五",
          status: "CREATED",
          plannedInputQty: "20.50",
          totalInputQty: "0.00",
          totalOutputQty: "0.00",
          totalProcessingFee: "0.00",
          processReports: []
        }
      ]
    });

    mockedRoute.path = "/task-issuance/assignment-detail";
    const wrapper = mountTaskIssuanceView();

    await flushPromises();
    await flushPromises();

    (
      wrapper.vm as unknown as { selectedIssuedAssignmentNo: string }
    ).selectedIssuedAssignmentNo = "PA-001";
    await flushPromises();

    expect(wrapper.text()).not.toContain("待工序上报");
    expect(wrapper.text()).toContain("生产进行中");
  });

  it("已下达记录列表应按 tasks 集合展示聚合任务号与状态", async () => {
    mockedRoute.path = "/task-issuance/issued-records";
    const wrapper = shallowMount(TaskIssuanceView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-switch": ElSwitchStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    (
      wrapper.vm as unknown as { selectedIssuedAssignmentNo: string }
    ).selectedIssuedAssignmentNo = "PA-001";
    await flushPromises();

    const issuedRow = wrapper
      .findAll("tr")
      .find((row) => row.text().includes("PA-001"));

    expect(issuedRow?.text()).toContain("PT-001 等2条");
    expect(issuedRow?.text()).toContain("IN_PROGRESS×1 / CREATED×1");
  });

  it("应在下达详情中展示关联任务明细表", async () => {
    fetchProductionWorkbench.mockResolvedValueOnce({
      summary: {
        activeTasks: 2,
        plannedInputQty: "42.10",
        reportedInputQty: "18.00",
        reportedOutputQty: "15.00",
        totalProcessingFee: "66.00"
      },
      tasks: [
        {
          taskNo: "PT-001",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001",
          merchandiser: "张三",
          status: "IN_PROGRESS",
          plannedInputQty: "21.60",
          totalInputQty: "18.00",
          totalOutputQty: "15.00",
          totalProcessingFee: "66.00",
          processReports: []
        },
        {
          taskNo: "PT-003",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001-B",
          merchandiser: "王五",
          status: "CREATED",
          plannedInputQty: "20.50",
          totalInputQty: "0.00",
          totalOutputQty: "0.00",
          totalProcessingFee: "0.00",
          processReports: []
        }
      ]
    });

    mockedRoute.path = "/task-issuance/assignment-detail";
    const wrapper = mountTaskIssuanceView();

    await flushPromises();
    await flushPromises();

    (
      wrapper.vm as unknown as { selectedIssuedAssignmentNo: string }
    ).selectedIssuedAssignmentNo = "PA-001";
    await flushPromises();

    expect(wrapper.text()).toContain("关联任务号");
    expect(wrapper.text()).toContain("PT-001");
    expect(wrapper.text()).toContain("PT-003");
  });

  it("后端已返回 tasks 集合时应优先展示该集合中的关联任务", async () => {
    fetchProductionAssignmentIssuedRecordsPage.mockResolvedValueOnce(buildIssuedAssignmentsPage([
      {
        assignmentNo: "PA-001",
        salesOrderNo: "SO-001",
        lossReviewNo: "LR-001",
        instructionSheetNo: "INS-001",
        embryoDetailNo: "EMB-001",
        tasks: [
          {
            taskNo: "PT-009",
            taskStatus: "CREATED",
            itemCode: "FAB-009",
            merchandiser: "外协九组",
            plannedInputQty: "30.00",
            totalInputQty: "30.00",
            totalOutputQty: "28.00"
          }
        ],
        taskNo: "PT-001",
        taskStatus: "IN_PROGRESS",
        issuedBy: "老板",
        merchandiser: "张三",
        lossRate: "0.08",
        totalShortageQty: "20.00",
        totalPlannedInputQty: "21.60",
        note: "先走染色",
        issuedAt: "2026-06-20T12:00:00"
      }
    ]));
    fetchProductionAssignmentWorkbench.mockResolvedValueOnce({
      summary: {
        pendingOrders: 1,
        pendingLossReviews: 0,
        readyToIssueOrders: 0,
        issuedAssignments: 1,
        totalShortageQty: "20.00"
      },
      pendingOrders: [
        {
          orderNo: "SO-001",
          orderDate: "2026-06-20",
          customerCode: "CUS-001",
          salesperson: "业务甲",
          deliveryDueDate: "2026-06-25",
          remark: "",
          itemSummary: "法兰绒 / 灰",
          totalOrderedQty: "100.00",
          totalDeliveredQty: "0.00",
          shortageQty: "20.00",
          plannedBy: "理单员甲",
          planningNote: "待下达",
          plannedAt: "2026-06-20T10:00:00",
          latestLossReview: {
            reviewNo: "LR-001",
            lossRate: "0.08",
            note: "正常损耗",
            reviewedBy: "老板",
            reviewedAt: "2026-06-20T11:00:00"
          },
          demands: []
        }
      ],
      issuedAssignments: [
        {
          assignmentNo: "PA-001",
          salesOrderNo: "SO-001",
          lossReviewNo: "LR-001",
          instructionSheetNo: "INS-001",
          embryoDetailNo: "EMB-001",
          tasks: [
            {
              taskNo: "PT-009",
              taskStatus: "CREATED",
              itemCode: "FAB-009",
              merchandiser: "外协九组",
              plannedInputQty: "30.00",
              totalInputQty: "30.00",
              totalOutputQty: "28.00"
            }
          ],
          taskNo: "PT-001",
          taskStatus: "IN_PROGRESS",
          issuedBy: "老板",
          merchandiser: "张三",
          lossRate: "0.08",
          totalShortageQty: "20.00",
          totalPlannedInputQty: "21.60",
          note: "先走染色",
          issuedAt: "2026-06-20T12:00:00"
        }
      ]
    });

    const wrapper = shallowMount(TaskIssuanceView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-switch": ElSwitchStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("PT-009");
    expect(wrapper.text()).toContain("外协九组");
    expect(wrapper.text()).toContain("30.00");
    expect(wrapper.text()).toContain("28.00");
  });

  it("仅依赖 assignment.tasks 也应识别已经开工，不再误判待开始跟单", async () => {
    fetchProductionAssignmentWorkbench.mockResolvedValueOnce({
      summary: {
        pendingOrders: 1,
        pendingLossReviews: 0,
        readyToIssueOrders: 0,
        issuedAssignments: 1,
        totalShortageQty: "20.00"
      },
      pendingOrders: [
        {
          orderNo: "SO-001",
          orderDate: "2026-06-20",
          customerCode: "CUS-001",
          salesperson: "业务甲",
          deliveryDueDate: "2026-06-25",
          remark: "",
          itemSummary: "法兰绒 / 灰",
          totalOrderedQty: "100.00",
          totalDeliveredQty: "0.00",
          shortageQty: "20.00",
          plannedBy: "理单员甲",
          planningNote: "待下达",
          plannedAt: "2026-06-20T10:00:00",
          latestLossReview: {
            reviewNo: "LR-001",
            lossRate: "0.08",
            note: "正常损耗",
            reviewedBy: "老板",
            reviewedAt: "2026-06-20T11:00:00"
          },
          demands: []
        }
      ],
      issuedAssignments: [
        {
          assignmentNo: "PA-001",
          salesOrderNo: "SO-001",
          lossReviewNo: "LR-001",
          instructionSheetNo: "INS-001",
          embryoDetailNo: "EMB-001",
          tasks: [
            {
              taskNo: "PT-009",
              taskStatus: "IN_PROGRESS",
              itemCode: "FAB-009",
              merchandiser: "外协九组",
              plannedInputQty: "30.00",
              totalInputQty: "30.00",
              totalOutputQty: "28.00"
            }
          ],
          taskNo: "PT-001",
          taskStatus: "CREATED",
          issuedBy: "老板",
          merchandiser: "张三",
          lossRate: "0.08",
          totalShortageQty: "20.00",
          totalPlannedInputQty: "21.60",
          note: "先走染色",
          issuedAt: "2026-06-20T12:00:00"
        }
      ]
    });
    fetchProductionWorkbench.mockResolvedValueOnce({
      summary: {
        activeTasks: 0,
        plannedInputQty: "0.00",
        reportedInputQty: "0.00",
        reportedOutputQty: "0.00",
        totalProcessingFee: "0.00"
      },
      tasks: []
    });
    fetchInventoryWorkbench.mockResolvedValueOnce({
      summary: {
        pendingTasks: 0,
        totalReceivedQty: "0.00",
        totalPassedQty: "0.00",
        totalFailedQty: "0.00",
        totalAvailableQty: "0.00"
      },
      pendingTasks: [],
      pendingQualityChecks: [],
      inbounds: []
    });
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 0,
        availableBatchLots: 0,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "0.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [],
      availableBatchLots: [],
      deliveryOrders: []
    });

    const wrapper = shallowMount(TaskIssuanceView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-switch": ElSwitchStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    (
      wrapper.vm as unknown as { selectedIssuedAssignmentNo: string }
    ).selectedIssuedAssignmentNo = "PA-001";
    await flushPromises();

    expect(wrapper.text()).not.toContain("待开始跟单");
    expect(wrapper.text()).not.toContain("待工序上报");
    expect(wrapper.text()).toContain("生产进行中");
  });

  it("仅依赖 assignment.tasks 也应识别多任务订单需复核", async () => {
    fetchProductionAssignmentWorkbench.mockResolvedValueOnce({
      summary: {
        pendingOrders: 1,
        pendingLossReviews: 0,
        readyToIssueOrders: 0,
        issuedAssignments: 1,
        totalShortageQty: "20.00"
      },
      pendingOrders: [
        {
          orderNo: "SO-001",
          orderDate: "2026-06-20",
          customerCode: "CUS-001",
          salesperson: "业务甲",
          deliveryDueDate: "2026-06-25",
          remark: "",
          itemSummary: "法兰绒 / 灰",
          totalOrderedQty: "100.00",
          totalDeliveredQty: "0.00",
          shortageQty: "20.00",
          plannedBy: "理单员甲",
          planningNote: "待下达",
          plannedAt: "2026-06-20T10:00:00",
          latestLossReview: {
            reviewNo: "LR-001",
            lossRate: "0.08",
            note: "正常损耗",
            reviewedBy: "老板",
            reviewedAt: "2026-06-20T11:00:00"
          },
          demands: []
        }
      ],
      issuedAssignments: [
        {
          assignmentNo: "PA-001",
          salesOrderNo: "SO-001",
          lossReviewNo: "LR-001",
          instructionSheetNo: "INS-001",
          embryoDetailNo: "EMB-001",
          tasks: [
            {
              taskNo: "PT-009",
              taskStatus: "CREATED",
              itemCode: "FAB-009",
              merchandiser: "外协九组",
              plannedInputQty: "30.00",
              totalInputQty: "0.00",
              totalOutputQty: "0.00"
            },
            {
              taskNo: "PT-010",
              taskStatus: "CREATED",
              itemCode: "FAB-010",
              merchandiser: "外协十组",
              plannedInputQty: "20.00",
              totalInputQty: "0.00",
              totalOutputQty: "0.00"
            }
          ],
          taskNo: "PT-001",
          taskStatus: "CREATED",
          issuedBy: "老板",
          merchandiser: "张三",
          lossRate: "0.08",
          totalShortageQty: "20.00",
          totalPlannedInputQty: "21.60",
          note: "先走染色",
          issuedAt: "2026-06-20T12:00:00"
        }
      ]
    });
    fetchProductionWorkbench.mockResolvedValueOnce({
      summary: {
        activeTasks: 0,
        plannedInputQty: "0.00",
        reportedInputQty: "0.00",
        reportedOutputQty: "0.00",
        totalProcessingFee: "0.00"
      },
      tasks: []
    });

    const wrapper = shallowMount(TaskIssuanceView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-switch": ElSwitchStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    (
      wrapper.vm as unknown as { selectedIssuedAssignmentNo: string }
    ).selectedIssuedAssignmentNo = "PA-001";
    await flushPromises();

    expect(wrapper.text()).toContain("多任务订单需复核");
  });

  it("仅依赖 assignment.tasks 也应把已完工待质检责任转给仓管", async () => {
    fetchProductionAssignmentIssuedRecordsPage.mockResolvedValueOnce(buildIssuedAssignmentsPage([
      {
        assignmentNo: "PA-001",
        salesOrderNo: "SO-001",
        lossReviewNo: "LR-001",
        instructionSheetNo: "INS-001",
        embryoDetailNo: "EMB-001",
        tasks: [
          {
            taskNo: "PT-009",
            taskStatus: "COMPLETED",
            itemCode: "FAB-009",
            merchandiser: "外协九组",
            plannedInputQty: "30.00",
            totalInputQty: "30.00",
            totalOutputQty: "28.00"
          }
        ],
        taskNo: "PT-001",
        taskStatus: "COMPLETED",
        issuedBy: "老板",
        merchandiser: "张三",
        lossRate: "0.08",
        totalShortageQty: "20.00",
        totalPlannedInputQty: "21.60",
        note: "先走染色",
        issuedAt: "2026-06-20T12:00:00"
      }
    ]));
    fetchProductionAssignmentWorkbench.mockResolvedValueOnce({
      summary: {
        pendingOrders: 1,
        pendingLossReviews: 0,
        readyToIssueOrders: 0,
        issuedAssignments: 1,
        totalShortageQty: "20.00"
      },
      pendingOrders: [
        {
          orderNo: "SO-001",
          orderDate: "2026-06-20",
          customerCode: "CUS-001",
          salesperson: "业务甲",
          deliveryDueDate: "2026-06-25",
          remark: "",
          itemSummary: "法兰绒 / 灰",
          totalOrderedQty: "100.00",
          totalDeliveredQty: "0.00",
          shortageQty: "20.00",
          plannedBy: "理单员甲",
          planningNote: "待下达",
          plannedAt: "2026-06-20T10:00:00",
          latestLossReview: {
            reviewNo: "LR-001",
            lossRate: "0.08",
            note: "正常损耗",
            reviewedBy: "老板",
            reviewedAt: "2026-06-20T11:00:00"
          },
          demands: []
        }
      ],
      issuedAssignments: [
        {
          assignmentNo: "PA-001",
          salesOrderNo: "SO-001",
          lossReviewNo: "LR-001",
          instructionSheetNo: "INS-001",
          embryoDetailNo: "EMB-001",
          tasks: [
            {
              taskNo: "PT-009",
              taskStatus: "COMPLETED",
              itemCode: "FAB-009",
              merchandiser: "外协九组",
              plannedInputQty: "30.00",
              totalInputQty: "30.00",
              totalOutputQty: "28.00"
            }
          ],
          taskNo: "PT-001",
          taskStatus: "COMPLETED",
          issuedBy: "老板",
          merchandiser: "张三",
          lossRate: "0.08",
          totalShortageQty: "20.00",
          totalPlannedInputQty: "21.60",
          note: "先走染色",
          issuedAt: "2026-06-20T12:00:00"
        }
      ]
    });
    fetchProductionWorkbench.mockResolvedValueOnce({
      summary: {
        activeTasks: 0,
        plannedInputQty: "0.00",
        reportedInputQty: "0.00",
        reportedOutputQty: "0.00",
        totalProcessingFee: "0.00"
      },
      tasks: []
    });
    fetchInventoryWorkbench.mockResolvedValueOnce({
      summary: {
        pendingTasks: 0,
        totalReceivedQty: "0.00",
        totalPassedQty: "0.00",
        totalFailedQty: "0.00",
        totalAvailableQty: "0.00"
      },
      pendingTasks: [],
      pendingQualityChecks: [],
      inbounds: []
    });
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 0,
        availableBatchLots: 0,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "0.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [],
      availableBatchLots: [],
      deliveryOrders: []
    });

    const wrapper = shallowMount(TaskIssuanceView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-switch": ElSwitchStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    (
      wrapper.vm as unknown as { selectedIssuedAssignmentNo: string }
    ).selectedIssuedAssignmentNo = "PA-001";
    await flushPromises();

    expect(wrapper.text()).toContain("当前责任");
    expect(wrapper.text()).toContain("仓管");
    expect(wrapper.text()).toContain("等待仓库登记质检");
    expect(wrapper.text()).toContain("仓库进度");
    expect(wrapper.text()).toContain("待登记质检");
    expect(wrapper.text()).toContain("生产完成但待质检");
    expect(wrapper.text()).not.toContain("流程已收口");
  });

  it("应支持从关联任务明细行直接跳去生产跟单", async () => {
    mockedRoute.path = "/task-issuance/assignment-detail";
    fetchProductionWorkbench.mockResolvedValueOnce({
      summary: {
        activeTasks: 2,
        plannedInputQty: "42.10",
        reportedInputQty: "18.00",
        reportedOutputQty: "15.00",
        totalProcessingFee: "66.00"
      },
      tasks: [
        {
          taskNo: "PT-001",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001",
          merchandiser: "张三",
          status: "IN_PROGRESS",
          plannedInputQty: "21.60",
          totalInputQty: "18.00",
          totalOutputQty: "15.00",
          totalProcessingFee: "66.00",
          processReports: []
        },
        {
          taskNo: "PT-003",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001-B",
          merchandiser: "王五",
          status: "CREATED",
          plannedInputQty: "20.50",
          totalInputQty: "0.00",
          totalOutputQty: "0.00",
          totalProcessingFee: "0.00",
          processReports: []
        }
      ]
    });

    const wrapper = shallowMount(TaskIssuanceView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-switch": ElSwitchStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    (
      wrapper.vm as unknown as { selectedIssuedAssignmentNo: string }
    ).selectedIssuedAssignmentNo = "PA-001";
    await flushPromises();

    const row = wrapper
      .findAll("tr")
      .find((item) => item.text().includes("PT-003"));
    const button = row?.findAll("button").find((item) => item.text().includes("去生产跟单"));
    expect(button).toBeTruthy();
    await button!.trigger("click");

    expect(routerPush).toHaveBeenLastCalledWith({
      path: "/production/tasks",
      query: {
        taskNo: "PT-003",
        orderNo: "SO-001",
        source: "task-issuance"
      }
    });
  });


  it("应在下达详情中展示当前责任与最近动作", async () => {
    const wrapper = shallowMount(TaskIssuanceView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-switch": ElSwitchStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("当前责任");
    expect(wrapper.text()).toContain("仓管");
    expect(wrapper.text()).toContain("责任说明");
    expect(wrapper.text()).toContain("等待仓库登记质检");
    expect(wrapper.text()).toContain("最近动作");
    expect(wrapper.text()).toContain("生产累计产出 15.00");
    expect(wrapper.text()).toContain("卡点停留");
  });

  it("应在已下达记录列表中展示当前责任与卡点停留", async () => {
    const wrapper = shallowMount(TaskIssuanceView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-switch": ElSwitchStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("当前责任");
    expect(wrapper.text()).toContain("卡点停留");
    expect(wrapper.text()).toContain("风险等级");
    expect(wrapper.text()).toContain("仓管");
  });

  it("应在列表和详情中显示风险等级", async () => {
    const wrapper = shallowMount(TaskIssuanceView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-switch": ElSwitchStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("风险等级");
    expect(wrapper.text()).toMatch(/跟进中|需催办|高风险|已收口/);
  });

  it("应展示老板视角风险汇总", async () => {
    mockedRoute.path = "/task-issuance/issued-records";
    const wrapper = shallowMount(TaskIssuanceView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-switch": ElSwitchStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("高风险");
    expect(wrapper.text()).toContain("需催办");
    expect(wrapper.text()).toContain("跟进中");
    expect(wrapper.text()).toContain("已收口");
  });

  it("点击风险汇总卡应切换风险筛选", async () => {
    mockedRoute.path = "/task-issuance/issued-records";
    const wrapper = shallowMount(TaskIssuanceView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-switch": ElSwitchStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const riskCard = wrapper.findAll(".issued-assignment-card").find((card) => card.text().includes("高风险"));
    expect(riskCard).toBeTruthy();

    await riskCard!.trigger("click");

    expect(
      (
        wrapper.vm as unknown as {
          issuedAssignmentFilters: { riskLevel: string; onlyExecutionAlerts: boolean };
        }
      ).issuedAssignmentFilters.riskLevel
    ).toBe("高风险");
    expect(
      (
        wrapper.vm as unknown as {
          issuedAssignmentFilters: { riskLevel: string; onlyExecutionAlerts: boolean };
        }
      ).issuedAssignmentFilters.onlyExecutionAlerts
    ).toBe(true);
    expect(riskCard!.classes()).toContain("is-active-filter");
  });

  it("应在下达详情中提示当前流程断点", async () => {
    const wrapper = shallowMount(TaskIssuanceView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-switch": ElSwitchStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("生产进行中");
    expect(wrapper.text()).toContain("待登记质检");
    expect(wrapper.text()).toContain("待安排发货");
  });

  it("应在下达详情中展示异常组合提示", async () => {
    fetchProductionAssignmentIssuedRecordsPage.mockResolvedValueOnce(buildIssuedAssignmentsPage([
      {
        assignmentNo: "PA-001",
        salesOrderNo: "SO-001",
        lossReviewNo: "LR-001",
        instructionSheetNo: "INS-001",
        embryoDetailNo: "EMB-001",
        taskNo: "PT-001",
        taskStatus: "COMPLETED",
        tasks: [],
        issuedBy: "老板",
        merchandiser: "张三",
        lossRate: "0.08",
        totalShortageQty: "20.00",
        totalPlannedInputQty: "21.60",
        note: "先走染色",
        issuedAt: "2026-06-18T12:00:00"
      }
    ]));
    fetchProductionAssignmentWorkbench.mockResolvedValueOnce({
      summary: {
        pendingOrders: 1,
        pendingLossReviews: 0,
        readyToIssueOrders: 0,
        issuedAssignments: 1,
        totalShortageQty: "20.00"
      },
      pendingOrders: [
        {
          orderNo: "SO-001",
          orderDate: "2026-06-18",
          customerCode: "CUS-001",
          salesperson: "业务甲",
          deliveryDueDate: "2026-06-25",
          remark: "",
          itemSummary: "法兰绒 / 灰",
          totalOrderedQty: "100.00",
          totalDeliveredQty: "0.00",
          shortageQty: "20.00",
          plannedBy: "理单员甲",
          planningNote: "待下达",
          plannedAt: "2026-06-18T10:00:00",
          latestLossReview: {
            reviewNo: "LR-001",
            lossRate: "0.08",
            note: "正常损耗",
            reviewedBy: "老板",
            reviewedAt: "2026-06-18T11:00:00"
          },
          demands: []
        }
      ],
      issuedAssignments: [
        {
          assignmentNo: "PA-001",
          salesOrderNo: "SO-001",
          lossReviewNo: "LR-001",
          instructionSheetNo: "INS-001",
          embryoDetailNo: "EMB-001",
          taskNo: "PT-001",
          taskStatus: "COMPLETED",
          issuedBy: "老板",
          merchandiser: "张三",
          lossRate: "0.08",
          totalShortageQty: "20.00",
          totalPlannedInputQty: "21.60",
          note: "先走染色",
          issuedAt: "2026-06-18T12:00:00"
        }
      ]
    });
    fetchProductionWorkbench.mockResolvedValueOnce({
      summary: {
        activeTasks: 0,
        plannedInputQty: "21.60",
        reportedInputQty: "18.00",
        reportedOutputQty: "15.00",
        totalProcessingFee: "66.00"
      },
      tasks: [
        {
          taskNo: "PT-001",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001",
          merchandiser: "张三",
          status: "COMPLETED",
          plannedInputQty: "21.60",
          totalInputQty: "18.00",
          totalOutputQty: "15.00",
          totalProcessingFee: "66.00",
          processReports: []
        }
      ]
    });
    fetchInventoryWorkbench.mockResolvedValueOnce({
      summary: {
        pendingTasks: 1,
        totalReceivedQty: "0.00",
        totalPassedQty: "0.00",
        totalFailedQty: "0.00",
        totalAvailableQty: "0.00"
      },
      pendingTasks: [
        {
          taskNo: "PT-001",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001",
          merchandiser: "张三",
          status: "COMPLETED",
          plannedInputQty: "21.60",
          reportedOutputQty: "15.00"
        }
      ],
      pendingQualityChecks: [],
      inbounds: []
    });
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 1,
        availableBatchLots: 1,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "80.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          itemCode: "FAB-001",
          productName: "法兰绒",
          colorName: "灰",
          orderQty: "100.00",
          shippedQty: "20.00",
          pendingQty: "80.00",
          deliveryDueDate: "2026-06-25",
          remark: "",
          status: "PARTIALLY_SHIPPED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "LOT-001",
          orderNo: "SO-001",
          itemCode: "FAB-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰",
          availableQty: "30.00",
          stockQty: "30.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-18T09:00:00"
        }
      ],
      deliveryOrders: []
    });

    const wrapper = shallowMount(TaskIssuanceView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-switch": ElSwitchStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("生产完成但待质检");
    expect(wrapper.text()).toContain("已可发但长期未发货");
  });

  it("订单存在多条生产任务时应提示需复核", async () => {
    fetchProductionWorkbench.mockResolvedValueOnce({
      summary: {
        activeTasks: 1,
        plannedInputQty: "42.10",
        reportedInputQty: "28.50",
        reportedOutputQty: "25.00",
        totalProcessingFee: "86.00"
      },
      tasks: [
        {
          taskNo: "PT-001",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001",
          merchandiser: "张三",
          status: "IN_PROGRESS",
          plannedInputQty: "21.60",
          totalInputQty: "18.00",
          totalOutputQty: "15.00",
          totalProcessingFee: "66.00",
          processReports: []
        },
        {
          taskNo: "PT-003",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001-B",
          merchandiser: "王五",
          status: "CREATED",
          plannedInputQty: "20.50",
          totalInputQty: "0.00",
          totalOutputQty: "0.00",
          totalProcessingFee: "0.00",
          processReports: []
        }
      ]
    });

    const wrapper = shallowMount(TaskIssuanceView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-switch": ElSwitchStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    (
      wrapper.vm as unknown as { selectedIssuedAssignmentNo: string }
    ).selectedIssuedAssignmentNo = "PA-001";
    await flushPromises();

    expect(wrapper.text()).toContain("多任务订单需复核");
  });

  it("应支持仅查看有流程断点的已下达记录", async () => {
    mockedRoute.path = "/task-issuance/issued-records";
    const wrapper = shallowMount(TaskIssuanceView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-switch": ElSwitchStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("PA-001");
    expect(wrapper.text()).toContain("PA-002");

    (wrapper.vm as unknown as { issuedAssignmentFilters: { onlyExecutionAlerts: boolean } }).issuedAssignmentFilters.onlyExecutionAlerts = true;
    await flushPromises();

    expect(wrapper.text()).toContain("PA-001");
    expect(wrapper.text()).not.toContain("PA-002");
  });

  it("应支持按流程断点类型筛选已下达记录", async () => {
    const wrapper = shallowMount(TaskIssuanceView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-switch": ElSwitchStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    (
      wrapper.vm as unknown as {
        issuedAssignmentFilters: { executionAlertType: string };
      }
    ).issuedAssignmentFilters.executionAlertType = "待安排发货";
    await flushPromises();

    expect(wrapper.text()).toContain("PA-001");
    expect(wrapper.text()).not.toContain("PA-002");
  });

  it("应支持按 tasks 集合中的任一任务状态筛选已下达记录", async () => {
    const wrapper = shallowMount(TaskIssuanceView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-switch": ElSwitchStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    (
      wrapper.vm as unknown as {
        issuedAssignmentFilters: { taskStatus: string };
      }
    ).issuedAssignmentFilters.taskStatus = "CREATED";
    await flushPromises();

    expect(wrapper.text()).toContain("PA-001");
    expect(wrapper.text()).not.toContain("PA-002");
  });

  it("默认应按流程断点优先级展示已下达记录", async () => {
    mockedRoute.path = "/task-issuance/issued-records";
    const wrapper = shallowMount(TaskIssuanceView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-switch": ElSwitchStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const rows = wrapper.findAll("tbody tr");
    const issuedRows = rows.filter((row) => row.text().includes("PA-"));
    expect(issuedRows[0].text()).toContain("PA-001");
    expect(issuedRows[1].text()).toContain("PA-002");
  });

  it("应支持按风险等级筛选已下达记录", async () => {
    fetchProductionAssignmentIssuedRecordsPage.mockResolvedValueOnce(buildIssuedAssignmentsPage([
      {
        assignmentNo: "PA-001",
        salesOrderNo: "SO-001",
        lossReviewNo: "LR-001",
        instructionSheetNo: "INS-001",
        embryoDetailNo: "EMB-001",
        taskNo: "PT-001",
        taskStatus: "COMPLETED",
        tasks: [],
        issuedBy: "老板",
        merchandiser: "张三",
        lossRate: "0.08",
        totalShortageQty: "20.00",
        totalPlannedInputQty: "21.60",
        note: "先走染色",
        issuedAt: "2026-06-15T12:00:00"
      },
      {
        assignmentNo: "PA-002",
        salesOrderNo: "SO-002",
        lossReviewNo: "LR-002",
        instructionSheetNo: "INS-002",
        embryoDetailNo: "EMB-002",
        taskNo: "PT-002",
        taskStatus: "COMPLETED",
        tasks: [],
        issuedBy: "老板",
        merchandiser: "李四",
        lossRate: "0.05",
        totalShortageQty: "10.00",
        totalPlannedInputQty: "10.50",
        note: "已完成",
        issuedAt: "2026-06-20T13:00:00"
      }
    ]));
    fetchProductionAssignmentWorkbench.mockResolvedValueOnce({
      summary: {
        pendingOrders: 1,
        pendingLossReviews: 0,
        readyToIssueOrders: 0,
        issuedAssignments: 1,
        totalShortageQty: "20.00"
      },
      pendingOrders: [
        {
          orderNo: "SO-001",
          orderDate: "2026-06-15",
          customerCode: "CUS-001",
          salesperson: "业务甲",
          deliveryDueDate: "2026-06-25",
          remark: "",
          itemSummary: "法兰绒 / 灰",
          totalOrderedQty: "100.00",
          totalDeliveredQty: "0.00",
          shortageQty: "20.00",
          plannedBy: "理单员甲",
          planningNote: "待下达",
          plannedAt: "2026-06-15T10:00:00",
          latestLossReview: {
            reviewNo: "LR-001",
            lossRate: "0.08",
            note: "正常损耗",
            reviewedBy: "老板",
            reviewedAt: "2026-06-15T11:00:00"
          },
          demands: []
        }
      ],
      issuedAssignments: [
        {
          assignmentNo: "PA-001",
          salesOrderNo: "SO-001",
          lossReviewNo: "LR-001",
          instructionSheetNo: "INS-001",
          embryoDetailNo: "EMB-001",
          taskNo: "PT-001",
          taskStatus: "COMPLETED",
          issuedBy: "老板",
          merchandiser: "张三",
          lossRate: "0.08",
          totalShortageQty: "20.00",
          totalPlannedInputQty: "21.60",
          note: "先走染色",
          issuedAt: "2026-06-15T12:00:00"
        },
        {
          assignmentNo: "PA-002",
          salesOrderNo: "SO-002",
          lossReviewNo: "LR-002",
          instructionSheetNo: "INS-002",
          embryoDetailNo: "EMB-002",
          taskNo: "PT-002",
          taskStatus: "COMPLETED",
          issuedBy: "老板",
          merchandiser: "李四",
          lossRate: "0.05",
          totalShortageQty: "10.00",
          totalPlannedInputQty: "10.50",
          note: "已完成",
          issuedAt: "2026-06-20T13:00:00"
        }
      ]
    });
    fetchProductionWorkbench.mockResolvedValueOnce({
      summary: {
        activeTasks: 0,
        plannedInputQty: "32.10",
        reportedInputQty: "28.50",
        reportedOutputQty: "25.00",
        totalProcessingFee: "86.00"
      },
      tasks: [
        {
          taskNo: "PT-001",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001",
          merchandiser: "张三",
          status: "COMPLETED",
          plannedInputQty: "21.60",
          totalInputQty: "18.00",
          totalOutputQty: "15.00",
          totalProcessingFee: "66.00",
          processReports: []
        },
        {
          taskNo: "PT-002",
          salesOrderNo: "SO-002",
          itemCode: "FAB-002",
          merchandiser: "李四",
          status: "COMPLETED",
          plannedInputQty: "10.50",
          totalInputQty: "10.50",
          totalOutputQty: "10.00",
          totalProcessingFee: "20.00",
          processReports: []
        }
      ]
    });
    fetchInventoryWorkbench.mockResolvedValueOnce({
      summary: {
        pendingTasks: 1,
        totalReceivedQty: "0.00",
        totalPassedQty: "0.00",
        totalFailedQty: "0.00",
        totalAvailableQty: "0.00"
      },
      pendingTasks: [
        {
          taskNo: "PT-001",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001",
          merchandiser: "张三",
          status: "COMPLETED",
          plannedInputQty: "21.60",
          reportedOutputQty: "15.00"
        }
      ],
      pendingQualityChecks: [],
      inbounds: []
    });
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 0,
        availableBatchLots: 0,
        createdDeliveryOrders: 1,
        pendingShipmentQty: "0.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [],
      availableBatchLots: [],
      deliveryOrders: [
        {
          deliveryNo: "DO-001",
          orderNo: "SO-002",
          customerName: "客户乙",
          createdAt: "2026-06-20T14:00:00",
          totalQty: "10.00",
          status: "CREATED"
        }
      ]
    });

    mockedRoute.path = "/task-issuance/issued-records";
    const wrapper = shallowMount(TaskIssuanceView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-switch": ElSwitchStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    (
      wrapper.vm as unknown as {
        issuedAssignmentFilters: { riskLevel: string };
      }
    ).issuedAssignmentFilters.riskLevel = "高风险";
    await flushPromises();

    expect(wrapper.text()).toContain("PA-001");
    expect(wrapper.text()).not.toContain("PA-002");
  });
});



