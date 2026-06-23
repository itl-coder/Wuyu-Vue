<script setup lang="ts">
/**
 * NavSettings — 导航设置面板（参照 RuoYi 布局设置）
 *
 * 所有修改即时预览，点击「保存设置」一次性提交到 MySQL
 * 关闭面板不保存 → 刷新页面后恢复数据库中的值
 */
import { ref, computed } from 'vue'
import { useAppStore } from '@/stores/modules/app'
import { useConfigStore } from '@/stores/modules/config'
import { resetUserSettings } from '@/api/setting'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'
import { Sunny, Moon, RefreshRight } from '@element-plus/icons-vue'

const appStore = useAppStore()
const configStore = useConfigStore()

/** 主题色 — computed 双向绑定 configStore */
const themeColor = computed({
  get: () => configStore.primaryColor,
  set: (v) => handleThemeColorChange(v),
})
const savingColor = ref(false)
const saving = ref(false)

const sizeOptions = [
  { label: '默认', value: 'default' },
  { label: '中等', value: 'medium' },
  { label: '小型', value: 'small' },
  { label: '迷你', value: 'mini' },
] as const

/** 主题色变更 → 即时注入 CSS 变量 + 异步保存到 sys_config */
async function handleThemeColorChange(color: string | null) {
  if (!color) return
  configStore.primaryColor = color
  configStore.injectColors()
  savingColor.value = true
  try {
    await request.put('/system/configs/key/sys_primary_color', { configValue: color })
  } catch { /* 保存失败但本地已生效 */ }
  finally { savingColor.value = false }
}

/** 预设主题色 */
const presetColors = [
  '#3b82f6', // 蓝
  '#8b5cf6', // 紫
  '#ec4899', // 粉
  '#ef4444', // 红
  '#f59e0b', // 橙
  '#10b981', // 绿
  '#06b6d4', // 青
  '#18181b', // 黑
]

/** 保存所有导航设置到数据库 */
async function handleSave() {
  saving.value = true
  await appStore.saveSettingsToDb()
  saving.value = false
}

/** 重置为默认值 → 删除DB记录 → 本地恢复默认 → 保存默认值到DB（瞬间恢复） */
async function handleReset() {
  try {
    await resetUserSettings()          // DELETE /api/user/settings
    appStore.resetNavSettings()        // 本地恢复 DEFAULTS
    await appStore.saveSettingsToDb()  // 保存默认值到 DB（持久化）
    ElMessage.success('已重置为默认设置')
  } catch {
    ElMessage.error('重置失败，请稍后重试')
  }
}
</script>

<template>
  <el-drawer
    :model-value="true"
    direction="rtl"
    size="310px"
    title="导航设置"
    :close-on-click-modal="true"
    @update:model-value="$emit('close')"
  >
    <div class="settings-body">
      <!-- ===== 主题模式 ===== -->
      <div class="setting-group">
        <h4 class="group-title">主题模式</h4>
        <div class="theme-options">
          <div
            class="theme-card"
            :class="{ active: appStore.theme === 'light' }"
            @click="appStore.setTheme('light')"
          >
            <div class="theme-preview light-preview">
              <el-icon :size="18"><Sunny /></el-icon>
            </div>
            <span>浅色</span>
          </div>
          <div
            class="theme-card"
            :class="{ active: appStore.theme === 'dark' }"
            @click="appStore.setTheme('dark')"
          >
            <div class="theme-preview dark-preview">
              <el-icon :size="18"><Moon /></el-icon>
            </div>
            <span>深色</span>
          </div>
        </div>
      </div>

      <!-- ===== 主题色 ===== -->
      <div class="setting-group">
        <h4 class="group-title">主题色</h4>
        <div class="color-section">
          <div class="color-picker-row">
            <el-color-picker
              v-model="themeColor"
              :disabled="savingColor"
            />
            <code class="color-hex">{{ themeColor }}</code>
          </div>
          <div class="preset-colors">
            <span
              v-for="c in presetColors"
              :key="c"
              class="preset-dot"
              :class="{ active: themeColor === c }"
              :style="{ background: c }"
              @click="handleThemeColorChange(c)"
            />
          </div>
        </div>
      </div>

      <!-- ===== 布局尺寸 ===== -->
      <div class="setting-group">
        <h4 class="group-title">布局尺寸</h4>
        <el-radio-group
          :model-value="appStore.layoutSize"
          @change="appStore.updateNavSettings({ layoutSize: $event as string })"
          size="small"
        >
          <el-radio-button
            v-for="opt in sizeOptions"
            :key="opt.value"
            :value="opt.value"
          >
            {{ opt.label }}
          </el-radio-button>
        </el-radio-group>
      </div>

      <!-- ===== 界面设置 ===== -->
      <div class="setting-group">
        <h4 class="group-title">界面设置</h4>
        <div class="toggle-list">
          <div class="toggle-item">
            <span>固定 Header</span>
            <el-switch
              :model-value="appStore.fixedHeader"
              @change="appStore.updateNavSettings({ fixedHeader: $event as boolean })"
            />
          </div>
          <div class="toggle-item">
            <span>侧边栏 Logo</span>
            <el-switch
              :model-value="appStore.showLogo"
              @change="appStore.updateNavSettings({ showLogo: $event as boolean })"
            />
          </div>
          <div class="toggle-item">
            <span>标签视图 (TagsView)</span>
            <el-switch
              :model-value="appStore.showTagsView"
              @change="appStore.updateNavSettings({ showTagsView: $event as boolean })"
            />
          </div>
          <div class="toggle-item">
            <span>面包屑导航</span>
            <el-switch
              :model-value="appStore.showBreadcrumb"
              @change="appStore.updateNavSettings({ showBreadcrumb: $event as boolean })"
            />
          </div>
        </div>
      </div>

      <!-- ===== 操作按钮 ===== -->
      <div class="setting-footer">
        <el-button type="primary" :loading="saving" @click="handleSave">
          保存设置
        </el-button>
        <el-button type="warning" plain @click="handleReset">
          <el-icon><RefreshRight /></el-icon> 重置
        </el-button>
      </div>

      <p class="save-hint">修改即时预览，点击「保存设置」持久化到数据库</p>
    </div>
  </el-drawer>
</template>

<script lang="ts">
export default { emits: ['close'] }
</script>

<style scoped>
.settings-body {
  display: flex; flex-direction: column; gap: var(--space-6);
}

.setting-group {
  padding-bottom: var(--space-4);
  border-bottom: 1px solid var(--color-border-light);
}
.setting-group:last-of-type { border-bottom: none; }

.group-title {
  font-size: var(--font-size-sm); font-weight: 600;
  color: var(--color-text-secondary);
  margin: 0 0 var(--space-4) 0;
  text-transform: uppercase; letter-spacing: 0.05em;
}

/* ===== 主题卡片 ===== */
.theme-options {
  display: flex; gap: var(--space-3);
}
.theme-card {
  flex: 1; text-align: center; cursor: pointer;
  padding: var(--space-3); border-radius: var(--radius-lg);
  border: 2px solid var(--color-border-light);
  transition: all var(--transition-fast);
  font-size: var(--font-size-xs); color: var(--color-text-tertiary);
}
.theme-card.active {
  border-color: var(--color-primary-500);
  color: var(--color-primary-600);
}
.theme-preview {
  width: 48px; height: 48px; margin: 0 auto var(--space-2);
  border-radius: var(--radius-lg);
  display: flex; align-items: center; justify-content: center;
}
.light-preview {
  background: #ffffff; border: 1px solid #e2e8f0; color: #f59e0b;
}
.dark-preview {
  background: #1e293b; border: 1px solid #334155; color: #fbbf24;
}

/* ===== 主题色选择 ===== */
.color-section {
  display: flex; flex-direction: column; gap: var(--space-3);
}
.color-picker-row {
  display: flex; align-items: center; gap: var(--space-3);
}
.color-hex {
  font-family: var(--font-family-mono); font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  background: var(--color-bg-muted);
  padding: 2px 10px; border-radius: var(--radius-sm);
}
.preset-colors {
  display: flex; gap: var(--space-2); flex-wrap: wrap;
}
.preset-dot {
  width: 24px; height: 24px; border-radius: 50%;
  cursor: pointer; border: 2px solid transparent;
  transition: all var(--transition-fast);
  box-shadow: 0 1px 3px rgba(0,0,0,0.12);
}
.preset-dot:hover {
  transform: scale(1.2);
  box-shadow: 0 2px 8px rgba(0,0,0,0.2);
}
.preset-dot.active {
  border-color: var(--color-text-primary);
  box-shadow: 0 0 0 2px var(--color-bg-base), 0 0 0 4px currentColor;
}

/* ===== 开关列表 ===== */
.toggle-list {
  display: flex; flex-direction: column; gap: var(--space-2);
}
.toggle-item {
  display: flex; justify-content: space-between; align-items: center;
  padding: var(--space-2) 0;
  font-size: var(--font-size-sm);
  color: var(--color-text-primary);
}

/* ===== 底部按钮 ===== */
.setting-footer {
  display: flex; gap: var(--space-3);
  padding-top: var(--space-2);
}
.setting-footer .el-button {
  flex: 1;
}
.save-hint {
  font-size: var(--font-size-xs);
  color: var(--color-text-tertiary);
  text-align: center;
  margin: 0;
}
</style>
