// @vitest-environment jsdom

import { defineComponent } from "vue";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { shallowMount } from "@vue/test-utils";
import SalesOrdersView from "./SalesOrdersView.vue";

const {
  fetchSalesWorkbench,
  fetchSalesOrdersPage,
  routerPush,
  routerReplace,
  mockedRoute,
  authState
} = vi.hoisted(() => ({
  fetchSalesWorkbench: vi.fn(),
  fetchSalesOrdersPage: vi.fn(),
  routerPush: vi.fn(),
  routerReplace: vi.fn(),
  mockedRoute: {
    path: "/sales/overview",
    query: {
      page: "2",
      size: "10",
      orderNo: "SO-002"
    } as Record<string, string>
  },
  authState: {
    isSuperAdmin: false,
    permissions: ["sales-order:route", "production-assignment:route"] as string[],
    displayName: "业务员甲"
  }
}));

vi.mock("../api/client", () => ({
  fetchSalesWorkbench,
  fetchSalesOrdersPage,
  exportSalesWorkbenchWorkbook: vi.fn(),
  createSalesOrder: vi.fn(),
  importSalesOrders: vi.fn()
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

const ElPaginationStub = defineComponent({
  template: "<div><slot /></div>"
});

const ElFormStub = defineComponent({
  template: "<form><slot /></form>"
});

const ElFormItemStub = defineComponent({
  template: "<div><slot /></div>"
});

const ElInputStub = defineComponent({
  props: ["modelValue", "placeholder"],
  template: "<input :value=\"modelValue\" :placeholder=\"placeholder\" />"
});

const flushPromises = () => new Promise((resolve) => setTimeout(resolve, 0));

describe("SalesOrdersView runtime behavior", () => {
  beforeEach(() => {
    vi.clearAllMocks();
    mockedRoute.path = "/sales/orders";
    mockedRoute.query = {
      page: "2",
      size: "10",
      orderNo: "SO-002"
    };
    authState.permissions = ["sales-order:route", "production-assignment:route"];
    fetchSalesWorkbench.mockResolvedValue({
      summary: {
        totalOrders: 2,
        confirmedOrders: 1,
        pendingConfirmationOrders: 1,
        totalShortageQty: "20.00"
      },
      orders: [
        {
          orderNo: "SO-001",
          orderDate: "2026-06-20",
          customerCode: "CUS-001",
          salesperson: "业务员甲",
          deliveryDueDate: "2026-06-25",
          actualDeliveryDate: null,
          orderWeightKg: "50.00",
          orderAmount: "2000.00",
          remark: "订单一",
          itemSummary: "法兰绒 / 灰",
          lineCount: 1,
          totalOrderedQty: "100.00",
          totalDeliveredQty: "0.00",
          merchandiser: "张三",
          shortageQty: "20.00",
          plannedInputQty: "0.00",
          status: "DRAFT"
        },
        {
          orderNo: "SO-002",
          orderDate: "2026-06-21",
          customerCode: "CUS-002",
          salesperson: "业务员乙",
          deliveryDueDate: "2026-06-26",
          actualDeliveryDate: null,
          orderWeightKg: "80.00",
          orderAmount: "3000.00",
          remark: "订单二",
          itemSummary: "摇粒绒 / 蓝",
          lineCount: 1,
          totalOrderedQty: "120.00",
          totalDeliveredQty: "20.00",
          merchandiser: "李四",
          shortageQty: "0.00",
          plannedInputQty: "0.00",
          status: "CONFIRMED"
        }
      ]
    });
    fetchSalesOrdersPage.mockResolvedValue({
      items: [
        {
          orderNo: "SO-001",
          orderDate: "2026-06-20",
          customerCode: "CUS-001",
          salesperson: "业务员甲",
          deliveryDueDate: "2026-06-25",
          actualDeliveryDate: null,
          orderWeightKg: "50.00",
          orderAmount: "2000.00",
          remark: "订单一",
          itemSummary: "法兰绒 / 灰",
          lineCount: 1,
          totalOrderedQty: "100.00",
          totalDeliveredQty: "0.00",
          merchandiser: "张三",
          shortageQty: "20.00",
          plannedInputQty: "0.00",
          status: "DRAFT"
        },
        {
          orderNo: "SO-002",
          orderDate: "2026-06-21",
          customerCode: "CUS-002",
          salesperson: "业务员乙",
          deliveryDueDate: "2026-06-26",
          actualDeliveryDate: null,
          orderWeightKg: "80.00",
          orderAmount: "3000.00",
          remark: "订单二",
          itemSummary: "摇粒绒 / 蓝",
          lineCount: 1,
          totalOrderedQty: "120.00",
          totalDeliveredQty: "20.00",
          merchandiser: "李四",
          shortageQty: "0.00",
          plannedInputQty: "0.00",
          status: "CONFIRMED"
        }
      ],
      page: 2,
      size: 10,
      total: 12,
      totalPages: 2
    });
  });

  it("应按 query 恢复分页状态并读取分页数据", async () => {
    const wrapper = shallowMount(SalesOrdersView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-pagination": ElPaginationStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-input": ElInputStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(fetchSalesOrdersPage).toHaveBeenCalledWith({
      page: 2,
      size: 10
    });
    expect(wrapper.text()).toContain("SO-001");
    expect(wrapper.text()).toContain("SO-002");
  });

  it("总览子页不应继续渲染订单列表和新建表单", async () => {
    mockedRoute.path = "/sales/overview";

    const wrapper = shallowMount(SalesOrdersView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-pagination": ElPaginationStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-input": ElInputStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("销售总览");
    expect(wrapper.text()).not.toContain("SO-001");
    expect(wrapper.text()).not.toContain("SO-002");
    expect(wrapper.text()).not.toContain("法兰绒 / 灰");
  });

  it("切换订单时应回写 orderNo 到 URL query", async () => {
    const wrapper = shallowMount(SalesOrdersView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-pagination": ElPaginationStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-input": ElInputStub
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

  it("前往任务下达时应携带当前订单号 query", async () => {
    const wrapper = shallowMount(SalesOrdersView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-pagination": ElPaginationStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-input": ElInputStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      selectOrder: (orderNo: string) => void;
      goToTaskIssuance: () => void;
    };
    vm.selectOrder("SO-001");
    await flushPromises();
    vm.goToTaskIssuance();
    await flushPromises();

    expect(routerPush).toHaveBeenCalledWith({
      path: "/task-issuance/order-context",
      query: {
        orderNo: "SO-001"
      }
    });
  });
});
