export interface PermissionContext {
  isSuperAdmin: boolean;
  permissions: string[];
}

export function buildPermissionSet(permissionCodes: string[]): string[] {
  return Array.from(
    new Set(
      permissionCodes
        .map((permissionCode) => permissionCode.trim())
        .filter((permissionCode) => permissionCode.length > 0)
    )
  );
}

export function hasPermission(
  context: PermissionContext,
  permissionCode: string
): boolean {
  return context.isSuperAdmin || context.permissions.includes(permissionCode);
}

export function hasAnyPermission(
  context: PermissionContext,
  permissionCodes: string[]
): boolean {
  if (context.isSuperAdmin) {
    return true;
  }
  return permissionCodes.some((permissionCode) =>
    context.permissions.includes(permissionCode)
  );
}
