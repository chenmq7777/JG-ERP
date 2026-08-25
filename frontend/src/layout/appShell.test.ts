import { describe, expect, it } from "vitest";
import appShellSource from "../App.vue?raw";

describe("App shell nested navigation", () => {
  it("侧边栏应使用独立的一级模块和二级子页树结构", () => {
    expect(appShellSource).toContain("el-menu");
    expect(appShellSource).toContain("el-sub-menu");
    expect(appShellSource).toContain("el-menu-item");
    expect(appShellSource).toContain("default-openeds");
    expect(appShellSource).toContain("nav-child-list");
    expect(appShellSource).toContain("data-nav-module");
    expect(appShellSource).toContain("data-nav-child");
  });
});
