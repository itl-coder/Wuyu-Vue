import request from '@/utils/request'
import type { MenuTreeNode, MenuInfo } from 'types/menu'

export function getMenuTree(): Promise<MenuTreeNode[]> {
  return request.get('/system/menus/tree')
}

export function getMenuList(): Promise<MenuInfo[]> {
  return request.get('/system/menus')
}

export function addMenu(data: Partial<MenuInfo>): Promise<void> {
  return request.post('/system/menus', data)
}

export function updateMenu(id: number, data: Partial<MenuInfo>): Promise<void> {
  return request.put(`/system/menus/${id}`, data)
}

export function deleteMenu(id: number): Promise<void> {
  return request.delete(`/system/menus/${id}`)
}
