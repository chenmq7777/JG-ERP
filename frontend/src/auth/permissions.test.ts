import { describe, expect, it } from "vitest";
import { buildPermissionSet, hasAnyPermission, hasPermission } from "./permissions";

describe("permissions", () => {
  it("treats super admin as all-permission user", () => {
    expect(
      hasPermission({ isSuperAdmin: true, permissions: [] }, "sales-order:create")
    ).toBe(true);
  });

  it("builds unique permission sets from backend payload", () => {
    expect(
      buildPermissionSet(["dashboard:menu", "dashboard:menu", "role:create"])
    ).toEqual(["dashboard:menu", "role:create"]);
  });

  it("supports any-permission checks", () => {
    expect(
      hasAnyPermission(
        { isSuperAdmin: false, permissions: ["dashboard:menu", "role:create"] },
        ["role:update", "role:create"]
      )
    ).toBe(true);
  });
});
