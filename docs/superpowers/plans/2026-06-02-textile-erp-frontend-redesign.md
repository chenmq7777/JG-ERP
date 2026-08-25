# textile-erp 前端重设计 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 在不改动现有业务路由、权限模型和主要接口的前提下，重构 `frontend` 的壳层布局、首页、业务页和登录页，使界面更简洁、层级更清晰，并贴近 `art-design-pro` 的专业后台风格。

**Architecture:** 以 `theme.css` 提供统一的设计变量和页面骨架类名，`App.vue` 负责壳层导航与页头，具体页面在现有 `views` 内重排内容，不额外引入新的 UI 框架或复杂组件。逻辑层面仅新增一层轻量导航元数据模块，其他改动尽量留在模板与样式层，遵循 `KISS / DRY / YAGNI`。

**Tech Stack:** Vue 3、Vite、TypeScript、Element Plus、Vitest

**约束说明：** 根据仓库协作规则，本计划不安排 `git commit`、分支或 worktree 步骤，只覆盖代码修改与验证。

---

## 文件结构与职责映射

### 将修改的文件

- `frontend/src/App.vue`
  - 重构应用壳层，改成分组导航、统一页头和更稳定的内容容器。
- `frontend/src/styles/theme.css`
  - 提供浅灰蓝主题变量、布局骨架类、卡片/工具栏/登录页/响应式规范。
- `frontend/src/views/DashboardView.vue`
  - 首页改成“经营总览主区 + 待办辅区”的双区布局。
- `frontend/src/views/SalesOrdersView.vue`
  - 套用统一业务页模板，增加摘要卡和轻筛选区。
- `frontend/src/views/ProductionBoardView.vue`
  - 把当前零散卡片整理成统一摘要 + 主明细结构。
- `frontend/src/views/InventoryView.vue`
  - 增加顶部库存/质检摘要，保留表格为主内容。
- `frontend/src/views/FinanceView.vue`
  - 拉平嵌套卡片层级，统一利润摘要与分成表格样式。
- `frontend/src/views/UserAccountsView.vue`
  - 接入统一业务页骨架，并增加审核摘要卡。
- `frontend/src/views/AuthView.vue`
  - 重做登录页入口布局，但继续复用当前手机号/验证码交互逻辑。

### 将新增的文件

- `frontend/src/layout/navigation.ts`
  - 抽离导航分组、页面描述文案，避免 `App.vue` 内联大段静态配置。
- `frontend/src/layout/navigation.test.ts`
  - 为导航分组、扁平化结构和页面说明兜底测试。

### 现有测试文件

- `frontend/src/auth/access.test.ts`
  - 作为现有 Vitest 风格参考，不直接修改。

---

### Task 1: 抽离导航元数据并补齐结构测试

**Files:**
- Create: `frontend/src/layout/navigation.ts`
- Create: `frontend/src/layout/navigation.test.ts`
- Modify: `frontend/src/App.vue`

- [ ] **Step 1: 新建导航元数据测试，先定义预期结构**

```ts
import { describe, expect, it } from "vitest";
import {
  flattenNavigationSections,
  navigationSections,
  pageDescriptions
} from "./navigation";

describe("layout navigation", () => {
  it("按分组暴露首页、业务和系统菜单", () => {
    expect(navigationSections.map((section) => section.title)).toEqual([
      "Overview",
      "Business",
      "System"
    ]);
  });

  it("能把分组扁平化成现有权限过滤所需的菜单数组", () => {
    expect(flattenNavigationSections().map((item) => item.to)).toEqual([
      "/",
      "/sales",
      "/production",
      "/inventory",
      "/finance",
      "/accounts"
    ]);
  });

  it("为业务页提供稳定的页头描述文案", () => {
    expect(pageDescriptions["/"]).toContain("经营");
    expect(pageDescriptions["/sales"]).toContain("订单");
    expect(pageDescriptions["/accounts"]).toContain("审核");
  });
});
```

- [ ] **Step 2: 运行测试，确认它先失败**

Run:

```bash
npm run test -- src/layout/navigation.test.ts
```

Expected:

```text
FAIL  src/layout/navigation.test.ts
Error: Failed to load url ./navigation
```

- [ ] **Step 3: 新建导航元数据模块，承接分组菜单与页头说明**

```ts
import type { NavigationItem } from "../auth/access";

export interface NavigationSection {
  title: string;
  items: NavigationItem[];
}

export const navigationSections: NavigationSection[] = [
  {
    title: "Overview",
    items: [{ label: "经营总览", to: "/", roles: [] }]
  },
  {
    title: "Business",
    items: [
      { label: "销售订单", to: "/sales", roles: ["ADMIN", "SALES"] },
      { label: "生产跟单", to: "/production", roles: ["ADMIN", "MERCHANDISER"] },
      { label: "仓库质检", to: "/inventory", roles: ["ADMIN", "WAREHOUSE"] },
      { label: "财务利润", to: "/finance", roles: ["ADMIN", "FINANCE"] }
    ]
  },
  {
    title: "System",
    items: [{ label: "账户审核", to: "/accounts", roles: ["ADMIN"] }]
  }
];

export const pageDescriptions: Record<string, string> = {
  "/": "先看订单、生产、库存、利润，再看待处理提醒。",
  "/sales": "围绕接单、缺口和订单状态处理销售录入与跟进。",
  "/production": "聚焦任务推进、投料计划与加工进度。",
  "/inventory": "按缸号跟踪收货、质检和可用库存。",
  "/finance": "统一查看收入、成本、费用和利润分成。",
  "/accounts": "审核注册用户并分配角色、仓库权限。"
};

export function flattenNavigationSections() {
  return navigationSections.flatMap((section) => section.items);
}
```

- [ ] **Step 4: 让 `App.vue` 改用导航模块，但先不重写模板**

```ts
import { pageDescriptions, navigationSections } from "./layout/navigation";

const visibleNavigationSections = computed(() =>
  navigationSections
    .map((section) => ({
      ...section,
      items: buildVisibleNavigation(section.items, authStore.roles)
    }))
    .filter((section) => section.items.length > 0)
);

const pageDescription = computed(
  () => pageDescriptions[route.path] ?? "围绕接单、外协、入库、发货、核算的一体化流程"
);
```

- [ ] **Step 5: 重新运行测试，确认导航结构已经稳定**

Run:

```bash
npm run test -- src/layout/navigation.test.ts
```

Expected:

```text
PASS  src/layout/navigation.test.ts
3 passed
```

---

### Task 2: 重做壳层布局与全局主题骨架

**Files:**
- Modify: `frontend/src/App.vue`
- Modify: `frontend/src/styles/theme.css`

- [ ] **Step 1: 先把 `App.vue` 模板改成分组导航 + 统一页头结构**

```vue
<div v-else class="shell">
  <aside class="sidebar">
    <div class="brand">
      <span class="brand-mark">T</span>
      <div>
        <div class="brand-title">纺织外协 ERP</div>
        <div class="brand-subtitle">Textile Operations Console</div>
      </div>
    </div>

    <nav class="nav">
      <section
        v-for="section in visibleNavigationSections"
        :key="section.title"
        class="nav-group"
      >
        <div class="nav-group-title">{{ section.title }}</div>
        <RouterLink v-for="item in section.items" :key="item.to" :to="item.to" class="nav-link">
          {{ item.label }}
        </RouterLink>
      </section>
    </nav>
  </aside>

  <main class="main">
    <header class="page-hero panel">
      <div class="page-hero-copy">
        <div class="eyebrow">{{ route.meta.title ?? "OVERVIEW" }}</div>
        <h1>{{ pageTitle }}</h1>
        <p>{{ pageDescription }}</p>
      </div>
      <div class="topbar-actions">
        <div class="user-card">
          <strong>{{ authStore.displayName }}</strong>
          <span>{{ authStore.user?.roles.join(" / ") || "未分配角色" }}</span>
        </div>
        <el-button plain @click="handleLogout">退出登录</el-button>
      </div>
    </header>

    <section class="content">
      <RouterView />
    </section>
  </main>
</div>
```

- [ ] **Step 2: 把 `theme.css` 的暖色主题重写成浅灰蓝骨架，并补页面通用类**

```css
:root {
  color-scheme: light;
  --app-bg: #f3f6fb;
  --panel: #ffffff;
  --panel-muted: #f8fafc;
  --line: #dbe2ea;
  --line-strong: #cbd5e1;
  --ink: #0f172a;
  --subtle: #64748b;
  --accent: #2563eb;
  --accent-soft: #e8f0ff;
  --success-soft: #ecfdf3;
  --shadow-soft: 0 18px 36px rgba(15, 23, 42, 0.06);
}

body {
  margin: 0;
  font-family: "PingFang SC", "Microsoft YaHei", sans-serif;
  color: var(--ink);
  background:
    radial-gradient(circle at top right, rgba(37, 99, 235, 0.10), transparent 28%),
    linear-gradient(180deg, #f8fbff 0%, var(--app-bg) 100%);
}

.shell {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 248px minmax(0, 1fr);
}

.sidebar {
  padding: 24px 18px;
  border-right: 1px solid var(--line);
  background: linear-gradient(180deg, #f7f9fc 0%, #f1f5f9 100%);
}

.nav-group {
  display: grid;
  gap: 8px;
}

.nav-group-title {
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.08em;
  color: #94a3b8;
  text-transform: uppercase;
}

.nav-link {
  padding: 12px 14px;
  border: 1px solid transparent;
  border-radius: 14px;
  color: #334155;
  transition: all 0.2s ease;
}

.nav-link.router-link-active {
  background: var(--accent-soft);
  border-color: #bfdbfe;
  color: var(--accent);
  font-weight: 700;
}

.page-stack,
.dashboard-layout,
.summary-grid,
.workbench-toolbar {
  display: grid;
  gap: 16px;
}
```

- [ ] **Step 3: 补首页、业务页、登录页都会复用的布局类**

```css
.page-stack {
  gap: 18px;
}

.summary-grid {
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
}

.summary-card {
  display: grid;
  gap: 8px;
}

.summary-card .label {
  font-size: 12px;
  color: #94a3b8;
}

.summary-card .value {
  font-size: 30px;
  font-weight: 800;
  color: var(--ink);
}

.dashboard-layout {
  grid-template-columns: minmax(0, 1.55fr) minmax(260px, 0.9fr);
  align-items: start;
}

.workbench-toolbar {
  grid-template-columns: repeat(3, minmax(0, 1fr)) auto;
  align-items: center;
}

@media (max-width: 1100px) {
  .dashboard-layout {
    grid-template-columns: 1fr;
  }

  .workbench-toolbar {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 960px) {
  .shell {
    grid-template-columns: 1fr;
  }

  .sidebar {
    border-right: 0;
    border-bottom: 1px solid var(--line);
  }
}
```

- [ ] **Step 4: 跑现有权限测试，确认壳层改动没有影响基础逻辑**

Run:

```bash
npm run test -- src/auth/access.test.ts src/layout/navigation.test.ts
```

Expected:

```text
PASS  src/auth/access.test.ts
PASS  src/layout/navigation.test.ts
2 passed
```

---

### Task 3: 把首页改成“经营总览主区 + 待办辅区”

**Files:**
- Modify: `frontend/src/views/DashboardView.vue`
- Modify: `frontend/src/styles/theme.css`

- [ ] **Step 1: 先重排首页模板，建立 KPI、流程和待办的主次关系**

```vue
<template>
  <div class="page-stack">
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

          <table class="table-like">
            <thead>
              <tr>
                <th>阶段</th>
                <th>状态</th>
                <th>说明</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="row in workflowRows" :key="row.stage">
                <td>{{ row.stage }}</td>
                <td><span class="pill">{{ row.status }}</span></td>
                <td>{{ row.summary }}</td>
              </tr>
            </tbody>
          </table>
        </article>
      </div>

      <aside class="page-stack">
        <article class="panel">
          <div class="section-header">
            <div>
              <h3>待处理提醒</h3>
              <p class="muted">可见但不放大</p>
            </div>
          </div>
          <div class="alert-list">
            <div class="alert-item" v-for="item in todoItems" :key="item.label">
              <span>{{ item.label }}</span>
              <strong>{{ item.value }}</strong>
            </div>
          </div>
        </article>

        <article class="panel">
          <h3>常用入口</h3>
          <div class="shortcut-grid">
            <div class="shortcut-tile" v-for="item in shortcuts" :key="item">{{ item }}</div>
          </div>
        </article>
      </aside>
    </section>
  </div>
</template>
```

- [ ] **Step 2: 给首页补辅助数据与可复用小数组**

```ts
const todoItems = [
  { label: "待审核", value: 3 },
  { label: "待跟进", value: 7 },
  { label: "待入库", value: 5 },
  { label: "待结算", value: 2 }
];

const shortcuts = ["录入订单", "查看生产", "库存查询", "利润核算"];
```

- [ ] **Step 3: 为提醒列表和快捷入口补齐样式**

```css
.alert-list {
  display: grid;
  gap: 10px;
}

.alert-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 14px;
  border-radius: 14px;
  background: var(--panel-muted);
  border: 1px solid #e2e8f0;
}

.shortcut-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.shortcut-tile {
  padding: 12px;
  text-align: center;
  border-radius: 14px;
  background: var(--panel-muted);
  border: 1px solid #e2e8f0;
  color: #475569;
}
```

- [ ] **Step 4: 运行前端构建，确认首页模板与样式语法正常**

Run:

```bash
npm run build
```

Expected:

```text
✓ built in
```

---

### Task 4: 把销售、生产、仓库、财务页统一成平衡型工作区

**Files:**
- Modify: `frontend/src/views/SalesOrdersView.vue`
- Modify: `frontend/src/views/ProductionBoardView.vue`
- Modify: `frontend/src/views/InventoryView.vue`
- Modify: `frontend/src/views/FinanceView.vue`
- Modify: `frontend/src/styles/theme.css`

- [ ] **Step 1: 先把销售订单页改成统一模板**

```vue
<section class="page-stack">
  <header class="section-header">
    <div>
      <h2>销售订单</h2>
      <p class="muted">围绕接单、缺口和订单状态处理销售录入与跟进。</p>
    </div>
  </header>

  <section class="summary-grid">
    <article class="panel summary-card" v-for="card in summaryCards" :key="card.label">
      <div class="label">{{ card.label }}</div>
      <div class="value">{{ card.value }}</div>
      <div class="muted">{{ card.caption }}</div>
    </article>
  </section>

  <section class="panel workbench-toolbar">
    <div class="toolbar-chip">状态：已确认</div>
    <div class="toolbar-chip">客户：全部</div>
    <div class="toolbar-chip">SKU：全部</div>
    <el-button type="primary">新建订单</el-button>
  </section>

  <section class="panel">
    <table class="table-like">
      <thead>
        <tr>
          <th>订单号</th>
          <th>客户</th>
          <th>SKU</th>
          <th>下单数量</th>
          <th>单价</th>
          <th>状态</th>
        </tr>
      </thead>
      <tbody>
        <tr>
          <td>SO-001</td>
          <td>客户A</td>
          <td>SKU-FABRIC-001</td>
          <td>100</td>
          <td>50</td>
          <td><span class="pill">已确认</span></td>
        </tr>
      </tbody>
    </table>
  </section>
</section>
```

- [ ] **Step 2: 把生产跟单页从 3 个孤立卡片改成摘要 + 主明细**

```vue
<section class="page-stack">
  <header class="section-header">
    <div>
      <h2>生产跟单</h2>
      <p class="muted">聚焦任务推进、投料计划与加工进度。</p>
    </div>
  </header>

  <section class="summary-grid">
    <article class="panel summary-card" v-for="card in summaryCards" :key="card.label">
      <div class="label">{{ card.label }}</div>
      <div class="value">{{ card.value }}</div>
      <div class="muted">{{ card.caption }}</div>
    </article>
  </section>

  <section class="panel">
    <div class="section-header">
      <div>
        <h3>关键任务进展</h3>
        <p class="muted">按任务号查看当前跟单状态与费用摘要。</p>
      </div>
    </div>
    <table class="table-like">
      <thead>
        <tr>
          <th>任务号</th>
          <th>跟单员</th>
          <th>计划投料</th>
          <th>累计加工费</th>
          <th>状态</th>
        </tr>
      </thead>
      <tbody>
        <tr>
          <td>PT-001</td>
          <td>跟单员A</td>
          <td>64.80</td>
          <td>900</td>
          <td><span class="pill">跟进中</span></td>
        </tr>
      </tbody>
    </table>
  </section>
</section>
```

- [ ] **Step 3: 给仓库页补摘要卡，保留批次表为主内容**

```vue
<section class="page-stack">
  <header class="section-header">
    <div>
      <h2>仓库与质检</h2>
      <p class="muted">按缸号追踪收货、质检和可用库存。</p>
    </div>
  </header>

  <section class="summary-grid">
    <article class="panel summary-card" v-for="card in summaryCards" :key="card.label">
      <div class="label">{{ card.label }}</div>
      <div class="value">{{ card.value }}</div>
      <div class="muted">{{ card.caption }}</div>
    </article>
  </section>

  <section class="panel">
    <table class="table-like">
      <thead>
        <tr>
          <th>缸号</th>
          <th>仓库</th>
          <th>收货</th>
          <th>合格</th>
          <th>不合格</th>
          <th>可用库存</th>
        </tr>
      </thead>
      <tbody>
        <tr>
          <td>BATCH-NEW-001</td>
          <td>WH-FG</td>
          <td>60</td>
          <td>55</td>
          <td>5</td>
          <td><span class="pill">5</span></td>
        </tr>
      </tbody>
    </table>
  </section>
</section>
```

- [ ] **Step 4: 拉平财务页层级，避免“卡片里面再套卡片”**

```vue
<section class="page-stack">
  <header class="section-header">
    <div>
      <h2>财务利润</h2>
      <p class="muted">统一查看收入、成本、费用和利润分成。</p>
    </div>
  </header>

  <section class="summary-grid">
    <article class="panel summary-card">
      <div class="label">总收入</div>
      <div class="value">{{ totalRevenue }}</div>
    </article>
    <article class="panel summary-card">
      <div class="label">总成本</div>
      <div class="value">{{ totalCost }}</div>
    </article>
    <article class="panel summary-card">
      <div class="label">总费用</div>
      <div class="value">{{ totalExpense }}</div>
    </article>
    <article class="panel summary-card">
      <div class="label">净利润</div>
      <div class="value">{{ netProfit }}</div>
    </article>
  </section>

  <article class="panel">
    <h3>合伙人分成</h3>
    <table class="table-like">
      <thead>
        <tr>
          <th>合伙人</th>
          <th>分成比例</th>
          <th>分成金额</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="row in shareRows" :key="row.name">
          <td>{{ row.name }}</td>
          <td>{{ row.ratio }}</td>
          <td>{{ row.amount }}</td>
        </tr>
      </tbody>
    </table>
  </article>
</section>
```

- [ ] **Step 5: 为工具栏状态块补统一样式**

```css
.toolbar-chip {
  height: 40px;
  display: inline-flex;
  align-items: center;
  padding: 0 14px;
  border-radius: 12px;
  background: var(--panel-muted);
  border: 1px solid #e2e8f0;
  color: #475569;
}
```

- [ ] **Step 6: 运行构建，确认四个业务页模板能一起通过**

Run:

```bash
npm run build
```

Expected:

```text
✓ built in
```

---

### Task 5: 把账户审核页与登录页接入同一视觉系统

**Files:**
- Modify: `frontend/src/views/UserAccountsView.vue`
- Modify: `frontend/src/views/AuthView.vue`
- Modify: `frontend/src/styles/theme.css`

- [ ] **Step 1: 先给账户审核页增加摘要卡和统一外层骨架**

```vue
<section class="page-stack">
  <header class="section-header">
    <div>
      <h2>账户审核</h2>
      <p class="muted">审核手机号注册用户，分配角色与仓库权限后才能进入系统。</p>
    </div>
    <el-button @click="loadPendingUsers">刷新</el-button>
  </header>

  <section class="summary-grid">
    <article class="panel summary-card">
      <div class="label">待审核人数</div>
      <div class="value">{{ pendingUsers.length }}</div>
    </article>
    <article class="panel summary-card">
      <div class="label">当前状态</div>
      <div class="value">{{ loading ? "同步中" : "已更新" }}</div>
    </article>
  </section>

  <section class="panel">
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
  </section>

  <el-dialog v-model="approveDialogVisible" title="审核并分配角色" width="520px">
    <el-form :model="approveForm" label-position="top">
      <el-form-item label="手机号">
        <el-input :model-value="approveTarget?.phone ?? ''" disabled />
      </el-form-item>
      <el-form-item label="显示名称">
        <el-input v-model="approveForm.displayName" placeholder="例如：业务员甲 / 跟单员甲" />
      </el-form-item>
      <el-form-item label="角色">
        <el-select v-model="approveForm.roles" multiple placeholder="请选择角色" style="width: 100%">
          <el-option v-for="role in roleOptions" :key="role" :label="role" :value="role" />
        </el-select>
      </el-form-item>
      <el-form-item label="仓库权限">
        <el-select
          v-model="approveForm.warehouseCodes"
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
  </el-dialog>
</section>
```

- [ ] **Step 2: 把登录页改成“左侧说明区 + 右侧登录卡”但不动登录逻辑**

```vue
<div class="auth-layout">
  <section class="auth-hero">
    <div class="auth-badge">Textile ERP</div>
    <h1>让接单、生产、仓库、财务处在同一个视图里</h1>
    <p>使用统一工作台串起销售录单、生产跟单、缸号入库和利润核算。</p>
    <ul class="auth-points">
      <li>注册后需管理员审核并分配角色</li>
      <li>销售、跟单、仓库、财务按角色控制菜单与接口</li>
      <li>开发环境短信验证码走测试模式</li>
    </ul>
  </section>

  <section class="auth-panel">
    <el-card shadow="never" class="auth-card">
      <template #header>
        <div class="auth-card-header">
          <div>
            <h2>欢迎登录</h2>
            <p>使用手机号作为唯一账号标识</p>
          </div>
        </div>
      </template>

      <el-tabs v-model="activeTab" stretch>
        <el-tab-pane label="密码登录" name="password">
          <el-form :model="passwordForm" label-position="top" @submit.prevent="submitPasswordLogin">
            <el-form-item label="手机号">
              <el-input v-model="passwordForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="密码">
              <el-input v-model="passwordForm.password" show-password placeholder="请输入密码" />
            </el-form-item>
            <el-button type="primary" :loading="submitting" class="auth-submit" @click="submitPasswordLogin">
              登录
            </el-button>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="验证码登录" name="sms">
          <el-form :model="smsLoginForm" label-position="top" @submit.prevent="submitSmsLogin">
            <el-form-item label="手机号">
              <el-input v-model="smsLoginForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="验证码">
              <div class="auth-inline">
                <el-input v-model="smsLoginForm.smsCode" placeholder="请输入验证码" />
                <el-button :disabled="smsCooldown > 0" @click="sendLoginCode">
                  {{ smsCooldown > 0 ? `${smsCooldown}s 后重发` : "发送验证码" }}
                </el-button>
              </div>
            </el-form-item>
            <el-button type="primary" :loading="submitting" class="auth-submit" @click="submitSmsLogin">
              登录
            </el-button>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="手机号注册" name="register">
          <el-form :model="registerForm" label-position="top" @submit.prevent="submitRegister">
            <el-form-item label="手机号">
              <el-input v-model="registerForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="验证码">
              <div class="auth-inline">
                <el-input v-model="registerForm.smsCode" placeholder="请输入验证码" />
                <el-button :disabled="registerCooldown > 0" @click="sendRegisterCode">
                  {{ registerCooldown > 0 ? `${registerCooldown}s 后重发` : "发送验证码" }}
                </el-button>
              </div>
            </el-form-item>
            <el-form-item label="密码">
              <el-input v-model="registerForm.password" show-password placeholder="至少 8 位" />
            </el-form-item>
            <el-button type="primary" :loading="submitting" class="auth-submit" @click="submitRegister">
              注册并提交审核
            </el-button>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </section>
</div>
```

- [ ] **Step 3: 调整登录页样式，和主系统统一到浅灰蓝语义**

```css
.auth-layout {
  min-height: 100vh;
  display: grid;
  grid-template-columns: minmax(360px, 1.15fr) minmax(360px, 0.85fr);
  background:
    radial-gradient(circle at 15% 20%, rgba(37, 99, 235, 0.12), transparent 32%),
    linear-gradient(135deg, #f7f9fc 0%, #eef4fb 48%, #f8fbff 100%);
}

.auth-hero {
  padding: 72px 64px;
  align-content: center;
  gap: 20px;
}

.auth-card {
  border-radius: 24px;
  border-color: var(--line);
  box-shadow: var(--shadow-soft);
}
```

- [ ] **Step 4: 运行构建，确认登录页和审核页的模板没有破坏现有逻辑**

Run:

```bash
npm run build
```

Expected:

```text
✓ built in
```

---

### Task 6: 完成最终回归验证

**Files:**
- Modify: `frontend/src/App.vue`
- Modify: `frontend/src/styles/theme.css`
- Modify: `frontend/src/views/DashboardView.vue`
- Modify: `frontend/src/views/SalesOrdersView.vue`
- Modify: `frontend/src/views/ProductionBoardView.vue`
- Modify: `frontend/src/views/InventoryView.vue`
- Modify: `frontend/src/views/FinanceView.vue`
- Modify: `frontend/src/views/UserAccountsView.vue`
- Modify: `frontend/src/views/AuthView.vue`
- Create: `frontend/src/layout/navigation.ts`
- Create: `frontend/src/layout/navigation.test.ts`

- [ ] **Step 1: 跑全部单元测试**

Run:

```bash
npm run test
```

Expected:

```text
PASS  src/auth/access.test.ts
PASS  src/layout/navigation.test.ts
0 failed
```

- [ ] **Step 2: 跑生产构建**

Run:

```bash
npm run build
```

Expected:

```text
✓ built in
```

- [ ] **Step 3: 启动本地预览做人工验收**

Run:

```bash
npm run dev
```

Expected:

```text
Local:   http://localhost:5173/
```

- [ ] **Step 4: 逐页人工检查设计规格中的关键验收项**

Check:

```text
1. 首页第一眼先看到经营总览，待办只占辅区。
2. 左侧导航已按 Overview / Business / System 分组。
3. 销售、生产、仓库、财务、账户审核都变成“标题说明 + 摘要卡 + 主内容”的统一骨架。
4. 登录页已是正式系统入口，而不是单纯测试页。
5. 窄屏下首页和登录页没有出现横向溢出。
```

---

## 覆盖性复核

1. 设计稿里的 `A` 风格、首页优先级、业务页平衡型模板、登录页重构，都有对应任务。
2. 计划没有引入图表库、暗黑模式、多主题等超范围实现。
3. 计划把逻辑测试集中在新加的导航元数据层，其余以构建和人工验收兜底，符合当前仓库测试基础设施的现实情况。
