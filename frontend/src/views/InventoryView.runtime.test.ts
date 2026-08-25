// @vitest-environment jsdom

import { defineComponent } from "vue";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { shallowMount } from "@vue/test-utils";
import InventoryView from "./InventoryView.vue";

const { fetchInventoryWorkbench, fetchInventoryInboundsPage, fetchInventoryQualityChecksPage, fetchInventoryPendingTasksPage, mockedRoute, routerReplace } = vi.hoisted(() => ({
  fetchInventoryWorkbench: vi.fn(),
  fetchInventoryInboundsPage: vi.fn(),
  fetchInventoryQualityChecksPage: vi.fn(),
  fetchInventoryPendingTasksPage: vi.fn(),
  routerReplace: vi.fn(),
  mockedRoute: {
    path: "/inventory/overview",
    query: {
      taskNo: "PT-002",
      orderNo: "SO-002"
    } as Record<string, string>
  }
}));

vi.mock("../api/client", () => ({
  fetchInventoryWorkbench,
  fetchInventoryInboundsPage,
  fetchInventoryQualityChecksPage,
  fetchInventoryPendingTasksPage,
  createQualityInspection: vi.fn(),
  createInboundFromQualityInspection: vi.fn(),
  exportGreigeInventoryWorkbook: vi.fn()
}));

vi.mock("../stores/auth", () => ({
  useAuthStore: () => ({
    isSuperAdmin: true,
    permissions: ["inventory:route", "inventory:inbound"],
    user: {
      warehouseCodes: ["WH-FG"]
    }
  })
}));

vi.mock("vue-router", () => ({
  useRoute: () => mockedRoute,
  useRouter: () => ({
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

const ElPaginationStub = defineComponent({
  template: "<div><slot /></div>"
});

const flushPromises = () => new Promise((resolve) => setTimeout(resolve, 0));

describe("InventoryView runtime route focus", () => {
  beforeEach(() => {
    vi.clearAllMocks();
    mockedRoute.path = "/inventory/pending-tasks";
    mockedRoute.query.taskNo = "PT-002";
    mockedRoute.query.orderNo = "SO-002";
    fetchInventoryWorkbench.mockResolvedValue({
      summary: {
        pendingTasks: 2,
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
          plannedInputQty: "100.00",
          reportedOutputQty: "90.00",
          status: "IN_PROGRESS"
        },
        {
          taskNo: "PT-002",
          salesOrderNo: "SO-002",
          itemCode: "FAB-002",
          merchandiser: "李四",
          plannedInputQty: "80.00",
          reportedOutputQty: "60.00",
          status: "IN_PROGRESS"
        }
      ],
      pendingQualityChecks: [],
      inbounds: []
    });
    fetchInventoryInboundsPage.mockResolvedValue({
      items: [],
      page: 1,
      size: 20,
      total: 0,
      totalPages: 0
    });
    fetchInventoryQualityChecksPage.mockResolvedValue({
      items: [],
      page: 1,
      size: 20,
      total: 0,
      totalPages: 0
    });
    fetchInventoryPendingTasksPage.mockResolvedValue({
      items: [
        {
          taskNo: "PT-001",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001",
          merchandiser: "张三",
          plannedInputQty: "100.00",
          reportedOutputQty: "90.00",
          status: "IN_PROGRESS"
        },
        {
          taskNo: "PT-002",
          salesOrderNo: "SO-002",
          itemCode: "FAB-002",
          merchandiser: "李四",
          plannedInputQty: "80.00",
          reportedOutputQty: "60.00",
          status: "IN_PROGRESS"
        }
      ],
      page: 1,
      size: 20,
      total: 2,
      totalPages: 1
    });
  });

  it("应根据路由 taskNo 聚焦对应待收货任务", async () => {
    mockedRoute.path = "/inventory/create-quality-check";
    const wrapper = shallowMount(InventoryView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("当前任务：PT-002");
    expect(wrapper.text()).toContain("物料：FAB-002");
  });

  it("总览子页不应继续渲染待收货任务和正式入库主区块", async () => {
    mockedRoute.path = "/inventory/overview";

    const wrapper = shallowMount(InventoryView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("仓库总览");
    expect(wrapper.text()).not.toContain("PT-001");
    expect(wrapper.text()).not.toContain("PT-002");
    expect(wrapper.text()).not.toContain("FAB-002");
  });

  it("缺少 taskNo 时应根据路由 orderNo 聚焦对应待收货任务", async () => {
    mockedRoute.query.taskNo = "";
    mockedRoute.query.orderNo = "SO-002";
    mockedRoute.path = "/inventory/create-quality-check";

    const wrapper = shallowMount(InventoryView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("当前任务：PT-002");
    expect(wrapper.text()).toContain("物料：FAB-002");
  });

  it("带 orderNo 进入时应提示当前聚焦订单", async () => {
    mockedRoute.query.taskNo = "";
    mockedRoute.query.orderNo = "SO-002";
    mockedRoute.path = "/inventory/pending-tasks";

    const wrapper = shallowMount(InventoryView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("当前聚焦订单：SO-002");
    expect(wrapper.text()).toContain("聚焦任务数：1");
    expect(wrapper.text()).toContain("聚焦订单累计产出：60.00");
  });

  it("应独立读取正式入库记录分页数据", async () => {
    mockedRoute.query.taskNo = "";
    mockedRoute.query.orderNo = "";
    mockedRoute.path = "/inventory/inbounds";
    fetchInventoryInboundsPage.mockResolvedValueOnce({
      items: [
        {
          inboundNo: "IN-001",
          qualityInspectionNo: "QC-001",
          taskNo: "PT-001",
          batchNo: "BATCH-001",
          warehouseCode: "WH-FG",
          itemCode: "FAB-001",
          receivedQty: "60.00",
          passedQty: "55.00",
          failedQty: "5.00",
          availableQty: "55.00",
          inboundDate: "2026-06-21"
        }
      ],
      page: 1,
      size: 20,
      total: 1,
      totalPages: 1
    });

    const wrapper = shallowMount(InventoryView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(fetchInventoryInboundsPage).toHaveBeenCalledWith({
      page: 1,
      size: 20
    });
    expect(wrapper.text()).toContain("IN-001");
    expect(wrapper.text()).toContain("BATCH-001");
  });

  it("应独立读取待入库质检记录分页数据", async () => {
    mockedRoute.query.taskNo = "";
    mockedRoute.query.orderNo = "";
    mockedRoute.path = "/inventory/pending-quality-checks";
    fetchInventoryQualityChecksPage.mockResolvedValueOnce({
      items: [
        {
          inspectionNo: "QC-001",
          taskNo: "PT-001",
          warehouseCode: "WH-FG",
          itemCode: "FAB-001",
          receivedQty: "60.00",
          passedQty: "55.00",
          failedQty: "5.00",
          inspectedBy: "仓管甲",
          inspectionDate: "2026-06-21"
        }
      ],
      page: 1,
      size: 20,
      total: 1,
      totalPages: 1
    });

    const wrapper = shallowMount(InventoryView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(fetchInventoryQualityChecksPage).toHaveBeenCalledWith({
      page: 1,
      size: 20
    });
    expect(wrapper.text()).toContain("QC-001");
    expect(wrapper.text()).toContain("仓管甲");
  });

  it("应独立读取待收货生产任务分页数据", async () => {
    mockedRoute.query.taskNo = "";
    mockedRoute.query.orderNo = "";
    mockedRoute.path = "/inventory/pending-tasks";

    const wrapper = shallowMount(InventoryView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(fetchInventoryPendingTasksPage).toHaveBeenCalledWith({
      page: 1,
      size: 20
    });
    expect(wrapper.text()).toContain("PT-001");
    expect(wrapper.text()).toContain("PT-002");
  });

  it("切换待收货任务时应把 taskNo 和 orderNo 回写到 URL query", async () => {
    const wrapper = shallowMount(InventoryView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as { selectTask: (taskNo: string) => void };
    vm.selectTask("PT-001");
    await flushPromises();

    expect(routerReplace).toHaveBeenCalledWith({
      query: expect.objectContaining({
        taskNo: "PT-001",
        orderNo: "SO-001"
      })
    });
  });

  it("应根据 inspectionNo query 恢复当前质检记录", async () => {
    mockedRoute.query.taskNo = "";
    mockedRoute.query.orderNo = "";
    mockedRoute.query.inspectionNo = "QC-001";
    mockedRoute.path = "/inventory/pending-quality-checks";
    fetchInventoryQualityChecksPage.mockResolvedValueOnce({
      items: [
        {
          inspectionNo: "QC-001",
          taskNo: "PT-001",
          warehouseCode: "WH-FG",
          itemCode: "FAB-001",
          receivedQty: "60.00",
          passedQty: "55.00",
          failedQty: "5.00",
          inspectedBy: "仓管甲",
          inspectionDate: "2026-06-21"
        }
      ],
      page: 1,
      size: 20,
      total: 1,
      totalPages: 1
    });

    const wrapper = shallowMount(InventoryView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-input": ElInputStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      inboundForm: { inspectionNo: string };
    };
    expect(vm.inboundForm.inspectionNo).toBe("QC-001");
    expect(wrapper.text()).toContain("QC-001");
  });
});
