import request from '@/utils/request'

export interface UiTheme {
  id?: number
  designKey: string
  borderRadius: 'sharp' | 'rounded' | 'pill'
  fontFamily: 'sans' | 'serif' | 'mono'
  shadowStyle: 'flat' | 'subtle' | 'elevated'
  inputStyle: 'outline' | 'filled' | 'underline'
  isSystem?: number
}

/** 获取所有 UI 主题 */
export function getUiThemes(): Promise<UiTheme[]> {
  return request.get('/system/ui-themes')
}

/** 根据设计 Key 获取 UI 主题 */
export function getUiThemeByKey(designKey: string): Promise<UiTheme> {
  return request.get(`/system/ui-themes/key/${designKey}`)
}

/** 更新 UI 主题 */
export function updateUiTheme(theme: UiTheme): Promise<void> {
  return request.put('/system/ui-themes', theme)
}

/** 重置 UI 主题为系统默认 */
export function resetUiTheme(designKey: string): Promise<void> {
  return request.delete(`/system/ui-themes/reset/${designKey}`)
}
