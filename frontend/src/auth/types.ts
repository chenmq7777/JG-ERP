export type RoleCode = string;
export type AuthRole = RoleCode;

export type AccountStatus = "PENDING_REVIEW" | "ACTIVE" | "DISABLED" | "REJECTED";

export type SmsScene = "REGISTER" | "LOGIN";

export interface RoleSummary {
  code: RoleCode;
  name: string;
}

export interface RoleDetail extends RoleSummary {
  description: string | null;
  status: string;
  isSystem: boolean;
  isSuperAdminRole: boolean;
  permissionCodes: string[];
}

export interface PermissionTreeNode {
  code: string;
  name: string;
  type: string;
  children: PermissionTreeNode[];
}

export interface UserProfile {
  id: number;
  phone: string;
  displayName: string | null;
  status: AccountStatus;
  roles: RoleSummary[];
  permissions: string[];
  warehouseCodes: string[];
  isSuperAdmin: boolean;
}

export interface AuthPayload {
  accessToken: string;
  accessTokenExpiresAt: string;
  refreshToken: string;
  refreshTokenExpiresAt: string;
  user: UserProfile;
}

export interface PendingUser {
  id: number;
  phone: string;
  status: AccountStatus;
  createdAt: string;
}

export interface ManagedUser {
  id: number;
  phone: string;
  displayName: string | null;
  status: AccountStatus;
  roles: RoleCode[];
  warehouseCodes: string[];
}
