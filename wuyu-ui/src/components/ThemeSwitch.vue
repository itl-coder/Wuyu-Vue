<script setup lang="ts">
/**
 * ThemeSwitch — 主题切换按钮
 *
 * View Transition 圆形扩散动画
 * 参考: Element Plus 官网 / Shadcn/ui / VitePress
 *
 * 使用:
 *   <ThemeSwitch />
 */
import { ref, onMounted } from 'vue'
import { Sunny, Moon } from '@element-plus/icons-vue'
import { useThemeTransition } from '@/composables/useThemeTransition'

const { getTheme, initTheme, toggleTheme } = useThemeTransition()
const current = ref(getTheme())

onMounted(() => {
  current.value = initTheme()
})

function handleClick(event: MouseEvent) {
  current.value = toggleTheme(event)
}
</script>

<template>
  <el-tooltip :content="current === 'light' ? '暗黑模式' : '明亮模式'" placement="bottom">
    <button
      class="theme-switch"
      :class="{ dark: current === 'dark' }"
      :aria-label="current === 'light' ? '切换到暗黑模式' : '切换到明亮模式'"
      @click="handleClick"
    >
      <span class="switch-icon">
        <el-icon :size="18" class="icon-sun"><Sunny /></el-icon>
        <el-icon :size="18" class="icon-moon"><Moon /></el-icon>
      </span>
    </button>
  </el-tooltip>
</template>

<style scoped>
/* ==================== 按钮 ==================== */
.theme-switch {
  position: relative;
  width: 38px;
  height: 38px;
  border-radius: 50%;
  border: 1.5px solid var(--color-border-light);
  background: var(--color-bg-subtle);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition:
    border-color 0.2s,
    box-shadow 0.2s,
    background 0.2s;
  overflow: hidden;
  padding: 0;
  outline: none;
}
.theme-switch:hover {
  border-color: var(--color-primary-400);
  box-shadow: 0 0 0 3px rgba(59,130,246,0.12);
}
.theme-switch:focus-visible {
  box-shadow: 0 0 0 3px var(--color-primary-300);
}

/* ==================== 图标容器 ==================== */
.switch-icon {
  position: relative;
  width: 18px;
  height: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* ==================== 太阳/月亮 切换动画 ==================== */
.icon-sun,
.icon-moon {
  position: absolute;
  transition:
    opacity   0.3s cubic-bezier(0.4, 0, 0.2, 1),
    transform 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
  color: var(--color-text-secondary);
}

/* 亮色模式: 太阳可见，月亮隐藏 */
.icon-sun {
  opacity: 1;
  transform: rotate(0deg) scale(1);
}
.theme-switch.dark .icon-sun {
  opacity: 0;
  transform: rotate(90deg) scale(0.5);
}

/* 暗黑模式: 月亮可见，太阳隐藏 */
.icon-moon {
  opacity: 0;
  transform: rotate(-90deg) scale(0.5);
  color: #fbbf24;
}
.theme-switch.dark .icon-moon {
  opacity: 1;
  transform: rotate(0deg) scale(1);
}

/* ==================== 暗黑模式按钮微光 ==================== */
.theme-switch.dark {
  border-color: rgba(251,191,36,0.25);
  background: rgba(251,191,36,0.08);
}
.theme-switch.dark:hover {
  border-color: rgba(251,191,36,0.4);
  box-shadow: 0 0 0 3px rgba(251,191,36,0.12);
}
</style>
