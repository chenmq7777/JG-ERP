import { describe, expect, it } from "vitest";
import { fetchRoles } from "../api/client";
import type { RoleDetail, RoleSummary } from "./types";

describe("role dto shape", () => {
  it("supports dynamic role option rendering", () => {
    const roles: RoleSummary[] = [{ code: "SALES_MANAGER", name: "销售主管" }];
    const detail: RoleDetail = {
      code: "SALES_MANAGER",
      name: "销售主管",
      description: "负责销售审批",
      status: "ACTIVE",
      isSystem: false,
      isSuperAdminRole: false,
      permissionCodes: ["sales-order:create"]
    };

    expect(roles[0].code).toBe("SALES_MANAGER");
    expect(detail.permissionCodes[0]).toBe("sales-order:create");
    expect(typeof fetchRoles).toBe("function");
  });
});
