import { useConfigStore } from '@/stores/modules/config'
import { getUiThemeByKey } from '@/api/theme'
import type { UiTheme } from '@/api/theme'
import request from '@/utils/request'

export interface ThemeColors {
  primary: string
  success: string
  warning: string
  danger: string
  name: string
}

// ============================================================
// 12 套登录页 → 后台配色映射（硬编码回退 + DB 覆盖）
// ============================================================
export const DESIGN_THEME_MAP: Record<string, ThemeColors> = {
  default: { name: '默认蓝紫', primary: '#3b82f6', success: '#10b981', warning: '#f59e0b', danger: '#ef4444' },
  split:   { name: '靛蓝分割', primary: '#6366f1', success: '#10b981', warning: '#f59e0b', danger: '#ef4444' },
  glass:   { name: '玻璃雾紫', primary: '#8b5cf6', success: '#34d399', warning: '#fbbf24', danger: '#f87171' },
  neon:    { name: '霓虹粉彩', primary: '#ff2d95', success: '#00e5ff', warning: '#fbbf24', danger: '#ff3366' },
  waves:   { name: '海浪砂蓝', primary: '#3a5a78', success: '#5a8a6a', warning: '#c9a84c', danger: '#c1554a' },
  space:   { name: '星空暗紫', primary: '#8b5cf6', success: '#34d399', warning: '#fbbf24', danger: '#f87171' },
  minimal: { name: '极简墨灰', primary: '#18181b', success: '#16a34a', warning: '#d97706', danger: '#dc2626' },
  edu:     { name: '教务深蓝', primary: '#1e3a5f', success: '#2d6a4f', warning: '#c9a84c', danger: '#b91c1c' },
  fruit:   { name: '鲜果暖橙', primary: '#f4842c', success: '#22c55e', warning: '#d97706', danger: '#ef4444' },
  grade:   { name: '成绩朱红', primary: '#c1292e', success: '#2d6a4f', warning: '#d97706', danger: '#991b1b' },
  library: { name: '馆藏暖棕', primary: '#3d2b1f', success: '#2c4a3e', warning: '#b8860b', danger: '#8b2500' },
  cyber:   { name: '科技电青', primary: '#00b8d4', success: '#00e676', warning: '#ffb800', danger: '#ff3366' },
}

// ============================================================
// UI 主题默认值（硬编码回退，DB 有值时优先）
// ============================================================
const UI_THEME_DEFAULTS: Record<string, Omit<UiTheme, 'designKey' | 'id' | 'isSystem'>> = {
  default: { borderRadius: 'rounded', fontFamily: 'sans',  shadowStyle: 'subtle',   inputStyle: 'outline' },
  split:   { borderRadius: 'rounded', fontFamily: 'sans',  shadowStyle: 'elevated', inputStyle: 'filled' },
  glass:   { borderRadius: 'pill',    fontFamily: 'sans',  shadowStyle: 'elevated', inputStyle: 'filled' },
  neon:    { borderRadius: 'sharp',   fontFamily: 'mono',  shadowStyle: 'elevated', inputStyle: 'outline' },
  waves:   { borderRadius: 'rounded', fontFamily: 'serif', shadowStyle: 'subtle',   inputStyle: 'filled' },
  space:   { borderRadius: 'pill',    fontFamily: 'mono',  shadowStyle: 'elevated', inputStyle: 'outline' },
  minimal: { borderRadius: 'sharp',   fontFamily: 'sans',  shadowStyle: 'flat',     inputStyle: 'underline' },
  edu:     { borderRadius: 'sharp',   fontFamily: 'sans',  shadowStyle: 'subtle',   inputStyle: 'outline' },
  fruit:   { borderRadius: 'pill',    fontFamily: 'sans',  shadowStyle: 'elevated', inputStyle: 'filled' },
  grade:   { borderRadius: 'sharp',   fontFamily: 'sans',  shadowStyle: 'flat',     inputStyle: 'underline' },
  library: { borderRadius: 'sharp',   fontFamily: 'serif', shadowStyle: 'flat',     inputStyle: 'underline' },
  cyber:   { borderRadius: 'sharp',   fontFamily: 'mono',  shadowStyle: 'elevated', inputStyle: 'outline' },
}

// ============================================================
// 圆角 / 阴影 / 字体 / 输入框 → CSS 变量映射
// ============================================================
const RADIUS_MAP: Record<string, Record<string, string>> = {
  sharp:   { '--radius-sm': '2px', '--radius-md': '4px', '--radius-lg': '6px', '--radius-xl': '8px', '--radius-2xl': '12px' },
  rounded: { '--radius-sm': '4px', '--radius-md': '6px', '--radius-lg': '8px', '--radius-xl': '12px', '--radius-2xl': '16px' },
  pill:    { '--radius-sm': '6px', '--radius-md': '10px', '--radius-lg': '14px', '--radius-xl': '18px', '--radius-2xl': '24px' },
}

const FONT_MAP: Record<string, string> = {
  sans:  "-apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', sans-serif",
  serif: "'Georgia', 'Noto Serif SC', 'STSong', 'Songti SC', 'SimSun', serif",
  mono:  "'SF Mono', 'JetBrains Mono', 'Cascadia Code', 'Consolas', 'Menlo', monospace",
}

const SHADOW_MAP: Record<string, Record<string, string>> = {
  flat:     { '--shadow-xs': 'none', '--shadow-sm': 'none', '--shadow-md': '0 1px 2px rgba(0,0,0,0.04)', '--shadow-lg': '0 2px 4px rgba(0,0,0,0.04)' },
  subtle:   { '--shadow-xs': '0 1px 2px rgba(0,0,0,0.03)', '--shadow-sm': '0 1px 3px rgba(0,0,0,0.04)', '--shadow-md': '0 4px 6px rgba(0,0,0,0.05)', '--shadow-lg': '0 10px 15px rgba(0,0,0,0.06)' },
  elevated: { '--shadow-xs': '0 1px 3px rgba(0,0,0,0.06)', '--shadow-sm': '0 2px 8px rgba(0,0,0,0.08)', '--shadow-md': '0 8px 24px rgba(0,0,0,0.1)', '--shadow-lg': '0 16px 40px rgba(0,0,0,0.12)' },
}

const INPUT_STYLE_MAP: Record<string, Record<string, string>> = {
  outline:   {
    '--input-border': '1px solid var(--color-border-light)',
    '--input-bg': 'var(--color-bg-base)',
    '--input-radius': 'var(--radius-md)',
    '--input-border-bottom': 'none',
  },
  filled:    {
    '--input-border': '1px solid transparent',
    '--input-bg': 'var(--color-bg-muted)',
    '--input-radius': 'var(--radius-lg)',
    '--input-border-bottom': 'none',
  },
  underline: {
    '--input-border': 'none',
    '--input-bg': 'transparent',
    '--input-radius': '0px',
    '--input-border-bottom': '1px solid var(--color-border-light)',
  },
}

// ============================================================
// 应用函数
// ============================================================

/**
 * 应用设计主题（颜色 + UI 元素，全站即时生效）
 *
 * 1. 颜色：configStore + injectColors + DB 保存
 * 2. UI tokens：CSS 变量注入 + 尝试从 DB 加载覆盖
 */
export async function applyDesignTheme(designKey: string): Promise<void> {
  const configStore = useConfigStore()

  // ---- 颜色 ----
  const theme = DESIGN_THEME_MAP[designKey]
  if (theme) {
    configStore.primaryColor = theme.primary
    configStore.successColor = theme.success
    configStore.warningColor = theme.warning
    configStore.dangerColor = theme.danger
    configStore.injectColors()

    const colorKeys = [
      { key: 'sys_primary_color', value: theme.primary },
      { key: 'sys_success_color', value: theme.success },
      { key: 'sys_warning_color', value: theme.warning },
      { key: 'sys_danger_color', value: theme.danger },
    ]
    Promise.allSettled(colorKeys.map(({ key, value }) =>
      request.put(`/system/configs/key/${key}`, { configValue: value })
    ))
  }

  // ---- UI 元素 ----
  await applyUiTokens(designKey)
}

/**
 * 应用 UI 元素主题（圆角/字体/阴影/输入框）
 * 优先从 DB 加载用户自定义值，DB 无数据时使用硬编码默认值
 */
export async function applyUiTokens(designKey: string): Promise<UiTheme | null> {
  const root = document.documentElement

  // 尝试从 DB 加载
  let token: UiTheme | null = null
  try {
    token = await getUiThemeByKey(designKey)
  } catch {
    // DB 不可用，使用默认值
  }

  const defaults = UI_THEME_DEFAULTS[designKey] || UI_THEME_DEFAULTS['default']
  const borderRadius = token?.borderRadius || defaults.borderRadius
  const fontFamily = token?.fontFamily || defaults.fontFamily
  const shadowStyle = token?.shadowStyle || defaults.shadowStyle
  const inputStyle = token?.inputStyle || defaults.inputStyle

  // 注入圆角
  const radii = RADIUS_MAP[borderRadius] || RADIUS_MAP['rounded']
  Object.entries(radii).forEach(([k, v]) => root.style.setProperty(k, v))

  // 注入字体
  const font = FONT_MAP[fontFamily] || FONT_MAP['sans']
  root.style.setProperty('--font-family-base', font)

  // 注入阴影
  const shadows = SHADOW_MAP[shadowStyle] || SHADOW_MAP['subtle']
  Object.entries(shadows).forEach(([k, v]) => root.style.setProperty(k, v))

  // 注入输入框样式
  const inputs = INPUT_STYLE_MAP[inputStyle] || INPUT_STYLE_MAP['outline']
  Object.entries(inputs).forEach(([k, v]) => root.style.setProperty(k, v))

  return token
}

export function getDesignTheme(designKey: string): ThemeColors | undefined {
  return DESIGN_THEME_MAP[designKey]
}

export { UI_THEME_DEFAULTS }
