<template>
  <section class="page-stack balanced-workspace">
    <div v-if="loadNotice" class="inventory-notice">
      <span class="pill">{{ loadNotice.label }}</span>
      <span class="muted">{{ loadNotice.message }}</span>
    </div>

    <header class="section-header">
      <div>
        <h2>仓库与质检工作台</h2>
        <p class="muted">先登记质检，再按缸号正式入库，让仓库环节从一步提交切到两段流转。</p>
      </div>
      <div class="inventory-header-actions">
        <el-button :loading="exportingGreigeInventory" plain @click="submitGreigeInventoryExport">
          导出胚布库存
        </el-button>
        <el-button :loading="loading" plain @click="loadWorkbench">刷新工作台</el-button>
      </div>
    </header>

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
          <h3>仓库总览</h3>
          <p class="muted">通过二级菜单分别进入待收货任务、待入库质检、正式入库记录以及两类登记表单，当前页只保留概要入口。</p>
        </div>
      </header>
      <div class="sales-order-meta">
        <div>待收货生产任务：查看待质检任务</div>
        <div>待入库质检记录：查看待正式入库记录</div>
        <div>正式入库记录：查看已入库批次台账</div>
        <div>登记质检 / 登记正式入库：进入对应表单</div>
      </div>
    </section>

    <section class="delivery-layout">
      <div class="page-stack">
        <section v-if="showPendingTasks" class="panel">
          <header class="section-header">
            <div>
              <h3>待收货生产任务</h3>
              <p class="muted">这里只展示已经报出正向产出、且尚未登记质检的任务。</p>
              <p v-if="route.query.source === 'task-issuance'" class="muted">
                <span class="pill">来自任务下达页</span>
              </p>
              <p v-if="activeOrderFocus" class="muted">
                当前聚焦订单：{{ activeOrderFocus }}
              </p>
            </div>
          </header>
          <div v-if="activeOrderFocus" class="sales-order-meta">
            <div>聚焦任务数：{{ visiblePendingTasks.length }}</div>
            <div>聚焦订单累计产出：{{ focusedOrderReportedOutputQty }}</div>
          </div>
          <div class="table-scroll">
            <table class="table-like">
              <thead>
                <tr>
                  <th>任务号</th>
                  <th>订单号</th>
                  <th>物料</th>
                  <th>跟单员</th>
                  <th>计划投料</th>
                  <th>累计产出</th>
                  <th>状态</th>
                </tr>
              </thead>
              <tbody>
                <tr
                  v-for="task in visiblePendingTasks"
                  :key="task.taskNo"
                  :class="{ 'is-selected': qualityForm.taskNo === task.taskNo }"
                  @click="selectTask(task.taskNo)"
                >
                  <td>{{ task.taskNo }}</td>
                  <td>{{ task.salesOrderNo }}</td>
                  <td>{{ task.itemCode }}</td>
                  <td>{{ task.merchandiser }}</td>
                  <td>{{ task.plannedInputQty }}</td>
                  <td>{{ task.reportedOutputQty }}</td>
                  <td><span class="pill">{{ task.status }}</span></td>
                </tr>
                <tr v-if="visiblePendingTasks.length === 0">
                  <td colspan="7" class="empty-cell">当前没有待登记质检的生产任务</td>
                </tr>
              </tbody>
            </table>
          </div>
          <el-pagination
            class="list-pagination"
            layout="total, sizes, prev, pager, next"
            :total="pendingTasksTotal"
            :current-page="pendingTasksCurrentPage"
            :page-size="pendingTasksPageSize"
            :page-sizes="[10, 20, 50]"
            @current-change="handlePendingTasksCurrentPageChange"
            @size-change="handlePendingTasksPageSizeChange"
          />
        </section>

        <section v-if="showPendingQualityChecks" class="panel">
          <header class="section-header">
            <div>
              <h3>待入库质检记录</h3>
              <p class="muted">质检完成后先挂在这里，等仓管确认缸号和单位成本再正式入库。</p>
            </div>
          </header>
          <div class="table-scroll">
            <table class="table-like">
              <thead>
                <tr>
                  <th>质检号</th>
                  <th>任务号</th>
                  <th>仓库</th>
                  <th>物料</th>
                  <th>收货</th>
                  <th>合格</th>
                  <th>不合格</th>
                  <th>质检人</th>
                  <th>质检日期</th>
                </tr>
              </thead>
              <tbody>
                <tr
                  v-for="inspection in qualityChecks"
                  :key="inspection.inspectionNo"
                  :class="{ 'is-selected': inboundForm.inspectionNo === inspection.inspectionNo }"
                  @click="selectInspection(inspection.inspectionNo)"
                >
                  <td>{{ inspection.inspectionNo }}</td>
                  <td>{{ inspection.taskNo }}</td>
                  <td>{{ inspection.warehouseCode }}</td>
                  <td>{{ inspection.itemCode }}</td>
                  <td>{{ inspection.receivedQty }}</td>
                  <td>{{ inspection.passedQty }}</td>
                  <td>{{ inspection.failedQty }}</td>
                  <td>{{ formatDisplayValue(inspection.inspectedBy) }}</td>
                  <td>{{ formatDisplayValue(inspection.inspectionDate) }}</td>
                </tr>
                <tr v-if="qualityChecks.length === 0">
                  <td colspan="9" class="empty-cell">当前没有待入库的质检记录</td>
                </tr>
              </tbody>
            </table>
          </div>
          <el-pagination
            class="list-pagination"
            layout="total, sizes, prev, pager, next"
            :total="qualityChecksTotal"
            :current-page="qualityChecksCurrentPage"
            :page-size="qualityChecksPageSize"
            :page-sizes="[10, 20, 50]"
            @current-change="handleQualityChecksCurrentPageChange"
            @size-change="handleQualityChecksPageSizeChange"
          />
        </section>

        <section v-if="showInbounds" class="panel">
          <header class="section-header">
            <div>
              <h3>正式入库记录</h3>
              <p class="muted">按缸号查看已经完成入库的批次、质检来源和可用库存。</p>
            </div>
          </header>
          <div class="table-scroll">
            <table class="table-like">
              <thead>
                <tr>
                  <th>入库单号</th>
                  <th>质检号</th>
                  <th>缸号</th>
                  <th>任务号</th>
                  <th>仓库</th>
                  <th>物料</th>
                  <th>收货</th>
                  <th>合格</th>
                  <th>不合格</th>
                  <th>可用库存</th>
                  <th>入库日期</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="row in inbounds" :key="row.inboundNo">
                  <td>{{ row.inboundNo }}</td>
                  <td>{{ row.qualityInspectionNo }}</td>
                  <td>{{ row.batchNo }}</td>
                  <td>{{ row.taskNo }}</td>
                  <td>{{ row.warehouseCode }}</td>
                  <td>{{ row.itemCode }}</td>
                  <td>{{ row.receivedQty }}</td>
                  <td>{{ row.passedQty }}</td>
                  <td>{{ row.failedQty }}</td>
                  <td><span class="pill">{{ row.availableQty }}</span></td>
                  <td>{{ formatDisplayValue(row.inboundDate) }}</td>
                </tr>
                <tr v-if="inbounds.length === 0">
                  <td colspan="11" class="empty-cell">当前还没有正式入库记录</td>
                </tr>
              </tbody>
            </table>
          </div>
          <el-pagination
            class="list-pagination"
            layout="total, sizes, prev, pager, next"
            :total="inboundsTotal"
            :current-page="inboundsCurrentPage"
            :page-size="inboundsPageSize"
            :page-sizes="[10, 20, 50]"
            @current-change="handleInboundsCurrentPageChange"
            @size-change="handleInboundsPageSizeChange"
          />
        </section>
      </div>

      <aside class="page-stack">
        <section v-if="canManageInventory && showCreateQualityCheck" class="panel">
          <header class="section-header">
            <div>
              <h3>登记质检</h3>
              <p class="muted">先确定收货、合格、不合格数量，生成待入库质检记录。</p>
            </div>
          </header>

          <div v-if="selectedTask" class="sales-order-meta">
            <div>当前任务：{{ selectedTask.taskNo }}</div>
            <div>物料：{{ selectedTask.itemCode }}</div>
            <div>累计产出：{{ selectedTask.reportedOutputQty }}</div>
            <div>状态：{{ selectedTask.status }}</div>
          </div>

          <el-form label-position="top" @submit.prevent>
            <el-form-item label="生产任务" required>
              <el-select
                v-model="qualityForm.taskNo"
                placeholder="选择待收货任务"
                filterable
                class="delivery-form__field"
              >
                <el-option
                  v-for="task in workbench.pendingTasks"
                  :key="task.taskNo"
                  :label="`${task.taskNo} / ${task.itemCode} / 累计产出 ${task.reportedOutputQty}`"
                  :value="task.taskNo"
                />
              </el-select>
            </el-form-item>

            <el-form-item v-if="warehouseOptions.length > 0" label="仓库编码" required>
              <el-select
                v-model="qualityForm.warehouseCode"
                class="delivery-form__field"
                placeholder="选择仓库"
              >
                <el-option
                  v-for="warehouseCode in warehouseOptions"
                  :key="warehouseCode"
                  :label="warehouseCode"
                  :value="warehouseCode"
                />
              </el-select>
            </el-form-item>

            <el-form-item v-else label="仓库编码" required>
              <el-input v-model="qualityForm.warehouseCode" placeholder="例如 WH-FG" />
            </el-form-item>

            <div class="production-metrics">
              <el-form-item label="收货数量" required>
                <el-input v-model="qualityForm.receivedQty" placeholder="例如 60" />
              </el-form-item>
              <el-form-item label="合格数量" required>
                <el-input v-model="qualityForm.passedQty" placeholder="例如 55" />
              </el-form-item>
              <el-form-item label="不合格数量" required>
                <el-input v-model="qualityForm.failedQty" placeholder="例如 5" />
              </el-form-item>
            </div>

            <p v-if="qualityError" class="delivery-error">{{ qualityError }}</p>

            <el-button
              type="primary"
              :loading="qualitySubmitting"
              :disabled="workbench.pendingTasks.length === 0"
              @click="submitQualityInspection"
            >
              提交质检
            </el-button>
          </el-form>
        </section>

        <section v-if="canManageInventory && showCreateInbound" class="panel">
          <header class="section-header">
            <div>
              <h3>登记正式入库</h3>
              <p class="muted">从待入库质检记录中选择一条，再补缸号和单位成本完成入库。</p>
            </div>
          </header>

          <div v-if="selectedInspection" class="sales-order-meta">
            <div>当前质检号：{{ selectedInspection.inspectionNo }}</div>
            <div>任务号：{{ selectedInspection.taskNo }}</div>
            <div>物料：{{ selectedInspection.itemCode }}</div>
            <div>合格数量：{{ selectedInspection.passedQty }}</div>
            <div>仓库：{{ selectedInspection.warehouseCode }}</div>
          </div>

          <el-form label-position="top" @submit.prevent>
            <el-form-item label="质检记录" required>
              <el-select
                v-model="inboundForm.inspectionNo"
                placeholder="选择待入库质检记录"
                filterable
                class="delivery-form__field"
              >
                <el-option
                  v-for="inspection in workbench.pendingQualityChecks"
                  :key="inspection.inspectionNo"
                  :label="`${inspection.inspectionNo} / ${inspection.taskNo} / 合格 ${inspection.passedQty}`"
                  :value="inspection.inspectionNo"
                />
              </el-select>
            </el-form-item>

            <el-form-item label="缸号" required>
              <el-input v-model="inboundForm.batchNo" placeholder="例如 BATCH-20260609-001" />
            </el-form-item>

            <el-form-item label="单位成本" required>
              <el-input v-model="inboundForm.unitCost" placeholder="例如 24" />
            </el-form-item>

            <p v-if="inboundError" class="delivery-error">{{ inboundError }}</p>

            <el-button
              type="primary"
              :loading="inboundSubmitting"
              :disabled="workbench.pendingQualityChecks.length === 0"
              @click="submitInboundFromInspection"
            >
              确认入库
            </el-button>
          </el-form>
        </section>

        <section v-else class="panel">
          <p class="muted">当前账号只有查看权限，不能登记质检或正式入库。</p>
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
  createInboundFromQualityInspection,
  createQualityInspection,
  exportGreigeInventoryWorkbook,
  fetchInventoryInboundsPage,
  fetchInventoryPendingTasksPage,
  fetchInventoryQualityChecksPage,
  fetchInventoryWorkbench,
  type InventoryWorkbenchData,
  type InventoryWorkbenchInboundRecord,
  type InventoryWorkbenchPendingTask,
  type InventoryWorkbenchQualityCheckRecord
} from "../api/client";
import { useAuthStore } from "../stores/auth";
import {
  buildInboundFromQualityInspectionSubmission,
  buildQualityInspectionSubmission,
  type InboundFromQualityInspectionFormState,
  type QualityInspectionFormState
} from "./inventoryForm";

const authStore = useAuthStore();
const route = useRoute();
const router = useRouter();
const activeChildPath = computed(() => route.path);

const emptyWorkbench: InventoryWorkbenchData = {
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
};

const workbench = ref<InventoryWorkbenchData>(emptyWorkbench);
const pendingTasks = ref<InventoryWorkbenchPendingTask[]>([]);
const pendingTasksCurrentPage = ref(1);
const pendingTasksPageSize = ref(20);
const pendingTasksTotal = ref(0);
const qualityChecks = ref<InventoryWorkbenchQualityCheckRecord[]>([]);
const qualityChecksCurrentPage = ref(1);
const qualityChecksPageSize = ref(20);
const qualityChecksTotal = ref(0);
const inbounds = ref<InventoryWorkbenchInboundRecord[]>([]);
const inboundsCurrentPage = ref(1);
const inboundsPageSize = ref(20);
const inboundsTotal = ref(0);
const loading = ref(false);
const exportingGreigeInventory = ref(false);
const qualitySubmitting = ref(false);
const inboundSubmitting = ref(false);
const loadState = ref<"idle" | "live" | "error">("idle");
const qualityError = ref("");
const inboundError = ref("");

const qualityForm = reactive<QualityInspectionFormState>({
  taskNo: "",
  warehouseCode: "",
  receivedQty: "",
  passedQty: "",
  failedQty: ""
});

const inboundForm = reactive<InboundFromQualityInspectionFormState>({
  inspectionNo: "",
  batchNo: "",
  unitCost: ""
});

const warehouseOptions = computed(() => authStore.user?.warehouseCodes ?? []);
const canManageInventory = computed(
  () => authStore.isSuperAdmin || authStore.permissions.includes("inventory:inbound")
);
const showOverview = computed(() => activeChildPath.value === "/inventory/overview");
const showPendingTasks = computed(() => activeChildPath.value === "/inventory/pending-tasks");
const showPendingQualityChecks = computed(() => activeChildPath.value === "/inventory/pending-quality-checks");
const showInbounds = computed(() => activeChildPath.value === "/inventory/inbounds");
const showCreateQualityCheck = computed(() => activeChildPath.value === "/inventory/create-quality-check");
const showCreateInbound = computed(() => activeChildPath.value === "/inventory/create-inbound");

const loadNotice = computed(() => {
  if (loading.value) {
    return { label: "工作台加载中", message: "正在同步待收货任务、质检记录和正式入库记录。" };
  }

  if (loadState.value === "error") {
    return {
      label: "后端暂不可用",
      message: "仓库工作台未能读取接口数据，当前保留空列表和操作入口。"
    };
  }

  return null;
});

const activeOrderFocus = computed(() => {
  const routeOrderNo = typeof route.query.orderNo === "string" ? route.query.orderNo.trim() : "";
  return routeOrderNo || "";
});

const visiblePendingTasks = computed(() => {
  if (!activeOrderFocus.value) {
    return pendingTasks.value;
  }
  const matchedTasks = pendingTasks.value.filter(
    (task) => task.salesOrderNo === activeOrderFocus.value
  );
  return matchedTasks.length > 0 ? matchedTasks : pendingTasks.value;
});

const focusedOrderReportedOutputQty = computed(() =>
  visiblePendingTasks.value.reduce((sum, task) => sum + Number(task.reportedOutputQty || "0"), 0).toFixed(2)
);

const summaryCards = computed(() => [
  {
    label: "待登记质检",
    value: String(pendingTasksTotal.value),
    caption: "当前已回厂、但还没登记质检的生产任务数"
  },
  {
    label: "待正式入库",
    value: String(qualityChecksTotal.value),
    caption: "已经完成质检、但还没按缸号入库的记录数"
  },
  {
    label: "累计收货",
    value: workbench.value.summary.totalReceivedQty,
    caption: "已完成正式入库记录中的累计收货数量"
  },
  {
    label: "累计合格",
    value: workbench.value.summary.totalPassedQty,
    caption: "已经转成库存的累计合格数量"
  },
  {
    label: "累计不合格",
    value: workbench.value.summary.totalFailedQty,
    caption: "需要隔离、返工或复检的累计数量"
  },
  {
    label: "当前可用库存",
    value: workbench.value.summary.totalAvailableQty,
    caption: "当前仓内仍可发货或调拨的累计现货"
  }
]);

const selectedTask = computed<InventoryWorkbenchPendingTask | null>(
  () => pendingTasks.value.find((task) => task.taskNo === qualityForm.taskNo) ?? null
);

const selectedInspection = computed<InventoryWorkbenchQualityCheckRecord | null>(
  () =>
    qualityChecks.value.find(
      (inspection) => inspection.inspectionNo === inboundForm.inspectionNo
    ) ?? null
);

function applyWorkbenchToForms() {
  const routeTaskNo = typeof route.query.taskNo === "string" ? route.query.taskNo.trim() : "";
  if (routeTaskNo) {
    const routeMatchedTask = pendingTasks.value.find((task) => task.taskNo === routeTaskNo);
    if (routeMatchedTask) {
      qualityForm.taskNo = routeMatchedTask.taskNo;
    }
  }

  const routeOrderNo = typeof route.query.orderNo === "string" ? route.query.orderNo.trim() : "";
  if (routeOrderNo && !qualityForm.taskNo) {
    const routeMatchedOrderTask = pendingTasks.value.find(
      (task) => task.salesOrderNo === routeOrderNo
    );
    if (routeMatchedOrderTask) {
      qualityForm.taskNo = routeMatchedOrderTask.taskNo;
    }
  }

  if (!pendingTasks.value.some((task) => task.taskNo === qualityForm.taskNo)) {
    qualityForm.taskNo = pendingTasks.value[0]?.taskNo ?? "";
  }

  const routeInspectionNo = typeof route.query.inspectionNo === "string" ? route.query.inspectionNo.trim() : "";
  if (routeInspectionNo) {
    const routeMatchedInspection = qualityChecks.value.find(
      (inspection) => inspection.inspectionNo === routeInspectionNo
    );
    if (routeMatchedInspection) {
      inboundForm.inspectionNo = routeMatchedInspection.inspectionNo;
    }
  }

  if (!qualityChecks.value.some((inspection) => inspection.inspectionNo === inboundForm.inspectionNo)) {
    inboundForm.inspectionNo = qualityChecks.value[0]?.inspectionNo ?? "";
  }

  if (!qualityForm.warehouseCode && warehouseOptions.value.length > 0) {
    qualityForm.warehouseCode = warehouseOptions.value[0];
  }
}

function selectTask(taskNo: string) {
  qualityForm.taskNo = taskNo;
  const matchedTask = pendingTasks.value.find((task) => task.taskNo === taskNo);
  void router.replace({
    query: {
      ...route.query,
      taskNo,
      orderNo: matchedTask?.salesOrderNo ?? undefined
    }
  });
}

function selectInspection(inspectionNo: string) {
  inboundForm.inspectionNo = inspectionNo;
  void router.replace({
    query: {
      ...route.query,
      inspectionNo
    }
  });
}

function resetQualityForm() {
  qualityForm.receivedQty = "";
  qualityForm.passedQty = "";
  qualityForm.failedQty = "";
  qualityError.value = "";
  applyWorkbenchToForms();
}

function resetInboundForm() {
  inboundForm.batchNo = "";
  inboundForm.unitCost = "";
  inboundError.value = "";
  applyWorkbenchToForms();
}

function formatDisplayValue(value: string | null) {
  return value && value.trim().length > 0 ? value : "—";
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

async function loadWorkbench(options: { syncFromRoute?: boolean } = {}) {
  loading.value = true;
  try {
    if (options.syncFromRoute !== false) {
      syncPageStateFromRoute();
    }
    const [inventoryWorkbench, pendingTasksPage, qualityChecksPage, inboundsPage] = await Promise.all([
      fetchInventoryWorkbench(),
      fetchInventoryPendingTasksPage({
        page: pendingTasksCurrentPage.value,
        size: pendingTasksPageSize.value
      }),
      fetchInventoryQualityChecksPage({
        page: qualityChecksCurrentPage.value,
        size: qualityChecksPageSize.value
      }),
      fetchInventoryInboundsPage({
        page: inboundsCurrentPage.value,
        size: inboundsPageSize.value
      })
    ]);
    workbench.value = {
      ...inventoryWorkbench,
      pendingTasks: pendingTasksPage.items,
      pendingQualityChecks: qualityChecksPage.items,
      inbounds: inboundsPage.items
    };
    pendingTasks.value = pendingTasksPage.items;
    pendingTasksTotal.value = pendingTasksPage.total;
    qualityChecks.value = qualityChecksPage.items;
    qualityChecksTotal.value = qualityChecksPage.total;
    inbounds.value = inboundsPage.items;
    inboundsTotal.value = inboundsPage.total;
    loadState.value = "live";
    applyWorkbenchToForms();
    updateRoutePageState();
  } catch {
    workbench.value = emptyWorkbench;
    pendingTasks.value = [];
    pendingTasksTotal.value = 0;
    qualityChecks.value = [];
    qualityChecksTotal.value = 0;
    inbounds.value = [];
    inboundsTotal.value = 0;
    loadState.value = "error";
    qualityForm.taskNo = "";
    inboundForm.inspectionNo = "";
  } finally {
    loading.value = false;
  }
}

function syncPageStateFromRoute() {
  pendingTasksCurrentPage.value = normalizePositiveInteger(route.query.pendingTasksPage, 1);
  pendingTasksPageSize.value = normalizePositiveInteger(route.query.pendingTasksSize, 20);
  qualityChecksCurrentPage.value = normalizePositiveInteger(route.query.qualityChecksPage, 1);
  qualityChecksPageSize.value = normalizePositiveInteger(route.query.qualityChecksSize, 20);
  inboundsCurrentPage.value = normalizePositiveInteger(route.query.inboundsPage, 1);
  inboundsPageSize.value = normalizePositiveInteger(route.query.inboundsSize, 20);
}

function updateRoutePageState() {
  void router.replace({
    query: {
      ...route.query,
      pendingTasksPage: String(pendingTasksCurrentPage.value),
      pendingTasksSize: String(pendingTasksPageSize.value),
      qualityChecksPage: String(qualityChecksCurrentPage.value),
      qualityChecksSize: String(qualityChecksPageSize.value),
      inboundsPage: String(inboundsCurrentPage.value),
      inboundsSize: String(inboundsPageSize.value)
    }
  });
}

function handleInboundsCurrentPageChange(page: number) {
  inboundsCurrentPage.value = page;
  updateRoutePageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleInboundsPageSizeChange(size: number) {
  inboundsPageSize.value = size;
  inboundsCurrentPage.value = 1;
  updateRoutePageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleQualityChecksCurrentPageChange(page: number) {
  qualityChecksCurrentPage.value = page;
  updateRoutePageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleQualityChecksPageSizeChange(size: number) {
  qualityChecksPageSize.value = size;
  qualityChecksCurrentPage.value = 1;
  updateRoutePageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handlePendingTasksCurrentPageChange(page: number) {
  pendingTasksCurrentPage.value = page;
  updateRoutePageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handlePendingTasksPageSizeChange(size: number) {
  pendingTasksPageSize.value = size;
  pendingTasksCurrentPage.value = 1;
  updateRoutePageState();
  void loadWorkbench({ syncFromRoute: false });
}

function normalizePositiveInteger(value: unknown, fallback: number) {
  const parsed = Number(value);
  return Number.isFinite(parsed) && parsed > 0 ? parsed : fallback;
}

async function submitGreigeInventoryExport() {
  exportingGreigeInventory.value = true;
  try {
    const workbook = await exportGreigeInventoryWorkbook();
    downloadWorkbook(workbook.fileName, workbook.blob);
    ElMessage.success(`已导出 ${workbook.fileName}`);
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    exportingGreigeInventory.value = false;
  }
}

async function submitQualityInspection() {
  qualityError.value = "";

  let submission;
  try {
    submission = buildQualityInspectionSubmission(qualityForm);
  } catch (error) {
    qualityError.value = error instanceof Error ? error.message : "质检表单校验失败";
    return;
  }

  qualitySubmitting.value = true;
  try {
    await createQualityInspection(submission.taskNo, submission.payload);
    ElMessage.success("质检记录已登记");
    await loadWorkbench();
    resetQualityForm();
  } catch (error) {
    qualityError.value = error instanceof Error ? error.message : "质检提交失败";
  } finally {
    qualitySubmitting.value = false;
  }
}

async function submitInboundFromInspection() {
  inboundError.value = "";

  let submission;
  try {
    submission = buildInboundFromQualityInspectionSubmission(inboundForm);
  } catch (error) {
    inboundError.value = error instanceof Error ? error.message : "入库表单校验失败";
    return;
  }

  inboundSubmitting.value = true;
  try {
    await createInboundFromQualityInspection(submission.inspectionNo, submission.payload);
    ElMessage.success("正式入库已完成");
    await loadWorkbench();
    resetInboundForm();
  } catch (error) {
    inboundError.value = error instanceof Error ? error.message : "正式入库提交失败";
  } finally {
    inboundSubmitting.value = false;
  }
}

onMounted(async () => {
  if (warehouseOptions.value.length > 0) {
    qualityForm.warehouseCode = warehouseOptions.value[0];
  }
  await loadWorkbench();
});
</script>

<style scoped>
.inventory-header-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}
</style>
