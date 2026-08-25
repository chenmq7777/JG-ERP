<template>
  <section class="page-stack balanced-workspace">
    <div v-if="loadNotice" class="production-notice">
      <span class="pill">{{ loadNotice.label }}</span>
      <span class="muted">{{ loadNotice.message }}</span>
    </div>

    <header class="section-header">
      <div>
        <h2>生产跟单工作台</h2>
        <p class="muted">查看任务、累计工序数据，并按前处理 / 染色 / 后整理上报投料、产出和加工费。</p>
      </div>
      <el-button :loading="loading" plain @click="loadWorkbench">刷新工作台</el-button>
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
          <h3>生产总览</h3>
          <p class="muted">通过二级菜单分别进入生产任务、工序阶段、工序历史和新增工序上报，当前页仅保留概要入口。</p>
        </div>
      </header>
      <div class="production-task-meta">
        <div>生产任务：查看任务清单与累计数据</div>
        <div>工序阶段：查看选中任务阶段状态</div>
        <div>工序历史：查看上报、返工、对账历史</div>
        <div>新增工序上报：录入新工序记录</div>
      </div>
    </section>

    <section class="production-layout">
      <div class="page-stack">
        <section v-if="showTasks" class="panel">
          <header class="section-header">
            <div>
              <h3>生产任务</h3>
              <p class="muted">按任务查看计划投料、累计投料、累计产出与累计加工费。</p>
              <p v-if="route.query.source === 'task-issuance' || route.query.source === 'finance-rework'" class="muted">
                <span class="pill">{{ route.query.source === "finance-rework" ? "来自财务返工核销" : "来自任务下达页" }}</span>
              </p>
              <p v-if="activeOrderFocus" class="muted">
                当前聚焦订单：{{ activeOrderFocus }}
              </p>
            </div>
          </header>
          <div v-if="activeOrderFocus" class="production-task-meta">
            <div>聚焦任务数：{{ visibleTasks.length }}</div>
            <div>聚焦订单累计产出：{{ focusedOrderOutputQty }}</div>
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
                  <th>累计投料</th>
                  <th>累计产出</th>
                  <th>累计加工费</th>
                  <th>状态</th>
                </tr>
              </thead>
              <tbody>
                <tr
                  v-for="task in visibleTasks"
                  :key="task.taskNo"
                  :class="{ 'is-selected': form.taskNo === task.taskNo }"
                  @click="selectTask(task.taskNo)"
                >
                  <td>{{ task.taskNo }}</td>
                  <td>{{ task.salesOrderNo }}</td>
                  <td>{{ task.itemCode }}</td>
                  <td>{{ task.merchandiser }}</td>
                  <td>{{ task.plannedInputQty }}</td>
                  <td>{{ task.totalInputQty }}</td>
                  <td>{{ task.totalOutputQty }}</td>
                  <td>{{ task.totalProcessingFee }}</td>
                  <td><span class="pill">{{ task.status }}</span></td>
                </tr>
                <tr v-if="visibleTasks.length === 0">
                  <td colspan="9" class="empty-cell">暂无生产任务</td>
                </tr>
              </tbody>
            </table>
          </div>
          <el-pagination
            class="list-pagination"
            layout="total, sizes, prev, pager, next"
            :total="tasksTotal"
            :current-page="tasksCurrentPage"
            :page-size="tasksPageSize"
            :page-sizes="[10, 20, 50]"
            @current-change="handleTasksCurrentPageChange"
            @size-change="handleTasksPageSizeChange"
          />
        </section>

        <section v-if="showProcessStages" class="panel">
          <header class="section-header">
            <div>
              <h3>工序阶段</h3>
              <p class="muted">
                {{ selectedTask ? `当前查看 ${selectedTask.taskNo} 的阶段累计与状态。` : "选择任务后查看工序阶段。" }}
              </p>
            </div>
          </header>
          <div class="table-scroll">
            <table class="table-like">
              <thead>
                <tr>
                  <th>阶段</th>
                  <th>状态</th>
                  <th>累计投料</th>
                  <th>累计产出</th>
                  <th>累计加工费</th>
                  <th>最近上报</th>
                </tr>
              </thead>
              <tbody>
                <tr
                  v-for="stage in selectedTaskStages"
                  :key="`${stage.parentStageCode ?? 'ROOT'}-${stage.stageCode}`"
                  :class="{ 'is-sub-stage': stage.parentStageCode === 'FINISHING' }"
                >
                  <td>{{ stage.label }}</td>
                  <td><span class="pill">{{ formatStageStatus(stage.status) }}</span></td>
                  <td>{{ stage.totalInputQty }}</td>
                  <td>{{ stage.totalOutputQty }}</td>
                  <td>{{ stage.totalProcessingFee }}</td>
                  <td>{{ formatDisplayValue(stage.latestReportedAt) }}</td>
                </tr>
                <tr v-if="selectedTaskStages.length === 0">
                  <td colspan="6" class="empty-cell">当前任务暂无工序阶段数据</td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>

        <section v-if="showProcessHistory" class="panel">
          <header class="section-header">
            <div>
              <h3>工序历史</h3>
              <p class="muted">
                {{ selectedTask ? `当前查看 ${selectedTask.taskNo} 的工序上报记录。` : "选择任务后查看工序历史。" }}
              </p>
              <p class="muted">
                返工回厂后会进入待重对账，待重对账期间仍占用发货可发数量，重对账完成后才会释放。
              </p>
              <p v-if="selectedTaskReports.length > 0" class="muted">
                返工状态摘要：返工中 {{ reworkStatusSummary.inProgress }} / 待核销 {{ reworkStatusSummary.pendingSettlement }} / 已核销 {{ reworkStatusSummary.settled }}
              </p>
            </div>
          </header>
          <div class="production-report-filters">
            <el-form-item label="聚焦处理" class="production-report-filters__item">
              <el-select
                v-model="reportFocus"
                class="production-form__field"
                placeholder="全部记录"
                clearable
              >
                <el-option label="待返工处理" value="PENDING_REWORK_RETURN" />
                <el-option label="待重对账释放" value="PENDING_RECONCILIATION" />
              </el-select>
            </el-form-item>

            <el-form-item label="对账状态筛选" class="production-report-filters__item">
              <el-select
                v-model="reportFilters.reconciliationStatus"
                class="production-form__field"
                placeholder="全部状态"
                clearable
              >
                <el-option
                  v-for="option in reconciliationStatusFilterOptions"
                  :key="option.value"
                  :label="option.label"
                  :value="option.value"
                />
              </el-select>
            </el-form-item>

            <el-form-item label="外协工厂筛选" class="production-report-filters__item">
              <el-select
                v-model="reportFilters.outsourceFactory"
                class="production-form__field"
                placeholder="全部工厂"
                clearable
                filterable
              >
                <el-option
                  v-for="factory in outsourceFactoryFilterOptions"
                  :key="factory"
                  :label="factory"
                  :value="factory"
                />
              </el-select>
            </el-form-item>

            <el-form-item label="缸号筛选" class="production-report-filters__item">
              <el-select
                v-model="reportFilters.batchNo"
                class="production-form__field"
                placeholder="全部缸号"
                clearable
                filterable
              >
                <el-option
                  v-for="batchNo in batchNoFilterOptions"
                  :key="batchNo"
                  :label="batchNo"
                  :value="batchNo"
                />
              </el-select>
            </el-form-item>
          </div>
          <div class="production-report-actions">
            <el-checkbox
              :model-value="allFocusedReportsSelected"
              :disabled="focusedTaskReports.length === 0"
              @change="toggleSelectAllFilteredReports"
            >
              全选当前筛选结果
            </el-checkbox>

            <el-button
              plain
              size="small"
              :disabled="selectedPendingReports.length === 0 || markingReportNo.length > 0"
              @click="toggleAllFilteredReportsReconciliationStatus('RECONCILED')"
            >
              批量标记已对账
            </el-button>

            <el-button
              plain
              size="small"
              :disabled="selectedReconciledReports.length === 0 || markingReportNo.length > 0"
              @click="toggleAllFilteredReportsReconciliationStatus('PENDING')"
            >
              批量撤销对账
            </el-button>

            <el-button
              plain
              size="small"
              type="success"
              :disabled="selectedReturnableReports.length === 0 || markingReportNo.length > 0"
              @click="markAllSelectedReworksReturned"
            >
              批量返工回厂
            </el-button>
          </div>
          <div v-if="bulkActionNotice" class="production-bulk-notice">
            <span class="pill">{{ bulkActionNotice.label }}</span>
            <span class="muted">{{ bulkActionNotice.message }}</span>
            <el-button
              v-if="failedBulkReports.length > 0"
              link
              type="warning"
              :disabled="markingReportNo.length > 0"
              @click="retryFailedBulkReports"
            >
              重试失败项
            </el-button>
          </div>
          <div class="table-scroll">
            <table class="table-like">
              <thead>
                <tr>
                  <th>选择</th>
                  <th>工序</th>
                  <th>子工序</th>
                  <th>对账状态</th>
                  <th>外协工厂</th>
                  <th>缸号</th>
                  <th>投料</th>
                  <th>产出</th>
                  <th>可对账产出</th>
                  <th>返工中</th>
                  <th>累计返工</th>
                  <th>加工费</th>
                  <th>备注</th>
                  <th>上报时间</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr
                  v-for="report in focusedTaskReports"
                  :key="report.reportNo"
                  :class="{ 'is-finance-release-target': financeReworkTargetBatchNo === (report.batchNo ?? '') }"
                >
                  <td>
                    <el-checkbox
                      :model-value="selectedReportNos.includes(report.reportNo)"
                      @change="toggleReportSelection(report.reportNo, $event)"
                    />
                  </td>
                  <td>{{ formatProcessType(report.processType) }}</td>
                  <td>{{ formatFinishingSubProcess(report.finishingSubProcess) }}</td>
                  <td><span class="pill">{{ formatReconciliationStatus(report.reconciliationStatus) }}</span></td>
                  <td>{{ formatDisplayValue(report.outsourceFactory) }}</td>
                  <td>{{ formatDisplayValue(report.batchNo) }}</td>
                  <td>{{ report.inputQty }}</td>
                  <td>{{ report.outputQty }}</td>
                  <td>{{ report.reconcilableOutputQty }}</td>
                  <td>{{ report.pendingReworkQty }}</td>
                  <td>{{ report.totalReworkQty }}</td>
                  <td>{{ report.processingFee }}</td>
                  <td>{{ report.note }}</td>
                  <td>{{ formatDisplayValue(report.reportedAt) }}</td>
                  <td>
                    <el-button
                      link
                      type="primary"
                      :disabled="markingReportNo === report.reportNo"
                      @click.stop="toggleReportReconciliationStatus(report)"
                    >
                      {{ isReportConsideredReconciled(report) ? "撤销对账" : "标记已对账" }}
                    </el-button>
                    <el-button
                      link
                      type="warning"
                      :disabled="markingReportNo === report.reportNo"
                      @click.stop="openReworkDialog(report)"
                    >
                      发起返工
                    </el-button>
                    <el-button
                      v-if="latestInProgressRework(report)"
                      link
                      type="success"
                      :disabled="markingReportNo === report.reportNo"
                      @click.stop="markLatestReworkReturned(report)"
                    >
                      返工回厂
                    </el-button>
                    <el-button
                      v-if="canAccessFinanceRoute && latestReturnedRework(report)"
                      link
                      type="primary"
                      @click.stop="openFinanceReworkSettlementForReport(report)"
                    >
                      去财务核销
                    </el-button>
                    <div v-if="report.processReworks.length > 0" class="rework-history">
                      <div v-for="rework in report.processReworks" :key="rework.reworkNo" class="rework-history__item">
                        {{ rework.reworkNo }} / {{ formatReworkStatus(rework.status) }} / {{ rework.reworkQty }}
                        <template v-if="rework.settlementStatus === 'SETTLED'">
                          / 已核销
                        </template>
                        <template
                          v-if="financeReworkTargetBatchNo === (report.batchNo ?? '') && financeReworkReturnFeedbackBadge"
                        >
                          / <span
                            class="pill finance-release-pill"
                            :class="`finance-release-pill--${financeReworkReturnFeedbackTone}`"
                          >
                            {{ financeReworkReturnFeedbackBadge }}
                          </span>
                        </template>
                      </div>
                    </div>
                  </td>
                </tr>
                <tr v-if="focusedTaskReports.length === 0">
                  <td colspan="15" class="empty-cell">当前任务暂无工序上报</td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>
      </div>

      <aside class="page-stack">
        <section v-if="showCreateProcessReport" class="panel">
          <header class="section-header">
            <div>
              <h3>新增工序上报</h3>
              <p class="muted">一期统一按投料 / 产出 / 加工费三数字录入；后整理支持选择子工序。</p>
            </div>
          </header>

          <el-form label-position="top" class="production-form" @submit.prevent>
            <el-form-item label="生产任务" required>
              <el-select
                v-model="form.taskNo"
                placeholder="选择生产任务"
                filterable
                class="production-form__field"
              >
                <el-option
                  v-for="task in tasks"
                  :key="task.taskNo"
                  :label="`${task.taskNo} / ${task.salesOrderNo} / ${task.status}`"
                  :value="task.taskNo"
                />
              </el-select>
            </el-form-item>

            <el-form-item label="主工序" required>
              <el-select
                v-model="form.processType"
                class="production-form__field"
                @change="handleProcessTypeChange"
              >
                <el-option
                  v-for="option in processTypeOptions"
                  :key="option.value"
                  :label="option.label"
                  :value="option.value"
                />
              </el-select>
            </el-form-item>

            <el-form-item v-if="showFinishingSubProcess" label="后整理子工序" required>
              <el-select
                v-model="form.finishingSubProcess"
                class="production-form__field"
                placeholder="选择后整理子工序"
              >
                <el-option
                  v-for="option in finishingSubProcessOptions"
                  :key="option.value"
                  :label="option.label"
                  :value="option.value"
                />
              </el-select>
            </el-form-item>

            <el-form-item label="外协工厂" required>
              <el-input
                v-model="form.outsourceFactory"
                class="production-form__field"
                placeholder="例如 绍兴染厂 / 宏顺后整"
              />
            </el-form-item>

            <el-form-item label="缸号" required>
              <el-input
                v-model="form.batchNo"
                class="production-form__field"
                placeholder="例如 DYE-20260618-001"
              />
            </el-form-item>

            <div class="production-metrics">
              <el-form-item label="投料数量" required>
                <el-input v-model="form.inputQty" placeholder="例如 108" />
              </el-form-item>
              <el-form-item label="产出数量" required>
                <el-input v-model="form.outputQty" placeholder="例如 100" />
              </el-form-item>
              <el-form-item label="加工费" required>
                <el-input v-model="form.processingFee" placeholder="例如 380.5" />
              </el-form-item>
            </div>

            <el-form-item label="备注" required>
              <el-input
                v-model="form.note"
                type="textarea"
                :rows="3"
                placeholder="填写工序说明、异常、返工或供应商反馈"
              />
            </el-form-item>

            <div v-if="selectedTask" class="production-task-meta">
              <div>当前任务：{{ selectedTask.taskNo }}</div>
              <div>计划投料：{{ selectedTask.plannedInputQty }}</div>
              <div>累计产出：{{ selectedTask.totalOutputQty }}</div>
              <div>状态：{{ selectedTask.status }}</div>
            </div>

            <div class="production-export-actions">
              <el-button
                plain
                :loading="printingProcessWorkbook"
                :disabled="!selectedTask"
                @click="submitDyeingWorkbookPrint"
              >
                打印染色工艺单
              </el-button>

              <el-button
                plain
                :loading="exportingProcessWorkbook"
                :disabled="!selectedTask"
                @click="submitDyeingWorkbookExport"
              >
                导出染色工艺单
              </el-button>

              <el-button
                plain
                :loading="printingShipmentWorkbook"
                :disabled="!selectedTask"
                @click="submitDyeingShipmentWorkbookPrint"
              >
                打印染厂出货明细
              </el-button>

              <el-button
                plain
                :loading="exportingShipmentWorkbook"
                :disabled="!selectedTask"
                @click="submitDyeingShipmentWorkbookExport"
              >
                导出染厂出货明细
              </el-button>

              <el-button
                plain
                :loading="printingProcessTrackingWorkbook"
                :disabled="!selectedTask"
                @click="submitDyeingProcessTrackingWorkbookPrint"
              >
                打印染厂过程表
              </el-button>

              <el-button
                plain
                :loading="exportingProcessTrackingWorkbook"
                :disabled="!selectedTask"
                @click="submitDyeingProcessTrackingWorkbookExport"
              >
                导出染厂过程表
              </el-button>

              <el-button
                plain
                :loading="printingReturnReconciliationWorkbook"
                :disabled="!selectedTask"
                @click="submitDyeingReturnReconciliationWorkbookPrint"
              >
                打印回厂对账单
              </el-button>

              <el-button
                plain
                :loading="exportingReturnReconciliationWorkbook"
                :disabled="!selectedTask"
                @click="submitDyeingReturnReconciliationWorkbookExport"
              >
                导出回厂对账单
              </el-button>
            </div>

            <p v-if="submitError" class="production-error">{{ submitError }}</p>

            <el-button type="primary" :loading="submitting" @click="submitProcessReport">
              提交工序上报
            </el-button>
          </el-form>
        </section>
      </aside>
    </section>

    <el-dialog v-model="reworkDialog.visible" title="发起返工" width="420px">
      <el-form label-position="top">
        <el-form-item label="返工数量" required>
          <el-input v-model="reworkDialog.reworkQty" placeholder="例如 12" />
        </el-form-item>
        <el-form-item label="返工备注" required>
          <el-input v-model="reworkDialog.note" type="textarea" :rows="3" placeholder="填写返工原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="closeReworkDialog">取消</el-button>
        <el-button type="primary" :loading="creatingRework" @click="submitProcessRework">确认返工</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup lang="ts">
import { ElMessage } from "element-plus";
import { computed, onMounted, reactive, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useAuthStore } from "../stores/auth";
import {
  createProcessRework,
  createProcessReport,
  exportDyeingProcessWorkbook,
  exportDyeingProcessTrackingWorkbook,
  exportDyeingReturnReconciliationWorkbook,
  exportDyeingShipmentWorkbook,
  fetchDyeingProcessPrintHtml,
  fetchDyeingProcessTrackingPrintHtml,
  fetchDyeingReturnReconciliationPrintHtml,
  fetchDyeingShipmentPrintHtml,
  fetchProductionTasksPage,
  fetchProductionTaskProcessStages,
  fetchProductionWorkbench,
  returnProcessRework,
  updateProcessReportReconciliationStatus,
  type DownloadedWorkbook,
  type ProductionWorkbenchData,
  type ProductionWorkbenchProcessReport,
  type ProcessReworkRecord,
  type ProductionTaskProcessStagesData,
  type ProductionWorkbenchTask
} from "../api/client";
import {
  buildProductionProcessSubmission,
  type FinishingSubProcessValue,
  type ProcessTypeValue,
  type ProductionFormState
} from "./productionForm";
import {
  formatFinanceReworkReturnMessage,
  getFinanceReworkReturnBadge,
  readFinanceReworkReturnResult
} from "./financeReworkReturn";

const router = useRouter();
const route = useRoute();
const authStore = useAuthStore();
const activeChildPath = computed(() => route.path);

const processTypeOptions: Array<{ label: string; value: ProcessTypeValue }> = [
  { label: "前处理", value: "RAW_MATERIAL_PREP" },
  { label: "染色", value: "DYEING" },
  { label: "后整理", value: "FINISHING" }
];

const finishingSubProcessOptions: Array<{ label: string; value: FinishingSubProcessValue }> = [
  { label: "磨毛", value: "BRUSHING" },
  { label: "摇粒", value: "FLEECING" },
  { label: "复合", value: "LAMINATING" },
  { label: "其他", value: "OTHER" }
];

const emptyWorkbench: ProductionWorkbenchData = {
  summary: {
    activeTasks: 0,
    plannedInputQty: "0.00",
    reportedInputQty: "0.00",
    reportedOutputQty: "0.00",
    totalProcessingFee: "0.00"
  },
  tasks: []
};

const emptyTaskStages: ProductionTaskProcessStagesData = {
  taskNo: "",
  salesOrderNo: "",
  itemCode: "",
  stages: []
};

const canAccessFinanceRoute = computed(
  () => authStore.isSuperAdmin || authStore.permissions.includes("finance:route")
);
const showOverview = computed(() => activeChildPath.value === "/production/overview");
const showTasks = computed(() => activeChildPath.value === "/production/tasks");
const showProcessStages = computed(() => activeChildPath.value === "/production/process-stages");
const showProcessHistory = computed(() => activeChildPath.value === "/production/process-history");
const showCreateProcessReport = computed(() => activeChildPath.value === "/production/create-process-report");

const workbench = ref<ProductionWorkbenchData>(emptyWorkbench);
const tasks = ref<ProductionWorkbenchTask[]>([]);
const tasksCurrentPage = ref(1);
const tasksPageSize = ref(20);
const tasksTotal = ref(0);
const taskStages = ref<ProductionTaskProcessStagesData>(emptyTaskStages);
const loading = ref(false);
const printingProcessWorkbook = ref(false);
const printingProcessTrackingWorkbook = ref(false);
const printingReturnReconciliationWorkbook = ref(false);
const printingShipmentWorkbook = ref(false);
const exportingProcessWorkbook = ref(false);
const exportingProcessTrackingWorkbook = ref(false);
const exportingReturnReconciliationWorkbook = ref(false);
const exportingShipmentWorkbook = ref(false);
const submitting = ref(false);
const creatingRework = ref(false);
const markingReportNo = ref("");
const loadState = ref<"idle" | "live" | "error">("idle");
const submitError = ref("");
const form = reactive<ProductionFormState>({
  taskNo: "",
  processType: "RAW_MATERIAL_PREP",
  finishingSubProcess: "",
  outsourceFactory: "",
  batchNo: "",
  inputQty: "",
  outputQty: "",
  processingFee: "",
  note: ""
});
const reportFilters = reactive({
  reconciliationStatus: "",
  outsourceFactory: "",
  batchNo: ""
});
const reportFocus = ref<"" | "PENDING_REWORK_RETURN" | "PENDING_RECONCILIATION">("");
const selectedReportNos = ref<string[]>([]);
const failedBulkReportNos = ref<string[]>([]);
const bulkActionNotice = ref<{ label: string; message: string } | null>(null);
const lastBulkAction = ref<"" | "RECONCILE" | "UNDO_RECONCILE" | "RETURN_REWORK">("");
const reworkDialog = reactive<{
  visible: boolean;
  report: ProductionWorkbenchProcessReport | null;
  reworkQty: string;
  note: string;
}>({
  visible: false,
  report: null,
  reworkQty: "",
  note: ""
});

const loadNotice = computed(() => {
  if (loading.value) {
    return { label: "工作台加载中", message: "正在同步生产任务与工序上报数据。" };
  }

  if (financeReworkReturnResult.value) {
    return {
      label: "返工释放结果",
      message: formatFinanceReworkReturnMessage(financeReworkReturnResult.value)
    };
  }

  if (loadState.value === "error") {
    return {
      label: "后端暂不可用",
      message: "生产工作台未能读取接口数据，当前保留空列表与上报入口。"
    };
  }

  return null;
});

const summaryCards = computed(() => [
  {
    label: "进行中任务",
    value: String(workbench.value.summary.activeTasks),
    caption: "当前仍需持续跟进的生产任务数"
  },
  {
    label: "计划投料",
    value: workbench.value.summary.plannedInputQty,
    caption: "按损耗率推算出的任务计划投料总量"
  },
  {
    label: "累计投料",
    value: workbench.value.summary.reportedInputQty,
    caption: "已上报工序中的累计投料数量"
  },
  {
    label: "累计产出",
    value: workbench.value.summary.reportedOutputQty,
    caption: "已上报工序中的累计产出数量"
  },
  {
    label: "累计加工费",
    value: workbench.value.summary.totalProcessingFee,
    caption: "当前所有上报记录累计的加工费用"
  }
]);

const activeOrderFocus = computed(() => {
  const routeOrderNo = typeof route.query.orderNo === "string" ? route.query.orderNo.trim() : "";
  return routeOrderNo || "";
});

const financeReworkReturnResult = computed(() => readFinanceReworkReturnResult(route.query));

const financeReworkTargetBatchNo = computed(() => financeReworkReturnResult.value?.batchNo ?? "");

const financeReworkReturnFeedbackBadge = computed(() => {
  return getFinanceReworkReturnBadge(financeReworkReturnResult.value)?.label ?? "";
});

const financeReworkReturnFeedbackTone = computed(() => {
  return getFinanceReworkReturnBadge(financeReworkReturnResult.value)?.tone ?? "";
});

const visibleTasks = computed(() => {
  if (!activeOrderFocus.value) {
    return tasks.value;
  }
  const matchedTasks = tasks.value.filter((task) => task.salesOrderNo === activeOrderFocus.value);
  return matchedTasks.length > 0 ? matchedTasks : tasks.value;
});

const focusedOrderOutputQty = computed(() =>
  visibleTasks.value.reduce((sum, task) => sum + Number(task.totalOutputQty || "0"), 0).toFixed(2)
);

const selectedTask = computed<ProductionWorkbenchTask | null>(
  () =>
    workbench.value.tasks.find((task) => task.taskNo === form.taskNo)
    ?? tasks.value.find((task) => task.taskNo === form.taskNo)
    ?? null
);

const selectedTaskReports = computed<ProductionWorkbenchProcessReport[]>(
  () => selectedTask.value?.processReports ?? []
);

const reworkStatusSummary = computed(() => {
  return selectedTaskReports.value
    .flatMap((report) => report.processReworks)
    .reduce(
      (summary, rework) => {
        if (rework.status === "IN_PROGRESS") {
          summary.inProgress += 1;
          return summary;
        }
        if (rework.settlementStatus === "SETTLED") {
          summary.settled += 1;
          return summary;
        }
        summary.pendingSettlement += 1;
        return summary;
      },
      {
        inProgress: 0,
        pendingSettlement: 0,
        settled: 0
      }
    );
});

const reconciliationStatusFilterOptions = [
  { label: "待对账", value: "PENDING" },
  { label: "部分对账", value: "PARTIALLY_RECONCILED" },
  { label: "返工中", value: "REWORK_IN_PROGRESS" },
  { label: "待重对账", value: "PENDING_RECONCILIATION_AFTER_REWORK" },
  { label: "已对账", value: "RECONCILED" }
];
const outsourceFactoryFilterOptions = computed(() =>
  Array.from(
    new Set(
      selectedTaskReports.value
        .map((report) => report.outsourceFactory?.trim() ?? "")
        .filter((factory) => factory.length > 0)
    )
  )
);
const batchNoFilterOptions = computed(() =>
  Array.from(
    new Set(
      selectedTaskReports.value
        .map((report) => report.batchNo?.trim() ?? "")
        .filter((batchNo) => batchNo.length > 0)
    )
  )
);
const filteredTaskReports = computed<ProductionWorkbenchProcessReport[]>(() =>
  selectedTaskReports.value.filter((report) => {
    if (
      reportFilters.reconciliationStatus &&
      report.reconciliationStatus !== reportFilters.reconciliationStatus
    ) {
      return false;
    }

    if (reportFilters.outsourceFactory) {
      const factory = report.outsourceFactory?.trim() ?? "";
      if (factory !== reportFilters.outsourceFactory) {
        return false;
      }
    }

    if (reportFilters.batchNo) {
      const batchNo = report.batchNo?.trim() ?? "";
      if (batchNo !== reportFilters.batchNo) {
        return false;
      }
    }

    return true;
  })
);
const focusedTaskReports = computed<ProductionWorkbenchProcessReport[]>(() => {
  if (reportFocus.value === "PENDING_REWORK_RETURN") {
    return filteredTaskReports.value.filter((report) => latestInProgressRework(report));
  }

  if (reportFocus.value === "PENDING_RECONCILIATION") {
    return filteredTaskReports.value.filter(
      (report) => report.reconciliationStatus === "PENDING_RECONCILIATION_AFTER_REWORK"
    );
  }

  return filteredTaskReports.value;
});
const selectedFilteredReports = computed(() =>
  focusedTaskReports.value.filter((report) => selectedReportNos.value.includes(report.reportNo))
);
const allFocusedReportsSelected = computed(
  () =>
    focusedTaskReports.value.length > 0 &&
    focusedTaskReports.value.every((report) => selectedReportNos.value.includes(report.reportNo))
);
const selectedPendingReports = computed(() =>
  selectedFilteredReports.value.filter(
    (report) =>
      report.reconciliationStatus !== "RECONCILED" &&
      report.reconciliationStatus !== "PARTIALLY_RECONCILED" &&
      report.reconciliationStatus !== "REWORK_IN_PROGRESS"
  )
);
const selectedReconciledReports = computed(() =>
  selectedFilteredReports.value.filter(
    (report) =>
      report.reconciliationStatus === "RECONCILED" ||
      report.reconciliationStatus === "PARTIALLY_RECONCILED" ||
      report.reconciliationStatus === "REWORK_IN_PROGRESS" ||
      report.reconciliationStatus === "PENDING_RECONCILIATION_AFTER_REWORK"
  )
);
const returnableFocusedReports = computed(() =>
  focusedTaskReports.value.filter((report) => latestInProgressRework(report))
);
const selectedReturnableReports = computed(() =>
  selectedFilteredReports.value.filter((report) => latestInProgressRework(report))
);
const failedBulkReports = computed(() =>
  selectedTaskReports.value.filter((report) => failedBulkReportNos.value.includes(report.reportNo))
);

const selectedTaskStages = computed(() => taskStages.value.stages);

const showFinishingSubProcess = computed(() => form.processType === "FINISHING");

function applyWorkbenchToForm() {
  if (tasks.value.length === 0) {
    form.taskNo = "";
    return;
  }

  const routeTaskNo = typeof route.query.taskNo === "string" ? route.query.taskNo.trim() : "";
  if (routeTaskNo) {
    const routeMatchedTask = tasks.value.find((task) => task.taskNo === routeTaskNo);
    if (routeMatchedTask) {
      form.taskNo = routeMatchedTask.taskNo;
      return;
    }
  }

  const routeOrderNo = typeof route.query.orderNo === "string" ? route.query.orderNo.trim() : "";
  if (routeOrderNo) {
    const routeMatchedOrderTask = tasks.value.find((task) => task.salesOrderNo === routeOrderNo);
    if (routeMatchedOrderTask) {
      form.taskNo = routeMatchedOrderTask.taskNo;
      return;
    }
  }

  const matchedTask = tasks.value.find((task) => task.taskNo === form.taskNo);
  if (!matchedTask) {
    form.taskNo = tasks.value[0].taskNo;
  }
}

function selectTask(taskNo: string) {
  form.taskNo = taskNo;
  const matchedTask = tasks.value.find((task) => task.taskNo === taskNo);
  void router.replace({
    query: {
      ...route.query,
      taskNo,
      orderNo: matchedTask?.salesOrderNo ?? undefined
    }
  });
}

function toggleReportSelection(reportNo: string, checked: boolean | string | number) {
  if (checked) {
    if (!selectedReportNos.value.includes(reportNo)) {
      selectedReportNos.value = [...selectedReportNos.value, reportNo];
    }
    return;
  }

  selectedReportNos.value = selectedReportNos.value.filter((value) => value !== reportNo);
}

function toggleSelectAllFilteredReports(checked: boolean | string | number) {
  if (checked) {
    selectedReportNos.value = focusedTaskReports.value.map((report) => report.reportNo);
    return;
  }

  selectedReportNos.value = [];
}

function resetBulkActionFeedback() {
  failedBulkReportNos.value = [];
  bulkActionNotice.value = null;
  lastBulkAction.value = "";
}

function setBulkActionNotice(successCount: number, failedReportNos: string[], successMessage: string) {
  failedBulkReportNos.value = failedReportNos;

  if (failedReportNos.length === 0) {
    bulkActionNotice.value = {
      label: "批量处理完成",
      message: successMessage
    };
    return;
  }

  bulkActionNotice.value = {
    label: successCount > 0 ? "部分成功" : "批量失败",
    message:
      successCount > 0
        ? `${successMessage}，另有 ${failedReportNos.length} 条失败，可重试失败项。`
        : `本次批量处理全部失败，共 ${failedReportNos.length} 条待重试。`
  };
}

function handleProcessTypeChange(value: ProcessTypeValue) {
  if (value !== "FINISHING") {
    form.finishingSubProcess = "";
  }
}

function isReportConsideredReconciled(report: ProductionWorkbenchProcessReport) {
  return (
    report.reconciliationStatus === "RECONCILED" ||
    report.reconciliationStatus === "PARTIALLY_RECONCILED" ||
    report.reconciliationStatus === "REWORK_IN_PROGRESS"
  );
}

function resetForm() {
  form.processType = "RAW_MATERIAL_PREP";
  form.finishingSubProcess = "";
  form.outsourceFactory = "";
  form.batchNo = "";
  form.inputQty = "";
  form.outputQty = "";
  form.processingFee = "";
  form.note = "";
  submitError.value = "";
  applyWorkbenchToForm();
}

async function loadSelectedTaskStages(taskNo: string) {
  if (!taskNo) {
    taskStages.value = emptyTaskStages;
    return;
  }

  try {
    taskStages.value = await fetchProductionTaskProcessStages(taskNo);
  } catch {
    taskStages.value = emptyTaskStages;
  }
}

async function loadWorkbench(options: { syncFromRoute?: boolean } = {}) {
  loading.value = true;
  try {
    if (options.syncFromRoute !== false) {
      syncPageStateFromRoute();
    }
    const [productionWorkbench, tasksPage] = await Promise.all([
      fetchProductionWorkbench(),
      fetchProductionTasksPage({
        page: tasksCurrentPage.value,
        size: tasksPageSize.value
      })
    ]);
    workbench.value = productionWorkbench;
    tasks.value = tasksPage.items;
    tasksTotal.value = tasksPage.total;
    loadState.value = "live";
    applyWorkbenchToForm();
    updateRoutePageState();
  } catch {
    workbench.value = emptyWorkbench;
    tasks.value = [];
    tasksTotal.value = 0;
    taskStages.value = emptyTaskStages;
    loadState.value = "error";
    form.taskNo = "";
  } finally {
    loading.value = false;
  }
}

function syncPageStateFromRoute() {
  tasksCurrentPage.value = normalizePositiveInteger(route.query.tasksPage, 1);
  tasksPageSize.value = normalizePositiveInteger(route.query.tasksSize, 20);
}

function updateRoutePageState() {
  void router.replace({
    query: {
      ...route.query,
      tasksPage: String(tasksCurrentPage.value),
      tasksSize: String(tasksPageSize.value)
    }
  });
}

function handleTasksCurrentPageChange(page: number) {
  tasksCurrentPage.value = page;
  updateRoutePageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleTasksPageSizeChange(size: number) {
  tasksPageSize.value = size;
  tasksCurrentPage.value = 1;
  updateRoutePageState();
  void loadWorkbench({ syncFromRoute: false });
}

function normalizePositiveInteger(value: unknown, fallback: number) {
  const parsed = Number(value);
  return Number.isFinite(parsed) && parsed > 0 ? parsed : fallback;
}

async function submitProcessReport() {
  submitError.value = "";

  let submission: ReturnType<typeof buildProductionProcessSubmission>;
  try {
    submission = buildProductionProcessSubmission(form);
  } catch (error) {
    const message = readError(error);
    submitError.value = message;
    ElMessage.error(message);
    return;
  }

  submitting.value = true;
  try {
    await createProcessReport(submission.taskNo, submission.payload);
    ElMessage.success("工序上报已提交");
    resetForm();
    await loadWorkbench();
  } catch (error) {
    const message = readError(error);
    submitError.value = message;
    ElMessage.error(message);
  } finally {
    submitting.value = false;
  }
}

async function submitDyeingWorkbookExport() {
  await submitTaskWorkbookExport(exportDyeingProcessWorkbook, exportingProcessWorkbook);
}

async function submitDyeingWorkbookPrint() {
  await submitTaskPrint(fetchDyeingProcessPrintHtml, printingProcessWorkbook, "已打开染色工艺单打印页");
}

async function submitDyeingShipmentWorkbookPrint() {
  await submitTaskPrint(fetchDyeingShipmentPrintHtml, printingShipmentWorkbook, "已打开染厂出货明细打印页");
}

async function submitDyeingShipmentWorkbookExport() {
  await submitTaskWorkbookExport(exportDyeingShipmentWorkbook, exportingShipmentWorkbook);
}

async function submitDyeingProcessTrackingWorkbookPrint() {
  await submitTaskPrint(
    fetchDyeingProcessTrackingPrintHtml,
    printingProcessTrackingWorkbook,
    "已打开染厂过程表打印页"
  );
}

async function submitDyeingProcessTrackingWorkbookExport() {
  await submitTaskWorkbookExport(
    exportDyeingProcessTrackingWorkbook,
    exportingProcessTrackingWorkbook
  );
}

async function submitDyeingReturnReconciliationWorkbookPrint() {
  await submitTaskPrint(
    fetchDyeingReturnReconciliationPrintHtml,
    printingReturnReconciliationWorkbook,
    "已打开回厂对账单打印页"
  );
}

async function submitDyeingReturnReconciliationWorkbookExport() {
  await submitTaskWorkbookExport(
    exportDyeingReturnReconciliationWorkbook,
    exportingReturnReconciliationWorkbook
  );
}

async function submitTaskWorkbookExport(
  exportAction: (taskNo: string) => Promise<DownloadedWorkbook>,
  loadingState: typeof exportingProcessWorkbook
) {
  submitError.value = "";

  if (!selectedTask.value) {
    const message = "请先选择生产任务";
    submitError.value = message;
    ElMessage.error(message);
    return;
  }

  loadingState.value = true;
  try {
    const workbook = await exportAction(selectedTask.value.taskNo);
    downloadWorkbook(workbook.fileName, workbook.blob);
    ElMessage.success(`已导出 ${workbook.fileName}`);
  } catch (error) {
    const message = readError(error);
    submitError.value = message;
    ElMessage.error(message);
  } finally {
    loadingState.value = false;
  }
}

async function submitTaskPrint(
  printAction: (taskNo: string) => Promise<string>,
  loadingState: typeof printingProcessWorkbook,
  successMessage: string
) {
  submitError.value = "";

  if (!selectedTask.value) {
    const message = "请先选择生产任务";
    submitError.value = message;
    ElMessage.error(message);
    return;
  }

  loadingState.value = true;
  try {
    const html = await printAction(selectedTask.value.taskNo);
    openPrintWindow(html);
    ElMessage.success(successMessage);
  } catch (error) {
    const message = readError(error);
    submitError.value = message;
    ElMessage.error(message);
  } finally {
    loadingState.value = false;
  }
}

async function markReportReconciled(report: ProductionWorkbenchProcessReport) {
  await toggleReportReconciliationStatus(report);
}

async function toggleReportReconciliationStatus(report: ProductionWorkbenchProcessReport) {
  if (!selectedTask.value) {
    const message = "请先选择生产任务";
    submitError.value = message;
    ElMessage.error(message);
    return;
  }

  const nextStatus = isReportConsideredReconciled(report) ? "PENDING" : "RECONCILED";
  markingReportNo.value = report.reportNo;
  try {
    await updateProcessReportReconciliationStatus(selectedTask.value.taskNo, report.reportNo, {
      reconciliationStatus: nextStatus
    });
    ElMessage.success(nextStatus === "RECONCILED" ? "已更新为已对账" : "已撤销对账");
    await loadWorkbench();
  } catch (error) {
    const message = readError(error);
    submitError.value = message;
    ElMessage.error(message);
  } finally {
    markingReportNo.value = "";
  }
}

async function toggleAllFilteredReportsReconciliationStatus(nextStatus: "PENDING" | "RECONCILED") {
  if (!selectedTask.value) {
    const message = "请先选择生产任务";
    submitError.value = message;
    ElMessage.error(message);
    return;
  }

  const targetReports =
    nextStatus === "RECONCILED"
      ? selectedPendingReports.value
      : selectedReconciledReports.value;

  if (targetReports.length === 0) {
    const message = nextStatus === "RECONCILED" ? "没有可标记的工序记录" : "没有可撤销的工序记录";
    submitError.value = message;
    ElMessage.error(message);
    return;
  }

  lastBulkAction.value = nextStatus === "RECONCILED" ? "RECONCILE" : "UNDO_RECONCILE";
  markingReportNo.value = targetReports.map((report) => report.reportNo).join(",");
  try {
    const results = await Promise.allSettled(
      targetReports.map((report) =>
        updateProcessReportReconciliationStatus(selectedTask.value!.taskNo, report.reportNo, {
          reconciliationStatus: nextStatus
        })
      )
    );

    const failedReportNos = targetReports
      .filter((_, index) => results[index]?.status === "rejected")
      .map((report) => report.reportNo);
    const successCount = targetReports.length - failedReportNos.length;
    const successMessage =
      nextStatus === "RECONCILED"
        ? `已批量标记 ${successCount} 条记录为已对账`
        : `已批量撤销 ${successCount} 条记录的对账状态`;

    setBulkActionNotice(successCount, failedReportNos, successMessage);
    if (failedReportNos.length > 0) {
      ElMessage.warning(bulkActionNotice.value?.message ?? "批量处理存在失败项");
    } else {
      ElMessage.success(successMessage);
    }
    await loadWorkbench();
  } catch (error) {
    const message = readError(error);
    submitError.value = message;
    ElMessage.error(message);
  } finally {
    markingReportNo.value = "";
  }
}

function openReworkDialog(report: ProductionWorkbenchProcessReport) {
  reworkDialog.visible = true;
  reworkDialog.report = report;
  reworkDialog.reworkQty = "";
  reworkDialog.note = "";
}

function closeReworkDialog() {
  reworkDialog.visible = false;
  reworkDialog.report = null;
  reworkDialog.reworkQty = "";
  reworkDialog.note = "";
}

async function submitProcessRework() {
  if (!selectedTask.value || !reworkDialog.report) {
    const message = "请先选择返工记录";
    submitError.value = message;
    ElMessage.error(message);
    return;
  }

  if (!reworkDialog.reworkQty.trim() || !reworkDialog.note.trim()) {
    const message = "请填写返工数量和返工备注";
    submitError.value = message;
    ElMessage.error(message);
    return;
  }

  creatingRework.value = true;
  try {
    await createProcessRework(selectedTask.value.taskNo, reworkDialog.report.reportNo, {
      reworkQty: reworkDialog.reworkQty.trim(),
      note: reworkDialog.note.trim()
    });
    ElMessage.success("已发起返工");
    closeReworkDialog();
    await loadWorkbench();
  } catch (error) {
    const message = readError(error);
    submitError.value = message;
    ElMessage.error(message);
  } finally {
    creatingRework.value = false;
  }
}

function latestInProgressRework(report: ProductionWorkbenchProcessReport): ProcessReworkRecord | null {
  const candidates = report.processReworks.filter((rework) => rework.status === "IN_PROGRESS");
  return candidates.length > 0 ? candidates[candidates.length - 1] : null;
}

function latestReturnedRework(report: ProductionWorkbenchProcessReport): ProcessReworkRecord | null {
  const candidates = report.processReworks.filter((rework) => rework.status === "RETURNED");
  return candidates.length > 0 ? candidates[candidates.length - 1] : null;
}

function openFinanceReworkSettlement(
  reworkNo: string,
  batchNo: string | null,
  orderNo?: string | null,
  taskNo?: string | null,
  processType?: string | null,
  outsourceFactory?: string | null,
  returnedAt?: string | null
) {
  const normalizedReturnedDate =
    typeof returnedAt === "string" && returnedAt.trim().length > 0
      ? returnedAt.slice(0, 10)
      : "";
  router.push({
    path: "/finance/pending-rework-candidates",
    query: {
      focus: "pending-rework",
      source: "production",
      orderNo: orderNo ?? "",
      taskNo: taskNo ?? "",
      reworkNo,
      batchNo: batchNo ?? "",
      processType: processType ?? "",
      factory: outsourceFactory ?? "",
      dateStart: normalizedReturnedDate,
      dateEnd: normalizedReturnedDate
    }
  });
}

function openFinanceReworkSettlementForReport(report: ProductionWorkbenchProcessReport) {
  const returnedRework = latestReturnedRework(report);
  if (!returnedRework) {
    return;
  }

  openFinanceReworkSettlement(
    returnedRework.reworkNo,
    report.batchNo,
    selectedTask.value?.salesOrderNo ?? activeOrderFocus.value ?? "",
    selectedTask.value?.taskNo ?? (typeof route.query.taskNo === "string" ? route.query.taskNo : ""),
    report.processType,
    report.outsourceFactory,
    returnedRework.returnedAt
  );
}

async function markLatestReworkReturned(report: ProductionWorkbenchProcessReport) {
  if (!selectedTask.value) {
    const message = "请先选择生产任务";
    submitError.value = message;
    ElMessage.error(message);
    return;
  }

  const rework = latestInProgressRework(report);
  if (!rework) {
    const message = "当前没有待回厂的返工记录";
    submitError.value = message;
    ElMessage.error(message);
    return;
  }

  markingReportNo.value = report.reportNo;
  try {
    await returnProcessRework(selectedTask.value.taskNo, rework.reworkNo);
    ElMessage.success("已登记返工回厂");
    await loadWorkbench();
  } catch (error) {
    const message = readError(error);
    submitError.value = message;
    ElMessage.error(message);
  } finally {
    markingReportNo.value = "";
  }
}

async function markAllSelectedReworksReturned() {
  if (!selectedTask.value) {
    const message = "请先选择生产任务";
    submitError.value = message;
    ElMessage.error(message);
    return;
  }

  if (selectedReturnableReports.value.length === 0) {
    const message = "没有可批量回厂的返工记录";
    submitError.value = message;
    ElMessage.error(message);
    return;
  }

  const targetReports = selectedReturnableReports.value
    .map((report) => ({
      reportNo: report.reportNo,
      rework: latestInProgressRework(report)
    }))
    .filter(
      (item): item is { reportNo: string; rework: ProcessReworkRecord } =>
        item.rework !== null
    );

  if (targetReports.length === 0) {
    const message = "当前选中记录没有待回厂返工";
    submitError.value = message;
    ElMessage.error(message);
    return;
  }

  lastBulkAction.value = "RETURN_REWORK";
  markingReportNo.value = targetReports.map((item) => item.reportNo).join(",");
  try {
    const results = await Promise.allSettled(
      targetReports.map((item) =>
        returnProcessRework(selectedTask.value!.taskNo, item.rework.reworkNo)
      )
    );

    const failedReportNos = targetReports
      .filter((_, index) => results[index]?.status === "rejected")
      .map((item) => item.reportNo);
    const successCount = targetReports.length - failedReportNos.length;
    const successMessage = `已批量登记 ${successCount} 条返工回厂记录`;

    setBulkActionNotice(successCount, failedReportNos, successMessage);
    if (failedReportNos.length > 0) {
      ElMessage.warning(bulkActionNotice.value?.message ?? "批量返工回厂存在失败项");
    } else {
      ElMessage.success(successMessage);
    }
    await loadWorkbench();
  } catch (error) {
    const message = readError(error);
    submitError.value = message;
    ElMessage.error(message);
  } finally {
    markingReportNo.value = "";
  }
}

async function retryFailedBulkReports() {
  if (!selectedTask.value || failedBulkReports.value.length === 0) {
    const message = "当前没有可重试的失败项";
    submitError.value = message;
    ElMessage.error(message);
    return;
  }

  selectedReportNos.value = failedBulkReports.value.map((report) => report.reportNo);

  if (lastBulkAction.value === "RECONCILE") {
    await toggleAllFilteredReportsReconciliationStatus("RECONCILED");
    return;
  }

  if (lastBulkAction.value === "UNDO_RECONCILE") {
    await toggleAllFilteredReportsReconciliationStatus("PENDING");
    return;
  }

  if (lastBulkAction.value === "RETURN_REWORK") {
    await markAllSelectedReworksReturned();
    return;
  }

  const message = "当前失败项不支持自动重试";
  submitError.value = message;
  ElMessage.error(message);
}

function formatDisplayValue(value: string | null) {
  return value && value.length > 0 ? value : "—";
}

function formatProcessType(value: string) {
  return processTypeOptions.find((option) => option.value === value)?.label ?? value;
}

function formatFinishingSubProcess(value: string | null) {
  if (!value) {
    return "—";
  }
  return finishingSubProcessOptions.find((option) => option.value === value)?.label ?? value;
}

function formatStageStatus(value: string) {
  switch (value) {
    case "COMPLETED":
      return "已完成";
    case "IN_PROGRESS":
      return "进行中";
    case "PENDING":
      return "待开始";
    default:
      return value;
  }
}

function formatReconciliationStatus(value: string) {
  switch (value) {
    case "PARTIALLY_RECONCILED":
      return "部分对账";
    case "REWORK_IN_PROGRESS":
      return "返工中";
    case "PENDING_RECONCILIATION_AFTER_REWORK":
      return "待重对账";
    case "RECONCILED":
      return "已对账";
    case "PENDING":
      return "待对账";
    default:
      return value;
  }
}

function formatReworkStatus(value: string) {
  switch (value) {
    case "IN_PROGRESS":
      return "返工中";
    case "RETURNED":
      return "已回厂";
    default:
      return value;
  }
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

function openPrintWindow(html: string) {
  const printWindow = window.open("", "_blank", "noopener,noreferrer");
  if (!printWindow) {
    throw new Error("浏览器阻止了打印窗口，请允许弹窗后重试");
  }
  printWindow.onload = () => {
    printWindow.print();
  };
  printWindow.document.open();
  printWindow.document.write(html);
  printWindow.document.close();
  printWindow.focus();
}

watch(
  () => form.taskNo,
  (taskNo) => {
    void loadSelectedTaskStages(taskNo);
  }
);

watch(outsourceFactoryFilterOptions, (options) => {
  if (reportFilters.outsourceFactory && !options.includes(reportFilters.outsourceFactory)) {
    reportFilters.outsourceFactory = "";
  }
});

watch(batchNoFilterOptions, (options) => {
  if (reportFilters.batchNo && !options.includes(reportFilters.batchNo)) {
    reportFilters.batchNo = "";
  }
});

watch(
  focusedTaskReports,
  (reports) => {
    const validReportNos = new Set(reports.map((report) => report.reportNo));
    selectedReportNos.value = selectedReportNos.value.filter((reportNo) => validReportNos.has(reportNo));
    failedBulkReportNos.value = failedBulkReportNos.value.filter((reportNo) => validReportNos.has(reportNo));
  },
  { immediate: true }
);

watch(
  () => form.taskNo,
  () => {
    resetBulkActionFeedback();
  }
);

onMounted(loadWorkbench);
</script>

<style scoped>
.production-notice {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.production-layout {
  display: grid;
  gap: 20px;
  grid-template-columns: minmax(0, 1.7fr) minmax(320px, 1fr);
  align-items: start;
}

.production-form {
  display: grid;
  gap: 8px;
}

.production-form__field {
  width: 100%;
}

.production-metrics {
  display: grid;
  gap: 12px;
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.production-task-meta {
  display: grid;
  gap: 6px;
  padding: 12px;
  border-radius: 12px;
  background: rgba(15, 23, 42, 0.04);
  color: var(--el-text-color-secondary);
}

.production-export-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.production-error {
  margin: 0;
  color: #c2410c;
}

.empty-cell {
  text-align: center;
  color: var(--el-text-color-secondary);
}

.rework-history {
  margin-top: 6px;
  display: grid;
  gap: 4px;
  color: var(--el-text-color-secondary);
  font-size: 12px;
}

.rework-history__item {
  line-height: 1.4;
}

.is-sub-stage td:first-child {
  padding-left: 28px;
}

.is-selected {
  background: rgba(59, 130, 246, 0.08);
}

.is-finance-release-target {
  background: rgba(16, 185, 129, 0.12);
}

.finance-release-pill--released {
  background: #dcfce7;
  color: #166534;
}

.finance-release-pill--pending {
  background: #fef3c7;
  color: #b45309;
}

@media (max-width: 1080px) {
  .production-layout {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 720px) {
  .production-metrics {
    grid-template-columns: 1fr;
  }
}
</style>
