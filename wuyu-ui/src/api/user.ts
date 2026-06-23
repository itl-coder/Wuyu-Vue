import request from '@/utils/request'
import type { UserInfo } from 'types/user'
import type { PageResult } from 'types/api'

export function getUserList(params: { pageNum: number; pageSize: number; keyword?: string }): Promise<PageResult<UserInfo>> {
  return request.get('/system/users', { params })
}

export function getUserById(id: number): Promise<UserInfo> {
  return request.get(`/system/users/${id}`)
}

export function addUser(data: Partial<UserInfo>): Promise<void> {
  return request.post('/system/users', data)
}

export function updateUser(id: number, data: Partial<UserInfo>): Promise<void> {
  return request.put(`/system/users/${id}`, data)
}

export function deleteUsers(ids: number[]): Promise<void> {
  return request.delete(`/system/users/${ids.join(',')}`)
}
