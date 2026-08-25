import { hasAnyPermission, hasPermission, type PermissionContext } from "./permissions";

export interface RouteRequirement {
  requiresAuth: boolean;
  permissionCodes: string[];
}

export interface RouteAccessContext extends PermissionContext {
  isAuthenticated: boolean;
}

export interface RouteAccessDecision {
  allowed: boolean;
  redirectTo?: string;
}

export interface NavigationItem {
  label: string;
  to: string;
  permissionCode: string;
  children?: NavigationItem[];
}

export function normalizePhone(phone: string): string {
  const normalized = phone.replace(/\D/g, "");
  if (!/^1\d{10}$/.test(normalized)) {
    throw new Error("手机号格式不正确");
  }
  return normalized;
}

export function canAccessRoute(
  requirement: RouteRequirement,
  context: RouteAccessContext
): RouteAccessDecision {
  if (requirement.requiresAuth && !context.isAuthenticated) {
    return { allowed: false, redirectTo: "/login" };
  }

  if (requirement.permissionCodes.length === 0) {
    return { allowed: true };
  }

  if (!hasAnyPermission(context, requirement.permissionCodes)) {
    return { allowed: false, redirectTo: "/" };
  }

  return { allowed: true };
}

export function buildVisibleNavigation(
  items: NavigationItem[],
  context: PermissionContext
): NavigationItem[] {
  return items
    .filter((item) => hasPermission(context, item.permissionCode))
    .map((item) => ({
      ...item,
      children: item.children ? buildVisibleNavigation(item.children, context) : undefined
    }));
}
