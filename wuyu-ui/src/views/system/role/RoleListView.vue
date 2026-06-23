<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import { getRoleList, deleteRoles, assignRoleMenus, getRoleMenuIds } from '@/api/role'
import { getMenuTree } from '@/api/menu'
import type { RoleInfo } from '@/api/role'
import type { MenuTreeNode } from 'types/menu'
import RoleFormDialog from './components/RoleFormDialog.vue'

const loading = ref(false)
const list = ref<RoleInfo[]>([])
const dialogVisible = ref(false)
const editingRole = ref<RoleInfo | null>(null)

const menuVisible = ref(false)
const menuTree = ref<MenuTreeNode[]>([])
const currentRole = ref<RoleInfo | null>(null)
const menuTreeRef = ref()

// id → 节点映射
let _nodeMap: Map<number, MenuTreeNode> = new Map()
// 上一次勾选状态（仅 checkedKeys，check-strictly 下无 halfCheckedKeys）
let _prevChecked: Set<number> = new Set()

/** 遍历树建立 id→node 映射 */
function buildNodeMap(nodes: MenuTreeNode[]) {
  _nodeMap = new Map()
  ;(function walk(list: MenuTreeNode[]) {
    for (const n of list) {
      _nodeMap.set(n.id, n)
      if (n.children?.length) walk(n.children)
    }
  })(nodes)
}

/**
 * 同步所有父节点的 indeterminate 视觉效果。
 * check-strictly 模式下树不自动计算半选态，需手动设置。
 */
function syncIndeterminate() {
  const tree = menuTreeRef.value
  if (!tree?.store) return

  const checkedKeys = (tree.getCheckedKeys() as number[]) || []
  const checkedSet = new Set(checkedKeys)

  for (const [id, node] of _nodeMap) {
    if (!node.children?.length) continue
    const total = node.children.length
    const checkedCount = node.children.filter(c => checkedSet.has(c.id)).length
    const treeNode = tree.store.getNode(id)
    if (treeNode) {
      treeNode.indeterminate = checkedCount > 0 && checkedCount < total
    }
  }
}

/**
 * 向上追溯，确保所有祖先节点处于正确勾选状态。
 * - F 被勾选 → C 父 + M 祖先全部勾选
 * - C/F 变化后 → 更新祖先：有子节点勾选则勾选自身，否则保持（按钮不影响菜单）
 */
function cascadeUp(data: MenuTreeNode) {
  const tree = menuTreeRef.value
  if (!tree || !data.parentId) return

  const parent = _nodeMap.get(data.parentId)
  if (!parent) return

  const hasCheckedChild = parent.children?.some(c => {
    const ck = tree.getCheckedKeys() as number[]
    return ck.includes(c.id)
  }) ?? false

  if (hasCheckedChild) {
    tree.setChecked(parent.id, true, false)
  }
  // 子节点全部取消时，不自动取消父节点（规则：按钮/菜单不影响上级）

  cascadeUp(parent)
}

/** 递归取消所有后代节点 */
function uncheckDescendants(node: MenuTreeNode) {
  const tree = menuTreeRef.value
  if (!tree) return
  for (const child of node.children || []) {
    tree.setChecked(child.id, false, false)
    if (child.children?.length) uncheckDescendants(child)
  }
}

/**
 * @check 事件 —— check-strictly 模式下手动控制级联
 *
 * 规则:
 * 1. C 被勾选   → 取消所有 F 子节点（菜单不自动带出按钮）
 * 2. C 被取消   → 取消所有 F 子节点（没有菜单就没有按钮）
 * 3. F 被勾选   → 向上级联勾选 C + M（按钮需要菜单承载）
 * 4. F 被取消   → 不自动取消 C（按钮不影响菜单可用性）
 * 5. M 被勾选   → 向下级联勾选所有 C 子节点（不含 F）
 * 6. M 被取消   → 取消所有后代节点
 */
function handleCheck(data: MenuTreeNode, _state: any) {
  const tree = menuTreeRef.value
  if (!tree) return

  const wasChecked = _prevChecked.has(data.id)
  const isNowChecked = !wasChecked

  // ── C 菜单 ──
  if (data.menuType === 'C' && data.children?.length) {
    // 无论勾选还是取消，统一清空 F 子节点（规则 1、2）
    for (const child of data.children) {
      tree.setChecked(child.id, false, false)
    }
    cascadeUp(data)
  }

  // ── F 按钮 ──
  if (data.menuType === 'F') {
    if (isNowChecked) {
      // F 被勾选 → 向上级联勾选 C + M（规则 3）
      cascadeUp(data)
    }
    // F 被取消 → 不自动取消 C（规则 4）
  }

  // ── M 目录 ──
  if (data.menuType === 'M') {
    if (isNowChecked) {
      // M 勾选 → 向下勾选所有 C 子节点（规则 5）
      for (const child of data.children || []) {
        if (child.menuType === 'C') {
          tree.setChecked(child.id, true, false)
        }
      }
    } else {
      // M 取消 → 取消所有后代（规则 6）
      uncheckDescendants(data)
    }
  }

  syncIndeterminate()

  const ck = new Set<number>(tree.getCheckedKeys() as number[])
  _prevChecked = new Set([...ck])
}

async function fetchList() {
  loading.value = true
  try { list.value = await getRoleList() } finally { loading.value = false }
}

function handleAdd() { editingRole.value = null; dialogVisible.value = true }
function handleEdit(role: RoleInfo) { editingRole.value = role; dialogVisible.value = true }

async function handleDelete(id: number) {
  try {
    await ElMessageBox.confirm('确认删除该角色？已分配该角色的用户将失去对应权限。', '删除确认',
      { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' })
    await deleteRoles([id])
    ElMessage.success('角色已删除')
    fetchList()
  } catch { /* ignored */ }
}

/** 打开菜单分配弹窗 —— check-strictly 模式，精确回显后端数据 */
async function handleAssignMenus(role: RoleInfo) {
  currentRole.value = role
  const [tree, ids] = await Promise.all([getMenuTree(), getRoleMenuIds(role.id)])
  menuTree.value = tree
  buildNodeMap(tree)
  menuVisible.value = true
  await nextTick()

  // check-strictly 模式下 setCheckedKeys 精确匹配，不级联扩散
  menuTreeRef.value?.setCheckedKeys(ids)

  // 确保被分配节点的祖先也处于勾选态（等同非严格模式下的级联向上效果）
  for (const id of ids) {
    let node = _nodeMap.get(id)
    while (node?.parentId) {
      node = _nodeMap.get(node.parentId)
      if (node) {
        menuTreeRef.value?.setChecked(node.id, true, false)
      }
    }
  }

  syncIndeterminate()

  // 记录初始状态
  const ck = new Set<number>(menuTreeRef.value?.getCheckedKeys() as number[] || [])
  _prevChecked = new Set([...ck])
}

/** 保存 —— 仅取勾选节点（check-strictly 下无 halfCheckedKeys） */
async function saveMenus() {
  const checkedKeys = (menuTreeRef.value?.getCheckedKeys() as number[]) || []
  await assignRoleMenus(currentRole.value!.id, checkedKeys)
  ElMessage.success('菜单权限已更新')
  menuVisible.value = false
}

onMounted(fetchList)
</script>

<template>
  <div class="page-wrap">
    <div class="page-header">
      <div class="header-left">
        <h2 class="header-title">角色管理</h2>
        <p class="header-desc">管理角色并分配菜单权限，控制用户可访问的功能</p>
      </div>
      <el-button v-permission="'system:role:add'" type="primary" size="large" @click="handleAdd">
        <el-icon><Plus /></el-icon> 新增角色
      </el-button>
    </div>

    <div class="content-card">
      <el-table :data="list" v-loading="loading" stripe class="data-table"
        empty-text="暂无角色数据"
        :header-cell-style="{ background: 'var(--color-bg-muted)', color: 'var(--color-text-secondary)', fontWeight: 600 }">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="roleName" label="角色名称" width="160">
          <template #default="{ row }">
            <div class="role-cell">
              <span class="role-dot" :class="{ admin: row.roleKey === 'admin' }" />
              <span class="role-name">{{ row.roleName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="roleKey" label="角色标识" width="140">
          <template #default="{ row }">
            <el-tag size="small" effect="plain" :type="row.roleKey === 'admin' ? 'danger' : 'info'">
              {{ row.roleKey }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="roleSort" label="排序" width="80" align="center" />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" effect="light" round>
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <span style="color: var(--color-text-tertiary)">{{ row.remark || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="175" />
        <el-table-column label="操作" width="270" fixed="right">
          <template #default="{ row }">
            <el-button type="success" link size="small" @click="handleAssignMenus(row)">
              <el-icon><Menu /></el-icon> 菜单
            </el-button>
            <el-button v-permission="'system:role:edit'" type="primary" link size="small" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon> 编辑
            </el-button>
            <el-button v-permission="'system:role:delete'" type="danger" link size="small" @click="handleDelete(row.id)">
              <el-icon><Delete /></el-icon> 删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="card-footer">
        <span class="total-info">共 {{ list.length }} 条记录</span>
      </div>
    </div>

    <RoleFormDialog v-model:visible="dialogVisible" :role="editingRole" @saved="fetchList" />

    <el-dialog v-model="menuVisible" title="分配菜单权限" width="500px" destroy-on-close>
      <template #header>
        <div class="dialog-header">
          <span>分配菜单权限</span>
          <el-tag size="small" type="warning" effect="light">{{ currentRole?.roleName }}</el-tag>
        </div>
      </template>
      <el-tree
        ref="menuTreeRef"
        :data="menuTree" node-key="id" show-checkbox default-expand-all
        :props="{ label: 'name', children: 'children' }"
        check-strictly
        class="menu-tree"
        @check="handleCheck"
      />
      <template #footer>
        <el-button @click="menuVisible = false">取消</el-button>
        <el-button type="primary" @click="saveMenus">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-wrap { padding: 0; }
.page-header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: var(--space-6); }
.header-left { flex: 1; }
.header-title { font-size: var(--font-size-2xl); font-weight: 700; color: var(--color-text-primary); margin: 0 0 var(--space-1) 0; }
.header-desc { font-size: var(--font-size-sm); color: var(--color-text-tertiary); margin: 0; }
.content-card {
  background: var(--color-bg-elevated); border: 1px solid var(--color-border-light);
  border-radius: var(--radius-xl); box-shadow: var(--shadow-sm); overflow: hidden;
}
.data-table { width: 100%; }
.data-table :deep(.el-table__body tr:hover > td) { background: var(--color-bg-subtle); }
.role-cell { display: flex; align-items: center; gap: var(--space-3); }
.role-dot { width: 8px; height: 8px; border-radius: 50%; background: var(--color-primary-400); flex-shrink: 0; }
.role-dot.admin { background: var(--color-danger); }
.role-name { font-weight: 500; }
.menu-tree { max-height: 400px; overflow-y: auto; padding: var(--space-2) 0; }
.menu-tree :deep(.el-tree-node__content) { height: 36px; border-radius: var(--radius-sm); padding-right: var(--space-2); }
.menu-tree :deep(.el-tree-node__content:hover) { background: var(--color-bg-muted); }
.card-footer { display: flex; justify-content: space-between; align-items: center; padding: var(--space-4) var(--space-6); border-top: 1px solid var(--color-border-light); }
.total-info { font-size: var(--font-size-sm); color: var(--color-text-tertiary); }
.dialog-header { display: flex; align-items: center; gap: var(--space-3); }
</style>
