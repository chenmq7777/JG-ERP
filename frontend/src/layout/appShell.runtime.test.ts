// @vitest-environment jsdom

import { defineComponent, nextTick } from "vue";
import { mount } from "@vue/test-utils";
import { beforeEach, describe, expect, it, vi } from "vitest";
import App from "../App.vue";

const { mockedRoute, pushSpy, replaceSpy } = vi.hoisted(() => ({
  mockedRoute: {
    path: "/finance/overview",
    meta: {},
    query: {}
  },
  pushSpy: vi.fn(),
  replaceSpy: vi.fn()
}));

vi.mock("../stores/auth", () => ({
  useAuthStore: () => ({
    isAuthenticated: true,
    isSuperAdmin: true,
    permissions: [],
    displayName: "测试财务",
    user: {
      roles: [{ name: "财务" }]
    },
    logout: vi.fn()
  })
}));

vi.mock("vue-router", () => ({
  useRoute: () => mockedRoute,
  useRouter: () => ({
    push: pushSpy,
    replace: replaceSpy
  })
}));

const RouterViewStub = defineComponent({
  template: "<div class=\"router-view-stub\"></div>"
});

const ElButtonStub = defineComponent({
  emits: ["click"],
  template: "<button @click=\"$emit('click')\"><slot /></button>"
});

describe("App shell runtime navigation", () => {
  beforeEach(() => {
    vi.clearAllMocks();
    mockedRoute.path = "/finance/overview";
    mockedRoute.meta = {};
    mockedRoute.query = {};
  });

  it("展开不同一级模块时应显示各自独立的二级子页", async () => {
    const wrapper = mount(App, {
      global: {
        stubs: {
          RouterView: RouterViewStub,
          "el-button": ElButtonStub,
          "el-menu": defineComponent({
            emits: ["select"],
            props: {
              defaultActive: { type: String, default: "" },
              defaultOpeneds: { type: Array, default: () => [] }
            },
            template: "<div class=\"el-menu-stub\"><slot /></div>"
          }),
          "el-sub-menu": defineComponent({
            props: {
              index: { type: String, required: true }
            },
            template:
              "<div class=\"el-sub-menu-stub\"><div class=\"el-sub-menu-title\"><slot name=\"title\" /></div><div class=\"el-sub-menu-content\"><slot /></div></div>"
          }),
          "el-menu-item": defineComponent({
            emits: ["click"],
            props: {
              index: { type: String, required: true }
            },
            template: "<button class=\"el-menu-item-stub\" @click=\"$emit('click')\"><slot /></button>"
          })
        }
      }
    });

    await nextTick();

    const financeChildren = wrapper.get('[data-nav-children="/finance"]').text();
    expect(financeChildren).toContain("登记付款");
    expect(financeChildren).toContain("返工核销台账");
    expect(financeChildren).not.toContain("订单执行列表");

    mockedRoute.path = "/sales/orders";
    await wrapper.vm.$nextTick();

    const salesChildren = wrapper.get('[data-nav-children="/sales"]').text();
    expect(salesChildren).toContain("订单执行列表");
    expect(salesChildren).toContain("新建订单");
    expect(salesChildren).not.toContain("登记付款");
    expect(salesChildren).not.toContain("返工核销台账");
  });

  it("点击一级模块应跳转到模块首页并展开当前模块", async () => {
    const wrapper = mount(App, {
      global: {
        stubs: {
          RouterView: RouterViewStub,
          "el-button": ElButtonStub,
          "el-menu": defineComponent({
            emits: ["select"],
            props: {
              defaultActive: { type: String, default: "" },
              defaultOpeneds: { type: Array, default: () => [] }
            },
            template: "<div class=\"el-menu-stub\"><slot /></div>"
          }),
          "el-sub-menu": defineComponent({
            props: {
              index: { type: String, required: true }
            },
            template:
              "<div class=\"el-sub-menu-stub\"><div class=\"el-sub-menu-title\"><slot name=\"title\" /></div><div class=\"el-sub-menu-content\"><slot /></div></div>"
          }),
          "el-menu-item": defineComponent({
            emits: ["click"],
            props: {
              index: { type: String, required: true }
            },
            template: "<button class=\"el-menu-item-stub\" @click=\"$emit('click')\"><slot /></button>"
          })
        }
      }
    });

    await wrapper.get('[data-nav-child="/sales/overview"]').trigger("click");

    expect(pushSpy).toHaveBeenCalledWith("/sales/overview");

    mockedRoute.path = "/sales/overview";
    await wrapper.vm.$nextTick();

    expect(wrapper.find('[data-nav-children="/sales"]').exists()).toBe(true);
  });

  it("普通财务角色在总览页只应看到财务模块及其独立二级子页", async () => {
    vi.doMock("../stores/auth", () => ({
      useAuthStore: () => ({
        isAuthenticated: true,
        isSuperAdmin: false,
        permissions: ["dashboard:menu", "finance:menu"],
        displayName: "测试财务",
        user: {
          roles: [{ name: "财务" }]
        },
        logout: vi.fn()
      })
    }));
  });
});
