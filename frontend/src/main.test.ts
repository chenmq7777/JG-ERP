import { describe, expect, it } from "vitest";
import mainSource from "./main.ts?raw";

describe("main.ts element-plus registration", () => {
  it("应注册菜单组件，保证侧边栏官方菜单结构真正生效", () => {
    expect(mainSource).toContain("ElMenu");
    expect(mainSource).toContain("ElSubMenu");
    expect(mainSource).toContain("ElMenuItem");
    expect(mainSource).toContain("ElPagination");
  });
});
