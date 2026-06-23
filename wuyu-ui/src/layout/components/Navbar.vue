<script setup lang="ts">
import { ref } from 'vue'
import { useAppStore } from '@/stores/modules/app'
import { useUserStore } from '@/stores/modules/user'
import { useRouter } from 'vue-router'
import { useFullscreen } from '@/composables/useFullscreen'
import ThemeSwitch from '@/components/ThemeSwitch.vue'
import NavSettings from './NavSettings.vue'
import { Fold, Expand, FullScreen, Aim } from '@element-plus/icons-vue'

const appStore = useAppStore()
const userStore = useUserStore()
const router = useRouter()

const { isFullscreen, toggleFullscreen } = useFullscreen()
const showSettings = ref(false)

function handleLogout() {
  userStore.logout()
  router.push('/login')
}
</script>

<template>
  <header class="navbar" :class="{ 'navbar-fixed': appStore.fixedHeader }">
    <div class="navbar-left">
      <!-- 折叠按钮 -->
      <el-tooltip :content="appStore.sidebarCollapsed ? '展开侧边栏' : '折叠侧边栏'" placement="bottom">
        <el-button
          :icon="appStore.sidebarCollapsed ? Expand : Fold"
          text
          @click="appStore.toggleSidebar()"
          class="collapse-btn"
        />
      </el-tooltip>

      <!-- 面包屑（受 showBreadcrumb 控制） -->
      <el-breadcrumb v-if="appStore.showBreadcrumb" separator="/">
        <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item v-if="$route.meta?.title">
          {{ $route.meta.title }}
        </el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <div class="navbar-right">
      <!-- 布局尺寸 -->
      <el-dropdown trigger="click" @command="(v: string) => appStore.updateNavSettings({ layoutSize: v })">
        <el-tooltip content="布局尺寸" placement="bottom">
          <el-button text class="nav-btn">
            <el-icon :size="16"><Monitor /></el-icon>
          </el-button>
        </el-tooltip>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item
              v-for="s in [
                { label: '默认', value: 'default' },
                { label: '中等', value: 'medium' },
                { label: '小型', value: 'small' },
                { label: '迷你', value: 'mini' },
              ]"
              :key="s.value"
              :command="s.value"
              :class="{ 'is-active': appStore.layoutSize === s.value }"
            >
              {{ s.label }}
              <el-icon v-if="appStore.layoutSize === s.value" style="margin-left:auto"><Check /></el-icon>
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>

      <!-- 全屏切换 -->
      <el-tooltip :content="isFullscreen ? '退出全屏' : '全屏'" placement="bottom">
        <el-button text class="nav-btn" @click="toggleFullscreen">
          <el-icon :size="16">
            <FullScreen v-if="!isFullscreen" />
            <Aim v-else />
          </el-icon>
        </el-button>
      </el-tooltip>

      <!-- 主题切换 -->
      <ThemeSwitch />

      <!-- 导航设置 -->
      <el-tooltip content="导航设置" placement="bottom">
        <el-button text class="nav-btn" @click="showSettings = true">
          <el-icon :size="16"><Setting /></el-icon>
        </el-button>
      </el-tooltip>

      <!-- 演示模式标识 -->
      <el-tooltip
        v-if="userStore.isDemo"
        content="演示账号仅可查看数据，不支持增删改操作"
        placement="bottom"
      >
        <span class="demo-badge">
          <el-icon :size="13"><WarningFilled /></el-icon>
          演示模式
        </span>
      </el-tooltip>

      <!-- 用户下拉 -->
      <el-dropdown trigger="click">
        <div class="user-info">
          <el-avatar :size="32" :icon="UserFilled" />
          <span class="username">{{ userStore.user?.nickname || userStore.user?.username }}</span>
          <el-icon><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item disabled>
              {{ userStore.user?.username }} ({{ userStore.roles.join(', ') }})
            </el-dropdown-item>
            <el-dropdown-item divided @click="handleLogout">
              退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>

    <!-- 导航设置面板 -->
    <NavSettings v-if="showSettings" @close="showSettings = false" />
  </header>
</template>

<style scoped>
.navbar {
  height: var(--navbar-height);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 var(--space-4);
  background: var(--color-bg-elevated);
  border-bottom: 1px solid var(--color-border-light);
  flex-shrink: 0;
  z-index: 1000;
}

/* ===== 固定 Header ===== */
.navbar-fixed {
  position: sticky;
  top: 0;
  box-shadow: var(--shadow-sm);
}

.navbar-left {
  display: flex;
  align-items: center;
  gap: var(--space-3);
}

.navbar-right {
  display: flex;
  align-items: center;
  gap: var(--space-2);
}

/* ===== 导航按钮 ===== */
.nav-btn {
  width: 34px; height: 34px;
  display: flex; align-items: center; justify-content: center;
  border-radius: var(--radius-md);
  color: var(--color-text-tertiary);
  transition: all var(--transition-fast);
}
.nav-btn:hover {
  background: var(--color-bg-subtle);
  color: var(--color-text-primary);
}

/* ===== 用户信息 ===== */
.user-info {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  cursor: pointer;
  padding: var(--space-1) var(--space-2);
  border-radius: var(--radius-lg);
  transition: background var(--transition-fast);
}
.user-info:hover {
  background: var(--color-bg-muted);
}
.username {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
}

/* 下拉激活状态标记 */
:deep(.is-active) {
  font-weight: 600;
  color: var(--color-primary-600);
}

/* ===== 演示模式标识 ===== */
.demo-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 2px 10px;
  border-radius: var(--radius-full);
  background: var(--color-warning-10, rgba(251, 191, 36, 0.1));
  border: 1px solid var(--color-warning-20, rgba(251, 191, 36, 0.2));
  color: var(--color-warning, #fbbf24);
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.03em;
  cursor: default;
  user-select: none;
}
</style>
