// @vitest-environment jsdom

import { defineComponent } from "vue";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { shallowMount } from "@vue/test-utils";
import DeliveryWorkbenchView from "./DeliveryWorkbenchView.vue";

const { fetchDeliveryWorkbench, fetchDeliveryPlanningOrdersPage, fetchDeliveryDemandsPage, fetchDeliveryPendingOrdersPage, fetchDeliveryAvailableBatchLotsPage, fetchDeliveryOrdersPage, fetchDeliveryProductionTasksPage, fetchDeliveryOrderDetail, createDeliveryOrder, createDeliveryOrdersBatch, routerPush, routerReplace, authState, mockedRoute } = vi.hoisted(() => ({
  fetchDeliveryWorkbench: vi.fn(),
  fetchDeliveryPlanningOrdersPage: vi.fn(),
  fetchDeliveryDemandsPage: vi.fn(),
  fetchDeliveryPendingOrdersPage: vi.fn(),
  fetchDeliveryAvailableBatchLotsPage: vi.fn(),
  fetchDeliveryOrdersPage: vi.fn(),
  fetchDeliveryProductionTasksPage: vi.fn(),
  fetchDeliveryOrderDetail: vi.fn(),
  createDeliveryOrder: vi.fn(),
  createDeliveryOrdersBatch: vi.fn(),
  routerPush: vi.fn(),
  routerReplace: vi.fn(),
  mockedRoute: {
    path: "/delivery/overview",
    query: {
      orderNo: "SO-001",
      source: ""
    } as Record<string, string>
  },
  authState: {
    isSuperAdmin: false,
    permissions: ["delivery:route", "finance:route"] as string[]
  }
}));

vi.mock("../api/client", () => ({
  fetchDeliveryWorkbench,
  fetchDeliveryPlanningOrdersPage,
  fetchDeliveryDemandsPage,
  fetchDeliveryPendingOrdersPage,
  fetchDeliveryAvailableBatchLotsPage,
  fetchDeliveryOrdersPage,
  fetchDeliveryProductionTasksPage,
  fetchDeliveryOrderDetail,
  createPlanningConfirmation: vi.fn(),
  createDeliveryOrder,
  createDeliveryOrdersBatch,
  exportDeliveryOrderWorkbook: vi.fn(),
  fetchDeliveryOrderPrintHtml: vi.fn()
}));

vi.mock("../stores/auth", () => ({
  useAuthStore: () => authState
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
  inheritAttrs: false,
  props: ["modelValue", "placeholder", "size", "type", "rows", "disabled"],
  template: "<input :value=\"modelValue\" :placeholder=\"placeholder\" :data-size=\"size\" :data-type=\"type\" :data-rows=\"rows\" :disabled=\"disabled\" />"
});

const ElFormStub = defineComponent({
  template: "<form><slot /></form>"
});

const ElFormItemStub = defineComponent({
  template: "<div><slot /></div>"
});

const ElCheckboxStub = defineComponent({
  template: "<label><slot /></label>"
});

const ElPaginationStub = defineComponent({
  template: "<div><slot /></div>"
});

const flushPromises = () => new Promise((resolve) => setTimeout(resolve, 0));

function mountDeliveryWorkbenchView() {
  return shallowMount(DeliveryWorkbenchView, {
    global: {
      stubs: {
        "el-button": ElButtonStub,
        "el-select": ElSelectStub,
        "el-option": ElOptionStub,
        "el-input": ElInputStub,
        "el-form": ElFormStub,
        "el-form-item": ElFormItemStub,
        "el-checkbox": ElCheckboxStub,
        "el-pagination": ElPaginationStub
      }
    }
  });
}

function buildPagedResult<T>(items: T[]) {
  return {
    items,
    page: 1,
    size: 20,
    total: items.length,
    totalPages: items.length === 0 ? 0 : 1
  };
}

function createPendingOrder(overrides: Partial<{
  orderNo: string;
  customerName: string;
  productName: string;
  colorName: string;
  itemCode: string;
  orderQty: string;
  shippedQty: string;
  pendingQty: string;
  deliveryDueDate: string;
  remark: string;
  status: string;
}> = {}) {
  return {
    orderNo: "SO-001",
    customerName: "客户甲",
    productName: "法兰绒",
    colorName: "灰色",
    itemCode: "SKU-001",
    orderQty: "20.00",
    shippedQty: "0.00",
    pendingQty: "20.00",
    deliveryDueDate: "2026-06-20",
    remark: "",
    status: "CONFIRMED",
    ...overrides
  };
}

describe("DeliveryWorkbenchView runtime navigation", () => {
  beforeEach(() => {
    vi.clearAllMocks();
    localStorage.clear();
    mockedRoute.path = "/delivery/pending-orders";
    mockedRoute.query.orderNo = "SO-001";
    authState.isSuperAdmin = false;
    authState.permissions = ["delivery:route", "finance:route"];
    fetchDeliveryOrderDetail.mockResolvedValue({
      deliveryNo: "DO-001",
      salesOrderNo: "SO-001",
      customerName: "客户甲",
      createdAt: "2026-06-19",
      actualDeliveryDate: "2026-06-19",
      totalQty: "20.00",
      status: "CREATED",
      remark: "",
      allocations: [],
      itemCode: "SKU-001",
      productName: "法兰绒",
      colorName: "灰色",
      colorCode: "GY-01",
      deliveryDueDate: "2026-06-20",
      orderWeightKg: "0.00",
      orderAmount: "0.00"
    });
    createDeliveryOrder.mockResolvedValue({
      deliveryNo: "DO-001"
    });
    createDeliveryOrdersBatch.mockResolvedValue([]);
    fetchDeliveryOrdersPage.mockResolvedValue({
      items: [],
      page: 1,
      size: 20,
      total: 0,
      totalPages: 0
    });
    fetchDeliveryPlanningOrdersPage.mockResolvedValue({
      items: [],
      page: 1,
      size: 20,
      total: 0,
      totalPages: 0
    });
    fetchDeliveryDemandsPage.mockResolvedValue({
      items: [
        {
          demandNo: "DEM-PLAN-001",
          salesOrderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          orderedQty: "20.00",
          inventoryQty: "10.00",
          shortageQty: "10.00"
        }
      ],
      page: 1,
      size: 20,
      total: 1,
      totalPages: 1
    });
    fetchDeliveryPendingOrdersPage.mockResolvedValue({
      items: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      page: 1,
      size: 20,
      total: 1,
      totalPages: 1
    });
    fetchDeliveryAvailableBatchLotsPage.mockResolvedValue({
      items: [],
      page: 1,
      size: 20,
      total: 0,
      totalPages: 0
    });
    fetchDeliveryProductionTasksPage.mockResolvedValue({
      items: [
        {
          taskNo: "PT-001",
          salesOrderNo: "SO-001",
          itemCode: "SKU-001",
          merchandiser: "张三",
          status: "IN_PROGRESS",
          plannedInputQty: "20.00",
          reportedOutputQty: "18.00",
          totalProcessingFee: "88.00"
        },
        {
          taskNo: "PT-002",
          salesOrderNo: "SO-002",
          itemCode: "SKU-002",
          merchandiser: "李四",
          status: "IN_PROGRESS",
          plannedInputQty: "12.00",
          reportedOutputQty: "10.00",
          totalProcessingFee: "66.00"
        }
      ],
      page: 1,
      size: 20,
      total: 2,
      totalPages: 1
    });
    fetchDeliveryWorkbench.mockResolvedValue({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 1,
        availableBatchLots: 1,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "20.00",
        reworkInProgressLots: 1,
        reworkPendingSettlementLots: 0,
        reworkSettledLots: 0
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          processType: "DYEING",
          outsourceFactory: "染厂A",
          productName: "法兰绒",
          colorName: "灰色",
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
      deliveryOrders: []
    });
  });

  it("总览子页不应继续渲染待发订单和可发缸号主区块", async () => {
    mockedRoute.path = "/delivery/overview";

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("理单总览");
    expect(wrapper.text()).not.toContain("SO-001");
    expect(wrapper.text()).not.toContain("REC-LOT-02");
    expect(wrapper.text()).not.toContain("RW-001");
  });

  it("应在点击去财务核销时带上返工单号和缸号下钻", async () => {
    fetchDeliveryAvailableBatchLotsPage.mockResolvedValueOnce(buildPagedResult([
      {
        batchNo: "REC-LOT-02",
        orderNo: "SO-001",
        itemCode: "SKU-001",
        warehouseCode: "WH-FG",
        processType: "DYEING",
        outsourceFactory: "染厂A",
        productName: "法兰绒",
        colorName: "灰色",
        availableQty: "18.00",
        stockQty: "20.00",
        pendingReworkQty: "2.00",
        deliveryLockReason: "PENDING_RECONCILIATION_AFTER_REWORK",
        pendingReworkNo: "RW-001",
        pendingReworkSettlementStatus: "PENDING",
        pendingReworkReturnedAt: "2026-06-19T10:30:00",
        inboundAt: "2026-06-19T10:00:00"
      }
    ]));
    mockedRoute.path = "/delivery/available-batch-lots";
    const wrapper = mountDeliveryWorkbenchView();

    await flushPromises();
    await flushPromises();

    const buttons = wrapper.findAll("button");
    const financeButtons = buttons.filter((button) => button.text().includes("去财务核销"));
    const financeButton = financeButtons[financeButtons.length - 1];
    expect(financeButton).toBeTruthy();

    await financeButton.trigger("click");

    const financeCall = routerPush.mock.calls
      .map((call) => call[0])
      .filter((payload) => payload?.path === "/finance/pending-rework-candidates")
      .slice(-1)[0];
    expect(financeCall).toEqual({
      path: "/finance/pending-rework-candidates",
      query: {
        focus: "pending-rework",
        source: "delivery",
        orderNo: expect.any(String),
        batchNo: expect.any(String),
        reworkNo: expect.any(String),
        processType: expect.any(String),
        factory: expect.any(String),
        dateStart: expect.any(String),
        dateEnd: expect.any(String)
      }
    });
  });

  it("没有财务路由权限时不应展示去财务核销入口", async () => {
    authState.permissions = ["delivery:route"];

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).not.toContain("去财务核销");
  });

  it("点击筛待重对账释放后应只保留待释放批次", async () => {
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 1,
        availableBatchLots: 2,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "20.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "18.00",
          stockQty: "20.00",
          pendingReworkQty: "2.00",
          deliveryLockReason: "PENDING_RECONCILIATION_AFTER_REWORK",
          pendingReworkNo: "RW-001",
          inboundAt: "2026-06-19T10:00:00"
        },
        {
          batchNo: "REC-LOT-03",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "16.00",
          stockQty: "18.00",
          pendingReworkQty: "2.00",
          deliveryLockReason: "REWORK_IN_PROGRESS",
          pendingReworkNo: "RW-002",
          inboundAt: "2026-06-19T11:00:00"
        }
      ],
      deliveryOrders: []
    });
    fetchDeliveryAvailableBatchLotsPage.mockResolvedValueOnce(buildPagedResult([
      {
        batchNo: "REC-LOT-02",
        orderNo: "SO-001",
        itemCode: "SKU-001",
        warehouseCode: "WH-FG",
        productName: "法兰绒",
        colorName: "灰色",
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
        itemCode: "SKU-001",
        warehouseCode: "WH-FG",
        productName: "法兰绒",
        colorName: "灰色",
        availableQty: "16.00",
        stockQty: "18.00",
        pendingReworkQty: "2.00",
        deliveryLockReason: "REWORK_IN_PROGRESS",
        pendingReworkNo: "RW-002",
        pendingReworkSettlementStatus: "IN_PROGRESS",
        pendingReworkReturnedAt: null,
        inboundAt: "2026-06-19T11:00:00"
      }
    ]));

    mockedRoute.path = "/delivery/available-batch-lots";
    const wrapper = mountDeliveryWorkbenchView();

    await flushPromises();
    await flushPromises();

    const filterButton = wrapper.findAll("button").find((button) => button.text().includes("筛待重对账释放"));
    expect(filterButton).toBeTruthy();

    await filterButton!.trigger("click");
    await flushPromises();

    expect(wrapper.text()).toContain("REC-LOT-02");
    expect(wrapper.text()).not.toContain("REC-LOT-03");
  });

  it("应根据路由 orderNo 聚焦对应待发订单", async () => {
    mockedRoute.path = "/delivery/available-batch-lots";
    fetchDeliveryAvailableBatchLotsPage.mockResolvedValueOnce(buildPagedResult([
      {
        batchNo: "REC-LOT-02",
        orderNo: "SO-001",
        itemCode: "SKU-001",
        warehouseCode: "WH-FG",
        processType: "DYEING",
        outsourceFactory: "染厂A",
        productName: "法兰绒",
        colorName: "灰色",
        availableQty: "18.00",
        stockQty: "20.00",
        pendingReworkQty: "2.00",
        deliveryLockReason: "PENDING_RECONCILIATION_AFTER_REWORK",
        pendingReworkNo: "RW-001",
        pendingReworkSettlementStatus: "PENDING",
        pendingReworkReturnedAt: "2026-06-19T10:30:00",
        inboundAt: "2026-06-19T10:00:00"
      }
    ]));
    const wrapper = mountDeliveryWorkbenchView();

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("SO-001");
    expect(wrapper.text()).toContain("REC-LOT-02");
  });

  it("应独立读取已建发货单分页数据", async () => {
    mockedRoute.path = "/delivery/delivery-orders";
    fetchDeliveryOrdersPage.mockResolvedValueOnce({
      items: [
        {
          deliveryNo: "DO-001",
          orderNo: "SO-001",
          customerName: "客户甲",
          createdAt: "2026-06-19",
          totalQty: "20.00",
          status: "CREATED"
        }
      ],
      page: 1,
      size: 20,
      total: 1,
      totalPages: 1
    });

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(fetchDeliveryOrdersPage).toHaveBeenCalledWith({
      page: 1,
      size: 20
    });
    expect(wrapper.text()).toContain("DO-001");
  });

  it("应独立读取在产任务分页数据", async () => {
    mockedRoute.path = "/delivery/production-tasks";
    fetchDeliveryProductionTasksPage.mockResolvedValueOnce({
      items: [
        {
          taskNo: "PT-001",
          salesOrderNo: "SO-001",
          itemCode: "SKU-001",
          merchandiser: "张三",
          status: "IN_PROGRESS",
          plannedInputQty: "20.00",
          reportedOutputQty: "18.00",
          totalProcessingFee: "88.00"
        }
      ],
      page: 1,
      size: 20,
      total: 1,
      totalPages: 1
    });

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(fetchDeliveryProductionTasksPage).toHaveBeenCalledWith({
      page: 1,
      size: 20
    });
    expect(wrapper.text()).toContain("PT-001");
    expect(wrapper.text()).toContain("88.00");
  });

  it("应独立读取待理单订单分页数据", async () => {
    mockedRoute.path = "/delivery/planning-orders";
    fetchDeliveryPlanningOrdersPage.mockResolvedValueOnce({
      items: [
        {
          orderNo: "SO-PLAN-001",
          customerName: "客户甲",
          salesperson: "业务甲",
          remark: "急单",
          itemSummary: "法兰绒 / 灰色",
          orderQty: "120.00",
          shortageQty: "32.00",
          demands: [],
          status: "PLANNED"
        }
      ],
      page: 1,
      size: 20,
      total: 1,
      totalPages: 1
    });

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(fetchDeliveryPlanningOrdersPage).toHaveBeenCalledWith({
      page: 1,
      size: 20
    });
    expect(wrapper.text()).toContain("SO-PLAN-001");
    expect(wrapper.text()).toContain("业务甲");
    expect(wrapper.text()).toContain("32.00");
  });

  it("缺口明细子页应独立读取分页数据", async () => {
    mockedRoute.path = "/delivery/demands";
    mockedRoute.query.orderNo = "SO-001";

    const wrapper = mountDeliveryWorkbenchView();

    await flushPromises();
    await flushPromises();

    expect(fetchDeliveryDemandsPage).toHaveBeenCalledWith({
      orderNo: "SO-001",
      page: 1,
      size: 20
    });
    expect(wrapper.text()).toContain("DEM-PLAN-001");
    expect(wrapper.text()).toContain("SKU-001");
  });

  it("应独立读取可发缸号分页数据", async () => {
    mockedRoute.path = "/delivery/available-batch-lots";
    fetchDeliveryAvailableBatchLotsPage.mockResolvedValueOnce({
      items: [
        {
          batchNo: "LOT-PAGE-001",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          processType: "DYEING",
          outsourceFactory: "染厂A",
          productName: "法兰绒",
          colorName: "灰色",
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
      page: 1,
      size: 20,
      total: 1,
      totalPages: 1
    });

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(fetchDeliveryAvailableBatchLotsPage).toHaveBeenCalledWith({
      page: 1,
      size: 20
    });
    expect(wrapper.text()).toContain("LOT-PAGE-001");
    expect(wrapper.text()).toContain("染厂A");
    expect(wrapper.text()).toContain("18.00");
  });

  it("应独立读取待发订单分页数据", async () => {
    mockedRoute.path = "/delivery/pending-orders";
    fetchDeliveryPendingOrdersPage.mockResolvedValueOnce({
      items: [
        {
          orderNo: "SO-PENDING-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "2.00",
          pendingQty: "18.00",
          deliveryDueDate: "2026-06-20",
          remark: "急单",
          status: "CONFIRMED"
        }
      ],
      page: 1,
      size: 20,
      total: 1,
      totalPages: 1
    });

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(fetchDeliveryPendingOrdersPage).toHaveBeenCalledWith({
      page: 1,
      size: 20
    });
    expect(wrapper.text()).toContain("SO-PENDING-001");
    expect(wrapper.text()).toContain("18.00");
    expect(wrapper.text()).toContain("客户甲");
  });

  it("应展示来自财务返工核销的回跳提示", async () => {
    mockedRoute.path = "/delivery/available-batch-lots";
    mockedRoute.query.orderNo = "SO-001";
    mockedRoute.query.source = "finance-rework";
    fetchDeliveryAvailableBatchLotsPage.mockResolvedValueOnce(buildPagedResult([
      {
        batchNo: "REC-LOT-02",
        orderNo: "SO-001",
        itemCode: "SKU-001",
        warehouseCode: "WH-FG",
        processType: "DYEING",
        outsourceFactory: "染厂A",
        productName: "法兰绒",
        colorName: "灰色",
        availableQty: "18.00",
        stockQty: "20.00",
        pendingReworkQty: "2.00",
        deliveryLockReason: "PENDING_RECONCILIATION_AFTER_REWORK",
        pendingReworkNo: "RW-001",
        pendingReworkSettlementStatus: "PENDING",
        pendingReworkReturnedAt: "2026-06-19T10:30:00",
        inboundAt: "2026-06-19T10:00:00"
      }
    ]));

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("筛待重对账释放");
    expect(wrapper.text()).toContain("去财务核销");
  });

  it("应展示来自财务返工核销的释放结果提示并高亮目标批次", async () => {
    mockedRoute.path = "/delivery/available-batch-lots";
    mockedRoute.query.orderNo = "SO-001";
    mockedRoute.query.source = "finance-rework";
    mockedRoute.query.batchNo = "REC-LOT-02";
    mockedRoute.query.releasedState = "RELEASED";
    mockedRoute.query.releasedAvailableQty = "126.00";
    mockedRoute.query.releasedPendingReworkNo = "";
    fetchDeliveryAvailableBatchLotsPage.mockResolvedValueOnce(buildPagedResult([
      {
        batchNo: "REC-LOT-02",
        orderNo: "SO-001",
        itemCode: "SKU-001",
        warehouseCode: "WH-FG",
        processType: "DYEING",
        outsourceFactory: "染厂A",
        productName: "法兰绒",
        colorName: "灰色",
        availableQty: "126.00",
        stockQty: "126.00",
        pendingReworkQty: "0.00",
        deliveryLockReason: "NONE",
        pendingReworkNo: "",
        pendingReworkSettlementStatus: "SETTLED",
        pendingReworkReturnedAt: "2026-06-19T10:30:00",
        inboundAt: "2026-06-19T10:00:00"
      }
    ]));

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("REC-LOT-02");
    expect(wrapper.text()).toContain("已释放");
    expect(wrapper.text()).toContain("126.00");
    expect(wrapper.html()).toContain("is-finance-release-target");
    expect(wrapper.html()).toContain("finance-release-pill--released");
  });

  it("应展示来自财务返工核销的仍占用提示", async () => {
    mockedRoute.path = "/delivery/available-batch-lots";
    mockedRoute.query.orderNo = "SO-001";
    mockedRoute.query.source = "finance-rework";
    mockedRoute.query.batchNo = "REC-LOT-02";
    mockedRoute.query.releasedState = "PENDING";
    mockedRoute.query.releasedAvailableQty = "118.00";
    mockedRoute.query.releasedPendingReworkNo = "RW-002";
    fetchDeliveryAvailableBatchLotsPage.mockResolvedValueOnce(buildPagedResult([
      {
        batchNo: "REC-LOT-02",
        orderNo: "SO-001",
        itemCode: "SKU-001",
        warehouseCode: "WH-FG",
        processType: "DYEING",
        outsourceFactory: "染厂A",
        productName: "法兰绒",
        colorName: "灰色",
        availableQty: "118.00",
        stockQty: "126.00",
        pendingReworkQty: "8.00",
        deliveryLockReason: "PENDING_RECONCILIATION_AFTER_REWORK",
        pendingReworkNo: "RW-002",
        pendingReworkSettlementStatus: "PENDING",
        pendingReworkReturnedAt: "2026-06-20T10:00:00",
        inboundAt: "2026-06-19T10:00:00"
      }
    ]));

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("REC-LOT-02");
    expect(wrapper.text()).toContain("RW-002");
    expect(wrapper.text()).toContain("118.00");
    expect(wrapper.text()).toContain("仍占用");
    expect(wrapper.html()).toContain("finance-release-pill--pending");
  });

  it("待重对账缸号应展示真实返工核销状态字段", async () => {
    mockedRoute.path = "/delivery/available-batch-lots";
    const wrapper = mountDeliveryWorkbenchView();

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("返工中");
  });

  it("应展示可发缸号返工状态摘要", async () => {
    mockedRoute.path = "/delivery/available-batch-lots";
    const wrapper = mountDeliveryWorkbenchView();

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("返工状态摘要");
    expect(wrapper.text()).toContain("返工中 1");
    expect(wrapper.text()).toContain("未核销 0");
    expect(wrapper.text()).toContain("已核销 0");
  });

  it("应优先展示后端返回的返工状态汇总字段", async () => {
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 1,
        availableBatchLots: 2,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "20.00",
        reworkInProgressLots: 3,
        reworkPendingSettlementLots: 4,
        reworkSettledLots: 5
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          processType: "DYEING",
          outsourceFactory: "染厂A",
          productName: "法兰绒",
          colorName: "灰色",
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

    mockedRoute.path = "/delivery/available-batch-lots";
    const wrapper = mountDeliveryWorkbenchView();

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("返工中 3");
    expect(wrapper.text()).toContain("未核销 4");
    expect(wrapper.text()).toContain("已核销 5");
    expect(wrapper.text()).toContain("返工状态");
    expect(wrapper.text()).toContain("3 / 4 / 5");
  });

  it("路由缺少释放结果字段时应从会话存储恢复理单页反馈", async () => {
    sessionStorage.setItem(
      "textile-erp-finance-rework-return",
      JSON.stringify({
        batchNo: "REC-LOT-02",
        releasedState: "RELEASED",
        releasedAvailableQty: "126.00",
        releasedPendingReworkNo: ""
      })
    );
    mockedRoute.query.orderNo = "SO-001";
    mockedRoute.query.source = "finance-rework";
    delete (mockedRoute.query as Record<string, string>).batchNo;
    delete (mockedRoute.query as Record<string, string>).releasedState;
    delete (mockedRoute.query as Record<string, string>).releasedAvailableQty;
    delete (mockedRoute.query as Record<string, string>).releasedPendingReworkNo;

    mockedRoute.path = "/delivery/available-batch-lots";
    fetchDeliveryAvailableBatchLotsPage.mockResolvedValueOnce(buildPagedResult([
      {
        batchNo: "REC-LOT-02",
        orderNo: "SO-001",
        itemCode: "SKU-001",
        warehouseCode: "WH-FG",
        processType: "DYEING",
        outsourceFactory: "染厂A",
        productName: "法兰绒",
        colorName: "灰色",
        availableQty: "126.00",
        stockQty: "126.00",
        pendingReworkQty: "0.00",
        deliveryLockReason: "NONE",
        pendingReworkNo: "",
        pendingReworkSettlementStatus: "SETTLED",
        pendingReworkReturnedAt: "2026-06-19T10:30:00",
        inboundAt: "2026-06-19T10:00:00"
      }
    ]));
    const wrapper = mountDeliveryWorkbenchView();

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("REC-LOT-02");
    expect(wrapper.text()).toContain("已释放");
  });

  it("应支持将当前订单全部待发订单行加入同一草稿", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 2,
        availableBatchLots: 2,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "30.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        },
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "摇粒绒",
          colorName: "蓝色",
          itemCode: "SKU-002",
          orderQty: "10.00",
          shippedQty: "0.00",
          pendingQty: "10.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "20.00",
          stockQty: "20.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T10:00:00"
        },
        {
          batchNo: "REC-LOT-03",
          orderNo: "SO-001",
          itemCode: "SKU-002",
          warehouseCode: "WH-FG",
          productName: "摇粒绒",
          colorName: "蓝色",
          availableQty: "10.00",
          stockQty: "10.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T11:00:00"
        }
      ],
      deliveryOrders: []
    });

    mockedRoute.path = "/delivery/create-delivery-order";
    const wrapper = mountDeliveryWorkbenchView();

    await flushPromises();
    await flushPromises();

    const draftVm = wrapper.vm as unknown as {
      addPendingOrderDraft: (order: ReturnType<typeof createPendingOrder>) => void;
    };
    draftVm.addPendingOrderDraft(createPendingOrder());
    await flushPromises();

    const appendAllButton = wrapper.findAll("button").find((button) =>
      button.text().includes("加入当前订单全部待发行")
    );
    expect(appendAllButton).toBeTruthy();
    await appendAllButton!.trigger("click");
    await flushPromises();

    expect(wrapper.text()).toContain("关联订单行数");
    expect(wrapper.text()).toContain("2");
    expect(wrapper.text()).toContain("总待发");
    expect(wrapper.text()).toContain("30.00");
    expect(wrapper.text()).toContain("总可发");
    expect(wrapper.text()).toContain("30.00");
    expect(wrapper.text()).toContain("总批次数");
    expect(wrapper.text()).toContain("SO-001 / 法兰绒 / 灰色 / 待发 20.00");
    expect(wrapper.text()).toContain("SO-001 / 摇粒绒 / 蓝色 / 待发 10.00");
  });

  it("应在草稿分配未覆盖完成时展示可发不足预警", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 1,
        availableBatchLots: 1,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "20.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "20.00",
          stockQty: "20.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T10:00:00"
        }
      ],
      deliveryOrders: []
    });

    mockedRoute.path = "/delivery/create-delivery-order";
    const wrapper = mountDeliveryWorkbenchView();

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      addPendingOrderDraft: (order: ReturnType<typeof createPendingOrder>) => void;
    };
    vm.addPendingOrderDraft(createPendingOrder());
    await flushPromises();

    expect(wrapper.text()).toContain("累计已分配");
    expect(wrapper.text()).toContain("0.00");
    expect(wrapper.text()).toContain("未覆盖数量");
    expect(wrapper.text()).toContain("20.00");
    expect(wrapper.text()).toContain("未覆盖订单行");
    expect(wrapper.text()).toContain("可发不足预警");
    expect(wrapper.text()).toContain("当前草稿仍有 1 条订单行未覆盖完成");
  });

  it("应在订单行清单中展示覆盖率与有效批次摘要", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 1,
        availableBatchLots: 1,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "20.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "20.00",
          stockQty: "20.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T10:00:00"
        }
      ],
      deliveryOrders: []
    });

    mockedRoute.path = "/delivery/create-delivery-order";
    const wrapper = mountDeliveryWorkbenchView();

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      addPendingOrderDraft: (order: {
        orderNo: string;
        customerName: string;
        productName: string;
        colorName: string;
        itemCode: string;
        orderQty: string;
        shippedQty: string;
        pendingQty: string;
        deliveryDueDate: string;
        remark: string;
        status: string;
      }) => void;
    };
    vm.addPendingOrderDraft({
      orderNo: "SO-001",
      customerName: "客户甲",
      productName: "法兰绒",
      colorName: "灰色",
      itemCode: "SKU-001",
      orderQty: "20.00",
      shippedQty: "0.00",
      pendingQty: "20.00",
      deliveryDueDate: "2026-06-20",
      remark: "",
      status: "CONFIRMED"
    });
    await flushPromises();

    expect(wrapper.text()).toContain("累计已分配：");
    expect(wrapper.text()).toContain("覆盖率：");
    expect(wrapper.text()).toContain("有效批次：");
    expect(wrapper.text()).toContain("缺口：");
    expect(wrapper.text()).toContain("覆盖率：0%");
    expect(wrapper.text()).toContain("有效批次：0/1");
    expect(wrapper.text()).toContain("缺口：20.00");
  });

  it("应按待补齐部分覆盖已就绪三组分段展示订单行", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 3,
        availableBatchLots: 3,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "40.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        },
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "摇粒绒",
          colorName: "蓝色",
          itemCode: "SKU-002",
          orderQty: "10.00",
          shippedQty: "0.00",
          pendingQty: "10.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        },
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "牛奶绒",
          colorName: "白色",
          itemCode: "SKU-003",
          orderQty: "10.00",
          shippedQty: "0.00",
          pendingQty: "10.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-01",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "20.00",
          stockQty: "20.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T10:00:00"
        },
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "SKU-002",
          warehouseCode: "WH-FG",
          productName: "摇粒绒",
          colorName: "蓝色",
          availableQty: "10.00",
          stockQty: "10.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T11:00:00"
        },
        {
          batchNo: "REC-LOT-03",
          orderNo: "SO-001",
          itemCode: "SKU-003",
          warehouseCode: "WH-FG",
          productName: "牛奶绒",
          colorName: "白色",
          availableQty: "10.00",
          stockQty: "10.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T12:00:00"
        }
      ],
      deliveryOrders: []
    });

    mockedRoute.path = "/delivery/create-delivery-order";
    const wrapper = mountDeliveryWorkbenchView();

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      addPendingOrderDraft: (order: {
        orderNo: string;
        customerName: string;
        productName: string;
        colorName: string;
        itemCode: string;
        orderQty: string;
        shippedQty: string;
        pendingQty: string;
        deliveryDueDate: string;
        remark: string;
        status: string;
      }) => void;
    };
    vm.addPendingOrderDraft({
      orderNo: "SO-001",
      customerName: "客户甲",
      productName: "法兰绒",
      colorName: "灰色",
      itemCode: "SKU-001",
      orderQty: "20.00",
      shippedQty: "0.00",
      pendingQty: "20.00",
      deliveryDueDate: "2026-06-20",
      remark: "",
      status: "CONFIRMED"
    });
    await flushPromises();
    vm.addPendingOrderDraft({
      orderNo: "SO-001",
      customerName: "客户甲",
      productName: "摇粒绒",
      colorName: "蓝色",
      itemCode: "SKU-002",
      orderQty: "10.00",
      shippedQty: "0.00",
      pendingQty: "10.00",
      deliveryDueDate: "2026-06-20",
      remark: "",
      status: "CONFIRMED"
    });
    await flushPromises();
    vm.addPendingOrderDraft({
      orderNo: "SO-001",
      customerName: "客户甲",
      productName: "牛奶绒",
      colorName: "白色",
      itemCode: "SKU-003",
      orderQty: "10.00",
      shippedQty: "0.00",
      pendingQty: "10.00",
      deliveryDueDate: "2026-06-20",
      remark: "",
      status: "CONFIRMED"
    });
    await flushPromises();

    expect(wrapper.text()).toContain("待补齐");
    expect(wrapper.html()).toContain("delivery-draft-order-line-group__title");
  });

  it("应在分组标题中展示汇总并提供折叠展开入口", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 1,
        availableBatchLots: 1,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "20.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-01",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "20.00",
          stockQty: "20.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T10:00:00"
        }
      ],
      deliveryOrders: []
    });

    mockedRoute.path = "/delivery/delivery-draft-pool";
    const wrapper = mountDeliveryWorkbenchView();

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      addPendingOrderDraft: (order: {
        orderNo: string;
        customerName: string;
        productName: string;
        colorName: string;
        itemCode: string;
        orderQty: string;
        shippedQty: string;
        pendingQty: string;
        deliveryDueDate: string;
        remark: string;
        status: string;
      }) => void;
    };
    vm.addPendingOrderDraft({
      orderNo: "SO-001",
      customerName: "客户甲",
      productName: "法兰绒",
      colorName: "灰色",
      itemCode: "SKU-001",
      orderQty: "20.00",
      shippedQty: "0.00",
      pendingQty: "20.00",
      deliveryDueDate: "2026-06-20",
      remark: "",
      status: "CONFIRMED"
    });
    await flushPromises();

    expect(wrapper.text()).toContain("共 1 条");
    expect(wrapper.text()).toContain("缺口 20.00");
    expect(wrapper.text()).toContain("可提交批次 0");
    expect(wrapper.text()).toContain("收起");
  });

  it("切换草稿后返回原草稿时应保留分组展开状态", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 2,
        availableBatchLots: 2,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "30.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        },
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "摇粒绒",
          colorName: "蓝色",
          itemCode: "SKU-002",
          orderQty: "10.00",
          shippedQty: "0.00",
          pendingQty: "10.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-01",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "20.00",
          stockQty: "20.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T10:00:00"
        },
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "SKU-002",
          warehouseCode: "WH-FG",
          productName: "摇粒绒",
          colorName: "蓝色",
          availableQty: "10.00",
          stockQty: "10.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T11:00:00"
        }
      ],
      deliveryOrders: []
    });

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      addPendingOrderDraft: (order: ReturnType<typeof createPendingOrder>) => void;
    };
    vm.addPendingOrderDraft(createPendingOrder());
    await flushPromises();
    vm.addPendingOrderDraft(createPendingOrder({
      itemCode: "SKU-002",
      productName: "摇粒绒",
      colorName: "蓝色",
      pendingQty: "10.00",
      orderQty: "10.00"
    }));
    await flushPromises();

    const toggleButtons = wrapper.findAll("button").filter((button) => button.text().includes("收起"));
    expect(toggleButtons.length).toBeGreaterThan(0);
    await toggleButtons[0]!.trigger("click");
    await flushPromises();

    const switchDraftButtons = wrapper.findAll("button").filter((button) => button.text().includes("切换处理"));
    expect(switchDraftButtons.length).toBeGreaterThanOrEqual(2);
    await switchDraftButtons[1]!.trigger("click");
    await flushPromises();
    await switchDraftButtons[0]!.trigger("click");
    await flushPromises();

    expect(wrapper.text()).toContain("展开");
  });

  it("刷新工作台后应保留当前草稿的分组展开状态", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    fetchDeliveryWorkbench.mockResolvedValue({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 1,
        availableBatchLots: 1,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "20.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-01",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "20.00",
          stockQty: "20.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T10:00:00"
        }
      ],
      deliveryOrders: []
    });

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      addPendingOrderDraft: (order: ReturnType<typeof createPendingOrder>) => void;
    };
    vm.addPendingOrderDraft(createPendingOrder());
    await flushPromises();

    const collapseButton = wrapper.findAll("button").find((button) => button.text().includes("收起"));
    expect(collapseButton).toBeTruthy();
    await collapseButton!.trigger("click");
    await flushPromises();

    const refreshButton = wrapper.findAll("button").find((button) => button.text().includes("刷新工作台"));
    expect(refreshButton).toBeTruthy();
    await refreshButton!.trigger("click");
    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("展开");
  });

  it("应从本地存储恢复当前草稿的分组折叠状态", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 1,
        availableBatchLots: 1,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "20.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-01",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "20.00",
          stockQty: "20.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T10:00:00"
        }
      ],
      deliveryOrders: []
    });

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      addPendingOrderDraft: (order: ReturnType<typeof createPendingOrder>) => void;
    };
    vm.addPendingOrderDraft(createPendingOrder());
    await flushPromises();

    localStorage.setItem(
      "textile-erp-delivery-draft-group-state",
      JSON.stringify({
        "SO-001::SKU-001::v1::UNREADY": "collapsed"
      })
    );

    wrapper.unmount();

    const nextWrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const nextVm = nextWrapper.vm as unknown as {
      addPendingOrderDraft: (order: ReturnType<typeof createPendingOrder>) => void;
    };
    nextVm.addPendingOrderDraft(createPendingOrder());
    await flushPromises();

    expect(nextWrapper.text()).toContain("展开");
  });

  it("移除草稿后应清理对应分组状态的本地存储", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 1,
        availableBatchLots: 1,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "20.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-01",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "20.00",
          stockQty: "20.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T10:00:00"
        }
      ],
      deliveryOrders: []
    });

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      addPendingOrderDraft: (order: ReturnType<typeof createPendingOrder>) => void;
    };
    vm.addPendingOrderDraft(createPendingOrder());
    await flushPromises();

    const collapseButton = wrapper.findAll("button").find((button) => button.text().includes("收起"));
    expect(collapseButton).toBeTruthy();
    await collapseButton!.trigger("click");
    await flushPromises();

    const removeButton = wrapper.findAll("button").find((button) => button.text().includes("移除"));
    expect(removeButton).toBeTruthy();
    await removeButton!.trigger("click");
    await flushPromises();

    const persisted = localStorage.getItem("textile-erp-delivery-draft-group-state") ?? "";
    expect(persisted).not.toContain("SO-001::SKU-001::v1::UNREADY");
  });

  it("清理非主版本草稿后应清理对应分组状态的本地存储", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 1,
        availableBatchLots: 1,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "20.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-01",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "20.00",
          stockQty: "20.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T10:00:00"
        }
      ],
      deliveryOrders: []
    });

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      addPendingOrderDraft: (order: ReturnType<typeof createPendingOrder>) => void;
    };
    vm.addPendingOrderDraft(createPendingOrder());
    await flushPromises();

    const duplicateButton = wrapper.findAll("button").find((button) =>
      button.text().includes("复制草稿")
    );
    expect(duplicateButton).toBeTruthy();
    await duplicateButton!.trigger("click");
    await flushPromises();

    const clearButton = wrapper.findAll("button").find((button) =>
      button.text().includes("清理非主版本")
    );
    expect(clearButton).toBeTruthy();
    await clearButton!.trigger("click");
    await flushPromises();

    const persisted = localStorage.getItem("textile-erp-delivery-draft-group-state") ?? "";
    expect(persisted).not.toContain("SO-001::SKU-001::v2::");
  });

  it("应默认仅展开异常组并支持展开已就绪组", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 2,
        availableBatchLots: 2,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "30.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        },
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "摇粒绒",
          colorName: "蓝色",
          itemCode: "SKU-002",
          orderQty: "10.00",
          shippedQty: "0.00",
          pendingQty: "10.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-01",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "20.00",
          stockQty: "20.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T10:00:00"
        },
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "SKU-002",
          warehouseCode: "WH-FG",
          productName: "摇粒绒",
          colorName: "蓝色",
          availableQty: "10.00",
          stockQty: "10.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T11:00:00"
        }
      ],
      deliveryOrders: []
    });

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      addPendingOrderDraft: (order: ReturnType<typeof createPendingOrder>) => void;
    };
    vm.addPendingOrderDraft(createPendingOrder());
    await flushPromises();
    vm.addPendingOrderDraft(createPendingOrder({
      itemCode: "SKU-002",
      productName: "摇粒绒",
      colorName: "蓝色",
      pendingQty: "10.00",
      orderQty: "10.00"
    }));
    await flushPromises();

    const groupButtons = wrapper.findAll("button").filter((button) =>
      button.text().includes("收起") || button.text().includes("展开")
    );
    expect(groupButtons.length).toBeGreaterThan(0);
  });

  it("应在草稿卡片中展示未就绪订单行提示", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 1,
        availableBatchLots: 1,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "20.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "20.00",
          stockQty: "20.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T10:00:00"
        }
      ],
      deliveryOrders: []
    });

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      addPendingOrderDraft: (order: ReturnType<typeof createPendingOrder>) => void;
    };
    vm.addPendingOrderDraft(createPendingOrder());
    await flushPromises();

    expect(wrapper.text()).toContain("未就绪订单行");
    expect(wrapper.text()).toContain("1");
    expect(wrapper.text()).toContain("还没有形成可提交批次");
    expect(wrapper.text()).toContain("SO-001::SKU-001");
  });

  it("应在订单行清单中展示批次占比摘要", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 1,
        availableBatchLots: 2,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "20.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "12.00",
          stockQty: "12.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T10:00:00"
        },
        {
          batchNo: "REC-LOT-03",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "8.00",
          stockQty: "8.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T11:00:00"
        }
      ],
      deliveryOrders: []
    });

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      addPendingOrderDraft: (order: ReturnType<typeof createPendingOrder>) => void;
    };
    vm.addPendingOrderDraft(createPendingOrder());
    await flushPromises();

    expect(wrapper.text()).toContain("批次占比：");
    expect(wrapper.text()).toContain("SO-001::SKU-001 发货批次 1 0%");
  });

  it("应在订单行清单中展示主批次与零占比批次摘要", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 1,
        availableBatchLots: 2,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "20.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "12.00",
          stockQty: "12.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T10:00:00"
        },
        {
          batchNo: "REC-LOT-03",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "8.00",
          stockQty: "8.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T11:00:00"
        }
      ],
      deliveryOrders: []
    });

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      addPendingOrderDraft: (order: ReturnType<typeof createPendingOrder>) => void;
    };
    vm.addPendingOrderDraft(createPendingOrder());
    await flushPromises();

    expect(wrapper.text()).toContain("主批次：");
    expect(wrapper.text()).toContain("零占比批次：");
    expect(wrapper.text()).toContain("SO-001::SKU-001 发货批次 1 0%");
    expect(wrapper.text()).toContain("零占比批次：1");
  });

  it("应以结构化列表展示批次占比并标记主批次与零占比", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 1,
        availableBatchLots: 2,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "20.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "12.00",
          stockQty: "12.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T10:00:00"
        },
        {
          batchNo: "REC-LOT-03",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "8.00",
          stockQty: "8.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T11:00:00"
        }
      ],
      deliveryOrders: []
    });

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      addPendingOrderDraft: (order: ReturnType<typeof createPendingOrder>) => void;
    };
    vm.addPendingOrderDraft(createPendingOrder());
    await flushPromises();

    expect(wrapper.text()).toContain("（主批次）");
    expect(wrapper.text()).toContain("（零占比）");
  });

  it("应为结构化批次占比列表渲染独立样式类", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 1,
        availableBatchLots: 2,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "20.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "12.00",
          stockQty: "12.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T10:00:00"
        },
        {
          batchNo: "REC-LOT-03",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "8.00",
          stockQty: "8.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T11:00:00"
        }
      ],
      deliveryOrders: []
    });

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      addPendingOrderDraft: (order: ReturnType<typeof createPendingOrder>) => void;
    };
    vm.addPendingOrderDraft(createPendingOrder());
    await flushPromises();

    expect(wrapper.html()).toContain("delivery-draft-ratio-list");
    expect(wrapper.html()).toContain("delivery-draft-ratio-chip");
    expect(wrapper.html()).toContain("is-dominant");
    expect(wrapper.html()).toContain("is-zero");
  });

  it("应为批次占比标签渲染内嵌占比条", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 1,
        availableBatchLots: 2,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "20.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "12.00",
          stockQty: "12.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T10:00:00"
        },
        {
          batchNo: "REC-LOT-03",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "8.00",
          stockQty: "8.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T11:00:00"
        }
      ],
      deliveryOrders: []
    });

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      addPendingOrderDraft: (order: ReturnType<typeof createPendingOrder>) => void;
    };
    vm.addPendingOrderDraft(createPendingOrder());
    await flushPromises();

    expect(wrapper.html()).toContain("delivery-draft-ratio-chip__bar");
    expect(wrapper.html()).toContain("delivery-draft-ratio-chip__fill");
  });

  it("应把批次占比标签拆成名称占比和状态三段结构", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 1,
        availableBatchLots: 2,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "20.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "12.00",
          stockQty: "12.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T10:00:00"
        },
        {
          batchNo: "REC-LOT-03",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "8.00",
          stockQty: "8.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T11:00:00"
        }
      ],
      deliveryOrders: []
    });

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      addPendingOrderDraft: (order: ReturnType<typeof createPendingOrder>) => void;
    };
    vm.addPendingOrderDraft(createPendingOrder());
    await flushPromises();

    expect(wrapper.html()).toContain("delivery-draft-ratio-chip__label");
    expect(wrapper.html()).toContain("delivery-draft-ratio-chip__value");
    expect(wrapper.html()).toContain("delivery-draft-ratio-chip__state");
  });

  it("应为批次占比标签提供固定栏宽与数值对齐结构", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 1,
        availableBatchLots: 2,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "20.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "12.00",
          stockQty: "12.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T10:00:00"
        },
        {
          batchNo: "REC-LOT-03",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "8.00",
          stockQty: "8.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T11:00:00"
        }
      ],
      deliveryOrders: []
    });

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      addPendingOrderDraft: (order: ReturnType<typeof createPendingOrder>) => void;
    };
    vm.addPendingOrderDraft(createPendingOrder());
    await flushPromises();

    expect(wrapper.html()).toContain("delivery-draft-ratio-chip__label");
    expect(wrapper.html()).toContain("delivery-draft-ratio-chip__value");
  });

  it("应支持对当前草稿全部订单行一键自动拆批", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 2,
        availableBatchLots: 4,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "30.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        },
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "摇粒绒",
          colorName: "蓝色",
          itemCode: "SKU-002",
          orderQty: "10.00",
          shippedQty: "0.00",
          pendingQty: "10.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-01",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "10.00",
          stockQty: "10.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T09:00:00"
        },
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "10.00",
          stockQty: "10.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T10:00:00"
        },
        {
          batchNo: "REC-LOT-03",
          orderNo: "SO-001",
          itemCode: "SKU-002",
          warehouseCode: "WH-FG",
          productName: "摇粒绒",
          colorName: "蓝色",
          availableQty: "6.00",
          stockQty: "6.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T11:00:00"
        },
        {
          batchNo: "REC-LOT-04",
          orderNo: "SO-001",
          itemCode: "SKU-002",
          warehouseCode: "WH-FG",
          productName: "摇粒绒",
          colorName: "蓝色",
          availableQty: "4.00",
          stockQty: "4.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T12:00:00"
        }
      ],
      deliveryOrders: []
    });

    const wrapper = mountDeliveryWorkbenchView();

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      addPendingOrderDraft: (order: {
        orderNo: string;
        customerName: string;
        productName: string;
        colorName: string;
        itemCode: string;
        orderQty: string;
        shippedQty: string;
        pendingQty: string;
        deliveryDueDate: string;
        remark: string;
        status: string;
      }) => void;
    };
    vm.addPendingOrderDraft({
      orderNo: "SO-001",
      customerName: "客户甲",
      productName: "法兰绒",
      colorName: "灰色",
      itemCode: "SKU-001",
      orderQty: "20.00",
      shippedQty: "0.00",
      pendingQty: "20.00",
      deliveryDueDate: "2026-06-20",
      remark: "",
      status: "CONFIRMED"
    });
    await flushPromises();

    const appendAllButton = wrapper.findAll("button").find((button) =>
      button.text().includes("加入当前订单全部待发行")
    );
    expect(appendAllButton).toBeTruthy();
    await appendAllButton!.trigger("click");
    await flushPromises();

    const splitAllButton = wrapper.findAll("button").find((button) =>
      button.text().includes("对全部订单行自动拆批")
    );
    expect(splitAllButton).toBeTruthy();
    await splitAllButton!.trigger("click");
    await flushPromises();

    expect(wrapper.text()).toContain("SO-001::SKU-001 发货批次 1");
    expect(wrapper.text()).toContain("SO-001::SKU-002 发货批次 1");
  });

  it("带 orderNo 进入时应展示当前聚焦订单摘要", async () => {
    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("当前聚焦订单：SO-001");
    expect(wrapper.text()).toContain("聚焦待发数量：20.00");
    expect(wrapper.text()).toContain("聚焦可发缸号数：1");
  });

  it("带 orderNo 进入时应把待发订单表收拢到当前订单范围", async () => {
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 2,
        availableBatchLots: 1,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "32.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        },
        {
          orderNo: "SO-002",
          customerName: "客户乙",
          productName: "摇粒绒",
          colorName: "蓝色",
          itemCode: "SKU-002",
          orderQty: "12.00",
          shippedQty: "0.00",
          pendingQty: "12.00",
          deliveryDueDate: "2026-06-22",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "18.00",
          stockQty: "20.00",
          pendingReworkQty: "2.00",
          deliveryLockReason: "PENDING_RECONCILIATION_AFTER_REWORK",
          pendingReworkNo: "RW-001",
          inboundAt: "2026-06-19T10:00:00"
        }
      ],
      deliveryOrders: []
    });

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("SO-001");
    expect(wrapper.text()).not.toContain("SO-002");
  });

  it("带 orderNo 进入时应把待理单订单和在产任务表收拢到当前订单范围", async () => {
    mockedRoute.path = "/delivery/planning-orders";
    fetchDeliveryPlanningOrdersPage.mockResolvedValueOnce(buildPagedResult([
      {
        orderNo: "SO-001",
        customerName: "客户甲",
        salesperson: "业务甲",
        remark: "",
        itemSummary: "法兰绒",
        orderQty: "20.00",
        shortageQty: "5.00",
        demands: [],
        status: "PLANNED"
      },
      {
        orderNo: "SO-002",
        customerName: "客户乙",
        salesperson: "业务乙",
        remark: "",
        itemSummary: "摇粒绒",
        orderQty: "12.00",
        shortageQty: "3.00",
        demands: [],
        status: "PLANNED"
      }
    ]));
    fetchDeliveryProductionTasksPage.mockResolvedValueOnce(buildPagedResult([
      {
        taskNo: "PT-001",
        salesOrderNo: "SO-001",
        itemCode: "SKU-001",
        merchandiser: "张三",
        status: "IN_PROGRESS",
        plannedInputQty: "20.00",
        reportedOutputQty: "10.00",
        totalProcessingFee: "30.00"
      },
      {
        taskNo: "PT-002",
        salesOrderNo: "SO-002",
        itemCode: "SKU-002",
        merchandiser: "李四",
        status: "CREATED",
        plannedInputQty: "12.00",
        reportedOutputQty: "0.00",
        totalProcessingFee: "0.00"
      }
    ]));
    fetchDeliveryWorkbench.mockResolvedValueOnce({
      summary: {
        planningOrders: 2,
        activeProductionTasks: 2,
        pendingOrders: 1,
        availableBatchLots: 1,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "20.00"
      },
      planningOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          salesperson: "业务甲",
          remark: "",
          itemSummary: "法兰绒",
          orderQty: "20.00",
          shortageQty: "5.00",
          demands: [],
          status: "PLANNED"
        },
        {
          orderNo: "SO-002",
          customerName: "客户乙",
          salesperson: "业务乙",
          remark: "",
          itemSummary: "摇粒绒",
          orderQty: "12.00",
          shortageQty: "3.00",
          demands: [],
          status: "PLANNED"
        }
      ],
      productionTasks: [
        {
          taskNo: "PT-001",
          salesOrderNo: "SO-001",
          itemCode: "SKU-001",
          merchandiser: "张三",
          status: "IN_PROGRESS",
          plannedInputQty: "20.00",
          reportedOutputQty: "10.00",
          totalProcessingFee: "30.00"
        },
        {
          taskNo: "PT-002",
          salesOrderNo: "SO-002",
          itemCode: "SKU-002",
          merchandiser: "李四",
          status: "CREATED",
          plannedInputQty: "12.00",
          reportedOutputQty: "0.00",
          totalProcessingFee: "0.00"
        }
      ],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "18.00",
          stockQty: "20.00",
          pendingReworkQty: "2.00",
          deliveryLockReason: "PENDING_RECONCILIATION_AFTER_REWORK",
          pendingReworkNo: "RW-001",
          inboundAt: "2026-06-19T10:00:00"
        }
      ],
      deliveryOrders: []
    });

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("SO-001");
    expect(wrapper.text()).not.toContain("SO-002");
    expect(wrapper.text()).toContain("PT-001");
    expect(wrapper.text()).not.toContain("PT-002");
  });

  it("应支持通过页面入口提交当前订单行全部已完成批次", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    fetchDeliveryWorkbench.mockResolvedValue({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 1,
        availableBatchLots: 2,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "20.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "10.00",
          stockQty: "10.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T10:00:00"
        },
        {
          batchNo: "REC-LOT-03",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "10.00",
          stockQty: "10.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T11:00:00"
        }
      ],
      deliveryOrders: []
    });
    createDeliveryOrder
      .mockResolvedValueOnce({ deliveryNo: "DO-001" })
      .mockResolvedValueOnce({ deliveryNo: "DO-002" });

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      addPendingOrderDraft: (order: ReturnType<typeof createPendingOrder>) => void;
    };
    vm.addPendingOrderDraft(createPendingOrder());
    await flushPromises();

    const autoSplitButton = wrapper.findAll("button").find((button) =>
      button.text().includes("自动拆批")
    );
    expect(autoSplitButton).toBeTruthy();
    await autoSplitButton!.trigger("click");
    await flushPromises();

    const submitAllBatchesButton = wrapper.findAll("button").find((button) =>
      button.text().includes("提交当前订单行全部批次")
    );
    expect(submitAllBatchesButton).toBeTruthy();
    expect(submitAllBatchesButton!.text()).toContain("2");
    expect(wrapper.text()).toContain("可提交批次");
    await submitAllBatchesButton!.trigger("click");
    await flushPromises();

    expect(createDeliveryOrder).toHaveBeenCalledTimes(2);
    expect(createDeliveryOrder).toHaveBeenNthCalledWith(1, expect.objectContaining({
      orderNo: "SO-001",
      itemCode: "SKU-001",
      allocations: [{ batchNo: "REC-LOT-02", quantity: "10.00" }]
    }));
    expect(createDeliveryOrder).toHaveBeenNthCalledWith(2, expect.objectContaining({
      orderNo: "SO-001",
      itemCode: "SKU-001",
      allocations: [{ batchNo: "REC-LOT-03", quantity: "10.00" }]
    }));
  });

  it("当前订单行只有一个可提交批次时不应展示全部批次提交入口", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      addPendingOrderDraft: (order: ReturnType<typeof createPendingOrder>) => void;
    };
    vm.addPendingOrderDraft(createPendingOrder());
    await flushPromises();

    expect(wrapper.text()).not.toContain("提交当前订单行全部批次");
  });

  it("当前订单行部分批次提交失败时应保留失败批次并提示重试", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    fetchDeliveryWorkbench.mockResolvedValue({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 1,
        availableBatchLots: 2,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "20.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "10.00",
          stockQty: "10.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T10:00:00"
        },
        {
          batchNo: "REC-LOT-03",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "10.00",
          stockQty: "10.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T11:00:00"
        }
      ],
      deliveryOrders: []
    });
    createDeliveryOrder
      .mockResolvedValueOnce({ deliveryNo: "DO-001" })
      .mockRejectedValueOnce(new Error("缸号 REC-LOT-03 可发数量不足"));

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      addPendingOrderDraft: (order: ReturnType<typeof createPendingOrder>) => void;
    };
    vm.addPendingOrderDraft(createPendingOrder());
    await flushPromises();

    const autoSplitButton = wrapper.findAll("button").find((button) =>
      button.text().includes("自动拆批")
    );
    expect(autoSplitButton).toBeTruthy();
    await autoSplitButton!.trigger("click");
    await flushPromises();

    const submitAllBatchesButton = wrapper.findAll("button").find((button) =>
      button.text().includes("提交当前订单行全部批次")
    );
    expect(submitAllBatchesButton).toBeTruthy();
    await submitAllBatchesButton!.trigger("click");
    await flushPromises();

    expect(wrapper.text()).toContain("当前订单行部分批次提交失败，请检查保留批次后重试");
    expect(wrapper.text()).toContain("REC-LOT-03");
    expect(wrapper.html()).toContain("is-submit-failed");
    expect(wrapper.text()).toContain("失败原因");
    expect(wrapper.text()).toContain("缸号 REC-LOT-03 可发数量不足");
    expect(wrapper.text()).toContain("失败批次数");
    expect(wrapper.text()).toContain("1");
    expect(wrapper.text()).toContain("订单行批次提交结果");
    expect(wrapper.text()).toContain("成功批次：1");
    expect(wrapper.text()).toContain("失败批次：1");
  });

  it("失败批次重试成功后应自动清理失败标记和失败原因", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    fetchDeliveryWorkbench.mockResolvedValue({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 1,
        availableBatchLots: 2,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "20.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "10.00",
          stockQty: "10.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T10:00:00"
        },
        {
          batchNo: "REC-LOT-03",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "10.00",
          stockQty: "10.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T11:00:00"
        }
      ],
      deliveryOrders: []
    });
    createDeliveryOrder.mockReset();
    createDeliveryOrder
      .mockResolvedValueOnce({ deliveryNo: "DO-001" })
      .mockRejectedValueOnce(new Error("缸号 REC-LOT-03 可发数量不足"))
      .mockResolvedValueOnce({ deliveryNo: "DO-002" });

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      addPendingOrderDraft: (order: ReturnType<typeof createPendingOrder>) => void;
    };
    vm.addPendingOrderDraft(createPendingOrder());
    await flushPromises();

    const autoSplitButton = wrapper.findAll("button").find((button) =>
      button.text().includes("自动拆批")
    );
    expect(autoSplitButton).toBeTruthy();
    await autoSplitButton!.trigger("click");
    await flushPromises();

    const submitAllBatchesButton = () => wrapper.findAll("button").find((button) =>
      button.text().includes("提交当前订单行全部批次")
    );
    const submitVm = wrapper.vm as unknown as {
      submitCurrentOrderLineBatchDrafts: (draftKey: string, orderLineKey: string) => Promise<void>;
    };

    expect(submitAllBatchesButton()).toBeTruthy();
    await submitAllBatchesButton()!.trigger("click");
    await flushPromises();

    expect(wrapper.html()).toContain("is-submit-failed");
    expect(wrapper.text()).toContain("缸号 REC-LOT-03 可发数量不足");

    await submitVm.submitCurrentOrderLineBatchDrafts("SO-001::SKU-001::v1", "SO-001::SKU-001");
    await flushPromises();

    expect(wrapper.html()).not.toContain("is-submit-failed");
    expect(wrapper.text()).not.toContain("缸号 REC-LOT-03 可发数量不足");
    expect(wrapper.text()).toContain("成功批次：1");
    expect(wrapper.text()).toContain("失败批次：0");
  });

  it("当前订单行没有可提交批次时应给出明确错误提示", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      deliveryDrafts: Array<unknown>;
      activeDeliveryDraftKey: string;
      submitCurrentOrderLineBatchDrafts: (draftKey: string, orderLineKey: string) => Promise<void>;
    };

    vm.deliveryDrafts = [
      {
        draftKey: "SO-001::SKU-001::v1",
        draftVersion: 1,
        isPrimary: true,
        orderNo: "SO-001",
        customerName: "客户甲",
        productName: "法兰绒",
        colorName: "灰色",
        pendingQty: "20.00",
        orderQty: "20.00",
        shippedQty: "0.00",
        itemCode: "SKU-001",
        batchLotOrderFilter: "SO-001",
        deliveryNo: "",
        deliveryDueDate: "2026-06-20",
        remark: "",
        status: "CONFIRMED",
        label: "SO-001 发货草稿 V1",
        allocations: [],
        submittedOrderLineCount: 0,
        orderLineKeys: ["SO-001::SKU-001"],
        activeOrderLineKey: "SO-001::SKU-001",
        orderLineDrafts: [
          {
            orderLineKey: "SO-001::SKU-001",
            batchLotOrderFilter: "SO-001",
            activeBatchDraftKey: "SO-001::SKU-001::batch1",
            batchDrafts: [
              {
                batchDraftKey: "SO-001::SKU-001::batch1",
                batchDraftVersion: 1,
                label: "SO-001::SKU-001 发货批次 1",
                deliveryNo: "",
                allocations: [{ batchNo: "", quantity: "" }]
              }
            ],
            deliveryNo: "",
            allocations: [{ batchNo: "", quantity: "" }]
          }
        ]
      }
    ];
    vm.activeDeliveryDraftKey = "SO-001::SKU-001::v1";
    await flushPromises();

    await vm.submitCurrentOrderLineBatchDrafts("SO-001::SKU-001::v1", "SO-001::SKU-001");
    await flushPromises();

    expect(wrapper.text()).toContain("当前订单行没有可提交的发货批次");
  });

  it("当前订单行全部批次提交成功后应展示结果摘要", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    createDeliveryOrder.mockReset();
    fetchDeliveryWorkbench.mockResolvedValue({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 1,
        availableBatchLots: 2,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "20.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "10.00",
          stockQty: "10.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T10:00:00"
        },
        {
          batchNo: "REC-LOT-03",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "10.00",
          stockQty: "10.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T11:00:00"
        }
      ],
      deliveryOrders: []
    });
    createDeliveryOrder
      .mockResolvedValueOnce({ deliveryNo: "DO-001" })
      .mockResolvedValueOnce({ deliveryNo: "DO-002" });

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      addPendingOrderDraft: (order: ReturnType<typeof createPendingOrder>) => void;
    };
    vm.addPendingOrderDraft(createPendingOrder());
    await flushPromises();

    const autoSplitButton = wrapper.findAll("button").find((button) =>
      button.text().includes("自动拆批")
    );
    expect(autoSplitButton).toBeTruthy();
    await autoSplitButton!.trigger("click");
    await flushPromises();

    const submitAllBatchesButton = wrapper.findAll("button").find((button) =>
      button.text().includes("提交当前订单行全部批次")
    );
    expect(submitAllBatchesButton).toBeTruthy();
    await submitAllBatchesButton!.trigger("click");
    await flushPromises();

    expect(wrapper.text()).toContain("订单行批次提交结果");
    expect(wrapper.text()).toContain("SO-001 / 法兰绒 / 灰色 / 待发 20.00");
    expect(wrapper.text()).toContain("成功批次：2");
    expect(wrapper.text()).toContain("失败批次：0");
  });

  it("批量提交可见草稿后应展示整体结果摘要", async () => {
    mockedRoute.path = "/delivery/create-delivery-order";
    createDeliveryOrdersBatch.mockReset();
    createDeliveryOrder.mockReset();
    mockedRoute.query.orderNo = "";
    fetchDeliveryWorkbench.mockResolvedValue({
      summary: {
        planningOrders: 0,
        activeProductionTasks: 0,
        pendingOrders: 2,
        availableBatchLots: 2,
        createdDeliveryOrders: 0,
        pendingShipmentQty: "30.00"
      },
      planningOrders: [],
      productionTasks: [],
      pendingOrders: [
        {
          orderNo: "SO-001",
          customerName: "客户甲",
          productName: "法兰绒",
          colorName: "灰色",
          itemCode: "SKU-001",
          orderQty: "20.00",
          shippedQty: "0.00",
          pendingQty: "20.00",
          deliveryDueDate: "2026-06-20",
          remark: "",
          status: "CONFIRMED"
        },
        {
          orderNo: "SO-002",
          customerName: "客户乙",
          productName: "摇粒绒",
          colorName: "蓝色",
          itemCode: "SKU-002",
          orderQty: "10.00",
          shippedQty: "0.00",
          pendingQty: "10.00",
          deliveryDueDate: "2026-06-21",
          remark: "",
          status: "CONFIRMED"
        }
      ],
      availableBatchLots: [
        {
          batchNo: "REC-LOT-02",
          orderNo: "SO-001",
          itemCode: "SKU-001",
          warehouseCode: "WH-FG",
          productName: "法兰绒",
          colorName: "灰色",
          availableQty: "20.00",
          stockQty: "20.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T10:00:00"
        },
        {
          batchNo: "REC-LOT-03",
          orderNo: "SO-002",
          itemCode: "SKU-002",
          warehouseCode: "WH-FG",
          productName: "摇粒绒",
          colorName: "蓝色",
          availableQty: "10.00",
          stockQty: "10.00",
          pendingReworkQty: "0.00",
          deliveryLockReason: "NONE",
          pendingReworkNo: "",
          inboundAt: "2026-06-19T11:00:00"
        }
      ],
      deliveryOrders: []
    });
    createDeliveryOrdersBatch
      .mockResolvedValueOnce([{ deliveryNo: "DO-001" }])
      .mockRejectedValueOnce(new Error("订单 SO-002 批量发货失败"));
    createDeliveryOrder.mockRejectedValueOnce(new Error("订单 SO-002 单草稿补偿提交失败"));

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      deliveryDrafts: Array<unknown>;
      submitVisibleDeliveryDraftsBatch: () => Promise<void>;
    };

    vm.deliveryDrafts = [
      {
        draftKey: "SO-001::SKU-001::v1",
        draftVersion: 1,
        isPrimary: true,
        orderNo: "SO-001",
        customerName: "客户甲",
        productName: "法兰绒",
        colorName: "灰色",
        pendingQty: "20.00",
        orderQty: "20.00",
        shippedQty: "0.00",
        itemCode: "SKU-001",
        batchLotOrderFilter: "SO-001",
        deliveryNo: "",
        deliveryDueDate: "2026-06-20",
        remark: "",
        status: "CONFIRMED",
        label: "SO-001 发货草稿 V1",
        allocations: [{ batchNo: "REC-LOT-02", quantity: "20.00" }],
        submittedOrderLineCount: 0,
        orderLineKeys: ["SO-001::SKU-001"],
        activeOrderLineKey: "SO-001::SKU-001",
        orderLineDrafts: [
          {
            orderLineKey: "SO-001::SKU-001",
            batchLotOrderFilter: "SO-001",
            activeBatchDraftKey: "SO-001::SKU-001::batch1",
            batchDrafts: [
              {
                batchDraftKey: "SO-001::SKU-001::batch1",
                batchDraftVersion: 1,
                label: "SO-001::SKU-001 发货批次 1",
                lastSubmitStatus: null,
                deliveryNo: "",
                allocations: [{ batchNo: "REC-LOT-02", quantity: "20.00" }]
              }
            ],
            deliveryNo: "",
            allocations: [{ batchNo: "REC-LOT-02", quantity: "20.00" }]
          }
        ]
      },
      {
        draftKey: "SO-002::SKU-002::v1",
        draftVersion: 1,
        isPrimary: true,
        orderNo: "SO-002",
        customerName: "客户乙",
        productName: "摇粒绒",
        colorName: "蓝色",
        pendingQty: "10.00",
        orderQty: "10.00",
        shippedQty: "0.00",
        itemCode: "SKU-002",
        batchLotOrderFilter: "SO-002",
        deliveryNo: "",
        deliveryDueDate: "2026-06-21",
        remark: "",
        status: "CONFIRMED",
        label: "SO-002 发货草稿 V1",
        allocations: [{ batchNo: "REC-LOT-03", quantity: "10.00" }],
        submittedOrderLineCount: 0,
        orderLineKeys: ["SO-002::SKU-002"],
        activeOrderLineKey: "SO-002::SKU-002",
        orderLineDrafts: [
          {
            orderLineKey: "SO-002::SKU-002",
            batchLotOrderFilter: "SO-002",
            activeBatchDraftKey: "SO-002::SKU-002::batch1",
            batchDrafts: [
              {
                batchDraftKey: "SO-002::SKU-002::batch1",
                batchDraftVersion: 1,
                label: "SO-002::SKU-002 发货批次 1",
                lastSubmitStatus: null,
                deliveryNo: "",
                allocations: [{ batchNo: "REC-LOT-03", quantity: "10.00" }]
              }
            ],
            deliveryNo: "",
            allocations: [{ batchNo: "REC-LOT-03", quantity: "10.00" }]
          }
        ]
      }
    ];
    await flushPromises();

    await vm.submitVisibleDeliveryDraftsBatch();
    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("草稿批量提交结果");
    expect(wrapper.text()).toContain("成功草稿：1");
    expect(wrapper.text()).toContain("失败草稿：1");
    expect(wrapper.text()).toContain("失败原因");
    expect(wrapper.text()).toContain("订单 SO-002 单草稿补偿提交失败");
  });

  it("切换待理单订单时应把 orderNo 回写到 URL query", async () => {
    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as { selectPlanningOrder: (orderNo: string) => void };
    vm.selectPlanningOrder("SO-001");
    await flushPromises();

    expect(routerReplace).toHaveBeenCalledWith({
      query: expect.objectContaining({
        orderNo: "SO-001"
      })
    });
  });

  it("切换待发订单时应把 orderNo 回写到 URL query", async () => {
    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      selectPendingOrderForDelivery: (order: { orderNo: string; itemCode: string }) => void;
    };
    vm.selectPendingOrderForDelivery({
      orderNo: "SO-001",
      itemCode: "SKU-001"
    });
    await flushPromises();

    expect(routerReplace).toHaveBeenCalledWith({
      query: expect.objectContaining({
        orderNo: "SO-001"
      })
    });
  });

  it("切换发货单详情时应进入发货单详情子页并带上 deliveryNo", async () => {
    fetchDeliveryOrdersPage.mockResolvedValueOnce({
      items: [
        {
          deliveryNo: "DO-001",
          orderNo: "SO-001",
          customerName: "客户甲",
          createdAt: "2026-06-19",
          totalQty: "20.00",
          status: "CREATED"
        }
      ],
      page: 1,
      size: 20,
      total: 1,
      totalPages: 1
    });

    const wrapper = shallowMount(DeliveryWorkbenchView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-checkbox": ElCheckboxStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as { selectDeliveryOrder: (deliveryNo: string) => Promise<void> };
    await vm.selectDeliveryOrder("DO-001");
    await flushPromises();

    expect(routerPush).toHaveBeenCalledWith({
      path: "/delivery/delivery-order-detail",
      query: expect.objectContaining({
        deliveryNo: "DO-001",
        deliveryPage: "1",
        deliverySize: "20"
      })
    });
  });

});


