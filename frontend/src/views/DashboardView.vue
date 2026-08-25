<template>
  <div class="page-stack">
    <div v-if="summaryNotice" class="dashboard-summary-note">
      <span class="pill">{{ summaryNotice.label }}</span>
      <span class="muted">{{ summaryNotice.message }}</span>
    </div>

    <section class="summary-grid">
      <article class="panel summary-card" v-for="card in cards" :key="card.label">
        <div class="label">{{ card.label }}</div>
        <div class="value">{{ card.value }}</div>
        <div class="muted">{{ card.caption }}</div>
      </article>
    </section>

    <section class="dashboard-layout">
      <div class="page-stack">
        <article class="panel">
          <div class="section-header">
            <div>
              <h2>业务闭环</h2>
              <p class="muted">先处理主流程，再看辅助提醒。</p>
            </div>
            <span class="pill">经营主区</span>
          </div>

          <div class="table-scroll">
            <table class="table-like">
              <thead>
                <tr>
                  <th>阶段</th>
                  <th>状态</th>
                  <th>说明</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="row in workflowStages" :key="row.stage">
                  <td>{{ row.stage }}</td>
                  <td><span class="pill">{{ row.status }}</span></td>
                  <td>{{ row.summary }}</td>
                </tr>
                <tr v-if="workflowStages.length === 0">
                  <td colspan="3" class="empty-cell">当前没有可展示的流程状态</td>
                </tr>
              </tbody>
            </table>
          </div>
        </article>
      </div>

      <aside class="page-stack">
        <article class="panel">
          <div class="section-header">
            <div>
              <h3>待处理提醒</h3>
              <p class="muted">{{ todoNotice }}</p>
            </div>
          </div>
          <div class="dashboard-alert-list alert-list">
            <div class="dashboard-alert-item alert-item" v-for="item in todoItems" :key="item.label">
              <span>{{ item.label }}</span>
              <strong>{{ item.value }}</strong>
            </div>
            <div v-if="todoItems.length === 0" class="muted">当前没有待处理提醒</div>
          </div>
        </article>

        <article class="panel">
          <h3>常用入口</h3>
          <div class="dashboard-shortcut-grid shortcut-grid">
            <div class="dashboard-shortcut-tile shortcut-tile" v-for="item in shortcuts" :key="item">
              {{ item }}
            </div>
          </div>
        </article>
      </aside>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import { fetchDashboardSummary, type DashboardSummary } from "../api/client";

const summary = ref<DashboardSummary | null>(null);
const summaryState = ref<"loading" | "live" | "error">("loading");

const shortcuts = ["录入订单", "查看生产", "库存查询", "利润核算"];

const summaryNotice = computed(() => {
  if (summaryState.value === "loading") {
    return { label: "经营数据加载中", message: "首页指标正在请求接口数据。" };
  }

  if (summaryState.value === "error") {
    return {
      label: "无法获取经营数据",
      message: "首页指标暂时不可用，请稍后重试或检查接口状态。"
    };
  }

  return null;
});

const cards = computed(() => [
  { label: "销售订单", value: summary.value?.salesOrders ?? "—", caption: "当前已进入系统的订单数" },
  {
    label: "生产任务",
    value: summary.value?.productionTasks ?? "—",
    caption: "待跟进或已完成的生产任务"
  },
  {
    label: "财务凭证",
    value: summary.value?.journalEntries ?? "—",
    caption: "业务自动形成的会计凭证数"
  },
  { label: "现货库存", value: summary.value?.availableQty ?? "—", caption: "当前可用库存数量" }
]);

const workflowStages = computed(() => summary.value?.workflowStages ?? []);

const todoNotice = computed(() => {
  if (summaryState.value === "error") {
    return "待办汇总暂不可用，请稍后重试。";
  }

  if (summaryState.value === "live") {
    return todoItems.value.length > 0 ? "当前提醒直接来自各业务工作台的真实汇总。" : "当前没有待处理提醒。";
  }

  return "正在汇总各业务环节待办。";
});

const todoItems = computed(() => summary.value?.todoItems ?? []);

onMounted(async () => {
  summaryState.value = "loading";
  try {
    summary.value = await fetchDashboardSummary();
    summaryState.value = "live";
  } catch {
    summary.value = null;
    summaryState.value = "error";
  }
});
</script>

<style scoped>
.dashboard-summary-note {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.empty-cell {
  text-align: center;
  color: var(--el-text-color-secondary);
}
</style>
