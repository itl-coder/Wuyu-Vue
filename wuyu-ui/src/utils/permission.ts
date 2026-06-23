/** 权限判断 —— 纯函数。* 通配符表示拥有所有权限 */
export function hasPermission(permissions: string[], required: string): boolean {
  if (!required) return true
  if (!permissions || permissions.length === 0) return false
  // 超级管理员通配符：拥有所有权限
  if (permissions.includes('*') || permissions.includes('*:*:*')) return true
  return permissions.includes(required)
}

export function hasAnyPermission(permissions: string[], required: string[]): boolean {
  if (!required || required.length === 0) return true
  return required.some((p) => hasPermission(permissions, p))
}

export function hasAllPermissions(permissions: string[], required: string[]): boolean {
  if (!required || required.length === 0) return true
  return required.every((p) => hasPermission(permissions, p))
}
