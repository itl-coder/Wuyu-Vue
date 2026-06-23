import request from '@/utils/request'

/** 获取当前用户的导航设置（Map<key, value>） */
export function getUserSettings(): Promise<Record<string, string>> {
  return request.get('/user/settings')
}

/** 保存当前用户的导航设置 */
export function saveUserSettings(settings: Record<string, string>): Promise<void> {
  return request.post('/user/settings', settings)
}

/** 重置当前用户的导航设置 */
export function resetUserSettings(): Promise<void> {
  return request.delete('/user/settings')
}
