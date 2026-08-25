// @vitest-environment jsdom

import { defineComponent } from "vue";
import { shallowMount } from "@vue/test-utils";
import { beforeEach, describe, expect, it, vi } from "vitest";
import RolesView from "./RolesView.vue";

const { fetchRolesPage, fetchPermissionTree, routerReplace, mockedRoute } = vi.hoisted(() => ({
  fetchRolesPage: vi.fn(),
  fetchPermissionTree: vi.fn(),
  routerReplace: vi.fn(),
  mockedRoute: {
    path: "/roles/roles",
    query: {
      page: "1",
      size: "20"
    } as Record<string, string>
  }
}));

vi.mock("../api/client", () => ({
  fetchRolesPage,
  fetchPermissionTree,
  createRole: vi.fn(),
  deleteRole: vi.fn(),
  assignRolePermissions: vi.fn()
}));

vi.mock("vue-router", () => ({
  useRoute: () => mockedRoute,
  useRouter: () => ({
    replace: routerReplace
  })
}));

const ElButtonStub = defineComponent({
  emits: ["click"],
  template: "<button @click=\"$emit('click')\"><slot /></button>"
});

const ElPaginationStub = defineComponent({
  template: "<div><slot /></div>"
});

const ElTableStub = defineComponent({
  template: "<div><slot /></div>"
});

const ElTableColumnStub = defineComponent({
  template: "<div><slot :row=\"{ permissionCodes: [], isSystem: true, code: 'ADMIN', name: '系统管理员', description: '', status: 'ACTIVE' }\" /></div>"
});

const ElDrawerStub = defineComponent({
  template: "<div><slot /></div>"
});

const ElDialogStub = defineComponent({
  template: "<div><slot /></div>"
});

const ElFormStub = defineComponent({
  template: "<form><slot /></form>"
});

const ElFormItemStub = defineComponent({
  template: "<div><slot /></div>"
});

const ElInputStub = defineComponent({
  template: "<input />"
});

const flushPromises = () => new Promise((resolve) => setTimeout(resolve, 0));

describe("RolesView runtime pagination", () => {
  beforeEach(() => {
    vi.clearAllMocks();
    mockedRoute.query = {
      page: "1",
      size: "20"
    };
    fetchRolesPage.mockResolvedValue({
      items: [
        {
          code: "ADMIN",
          name: "系统管理员",
          description: "",
          status: "ACTIVE",
          permissionCodes: ["dashboard:menu"],
          isSystem: true
        }
      ],
      page: 1,
      size: 20,
      total: 15,
      totalPages: 2
    });
    fetchPermissionTree.mockResolvedValue([]);
  });

  it("点击第二页时应先回写路由页码，并按新页码重新请求", async () => {
    const wrapper = shallowMount(RolesView, {
      global: {
        stubs: {
          "el-button": ElButtonStub,
          "el-pagination": ElPaginationStub,
          "el-table": ElTableStub,
          "el-table-column": ElTableColumnStub,
          "el-drawer": ElDrawerStub,
          "el-dialog": ElDialogStub,
          "el-form": ElFormStub,
          "el-form-item": ElFormItemStub,
          "el-input": ElInputStub
        }
      }
    });

    await flushPromises();
    await flushPromises();

    const vm = wrapper.vm as unknown as {
      handleCurrentPageChange: (page: number) => void;
    };
    vm.handleCurrentPageChange(2);
    await flushPromises();
    await flushPromises();

    expect(routerReplace).toHaveBeenCalledWith({
      query: {
        page: "2",
        size: "20"
      }
    });
    expect(fetchRolesPage).toHaveBeenLastCalledWith({
      page: 2,
      size: 20
    });
  });
});
