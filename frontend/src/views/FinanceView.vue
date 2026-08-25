<template>
  <section class="page-stack balanced-workspace">
    <div v-if="loadNotice" class="finance-notice">
      <span class="pill">{{ loadNotice.label }}</span>
      <span class="muted">{{ loadNotice.message }}</span>
    </div>

    <header class="section-header">
      <div>
        <h2>财务工作台</h2>
        <p class="muted">围绕费用审批、付款、收票、收款、开票、承兑和内账汇总形成一期财务闭环。</p>
      </div>
      <div class="finance-header-actions">
        <el-input v-model="period" class="finance-period" placeholder="统计年度，例如 2026" />
        <el-button :loading="importingPaymentClearances" plain @click="openPaymentClearanceImportDialog">
          导入付款收票历史
        </el-button>
        <el-button :loading="importingInternalPayments" plain @click="openInternalPaymentImportDialog">
          导入付款记录
        </el-button>
        <el-button :loading="importingRawMaterialPurchases" plain @click="openRawMaterialPurchaseImportDialog">
          导入原料采购记录
        </el-button>
        <el-button :loading="importingGreigeFabrics" plain @click="openGreigeFabricImportDialog">
          导入坯布记录
        </el-button>
        <el-button :loading="importingDyeingProcessings" plain @click="openDyeingProcessingImportDialog">
          导入染色加工记录
        </el-button>
        <el-button :loading="importingFinishingProcessings" plain @click="openFinishingProcessingImportDialog">
          导入后整理加工记录
        </el-button>
        <el-button :loading="importingCompositeProcessings" plain @click="openCompositeProcessingImportDialog">
          导入复合加工记录
        </el-button>
        <el-button :loading="importingInternalReceipts" plain @click="openInternalReceiptImportDialog">
          导入收款记录
        </el-button>
        <el-button :loading="importingInternalAcceptances" plain @click="openInternalAcceptanceImportDialog">
          导入承兑台账
        </el-button>
        <el-button :loading="importingInvoiceReceipts" plain @click="openInvoiceReceiptImportDialog">
          导入收票历史
        </el-button>
        <el-button :loading="printingFinanceSummary" plain @click="printFinanceSummary">
          打印财务主台账
        </el-button>
        <el-button :loading="printingInternalAccountSummary" plain @click="printInternalAccountSummary">
          打印内账汇总
        </el-button>
        <el-button :loading="printingPaymentLedger" plain @click="printPaymentLedger">
          打印付款台账
        </el-button>
        <el-button :loading="printingInvoiceReceiptLedger" plain @click="printInvoiceReceiptLedger">
          打印收票台账
        </el-button>
        <el-button :loading="printingReceiptLedger" plain @click="printReceiptLedger">
          打印收款台账
        </el-button>
        <el-button :loading="printingInvoiceLedger" plain @click="printInvoiceLedger">
          打印开票台账
        </el-button>
        <el-button :loading="printingAcceptanceLedger" plain @click="printAcceptanceLedger">
          打印承兑台账
        </el-button>
        <el-button
          v-if="canManageReworkSettlement"
          :loading="printingReworkSettlementLedger"
          plain
          @click="printReworkSettlementLedger"
        >
          打印返工核销台账
        </el-button>
        <el-button :loading="printingCostLedger" plain @click="printCostLedger">打印成本台账</el-button>
        <el-button :loading="exportingWorkbook" plain @click="exportWorkbook">导出财务台账</el-button>
        <el-button
          v-if="canManageReworkSettlement"
          :loading="exportingReworkSettlementWorkbook"
          plain
          @click="exportReworkSettlementWorkbook"
        >
          导出返工核销台账
        </el-button>
        <el-button :loading="exportingPaymentClearance" plain @click="exportPaymentClearance">导出付清清单</el-button>
        <el-button :loading="loading" plain @click="loadWorkbench">刷新工作台</el-button>
      </div>
    </header>
    <input
      ref="paymentClearanceImportInputRef"
      class="hidden-file-input"
      type="file"
      accept=".xls,.xlsx"
      @change="handlePaymentClearanceImportChange"
    />
    <input
      ref="internalPaymentImportInputRef"
      class="hidden-file-input"
      type="file"
      accept=".xls,.xlsx"
      @change="handleInternalPaymentImportChange"
    />
    <input
      ref="rawMaterialPurchaseImportInputRef"
      class="hidden-file-input"
      type="file"
      accept=".xls,.xlsx"
      @change="handleRawMaterialPurchaseImportChange"
    />
    <input
      ref="greigeFabricImportInputRef"
      class="hidden-file-input"
      type="file"
      accept=".xls,.xlsx"
      @change="handleGreigeFabricImportChange"
    />
    <input
      ref="dyeingProcessingImportInputRef"
      class="hidden-file-input"
      type="file"
      accept=".xls,.xlsx"
      @change="handleDyeingProcessingImportChange"
    />
    <input
      ref="finishingProcessingImportInputRef"
      class="hidden-file-input"
      type="file"
      accept=".xls,.xlsx"
      @change="handleFinishingProcessingImportChange"
    />
    <input
      ref="compositeProcessingImportInputRef"
      class="hidden-file-input"
      type="file"
      accept=".xls,.xlsx"
      @change="handleCompositeProcessingImportChange"
    />
    <input
      ref="internalReceiptImportInputRef"
      class="hidden-file-input"
      type="file"
      accept=".xls,.xlsx"
      @change="handleInternalReceiptImportChange"
    />
    <input
      ref="internalAcceptanceImportInputRef"
      class="hidden-file-input"
      type="file"
      accept=".xls,.xlsx"
      @change="handleInternalAcceptanceImportChange"
    />
    <input
      ref="invoiceReceiptImportInputRef"
      class="hidden-file-input"
      type="file"
      accept=".xls,.xlsx"
      @change="handleInvoiceReceiptImportChange"
    />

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
          <h3>财务总览</h3>
          <p class="muted">通过二级菜单分别进入登记单据、台账、利润汇总和返工核销，当前页只保留概要入口。</p>
        </div>
      </header>
      <div class="sales-order-meta">
        <div>登记区：付款 / 收款 / 收票 / 开票 / 承兑 / 返工核销</div>
        <div>汇总区：内账汇总 / 合伙人分成 / 订单利润</div>
        <div>台账区：费用、付款、收款、开票、承兑、返工核销等台账</div>
      </div>
    </section>

    <section class="finance-form-grid">
      <article v-if="showCreatePayment" class="panel">
        <header class="section-header">
          <div>
            <h3>登记付款</h3>
            <p class="muted">围绕费用审批单登记付款，冲减应付余额。</p>
          </div>
        </header>
        <el-form label-position="top" @submit.prevent>
          <el-form-item label="付款单号" required>
            <el-input v-model="paymentForm.paymentNo" placeholder="留空时由系统自动生成，例如 PAY-001" />
          </el-form-item>
          <el-form-item label="供应商" required>
            <el-input v-model="paymentForm.vendorName" placeholder="例如 外协加工厂财务" />
          </el-form-item>
          <el-form-item label="关联费用单号" required>
            <el-select
              v-model="paymentForm.relatedVoucherNo"
              filterable
              allow-create
              default-first-option
              placeholder="请选择或填写费用单号，例如 AP-001"
            >
              <el-option
                v-for="row in selectablePaymentVoucherOptions"
                :key="row.voucherNo"
                :label="`${row.voucherNo} · ${row.vendorName} · 剩余 ${calculateRemainingVoucherAmount(row.voucherNo, row.amount)}`"
                :value="row.voucherNo"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="付款日期" required>
            <el-input v-model="paymentForm.paymentDate" placeholder="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="付款金额" required>
            <el-input v-model="paymentForm.amount" placeholder="例如 100" />
          </el-form-item>
          <p class="muted">剩余可付款金额：{{ paymentFormRemainingAmount }}</p>
          <p v-if="isPaymentAmountExceeded" class="finance-error">付款金额已超过剩余可付款金额</p>
          <el-form-item label="备注" required>
            <el-input v-model="paymentForm.note" type="textarea" :rows="2" placeholder="填写付款说明" />
          </el-form-item>
          <p v-if="paymentError" class="finance-error">{{ paymentError }}</p>
          <el-button type="primary" :loading="submitting.payment" :disabled="isPaymentAmountExceeded" @click="submitPayment">登记付款</el-button>
        </el-form>
      </article>

      <article v-if="showCreateReceipt" class="panel">
        <header class="section-header">
          <div>
            <h3>登记收款</h3>
            <p class="muted">记录客户回款，冲减应收余额。</p>
          </div>
        </header>
        <el-form label-position="top" @submit.prevent>
          <el-form-item label="收款单号" required>
            <el-input v-model="receiptForm.receiptNo" placeholder="留空时由系统自动生成，例如 REC-001" />
          </el-form-item>
          <el-form-item label="客户" required>
            <el-select
              v-model="receiptForm.customerCode"
              filterable
              placeholder="选择客户"
              style="width: 100%"
            >
              <el-option v-for="c in customers" :key="c.code" :label="c.name" :value="c.code" />
            </el-select>
          </el-form-item>
          <el-form-item label="关联发票号" required>
            <el-select
              v-model="receiptForm.relatedInvoiceNo"
              filterable
              allow-create
              default-first-option
              placeholder="请选择或填写发票号，例如 INV-001"
            >
              <el-option
                v-for="row in selectableReceivableInvoiceOptions"
                :key="row.invoiceNo"
                :label="`${row.invoiceNo} · ${row.customerCode} · 剩余 ${calculateRemainingReceivableAmount(row.invoiceNo, row.amount)}`"
                :value="row.invoiceNo"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="收款日期" required>
            <el-input v-model="receiptForm.receiptDate" placeholder="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="收款金额" required>
            <el-input v-model="receiptForm.amount" placeholder="例如 200" />
          </el-form-item>
          <p class="muted">剩余应收金额：{{ receiptFormRemainingAmount }}</p>
          <p v-if="isReceiptAmountExceeded" class="finance-error">收款金额已超过剩余应收金额</p>
          <el-form-item label="备注" required>
            <el-input v-model="receiptForm.note" type="textarea" :rows="2" placeholder="填写收款说明" />
          </el-form-item>
          <p v-if="receiptError" class="finance-error">{{ receiptError }}</p>
          <el-button type="primary" :loading="submitting.receipt" :disabled="isReceiptAmountExceeded" @click="submitReceipt">登记收款</el-button>
        </el-form>
      </article>

      <article v-if="showCreateInvoiceReceipt" class="panel">
        <header class="section-header">
          <div>
            <h3>登记收票</h3>
            <p class="muted">记录供应商发票接收，沉淀应付侧业务台账。</p>
          </div>
        </header>
        <el-form label-position="top" @submit.prevent>
          <el-form-item label="收票单号" required>
            <el-input v-model="invoiceReceiptForm.receiptNo" placeholder="留空时由系统自动生成，例如 IR-001" />
          </el-form-item>
          <el-form-item label="供应商" required>
            <el-input v-model="invoiceReceiptForm.vendorName" placeholder="例如 外协加工厂财务" />
          </el-form-item>
          <el-form-item label="关联费用单号" required>
            <el-select
              v-model="invoiceReceiptForm.relatedVoucherNo"
              filterable
              allow-create
              default-first-option
              placeholder="请选择或填写费用单号，例如 AP-001"
            >
              <el-option
                v-for="row in selectableInvoiceReceiptVoucherOptions"
                :key="row.voucherNo"
                :label="`${row.voucherNo} · ${row.vendorName} · 剩余 ${calculateRemainingInvoiceReceiptAmount(row.voucherNo, row.amount)}`"
                :value="row.voucherNo"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="收票日期" required>
            <el-input v-model="invoiceReceiptForm.receiptDate" placeholder="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="收票金额" required>
            <el-input v-model="invoiceReceiptForm.amount" placeholder="例如 100" />
          </el-form-item>
          <p class="muted">剩余可收票金额：{{ invoiceReceiptFormRemainingAmount }}</p>
          <p v-if="isInvoiceReceiptAmountExceeded" class="finance-error">收票金额已超过剩余可收票金额</p>
          <el-form-item label="备注" required>
            <el-input
              v-model="invoiceReceiptForm.note"
              type="textarea"
              :rows="2"
              placeholder="填写收票说明"
            />
          </el-form-item>
          <p v-if="invoiceReceiptError" class="finance-error">{{ invoiceReceiptError }}</p>
          <el-button
            type="primary"
            :loading="submitting.invoiceReceipt"
            :disabled="isInvoiceReceiptAmountExceeded"
            @click="submitInvoiceReceipt"
          >
            登记收票
          </el-button>
        </el-form>
      </article>

      <article v-if="showCreateInvoice" class="panel">
        <header class="section-header">
          <div>
            <h3>登记开票</h3>
            <p class="muted">记录订单开票，形成财务跟踪台账。</p>
          </div>
        </header>
        <el-form label-position="top" @submit.prevent>
          <el-form-item label="发票号" required>
            <el-input v-model="invoiceForm.invoiceNo" placeholder="留空时由系统自动生成，例如 INV-001" />
          </el-form-item>
          <el-form-item label="销售订单号" required>
            <el-select
              v-model="invoiceForm.salesOrderNo"
              filterable
              allow-create
              default-first-option
              placeholder="请选择或填写销售订单号，例如 SO-001"
            >
              <el-option
                v-for="row in selectableSalesOrderOptions"
                :key="row.orderNo"
                :label="`${row.orderNo} · ${row.customerCode} · 剩余 ${calculateRemainingInvoiceAmount(row.orderNo, row.orderAmount)}`"
                :value="row.orderNo"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="客户" required>
            <el-select
              v-model="invoiceForm.customerCode"
              filterable
              placeholder="选择客户"
              style="width: 100%"
            >
              <el-option v-for="c in customers" :key="c.code" :label="c.name" :value="c.code" />
            </el-select>
          </el-form-item>
          <el-form-item label="开票日期" required>
            <el-input v-model="invoiceForm.invoiceDate" placeholder="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="开票金额" required>
            <el-input v-model="invoiceForm.amount" placeholder="例如 500" />
          </el-form-item>
          <p class="muted">剩余可开票金额：{{ invoiceFormRemainingAmount }}</p>
          <p v-if="isInvoiceAmountExceeded" class="finance-error">开票金额已超过剩余可开票金额</p>
          <el-form-item label="备注" required>
            <el-input v-model="invoiceForm.note" type="textarea" :rows="2" placeholder="填写开票说明" />
          </el-form-item>
          <p v-if="invoiceError" class="finance-error">{{ invoiceError }}</p>
          <el-button type="primary" :loading="submitting.invoice" :disabled="isInvoiceAmountExceeded" @click="submitInvoice">登记开票</el-button>
        </el-form>
      </article>

      <article v-if="showCreateAcceptance" class="panel">
        <header class="section-header">
          <div>
            <h3>登记承兑</h3>
            <p class="muted">记录客户承兑与到期日，冲减当前应收余额。</p>
          </div>
        </header>
        <el-form label-position="top" @submit.prevent>
          <el-form-item label="承兑单号" required>
            <el-input v-model="acceptanceForm.acceptanceNo" placeholder="留空时由系统自动生成，例如 ACC-001" />
          </el-form-item>
          <el-form-item label="客户" required>
            <el-select
              v-model="acceptanceForm.customerCode"
              filterable
              placeholder="选择客户"
              style="width: 100%"
            >
              <el-option v-for="c in customers" :key="c.code" :label="c.name" :value="c.code" />
            </el-select>
          </el-form-item>
          <el-form-item label="关联发票号" required>
            <el-select
              v-model="acceptanceForm.relatedInvoiceNo"
              filterable
              allow-create
              default-first-option
              placeholder="请选择或填写发票号，例如 INV-001"
            >
              <el-option
                v-for="row in selectableReceivableInvoiceOptions"
                :key="row.invoiceNo"
                :label="`${row.invoiceNo} · ${row.customerCode} · 剩余 ${calculateRemainingReceivableAmount(row.invoiceNo, row.amount)}`"
                :value="row.invoiceNo"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="承兑日期" required>
            <el-input v-model="acceptanceForm.acceptanceDate" placeholder="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="到期日" required>
            <el-input v-model="acceptanceForm.dueDate" placeholder="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="承兑金额" required>
            <el-input v-model="acceptanceForm.amount" placeholder="例如 80" />
          </el-form-item>
          <p class="muted">剩余应收金额：{{ acceptanceFormRemainingAmount }}</p>
          <p v-if="isAcceptanceAmountExceeded" class="finance-error">承兑金额已超过剩余应收金额</p>
          <el-form-item label="备注" required>
            <el-input v-model="acceptanceForm.note" type="textarea" :rows="2" placeholder="填写承兑说明" />
          </el-form-item>
          <p v-if="acceptanceError" class="finance-error">{{ acceptanceError }}</p>
          <el-button type="primary" :loading="submitting.acceptance" :disabled="isAcceptanceAmountExceeded" @click="submitAcceptance">登记承兑</el-button>
        </el-form>
      </article>

      <article v-if="canManageReworkSettlement && showCreateReworkSettlement" class="panel">
        <header class="section-header">
          <div>
            <h3>登记返工核销</h3>
            <p class="muted">登记已回厂返工的正式财务核销记录。</p>
          </div>
        </header>
        <el-form label-position="top" @submit.prevent>
          <el-form-item label="核销单号（可选）">
            <el-input v-model="reworkSettlementForm.settlementNo" placeholder="可留空自动生成，例如 RWS-001" />
          </el-form-item>
          <el-form-item label="返工单号" required>
            <el-select
              v-model="reworkSettlementForm.reworkNo"
              filterable
              allow-create
              default-first-option
              placeholder="请选择待核销返工单号"
            >
              <el-option
                v-for="row in pendingReworkCandidates"
                :key="row.reworkNo"
                :label="`${row.reworkNo} · ${row.outsourceFactory} · ${row.processingFee}`"
                :value="row.reworkNo"
              />
            </el-select>
          </el-form-item>
          <div v-if="selectedPendingReworkCandidate" class="muted finance-candidate-summary">
            <span v-if="pendingReworkSourceLabel" class="pill">{{ pendingReworkSourceLabel }}</span>
            <br />
            已选返工：{{ selectedPendingReworkCandidate.reworkNo }} / 任务 {{ selectedPendingReworkCandidate.taskNo }} /
            工序 {{ selectedPendingReworkCandidate.processType }} / 外协厂 {{ selectedPendingReworkCandidate.outsourceFactory }} /
            缸号 {{ selectedPendingReworkCandidate.batchNo }} / 返工数量 {{ selectedPendingReworkCandidate.reworkQty }} /
            待核销加工费 {{ selectedPendingReworkCandidate.processingFee }}
            <br />
            发起时间：{{ selectedPendingReworkCandidate.initiatedAt || "—" }} / 原因：{{ selectedPendingReworkCandidate.note || "—" }}
          </div>
          <div v-if="pendingReworkSourceLabel || pendingReworkFilterSummary.length > 0" class="finance-candidate-summary pending-rework-context">
            <div><strong>当前来源：</strong>{{ pendingReworkSourceLabel || "—" }}</div>
            <div><strong>筛选摘要：</strong>{{ pendingReworkFilterSummary.join(" / ") || "无" }}</div>
            <div><strong>推荐动作：</strong>{{ pendingReworkSuggestedAction }}</div>
            <el-button
              v-if="canReturnToPendingReworkSource"
              text
              type="primary"
              @click="openPendingReworkSourcePage"
            >
              返回来源页
            </el-button>
          </div>
          <div v-if="canManageReworkSettlement" class="finance-header-actions">
            <el-button
              text
              type="primary"
              :disabled="selectedPendingReworkNos.length === 0 || submitting.reworkSettlement"
              @click="submitSelectedPendingReworksBatch"
            >
              批量登记核销
            </el-button>
          </div>
          <div v-if="pendingReworkBatchSettlementResult" class="finance-candidate-summary">
            <div><strong>批量核销结果：</strong>{{ pendingReworkBatchSettlementResult.message }}</div>
            <div><strong>成功条数：</strong>{{ pendingReworkBatchSettlementResult.successCount }}</div>
            <div><strong>失败条数：</strong>{{ pendingReworkBatchSettlementResult.failedCount }}</div>
            <div v-if="pendingReworkBatchFailedItems.length > 0">
              <strong>失败项：</strong>
              {{ pendingReworkBatchFailedItems.map((item) => `${item.reworkNo} (${item.message})`).join(" / ") }}
            </div>
            <el-button
              v-if="pendingReworkBatchFailedItems.length > 0"
              text
              type="primary"
              :disabled="submitting.reworkSettlement"
              @click="retryPendingReworkBatchFailures"
            >
              重试失败项
            </el-button>
          </div>
          <div v-if="pendingReworkReleaseFeedback" class="finance-candidate-summary">
            <div><strong>释放结果：</strong>{{ pendingReworkReleaseFeedback.message }}</div>
            <div v-if="pendingReworkReleaseFeedback.details.length > 0">
              {{ pendingReworkReleaseFeedback.details.join(" / ") }}
            </div>
          </div>
          <el-form-item label="核销日期" required>
            <el-input v-model="reworkSettlementForm.settlementDate" placeholder="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="备注" required>
            <el-input
              v-model="reworkSettlementForm.note"
              type="textarea"
              :rows="2"
              placeholder="填写返工核销说明"
            />
          </el-form-item>
          <p v-if="reworkSettlementError" class="finance-error">{{ reworkSettlementError }}</p>
          <el-button type="primary" :loading="submitting.reworkSettlement" @click="submitReworkSettlement">
            登记返工核销
          </el-button>
        </el-form>
      </article>
    </section>

    <section v-if="showInternalAccountSummary" class="panel">
      <header class="section-header">
        <div>
          <h3>内账汇总</h3>
          <p class="muted">当前年度的收入、成本、费用与净利润。</p>
        </div>
      </header>
      <div class="table-scroll">
        <table class="table-like">
          <thead>
            <tr>
              <th>期间</th>
              <th>收入</th>
              <th>成本</th>
              <th>费用</th>
              <th>净利润</th>
            </tr>
          </thead>
          <tbody>
            <tr>
              <td>{{ workbench.internalAccountSummary.period }}</td>
              <td>{{ workbench.internalAccountSummary.totalRevenue }}</td>
              <td>{{ workbench.internalAccountSummary.totalCost }}</td>
              <td>{{ workbench.internalAccountSummary.totalExpense }}</td>
              <td><span class="pill">{{ workbench.internalAccountSummary.netProfit }}</span></td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <section v-if="showPartnerShares" class="panel">
      <header class="section-header">
        <div>
          <h3>合伙人分成</h3>
          <p class="muted">按当前净利润查看各合伙人应分金额。</p>
        </div>
      </header>
      <div class="table-scroll">
        <table class="table-like">
          <thead>
            <tr>
              <th>合伙人</th>
              <th>分成金额</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in workbench.partnerShares" :key="row.partnerName">
              <td>{{ row.partnerName }}</td>
              <td>{{ row.amount }}</td>
            </tr>
            <tr v-if="workbench.partnerShares.length === 0">
              <td colspan="2" class="empty-cell">当前未配置合伙人分成规则</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <section v-if="showOrderProfitSummary" class="panel">
      <header class="section-header">
        <div>
          <h3>订单利润汇总</h3>
          <p class="muted">按订单聚合收入、成本、费用与净利润，补齐一期内账利润口径。</p>
        </div>
        <el-input
          v-model="orderProfitFilterKeyword"
          class="finance-period"
          placeholder="订单利润筛选：订单号 / 客户"
        />
      </header>
      <div class="table-scroll">
        <table class="table-like">
          <thead>
            <tr>
              <th>订单号</th>
              <th>客户</th>
              <th>收入</th>
              <th>成本</th>
              <th>费用</th>
              <th>已收款</th>
              <th>已承兑</th>
              <th>剩余应收</th>
              <th>净利润</th>
              <th>明细</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="row in filteredOrderProfitRows"
              :key="row.orderNo"
              :class="{ 'is-linked-active': selectedProfitOrderNo === row.orderNo }"
            >
              <td>{{ row.orderNo }}</td>
              <td>{{ row.customerName || row.customerCode }}</td>
              <td>{{ row.revenue }}</td>
              <td>{{ row.cost }}</td>
              <td>{{ row.expense }}</td>
              <td>{{ row.receiptAmount }}</td>
              <td>{{ row.acceptanceAmount }}</td>
              <td>{{ row.outstandingReceivable }}</td>
              <td><span class="pill">{{ row.netProfit }}</span></td>
              <td>
                <el-button text @click="selectOrderProfit(row.orderNo)">查看利润明细</el-button>
              </td>
            </tr>
            <tr v-if="filteredOrderProfitRows.length === 0">
              <td colspan="10" class="empty-cell">当前期间暂无可汇总的订单利润</td>
            </tr>
          </tbody>
        </table>
      </div>
      <el-pagination
        class="list-pagination"
        layout="total, sizes, prev, pager, next"
        :total="expenseVoucherTotal"
        :current-page="expenseVoucherCurrentPage"
        :page-size="expenseVoucherPageSize"
        :page-sizes="[10, 20, 50]"
        @current-change="handleExpenseVoucherCurrentPageChange"
        @size-change="handleExpenseVoucherPageSizeChange"
      />
    </section>

    <section v-if="showOrderProfitDetail" class="panel">
      <header class="section-header">
        <div>
          <h3>单笔利润明细</h3>
          <p class="muted">
            {{ selectedOrderProfitDetail ? `当前查看 ${selectedOrderProfitDetail.orderNo} 的收入、成本、费用拆分。` : "选择一条订单利润汇总后查看单笔利润明细。" }}
          </p>
        </div>
        <div v-if="selectedOrderProfitDetail" class="finance-header-actions">
          <el-button plain @click="printSelectedOrderProfitDetail">打印明细</el-button>
          <el-button plain @click="exportSelectedOrderProfitDetail">导出明细</el-button>
        </div>
      </header>
      <div v-if="selectedOrderProfitDetail" class="table-scroll">
        <table class="table-like">
          <thead>
            <tr>
              <th>项目</th>
              <th>说明</th>
              <th>金额</th>
            </tr>
          </thead>
          <tbody>
            <tr>
              <td>收入</td>
              <td>订单开票金额汇总</td>
              <td>{{ selectedOrderProfitDetail.revenue }}</td>
            </tr>
            <tr>
              <td>成本</td>
              <td>原料 / 坯布 / 染色 / 后整理 / 复合加工合计</td>
              <td>{{ selectedOrderProfitDetail.cost }}</td>
            </tr>
            <tr>
              <td>费用</td>
              <td>{{ selectedOrderProfitDetail.expenseSummary }}</td>
              <td>{{ selectedOrderProfitDetail.expense }}</td>
            </tr>
            <tr>
              <td>净利润</td>
              <td>收入 - 成本 - 费用</td>
              <td><span class="pill">{{ selectedOrderProfitDetail.netProfit }}</span></td>
            </tr>
            <tr>
              <td>回款进度</td>
              <td>已收款 / 已承兑 / 剩余应收</td>
              <td>
                {{ selectedOrderProfitDetail.receiptAmount }} /
                {{ selectedOrderProfitDetail.acceptanceAmount }} /
                {{ selectedOrderProfitDetail.outstandingReceivable }}
              </td>
            </tr>
            <tr>
              <td>成本拆分</td>
              <td colspan="2">
                原料 {{ selectedOrderProfitDetail.rawMaterialCost }} /
                坯布 {{ selectedOrderProfitDetail.greigeFabricCost }} /
                染色 {{ selectedOrderProfitDetail.dyeingCost }} /
                后整理 {{ selectedOrderProfitDetail.finishingCost }} /
                复合 {{ selectedOrderProfitDetail.compositeCost }}
              </td>
            </tr>
            <tr>
              <td>费用明细</td>
              <td colspan="2">{{ selectedOrderProfitDetail.expenseVendors }}</td>
            </tr>
          </tbody>
        </table>
      </div>
      <p v-else class="muted">当前还未选中订单利润汇总。</p>
    </section>

    <section v-if="showPendingReworkCandidates" ref="pendingReworkSectionRef" class="panel">
      <header class="section-header">
        <div>
          <h3>待核销返工候选</h3>
          <p class="muted">展示已回厂、未核销的返工记录，方便财务选择并登记核销。</p>
        </div>
      </header>
      <el-input
        v-model="pendingReworkFilterKeyword"
        placeholder="候选筛选：返工单号 / 缸号 / 外协厂"
      />
      <div class="finance-header-actions">
        <el-select v-model="pendingReworkProcessFilter" size="small" placeholder="工序筛选">
          <el-option label="全部工序" value="ALL" />
          <el-option
            v-for="processType in pendingReworkProcessOptions"
            :key="processType"
            :label="processType"
            :value="processType"
          />
        </el-select>
        <el-select v-model="pendingReworkFactoryFilter" size="small" placeholder="外协厂筛选">
          <el-option label="全部外协厂" value="ALL" />
          <el-option
            v-for="factory in pendingReworkFactoryOptions"
            :key="factory"
            :label="factory"
            :value="factory"
          />
        </el-select>
        <el-input
          v-model="pendingReworkProcessingFeeMin"
          placeholder="最小加工费"
          class="finance-period"
        />
        <el-input
          v-model="pendingReworkProcessingFeeMax"
          placeholder="最大加工费"
          class="finance-period"
        />
        <el-input
          v-model="pendingReworkInitiatedDateStart"
          placeholder="最早发起日期"
          class="finance-period"
        />
        <el-input
          v-model="pendingReworkInitiatedDateEnd"
          placeholder="最晚发起日期"
          class="finance-period"
        />
        <span class="muted">候选条数：{{ pendingReworkCandidateSummary.count }}</span>
        <span class="muted">候选加工费合计：{{ pendingReworkCandidateSummary.totalProcessingFee }}</span>
      </div>
      <div class="table-scroll">
        <table class="table-like">
          <thead>
            <tr>
              <th>选择</th>
              <th>返工单号</th>
              <th>任务号</th>
              <th>工序</th>
              <th>外协厂</th>
              <th>缸号</th>
              <th>返工数量</th>
              <th>待核销加工费</th>
              <th>发起时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="row in filteredPendingReworkCandidates"
              :key="row.reworkNo"
              :class="{ 'is-focused': isPendingReworkCandidateFocused(row) }"
            >
              <td>
                <input
                  type="checkbox"
                  :checked="selectedPendingReworkNos.includes(row.reworkNo)"
                  @change="togglePendingReworkSelection(row.reworkNo, ($event.target as HTMLInputElement).checked)"
                />
              </td>
              <td>{{ row.reworkNo }}</td>
              <td>{{ row.taskNo }}</td>
              <td>{{ row.processType }}</td>
              <td>{{ row.outsourceFactory }}</td>
              <td>{{ row.batchNo }}</td>
              <td>{{ row.reworkQty }}</td>
              <td>{{ row.processingFee }}</td>
              <td>{{ row.initiatedAt }}</td>
              <td>
                <el-button text type="primary" @click="applyPendingReworkCandidate(row)">带入核销表单</el-button>
              </td>
            </tr>
            <tr v-if="filteredPendingReworkCandidates.length === 0">
              <td colspan="10" class="empty-cell">当前期间暂无待核销返工候选</td>
            </tr>
          </tbody>
        </table>
      </div>
      <el-pagination
        class="list-pagination"
        layout="total, sizes, prev, pager, next"
        :total="pendingReworkCandidatesTotal"
        :current-page="pendingReworkCandidatesCurrentPage"
        :page-size="pendingReworkCandidatesPageSize"
        :page-sizes="[10, 20, 50]"
        @current-change="handlePendingReworkCandidatesCurrentPageChange"
        @size-change="handlePendingReworkCandidatesPageSizeChange"
      />
    </section>

    <section v-if="showExpenseVouchers" class="panel">
      <header class="section-header">
        <div>
          <h3>费用审批单</h3>
          <p class="muted">展示当前期间已审批的费用单。</p>
        </div>
        <el-select
          v-model="expenseVoucherSettlementFilter"
          size="small"
          placeholder="费用单状态筛选"
        >
          <el-option label="全部" value="ALL" />
          <el-option label="仅未付清" value="OPEN" />
          <el-option label="仅已付清" value="SETTLED" />
        </el-select>
      </header>
      <div class="table-scroll">
        <table class="table-like">
          <thead>
            <tr>
              <th>费用单号</th>
              <th>任务号</th>
              <th>类别</th>
              <th>供应商</th>
              <th>日期</th>
              <th>金额</th>
              <th>累计已付款</th>
              <th>累计已收票</th>
              <th>剩余可付款</th>
              <th>付款状态</th>
              <th>备注</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in filteredExpenseVoucherRows" :key="row.voucherNo" :class="{ 'is-linked-active': selectedExpenseVoucherNo === row.voucherNo }">
              <td>{{ row.voucherNo }}</td>
              <td>{{ row.taskNo }}</td>
              <td>{{ row.category }}</td>
              <td>{{ row.vendorName }}</td>
              <td>{{ row.accountingDate }}</td>
              <td>{{ row.amount }}</td>
              <td>{{ calculatePaidAmountByVoucher(row.voucherNo) }}</td>
              <td>{{ calculateInvoiceReceiptAmountByVoucher(row.voucherNo) }}</td>
              <td>{{ calculateRemainingVoucherAmount(row.voucherNo, row.amount) }}</td>
              <td><span class="pill">{{ resolveExpenseVoucherPaymentStatus(row.voucherNo, row.amount) }}</span></td>
              <td>
                <el-button text @click="selectExpenseVoucher(row.voucherNo)">查看付款收票</el-button>
              </td>
              <td>{{ row.note }}</td>
            </tr>
            <tr v-if="filteredExpenseVoucherRows.length === 0">
              <td colspan="12" class="empty-cell">当前筛选下暂无费用审批单</td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <section class="finance-ledger-grid">
      <article v-if="showPayments" class="panel">
        <header class="section-header">
          <div>
            <h3>付款台账</h3>
            <p class="muted">查看已登记付款记录。</p>
          </div>
        </header>
        <div class="table-scroll">
          <table class="table-like">
            <thead>
              <tr>
                <th>付款单号</th>
                <th>供应商</th>
                <th>关联费用单</th>
                <th>日期</th>
                <th>金额</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="row in workbench.payments" :key="row.paymentNo">
                <td>{{ row.paymentNo }}</td>
                <td>{{ row.vendorName }}</td>
                <td>{{ row.relatedVoucherNo }}</td>
                <td>{{ row.paymentDate }}</td>
                <td>{{ row.amount }}</td>
              </tr>
              <tr v-if="workbench.payments.length === 0">
                <td colspan="5" class="empty-cell">当前期间暂无付款记录</td>
              </tr>
            </tbody>
          </table>
        </div>
        <el-pagination
          class="list-pagination"
          layout="total, sizes, prev, pager, next"
          :total="paymentsTotal"
          :current-page="paymentsCurrentPage"
          :page-size="paymentsPageSize"
          :page-sizes="[10, 20, 50]"
          @current-change="handlePaymentsCurrentPageChange"
          @size-change="handlePaymentsPageSizeChange"
        />
      </article>

      <article v-if="showRawMaterialPurchases" class="panel">
        <header class="section-header">
          <div>
            <h3>原料采购台账</h3>
            <p class="muted">查看已导入的原料采购记录。</p>
          </div>
        </header>
        <div class="table-scroll">
          <table class="table-like">
            <thead>
              <tr>
                <th>采购单号</th>
                <th>日期</th>
                <th>供应商</th>
                <th>规格</th>
                <th>件数</th>
                <th>重量</th>
                <th>单价</th>
                <th>金额</th>
                <th>订单号</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="row in workbench.rawMaterialPurchases" :key="row.purchaseNo">
                <td>{{ row.purchaseNo }}</td>
                <td>{{ row.purchaseDate }}</td>
                <td>{{ row.supplierName }}</td>
                <td>{{ row.specification }}</td>
                <td>{{ row.quantityPieces }}</td>
                <td>{{ row.weightKg }}</td>
                <td>{{ row.unitPrice }}</td>
                <td>{{ row.amount }}</td>
                <td>{{ row.orderNo }}</td>
              </tr>
              <tr v-if="workbench.rawMaterialPurchases.length === 0">
                <td colspan="9" class="empty-cell">当前期间暂无原料采购记录</td>
              </tr>
            </tbody>
          </table>
        </div>
        <el-pagination
          class="list-pagination"
          layout="total, sizes, prev, pager, next"
          :total="rawMaterialPurchasesTotal"
          :current-page="rawMaterialPurchasesCurrentPage"
          :page-size="rawMaterialPurchasesPageSize"
          :page-sizes="[10, 20, 50]"
          @current-change="handleRawMaterialPurchasesCurrentPageChange"
          @size-change="handleRawMaterialPurchasesPageSizeChange"
        />
      </article>

      <article v-if="showGreigeFabrics" class="panel">
        <header class="section-header">
          <div>
            <h3>坯布台账</h3>
            <p class="muted">查看已导入的坯布记录。</p>
          </div>
        </header>
        <div class="table-scroll">
          <table class="table-like">
            <thead>
              <tr>
                <th>记录单号</th>
                <th>日期</th>
                <th>单位名称</th>
                <th>布种规格</th>
                <th>件/箱</th>
                <th>重量</th>
                <th>单价</th>
                <th>金额</th>
                <th>订单号</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="row in workbench.greigeFabrics" :key="row.recordNo">
                <td>{{ row.recordNo }}</td>
                <td>{{ row.recordDate }}</td>
                <td>{{ row.vendorName }}</td>
                <td>{{ row.specification }}</td>
                <td>{{ row.packageCount }}</td>
                <td>{{ row.weightKg }}</td>
                <td>{{ row.unitPrice }}</td>
                <td>{{ row.amount }}</td>
                <td>{{ row.orderNo }}</td>
              </tr>
              <tr v-if="workbench.greigeFabrics.length === 0">
                <td colspan="9" class="empty-cell">当前期间暂无坯布记录</td>
              </tr>
            </tbody>
          </table>
        </div>
        <el-pagination
          class="list-pagination"
          layout="total, sizes, prev, pager, next"
          :total="greigeFabricsTotal"
          :current-page="greigeFabricsCurrentPage"
          :page-size="greigeFabricsPageSize"
          :page-sizes="[10, 20, 50]"
          @current-change="handleGreigeFabricsCurrentPageChange"
          @size-change="handleGreigeFabricsPageSizeChange"
        />
      </article>

      <article v-if="showDyeingProcessings" class="panel">
        <header class="section-header">
          <div>
            <h3>染色加工台账</h3>
            <p class="muted">查看已导入的染色加工记录。</p>
          </div>
        </header>
        <div class="table-scroll">
          <table class="table-like">
            <thead>
              <tr>
                <th>记录单号</th>
                <th>日期</th>
                <th>染厂名称</th>
                <th>布种</th>
                <th>颜色+款号</th>
                <th>件数</th>
                <th>重量</th>
                <th>单价</th>
                <th>金额</th>
                <th>订单号</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="row in workbench.dyeingProcessings" :key="row.recordNo">
                <td>{{ row.recordNo }}</td>
                <td>{{ row.recordDate }}</td>
                <td>{{ row.vendorName }}</td>
                <td>{{ row.fabricName }}</td>
                <td>{{ row.colorWithStyleNo }}</td>
                <td>{{ row.packageCount }}</td>
                <td>{{ row.weightKg }}</td>
                <td>{{ row.unitPrice }}</td>
                <td>{{ row.amount }}</td>
                <td>{{ row.orderNo }}</td>
              </tr>
              <tr v-if="workbench.dyeingProcessings.length === 0">
                <td colspan="10" class="empty-cell">当前期间暂无染色加工记录</td>
              </tr>
            </tbody>
          </table>
        </div>
        <el-pagination
          class="list-pagination"
          layout="total, sizes, prev, pager, next"
          :total="dyeingProcessingsTotal"
          :current-page="dyeingProcessingsCurrentPage"
          :page-size="dyeingProcessingsPageSize"
          :page-sizes="[10, 20, 50]"
          @current-change="handleDyeingProcessingsCurrentPageChange"
          @size-change="handleDyeingProcessingsPageSizeChange"
        />
      </article>

      <article v-if="showReceipts" class="panel">
        <header class="section-header">
          <div>
            <h3>收款台账</h3>
            <p class="muted">查看已登记收款记录。</p>
          </div>
          <el-select
            v-model="receiptSettlementFilter"
            size="small"
            placeholder="收款状态筛选"
          >
            <el-option label="全部" value="ALL" />
            <el-option label="仅未结清" value="OPEN" />
            <el-option label="仅已结清" value="SETTLED" />
          </el-select>
        </header>
        <div class="table-scroll">
          <table class="table-like">
            <thead>
              <tr>
                <th>收款单号</th>
                <th>客户编码</th>
                <th>关联发票</th>
                <th>日期</th>
                <th>金额</th>
                <th>收款后剩余应收</th>
                <th>收款结清状态</th>
                <th>联动</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="row in filteredReceiptRows" :key="row.receiptNo">
                <td>{{ row.receiptNo }}</td>
                <td>{{ row.customerName || row.customerCode }}</td>
                <td>{{ row.relatedInvoiceNo }}</td>
                <td>{{ row.receiptDate }}</td>
                <td>{{ row.amount }}</td>
                <td>{{ calculateRemainingReceivableAmount(row.relatedInvoiceNo, workbench.invoices.find((candidate) => candidate.invoiceNo === row.relatedInvoiceNo)?.amount ?? row.amount) }}</td>
                <td><span class="pill">{{ resolveReceiptReceivableStatus(row.relatedInvoiceNo, workbench.invoices.find((candidate) => candidate.invoiceNo === row.relatedInvoiceNo)?.amount ?? row.amount) }}</span></td>
                <td><el-button text @click="selectInvoiceLink(row.relatedInvoiceNo)">查看关联发票</el-button></td>
              </tr>
              <tr v-if="filteredReceiptRows.length === 0">
                <td colspan="8" class="empty-cell">当前筛选下暂无收款记录</td>
              </tr>
            </tbody>
          </table>
        </div>
      </article>

      <article v-if="showFinishingProcessings" class="panel">
        <header class="section-header">
          <div>
            <h3>后整理加工台账</h3>
            <p class="muted">查看已导入的后整理加工记录。</p>
          </div>
        </header>
        <div class="table-scroll">
          <table class="table-like">
            <thead>
              <tr>
                <th>日期</th>
                <th>加工厂</th>
                <th>布种规格</th>
                <th>颜色/成分</th>
                <th>件数</th>
                <th>重量</th>
                <th>加工单价</th>
                <th>加工费</th>
                <th>订单号</th>
                <th>备注</th>
              </tr>
            </thead>
            <tbody>
              <tr
                v-for="row in workbench.finishingProcessings"
                :key="[
                  row.recordDate,
                  row.vendorName,
                  row.specification,
                  row.orderNo
                ].join('-')"
              >
                <td>{{ row.recordDate }}</td>
                <td>{{ row.vendorName }}</td>
                <td>{{ row.specification }}</td>
                <td>{{ row.colorComposition }}</td>
                <td>{{ row.quantityPieces }}</td>
                <td>{{ row.weightKg }}</td>
                <td>{{ row.unitPrice }}</td>
                <td>{{ row.amount }}</td>
                <td>{{ row.orderNo }}</td>
                <td>{{ row.note }}</td>
              </tr>
              <tr v-if="workbench.finishingProcessings.length === 0">
                <td colspan="10" class="empty-cell">当前期间暂无后整理加工记录</td>
              </tr>
            </tbody>
          </table>
        </div>
        <el-pagination
          class="list-pagination"
          layout="total, sizes, prev, pager, next"
          :total="finishingProcessingsTotal"
          :current-page="finishingProcessingsCurrentPage"
          :page-size="finishingProcessingsPageSize"
          :page-sizes="[10, 20, 50]"
          @current-change="handleFinishingProcessingsCurrentPageChange"
          @size-change="handleFinishingProcessingsPageSizeChange"
        />
      </article>

      <article v-if="showCompositeProcessings" class="panel">
        <header class="section-header">
          <div>
            <h3>复合加工台账</h3>
            <p class="muted">查看已导入的复合加工记录。</p>
          </div>
        </header>
        <div class="table-scroll">
          <table class="table-like">
            <thead>
              <tr>
                <th>日期</th>
                <th>复合厂名称</th>
                <th>面料规格</th>
                <th>复合方式</th>
                <th>数量</th>
                <th>单位</th>
                <th>单价</th>
                <th>加工费</th>
                <th>订单号</th>
                <th>备注</th>
              </tr>
            </thead>
            <tbody>
              <tr
                v-for="row in workbench.compositeProcessings"
                :key="[
                  row.recordDate,
                  row.vendorName,
                  row.specification,
                  row.orderNo
                ].join('-')"
              >
                <td>{{ row.recordDate }}</td>
                <td>{{ row.vendorName }}</td>
                <td>{{ row.specification }}</td>
                <td>{{ row.compositeMethod }}</td>
                <td>{{ row.quantity }}</td>
                <td>{{ row.unit }}</td>
                <td>{{ row.unitPrice }}</td>
                <td>{{ row.amount }}</td>
                <td>{{ row.orderNo }}</td>
                <td>{{ row.note }}</td>
              </tr>
              <tr v-if="workbench.compositeProcessings.length === 0">
                <td colspan="10" class="empty-cell">当前期间暂无复合加工记录</td>
              </tr>
            </tbody>
          </table>
        </div>
        <el-pagination
          class="list-pagination"
          layout="total, sizes, prev, pager, next"
          :total="compositeProcessingsTotal"
          :current-page="compositeProcessingsCurrentPage"
          :page-size="compositeProcessingsPageSize"
          :page-sizes="[10, 20, 50]"
          @current-change="handleCompositeProcessingsCurrentPageChange"
          @size-change="handleCompositeProcessingsPageSizeChange"
        />
      </article>

      <article v-if="showInvoiceReceipts" class="panel">
        <header class="section-header">
          <div>
            <h3>收票台账</h3>
            <p class="muted">查看已登记收票记录。</p>
          </div>
          <el-select
            v-model="invoiceReceiptSettlementFilter"
            size="small"
            placeholder="收票状态筛选"
          >
            <el-option label="全部" value="ALL" />
            <el-option label="仅未收齐" value="OPEN" />
            <el-option label="仅已收齐" value="SETTLED" />
          </el-select>
        </header>
        <div class="table-scroll">
          <table class="table-like">
            <thead>
              <tr>
                <th>收票单号</th>
                <th>供应商</th>
                <th>关联费用单</th>
                <th>日期</th>
                <th>金额</th>
                <th>剩余可收票</th>
                <th>收票状态</th>
                <th>联动</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="row in filteredInvoiceReceiptRows" :key="row.receiptNo">
                <td>{{ row.receiptNo }}</td>
                <td>{{ row.vendorName }}</td>
                <td>{{ row.relatedVoucherNo }}</td>
                <td>{{ row.receiptDate }}</td>
                <td>{{ row.amount }}</td>
                <td>{{ calculateRemainingInvoiceReceiptAmount(row.relatedVoucherNo, workbench.expenseVouchers.find((candidate) => candidate.voucherNo === row.relatedVoucherNo)?.amount ?? row.amount) }}</td>
                <td><span class="pill">{{ resolveInvoiceReceiptStatus(row.relatedVoucherNo, workbench.expenseVouchers.find((candidate) => candidate.voucherNo === row.relatedVoucherNo)?.amount ?? row.amount) }}</span></td>
                <td><el-button text @click="selectExpenseVoucher(row.relatedVoucherNo)">查看关联费用单</el-button></td>
              </tr>
              <tr v-if="filteredInvoiceReceiptRows.length === 0">
                <td colspan="8" class="empty-cell">当前筛选下暂无收票记录</td>
              </tr>
            </tbody>
          </table>
        </div>
        <el-pagination
          class="list-pagination"
          layout="total, sizes, prev, pager, next"
          :total="invoiceReceiptsTotal"
          :current-page="invoiceReceiptsCurrentPage"
          :page-size="invoiceReceiptsPageSize"
          :page-sizes="[10, 20, 50]"
          @current-change="handleInvoiceReceiptsCurrentPageChange"
          @size-change="handleInvoiceReceiptsPageSizeChange"
        />
      </article>

      <article v-if="showInvoices" class="panel">
        <header class="section-header">
          <div>
            <h3>开票台账</h3>
            <p class="muted">查看已登记开票记录。</p>
          </div>
          <el-select
            v-model="invoiceSettlementFilter"
            size="small"
            placeholder="开票状态筛选"
          >
            <el-option label="全部" value="ALL" />
            <el-option label="仅未结清" value="OPEN" />
            <el-option label="仅已结清" value="SETTLED" />
          </el-select>
        </header>
        <div class="table-scroll">
          <table class="table-like">
            <thead>
              <tr>
                <th>发票号</th>
                <th>订单号</th>
                <th>客户编码</th>
                <th>日期</th>
                <th>金额</th>
                <th>累计已收款</th>
                <th>累计已承兑</th>
                <th>剩余应收</th>
                <th>回款状态</th>
                <th>联动</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="row in filteredInvoiceRows" :key="row.invoiceNo" :class="{ 'is-linked-active': selectedInvoiceNo === row.invoiceNo }">
                <td>{{ row.invoiceNo }}</td>
                <td>{{ row.salesOrderNo }}</td>
                <td>{{ row.customerName || row.customerCode }}</td>
                <td>{{ row.invoiceDate }}</td>
                <td>{{ row.amount }}</td>
                <td>{{ calculateReceiptAmountByInvoice(row.invoiceNo) }}</td>
                <td>{{ calculateAcceptanceAmountByInvoice(row.invoiceNo) }}</td>
                <td>{{ calculateRemainingReceivableAmount(row.invoiceNo, row.amount) }}</td>
                <td><span class="pill">{{ resolveInvoiceReceivableStatus(row.invoiceNo, row.amount) }}</span></td>
                <td>
                  <el-button text @click="selectInvoiceLink(row.invoiceNo); selectedProfitOrderNo = row.salesOrderNo">查看收款承兑</el-button>
                  <el-button text @click="selectOrderProfit(row.salesOrderNo); selectedInvoiceNo = row.invoiceNo; selectedExpenseVoucherNo = ''">查看订单利润</el-button>
                </td>
              </tr>
              <tr v-if="filteredInvoiceRows.length === 0">
                <td colspan="10" class="empty-cell">当前筛选下暂无开票记录</td>
              </tr>
            </tbody>
          </table>
        </div>
        <el-pagination
          class="list-pagination"
          layout="total, sizes, prev, pager, next"
          :total="invoicesTotal"
          :current-page="invoicesCurrentPage"
          :page-size="invoicesPageSize"
          :page-sizes="[10, 20, 50]"
          @current-change="handleInvoicesCurrentPageChange"
          @size-change="handleInvoicesPageSizeChange"
        />
      </article>

      <article v-if="showAcceptances" class="panel">
        <header class="section-header">
          <div>
            <h3>承兑台账</h3>
            <p class="muted">查看已登记承兑与到期日。</p>
          </div>
          <el-select
            v-model="acceptanceSettlementFilter"
            size="small"
            placeholder="承兑状态筛选"
          >
            <el-option label="全部" value="ALL" />
            <el-option label="仅未结清" value="OPEN" />
            <el-option label="仅已结清" value="SETTLED" />
          </el-select>
        </header>
        <div class="table-scroll">
          <table class="table-like">
            <thead>
              <tr>
                <th>承兑单号</th>
                <th>客户编码</th>
                <th>关联发票</th>
                <th>承兑日期</th>
                <th>到期日</th>
                <th>金额</th>
                <th>承兑后剩余应收</th>
                <th>承兑结清状态</th>
                <th>联动</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="row in filteredAcceptanceRows" :key="row.acceptanceNo">
                <td>{{ row.acceptanceNo }}</td>
                <td>{{ row.customerName || row.customerCode }}</td>
                <td>{{ row.relatedInvoiceNo }}</td>
                <td>{{ row.acceptanceDate }}</td>
                <td>{{ row.dueDate }}</td>
                <td>{{ row.amount }}</td>
                <td>{{ calculateRemainingReceivableAmount(row.relatedInvoiceNo, workbench.invoices.find((candidate) => candidate.invoiceNo === row.relatedInvoiceNo)?.amount ?? row.amount) }}</td>
                <td><span class="pill">{{ resolveAcceptanceReceivableStatus(row.relatedInvoiceNo, workbench.invoices.find((candidate) => candidate.invoiceNo === row.relatedInvoiceNo)?.amount ?? row.amount) }}</span></td>
                <td><el-button text @click="selectInvoiceLink(row.relatedInvoiceNo)">查看关联发票</el-button></td>
              </tr>
              <tr v-if="filteredAcceptanceRows.length === 0">
                <td colspan="9" class="empty-cell">当前筛选下暂无承兑记录</td>
              </tr>
            </tbody>
          </table>
        </div>
        <el-pagination
          class="list-pagination"
          layout="total, sizes, prev, pager, next"
          :total="acceptancesTotal"
          :current-page="acceptancesCurrentPage"
          :page-size="acceptancesPageSize"
          :page-sizes="[10, 20, 50]"
          @current-change="handleAcceptancesCurrentPageChange"
          @size-change="handleAcceptancesPageSizeChange"
        />
      </article>

      <section v-if="showVoucherLinks" class="panel">
        <header class="section-header">
          <div>
            <h3>费用单联动明细</h3>
            <p class="muted">按费用单查看关联付款和收票。</p>
          </div>
        </header>
        <div class="muted">{{ selectedExpenseVoucherNo ? `当前费用单：${selectedExpenseVoucherNo} / 联动笔数 ${voucherLinkTotal}` : "选择费用单后查看付款/收票联动" }}</div>
        <el-button v-if="selectedExpenseVoucherNo" text @click="clearExpenseVoucherSelection">清空当前查看</el-button>
        <div class="table-scroll">
          <table class="table-like">
            <thead>
              <tr>
                <th>关联类型</th>
                <th>单号</th>
                <th>日期</th>
                <th>金额</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="row in filteredVoucherPayments" :key="`PAY-${row.documentNo}`">
                <td>付款</td>
                <td>{{ row.documentNo }}</td>
                <td>{{ row.linkDate }}</td>
                <td>{{ row.amount }}</td>
              </tr>
              <tr v-for="row in filteredVoucherInvoiceReceipts" :key="`IR-${row.documentNo}`">
                <td>收票</td>
                <td>{{ row.documentNo }}</td>
                <td>{{ row.linkDate }}</td>
                <td>{{ row.amount }}</td>
              </tr>
              <tr v-if="filteredVoucherPayments.length > 0 || filteredVoucherInvoiceReceipts.length > 0"><td colspan="4" class="muted">付款小计：{{ voucherPaymentTotal }} / 收票小计：{{ voucherInvoiceReceiptTotal }}</td></tr>
              <tr v-if="filteredVoucherPayments.length === 0 && filteredVoucherInvoiceReceipts.length === 0">
                <td colspan="4" class="empty-cell">当前费用单暂无关联付款或收票</td>
              </tr>
            </tbody>
          </table>
        </div>
        <el-pagination
          v-if="selectedExpenseVoucherNo"
          class="list-pagination"
          layout="total, sizes, prev, pager, next"
          :total="voucherLinkTotal"
          :current-page="voucherLinkCurrentPage"
          :page-size="voucherLinkPageSize"
          :page-sizes="[10, 20, 50]"
          @current-change="handleVoucherLinkCurrentPageChange"
          @size-change="handleVoucherLinkPageSizeChange"
        />
      </section>

      <section v-if="showInvoiceLinks" class="panel">
        <header class="section-header">
          <div>
            <h3>发票联动明细</h3>
            <p class="muted">按发票查看关联收款和承兑。</p>
          </div>
        </header>
        <div class="muted">{{ selectedInvoiceNo ? `当前发票：${selectedInvoiceNo} / 联动笔数 ${invoiceLinkTotal}` : "选择发票后查看收款/承兑联动" }}</div>
        <el-button v-if="selectedInvoiceNo" text @click="clearInvoiceLinkSelection">清空当前查看</el-button>
        <div class="table-scroll">
          <table class="table-like">
            <thead>
              <tr>
                <th>关联类型</th>
                <th>单号</th>
                <th>日期</th>
                <th>金额</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="row in filteredInvoiceReceipts" :key="`REC-${row.documentNo}`">
                <td>收款</td>
                <td>{{ row.documentNo }}</td>
                <td>{{ row.linkDate }}</td>
                <td>{{ row.amount }}</td>
              </tr>
              <tr v-for="row in filteredInvoiceAcceptances" :key="`ACC-${row.documentNo}`">
                <td>承兑</td>
                <td>{{ row.documentNo }}</td>
                <td>{{ row.linkDate }}</td>
                <td>{{ row.amount }}</td>
              </tr>
              <tr v-if="filteredInvoiceReceipts.length > 0 || filteredInvoiceAcceptances.length > 0"><td colspan="4" class="muted">收款小计：{{ invoiceReceiptTotal }} / 承兑小计：{{ invoiceAcceptanceTotal }}</td></tr>
              <tr v-if="filteredInvoiceReceipts.length === 0 && filteredInvoiceAcceptances.length === 0">
                <td colspan="4" class="empty-cell">当前发票暂无关联收款或承兑</td>
              </tr>
            </tbody>
          </table>
        </div>
        <el-pagination
          v-if="selectedInvoiceNo"
          class="list-pagination"
          layout="total, sizes, prev, pager, next"
          :total="invoiceLinkTotal"
          :current-page="invoiceLinkCurrentPage"
          :page-size="invoiceLinkPageSize"
          :page-sizes="[10, 20, 50]"
          @current-change="handleInvoiceLinkCurrentPageChange"
          @size-change="handleInvoiceLinkPageSizeChange"
        />
      </section>

      <article v-if="showReworkSettlements" class="panel">
        <header class="section-header">
          <div>
            <h3>返工核销台账</h3>
            <p class="muted">查看已登记的返工财务核销记录。</p>
          </div>
        </header>
        <div class="table-scroll">
          <table class="table-like">
            <thead>
              <tr>
                <th>核销单号</th>
                <th>返工单号</th>
                <th>任务号</th>
                <th>工序</th>
                <th>外协厂</th>
                <th>缸号</th>
                <th>返工数量</th>
                <th>核销加工费</th>
                <th>核销日期</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="row in workbench.reworkSettlements" :key="row.settlementNo">
                <td>{{ row.settlementNo }}</td>
                <td>{{ row.reworkNo }}</td>
                <td>{{ row.taskNo }}</td>
                <td>{{ row.processType }}</td>
                <td>{{ row.outsourceFactory }}</td>
                <td>{{ row.batchNo }}</td>
                <td>{{ row.reworkQty }}</td>
                <td>{{ row.processingFee }}</td>
                <td>{{ row.settlementDate }}</td>
              </tr>
              <tr v-if="workbench.reworkSettlements.length === 0">
                <td colspan="9" class="empty-cell">当前期间暂无返工核销记录</td>
              </tr>
            </tbody>
          </table>
        </div>
        <el-pagination
          class="list-pagination"
          layout="total, sizes, prev, pager, next"
          :total="reworkSettlementTotal"
          :current-page="reworkSettlementCurrentPage"
          :page-size="reworkSettlementPageSize"
          :page-sizes="[10, 20, 50]"
          @current-change="handleReworkSettlementCurrentPageChange"
          @size-change="handleReworkSettlementPageSizeChange"
        />
      </article>
    </section>
  </section>
</template>

<script setup lang="ts">
import { ElMessage } from "element-plus";
import { computed, nextTick, onMounted, reactive, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useAuthStore } from "../stores/auth";
import {
  createFinanceAcceptance,
  createFinanceInvoice,
  createFinanceInvoiceReceipt,
  createFinancePayment,
  createFinanceReworkSettlement,
  createFinanceReceipt,
  fetchDeliveryWorkbench,
  exportFinanceReworkSettlementWorkbook,
  exportFinanceWorkbenchWorkbook,
  exportPaymentClearanceWorkbook,
  fetchFinanceAcceptancePrintHtml,
  fetchFinanceAcceptancesPage,
  fetchFinanceExpenseVouchersPage,
  fetchFinanceInternalAccountSummaryPrintHtml,
  fetchFinanceInvoicePrintHtml,
  fetchFinanceInvoicesPage,
  fetchFinanceInvoiceReceiptPrintHtml,
  fetchFinanceInvoiceReceiptsPage,
  fetchFinanceInvoiceLinksPage,
  fetchFinanceOrderProfitPage,
  fetchFinancePendingReworkCandidatesPage,
  fetchFinancePaymentPrintHtml,
  fetchFinancePaymentsPage,
  fetchFinanceRawMaterialPurchasesPage,
  fetchFinanceReworkSettlementsPage,
  fetchFinanceGreigeFabricsPage,
  fetchFinanceDyeingProcessingsPage,
  fetchFinanceFinishingProcessingsPage,
  fetchFinanceCompositeProcessingsPage,
  fetchCustomers,
  fetchFinanceVoucherLinksPage,
  fetchFinanceReworkSettlementPrintHtml,
  fetchFinanceReceiptPrintHtml,
  fetchFinanceReceiptsPage,
  fetchFinanceWorkbenchSummaryPrintHtml,
  fetchFinanceWorkbenchPrintHtml,
  fetchFinanceWorkbench,
  fetchSalesWorkbench,
  importFinanceInternalAccountAcceptances,
  importFinanceInternalAccountCompositeProcessings,
  importFinanceInternalAccountDyeingProcessings,
  importFinanceInternalAccountFinishingProcessings,
  importFinanceInternalAccountGreigeFabrics,
  importFinanceInternalAccountPayments,
  importFinanceInternalAccountRawMaterialPurchases,
  importFinanceInternalAccountReceipts,
  importFinancePaymentClearances,
  importFinanceInvoiceReceipts,
  type DeliveryWorkbenchBatchLot,
  type FinanceWorkbenchData,
  type FinanceInvoiceLinkRow,
  type FinanceOrderProfitRow,
  type FinanceVoucherLinkRow,
  type Customer,
  type SalesWorkbenchOrder,
  type PendingReworkCandidate
} from "../api/client";
import {
  buildFinanceAcceptanceSubmission,
  buildFinanceInvoiceSubmission,
  buildFinanceInvoiceReceiptSubmission,
  buildFinancePaymentSubmission,
  buildFinanceReworkSettlementSubmission,
  buildFinanceReceiptSubmission,
  type FinanceAcceptanceFormState,
  type FinanceInvoiceFormState,
  type FinanceInvoiceReceiptFormState,
  type FinancePaymentFormState,
  type FinanceReworkSettlementFormState,
  type FinanceReceiptFormState
} from "./financeForms";
import { buildFinanceReworkReturnQuery, persistFinanceReworkReturnResult } from "./financeReworkReturn";

const defaultDate = new Date().toISOString().slice(0, 10);
const authStore = useAuthStore();
const route = useRoute();
const router = useRouter();
const activeChildPath = computed(() => route.path);

const emptyWorkbench: FinanceWorkbenchData = {
  summary: {
    approvedExpenseAmount: "0.00",
    paidAmount: "0.00",
    receivedAmount: "0.00",
    issuedInvoiceAmount: "0.00",
    acceptanceAmount: "0.00",
    outstandingPayableAmount: "0.00",
    outstandingReceivableAmount: "0.00",
    pendingReworkCount: 0,
    pendingReworkProcessingFee: "0.00",
    settledReworkCount: 0,
    settledReworkProcessingFee: "0.00"
  },
  internalAccountSummary: {
    period: new Date().getFullYear().toString(),
    totalRevenue: "0.00",
    totalCost: "0.00",
    totalExpense: "0.00",
    netProfit: "0.00"
  },
  partnerShares: [],
  expenseVouchers: [],
  payments: [],
  rawMaterialPurchases: [],
  greigeFabrics: [],
  dyeingProcessings: [],
  finishingProcessings: [],
  compositeProcessings: [],
  invoiceReceipts: [],
  receipts: [],
  invoices: [],
  acceptances: [],
  reworkSettlements: [],
  pendingReworkCandidates: []
};

const showOverview = computed(() => activeChildPath.value === "/finance/overview");
const showCreatePayment = computed(() => activeChildPath.value === "/finance/create-payment");
const showCreateReceipt = computed(() => activeChildPath.value === "/finance/create-receipt");
const showCreateInvoiceReceipt = computed(() => activeChildPath.value === "/finance/create-invoice-receipt");
const showCreateInvoice = computed(() => activeChildPath.value === "/finance/create-invoice");
const showCreateAcceptance = computed(() => activeChildPath.value === "/finance/create-acceptance");
const showCreateReworkSettlement = computed(() => activeChildPath.value === "/finance/create-rework-settlement");
const showInternalAccountSummary = computed(() => activeChildPath.value === "/finance/internal-account-summary");
const showPendingReworkCandidates = computed(() => activeChildPath.value === "/finance/pending-rework-candidates");
const showExpenseVouchers = computed(() => activeChildPath.value === "/finance/expense-vouchers");
const showPartnerShares = computed(() => activeChildPath.value === "/finance/partner-shares");
const showOrderProfitSummary = computed(() => activeChildPath.value === "/finance/order-profit-summary");
const showOrderProfitDetail = computed(() => activeChildPath.value === "/finance/order-profit-detail");
const showPayments = computed(() => activeChildPath.value === "/finance/payments");
const showRawMaterialPurchases = computed(() => activeChildPath.value === "/finance/raw-material-purchases");
const showGreigeFabrics = computed(() => activeChildPath.value === "/finance/greige-fabrics");
const showDyeingProcessings = computed(() => activeChildPath.value === "/finance/dyeing-processings");
const showReceipts = computed(() => activeChildPath.value === "/finance/receipts");
const showFinishingProcessings = computed(() => activeChildPath.value === "/finance/finishing-processings");
const showCompositeProcessings = computed(() => activeChildPath.value === "/finance/composite-processings");
const showInvoiceReceipts = computed(() => activeChildPath.value === "/finance/invoice-receipts");
const showInvoices = computed(() => activeChildPath.value === "/finance/invoices");
const showAcceptances = computed(() => activeChildPath.value === "/finance/acceptances");
const showVoucherLinks = computed(() => activeChildPath.value === "/finance/voucher-links");
const showInvoiceLinks = computed(() => activeChildPath.value === "/finance/invoice-links");
const showReworkSettlements = computed(() => activeChildPath.value === "/finance/rework-settlements");

const period = ref(new Date().getFullYear().toString());
const workbench = ref<FinanceWorkbenchData>(emptyWorkbench);
const salesWorkbenchOrders = ref<SalesWorkbenchOrder[]>([]);
const customers = ref<Customer[]>([]);
const paymentsCurrentPage = ref(1);
const paymentsPageSize = ref(20);
const paymentsTotal = ref(0);
const expenseVoucherCurrentPage = ref(1);
const expenseVoucherPageSize = ref(20);
const expenseVoucherTotal = ref(0);
const receiptsCurrentPage = ref(1);
const receiptsPageSize = ref(20);
const receiptsTotal = ref(0);
const invoiceReceiptsCurrentPage = ref(1);
const invoiceReceiptsPageSize = ref(20);
const invoiceReceiptsTotal = ref(0);
const invoicesCurrentPage = ref(1);
const invoicesPageSize = ref(20);
const invoicesTotal = ref(0);
const acceptancesCurrentPage = ref(1);
const acceptancesPageSize = ref(20);
const acceptancesTotal = ref(0);
const orderProfitCurrentPage = ref(1);
const orderProfitPageSize = ref(20);
const orderProfitTotal = ref(0);
const orderProfitRows = ref<FinanceOrderProfitRow[]>([]);
const voucherLinkCurrentPage = ref(1);
const voucherLinkPageSize = ref(20);
const voucherLinkTotal = ref(0);
const voucherLinkRows = ref<FinanceVoucherLinkRow[]>([]);
const invoiceLinkCurrentPage = ref(1);
const invoiceLinkPageSize = ref(20);
const invoiceLinkTotal = ref(0);
const invoiceLinkRows = ref<FinanceInvoiceLinkRow[]>([]);
const reworkSettlementCurrentPage = ref(1);
const reworkSettlementPageSize = ref(20);
const reworkSettlementTotal = ref(0);
const pendingReworkCandidatesCurrentPage = ref(1);
const pendingReworkCandidatesPageSize = ref(20);
const pendingReworkCandidatesTotal = ref(0);
const pendingReworkCandidates = ref<PendingReworkCandidate[]>([]);
const rawMaterialPurchasesCurrentPage = ref(1);
const rawMaterialPurchasesPageSize = ref(20);
const rawMaterialPurchasesTotal = ref(0);
const greigeFabricsCurrentPage = ref(1);
const greigeFabricsPageSize = ref(20);
const greigeFabricsTotal = ref(0);
const dyeingProcessingsCurrentPage = ref(1);
const dyeingProcessingsPageSize = ref(20);
const dyeingProcessingsTotal = ref(0);
const finishingProcessingsCurrentPage = ref(1);
const finishingProcessingsPageSize = ref(20);
const finishingProcessingsTotal = ref(0);
const compositeProcessingsCurrentPage = ref(1);
const compositeProcessingsPageSize = ref(20);
const compositeProcessingsTotal = ref(0);
const loading = ref(false);
const exportingWorkbook = ref(false);
const exportingReworkSettlementWorkbook = ref(false);
const exportingPaymentClearance = ref(false);
const printingFinanceSummary = ref(false);
const printingInternalAccountSummary = ref(false);
const printingPaymentLedger = ref(false);
const printingInvoiceReceiptLedger = ref(false);
const printingReceiptLedger = ref(false);
const printingInvoiceLedger = ref(false);
const printingAcceptanceLedger = ref(false);
const printingReworkSettlementLedger = ref(false);
const printingCostLedger = ref(false);
const importingInternalAcceptances = ref(false);
const importingCompositeProcessings = ref(false);
const importingDyeingProcessings = ref(false);
const importingFinishingProcessings = ref(false);
const importingGreigeFabrics = ref(false);
const importingInternalPayments = ref(false);
const importingRawMaterialPurchases = ref(false);
const importingInternalReceipts = ref(false);
const importingPaymentClearances = ref(false);
const importingInvoiceReceipts = ref(false);
const loadState = ref<"idle" | "live" | "error">("idle");
const paymentError = ref("");
const receiptError = ref("");
const invoiceReceiptError = ref("");
const invoiceError = ref("");
const acceptanceError = ref("");
const reworkSettlementError = ref("");
const pendingReworkBatchSettlementResult = ref<null | {
  message: string;
  successCount: number;
  failedCount: number;
}>(null);
const pendingReworkBatchFailedItems = ref<Array<{ reworkNo: string; message: string; note: string }>>([]);
const pendingReworkReleaseFeedback = ref<null | {
  message: string;
  details: string[];
  result: {
    batchNo: string;
    releasedState: "RELEASED" | "PENDING";
    releasedAvailableQty: string;
    releasedPendingReworkNo: string;
  } | null;
}>(null);
const pendingReworkFilterKeyword = ref("");
const selectedPendingReworkNos = ref<string[]>([]);
const pendingReworkProcessFilter = ref("ALL");
const pendingReworkFactoryFilter = ref("ALL");
const pendingReworkProcessingFeeMin = ref("");
const pendingReworkProcessingFeeMax = ref("");
const pendingReworkInitiatedDateStart = ref("");
const pendingReworkInitiatedDateEnd = ref("");
const expenseVoucherSettlementFilter = ref<"ALL" | "OPEN" | "SETTLED">("ALL");
const invoiceSettlementFilter = ref<"ALL" | "OPEN" | "SETTLED">("ALL");
const invoiceReceiptSettlementFilter = ref<"ALL" | "OPEN" | "SETTLED">("ALL");
const acceptanceSettlementFilter = ref<"ALL" | "OPEN" | "SETTLED">("ALL");
const receiptSettlementFilter = ref<"ALL" | "OPEN" | "SETTLED">("ALL");
const orderProfitFilterKeyword = ref("");
const selectedExpenseVoucherNo = ref("");
const selectedInvoiceNo = ref("");
const selectedProfitOrderNo = ref("");
const invoiceReceiptImportInputRef = ref<HTMLInputElement | null>(null);
const pendingReworkSectionRef = ref<HTMLElement | null>(null);
const paymentClearanceImportInputRef = ref<HTMLInputElement | null>(null);
const internalAcceptanceImportInputRef = ref<HTMLInputElement | null>(null);
const internalPaymentImportInputRef = ref<HTMLInputElement | null>(null);
const dyeingProcessingImportInputRef = ref<HTMLInputElement | null>(null);
const finishingProcessingImportInputRef = ref<HTMLInputElement | null>(null);
const compositeProcessingImportInputRef = ref<HTMLInputElement | null>(null);
const greigeFabricImportInputRef = ref<HTMLInputElement | null>(null);
const rawMaterialPurchaseImportInputRef = ref<HTMLInputElement | null>(null);
const internalReceiptImportInputRef = ref<HTMLInputElement | null>(null);
const submitting = reactive({
  payment: false,
  receipt: false,
  invoiceReceipt: false,
  invoice: false,
  acceptance: false
  ,
  reworkSettlement: false
});

const paymentForm = reactive<FinancePaymentFormState>({
  paymentNo: "",
  vendorName: "",
  relatedVoucherNo: "",
  paymentDate: defaultDate,
  amount: "",
  note: ""
});

const receiptForm = reactive<FinanceReceiptFormState>({
  receiptNo: "",
  customerCode: "",
  relatedInvoiceNo: "",
  receiptDate: defaultDate,
  amount: "",
  note: ""
});

const invoiceReceiptForm = reactive<FinanceInvoiceReceiptFormState>({
  receiptNo: "",
  vendorName: "",
  relatedVoucherNo: "",
  receiptDate: defaultDate,
  amount: "",
  note: ""
});

const invoiceForm = reactive<FinanceInvoiceFormState>({
  invoiceNo: "",
  salesOrderNo: "",
  customerCode: "",
  invoiceDate: defaultDate,
  amount: "",
  note: ""
});

const acceptanceForm = reactive<FinanceAcceptanceFormState>({
  acceptanceNo: "",
  customerCode: "",
  relatedInvoiceNo: "",
  acceptanceDate: defaultDate,
  dueDate: defaultDate,
  amount: "",
  note: ""
});

const reworkSettlementForm = reactive<FinanceReworkSettlementFormState>({
  settlementNo: "",
  reworkNo: "",
  settlementDate: defaultDate,
  note: ""
});

const selectedPendingReworkCandidate = computed(() =>
  pendingReworkCandidates.value.find(
    (row) => row.reworkNo === reworkSettlementForm.reworkNo
  ) ?? null
);

const focusedPendingReworkCandidateKey = computed(() => {
  const routeReworkNo = typeof route.query.reworkNo === "string" ? route.query.reworkNo.trim() : "";
  if (routeReworkNo) {
    return `rework:${routeReworkNo}`;
  }
  const routeBatchNo = typeof route.query.batchNo === "string" ? route.query.batchNo.trim() : "";
  if (routeBatchNo) {
    return `batch:${routeBatchNo}`;
  }
  if (selectedPendingReworkCandidate.value?.reworkNo) {
    return `rework:${selectedPendingReworkCandidate.value.reworkNo}`;
  }
  return "";
});

function isPendingReworkCandidateFocused(row: { reworkNo: string; batchNo: string }) {
  if (!focusedPendingReworkCandidateKey.value) {
    return false;
  }
  return focusedPendingReworkCandidateKey.value === `rework:${row.reworkNo}`
    || focusedPendingReworkCandidateKey.value === `batch:${row.batchNo}`;
}

function togglePendingReworkSelection(reworkNo: string, checked: boolean) {
  if (checked) {
    selectedPendingReworkNos.value = [...new Set([...selectedPendingReworkNos.value, reworkNo])];
    return;
  }
  selectedPendingReworkNos.value = selectedPendingReworkNos.value.filter((item) => item !== reworkNo);
}

const filteredPendingReworkCandidates = computed(() => {
  const keyword = pendingReworkFilterKeyword.value.trim();
  const processingFeeMin = Number(pendingReworkProcessingFeeMin.value.trim());
  const processingFeeMax = Number(pendingReworkProcessingFeeMax.value.trim());
  const hasProcessingFeeMin =
    pendingReworkProcessingFeeMin.value.trim().length > 0 && Number.isFinite(processingFeeMin);
  const hasProcessingFeeMax =
    pendingReworkProcessingFeeMax.value.trim().length > 0 && Number.isFinite(processingFeeMax);
  const initiatedDateStart = pendingReworkInitiatedDateStart.value.trim();
  const initiatedDateEnd = pendingReworkInitiatedDateEnd.value.trim();
  return pendingReworkCandidates.value.filter((row) => {
    if (pendingReworkProcessFilter.value !== "ALL" && row.processType !== pendingReworkProcessFilter.value) {
      return false;
    }
    if (pendingReworkFactoryFilter.value !== "ALL" && row.outsourceFactory !== pendingReworkFactoryFilter.value) {
      return false;
    }
    const processingFee = Number(row.processingFee ?? "0");
    if (hasProcessingFeeMin && processingFee < processingFeeMin) {
      return false;
    }
    if (hasProcessingFeeMax && processingFee > processingFeeMax) {
      return false;
    }
    const initiatedDate = (row.initiatedAt ?? "").slice(0, 10);
    if (initiatedDateStart && initiatedDate < initiatedDateStart) {
      return false;
    }
    if (initiatedDateEnd && initiatedDate > initiatedDateEnd) {
      return false;
    }
    if (!keyword) {
      return true;
    }
    return [row.reworkNo, row.batchNo, row.outsourceFactory]
      .some((value) => (value ?? "").includes(keyword));
  });
});

const pendingReworkProcessOptions = computed(() =>
  Array.from(new Set(pendingReworkCandidates.value.map((row) => row.processType))).filter(Boolean)
);

const pendingReworkFactoryOptions = computed(() =>
  Array.from(new Set(pendingReworkCandidates.value.map((row) => row.outsourceFactory))).filter(Boolean)
);

const pendingReworkCandidateSummary = computed(() => {
  const totalProcessingFee = filteredPendingReworkCandidates.value.reduce(
    (sum, row) => sum + Number(row.processingFee ?? "0"),
    0
  );
  return {
    count: String(filteredPendingReworkCandidates.value.length),
    totalProcessingFee: totalProcessingFee.toFixed(2)
  };
});

const pendingReworkSourceLabel = computed(() => {
  if (route.query.focus !== "pending-rework") {
    return "";
  }

  const source = typeof route.query.source === "string" ? route.query.source : "";
  switch (source) {
    case "production":
      return "来自生产页";
    case "delivery":
      return "来自理单页";
    case "task-issuance":
      return "来自老板页";
    default:
      return "来自返工下钻";
  }
});

const pendingReworkFilterSummary = computed(() => {
  const summary: string[] = [];

  const routeReworkNo = typeof route.query.reworkNo === "string" ? route.query.reworkNo.trim() : "";
  const routeBatchNo = typeof route.query.batchNo === "string" ? route.query.batchNo.trim() : "";
  const routeFactory = typeof route.query.factory === "string" ? route.query.factory.trim() : "";
  const dateStart = pendingReworkInitiatedDateStart.value.trim();
  const dateEnd = pendingReworkInitiatedDateEnd.value.trim();

  if (routeReworkNo) {
    summary.push(`返工单 ${routeReworkNo}`);
  }
  if (routeBatchNo) {
    summary.push(`缸号 ${routeBatchNo}`);
  }
  if (pendingReworkProcessFilter.value !== "ALL") {
    summary.push(`工序 ${pendingReworkProcessFilter.value}`);
  }
  if (routeFactory) {
    summary.push(`外协厂 ${routeFactory}`);
  } else if (pendingReworkFactoryFilter.value !== "ALL") {
    summary.push(`外协厂 ${pendingReworkFactoryFilter.value}`);
  }
  if (pendingReworkProcessingFeeMin.value.trim() || pendingReworkProcessingFeeMax.value.trim()) {
    summary.push(`加工费 ${pendingReworkProcessingFeeMin.value.trim() || "0"} - ${pendingReworkProcessingFeeMax.value.trim() || "不限"}`);
  }
  if (dateStart || dateEnd) {
    summary.push(`发起时间 ${dateStart || "不限"} ~ ${dateEnd || "不限"}`);
  }

  return summary;
});

const canReturnToPendingReworkSource = computed(() => {
  if (route.query.focus !== "pending-rework") {
    return false;
  }
  const source = typeof route.query.source === "string" ? route.query.source : "";
  return source === "delivery" || source === "production" || source === "task-issuance";
});

const pendingReworkSuggestedAction = computed(() => {
  const source = typeof route.query.source === "string" ? route.query.source : "";
  switch (source) {
    case "task-issuance":
      return "核销后回到老板页继续跟进";
    case "delivery":
      return "核销后回到理单页确认可发释放";
    case "production":
      return "核销后回到生产页继续对账";
    default:
      return "确认返工候选、完成核销并按业务需要返回来源页";
  }
});

const loadNotice = computed(() => {
  if (loading.value) {
    return { label: "工作台加载中", message: "正在同步费用、付款、收票、收款、开票与承兑数据。" };
  }

  if (loadState.value === "error") {
    return {
      label: "后端暂不可用",
      message: "财务工作台未能读取接口数据，当前保留空列表与录单入口。"
    };
  }

  return null;
});

const summaryCards = computed(() => [
  {
    label: "已批费用",
    value: workbench.value.summary.approvedExpenseAmount,
    caption: "当前期间已审批费用总额"
  },
  {
    label: "已付金额",
    value: workbench.value.summary.paidAmount,
    caption: "当前期间已登记付款总额"
  },
  {
    label: "应付余额",
    value: workbench.value.summary.outstandingPayableAmount,
    caption: "费用审批减去已付款后的余额"
  },
  {
    label: "已收金额",
    value: workbench.value.summary.receivedAmount,
    caption: "当前期间已登记收款总额"
  },
  {
    label: "开票金额",
    value: workbench.value.summary.issuedInvoiceAmount,
    caption: "当前期间已登记开票总额"
  },
  {
    label: "承兑金额",
    value: workbench.value.summary.acceptanceAmount,
    caption: "当前期间已登记承兑总额"
  },
  {
    label: "应收余额",
    value: workbench.value.summary.outstandingReceivableAmount,
    caption: "开票减去收款与承兑后的余额"
  },
  {
    label: "净利润",
    value: workbench.value.internalAccountSummary.netProfit,
    caption: "收入扣除成本与费用后的经营结果"
  },
  {
    label: "待返工核销",
    value: `${workbench.value.summary.pendingReworkCount ?? 0} / ${workbench.value.summary.pendingReworkProcessingFee ?? "0.00"}`,
    caption: "待核销返工单数 / 待核销加工费"
  },
  {
    label: "已核销返工",
    value: `${workbench.value.summary.settledReworkCount ?? 0} / ${workbench.value.summary.settledReworkProcessingFee ?? "0.00"}`,
    caption: "已核销返工单数 / 已核销加工费"
  }
]);

const canManageReworkSettlement = computed(
  () =>
    authStore.isSuperAdmin ||
    authStore.permissions.includes("finance:rework-settlement:create")
);

const selectablePaymentVoucherOptions = computed(() =>
  workbench.value.expenseVouchers.filter((row) =>
    Number(calculateRemainingVoucherAmount(row.voucherNo, row.amount)) > 0
  )
);

const selectableInvoiceReceiptVoucherOptions = computed(() =>
  workbench.value.expenseVouchers.filter((row) =>
    Number(calculateRemainingInvoiceReceiptAmount(row.voucherNo, row.amount)) > 0
  )
);

const selectableReceivableInvoiceOptions = computed(() =>
  workbench.value.invoices.filter((row) =>
    Number(calculateRemainingReceivableAmount(row.invoiceNo, row.amount)) > 0
  )
);

const selectableSalesOrderOptions = computed(() =>
  salesWorkbenchOrders.value.filter((row) =>
    Number(calculateRemainingInvoiceAmount(row.orderNo, row.orderAmount)) > 0
  )
);

const filteredExpenseVoucherRows = computed(() =>
  workbench.value.expenseVouchers.filter((row) => {
    const status = resolveExpenseVoucherPaymentStatus(row.voucherNo, row.amount);
    if (expenseVoucherSettlementFilter.value === "OPEN") {
      return status === "未付清";
    }
    if (expenseVoucherSettlementFilter.value === "SETTLED") {
      return status === "已付清";
    }
    return true;
  })
);

const filteredInvoiceRows = computed(() =>
  workbench.value.invoices.filter((row) => {
    const status = resolveInvoiceReceivableStatus(row.invoiceNo, row.amount);
    if (invoiceSettlementFilter.value === "OPEN") {
      return status === "未结清";
    }
    if (invoiceSettlementFilter.value === "SETTLED") {
      return status === "已结清";
    }
    return true;
  })
);

const filteredInvoiceReceiptRows = computed(() =>
  workbench.value.invoiceReceipts.filter((row) => {
    const voucher = workbench.value.expenseVouchers.find((candidate) => candidate.voucherNo === row.relatedVoucherNo);
    const totalAmount = voucher?.amount ?? row.amount;
    const status = resolveInvoiceReceiptStatus(row.relatedVoucherNo, totalAmount);
    if (invoiceReceiptSettlementFilter.value === "OPEN") {
      return status === "未收齐";
    }
    if (invoiceReceiptSettlementFilter.value === "SETTLED") {
      return status === "已收齐";
    }
    return true;
  })
);

const filteredAcceptanceRows = computed(() =>
  workbench.value.acceptances.filter((row) => {
    const invoice = workbench.value.invoices.find((candidate) => candidate.invoiceNo === row.relatedInvoiceNo);
    const totalAmount = invoice?.amount ?? row.amount;
    const status = resolveAcceptanceReceivableStatus(row.relatedInvoiceNo, totalAmount);
    if (acceptanceSettlementFilter.value === "OPEN") {
      return status === "未结清";
    }
    if (acceptanceSettlementFilter.value === "SETTLED") {
      return status === "已结清";
    }
    return true;
  })
);

const filteredReceiptRows = computed(() =>
  workbench.value.receipts.filter((row) => {
    const invoice = workbench.value.invoices.find((candidate) => candidate.invoiceNo === row.relatedInvoiceNo);
    const totalAmount = invoice?.amount ?? row.amount;
    const status = resolveReceiptReceivableStatus(row.relatedInvoiceNo, totalAmount);
    if (receiptSettlementFilter.value === "OPEN") {
      return status === "未结清";
    }
    if (receiptSettlementFilter.value === "SETTLED") {
      return status === "已结清";
    }
    return true;
  })
);

const filteredVoucherPayments = computed(() =>
  voucherLinkRows.value.filter((row) => row.linkType === "PAYMENT")
);

const filteredVoucherInvoiceReceipts = computed(() =>
  voucherLinkRows.value.filter((row) => row.linkType === "INVOICE_RECEIPT")
);

const filteredInvoiceReceipts = computed(() =>
  invoiceLinkRows.value.filter((row) => row.linkType === "RECEIPT")
);

const filteredInvoiceAcceptances = computed(() =>
  invoiceLinkRows.value.filter((row) => row.linkType === "ACCEPTANCE")
);

const filteredOrderProfitRows = computed(() => {
  const keyword = orderProfitFilterKeyword.value.trim();
  if (!keyword) {
    return orderProfitRows.value;
  }

  return orderProfitRows.value.filter((row) =>
    [row.orderNo, row.customerCode]
      .some((value) => (value ?? "").toLowerCase().includes(keyword.toLowerCase()))
  );
});

const selectedOrderProfitDetail = computed(() =>
  filteredOrderProfitRows.value.find((row) => row.orderNo === selectedProfitOrderNo.value)
  ?? filteredOrderProfitRows.value[0]
  ?? orderProfitRows.value.find((row) => row.orderNo === selectedProfitOrderNo.value)
  ?? orderProfitRows.value[0]
  ?? null
);
const voucherPaymentTotal = computed(() =>
  filteredVoucherPayments.value
    .reduce((sum, row) => sum + Number(row.amount || "0"), 0)
    .toFixed(2)
);

const voucherInvoiceReceiptTotal = computed(() =>
  filteredVoucherInvoiceReceipts.value
    .reduce((sum, row) => sum + Number(row.amount || "0"), 0)
    .toFixed(2)
);

const invoiceReceiptTotal = computed(() =>
  filteredInvoiceReceipts.value
    .reduce((sum, row) => sum + Number(row.amount || "0"), 0)
    .toFixed(2)
);

const invoiceAcceptanceTotal = computed(() =>
  filteredInvoiceAcceptances.value
    .reduce((sum, row) => sum + Number(row.amount || "0"), 0)
    .toFixed(2)
);


const paymentFormRemainingAmount = computed(() =>
  paymentForm.relatedVoucherNo
    ? calculateRemainingVoucherAmount(
        paymentForm.relatedVoucherNo,
        workbench.value.expenseVouchers.find((row) => row.voucherNo === paymentForm.relatedVoucherNo)?.amount ?? "0.00"
      )
    : "0.00"
);

const isPaymentAmountExceeded = computed(() => {
  const amount = Number(paymentForm.amount || "0");
  const remainingAmount = Number(paymentFormRemainingAmount.value || "0");
  return Number.isFinite(amount) && Number.isFinite(remainingAmount) && amount > remainingAmount;
});

const isInvoiceReceiptAmountExceeded = computed(() => {
  const amount = Number(invoiceReceiptForm.amount || "0");
  const remainingAmount = Number(invoiceReceiptFormRemainingAmount.value || "0");
  return Number.isFinite(amount) && Number.isFinite(remainingAmount) && amount > remainingAmount;
});

const isReceiptAmountExceeded = computed(() => {
  const amount = Number(receiptForm.amount || "0");
  const remainingAmount = Number(receiptFormRemainingAmount.value || "0");
  return Number.isFinite(amount) && Number.isFinite(remainingAmount) && amount > remainingAmount;
});

const isAcceptanceAmountExceeded = computed(() => {
  const amount = Number(acceptanceForm.amount || "0");
  const remainingAmount = Number(acceptanceFormRemainingAmount.value || "0");
  return Number.isFinite(amount) && Number.isFinite(remainingAmount) && amount > remainingAmount;
});

const isInvoiceAmountExceeded = computed(() => {
  const amount = Number(invoiceForm.amount || "0");
  const remainingAmount = Number(invoiceFormRemainingAmount.value || "0");
  return Number.isFinite(amount) && Number.isFinite(remainingAmount) && amount > remainingAmount;
});

const invoiceReceiptFormRemainingAmount = computed(() =>
  invoiceReceiptForm.relatedVoucherNo
    ? calculateRemainingInvoiceReceiptAmount(
        invoiceReceiptForm.relatedVoucherNo,
        workbench.value.expenseVouchers.find((row) => row.voucherNo === invoiceReceiptForm.relatedVoucherNo)?.amount ?? "0.00"
      )
    : "0.00"
);

const receiptFormRemainingAmount = computed(() =>
  receiptForm.relatedInvoiceNo
    ? calculateRemainingReceivableAmount(
        receiptForm.relatedInvoiceNo,
        workbench.value.invoices.find((row) => row.invoiceNo === receiptForm.relatedInvoiceNo)?.amount ?? "0.00"
      )
    : "0.00"
);

const acceptanceFormRemainingAmount = computed(() =>
  acceptanceForm.relatedInvoiceNo
    ? calculateRemainingReceivableAmount(
        acceptanceForm.relatedInvoiceNo,
        workbench.value.invoices.find((row) => row.invoiceNo === acceptanceForm.relatedInvoiceNo)?.amount ?? "0.00"
      )
    : "0.00"
);

const invoiceFormRemainingAmount = computed(() =>
  invoiceForm.salesOrderNo
    ? calculateRemainingInvoiceAmount(
        invoiceForm.salesOrderNo,
        salesWorkbenchOrders.value.find((row) => row.orderNo === invoiceForm.salesOrderNo)?.orderAmount ?? "0.00"
      )
    : "0.00"
);

function applySalesOrderSelectionToInvoiceForm(orderNo: string) {
  const order = salesWorkbenchOrders.value.find((row) => row.orderNo === orderNo);
  if (!order) {
    return;
  }
  if (!invoiceForm.customerCode || invoiceForm.customerCode === order.customerCode) {
    invoiceForm.customerCode = order.customerCode;
  }
  if (!invoiceForm.amount) {
    invoiceForm.amount = calculateRemainingInvoiceAmount(order.orderNo, order.orderAmount);
  }
}

function applyVoucherSelectionToPaymentForm(voucherNo: string) {
  const voucher = workbench.value.expenseVouchers.find((row) => row.voucherNo === voucherNo);
  if (!voucher) {
    return;
  }
  if (!paymentForm.vendorName || paymentForm.vendorName === voucher.vendorName) {
    paymentForm.vendorName = voucher.vendorName;
  }
  if (!paymentForm.amount) {
    paymentForm.amount = calculateRemainingVoucherAmount(voucher.voucherNo, voucher.amount);
  }
}

function applyVoucherSelectionToInvoiceReceiptForm(voucherNo: string) {
  const voucher = workbench.value.expenseVouchers.find((row) => row.voucherNo === voucherNo);
  if (!voucher) {
    return;
  }
  if (!invoiceReceiptForm.vendorName || invoiceReceiptForm.vendorName === voucher.vendorName) {
    invoiceReceiptForm.vendorName = voucher.vendorName;
  }
  if (!invoiceReceiptForm.amount) {
    invoiceReceiptForm.amount = calculateRemainingInvoiceReceiptAmount(voucher.voucherNo, voucher.amount);
  }
}

function applyInvoiceSelectionToReceiptForm(invoiceNo: string) {
  const invoice = workbench.value.invoices.find((row) => row.invoiceNo === invoiceNo);
  if (!invoice) {
    return;
  }
  if (!receiptForm.customerCode || receiptForm.customerCode === invoice.customerCode) {
    receiptForm.customerCode = invoice.customerCode;
  }
  if (!receiptForm.amount) {
    receiptForm.amount = calculateRemainingReceivableAmount(invoice.invoiceNo, invoice.amount);
  }
}

function applyInvoiceSelectionToAcceptanceForm(invoiceNo: string) {
  const invoice = workbench.value.invoices.find((row) => row.invoiceNo === invoiceNo);
  if (!invoice) {
    return;
  }
  if (!acceptanceForm.customerCode || acceptanceForm.customerCode === invoice.customerCode) {
    acceptanceForm.customerCode = invoice.customerCode;
  }
  if (!acceptanceForm.amount) {
    acceptanceForm.amount = calculateRemainingReceivableAmount(invoice.invoiceNo, invoice.amount);
  }
}

function calculatePaidAmountByVoucher(voucherNo: string) {
  return workbench.value.payments
    .filter((row) => row.relatedVoucherNo === voucherNo)
    .reduce((sum, row) => sum + Number(row.amount || "0"), 0)
    .toFixed(2);
}

function calculateInvoiceReceiptAmountByVoucher(voucherNo: string) {
  return workbench.value.invoiceReceipts
    .filter((row) => row.relatedVoucherNo === voucherNo)
    .reduce((sum, row) => sum + Number(row.amount || "0"), 0)
    .toFixed(2);
}

function calculateReceiptAmountByInvoice(invoiceNo: string) {
  return workbench.value.receipts
    .filter((row) => row.relatedInvoiceNo === invoiceNo)
    .reduce((sum, row) => sum + Number(row.amount || "0"), 0)
    .toFixed(2);
}

function calculateAcceptanceAmountByInvoice(invoiceNo: string) {
  return workbench.value.acceptances
    .filter((row) => row.relatedInvoiceNo === invoiceNo)
    .reduce((sum, row) => sum + Number(row.amount || "0"), 0)
    .toFixed(2);
}

function calculateRemainingVoucherAmount(voucherNo: string, totalAmount: string) {
  const paidAmount = workbench.value.payments
    .filter((row) => row.relatedVoucherNo === voucherNo)
    .reduce((sum, row) => sum + Number(row.amount || "0"), 0);
  return Math.max(Number(totalAmount || "0") - paidAmount, 0).toFixed(2);
}

function calculateRemainingInvoiceReceiptAmount(voucherNo: string, totalAmount: string) {
  const receivedInvoiceAmount = workbench.value.invoiceReceipts
    .filter((row) => row.relatedVoucherNo === voucherNo)
    .reduce((sum, row) => sum + Number(row.amount || "0"), 0);
  return Math.max(Number(totalAmount || "0") - receivedInvoiceAmount, 0).toFixed(2);
}

function calculateRemainingReceivableAmount(invoiceNo: string, totalAmount: string) {
  const receivedAmount = workbench.value.receipts
    .filter((row) => row.relatedInvoiceNo === invoiceNo)
    .reduce((sum, row) => sum + Number(row.amount || "0"), 0);
  const acceptanceAmount = workbench.value.acceptances
    .filter((row) => row.relatedInvoiceNo === invoiceNo)
    .reduce((sum, row) => sum + Number(row.amount || "0"), 0);
  return Math.max(Number(totalAmount || "0") - receivedAmount - acceptanceAmount, 0).toFixed(2);
}

function calculateRemainingInvoiceAmount(orderNo: string, totalAmount: string) {
  const issuedAmount = workbench.value.invoices
    .filter((row) => row.salesOrderNo === orderNo)
    .reduce((sum, row) => sum + Number(row.amount || "0"), 0);
  return Math.max(Number(totalAmount || "0") - issuedAmount, 0).toFixed(2);
}

function sumAmounts(rows: Array<{ amount: string }>) {
  return rows.reduce((sum, row) => sum + Number(row.amount || "0"), 0);
}

function formatAmountNumber(value: number) {
  return value.toFixed(2);
}

function normalizePositiveInteger(value: unknown, fallback: number) {
  const parsedValue = Number(value);
  return Number.isFinite(parsedValue) && parsedValue > 0 ? Math.floor(parsedValue) : fallback;
}

function resolveExpenseVoucherPaymentStatus(voucherNo: string, totalAmount: string) {
  return Number(calculateRemainingVoucherAmount(voucherNo, totalAmount)) > 0 ? "未付清" : "已付清";
}

function resolveInvoiceReceivableStatus(invoiceNo: string, totalAmount: string) {
  return Number(calculateRemainingReceivableAmount(invoiceNo, totalAmount)) > 0 ? "未结清" : "已结清";
}

function resolveInvoiceReceiptStatus(voucherNo: string, totalAmount: string) {
  return Number(calculateRemainingInvoiceReceiptAmount(voucherNo, totalAmount)) > 0 ? "未收齐" : "已收齐";
}

function resolveAcceptanceReceivableStatus(invoiceNo: string, totalAmount: string) {
  return Number(calculateRemainingReceivableAmount(invoiceNo, totalAmount)) > 0 ? "未结清" : "已结清";
}

function resolveReceiptReceivableStatus(invoiceNo: string, totalAmount: string) {
  return Number(calculateRemainingReceivableAmount(invoiceNo, totalAmount)) > 0 ? "未结清" : "已结清";
}

function validateAmountDoesNotExceedRemaining(label: string, amount: string, remainingAmount: string) {
  const numericAmount = Number(amount || "0");
  const numericRemainingAmount = Number(remainingAmount || "0");
  if (Number.isFinite(numericAmount) && Number.isFinite(numericRemainingAmount) && numericAmount > numericRemainingAmount) {
    throw new Error(`${label}不能超过剩余金额 ${remainingAmount}`);
  }
}

function resetPaymentForm() {
  paymentForm.paymentNo = "";
  paymentForm.vendorName = "";
  paymentForm.relatedVoucherNo = "";
  paymentForm.paymentDate = defaultDate;
  paymentForm.amount = "";
  paymentForm.note = "";
  paymentError.value = "";
}

function resetReceiptForm() {
  receiptForm.receiptNo = "";
  receiptForm.customerCode = "";
  receiptForm.relatedInvoiceNo = "";
  receiptForm.receiptDate = defaultDate;
  receiptForm.amount = "";
  receiptForm.note = "";
  receiptError.value = "";
}

function resetInvoiceReceiptForm() {
  invoiceReceiptForm.receiptNo = "";
  invoiceReceiptForm.vendorName = "";
  invoiceReceiptForm.relatedVoucherNo = "";
  invoiceReceiptForm.receiptDate = defaultDate;
  invoiceReceiptForm.amount = "";
  invoiceReceiptForm.note = "";
  invoiceReceiptError.value = "";
}

function resetInvoiceForm() {
  invoiceForm.invoiceNo = "";
  invoiceForm.salesOrderNo = "";
  invoiceForm.customerCode = "";
  invoiceForm.invoiceDate = defaultDate;
  invoiceForm.amount = "";
  invoiceForm.note = "";
  invoiceError.value = "";
}

function resetAcceptanceForm() {
  acceptanceForm.acceptanceNo = "";
  acceptanceForm.customerCode = "";
  acceptanceForm.relatedInvoiceNo = "";
  acceptanceForm.acceptanceDate = defaultDate;
  acceptanceForm.dueDate = defaultDate;
  acceptanceForm.amount = "";
  acceptanceForm.note = "";
  acceptanceError.value = "";
}

function resetReworkSettlementForm() {
  reworkSettlementForm.settlementNo = "";
  reworkSettlementForm.reworkNo = "";
  reworkSettlementForm.settlementDate = defaultDate;
  reworkSettlementForm.note = "";
  reworkSettlementError.value = "";
}

function applyPendingReworkCandidate(row: PendingReworkCandidate) {
  reworkSettlementForm.reworkNo = row.reworkNo;
  if (!reworkSettlementForm.note.trim()) {
    reworkSettlementForm.note = row.note ?? "";
  }
  reworkSettlementError.value = "";
}

async function loadWorkbench(options: { syncFromRoute?: boolean } = {}) {
  loading.value = true;
  try {
    if (options.syncFromRoute !== false) {
      syncPaymentsPageStateFromRoute();
      syncReceiptsPageStateFromRoute();
      syncInvoiceReceiptsPageStateFromRoute();
      syncInvoicesPageStateFromRoute();
      syncAcceptancesPageStateFromRoute();
      syncOrderProfitPageStateFromRoute();
      syncInvoiceLinkPageStateFromRoute();
      syncExpenseVoucherPageStateFromRoute();
      syncReworkSettlementPageStateFromRoute();
      syncPendingReworkCandidatesPageStateFromRoute();
      syncRawMaterialPurchasesPageStateFromRoute();
      syncGreigeFabricsPageStateFromRoute();
      syncDyeingProcessingsPageStateFromRoute();
      syncFinishingProcessingsPageStateFromRoute();
      syncCompositeProcessingsPageStateFromRoute();
    }
    const resolvedPeriod = period.value.trim() || new Date().getFullYear().toString();
    const selectedVoucherNo = typeof route.query.voucherNo === "string" ? route.query.voucherNo : selectedExpenseVoucherNo.value;
    if (options.syncFromRoute !== false) {
      syncVoucherLinkPageStateFromRoute();
    }
    const selectedInvoiceNoValue = typeof route.query.invoiceNo === "string" ? route.query.invoiceNo : selectedInvoiceNo.value;
    const [financeWorkbench, paymentsPage, expenseVouchersPage, receiptsPage, invoiceReceiptsPage, invoicesPage, acceptancesPage, orderProfitPage, reworkSettlementsPage, pendingReworkCandidatesPage, rawMaterialPurchasesPage, greigeFabricsPage, dyeingProcessingsPage, finishingProcessingsPage, compositeProcessingsPage, voucherLinksPage, invoiceLinksPage, salesWorkbench] = await Promise.all([
      fetchFinanceWorkbench(resolvedPeriod),
      fetchFinancePaymentsPage(resolvedPeriod, {
        page: paymentsCurrentPage.value,
        size: paymentsPageSize.value
      }),
      fetchFinanceExpenseVouchersPage(resolvedPeriod, {
        page: expenseVoucherCurrentPage.value,
        size: expenseVoucherPageSize.value
      }),
      fetchFinanceReceiptsPage(resolvedPeriod, {
        page: receiptsCurrentPage.value,
        size: receiptsPageSize.value
      }),
      fetchFinanceInvoiceReceiptsPage(resolvedPeriod, {
        page: invoiceReceiptsCurrentPage.value,
        size: invoiceReceiptsPageSize.value
      }),
      fetchFinanceInvoicesPage(resolvedPeriod, {
        page: invoicesCurrentPage.value,
        size: invoicesPageSize.value
      }),
      fetchFinanceAcceptancesPage(resolvedPeriod, {
        page: acceptancesCurrentPage.value,
        size: acceptancesPageSize.value
      }),
      fetchFinanceOrderProfitPage(resolvedPeriod, {
        page: orderProfitCurrentPage.value,
        size: orderProfitPageSize.value
      }),
      fetchFinanceReworkSettlementsPage(resolvedPeriod, {
        page: reworkSettlementCurrentPage.value,
        size: reworkSettlementPageSize.value
      }),
      fetchFinancePendingReworkCandidatesPage(resolvedPeriod, {
        page: pendingReworkCandidatesCurrentPage.value,
        size: pendingReworkCandidatesPageSize.value
      }),
      fetchFinanceRawMaterialPurchasesPage(resolvedPeriod, {
        page: rawMaterialPurchasesCurrentPage.value,
        size: rawMaterialPurchasesPageSize.value
      }),
      fetchFinanceGreigeFabricsPage(resolvedPeriod, {
        page: greigeFabricsCurrentPage.value,
        size: greigeFabricsPageSize.value
      }),
      fetchFinanceDyeingProcessingsPage(resolvedPeriod, {
        page: dyeingProcessingsCurrentPage.value,
        size: dyeingProcessingsPageSize.value
      }),
      fetchFinanceFinishingProcessingsPage(resolvedPeriod, {
        page: finishingProcessingsCurrentPage.value,
        size: finishingProcessingsPageSize.value
      }),
      fetchFinanceCompositeProcessingsPage(resolvedPeriod, {
        page: compositeProcessingsCurrentPage.value,
        size: compositeProcessingsPageSize.value
      }),
      selectedVoucherNo
        ? fetchFinanceVoucherLinksPage(resolvedPeriod, selectedVoucherNo, {
            page: voucherLinkCurrentPage.value,
            size: voucherLinkPageSize.value
          })
        : Promise.resolve({ items: [] as FinanceVoucherLinkRow[], page: 1, size: voucherLinkPageSize.value, total: 0, totalPages: 0 }),
      selectedInvoiceNoValue
        ? fetchFinanceInvoiceLinksPage(resolvedPeriod, selectedInvoiceNoValue, {
            page: invoiceLinkCurrentPage.value,
            size: invoiceLinkPageSize.value
          })
        : Promise.resolve({ items: [] as FinanceInvoiceLinkRow[], page: 1, size: invoiceLinkPageSize.value, total: 0, totalPages: 0 }),
      fetchSalesWorkbench().catch(() => ({ orders: [] as SalesWorkbenchOrder[] }))
    ]);
    workbench.value = {
      ...financeWorkbench,
      expenseVouchers: expenseVouchersPage.items,
      payments: paymentsPage.items,
      rawMaterialPurchases: rawMaterialPurchasesPage.items,
      greigeFabrics: greigeFabricsPage.items,
      dyeingProcessings: dyeingProcessingsPage.items,
      finishingProcessings: finishingProcessingsPage.items,
      compositeProcessings: compositeProcessingsPage.items,
      receipts: receiptsPage.items,
      invoiceReceipts: invoiceReceiptsPage.items,
      invoices: invoicesPage.items,
      acceptances: acceptancesPage.items,
      reworkSettlements: reworkSettlementsPage.items
    };
    paymentsTotal.value = paymentsPage.total;
    expenseVoucherTotal.value = expenseVouchersPage.total;
    receiptsTotal.value = receiptsPage.total;
    invoiceReceiptsTotal.value = invoiceReceiptsPage.total;
    invoicesTotal.value = invoicesPage.total;
    acceptancesTotal.value = acceptancesPage.total;
    orderProfitRows.value = orderProfitPage.items;
    orderProfitTotal.value = orderProfitPage.total;
    reworkSettlementTotal.value = reworkSettlementsPage.total;
    pendingReworkCandidates.value = pendingReworkCandidatesPage.items;
    pendingReworkCandidatesTotal.value = pendingReworkCandidatesPage.total;
    rawMaterialPurchasesTotal.value = rawMaterialPurchasesPage.total;
    greigeFabricsTotal.value = greigeFabricsPage.total;
    dyeingProcessingsTotal.value = dyeingProcessingsPage.total;
    finishingProcessingsTotal.value = finishingProcessingsPage.total;
    compositeProcessingsTotal.value = compositeProcessingsPage.total;
    voucherLinkRows.value = voucherLinksPage.items;
    voucherLinkTotal.value = voucherLinksPage.total;
    invoiceLinkRows.value = invoiceLinksPage.items;
    invoiceLinkTotal.value = invoiceLinksPage.total;
    salesWorkbenchOrders.value = salesWorkbench.orders ?? [];
    loadState.value = "live";
    period.value = workbench.value.internalAccountSummary.period;
    updateRoutePaymentsState();
    updateRouteReceiptsState();
    updateRouteInvoiceReceiptsState();
    updateRouteInvoicesState();
    updateRouteAcceptancesState();
    updateRouteExpenseVoucherPageState();
    updateRouteOrderProfitState();
    updateRouteReworkSettlementPageState();
    updateRoutePendingReworkCandidatesPageState();
    updateRouteRawMaterialPurchasesPageState();
    updateRouteGreigeFabricsPageState();
    updateRouteDyeingProcessingsPageState();
    updateRouteFinishingProcessingsPageState();
    updateRouteCompositeProcessingsPageState();
    updateRouteVoucherLinkState();
    updateRouteInvoiceLinkState();
  } catch {
    workbench.value = {
      ...emptyWorkbench,
      internalAccountSummary: {
        ...emptyWorkbench.internalAccountSummary,
        period: period.value.trim() || emptyWorkbench.internalAccountSummary.period
      }
    };
    paymentsTotal.value = 0;
    expenseVoucherTotal.value = 0;
    receiptsTotal.value = 0;
    invoiceReceiptsTotal.value = 0;
    invoicesTotal.value = 0;
    acceptancesTotal.value = 0;
    orderProfitRows.value = [];
    orderProfitTotal.value = 0;
    reworkSettlementTotal.value = 0;
    pendingReworkCandidates.value = [];
    pendingReworkCandidatesTotal.value = 0;
    rawMaterialPurchasesTotal.value = 0;
    greigeFabricsTotal.value = 0;
    dyeingProcessingsTotal.value = 0;
    finishingProcessingsTotal.value = 0;
    compositeProcessingsTotal.value = 0;
    voucherLinkRows.value = [];
    voucherLinkTotal.value = 0;
    invoiceLinkRows.value = [];
    invoiceLinkTotal.value = 0;
    salesWorkbenchOrders.value = [];
    loadState.value = "error";
  } finally {
    loading.value = false;
  }

  await focusReworkCandidateFromRoute();
}

function syncPaymentsPageStateFromRoute() {
  paymentsCurrentPage.value = normalizePositiveInteger(route.query.paymentPage, 1);
  paymentsPageSize.value = normalizePositiveInteger(route.query.paymentSize, 20);
}

function syncExpenseVoucherPageStateFromRoute() {
  expenseVoucherCurrentPage.value = normalizePositiveInteger(route.query.expenseVoucherPage, 1);
  expenseVoucherPageSize.value = normalizePositiveInteger(route.query.expenseVoucherSize, 20);
}

function updateRoutePaymentsState() {
  void router.replace({
    query: {
      ...route.query,
      paymentPage: String(paymentsCurrentPage.value),
      paymentSize: String(paymentsPageSize.value)
    }
  });
}

function updateRouteExpenseVoucherPageState() {
  void router.replace({
    query: {
      ...route.query,
      expenseVoucherPage: String(expenseVoucherCurrentPage.value),
      expenseVoucherSize: String(expenseVoucherPageSize.value)
    }
  });
}

function syncReceiptsPageStateFromRoute() {
  receiptsCurrentPage.value = normalizePositiveInteger(route.query.receiptPage, 1);
  receiptsPageSize.value = normalizePositiveInteger(route.query.receiptSize, 20);
}

function updateRouteReceiptsState() {
  void router.replace({
    query: {
      ...route.query,
      receiptPage: String(receiptsCurrentPage.value),
      receiptSize: String(receiptsPageSize.value)
    }
  });
}

function syncInvoiceReceiptsPageStateFromRoute() {
  invoiceReceiptsCurrentPage.value = normalizePositiveInteger(route.query.invoiceReceiptPage, 1);
  invoiceReceiptsPageSize.value = normalizePositiveInteger(route.query.invoiceReceiptSize, 20);
}

function updateRouteInvoiceReceiptsState() {
  void router.replace({
    query: {
      ...route.query,
      invoiceReceiptPage: String(invoiceReceiptsCurrentPage.value),
      invoiceReceiptSize: String(invoiceReceiptsPageSize.value)
    }
  });
}

function syncInvoicesPageStateFromRoute() {
  invoicesCurrentPage.value = normalizePositiveInteger(route.query.invoicePage, 1);
  invoicesPageSize.value = normalizePositiveInteger(route.query.invoiceSize, 20);
}

function updateRouteInvoicesState() {
  void router.replace({
    query: {
      ...route.query,
      invoicePage: String(invoicesCurrentPage.value),
      invoiceSize: String(invoicesPageSize.value)
    }
  });
}

function syncAcceptancesPageStateFromRoute() {
  acceptancesCurrentPage.value = normalizePositiveInteger(route.query.acceptancePage, 1);
  acceptancesPageSize.value = normalizePositiveInteger(route.query.acceptanceSize, 20);
}

function updateRouteAcceptancesState() {
  void router.replace({
    query: {
      ...route.query,
      acceptancePage: String(acceptancesCurrentPage.value),
      acceptanceSize: String(acceptancesPageSize.value)
    }
  });
}

function syncOrderProfitPageStateFromRoute() {
  orderProfitCurrentPage.value = normalizePositiveInteger(route.query.orderProfitPage, 1);
  orderProfitPageSize.value = normalizePositiveInteger(route.query.orderProfitSize, 20);
  selectedProfitOrderNo.value = typeof route.query.orderNo === "string" ? route.query.orderNo : "";
}

function syncReworkSettlementPageStateFromRoute() {
  reworkSettlementCurrentPage.value = normalizePositiveInteger(route.query.reworkSettlementPage, 1);
  reworkSettlementPageSize.value = normalizePositiveInteger(route.query.reworkSettlementSize, 20);
}

function syncPendingReworkCandidatesPageStateFromRoute() {
  pendingReworkCandidatesCurrentPage.value = normalizePositiveInteger(route.query.pendingReworkCandidatesPage, 1);
  pendingReworkCandidatesPageSize.value = normalizePositiveInteger(route.query.pendingReworkCandidatesSize, 20);
}

function syncRawMaterialPurchasesPageStateFromRoute() {
  rawMaterialPurchasesCurrentPage.value = normalizePositiveInteger(route.query.rawMaterialPurchasesPage, 1);
  rawMaterialPurchasesPageSize.value = normalizePositiveInteger(route.query.rawMaterialPurchasesSize, 20);
}

function syncGreigeFabricsPageStateFromRoute() {
  greigeFabricsCurrentPage.value = normalizePositiveInteger(route.query.greigeFabricsPage, 1);
  greigeFabricsPageSize.value = normalizePositiveInteger(route.query.greigeFabricsSize, 20);
}

function syncDyeingProcessingsPageStateFromRoute() {
  dyeingProcessingsCurrentPage.value = normalizePositiveInteger(route.query.dyeingProcessingsPage, 1);
  dyeingProcessingsPageSize.value = normalizePositiveInteger(route.query.dyeingProcessingsSize, 20);
}

function syncFinishingProcessingsPageStateFromRoute() {
  finishingProcessingsCurrentPage.value = normalizePositiveInteger(route.query.finishingProcessingsPage, 1);
  finishingProcessingsPageSize.value = normalizePositiveInteger(route.query.finishingProcessingsSize, 20);
}

function syncCompositeProcessingsPageStateFromRoute() {
  compositeProcessingsCurrentPage.value = normalizePositiveInteger(route.query.compositeProcessingsPage, 1);
  compositeProcessingsPageSize.value = normalizePositiveInteger(route.query.compositeProcessingsSize, 20);
}

function updateRouteOrderProfitState() {
  const nextQuery: Record<string, string> = {
    ...route.query,
    orderProfitPage: String(orderProfitCurrentPage.value),
    orderProfitSize: String(orderProfitPageSize.value)
  } as Record<string, string>;
  if (selectedProfitOrderNo.value.trim()) {
    nextQuery.orderNo = selectedProfitOrderNo.value.trim();
  } else {
    delete nextQuery.orderNo;
  }
  void router.replace({
    query: nextQuery
  });
}

function updateRouteReworkSettlementPageState() {
  void router.replace({
    query: {
      ...route.query,
      reworkSettlementPage: String(reworkSettlementCurrentPage.value),
      reworkSettlementSize: String(reworkSettlementPageSize.value)
    }
  });
}

function updateRoutePendingReworkCandidatesPageState() {
  void router.replace({
    query: {
      ...route.query,
      pendingReworkCandidatesPage: String(pendingReworkCandidatesCurrentPage.value),
      pendingReworkCandidatesSize: String(pendingReworkCandidatesPageSize.value)
    }
  });
}

function updateRouteRawMaterialPurchasesPageState() {
  void router.replace({
    query: {
      ...route.query,
      rawMaterialPurchasesPage: String(rawMaterialPurchasesCurrentPage.value),
      rawMaterialPurchasesSize: String(rawMaterialPurchasesPageSize.value)
    }
  });
}

function updateRouteGreigeFabricsPageState() {
  void router.replace({
    query: {
      ...route.query,
      greigeFabricsPage: String(greigeFabricsCurrentPage.value),
      greigeFabricsSize: String(greigeFabricsPageSize.value)
    }
  });
}

function updateRouteDyeingProcessingsPageState() {
  void router.replace({
    query: {
      ...route.query,
      dyeingProcessingsPage: String(dyeingProcessingsCurrentPage.value),
      dyeingProcessingsSize: String(dyeingProcessingsPageSize.value)
    }
  });
}

function updateRouteFinishingProcessingsPageState() {
  void router.replace({
    query: {
      ...route.query,
      finishingProcessingsPage: String(finishingProcessingsCurrentPage.value),
      finishingProcessingsSize: String(finishingProcessingsPageSize.value)
    }
  });
}

function updateRouteCompositeProcessingsPageState() {
  void router.replace({
    query: {
      ...route.query,
      compositeProcessingsPage: String(compositeProcessingsCurrentPage.value),
      compositeProcessingsSize: String(compositeProcessingsPageSize.value)
    }
  });
}

function syncVoucherLinkPageStateFromRoute() {
  voucherLinkCurrentPage.value = normalizePositiveInteger(route.query.voucherLinkPage, 1);
  voucherLinkPageSize.value = normalizePositiveInteger(route.query.voucherLinkSize, 20);
  selectedExpenseVoucherNo.value = typeof route.query.voucherNo === "string" ? route.query.voucherNo : selectedExpenseVoucherNo.value;
}

function updateRouteVoucherLinkState() {
  const nextQuery: Record<string, string> = {
    ...route.query,
    voucherLinkPage: String(voucherLinkCurrentPage.value),
    voucherLinkSize: String(voucherLinkPageSize.value)
  } as Record<string, string>;
  if (selectedExpenseVoucherNo.value.trim()) {
    nextQuery.voucherNo = selectedExpenseVoucherNo.value.trim();
  } else {
    delete nextQuery.voucherNo;
    delete nextQuery.voucherLinkPage;
    delete nextQuery.voucherLinkSize;
  }
  void router.replace({
    query: nextQuery
  });
}

function syncInvoiceLinkPageStateFromRoute() {
  invoiceLinkCurrentPage.value = normalizePositiveInteger(route.query.invoiceLinkPage, 1);
  invoiceLinkPageSize.value = normalizePositiveInteger(route.query.invoiceLinkSize, 20);
  selectedInvoiceNo.value = typeof route.query.invoiceNo === "string" ? route.query.invoiceNo : selectedInvoiceNo.value;
}

function updateRouteInvoiceLinkState() {
  const nextQuery: Record<string, string> = {
    ...route.query,
    invoiceLinkPage: String(invoiceLinkCurrentPage.value),
    invoiceLinkSize: String(invoiceLinkPageSize.value)
  } as Record<string, string>;
  if (selectedInvoiceNo.value.trim()) {
    nextQuery.invoiceNo = selectedInvoiceNo.value.trim();
  } else {
    delete nextQuery.invoiceNo;
    delete nextQuery.invoiceLinkPage;
    delete nextQuery.invoiceLinkSize;
  }
  void router.replace({
    query: nextQuery
  });
}

function handlePaymentsCurrentPageChange(page: number) {
  paymentsCurrentPage.value = page;
  updateRoutePaymentsState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleExpenseVoucherCurrentPageChange(page: number) {
  expenseVoucherCurrentPage.value = page;
  updateRouteExpenseVoucherPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handlePaymentsPageSizeChange(size: number) {
  paymentsPageSize.value = size;
  paymentsCurrentPage.value = 1;
  updateRoutePaymentsState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleExpenseVoucherPageSizeChange(size: number) {
  expenseVoucherPageSize.value = size;
  expenseVoucherCurrentPage.value = 1;
  updateRouteExpenseVoucherPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleReceiptsCurrentPageChange(page: number) {
  receiptsCurrentPage.value = page;
  updateRouteReceiptsState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleReceiptsPageSizeChange(size: number) {
  receiptsPageSize.value = size;
  receiptsCurrentPage.value = 1;
  updateRouteReceiptsState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleInvoiceReceiptsCurrentPageChange(page: number) {
  invoiceReceiptsCurrentPage.value = page;
  updateRouteInvoiceReceiptsState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleInvoiceReceiptsPageSizeChange(size: number) {
  invoiceReceiptsPageSize.value = size;
  invoiceReceiptsCurrentPage.value = 1;
  updateRouteInvoiceReceiptsState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleInvoicesCurrentPageChange(page: number) {
  invoicesCurrentPage.value = page;
  updateRouteInvoicesState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleInvoicesPageSizeChange(size: number) {
  invoicesPageSize.value = size;
  invoicesCurrentPage.value = 1;
  updateRouteInvoicesState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleAcceptancesCurrentPageChange(page: number) {
  acceptancesCurrentPage.value = page;
  updateRouteAcceptancesState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleAcceptancesPageSizeChange(size: number) {
  acceptancesPageSize.value = size;
  acceptancesCurrentPage.value = 1;
  updateRouteAcceptancesState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleOrderProfitCurrentPageChange(page: number) {
  orderProfitCurrentPage.value = page;
  updateRouteOrderProfitState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleOrderProfitPageSizeChange(size: number) {
  orderProfitPageSize.value = size;
  orderProfitCurrentPage.value = 1;
  updateRouteOrderProfitState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleReworkSettlementCurrentPageChange(page: number) {
  reworkSettlementCurrentPage.value = page;
  updateRouteReworkSettlementPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleReworkSettlementPageSizeChange(size: number) {
  reworkSettlementPageSize.value = size;
  reworkSettlementCurrentPage.value = 1;
  updateRouteReworkSettlementPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handlePendingReworkCandidatesCurrentPageChange(page: number) {
  pendingReworkCandidatesCurrentPage.value = page;
  updateRoutePendingReworkCandidatesPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handlePendingReworkCandidatesPageSizeChange(size: number) {
  pendingReworkCandidatesPageSize.value = size;
  pendingReworkCandidatesCurrentPage.value = 1;
  updateRoutePendingReworkCandidatesPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleRawMaterialPurchasesCurrentPageChange(page: number) {
  rawMaterialPurchasesCurrentPage.value = page;
  updateRouteRawMaterialPurchasesPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleRawMaterialPurchasesPageSizeChange(size: number) {
  rawMaterialPurchasesPageSize.value = size;
  rawMaterialPurchasesCurrentPage.value = 1;
  updateRouteRawMaterialPurchasesPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleGreigeFabricsCurrentPageChange(page: number) {
  greigeFabricsCurrentPage.value = page;
  updateRouteGreigeFabricsPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleGreigeFabricsPageSizeChange(size: number) {
  greigeFabricsPageSize.value = size;
  greigeFabricsCurrentPage.value = 1;
  updateRouteGreigeFabricsPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleDyeingProcessingsCurrentPageChange(page: number) {
  dyeingProcessingsCurrentPage.value = page;
  updateRouteDyeingProcessingsPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleDyeingProcessingsPageSizeChange(size: number) {
  dyeingProcessingsPageSize.value = size;
  dyeingProcessingsCurrentPage.value = 1;
  updateRouteDyeingProcessingsPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleFinishingProcessingsCurrentPageChange(page: number) {
  finishingProcessingsCurrentPage.value = page;
  updateRouteFinishingProcessingsPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleFinishingProcessingsPageSizeChange(size: number) {
  finishingProcessingsPageSize.value = size;
  finishingProcessingsCurrentPage.value = 1;
  updateRouteFinishingProcessingsPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleCompositeProcessingsCurrentPageChange(page: number) {
  compositeProcessingsCurrentPage.value = page;
  updateRouteCompositeProcessingsPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleCompositeProcessingsPageSizeChange(size: number) {
  compositeProcessingsPageSize.value = size;
  compositeProcessingsCurrentPage.value = 1;
  updateRouteCompositeProcessingsPageState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleVoucherLinkCurrentPageChange(page: number) {
  voucherLinkCurrentPage.value = page;
  updateRouteVoucherLinkState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleVoucherLinkPageSizeChange(size: number) {
  voucherLinkPageSize.value = size;
  voucherLinkCurrentPage.value = 1;
  updateRouteVoucherLinkState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleInvoiceLinkCurrentPageChange(page: number) {
  invoiceLinkCurrentPage.value = page;
  updateRouteInvoiceLinkState();
  void loadWorkbench({ syncFromRoute: false });
}

function handleInvoiceLinkPageSizeChange(size: number) {
  invoiceLinkPageSize.value = size;
  invoiceLinkCurrentPage.value = 1;
  updateRouteInvoiceLinkState();
  void loadWorkbench({ syncFromRoute: false });
}

function selectOrderProfit(orderNo: string) {
  selectedProfitOrderNo.value = orderNo;
  void router.push({
    path: "/finance/order-profit-detail",
    query: {
      ...route.query,
      orderProfitPage: String(orderProfitCurrentPage.value),
      orderProfitSize: String(orderProfitPageSize.value),
      orderNo
    }
  });
}

function selectExpenseVoucher(voucherNo: string) {
  selectedExpenseVoucherNo.value = voucherNo;
  selectedInvoiceNo.value = "";
  voucherLinkCurrentPage.value = 1;
  updateRouteVoucherLinkState();
  void loadWorkbench();
}

function clearExpenseVoucherSelection() {
  selectedExpenseVoucherNo.value = "";
  voucherLinkCurrentPage.value = 1;
  voucherLinkRows.value = [];
  voucherLinkTotal.value = 0;
  updateRouteVoucherLinkState();
}

function selectInvoiceLink(invoiceNo: string) {
  selectedInvoiceNo.value = invoiceNo;
  selectedExpenseVoucherNo.value = "";
  invoiceLinkCurrentPage.value = 1;
  updateRouteInvoiceLinkState();
  void loadWorkbench();
}

function clearInvoiceLinkSelection() {
  selectedInvoiceNo.value = "";
  invoiceLinkCurrentPage.value = 1;
  invoiceLinkRows.value = [];
  invoiceLinkTotal.value = 0;
  updateRouteInvoiceLinkState();
}

async function focusReworkCandidateFromRoute() {
  if (route.query.focus !== "pending-rework") {
    return;
  }

  if (pendingReworkCandidates.value.length === 0) {
    return;
  }
  const reworkNo = typeof route.query.reworkNo === "string" ? route.query.reworkNo : "";
  const batchNo = typeof route.query.batchNo === "string" ? route.query.batchNo : "";
  const keyword = typeof route.query.keyword === "string" ? route.query.keyword : "";
  const processType = typeof route.query.processType === "string" ? route.query.processType : "";
  const factory = typeof route.query.factory === "string" ? route.query.factory : "";
  const feeMin = typeof route.query.feeMin === "string" ? route.query.feeMin : "";
  const feeMax = typeof route.query.feeMax === "string" ? route.query.feeMax : "";
  const dateStart = typeof route.query.dateStart === "string" ? route.query.dateStart : "";
  const dateEnd = typeof route.query.dateEnd === "string" ? route.query.dateEnd : "";

  pendingReworkFilterKeyword.value = keyword;
  pendingReworkProcessFilter.value = processType || "ALL";
  pendingReworkFactoryFilter.value = factory || "ALL";
  pendingReworkProcessingFeeMin.value = feeMin;
  pendingReworkProcessingFeeMax.value = feeMax;
  pendingReworkInitiatedDateStart.value = dateStart;
  pendingReworkInitiatedDateEnd.value = dateEnd;

  if (reworkNo) {
    pendingReworkFilterKeyword.value = reworkNo;
    const matchedCandidate = pendingReworkCandidates.value.find((row) => row.reworkNo === reworkNo);
    if (matchedCandidate) {
      applyPendingReworkCandidate(matchedCandidate);
    } else {
      reworkSettlementForm.reworkNo = reworkNo;
    }
  } else if (batchNo) {
    pendingReworkFilterKeyword.value = batchNo;
    const matchedCandidate = pendingReworkCandidates.value.find((row) => row.batchNo === batchNo);
    if (matchedCandidate) {
      applyPendingReworkCandidate(matchedCandidate);
    }
  } else if (!reworkSettlementForm.reworkNo && pendingReworkCandidates.value.length > 0) {
    applyPendingReworkCandidate(pendingReworkCandidates.value[0]);
  }

  await nextTick();
  pendingReworkSectionRef.value?.scrollIntoView({ behavior: "smooth", block: "start" });
}

function syncPendingReworkFiltersToRoute() {
  if (route.query.focus !== "pending-rework") {
    return;
  }

  const nextQuery: Record<string, string> = {
    focus: "pending-rework"
  };

  const reworkNo = typeof route.query.reworkNo === "string" ? route.query.reworkNo.trim() : "";
  const batchNo = typeof route.query.batchNo === "string" ? route.query.batchNo.trim() : "";
  if (reworkNo) {
    nextQuery.reworkNo = reworkNo;
  }
  if (batchNo) {
    nextQuery.batchNo = batchNo;
  }

  const keyword = pendingReworkFilterKeyword.value.trim();
  if (keyword) {
    nextQuery.keyword = keyword;
  }
  if (pendingReworkProcessFilter.value !== "ALL") {
    nextQuery.processType = pendingReworkProcessFilter.value;
  }
  if (pendingReworkFactoryFilter.value !== "ALL") {
    nextQuery.factory = pendingReworkFactoryFilter.value;
  }
  if (pendingReworkProcessingFeeMin.value.trim()) {
    nextQuery.feeMin = pendingReworkProcessingFeeMin.value.trim();
  }
  if (pendingReworkProcessingFeeMax.value.trim()) {
    nextQuery.feeMax = pendingReworkProcessingFeeMax.value.trim();
  }
  if (pendingReworkInitiatedDateStart.value.trim()) {
    nextQuery.dateStart = pendingReworkInitiatedDateStart.value.trim();
  }
  if (pendingReworkInitiatedDateEnd.value.trim()) {
    nextQuery.dateEnd = pendingReworkInitiatedDateEnd.value.trim();
  }

  router.replace({
    query: nextQuery
  });
}

function openPendingReworkSourcePage() {
  const source = typeof route.query.source === "string" ? route.query.source : "";
  const orderNo = typeof route.query.orderNo === "string" ? route.query.orderNo : "";
  const taskNo = typeof route.query.taskNo === "string" ? route.query.taskNo : "";
  const releaseResult = pendingReworkReleaseFeedback.value?.result;
  const batchNo = releaseResult?.batchNo ?? (typeof route.query.batchNo === "string" ? route.query.batchNo : "");
  const releaseState = releaseResult?.releasedState ?? "";
  const releasedAvailableQty = releaseResult?.releasedAvailableQty ?? "";
  const releasedPendingReworkNo = releaseResult?.releasedPendingReworkNo ?? "";

  if (source === "delivery") {
    void router.push({
      path: "/delivery/available-batch-lots",
      query: buildFinanceReworkReturnQuery({
        orderNo,
        batchNo,
        releasedState: releaseState,
        releasedAvailableQty,
        releasedPendingReworkNo
      })
    });
    return;
  }

  if (source === "production") {
    void router.push({
      path: "/production/process-history",
      query: buildFinanceReworkReturnQuery({
        taskNo,
        orderNo,
        batchNo,
        releasedState: releaseState,
        releasedAvailableQty,
        releasedPendingReworkNo
      })
    });
    return;
  }

  if (source === "task-issuance") {
    void router.push({
      path: "/task-issuance/issued-records",
      query: buildFinanceReworkReturnQuery({
        orderNo,
        batchNo,
        releasedState: releaseState,
        releasedAvailableQty,
        releasedPendingReworkNo
      })
    });
  }
}

async function exportWorkbook() {
  exportingWorkbook.value = true;
  try {
    const workbook = await exportFinanceWorkbenchWorkbook(
      period.value.trim() || new Date().getFullYear().toString()
    );
    downloadWorkbook(workbook.fileName, workbook.blob);
    ElMessage.success(`已导出 ${workbook.fileName}`);
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    exportingWorkbook.value = false;
  }
}

async function exportReworkSettlementWorkbook() {
  exportingReworkSettlementWorkbook.value = true;
  try {
    const workbook = await exportFinanceReworkSettlementWorkbook(
      period.value.trim() || new Date().getFullYear().toString()
    );
    downloadWorkbook(workbook.fileName, workbook.blob);
    ElMessage.success(`已导出 ${workbook.fileName}`);
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    exportingReworkSettlementWorkbook.value = false;
  }
}

async function exportPaymentClearance() {
  exportingPaymentClearance.value = true;
  try {
    const workbook = await exportPaymentClearanceWorkbook(
      period.value.trim() || new Date().getFullYear().toString()
    );
    downloadWorkbook(workbook.fileName, workbook.blob);
    ElMessage.success(`已导出 ${workbook.fileName}`);
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    exportingPaymentClearance.value = false;
  }
}

async function printCostLedger() {
  printingCostLedger.value = true;
  try {
    const html = await fetchFinanceWorkbenchPrintHtml(
      period.value.trim() || new Date().getFullYear().toString()
    );
    openPrintWindow(html);
    ElMessage.success("已打开财务成本台账打印页");
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    printingCostLedger.value = false;
  }
}

async function printFinanceSummary() {
  printingFinanceSummary.value = true;
  try {
    const html = await fetchFinanceWorkbenchSummaryPrintHtml(
      period.value.trim() || new Date().getFullYear().toString()
    );
    openPrintWindow(html);
    ElMessage.success("已打开财务主台账打印页");
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    printingFinanceSummary.value = false;
  }
}

async function printInternalAccountSummary() {
  printingInternalAccountSummary.value = true;
  try {
    const html = await fetchFinanceInternalAccountSummaryPrintHtml(
      period.value.trim() || new Date().getFullYear().toString()
    );
    openPrintWindow(html);
    ElMessage.success("已打开内账汇总打印页");
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    printingInternalAccountSummary.value = false;
  }
}

async function printPaymentLedger() {
  printingPaymentLedger.value = true;
  try {
    const html = await fetchFinancePaymentPrintHtml(
      period.value.trim() || new Date().getFullYear().toString()
    );
    openPrintWindow(html);
    ElMessage.success("已打开付款台账打印页");
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    printingPaymentLedger.value = false;
  }
}

async function printInvoiceReceiptLedger() {
  printingInvoiceReceiptLedger.value = true;
  try {
    const html = await fetchFinanceInvoiceReceiptPrintHtml(
      period.value.trim() || new Date().getFullYear().toString()
    );
    openPrintWindow(html);
    ElMessage.success("已打开收票台账打印页");
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    printingInvoiceReceiptLedger.value = false;
  }
}

async function printReceiptLedger() {
  printingReceiptLedger.value = true;
  try {
    const html = await fetchFinanceReceiptPrintHtml(
      period.value.trim() || new Date().getFullYear().toString()
    );
    openPrintWindow(html);
    ElMessage.success("已打开收款台账打印页");
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    printingReceiptLedger.value = false;
  }
}

async function printInvoiceLedger() {
  printingInvoiceLedger.value = true;
  try {
    const html = await fetchFinanceInvoicePrintHtml(
      period.value.trim() || new Date().getFullYear().toString()
    );
    openPrintWindow(html);
    ElMessage.success("已打开开票台账打印页");
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    printingInvoiceLedger.value = false;
  }
}

async function printAcceptanceLedger() {
  printingAcceptanceLedger.value = true;
  try {
    const html = await fetchFinanceAcceptancePrintHtml(
      period.value.trim() || new Date().getFullYear().toString()
    );
    openPrintWindow(html);
    ElMessage.success("已打开承兑台账打印页");
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    printingAcceptanceLedger.value = false;
  }
}

async function printReworkSettlementLedger() {
  printingReworkSettlementLedger.value = true;
  try {
    const html = await fetchFinanceReworkSettlementPrintHtml(
      period.value.trim() || new Date().getFullYear().toString()
    );
    openPrintWindow(html);
    ElMessage.success("已打开返工核销台账打印页");
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    printingReworkSettlementLedger.value = false;
  }
}

async function printSelectedOrderProfitDetail() {
  if (!selectedOrderProfitDetail.value) {
    ElMessage.error("请先选择订单利润明细");
    return;
  }

  try {
    openPrintWindow(buildOrderProfitDetailPrintHtml(selectedOrderProfitDetail.value));
    ElMessage.success(`已打开 ${selectedOrderProfitDetail.value.orderNo} 利润明细打印页`);
  } catch (error) {
    ElMessage.error(readError(error));
  }
}

async function exportSelectedOrderProfitDetail() {
  if (!selectedOrderProfitDetail.value) {
    ElMessage.error("请先选择订单利润明细");
    return;
  }

  const row = selectedOrderProfitDetail.value;
  const csvContent = [
    ["项目", "说明", "金额"],
    ["收入", "订单开票金额汇总", row.revenue],
    ["成本", "原料 / 坯布 / 染色 / 后整理 / 复合加工合计", row.cost],
    ["费用", row.expenseSummary, row.expense],
    ["净利润", "收入 - 成本 - 费用", row.netProfit],
    ["已收款", "订单收款金额汇总", row.receiptAmount],
    ["已承兑", "订单承兑金额汇总", row.acceptanceAmount],
    ["剩余应收", "开票 - 收款 - 承兑", row.outstandingReceivable],
    ["原料成本", "成本拆分", row.rawMaterialCost],
    ["坯布成本", "成本拆分", row.greigeFabricCost],
    ["染色成本", "成本拆分", row.dyeingCost],
    ["后整理成本", "成本拆分", row.finishingCost],
    ["复合成本", "成本拆分", row.compositeCost],
    ["费用明细", "供应商明细", row.expenseVendors]
  ]
    .map((columns) => columns.map((column) => `"${String(column).replace(/"/g, "\"\"")}"`).join(","))
    .join("\n");

  downloadWorkbook(
    `${row.orderNo}-profit-detail.csv`,
    new Blob(["\uFEFF", csvContent], { type: "text/csv;charset=utf-8;" })
  );
  ElMessage.success(`已导出 ${row.orderNo}-profit-detail.csv`);
}

function openInvoiceReceiptImportDialog() {
  invoiceReceiptImportInputRef.value?.click();
}

function openInternalPaymentImportDialog() {
  internalPaymentImportInputRef.value?.click();
}

function openRawMaterialPurchaseImportDialog() {
  rawMaterialPurchaseImportInputRef.value?.click();
}

function openGreigeFabricImportDialog() {
  greigeFabricImportInputRef.value?.click();
}

function openDyeingProcessingImportDialog() {
  dyeingProcessingImportInputRef.value?.click();
}

function openFinishingProcessingImportDialog() {
  finishingProcessingImportInputRef.value?.click();
}

function openCompositeProcessingImportDialog() {
  compositeProcessingImportInputRef.value?.click();
}

function openInternalReceiptImportDialog() {
  internalReceiptImportInputRef.value?.click();
}

function openInternalAcceptanceImportDialog() {
  internalAcceptanceImportInputRef.value?.click();
}

function openPaymentClearanceImportDialog() {
  paymentClearanceImportInputRef.value?.click();
}

async function handleInternalPaymentImportChange(event: Event) {
  const input = event.target as HTMLInputElement;
  const file = input.files?.[0];
  if (!file) {
    return;
  }

  importingInternalPayments.value = true;
  try {
    const result = await importFinanceInternalAccountPayments(file);
    ElMessage.success(
      `已导入 ${result.importedPayments} 条付款历史，跳过 ${result.skippedRows} 条记录`
    );
    await loadWorkbench();
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    importingInternalPayments.value = false;
    input.value = "";
  }
}

async function handleRawMaterialPurchaseImportChange(event: Event) {
  const input = event.target as HTMLInputElement;
  const file = input.files?.[0];
  if (!file) {
    return;
  }

  importingRawMaterialPurchases.value = true;
  try {
    const result = await importFinanceInternalAccountRawMaterialPurchases(file);
    ElMessage.success(
      `已导入 ${result.importedPurchases} 条原料采购历史，跳过 ${result.skippedRows} 条记录`
    );
    await loadWorkbench();
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    importingRawMaterialPurchases.value = false;
    input.value = "";
  }
}

async function handleGreigeFabricImportChange(event: Event) {
  const input = event.target as HTMLInputElement;
  const file = input.files?.[0];
  if (!file) {
    return;
  }

  importingGreigeFabrics.value = true;
  try {
    const result = await importFinanceInternalAccountGreigeFabrics(file);
    ElMessage.success(
      `已导入 ${result.importedRecords} 条坯布历史，跳过 ${result.skippedRows} 条记录`
    );
    await loadWorkbench();
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    importingGreigeFabrics.value = false;
    input.value = "";
  }
}

async function handleDyeingProcessingImportChange(event: Event) {
  const input = event.target as HTMLInputElement;
  const file = input.files?.[0];
  if (!file) {
    return;
  }

  importingDyeingProcessings.value = true;
  try {
    const result = await importFinanceInternalAccountDyeingProcessings(file);
    ElMessage.success(
      `已导入 ${result.importedRecords} 条染色加工历史，跳过 ${result.skippedRows} 条记录`
    );
    await loadWorkbench();
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    importingDyeingProcessings.value = false;
    input.value = "";
  }
}

async function handleFinishingProcessingImportChange(event: Event) {
  const input = event.target as HTMLInputElement;
  const file = input.files?.[0];
  if (!file) {
    return;
  }

  importingFinishingProcessings.value = true;
  try {
    const result = await importFinanceInternalAccountFinishingProcessings(file);
    ElMessage.success(
      `已导入 ${result.importedRecords} 条后整理加工历史，跳过 ${result.skippedRows} 条记录`
    );
    await loadWorkbench();
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    importingFinishingProcessings.value = false;
    input.value = "";
  }
}

async function handleCompositeProcessingImportChange(event: Event) {
  const input = event.target as HTMLInputElement;
  const file = input.files?.[0];
  if (!file) {
    return;
  }

  importingCompositeProcessings.value = true;
  try {
    const result = await importFinanceInternalAccountCompositeProcessings(file);
    ElMessage.success(
      `已导入 ${result.importedRecords} 条复合加工历史，跳过 ${result.skippedRows} 条记录`
    );
    await loadWorkbench();
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    importingCompositeProcessings.value = false;
    input.value = "";
  }
}

async function handleInternalReceiptImportChange(event: Event) {
  const input = event.target as HTMLInputElement;
  const file = input.files?.[0];
  if (!file) {
    return;
  }

  importingInternalReceipts.value = true;
  try {
    const result = await importFinanceInternalAccountReceipts(file);
    ElMessage.success(
      `已导入 ${result.importedReceipts} 条收款历史，跳过 ${result.skippedRows} 条记录`
    );
    await loadWorkbench();
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    importingInternalReceipts.value = false;
    input.value = "";
  }
}

async function handleInternalAcceptanceImportChange(event: Event) {
  const input = event.target as HTMLInputElement;
  const file = input.files?.[0];
  if (!file) {
    return;
  }

  importingInternalAcceptances.value = true;
  try {
    const result = await importFinanceInternalAccountAcceptances(file);
    ElMessage.success(
      `已导入 ${result.importedAcceptances} 条承兑历史，跳过 ${result.skippedRows} 条记录`
    );
    await loadWorkbench();
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    importingInternalAcceptances.value = false;
    input.value = "";
  }
}

async function handlePaymentClearanceImportChange(event: Event) {
  const input = event.target as HTMLInputElement;
  const file = input.files?.[0];
  if (!file) {
    return;
  }

  importingPaymentClearances.value = true;
  try {
    const result = await importFinancePaymentClearances(file);
    ElMessage.success(
      `已导入 ${result.importedVouchers} 条费用、${result.importedPayments} 条付款、${result.importedReceipts} 条收票历史，跳过 ${result.skippedRows} 条记录`
    );
    await loadWorkbench();
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    importingPaymentClearances.value = false;
    input.value = "";
  }
}

async function handleInvoiceReceiptImportChange(event: Event) {
  const input = event.target as HTMLInputElement;
  const file = input.files?.[0];
  if (!file) {
    return;
  }

  importingInvoiceReceipts.value = true;
  try {
    const result = await importFinanceInvoiceReceipts(file);
    ElMessage.success(
      `已导入 ${result.importedReceipts} 条收票历史，跳过 ${result.skippedRows} 条记录`
    );
    await loadWorkbench();
  } catch (error) {
    ElMessage.error(readError(error));
  } finally {
    importingInvoiceReceipts.value = false;
    input.value = "";
  }
}

async function submitPayment() {
  paymentError.value = "";

  let payload;
  try {
    payload = buildFinancePaymentSubmission(paymentForm);
    validateAmountDoesNotExceedRemaining("付款金额", payload.amount, paymentFormRemainingAmount.value);
  } catch (error) {
    const message = readError(error);
    paymentError.value = message;
    ElMessage.error(message);
    return;
  }

  submitting.payment = true;
  try {
    await createFinancePayment(payload);
    ElMessage.success("付款记录已登记");
    resetPaymentForm();
    await loadWorkbench();
  } catch (error) {
    const message = readError(error);
    paymentError.value = message;
    ElMessage.error(message);
  } finally {
    submitting.payment = false;
  }
}

async function submitReceipt() {
  receiptError.value = "";

  let payload;
  try {
    payload = buildFinanceReceiptSubmission(receiptForm);
    validateAmountDoesNotExceedRemaining("收款金额", payload.amount, receiptFormRemainingAmount.value);
  } catch (error) {
    const message = readError(error);
    receiptError.value = message;
    ElMessage.error(message);
    return;
  }

  submitting.receipt = true;
  try {
    await createFinanceReceipt(payload);
    ElMessage.success("收款记录已登记");
    resetReceiptForm();
    await loadWorkbench();
  } catch (error) {
    const message = readError(error);
    receiptError.value = message;
    ElMessage.error(message);
  } finally {
    submitting.receipt = false;
  }
}

async function submitInvoiceReceipt() {
  invoiceReceiptError.value = "";

  let payload;
  try {
    payload = buildFinanceInvoiceReceiptSubmission(invoiceReceiptForm);
    validateAmountDoesNotExceedRemaining("收票金额", payload.amount, invoiceReceiptFormRemainingAmount.value);
  } catch (error) {
    const message = readError(error);
    invoiceReceiptError.value = message;
    ElMessage.error(message);
    return;
  }

  submitting.invoiceReceipt = true;
  try {
    await createFinanceInvoiceReceipt(payload);
    ElMessage.success("收票记录已登记");
    resetInvoiceReceiptForm();
    await loadWorkbench();
  } catch (error) {
    const message = readError(error);
    invoiceReceiptError.value = message;
    ElMessage.error(message);
  } finally {
    submitting.invoiceReceipt = false;
  }
}

async function submitInvoice() {
  invoiceError.value = "";

  let payload;
  try {
    payload = buildFinanceInvoiceSubmission(invoiceForm);
    validateAmountDoesNotExceedRemaining("开票金额", payload.amount, invoiceFormRemainingAmount.value);
  } catch (error) {
    const message = readError(error);
    invoiceError.value = message;
    ElMessage.error(message);
    return;
  }

  submitting.invoice = true;
  try {
    await createFinanceInvoice(payload);
    ElMessage.success("开票记录已登记");
    resetInvoiceForm();
    await loadWorkbench();
  } catch (error) {
    const message = readError(error);
    invoiceError.value = message;
    ElMessage.error(message);
  } finally {
    submitting.invoice = false;
  }
}

async function submitAcceptance() {
  acceptanceError.value = "";

  let payload;
  try {
    payload = buildFinanceAcceptanceSubmission(acceptanceForm);
    validateAmountDoesNotExceedRemaining("承兑金额", payload.amount, acceptanceFormRemainingAmount.value);
  } catch (error) {
    const message = readError(error);
    acceptanceError.value = message;
    ElMessage.error(message);
    return;
  }

  submitting.acceptance = true;
  try {
    await createFinanceAcceptance(payload);
    ElMessage.success("承兑记录已登记");
    resetAcceptanceForm();
    await loadWorkbench();
  } catch (error) {
    const message = readError(error);
    acceptanceError.value = message;
    ElMessage.error(message);
  } finally {
    submitting.acceptance = false;
  }
}

async function submitReworkSettlement() {
  reworkSettlementError.value = "";
  pendingReworkReleaseFeedback.value = null;

  let payload;
  try {
    payload = buildFinanceReworkSettlementSubmission(reworkSettlementForm);
  } catch (error) {
    const message = readError(error);
    reworkSettlementError.value = message;
    ElMessage.error(message);
    return;
  }

  submitting.reworkSettlement = true;
  try {
    await createFinanceReworkSettlement(payload);
    ElMessage.success("返工核销记录已登记");
    resetReworkSettlementForm();
    await loadWorkbench();
    await refreshPendingReworkReleaseFeedback([payload.reworkNo]);
  } catch (error) {
    const message = readError(error);
    reworkSettlementError.value = message;
    ElMessage.error(message);
  } finally {
    submitting.reworkSettlement = false;
  }
}

async function submitSelectedPendingReworksBatch() {
  if (selectedPendingReworkNos.value.length === 0) {
    ElMessage.error("请先选择待核销返工候选");
    return;
  }

  submitting.reworkSettlement = true;
  pendingReworkBatchSettlementResult.value = null;
  pendingReworkReleaseFeedback.value = null;

  let successCount = 0;
  let failedCount = 0;
  const failedItems: Array<{ reworkNo: string; message: string; note: string }> = [];
  const succeededReworkNos: string[] = [];

  try {
    for (const reworkNo of selectedPendingReworkNos.value) {
      const candidate = pendingReworkCandidates.value.find((row) => row.reworkNo === reworkNo);
      if (!candidate) {
        failedCount += 1;
        failedItems.push({ reworkNo, message: "候选不存在", note: reworkSettlementForm.note.trim() || "批量返工核销" });
        continue;
      }

      try {
        await createFinanceReworkSettlement({
          settlementNo: undefined,
          reworkNo: candidate.reworkNo,
          settlementDate: reworkSettlementForm.settlementDate,
          note: reworkSettlementForm.note.trim() || candidate.note || "批量返工核销"
        });
        successCount += 1;
        succeededReworkNos.push(candidate.reworkNo);
      } catch (error) {
        failedCount += 1;
        failedItems.push({
          reworkNo,
          message: readError(error),
          note: reworkSettlementForm.note.trim() || candidate.note || "批量返工核销"
        });
      }
    }

    pendingReworkBatchFailedItems.value = failedItems;
    pendingReworkBatchSettlementResult.value = {
      message: failedCount > 0 ? "部分候选核销成功，请复核失败项" : "已完成批量返工核销",
      successCount,
      failedCount
    };

    if (successCount > 0) {
      ElMessage.success("返工批量核销已执行");
    }
    if (failedCount > 0) {
      ElMessage.error("部分返工候选核销失败");
    }

    selectedPendingReworkNos.value = [];
    if (successCount > 0) {
      await loadWorkbench();
      await refreshPendingReworkReleaseFeedback(succeededReworkNos);
    }
  } finally {
    submitting.reworkSettlement = false;
  }
}

async function retryPendingReworkBatchFailures() {
  if (pendingReworkBatchFailedItems.value.length === 0) {
    return;
  }

  submitting.reworkSettlement = true;
  pendingReworkReleaseFeedback.value = null;
  let successCount = 0;
  let failedCount = 0;
  const failedItems: Array<{ reworkNo: string; message: string; note: string }> = [];
  const succeededReworkNos: string[] = [];

  try {
    for (const item of pendingReworkBatchFailedItems.value) {
      try {
        await createFinanceReworkSettlement({
          settlementNo: undefined,
          reworkNo: item.reworkNo,
          settlementDate: reworkSettlementForm.settlementDate,
          note: item.note
        });
        successCount += 1;
        succeededReworkNos.push(item.reworkNo);
      } catch (error) {
        failedCount += 1;
        failedItems.push({
          reworkNo: item.reworkNo,
          message: readError(error),
          note: item.note
        });
      }
    }

    pendingReworkBatchFailedItems.value = failedItems;
    pendingReworkBatchSettlementResult.value = {
      message: failedCount > 0 ? "失败项仍有未核销记录，请继续重试" : "失败项已全部核销完成",
      successCount,
      failedCount
    };

    if (successCount > 0) {
      ElMessage.success("失败项重试已执行");
      await loadWorkbench();
      await refreshPendingReworkReleaseFeedback(succeededReworkNos);
    }
    if (failedCount > 0) {
      ElMessage.error("仍有失败项未核销成功");
    }
  } finally {
    submitting.reworkSettlement = false;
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

function buildReleaseFeedbackDetail(batchLot: DeliveryWorkbenchBatchLot) {
  const pendingReworkQty = Number(batchLot.pendingReworkQty || "0");
  if (pendingReworkQty > 0) {
    return `${batchLot.batchNo} 仍存在返工占用，待复核返工 ${batchLot.pendingReworkNo || "未知"}，当前可发数量 ${batchLot.availableQty}`;
  }
  return `${batchLot.batchNo} 已解除返工占用，可发数量 ${batchLot.availableQty}`;
}

async function refreshPendingReworkReleaseFeedback(reworkNos: string[]) {
  const source = typeof route.query.source === "string" ? route.query.source : "";
  const batchNo = typeof route.query.batchNo === "string" ? route.query.batchNo.trim() : "";

  if (reworkNos.length === 0) {
    pendingReworkReleaseFeedback.value = null;
    persistFinanceReworkReturnResult(null);
    return;
  }

  if (source !== "delivery" && source !== "task-issuance" && !batchNo) {
    pendingReworkReleaseFeedback.value = {
      message: "核销已完成，请回来源页继续复核释放结果",
      details: [],
      result: null
    };
    persistFinanceReworkReturnResult(null);
    return;
  }

  if (source === "production") {
    pendingReworkReleaseFeedback.value = {
      message: "核销已完成，请回来源页继续复核释放结果",
      details: [],
      result: null
    };
    persistFinanceReworkReturnResult(null);
    return;
  }

  try {
    const deliveryWorkbench = await fetchDeliveryWorkbench();
    const targetBatchLots = deliveryWorkbench.availableBatchLots.filter((lot) =>
      batchNo ? lot.batchNo === batchNo : reworkNos.includes(lot.pendingReworkNo)
    );

    if (targetBatchLots.length === 0) {
      pendingReworkReleaseFeedback.value = {
        message: "已完成核销，目标缸号当前已解除返工占用",
        details: batchNo ? [`${batchNo} 已解除返工占用`] : ["目标返工当前已解除占用"],
        result: batchNo
          ? {
              batchNo,
              releasedState: "RELEASED",
              releasedAvailableQty: "",
              releasedPendingReworkNo: ""
            }
          : null
      };
      if (batchNo) {
        persistFinanceReworkReturnResult({
          orderNo: typeof route.query.orderNo === "string" ? route.query.orderNo : undefined,
          taskNo: typeof route.query.taskNo === "string" ? route.query.taskNo : undefined,
          batchNo,
          releasedState: "RELEASED",
          releasedAvailableQty: "",
          releasedPendingReworkNo: ""
        });
      }
      return;
    }

    const details = targetBatchLots.map(buildReleaseFeedbackDetail);
    const hasPendingHold = targetBatchLots.some((lot) => Number(lot.pendingReworkQty || "0") > 0);
    const focusedLot = batchNo
      ? targetBatchLots.find((lot) => lot.batchNo === batchNo) ?? targetBatchLots[0]
      : targetBatchLots[0];
    pendingReworkReleaseFeedback.value = {
      message: hasPendingHold ? "部分返工仍占用可发数量，请回来源页继续复核" : "已完成核销，返工占用已解除",
      details,
      result: focusedLot
        ? {
            batchNo: focusedLot.batchNo,
            releasedState: Number(focusedLot.pendingReworkQty || "0") > 0 ? "PENDING" : "RELEASED",
            releasedAvailableQty: focusedLot.availableQty,
            releasedPendingReworkNo: focusedLot.pendingReworkNo || ""
          }
        : null
    };
    if (focusedLot) {
      persistFinanceReworkReturnResult({
        orderNo: typeof route.query.orderNo === "string" ? route.query.orderNo : undefined,
        taskNo: typeof route.query.taskNo === "string" ? route.query.taskNo : undefined,
        batchNo: focusedLot.batchNo,
        releasedState: Number(focusedLot.pendingReworkQty || "0") > 0 ? "PENDING" : "RELEASED",
        releasedAvailableQty: focusedLot.availableQty,
        releasedPendingReworkNo: focusedLot.pendingReworkNo || ""
      });
    }
  } catch {
    pendingReworkReleaseFeedback.value = {
      message: "核销已完成，请回来源页继续复核释放结果",
      details: [],
      result: null
    };
    persistFinanceReworkReturnResult(null);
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

function buildOrderProfitDetailPrintHtml(row: NonNullable<typeof selectedOrderProfitDetail.value>) {
  return `<!doctype html>
<html lang="zh-CN">
  <head>
    <meta charset="utf-8" />
    <title>${row.orderNo} 利润明细</title>
    <style>
      body { font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif; padding: 24px; color: #111827; }
      h1 { margin: 0 0 8px; font-size: 24px; }
      p { margin: 0 0 16px; color: #4b5563; }
      table { width: 100%; border-collapse: collapse; }
      th, td { border: 1px solid #d1d5db; padding: 10px 12px; text-align: left; vertical-align: top; }
      th { background: #f3f4f6; }
    </style>
  </head>
  <body>
    <h1>${row.orderNo} 利润明细</h1>
    <p>客户：${row.customerCode}</p>
    <table>
      <thead>
        <tr><th>项目</th><th>说明</th><th>金额</th></tr>
      </thead>
      <tbody>
        <tr><td>收入</td><td>订单开票金额汇总</td><td>${row.revenue}</td></tr>
        <tr><td>成本</td><td>原料 / 坯布 / 染色 / 后整理 / 复合加工合计</td><td>${row.cost}</td></tr>
        <tr><td>费用</td><td>${row.expenseSummary}</td><td>${row.expense}</td></tr>
        <tr><td>净利润</td><td>收入 - 成本 - 费用</td><td>${row.netProfit}</td></tr>
        <tr><td>回款进度</td><td>已收款 / 已承兑 / 剩余应收</td><td>${row.receiptAmount} / ${row.acceptanceAmount} / ${row.outstandingReceivable}</td></tr>
        <tr><td>成本拆分</td><td>原料 / 坯布 / 染色 / 后整理 / 复合</td><td>${row.rawMaterialCost} / ${row.greigeFabricCost} / ${row.dyeingCost} / ${row.finishingCost} / ${row.compositeCost}</td></tr>
        <tr><td>费用明细</td><td colspan="2">${row.expenseVendors}</td></tr>
      </tbody>
    </table>
  </body>
</html>`;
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

async function loadCustomers() {
  try {
    customers.value = await fetchCustomers();
  } catch {
    customers.value = [];
  }
}

onMounted(() => {
  void loadWorkbench();
  void loadCustomers();
});

watch(
  () => paymentForm.relatedVoucherNo,
  (voucherNo) => {
    if (voucherNo) {
      applyVoucherSelectionToPaymentForm(voucherNo);
    }
  }
);

watch(
  () => invoiceReceiptForm.relatedVoucherNo,
  (voucherNo) => {
    if (voucherNo) {
      applyVoucherSelectionToInvoiceReceiptForm(voucherNo);
    }
  }
);

watch(
  () => receiptForm.relatedInvoiceNo,
  (invoiceNo) => {
    if (invoiceNo) {
      applyInvoiceSelectionToReceiptForm(invoiceNo);
    }
  }
);

watch(
  () => acceptanceForm.relatedInvoiceNo,
  (invoiceNo) => {
    if (invoiceNo) {
      applyInvoiceSelectionToAcceptanceForm(invoiceNo);
    }
  }
);

watch(
  () => invoiceForm.salesOrderNo,
  (orderNo) => {
    if (orderNo) {
      applySalesOrderSelectionToInvoiceForm(orderNo);
    }
  }
);

watch(
  () => route.fullPath,
  () => {
    void focusReworkCandidateFromRoute();
  }
);

watch(
  () => selectedOrderProfitDetail.value?.orderNo ?? "",
  (orderNo) => {
    if (!orderNo) {
      return;
    }
    if (selectedProfitOrderNo.value !== orderNo) {
      selectedProfitOrderNo.value = orderNo;
      return;
    }
    updateRouteOrderProfitState();
  }
);

watch(
  [
    pendingReworkFilterKeyword,
    pendingReworkProcessFilter,
    pendingReworkFactoryFilter,
    pendingReworkProcessingFeeMin,
    pendingReworkProcessingFeeMax,
    pendingReworkInitiatedDateStart,
    pendingReworkInitiatedDateEnd
  ],
  () => {
    syncPendingReworkFiltersToRoute();
  }
);
</script>

<style scoped>
.hidden-file-input {
  display: none;
}

.is-focused {
  background: rgba(59, 130, 246, 0.08);
}
</style>
