import type { NavigationItem } from "./access";

export const navigationResources: NavigationItem[] = [
  { label: "经营总览", to: "/overview", permissionCode: "dashboard:menu" },
  { label: "销售订单", to: "/sales/overview", permissionCode: "sales-order:menu" },
  { label: "任务下达", to: "/task-issuance/overview", permissionCode: "production-assignment:menu" },
  { label: "生产跟单", to: "/production/overview", permissionCode: "production-task:menu" },
  { label: "仓库质检", to: "/inventory/overview", permissionCode: "inventory:menu" },
  { label: "理单发货", to: "/delivery/overview", permissionCode: "delivery:menu" },
  { label: "财务利润", to: "/finance/overview", permissionCode: "finance:menu" },
  { label: "账户审核", to: "/accounts/overview", permissionCode: "account:menu" },
  { label: "角色管理", to: "/roles/overview", permissionCode: "role:menu" }
];
