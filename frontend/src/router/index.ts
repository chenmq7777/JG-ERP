import { createRouter, createWebHistory } from "vue-router";
import { canAccessRoute } from "../auth/access";
import { useAuthStore } from "../stores/auth";
import { pinia } from "../stores/pinia";

const authenticatedMeta = (title: string, permissionCodes: string[], moduleKey: string) => ({
  requiresAuth: true,
  permissionCodes,
  title,
  moduleKey
});

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: "/login",
      component: () => import("../views/AuthView.vue"),
      meta: { guestOnly: true, requiresAuth: false, title: "登录" }
    },
    {
      path: "/",
      redirect: "/overview"
    },
    {
      path: "/overview",
      component: () => import("../views/DashboardView.vue"),
      meta: authenticatedMeta("经营总览", ["dashboard:route"], "dashboard")
    },
    {
      path: "/sales",
      redirect: "/sales/overview",
      children: [
        {
          path: "overview",
          component: () => import("../views/SalesOrdersView.vue"),
          meta: authenticatedMeta("销售订单", ["sales-order:route"], "sales")
        },
        {
          path: "orders",
          component: () => import("../views/SalesOrdersView.vue"),
          meta: authenticatedMeta("订单执行列表", ["sales-order:route"], "sales")
        },
        {
          path: "create",
          component: () => import("../views/SalesOrdersView.vue"),
          meta: authenticatedMeta("新建订单", ["sales-order:route"], "sales")
        },
        {
          path: "task-collaboration",
          component: () => import("../views/SalesOrdersView.vue"),
          meta: authenticatedMeta("任务下达协同", ["sales-order:route"], "sales")
        }
      ]
    },
    {
      path: "/task-issuance",
      redirect: "/task-issuance/overview",
      children: [
        {
          path: "overview",
          component: () => import("../views/TaskIssuanceView.vue"),
          meta: authenticatedMeta("任务下达", ["production-assignment:route"], "task-issuance")
        },
        {
          path: "pending-loss-review",
          component: () => import("../views/TaskIssuanceView.vue"),
          meta: authenticatedMeta("待核损耗订单", ["production-assignment:route"], "task-issuance")
        },
        {
          path: "ready-to-issue",
          component: () => import("../views/TaskIssuanceView.vue"),
          meta: authenticatedMeta("已核损耗待下达", ["production-assignment:route"], "task-issuance")
        },
        {
          path: "demands",
          component: () => import("../views/TaskIssuanceView.vue"),
          meta: authenticatedMeta("缺口明细", ["production-assignment:route"], "task-issuance")
        },
        {
          path: "issued-records",
          component: () => import("../views/TaskIssuanceView.vue"),
          meta: authenticatedMeta("已下达记录", ["production-assignment:route"], "task-issuance")
        },
        {
          path: "assignment-detail",
          component: () => import("../views/TaskIssuanceView.vue"),
          meta: authenticatedMeta("下达详情", ["production-assignment:route"], "task-issuance")
        },
        {
          path: "order-context",
          component: () => import("../views/TaskIssuanceView.vue"),
          meta: authenticatedMeta("订单上下文", ["production-assignment:route"], "task-issuance")
        },
        {
          path: "register-loss-review",
          component: () => import("../views/TaskIssuanceView.vue"),
          meta: authenticatedMeta("登记老板核损耗", ["production-assignment:route"], "task-issuance")
        },
        {
          path: "create-assignment",
          component: () => import("../views/TaskIssuanceView.vue"),
          meta: authenticatedMeta("正式下达生产任务", ["production-assignment:route"], "task-issuance")
        }
      ]
    },
    {
      path: "/production",
      redirect: "/production/overview",
      children: [
        {
          path: "overview",
          component: () => import("../views/ProductionBoardView.vue"),
          meta: authenticatedMeta("生产跟单", ["production-task:route"], "production")
        },
        {
          path: "tasks",
          component: () => import("../views/ProductionBoardView.vue"),
          meta: authenticatedMeta("生产任务", ["production-task:route"], "production")
        },
        {
          path: "process-stages",
          component: () => import("../views/ProductionBoardView.vue"),
          meta: authenticatedMeta("工序阶段", ["production-task:route"], "production")
        },
        {
          path: "process-history",
          component: () => import("../views/ProductionBoardView.vue"),
          meta: authenticatedMeta("工序历史", ["production-task:route"], "production")
        },
        {
          path: "create-process-report",
          component: () => import("../views/ProductionBoardView.vue"),
          meta: authenticatedMeta("新增工序上报", ["production-task:route"], "production")
        }
      ]
    },
    {
      path: "/inventory",
      redirect: "/inventory/overview",
      children: [
        {
          path: "overview",
          component: () => import("../views/InventoryView.vue"),
          meta: authenticatedMeta("仓库质检", ["inventory:route"], "inventory")
        },
        {
          path: "pending-tasks",
          component: () => import("../views/InventoryView.vue"),
          meta: authenticatedMeta("待收货生产任务", ["inventory:route"], "inventory")
        },
        {
          path: "pending-quality-checks",
          component: () => import("../views/InventoryView.vue"),
          meta: authenticatedMeta("待入库质检记录", ["inventory:route"], "inventory")
        },
        {
          path: "inbounds",
          component: () => import("../views/InventoryView.vue"),
          meta: authenticatedMeta("正式入库记录", ["inventory:route"], "inventory")
        },
        {
          path: "create-quality-check",
          component: () => import("../views/InventoryView.vue"),
          meta: authenticatedMeta("登记质检", ["inventory:route"], "inventory")
        },
        {
          path: "create-inbound",
          component: () => import("../views/InventoryView.vue"),
          meta: authenticatedMeta("登记正式入库", ["inventory:route"], "inventory")
        }
      ]
    },
    {
      path: "/delivery",
      redirect: "/delivery/overview",
      children: [
        {
          path: "overview",
          component: () => import("../views/DeliveryWorkbenchView.vue"),
          meta: authenticatedMeta("理单发货", ["delivery:route"], "delivery")
        },
        {
          path: "planning-orders",
          component: () => import("../views/DeliveryWorkbenchView.vue"),
          meta: authenticatedMeta("待理单订单", ["delivery:route"], "delivery")
        },
        {
          path: "demands",
          component: () => import("../views/DeliveryWorkbenchView.vue"),
          meta: authenticatedMeta("缺口明细", ["delivery:route"], "delivery")
        },
        {
          path: "production-tasks",
          component: () => import("../views/DeliveryWorkbenchView.vue"),
          meta: authenticatedMeta("在产任务", ["delivery:route"], "delivery")
        },
        {
          path: "pending-orders",
          component: () => import("../views/DeliveryWorkbenchView.vue"),
          meta: authenticatedMeta("待发订单", ["delivery:route"], "delivery")
        },
        {
          path: "available-batch-lots",
          component: () => import("../views/DeliveryWorkbenchView.vue"),
          meta: authenticatedMeta("可发缸号", ["delivery:route"], "delivery")
        },
        {
          path: "delivery-draft-pool",
          component: () => import("../views/DeliveryWorkbenchView.vue"),
          meta: authenticatedMeta("发货草稿池", ["delivery:route"], "delivery")
        },
        {
          path: "confirm-planning",
          component: () => import("../views/DeliveryWorkbenchView.vue"),
          meta: authenticatedMeta("确认理单", ["delivery:route"], "delivery")
        },
        {
          path: "create-delivery-order",
          component: () => import("../views/DeliveryWorkbenchView.vue"),
          meta: authenticatedMeta("创建发货单", ["delivery:route"], "delivery")
        },
        {
          path: "delivery-orders",
          component: () => import("../views/DeliveryWorkbenchView.vue"),
          meta: authenticatedMeta("已建发货单", ["delivery:route"], "delivery")
        },
        {
          path: "delivery-order-detail",
          component: () => import("../views/DeliveryWorkbenchView.vue"),
          meta: authenticatedMeta("发货单详情", ["delivery:route"], "delivery")
        }
      ]
    },
    {
      path: "/finance",
      redirect: "/finance/overview",
      children: [
        {
          path: "overview",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("财务利润", ["finance:route"], "finance")
        },
        {
          path: "create-payment",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("登记付款", ["finance:route"], "finance")
        },
        {
          path: "create-receipt",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("登记收款", ["finance:route"], "finance")
        },
        {
          path: "create-invoice-receipt",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("登记收票", ["finance:route"], "finance")
        },
        {
          path: "create-invoice",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("登记开票", ["finance:route"], "finance")
        },
        {
          path: "create-acceptance",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("登记承兑", ["finance:route"], "finance")
        },
        {
          path: "create-rework-settlement",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("登记返工核销", ["finance:route"], "finance")
        },
        {
          path: "internal-account-summary",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("内账汇总", ["finance:route"], "finance")
        },
        {
          path: "partner-shares",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("合伙人分成", ["finance:route"], "finance")
        },
        {
          path: "order-profit-summary",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("订单利润汇总", ["finance:route"], "finance")
        },
        {
          path: "order-profit-detail",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("单笔利润明细", ["finance:route"], "finance")
        },
        {
          path: "pending-rework-candidates",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("待核销返工候选", ["finance:route"], "finance")
        },
        {
          path: "expense-vouchers",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("费用审批单", ["finance:route"], "finance")
        },
        {
          path: "payments",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("付款台账", ["finance:route"], "finance")
        },
        {
          path: "raw-material-purchases",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("原料采购台账", ["finance:route"], "finance")
        },
        {
          path: "greige-fabrics",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("坯布台账", ["finance:route"], "finance")
        },
        {
          path: "dyeing-processings",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("染色加工台账", ["finance:route"], "finance")
        },
        {
          path: "receipts",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("收款台账", ["finance:route"], "finance")
        },
        {
          path: "finishing-processings",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("后整理加工台账", ["finance:route"], "finance")
        },
        {
          path: "composite-processings",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("复合加工台账", ["finance:route"], "finance")
        },
        {
          path: "invoice-receipts",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("收票台账", ["finance:route"], "finance")
        },
        {
          path: "invoices",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("开票台账", ["finance:route"], "finance")
        },
        {
          path: "acceptances",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("承兑台账", ["finance:route"], "finance")
        },
        {
          path: "voucher-links",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("费用单联动明细", ["finance:route"], "finance")
        },
        {
          path: "invoice-links",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("发票联动明细", ["finance:route"], "finance")
        },
        {
          path: "rework-settlements",
          component: () => import("../views/FinanceView.vue"),
          meta: authenticatedMeta("返工核销台账", ["finance:route"], "finance")
        }
      ]
    },
    {
      path: "/accounts",
      redirect: "/accounts/overview",
      children: [
        {
          path: "overview",
          component: () => import("../views/UserAccountsView.vue"),
          meta: authenticatedMeta("账户审核", ["account:route"], "accounts")
        },
        {
          path: "pending-users",
          component: () => import("../views/UserAccountsView.vue"),
          meta: authenticatedMeta("待审核账号", ["account:route"], "accounts")
        },
        {
          path: "managed-users",
          component: () => import("../views/UserAccountsView.vue"),
          meta: authenticatedMeta("已管理账号", ["account:route"], "accounts")
        }
      ]
    },
    {
      path: "/roles",
      redirect: "/roles/overview",
      children: [
        {
          path: "overview",
          component: () => import("../views/RolesView.vue"),
          meta: authenticatedMeta("角色管理", ["role:route"], "roles")
        },
        {
          path: "roles",
          component: () => import("../views/RolesView.vue"),
          meta: authenticatedMeta("角色列表", ["role:route"], "roles")
        }
      ]
    }
  ]
});

router.beforeEach((to) => {
  const authStore = useAuthStore(pinia);

  if (to.meta.guestOnly && authStore.isAuthenticated) {
    return { path: "/" };
  }

  const decision = canAccessRoute(
    {
      requiresAuth: to.meta.requiresAuth ?? true,
      permissionCodes: (to.meta.permissionCodes as string[] | undefined) ?? []
    },
    {
      isAuthenticated: authStore.isAuthenticated,
      isSuperAdmin: authStore.isSuperAdmin,
      permissions: authStore.permissions
    }
  );

  if (!decision.allowed) {
    if (decision.redirectTo === "/login") {
      return {
        path: "/login",
        query: {
          redirect: to.fullPath
        }
      };
    }
    return { path: decision.redirectTo ?? "/" };
  }

  return true;
});

export default router;
