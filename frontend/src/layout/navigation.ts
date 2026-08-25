import type { NavigationItem } from "../auth/access";

export interface NavigationSection {
  title: string;
  items: NavigationItem[];
}

export interface ResolvedPageMeta {
  title: string;
  description: string;
  eyebrow: string;
}

interface RouteMetaLike {
  title?: unknown;
}

type NavigationSectionTitle = "Overview" | "Business" | "System";

interface ChildPageDefinition {
  path: string;
  title: string;
  description: string;
}

interface ModuleDefinition {
  key: string;
  basePath: string;
  title: string;
  description: string;
  eyebrow?: string;
  section: NavigationSectionTitle;
  permissionCode: string;
  children: ChildPageDefinition[];
}

const DEFAULT_PAGE_DESCRIPTION = "围绕接单、外协、入库、发货、核算的一体化流程";
const DEFAULT_SHELL_EYEBROW = "Workspace";
const navigationSectionOrder: NavigationSectionTitle[] = ["Overview", "Business", "System"];

const moduleDefinitions: ModuleDefinition[] = [
  {
    key: "dashboard",
    basePath: "/overview",
    title: "经营总览",
    description: "先看订单、生产、库存、利润，再看待处理提醒。",
    section: "Overview",
    permissionCode: "dashboard:menu",
    children: [
      {
        path: "/overview",
        title: "经营总览",
        description: "先看订单、生产、库存、利润，再看待处理提醒。"
      }
    ]
  },
  {
    key: "sales",
    basePath: "/sales",
    title: "销售订单",
    description: "围绕接单、缺口和订单状态处理销售录入与跟进。",
    section: "Business",
    permissionCode: "sales-order:menu",
    children: [
      { path: "/sales/overview", title: "销售总览", description: "汇总销售订单工作台的核心指标与入口。" },
      { path: "/sales/orders", title: "订单执行列表", description: "查看订单执行列表、客户、数量和状态。" },
      { path: "/sales/create", title: "新建订单", description: "录入销售订单及其完整明细。" },
      { path: "/sales/task-collaboration", title: "任务下达协同", description: "查看销售页与任务下达页的协同上下文。" }
    ]
  },
  {
    key: "task-issuance",
    basePath: "/task-issuance",
    title: "任务下达",
    description: "核损耗、指定跟单员，并正式形成加工指示单与投胚明细。",
    section: "Business",
    permissionCode: "production-assignment:menu",
    children: [
      { path: "/task-issuance/overview", title: "任务下达总览", description: "汇总任务下达工作台指标和待办入口。" },
      { path: "/task-issuance/pending-loss-review", title: "待核损耗订单", description: "查看待登记损耗的订单列表。" },
      { path: "/task-issuance/ready-to-issue", title: "已核损耗待下达", description: "查看已核损耗但尚未正式下达的订单。" },
      { path: "/task-issuance/demands", title: "缺口明细", description: "查看订单对应的投胚缺口明细。" },
      { path: "/task-issuance/issued-records", title: "已下达记录", description: "查看已下达生产任务记录。" },
      { path: "/task-issuance/assignment-detail", title: "下达详情", description: "查看单笔下达记录详情。" },
      { path: "/task-issuance/order-context", title: "订单上下文", description: "查看当前订单上下文和衔接信息。" },
      { path: "/task-issuance/register-loss-review", title: "登记老板核损耗", description: "登记老板核损耗结果。" },
      { path: "/task-issuance/create-assignment", title: "正式下达生产任务", description: "填写加工指示单和投胚明细并下达生产任务。" }
    ]
  },
  {
    key: "production",
    basePath: "/production",
    title: "生产跟单",
    description: "聚焦任务推进、投料计划与加工进度。",
    section: "Business",
    permissionCode: "production-task:menu",
    children: [
      { path: "/production/overview", title: "生产总览", description: "汇总生产任务工作台指标和关键入口。" },
      { path: "/production/tasks", title: "生产任务", description: "查看生产任务主列表。" },
      { path: "/production/process-stages", title: "工序阶段", description: "查看任务工序阶段状态。" },
      { path: "/production/process-history", title: "工序历史", description: "查看工序上报历史与返工记录。" },
      { path: "/production/create-process-report", title: "新增工序上报", description: "登记新的工序上报。" }
    ]
  },
  {
    key: "inventory",
    basePath: "/inventory",
    title: "仓库质检",
    description: "按缸号跟踪收货、质检和可用库存。",
    section: "Business",
    permissionCode: "inventory:menu",
    children: [
      { path: "/inventory/overview", title: "仓库总览", description: "汇总待收货、待质检和正式入库指标。" },
      { path: "/inventory/pending-tasks", title: "待收货生产任务", description: "查看待仓库跟进的生产任务。" },
      { path: "/inventory/pending-quality-checks", title: "待入库质检记录", description: "查看待正式入库的质检记录。" },
      { path: "/inventory/inbounds", title: "正式入库记录", description: "查看正式入库记录列表。" },
      { path: "/inventory/create-quality-check", title: "登记质检", description: "登记新的质检记录。" },
      { path: "/inventory/create-inbound", title: "登记正式入库", description: "根据质检记录创建正式入库。" }
    ]
  },
  {
    key: "delivery",
    basePath: "/delivery",
    title: "理单发货",
    description: "集中处理待发订单、可发缸号、发货单创建与历史发货查询。",
    section: "Business",
    permissionCode: "delivery:menu",
    children: [
      { path: "/delivery/overview", title: "理单总览", description: "汇总理单发货工作台指标和入口。" },
      { path: "/delivery/planning-orders", title: "待理单订单", description: "查看待理单订单列表。" },
      { path: "/delivery/demands", title: "缺口明细", description: "查看订单缺口明细。" },
      { path: "/delivery/production-tasks", title: "在产任务", description: "查看与发货相关的在产任务。" },
      { path: "/delivery/pending-orders", title: "待发订单", description: "查看待发订单主列表。" },
      { path: "/delivery/available-batch-lots", title: "可发缸号", description: "查看可用于发货的缸号列表。" },
      { path: "/delivery/delivery-draft-pool", title: "发货草稿池", description: "查看本地发货草稿池。" },
      { path: "/delivery/confirm-planning", title: "确认理单", description: "登记理单确认结果。" },
      { path: "/delivery/create-delivery-order", title: "创建发货单", description: "基于待发订单与缸号创建发货单。" },
      { path: "/delivery/delivery-orders", title: "已建发货单", description: "查看已创建发货单列表。" },
      { path: "/delivery/delivery-order-detail", title: "发货单详情", description: "查看单笔发货单详情。" }
    ]
  },
  {
    key: "finance",
    basePath: "/finance",
    title: "财务利润",
    description: "统一查看收入、成本、费用和利润分成。",
    section: "Business",
    permissionCode: "finance:menu",
    children: [
      { path: "/finance/overview", title: "财务总览", description: "汇总财务利润工作台指标和关键入口。" },
      { path: "/finance/create-payment", title: "登记付款", description: "录入付款记录。" },
      { path: "/finance/create-receipt", title: "登记收款", description: "录入收款记录。" },
      { path: "/finance/create-invoice-receipt", title: "登记收票", description: "录入收票记录。" },
      { path: "/finance/create-invoice", title: "登记开票", description: "录入开票记录。" },
      { path: "/finance/create-acceptance", title: "登记承兑", description: "录入承兑记录。" },
      { path: "/finance/create-rework-settlement", title: "登记返工核销", description: "录入返工核销记录。" },
      { path: "/finance/internal-account-summary", title: "内账汇总", description: "查看内账汇总。" },
      { path: "/finance/partner-shares", title: "合伙人分成", description: "查看合伙人分成结果。" },
      { path: "/finance/order-profit-summary", title: "订单利润汇总", description: "查看订单利润汇总。" },
      { path: "/finance/order-profit-detail", title: "单笔利润明细", description: "查看单笔订单利润明细。" },
      { path: "/finance/pending-rework-candidates", title: "待核销返工候选", description: "查看待核销返工候选。" },
      { path: "/finance/expense-vouchers", title: "费用审批单", description: "查看费用审批单列表。" },
      { path: "/finance/payments", title: "付款台账", description: "查看付款台账。" },
      { path: "/finance/raw-material-purchases", title: "原料采购台账", description: "查看原料采购台账。" },
      { path: "/finance/greige-fabrics", title: "坯布台账", description: "查看坯布台账。" },
      { path: "/finance/dyeing-processings", title: "染色加工台账", description: "查看染色加工台账。" },
      { path: "/finance/receipts", title: "收款台账", description: "查看收款台账。" },
      { path: "/finance/finishing-processings", title: "后整理加工台账", description: "查看后整理加工台账。" },
      { path: "/finance/composite-processings", title: "复合加工台账", description: "查看复合加工台账。" },
      { path: "/finance/invoice-receipts", title: "收票台账", description: "查看收票台账。" },
      { path: "/finance/invoices", title: "开票台账", description: "查看开票台账。" },
      { path: "/finance/acceptances", title: "承兑台账", description: "查看承兑台账。" },
      { path: "/finance/voucher-links", title: "费用单联动明细", description: "查看费用单联动明细。" },
      { path: "/finance/invoice-links", title: "发票联动明细", description: "查看发票联动明细。" },
      { path: "/finance/rework-settlements", title: "返工核销台账", description: "查看返工核销台账。" }
    ]
  },
  {
    key: "accounts",
    basePath: "/accounts",
    title: "账户审核",
    description: "审核注册用户并分配角色、仓库权限。",
    section: "System",
    permissionCode: "account:menu",
    children: [
      { path: "/accounts/overview", title: "账户总览", description: "汇总待审核与已管理账号信息。" },
      { path: "/accounts/pending-users", title: "待审核账号", description: "查看待审核注册账号列表。" },
      { path: "/accounts/managed-users", title: "已管理账号", description: "查看已管理账号列表。" }
    ]
  },
  {
    key: "roles",
    basePath: "/roles",
    title: "角色管理",
    description: "维护角色、权限范围与系统访问边界。",
    eyebrow: "System",
    section: "System",
    permissionCode: "role:menu",
    children: [
      { path: "/roles/overview", title: "角色总览", description: "汇总角色配置与权限管理入口。" },
      { path: "/roles/roles", title: "角色列表", description: "查看并维护角色列表。" }
    ]
  }
];

const pageDefinitionsByPath = new Map<string, { title: string; description: string; eyebrow: string }>();

const navigationSections: NavigationSection[] = navigationSectionOrder
  .map((section) => ({
    title: section,
    items: moduleDefinitions
      .filter((definition) => definition.section === section)
      .map((definition) => {
        definition.children.forEach((child) => {
          pageDefinitionsByPath.set(child.path, {
            title: child.title,
            description: child.description,
            eyebrow: definition.eyebrow ?? definition.section
          });
        });
        return {
          label: definition.title,
          to: definition.basePath,
          permissionCode: definition.permissionCode,
          children: definition.children.map((child) => ({
            label: child.title,
            to: child.path,
            permissionCode: definition.permissionCode
          }))
        } satisfies NavigationItem;
      })
  }))
  .filter((section) => section.items.length > 0);

function resolveRouteTitle(routeMeta: RouteMetaLike): string | null {
  return typeof routeMeta.title === "string" && routeMeta.title.length > 0 ? routeMeta.title : null;
}

export function resolvePageMeta(path: string, routeMeta: RouteMetaLike = {}): ResolvedPageMeta {
  const normalizedPath = path === "/" ? "/overview" : path;
  const definition = pageDefinitionsByPath.get(normalizedPath);
  const routeTitle = resolveRouteTitle(routeMeta);

  return {
    title: routeTitle ?? definition?.title ?? "纺织外协 ERP",
    description: definition?.description ?? DEFAULT_PAGE_DESCRIPTION,
    eyebrow: definition?.eyebrow ?? DEFAULT_SHELL_EYEBROW
  };
}

export function flattenNavigationSections(sections: NavigationSection[] = navigationSections): NavigationItem[] {
  return sections.flatMap((section) => section.items);
}

export function flattenNavigationTree(items: NavigationItem[]): NavigationItem[] {
  return items.flatMap((item) => [item, ...flattenNavigationTree(item.children ?? [])]);
}

export function findModuleNavigation(path: string): NavigationItem | undefined {
  const normalizedPath = path === "/" ? "/overview" : path;
  return flattenNavigationSections().find((item) =>
    item.to === normalizedPath || (item.children ?? []).some((child) => child.to === normalizedPath)
  );
}

export { navigationSections };
