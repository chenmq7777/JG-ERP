<template>
  <section class="page-stack balanced-workspace">
    <div v-if="loadNotice" class="sales-notice">
      <span class="pill">{{ loadNotice.label }}</span>
      <span class="muted">{{ loadNotice.message }}</span>
    </div>

    <header class="section-header">
      <div>
        <h2>销售订单工作台</h2>
        <p class="muted">围绕接单、订单跟踪和任务下达协同，先把一期销售入口切到真实接口。</p>
      </div>
      <div class="toolbar-actions">
        <el-button :loading="exportingWorkbook" plain @click="exportWorkbook">导出订单总表</el-button>
        <el-button
          v-if="canCreateOrders"
          :loading="submittingImport"
          plain
          @click="openImportDialog"
        >
          Excel导入
        </el-button>
        <el-button :loading="loading" plain @click="loadWorkbench">刷新工作台</el-button>
      </div>
    </header>
    <input
      ref="importInputRef"
      class="hidden-file-input"
      type="file"
      accept=".xlsx"
      @change="handleImportChange"
    />

    <section class="summary-grid">
      <article class="panel summary-card" v-for="card in summaryCards" :key="card.label">
        <div class="label">{{ card.label }}</div>
        <div class="value">{{ card.value }}</div>
        <div class="muted">{{ card.caption }}</div>
      </article>
    </section>

    <section v-if="showOverview" class="panel">
      <header class="section-header">
        <div>
          <h3>销售总览</h3>
          <p class="muted">从二级导航进入订单执行、新建订单或任务下达协同，当前页只保留关键摘要入口。</p>
        </div>
      </header>
      <div class="sales-order-meta">
        <div>订单执行列表：查看订单分页列表与状态</div>
        <div>新建订单：录入客户、日期、明细与导入 Excel</div>
        <div>任务下达协同：查看当前订单是否需要转到任务下达页</div>
      </div>
    </section>

    <section class="sales-layout">
      <div class="page-stack">
        <section v-if="showOrders" class="panel">
          <header class="section-header">
            <div>
              <h3>订单执行列表</h3>
              <p class="muted">按订单查看客户、物料概览、数量、缺口和跟单分配。</p>
            </div>
          </header>
          <div class="table-scroll">
            <table class="table-like">
              <thead>
                <tr>
                  <th>订单号</th>
                  <th>下单日期</th>
                  <th>客户</th>
                  <th>业务员</th>
                  <th>计划交期</th>
                  <th>实际交期</th>
                  <th>物料概览</th>
                  <th>总数量</th>
                  <th>已发数量</th>
                  <th>生产缺口</th>
                  <th>跟单员</th>
                  <th>状态</th>
                </tr>
              </thead>
              <tbody>
                <tr
                  v-for="order in workbench.orders"
                  :key="order.orderNo"
                  :class="{ 'is-selected': selectedOrderNo === order.orderNo }"
                  @click="selectOrder(order.orderNo)"
                >
                  <td>{{ order.orderNo }}</td>
                  <td>{{ formatDisplayValue(order.orderDate) }}</td>
                  <td>{{ order.customerName || order.customerCode }}</td>
                  <td>{{ order.salesperson }}</td>
                  <td>{{ formatDisplayValue(order.deliveryDueDate) }}</td>
                  <td>{{ formatDisplayValue(order.actualDeliveryDate) }}</td>
                  <td>{{ order.itemSummary }}</td>
                  <td>{{ order.totalOrderedQty }}</td>
                  <td>{{ order.totalDeliveredQty }}</td>
                  <td>{{ formatDisplayValue(order.shortageQty) }}</td>
                  <td>{{ formatDisplayValue(order.merchandiser) }}</td>
                  <td><span class="pill">{{ order.status }}</span></td>
                </tr>
                <tr v-if="workbench.orders.length === 0">
                  <td colspan="12" class="empty-cell">当前没有可查看的销售订单</td>
                </tr>
              </tbody>
            </table>
          </div>
          <el-pagination
            class="list-pagination"
            layout="total, sizes, prev, pager, next"
            :total="total"
            :current-page="currentPage"
            :page-size="pageSize"
            :page-sizes="[10, 20, 50]"
            @current-change="handleCurrentPageChange"
            @size-change="handlePageSizeChange"
          />
        </section>
      </div>

      <aside class="page-stack">
        <section v-if="canCreateOrders && showCreate" class="panel">
          <header class="section-header">
            <div>
              <h3>新建订单</h3>
              <p class="muted">录入客户、业务员和订单明细，提交后进入待任务下达状态。也支持直接导入 `客户订单总表.xlsx`。</p>
            </div>
          </header>
          <el-form label-position="top" @submit.prevent>
            <el-form-item label="订单号">
              <el-input v-model="createForm.orderNo" placeholder="保存时自动生成" disabled />
            </el-form-item>
            <el-form-item label="客户" required>
              <el-select
                v-model="createForm.customerCode"
                filterable
                placeholder="选择客户"
                style="width: 100%"
              >
                <el-option
                  v-for="c in customers"
                  :key="c.code"
                  :label="c.name"
                  :value="c.code"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="业务员" required>
              <el-input v-model="createForm.salesperson" placeholder="填写业务员姓名" />
            </el-form-item>
            <el-form-item label="下单日期" required>
              <el-input v-model="createForm.orderDate" placeholder="YYYY-MM-DD" />
            </el-form-item>
            <el-form-item label="计划交期" required>
              <el-input v-model="createForm.deliveryDueDate" placeholder="YYYY-MM-DD" />
            </el-form-item>
            <el-form-item label="订单重量(kg)">
              <el-input v-model="createForm.orderWeightKg" placeholder="例如 320.50" />
            </el-form-item>
            <el-form-item label="订单金额">
              <el-input v-model="createForm.orderAmount" placeholder="例如 5800.00" />
            </el-form-item>
            <el-form-item label="订单备注">
              <el-input
                v-model="createForm.remark"
                type="textarea"
                :rows="3"
                placeholder="例如 先出黑色，整单齐色后发货"
              />
            </el-form-item>

            <div class="sales-line-head">
              <h4>订单明细</h4>
              <el-button text @click="addItem">新增一款</el-button>
            </div>

            <div class="page-stack sales-line-list">
              <div
                v-for="(item, itemIndex) in createForm.items"
                :key="`item-${itemIndex}`"
                class="sales-item-block"
              >
                <div class="sales-item-head">
                  <span>款式 {{ itemIndex + 1 }}</span>
                  <el-button text @click="addColor(itemIndex)">新增颜色</el-button>
                  <el-button text :disabled="createForm.items.length === 1" @click="removeItem(itemIndex)">
                    删除款式
                  </el-button>
                </div>
                <div class="sales-item-fields">
                  <el-input v-model="item.styleNo" placeholder="款式号" />
                  <el-input v-model="item.fabricType" placeholder="布种" />
                  <el-input v-model="item.yarnSpec" placeholder="纱支规格" />
                  <el-input v-model="item.process" placeholder="工艺" />
                  <el-input v-model="item.productName" placeholder="品名" />
                </div>
                <div
                  v-for="(color, colorIndex) in item.colors"
                  :key="`color-${colorIndex}`"
                  class="sales-color-row"
                >
                  <el-input v-model="color.itemCode" placeholder="物料编码(SKU)" />
                  <el-input v-model="color.colorName" placeholder="颜色" />
                  <el-input v-model="color.colorCode" placeholder="色号" />
                  <el-input v-model="color.orderedQty" placeholder="下单数量" />
                  <el-input v-model="color.unitPrice" placeholder="单价" />
                  <el-button text :disabled="item.colors.length === 1" @click="removeColor(itemIndex, colorIndex)">
                    删除
                  </el-button>
                </div>
              </div>
            </div>

            <p v-if="createError" class="sales-error">{{ createError }}</p>
            <el-button type="primary" :loading="submittingCreate" @click="submitCreateOrder">
              创建订单
            </el-button>
          </el-form>
        </section>

        <section v-if="showTaskCollaboration" class="panel">
          <header class="section-header">
            <div>
              <h3>任务下达协同</h3>
              <p class="muted">
                {{ selectedPendingAssignmentOrder ? `当前订单 ${selectedPendingAssignmentOrder.orderNo} 待老板正式下达生产任务。` : "选择待任务下达订单后查看协同说明。" }}
              </p>
            </div>
          </header>

          <div v-if="selectedOrder" class="sales-order-meta">
            <div>选中订单：{{ selectedOrder.orderNo }}</div>
            <div>下单日期：{{ formatDisplayValue(selectedOrder.orderDate) }}</div>
            <div>客户：{{ selectedOrder.customerName || selectedOrder.customerCode }}</div>
            <div>总数量：{{ selectedOrder.totalOrderedQty }}</div>
            <div>计划交期：{{ formatDisplayValue(selectedOrder.deliveryDueDate) }}</div>
            <div>实际交期：{{ formatDisplayValue(selectedOrder.actualDeliveryDate) }}</div>
            <div>订单重量(kg)：{{ formatDisplayValue(selectedOrder.orderWeightKg) }}</div>
            <div>订单金额：{{ formatDisplayValue(selectedOrder.orderAmount) }}</div>
            <div>订单备注：{{ formatDisplayValue(selectedOrder.remark) }}</div>
            <div>当前状态：{{ selectedOrder.status }}</div>
          </div>

          <p v-if="selectedOrder && !selectedPendingAssignmentOrder" class="muted">
            当前选中订单已进入后续生产或发货阶段，无需再次在销售页处理任务下达。
          </p>
          <p v-else class="muted">
            销售页只负责接单与订单跟踪；理单完成后，老板请在任务下达工作台填写损耗率、加工指示单、投胚明细并指定跟单员。
          </p>
          <el-button
            v-if="canOpenTaskIssuance"
            type="primary"
            plain
            :disabled="!selectedPendingAssignmentOrder"
            @click="goToTaskIssuance"
          >
            前往任务下达工作台
          </el-button>
        </section>
      </aside>
    </section>
  </section>
</template>

<script setup lang="ts">
import { ElMessage } from "element-plus";
import { computed, onMounted, reactive, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import {
  createSalesOrder,
  exportSalesWorkbenchWorkbook,
  fetchCustomers,
  fetchSalesOrdersPage,
  fetchSalesWorkbench,
  importSalesOrders,
  type Customer,
  type SalesWorkbenchData,
  type SalesWorkbenchOrder
} from "../api/client";
import { useAuthStore } from "../stores/auth";
import {
  buildSalesOrderSubmission,
  type SalesOrderFormState
} from "./salesForms";

const authStore = useAuthStore();
const route = useRoute();
const router = useRouter();
const activeChildPath = computed(() => route.path);

const emptyWorkbench: SalesWorkbenchData = {
  summary: {
    totalOrders: 0,
    confirmedOrders: 0,
    pendingConfirmationOrders: 0,
    totalShortageQty: "0.00"
  },
  orders: []
};

const workbench = ref<SalesWorkbenchData>(emptyWorkbench);
const loading = ref(false);
const loadState = ref<"idle" | "live" | "error">("idle");
const selectedOrderNo = ref("");
const currentPage = ref(1);
const pageSize = ref(20);
const total = ref(0);
const createError = ref("");
const exportingWorkbook = ref(false);
const submittingCreate = ref(false);
const submittingImport = ref(false);
const importInputRef = ref<HTMLInputElement | null>(null);

const customers = ref<Customer[]>([]);

const createForm = reactive<SalesOrderFormState>({
  orderNo: "",
  orderDate: "",
  customerCode: "",
  salesperson: authStore.displayName,
  deliveryDueDate: "",
  orderWeightKg: "",
  orderAmount: "",
  remark: "",
  items: [
    {
      styleNo: "",
      fabricType: "",
      yarnSpec: "",
      process: "",
      productName: "",
      colors: [
        {
          itemCode: "",
          colorName: "",
          colorCode: "",
          orderedQty: "",
          unitPrice: ""
        }
      ]
    }
  ]
});

const canCreateOrders = computed(
  () => authStore.isSuperAdmin || authStore.permissions.includes("sales-order:create")
);
const canOpenTaskIssuance = computed(
  () => authStore.isSuperAdmin || authStore.permissions.includes("production-assignment:route")
);

const loadNotice = computed(() => {
  if (loading.value) {
    return { label: "工作台加载中", message: "正在同步销售订单与任务下达衔接结果。" };
  }

  if (loadState.value === "error") {
    return {
      label: "后端暂不可用",
      message: "销售工作台未能读取接口数据，当前保留空列表和录单入口。"
    };
  }

  return null;
});

const summaryCards = computed(() => [
  {
    label: "订单总数",
    value: String(workbench.value.summary.totalOrders),
    caption: "当前账号可查看的销售订单数量"
  },
  {
    label: "已确认订单",
    value: String(workbench.value.summary.confirmedOrders),
    caption: "已完成任务下达并进入生产执行阶段的订单"
  },
  {
    label: "待任务下达",
    value: String(workbench.value.summary.pendingConfirmationOrders),
    caption: "还未完成核损耗与正式指定跟单员的订单"
  },
  {
    label: "生产缺口",
    value: workbench.value.summary.totalShortageQty,
    caption: "当前订单累计形成的实际需生产数量"
  }
]);

const selectedOrder = computed<SalesWorkbenchOrder | null>(
  () => workbench.value.orders.find((order) => order.orderNo === selectedOrderNo.value) ?? null
);

const selectedPendingAssignmentOrder = computed<SalesWorkbenchOrder | null>(
  () =>
    selectedOrder.value?.status === "DRAFT" || selectedOrder.value?.status === "PLANNED"
      ? selectedOrder.value
      : null
);

const showOverview = computed(() => activeChildPath.value === "/sales/overview");
const showOrders = computed(() => activeChildPath.value === "/sales/orders");
const showCreate = computed(() => activeChildPath.value === "/sales/create");
const showTaskCollaboration = computed(() => activeChildPath.value === "/sales/task-collaboration");

function selectOrder(orderNo: string) {
  selectedOrderNo.value = orderNo;
  void router.replace({
    query: {
      ...route.query,
      orderNo
    }
  });
}

function syncSelectedOrder() {
  const routeOrderNo = typeof route.query.orderNo === "string" ? route.query.orderNo : "";
  if (routeOrderNo) {
    const matchedByRoute = workbench.value.orders.find((order) => order.orderNo === routeOrderNo);
    if (matchedByRoute) {
      selectedOrderNo.value = matchedByRoute.orderNo;
      return;
    }
  }
  const matchedOrder = workbench.value.orders.find((order) => order.orderNo === selectedOrderNo.value);
  if (!matchedOrder) {
    selectedOrderNo.value = workbench.value.orders[0]?.orderNo ?? "";
  }
}

function syncPageStateFromRoute() {
  const nextPage = Number(route.query.page ?? 1);
  const nextSize = Number(route.query.size ?? 20);
  currentPage.value = Number.isFinite(nextPage) && nextPage > 0 ? nextPage : 1;
  pageSize.value = Number.isFinite(nextSize) && nextSize > 0 ? nextSize : 20;
}

function updateRoutePageState() {
  void router.replace({
    query: {
      ...route.query,
      page: String(currentPage.value),
      size: String(pageSize.value),
      orderNo: selectedOrderNo.value || undefined
    }
  });
}

function resetCreateForm() {
  createForm.orderNo = "";
  createForm.orderDate = "";
  createForm.customerCode = "";
  createForm.salesperson = authStore.displayName;
  createForm.deliveryDueDate = "";
  createForm.orderWeightKg = "";
  createForm.orderAmount = "";
  createForm.remark = "";
  createForm.items = [
    {
      styleNo: "",
      fabricType: "",
      yarnSpec: "",
      process: "",
      productName: "",
      colors: [
        {
          itemCode: "",
          colorName: "",
          colorCode: "",
          orderedQty: "",
          unitPrice: ""
        }
      ]
    }
  ];
  createError.value = "";
}

function addItem() {
  createForm.items.push({
    styleNo: "",
    fabricType: "",
    yarnSpec: "",
    process: "",
    productName: "",
    colors: [
      {
        itemCode: "",
        colorName: "",
        colorCode: "",
        orderedQty: "",
        unitPrice: ""
      }
    ]
  });
}

function removeItem(index: number) {
  createForm.items.splice(index, 1);
}

function addColor(itemIndex: number) {
  createForm.items[itemIndex].colors.push({
    itemCode: "",
    colorName: "",
    colorCode: "",
    orderedQty: "",
    unitPrice: ""
  });
}

function removeColor(itemIndex: number, colorIndex: number) {
  createForm.items[itemIndex].colors.splice(colorIndex, 1);
}

function openImportDialog() {
  importInputRef.value?.click();
}

function goToTaskIssuance() {
  void router.push({
    path: "/task-issuance/order-context",
    query: {
      orderNo: selectedPendingAssignmentOrder.value?.orderNo ?? undefined
    }
  });
}

async function exportWorkbook() {
  exportingWorkbook.value = true;
  try {
    const workbook = await exportSalesWorkbenchWorkbook();
    downloadWorkbook(workbook.fileName, workbook.blob);
    ElMessage.success(`已导出 ${workbook.fileName}`);
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    exportingWorkbook.value = false;
  }
}

async function loadWorkbench(options: { syncFromRoute?: boolean } = {}) {
  loading.value = true;
  try {
    if (options.syncFromRoute !== false) {
      syncPageStateFromRoute();
    }
    const [summaryData, pageData] = await Promise.all([
      fetchSalesWorkbench(),
      fetchSalesOrdersPage({
        page: currentPage.value,
        size: pageSize.value
      })
    ]);
    workbench.value = {
      ...summaryData,
      orders: pageData.items
    };
    total.value = pageData.total;
    loadState.value = "live";
    syncSelectedOrder();
    updateRoutePageState();
  } catch {
    workbench.value = emptyWorkbench;
    loadState.value = "error";
    selectedOrderNo.value = "";
    total.value = 0;
  } finally {
    loading.value = false;
  }
}

function handleCurrentPageChange(page: number) {
  currentPage.value = page;
  updateRoutePageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handlePageSizeChange(size: number) {
  pageSize.value = size;
  currentPage.value = 1;
  updateRoutePageState();
  void loadWorkbench({ syncFromRoute: false });
}

async function submitCreateOrder() {
  createError.value = "";

  let payload;
  try {
    payload = buildSalesOrderSubmission(createForm);
  } catch (error) {
    const message = readError(error);
    createError.value = message;
    ElMessage.error(message);
    return;
  }

  submittingCreate.value = true;
  try {
    await createSalesOrder(payload);
    ElMessage.success("销售订单已创建");
    resetCreateForm();
    await loadWorkbench();
  } catch (error) {
    const message = readError(error);
    createError.value = message;
    ElMessage.error(message);
  } finally {
    submittingCreate.value = false;
  }
}

async function handleImportChange(event: Event) {
  const input = event.target as HTMLInputElement;
  const file = input.files?.[0];
  if (!file) {
    return;
  }

  submittingImport.value = true;
  try {
    const result = await importSalesOrders(file);
    ElMessage.success(`已导入 ${result.importedOrders} 张订单，累计 ${result.importedLines} 行明细`);
    await loadWorkbench();
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    submittingImport.value = false;
    input.value = "";
  }
}

function formatDisplayValue(value: string | null) {
  return value && value.length > 0 ? value : "—";
}

function downloadWorkbook(fileName: string, blob: Blob) {
  const url = window.URL.createObjectURL(blob);
  const anchor = document.createElement("a");
  anchor.href = url;
  anchor.download = fileName;
  document.body.appendChild(anchor);
  anchor.click();
  document.body.removeChild(anchor);
  window.URL.revokeObjectURL(url);
}

function readError(error: unknown) {
  if (typeof error === "object" && error && "response" in error) {
    const response = (error as { response?: { data?: { message?: string } } }).response;
    return response?.data?.message ?? "请求失败";
  }

  if (error instanceof Error) {
    return error.message;
  }

  return "请求失败";
}

async function loadCustomers() {
  try {
    customers.value = await fetchCustomers();
  } catch {
    customers.value = [];
  }
}

onMounted(() => {
  void loadWorkbench();
  void loadCustomers();
});
</script>

<style scoped>
.toolbar-actions {
  display: flex;
  gap: 12px;
}

.hidden-file-input {
  display: none;
}
</style>
