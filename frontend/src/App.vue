<template>
  <RouterView v-if="!showShell" />

  <div v-else class="shell app-shell">
    <aside class="sidebar app-shell__sidebar">
      <div class="brand app-shell__brand">
        <span class="brand-mark app-shell__brand-mark">T</span>
        <div>
          <div class="brand-title app-shell__brand-title">纺织外协 ERP</div>
          <div class="brand-subtitle app-shell__brand-subtitle">Textile Operations Console</div>
        </div>
      </div>

      <div class="nav-sections">
        <section
          v-for="section in visibleNavigationSections"
          :key="section.title"
          class="nav-group app-shell__nav-group"
        >
          <div class="nav-group-title app-shell__nav-group-title">{{ section.title }}</div>
          <el-menu
            class="nav-tree app-shell__menu"
            :default-active="route.path"
            :default-openeds="openedModulePaths"
            unique-opened
            @select="handleMenuSelect"
          >
            <el-sub-menu
              v-for="item in section.items"
              :key="item.to"
              class="nav-module-card"
              :class="{ 'nav-module-card--expanded': activeModule?.to === item.to }"
              :index="item.to"
              :data-nav-module="item.to"
            >
              <template #title>
                <button
                  class="nav-module-trigger"
                  type="button"
                  :data-nav-trigger="item.to"
                  @click.stop="handleModuleSelect(item.to)"
                >
                  <div class="nav-module-row">
                    <span class="nav-module-label">{{ item.label }}</span>
                  </div>
                </button>
              </template>

              <div
                v-if="item.children?.length"
                class="nav-child-list"
                :data-nav-children="item.to"
              >
                <el-menu-item
                  v-for="child in item.children"
                  :key="child.to"
                  :index="child.to"
                  class="nav-child-link"
                  :class="{ 'nav-child-link--active': route.path === child.to }"
                  :data-nav-child="child.to"
                  @click="handleMenuSelect(child.to)"
                >
                  {{ child.label }}
                </el-menu-item>
              </div>
            </el-sub-menu>
          </el-menu>
        </section>
      </div>
    </aside>

    <main class="main app-shell__main">
      <header class="page-hero panel app-shell__hero">
        <div class="page-hero-copy app-shell__hero-copy">
          <div class="eyebrow app-shell__eyebrow">{{ eyebrow }}</div>
          <h1>{{ pageTitle }}</h1>
          <p>{{ pageDescription }}</p>
        </div>
        <div class="topbar-actions app-shell__actions">
          <div class="user-card app-shell__user-card">
            <strong>{{ authStore.displayName }}</strong>
            <span>{{ roleNames }}</span>
          </div>
          <el-button plain @click="handleLogout">退出登录</el-button>
        </div>
      </header>

      <section class="content app-shell__content">
        <RouterView />
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import { buildVisibleNavigation } from "./auth/access";
import { findModuleNavigation, navigationSections, resolvePageMeta } from "./layout/navigation";
import { useAuthStore } from "./stores/auth";

const authStore = useAuthStore();
const route = useRoute();
const router = useRouter();

const showShell = computed(() => route.meta.layout !== "auth" && route.meta.guestOnly !== true);
const visibleNavigationSections = computed(() =>
  navigationSections
    .map((section) => ({
      ...section,
      items: buildVisibleNavigation(section.items, {
        isSuperAdmin: authStore.isSuperAdmin,
        permissions: authStore.permissions
      })
    }))
    .filter((section) => section.items.length > 0)
);
const activeModule = computed(() => findModuleNavigation(route.path));
const pageHeaderMeta = computed(() => resolvePageMeta(route.path, route.meta));
const eyebrow = computed(() => pageHeaderMeta.value.eyebrow);
const pageTitle = computed(() => pageHeaderMeta.value.title);
const pageDescription = computed(() => pageHeaderMeta.value.description);
const roleNames = computed(() =>
  authStore.user?.roles.map((role) => role.name).join(" / ") || "未分配角色"
);
const openedModulePaths = computed(() => (activeModule.value ? [activeModule.value.to] : []));

function handleMenuSelect(index: string) {
  if (index && index !== route.path) {
    void router.push(index);
  }
}

function handleModuleSelect(index: string) {
  if (index && index !== route.path) {
    void router.push(index);
  }
}

async function handleLogout() {
  await authStore.logout();
  await router.replace("/login");
}
</script>

<style scoped>
.nav-sections {
  display: grid;
  gap: 20px;
}

.nav-tree {
  border-right: 0;
  background: transparent;
}

.nav-module-card {
  margin-bottom: 10px;
  border: 1px solid transparent;
  border-radius: 16px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.5);
}

.nav-module-card--expanded {
  border-color: rgba(148, 163, 184, 0.18);
  box-shadow: 0 12px 28px rgba(15, 23, 42, 0.06);
}

.nav-module-row {
  display: flex;
  align-items: center;
  min-width: 0;
}

.nav-module-trigger {
  width: 100%;
  border: 0;
  background: transparent;
  padding: 0;
  color: inherit;
  text-align: left;
  cursor: pointer;
}

.nav-module-label {
  display: block;
  font-weight: 600;
  color: #334155;
}

.nav-child-list {
  padding: 0 8px 10px;
}

.nav-child-link {
  color: #475569;
}

.nav-tree :deep(.el-sub-menu__title) {
  height: auto;
  min-height: 48px;
  padding: 12px 16px;
  line-height: 1.4;
  border-radius: 14px;
  color: #334155;
}

.nav-tree :deep(.el-sub-menu__title:hover) {
  background: rgba(255, 255, 255, 0.85);
}

.nav-tree :deep(.el-menu-item) {
  height: auto;
  min-height: 42px;
  margin: 0 0 6px;
  padding: 10px 12px 10px 16px;
  line-height: 1.4;
  border-radius: 12px;
  color: #475569;
  white-space: normal;
}

.nav-tree :deep(.el-menu-item:last-child) {
  margin-bottom: 0;
}

.nav-tree :deep(.el-menu-item.is-active) {
  background: var(--accent-soft);
  color: var(--accent);
  font-weight: 700;
}

.nav-tree :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.88);
}

.nav-tree :deep(.el-menu) {
  border-right: 0;
  background: transparent;
}

.nav-tree :deep(.el-sub-menu .el-menu) {
  background: transparent;
}
</style>
