<template>
  <section class="page-stack balanced-workspace">
    <div v-if="loadNotice" class="delivery-notice">
      <span class="pill">{{ loadNotice.label }}</span>
      <span class="muted">{{ loadNotice.message }}</span>
    </div>

    <header class="section-header">
      <div>
        <h2>理单员工作台</h2>
        <p class="muted">统一查看待理单订单、在产任务、可发缸号和发货执行，衔接理单与客户出货。</p>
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
          <h3>理单总览</h3>
          <p class="muted">通过二级菜单分别进入待理单订单、缺口、在产任务、待发订单、可发缸号、草稿池与发货执行区块，当前页只保留概要入口。</p>
        </div>
      </header>
      <div class="sales-order-meta">
        <div>待理单订单 / 缺口明细：处理理单前置上下文</div>
        <div>待发订单 / 可发缸号 / 发货草稿池：组织发货准备</div>
        <div>确认理单 / 创建发货单 / 已建发货单：完成执行与回看</div>
      </div>
    </section>

    <section class="delivery-layout">
      <div class="page-stack">
        <section v-if="showPlanningOrders" class="panel">
          <header class="section-header">
            <div>
              <h3>待理单订单</h3>
              <p class="muted">先看当前待老板核损耗和下达任务的订单缺口，明确哪些单子要推进到任务下达。</p>
              <p v-if="activeOrderFocus" class="muted">
                当前聚焦订单：{{ activeOrderFocus }}
              </p>
            </div>
          </header>
          <div v-if="activeOrderFocus" class="sales-order-meta">
            <div>聚焦待理单订单数：{{ visiblePlanningOrders.length }}</div>
            <div>聚焦在产任务数：{{ visibleProductionTasks.length }}</div>
          </div>
          <div class="table-scroll">
            <table class="table-like">
              <thead>
                <tr>
                  <th>订单号</th>
                  <th>客户</th>
                  <th>业务员</th>
                  <th>物料概览</th>
                  <th>订单数量</th>
                  <th>生产缺口</th>
                  <th>状态</th>
                </tr>
              </thead>
              <tbody>
                <tr
                  v-for="order in visiblePlanningOrders"
                  :key="order.orderNo"
                  :class="{ 'is-selected': selectedPlanningOrderNo === order.orderNo }"
                  @click="selectPlanningOrder(order.orderNo)"
                >
                  <td>{{ order.orderNo }}</td>
                  <td>{{ order.customerName }}</td>
                  <td>{{ order.salesperson }}</td>
                  <td>{{ order.itemSummary }}</td>
                  <td>{{ order.orderQty }}</td>
                  <td><span class="pill">{{ order.shortageQty }}</span></td>
                  <td>{{ order.status }}</td>
                </tr>
                <tr v-if="visiblePlanningOrders.length === 0">
                  <td colspan="7" class="empty-cell">当前没有待理单订单</td>
                </tr>
              </tbody>
            </table>
          </div>
          <div v-if="activeOrderFocus" class="table-scroll">
            <table class="table-like">
              <thead>
                <tr>
                  <th>任务号</th>
                  <th>订单号</th>
                  <th>物料</th>
                  <th>跟单员</th>
                  <th>计划投料</th>
                  <th>累计产出</th>
                  <th>累计加工费</th>
                  <th>状态</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="task in visibleProductionTasks" :key="`planning-focus-${task.taskNo}`">
                  <td>{{ task.taskNo }}</td>
                  <td>{{ task.salesOrderNo }}</td>
                  <td>{{ task.itemCode }}</td>
                  <td>{{ task.merchandiser }}</td>
                  <td>{{ task.plannedInputQty }}</td>
                  <td>{{ task.reportedOutputQty }}</td>
                  <td>{{ task.totalProcessingFee }}</td>
                  <td><span class="pill">{{ task.status }}</span></td>
                </tr>
                <tr v-if="visibleProductionTasks.length === 0">
                  <td colspan="8" class="empty-cell">当前聚焦订单暂无在产任务</td>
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

        <section v-if="showDemands" class="panel">
          <header class="section-header">
            <div>
              <h3>缺口明细</h3>
              <p class="muted">
                {{ selectedPlanningOrder ? `当前查看 ${selectedPlanningOrder.orderNo} 的库存缺口明细。` : "选择待理单订单后查看缺口明细。" }}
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
                  <th>库存数量</th>
                  <th>缺口数量</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="demand in selectedPlanningDemands" :key="demand.demandNo">
                  <td>{{ demand.demandNo }}</td>
                  <td>{{ demand.itemCode }}</td>
                  <td>{{ demand.warehouseCode }}</td>
                  <td>{{ demand.orderedQty }}</td>
                  <td>{{ demand.inventoryQty }}</td>
                  <td>{{ demand.shortageQty }}</td>
                </tr>
                <tr v-if="selectedPlanningDemands.length === 0">
                  <td colspan="6" class="empty-cell">当前没有缺口明细</td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>

        <section v-if="showProductionTasks" class="panel">
          <header class="section-header">
            <div>
              <h3>在产任务</h3>
              <p class="muted">理单员可同步查看生产进度，判断哪些订单已接近可发阶段。</p>
            </div>
          </header>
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
                  <th>累计加工费</th>
                  <th>状态</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="task in visibleProductionTasks" :key="task.taskNo">
                  <td>{{ task.taskNo }}</td>
                  <td>{{ task.salesOrderNo }}</td>
                  <td>{{ task.itemCode }}</td>
                  <td>{{ task.merchandiser }}</td>
                  <td>{{ task.plannedInputQty }}</td>
                  <td>{{ task.reportedOutputQty }}</td>
                  <td>{{ task.totalProcessingFee }}</td>
                  <td><span class="pill">{{ task.status }}</span></td>
                </tr>
                <tr v-if="visibleProductionTasks.length === 0">
                  <td colspan="8" class="empty-cell">当前没有在产任务</td>
                </tr>
              </tbody>
            </table>
          </div>
        </section>

        <section v-if="showPendingOrders" class="panel">
          <header class="section-header">
            <div>
              <h3>待发订单</h3>
              <p class="muted">按订单查看客户、欠发数量和交期，便于理单优先级排序。</p>
              <p v-if="route.query.source === 'task-issuance' || route.query.source === 'finance-rework'" class="muted">
                <span class="pill">{{ route.query.source === "finance-rework" ? "来自财务返工核销" : "来自任务下达页" }}</span>
              </p>
              <p v-if="activeOrderFocus" class="muted">
                当前聚焦订单：{{ activeOrderFocus }}
              </p>
            </div>
          </header>
          <div v-if="activeOrderFocus" class="sales-order-meta">
            <div>聚焦待发数量：{{ focusedOrderPendingQty }}</div>
            <div>聚焦可发缸号数：{{ focusedOrderBatchLotCount }}</div>
          </div>
          <div v-if="financeReworkReturnFeedback" class="sales-order-meta">
            <div>{{ financeReworkReturnFeedback.message }}</div>
          </div>
          <div class="table-scroll">
            <table class="table-like">
              <thead>
                <tr>
                  <th>订单号</th>
                  <th>客户</th>
                  <th>品名</th>
                  <th>颜色</th>
                  <th>订单数量</th>
                  <th>已发数量</th>
                  <th>待发数量</th>
                  <th>交期</th>
                  <th>操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="order in visiblePendingOrders" :key="order.orderNo">
                  <td>{{ order.orderNo }}</td>
                  <td>{{ order.customerName }}</td>
                  <td>{{ order.productName }}</td>
                  <td>{{ order.colorName }}</td>
                  <td>{{ order.orderQty }}</td>
                  <td>{{ order.shippedQty }}</td>
                  <td><span class="pill">{{ order.pendingQty }}</span></td>
                  <td>{{ formatDisplayValue(order.deliveryDueDate) }}</td>
                  <td>
                    <el-button text @click="selectPendingOrderForDelivery(order)">
                      带入发货
                    </el-button>
                    <el-button text @click="addPendingOrderDraft(order)">
                      加入草稿
                    </el-button>
                  </td>
                </tr>
                <tr v-if="visiblePendingOrders.length === 0">
                  <td colspan="9" class="empty-cell">暂无待发订单</td>
                </tr>
              </tbody>
            </table>
          </div>
          <el-pagination
            class="list-pagination"
            layout="total, sizes, prev, pager, next"
            :total="pendingOrdersTotal"
            :current-page="pendingOrdersCurrentPage"
            :page-size="pendingOrdersPageSize"
            :page-sizes="[10, 20, 50]"
            @current-change="handlePendingOrdersCurrentPageChange"
            @size-change="handlePendingOrdersPageSizeChange"
          />
        </section>

        <section v-if="showAvailableBatchLots" class="panel">
          <header class="section-header">
            <div>
              <h3>可发缸号</h3>
              <p class="muted">仅展示当前可用于发货的缸号库存，供理单员做缸号分配。</p>
              <p class="muted">
                锁定缸号数：{{ summarizeLockedBatchLots.lockedBatchCount }}，
                返工中占用批次：{{ summarizeLockedBatchLots.reworkInProgressCount }}，
                待重对账批次：{{ summarizeLockedBatchLots.pendingReconciliationCount }}，
                待释放可发数量：{{ summarizeLockedBatchLots.pendingReleaseQty }}
              </p>
              <p class="muted">
                返工状态摘要：返工中 {{ lockedBatchSettlementSummary.inProgress }} / 未核销 {{ lockedBatchSettlementSummary.pending }} / 已核销 {{ lockedBatchSettlementSummary.settled }}
              </p>
              <div class="delivery-draft-actions">
                <el-button text @click="applyDeliveryLockReasonFilter('REWORK_IN_PROGRESS')">筛返工中占用</el-button>
                <el-button text @click="applyDeliveryLockReasonFilter('PENDING_RECONCILIATION_AFTER_REWORK')">筛待重对账释放</el-button>
                <el-button v-if="canAccessFinanceRoute" text @click="openFinanceReworkSettlement()">去财务核销</el-button>
                <el-button text @click="applyDeliveryLockReasonFilter('ALL')">清空锁定筛选</el-button>
              </div>
              <el-select
                v-model="deliveryLockReasonFilter"
                size="small"
                class="delivery-allocation-actions__sort"
                placeholder="锁定筛选"
              >
                <el-option label="全部缸号" value="ALL" />
                <el-option label="仅返工中占用" value="REWORK_IN_PROGRESS" />
                <el-option label="仅待重对账占用" value="PENDING_RECONCILIATION_AFTER_REWORK" />
              </el-select>
              <p class="muted">
                返工回厂后仍会占用可发数量，待重对账完成后释放。
              </p>
            </div>
          </header>
          <div class="table-scroll">
            <table class="table-like">
              <thead>
                <tr>
                  <th>缸号</th>
                  <th>订单号</th>
                  <th>仓库</th>
                  <th>外协厂</th>
                  <th>品名</th>
                  <th>颜色</th>
                  <th>返工单号</th>
                  <th>账面库存</th>
                  <th>返工占用</th>
                  <th>锁定原因</th>
                  <th>可发数量</th>
                  <th>入库时间</th>
                </tr>
              </thead>
              <tbody>
                <tr
                  v-for="lot in filteredVisibleBatchLots"
                  :key="lot.batchNo"
                  :class="{ 'is-finance-release-target': financeReworkTargetBatchNo === lot.batchNo }"
                >
                  <td>{{ lot.batchNo }}</td>
                  <td>{{ lot.orderNo }}</td>
                  <td>{{ lot.warehouseCode }}</td>
                  <td>{{ formatDisplayValue(lot.outsourceFactory) }}</td>
                  <td>{{ lot.productName }}</td>
                  <td>{{ lot.colorName }}</td>
                  <td>
                    {{ formatDisplayValue(lot.pendingReworkNo) }}
                    <span v-if="lot.pendingReworkNo && lot.pendingReworkSettlementStatus === 'IN_PROGRESS'" class="pill">
                      返工中
                    </span>
                    <span v-else-if="lot.pendingReworkNo && lot.pendingReworkSettlementStatus === 'PENDING'" class="pill">
                      未核销
                    </span>
                    <span v-else-if="lot.pendingReworkNo && lot.pendingReworkSettlementStatus === 'SETTLED'" class="pill">
                      已核销
                    </span>
                  </td>
                  <td>{{ lot.stockQty }}</td>
                  <td>{{ lot.pendingReworkQty }}</td>
                  <td>
                    {{ formatDeliveryLockReason(lot.deliveryLockReason) }}
                    <span
                      v-if="financeReworkTargetBatchNo === lot.batchNo && financeReworkReturnFeedbackBadge"
                      class="pill finance-release-pill"
                      :class="`finance-release-pill--${financeReworkReturnFeedbackTone}`"
                    >
                      {{ financeReworkReturnFeedbackBadge }}
                    </span>
                  </td>
                  <td><span class="pill">{{ lot.availableQty }}</span></td>
                  <td>
                    {{ formatDisplayValue(lot.inboundAt) }}
                    <el-button
                      v-if="canAccessFinanceRoute && lot.deliveryLockReason === 'PENDING_RECONCILIATION_AFTER_REWORK'"
                      text
                      type="primary"
                      @click="openFinanceReworkSettlement(
                        lot.pendingReworkNo ?? '',
                        lot.batchNo,
                        lot.orderNo,
                        lot.processType,
                        lot.outsourceFactory,
                        lot.pendingReworkReturnedAt
                      )"
                    >
                      去财务核销
                    </el-button>
                  </td>
                </tr>
                <tr v-if="filteredVisibleBatchLots.length === 0">
                  <td colspan="12" class="empty-cell">暂无可发缸号</td>
                </tr>
              </tbody>
            </table>
          </div>
          <el-pagination
            class="list-pagination"
            layout="total, sizes, prev, pager, next"
            :total="availableBatchLotsTotal"
            :current-page="availableBatchLotsCurrentPage"
            :page-size="availableBatchLotsPageSize"
            :page-sizes="[10, 20, 50]"
            @current-change="handleAvailableBatchLotsCurrentPageChange"
            @size-change="handleAvailableBatchLotsPageSizeChange"
          />
        </section>
      </div>

      <aside class="page-stack">
        <section v-if="showDeliveryDraftPool || showCreateDeliveryOrder" class="panel">
          <header class="section-header">
            <div>
              <h3>发货草稿池</h3>
              <p class="muted">先把多条待发订单加入草稿池，再逐条切到右侧发货表单处理。</p>
              <p class="muted">发货草稿数：{{ deliveryDraftCount }}</p>
            </div>
          </header>

          <div class="delivery-draft-actions">
            <el-checkbox v-model="draftsOnlyCurrentOrder">仅看当前订单</el-checkbox>
            <el-checkbox v-model="draftsOnlyPrimary">仅看主版本</el-checkbox>
            <el-checkbox v-model="draftsOnlyPendingOrderLines">仅看待处理订单行</el-checkbox>
            <el-select v-model="draftOrderLineStatusFilter" size="small" placeholder="订单行状态" class="delivery-allocation-actions__sort">
              <el-option label="全部状态" value="ALL" />
              <el-option label="未开始" value="NOT_STARTED" />
              <el-option label="分配中" value="IN_PROGRESS" />
              <el-option label="已完成" value="COMPLETED" />
            </el-select>
            <el-select v-model="draftSortMode" size="small" placeholder="草稿排序" class="delivery-allocation-actions__sort">
              <el-option label="默认排序" value="DEFAULT" />
              <el-option label="待处理优先" value="PENDING_DESC" />
              <el-option label="分配中优先" value="IN_PROGRESS_DESC" />
            </el-select>
            <el-button text @click="resetDeliveryDraftFilters">清空筛选</el-button>
            <el-button
              text
              :loading="batchSubmitting"
              :disabled="filteredDeliveryDrafts.length === 0"
              @click="submitVisibleDeliveryDraftsBatch"
            >
              批量提交可见草稿
            </el-button>
            <el-button text @click="duplicatePrimaryDraftTemplate">复制主版本模板</el-button>
            <el-button text :disabled="nonPrimaryDraftCount === 0" @click="clearNonPrimaryDrafts">清理非主版本</el-button>
          </div>
          <div v-if="deliveryDraftBatchSubmissionResult" class="sales-order-meta">
            <div class="delivery-draft-summary__item">
              <span class="delivery-draft-summary__label">草稿批量提交结果</span>
              <span class="delivery-draft-summary__value">{{ deliveryDraftBatchSubmissionResult.message }}</span>
            </div>
            <p class="muted">
              成功草稿：{{ deliveryDraftBatchSubmissionResult.successDraftCount }} / 失败草稿：{{ deliveryDraftBatchSubmissionResult.failedDraftCount }}
            </p>
            <p v-if="deliveryDraftBatchSubmissionResult.failureMessages.length > 0" class="muted">
              失败原因：{{ deliveryDraftBatchSubmissionResult.failureMessages.join(" / ") }}
            </p>
          </div>

          <div v-if="filteredDeliveryDrafts.length > 0" class="page-stack">
            <div
              v-for="draft in filteredDeliveryDrafts"
              :key="draft.draftKey"
              class="sales-order-meta"
              :class="{ 'is-active': activeDeliveryDraftKey === draft.draftKey }"
            >
              <p v-if="!resolveDraftPendingOrder(draft)" class="delivery-error">该草稿订单行已不在当前待发列表</p>
              <div class="delivery-draft-summary">
                <div class="delivery-draft-summary__grid">
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">订单号</span>
                    <span class="delivery-draft-summary__value">{{ summarizeDeliveryDraftOrderNos(draft) }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">草稿客户</span>
                    <span class="delivery-draft-summary__value">{{ summarizeDraftPendingMetrics(draft).customerSummary || (resolveDraftPendingOrder(draft)?.customerName ?? draft.customerName) }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">草稿版本</span>
                    <span class="delivery-draft-summary__value">V{{ draft.draftVersion }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">主版本</span>
                    <span class="delivery-draft-summary__value">{{ draft.isPrimary ? "是" : "否" }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">草稿标签</span>
                    <span class="delivery-draft-summary__value">{{ draft.label }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">关联订单行数</span>
                    <span class="delivery-draft-summary__value">{{ draft.orderLineKeys.length }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">已提交订单行数</span>
                    <span class="delivery-draft-summary__value">{{ summarizeDeliveryDraftProgress(draft).submittedOrderLines }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">待处理订单行数</span>
                    <span class="delivery-draft-summary__value">{{ summarizeDeliveryDraftProgress(draft).pendingOrderLines }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">未开始数</span>
                    <span class="delivery-draft-summary__value">{{ summarizeDraftOrderLineStatuses(draft.orderLineDrafts).notStarted }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">分配中数</span>
                    <span class="delivery-draft-summary__value">{{ summarizeDraftOrderLineStatuses(draft.orderLineDrafts).inProgress }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">已完成数</span>
                    <span class="delivery-draft-summary__value">{{ summarizeDraftOrderLineStatuses(draft.orderLineDrafts).completed }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">已提交数</span>
                    <span class="delivery-draft-summary__value">{{ draft.submittedOrderLineCount }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">失败批次数</span>
                    <span class="delivery-draft-summary__value">{{ countFailedDraftBatches(draft.orderLineDrafts) }}</span>
                  </div>
                  <div v-if="summarizeFailedDraftMessages(draft.orderLineDrafts).length > 0" class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">失败原因</span>
                    <span class="delivery-draft-summary__value">{{ summarizeFailedDraftMessages(draft.orderLineDrafts).join(" / ") }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">草稿订单数量</span>
                    <span class="delivery-draft-summary__value">{{ summarizeDraftPendingMetrics(draft).orderQty || draft.orderQty }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">草稿已发数量</span>
                    <span class="delivery-draft-summary__value">{{ summarizeDraftPendingMetrics(draft).shippedQty || draft.shippedQty }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">物料</span>
                    <span class="delivery-draft-summary__value">{{ summarizeDraftProductMeta(draft).productSummary || (resolveDraftPendingOrder(draft)?.productName ?? draft.productName) }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">颜色</span>
                    <span class="delivery-draft-summary__value">{{ formatDisplayValue(summarizeDraftProductMeta(draft).colorSummary || (resolveDraftPendingOrder(draft)?.colorName ?? draft.colorName)) }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">待发数量</span>
                    <span class="delivery-draft-summary__value">{{ summarizeDraftPendingMetrics(draft).pendingQty || draft.pendingQty }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">总待发</span>
                    <span class="delivery-draft-summary__value">{{ summarizeDraftAllocationSummary(draft).totalPendingQty }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">总可发</span>
                    <span class="delivery-draft-summary__value">{{ summarizeDraftAllocationSummary(draft).totalAvailableQty }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">总批次数</span>
                    <span class="delivery-draft-summary__value">{{ summarizeDraftAllocationSummary(draft).totalBatchDraftCount }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">累计已分配</span>
                    <span class="delivery-draft-summary__value">{{ summarizeDraftCoverage(draft).totalAllocatedQty }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">未覆盖数量</span>
                    <span class="delivery-draft-summary__value">{{ summarizeDraftCoverage(draft).totalUncoveredQty }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">未覆盖订单行</span>
                    <span class="delivery-draft-summary__value">{{ summarizeDraftCoverage(draft).uncoveredOrderLineCount }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">可发不足预警</span>
                    <span class="delivery-draft-summary__value">{{ summarizeDraftCoverage(draft).insufficientOrderLineCount }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">未就绪订单行</span>
                    <span class="delivery-draft-summary__value">{{ summarizeDraftUnreadyOrderLines(draft).count }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">草稿交期</span>
                    <span class="delivery-draft-summary__value">{{ formatDisplayValue(summarizeDraftPendingMeta(draft).deliveryDueDate ?? (resolveDraftPendingOrder(draft)?.deliveryDueDate ?? draft.deliveryDueDate ?? null)) }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">草稿订单状态</span>
                    <span class="delivery-draft-summary__value">{{ summarizeDraftPendingMeta(draft).status || (resolveDraftPendingOrder(draft)?.status ?? draft.status ?? "—") }}</span>
                  </div>
                  <div class="delivery-draft-summary__item">
                    <span class="delivery-draft-summary__label">草稿订单备注</span>
                    <span class="delivery-draft-summary__value">{{ formatDisplayValue(summarizeDraftPendingMeta(draft).remark || (resolveDraftPendingOrder(draft)?.remark ?? draft.remark ?? null)) }}</span>
                  </div>
                </div>
                <p v-if="Number(summarizeDraftCoverage(draft).insufficientOrderLineCount) > 0" class="delivery-error">
                  当前草稿仍有 {{ summarizeDraftCoverage(draft).insufficientOrderLineCount }} 条订单行未覆盖完成，请继续补齐分配或调整批次。
                </p>
                <p v-if="Number(summarizeDraftUnreadyOrderLines(draft).count) > 0" class="delivery-error">
                  当前草稿仍有 {{ summarizeDraftUnreadyOrderLines(draft).count }} 条订单行还没有形成可提交批次：{{ summarizeDraftUnreadyOrderLines(draft).labels.join(" / ") }}
                </p>
              </div>
              <div class="delivery-draft-order-lines">
                <div class="delivery-draft-order-lines__title">订单行清单</div>
                <div
                  v-for="group in groupDraftOrderLines(draft.orderLineDrafts)"
                  :key="group.key"
                  class="delivery-draft-order-line-group"
                >
                  <div class="delivery-draft-order-line-group__title">
                    <span>{{ formatDraftOrderLineGroupTitle(group.key) }}</span>
                    <span class="delivery-draft-order-line-group__badge">{{ formatDraftOrderLineGroupBadge(group.key) }}</span>
                    <span>
                      共 {{ summarizeDraftOrderLineGroup(group.items).orderLineCount }} 条 /
                      缺口 {{ summarizeDraftOrderLineGroup(group.items).totalUncoveredQty }} /
                      可提交批次 {{ summarizeDraftOrderLineGroup(group.items).totalReadyBatchCount }}
                    </span>
                    <el-button text @click="toggleDraftOrderLineGroup(draft.draftKey, group.key)">
                      {{ isDraftOrderLineGroupCollapsed(draft.draftKey, group.key) ? "展开" : "收起" }}
                    </el-button>
                  </div>
                  <template v-if="!isDraftOrderLineGroupCollapsed(draft.draftKey, group.key)">
                  <div
                    v-for="orderLine in group.items"
                    :key="orderLine.orderLineKey"
                    class="delivery-draft-order-line"
                    :class="{ 'is-active': draft.activeOrderLineKey === orderLine.orderLineKey }"
                  >
                  <div class="delivery-draft-order-line__summary">
                    <span>{{ formatDraftOrderLineLabel(orderLine.orderLineKey) }}</span>
                    <span v-if="draft.activeOrderLineKey === orderLine.orderLineKey" class="pill">当前编辑</span>
                  </div>
                  <div class="delivery-draft-order-line__meta">
                    <span>筛选订单：{{ formatDisplayValue(orderLine.batchLotOrderFilter) }}</span>
                    <span>分配行数：{{ orderLine.allocations.length }}</span>
                    <span>可提交批次：{{ countReadyDraftBatches(orderLine) }}</span>
                    <span>状态：{{ formatDraftOrderLineStatus(orderLine) }}</span>
                    <span>累计已分配：{{ summarizeDraftOrderLineCoverage(orderLine).allocatedQty }}</span>
                    <span>覆盖率：{{ summarizeDraftOrderLineCoverage(orderLine).coverageRate }}</span>
                    <span>有效批次：{{ summarizeDraftOrderLineCoverage(orderLine).readyBatchCount }}/{{ summarizeDraftOrderLineCoverage(orderLine).totalBatchCount }}</span>
                    <span>缺口：{{ summarizeDraftOrderLineCoverage(orderLine).uncoveredQty }}</span>
                    <span>批次占比：{{ summarizeDraftOrderLineBatchRatios(orderLine).join(" / ") }}</span>
                    <span>主批次：{{ summarizeDraftOrderLineBatchRatioHighlights(orderLine).dominantBatchLabel }} {{ summarizeDraftOrderLineBatchRatioHighlights(orderLine).dominantBatchRatio }}</span>
                    <span>零占比批次：{{ summarizeDraftOrderLineBatchRatioHighlights(orderLine).zeroRatioBatchCount }}</span>
                  </div>
                  <div class="delivery-draft-ratio-list">
                    <span
                      v-for="item in buildDraftOrderLineBatchRatioItems(orderLine)"
                      :key="`${orderLine.orderLineKey}-${item.label}`"
                      class="delivery-draft-ratio-chip"
                      :class="{
                        'is-dominant': item.isDominant,
                        'is-zero': item.isZeroRatio
                      }"
                    >
                      <span class="delivery-draft-ratio-chip__bar">
                        <span
                          class="delivery-draft-ratio-chip__fill"
                          :style="{ width: item.ratio }"
                        />
                      </span>
                      <span class="delivery-draft-ratio-chip__label">{{ item.label }}</span>
                      <span class="delivery-draft-ratio-chip__value">{{ item.ratio }}</span>
                      <span class="delivery-draft-ratio-chip__state">
                        {{ item.isDominant ? "（主批次）" : "" }}{{ item.isZeroRatio ? "（零占比）" : "" }}
                      </span>
                    </span>
                  </div>
                  <el-button text @click="switchDraftOrderLine(draft.draftKey, orderLine.orderLineKey)">
                    切换到此订单行
                  </el-button>
                  <div class="delivery-draft-batches">
                    <div class="delivery-draft-batches__title">发货批次清单</div>
                    <div
                      v-for="batchDraft in orderLine.batchDrafts"
                      :key="batchDraft.batchDraftKey"
                      class="delivery-draft-batch"
                      :class="{
                        'is-active': orderLine.activeBatchDraftKey === batchDraft.batchDraftKey,
                        'is-submit-failed': batchDraft.lastSubmitStatus === 'FAILED'
                      }"
                    >
                      <div class="delivery-draft-batch__summary">
                        <span>{{ batchDraft.label }}</span>
                        <span v-if="orderLine.activeBatchDraftKey === batchDraft.batchDraftKey" class="pill">当前批次</span>
                        <span v-if="batchDraft.lastSubmitStatus === 'FAILED'" class="pill">提交失败</span>
                      </div>
                      <div class="delivery-draft-batch__meta">
                        <span>发货单号：{{ formatDisplayValue(batchDraft.deliveryNo ?? null) }}</span>
                        <span>分配行数：{{ batchDraft.allocations.length }}</span>
                        <span>已分配：{{ summarizeDraftBatch(orderLine, batchDraft).allocatedQty }}</span>
                        <span>待发剩余：{{ summarizeDraftBatch(orderLine, batchDraft).remainingQty }}</span>
                        <span>可提交：{{ summarizeDraftBatch(orderLine, batchDraft).isReady ? "是" : "否" }}</span>
                        <span v-if="batchDraft.lastSubmitMessage">失败原因：{{ batchDraft.lastSubmitMessage }}</span>
                      </div>
                      <div class="delivery-draft-actions">
                        <el-button text @click="switchDraftBatch(draft.draftKey, orderLine.orderLineKey, batchDraft.batchDraftKey)">切换批次</el-button>
                        <el-button text @click="applySuggestedAllocationsToBatch(draft.draftKey, orderLine.orderLineKey, batchDraft.batchDraftKey)">智能填充本批次</el-button>
                        <el-button text @click="duplicateDraftBatch(draft.draftKey, orderLine.orderLineKey, batchDraft.batchDraftKey)">复制批次</el-button>
                        <el-button text @click="removeDraftBatch(draft.draftKey, orderLine.orderLineKey, batchDraft.batchDraftKey)">删除批次</el-button>
                      </div>
                    </div>
                    <el-button text @click="generateBatchDraftsFromSuggestion(draft.draftKey, orderLine.orderLineKey)">自动拆批</el-button>
                    <el-button text @click="appendDraftBatch(draft.draftKey, orderLine.orderLineKey)">新增批次</el-button>
                    <el-button
                      v-if="countReadyDraftBatches(orderLine) > 1"
                      text
                      @click="submitCurrentOrderLineBatchDrafts(draft.draftKey, orderLine.orderLineKey)"
                    >
                      提交当前订单行全部批次（{{ countReadyDraftBatches(orderLine) }}）
                    </el-button>
                  </div>
                </div>
                  </template>
                </div>
              </div>
              <el-input
                :model-value="draft.label"
                size="small"
                placeholder="草稿标签"
                @update:model-value="updateDeliveryDraftLabel(draft.draftKey, String($event ?? ''))"
              />
              <div class="delivery-draft-actions">
                <el-button text @click="appendDraftOrderLine(draft.draftKey)">追加订单行</el-button>
                <el-button text @click="appendAllPendingOrderLines(draft.draftKey)">加入当前订单全部待发行</el-button>
                <el-button text @click="generateBatchDraftsForAllOrderLines(draft.draftKey)">对全部订单行自动拆批</el-button>
              </div>
              <p v-if="hasPendingDraftOrderLines(draft.orderLineDrafts)" class="muted delivery-draft-warning">
                当前草稿仍有订单行未完成分配
              </p>
              <div class="delivery-draft-actions">
                <el-button text @click="activateDeliveryDraft(draft.draftKey)">切换处理</el-button>
                <el-button
                  text
                  :loading="batchSubmitting && activeDeliveryDraftKey === draft.draftKey"
                  :disabled="activeDeliveryDraftKey !== draft.draftKey || hasPendingDraftOrderLines(draft.orderLineDrafts)"
                  @click="submitDeliveryDraftBatch(draft.draftKey)"
                >
                  一键提交当前草稿
                </el-button>
                <el-button text @click="setPrimaryDeliveryDraft(draft.draftKey)" :disabled="draft.isPrimary">
                  设为主版本
                </el-button>
                <el-button text @click="duplicateActiveDeliveryDraft" :disabled="activeDeliveryDraftKey !== draft.draftKey">
                  复制草稿
                </el-button>
                <el-button text @click="resetActiveDeliveryDraft" :disabled="activeDeliveryDraftKey !== draft.draftKey">
                  重置当前草稿
                </el-button>
                <el-button text @click="removeDeliveryDraft(draft.draftKey)">移除</el-button>
              </div>
            </div>
          </div>
          <p v-else class="muted">当前筛选条件下没有发货草稿。</p>
        </section>

        <section v-if="showConfirmPlanning" class="panel">
          <header class="section-header">
            <div>
              <h3>确认理单</h3>
              <p class="muted">
                {{ selectedPlanningOrder ? `当前准备确认 ${selectedPlanningOrder.orderNo}，确认后会移交老板下达生产任务。` : "请先从待理单订单中选择一个订单。" }}
              </p>
            </div>
          </header>

          <div v-if="selectedPlanningOrder" class="sales-order-meta">
            <div>选中订单：{{ selectedPlanningOrder.orderNo }}</div>
            <div>客户：{{ selectedPlanningOrder.customerName }}</div>
            <div>业务员：{{ selectedPlanningOrder.salesperson }}</div>
            <div>订单备注：{{ formatDisplayValue(selectedPlanningOrder.remark) }}</div>
            <div>生产缺口：{{ selectedPlanningOrder.shortageQty }}</div>
          </div>

          <el-form label-position="top" class="delivery-form" @submit.prevent>
            <el-form-item label="理单备注" required>
              <el-input
                v-model="planningNote"
                type="textarea"
                :rows="3"
                placeholder="记录库存核对、缺口结论和交接说明"
                :disabled="!selectedPlanningOrder"
              />
            </el-form-item>
            <p v-if="planningError" class="delivery-error">{{ planningError }}</p>
            <el-button
              type="primary"
              :loading="planningSubmitting"
              :disabled="!selectedPlanningOrder"
              @click="submitPlanningConfirmation"
            >
              确认理单
            </el-button>
          </el-form>
        </section>

        <section v-if="showCreateDeliveryOrder" class="panel">
          <header class="section-header">
            <div>
              <h3>创建发货单</h3>
              <p class="muted">先选订单，再录入至少一条缸号分配，提交成功后会自动刷新工作台。</p>
            </div>
          </header>

          <el-form label-position="top" class="delivery-form" @submit.prevent>
            <el-form-item label="发货单号">
              <el-input v-model="form.deliveryNo" placeholder="留空时由系统自动生成" />
            </el-form-item>

            <el-form-item label="对应订单行" required>
              <el-select
                v-model="form.orderLineKey"
                placeholder="选择待发订单行"
                filterable
                class="delivery-form__field"
              >
                <el-option
                  v-for="order in workbench.pendingOrders"
                  :key="buildDeliveryOrderKey(order.orderNo, order.itemCode)"
                  :label="`${order.orderNo} / ${order.productName} / ${order.colorName || '未填颜色'} / 待发 ${order.pendingQty}`"
                  :value="buildDeliveryOrderKey(order.orderNo, order.itemCode)"
                />
              </el-select>
            </el-form-item>

            <div class="delivery-allocation-head">
              <h4>缸号分配</h4>
              <div class="delivery-allocation-actions">
                <el-select
                  v-model="allocationSortMode"
                  size="small"
                  class="delivery-allocation-actions__sort"
                  placeholder="智能分配规则"
                >
                  <el-option label="按缸号顺序" value="BATCH_NO_ASC" />
                  <el-option label="按先入库优先" value="INBOUND_AT_ASC" />
                </el-select>
                <el-select
                  v-model="batchDraftSplitMode"
                  size="small"
                  class="delivery-allocation-actions__sort"
                  placeholder="拆批策略"
                >
                  <el-option label="每缸一批" value="ONE_BATCH_PER_LOT" />
                  <el-option label="按最大批次数聚合" value="MERGE_BY_LIMIT" />
                  <el-option label="按目标批量均分" value="BALANCE_BY_TARGET_COUNT" />
                  <el-option label="按单批目标数量上限" value="LIMIT_BY_TARGET_QTY" />
                </el-select>
                <el-input
                  v-if="batchDraftSplitMode === 'MERGE_BY_LIMIT' || batchDraftSplitMode === 'BALANCE_BY_TARGET_COUNT'"
                  v-model="batchDraftMaxCount"
                  type="number"
                  min="1"
                  class="delivery-form__quantity"
                  placeholder="最大批次数"
                />
                <el-input
                  v-if="batchDraftSplitMode === 'LIMIT_BY_TARGET_QTY'"
                  v-model="batchDraftTargetQty"
                  type="number"
                  min="1"
                  class="delivery-form__quantity"
                  placeholder="单批目标上限"
                />
                <el-button text @click="applySuggestedAllocations">智能分配</el-button>
                <el-button text @click="resetAllocations">重置分配</el-button>
                <el-button
                  text
                  :disabled="filledAllocationCount === 0"
                  @click="clearFilledAllocations"
                >
                  清空已填
                </el-button>
                <el-button text @click="addAllocationRow">新增一行</el-button>
              </div>
            </div>

            <div class="page-stack delivery-allocation-list">
              <div
                v-for="(allocation, index) in form.allocations"
                :key="`allocation-${index}`"
                class="delivery-allocation-row"
              >
                <div class="delivery-allocation-row__inputs">
                  <el-select
                    v-model="allocation.batchNo"
                    placeholder="选择缸号"
                    filterable
                    class="delivery-form__field"
                  >
                    <el-option
                      v-for="lot in filteredBatchLots"
                      :key="lot.batchNo"
                      :label="`${lot.batchNo} / 账面 ${lot.stockQty} / 返工占用 ${lot.pendingReworkQty} / 可发 ${lot.availableQty}`"
                      :value="lot.batchNo"
                    />
                  </el-select>
                  <el-input
                    v-model="allocation.quantity"
                    placeholder="发货数量"
                    class="delivery-form__quantity"
                  />
                  <el-button text @click="applyAvailableQuantity(index)">带入可发</el-button>
                  <el-button text @click="duplicateAllocationRow(index)">复制当前行</el-button>
                  <el-button
                    text
                    :disabled="index === 0"
                    @click="moveAllocationRow(index, -1)"
                  >
                    上移
                  </el-button>
                  <el-button
                    text
                    :disabled="index === form.allocations.length - 1"
                    @click="moveAllocationRow(index, 1)"
                  >
                    下移
                  </el-button>
                  <el-button
                    text
                    :disabled="form.allocations.length === 1"
                    @click="removeAllocationRow(index)"
                  >
                    删除
                  </el-button>
                </div>
                <p class="muted delivery-allocation-row__hint">
                  当前行最大可填：{{ allocationMaxFillQty(index) }}
                </p>
              </div>
            </div>

            <p v-if="selectedOrder" class="muted">
              当前订单待发数量：{{ selectedOrder.pendingQty }}
            </p>
            <p v-if="selectedOrder" class="muted">
              已分配数量：{{ allocatedQuantity }} / 剩余待发数量：{{ remainingPendingQty }}
            </p>
            <p v-if="selectedOrder" class="muted">
              订单备注：{{ formatDisplayValue(selectedOrder.remark) }}
            </p>
            <div v-if="orderLineBatchSubmissionResult" class="sales-order-meta">
              <div class="delivery-draft-summary__item">
                <span class="delivery-draft-summary__label">订单行批次提交结果</span>
                <span class="delivery-draft-summary__value">{{ orderLineBatchSubmissionResult.orderLineLabel }}</span>
              </div>
              <p class="muted">
                成功批次：{{ orderLineBatchSubmissionResult.successCount }} / 失败批次：{{ orderLineBatchSubmissionResult.failureCount }}
              </p>
              <p class="muted">
                结果摘要：{{ orderLineBatchSubmissionResult.message }}
              </p>
              <p v-if="orderLineBatchSubmissionResult.failureMessages.length > 0" class="muted">
                失败原因：{{ orderLineBatchSubmissionResult.failureMessages.join(" / ") }}
              </p>
            </div>
            <p v-if="submitError" class="delivery-error">{{ submitError }}</p>

            <el-button type="primary" :loading="submitting" @click="submitDeliveryOrder">
              创建发货单
            </el-button>
          </el-form>
        </section>

        <section v-if="showDeliveryOrders" class="panel">
          <header class="section-header">
            <div>
              <h3>已建发货单</h3>
              <p class="muted">查看已创建发货单的订单归属、数量和状态。</p>
            </div>
          </header>
          <div class="table-scroll">
            <table class="table-like">
              <thead>
                <tr>
                  <th>发货单号</th>
                  <th>订单号</th>
                  <th>客户</th>
                  <th>数量</th>
                  <th>状态</th>
                  <th>创建时间</th>
                </tr>
              </thead>
              <tbody>
                <tr
                  v-for="deliveryOrder in workbench.deliveryOrders"
                  :key="deliveryOrder.deliveryNo"
                  :class="{ 'is-selected': selectedDeliveryNo === deliveryOrder.deliveryNo }"
                  @click="selectDeliveryOrder(deliveryOrder.deliveryNo)"
                >
                  <td>{{ deliveryOrder.deliveryNo }}</td>
                  <td>{{ deliveryOrder.orderNo }}</td>
                  <td>{{ deliveryOrder.customerName }}</td>
                  <td>{{ deliveryOrder.totalQty }}</td>
                  <td><span class="pill">{{ deliveryOrder.status }}</span></td>
                  <td>{{ formatDisplayValue(deliveryOrder.createdAt) }}</td>
                </tr>
                <tr v-if="workbench.deliveryOrders.length === 0">
                  <td colspan="6" class="empty-cell">暂无已建发货单</td>
                </tr>
              </tbody>
            </table>
          </div>
          <el-pagination
            class="list-pagination"
            layout="total, sizes, prev, pager, next"
            :total="deliveryOrdersTotal"
            :current-page="deliveryOrdersCurrentPage"
            :page-size="deliveryOrdersPageSize"
            :page-sizes="[10, 20, 50]"
            @current-change="handleDeliveryOrdersCurrentPageChange"
            @size-change="handleDeliveryOrdersPageSizeChange"
          />

          <div v-if="showDeliveryOrderDetail" class="page-stack">
            <header class="section-header">
              <div>
                <h3>发货单详情</h3>
                <p class="muted">
                  {{ selectedDeliveryDetail ? `当前查看 ${selectedDeliveryDetail.deliveryNo} 的缸号分配明细。` : "选择一张已建发货单后查看详情。" }}
                </p>
              </div>
              <el-button
                plain
                :loading="printingDetail"
                :disabled="!selectedDeliveryDetail"
                @click="submitDeliveryPrint"
              >
                打印发货单
              </el-button>
              <el-button
                plain
                :loading="exportingDetail"
                :disabled="!selectedDeliveryDetail"
                @click="submitDeliveryWorkbookExport"
              >
                导出客户出货单
              </el-button>
            </header>

            <div v-if="detailLoading" class="muted">正在加载发货单详情...</div>
            <div v-else-if="selectedDeliveryDetail" class="page-stack">
              <div class="delivery-detail-sheet">
                <div class="delivery-detail-header">
                  <div>
                    <div class="delivery-detail-title">客户出货单口径</div>
                    <div class="muted">按理单员查看和打印口径展示发货单、订单和缸号分配信息。</div>
                  </div>
                  <span class="pill">{{ selectedDeliveryDetail.status }}</span>
                </div>

                <div class="delivery-detail-grid">
                  <div class="delivery-detail-item">
                    <span class="label">发货单号</span>
                    <span class="value">{{ selectedDeliveryDetail.deliveryNo }}</span>
                  </div>
                  <div class="delivery-detail-item">
                    <span class="label">对应订单</span>
                    <span class="value">{{ selectedDeliveryDetail.orderNo }}</span>
                  </div>
                  <div class="delivery-detail-item">
                    <span class="label">客户</span>
                    <span class="value">{{ selectedDeliveryDetail.customerName }}</span>
                  </div>
                  <div class="delivery-detail-item">
                    <span class="label">发货日期</span>
                    <span class="value">{{ formatDisplayValue(selectedDeliveryDetail.createdAt) }}</span>
                  </div>
                  <div class="delivery-detail-item">
                    <span class="label">计划交期</span>
                    <span class="value">{{ formatDisplayValue(selectedDeliveryDetail.deliveryDueDate) }}</span>
                  </div>
                  <div class="delivery-detail-item">
                    <span class="label">实际交期</span>
                    <span class="value">{{ formatDisplayValue(selectedDeliveryDetail.actualDeliveryDate) }}</span>
                  </div>
                  <div class="delivery-detail-item">
                    <span class="label">物料编码</span>
                    <span class="value">{{ formatDisplayValue(selectedDeliveryDetail.itemCode) }}</span>
                  </div>
                  <div class="delivery-detail-item">
                    <span class="label">品名</span>
                    <span class="value">{{ selectedDeliveryDetail.productName }}</span>
                  </div>
                  <div class="delivery-detail-item">
                    <span class="label">颜色 / 色号</span>
                    <span class="value">
                      {{ formatDisplayValue(joinColorInfo(selectedDeliveryDetail.colorName, selectedDeliveryDetail.colorCode)) }}
                    </span>
                  </div>
                </div>

                <div class="delivery-detail-summary">
                  <article class="delivery-detail-card">
                    <span class="label">发货数量</span>
                    <span class="value">{{ selectedDeliveryDetail.totalQty }}</span>
                  </article>
                  <article class="delivery-detail-card">
                    <span class="label">发货收入</span>
                    <span class="value">{{ selectedDeliveryDetail.totalRevenue }}</span>
                  </article>
                  <article class="delivery-detail-card">
                    <span class="label">发货成本</span>
                    <span class="value">{{ selectedDeliveryDetail.totalCost }}</span>
                  </article>
                  <article class="delivery-detail-card">
                    <span class="label">订单重量(kg)</span>
                    <span class="value">{{ formatDisplayValue(selectedDeliveryDetail.orderWeightKg) }}</span>
                  </article>
                  <article class="delivery-detail-card">
                    <span class="label">订单金额</span>
                    <span class="value">{{ formatDisplayValue(selectedDeliveryDetail.orderAmount) }}</span>
                  </article>
                </div>

                <div class="delivery-detail-remark">
                  <span class="label">订单备注</span>
                  <p>{{ formatDisplayValue(selectedDeliveryDetail.remark) }}</p>
                </div>
              </div>

              <div class="table-scroll">
                <table class="table-like">
                  <thead>
                    <tr>
                      <th>缸号</th>
                      <th>仓库</th>
                      <th>品名</th>
                      <th>发货数量</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="allocation in selectedDeliveryDetail.allocations" :key="allocation.batchNo">
                      <td>{{ allocation.batchNo }}</td>
                      <td>{{ allocation.warehouseCode }}</td>
                      <td>{{ allocation.productName }}</td>
                      <td><span class="pill">{{ allocation.quantity }}</span></td>
                    </tr>
                    <tr v-if="selectedDeliveryDetail.allocations.length === 0">
                      <td colspan="4" class="empty-cell">当前没有缸号分配明细</td>
                    </tr>
                  </tbody>
                </table>
              </div>
            </div>
            <p v-else-if="detailError" class="delivery-error">{{ detailError }}</p>
            <p v-else class="muted">
              {{ deliveryOrdersTotal > 0 ? "选择发货单后查看缸号分配明细。" : "暂无发货单可查看。" }}
            </p>
          </div>
        </section>
      </aside>
    </section>
  </section>
</template>

<script setup lang="ts">
import { ElMessage } from "element-plus";
import { computed, onMounted, reactive, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useAuthStore } from "../stores/auth";
import {
  createPlanningConfirmation,
  createDeliveryOrder,
  createDeliveryOrdersBatch,
  exportDeliveryOrderWorkbook,
  fetchDeliveryAvailableBatchLotsPage,
  fetchDeliveryDemandsPage,
  fetchDeliveryOrderDetail,
  fetchDeliveryPlanningOrdersPage,
  fetchDeliveryPendingOrdersPage,
  fetchDeliveryOrdersPage,
  fetchDeliveryProductionTasksPage,
  fetchDeliveryOrderPrintHtml,
  fetchDeliveryWorkbench,
  type CreateDeliveryOrderPayload,
  type DeliveryOrderDetail,
  type DeliveryWorkbenchBatchLot,
  type DeliveryWorkbenchData,
  type DeliveryWorkbenchPlanningOrder,
  type DeliveryWorkbenchProductionTask,
  type DeliveryWorkbenchOrder,
  type ProductionAssignmentDemand
} from "../api/client";
import {
  completeDeliveryDraftOrderLine,
  buildDuplicatedDeliveryDraft,
  buildDeliveryDraftBatchSubmission,
  buildDeliveryDraftBatchSubmissions,
  buildDefaultDeliveryDraftLabel,
  buildSuggestedDeliveryBatchDrafts,
  buildDeliveryDraftBatchRequestNo,
  buildSingleDeliveryRequestNo,
  buildDeliveryOrderKey,
  buildDeliveryOrderLineBatchSubmissionPlan,
  buildDeliveryOrderSubmission,
  buildSuggestedDeliveryAllocations,
  calculateDeliveryQuickFill,
  createEmptyDeliveryBatchDraft,
  createDeliveryDraftKey,
  duplicateDeliveryBatchDraft,
  findPreferredDeliveryDraftKey,
  getDeliveryDraftOrderLineStatus,
  resolveDeliveryDraftOrderNos,
  retainDeliveryDraftAfterOrderLineBatchSubmission,
  retainDeliveryDraftOrderLines,
  resolveDeliveryDraftPendingOrder,
  resolvePreferredDeliveryDraftsForBatch,
  summarizeDeliveryDraftPendingOrderMetrics,
  summarizeDeliveryDraftPendingOrderMeta,
  summarizeDeliveryDraftOrderNos,
  summarizeDeliveryDraftProductMeta,
  summarizeDeliveryDraftOrderLineCoverage,
  summarizeDeliveryDraftOrderLineBatchRatios,
  summarizeDeliveryDraftOrderLineBatchRatioHighlights,
  buildDeliveryDraftOrderLineBatchRatioItems,
  groupDeliveryDraftOrderLinesByPriority,
  summarizeDeliveryDraftOrderLineGroup,
  sortDeliveryDraftOrderLinesByPriority,
  summarizeDeliveryDraftAllocationSummary,
  summarizeDeliveryDraftCoverage,
  summarizeDeliveryDraftUnreadyOrderLines,
  resolveActiveDeliveryDraftOrderLine,
  summarizeDeliveryBatchDraft,
  summarizeDeliveryDraftProgress,
  syncDeliveryDraftSnapshots,
  getNextDeliveryDraftVersion,
  isPrimaryDeliveryDraftVersion,
  findDeliveryPendingOrderByKey,
  resetDeliveryDraftActiveOrderLine,
  type DeliveryAllocationSortMode,
  type DeliveryBatchDraftSplitMode,
  type DeliveryBatchDraftState,
  type DeliveryDraftOrderLineState,
  type DeliveryOrderFormState,
  upsertDeliveryDraftOrderLine
} from "./deliveryForms";
import {
  formatFinanceReworkReturnMessage,
  getFinanceReworkReturnBadge,
  readFinanceReworkReturnResult
} from "./financeReworkReturn";
const emptyWorkbench: DeliveryWorkbenchData = {
  summary: {
    planningOrders: 0,
    activeProductionTasks: 0,
    pendingOrders: 0,
    availableBatchLots: 0,
    createdDeliveryOrders: 0,
    pendingShipmentQty: "0"
  },
  planningOrders: [],
  productionTasks: [],
  pendingOrders: [],
  availableBatchLots: [],
  deliveryOrders: []
};

const router = useRouter();
const route = useRoute();
const authStore = useAuthStore();
const activeChildPath = computed(() => route.path);

const workbench = ref<DeliveryWorkbenchData>(emptyWorkbench);
const loading = ref(false);
const planningSubmitting = ref(false);
const submitting = ref(false);
const batchSubmitting = ref(false);
const printingDetail = ref(false);
const exportingDetail = ref(false);
const loadState = ref<"idle" | "live" | "error">("idle");
const planningNote = ref("已核对库存缺口，允许老板下达");
const planningError = ref("");
const selectedPlanningOrderNo = ref("");
const selectedDeliveryNo = ref("");
const planningOrders = ref<DeliveryWorkbenchPlanningOrder[]>([]);
const planningOrdersCurrentPage = ref(1);
const planningOrdersPageSize = ref(20);
const planningOrdersTotal = ref(0);
const demandsCurrentPage = ref(1);
const demandsPageSize = ref(20);
const demandsTotal = ref(0);
const pagedDemands = ref<ProductionAssignmentDemand[]>([]);
const pendingOrders = ref<DeliveryWorkbenchOrder[]>([]);
const pendingOrdersCurrentPage = ref(1);
const pendingOrdersPageSize = ref(20);
const pendingOrdersTotal = ref(0);
const productionTasks = ref<DeliveryWorkbenchProductionTask[]>([]);
const productionTasksCurrentPage = ref(1);
const productionTasksPageSize = ref(20);
const productionTasksTotal = ref(0);
const availableBatchLots = ref<DeliveryWorkbenchBatchLot[]>([]);
const availableBatchLotsCurrentPage = ref(1);
const availableBatchLotsPageSize = ref(20);
const availableBatchLotsTotal = ref(0);
const deliveryOrdersCurrentPage = ref(1);
const deliveryOrdersPageSize = ref(20);
const deliveryOrdersTotal = ref(0);
const detailLoading = ref(false);
const detailError = ref("");
const submitError = ref("");
const orderLineBatchSubmissionResult = ref<{
  orderLineKey: string;
  orderLineLabel: string;
  successCount: number;
  failureCount: number;
  message: string;
  failureMessages: string[];
} | null>(null);
const deliveryDraftBatchSubmissionResult = ref<{
  successDraftCount: number;
  failedDraftCount: number;
  message: string;
  failureMessages: string[];
} | null>(null);
const selectedDeliveryDetail = ref<DeliveryOrderDetail | null>(null);
const allocationSortMode = ref<DeliveryAllocationSortMode>("BATCH_NO_ASC");
const batchDraftSplitMode = ref<DeliveryBatchDraftSplitMode>("ONE_BATCH_PER_LOT");
const batchDraftMaxCount = ref(2);
const batchDraftTargetQty = ref(10);
const batchLotOrderFilter = ref("");
const deliveryLockReasonFilter = ref<"ALL" | "REWORK_IN_PROGRESS" | "PENDING_RECONCILIATION_AFTER_REWORK">("ALL");
const draftsOnlyCurrentOrder = ref(false);
const draftsOnlyPrimary = ref(false);
const draftsOnlyPendingOrderLines = ref(false);
const draftOrderLineStatusFilter = ref<"ALL" | "NOT_STARTED" | "IN_PROGRESS" | "COMPLETED">("ALL");
const draftSortMode = ref<"DEFAULT" | "PENDING_DESC" | "IN_PROGRESS_DESC">("DEFAULT");
const activeDeliveryDraftKey = ref("");
const DELIVERY_DRAFT_GROUP_STATE_STORAGE_KEY = "textile-erp-delivery-draft-group-state";
const collapsedDraftOrderLineGroups = ref<Record<string, "collapsed" | "expanded">>({});
const deliveryDrafts = ref<
  Array<
    DeliveryWorkbenchOrder & {
      draftKey: string;
      draftVersion: number;
      isPrimary: boolean;
      label: string;
      orderLineKeys: string[];
      activeOrderLineKey: string;
      orderLineDrafts: DeliveryDraftOrderLineState[];
      submittedOrderLineCount: number;
      orderLineKey: string;
      deliveryNo: string;
      allocations: Array<{ batchNo: string; quantity: string }>;
      batchLotOrderFilter: string;
    }
  >
>([]);
const form = reactive<DeliveryOrderFormState>({
  deliveryNo: "",
  orderLineKey: "",
  allocations: [{ batchNo: "", quantity: "" }]
});

const loadNotice = computed(() => {
  if (loading.value) {
    return { label: "工作台加载中", message: "正在同步待理单订单、在产任务、缸号与发货单列表。" };
  }

  if (loadState.value === "error") {
    return {
      label: "后端暂不可用",
      message: "理单工作台未能读取接口数据，当前保留空列表与提交流程入口。"
    };
  }

  return null;
});

const summaryCards = computed(() => [
  {
    label: "待理单订单",
    value: String(workbench.value.summary.planningOrders),
    caption: "仍需先核库存缺口、再推进任务下达的订单数"
  },
  {
    label: "在产任务",
    value: String(workbench.value.summary.activeProductionTasks),
    caption: "当前仍在生产流转中的任务数"
  },
  {
    label: "待发订单",
    value: String(workbench.value.summary.pendingOrders),
    caption: "仍需安排缸号与发货单的订单数"
  },
  {
    label: "可发缸号",
    value: String(workbench.value.summary.availableBatchLots),
    caption: "已扣除返工占用后，当前仍可参与发货分配的缸号批次数"
  },
  {
    label: "已建发货单",
    value: String(workbench.value.summary.createdDeliveryOrders),
    caption: "当前接口返回的发货单数量"
  },
  {
    label: "待发数量",
    value: workbench.value.summary.pendingShipmentQty,
    caption: "待从仓库发出的累计数量"
  },
  {
    label: "返工状态",
    value: `${lockedBatchSettlementSummary.value.inProgress} / ${lockedBatchSettlementSummary.value.pending} / ${lockedBatchSettlementSummary.value.settled}`,
    caption: "返工中 / 未核销 / 已核销"
  }
]);

const showOverview = computed(() => activeChildPath.value === "/delivery/overview");
const showPlanningOrders = computed(() => activeChildPath.value === "/delivery/planning-orders");
const showDemands = computed(() => activeChildPath.value === "/delivery/demands");
const showProductionTasks = computed(() => activeChildPath.value === "/delivery/production-tasks");
const showPendingOrders = computed(() => activeChildPath.value === "/delivery/pending-orders");
const showAvailableBatchLots = computed(() => activeChildPath.value === "/delivery/available-batch-lots");
const showDeliveryDraftPool = computed(() => activeChildPath.value === "/delivery/delivery-draft-pool");
const showConfirmPlanning = computed(() => activeChildPath.value === "/delivery/confirm-planning");
const showCreateDeliveryOrder = computed(() => activeChildPath.value === "/delivery/create-delivery-order");
const showDeliveryOrders = computed(() => activeChildPath.value === "/delivery/delivery-orders");
const showDeliveryOrderDetail = computed(() => activeChildPath.value === "/delivery/delivery-order-detail");

const canAccessFinanceRoute = computed(
  () => authStore.isSuperAdmin || authStore.permissions.includes("finance:route")
);

const selectedOrder = computed<DeliveryWorkbenchOrder | null>(
  () => findDeliveryPendingOrderByKey(pendingOrders.value, form.orderLineKey)
);

const selectedPlanningOrder = computed<DeliveryWorkbenchPlanningOrder | null>(
  () => planningOrders.value.find((order) => order.orderNo === selectedPlanningOrderNo.value) ?? null
);

const activeOrderFocus = computed(() => {
  const routeOrderNo = typeof route.query.orderNo === "string" ? route.query.orderNo.trim() : "";
  return routeOrderNo || "";
});

const financeReworkReturnResult = computed(() => readFinanceReworkReturnResult(route.query));

const financeReworkTargetBatchNo = computed(() => financeReworkReturnResult.value?.batchNo ?? "");

const financeReworkReturnFeedback = computed(() => {
  if (!financeReworkReturnResult.value) {
    return null;
  }
  return { message: formatFinanceReworkReturnMessage(financeReworkReturnResult.value) };
});

const financeReworkReturnFeedbackBadge = computed(() => {
  return getFinanceReworkReturnBadge(financeReworkReturnResult.value)?.label ?? "";
});

const financeReworkReturnFeedbackTone = computed(() => {
  return getFinanceReworkReturnBadge(financeReworkReturnResult.value)?.tone ?? "";
});

const selectedPlanningDemands = computed(
  () => pagedDemands.value
);

const visiblePlanningOrders = computed(() => {
  if (!activeOrderFocus.value) {
    return planningOrders.value;
  }
  const matchedOrders = planningOrders.value.filter(
    (order) => order.orderNo === activeOrderFocus.value
  );
  return matchedOrders.length > 0 ? matchedOrders : planningOrders.value;
});

const visibleProductionTasks = computed(() => {
  if (!activeOrderFocus.value) {
    return productionTasks.value;
  }
  const matchedTasks = productionTasks.value.filter(
    (task) => task.salesOrderNo === activeOrderFocus.value
  );
  return matchedTasks.length > 0 ? matchedTasks : productionTasks.value;
});

const focusedOrderPendingQty = computed(() => {
  if (!activeOrderFocus.value) {
    return "0.00";
  }
  return pendingOrders.value
    .filter((order) => order.orderNo === activeOrderFocus.value)
    .reduce((sum, order) => sum + Number(order.pendingQty || "0"), 0)
    .toFixed(2);
});

const focusedOrderBatchLotCount = computed(() => {
  if (!activeOrderFocus.value) {
    return "0";
  }
  return String(
    filteredVisibleBatchLots.value.filter((lot) => lot.orderNo === activeOrderFocus.value).length
  );
});

const visiblePendingOrders = computed(() => {
  const listSource = activeChildPath.value === "/delivery/pending-orders"
    ? pendingOrders.value
    : workbench.value.pendingOrders;
  if (!activeOrderFocus.value) {
    return listSource;
  }
  const matchedOrders = listSource.filter(
    (order) => order.orderNo === activeOrderFocus.value
  );
  return matchedOrders.length > 0 ? matchedOrders : listSource;
});

const availableBatchLotsListSource = computed(() =>
  activeChildPath.value === "/delivery/available-batch-lots"
    ? availableBatchLots.value
    : workbench.value.availableBatchLots
);

const filteredVisibleBatchLots = computed<DeliveryWorkbenchBatchLot[]>(() => {
  return availableBatchLotsListSource.value.filter((lot) => {
    if (
      activeChildPath.value !== "/delivery/available-batch-lots"
      && batchLotOrderFilter.value
      && lot.orderNo !== batchLotOrderFilter.value
    ) {
      return false;
    }
    if (deliveryLockReasonFilter.value !== "ALL" && lot.deliveryLockReason !== deliveryLockReasonFilter.value) {
      return false;
    }
    return true;
  });
});

const filteredBatchLots = computed<DeliveryWorkbenchBatchLot[]>(() => {
  if (!form.orderLineKey || !selectedOrder.value) {
    return filteredVisibleBatchLots.value;
  }

  return filteredVisibleBatchLots.value.filter(
    (lot) =>
      lot.itemCode === selectedOrder.value?.itemCode
  );
});

const summarizeLockedBatchLots = computed(() => {
  const lockedBatchLots = workbench.value.availableBatchLots.filter(
    (lot) => lot.deliveryLockReason === "REWORK_IN_PROGRESS" || lot.deliveryLockReason === "PENDING_RECONCILIATION_AFTER_REWORK"
  );
  const reworkInProgressCount = lockedBatchLots.filter(
    (lot) => lot.deliveryLockReason === "REWORK_IN_PROGRESS"
  ).length;
  const pendingReconciliationCount = lockedBatchLots.filter(
    (lot) => lot.deliveryLockReason === "PENDING_RECONCILIATION_AFTER_REWORK"
  ).length;
  const pendingReleaseQty = lockedBatchLots
    .filter((lot) => lot.deliveryLockReason === "PENDING_RECONCILIATION_AFTER_REWORK")
    .reduce((sum, lot) => sum + Number(lot.pendingReworkQty ?? "0"), 0);

  return {
    lockedBatchCount: String(lockedBatchLots.length),
    reworkInProgressCount: String(reworkInProgressCount),
    pendingReconciliationCount: String(pendingReconciliationCount),
    pendingReleaseQty: pendingReleaseQty.toFixed(2)
  };
});

const lockedBatchSettlementSummary = computed(() => {
  if (
    typeof workbench.value.summary.reworkInProgressLots === "number"
    && typeof workbench.value.summary.reworkPendingSettlementLots === "number"
    && typeof workbench.value.summary.reworkSettledLots === "number"
  ) {
    return {
      inProgress: workbench.value.summary.reworkInProgressLots,
      pending: workbench.value.summary.reworkPendingSettlementLots,
      settled: workbench.value.summary.reworkSettledLots
    };
  }

  return workbench.value.availableBatchLots.reduce(
    (summary, lot) => {
      if (lot.pendingReworkSettlementStatus === "IN_PROGRESS" || lot.deliveryLockReason === "REWORK_IN_PROGRESS") {
        summary.inProgress += 1;
        return summary;
      }
      if (lot.pendingReworkSettlementStatus === "SETTLED") {
        summary.settled += 1;
        return summary;
      }
      if ((lot.pendingReworkNo ?? "").trim().length > 0) {
        summary.pending += 1;
      }
      return summary;
    },
    {
      inProgress: 0,
      pending: 0,
      settled: 0
    }
  );
});

const allocatedQuantity = computed(() => {
  return form.allocations.reduce((sum, allocation) => {
    const quantity = Number(allocation.quantity.trim());
    if (!Number.isFinite(quantity) || quantity <= 0) {
      return sum;
    }
    return sum + quantity;
  }, 0);
});

const remainingPendingQty = computed(() => {
  const pendingQty = Number(selectedOrder.value?.pendingQty ?? "0");
  if (!Number.isFinite(pendingQty)) {
    return "0.00";
  }
  return Math.max(pendingQty - allocatedQuantity.value, 0).toFixed(2);
});

const filledAllocationCount = computed(() =>
  form.allocations.filter(
    (allocation) => allocation.batchNo.trim().length > 0 || allocation.quantity.trim().length > 0
  ).length
);

const deliveryDraftCount = computed(() => deliveryDrafts.value.length);
const sortedDeliveryDrafts = computed(() =>
  [...deliveryDrafts.value].sort((left, right) => {
    if (draftSortMode.value === "PENDING_DESC") {
      const pendingDiff =
        summarizeDeliveryDraftProgress(right).pendingOrderLines -
        summarizeDeliveryDraftProgress(left).pendingOrderLines;
      if (pendingDiff !== 0) {
        return pendingDiff;
      }
    }
    if (draftSortMode.value === "IN_PROGRESS_DESC") {
      const inProgressDiff =
        summarizeDraftOrderLineStatuses(right.orderLineDrafts).inProgress -
        summarizeDraftOrderLineStatuses(left.orderLineDrafts).inProgress;
      if (inProgressDiff !== 0) {
        return inProgressDiff;
      }
    }
    if (left.isPrimary !== right.isPrimary) {
      return left.isPrimary ? -1 : 1;
    }
    if (left.orderNo !== right.orderNo) {
      return left.orderNo.localeCompare(right.orderNo, "zh-Hans-CN");
    }
    return left.draftVersion - right.draftVersion;
  })
);
const nonPrimaryDraftCount = computed(() =>
  deliveryDrafts.value.filter((draft) => !draft.isPrimary).length
);
const filteredDeliveryDrafts = computed(() =>
  sortedDeliveryDrafts.value.filter((draft) => {
    if (
      draftsOnlyCurrentOrder.value &&
      batchLotOrderFilter.value &&
      !draft.orderLineKeys.some((orderLineKey) => orderLineKey.startsWith(`${batchLotOrderFilter.value}::`))
    ) {
      return false;
    }
    if (draftsOnlyPrimary.value && !draft.isPrimary) {
      return false;
    }
    if (!hasVisibleDraftOrderLines(draft.orderLineDrafts)) {
      return false;
    }
    return true;
  })
);

watch(
  filteredDeliveryDrafts,
  (drafts) => {
    if (!activeDeliveryDraftKey.value || drafts.length === 0) {
      return;
    }
    const activeDraftVisible = drafts.some((draft) => draft.draftKey === activeDeliveryDraftKey.value);
    if (activeDraftVisible) {
      return;
    }
    const preferredDraftKey = findPreferredDeliveryDraftKey(drafts);
    if (preferredDraftKey) {
      applyDeliveryDraftToForm(preferredDraftKey);
    }
  },
  { flush: "sync" }
);

function syncPlanningOrderSelection() {
  const routeOrderNo = typeof route.query.orderNo === "string" ? route.query.orderNo.trim() : "";
  if (routeOrderNo) {
    const routeMatchedOrder = planningOrders.value.find((order) => order.orderNo === routeOrderNo);
    if (routeMatchedOrder) {
      selectedPlanningOrderNo.value = routeMatchedOrder.orderNo;
      return;
    }
    const pendingOrderMatch = pendingOrders.value.find((order) => order.orderNo === routeOrderNo);
    if (pendingOrderMatch) {
      selectedPlanningOrderNo.value = pendingOrderMatch.orderNo;
      return;
    }
  }

  const matchedOrder = planningOrders.value.find(
    (order) => order.orderNo === selectedPlanningOrderNo.value
  );
  selectedPlanningOrderNo.value = matchedOrder?.orderNo ?? planningOrders.value[0]?.orderNo ?? "";
}

async function syncDeliveryOrderSelection() {
  const routeDeliveryNo = typeof route.query.deliveryNo === "string" ? route.query.deliveryNo.trim() : "";
  const matchedOrder = workbench.value.deliveryOrders.find(
    (order) => order.deliveryNo === routeDeliveryNo || order.deliveryNo === selectedDeliveryNo.value
  );
  selectedDeliveryNo.value =
    routeDeliveryNo ||
    matchedOrder?.deliveryNo ||
    workbench.value.deliveryOrders[0]?.deliveryNo ||
    "";
  await loadDeliveryOrderDetail(selectedDeliveryNo.value);
}

function syncDeliveryOrdersPageStateFromRoute() {
  deliveryOrdersCurrentPage.value = normalizePositiveInteger(route.query.deliveryPage, 1);
  deliveryOrdersPageSize.value = normalizePositiveInteger(route.query.deliverySize, 20);
}

function syncPlanningOrdersPageStateFromRoute() {
  planningOrdersCurrentPage.value = normalizePositiveInteger(route.query.planningOrdersPage, 1);
  planningOrdersPageSize.value = normalizePositiveInteger(route.query.planningOrdersSize, 20);
}

function syncDemandsPageStateFromRoute() {
  demandsCurrentPage.value = normalizePositiveInteger(route.query.demandsPage, 1);
  demandsPageSize.value = normalizePositiveInteger(route.query.demandsSize, 20);
}

function syncPendingOrdersPageStateFromRoute() {
  pendingOrdersCurrentPage.value = normalizePositiveInteger(route.query.pendingOrdersPage, 1);
  pendingOrdersPageSize.value = normalizePositiveInteger(route.query.pendingOrdersSize, 20);
}

function syncAvailableBatchLotsPageStateFromRoute() {
  availableBatchLotsCurrentPage.value = normalizePositiveInteger(route.query.availableBatchLotsPage, 1);
  availableBatchLotsPageSize.value = normalizePositiveInteger(route.query.availableBatchLotsSize, 20);
}

function syncProductionTasksPageStateFromRoute() {
  productionTasksCurrentPage.value = normalizePositiveInteger(route.query.productionTasksPage, 1);
  productionTasksPageSize.value = normalizePositiveInteger(route.query.productionTasksSize, 20);
}

function updateRoutePlanningOrdersPageState() {
  void router.replace({
    query: {
      ...route.query,
      planningOrdersPage: String(planningOrdersCurrentPage.value),
      planningOrdersSize: String(planningOrdersPageSize.value)
    }
  });
}

function updateRouteDemandsPageState() {
  void router.replace({
    query: {
      ...route.query,
      demandsPage: String(demandsCurrentPage.value),
      demandsSize: String(demandsPageSize.value),
      orderNo: selectedPlanningOrderNo.value || undefined
    }
  });
}

function updateRoutePendingOrdersPageState() {
  void router.replace({
    query: {
      ...route.query,
      pendingOrdersPage: String(pendingOrdersCurrentPage.value),
      pendingOrdersSize: String(pendingOrdersPageSize.value)
    }
  });
}

function updateRouteAvailableBatchLotsPageState() {
  void router.replace({
    query: {
      ...route.query,
      availableBatchLotsPage: String(availableBatchLotsCurrentPage.value),
      availableBatchLotsSize: String(availableBatchLotsPageSize.value)
    }
  });
}

function updateRouteDeliveryOrderState() {
  void router.replace({
    query: {
      ...route.query,
      deliveryPage: String(deliveryOrdersCurrentPage.value),
      deliverySize: String(deliveryOrdersPageSize.value),
      deliveryNo: selectedDeliveryNo.value || undefined
    }
  });
}

function updateRouteProductionTasksPageState() {
  void router.replace({
    query: {
      ...route.query,
      productionTasksPage: String(productionTasksCurrentPage.value),
      productionTasksSize: String(productionTasksPageSize.value)
    }
  });
}

function resetPlanningForm() {
  planningNote.value = "已核对库存缺口，允许老板下达";
  planningError.value = "";
}

function resetForm() {
  form.deliveryNo = "";
  form.orderLineKey = "";
  form.allocations = [{ batchNo: "", quantity: "" }];
  batchLotOrderFilter.value = "";
  submitError.value = "";
}

function addAllocationRow() {
  form.allocations.push({ batchNo: "", quantity: "" });
}

function removeAllocationRow(index: number) {
  form.allocations.splice(index, 1);
}

function moveAllocationRow(index: number, offset: -1 | 1) {
  const targetIndex = index + offset;
  if (targetIndex < 0 || targetIndex >= form.allocations.length) {
    return;
  }

  const nextAllocations = [...form.allocations];
  const [currentRow] = nextAllocations.splice(index, 1);
  nextAllocations.splice(targetIndex, 0, currentRow);
  form.allocations = nextAllocations;
}

function duplicateAllocationRow(index: number) {
  const currentAllocation = form.allocations[index];
  if (!currentAllocation) {
    return;
  }

  form.allocations.splice(index + 1, 0, {
    batchNo: currentAllocation.batchNo,
    quantity: currentAllocation.quantity
  });
  submitError.value = "";
}

function resetAllocations() {
  form.allocations = [{ batchNo: "", quantity: "" }];
  submitError.value = "";
}

function clearFilledAllocations() {
  form.allocations = form.allocations
    .filter(
      (allocation) => allocation.batchNo.trim().length === 0 && allocation.quantity.trim().length === 0
    );
  if (form.allocations.length === 0) {
    form.allocations = [{ batchNo: "", quantity: "" }];
  }
  submitError.value = "";
}

function applySuggestedAllocations() {
  const pendingQty = selectedOrder.value?.pendingQty ?? "";
  if (!pendingQty) {
    ElMessage.error("请先选择待发订单");
    return;
  }

  const allocations = buildSuggestedDeliveryAllocations(
    pendingQty,
    filteredBatchLots.value,
    allocationSortMode.value
  );
  if (allocations.length === 0) {
    ElMessage.error("当前没有可用于智能分配的缸号");
    return;
  }

  form.allocations = allocations.map((allocation) => ({
    batchNo: allocation.batchNo,
    quantity: allocation.quantity
  }));
  submitError.value = "";
}

function findBatchLotOption(batchNo: string) {
  return filteredBatchLots.value.find((lot) => lot.batchNo === batchNo) ?? null;
}

function selectPendingOrderForDelivery(order: DeliveryWorkbenchOrder) {
  form.orderLineKey = buildDeliveryOrderKey(order.orderNo, order.itemCode);
  batchLotOrderFilter.value = order.orderNo;
  draftsOnlyCurrentOrder.value = true;
  submitError.value = "";
  void router.push({
    path: "/delivery/create-delivery-order",
    query: {
      ...route.query,
      orderNo: order.orderNo
    }
  });
}

function syncPendingOrderSelectionFromRoute() {
  const routeOrderNo = typeof route.query.orderNo === "string" ? route.query.orderNo.trim() : "";
  if (!routeOrderNo) {
    return;
  }
  const routeMatchedOrder = pendingOrders.value.find((order) => order.orderNo === routeOrderNo);
  if (routeMatchedOrder) {
    selectPendingOrderForDelivery(routeMatchedOrder);
  }
}

function applyDeliveryLockReasonFilter(
  nextFilter: "ALL" | "REWORK_IN_PROGRESS" | "PENDING_RECONCILIATION_AFTER_REWORK"
) {
  deliveryLockReasonFilter.value = nextFilter;
}

function openFinanceReworkSettlement(
  reworkNo?: string,
  batchNo?: string,
  orderNo?: string,
  processType?: string,
  outsourceFactory?: string,
  pendingReworkReturnedAt?: string | null
) {
  const fallbackLot =
    filteredVisibleBatchLots.value.find((lot) => lot.deliveryLockReason === "PENDING_RECONCILIATION_AFTER_REWORK")
    ?? filteredVisibleBatchLots.value.find((lot) => (lot.pendingReworkNo ?? "").trim().length > 0)
    ?? null;
  const resolvedReturnedAt = pendingReworkReturnedAt ?? fallbackLot?.pendingReworkReturnedAt ?? "";
  const normalizedReturnedDate =
    resolvedReturnedAt.trim().length > 0
      ? resolvedReturnedAt.slice(0, 10)
      : "";
  router.push({
    path: "/finance/pending-rework-candidates",
    query: {
      focus: "pending-rework",
      source: "delivery",
      orderNo: orderNo ?? fallbackLot?.orderNo ?? "",
      batchNo: batchNo ?? fallbackLot?.batchNo ?? "",
      reworkNo: reworkNo ?? fallbackLot?.pendingReworkNo ?? "",
      processType: processType ?? fallbackLot?.processType ?? "",
      factory: outsourceFactory ?? fallbackLot?.outsourceFactory ?? "",
      dateStart: normalizedReturnedDate,
      dateEnd: normalizedReturnedDate
    }
  });
}

function syncActiveDeliveryDraft() {
  if (!activeDeliveryDraftKey.value) {
    return;
  }

  deliveryDrafts.value = deliveryDrafts.value.map((draft) =>
    draft.draftKey === activeDeliveryDraftKey.value
      ? {
          ...upsertDeliveryDraftOrderLine(
            {
              ...draft,
              deliveryNo: form.deliveryNo,
              allocations: form.allocations.map((allocation) => ({ ...allocation })),
              batchLotOrderFilter: batchLotOrderFilter.value
            },
            {
              orderLineKey: form.orderLineKey,
              deliveryNo: form.deliveryNo,
              batchLotOrderFilter: batchLotOrderFilter.value,
              allocations: form.allocations
            }
          ),
          deliveryNo: form.deliveryNo,
          allocations: form.allocations.map((allocation) => ({ ...allocation })),
          batchLotOrderFilter: batchLotOrderFilter.value
        }
      : draft
  );
}

function applyDeliveryDraftToForm(draftKey: string) {
  const draft = deliveryDrafts.value.find((item) => item.draftKey === draftKey);
  if (!draft) {
    return;
  }

  pruneDraftOrderLineGroupStates();
  activeDeliveryDraftKey.value = draftKey;
  const activeOrderLine = resolveActiveDeliveryDraftOrderLine(draft);
  const activeBatchDraft = activeOrderLine?.batchDrafts?.find(
    (batchDraft) => batchDraft.batchDraftKey === activeOrderLine.activeBatchDraftKey
  ) ?? activeOrderLine?.batchDrafts?.[0];
  form.deliveryNo = activeBatchDraft?.deliveryNo ?? activeOrderLine?.deliveryNo ?? draft.deliveryNo;
  form.orderLineKey = activeOrderLine?.orderLineKey ?? draft.orderLineKey;
  form.allocations = activeBatchDraft
    ? activeBatchDraft.allocations.map((allocation) => ({ ...allocation }))
    : activeOrderLine
      ? activeOrderLine.allocations.map((allocation) => ({ ...allocation }))
      : draft.allocations.map((allocation) => ({ ...allocation }));
  batchLotOrderFilter.value = activeOrderLine?.batchLotOrderFilter ?? draft.batchLotOrderFilter;
  draftsOnlyCurrentOrder.value = true;
  submitError.value = "";
}

function addPendingOrderDraft(order: DeliveryWorkbenchOrder) {
  const orderLineKey = buildDeliveryOrderKey(order.orderNo, order.itemCode);
  const existingPrimaryDraft = deliveryDrafts.value.find(
    (draft) => draft.orderLineKey === orderLineKey && draft.isPrimary
  );
  if (existingPrimaryDraft) {
    applyDeliveryDraftToForm(existingPrimaryDraft.draftKey);
    void router.push({
      path: "/delivery/delivery-draft-pool",
      query: {
        ...route.query,
        orderNo: order.orderNo
      }
    });
    return;
  }
  const draftVersion = getNextDeliveryDraftVersion(
    deliveryDrafts.value.map((draft) => draft.orderLineKey),
    orderLineKey
  );
  const draftKey = createDeliveryDraftKey(orderLineKey, draftVersion);
  deliveryDrafts.value = [
    ...deliveryDrafts.value,
    {
      ...order,
      draftKey,
      draftVersion,
      isPrimary: isPrimaryDeliveryDraftVersion(draftVersion),
      label: buildDefaultDeliveryDraftLabel(order.orderNo, draftVersion),
      orderLineKeys: [orderLineKey],
      submittedOrderLineCount: 0,
      activeOrderLineKey: orderLineKey,
      orderLineDrafts: [
        {
          orderLineKey,
          batchLotOrderFilter: order.orderNo,
          activeBatchDraftKey: `${orderLineKey}::batch1`,
          batchDrafts: [
            {
              batchDraftKey: `${orderLineKey}::batch1`,
              batchDraftVersion: 1,
              label: `${orderLineKey} 发货批次 1`,
              deliveryNo: "",
              allocations: [{ batchNo: "", quantity: "" }]
            }
          ],
          deliveryNo: "",
          allocations: [{ batchNo: "", quantity: "" }]
        }
      ],
      orderLineKey,
      deliveryNo: "",
      allocations: [{ batchNo: "", quantity: "" }],
      batchLotOrderFilter: order.orderNo
    }
  ];
  if (!activeDeliveryDraftKey.value) {
    applyDeliveryDraftToForm(draftKey);
  }
  void router.push({
    path: "/delivery/delivery-draft-pool",
    query: {
      ...route.query,
      orderNo: order.orderNo
    }
  });
}
function activateDeliveryDraft(draftKey: string) {
  syncActiveDeliveryDraft();
  applyDeliveryDraftToForm(draftKey);
}

function duplicateActiveDeliveryDraft() {
  if (!activeDeliveryDraftKey.value) {
    return;
  }

  syncActiveDeliveryDraft();
  const currentDraft = deliveryDrafts.value.find((draft) => draft.draftKey === activeDeliveryDraftKey.value);
  if (!currentDraft) {
    return;
  }

  const nextDraftVersion =
    deliveryDrafts.value
      .filter((draft) => draft.orderLineKey === currentDraft.orderLineKey)
      .reduce((maxVersion, draft) => Math.max(maxVersion, draft.draftVersion), 0) + 1;
  const nextDraft = buildDuplicatedDeliveryDraft({
    source: currentDraft,
    nextDraftVersion
  });
  const currentDraftIndex = deliveryDrafts.value.findIndex((draft) => draft.draftKey === currentDraft.draftKey);
  deliveryDrafts.value = [
    ...deliveryDrafts.value.slice(0, currentDraftIndex + 1),
    nextDraft,
    ...deliveryDrafts.value.slice(currentDraftIndex + 1)
  ];
  applyDeliveryDraftToForm(nextDraft.draftKey);
}

function removeDeliveryDraft(draftKey: string) {
  const removedDraft = deliveryDrafts.value.find((draft) => draft.draftKey === draftKey);
  const isActiveDraft = activeDeliveryDraftKey.value === draftKey;
  deliveryDrafts.value = deliveryDrafts.value.filter(
    (draft) => draft.draftKey !== draftKey
  );
  removeDraftOrderLineGroupStates(draftKey);
  if (removedDraft?.isPrimary) {
    const sameOrderDrafts = deliveryDrafts.value.filter(
      (draft) => draft.orderLineKey === removedDraft.orderLineKey
    );
    const preferredDraftKey = findPreferredDeliveryDraftKey(sameOrderDrafts);
    if (preferredDraftKey) {
      deliveryDrafts.value = deliveryDrafts.value.map((draft) =>
        draft.orderLineKey === removedDraft.orderLineKey
          ? {
              ...draft,
              isPrimary: draft.draftKey === preferredDraftKey
            }
          : draft
      );
    }
  }
  if (isActiveDraft) {
    activeDeliveryDraftKey.value = "";
    if (deliveryDrafts.value.length > 0) {
      const preferredDraftKey = findPreferredDeliveryDraftKey(deliveryDrafts.value);
      if (preferredDraftKey) {
        applyDeliveryDraftToForm(preferredDraftKey);
      }
    }
  }
}

function setPrimaryDeliveryDraft(draftKey: string) {
  const currentDraft = deliveryDrafts.value.find((draft) => draft.draftKey === draftKey);
  if (!currentDraft) {
    return;
  }

  deliveryDrafts.value = deliveryDrafts.value.map((draft) =>
    draft.orderLineKey === currentDraft.orderLineKey
      ? {
          ...draft,
          isPrimary: draft.draftKey === draftKey
        }
      : draft
  );
}

function clearNonPrimaryDrafts() {
  const removedDraftKeys = deliveryDrafts.value.filter((draft) => !draft.isPrimary).map((draft) => draft.draftKey);
  const hasActiveDraft = activeDeliveryDraftKey.value.length > 0;
  const activeDraftKept = deliveryDrafts.value.some(
    (draft) => draft.draftKey === activeDeliveryDraftKey.value && draft.isPrimary
  );

  deliveryDrafts.value = deliveryDrafts.value.filter((draft) => draft.isPrimary);
  removedDraftKeys.forEach((draftKey) => removeDraftOrderLineGroupStates(draftKey));

  if (hasActiveDraft && !activeDraftKept) {
    activeDeliveryDraftKey.value = "";
    if (deliveryDrafts.value.length > 0) {
      const preferredDraftKey = findPreferredDeliveryDraftKey(deliveryDrafts.value);
      if (preferredDraftKey) {
        applyDeliveryDraftToForm(preferredDraftKey);
      }
    }
  }
}

function duplicatePrimaryDraftTemplate() {
  const primaryDraft =
    filteredDeliveryDrafts.value.find((draft) => draft.isPrimary) ??
    deliveryDrafts.value.find((draft) => draft.isPrimary);
  if (!primaryDraft) {
    return;
  }
  const nextDraftVersion =
    deliveryDrafts.value
      .filter((draft) => draft.orderLineKey === primaryDraft.orderLineKey)
      .reduce((maxVersion, draft) => Math.max(maxVersion, draft.draftVersion), 0) + 1;
  const nextDraft = buildDuplicatedDeliveryDraft({
    source: primaryDraft,
    nextDraftVersion
  });
  const primaryDraftIndex = deliveryDrafts.value.findIndex((draft) => draft.draftKey === primaryDraft.draftKey);
  deliveryDrafts.value = [
    ...deliveryDrafts.value.slice(0, primaryDraftIndex + 1),
    nextDraft,
    ...deliveryDrafts.value.slice(primaryDraftIndex + 1)
  ];
  applyDeliveryDraftToForm(nextDraft.draftKey);
}

function switchDraftOrderLine(draftKey: string, orderLineKey: string) {
  syncActiveDeliveryDraft();
  deliveryDrafts.value = deliveryDrafts.value.map((draft) =>
    draft.draftKey === draftKey
      ? {
          ...draft,
          activeOrderLineKey: orderLineKey
        }
      : draft
  );
  applyDeliveryDraftToForm(draftKey);
}

function switchDraftBatch(draftKey: string, orderLineKey: string, batchDraftKey: string) {
  syncActiveDeliveryDraft();
  deliveryDrafts.value = deliveryDrafts.value.map((draft) =>
    draft.draftKey === draftKey
      ? {
          ...draft,
          activeOrderLineKey: orderLineKey,
          orderLineDrafts: draft.orderLineDrafts.map((orderLine) =>
            orderLine.orderLineKey === orderLineKey
              ? {
                  ...orderLine,
                  activeBatchDraftKey: batchDraftKey
                }
              : orderLine
          )
        }
      : draft
  );
  applyDeliveryDraftToForm(draftKey);
}

function applySuggestedAllocationsToBatch(draftKey: string, orderLineKey: string, batchDraftKey: string) {
  switchDraftBatch(draftKey, orderLineKey, batchDraftKey);
  applySuggestedAllocations();
}

function generateBatchDraftsFromSuggestion(draftKey: string, orderLineKey: string) {
  syncActiveDeliveryDraft();
  const pendingOrder = findDeliveryPendingOrderByKey(workbench.value.pendingOrders, orderLineKey);
  if (!pendingOrder) {
    ElMessage.error("当前订单行已不在待发列表");
    return;
  }

  const batchDrafts = buildSuggestedDeliveryBatchDrafts({
    orderLineKey,
    pendingQty: pendingOrder.pendingQty,
    availableBatchLots: workbench.value.availableBatchLots.filter(
      (lot) => lot.orderNo === pendingOrder.orderNo && lot.itemCode === pendingOrder.itemCode
    ),
    sortMode: allocationSortMode.value,
    splitMode: batchDraftSplitMode.value,
    maxBatchCount: batchDraftMaxCount.value,
    targetQtyPerBatch: batchDraftTargetQty.value
  });
  if (batchDrafts.length === 0) {
    ElMessage.error("当前没有可用于自动拆批的缸号");
    return;
  }

  deliveryDrafts.value = deliveryDrafts.value.map((draft) => {
    if (draft.draftKey !== draftKey) {
      return draft;
    }
    return {
      ...draft,
      activeOrderLineKey: orderLineKey,
      orderLineDrafts: draft.orderLineDrafts.map((orderLine) =>
        orderLine.orderLineKey === orderLineKey
          ? {
              ...orderLine,
              activeBatchDraftKey: batchDrafts[0].batchDraftKey,
              batchDrafts,
              deliveryNo: batchDrafts[0].deliveryNo ?? "",
              allocations: batchDrafts[0].allocations.map((allocation) => ({ ...allocation }))
            }
          : orderLine
      )
    };
  });
  applyDeliveryDraftToForm(draftKey);
}

function generateBatchDraftsForAllOrderLines(draftKey: string) {
  syncActiveDeliveryDraft();
  const draft = deliveryDrafts.value.find((item) => item.draftKey === draftKey);
  if (!draft) {
    return;
  }

  let hasBatchDrafts = false;
  deliveryDrafts.value = deliveryDrafts.value.map((item) => {
    if (item.draftKey !== draftKey) {
      return item;
    }

    return {
      ...item,
      orderLineDrafts: item.orderLineDrafts.map((orderLine) => {
        const pendingOrder = findDeliveryPendingOrderByKey(workbench.value.pendingOrders, orderLine.orderLineKey);
        if (!pendingOrder) {
          return orderLine;
        }

        const batchDrafts = buildSuggestedDeliveryBatchDrafts({
          orderLineKey: orderLine.orderLineKey,
          pendingQty: pendingOrder.pendingQty,
          availableBatchLots: workbench.value.availableBatchLots.filter(
            (lot) => lot.orderNo === pendingOrder.orderNo && lot.itemCode === pendingOrder.itemCode
          ),
          sortMode: allocationSortMode.value,
          splitMode: batchDraftSplitMode.value,
          maxBatchCount: batchDraftMaxCount.value,
          targetQtyPerBatch: batchDraftTargetQty.value
        });
        if (batchDrafts.length === 0) {
          return orderLine;
        }

        hasBatchDrafts = true;
        return {
          ...orderLine,
          activeBatchDraftKey: batchDrafts[0].batchDraftKey,
          batchDrafts,
          deliveryNo: batchDrafts[0].deliveryNo ?? "",
          allocations: batchDrafts[0].allocations.map((allocation) => ({ ...allocation }))
        };
      })
    };
  });

  if (!hasBatchDrafts) {
    ElMessage.error("当前草稿没有可用于自动拆批的订单行");
    return;
  }

  applyDeliveryDraftToForm(draftKey);
}

function appendDraftBatch(draftKey: string, orderLineKey: string) {
  syncActiveDeliveryDraft();
  deliveryDrafts.value = deliveryDrafts.value.map((draft) => {
    if (draft.draftKey !== draftKey) {
      return draft;
    }
    return {
      ...draft,
      activeOrderLineKey: orderLineKey,
      orderLineDrafts: draft.orderLineDrafts.map((orderLine) => {
        if (orderLine.orderLineKey !== orderLineKey) {
          return orderLine;
        }
        const currentBatchDrafts = orderLine.batchDrafts ?? [];
        const nextBatchDraftVersion = currentBatchDrafts.reduce(
          (maxVersion, batchDraft) => Math.max(maxVersion, batchDraft.batchDraftVersion),
          0
        ) + 1;
        const nextBatchDraft = createEmptyDeliveryBatchDraft({
          orderLineKey,
          batchDraftVersion: nextBatchDraftVersion,
          deliveryNo: "",
          allocations: [{ batchNo: "", quantity: "" }]
        });
        return {
          ...orderLine,
          activeBatchDraftKey: nextBatchDraft.batchDraftKey,
          batchDrafts: [...currentBatchDrafts, nextBatchDraft],
          deliveryNo: nextBatchDraft.deliveryNo ?? "",
          allocations: nextBatchDraft.allocations.map((allocation) => ({ ...allocation }))
        };
      })
    };
  });
  applyDeliveryDraftToForm(draftKey);
}


function duplicateDraftBatch(draftKey: string, orderLineKey: string, batchDraftKey: string) {
  syncActiveDeliveryDraft();
  deliveryDrafts.value = deliveryDrafts.value.map((draft) => {
    if (draft.draftKey !== draftKey) {
      return draft;
    }
    return {
      ...draft,
      activeOrderLineKey: orderLineKey,
      orderLineDrafts: draft.orderLineDrafts.map((orderLine) => {
        if (orderLine.orderLineKey !== orderLineKey) {
          return orderLine;
        }
        const currentBatchDrafts = orderLine.batchDrafts ?? [];
        const sourceBatchDraft = currentBatchDrafts.find((batchDraft) => batchDraft.batchDraftKey === batchDraftKey);
        if (!sourceBatchDraft) {
          return orderLine;
        }
        const nextBatchDraftVersion = currentBatchDrafts.reduce(
          (maxVersion, batchDraft) => Math.max(maxVersion, batchDraft.batchDraftVersion),
          0
        ) + 1;
        const nextBatchDraft = duplicateDeliveryBatchDraft({
          source: sourceBatchDraft,
          orderLineKey,
          nextBatchDraftVersion
        });
        return {
          ...orderLine,
          activeBatchDraftKey: nextBatchDraft.batchDraftKey,
          batchDrafts: [...currentBatchDrafts, nextBatchDraft],
          deliveryNo: nextBatchDraft.deliveryNo ?? "",
          allocations: nextBatchDraft.allocations.map((allocation) => ({ ...allocation }))
        };
      })
    };
  });
  applyDeliveryDraftToForm(draftKey);
}

function removeDraftBatch(draftKey: string, orderLineKey: string, batchDraftKey: string) {
  syncActiveDeliveryDraft();
  deliveryDrafts.value = deliveryDrafts.value.map((draft) => {
    if (draft.draftKey !== draftKey) {
      return draft;
    }
    return {
      ...draft,
      orderLineDrafts: draft.orderLineDrafts.map((orderLine) => {
        if (orderLine.orderLineKey !== orderLineKey) {
          return orderLine;
        }
        const currentBatchDrafts = orderLine.batchDrafts ?? [];
        const remainingBatchDrafts = currentBatchDrafts.filter((batchDraft) => batchDraft.batchDraftKey !== batchDraftKey);
        if (remainingBatchDrafts.length === 0) {
          const nextBatchDraft = createEmptyDeliveryBatchDraft({
            orderLineKey,
            batchDraftVersion: 1
          });
          return {
            ...orderLine,
            activeBatchDraftKey: nextBatchDraft.batchDraftKey,
            batchDrafts: [nextBatchDraft],
            deliveryNo: nextBatchDraft.deliveryNo ?? "",
            allocations: nextBatchDraft.allocations.map((allocation) => ({ ...allocation }))
          };
        }
        const nextActiveBatchDraft =
          remainingBatchDrafts.find((batchDraft) => batchDraft.batchDraftKey === orderLine.activeBatchDraftKey) ??
          remainingBatchDrafts[0];
        return {
          ...orderLine,
          activeBatchDraftKey: nextActiveBatchDraft.batchDraftKey,
          batchDrafts: remainingBatchDrafts,
          deliveryNo: nextActiveBatchDraft.deliveryNo ?? "",
          allocations: nextActiveBatchDraft.allocations.map((allocation) => ({ ...allocation }))
        };
      })
    };
  });
  applyDeliveryDraftToForm(draftKey);
}


function appendDraftOrderLine(draftKey: string) {
  const draft = deliveryDrafts.value.find((item) => item.draftKey === draftKey);
  const selectedOrderLineKey = form.orderLineKey.trim();
  const currentSelectedOrder = selectedOrder.value;
  if (!draft || !selectedOrderLineKey || !currentSelectedOrder) {
    return;
  }
  const existedOrderLine = draft.orderLineDrafts.some((orderLine) => orderLine.orderLineKey === selectedOrderLineKey);
  if (existedOrderLine) {
    ElMessage.warning("该订单行已存在于当前草稿，将覆盖当前订单行草稿");
  }

  syncActiveDeliveryDraft();
  deliveryDrafts.value = deliveryDrafts.value.map((item) =>
    item.draftKey === draftKey
      ? upsertDeliveryDraftOrderLine(item, {
          orderLineKey: selectedOrderLineKey,
          batchLotOrderFilter: currentSelectedOrder.orderNo,
          allocations: form.allocations
        })
      : item
  );
  applyDeliveryDraftToForm(draftKey);
}

function appendAllPendingOrderLines(draftKey: string) {
  const draft = deliveryDrafts.value.find((item) => item.draftKey === draftKey);
  if (!draft) {
    return;
  }

  const currentOrderNo = resolveDeliveryDraftOrderNos(draft)[0] ?? draft.orderNo;
  const relatedPendingOrders = workbench.value.pendingOrders.filter((order) => order.orderNo === currentOrderNo);
  if (relatedPendingOrders.length === 0) {
    return;
  }

  syncActiveDeliveryDraft();
  deliveryDrafts.value = deliveryDrafts.value.map((item) => {
    if (item.draftKey !== draftKey) {
      return item;
    }

    return relatedPendingOrders.reduce<typeof item>((nextDraft, order) => (
      upsertDeliveryDraftOrderLine(nextDraft, {
        orderLineKey: buildDeliveryOrderKey(order.orderNo, order.itemCode),
        batchLotOrderFilter: order.orderNo,
        allocations: [{ batchNo: "", quantity: "" }]
      })
    ), item);
  });
  applyDeliveryDraftToForm(draftKey);
}

function updateDeliveryDraftLabel(draftKey: string, label: string) {
  deliveryDrafts.value = deliveryDrafts.value.map((draft) =>
    draft.draftKey === draftKey
      ? {
          ...draft,
          label: label.trim() || buildDefaultDeliveryDraftLabel(draft.orderNo, draft.draftVersion)
        }
      : draft
  );
}

function completeActiveDeliveryDraft() {
  if (!activeDeliveryDraftKey.value) {
    return false;
  }

  const currentDraft = deliveryDrafts.value.find((draft) => draft.draftKey === activeDeliveryDraftKey.value);
  if (!currentDraft) {
    return false;
  }

  const completedDraft = completeDeliveryDraftOrderLine(currentDraft);
  if (!completedDraft) {
    removeDeliveryDraft(activeDeliveryDraftKey.value);
    return false;
  }

  deliveryDrafts.value = deliveryDrafts.value.map((draft) =>
    draft.draftKey === currentDraft.draftKey ? completedDraft : draft
  );
  applyDeliveryDraftToForm(completedDraft.draftKey);
  return true;
}

function resetActiveDeliveryDraft() {
  if (!activeDeliveryDraftKey.value) {
    return;
  }

  deliveryDrafts.value = deliveryDrafts.value.map((draft) =>
    draft.draftKey === activeDeliveryDraftKey.value
      ? resetDeliveryDraftActiveOrderLine(draft)
      : draft
  );
  applyDeliveryDraftToForm(activeDeliveryDraftKey.value);
}

function allocationMaxFillQty(index: number) {
  const allocation = form.allocations[index];
  const batchNo = allocation?.batchNo?.trim() ?? "";
  const pendingQty = Number(selectedOrder.value?.pendingQty ?? "0");
  if (!batchNo || !Number.isFinite(pendingQty) || pendingQty <= 0) {
    return "0.00";
  }

  const batchLot = findBatchLotOption(batchNo);
  if (!batchLot) {
    return "0.00";
  }

  const quickFill = calculateDeliveryQuickFill({
    availableQty: batchLot.availableQty,
    pendingQty: pendingQty.toFixed(2),
    allocatedQty: allocatedQuantity.value,
    currentAllocationQty: allocation.quantity
  });
  return quickFill.quantity;
}

function applyAvailableQuantity(index: number) {
  const allocation = form.allocations[index];
  const batchNo = allocation?.batchNo?.trim() ?? "";
  const selectedOrderPendingQty = Number(selectedOrder.value?.pendingQty ?? "0");
  if (!batchNo) {
    ElMessage.error("请先选择缸号");
    return;
  }
  if (!Number.isFinite(selectedOrderPendingQty) || selectedOrderPendingQty <= 0) {
    ElMessage.error("请先选择有效的待发订单");
    return;
  }

  const batchLot = findBatchLotOption(batchNo);
  if (!batchLot) {
    ElMessage.error(`未找到缸号 ${batchNo} 的可发信息`);
    return;
  }

  const quickFill = calculateDeliveryQuickFill({
    availableQty: batchLot.availableQty,
    pendingQty: selectedOrderPendingQty.toFixed(2),
    allocatedQty: allocatedQuantity.value,
    currentAllocationQty: allocation.quantity
  });
  if (Number(quickFill.quantity) <= 0) {
    ElMessage.error("当前订单剩余待发数量已分配完");
    return;
  }

  allocation.quantity = quickFill.quantity;
  if (quickFill.hasRemainingPendingQty && index === form.allocations.length - 1) {
    addAllocationRow();
  }
}

function selectPlanningOrder(orderNo: string) {
  selectedPlanningOrderNo.value = orderNo;
  planningError.value = "";
  void router.replace({
    query: {
      ...route.query,
      orderNo
    }
  });
  updateRouteDemandsPageState();
}

async function selectDeliveryOrder(deliveryNo: string) {
  selectedDeliveryNo.value = deliveryNo;
  detailError.value = "";
  void router.push({
    path: "/delivery/delivery-order-detail",
    query: {
      ...route.query,
      deliveryPage: String(deliveryOrdersCurrentPage.value),
      deliverySize: String(deliveryOrdersPageSize.value),
      deliveryNo
    }
  });
  await loadDeliveryOrderDetail(deliveryNo);
}

async function loadDeliveryOrderDetail(deliveryNo: string) {
  if (!deliveryNo) {
    selectedDeliveryDetail.value = null;
    detailError.value = "";
    return;
  }

  detailLoading.value = true;
  detailError.value = "";
  try {
    selectedDeliveryDetail.value = await fetchDeliveryOrderDetail(deliveryNo);
  } catch (error) {
    selectedDeliveryDetail.value = null;
    detailError.value = readError(error);
  } finally {
    detailLoading.value = false;
  }
}

async function loadWorkbench(options: { syncFromRoute?: boolean } = {}) {
  loading.value = true;
  try {
    if (options.syncFromRoute !== false) {
      syncPlanningOrdersPageStateFromRoute();
      syncDemandsPageStateFromRoute();
      syncPendingOrdersPageStateFromRoute();
      syncAvailableBatchLotsPageStateFromRoute();
      syncDeliveryOrdersPageStateFromRoute();
      syncProductionTasksPageStateFromRoute();
    }
    const [workbenchData, planningOrdersPage, pendingOrdersPage, availableBatchLotsPage, deliveryOrdersPage, productionTasksPage] = await Promise.all([
      fetchDeliveryWorkbench(),
      fetchDeliveryPlanningOrdersPage({
        page: planningOrdersCurrentPage.value,
        size: planningOrdersPageSize.value
      }),
      fetchDeliveryPendingOrdersPage({
        page: pendingOrdersCurrentPage.value,
        size: pendingOrdersPageSize.value
      }),
      fetchDeliveryAvailableBatchLotsPage({
        page: availableBatchLotsCurrentPage.value,
        size: availableBatchLotsPageSize.value
      }),
      fetchDeliveryOrdersPage({
        page: deliveryOrdersCurrentPage.value,
        size: deliveryOrdersPageSize.value
      }),
      fetchDeliveryProductionTasksPage({
        page: productionTasksCurrentPage.value,
        size: productionTasksPageSize.value
      })
    ]);
    workbench.value = {
      ...workbenchData,
      planningOrders: planningOrdersPage.items,
      productionTasks: productionTasksPage.items,
      deliveryOrders: deliveryOrdersPage.items
    };
    planningOrders.value = planningOrdersPage.items;
    planningOrdersTotal.value = planningOrdersPage.total;
    pendingOrders.value = pendingOrdersPage.items;
    pendingOrdersTotal.value = pendingOrdersPage.total;
    availableBatchLots.value = availableBatchLotsPage.items;
    availableBatchLotsTotal.value = availableBatchLotsPage.total;
    productionTasks.value = productionTasksPage.items;
    deliveryOrdersTotal.value = deliveryOrdersPage.total;
    productionTasksTotal.value = productionTasksPage.total;
    deliveryDrafts.value = syncDeliveryDraftSnapshots(deliveryDrafts.value, pendingOrders.value);
    pruneDraftOrderLineGroupStates();
    loadState.value = "live";
    syncPlanningOrderSelection();
    if (selectedPlanningOrderNo.value) {
      const demandsPage = await fetchDeliveryDemandsPage({
        orderNo: selectedPlanningOrderNo.value,
        page: demandsCurrentPage.value,
        size: demandsPageSize.value
      });
      pagedDemands.value = demandsPage.items;
      demandsTotal.value = demandsPage.total;
    } else {
      pagedDemands.value = [];
      demandsTotal.value = 0;
    }
    syncPendingOrderSelectionFromRoute();
    await syncDeliveryOrderSelection();
    updateRoutePlanningOrdersPageState();
    updateRouteDemandsPageState();
    updateRoutePendingOrdersPageState();
    updateRouteAvailableBatchLotsPageState();
    updateRouteDeliveryOrderState();
    updateRouteProductionTasksPageState();
  } catch {
    workbench.value = emptyWorkbench;
    planningOrders.value = [];
    planningOrdersTotal.value = 0;
    pagedDemands.value = [];
    demandsTotal.value = 0;
    pendingOrders.value = [];
    pendingOrdersTotal.value = 0;
    availableBatchLots.value = [];
    availableBatchLotsTotal.value = 0;
    loadState.value = "error";
    selectedPlanningOrderNo.value = "";
    selectedDeliveryNo.value = "";
    selectedDeliveryDetail.value = null;
    detailError.value = "";
    deliveryOrdersTotal.value = 0;
    productionTasks.value = [];
    productionTasksTotal.value = 0;
  } finally {
    loading.value = false;
  }
}

function buildPayload(): CreateDeliveryOrderPayload {
  return buildDeliveryOrderSubmission(form, pendingOrders.value, filteredBatchLots.value);
}

async function submitPlanningConfirmation() {
  planningError.value = "";

  const orderNo = selectedPlanningOrder.value?.orderNo ?? "";
  const note = planningNote.value.trim();
  if (!orderNo) {
    const message = "请先选择待理单订单";
    planningError.value = message;
    ElMessage.error(message);
    return;
  }
  if (!note) {
    const message = "请填写理单备注";
    planningError.value = message;
    ElMessage.error(message);
    return;
  }

  planningSubmitting.value = true;
  try {
    await createPlanningConfirmation(orderNo, { note });
    ElMessage.success(`理单已确认：${orderNo}`);
    resetPlanningForm();
    await loadWorkbench();
  } catch (error) {
    const message = readError(error);
    planningError.value = message;
    ElMessage.error(message === "同一批量请求号不能重复提交不同发货内容" ? "当前发货内容与已提交请求不一致，请刷新后重试" : message);
  } finally {
    planningSubmitting.value = false;
  }
}

async function submitDeliveryOrder() {
  submitError.value = "";

  let payload: CreateDeliveryOrderPayload;
  try {
    payload = buildPayload();
  } catch (error) {
    const message = readError(error);
    submitError.value = message;
    ElMessage.error(message === "同一批量请求号不能重复提交不同发货内容" ? "当前发货内容与已提交请求不一致，请刷新后重试" : message);
    return;
  }

  submitting.value = true;
  try {
    const createdOrder = await createDeliveryOrder(payload);
    ElMessage.success("发货单已创建");
    selectedDeliveryNo.value = createdOrder.deliveryNo;
    deliveryOrdersCurrentPage.value = 1;
    const hasAdvancedDraft = completeActiveDeliveryDraft();
    if (!hasAdvancedDraft) {
      resetForm();
    }
    await loadWorkbench();
  } catch (error) {
    const message = readError(error);
    submitError.value = message;
    ElMessage.error(message);
  } finally {
    submitting.value = false;
  }
}

async function submitDeliveryDraftBatch(draftKey: string) {
  submitError.value = "";
  if (activeDeliveryDraftKey.value === draftKey) {
    syncActiveDeliveryDraft();
  }

  type DeliveryDraftBatchSubmitResult = {
    status: "SUCCESS" | "PARTIAL_FAILURE" | "FAILED";
    failureMessages: string[];
  };

  const draft = deliveryDrafts.value.find((item) => item.draftKey === draftKey);
  if (!draft) {
    return null;
  }

  let payloads;
  try {
    payloads = buildDeliveryDraftBatchSubmissions(
      draft,
      workbench.value.pendingOrders,
      workbench.value.availableBatchLots
    );
  } catch (error) {
    const message = readError(error);
    submitError.value = message;
    ElMessage.error(message);
    return {
      status: "FAILED",
      failureMessages: [message]
    } satisfies DeliveryDraftBatchSubmitResult;
  }

  batchSubmitting.value = true;
  try {
    const createdOrders = [];
    for (const payload of payloads) {
      const batchCreatedOrders = await createDeliveryOrdersBatch(payload);
      createdOrders.push(...batchCreatedOrders);
    }
    ElMessage.success(`已批量创建 ${createdOrders.length} 张发货单`);
    const latestCreatedOrder = createdOrders[createdOrders.length - 1];
    selectedDeliveryNo.value = latestCreatedOrder?.deliveryNo ?? "";
    deliveryOrdersCurrentPage.value = 1;
    const wasActiveDraft = activeDeliveryDraftKey.value === draftKey;
    const remainingDraft = retainDeliveryDraftOrderLines(draft, new Set());
    if (!remainingDraft) {
      removeDeliveryDraft(draftKey);
      if (wasActiveDraft && !activeDeliveryDraftKey.value) {
        resetForm();
      }
    } else {
      deliveryDrafts.value = deliveryDrafts.value.map((item) =>
        item.draftKey === draftKey ? remainingDraft : item
      );
      applyDeliveryDraftToForm(draftKey);
    }
    await loadWorkbench();
    return {
      status: "SUCCESS",
      failureMessages: []
    } satisfies DeliveryDraftBatchSubmitResult;
  } catch (error) {
    if (!canFallbackToLineLevelDelivery(error)) {
      const message = readError(error);
      submitError.value = message;
      const nextDraft = deliveryDrafts.value.find((item) => item.draftKey === draftKey);
      if (nextDraft) {
        const activeOrderLine = resolveActiveDeliveryDraftOrderLine(nextDraft);
        deliveryDrafts.value = deliveryDrafts.value.map((item) =>
          item.draftKey === draftKey
            ? {
                ...item,
                orderLineDrafts: item.orderLineDrafts.map((orderLine) =>
                  orderLine.orderLineKey === activeOrderLine?.orderLineKey
                    ? {
                        ...orderLine,
                        batchDrafts: (orderLine.batchDrafts ?? []).map((batchDraft) =>
                          batchDraft.batchDraftKey === activeOrderLine.activeBatchDraftKey
                            ? {
                                ...batchDraft,
                                lastSubmitStatus: "FAILED" as const,
                                lastSubmitMessage: message
                              }
                            : batchDraft
                        )
                      }
                    : orderLine
                )
              }
            : item
        );
      }
      ElMessage.error(message);
      return {
        status: "FAILED",
        failureMessages: [message]
      } satisfies DeliveryDraftBatchSubmitResult;
    }

    const failedOrderLineKeys = new Set<string>();
    const createdOrders = [];
    const failedOrderLineMessages = new Map<string, string>();
    for (const payload of payloads) {
      for (const line of payload.lines) {
        try {
          const createdOrder = await createDeliveryOrder({
            requestNo: buildSingleDeliveryRequestNo({
              orderLineKey: buildDeliveryOrderKey(payload.orderNo, line.itemCode),
              deliveryNo: line.deliveryNo,
              allocations: line.allocations
            }),
            deliveryNo: line.deliveryNo,
            orderNo: payload.orderNo,
            itemCode: line.itemCode,
            allocations: line.allocations
          });
          createdOrders.push(createdOrder);
        } catch (lineError) {
          const orderLineKey = buildDeliveryOrderKey(payload.orderNo, line.itemCode);
          failedOrderLineKeys.add(orderLineKey);
          failedOrderLineMessages.set(orderLineKey, readError(lineError));
        }
      }
    }

    if (createdOrders.length === 0) {
      const message = [...failedOrderLineMessages.values()][0] ?? readError(error);
      submitError.value = message;
      deliveryDrafts.value = deliveryDrafts.value.map((item) => {
        if (item.draftKey !== draftKey) {
          return item;
        }
        return {
          ...item,
          orderLineDrafts: item.orderLineDrafts.map((orderLine) => ({
            ...orderLine,
            batchDrafts: (orderLine.batchDrafts ?? []).map((batchDraft) => ({
              ...batchDraft,
              lastSubmitStatus: "FAILED" as const,
              lastSubmitMessage: failedOrderLineMessages.get(orderLine.orderLineKey) ?? message
            }))
          }))
        };
      });
      ElMessage.error(message);
      return {
        status: "FAILED",
        failureMessages: [...failedOrderLineMessages.values()]
      } satisfies DeliveryDraftBatchSubmitResult;
    }

    const latestCreatedOrder = createdOrders[createdOrders.length - 1];
    selectedDeliveryNo.value = latestCreatedOrder?.deliveryNo ?? "";
    const remainingDraft = retainDeliveryDraftOrderLines(draft, failedOrderLineKeys);
    if (!remainingDraft) {
      removeDeliveryDraft(draftKey);
    } else {
      deliveryDrafts.value = deliveryDrafts.value.map((item) =>
        item.draftKey === draftKey ? remainingDraft : item
      );
      applyDeliveryDraftToForm(draftKey);
    }
    submitError.value = "部分订单行提交失败，请检查剩余草稿后重试";
    ElMessage.warning("部分订单行提交失败，请检查剩余草稿后重试");
    await loadWorkbench();
    return {
      status: "PARTIAL_FAILURE",
      failureMessages: [...failedOrderLineMessages.values()]
    } satisfies DeliveryDraftBatchSubmitResult;
  } finally {
    batchSubmitting.value = false;
  }
}

async function submitCurrentOrderLineBatchDrafts(draftKey: string, orderLineKey: string) {
  submitError.value = "";
  orderLineBatchSubmissionResult.value = null;
  if (activeDeliveryDraftKey.value === draftKey) {
    syncActiveDeliveryDraft();
  }

  const draft = deliveryDrafts.value.find((item) => item.draftKey === draftKey);
  if (!draft) {
    return null;
  }
  const orderLine = draft.orderLineDrafts.find((item) => item.orderLineKey === orderLineKey);
  if (!orderLine) {
    return;
  }

  let plan;
  try {
    plan = buildDeliveryOrderLineBatchSubmissionPlan(
      orderLine,
      workbench.value.pendingOrders,
      workbench.value.availableBatchLots
    );
    if (plan.length === 0) {
      throw new Error("当前订单行没有可提交的发货批次");
    }
  } catch (error) {
    const message = readError(error);
    submitError.value = message;
    ElMessage.error(message);
    return {
      status: "FAILED" as const,
      failureMessages: [message]
    };
  }

  batchSubmitting.value = true;
  try {
    const createdOrders = [];
    const failedBatchDraftKeys = new Set<string>();
    const failedBatchMessages = new Map<string, string>();
    for (const item of plan) {
      try {
        const createdOrder = await createDeliveryOrder(item.payload);
        createdOrders.push(createdOrder);
      } catch (error) {
        failedBatchDraftKeys.add(item.batchDraftKey);
        failedBatchMessages.set(item.batchDraftKey, readError(error));
      }
    }

    if (createdOrders.length === 0) {
      throw new Error("当前订单行批次提交失败，请检查后重试");
    }

    const orderLineLabel = formatDraftOrderLineLabel(orderLineKey);
    if (failedBatchDraftKeys.size > 0) {
      submitError.value = "当前订单行部分批次提交失败，请检查保留批次后重试";
      ElMessage.warning("当前订单行部分批次提交失败，请检查保留批次后重试");
      orderLineBatchSubmissionResult.value = {
        orderLineKey,
        orderLineLabel,
        successCount: createdOrders.length,
        failureCount: failedBatchDraftKeys.size,
        message: "当前订单行部分批次提交失败，请检查保留批次后重试",
        failureMessages: [...failedBatchMessages.values()]
      };
    } else {
      ElMessage.success(`已提交 ${createdOrders.length} 个发货批次`);
      orderLineBatchSubmissionResult.value = {
        orderLineKey,
        orderLineLabel,
        successCount: createdOrders.length,
        failureCount: 0,
        message: `已提交 ${createdOrders.length} 个发货批次`,
        failureMessages: []
      };
    }
    const latestCreatedOrder = createdOrders[createdOrders.length - 1];
    selectedDeliveryNo.value = latestCreatedOrder?.deliveryNo ?? "";
    deliveryOrdersCurrentPage.value = 1;

    const remainingDraft = retainDeliveryDraftAfterOrderLineBatchSubmission(
      draft,
      orderLineKey,
      failedBatchDraftKeys
    );
    if (!remainingDraft) {
      removeDeliveryDraft(draftKey);
    } else {
      const nextDraft = {
        ...remainingDraft,
        orderLineDrafts: remainingDraft.orderLineDrafts.map((currentOrderLine) => ({
          ...currentOrderLine,
          batchDrafts: (currentOrderLine.batchDrafts ?? []).map((batchDraft) => ({
            ...batchDraft,
            lastSubmitStatus: (failedBatchDraftKeys.has(batchDraft.batchDraftKey) ? "FAILED" : null) as "FAILED" | null,
            lastSubmitMessage: failedBatchMessages.get(batchDraft.batchDraftKey) ?? ""
          }))
        }))
      };
      deliveryDrafts.value = deliveryDrafts.value.map((item) =>
        item.draftKey === draftKey ? nextDraft : item
      );
      applyDeliveryDraftToForm(draftKey);
    }
    await loadWorkbench();
    if (failedBatchDraftKeys.size > 0) {
      submitError.value = "当前订单行部分批次提交失败，请检查保留批次后重试";
    } else {
      submitError.value = "";
    }
  } catch (error) {
    const message = readError(error);
    submitError.value = message;
    ElMessage.error(message);
  } finally {
    batchSubmitting.value = false;
  }
}

async function submitVisibleDeliveryDraftsBatch() {
  deliveryDraftBatchSubmissionResult.value = null;
  const preferredDrafts = resolvePreferredDeliveryDraftsForBatch(filteredDeliveryDrafts.value);
  let successDraftCount = 0;
  let failedDraftCount = 0;
  const failureMessages = new Set<string>();
  for (const draft of preferredDrafts) {
    const result = await submitDeliveryDraftBatch(draft.draftKey);
    if (!result) {
      continue;
    }
    if (result.status === "SUCCESS") {
      successDraftCount += 1;
    } else {
      failedDraftCount += 1;
      result.failureMessages.forEach((message) => {
        if (message) {
          failureMessages.add(message);
        }
      });
    }
  }
  deliveryDraftBatchSubmissionResult.value = {
    successDraftCount,
    failedDraftCount,
    message:
      failedDraftCount > 0
        ? "当前批量提交已完成，仍有失败草稿待处理"
        : `已批量提交 ${successDraftCount} 张草稿`,
    failureMessages: [...failureMessages]
  };
}

async function submitDeliveryWorkbookExport() {
  const deliveryNo = selectedDeliveryDetail.value?.deliveryNo ?? "";
  if (!deliveryNo) {
    ElMessage.error("请先选择发货单");
    return;
  }

  exportingDetail.value = true;
  try {
    const workbook = await exportDeliveryOrderWorkbook(deliveryNo);
    downloadWorkbook(workbook.fileName, workbook.blob);
    ElMessage.success(`已导出 ${workbook.fileName}`);
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    exportingDetail.value = false;
  }
}

async function submitDeliveryPrint() {
  const deliveryNo = selectedDeliveryDetail.value?.deliveryNo ?? "";
  if (!deliveryNo) {
    ElMessage.error("请先选择发货单");
    return;
  }

  printingDetail.value = true;
  try {
    const html = await fetchDeliveryOrderPrintHtml(deliveryNo);
    openPrintWindow(html);
    ElMessage.success(`已打开 ${deliveryNo} 打印页`);
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    printingDetail.value = false;
  }
}

function formatDisplayValue(value: string | null) {
  return value && value.length > 0 ? value : "—";
}

function summarizeDraftBatch(
  orderLine: DeliveryDraftOrderLineState,
  batchDraft: DeliveryBatchDraftState
) {
  const pendingOrder = findDeliveryPendingOrderByKey(workbench.value.pendingOrders, orderLine.orderLineKey);
  return summarizeDeliveryBatchDraft({
    pendingQty: pendingOrder?.pendingQty ?? "0.00",
    allocations: batchDraft.allocations
  });
}

function countReadyDraftBatches(orderLine: DeliveryDraftOrderLineState) {
  return (orderLine.batchDrafts ?? []).filter(
    (batchDraft) => summarizeDraftBatch(orderLine, batchDraft).isReady
  ).length;
}

function summarizeDraftPendingMetrics(draft: {
  orderNo: string;
  orderLineKeys: string[];
}) {
  return summarizeDeliveryDraftPendingOrderMetrics(draft, workbench.value.pendingOrders);
}

function summarizeDraftPendingMeta(draft: {
  orderNo: string;
  orderLineKeys: string[];
}) {
  return summarizeDeliveryDraftPendingOrderMeta(draft, workbench.value.pendingOrders);
}

function summarizeDraftProductMeta(draft: {
  orderNo: string;
  orderLineKeys: string[];
}) {
  return summarizeDeliveryDraftProductMeta(draft, workbench.value.pendingOrders);
}

function summarizeDraftAllocationSummary(draft: {
  orderNo: string;
  orderLineKeys: string[];
  orderLineDrafts: DeliveryDraftOrderLineState[];
}) {
  return summarizeDeliveryDraftAllocationSummary(
    draft,
    workbench.value.pendingOrders,
    workbench.value.availableBatchLots
  );
}

function summarizeDraftCoverage(draft: {
  orderNo: string;
  orderLineKeys: string[];
  orderLineDrafts: DeliveryDraftOrderLineState[];
}) {
  return summarizeDeliveryDraftCoverage(draft, workbench.value.pendingOrders);
}

function summarizeDraftOrderLineCoverage(orderLine: DeliveryDraftOrderLineState) {
  return summarizeDeliveryDraftOrderLineCoverage(
    orderLine,
    findDeliveryPendingOrderByKey(workbench.value.pendingOrders, orderLine.orderLineKey)
  );
}

function summarizeDraftOrderLineBatchRatios(orderLine: DeliveryDraftOrderLineState) {
  return summarizeDeliveryDraftOrderLineBatchRatios(
    orderLine,
    findDeliveryPendingOrderByKey(workbench.value.pendingOrders, orderLine.orderLineKey)
  );
}

function summarizeDraftOrderLineBatchRatioHighlights(orderLine: DeliveryDraftOrderLineState) {
  return summarizeDeliveryDraftOrderLineBatchRatioHighlights(
    orderLine,
    findDeliveryPendingOrderByKey(workbench.value.pendingOrders, orderLine.orderLineKey)
  );
}

function buildDraftOrderLineBatchRatioItems(orderLine: DeliveryDraftOrderLineState) {
  return buildDeliveryDraftOrderLineBatchRatioItems(
    orderLine,
    findDeliveryPendingOrderByKey(workbench.value.pendingOrders, orderLine.orderLineKey)
  );
}

function summarizeDraftUnreadyOrderLines(draft: {
  orderLineKeys: string[];
  orderLineDrafts: DeliveryDraftOrderLineState[];
}) {
  return summarizeDeliveryDraftUnreadyOrderLines(draft, workbench.value.pendingOrders);
}

function formatDraftOrderLineLabel(orderLineKey: string) {
  const pendingOrder = findDeliveryPendingOrderByKey(workbench.value.pendingOrders, orderLineKey);
  if (!pendingOrder) {
    return orderLineKey;
  }

  return `${pendingOrder.orderNo} / ${pendingOrder.productName} / ${formatDisplayValue(pendingOrder.colorName)} / 待发 ${pendingOrder.pendingQty}`;
}

function resolveDraftPendingOrder(draft: {
  orderLineKeys: string[];
  activeOrderLineKey: string;
  orderLineDrafts: DeliveryDraftOrderLineState[];
}) {
  return resolveDeliveryDraftPendingOrder(draft, workbench.value.pendingOrders);
}

function hasDraftOrderLineAllocations(orderLine: { allocations: Array<{ batchNo: string; quantity: string }> }) {
  return orderLine.allocations.some(
    (allocation) => allocation.batchNo.trim().length > 0 || allocation.quantity.trim().length > 0
  );
}

function formatDraftOrderLineStatus(orderLine: { allocations: Array<{ batchNo: string; quantity: string }> }) {
  switch (getDeliveryDraftOrderLineStatus(orderLine)) {
    case "COMPLETED":
      return "已完成";
    case "IN_PROGRESS":
      return "分配中";
    case "NOT_STARTED":
    default:
      return "未开始";
  }
}

function countDraftCompletedOrderLines(draft: { orderLineDrafts: Array<{ allocations: Array<{ batchNo: string; quantity: string }> }> }) {
  return draft.orderLineDrafts.filter((orderLine) => hasDraftOrderLineAllocations(orderLine)).length;
}

function countDraftPendingOrderLines(draft: { orderLineDrafts: Array<{ allocations: Array<{ batchNo: string; quantity: string }> }> }) {
  return draft.orderLineDrafts.length - countDraftCompletedOrderLines(draft);
}

function countFailedDraftBatches(
  orderLineDrafts: Array<{ batchDrafts?: Array<{ lastSubmitStatus?: "FAILED" | null }> }>
) {
  return orderLineDrafts.reduce((total, orderLine) => (
    total + (orderLine.batchDrafts ?? []).filter((batchDraft) => batchDraft.lastSubmitStatus === "FAILED").length
  ), 0);
}

function summarizeFailedDraftMessages(
  orderLineDrafts: Array<{ batchDrafts?: Array<{ lastSubmitMessage?: string }> }>
) {
  return [...new Set(orderLineDrafts.flatMap((orderLine) =>
    (orderLine.batchDrafts ?? [])
      .map((batchDraft) => batchDraft.lastSubmitMessage?.trim() ?? "")
      .filter((message) => message.length > 0)
  ))];
}

function summarizeDraftOrderLineStatuses(orderLineDrafts: Array<{ allocations: Array<{ batchNo: string; quantity: string }> }>) {
  return orderLineDrafts.reduce(
    (summary, orderLine) => {
      switch (getDeliveryDraftOrderLineStatus(orderLine)) {
        case "COMPLETED":
          summary.completed += 1;
          break;
        case "IN_PROGRESS":
          summary.inProgress += 1;
          break;
        case "NOT_STARTED":
        default:
          summary.notStarted += 1;
          break;
      }
      return summary;
    },
    {
      notStarted: 0,
      inProgress: 0,
      completed: 0
    }
  );
}

function hasPendingDraftOrderLines<T extends { allocations: Array<{ batchNo: string; quantity: string }> }>(
  orderLineDrafts: T[]
) {
  return orderLineDrafts.some((orderLine) => getDeliveryDraftOrderLineStatus(orderLine) !== "COMPLETED");
}

function hasVisibleDraftOrderLines(
  orderLineDrafts: DeliveryDraftOrderLineState[]
) {
  return filterDraftOrderLines(orderLineDrafts).length > 0;
}

function filterDraftOrderLines(
  orderLineDrafts: DeliveryDraftOrderLineState[]
) {
  let filteredOrderLineDrafts = orderLineDrafts;

  if (draftsOnlyPendingOrderLines.value) {
    filteredOrderLineDrafts = filteredOrderLineDrafts.filter(
      (orderLine) => getDeliveryDraftOrderLineStatus(orderLine) !== "COMPLETED"
    );
  }

  if (draftOrderLineStatusFilter.value === "ALL") {
    return sortDraftOrderLinesByPriority(filteredOrderLineDrafts);
  }

  return sortDraftOrderLinesByPriority(filteredOrderLineDrafts.filter(
    (orderLine) => getDeliveryDraftOrderLineStatus(orderLine) === draftOrderLineStatusFilter.value
  ));
}

function sortDraftOrderLinesByPriority<T extends DeliveryDraftOrderLineState>(orderLineDrafts: T[]) {
  return sortDeliveryDraftOrderLinesByPriority(orderLineDrafts, workbench.value.pendingOrders);
}

function groupDraftOrderLines<T extends DeliveryDraftOrderLineState>(orderLineDrafts: T[]) {
  return groupDeliveryDraftOrderLinesByPriority(orderLineDrafts, workbench.value.pendingOrders);
}

function formatDraftOrderLineGroupTitle(key: string) {
  switch (key) {
    case "UNREADY":
      return "待补齐";
    case "PARTIAL":
      return "部分覆盖";
    case "READY":
      return "已就绪";
    default:
      return key;
  }
}

function formatDraftOrderLineGroupBadge(key: string) {
  switch (key) {
    case "UNREADY":
      return "高优先级";
    case "PARTIAL":
      return "待跟进";
    case "READY":
      return "可提交";
    default:
      return key;
  }
}

function buildDraftOrderLineGroupKey(draftKey: string, groupKey: string) {
  return `${draftKey}::${groupKey}`;
}

function removeDraftOrderLineGroupStates(draftKey: string) {
  collapsedDraftOrderLineGroups.value = Object.fromEntries(
    Object.entries(collapsedDraftOrderLineGroups.value).filter(([key]) => !key.startsWith(`${draftKey}::`))
  );
  persistDraftOrderLineGroupStates();
}

function readPersistedDraftOrderLineGroupStates() {
  try {
    const raw = localStorage.getItem(DELIVERY_DRAFT_GROUP_STATE_STORAGE_KEY);
    if (!raw) {
      return {};
    }
    return JSON.parse(raw) as Record<string, "collapsed" | "expanded">;
  } catch {
    return {};
  }
}

function persistDraftOrderLineGroupStates() {
  localStorage.setItem(
    DELIVERY_DRAFT_GROUP_STATE_STORAGE_KEY,
    JSON.stringify(collapsedDraftOrderLineGroups.value)
  );
}

function pruneDraftOrderLineGroupStates() {
  if (deliveryDrafts.value.length === 0) {
    return;
  }
  const validKeys = new Set(
    deliveryDrafts.value.flatMap((draft) =>
      groupDraftOrderLines(draft.orderLineDrafts).map((group) => buildDraftOrderLineGroupKey(draft.draftKey, group.key))
    )
  );
  collapsedDraftOrderLineGroups.value = Object.fromEntries(
    Object.entries(collapsedDraftOrderLineGroups.value).filter(([key]) => validKeys.has(key))
  );
  persistDraftOrderLineGroupStates();
}

function summarizeDraftOrderLineGroup(orderLineDrafts: DeliveryDraftOrderLineState[]) {
  return summarizeDeliveryDraftOrderLineGroup(orderLineDrafts, workbench.value.pendingOrders);
}

function isDraftOrderLineGroupCollapsed(draftKey: string, groupKey: string) {
  const targetKey = buildDraftOrderLineGroupKey(draftKey, groupKey);
  const explicitState = collapsedDraftOrderLineGroups.value[targetKey];
  if (explicitState === "collapsed") {
    return true;
  }
  if (explicitState === "expanded") {
    return false;
  }
  if (groupKey !== "READY") {
    return false;
  }
  const activeDraft = deliveryDrafts.value.find((draft) => draft.draftKey === draftKey);
  if (!activeDraft) {
    return false;
  }
  const groups = groupDraftOrderLines(activeDraft.orderLineDrafts);
  const hasExceptionGroup = groups.some((group) => group.key === "UNREADY" || group.key === "PARTIAL");
  return hasExceptionGroup;
}

function toggleDraftOrderLineGroup(draftKey: string, groupKey: string) {
  const targetKey = buildDraftOrderLineGroupKey(draftKey, groupKey);
  const isCollapsed = isDraftOrderLineGroupCollapsed(draftKey, groupKey);
  collapsedDraftOrderLineGroups.value = {
    ...collapsedDraftOrderLineGroups.value,
    [targetKey]: isCollapsed ? "expanded" : "collapsed"
  };
  persistDraftOrderLineGroupStates();
}

function resetDeliveryDraftFilters() {
  draftsOnlyCurrentOrder.value = false;
  draftsOnlyPrimary.value = false;
  draftsOnlyPendingOrderLines.value = false;
  draftOrderLineStatusFilter.value = "ALL";
  draftSortMode.value = "DEFAULT";
}

function joinColorInfo(colorName: string | null, colorCode: string | null) {
  const name = colorName?.trim() ?? "";
  const code = colorCode?.trim() ?? "";
  if (!name && !code) {
    return "";
  }
  if (!code) {
    return name;
  }
  if (!name) {
    return code;
  }
  return `${name} / ${code}`;
}

function formatDeliveryLockReason(value: string) {
  switch (value) {
    case "REWORK_IN_PROGRESS":
      return "返工中占用";
    case "PENDING_RECONCILIATION_AFTER_REWORK":
      return "待重对账占用";
    case "NONE":
      return "—";
    default:
      return value;
  }
}

function handleDeliveryOrdersCurrentPageChange(page: number) {
  deliveryOrdersCurrentPage.value = page;
  selectedDeliveryNo.value = "";
  selectedDeliveryDetail.value = null;
  detailError.value = "";
  updateRouteDeliveryOrderState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleProductionTasksCurrentPageChange(page: number) {
  productionTasksCurrentPage.value = page;
  updateRouteProductionTasksPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handlePlanningOrdersCurrentPageChange(page: number) {
  planningOrdersCurrentPage.value = page;
  updateRoutePlanningOrdersPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleDemandsCurrentPageChange(page: number) {
  demandsCurrentPage.value = page;
  updateRouteDemandsPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handlePendingOrdersCurrentPageChange(page: number) {
  pendingOrdersCurrentPage.value = page;
  updateRoutePendingOrdersPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleAvailableBatchLotsCurrentPageChange(page: number) {
  availableBatchLotsCurrentPage.value = page;
  updateRouteAvailableBatchLotsPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleDeliveryOrdersPageSizeChange(size: number) {
  deliveryOrdersPageSize.value = size;
  deliveryOrdersCurrentPage.value = 1;
  selectedDeliveryNo.value = "";
  selectedDeliveryDetail.value = null;
  detailError.value = "";
  updateRouteDeliveryOrderState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleProductionTasksPageSizeChange(size: number) {
  productionTasksPageSize.value = size;
  productionTasksCurrentPage.value = 1;
  updateRouteProductionTasksPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handlePlanningOrdersPageSizeChange(size: number) {
  planningOrdersPageSize.value = size;
  planningOrdersCurrentPage.value = 1;
  updateRoutePlanningOrdersPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleDemandsPageSizeChange(size: number) {
  demandsPageSize.value = size;
  demandsCurrentPage.value = 1;
  updateRouteDemandsPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handlePendingOrdersPageSizeChange(size: number) {
  pendingOrdersPageSize.value = size;
  pendingOrdersCurrentPage.value = 1;
  updateRoutePendingOrdersPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleAvailableBatchLotsPageSizeChange(size: number) {
  availableBatchLotsPageSize.value = size;
  availableBatchLotsCurrentPage.value = 1;
  updateRouteAvailableBatchLotsPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function normalizePositiveInteger(value: unknown, fallback: number) {
  const parsedValue = Number(value);
  return Number.isFinite(parsedValue) && parsedValue > 0 ? Math.floor(parsedValue) : fallback;
}

function canFallbackToLineLevelDelivery(error: unknown) {
  if (typeof error !== "object" || !error || !("response" in error)) {
    return true;
  }

  const response = (error as { response?: { status?: number } }).response;
  const status = response?.status;
  return typeof status === "number" && status >= 500;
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

onMounted(() => {
  collapsedDraftOrderLineGroups.value = readPersistedDraftOrderLineGroupStates();
  void loadWorkbench();
});
</script>

<style scoped>
.delivery-notice {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.delivery-layout {
  display: grid;
  gap: 20px;
  grid-template-columns: minmax(0, 1.65fr) minmax(320px, 1fr);
  align-items: start;
}

.delivery-form {
  display: grid;
  gap: 8px;
}

.delivery-form__field {
  width: 100%;
}

.delivery-form__quantity {
  width: 140px;
}

.delivery-allocation-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.delivery-allocation-head h4 {
  margin: 0;
}

.delivery-allocation-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.delivery-allocation-actions__sort {
  width: 150px;
}

.delivery-allocation-list {
  margin-bottom: 4px;
}

.delivery-draft-summary {
  display: grid;
  gap: 8px;
}

.delivery-draft-summary__grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 8px;
}

.delivery-draft-summary__item {
  display: grid;
  gap: 4px;
  padding: 8px 10px;
  border-radius: 10px;
  background: #f8fafc;
  border: 1px solid var(--el-border-color-light);
}

.delivery-draft-summary__label {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.delivery-draft-summary__value {
  font-weight: 600;
  word-break: break-word;
}

.delivery-draft-order-lines {
  display: grid;
  gap: 8px;
}

.delivery-draft-order-lines__title {
  font-size: 13px;
  font-weight: 600;
}

.delivery-draft-warning {
  margin: 0;
  color: #92400e;
}

.delivery-draft-order-line {
  display: grid;
  gap: 6px;
  padding: 10px 12px;
  border-radius: 10px;
  border: 1px solid var(--el-border-color-light);
  background: #f8fafc;
}

.delivery-draft-order-line.is-active {
  border-color: var(--el-color-primary-light-5);
  background: rgba(59, 130, 246, 0.08);
}

.delivery-draft-batch.is-submit-failed {
  border-color: #fca5a5;
  background: rgba(239, 68, 68, 0.08);
}

.delivery-draft-order-line__summary,
.delivery-draft-order-line__meta {
  display: flex;
  gap: 8px;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
}

.delivery-draft-order-line__summary {
  font-weight: 600;
}

.delivery-draft-order-line__meta {
  color: var(--el-text-color-secondary);
  font-size: 12px;
}

.delivery-draft-order-line-group__badge {
  display: inline-flex;
  align-items: center;
  padding: 2px 8px;
  border-radius: 999px;
  background: rgba(59, 130, 246, 0.12);
  color: #1d4ed8;
  font-size: 12px;
  font-weight: 600;
}

.delivery-draft-ratio-list {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.delivery-draft-ratio-chip {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  min-width: 280px;
  padding: 4px 8px;
  border-radius: 999px;
  background: #ffffff;
  border: 1px solid var(--el-border-color-light);
  color: var(--el-text-color-secondary);
  font-size: 12px;
}

.delivery-draft-ratio-chip__label {
  max-width: 180px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.delivery-draft-ratio-chip__value {
  font-variant-numeric: tabular-nums;
  font-weight: 600;
  min-width: 42px;
  justify-content: flex-end;
  display: inline-flex;
}

.delivery-draft-ratio-chip__state {
  color: inherit;
}

.delivery-draft-ratio-chip__bar {
  width: 48px;
  height: 6px;
  border-radius: 999px;
  background: rgba(148, 163, 184, 0.18);
  overflow: hidden;
  flex-shrink: 0;
}

.delivery-draft-ratio-chip__fill {
  display: block;
  height: 100%;
  border-radius: inherit;
  background: rgba(59, 130, 246, 0.65);
}

.delivery-draft-ratio-chip.is-dominant {
  background: rgba(59, 130, 246, 0.12);
  border-color: rgba(59, 130, 246, 0.35);
  color: #1d4ed8;
}

.delivery-draft-ratio-chip.is-dominant .delivery-draft-ratio-chip__fill {
  background: #2563eb;
}

.delivery-draft-ratio-chip.is-zero {
  background: rgba(148, 163, 184, 0.12);
  border-color: rgba(148, 163, 184, 0.35);
  color: #64748b;
}

.delivery-draft-ratio-chip.is-zero .delivery-draft-ratio-chip__fill {
  background: rgba(148, 163, 184, 0.35);
}

.delivery-allocation-row {
  display: flex;
  gap: 12px;
  align-items: center;
}

.delivery-error {
  margin: 0;
  color: #c2410c;
}

.delivery-detail-sheet {
  display: grid;
  gap: 14px;
}

.delivery-detail-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
}

.delivery-detail-title {
  font-size: 18px;
  font-weight: 600;
}

.delivery-detail-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.delivery-detail-item,
.delivery-detail-card,
.delivery-detail-remark {
  border: 1px solid var(--el-border-color-light);
  border-radius: 12px;
  padding: 12px 14px;
  background: #fff;
}

.delivery-detail-item,
.delivery-detail-card {
  display: grid;
  gap: 6px;
}

.delivery-detail-summary {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 12px;
}

.delivery-detail-item .label,
.delivery-detail-card .label,
.delivery-detail-remark .label {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.delivery-detail-item .value,
.delivery-detail-card .value {
  font-size: 16px;
  font-weight: 600;
  word-break: break-word;
}

.delivery-detail-remark p {
  margin: 8px 0 0;
  line-height: 1.6;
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

.empty-cell {
  text-align: center;
  color: var(--el-text-color-secondary);
}

@media (max-width: 1080px) {
  .delivery-layout {
    grid-template-columns: 1fr;
  }

  .delivery-detail-grid,
  .delivery-detail-summary {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 720px) {
  .delivery-draft-summary__grid {
    grid-template-columns: 1fr;
  }

  .delivery-allocation-row {
    flex-direction: column;
    align-items: stretch;
  }

  .delivery-form__quantity {
    width: 100%;
  }

  .delivery-detail-header,
  .delivery-detail-grid,
  .delivery-detail-summary {
    grid-template-columns: 1fr;
  }

  .delivery-detail-header {
    display: grid;
  }
}
</style>
