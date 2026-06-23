/** 树操作工具 */

export interface TreeNode {
  id: number
  parentId: number
  children?: TreeNode[]
  [key: string]: any
}

/** 平铺列表转树 */
export function listToTree<T extends TreeNode>(list: T[]): T[] {
  const map = new Map<number, T>()
  const roots: T[] = []

  list.forEach((item) => {
    map.set(item.id, { ...item, children: [] })
  })

  list.forEach((item) => {
    const node = map.get(item.id)!
    if (item.parentId === 0) {
      roots.push(node)
    } else {
      const parent = map.get(item.parentId)
      if (parent) {
        parent.children = parent.children || []
        parent.children.push(node)
      }
    }
  })

  return roots
}
