// @vitest-environment jsdom

import { defineComponent } from "vue";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { shallowMount } from "@vue/test-utils";
import ProductionBoardView from "./ProductionBoardView.vue";

const { fetchProductionWorkbench, fetchProductionTasksPage, fetchProductionTaskProcessStages, routerPush, routerReplace, mockedRoute } = vi.hoisted(() => ({
  fetchProductionWorkbench: vi.fn(),
  fetchProductionTasksPage: vi.fn(),
  fetchProductionTaskProcessStages: vi.fn(),
  routerPush: vi.fn(),
  routerReplace: vi.fn(),
  mockedRoute: {
    path: "/production/overview",
    query: {
      taskNo: "PT-001",
      orderNo: "SO-001",
      source: ""
    } as Record<string, string>
  }
}));

vi.mock("../api/client", () => ({
  createProcessRework: vi.fn(),
  createProcessReport: vi.fn(),
  exportDyeingProcessWorkbook: vi.fn(),
  exportDyeingProcessTrackingWorkbook: vi.fn(),
  exportDyeingReturnReconciliationWorkbook: vi.fn(),
  exportDyeingShipmentWorkbook: vi.fn(),
  fetchDyeingProcessPrintHtml: vi.fn(),
  fetchDyeingProcessTrackingPrintHtml: vi.fn(),
  fetchDyeingReturnReconciliationPrintHtml: vi.fn(),
  fetchDyeingShipmentPrintHtml: vi.fn(),
  fetchProductionTasksPage,
  fetchProductionTaskProcessStages,
  fetchProductionWorkbench,
  returnProcessRework: vi.fn(),
  updateProcessReportReconciliationStatus: vi.fn()
}));

vi.mock("../stores/auth", () => ({
  useAuthStore: () => ({
    isSuperAdmin: true,
    permissions: ["finance:route"]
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
  template: "<button @click=\"$emit('click', $event)\"><slot /></button>"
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

const ElSelectStub = defineComponent({
  template: "<div><slot /></div>"
});

const ElOptionStub = defineComponent({
  template: "<option />"
});

const ElCheckboxStub = defineComponent({
  props: ["modelValue", "disabled"],
  emits: ["change"],
  template: "<input type=\"checkbox\" :checked=\"modelValue\" :disabled=\"disabled\" @change=\"$emit('change', $event.target.checked)\" />"
});

const ElDialogStub = defineComponent({
  props: ["modelValue"],
  template: "<div v-if=\"modelValue\"><slot /><slot name=\"footer\" /></div>"
});

const ElPaginationStub = defineComponent({
  template: "<div><slot /></div>"
});

const flushPromises = () => new Promise((resolve) => setTimeout(resolve, 0));

describe("ProductionBoardView runtime finance route", () => {
  beforeEach(() => {
    vi.clearAllMocks();
    mockedRoute.path = "/production/tasks";
    mockedRoute.query.taskNo = "PT-001";
    mockedRoute.query.orderNo = "SO-001";
    mockedRoute.query.source = "";
    fetchProductionWorkbench.mockResolvedValue({
      summary: {
        activeTasks: 1,
        plannedInputQty: "100.00",
        reportedInputQty: "60.00",
        reportedOutputQty: "55.00",
        totalProcessingFee: "88.00"
      },
      tasks: [
        {
          taskNo: "PT-001",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001",
          merchandiser: "张三",
          plannedInputQty: "100.00",
          totalInputQty: "60.00",
          totalOutputQty: "55.00",
          totalProcessingFee: "88.00",
          status: "IN_PROGRESS",
          processReports: [
            {
              reportNo: "PR-001",
              processType: "DYEING",
              finishingSubProcess: "",
              outsourceFactory: "染厂A",
              batchNo: "BATCH-001",
              inputQty: "60.00",
              outputQty: "55.00",
              reconcilableOutputQty: "55.00",
              totalReworkQty: "5.00",
              pendingReworkQty: "0.00",
              processingFee: "88.00",
              note: "已回厂待核销",
              reportedAt: "2026-06-19T10:00:00",
              reconciliationStatus: "PENDING_RECONCILIATION_AFTER_REWORK",
              processReworks: [
                {
                  reworkNo: "RW-001",
                  reworkQty: "5.00",
                  note: "色差返工",
                  status: "RETURNED",
                  settlementStatus: "PENDING",
                  initiatedAt: "2026-06-19T09:00:00",
                  returnedAt: "2026-06-10T11:00:00"
                }
              ]
            }
          ]
        }
      ]
    });
    fetchProductionTasksPage.mockResolvedValue({
      items: [
        {
          taskNo: "PT-001",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001",
          merchandiser: "张三",
          plannedInputQty: "100.00",
          totalInputQty: "60.00",
          totalOutputQty: "55.00",
          totalProcessingFee: "88.00",
          status: "IN_PROGRESS",
          processReports: []
        }
      ],
      page: 1,
      size: 20,
      total: 1,
      totalPages: 1
    });
    fetchProductionTaskProcessStages.mockResolvedValue({
      taskNo: "PT-001",
      salesOrderNo: "SO-001",
      itemCode: "FAB-001",
      stages: []
    });
  });

  it("应从已回厂返工记录下钻到财务待核销页并带上返工单号和缸号", async () => {
    mockedRoute.path = "/production/process-history";
    const wrapper = shallowMount(ProductionBoardView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-input": ElInputStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-checkbox": ElCheckboxStub,
          "el-dialog": ElDialogStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("当前查看 PT-001 的工序上报记录。");

    const financeButtons = wrapper
      .findAll("button")
      .filter((button) => button.text().includes("去财务核销"));

    expect(financeButtons).toHaveLength(1);

    await financeButtons[0].trigger("click");

    expect(routerPush).toHaveBeenCalledWith({
      path: "/finance/pending-rework-candidates",
      query: {
        focus: "pending-rework",
        source: "production",
        orderNo: "SO-001",
        taskNo: "PT-001",
        reworkNo: "RW-001",
        batchNo: "BATCH-001",
        processType: "DYEING",
        factory: "染厂A",
        dateStart: "2026-06-10",
        dateEnd: "2026-06-10"
      }
    });
  });

  it("总览子页不应继续渲染生产任务和工序历史主区块", async () => {
    mockedRoute.path = "/production/overview";

    const wrapper = shallowMount(ProductionBoardView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-input": ElInputStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-checkbox": ElCheckboxStub,
          "el-dialog": ElDialogStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("生产总览");
    expect(wrapper.text()).not.toContain("PT-001");
    expect(wrapper.text()).not.toContain("FAB-001");
    expect(wrapper.text()).not.toContain("RW-001");
  });

  it("应根据路由 taskNo 聚焦对应生产任务", async () => {
    mockedRoute.path = "/production/create-process-report";
    const wrapper = shallowMount(ProductionBoardView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-input": ElInputStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-checkbox": ElCheckboxStub,
          "el-dialog": ElDialogStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("当前任务：PT-001");
  });

  it("缺少 taskNo 时应根据路由 orderNo 聚焦对应生产任务", async () => {
    mockedRoute.query.taskNo = "";
    mockedRoute.query.orderNo = "SO-001";
    mockedRoute.path = "/production/create-process-report";

    const wrapper = shallowMount(ProductionBoardView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-input": ElInputStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-checkbox": ElCheckboxStub,
          "el-dialog": ElDialogStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("当前任务：PT-001");
  });

  it("带 orderNo 进入时应提示当前聚焦订单", async () => {
    mockedRoute.query.taskNo = "";
    mockedRoute.query.orderNo = "SO-001";
    mockedRoute.path = "/production/tasks";

    const wrapper = shallowMount(ProductionBoardView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-input": ElInputStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-checkbox": ElCheckboxStub,
          "el-dialog": ElDialogStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("当前聚焦订单：SO-001");
    expect(wrapper.text()).toContain("聚焦任务数：1");
    expect(wrapper.text()).toContain("聚焦订单累计产出：55.00");
  });

  it("应展示来自财务返工核销的回跳提示", async () => {
    mockedRoute.query.taskNo = "PT-001";
    mockedRoute.query.orderNo = "SO-001";
    mockedRoute.query.source = "finance-rework";
    mockedRoute.path = "/production/tasks";

    const wrapper = shallowMount(ProductionBoardView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-input": ElInputStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-checkbox": ElCheckboxStub,
          "el-dialog": ElDialogStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("来自财务返工核销");
  });

  it("应独立读取生产任务分页数据", async () => {
    const wrapper = shallowMount(ProductionBoardView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-input": ElInputStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-checkbox": ElCheckboxStub,
          "el-dialog": ElDialogStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(fetchProductionTasksPage).toHaveBeenCalledWith({
      page: 1,
      size: 20
    });
    expect(wrapper.text()).toContain("PT-001");
    expect(wrapper.text()).toContain("FAB-001");
  });

  it("应展示来自财务返工核销的释放结果提示", async () => {
    mockedRoute.query.taskNo = "PT-001";
    mockedRoute.query.orderNo = "SO-001";
    mockedRoute.query.source = "finance-rework";
    mockedRoute.query.batchNo = "BATCH-001";
    mockedRoute.query.releasedState = "PENDING";
    mockedRoute.query.releasedAvailableQty = "118.00";
    mockedRoute.query.releasedPendingReworkNo = "RW-002";

    const wrapper = shallowMount(ProductionBoardView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-input": ElInputStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-checkbox": ElCheckboxStub,
          "el-dialog": ElDialogStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("BATCH-001 仍存在返工占用");
    expect(wrapper.text()).toContain("待复核返工 RW-002");
    expect(wrapper.text()).toContain("当前可发数量 118.00");
  });

  it("返工已核销时应在返工历史中显示已核销状态", async () => {
    mockedRoute.path = "/production/process-history";
    fetchProductionWorkbench.mockResolvedValueOnce({
      summary: {
        activeTasks: 1,
        plannedInputQty: "100.00",
        reportedInputQty: "60.00",
        reportedOutputQty: "55.00",
        totalProcessingFee: "88.00"
      },
      tasks: [
        {
          taskNo: "PT-001",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001",
          merchandiser: "张三",
          plannedInputQty: "100.00",
          totalInputQty: "60.00",
          totalOutputQty: "55.00",
          totalProcessingFee: "88.00",
          status: "IN_PROGRESS",
          processReports: [
            {
              reportNo: "PR-001",
              processType: "DYEING",
              finishingSubProcess: "",
              outsourceFactory: "染厂A",
              batchNo: "BATCH-001",
              inputQty: "60.00",
              outputQty: "55.00",
              reconcilableOutputQty: "55.00",
              totalReworkQty: "5.00",
              pendingReworkQty: "0.00",
              processingFee: "88.00",
              note: "已回厂待核销",
              reportedAt: "2026-06-19T10:00:00",
              reconciliationStatus: "RECONCILED",
              processReworks: [
                {
                  reworkNo: "RW-001",
                  reworkQty: "5.00",
                  note: "色差返工",
                  status: "RETURNED",
                  settlementStatus: "SETTLED",
                  initiatedAt: "2026-06-19T09:00:00",
                  returnedAt: "2026-06-10T11:00:00"
                }
              ]
            }
          ]
        }
      ]
    });

    const wrapper = shallowMount(ProductionBoardView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-input": ElInputStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-checkbox": ElCheckboxStub,
          "el-dialog": ElDialogStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("RW-001 / 已回厂 / 5.00");
    expect(wrapper.text()).toContain("已核销");
  });

  it("应展示返工状态摘要", async () => {
    mockedRoute.path = "/production/process-history";
    fetchProductionWorkbench.mockResolvedValueOnce({
      summary: {
        activeTasks: 1,
        plannedInputQty: "100.00",
        reportedInputQty: "60.00",
        reportedOutputQty: "55.00",
        totalProcessingFee: "88.00"
      },
      tasks: [
        {
          taskNo: "PT-001",
          salesOrderNo: "SO-001",
          itemCode: "FAB-001",
          merchandiser: "张三",
          plannedInputQty: "100.00",
          totalInputQty: "60.00",
          totalOutputQty: "55.00",
          totalProcessingFee: "88.00",
          status: "IN_PROGRESS",
          processReports: [
            {
              reportNo: "PR-001",
              processType: "DYEING",
              finishingSubProcess: "",
              outsourceFactory: "染厂A",
              batchNo: "BATCH-001",
              inputQty: "60.00",
              outputQty: "55.00",
              reconcilableOutputQty: "55.00",
              totalReworkQty: "5.00",
              pendingReworkQty: "0.00",
              processingFee: "88.00",
              note: "返工状态汇总",
              reportedAt: "2026-06-19T10:00:00",
              reconciliationStatus: "PENDING_RECONCILIATION_AFTER_REWORK",
              processReworks: [
                {
                  reworkNo: "RW-001",
                  reworkQty: "5.00",
                  note: "色差返工",
                  status: "RETURNED",
                  settlementStatus: "PENDING",
                  initiatedAt: "2026-06-19T09:00:00",
                  returnedAt: "2026-06-10T11:00:00"
                },
                {
                  reworkNo: "RW-002",
                  reworkQty: "3.00",
                  note: "二次返工",
                  status: "RETURNED",
                  settlementStatus: "SETTLED",
                  initiatedAt: "2026-06-18T09:00:00",
                  returnedAt: "2026-06-09T11:00:00"
                },
                {
                  reworkNo: "RW-003",
                  reworkQty: "2.00",
                  note: "进行中返工",
                  status: "IN_PROGRESS",
                  settlementStatus: "PENDING",
                  initiatedAt: "2026-06-20T09:00:00",
                  returnedAt: null
                }
              ]
            }
          ]
        }
      ]
    });

    const wrapper = shallowMount(ProductionBoardView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-input": ElInputStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-checkbox": ElCheckboxStub,
          "el-dialog": ElDialogStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.text()).toContain("返工状态摘要");
    expect(wrapper.text()).toContain("返工中 1");
    expect(wrapper.text()).toContain("待核销 1");
    expect(wrapper.text()).toContain("已核销 1");
  });

  it("应高亮来自财务返工核销的目标缸号工序记录", async () => {
    mockedRoute.query.taskNo = "PT-001";
    mockedRoute.query.orderNo = "SO-001";
    mockedRoute.query.source = "finance-rework";
    mockedRoute.query.batchNo = "BATCH-001";
    mockedRoute.query.releasedState = "RELEASED";
    mockedRoute.query.releasedAvailableQty = "126.00";
    mockedRoute.query.releasedPendingReworkNo = "";
    mockedRoute.path = "/production/process-history";

    const wrapper = shallowMount(ProductionBoardView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-input": ElInputStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-checkbox": ElCheckboxStub,
          "el-dialog": ElDialogStub,
          "el-pagination": ElPaginationStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    expect(wrapper.html()).toContain("is-finance-release-target");
    expect(wrapper.text()).toContain("BATCH-001");
    expect(wrapper.text()).toContain("已释放");
    expect(wrapper.html()).toContain("finance-release-pill--released");
  });

  it("切换生产任务时应把 taskNo 和 orderNo 回写到 URL query", async () => {
    const wrapper = shallowMount(ProductionBoardView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-input": ElInputStub,
          "el-select": ElSelectStub,
          "el-option": ElOptionStub,
          "el-checkbox": ElCheckboxStub,
          "el-dialog": ElDialogStub,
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
});
