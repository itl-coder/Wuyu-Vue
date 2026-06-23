<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAppStore } from '@/stores/modules/app'
import { usePermissionStore } from '@/stores/modules/permission'
import { useConfigStore } from '@/stores/modules/config'
import type { MenuTreeNode } from 'types/menu'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const permissionStore = usePermissionStore()
const configStore = useConfigStore()

/** 过滤：仅展示 visible=1 的菜单（防御性过滤，后端已做 primary filter） */
const menuTree = computed(() => {
  function filterVisible(nodes: MenuTreeNode[]): MenuTreeNode[] {
    return nodes
      .filter(n => n.visible == null || n.visible === 1)
      .map(n => ({
        ...n,
        children: n.children ? filterVisible(n.children) : [],
      }))
  }
  return filterVisible(permissionStore.menuTree || [])
})

function handleMenuClick(menu: MenuTreeNode) {
  if (menu.path) {
    router.push(menu.path)
  }
}

function isActive(menu: MenuTreeNode): boolean {
  return route.path === menu.path || route.path.startsWith(menu.path + '/')
}
</script>

<template>
  <aside class="sidebar" :class="{ collapsed: appStore.sidebarCollapsed }">
    <!-- Logo区域（受 showLogo 控制） -->
    <div v-if="appStore.showLogo" class="sidebar-logo">
      <img src="@/assets/images/logo.svg" alt="logo" class="logo-img" />
      <span v-show="!appStore.sidebarCollapsed" class="logo-text">{{ configStore.systemName }}</span>
    </div>

    <!-- 菜单树 -->
    <el-scrollbar>
      <el-menu
        :default-active="route.path"
        :collapse="appStore.sidebarCollapsed"
        :collapse-transition="false"
        router
        class="sidebar-menu"
      >
        <template v-for="menu in menuTree" :key="menu.id">
          <!-- 有子菜单 -->
          <el-sub-menu v-if="menu.children && menu.children.length > 0" :index="menu.path || String(menu.id)">
            <template #title>
              <el-icon v-if="menu.icon"><component :is="menu.icon" /></el-icon>
              <span>{{ menu.meta?.title || menu.name }}</span>
            </template>
            <template v-for="child in menu.children" :key="child.id">
              <el-sub-menu v-if="child.children && child.children.length > 0"
                :index="child.path || String(child.id)">
                <template #title>{{ child.meta?.title || child.name }}</template>
                <el-menu-item
                  v-for="sub in child.children"
                  :key="sub.id"
                  :index="sub.path"
                >
                  <el-icon v-if="sub.icon"><component :is="sub.icon" /></el-icon>
                  <span>{{ sub.meta?.title || sub.name }}</span>
                </el-menu-item>
              </el-sub-menu>
              <el-menu-item v-else :index="child.path">
                <el-icon v-if="child.icon"><component :is="child.icon" /></el-icon>
                <span>{{ child.meta?.title || child.name }}</span>
              </el-menu-item>
            </template>
          </el-sub-menu>
          <!-- 无子菜单 -->
          <el-menu-item v-else :index="menu.path">
            <el-icon v-if="menu.icon"><component :is="menu.icon" /></el-icon>
            <span>{{ menu.meta?.title || menu.name }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-scrollbar>
  </aside>
</template>

<style scoped>
.sidebar {
  width: var(--sidebar-width);
  height: 100vh;
  background: var(--color-bg-elevated);
  border-right: 1px solid var(--color-border-light);
  display: flex;
  flex-direction: column;
  transition: width var(--transition-base);
  flex-shrink: 0;
}

.sidebar.collapsed {
  width: var(--sidebar-collapsed-width);
}

.sidebar-logo {
  height: var(--navbar-height);
  display: flex;
  align-items: center;
  padding: 0 var(--space-4);
  gap: var(--space-3);
  border-bottom: 1px solid var(--color-border-light);
}

.logo-img {
  width: 32px;
  height: 32px;
}

.logo-text {
  font-size: var(--font-size-lg);
  font-weight: 700;
  color: var(--color-text-primary);
  white-space: nowrap;
}

/* ===== el-menu 配色覆盖 ===== */
.sidebar-menu {
  border-right: none !important;
  flex: 1;
}

/* 菜单整体背景 */
.sidebar-menu :deep(.el-menu) {
  background: var(--color-bg-elevated);
}

/* 菜单项默认文字颜色 */
.sidebar-menu :deep(.el-menu-item) {
  color: var(--color-text-secondary);
}

/* 菜单项 hover */
.sidebar-menu :deep(.el-menu-item:hover) {
  background: var(--color-bg-muted) !important;
  color: var(--color-text-primary);
}

/* 菜单项 active */
.sidebar-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, rgba(59,130,246,0.12) 0%, transparent 100%);
  color: var(--color-primary-500);
  border-right: 3px solid var(--color-primary-500);
}

/* SubMenu 标题默认颜色 */
.sidebar-menu :deep(.el-sub-menu__title) {
  color: var(--color-text-secondary);
}

/* SubMenu 标题 hover */
.sidebar-menu :deep(.el-sub-menu__title:hover) {
  background: var(--color-bg-muted) !important;
  color: var(--color-text-primary);
}

/* SubMenu 展开组背景 */
.sidebar-menu :deep(.el-menu--inline) {
  background: var(--color-bg-subtle) !important;
}

/* SubMenu 展开后子菜单项 active */
.sidebar-menu :deep(.el-menu--inline .el-menu-item.is-active) {
  background: linear-gradient(90deg, rgba(59,130,246,0.12) 0%, transparent 100%);
  color: var(--color-primary-500);
  border-right: 3px solid var(--color-primary-500);
}
</style>
