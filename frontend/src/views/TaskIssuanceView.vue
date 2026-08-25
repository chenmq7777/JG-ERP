<template>
  <section class="page-stack balanced-workspace">
    <div v-if="loadNotice" class="sales-notice">
      <span class="pill">{{ loadNotice.label }}</span>
      <span class="muted">{{ loadNotice.message }}</span>
    </div>

    <header class="section-header">
      <div>
        <h2>任务下达工作台</h2>
        <p class="muted">老板先登记核损耗，再填写加工指示单、投胚明细并指定跟单员，正式生成生产任务。</p>
      </div>
      <div class="task-issuance-header-actions">
        <el-button :loading="exportingTracker" plain @click="exportBossTrackingBoard">
          导出老板追踪清单
        </el-button>
        <el-button :loading="printingTracker" plain @click="printBossTrackingBoard">
          打印老板追踪清单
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
          <h3>任务下达总览</h3>
          <p class="muted">通过二级菜单分别进入待核损耗、待下达、缺口明细、已下达记录、详情和两类表单，当前页只保留概要入口。</p>
        </div>
      </header>
      <div class="sales-order-meta">
        <div>待核损耗订单：查看尚未登记老板核损耗的订单</div>
        <div>已核损耗待下达：查看可正式下达的订单</div>
        <div>已下达记录 / 下达详情：查看历史下达与后续追踪</div>
        <div>登记老板核损耗 / 正式下达生产任务：进入对应表单</div>
      </div>
    </section>

    <section class="sales-layout">
      <div class="page-stack">
        <section v-if="showPendingLossReview" class="panel">
          <header class="section-header">
            <div>
              <h3>待核损耗订单</h3>
              <p class="muted">已完成理单确认但还未登记老板核损耗的订单会先留在这里。</p>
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
                  <th>物料概览</th>
                  <th>总数量</th>
                  <th>已发数量</th>
                  <th>生产缺口</th>
                </tr>
              </thead>
              <tbody>
                <tr
                  v-for="order in pendingLossReviewOrders"
                  :key="order.orderNo"
                  :class="{ 'is-selected': selectedOrderNo === order.orderNo }"
                  @click="selectOrder(order.orderNo)"
                >
                  <td>{{ order.orderNo }}</td>
                  <td>{{ formatDisplayValue(order.orderDate) }}</td>
                  <td>{{ order.customerCode }}</td>
                  <td>{{ order.salesperson }}</td>
                  <td>{{ formatDisplayValue(order.deliveryDueDate) }}</td>
                  <td>{{ order.itemSummary }}</td>
                  <td>{{ order.totalOrderedQty }}</td>
                  <td>{{ order.totalDeliveredQty }}</td>
                  <td>{{ order.shortageQty }}</td>
                </tr>
                <tr v-if="pendingLossReviewOrders.length === 0">
                  <td colspan="9" class="empty-cell">当前没有待核损耗订单</td>
                </tr>
              </tbody>
            </table>
          </div>
          <el-pagination
            class="list-pagination"
            layout="total, sizes, prev, pager, next"
            :total="pendingLossReviewTotal"
            :current-page="pendingLossReviewCurrentPage"
            :page-size="pendingLossReviewPageSize"
            :page-sizes="[10, 20, 50]"
            @current-change="handlePendingLossReviewCurrentPageChange"
            @size-change="handlePendingLossReviewPageSizeChange"
          />
        </section>

        <section v-if="showReadyToIssue" class="panel">
          <header class="section-header">
            <div>
              <h3>已核损耗待下达</h3>
              <p class="muted">这里展示已经完成核损耗留痕、可以继续正式下达的订单。</p>
            </div>
          </header>
          <div class="table-scroll">
            <table class="table-like">
              <thead>
                <tr>
                  <th>订单号</th>
                  <th>核损耗单号</th>
                  <th>损耗率</th>
                  <th>核损耗人</th>
                  <th>核损耗时间</th>
                  <th>生产缺口</th>
                </tr>
              </thead>
              <tbody>
                <tr
                  v-for="order in readyToIssueOrders"
                  :key="order.orderNo"
                  :class="{ 'is-selected': selectedOrderNo === order.orderNo }"
                  @click="selectOrder(order.orderNo)"
                >
                  <td>{{ order.orderNo }}</td>
                  <td>{{ order.latestLossReview?.reviewNo }}</td>
                  <td>{{ order.latestLossReview?.lossRate }}</td>
                  <td>{{ order.latestLossReview?.reviewedBy }}</td>
                  <td>{{ formatDisplayValue(order.latestLossReview?.reviewedAt) }}</td>
                  <td>{{ order.shortageQty }}</td>
                </tr>
                <tr v-if="readyToIssueOrders.length === 0">
                  <td colspan="6" class="empty-cell">当前没有已核损耗待下达订单</td>
                </tr>
              </tbody>
            </table>
          </div>
          <el-pagination
            class="list-pagination"
            layout="total, sizes, prev, pager, next"
            :total="readyToIssueTotal"
            :current-page="readyToIssueCurrentPage"
            :page-size="readyToIssuePageSize"
            :page-sizes="[10, 20, 50]"
            @current-change="handleReadyToIssueCurrentPageChange"
            @size-change="handleReadyToIssuePageSizeChange"
          />
        </section>

        <section v-if="showDemands" class="panel">
          <header class="section-header">
            <div>
              <h3>缺口明细</h3>
              <p class="muted">
                {{ selectedOrder ? `当前查看 ${selectedOrder.orderNo} 的投胚缺口明细。` : "选择订单后查看各物料缺口。" }}
              </p>
            </div>
          </header>
          <div class="table-scroll">
            <table class="table-like">
              <thead>
                <tr>
                  <th>需求号</th>
                  <th>物料</th>
                  <th>仓库</th>
                  <th>订单数量</th>
                  <th>可用库存</th>
                  <th>实际缺口</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="demand in selectedDemands" :key="demand.demandNo">
                  <td>{{ demand.demandNo }}</td>
                  <td>{{ demand.itemCode }}</td>
                  <td>{{ demand.warehouseCode }}</td>
                  <td>{{ demand.orderedQty }}</td>
                  <td>{{ demand.inventoryQty }}</td>
                  <td>{{ demand.shortageQty }}</td>
                </tr>
                <tr v-if="selectedDemands.length === 0">
                  <td colspan="6" class="empty-cell">当前没有可查看的缺口明细</td>
                </tr>
              </tbody>
            </table>
          </div>
          <el-pagination
            class="list-pagination"
            layout="total, sizes, prev, pager, next"
            :total="demandsTotal"
            :current-page="demandsCurrentPage"
            :page-size="demandsPageSize"
            :page-sizes="[10, 20, 50]"
            @current-change="handleDemandsCurrentPageChange"
            @size-change="handleDemandsPageSizeChange"
          />
        </section>

        <section v-if="showIssuedRecords" class="panel">
          <header class="section-header">
            <div>
              <h3>已下达记录</h3>
              <p class="muted">保留已正式下达的加工指示单、投胚明细和对应核损耗单，方便回看跟单分配。</p>
            </div>
          </header>
          <div class="issued-assignment-risk-summary">
            <article
              class="issued-assignment-card"
              :class="{ 'is-active-filter': issuedAssignmentFilters.riskLevel === '高风险' }"
              @click="toggleRiskLevelFilter('高风险')"
            >
              <span class="label">高风险</span>
              <span class="value">{{ issuedAssignmentRiskSummary.danger }}</span>
            </article>
            <article
              class="issued-assignment-card"
              :class="{ 'is-active-filter': issuedAssignmentFilters.riskLevel === '需催办' }"
              @click="toggleRiskLevelFilter('需催办')"
            >
              <span class="label">需催办</span>
              <span class="value">{{ issuedAssignmentRiskSummary.warning }}</span>
            </article>
            <article
              class="issued-assignment-card"
              :class="{ 'is-active-filter': issuedAssignmentFilters.riskLevel === '跟进中' }"
              @click="toggleRiskLevelFilter('跟进中')"
            >
              <span class="label">跟进中</span>
              <span class="value">{{ issuedAssignmentRiskSummary.info }}</span>
            </article>
            <article
              class="issued-assignment-card"
              :class="{ 'is-active-filter': issuedAssignmentFilters.riskLevel === '已收口' }"
              @click="toggleRiskLevelFilter('已收口')"
            >
              <span class="label">已收口</span>
              <span class="value">{{ issuedAssignmentRiskSummary.success }}</span>
            </article>
          </div>
          <el-form label-position="top" @submit.prevent>
            <el-form-item label="筛选已下达记录">
              <el-input
                v-model="issuedAssignmentKeyword"
                placeholder="按下达单号、订单号、加工指示单或跟单员筛选"
              />
            </el-form-item>
            <div class="task-issuance-filters">
              <el-form-item label="跟单员筛选">
                <el-select
                  v-model="issuedAssignmentFilters.merchandiser"
                  placeholder="全部跟单员"
                  clearable
                  filterable
                >
                  <el-option
                    v-for="merchandiser in issuedMerchandiserOptions"
                    :key="merchandiser"
                    :label="merchandiser"
                    :value="merchandiser"
                  />
                </el-select>
              </el-form-item>
              <el-form-item label="下达人筛选">
                <el-select
                  v-model="issuedAssignmentFilters.issuedBy"
                  placeholder="全部下达人"
                  clearable
                  filterable
                >
                  <el-option
                    v-for="issuedBy in issuedByOptions"
                    :key="issuedBy"
                    :label="issuedBy"
                    :value="issuedBy"
                  />
                </el-select>
              </el-form-item>
              <el-form-item label="任务状态筛选">
                <el-select
                  v-model="issuedAssignmentFilters.taskStatus"
                  placeholder="全部任务状态"
                  clearable
                >
                  <el-option
                    v-for="taskStatus in issuedTaskStatusOptions"
                    :key="taskStatus"
                    :label="taskStatus"
                    :value="taskStatus"
                  />
                </el-select>
              </el-form-item>
              <el-form-item label="仅看当前订单">
                <el-switch v-model="issuedAssignmentFilters.onlyCurrentOrder" />
              </el-form-item>
              <el-form-item label="仅看未完工">
                <el-switch v-model="issuedAssignmentFilters.onlyActiveTasks" />
              </el-form-item>
              <el-form-item label="仅看有流程断点">
                <el-switch v-model="issuedAssignmentFilters.onlyExecutionAlerts" />
              </el-form-item>
              <el-form-item label="流程断点类型">
                <el-select
                  v-model="issuedAssignmentFilters.executionAlertType"
                  placeholder="全部流程断点"
                  clearable
                >
                  <el-option label="待工序上报" value="待工序上报" />
                  <el-option label="待登记质检" value="待登记质检" />
                  <el-option label="待正式入库" value="待正式入库" />
                  <el-option label="待安排发货" value="待安排发货" />
                </el-select>
              </el-form-item>
              <el-form-item label="排序方式">
                <el-select
                  v-model="issuedAssignmentFilters.sortMode"
                  placeholder="选择排序方式"
                >
                  <el-option label="按流程断点优先级" value="ALERT_PRIORITY" />
                  <el-option label="按下达时间倒序" value="ISSUED_AT_DESC" />
                </el-select>
              </el-form-item>
              <el-form-item label="风险等级">
                <el-select
                  v-model="issuedAssignmentFilters.riskLevel"
                  placeholder="全部风险等级"
                  clearable
                >
                  <el-option label="高风险" value="高风险" />
                  <el-option label="需催办" value="需催办" />
                  <el-option label="跟进中" value="跟进中" />
                  <el-option label="已收口" value="已收口" />
                </el-select>
              </el-form-item>
            </div>
          </el-form>
          <div class="table-scroll">
            <table class="table-like">
              <thead>
                <tr>
                  <th>下达单号</th>
                  <th>订单号</th>
                  <th>核损耗单号</th>
                  <th>加工指示单</th>
                  <th>投胚明细</th>
                  <th>任务号</th>
                  <th>任务状态</th>
                  <th>当前卡点</th>
                  <th>当前责任</th>
                  <th>卡点停留</th>
                  <th>风险等级</th>
                  <th>跟单员</th>
                  <th>损耗率</th>
                  <th>计划投料</th>
                  <th>下达人</th>
                </tr>
              </thead>
              <tbody>
                <tr
                  v-for="assignment in filteredIssuedAssignments"
                  :key="assignment.assignmentNo"
                  :class="{
                    'is-selected': selectedIssuedAssignmentNo === assignment.assignmentNo,
                    'has-execution-alerts': hasExecutionAlerts(assignment.assignmentNo)
                  }"
                  @click="selectIssuedAssignment(assignment.assignmentNo)"
                >
                  <td>{{ assignment.assignmentNo }}</td>
                  <td>{{ assignment.salesOrderNo }}</td>
                  <td>{{ formatDisplayValue(assignment.lossReviewNo || null) }}</td>
                  <td>{{ assignment.instructionSheetNo }}</td>
                  <td>{{ assignment.embryoDetailNo }}</td>
                  <td>{{ formatDisplayValue(getIssuedAssignmentPrimaryTaskLabel(assignment)) }}</td>
                  <td>{{ formatDisplayValue(getIssuedAssignmentStatusLabel(assignment)) }}</td>
                  <td>{{ formatDisplayValue(getPrimaryExecutionAlertLabel(assignment.assignmentNo)) }}</td>
                  <td>{{ formatDisplayValue(getIssuedAssignmentOwnership(assignment.assignmentNo).owner) }}</td>
                  <td>{{ formatDisplayValue(getIssuedAssignmentOwnership(assignment.assignmentNo).stallDuration) }}</td>
                  <td>
                    <span
                      class="pill"
                      :class="`risk-pill-${getIssuedAssignmentRisk(assignment.assignmentNo).tone}`"
                    >
                      {{ formatDisplayValue(getIssuedAssignmentRisk(assignment.assignmentNo).label) }}
                    </span>
                  </td>
                  <td>{{ assignment.merchandiser }}</td>
                  <td>{{ assignment.lossRate }}</td>
                  <td>{{ assignment.totalPlannedInputQty }}</td>
                  <td>{{ assignment.issuedBy }}</td>
                </tr>
                <tr v-if="filteredIssuedAssignments.length === 0">
                  <td colspan="15" class="empty-cell">当前还没有正式下达记录</td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>
      </div>

      <aside class="page-stack">
        <section v-if="showAssignmentDetail" class="panel">
          <header class="section-header">
            <div>
              <h3>下达详情</h3>
              <p class="muted">
                {{ selectedIssuedAssignment ? `当前查看 ${selectedIssuedAssignment.assignmentNo} 的下达详情。` : "选择一条已下达记录后查看详情。" }}
              </p>
              <p v-if="route.query.source === 'finance-rework'" class="muted">
                <span class="pill">来自财务返工核销</span>
              </p>
            </div>
          </header>

          <div v-if="selectedIssuedAssignment" class="issued-assignment-sheet">
            <div class="issued-assignment-header">
              <div>
                <div class="issued-assignment-title">下达单据留档</div>
                <div class="muted">按老板正式下达口径保留加工指示单、投胚明细和核损耗依据。</div>
              </div>
              <span class="pill">{{ formatDisplayValue(selectedIssuedAssignment.issuedAt) }}</span>
            </div>

            <div class="issued-assignment-grid">
              <div class="issued-assignment-item">
                <span class="label">下达单号</span>
                <span class="value">{{ selectedIssuedAssignment.assignmentNo }}</span>
              </div>
              <div class="issued-assignment-item">
                <span class="label">订单号</span>
                <span class="value">{{ selectedIssuedAssignment.salesOrderNo }}</span>
              </div>
              <div class="issued-assignment-item">
                <span class="label">核损耗单号</span>
                <span class="value">{{ formatDisplayValue(selectedIssuedAssignment.lossReviewNo || null) }}</span>
              </div>
              <div class="issued-assignment-item">
                <span class="label">加工指示单号</span>
                <span class="value">{{ selectedIssuedAssignment.instructionSheetNo }}</span>
              </div>
              <div class="issued-assignment-item">
                <span class="label">投胚明细号</span>
                <span class="value">{{ selectedIssuedAssignment.embryoDetailNo }}</span>
              </div>
              <div class="issued-assignment-item">
                <span class="label">任务号</span>
                <span class="value">{{ formatDisplayValue(getIssuedAssignmentPrimaryTaskLabel(selectedIssuedAssignment)) }}</span>
              </div>
              <div class="issued-assignment-item">
                <span class="label">任务状态</span>
                <span class="value">{{ formatDisplayValue(getIssuedAssignmentStatusLabel(selectedIssuedAssignment)) }}</span>
              </div>
              <div class="issued-assignment-item">
                <span class="label">跟单员</span>
                <span class="value">{{ selectedIssuedAssignment.merchandiser }}</span>
              </div>
              <div class="issued-assignment-item">
                <span class="label">下达人</span>
                <span class="value">{{ selectedIssuedAssignment.issuedBy }}</span>
              </div>
              <div class="issued-assignment-item">
                <span class="label">下达时间</span>
                <span class="value">{{ formatDisplayValue(selectedIssuedAssignment.issuedAt) }}</span>
              </div>
            </div>

            <div class="issued-assignment-summary">
              <article class="issued-assignment-card">
                <span class="label">损耗率</span>
                <span class="value">{{ selectedIssuedAssignment.lossRate }}</span>
              </article>
              <article class="issued-assignment-card">
                <span class="label">生产缺口</span>
                <span class="value">{{ selectedIssuedAssignment.totalShortageQty }}</span>
              </article>
              <article class="issued-assignment-card">
                <span class="label">计划投料</span>
                <span class="value">{{ selectedIssuedAssignment.totalPlannedInputQty }}</span>
              </article>
            </div>

            <div class="issued-assignment-summary">
              <article class="issued-assignment-card">
                <span class="label">关联任务数</span>
                <span class="value">{{ issuedAssignmentOrderTaskSummary.taskCount }}</span>
              </article>
              <article class="issued-assignment-card">
                <span class="label">任务状态分布</span>
                <span class="value">{{ issuedAssignmentOrderTaskSummary.statusSummary }}</span>
              </article>
              <article class="issued-assignment-card">
                <span class="label">订单级累计产出</span>
                <span class="value">{{ issuedAssignmentOrderTaskSummary.totalOutputQty }}</span>
              </article>
            </div>
            <div class="task-issuance-header-actions">
              <el-button plain @click="copyIssuedAssignmentTaskSummary">
                复制任务摘要
              </el-button>
            </div>

            <div class="issued-assignment-actions">
              <div class="issued-assignment-action-group">
                <span class="label">单据操作</span>
                <div class="task-issuance-header-actions">
                  <el-button plain @click="submitAssignmentPrint">重打加工指示单</el-button>
                  <el-button plain @click="submitAssignmentExport">重导加工指示单</el-button>
                  <el-button plain @click="submitColorSummaryPrint">重打颜色库存汇总</el-button>
                  <el-button plain @click="submitColorSummaryExport">重导颜色库存汇总</el-button>
                  <el-button plain @click="submitGreigeFabricPrint">重打坯布明细</el-button>
                  <el-button plain @click="submitGreigeFabricExport">重导坯布明细</el-button>
                  <el-button plain @click="submitRawMaterialPurchasePrint">重打原料采购明细</el-button>
                  <el-button plain @click="submitRawMaterialPurchaseExport">重导原料采购明细</el-button>
                </div>
              </div>
              <div class="issued-assignment-action-group">
                <span class="label">下游跳转</span>
                <div class="task-issuance-header-actions">
                  <el-button
                    v-if="canAccessProductionRoute"
                    plain
                    :disabled="!selectedIssuedAssignment.taskNo"
                    @click="openIssuedAssignmentProductionTracking"
                  >
                    去生产跟单
                  </el-button>
                  <el-button
                    v-if="canAccessInventoryRoute"
                    plain
                    :disabled="!selectedIssuedAssignment.taskNo"
                    @click="openIssuedAssignmentInventoryTracking"
                  >
                    去仓库质检
                  </el-button>
                  <el-button
                    v-if="canAccessDeliveryRoute"
                    plain
                    :disabled="!selectedIssuedAssignment.salesOrderNo"
                    @click="openIssuedAssignmentDeliveryTracking"
                  >
                    去理单发货
                  </el-button>
                  <div
                    v-if="canAccessFinanceRoute && issuedAssignmentPendingReworkLots.length > 0"
                    class="issued-assignment-rework-list"
                  >
                    <span class="label">待核销返工批次</span>
                    <span class="label">
                      返工状态摘要：返工中 {{ issuedAssignmentPendingReworkSummary.inProgress }} / 未核销 {{ issuedAssignmentPendingReworkSummary.pending }} / 已核销 {{ issuedAssignmentPendingReworkSummary.settled }}
                    </span>
                    <div class="issued-assignment-rework-list__items">
                      <el-button
                        v-for="lot in issuedAssignmentPendingReworkLots"
                        :key="`${lot.pendingReworkNo}-${lot.batchNo}`"
                        plain
                        :disabled="lot.pendingReworkSettlementStatus === 'SETTLED'"
                        @click="openIssuedAssignmentFinanceTracking(lot)"
                      >
                        去财务核销
                      </el-button>
                      <span
                        v-for="lot in issuedAssignmentPendingReworkLots"
                        :key="`${lot.pendingReworkNo}-${lot.batchNo}-label`"
                        class="pill finance-release-pill"
                        :class="{
                          'is-finance-release-target': financeReworkTargetBatchNo === lot.batchNo,
                          [`finance-release-pill--${financeReworkReturnFeedbackTone}`]:
                            financeReworkTargetBatchNo === lot.batchNo && financeReworkReturnFeedbackTone
                        }"
                      >
                        {{ lot.pendingReworkNo }} / {{ lot.batchNo }} / {{ lot.processType }} / {{ lot.outsourceFactory }}
                        <template v-if="lot.pendingReworkSettlementStatus === 'IN_PROGRESS'">
                          / 返工中
                        </template>
                        <template v-else-if="lot.pendingReworkSettlementStatus === 'PENDING'">
                          / 未核销
                        </template>
                        <template v-else-if="lot.pendingReworkSettlementStatus === 'SETTLED'">
                          / 已核销
                        </template>
                        <template v-if="financeReworkTargetBatchNo === lot.batchNo && financeReworkReturnFeedbackBadge">
                          / {{ financeReworkReturnFeedbackBadge }}
                        </template>
                      </span>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <div class="table-scroll">
              <table class="table-like">
                <thead>
                  <tr>
                    <th>关联任务号</th>
                    <th>任务状态</th>
                    <th>跟单员</th>
                    <th>累计投料</th>
                    <th>累计产出</th>
                    <th>生产跟单</th>
                    <th>仓库质检</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="task in issuedAssignmentOrderTaskSummary.tasks" :key="task.taskNo">
                    <td>{{ task.taskNo }}</td>
                    <td>{{ task.status }}</td>
                    <td>{{ task.merchandiser }}</td>
                    <td>{{ task.totalInputQty }}</td>
                    <td>{{ task.totalOutputQty }}</td>
                    <td>
                      <el-button
                        v-if="canAccessProductionRoute"
                        text
                        @click="openRelatedProductionTracking(task.taskNo)"
                      >
                        去生产跟单
                      </el-button>
                    </td>
                    <td>
                      <el-button
                        v-if="canAccessInventoryRoute"
                        text
                        @click="openRelatedInventoryTracking(task.taskNo)"
                      >
                        去仓库质检
                      </el-button>
                    </td>
                  </tr>
                  <tr v-if="issuedAssignmentOrderTaskSummary.tasks.length === 0">
                    <td colspan="7" class="empty-cell">当前订单暂无可展示的关联任务</td>
                  </tr>
                </tbody>
              </table>
            </div>

            <div class="issued-assignment-summary">
              <article class="issued-assignment-card">
                <span class="label">当前责任</span>
                <span class="value">{{ issuedAssignmentOwnership.owner }}</span>
              </article>
              <article class="issued-assignment-card">
                <span class="label">责任说明</span>
                <span class="value">{{ issuedAssignmentOwnership.reason }}</span>
              </article>
              <article class="issued-assignment-card">
                <span class="label">最近动作</span>
                <span class="value">{{ issuedAssignmentOwnership.latestAction }}</span>
              </article>
              <article class="issued-assignment-card">
                <span class="label">卡点停留</span>
                <span class="value">{{ issuedAssignmentOwnership.stallDuration }}</span>
              </article>
              <article class="issued-assignment-card">
                <span class="label">风险等级</span>
                <span class="value">
                  <span class="pill" :class="`risk-pill-${issuedAssignmentRisk.tone}`">
                    {{ issuedAssignmentRisk.label }}
                  </span>
                </span>
              </article>
            </div>

            <div class="issued-assignment-progress">
              <article class="issued-assignment-card">
                <span class="label">生产执行</span>
                <span class="value">{{ issuedAssignmentExecutionSummary.productionStatus }}</span>
                <span class="muted">
                  累计投料 {{ issuedAssignmentExecutionSummary.totalInputQty }} / 累计产出 {{ issuedAssignmentExecutionSummary.totalOutputQty }}
                </span>
              </article>
              <article class="issued-assignment-card">
                <span class="label">仓库进度</span>
                <span class="value">{{ issuedAssignmentExecutionSummary.inventoryStatus }}</span>
                <span class="muted">
                  待质检 {{ issuedAssignmentExecutionSummary.pendingInspectionTaskCount }} / 待入库 {{ issuedAssignmentExecutionSummary.pendingInboundCount }}
                </span>
              </article>
              <article class="issued-assignment-card">
                <span class="label">发货进度</span>
                <span class="value">{{ issuedAssignmentExecutionSummary.deliveryStatus }}</span>
                <span class="muted">
                  已发 {{ issuedAssignmentExecutionSummary.shippedQty }} / 待发 {{ issuedAssignmentExecutionSummary.pendingDeliveryQty }}
                </span>
              </article>
            </div>

            <div v-if="issuedAssignmentExecutionAlerts.length > 0" class="issued-assignment-alerts">
              <article
                v-for="alert in issuedAssignmentExecutionAlerts"
                :key="alert.label"
                class="issued-assignment-alert"
                :class="`is-${alert.tone}`"
              >
                <span class="label">{{ alert.label }}</span>
                <p>{{ alert.message }}</p>
              </article>
            </div>

            <div v-if="issuedAssignmentAnomalies.length > 0" class="issued-assignment-alerts">
              <article
                v-for="anomaly in issuedAssignmentAnomalies"
                :key="anomaly.label"
                class="issued-assignment-alert is-warning"
              >
                <span class="label">{{ anomaly.label }}</span>
                <p>{{ anomaly.message }}</p>
              </article>
            </div>

            <div class="issued-assignment-remark">
              <span class="label">下达备注</span>
              <p>{{ selectedIssuedAssignment.note }}</p>
            </div>
          </div>
          <p v-else class="muted">当前还未选中已下达记录。</p>
        </section>

        <section v-if="showOrderContext" class="panel">
          <header class="section-header">
            <div>
              <h3>订单上下文</h3>
              <p class="muted">
                {{ selectedOrder ? `当前处理中 ${selectedOrder.orderNo}。` : "请先从左侧列表中选择一个订单。" }}
              </p>
              <p v-if="route.query.source === 'finance-rework'" class="muted">
                <span class="pill">来自财务返工核销</span>
              </p>
            </div>
          </header>

          <div v-if="selectedOrder" class="sales-order-meta">
            <div>选中订单：{{ selectedOrder.orderNo }}</div>
            <div>下单日期：{{ formatDisplayValue(selectedOrder.orderDate) }}</div>
            <div>客户：{{ selectedOrder.customerCode }}</div>
            <div>业务员：{{ selectedOrder.salesperson }}</div>
            <div>计划交期：{{ formatDisplayValue(selectedOrder.deliveryDueDate) }}</div>
            <div>订单备注：{{ formatDisplayValue(selectedOrder.remark) }}</div>
            <div>生产缺口：{{ selectedOrder.shortageQty }}</div>
            <div>理单员：{{ selectedOrder.plannedBy }}</div>
            <div>理单时间：{{ formatDisplayValue(selectedOrder.plannedAt) }}</div>
            <div>理单备注：{{ selectedOrder.planningNote }}</div>
            <div>
              核损耗状态：
              {{ currentLossReview ? `已登记（${currentLossReview.reviewNo}）` : "待登记" }}
            </div>
            <div v-if="currentLossReview">损耗率：{{ currentLossReview.lossRate }}</div>
            <div v-if="currentLossReview">核损耗人：{{ currentLossReview.reviewedBy }}</div>
            <div v-if="currentLossReview">核损耗时间：{{ formatDisplayValue(currentLossReview.reviewedAt) }}</div>
            <div v-if="currentLossReview">核损耗备注：{{ currentLossReview.note }}</div>
          </div>
        </section>

        <section v-if="showRegisterLossReview" class="panel">
          <header class="section-header">
            <div>
              <h3>登记老板核损耗</h3>
              <p class="muted">
                {{ selectedOrder ? "先登记损耗率和判断说明，再进入正式下达。" : "请选择订单后登记老板核损耗。" }}
              </p>
            </div>
          </header>

          <el-form label-position="top" @submit.prevent>
            <el-form-item label="订单号" required>
              <el-input v-model="lossReviewForm.orderNo" disabled />
            </el-form-item>
            <el-form-item label="损耗率" required>
              <el-input
                v-model="lossReviewForm.lossRate"
                placeholder="例如 0.08"
                :disabled="!selectedOrder || !canCreateAssignments"
              />
            </el-form-item>
            <el-form-item label="核损耗备注" required>
              <el-input
                v-model="lossReviewForm.note"
                type="textarea"
                :rows="3"
                placeholder="记录布种损耗判断、客户要求或加工注意事项"
                :disabled="!selectedOrder || !canCreateAssignments"
              />
            </el-form-item>

            <p v-if="currentLossReview" class="muted">
              当前订单已经登记过核损耗，再次提交会保留新的核损耗留痕，并以最新一笔作为正式下达依据。
            </p>
            <p v-if="!canCreateAssignments" class="muted">
              当前账号只有查看权限，不能登记老板核损耗。
            </p>
            <p v-if="lossReviewError" class="sales-error">{{ lossReviewError }}</p>
            <el-button
              type="primary"
              :loading="reviewing"
              :disabled="!selectedOrder || !canCreateAssignments"
              @click="submitLossReview"
            >
              登记核损耗
            </el-button>
          </el-form>
        </section>

        <section v-if="showCreateAssignment" class="panel">
          <header class="section-header">
            <div>
              <h3>正式下达生产任务</h3>
              <p class="muted">
                {{ selectedOrder ? `当前准备下达 ${selectedOrder.orderNo}。` : "请先从左侧订单列表中选择一个订单。" }}
              </p>
            </div>
          </header>

          <el-form label-position="top" @submit.prevent>
            <el-form-item label="订单号" required>
              <el-input v-model="assignmentForm.orderNo" disabled />
            </el-form-item>
            <el-form-item label="核损耗单号" required>
              <el-input
                :model-value="assignmentForm.lossReviewNo ?? ''"
                disabled
                placeholder="需先登记老板核损耗"
              />
            </el-form-item>
            <el-form-item label="损耗率" required>
              <el-input
                v-model="assignmentForm.lossRate"
                disabled
                placeholder="损耗率取自最新核损耗记录"
              />
            </el-form-item>
            <el-form-item label="加工指示单号" required>
              <el-input
                v-model="assignmentForm.instructionSheetNo"
                placeholder="例如 INS-20260609-001"
                :disabled="!canSubmitAssignments"
              />
            </el-form-item>
            <el-form-item label="投胚明细号" required>
              <el-input
                v-model="assignmentForm.embryoDetailNo"
                placeholder="例如 EMB-20260609-001"
                :disabled="!canSubmitAssignments"
              />
            </el-form-item>
            <el-form-item label="指定跟单员" required>
              <el-input
                v-model="assignmentForm.merchandiser"
                placeholder="填写负责跟单员"
                :disabled="!canSubmitAssignments"
              />
            </el-form-item>
            <el-form-item label="下达备注" required>
              <el-input
                v-model="assignmentForm.note"
                type="textarea"
                :rows="3"
                placeholder="记录正式下达说明、加工指示重点或交付要求"
                :disabled="!canSubmitAssignments"
              />
            </el-form-item>

            <p v-if="assignmentLockedReason" class="muted">{{ assignmentLockedReason }}</p>
            <p v-if="assignmentError" class="sales-error">{{ assignmentError }}</p>
            <el-button
              plain
              :loading="printingColorSummary"
              :disabled="!canSubmitAssignments"
              @click="submitColorSummaryPrint"
            >
              打印颜色库存汇总
            </el-button>
            <el-button
              plain
              :loading="exportingColorSummary"
              :disabled="!canSubmitAssignments"
              @click="submitColorSummaryExport"
            >
              导出颜色库存汇总
            </el-button>
            <el-button
              plain
              :loading="printingGreigeFabric"
              :disabled="!canSubmitAssignments"
              @click="submitGreigeFabricPrint"
            >
              打印坯布明细
            </el-button>
            <el-button
              plain
              :loading="exportingGreigeFabric"
              :disabled="!canSubmitAssignments"
              @click="submitGreigeFabricExport"
            >
              导出坯布明细
            </el-button>
            <el-button
              plain
              :loading="printingRawMaterialPurchase"
              :disabled="!canSubmitAssignments"
              @click="submitRawMaterialPurchasePrint"
            >
              打印原料采购明细
            </el-button>
            <el-button
              plain
              :loading="exportingRawMaterialPurchase"
              :disabled="!canSubmitAssignments"
              @click="submitRawMaterialPurchaseExport"
            >
              导出原料采购明细
            </el-button>
            <el-button
              plain
              :loading="printingAssignment"
              :disabled="!canSubmitAssignments"
              @click="submitAssignmentPrint"
            >
              打印加工指示单
            </el-button>
            <el-button
              plain
              :loading="exporting"
              :disabled="!canSubmitAssignments"
              @click="submitAssignmentExport"
            >
              导出加工指示单
            </el-button>
            <el-button
              type="primary"
              :loading="submitting"
              :disabled="!canSubmitAssignments"
              @click="submitAssignment"
            >
              确认下达
            </el-button>
          </el-form>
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
  createLossReview,
  createProductionAssignment,
  fetchDeliveryWorkbench,
  fetchInventoryWorkbench,
  fetchProductionWorkbench,
  exportColorInventorySummaryWorkbook,
  exportGreigeFabricWorkbook,
  exportProductionAssignmentWorkbook,
  exportRawMaterialPurchaseWorkbook,
  fetchColorInventorySummaryPrintHtml,
  fetchProductionAssignmentDemandsPage,
  fetchGreigeFabricPrintHtml,
  fetchProductionAssignmentPrintHtml,
  fetchProductionAssignmentIssuedRecordsPage,
  fetchProductionAssignmentPendingOrdersPage,
  fetchRawMaterialPurchasePrintHtml,
  fetchProductionAssignmentWorkbench,
  type DeliveryWorkbenchData,
  type InventoryWorkbenchData,
  type LossReviewRecord,
  type ProductionAssignmentDemand,
  type ProductionAssignmentPendingOrder,
  type ProductionAssignmentWorkbenchData,
  type ProductionWorkbenchData
} from "../api/client";
import { useAuthStore } from "../stores/auth";
import {
  buildLossReviewSubmission,
  buildTaskIssuanceSubmission,
  type LossReviewFormState,
  type TaskIssuanceFormState
} from "./taskIssuanceForms";
import {
  formatFinanceReworkReturnMessage,
  getFinanceReworkReturnBadge,
  readFinanceReworkReturnResult
} from "./financeReworkReturn";

const authStore = useAuthStore();
const route = useRoute();
const router = useRouter();
const activeChildPath = computed(() => route.path);

const emptyWorkbench: ProductionAssignmentWorkbenchData = {
  summary: {
    pendingOrders: 0,
    pendingLossReviews: 0,
    readyToIssueOrders: 0,
    issuedAssignments: 0,
    totalShortageQty: "0.00"
  },
  pendingOrders: [],
  issuedAssignments: []
};

const emptyProductionWorkbench: ProductionWorkbenchData = {
  summary: {
    activeTasks: 0,
    plannedInputQty: "0.00",
    reportedInputQty: "0.00",
    reportedOutputQty: "0.00",
    totalProcessingFee: "0.00"
  },
  tasks: []
};

const emptyInventoryWorkbench: InventoryWorkbenchData = {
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

const emptyDeliveryWorkbench: DeliveryWorkbenchData = {
  summary: {
    planningOrders: 0,
    activeProductionTasks: 0,
    pendingOrders: 0,
    availableBatchLots: 0,
    createdDeliveryOrders: 0,
    pendingShipmentQty: "0.00"
  },
  planningOrders: [],
  productionTasks: [],
  pendingOrders: [],
  availableBatchLots: [],
  deliveryOrders: []
};

const showOverview = computed(() => activeChildPath.value === "/task-issuance/overview");
const showPendingLossReview = computed(() => activeChildPath.value === "/task-issuance/pending-loss-review");
const showReadyToIssue = computed(() => activeChildPath.value === "/task-issuance/ready-to-issue");
const showDemands = computed(() => activeChildPath.value === "/task-issuance/demands");
const showIssuedRecords = computed(() => activeChildPath.value === "/task-issuance/issued-records");
const showAssignmentDetail = computed(() => activeChildPath.value === "/task-issuance/assignment-detail");
const showOrderContext = computed(() => activeChildPath.value === "/task-issuance/order-context");
const showRegisterLossReview = computed(() => activeChildPath.value === "/task-issuance/register-loss-review");
const showCreateAssignment = computed(() => activeChildPath.value === "/task-issuance/create-assignment");

const workbench = ref<ProductionAssignmentWorkbenchData>(emptyWorkbench);
const productionWorkbench = ref<ProductionWorkbenchData>(emptyProductionWorkbench);
const inventoryWorkbench = ref<InventoryWorkbenchData>(emptyInventoryWorkbench);
const deliveryWorkbench = ref<DeliveryWorkbenchData>(emptyDeliveryWorkbench);
const loading = ref(false);
const reviewing = ref(false);
const printingColorSummary = ref(false);
const exportingColorSummary = ref(false);
const printingGreigeFabric = ref(false);
const exportingGreigeFabric = ref(false);
const printingRawMaterialPurchase = ref(false);
const exportingRawMaterialPurchase = ref(false);
const printingAssignment = ref(false);
const exporting = ref(false);
const exportingTracker = ref(false);
const printingTracker = ref(false);
const submitting = ref(false);
const loadState = ref<"idle" | "live" | "error">("idle");
const selectedOrderNo = ref("");
const selectedIssuedAssignmentNo = ref("");
const pendingLossReviewCurrentPage = ref(1);
const pendingLossReviewPageSize = ref(20);
const pendingLossReviewTotal = ref(0);
const readyToIssueCurrentPage = ref(1);
const readyToIssuePageSize = ref(20);
const readyToIssueTotal = ref(0);
const demandsCurrentPage = ref(1);
const demandsPageSize = ref(20);
const demandsTotal = ref(0);
const pagedDemands = ref<ProductionAssignmentDemand[]>([]);
const issuedAssignmentsCurrentPage = ref(1);
const issuedAssignmentsPageSize = ref(20);
const issuedAssignmentsTotal = ref(0);
const issuedAssignmentKeyword = ref("");
const issuedAssignmentFilters = reactive({
  merchandiser: "",
  issuedBy: "",
  onlyCurrentOrder: false,
  taskStatus: "",
  onlyActiveTasks: false,
  onlyExecutionAlerts: false,
  executionAlertType: "",
  sortMode: "ALERT_PRIORITY",
  riskLevel: ""
});
const lossReviewError = ref("");
const assignmentError = ref("");

const lossReviewForm = reactive<LossReviewFormState>({
  orderNo: "",
  lossRate: "0.08",
  note: "老板核损耗确认"
});

const assignmentForm = reactive<TaskIssuanceFormState>({
  orderNo: "",
  lossRate: "0.08",
  lossReviewNo: "",
  instructionSheetNo: "",
  embryoDetailNo: "",
  merchandiser: "",
  note: "老板确认后正式下达"
});

const canCreateAssignments = computed(
  () => authStore.isSuperAdmin || authStore.permissions.includes("production-assignment:create")
);
const canAccessProductionRoute = computed(
  () => authStore.isSuperAdmin || authStore.permissions.includes("production-task:route")
);
const canAccessInventoryRoute = computed(
  () => authStore.isSuperAdmin || authStore.permissions.includes("inventory:route")
);
const canAccessDeliveryRoute = computed(
  () => authStore.isSuperAdmin || authStore.permissions.includes("delivery:route")
);
const canAccessFinanceRoute = computed(
  () => authStore.isSuperAdmin || authStore.permissions.includes("finance:route")
);

const pendingLossReviewOrders = computed(() =>
  workbench.value.pendingOrders.filter((order) => order.latestLossReview === null)
);

const readyToIssueOrders = computed(() =>
  workbench.value.pendingOrders.filter((order) => order.latestLossReview !== null)
);

const loadNotice = computed(() => {
  if (loading.value) {
    return { label: "工作台加载中", message: "正在同步待核损耗订单、待下达订单和已下达记录。" };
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
      message: "任务下达工作台未能读取接口数据，当前保留空列表和表单。"
    };
  }

  return null;
});

const summaryCards = computed(() => [
  {
    label: "待衔接订单",
    value: String(workbench.value.summary.pendingOrders),
    caption: "仍处于老板环节，尚未正式生成生产任务的订单"
  },
  {
    label: "待核损耗",
    value: String(workbench.value.summary.pendingLossReviews),
    caption: "需要老板先做损耗判断并留下审核依据"
  },
  {
    label: "待正式下达",
    value: String(workbench.value.summary.readyToIssueOrders),
    caption: "已经完成核损耗，可继续填写加工指示单和投胚明细"
  },
  {
    label: "待生产缺口",
    value: workbench.value.summary.totalShortageQty,
    caption: "当前所有待衔接订单累计仍需覆盖的生产缺口"
  },
  {
    label: "返工状态",
    value: `${issuedAssignmentPendingReworkSummary.value.inProgress} / ${issuedAssignmentPendingReworkSummary.value.pending} / ${issuedAssignmentPendingReworkSummary.value.settled}`,
    caption: "返工中 / 未核销 / 已核销"
  }
]);

const selectedOrder = computed<ProductionAssignmentPendingOrder | null>(
  () => workbench.value.pendingOrders.find((order) => order.orderNo === selectedOrderNo.value) ?? null
);

const currentLossReview = computed<LossReviewRecord | null>(
  () => selectedOrder.value?.latestLossReview ?? null
);

const financeReworkReturnResult = computed(() => readFinanceReworkReturnResult(route.query));

const financeReworkTargetBatchNo = computed(() => financeReworkReturnResult.value?.batchNo ?? "");

const financeReworkReturnFeedbackBadge = computed(() => {
  return getFinanceReworkReturnBadge(financeReworkReturnResult.value)?.label ?? "";
});

const financeReworkReturnFeedbackTone = computed(() => {
  return getFinanceReworkReturnBadge(financeReworkReturnResult.value)?.tone ?? "";
});

const selectedDemands = computed<ProductionAssignmentDemand[]>(
  () => pagedDemands.value
);

const selectedIssuedAssignment = computed(
  () =>
    filteredIssuedAssignments.value.find(
      (assignment) => assignment.assignmentNo === selectedIssuedAssignmentNo.value
    ) ?? null
);

const issuedAssignmentExecutionSummary = computed(() => {
  if (!selectedIssuedAssignment.value) {
    return {
      productionStatus: "—",
      totalInputQty: "0.00",
      totalOutputQty: "0.00",
      inventoryStatus: "—",
      pendingInspectionTaskCount: "0",
      pendingInboundCount: "0",
      deliveryStatus: "—",
      shippedQty: "0.00",
      pendingDeliveryQty: "0.00"
    };
  }

  const relatedTasks = getIssuedAssignmentTasks(selectedIssuedAssignment.value);
  const relatedTaskNos = relatedTasks.map((task) => task.taskNo);
  const pendingInspectionTasks = getRelatedPendingInspectionTasksByOrder(
    selectedIssuedAssignment.value.salesOrderNo,
    relatedTaskNos
  );
  const pendingInboundRows = getRelatedPendingInboundRowsByOrder(relatedTaskNos);
  const deliveryOrder = deliveryWorkbench.value.pendingOrders.find(
    (order) => order.orderNo === selectedIssuedAssignment.value?.salesOrderNo
  );
  const hasInboundRecord = inventoryWorkbench.value.inbounds.some((row) => relatedTaskNos.includes(row.taskNo));
  const allTasksCompleted =
    relatedTasks.length > 0 && relatedTasks.every((task) => task.status === "COMPLETED");

  return {
    productionStatus:
      relatedTasks.length > 0
        ? buildTaskStatusSummary(relatedTasks)
        : formatDisplayValue(getIssuedAssignmentStatusLabel(selectedIssuedAssignment.value)),
    totalInputQty: sumTaskNumericField(relatedTasks, "totalInputQty"),
    totalOutputQty: sumTaskNumericField(relatedTasks, "totalOutputQty"),
    inventoryStatus:
      pendingInboundRows.length > 0
        ? "待正式入库"
        : pendingInspectionTasks.length > 0
          ? "待登记质检"
          : allTasksCompleted && !hasInboundRecord
            ? "待登记质检"
          : allTasksCompleted && hasInboundRecord
            ? "已入库完成"
          : "待回厂/进行中",
    pendingInspectionTaskCount: String(pendingInspectionTasks.length),
    pendingInboundCount: String(pendingInboundRows.length),
    deliveryStatus:
      deliveryOrder && Number(deliveryOrder.pendingQty) > 0
        ? "待安排发货"
        : deliveryOrder
          ? "部分发货中"
          : "已发货/未进入发货池",
    shippedQty: deliveryOrder?.shippedQty ?? "0.00",
    pendingDeliveryQty: deliveryOrder?.pendingQty ?? "0.00"
  };
});

const issuedAssignmentOrderTaskSummary = computed(() => {
  return buildIssuedAssignmentOrderTaskSummary(selectedIssuedAssignment.value);
});

function buildIssuedAssignmentOrderTaskSummary(
  assignment: {
    salesOrderNo: string;
    tasks?: Array<{
      taskNo: string;
      taskStatus: string;
      itemCode: string;
      merchandiser: string;
      plannedInputQty: string;
      totalInputQty: string;
      totalOutputQty: string;
    }>;
  } | null | undefined
) {
  if (!assignment) {
    return {
      taskCount: "0",
      statusSummary: "—",
      totalOutputQty: "0.00",
      tasks: []
    };
  }

  const relatedTasks = assignment.tasks && assignment.tasks.length > 0
    ? assignment.tasks.map((task) => ({
        taskNo: task.taskNo,
        salesOrderNo: assignment.salesOrderNo,
        itemCode: task.itemCode,
        merchandiser: task.merchandiser,
        status: task.taskStatus,
        plannedInputQty: task.plannedInputQty,
        totalInputQty: task.totalInputQty,
        totalOutputQty: task.totalOutputQty,
        totalProcessingFee: "0.00",
        processReports: []
      }))
    : productionWorkbench.value.tasks.filter(
        (task) => task.salesOrderNo === assignment.salesOrderNo
      );
  if (relatedTasks.length === 0) {
    return {
      taskCount: "0",
      statusSummary: "未命中任务",
      totalOutputQty: "0.00",
      tasks: []
    };
  }

  const statusMap = new Map<string, number>();
  let totalOutputQty = 0;
  for (const task of relatedTasks) {
    statusMap.set(task.status, (statusMap.get(task.status) ?? 0) + 1);
    totalOutputQty += parseDecimal(task.totalOutputQty);
  }

  const statusSummary = Array.from(statusMap.entries())
    .map(([status, count]) => `${status}×${count}`)
    .join(" / ");

  return {
    taskCount: String(relatedTasks.length),
    statusSummary,
    totalOutputQty: totalOutputQty.toFixed(2),
    tasks: relatedTasks
  };
}

function getIssuedAssignmentTasks(
  assignment:
    | {
        salesOrderNo: string;
        taskNo?: string;
        taskStatus?: string;
        merchandiser?: string;
        tasks?: Array<{
          taskNo: string;
          taskStatus: string;
          itemCode: string;
          merchandiser: string;
          plannedInputQty: string;
          totalInputQty: string;
          totalOutputQty: string;
        }>;
      }
    | null
    | undefined
) {
  return buildIssuedAssignmentOrderTaskSummary(assignment).tasks;
}

function getIssuedAssignmentPrimaryTaskNo(
  assignment:
    | {
        salesOrderNo: string;
        taskNo?: string;
        taskStatus?: string;
        merchandiser?: string;
        tasks?: Array<{
          taskNo: string;
          taskStatus: string;
          itemCode: string;
          merchandiser: string;
          plannedInputQty: string;
          totalInputQty: string;
          totalOutputQty: string;
        }>;
      }
    | null
    | undefined
) {
  const tasks = getIssuedAssignmentTasks(assignment);
  if (tasks.length > 0) {
    return tasks[0].taskNo;
  }
  return assignment?.taskNo?.trim() ?? "";
}

function getIssuedAssignmentPrimaryTaskLabel(
  assignment:
    | {
        salesOrderNo: string;
        taskNo?: string;
        taskStatus?: string;
        merchandiser?: string;
        tasks?: Array<{
          taskNo: string;
          taskStatus: string;
          itemCode: string;
          merchandiser: string;
          plannedInputQty: string;
          totalInputQty: string;
          totalOutputQty: string;
        }>;
      }
    | null
    | undefined
) {
  const tasks = getIssuedAssignmentTasks(assignment);
  if (tasks.length > 1) {
    return `${tasks[0].taskNo} 等${tasks.length}条`;
  }
  if (tasks.length === 1) {
    return tasks[0].taskNo;
  }
  return assignment?.taskNo?.trim() ?? "";
}

function getIssuedAssignmentTaskStatuses(
  assignment:
    | {
        salesOrderNo: string;
        taskNo?: string;
        taskStatus?: string;
        merchandiser?: string;
        tasks?: Array<{
          taskNo: string;
          taskStatus: string;
          itemCode: string;
          merchandiser: string;
          plannedInputQty: string;
          totalInputQty: string;
          totalOutputQty: string;
        }>;
      }
    | null
    | undefined
) {
  const tasks = getIssuedAssignmentTasks(assignment);
  if (tasks.length > 0) {
    return Array.from(
      new Set(
        tasks
          .map((task) => task.status.trim())
          .filter((status) => status.length > 0)
      )
    );
  }
  return assignment?.taskStatus?.trim() ? [assignment.taskStatus.trim()] : [];
}

function getIssuedAssignmentStatusLabel(
  assignment:
    | {
        salesOrderNo: string;
        taskNo?: string;
        taskStatus?: string;
        merchandiser?: string;
        tasks?: Array<{
          taskNo: string;
          taskStatus: string;
          itemCode: string;
          merchandiser: string;
          plannedInputQty: string;
          totalInputQty: string;
          totalOutputQty: string;
        }>;
      }
    | null
    | undefined
) {
  const tasks = getIssuedAssignmentTasks(assignment);
  if (tasks.length > 0) {
    return buildTaskStatusSummary(tasks);
  }
  return assignment?.taskStatus?.trim() ?? "";
}

const issuedAssignmentRiskSummary = computed(() => {
  return workbench.value.issuedAssignments.reduce(
    (summary, assignment) => {
      const risk = getIssuedAssignmentRisk(assignment.assignmentNo);
      if (risk.tone === "danger") {
        summary.danger += 1;
      } else if (risk.tone === "warning") {
        summary.warning += 1;
      } else if (risk.tone === "info") {
        summary.info += 1;
      } else if (risk.tone === "success") {
        summary.success += 1;
      }
      return summary;
    },
    {
      danger: 0,
      warning: 0,
      info: 0,
      success: 0
    }
  );
});

const issuedAssignmentOwnership = computed(() =>
  buildIssuedAssignmentOwnership(selectedIssuedAssignment.value)
);
const issuedAssignmentRisk = computed(() =>
  buildIssuedAssignmentRisk(selectedIssuedAssignment.value)
);
const issuedAssignmentAnomalies = computed(() =>
  buildIssuedAssignmentAnomalies(selectedIssuedAssignment.value)
);

const issuedAssignmentPendingReworkLots = computed(() => {
  if (!selectedIssuedAssignment.value?.salesOrderNo) {
    return [];
  }

  return deliveryWorkbench.value.availableBatchLots.filter(
    (lot) =>
      lot.orderNo === selectedIssuedAssignment.value?.salesOrderNo
      && (lot.pendingReworkNo?.trim() ?? "").length > 0
  );
});

const issuedAssignmentPendingReworkSummary = computed(() => {
  if (
    typeof deliveryWorkbench.value.summary.reworkInProgressLots === "number"
    && typeof deliveryWorkbench.value.summary.reworkPendingSettlementLots === "number"
    && typeof deliveryWorkbench.value.summary.reworkSettledLots === "number"
  ) {
    return {
      inProgress: deliveryWorkbench.value.summary.reworkInProgressLots,
      pending: deliveryWorkbench.value.summary.reworkPendingSettlementLots,
      settled: deliveryWorkbench.value.summary.reworkSettledLots
    };
  }

  return issuedAssignmentPendingReworkLots.value.reduce(
    (summary, lot) => {
      if (lot.pendingReworkSettlementStatus === "IN_PROGRESS") {
        summary.inProgress += 1;
        return summary;
      }
      if (lot.pendingReworkSettlementStatus === "SETTLED") {
        summary.settled += 1;
        return summary;
      }
      summary.pending += 1;
      return summary;
    },
    {
      inProgress: 0,
      pending: 0,
      settled: 0
    }
  );
});

function buildIssuedAssignmentOwnership(
  assignment: { taskNo: string; salesOrderNo: string; merchandiser: string; issuedAt: string | null } | null | undefined
) {
  if (!assignment) {
    return {
      owner: "—",
      reason: "未选中已下达记录",
      latestAction: "—",
      stallDuration: "—",
      stallTimestamp: null
    };
  }

  const relatedTasks = getIssuedAssignmentTasks(assignment);
  const relatedTaskNos = relatedTasks.map((task) => task.taskNo);
  const pendingInspectionTasks = getRelatedPendingInspectionTasksByOrder(assignment.salesOrderNo, relatedTaskNos);
  const pendingInspectionTask = pendingInspectionTasks[0];
  const pendingInboundRows = getRelatedPendingInboundRowsByOrder(relatedTaskNos);
  const pendingInboundRow = pendingInboundRows[0];
  const pendingDeliveryOrder = deliveryWorkbench.value.pendingOrders.find(
    (order) => order.orderNo === assignment.salesOrderNo
  );
  const createdDeliveryOrder = deliveryWorkbench.value.deliveryOrders.find(
    (order) => order.orderNo === assignment.salesOrderNo
  );
  const hasInboundRecord = inventoryWorkbench.value.inbounds.some((row) => relatedTaskNos.includes(row.taskNo));
  const latestProductionReportedAt = getLatestProductionReportedAtByOrder(assignment.salesOrderNo, relatedTaskNos);
  const latestInboundAt = getLatestInboundAtByOrder(assignment.salesOrderNo, relatedTaskNos);
  const allTasksCompleted =
    relatedTasks.length > 0 && relatedTasks.every((task) => task.status === "COMPLETED");

  if (relatedTasks.length === 0) {
    return {
      owner: assignment.merchandiser || "跟单员",
      reason: "任务已下达，但生产跟单工作台还没有执行记录。",
      latestAction: formatDisplayValue(assignment.issuedAt),
      stallDuration: formatStallDuration(assignment.issuedAt),
      stallTimestamp: assignment.issuedAt
    };
  }

  if (pendingInspectionTask) {
    return {
      owner: "仓管",
      reason: "生产已有产出，当前等待仓库登记质检。",
      latestAction: `生产累计产出 ${sumTaskNumericField(relatedTasks, "totalOutputQty")}`,
      stallDuration: formatStallDuration(latestProductionReportedAt ?? assignment.issuedAt),
      stallTimestamp: latestProductionReportedAt ?? assignment.issuedAt
    };
  }

  if (allTasksCompleted && !pendingInboundRow && !hasInboundRecord) {
    return {
      owner: "仓管",
      reason: "生产已完成，当前等待仓库登记质检。",
      latestAction: buildTaskStatusSummary(relatedTasks),
      stallDuration: formatStallDuration(latestProductionReportedAt ?? assignment.issuedAt),
      stallTimestamp: latestProductionReportedAt ?? assignment.issuedAt
    };
  }

  if (pendingInboundRow) {
    return {
      owner: "仓管",
      reason: "质检已登记，当前等待按缸号正式入库。",
      latestAction: formatDisplayValue(pendingInboundRow.inspectionDate),
      stallDuration: formatStallDuration(pendingInboundRow.inspectionDate),
      stallTimestamp: pendingInboundRow.inspectionDate
    };
  }

  if (pendingDeliveryOrder && parseDecimal(pendingDeliveryOrder.pendingQty) > 0) {
    return {
      owner: "理单员",
      reason: "库存已可发，当前等待安排客户发货。",
      latestAction: `已发 ${pendingDeliveryOrder.shippedQty} / 待发 ${pendingDeliveryOrder.pendingQty}`,
      stallDuration: formatStallDuration(latestInboundAt ?? latestProductionReportedAt ?? assignment.issuedAt),
      stallTimestamp: latestInboundAt ?? latestProductionReportedAt ?? assignment.issuedAt
    };
  }

  if (allTasksCompleted && hasInboundRecord && createdDeliveryOrder) {
    return {
      owner: "已收口",
      reason: "当前生产、仓库与发货没有待处理断点。",
      latestAction: formatDisplayValue(createdDeliveryOrder.createdAt),
      stallDuration: formatStallDuration(createdDeliveryOrder.createdAt),
      stallTimestamp: createdDeliveryOrder.createdAt
    };
  }

  return {
    owner: assignment.merchandiser || "跟单员",
    reason: "当前订单仍有任务在生产执行中。",
    latestAction: buildTaskStatusSummary(relatedTasks),
    stallDuration: formatStallDuration(latestProductionReportedAt ?? assignment.issuedAt),
    stallTimestamp: latestProductionReportedAt ?? assignment.issuedAt
  };
}

const issuedAssignmentExecutionAlerts = computed(() =>
  buildIssuedAssignmentExecutionAlerts(selectedIssuedAssignment.value)
);

function buildIssuedAssignmentExecutionAlerts(
  assignment: { taskNo: string; salesOrderNo: string } | null | undefined
) {
  if (!assignment) {
    return [] as Array<{ label: string; message: string; tone: "warning" | "info" | "success" }>;
  }

  const relatedTasks = getIssuedAssignmentTasks(assignment);
  const relatedTaskNos = relatedTasks.map((task) => task.taskNo);
  const pendingInspectionTasks = getRelatedPendingInspectionTasksByOrder(assignment.salesOrderNo, relatedTaskNos);
  const pendingInboundRows = getRelatedPendingInboundRowsByOrder(relatedTaskNos);
  const pendingDeliveryOrder = deliveryWorkbench.value.pendingOrders.find(
    (order) => order.orderNo === assignment.salesOrderNo
  );
  const createdDeliveryOrders = deliveryWorkbench.value.deliveryOrders.filter(
    (order) => order.orderNo === assignment.salesOrderNo
  );
  const allTasksCompleted =
    relatedTasks.length > 0 && relatedTasks.every((task) => task.status === "COMPLETED");
  const anyTaskStarted = relatedTasks.some(
    (task) => parseDecimal(task.totalInputQty) > 0 || task.processReports.length > 0
  );

  const alerts: Array<{ label: string; message: string; tone: "warning" | "info" | "success" }> = [];

  if (relatedTasks.length === 0) {
    alerts.push({
      label: "待开始跟单",
      message: "任务已下达，但生产跟单工作台还没有命中当前订单的执行数据。",
      tone: "warning"
    });
    return alerts;
  }

  if (!anyTaskStarted && !allTasksCompleted) {
    alerts.push({
      label: "待工序上报",
      message: "当前订单关联任务已下达，但跟单员还没有开始上报投料、产出和加工费。",
      tone: "warning"
    });
  } else if (!allTasksCompleted) {
    alerts.push({
      label: "生产进行中",
      message: `当前订单累计投料 ${sumTaskNumericField(relatedTasks, "totalInputQty")}，累计产出 ${sumTaskNumericField(relatedTasks, "totalOutputQty")}，仍需继续跟进工序执行。`,
      tone: "info"
    });
  }

  if (pendingInspectionTasks.length > 0) {
    alerts.push({
      label: "待登记质检",
      message: `仓库当前还有 ${pendingInspectionTasks.length} 条待收货任务尚未生成质检记录。`,
      tone: "warning"
    });
  }

  if (pendingInboundRows.length > 0) {
    alerts.push({
      label: "待正式入库",
      message: `当前已有 ${pendingInboundRows.length} 条质检记录待按缸号正式入库。`,
      tone: "warning"
    });
  }

  if (allTasksCompleted && !pendingInboundRows.length) {
    const hasInboundRecord = inventoryWorkbench.value.inbounds.some((row) => relatedTaskNos.includes(row.taskNo));
    if (!hasInboundRecord) {
      alerts.push({
        label: "待登记质检",
        message: "当前订单关联任务都已完成，但仓库还没有登记质检或正式入库记录。",
        tone: "warning"
      });
    }
  }

  if (pendingDeliveryOrder && parseDecimal(pendingDeliveryOrder.pendingQty) > 0) {
    alerts.push({
      label: "待安排发货",
      message: `订单仍有 ${pendingDeliveryOrder.pendingQty} 待发数量，当前已发 ${pendingDeliveryOrder.shippedQty}。`,
      tone: "warning"
    });
  }

  if (
    alerts.length === 0 &&
    allTasksCompleted &&
    pendingInspectionTasks.length === 0 &&
    pendingInboundRows.length === 0 &&
    inventoryWorkbench.value.inbounds.some((row) => relatedTaskNos.includes(row.taskNo))
  ) {
    alerts.push({
      label: "流程已收口",
      message:
        createdDeliveryOrders.length > 0
          ? `当前已形成 ${createdDeliveryOrders.length} 张发货单，生产、仓库与发货都没有待处理断点。`
          : "生产、仓库与发货当前都没有待处理断点。",
      tone: "success"
    });
  }

  return alerts;
}

const issuedMerchandiserOptions = computed(() =>
  Array.from(
    new Set(
      workbench.value.issuedAssignments
        .map((assignment) => assignment.merchandiser.trim())
        .filter((value) => value.length > 0)
    )
  )
);

const issuedByOptions = computed(() =>
  Array.from(
    new Set(
      workbench.value.issuedAssignments
        .map((assignment) => assignment.issuedBy.trim())
        .filter((value) => value.length > 0)
    )
  )
);

const issuedTaskStatusOptions = computed(() =>
  Array.from(
    new Set(
      workbench.value.issuedAssignments
        .flatMap((assignment) => getIssuedAssignmentTaskStatuses(assignment))
        .filter((value) => value.length > 0)
    )
  )
);

const filteredIssuedAssignments = computed(() => {
  const keyword = issuedAssignmentKeyword.value.trim().toLowerCase();
  const filteredAssignments = workbench.value.issuedAssignments.filter((assignment) => {
    if (keyword) {
      const matchedKeyword = [
        assignment.assignmentNo,
        assignment.salesOrderNo,
        assignment.instructionSheetNo,
        assignment.merchandiser
      ]
        .filter(Boolean)
        .some((value) => value.toLowerCase().includes(keyword));
      if (!matchedKeyword) {
        return false;
      }
    }

    if (
      issuedAssignmentFilters.merchandiser &&
      assignment.merchandiser !== issuedAssignmentFilters.merchandiser
    ) {
      return false;
    }

    if (issuedAssignmentFilters.issuedBy && assignment.issuedBy !== issuedAssignmentFilters.issuedBy) {
      return false;
    }

    if (
      issuedAssignmentFilters.taskStatus &&
      !getIssuedAssignmentTaskStatuses(assignment).includes(issuedAssignmentFilters.taskStatus)
    ) {
      return false;
    }

    if (
      issuedAssignmentFilters.onlyCurrentOrder &&
      selectedOrderNo.value &&
      assignment.salesOrderNo !== selectedOrderNo.value
    ) {
      return false;
    }

    if (
      issuedAssignmentFilters.onlyActiveTasks &&
      getIssuedAssignmentTaskStatuses(assignment).every((status) => status === "COMPLETED")
    ) {
      return false;
    }

    if (issuedAssignmentFilters.onlyExecutionAlerts && !hasExecutionAlerts(assignment.assignmentNo)) {
      return false;
    }

    if (
      issuedAssignmentFilters.executionAlertType &&
      !hasExecutionAlertType(assignment.assignmentNo, issuedAssignmentFilters.executionAlertType)
    ) {
      return false;
    }

    if (
      issuedAssignmentFilters.riskLevel &&
      getIssuedAssignmentRisk(assignment.assignmentNo).label !== issuedAssignmentFilters.riskLevel
    ) {
      return false;
    }

    return true;
  });

  return [...filteredAssignments].sort((left, right) => {
    if (issuedAssignmentFilters.sortMode === "ISSUED_AT_DESC") {
      return compareIssuedAtDesc(left.issuedAt, right.issuedAt);
    }

    const priorityDiff =
      getExecutionAlertPriority(left.assignmentNo) - getExecutionAlertPriority(right.assignmentNo);
    if (priorityDiff !== 0) {
      return priorityDiff;
    }

    const toneDiff = getExecutionAlertToneRank(left.assignmentNo) - getExecutionAlertToneRank(right.assignmentNo);
    if (toneDiff !== 0) {
      return toneDiff;
    }

    return compareIssuedAtDesc(left.issuedAt, right.issuedAt);
  });
});

const canSubmitAssignments = computed(
  () => Boolean(selectedOrder.value) && Boolean(currentLossReview.value) && canCreateAssignments.value
);

const assignmentLockedReason = computed(() => {
  if (!selectedOrder.value) {
    return "请选择订单后再正式下达生产任务。";
  }
  if (!canCreateAssignments.value) {
    return "当前账号只有查看权限，不能正式下达生产任务。";
  }
  if (!currentLossReview.value) {
    return "必须先登记老板核损耗后才能正式下达。";
  }
  return "";
});

function selectOrder(orderNo: string) {
  selectedOrderNo.value = orderNo;
  syncFormsWithSelectedOrder();
  updateRoutePendingOrdersState();
  updateRouteDemandsState();
}

function selectIssuedAssignment(assignmentNo: string) {
  selectedIssuedAssignmentNo.value = assignmentNo;
  const matchedAssignment = workbench.value.issuedAssignments.find(
    (assignment) => assignment.assignmentNo === assignmentNo
  );
  if (matchedAssignment) {
    selectedOrderNo.value = matchedAssignment.salesOrderNo;
    syncFormsWithSelectedOrder();
  }
  void router.push({
    path: "/task-issuance/assignment-detail",
      query: {
        ...route.query,
        issuedPage: String(issuedAssignmentsCurrentPage.value),
        issuedSize: String(issuedAssignmentsPageSize.value),
        assignmentNo,
        orderNo: (matchedAssignment?.salesOrderNo ?? selectedOrderNo.value) || undefined
      }
    });
}

function handleIssuedAssignmentsCurrentPageChange(page: number) {
  issuedAssignmentsCurrentPage.value = page;
  selectedIssuedAssignmentNo.value = "";
  updateRouteIssuedAssignmentsState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleIssuedAssignmentsPageSizeChange(size: number) {
  issuedAssignmentsPageSize.value = size;
  issuedAssignmentsCurrentPage.value = 1;
  selectedIssuedAssignmentNo.value = "";
  updateRouteIssuedAssignmentsState();
  void loadWorkbench({ syncFromRoute: false });
}

function openIssuedAssignmentProductionTracking() {
  const primaryTaskNo = getIssuedAssignmentPrimaryTaskNo(selectedIssuedAssignment.value);
  if (!selectedIssuedAssignment.value?.salesOrderNo || !primaryTaskNo) {
    return;
  }
  void openProductionTracking(primaryTaskNo, selectedIssuedAssignment.value.salesOrderNo);
}

function openIssuedAssignmentInventoryTracking() {
  const primaryTaskNo = getIssuedAssignmentPrimaryTaskNo(selectedIssuedAssignment.value);
  if (!selectedIssuedAssignment.value?.salesOrderNo || !primaryTaskNo) {
    return;
  }
  void openInventoryTracking(primaryTaskNo, selectedIssuedAssignment.value.salesOrderNo);
}

function openIssuedAssignmentDeliveryTracking() {
  if (!selectedIssuedAssignment.value?.salesOrderNo) {
    return;
  }
  void router.push({
    path: "/delivery/pending-orders",
    query: {
      orderNo: selectedIssuedAssignment.value.salesOrderNo,
      source: "task-issuance"
    }
  });
}

function openIssuedAssignmentFinanceTracking(
  lot: {
    pendingReworkNo: string;
    batchNo: string;
    processType?: string;
    outsourceFactory: string;
    pendingReworkReturnedAt?: string | null;
  }
) {
  if (!lot) {
    return;
  }

  const returnedAt = lot.pendingReworkReturnedAt?.trim() ?? "";
  const returnedDate = returnedAt ? returnedAt.slice(0, 10) : "";
  void router.push({
    path: "/finance/pending-rework-candidates",
    query: {
      focus: "pending-rework",
      source: "task-issuance",
      orderNo: selectedIssuedAssignment.value?.salesOrderNo ?? "",
      reworkNo: lot.pendingReworkNo,
      batchNo: lot.batchNo,
      processType: lot.processType ?? "",
      factory: lot.outsourceFactory,
      dateStart: returnedDate,
      dateEnd: returnedDate
    }
  });
}

function openRelatedProductionTracking(taskNo: string) {
  if (!selectedIssuedAssignment.value?.salesOrderNo) {
    return;
  }
  void openProductionTracking(taskNo, selectedIssuedAssignment.value.salesOrderNo);
}

function openRelatedInventoryTracking(taskNo: string) {
  if (!selectedIssuedAssignment.value?.salesOrderNo) {
    return;
  }
  void openInventoryTracking(taskNo, selectedIssuedAssignment.value.salesOrderNo);
}

function openProductionTracking(taskNo: string, salesOrderNo: string) {
  return router.push({
    path: "/production/tasks",
    query: {
      taskNo,
      orderNo: salesOrderNo,
      source: "task-issuance"
    }
  });
}

function openInventoryTracking(taskNo: string, salesOrderNo: string) {
  return router.push({
    path: "/inventory/pending-tasks",
    query: {
      taskNo,
      orderNo: salesOrderNo,
      source: "task-issuance"
    }
  });
}

function hasExecutionAlerts(assignmentNo: string) {
  const assignment = workbench.value.issuedAssignments.find((item) => item.assignmentNo === assignmentNo);
  if (!assignment) {
    return false;
  }
  return buildIssuedAssignmentExecutionAlerts(assignment).some((alert) => alert.tone !== "success");
}

function hasExecutionAlertType(assignmentNo: string, alertType: string) {
  const assignment = workbench.value.issuedAssignments.find((item) => item.assignmentNo === assignmentNo);
  if (!assignment) {
    return false;
  }
  return buildIssuedAssignmentExecutionAlerts(assignment).some((alert) => alert.label === alertType);
}

function getPrimaryExecutionAlertLabel(assignmentNo: string) {
  const assignment = workbench.value.issuedAssignments.find((item) => item.assignmentNo === assignmentNo);
  if (!assignment) {
    return null;
  }
  const alerts = buildIssuedAssignmentExecutionAlerts(assignment);
  if (alerts.length === 0) {
    return null;
  }
  return [...alerts].sort(compareExecutionAlerts)[0]?.label ?? null;
}

function getExecutionAlertPriority(assignmentNo: string) {
  const primaryLabel = getPrimaryExecutionAlertLabel(assignmentNo);
  return getExecutionAlertLabelRank(primaryLabel);
}

function getExecutionAlertToneRank(assignmentNo: string) {
  const assignment = workbench.value.issuedAssignments.find((item) => item.assignmentNo === assignmentNo);
  if (!assignment) {
    return 99;
  }
  const alerts = buildIssuedAssignmentExecutionAlerts(assignment);
  if (alerts.length === 0) {
    return 99;
  }
  const primaryAlert = [...alerts].sort(compareExecutionAlerts)[0];
  return primaryAlert ? getExecutionAlertToneValue(primaryAlert.tone) : 99;
}

function getIssuedAssignmentOwnership(assignmentNo: string) {
  const assignment = workbench.value.issuedAssignments.find((item) => item.assignmentNo === assignmentNo);
  return buildIssuedAssignmentOwnership(assignment);
}

function buildIssuedAssignmentRisk(
  assignment:
    | { taskNo: string; salesOrderNo: string; merchandiser: string; issuedAt: string | null }
    | null
    | undefined
) {
  const ownership = buildIssuedAssignmentOwnership(assignment);
  const alertCount = buildIssuedAssignmentExecutionAlerts(assignment).filter(
    (alert) => alert.tone !== "success"
  ).length;
  if (!assignment) {
    return {
      label: "—",
      tone: "neutral"
    } as const;
  }
  if (ownership.owner === "已收口" || alertCount === 0) {
    return {
      label: "已收口",
      tone: "success"
    } as const;
  }

  const stallHours = getStallHours(ownership.stallTimestamp);
  if (stallHours >= 72) {
    return {
      label: "高风险",
      tone: "danger"
    } as const;
  }
  if (stallHours >= 24) {
    return {
      label: "需催办",
      tone: "warning"
    } as const;
  }
  return {
    label: "跟进中",
    tone: "info"
  } as const;
}

function getIssuedAssignmentRisk(assignmentNo: string) {
  const assignment = workbench.value.issuedAssignments.find((item) => item.assignmentNo === assignmentNo);
  return buildIssuedAssignmentRisk(assignment);
}

function toggleRiskLevelFilter(riskLevel: string) {
  issuedAssignmentFilters.riskLevel =
    issuedAssignmentFilters.riskLevel === riskLevel ? "" : riskLevel;
  if (issuedAssignmentFilters.riskLevel === "已收口") {
    issuedAssignmentFilters.onlyExecutionAlerts = false;
    issuedAssignmentFilters.executionAlertType = "";
    return;
  }
  if (issuedAssignmentFilters.riskLevel) {
    issuedAssignmentFilters.onlyExecutionAlerts = true;
  }
}

function buildIssuedAssignmentAnomalies(
  assignment:
    | { taskNo: string; salesOrderNo: string; merchandiser: string; issuedAt: string | null }
    | null
    | undefined
) {
  if (!assignment) {
    return [] as Array<{ label: string; message: string }>;
  }

  const relatedTasks = getIssuedAssignmentTasks(assignment);
  const relatedTaskNos = relatedTasks.map((task) => task.taskNo);
  const pendingInspectionTask = getRelatedPendingInspectionTasksByOrder(assignment.salesOrderNo, relatedTaskNos)[0];
  const pendingInboundRow = getRelatedPendingInboundRowsByOrder(relatedTaskNos)[0];
  const hasInboundRecord = inventoryWorkbench.value.inbounds.some((row) => relatedTaskNos.includes(row.taskNo));
  const latestInboundAt = getLatestInboundAtByOrder(assignment.salesOrderNo, relatedTaskNos);
  const latestProductionReportedAt = getLatestProductionReportedAtByOrder(assignment.salesOrderNo, relatedTaskNos);
  const pendingDeliveryOrder = deliveryWorkbench.value.pendingOrders.find(
    (order) => order.orderNo === assignment.salesOrderNo
  );
  const availableDeliveryLots = deliveryWorkbench.value.availableBatchLots.filter(
    (lot) => lot.orderNo === assignment.salesOrderNo && parseDecimal(lot.availableQty) > 0
  );

  const anomalies: Array<{ label: string; message: string }> = [];

  if (relatedTasks.length > 1) {
    anomalies.push({
      label: "多任务订单需复核",
      message: `当前订单关联 ${relatedTasks.length} 条生产任务，建议结合生产、仓库和理单页继续复核明细任务。`
    });
  }

  if (
    relatedTasks.length > 0 &&
    getStallHours(assignment.issuedAt) >= 24 &&
    relatedTasks.every(
      (task) => parseDecimal(task.totalInputQty) <= 0 && task.processReports.length === 0
    )
  ) {
    anomalies.push({
      label: "下达后长期无上报",
      message: "当前订单关联任务已下达超过 24 小时，仍没有任何工序上报记录。"
    });
  }

  if (
    relatedTasks.length > 0 &&
    relatedTasks.every((task) => task.status === "COMPLETED") &&
    !pendingInboundRow &&
    !hasInboundRecord
  ) {
    anomalies.push({
      label: "生产完成但待质检",
      message: "当前订单关联任务都已显示完成，但既没有质检记录，也没有正式入库记录。"
    });
  }

  if (
    relatedTasks.length > 0 &&
    relatedTasks.every((task) => task.status === "COMPLETED") &&
    pendingInboundRow
  ) {
    anomalies.push({
      label: "生产完成但待入库",
      message: "当前订单关联任务都已完成且质检已登记，但当前仍未正式入库。"
    });
  }

  if (
    pendingDeliveryOrder &&
    availableDeliveryLots.length > 0 &&
    parseDecimal(pendingDeliveryOrder.pendingQty) > 0 &&
    getStallHours(latestInboundAt ?? latestProductionReportedAt ?? assignment.issuedAt) >= 24
  ) {
    anomalies.push({
      label: "已可发但长期未发货",
      message: `当前仍有 ${pendingDeliveryOrder.pendingQty} 待发数量，且已有 ${availableDeliveryLots.length} 个可发缸号超过 24 小时未继续发货。`
    });
  }

  return anomalies;
}

function syncSelectedOrder() {
  const routeOrderNo = typeof route.query.orderNo === "string" ? route.query.orderNo : "";
  const matchedByRoute = workbench.value.pendingOrders.find(
    (order) => order.orderNo === routeOrderNo
  );
  const matchedOrder = workbench.value.pendingOrders.find(
    (order) => order.orderNo === selectedOrderNo.value
  );
  selectedOrderNo.value =
    matchedByRoute?.orderNo ??
    matchedOrder?.orderNo ??
    workbench.value.pendingOrders[0]?.orderNo ??
    "";
  syncFormsWithSelectedOrder();

  const matchedAssignment = filteredIssuedAssignments.value.find(
    (assignment) => assignment.assignmentNo === selectedIssuedAssignmentNo.value
  );
  selectedIssuedAssignmentNo.value =
    matchedAssignment?.assignmentNo ?? filteredIssuedAssignments.value[0]?.assignmentNo ?? "";
}

function resetAssignmentEntryFields() {
  assignmentForm.instructionSheetNo = "";
  assignmentForm.embryoDetailNo = "";
  assignmentForm.merchandiser = "";
  assignmentForm.note = "老板确认后正式下达";
  assignmentError.value = "";
}

function syncFormsWithSelectedOrder() {
  const order = selectedOrder.value;
  lossReviewError.value = "";
  assignmentError.value = "";

  if (!order) {
    lossReviewForm.orderNo = "";
    lossReviewForm.lossRate = "0.08";
    lossReviewForm.note = "老板核损耗确认";
    assignmentForm.orderNo = "";
    assignmentForm.lossRate = "0.08";
    assignmentForm.lossReviewNo = "";
    resetAssignmentEntryFields();
    return;
  }

  lossReviewForm.orderNo = order.orderNo;
  assignmentForm.orderNo = order.orderNo;
  resetAssignmentEntryFields();

  if (order.latestLossReview) {
    lossReviewForm.lossRate = order.latestLossReview.lossRate;
    lossReviewForm.note = order.latestLossReview.note;
    assignmentForm.lossRate = order.latestLossReview.lossRate;
    assignmentForm.lossReviewNo = order.latestLossReview.reviewNo;
    return;
  }

  lossReviewForm.lossRate = "0.08";
  lossReviewForm.note = "老板核损耗确认";
  assignmentForm.lossRate = "0.08";
  assignmentForm.lossReviewNo = "";
}

function syncIssuedAssignmentsPageStateFromRoute() {
  issuedAssignmentsCurrentPage.value = normalizePositiveInteger(route.query.issuedPage, 1);
  issuedAssignmentsPageSize.value = normalizePositiveInteger(route.query.issuedSize, 20);
}

function syncPendingOrdersPageStateFromRoute() {
  pendingLossReviewCurrentPage.value = normalizePositiveInteger(route.query.pendingLossReviewPage, 1);
  pendingLossReviewPageSize.value = normalizePositiveInteger(route.query.pendingLossReviewSize, 20);
  readyToIssueCurrentPage.value = normalizePositiveInteger(route.query.readyToIssuePage, 1);
  readyToIssuePageSize.value = normalizePositiveInteger(route.query.readyToIssueSize, 20);
}

function syncDemandsPageStateFromRoute() {
  demandsCurrentPage.value = normalizePositiveInteger(route.query.demandsPage, 1);
  demandsPageSize.value = normalizePositiveInteger(route.query.demandsSize, 20);
}

function updateRoutePendingOrdersState() {
  void router.replace({
    query: {
      ...route.query,
      pendingLossReviewPage: String(pendingLossReviewCurrentPage.value),
      pendingLossReviewSize: String(pendingLossReviewPageSize.value),
      readyToIssuePage: String(readyToIssueCurrentPage.value),
      readyToIssueSize: String(readyToIssuePageSize.value),
      orderNo: selectedOrderNo.value || undefined
    }
  });
}

function updateRouteDemandsState() {
  void router.replace({
    query: {
      ...route.query,
      demandsPage: String(demandsCurrentPage.value),
      demandsSize: String(demandsPageSize.value),
      orderNo: selectedOrderNo.value || undefined
    }
  });
}

function updateRouteIssuedAssignmentsState() {
  void router.replace({
    query: {
      ...route.query,
      issuedPage: String(issuedAssignmentsCurrentPage.value),
      issuedSize: String(issuedAssignmentsPageSize.value),
      assignmentNo: selectedIssuedAssignmentNo.value || undefined,
      orderNo: selectedOrderNo.value || undefined
    }
  });
}

function handlePendingLossReviewCurrentPageChange(page: number) {
  pendingLossReviewCurrentPage.value = page;
  selectedOrderNo.value = "";
  updateRoutePendingOrdersState();
  void loadWorkbench({ syncFromRoute: false });
}

function handlePendingLossReviewPageSizeChange(size: number) {
  pendingLossReviewPageSize.value = size;
  pendingLossReviewCurrentPage.value = 1;
  selectedOrderNo.value = "";
  updateRoutePendingOrdersState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleReadyToIssueCurrentPageChange(page: number) {
  readyToIssueCurrentPage.value = page;
  selectedOrderNo.value = "";
  updateRoutePendingOrdersState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleReadyToIssuePageSizeChange(size: number) {
  readyToIssuePageSize.value = size;
  readyToIssueCurrentPage.value = 1;
  selectedOrderNo.value = "";
  updateRoutePendingOrdersState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleDemandsCurrentPageChange(page: number) {
  demandsCurrentPage.value = page;
  updateRouteDemandsState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleDemandsPageSizeChange(size: number) {
  demandsPageSize.value = size;
  demandsCurrentPage.value = 1;
  updateRouteDemandsState();
  void loadWorkbench({ syncFromRoute: false });
}

async function loadWorkbench(options: { syncFromRoute?: boolean } = {}) {
  loading.value = true;
  try {
    if (options.syncFromRoute !== false) {
      syncPendingOrdersPageStateFromRoute();
      syncDemandsPageStateFromRoute();
      syncIssuedAssignmentsPageStateFromRoute();
    }
    const [assignmentData, pendingLossReviewPage, readyToIssuePage, issuedAssignmentsPage, productionData, inventoryData, deliveryData] = await Promise.all([
      fetchProductionAssignmentWorkbench(),
      fetchProductionAssignmentPendingOrdersPage("pending-loss-review", {
        page: pendingLossReviewCurrentPage.value,
        size: pendingLossReviewPageSize.value
      }),
      fetchProductionAssignmentPendingOrdersPage("ready-to-issue", {
        page: readyToIssueCurrentPage.value,
        size: readyToIssuePageSize.value
      }),
      fetchProductionAssignmentIssuedRecordsPage({
        page: issuedAssignmentsCurrentPage.value,
        size: issuedAssignmentsPageSize.value
      }),
      fetchProductionWorkbench(),
      fetchInventoryWorkbench(),
      fetchDeliveryWorkbench()
    ]);
    workbench.value = {
      ...assignmentData,
      pendingOrders: [
        ...pendingLossReviewPage.items,
        ...readyToIssuePage.items
      ],
      issuedAssignments: issuedAssignmentsPage.items
    };
    pendingLossReviewTotal.value = pendingLossReviewPage.total;
    readyToIssueTotal.value = readyToIssuePage.total;
    issuedAssignmentsTotal.value = issuedAssignmentsPage.total;
    productionWorkbench.value = productionData;
    inventoryWorkbench.value = inventoryData;
    deliveryWorkbench.value = deliveryData;
    loadState.value = "live";
    syncSelectedOrder();
    if (selectedOrderNo.value) {
      const demandsPage = await fetchProductionAssignmentDemandsPage({
        orderNo: selectedOrderNo.value,
        page: demandsCurrentPage.value,
        size: demandsPageSize.value
      });
      pagedDemands.value = demandsPage.items;
      demandsTotal.value = demandsPage.total;
    } else {
      pagedDemands.value = [];
      demandsTotal.value = 0;
    }
    updateRoutePendingOrdersState();
    updateRouteDemandsState();
    updateRouteIssuedAssignmentsState();
  } catch {
    workbench.value = emptyWorkbench;
    productionWorkbench.value = emptyProductionWorkbench;
    inventoryWorkbench.value = emptyInventoryWorkbench;
    deliveryWorkbench.value = emptyDeliveryWorkbench;
    loadState.value = "error";
    selectedOrderNo.value = "";
    selectedIssuedAssignmentNo.value = "";
    pendingLossReviewTotal.value = 0;
    readyToIssueTotal.value = 0;
    pagedDemands.value = [];
    demandsTotal.value = 0;
    issuedAssignmentsTotal.value = 0;
    syncFormsWithSelectedOrder();
  } finally {
    loading.value = false;
  }
}

async function submitLossReview() {
  lossReviewError.value = "";

  let submission;
  try {
    submission = buildLossReviewSubmission(lossReviewForm);
  } catch (error) {
    const message = readError(error);
    lossReviewError.value = message;
    ElMessage.error(message);
    return;
  }

  reviewing.value = true;
  try {
    const result = await createLossReview(submission.orderNo, submission.payload);
    ElMessage.success(`老板核损耗已登记：${result.reviewNo}`);
    await loadWorkbench();
    selectedOrderNo.value = submission.orderNo;
    syncSelectedOrder();
  } catch (error) {
    const message = readError(error);
    lossReviewError.value = message;
    ElMessage.error(message);
  } finally {
    reviewing.value = false;
  }
}

async function submitAssignment() {
  assignmentError.value = "";

  let submission;
  try {
    submission = buildTaskIssuanceSubmission(assignmentForm);
  } catch (error) {
    const message = readError(error);
    assignmentError.value = message;
    ElMessage.error(message);
    return;
  }

  submitting.value = true;
  try {
    const result = await createProductionAssignment(
      submission.orderNo,
      submission.payload
    );
    ElMessage.success(`生产任务已下达：${result.assignmentNo}`);
    resetAssignmentEntryFields();
    await loadWorkbench();
  } catch (error) {
    const message = readError(error);
    assignmentError.value = message;
    ElMessage.error(message);
  } finally {
    submitting.value = false;
  }
}

async function submitAssignmentExport() {
  assignmentError.value = "";

  let submission;
  try {
    submission = buildTaskIssuanceSubmission(assignmentForm);
  } catch (error) {
    const message = readError(error);
    assignmentError.value = message;
    ElMessage.error(message);
    return;
  }

  exporting.value = true;
  try {
    const workbook = await exportProductionAssignmentWorkbook(
      submission.orderNo,
      submission.payload
    );
    downloadWorkbook(workbook.fileName, workbook.blob);
    ElMessage.success(`已导出 ${workbook.fileName}`);
  } catch (error) {
    const message = readError(error);
    assignmentError.value = message;
    ElMessage.error(message);
  } finally {
    exporting.value = false;
  }
}

async function submitAssignmentPrint() {
  assignmentError.value = "";

  let submission;
  try {
    submission = buildTaskIssuanceSubmission(assignmentForm);
  } catch (error) {
    const message = readError(error);
    assignmentError.value = message;
    ElMessage.error(message);
    return;
  }

  printingAssignment.value = true;
  try {
    const html = await fetchProductionAssignmentPrintHtml(
      submission.orderNo,
      submission.payload
    );
    openPrintWindow(html);
    ElMessage.success("已打开加工指示单打印页");
  } catch (error) {
    const message = readError(error);
    assignmentError.value = message;
    ElMessage.error(message);
  } finally {
    printingAssignment.value = false;
  }
}

async function submitColorSummaryExport() {
  assignmentError.value = "";

  if (!selectedOrder.value || !currentLossReview.value) {
    const message = assignmentLockedReason.value || "请先选择已核损耗订单";
    assignmentError.value = message;
    ElMessage.error(message);
    return;
  }

  exportingColorSummary.value = true;
  try {
    const workbook = await exportColorInventorySummaryWorkbook(selectedOrder.value.orderNo);
    downloadWorkbook(workbook.fileName, workbook.blob);
    ElMessage.success(`已导出 ${workbook.fileName}`);
  } catch (error) {
    const message = readError(error);
    assignmentError.value = message;
    ElMessage.error(message);
  } finally {
    exportingColorSummary.value = false;
  }
}

async function submitColorSummaryPrint() {
  assignmentError.value = "";

  if (!selectedOrder.value || !currentLossReview.value) {
    const message = assignmentLockedReason.value || "请先选择已核损耗订单";
    assignmentError.value = message;
    ElMessage.error(message);
    return;
  }

  printingColorSummary.value = true;
  try {
    const html = await fetchColorInventorySummaryPrintHtml(selectedOrder.value.orderNo);
    openPrintWindow(html);
    ElMessage.success("已打开颜色库存汇总打印页");
  } catch (error) {
    const message = readError(error);
    assignmentError.value = message;
    ElMessage.error(message);
  } finally {
    printingColorSummary.value = false;
  }
}

async function submitGreigeFabricExport() {
  assignmentError.value = "";

  if (!selectedOrder.value || !currentLossReview.value) {
    const message = assignmentLockedReason.value || "请先选择已核损耗订单";
    assignmentError.value = message;
    ElMessage.error(message);
    return;
  }

  exportingGreigeFabric.value = true;
  try {
    const workbook = await exportGreigeFabricWorkbook(selectedOrder.value.orderNo);
    downloadWorkbook(workbook.fileName, workbook.blob);
    ElMessage.success(`已导出 ${workbook.fileName}`);
  } catch (error) {
    const message = readError(error);
    assignmentError.value = message;
    ElMessage.error(message);
  } finally {
    exportingGreigeFabric.value = false;
  }
}

async function submitGreigeFabricPrint() {
  assignmentError.value = "";

  if (!selectedOrder.value || !currentLossReview.value) {
    const message = assignmentLockedReason.value || "请先选择已核损耗订单";
    assignmentError.value = message;
    ElMessage.error(message);
    return;
  }

  printingGreigeFabric.value = true;
  try {
    const html = await fetchGreigeFabricPrintHtml(selectedOrder.value.orderNo);
    openPrintWindow(html);
    ElMessage.success("已打开坯布明细打印页");
  } catch (error) {
    const message = readError(error);
    assignmentError.value = message;
    ElMessage.error(message);
  } finally {
    printingGreigeFabric.value = false;
  }
}

async function submitRawMaterialPurchaseExport() {
  assignmentError.value = "";

  if (!selectedOrder.value || !currentLossReview.value) {
    const message = assignmentLockedReason.value || "请先选择已核损耗订单";
    assignmentError.value = message;
    ElMessage.error(message);
    return;
  }

  exportingRawMaterialPurchase.value = true;
  try {
    const workbook = await exportRawMaterialPurchaseWorkbook(selectedOrder.value.orderNo);
    downloadWorkbook(workbook.fileName, workbook.blob);
    ElMessage.success(`已导出 ${workbook.fileName}`);
  } catch (error) {
    const message = readError(error);
    assignmentError.value = message;
    ElMessage.error(message);
  } finally {
    exportingRawMaterialPurchase.value = false;
  }
}

async function submitRawMaterialPurchasePrint() {
  assignmentError.value = "";

  if (!selectedOrder.value || !currentLossReview.value) {
    const message = assignmentLockedReason.value || "请先选择已核损耗订单";
    assignmentError.value = message;
    ElMessage.error(message);
    return;
  }

  printingRawMaterialPurchase.value = true;
  try {
    const html = await fetchRawMaterialPurchasePrintHtml(selectedOrder.value.orderNo);
    openPrintWindow(html);
    ElMessage.success("已打开原料采购明细打印页");
  } catch (error) {
    const message = readError(error);
    assignmentError.value = message;
    ElMessage.error(message);
  } finally {
    printingRawMaterialPurchase.value = false;
  }
}

function exportBossTrackingBoard() {
  exportingTracker.value = true;
  try {
    const rows = filteredIssuedAssignments.value.map((assignment) => {
      const ownership = getIssuedAssignmentOwnership(assignment.assignmentNo);
      const risk = getIssuedAssignmentRisk(assignment.assignmentNo);
      const taskSummary = buildIssuedAssignmentOrderTaskSummary(assignment);
      const anomalySummary = buildIssuedAssignmentAnomalies(assignment)
        .map((item) => item.label)
        .join(" / ");
      const taskDetailSummary = taskSummary.tasks
        .map((task) => `${task.taskNo}:${task.status}`)
        .join(" / ");
      return [
        assignment.assignmentNo,
        assignment.salesOrderNo,
        getIssuedAssignmentPrimaryTaskLabel(assignment),
        getIssuedAssignmentStatusLabel(assignment),
        taskSummary.taskCount,
        taskSummary.statusSummary,
        taskSummary.totalOutputQty,
        anomalySummary || "—",
        taskDetailSummary || "—",
        formatDisplayValue(getPrimaryExecutionAlertLabel(assignment.assignmentNo)),
        ownership.owner,
        ownership.reason,
        ownership.latestAction,
        ownership.stallDuration,
        risk.label,
        assignment.merchandiser,
        assignment.issuedBy,
        formatDisplayValue(assignment.issuedAt)
      ];
    });

    const csvLines = [
      [
        "下达单号",
        "订单号",
        "任务号",
        "任务状态",
        "关联任务数",
        "任务状态分布",
        "订单级累计产出",
        "异常提示摘要",
        "关联任务明细摘要",
        "当前卡点",
        "当前责任",
        "责任说明",
        "最近动作",
        "卡点停留",
        "风险等级",
        "跟单员",
        "下达人",
        "下达时间"
      ],
      ...rows
    ]
      .map((row) =>
        row
          .map((value) => `"${String(value ?? "").replace(/"/g, "\"\"")}"`)
          .join(",")
      )
      .join("\r\n");

    const blob = new Blob([`\uFEFF${csvLines}`], { type: "text/csv;charset=utf-8;" });
    downloadWorkbook("boss-task-tracking.csv", blob);
    ElMessage.success("已导出老板追踪清单");
  } finally {
    exportingTracker.value = false;
  }
}

function printBossTrackingBoard() {
  printingTracker.value = true;
  try {
    const rows = filteredIssuedAssignments.value
      .map((assignment) => {
        const ownership = getIssuedAssignmentOwnership(assignment.assignmentNo);
        const risk = getIssuedAssignmentRisk(assignment.assignmentNo);
        const taskSummary = buildIssuedAssignmentOrderTaskSummary(assignment);
        const anomalySummary = buildIssuedAssignmentAnomalies(assignment)
          .map((item) => item.label)
          .join(" / ");
        const taskDetailSummary = taskSummary.tasks
          .map((task) => `${task.taskNo}:${task.status}`)
          .join(" / ");
        return `
          <tr>
            <td>${escapeHtml(assignment.assignmentNo)}</td>
            <td>${escapeHtml(assignment.salesOrderNo)}</td>
            <td>${escapeHtml(getIssuedAssignmentPrimaryTaskLabel(assignment))}</td>
            <td>${escapeHtml(getIssuedAssignmentStatusLabel(assignment))}</td>
            <td>${escapeHtml(taskSummary.taskCount)}</td>
            <td>${escapeHtml(taskSummary.statusSummary)}</td>
            <td>${escapeHtml(taskSummary.totalOutputQty)}</td>
            <td>${escapeHtml(anomalySummary || "—")}</td>
            <td>${escapeHtml(taskDetailSummary || "—")}</td>
            <td>${escapeHtml(formatDisplayValue(getPrimaryExecutionAlertLabel(assignment.assignmentNo)))}</td>
            <td>${escapeHtml(ownership.owner)}</td>
            <td>${escapeHtml(ownership.latestAction)}</td>
            <td>${escapeHtml(ownership.stallDuration)}</td>
            <td>${escapeHtml(risk.label)}</td>
          </tr>
        `;
      })
      .join("");

    const html = `
      <!DOCTYPE html>
      <html lang="zh-CN">
        <head>
          <meta charset="UTF-8" />
          <title>老板追踪清单</title>
          <style>
            body { font-family: "Microsoft YaHei", sans-serif; padding: 24px; color: #111827; }
            h1 { font-size: 24px; margin-bottom: 12px; }
            p { margin: 0 0 16px; color: #4b5563; }
            table { width: 100%; border-collapse: collapse; font-size: 12px; }
            th, td { border: 1px solid #d1d5db; padding: 8px; text-align: left; vertical-align: top; }
            th { background: #f3f4f6; }
          </style>
        </head>
        <body>
          <h1>老板追踪清单</h1>
          <p>导出时间：${escapeHtml(new Date().toLocaleString("zh-CN"))}</p>
          <table>
            <thead>
              <tr>
                <th>下达单号</th>
                <th>订单号</th>
                <th>任务号</th>
                <th>任务状态</th>
                <th>关联任务数</th>
                <th>任务状态分布</th>
                <th>订单级累计产出</th>
                <th>异常提示摘要</th>
                <th>关联任务明细摘要</th>
                <th>当前卡点</th>
                <th>当前责任</th>
                <th>最近动作</th>
                <th>卡点停留</th>
                <th>风险等级</th>
              </tr>
            </thead>
            <tbody>
              ${rows || '<tr><td colspan="14">当前没有可打印的已下达记录</td></tr>'}
            </tbody>
          </table>
        </body>
      </html>
    `;

    openPrintWindow(html);
    ElMessage.success("已打开老板追踪清单打印页");
  } finally {
    printingTracker.value = false;
  }
}

async function copyIssuedAssignmentTaskSummary() {
  if (!selectedIssuedAssignment.value) {
    ElMessage.error("请先选择已下达记录");
    return;
  }

  const taskSummary = buildIssuedAssignmentOrderTaskSummary(selectedIssuedAssignment.value);
  const taskLines = taskSummary.tasks
    .map((task) => `${task.taskNo} / ${task.status} / ${task.merchandiser} / 投料 ${task.totalInputQty} / 产出 ${task.totalOutputQty}`)
    .join("\n");
  const text = [
    `下达单号：${selectedIssuedAssignment.value.assignmentNo}`,
    `订单号：${selectedIssuedAssignment.value.salesOrderNo}`,
    `关联任务数：${taskSummary.taskCount}`,
    `任务状态分布：${taskSummary.statusSummary}`,
    `订单级累计产出：${taskSummary.totalOutputQty}`,
    taskLines ? `关联任务明细：\n${taskLines}` : "关联任务明细：当前无可展示任务"
  ].join("\n");

  await navigator.clipboard.writeText(text);
  ElMessage.success("已复制任务摘要");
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

function formatDisplayValue(value: string | null | undefined) {
  return value && value.length > 0 ? value : "—";
}

function normalizePositiveInteger(value: unknown, fallback: number) {
  const parsedValue = Number(value);
  return Number.isFinite(parsedValue) && parsedValue > 0 ? Math.floor(parsedValue) : fallback;
}

function parseDecimal(value: string | null | undefined) {
  const numericValue = Number(value ?? "");
  return Number.isFinite(numericValue) ? numericValue : 0;
}

function getLatestProductionReportedAt(taskNo: string) {
  const productionTask = productionWorkbench.value.tasks.find((task) => task.taskNo === taskNo);
  if (!productionTask) {
    return null;
  }
  return pickLatestTimestamp(productionTask.processReports.map((report) => report.reportedAt));
}

function getLatestInboundAt(taskNo: string) {
  return pickLatestTimestamp(
    inventoryWorkbench.value.inbounds
      .filter((row) => row.taskNo === taskNo)
      .map((row) => row.inboundDate)
  );
}

function getRelatedProductionTasksByOrder(salesOrderNo: string) {
  return productionWorkbench.value.tasks.filter((task) => task.salesOrderNo === salesOrderNo);
}

function getRelatedPendingInspectionTasksByOrder(salesOrderNo: string, taskNos: string[]) {
  return inventoryWorkbench.value.pendingTasks.filter(
    (task) => task.salesOrderNo === salesOrderNo || taskNos.includes(task.taskNo)
  );
}

function getRelatedPendingInboundRowsByOrder(taskNos: string[]) {
  return inventoryWorkbench.value.pendingQualityChecks.filter((inspection) =>
    taskNos.includes(inspection.taskNo)
  );
}

function sumTaskNumericField(
  tasks: Array<{ totalInputQty?: string; totalOutputQty?: string }>,
  field: "totalInputQty" | "totalOutputQty"
) {
  return tasks.reduce((sum, task) => sum + parseDecimal(task[field]), 0).toFixed(2);
}

function buildTaskStatusSummary(tasks: Array<{ status: string }>) {
  const statusMap = new Map<string, number>();
  for (const task of tasks) {
    statusMap.set(task.status, (statusMap.get(task.status) ?? 0) + 1);
  }
  return Array.from(statusMap.entries())
    .map(([status, count]) => `${status}×${count}`)
    .join(" / ");
}

function getLatestProductionReportedAtByOrder(
  salesOrderNo: string,
  taskNos?: string[]
) {
  const relatedTasks = taskNos && taskNos.length > 0
    ? getRelatedProductionTasksByOrder(salesOrderNo).filter((task) => taskNos.includes(task.taskNo))
    : getRelatedProductionTasksByOrder(salesOrderNo);
  return pickLatestTimestamp(
    relatedTasks.flatMap((task) => task.processReports.map((report) => report.reportedAt))
  );
}

function getLatestInboundAtByOrder(
  salesOrderNo: string,
  taskNos?: string[]
) {
  const relatedTaskNos = taskNos && taskNos.length > 0
    ? taskNos
    : getRelatedProductionTasksByOrder(salesOrderNo).map((task) => task.taskNo);
  return pickLatestTimestamp(
    inventoryWorkbench.value.inbounds
      .filter((row) => relatedTaskNos.includes(row.taskNo))
      .map((row) => row.inboundDate)
  );
}

function pickLatestTimestamp(values: Array<string | null | undefined>) {
  const latestValue = values
    .filter((value): value is string => Boolean(value))
    .map((value) => ({ value, time: Date.parse(value) }))
    .filter((item) => Number.isFinite(item.time))
    .sort((left, right) => right.time - left.time)[0];
  return latestValue?.value ?? null;
}

function formatStallDuration(value: string | null | undefined) {
  const timestamp = Date.parse(value ?? "");
  if (!Number.isFinite(timestamp)) {
    return "—";
  }

  const diffMs = Math.max(Date.now() - timestamp, 0);
  const diffMinutes = Math.floor(diffMs / (60 * 1000));
  if (diffMinutes < 1) {
    return "刚刚";
  }
  if (diffMinutes < 60) {
    return `${diffMinutes}分钟`;
  }

  const diffHours = Math.floor(diffMinutes / 60);
  if (diffHours < 24) {
    return `${diffHours}小时`;
  }

  const diffDays = Math.floor(diffHours / 24);
  return `${diffDays}天`;
}

function getStallHours(value: string | null | undefined) {
  const timestamp = Date.parse(value ?? "");
  if (!Number.isFinite(timestamp)) {
    return 0;
  }
  return Math.floor(Math.max(Date.now() - timestamp, 0) / (60 * 60 * 1000));
}

function compareIssuedAtDesc(left: string | null | undefined, right: string | null | undefined) {
  const leftTime = Date.parse(left ?? "");
  const rightTime = Date.parse(right ?? "");
  const normalizedLeft = Number.isFinite(leftTime) ? leftTime : Number.NEGATIVE_INFINITY;
  const normalizedRight = Number.isFinite(rightTime) ? rightTime : Number.NEGATIVE_INFINITY;
  return normalizedRight - normalizedLeft;
}

function compareExecutionAlerts(
  left: { label: string; tone: "warning" | "info" | "success" },
  right: { label: string; tone: "warning" | "info" | "success" }
) {
  const priorityDiff = getExecutionAlertLabelRank(left.label) - getExecutionAlertLabelRank(right.label);
  if (priorityDiff !== 0) {
    return priorityDiff;
  }
  return getExecutionAlertToneValue(left.tone) - getExecutionAlertToneValue(right.tone);
}

function getExecutionAlertLabelRank(label: string | null | undefined) {
  switch (label) {
    case "待开始跟单":
      return 0;
    case "待工序上报":
      return 1;
    case "待登记质检":
      return 2;
    case "待正式入库":
      return 3;
    case "待安排发货":
      return 4;
    case "生产进行中":
      return 5;
    case "流程已收口":
      return 6;
    default:
      return 99;
  }
}

function getExecutionAlertToneValue(tone: "warning" | "info" | "success") {
  switch (tone) {
    case "warning":
      return 0;
    case "info":
      return 1;
    case "success":
      return 2;
    default:
      return 99;
  }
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

function escapeHtml(value: string) {
  return value
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

onMounted(() => {
  void loadWorkbench();
});
</script>

<style scoped>
.issued-assignment-sheet {
  display: grid;
  gap: 14px;
}

.issued-assignment-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
}

.issued-assignment-title {
  font-size: 18px;
  font-weight: 600;
}

.issued-assignment-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.issued-assignment-item,
.issued-assignment-card,
.issued-assignment-remark {
  border: 1px solid var(--el-border-color-light);
  border-radius: 12px;
  padding: 12px 14px;
  background: #fff;
}

.issued-assignment-item,
.issued-assignment-card {
  display: grid;
  gap: 6px;
}

.issued-assignment-summary {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.issued-assignment-progress,
.issued-assignment-alerts,
.issued-assignment-risk-summary {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.issued-assignment-alert {
  border: 1px solid var(--el-border-color-light);
  border-radius: 12px;
  padding: 12px 14px;
  display: grid;
  gap: 8px;
  background: #fff;
}

.issued-assignment-alert.is-warning {
  border-color: #f59e0b;
  background: #fffbeb;
}

.issued-assignment-alert.is-info {
  border-color: #60a5fa;
  background: #eff6ff;
}

.issued-assignment-alert.is-success {
  border-color: #34d399;
  background: #ecfdf5;
}

.issued-assignment-alert p {
  margin: 0;
  line-height: 1.6;
}

.issued-assignment-card.is-active-filter {
  border-color: var(--el-color-primary);
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.12);
}

.task-issuance-header-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.issued-assignment-action-group {
  display: grid;
  gap: 8px;
}

.risk-pill-danger {
  background: #fee2e2;
  color: #b91c1c;
}

.risk-pill-warning {
  background: #fef3c7;
  color: #b45309;
}

.risk-pill-info {
  background: #dbeafe;
  color: #1d4ed8;
}

.risk-pill-success {
  background: #dcfce7;
  color: #166534;
}

.risk-pill-neutral {
  background: #f3f4f6;
  color: #4b5563;
}

.is-finance-release-target {
  box-shadow: 0 0 0 2px rgba(16, 185, 129, 0.18);
  border-color: #34d399;
}

.finance-release-pill--released {
  background: #dcfce7;
  color: #166534;
}

.finance-release-pill--pending {
  background: #fef3c7;
  color: #b45309;
}

:deep(.table-like tbody tr.has-execution-alerts) {
  background: #fffbeb;
}

.issued-assignment-item .label,
.issued-assignment-card .label,
.issued-assignment-remark .label {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.issued-assignment-item .value,
.issued-assignment-card .value {
  font-size: 16px;
  font-weight: 600;
  word-break: break-word;
}

.issued-assignment-remark p {
  margin: 8px 0 0;
  line-height: 1.6;
}

@media (max-width: 1080px) {
  .issued-assignment-grid,
  .issued-assignment-summary,
  .issued-assignment-progress,
  .issued-assignment-alerts,
  .issued-assignment-risk-summary {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 720px) {
  .issued-assignment-header,
  .issued-assignment-grid,
  .issued-assignment-summary,
  .issued-assignment-progress,
  .issued-assignment-alerts,
  .issued-assignment-risk-summary {
    grid-template-columns: 1fr;
    display: grid;
  }
}
</style>
