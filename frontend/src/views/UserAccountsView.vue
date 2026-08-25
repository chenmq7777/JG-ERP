<template>
  <section class="page-stack balanced-workspace">
    <header class="section-header">
      <div>
        <h2>账户管理</h2>
        <p class="muted">统一处理待审核注册账号与已激活账号的角色、仓库权限维护。</p>
      </div>
      <el-button @click="loadPageData">刷新</el-button>
    </header>

    <section class="summary-grid">
      <article class="panel summary-card">
        <div class="label">待审核人数</div>
        <div class="value">{{ pendingTotal }}</div>
      </article>
      <article class="panel summary-card">
        <div class="label">已管理账号</div>
        <div class="value">{{ managedTotal }}</div>
      </article>
      <article class="panel summary-card">
        <div class="label">当前状态</div>
        <div class="value">{{ loadStatusText }}</div>
        <div class="muted">{{ loadStatusDetail }}</div>
      </article>
    </section>

    <section v-if="showOverview" class="panel">
      <header class="section-header">
        <div>
          <h3>账户总览</h3>
          <p class="muted">通过二级导航分别进入待审核账号和已管理账号列表，当前页保留概要信息与状态反馈。</p>
        </div>
      </header>
      <div class="sales-order-meta">
        <div>待审核账号：分页查看新注册待审批手机号</div>
        <div>已管理账号：分页维护角色、仓库权限和账号状态</div>
      </div>
    </section>

    <section v-if="showPendingUsers" class="panel">
      <div class="subsection-header">
        <div>
          <h3>待审核账号</h3>
          <p class="muted">新注册手机号需审核通过并分配角色后才能登录系统。</p>
        </div>
      </div>
      <div class="table-scroll">
        <el-table :data="pendingUsers" v-loading="loading" empty-text="暂无待审核用户">
          <el-table-column prop="phone" label="手机号" min-width="160" />
          <el-table-column prop="status" label="状态" width="140" />
          <el-table-column prop="createdAt" label="提交时间" min-width="180" />
          <el-table-column label="操作" width="260">
            <template #default="{ row }">
              <div class="table-actions">
                <el-button type="primary" link @click="openApproveDialog(row)">审核通过</el-button>
                <el-button type="danger" link @click="rejectUser(row.id)">驳回</el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <el-pagination
        class="list-pagination"
        layout="total, sizes, prev, pager, next"
        :total="pendingTotal"
        :current-page="pendingCurrentPage"
        :page-size="pendingPageSize"
        :page-sizes="[10, 20, 50]"
        @current-change="handlePendingCurrentPageChange"
        @size-change="handlePendingPageSizeChange"
      />
    </section>

    <section v-if="showManagedUsers" class="panel">
      <div class="subsection-header">
        <div>
          <h3>已管理账号</h3>
          <p class="muted">可编辑已激活账号的显示名称、角色集合与仓库权限，用于解绑角色后再删除角色。</p>
        </div>
      </div>
      <div class="table-scroll">
        <el-table :data="managedUsers" v-loading="loading" empty-text="暂无已管理账号">
          <el-table-column prop="phone" label="手机号" min-width="160" />
          <el-table-column prop="displayName" label="显示名称" min-width="160" />
          <el-table-column prop="status" label="状态" width="120" />
          <el-table-column label="角色" min-width="220">
            <template #default="{ row }">
              <div class="tag-list">
                <el-tag v-for="role in row.roles" :key="role" size="small">{{ role }}</el-tag>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="仓库权限" min-width="180">
            <template #default="{ row }">
              <div v-if="row.warehouseCodes.length > 0" class="tag-list">
                <el-tag
                  v-for="warehouseCode in row.warehouseCodes"
                  :key="warehouseCode"
                  size="small"
                  type="info"
                >
                  {{ warehouseCode }}
                </el-tag>
              </div>
              <span v-else class="muted">无</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <div class="table-actions">
                <el-button
                  v-if="!row.roles.includes('ADMIN')"
                  type="primary"
                  link
                  @click="openEditDialog(row)"
                >
                  编辑角色
                </el-button>
                <el-button
                  v-if="!row.roles.includes('ADMIN') && row.status === 'ACTIVE'"
                  type="danger"
                  link
                  :loading="statusActionUserId === row.id"
                  @click="changeManagedUserStatus(row, 'disable')"
                >
                  停用
                </el-button>
                <el-button
                  v-else-if="!row.roles.includes('ADMIN') && row.status === 'DISABLED'"
                  type="success"
                  link
                  :loading="statusActionUserId === row.id"
                  @click="changeManagedUserStatus(row, 'enable')"
                >
                  启用
                </el-button>
                <span v-else class="muted">系统管理员</span>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <el-pagination
        class="list-pagination"
        layout="total, sizes, prev, pager, next"
        :total="managedTotal"
        :current-page="managedCurrentPage"
        :page-size="managedPageSize"
        :page-sizes="[10, 20, 50]"
        @current-change="handleManagedCurrentPageChange"
        @size-change="handleManagedPageSizeChange"
      />
    </section>

    <el-dialog v-model="assignmentDialogVisible" :title="dialogTitle" width="520px">
      <el-form :model="assignmentForm" label-position="top">
        <el-form-item label="手机号">
          <el-input :model-value="assignmentTarget?.phone ?? ''" disabled />
        </el-form-item>
        <el-form-item label="显示名称">
          <el-input v-model="assignmentForm.displayName" placeholder="例如：业务员甲 / 跟单员甲" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="assignmentForm.roleCodes" multiple placeholder="请选择角色" style="width: 100%">
            <el-option
              v-for="role in roleOptions"
              :key="role.code"
              :label="`${role.name} (${role.code})`"
              :value="role.code"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="仓库权限">
          <el-select
            v-model="assignmentForm.warehouseCodes"
            multiple
            filterable
            allow-create
            default-first-option
            placeholder="仓库角色可录入多个仓库编码"
            style="width: 100%"
          >
            <el-option label="WH-FG" value="WH-FG" />
          </el-select>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="assignmentDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitAssignment">
          {{ submitButtonText }}
        </el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup lang="ts">
import { ElMessage, ElMessageBox } from "element-plus";
import { computed, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import {
  approvePendingUser,
  disableManagedUser,
  enableManagedUser,
  fetchManagedUsersPage,
  fetchPendingUsersPage,
  fetchRoles,
  rejectPendingUser,
  updateManagedUserAssignment
} from "../api/client";
import type { ManagedUser, PendingUser, RoleCode, RoleSummary } from "../auth/types";

type LoadState = "loading" | "success" | "error";
type AssignmentMode = "approve" | "edit";

const route = useRoute();
const router = useRouter();
const roleOptions = ref<RoleSummary[]>([]);
const activeChildPath = computed(() => route.path);

const pendingUsers = ref<PendingUser[]>([]);
const managedUsers = ref<ManagedUser[]>([]);
const pendingCurrentPage = ref(1);
const pendingPageSize = ref(20);
const pendingTotal = ref(0);
const managedCurrentPage = ref(1);
const managedPageSize = ref(20);
const managedTotal = ref(0);
const loading = ref(false);
const loadState = ref<LoadState>("loading");
const lastError = ref("");
const lastUpdatedAt = ref<number | null>(null);
const submitting = ref(false);
const statusActionUserId = ref<number | null>(null);
const assignmentDialogVisible = ref(false);
const assignmentMode = ref<AssignmentMode>("approve");
const assignmentTarget = ref<{ id: number; phone: string } | null>(null);
const assignmentForm = ref({
  displayName: "",
  roleCodes: [] as RoleCode[],
  warehouseCodes: [] as string[]
});

const loadStatusText = computed(() => {
  switch (loadState.value) {
    case "error":
      return "同步失败";
    case "success":
      return "已更新";
    default:
      return "同步中";
  }
});

const dialogTitle = computed(() =>
  assignmentMode.value === "approve" ? "审核并分配角色" : "编辑账号角色"
);

const submitButtonText = computed(() =>
  assignmentMode.value === "approve" ? "提交审核" : "保存更新"
);

const loadStatusDetail = computed(() => {
  if (loadState.value === "error") {
    return lastError.value || "待审核用户同步失败";
  }

  if (lastUpdatedAt.value !== null) {
    return `上次更新：${formatTimestamp(lastUpdatedAt.value)}`;
  }

  return "正在从服务端获取待审核账户";
});

const showOverview = computed(() => activeChildPath.value === "/accounts/overview");
const showPendingUsers = computed(() => activeChildPath.value === "/accounts/pending-users");
const showManagedUsers = computed(() => activeChildPath.value === "/accounts/managed-users");

async function loadPageData(options: { syncFromRoute?: boolean } = {}) {
  loading.value = true;
  loadState.value = "loading";
  lastError.value = "";
  try {
    if (options.syncFromRoute !== false) {
      syncPageStateFromRoute();
    }
    const [nextPendingUsers, nextManagedUsers] = await Promise.all([
      fetchPendingUsersPage({
        page: pendingCurrentPage.value,
        size: pendingPageSize.value
      }),
      fetchManagedUsersPage({
        page: managedCurrentPage.value,
        size: managedPageSize.value
      })
    ]);
    pendingUsers.value = nextPendingUsers.items;
    managedUsers.value = nextManagedUsers.items;
    pendingTotal.value = nextPendingUsers.total;
    managedTotal.value = nextManagedUsers.total;
    updateRoutePageState();
    lastUpdatedAt.value = Date.now();
    loadState.value = "success";
  } catch (error) {
    const message = readError(error);
    lastError.value = message;
    loadState.value = "error";
    ElMessage.error(message);
  } finally {
    loading.value = false;
  }
}

function syncPageStateFromRoute() {
  pendingCurrentPage.value = normalizePositiveInteger(route.query.pendingPage, 1);
  pendingPageSize.value = normalizePositiveInteger(route.query.pendingSize, 20);
  managedCurrentPage.value = normalizePositiveInteger(route.query.managedPage, 1);
  managedPageSize.value = normalizePositiveInteger(route.query.managedSize, 20);
}

function updateRoutePageState() {
  void router.replace({
    query: {
      ...route.query,
      pendingPage: String(pendingCurrentPage.value),
      pendingSize: String(pendingPageSize.value),
      managedPage: String(managedCurrentPage.value),
      managedSize: String(managedPageSize.value)
    }
  });
}

function handlePendingCurrentPageChange(page: number) {
  pendingCurrentPage.value = page;
  updateRoutePageState();
  void loadPageData({ syncFromRoute: false });
}

function handlePendingPageSizeChange(size: number) {
  pendingPageSize.value = size;
  pendingCurrentPage.value = 1;
  updateRoutePageState();
  void loadPageData({ syncFromRoute: false });
}

function handleManagedCurrentPageChange(page: number) {
  managedCurrentPage.value = page;
  updateRoutePageState();
  void loadPageData({ syncFromRoute: false });
}

function handleManagedPageSizeChange(size: number) {
  managedPageSize.value = size;
  managedCurrentPage.value = 1;
  updateRoutePageState();
  void loadPageData({ syncFromRoute: false });
}

async function loadRoleOptions() {
  try {
    const roles = await fetchRoles();
    roleOptions.value = roles
      .filter((role) => role.status === "ACTIVE")
      .map((role) => ({ code: role.code, name: role.name }));
  } catch (error) {
    ElMessage.error(readError(error));
  }
}

function openApproveDialog(user: PendingUser) {
  assignmentMode.value = "approve";
  assignmentTarget.value = { id: user.id, phone: user.phone };
  assignmentForm.value.displayName = "";
  assignmentForm.value.roleCodes = [];
  assignmentForm.value.warehouseCodes = [];
  assignmentDialogVisible.value = true;
}

function openEditDialog(user: ManagedUser) {
  assignmentMode.value = "edit";
  assignmentTarget.value = { id: user.id, phone: user.phone };
  assignmentForm.value.displayName = user.displayName ?? "";
  assignmentForm.value.roleCodes = [...user.roles];
  assignmentForm.value.warehouseCodes = [...user.warehouseCodes];
  assignmentDialogVisible.value = true;
}

async function submitAssignment() {
  if (!assignmentTarget.value) {
    return;
  }

  submitting.value = true;
  try {
    const payload = {
      displayName: assignmentForm.value.displayName,
      roleCodes: assignmentForm.value.roleCodes,
      warehouseCodes: assignmentForm.value.warehouseCodes
    };
    if (assignmentMode.value === "approve") {
      await approvePendingUser(assignmentTarget.value.id, payload);
      ElMessage.success("审核通过");
    } else {
      await updateManagedUserAssignment(assignmentTarget.value.id, payload);
      ElMessage.success("账号权限已更新");
    }
    assignmentDialogVisible.value = false;
    await loadPageData();
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    submitting.value = false;
  }
}

async function rejectUser(userId: number) {
  try {
    await rejectPendingUser(userId);
    ElMessage.success("已驳回");
    await loadPageData();
  } catch (error) {
    ElMessage.error(readError(error));
  }
}

async function changeManagedUserStatus(
  user: ManagedUser,
  action: "disable" | "enable"
) {
  const copy = action === "disable" ? "停用" : "启用";
  try {
    await ElMessageBox.confirm(
      `确定${copy}账号“${user.displayName ?? user.phone}”吗？`,
      `${copy}账号`,
      {
        type: action === "disable" ? "warning" : "info",
        confirmButtonText: copy,
        cancelButtonText: "取消"
      }
    );
  } catch {
    return;
  }

  statusActionUserId.value = user.id;
  try {
    if (action === "disable") {
      await disableManagedUser(user.id);
      ElMessage.success("账号已停用");
    } else {
      await enableManagedUser(user.id);
      ElMessage.success("账号已启用");
    }
    await loadPageData();
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    statusActionUserId.value = null;
  }
}

function readError(error: unknown) {
  if (typeof error === "object" && error !== null && "response" in error) {
    const response = (error as { response?: { data?: { message?: string } } }).response;
    return response?.data?.message ?? "请求失败";
  }
  if (error instanceof Error) {
    return error.message;
  }
  return "请求失败";
}

function formatTimestamp(timestamp: number) {
  return new Date(timestamp).toLocaleString("zh-CN", {
    hour12: false
  });
}

function normalizePositiveInteger(value: unknown, fallback: number) {
  const parsed = Number(value);
  return Number.isFinite(parsed) && parsed > 0 ? parsed : fallback;
}

onMounted(async () => {
  await Promise.all([loadPageData(), loadRoleOptions()]);
});
</script>

<style scoped>
.subsection-header {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  align-items: flex-start;
  margin-bottom: 16px;
}

.subsection-header h3 {
  margin: 0 0 6px;
}

.tag-list {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}
</style>
