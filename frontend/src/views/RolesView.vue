<template>
  <div class="grid role-layout">
    <section v-if="showOverview" class="panel">
      <div class="section-header">
        <div>
          <h2>角色总览</h2>
          <p class="muted">通过二级导航进入角色列表分页页，当前页仅保留概要说明与权限配置入口说明。</p>
        </div>
      </div>
      <div class="role-summary">
        <div class="muted">当前能力</div>
        <h3>角色列表与权限树</h3>
        <p class="muted">角色分页列表、权限抽屉和新建角色表单都已挂到该模块子页结构下。</p>
      </div>
    </section>

    <section v-if="showRoles" class="panel">
      <div class="section-header">
        <div>
          <h2>角色管理</h2>
          <p class="muted">管理员可以新增自定义角色，并为角色分配菜单、路由和接口权限。</p>
        </div>
        <el-button type="primary" @click="openCreateDialog">新建角色</el-button>
      </div>

      <div class="table-scroll">
        <el-table :data="roles" v-loading="loading" empty-text="暂无角色">
          <el-table-column prop="name" label="角色名称" min-width="160" />
          <el-table-column prop="code" label="角色编码" min-width="160" />
          <el-table-column prop="status" label="状态" width="120" />
          <el-table-column label="权限数" width="120">
            <template #default="{ row }">
              {{ row.permissionCodes.length }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="220">
            <template #default="{ row }">
              <div class="role-row-actions">
                <el-button type="primary" link @click="openPermissionPanel(row)">
                  {{ row.isSystem ? "查看权限" : "分配权限" }}
                </el-button>
                <el-button
                  v-if="!row.isSystem"
                  type="danger"
                  link
                  :loading="deletingRoleCode === row.code"
                  @click="confirmDeleteRole(row)"
                >
                  删除
                </el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>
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

    <el-drawer
      v-model="permissionDrawerVisible"
      :title="selectedRole ? `${selectedRole.isSystem ? '查看' : '配置'}角色权限` : '角色权限'"
      size="560px"
    >
      <template v-if="selectedRole">
        <div class="role-summary">
          <div class="muted">当前角色</div>
          <h3>{{ selectedRole.name }} ({{ selectedRole.code }})</h3>
          <p class="muted">{{ selectedRole.description || "暂无角色说明" }}</p>
          <p v-if="selectedRole.isSystem" class="muted">
            系统内置角色只读，当前页面仅展示其权限，不支持修改。
          </p>
        </div>

        <div class="permission-groups">
          <section
            v-for="group in permissionGroups"
            :key="group.code"
            class="permission-group"
          >
            <h4>{{ group.name }}</h4>
            <div class="permission-list">
              <label
                v-for="entry in group.entries"
                :key="entry.code"
                class="permission-option"
                :style="{ paddingLeft: `${entry.depth * 18 + 14}px` }"
              >
                <span class="permission-row">
                  <input
                    type="checkbox"
                    :checked="selectedPermissionCodes.includes(entry.code)"
                    :disabled="selectedRole.isSystem"
                    @change="handlePermissionToggle(entry.code, $event)"
                  />
                  <span class="permission-copy">
                    <strong>{{ entry.name }}</strong>
                    <small>{{ entry.code }} · {{ entry.type }}</small>
                  </span>
                </span>
              </label>
            </div>
          </section>
        </div>

        <div class="role-actions">
          <el-button
            type="primary"
            :disabled="selectedRole.isSystem"
            :loading="savingPermissions"
            @click="savePermissions"
          >
            保存权限
          </el-button>
        </div>
      </template>
    </el-drawer>

    <el-dialog v-model="createDialogVisible" title="新建角色" width="520px">
      <el-form :model="createForm" label-position="top">
        <el-form-item label="角色编码">
          <el-input v-model="createForm.code" placeholder="例如：SALES_MANAGER" />
        </el-form-item>
        <el-form-item label="角色名称">
          <el-input v-model="createForm.name" placeholder="例如：销售主管" />
        </el-form-item>
        <el-form-item label="角色说明">
          <el-input
            v-model="createForm.description"
            type="textarea"
            :rows="3"
            placeholder="请描述该角色的职责范围"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="creating" @click="submitCreateRole">
          创建角色
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ElMessage, ElMessageBox } from "element-plus";
import { computed, onMounted, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import {
  assignRolePermissions,
  createRole,
  deleteRole as deleteRoleApi,
  fetchPermissionTree,
  fetchRolesPage
} from "../api/client";
import type { PermissionTreeNode, RoleDetail } from "../auth/types";

interface PermissionEntry {
  code: string;
  name: string;
  type: string;
  depth: number;
}

const route = useRoute();
const router = useRouter();
const activeChildPath = computed(() => route.path);
const roles = ref<RoleDetail[]>([]);
const currentPage = ref(1);
const pageSize = ref(20);
const total = ref(0);
const permissionTree = ref<PermissionTreeNode[]>([]);
const loading = ref(false);
const creating = ref(false);
const savingPermissions = ref(false);
const permissionDrawerVisible = ref(false);
const createDialogVisible = ref(false);
const deletingRoleCode = ref("");
const selectedRoleCode = ref("");
const selectedPermissionCodes = ref<string[]>([]);
const createForm = ref({
  code: "",
  name: "",
  description: ""
});

const selectedRole = computed(
  () => roles.value.find((role) => role.code === selectedRoleCode.value) ?? null
);

const permissionGroups = computed(() =>
  permissionTree.value.map((node) => ({
    code: node.code,
    name: node.name,
    entries: flattenPermissionEntries(node)
  }))
);

const showOverview = computed(() => activeChildPath.value === "/roles/overview");
const showRoles = computed(() => activeChildPath.value === "/roles/roles");

function flattenPermissionEntries(
  node: PermissionTreeNode,
  depth = 0
): PermissionEntry[] {
  return [
    {
      code: node.code,
      name: node.name,
      type: node.type,
      depth
    },
    ...node.children.flatMap((child) =>
      flattenPermissionEntries(child, depth + 1)
    )
  ];
}

async function loadPageData(options: { syncFromRoute?: boolean } = {}) {
  loading.value = true;
  try {
    if (options.syncFromRoute !== false) {
      syncPageStateFromRoute();
    }
    const [nextRoles, nextPermissionTree] = await Promise.all([
      fetchRolesPage({
        page: currentPage.value,
        size: pageSize.value
      }),
      fetchPermissionTree()
    ]);
    roles.value = nextRoles.items;
    total.value = nextRoles.total;
    permissionTree.value = nextPermissionTree;
    updateRoutePageState();
    syncSelectedRoleState();
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    loading.value = false;
  }
}

function syncPageStateFromRoute() {
  currentPage.value = normalizePositiveInteger(route.query.page, 1);
  pageSize.value = normalizePositiveInteger(route.query.size, 20);
}

function updateRoutePageState() {
  void router.replace({
    query: {
      ...route.query,
      page: String(currentPage.value),
      size: String(pageSize.value)
    }
  });
}

function handleCurrentPageChange(page: number) {
  currentPage.value = page;
  updateRoutePageState();
  void loadPageData({ syncFromRoute: false });
}

function handlePageSizeChange(size: number) {
  pageSize.value = size;
  currentPage.value = 1;
  updateRoutePageState();
  void loadPageData({ syncFromRoute: false });
}

function openCreateDialog() {
  createForm.value = {
    code: "",
    name: "",
    description: ""
  };
  createDialogVisible.value = true;
}

async function submitCreateRole() {
  creating.value = true;
  try {
    const createdRole = await createRole(createForm.value);
    roles.value = [...roles.value, createdRole];
    createDialogVisible.value = false;
    openPermissionPanel(createdRole);
    ElMessage.success("角色已创建");
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    creating.value = false;
  }
}

function openPermissionPanel(role: RoleDetail) {
  selectedRoleCode.value = role.code;
  selectedPermissionCodes.value = [...role.permissionCodes];
  permissionDrawerVisible.value = true;
}

function handlePermissionToggle(permissionCode: string, event: Event) {
  const checked = (event.target as HTMLInputElement | null)?.checked ?? false;
  const nextCodes = new Set(selectedPermissionCodes.value);
  if (checked) {
    nextCodes.add(permissionCode);
  } else {
    nextCodes.delete(permissionCode);
  }
  selectedPermissionCodes.value = Array.from(nextCodes);
}

async function savePermissions() {
  if (!selectedRole.value || selectedRole.value.isSystem) {
    return;
  }

  savingPermissions.value = true;
  try {
    const updatedRole = await assignRolePermissions(
      selectedRole.value.code,
      selectedPermissionCodes.value
    );
    roles.value = roles.value.map((role) =>
      role.code === updatedRole.code ? updatedRole : role
    );
    openPermissionPanel(updatedRole);
    ElMessage.success("权限已更新");
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    savingPermissions.value = false;
  }
}

async function confirmDeleteRole(role: RoleDetail) {
  if (role.isSystem) {
    return;
  }

  try {
    await ElMessageBox.confirm(
      `确定删除角色“${role.name}”吗？如果该角色已分配给用户，将无法删除。`,
      "删除角色",
      {
        type: "warning",
        confirmButtonText: "删除",
        cancelButtonText: "取消"
      }
    );
  } catch {
    return;
  }

  deletingRoleCode.value = role.code;
  try {
    await deleteRoleApi(role.code);
    roles.value = roles.value.filter((item) => item.code !== role.code);
    if (selectedRoleCode.value === role.code) {
      selectedRoleCode.value = "";
      selectedPermissionCodes.value = [];
      permissionDrawerVisible.value = false;
    }
    ElMessage.success("角色已删除");
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    deletingRoleCode.value = "";
  }
}

function syncSelectedRoleState() {
  if (!selectedRoleCode.value) {
    selectedPermissionCodes.value = [];
    return;
  }

  if (!selectedRole.value) {
    selectedRoleCode.value = "";
    selectedPermissionCodes.value = [];
    permissionDrawerVisible.value = false;
    return;
  }

  selectedPermissionCodes.value = [...selectedRole.value.permissionCodes];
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

function normalizePositiveInteger(value: unknown, fallback: number) {
  const parsed = Number(value);
  return Number.isFinite(parsed) && parsed > 0 ? parsed : fallback;
}

onMounted(loadPageData);
</script>

<style scoped>
.role-layout {
  grid-template-columns: minmax(0, 1fr);
  align-items: start;
}

.role-row-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.role-summary {
  display: grid;
  gap: 8px;
  margin-bottom: 18px;
}

.role-summary h3 {
  margin: 0;
}

.permission-groups {
  display: grid;
  gap: 14px;
}

.permission-group {
  border: 1px solid rgba(31, 41, 55, 0.08);
  border-radius: 18px;
  padding: 16px;
  background: rgba(255, 253, 248, 0.8);
}

.permission-group h4 {
  margin: 0 0 12px;
}

.permission-list {
  display: grid;
  gap: 10px;
}

.permission-option {
  display: block;
  padding: 12px 14px;
  border: 1px solid rgba(31, 41, 55, 0.08);
  border-radius: 14px;
  background: #fff;
}

.permission-row {
  display: flex;
  gap: 10px;
  align-items: flex-start;
}

.permission-copy {
  display: grid;
  gap: 4px;
}

.permission-copy small {
  color: var(--subtle);
}

.role-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}
</style>
