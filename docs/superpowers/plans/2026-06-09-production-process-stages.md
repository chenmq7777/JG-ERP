# Production Process Stages Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 为生产任务补齐“前处理 / 染色 / 后整理”分段状态能力，并在生产跟单工作台中展示阶段累计投料、产出、加工费与最近上报时间。

**Architecture:** 后端新增 `GET /api/production-tasks/{taskNo}/process-stages`，基于现有 `OutsourceProcessReport` 计算主干工序与后整理子工序的阶段汇总，不改变已有工序上报写入模型。前端在选择任务后按需拉取阶段详情，在现有生产看板中新增“工序阶段”展示区，保持原有工序历史与上报表单不变。

**Tech Stack:** Spring Boot 3、Java 17、Vue 3、TypeScript、Vitest、MockMvc

---

### Task 1: 后端阶段汇总 API

**Files:**
- Modify: `E:/ERP/textile-erp/backend/src/test/java/com/textile/erp/AuthApiIntegrationTest.java`
- Modify: `E:/ERP/textile-erp/backend/src/main/java/com/textile/erp/application/TextileErpFacade.java`
- Modify: `E:/ERP/textile-erp/backend/src/main/java/com/textile/erp/api/WorkflowController.java`

- [ ] **Step 1: 写失败的 API 测试**

在 `should_report_process_and_show_production_workbench` 附近新增用例，构造前处理、染色、后整理三段上报，然后断言：

```java
mockMvc.perform(get("/api/production-tasks/PT-001/process-stages")
                .header(HttpHeaders.AUTHORIZATION, bearer(merchLogin.accessToken())))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.taskNo", is("PT-001")))
        .andExpect(jsonPath("$.stages", hasSize(4)))
        .andExpect(jsonPath("$.stages[0].stageCode", is("RAW_MATERIAL_PREP")))
        .andExpect(jsonPath("$.stages[0].status", is("COMPLETED")))
        .andExpect(jsonPath("$.stages[1].stageCode", is("DYEING")))
        .andExpect(jsonPath("$.stages[1].status", is("COMPLETED")))
        .andExpect(jsonPath("$.stages[2].stageCode", is("FINISHING")))
        .andExpect(jsonPath("$.stages[2].status", is("IN_PROGRESS")))
        .andExpect(jsonPath("$.stages[2].totalInputQty", is("108.00")))
        .andExpect(jsonPath("$.stages[2].totalOutputQty", is("100.00")))
        .andExpect(jsonPath("$.stages[2].totalProcessingFee", is("380.50")))
        .andExpect(jsonPath("$.stages[3].stageCode", is("LAMINATING")))
        .andExpect(jsonPath("$.stages[3].parentStageCode", is("FINISHING")));
```

- [ ] **Step 2: 运行单测确认它先失败**

Run: `mvn -q "-Dtest=AuthApiIntegrationTest#should_show_process_stage_breakdown_for_selected_task" test`

Expected: FAIL，提示 `No mapping for GET /api/production-tasks/PT-001/process-stages` 或 JSON 字段不存在。

- [ ] **Step 3: 写最小后端实现**

在 `TextileErpFacade` 中新增只读入口：

```java
public ProductionTask loadProductionTask(String taskNo) {
    return getTask(taskNo);
}
```

在 `WorkflowController` 中新增：

```java
@GetMapping("/production-tasks/{taskNo}/process-stages")
public ProductionTaskProcessStagesResponse getProductionTaskProcessStages(@PathVariable String taskNo) {
    authorizationService.requireAnyPermission(PRODUCTION_ROUTE_PERMISSION, PRODUCTION_REPORT_PERMISSION);
    authorizationService.assertTaskScope(taskNo);
    return buildProductionTaskProcessStages(taskNo);
}
```

并补一个聚合方法，统一输出：

```java
private ProductionTaskProcessStagesResponse buildProductionTaskProcessStages(String taskNo) {
    ProductionTask task = facade.loadProductionTask(taskNo);
    List<ProductionTaskProcessStageResponse> rows = toProcessStageRows(task);
    return new ProductionTaskProcessStagesResponse(task.taskNo(), task.salesOrderNo(), task.itemCode(), rows);
}
```

阶段状态规则保持最小可解释：

- 当前阶段无上报：`PENDING`
- 当前阶段有上报且后续主阶段已有上报：`COMPLETED`
- 当前阶段有上报但还未进入后续阶段：`IN_PROGRESS`
- 后整理子工序有上报：`IN_PROGRESS`；若任务已 `COMPLETED` 则记为 `COMPLETED`

- [ ] **Step 4: 再跑单测确认变绿**

Run: `mvn -q "-Dtest=AuthApiIntegrationTest#should_show_process_stage_breakdown_for_selected_task" test`

Expected: PASS

- [ ] **Step 5: 小范围重构**

把阶段定义和数量累加提炼成私有小方法，避免 `WorkflowController` 中出现大段重复 `BigDecimal` 汇总逻辑。

### Task 2: 前端生产看板接入阶段详情

**Files:**
- Modify: `E:/ERP/textile-erp/frontend/src/api/client.ts`
- Modify: `E:/ERP/textile-erp/frontend/src/views/ProductionBoardView.vue`
- Create: `E:/ERP/textile-erp/frontend/src/views/productionBoardView.test.ts`

- [ ] **Step 1: 先写失败的前端测试**

新增一个基于源码的轻量测试，断言生产页已经接入阶段接口与阶段表格：

```ts
import { describe, expect, it } from "vitest";
import viewSource from "./ProductionBoardView.vue?raw";
import clientSource from "../api/client.ts?raw";

describe("ProductionBoardView", () => {
  it("展示工序阶段并调用 process-stages 接口", () => {
    expect(clientSource).toContain("fetchProductionTaskProcessStages");
    expect(clientSource).toContain('/production-tasks/${encodeURIComponent(taskNo)}/process-stages');
    expect(viewSource).toContain("工序阶段");
    expect(viewSource).toContain("stage.status");
    expect(viewSource).toContain("selectedTaskStages");
  });
});
```

- [ ] **Step 2: 运行前端单测确认它先失败**

Run: `npm run test -- src/views/productionBoardView.test.ts`

Expected: FAIL，提示 `fetchProductionTaskProcessStages` 或 `工序阶段` 不存在。

- [ ] **Step 3: 写最小前端实现**

在 `client.ts` 中新增阶段响应类型与接口：

```ts
export interface ProductionTaskProcessStage {
  stageCode: string;
  parentStageCode: string | null;
  label: string;
  status: string;
  totalInputQty: string;
  totalOutputQty: string;
  totalProcessingFee: string;
  latestReportedAt: string | null;
}

export interface ProductionTaskProcessStagesData {
  taskNo: string;
  salesOrderNo: string;
  itemCode: string;
  stages: ProductionTaskProcessStage[];
}

export async function fetchProductionTaskProcessStages(taskNo: string) {
  const { data } = await api.get<ProductionTaskProcessStagesData>(
    `/production-tasks/${encodeURIComponent(taskNo)}/process-stages`
  );
  return data;
}
```

在 `ProductionBoardView.vue` 中：

- 为当前选中任务增加 `selectedTaskStages`
- 在切换任务和刷新工作台后拉取阶段详情
- 新增“工序阶段”表格，展示阶段、状态、累计投料、累计产出、累计加工费、最近上报
- 对 `parentStageCode === "FINISHING"` 的子工序行做轻量缩进

- [ ] **Step 4: 再跑前端单测确认变绿**

Run: `npm run test -- src/views/productionBoardView.test.ts`

Expected: PASS

- [ ] **Step 5: 跑现有生产相关测试，确认无回归**

Run: `npm run test -- src/views/productionForm.test.ts src/views/productionBoardView.test.ts`

Expected: PASS

### Task 3: 全量验证并提交

**Files:**
- Modify: `E:/ERP/textile-erp/docs/纺织ERP一期系统落地方案.md`

- [ ] **Step 1: 文档补一句当前已实现状态**

在主流程缺口或接口章节补充：`GET /api/production-tasks/{taskNo}/process-stages` 已提供第一版阶段汇总，但仍未引入更细的外协对账对象。

- [ ] **Step 2: 跑后端相关验证**

Run: `mvn -q "-Dtest=AuthApiIntegrationTest#should_show_process_stage_breakdown_for_selected_task,AuthApiIntegrationTest#should_report_process_and_show_production_workbench" test`

Expected: PASS

- [ ] **Step 3: 跑前端相关验证**

Run: `npm run test -- src/views/productionForm.test.ts src/views/productionBoardView.test.ts`

Expected: PASS

- [ ] **Step 4: 跑完整前端构建**

Run: `npm run build`

Expected: PASS

- [ ] **Step 5: 提交**

```bash
git -C "E:/ERP/textile-erp" add \
  "backend/src/main/java/com/textile/erp/application/TextileErpFacade.java" \
  "backend/src/main/java/com/textile/erp/api/WorkflowController.java" \
  "backend/src/test/java/com/textile/erp/AuthApiIntegrationTest.java" \
  "frontend/src/api/client.ts" \
  "frontend/src/views/ProductionBoardView.vue" \
  "frontend/src/views/productionBoardView.test.ts" \
  "docs/纺织ERP一期系统落地方案.md"
git -C "E:/ERP/textile-erp" commit -m "feat: add production process stage breakdown"
```
