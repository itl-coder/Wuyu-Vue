import request from '@/utils/request'

export interface RoleInfo {
  id: number
  roleName: string
  roleKey: string
  roleSort: number
  status: number
  remark: string
  createTime: string
}

export function getRoleList(): Promise<RoleInfo[]> {
  return request.get('/system/roles')
}

export function addRole(data: Partial<RoleInfo>): Promise<void> {
  return request.post('/system/roles', data)
}

export function updateRole(id: number, data: Partial<RoleInfo>): Promise<void> {
  return request.put(`/system/roles/${id}`, data)
}

export function deleteRoles(ids: number[]): Promise<void> {
  return request.delete(`/system/roles/${ids.join(',')}`)
}

export function getRoleMenuIds(roleId: number): Promise<number[]> {
  return request.get(`/system/roles/${roleId}/menus`)
}

export function assignRoleMenus(roleId: number, menuIds: number[]): Promise<void> {
  return request.put(`/system/roles/${roleId}/menus`, { menuIds })
}
