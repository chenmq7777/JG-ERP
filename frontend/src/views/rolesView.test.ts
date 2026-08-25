import { describe, expect, it } from "vitest";
import rolesViewSource from "./RolesView.vue?raw";

describe("RolesView permission rendering", () => {
  it("角色管理页应基于后端权限树动态展示权限编码", () => {
    expect(rolesViewSource).toContain("fetchPermissionTree");
    expect(rolesViewSource).toContain("permissionTree");
    expect(rolesViewSource).toContain("entry.code");
    expect(rolesViewSource).toContain("selectedPermissionCodes");
  });

  it("角色管理页应使用分页接口而不是整包拉取角色", () => {
    expect(rolesViewSource).toContain("fetchRolesPage");
    expect(rolesViewSource).toContain("el-pagination");
    expect(rolesViewSource).toContain("currentPage");
    expect(rolesViewSource).toContain("pageSize");
  });
});
