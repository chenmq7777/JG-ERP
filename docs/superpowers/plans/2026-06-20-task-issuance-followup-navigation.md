# 任务下达后续追踪联动 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 让老板在任务下达页查看已下达记录时，能直接跳转到生产跟单、仓库质检、理单发货三个后续环节，并自动聚焦对应任务或订单。

**Architecture:** 复用现有前端路由和工作台筛选能力，不新增后端接口。任务下达页负责发出明确的查询参数，下游三个页面负责读取路由参数、同步当前选中项和本地筛选状态，形成最小闭环的跨页追踪体验。

**Tech Stack:** Vue 3、TypeScript、Vue Router、Vitest、Vue Test Utils

---

### Task 1: 补任务下达页跨页追踪入口

**Files:**
- Modify: `frontend/src/views/TaskIssuanceView.vue`
- Test: `frontend/src/views/taskIssuanceView.test.ts`

- [ ] 在下达详情卡片中增加“去生产跟单 / 去仓库质检 / 去理单发货”入口，按钮只在存在对应 `taskNo / salesOrderNo` 时可用。
- [ ] 引入 `useRouter`，封装三个跳转函数，统一透传 `taskNo` 或 `orderNo` 查询参数。
- [ ] 补源码断言测试，验证任务下达页包含新的追踪按钮文案、`useRouter` 和对应 `router.push` 查询参数。

### Task 2: 让生产与仓库页响应任务号下钻

**Files:**
- Modify: `frontend/src/views/ProductionBoardView.vue`
- Modify: `frontend/src/views/InventoryView.vue`
- Create/Modify: `frontend/src/views/InventoryView.runtime.test.ts`
- Test: `frontend/src/views/ProductionBoardView.runtime.test.ts`

- [ ] 生产跟单页引入 `useRoute`，在工作台加载后优先读取 `route.query.taskNo` 并选中对应任务；若未命中则回退当前默认逻辑。
- [ ] 仓库质检页引入 `useRoute`，在工作台加载后优先读取 `route.query.taskNo` 并选中对应待收货任务；若未命中则维持现有默认选中逻辑。
- [ ] 为生产跟单页补运行时测试，验证带 `taskNo` 进入时会聚焦目标任务。
- [ ] 新增仓库页运行时测试，验证带 `taskNo` 进入时会聚焦目标任务。

### Task 3: 让理单发货页响应订单号下钻

**Files:**
- Modify: `frontend/src/views/DeliveryWorkbenchView.vue`
- Modify: `frontend/src/views/DeliveryWorkbenchView.runtime.test.ts`

- [ ] 理单发货页引入 `useRoute`，在工作台加载后优先读取 `route.query.orderNo`，同步 `selectedPlanningOrderNo`、`batchLotOrderFilter` 与当前发货表单订单行。
- [ ] 保持现有草稿和默认选中逻辑，只有查询参数命中时才覆盖默认选择。
- [ ] 补运行时测试，验证带 `orderNo` 进入时会聚焦目标订单和对应缸号列表。

### Task 4: 回写状态文档并验证

**Files:**
- Modify: `docs/implementation-status.md`

- [ ] 在“当前主线能力”或“本次迭代”中补充任务下达后的跨页追踪能力说明。
- [ ] 运行验证：
  - `npm run test -- src/views/taskIssuanceView.test.ts src/views/ProductionBoardView.runtime.test.ts src/views/InventoryView.runtime.test.ts src/views/DeliveryWorkbenchView.runtime.test.ts`
  - `npm run build`
- [ ] 整理本轮变更说明并提交 git。
