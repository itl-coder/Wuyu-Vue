import request from '@/utils/request'
import type { LoginRequest, LoginResponse, UserInfoResponse } from 'types/user'
import type { MenuTreeNode } from 'types/menu'

/** 登录 */
export function login(data: LoginRequest): Promise<LoginResponse> {
  return request.post('/auth/login', data)
}

/** 获取当前用户信息 */
export function getUserInfo(): Promise<UserInfoResponse> {
  return request.get('/auth/info')
}

/** 获取动态路由菜单 */
export function getRouters(): Promise<MenuTreeNode[]> {
  return request.get('/auth/routers')
}

/** 退出登录 */
export function logout(): Promise<void> {
  return request.post('/auth/logout')
}
