<script setup lang="ts">
import { useUserStore } from '@/stores/modules/user'
import { useConfigStore } from '@/stores/modules/config'
import { UserFilled, Setting, Menu, Files, Monitor } from '@element-plus/icons-vue'

const userStore = useUserStore()
const configStore = useConfigStore()

const stats = [
  { label: '用户数', value: 2, icon: UserFilled, color: 'var(--color-primary-500)' },
  { label: '角色数', value: 2, icon: Setting, color: 'var(--color-success)' },
  { label: '菜单数', value: 28, icon: Menu, color: 'var(--color-warning)' },
  { label: 'API数', value: 32, icon: Monitor, color: 'var(--color-info)' },
]
</script>

<template>
  <div class="dashboard">
    <!-- 欢迎卡片 -->
    <div class="welcome-card">
      <div class="welcome-text">
        <h1>欢迎回来，{{ userStore.user?.nickname || '管理员' }}</h1>
        <p>{{ configStore.systemName }} — SpringBoot 3.3 + Vue3 + Element Plus</p>
      </div>
      <div class="welcome-icon">
        <el-icon :size="48"><Files /></el-icon>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div v-for="stat in stats" :key="stat.label" class="stat-card" :style="{ '--card-color': stat.color }">
        <div class="stat-icon">
          <el-icon :size="24"><component :is="stat.icon" /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stat.value }}</span>
          <span class="stat-label">{{ stat.label }}</span>
        </div>
      </div>
    </div>

    <!-- 快捷入口 -->
    <div class="quick-links">
      <h3>快速开始</h3>
      <div class="links-grid">
        <router-link to="/system/user" class="quick-link">
          <el-icon :size="20"><UserFilled /></el-icon>
          <span>用户管理</span>
        </router-link>
        <router-link to="/system/role" class="quick-link">
          <el-icon :size="20"><Setting /></el-icon>
          <span>角色管理</span>
        </router-link>
        <router-link to="/system/menu" class="quick-link">
          <el-icon :size="20"><Menu /></el-icon>
          <span>菜单管理</span>
        </router-link>
        <router-link to="/tool/config" class="quick-link">
          <el-icon :size="20"><Monitor /></el-icon>
          <span>系统配置</span>
        </router-link>
      </div>
    </div>
  </div>
</template>

<style scoped>
.welcome-card {
  display: flex; justify-content: space-between; align-items: center;
  padding: var(--space-8) var(--space-8);
  background: linear-gradient(135deg, var(--color-primary-500), #8b5cf6);
  border-radius: var(--radius-xl);
  color: white;
  margin-bottom: var(--space-6);
}

.welcome-card h1 { font-size: var(--font-size-2xl); font-weight: 700; margin-bottom: var(--space-2); }
.welcome-card p { opacity: 0.9; font-size: var(--font-size-base); }

.stats-grid {
  display: grid; grid-template-columns: repeat(4, 1fr);
  gap: var(--space-4); margin-bottom: var(--space-6);
}

.stat-card {
  padding: var(--space-6);
  background: var(--color-bg-elevated);
  border: 1px solid var(--color-border-light);
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-sm);
  display: flex; align-items: center; gap: var(--space-4);
  transition: transform var(--transition-fast), box-shadow var(--transition-fast);
  cursor: default;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.stat-icon {
  width: 48px; height: 48px;
  display: flex; align-items: center; justify-content: center;
  background: color-mix(in srgb, var(--card-color) 15%, transparent);
  color: var(--card-color);
  border-radius: var(--radius-lg);
}

.stat-value { font-size: var(--font-size-3xl); font-weight: 700; display: block; }
.stat-label { font-size: var(--font-size-sm); color: var(--color-text-tertiary); }

.quick-links h3 {
  font-size: var(--font-size-lg); font-weight: 600;
  margin-bottom: var(--space-4);
}

.links-grid {
  display: grid; grid-template-columns: repeat(4, 1fr); gap: var(--space-4);
}

.quick-link {
  padding: var(--space-6);
  background: var(--color-bg-elevated);
  border: 1px solid var(--color-border-light);
  border-radius: var(--radius-xl);
  display: flex; align-items: center; gap: var(--space-3);
  color: var(--color-text-primary);
  text-decoration: none;
  transition: all var(--transition-fast);
}

.quick-link:hover {
  border-color: var(--color-primary-500);
  color: var(--color-primary-600);
}

@media (max-width: 768px) {
  .stats-grid, .links-grid { grid-template-columns: repeat(2, 1fr); }
}
</style>
