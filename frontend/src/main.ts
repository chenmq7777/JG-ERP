import { createApp } from "vue";
import {
  ElButton,
  ElCard,
  ElDrawer,
  ElDialog,
  ElForm,
  ElFormItem,
  ElInput,
  ElMenu,
  ElMenuItem,
  ElOption,
  ElPagination,
  ElSelect,
  ElSubMenu,
  ElTable,
  ElTableColumn,
  ElTabPane,
  ElTabs
} from "element-plus";
import "element-plus/dist/index.css";
import App from "./App.vue";
import { installAuthHooks } from "./api/client";
import router from "./router";
import { useAuthStore } from "./stores/auth";
import { pinia } from "./stores/pinia";
import "./styles/theme.css";

const authStore = useAuthStore(pinia);
authStore.hydrate();

installAuthHooks({
  getAccessToken: () => authStore.accessToken,
  refreshSession: () => authStore.refreshSession(),
  clearAuth: () => authStore.clearAuth()
});

const app = createApp(App);
const elementComponents = [
  { name: "ElButton", component: ElButton },
  { name: "ElCard", component: ElCard },
  { name: "ElDrawer", component: ElDrawer },
  { name: "ElDialog", component: ElDialog },
  { name: "ElForm", component: ElForm },
  { name: "ElFormItem", component: ElFormItem },
  { name: "ElInput", component: ElInput },
  { name: "ElMenu", component: ElMenu },
  { name: "ElMenuItem", component: ElMenuItem },
  { name: "ElOption", component: ElOption },
  { name: "ElPagination", component: ElPagination },
  { name: "ElSelect", component: ElSelect },
  { name: "ElSubMenu", component: ElSubMenu },
  { name: "ElTable", component: ElTable },
  { name: "ElTableColumn", component: ElTableColumn },
  { name: "ElTabPane", component: ElTabPane },
  { name: "ElTabs", component: ElTabs }
];

for (const component of elementComponents) {
  app.component(component.name, component.component);
}

app.use(pinia).use(router).mount("#app");
