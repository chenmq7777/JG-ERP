import { describe, expect, it } from "vitest";
import userAccountsViewSource from "./UserAccountsView.vue?raw";

describe("UserAccountsView pagination", () => {
  it("账户管理页应分别使用待审核和已管理账号分页接口", () => {
    expect(userAccountsViewSource).toContain("fetchPendingUsersPage");
    expect(userAccountsViewSource).toContain("fetchManagedUsersPage");
    expect(userAccountsViewSource).toContain("pendingCurrentPage");
    expect(userAccountsViewSource).toContain("managedCurrentPage");
    expect(userAccountsViewSource).toContain("el-pagination");
  });

  it("账户管理页摘要卡应展示分页总数而不是当前页条数", () => {
    expect(userAccountsViewSource).toContain("pendingTotal");
    expect(userAccountsViewSource).toContain("managedTotal");
    expect(userAccountsViewSource).not.toContain("待审核人数</div>\n        <div class=\"value\">{{ pendingUsers.length }}");
  });
});
