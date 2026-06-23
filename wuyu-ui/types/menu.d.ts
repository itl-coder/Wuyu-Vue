/** 菜单树节点 */
export interface MenuTreeNode {
  id: number
  parentId: number
  name: string
  path: string
  component: string
  icon: string
  visible: number
  menuType: 'M' | 'C' | 'F'
  meta: MenuMeta
  children: MenuTreeNode[]
}

export interface MenuMeta {
  title: string
  icon: string
  noCache: boolean
  affix: boolean
}

/** 菜单实体（管理页面使用） */
export interface MenuInfo {
  id: number
  parentId: number
  menuName: string
  menuType: 'M' | 'C' | 'F'
  path: string
  component: string
  icon: string
  permission: string
  orderNum: number
  visible: number
  status: number
  remark: string
  createTime: string
  /** 子菜单（树形展示，非数据库字段） */
  children?: MenuInfo[]
}
