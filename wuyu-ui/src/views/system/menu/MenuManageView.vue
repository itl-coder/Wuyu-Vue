<script setup lang="ts">
import { ref, onMounted, computed, reactive } from 'vue'
import { getMenuList, addMenu, updateMenu, deleteMenu } from '@/api/menu'
import { ElTreeSelect } from 'element-plus'
import { QuestionFilled } from '@element-plus/icons-vue'
import IconPicker from '@/components/IconPicker.vue'
import { getIconComponent } from '@/utils/iconRegistry'
import { usePermissionStore } from '@/stores/modules/permission'
import type { MenuInfo } from 'types/menu'

const loading = ref(false)
const list = ref<MenuInfo[]>([])
const tableKey = ref(0)
const expandAll = ref(true)
const searchKeyword = ref('')

const permissionStore = usePermissionStore()

const dialogVisible = ref(false)
const editingMenu = ref<MenuInfo | null>(null)
const form = reactive({
  parentId: 0, menuName: '', menuType: 'C' as 'M' | 'C' | 'F',
  path: '', component: '', icon: '', permission: '', orderNum: 0, visible: 1, status: 1,
})
const formRef = ref()
const saving = ref(false)
const isEdit = computed(() => !!editingMenu.value)

// ==================== 数据 ====================

async function fetchList() {
  loading.value = true
  try { list.value = await getMenuList() } finally { loading.value = false }
}

const filteredList = computed(() => {
  const kw = searchKeyword.value.trim().toLowerCase()
  if (!kw) return list.value
  function filterTree(nodes: MenuInfo[]): MenuInfo[] {
    const result: MenuInfo[] = []
    for (const node of nodes) {
      const match =
        node.menuName.toLowerCase().includes(kw) ||
        (node.path && node.path.toLowerCase().includes(kw)) ||
        (node.permission && node.permission.toLowerCase().includes(kw)) ||
        (node.component && node.component.toLowerCase().includes(kw))
      const filteredChildren = node.children ? filterTree(node.children) : []
      if (match || filteredChildren.length > 0) {
        result.push({ ...node, children: filteredChildren.length > 0 ? filteredChildren : node.children })
      }
    }
    return result
  }
  return filterTree(list.value)
})

// ==================== 展开/折叠 ====================

function handleExpandAll() {
  expandAll.value = true
  tableKey.value++
}

function handleCollapseAll() {
  expandAll.value = false
  tableKey.value++
}

function handleRefresh() {
  searchKeyword.value = ''
  expandAll.value = true
  tableKey.value++
  fetchList()
}

// ==================== 新增/编辑/删除 ====================

function handleAdd(parentId = 0) {
  editingMenu.value = null
  Object.assign(form, { parentId, menuName: '', menuType: 'C', path: '', component: '', icon: '', permission: '', orderNum: 0, visible: 1, status: 1 })
  dialogVisible.value = true
}

function handleEdit(menu: MenuInfo) {
  editingMenu.value = menu
  Object.assign(form, {
    parentId: menu.parentId,
    menuName: menu.menuName,
    menuType: menu.menuType,
    path: menu.path || '',
    component: menu.component || '',
    icon: menu.icon || '',
    permission: menu.permission || '',
    orderNum: menu.orderNum,
    visible: menu.visible,
    status: menu.status,
  })
  dialogVisible.value = true
}

async function handleDelete(id: number) {
  try {
    await ElMessageBox.confirm('确认删除该菜单？若存在子菜单将无法删除。', '删除确认',
      { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' })
    await deleteMenu(id)
    ElMessage.success('菜单已删除')
    fetchList()
    // 刷新侧边栏：菜单结构变化后立即同步
    permissionStore.generateRoutes()
  } catch { /* canceled */ }
}

async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (isEdit.value) {
      await updateMenu(editingMenu.value!.id, form)
      ElMessage.success('菜单已更新')
    } else {
      await addMenu(form)
      ElMessage.success('菜单已新增')
    }
    dialogVisible.value = false
    fetchList()
    // 刷新侧边栏：新增/编辑菜单后立即同步
    permissionStore.generateRoutes()
  } finally { saving.value = false }
}

// ==================== 上级菜单树数据 ====================

const parentTreeData = computed(() => {
  function filter(nodes: MenuInfo[]): MenuInfo[] {
    return nodes
      .filter(n => n.menuType !== 'F' && n.id !== editingMenu.value?.id)
      .map(n => ({
        ...n,
        children: n.children ? filter(n.children) : undefined,
      }))
  }
  return filter(list.value)
})

// 上级菜单值转换：form.parentId=0 表示根目录，tree-select 用 undefined 显示占位符
const treeParentId = computed({
  get: () => form.parentId === 0 ? undefined : form.parentId,
  set: (val) => { form.parentId = val ?? 0 }
})

const typeConfig: Record<string, { label: string; tagType: string; icon: string }> = {
  M: { label: '目录', tagType: '', icon: 'Folder' },
  C: { label: '菜单', tagType: 'success', icon: 'Document' },
  F: { label: '按钮', tagType: 'warning', icon: 'Operation' },
}

function formatTime(time: string) {
  if (!time) return '—'
  return time.replace('T', ' ')
}

onMounted(fetchList)
</script>

<template>
  <div class="menu-container">
    <!-- ==================== 工具栏 ==================== -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-button v-permission="'system:menu:add'" type="primary" @click="handleAdd(0)">
          <el-icon><Plus /></el-icon>新增菜单
        </el-button>
      </div>
      <div class="toolbar-right">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索菜单名称、路径、权限标识…"
          clearable
          :prefix-icon="Search"
          style="width: 260px"
          class="toolbar-search"
        />
        <el-button @click="handleExpandAll">
          <el-icon><Expand /></el-icon>展开全部
        </el-button>
        <el-button @click="handleCollapseAll">
          <el-icon><Fold /></el-icon>折叠全部
        </el-button>
        <el-button :loading="loading" @click="handleRefresh">
          <el-icon><Refresh /></el-icon>刷新
        </el-button>
      </div>
    </div>

    <!-- ==================== 表格卡片 ==================== -->
    <div class="table-card">
      <el-table
        :key="tableKey"
        :data="filteredList"
        v-loading="loading"
        row-key="id"
        :tree-props="{ children: 'children' }"
        :default-expand-all="expandAll"
        :indent="28"
        class="menu-table"
        empty-text="暂无菜单数据"
        stripe
      >
        <!-- 1. 菜单名称 -->
        <el-table-column label="菜单名称" min-width="280" show-overflow-tooltip>
          <template #default="{ row }">
            <div class="name-cell">
              <el-icon :size="16" class="name-type-icon" :class="'icon-' + row.menuType.toLowerCase()">
                <component :is="row.icon ? getIconComponent(row.icon) : typeConfig[row.menuType]?.icon" />
              </el-icon>
              <span class="name-text">{{ row.menuName }}</span>
            </div>
          </template>
        </el-table-column>

        <!-- 2. 菜单类型 -->
        <el-table-column label="菜单类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag
              :type="typeConfig[row.menuType]?.tagType as any"
              :effect="row.menuType === 'M' ? 'dark' : 'light'"
              size="small"
            >
              {{ typeConfig[row.menuType]?.label }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 3. 路由地址 -->
        <el-table-column label="路由地址" width="180" show-overflow-tooltip>
          <template #default="{ row }">
            <code v-if="row.path" class="field-code">{{ row.path }}</code>
            <span v-else class="text-muted">—</span>
          </template>
        </el-table-column>

        <!-- 4. 组件路径 -->
        <el-table-column label="组件路径" width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <code v-if="row.component" class="field-code field-code--comp">{{ row.component }}</code>
            <span v-else class="text-muted">—</span>
          </template>
        </el-table-column>

        <!-- 5. 权限标识 -->
        <el-table-column label="权限标识" width="180" show-overflow-tooltip>
          <template #default="{ row }">
            <code v-if="row.permission" class="field-code field-code--perm">{{ row.permission }}</code>
            <span v-else class="text-muted">—</span>
          </template>
        </el-table-column>

        <!-- 6. 排序 -->
        <el-table-column prop="orderNum" label="排序" width="70" align="center" />

        <!-- 7. 状态 -->
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small" effect="light">
              {{ row.status === 1 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 8. 创建时间 -->
        <el-table-column label="创建时间" width="170" align="center">
          <template #default="{ row }">
            <span class="time-text">{{ formatTime(row.createTime) }}</span>
          </template>
        </el-table-column>

        <!-- 9. 操作 -->
        <el-table-column label="操作" width="150" fixed="right" align="center">
          <template #default="{ row }">
            <div class="action-group">
              <el-tooltip v-if="row.menuType !== 'F'" content="新增子菜单" placement="top">
                <el-button v-permission="'system:menu:add'" type="primary" link size="small"
                  class="action-btn" @click="handleAdd(row.id)">
                  <el-icon :size="16"><CirclePlus /></el-icon>
                </el-button>
              </el-tooltip>
              <el-divider v-if="row.menuType !== 'F'" direction="vertical" class="action-divider" />
              <el-tooltip content="编辑" placement="top">
                <el-button v-permission="'system:menu:edit'" type="primary" link size="small"
                  class="action-btn" @click="handleEdit(row)">
                  <el-icon :size="16"><Edit /></el-icon>
                </el-button>
              </el-tooltip>
              <el-divider direction="vertical" class="action-divider" />
              <el-tooltip content="删除" placement="top">
                <el-button v-permission="'system:menu:delete'" type="danger" link size="small"
                  class="action-btn" @click="handleDelete(row.id)">
                  <el-icon :size="16"><Delete /></el-icon>
                </el-button>
              </el-tooltip>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- ==================== 表单弹窗 ==================== -->
    <el-dialog :model-value="dialogVisible"
      :title="isEdit ? '编辑菜单' : '新增菜单'" width="640px" destroy-on-close
      @update:model-value="dialogVisible = $event">
      <el-form ref="formRef" :model="form" label-width="90px" class="menu-form">

        <!-- 1. 菜单类型 -->
        <el-form-item label="菜单类型" required>
          <el-radio-group v-model="form.menuType">
            <el-radio value="M">目录</el-radio>
            <el-radio value="C">菜单</el-radio>
            <el-radio value="F">按钮</el-radio>
          </el-radio-group>
        </el-form-item>

        <!-- 2. 上级菜单 — 解决回显数字问题 -->
        <el-form-item label="上级菜单">
          <el-tree-select
            v-model="treeParentId"
            :data="parentTreeData"
            :props="{ label: 'menuName', children: 'children', disabled: (node: any) => node.id === editingMenu?.id }"
            node-key="id"
            check-strictly
            :render-after-expand="false"
            placeholder="根目录（不选则为顶级菜单）"
            clearable
            style="width:100%"
          />
        </el-form-item>

        <!-- 3. 菜单名称 -->
        <el-form-item label="菜单名称" prop="menuName" :rules="[{ required: true, message: '请输入菜单名称' }]">
          <el-input v-model="form.menuName" placeholder="如：用户管理" maxlength="20" show-word-limit />
        </el-form-item>

        <!-- 4. 路由路径 — 仅目录/菜单 -->
        <template v-if="form.menuType !== 'F'">
          <el-form-item label="路由路径">
            <template #label>
              <span class="form-label-with-tip">
                <el-tooltip placement="top" effect="dark" :show-after="300" content="以 / 开头的绝对路径，如 /system/user。目录类型可不填">
                  <el-icon :size="15" class="label-tip-icon"><QuestionFilled /></el-icon>
                </el-tooltip>
                路由路径
              </span>
            </template>
            <el-input v-model="form.path" placeholder="如 /system/user（绝对路径）" />
          </el-form-item>

          <!-- 5. 组件路径 — 仅菜单 -->
          <el-form-item v-if="form.menuType === 'C'" label="组件路径">
            <template #label>
              <span class="form-label-with-tip">
                <el-tooltip placement="top" effect="dark" :show-after="300" content="对应 src/views/ 下的 .vue 文件，如 system/user/UserListView">
                  <el-icon :size="15" class="label-tip-icon"><QuestionFilled /></el-icon>
                </el-tooltip>
                组件路径
              </span>
            </template>
            <el-input v-model="form.component" placeholder="如 system/user/UserListView" />
          </el-form-item>

          <!-- 6. 图标 -->
          <el-form-item label="图标">
            <IconPicker v-model="form.icon" />
          </el-form-item>
        </template>

        <!-- 7. 权限标识 — 仅按钮 -->
        <el-form-item v-if="form.menuType === 'F'" label="权限标识" prop="permission"
          :rules="[{ required: true, message: '请输入权限标识' }]">
          <el-input v-model="form.permission" placeholder="如 system:user:add" />
        </el-form-item>

        <!-- 8. 排序 & 可见 -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="排序号">
              <el-input-number v-model="form.orderNum" :min="0" controls-position="right" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item v-if="form.menuType !== 'F'" label="可见">
              <el-switch v-model="form.visible" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 9. 菜单状态 — 仅目录/菜单 -->
        <el-form-item v-if="form.menuType !== 'F'" label="菜单状态">
          <template #label>
            <span class="form-label-with-tip">
              <el-tooltip placement="top" effect="dark" :show-after="300" content="选择停用则路由将不会出现在侧边栏，也不能被访问">
                <el-icon :size="15" class="label-tip-icon"><QuestionFilled /></el-icon>
              </el-tooltip>
              菜单状态
            </span>
          </template>
          <el-radio-group v-model="form.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSubmit">
          {{ isEdit ? '保存修改' : '确认新增' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<!-- ==================================================================
   主题色板 (unscoped)
   [data-theme='dark'] / html.dark 切换亮/暗，CSS 自定义属性穿透 scoped 边界
   参考: Ant Design Pro / Arco Design Pro / Vben Admin
   ================================================================== -->
<style>
:root {
  /* ── 背景 ── */
  --m-bg-page:          #f5f6f8;
  --m-bg-card:          #ffffff;
  --m-bg-header:        #fafbfc;
  --m-bg-row-odd:       #ffffff;
  --m-bg-row-even:      #fafbfc;
  --m-bg-hover:         #f2f3f5;
  --m-bg-input:         #ffffff;
  --m-bg-dialog:        #ffffff;

  /* ── 边框 ── */
  --m-border-default:   #e5e6eb;
  --m-border-hover:     #c9cdd4;
  --m-border-light:     rgba(0,0,0,0.06);

  /* ── 文字 ── */
  --m-text-primary:     #1d2129;
  --m-text-secondary:   #4e5969;
  --m-text-tertiary:    #86909c;
  --m-text-disabled:    #c9cdd4;
  --m-text-header:      #1d2129;
  --m-text-placeholder: #a8abb2;

  /* ── 图标 (类型标识) ── */
  --m-icon-dir:         #165dff;
  --m-icon-menu:        #00b42a;
  --m-icon-btn:         #ff7d00;

  /* ── Tag: 目录 ── */
  --m-tag-dir-bg:       rgba(22,93,255,0.1);
  --m-tag-dir-text:     #165dff;

  /* ── Tag: 菜单 ── */
  --m-tag-menu-bg:      rgba(0,180,42,0.1);
  --m-tag-menu-text:    #00b42a;

  /* ── Tag: 按钮 ── */
  --m-tag-btn-bg:       rgba(255,125,0,0.1);
  --m-tag-btn-text:     #e07800;

  /* ── Tag: 状态 ── */
  --m-tag-success-bg:   rgba(0,180,42,0.1);
  --m-tag-success-text: #00b42a;
  --m-tag-danger-bg:    rgba(245,63,63,0.1);
  --m-tag-danger-text:  #f53f3f;

  /* ── Code 字段 ── */
  --m-code-bg:          #f2f3f5;
  --m-code-text:        #1d2129;
  --m-code-comp-bg:     #e8f3ff;
  --m-code-comp-text:   #165dff;
  --m-code-perm-bg:     #fff7e6;
  --m-code-perm-text:   #e07800;

  /* ── 操作按钮 ── */
  --m-action-color:        #86909c;
  --m-action-hover-bg:     #f2f3f5;
  --m-action-hover-color:  #1d2129;
  --m-action-danger-hover-bg: rgba(245,63,63,0.08);

  /* ── 展开图标 ── */
  --m-expand-default:  #86909c;
  --m-expand-hover:    #4e5969;
  --m-expand-active:   #165dff;

  /* ── 阴影 ── */
  --m-card-shadow:     0 1px 3px rgba(0,0,0,0.04);

  /* ── 聚焦 ── */
  --m-focus-ring:      rgba(22,93,255,0.12);
  --m-focus-border:    #165dff;
}

html.dark,
[data-theme='dark'] {
  /* ── 背景 ── */
  --m-bg-page:          #0F172A;
  --m-bg-card:          #1E293B;
  --m-bg-header:        #1E293B;
  --m-bg-row-odd:       #111827;
  --m-bg-row-even:      #1F2937;
  --m-bg-hover:         #243244;
  --m-bg-input:         #111827;
  --m-bg-dialog:        #1E293B;

  /* ── 边框 ── */
  --m-border-default:   #475569;   /* 输入框可见边框 */
  --m-border-hover:     #64748B;   /* hover 状态 */
  --m-border-light:     rgba(71,85,105,0.3);

  /* ── 文字 ── */
  --m-text-primary:     #F8FAFC;
  --m-text-secondary:   #CBD5E1;
  --m-text-tertiary:    #94A3B8;
  --m-text-disabled:    #64748B;
  --m-text-header:      #E2E8F0;
  --m-text-placeholder: #64748B;

  /* ── 图标 (类型标识) ── */
  --m-icon-dir:         #818CF8;
  --m-icon-menu:        #6EE7B7;
  --m-icon-btn:         #FBBF24;

  /* ── Tag: 目录 ── */
  --m-tag-dir-bg:       rgba(99,102,241,0.18);
  --m-tag-dir-text:     #A5B4FC;

  /* ── Tag: 菜单 ── */
  --m-tag-menu-bg:      rgba(34,197,94,0.15);
  --m-tag-menu-text:    #6EE7B7;

  /* ── Tag: 按钮 ── */
  --m-tag-btn-bg:       rgba(245,158,11,0.15);
  --m-tag-btn-text:     #FCD34D;

  /* ── Tag: 状态 ── */
  --m-tag-success-bg:   rgba(34,197,94,0.12);
  --m-tag-success-text: #4ADE80;
  --m-tag-danger-bg:    rgba(239,68,68,0.12);
  --m-tag-danger-text:  #F87171;

  /* ── Code 字段 ── */
  --m-code-bg:          rgba(148,163,184,0.1);
  --m-code-text:        #CBD5E1;
  --m-code-comp-bg:     rgba(96,165,250,0.12);
  --m-code-comp-text:   #93C5FD;
  --m-code-perm-bg:     rgba(251,191,36,0.12);
  --m-code-perm-text:   #FCD34D;

  /* ── 操作按钮 ── */
  --m-action-color:            #94A3B8;
  --m-action-hover-bg:         rgba(148,163,184,0.12);
  --m-action-hover-color:      #F8FAFC;
  --m-action-danger-hover-bg:  rgba(239,68,68,0.12);

  /* ── 展开图标 ── */
  --m-expand-default:  #64748B;
  --m-expand-hover:    #93C5FD;
  --m-expand-active:   #60A5FA;

  /* ── 阴影 ── */
  --m-card-shadow:     0 1px 2px rgba(0,0,0,0.3), 0 2px 8px rgba(0,0,0,0.15);

  /* ── 聚焦 ── */
  --m-focus-ring:      rgba(96,165,250,0.15);
  --m-focus-border:    #60A5FA;
}
</style>

<style scoped>
/* ===================================================================
   组件样式 — 所有颜色通过 var(--m-*) 引用，亮/暗自适应
   =================================================================== */

/* ==================== 容器 ==================== */
.menu-container {
  padding: 0;
}

/* ==================== 工具栏 ==================== */
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
.toolbar-left { display: flex; align-items: center; gap: 8px; }
.toolbar-right { display: flex; align-items: center; gap: 8px; }
.toolbar-search :deep(.el-input__wrapper) {
  border-radius: 6px;
  background: var(--m-bg-input);
  border-color: var(--m-border-default);
  box-shadow: none;
}
.toolbar-search :deep(.el-input__wrapper:hover) {
  border-color: var(--m-border-hover);
}
.toolbar-search :deep(.el-input__inner) {
  color: var(--m-text-primary);
}
.toolbar-search :deep(.el-input__inner::placeholder) {
  color: var(--m-text-placeholder);
}

/* ==================== 表格卡片 ==================== */
.table-card {
  background: var(--m-bg-card);
  border: none;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: var(--m-card-shadow);
}

/* ==================== 表格核心 ==================== */
.menu-table {
  width: 100%;
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-border-color: transparent;
  --el-table-text-color: var(--m-text-primary);
  --el-table-header-text-color: var(--m-text-header);
  --el-table-row-hover-bg-color: var(--m-bg-hover);
}

/* 奇数行 */
.menu-table :deep(.el-table__body tr td) {
  background: var(--m-bg-row-odd);
  transition: background 0.12s;
}
/* 偶数行 */
.menu-table :deep(.el-table__body tr.el-table__row--striped td) {
  background: var(--m-bg-row-even);
}
/* Hover */
.menu-table :deep(.el-table__body tr:hover > td) {
  background: var(--m-bg-hover) !important;
}

/* 表头 */
.menu-table :deep(.el-table__header th) {
  background: var(--m-bg-header) !important;
  height: 48px;
  border-bottom: 1px solid var(--m-border-default) !important;
  color: var(--m-text-header);
  font-weight: 600;
  font-size: 13px;
}

/* 单元格 */
.menu-table :deep(.el-table__body td) {
  height: 56px;
  padding: 0 12px;
  border-bottom: 1px solid var(--m-border-light);
  color: var(--m-text-primary);
}

/* 移除表格外框 */
.menu-table :deep(.el-table__inner-wrapper::before) { display: none; }
.menu-table :deep(.el-table__border-left-patch) {
  background: var(--m-bg-header) !important;
}

/* ==================== 树层级 ==================== */
.menu-table :deep(.el-table__expand-icon) {
  width: 24px; height: 24px;
  color: var(--m-expand-default);
  transition: color 0.15s, transform 0.2s;
  flex-shrink: 0;
}
.menu-table :deep(.el-table__expand-icon .el-icon) { font-size: 14px; }
.menu-table :deep(.el-table__expand-icon:hover) { color: var(--m-expand-hover); }
.menu-table :deep(.el-table__expand-icon--expanded) { color: var(--m-expand-active); }

/* 箭头紧贴内容 */
.menu-table :deep(.el-table__tree-node) {
  display: inline-flex !important;
  align-items: center; gap: 0; flex-wrap: nowrap;
}
.menu-table :deep(.el-table__indent) { flex-shrink: 0; }
.menu-table :deep(.el-table__placeholder) { display: none; }

/* ==================== 菜单名称列 ==================== */
.name-cell {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  margin-left: 0;
}
.name-type-icon { flex-shrink: 0; width: 18px; height: 18px; }
.icon-m { color: var(--m-icon-dir); }
.icon-c { color: var(--m-icon-menu); }
.icon-f { color: var(--m-icon-btn); }

.name-text {
  font-weight: 500;
  font-size: 14px;
  color: var(--m-text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* ==================== 菜单类型 Tag ==================== */
.menu-table :deep(.el-tag) { font-weight: 500; border: none; }
/* 目录 (M) — dark variant */
.menu-table :deep(.el-tag--dark) {
  background: var(--m-tag-dir-bg);
  color: var(--m-tag-dir-text);
}
/* 菜单 (C) — success variant */
.menu-table :deep(.el-tag--success) {
  background: var(--m-tag-menu-bg);
  color: var(--m-tag-menu-text);
}
/* 按钮 (F) — warning variant */
.menu-table :deep(.el-tag--warning) {
  background: var(--m-tag-btn-bg);
  color: var(--m-tag-btn-text);
}

/* ==================== 状态 Tag ==================== */
.menu-table :deep(.el-tag--success.el-tag--light) {
  background: var(--m-tag-success-bg);
  color: var(--m-tag-success-text);
}
.menu-table :deep(.el-tag--danger.el-tag--light) {
  background: var(--m-tag-danger-bg);
  color: var(--m-tag-danger-text);
}

/* ==================== 代码字段 ==================== */
.field-code {
  font-family: var(--font-family-mono);
  font-size: 12px;
  background: var(--m-code-bg);
  color: var(--m-code-text);
  padding: 3px 8px;
  border-radius: 4px;
  white-space: nowrap;
}
.field-code--comp {
  background: var(--m-code-comp-bg);
  color: var(--m-code-comp-text);
}
.field-code--perm {
  background: var(--m-code-perm-bg);
  color: var(--m-code-perm-text);
}
.text-muted { color: var(--m-text-disabled); font-size: 13px; }
.time-text { font-size: 13px; color: var(--m-text-tertiary); }

/* ==================== 操作按钮组 ==================== */
.action-group {
  display: flex; align-items: center; justify-content: center; gap: 0;
}
.action-btn {
  padding: 4px 6px !important;
  border-radius: 4px !important;
  color: var(--m-action-color) !important;
  transition: all 0.15s;
}
.action-btn:hover {
  background: var(--m-action-hover-bg) !important;
  color: var(--m-action-hover-color) !important;
}
.action-btn.el-button--danger:hover {
  background: var(--m-action-danger-hover-bg) !important;
}
.action-divider {
  height: 14px; margin: 0 2px !important;
  border-color: var(--m-border-default);
}

/* ==================== 表单弹窗 ==================== */
:deep(.el-dialog) {
  --el-dialog-bg-color: var(--m-bg-dialog);
  border-radius: 10px;
}
:deep(.el-dialog__header) {
  border-bottom: 1px solid var(--m-border-default);
  padding: 20px 24px; margin: 0;
}
:deep(.el-dialog__title) { color: var(--m-text-primary); font-weight: 600; }
:deep(.el-dialog__body) { padding: 24px; }
:deep(.el-dialog__footer) {
  border-top: 1px solid var(--m-border-default);
  padding: 16px 24px;
}

/* 表单 */
.menu-form { padding: 0; }
.menu-form :deep(.el-form-item) { margin-bottom: 22px; }
:deep(.el-form-item__label) { color: var(--m-text-secondary); }
:deep(.el-input__wrapper) {
  background: var(--m-bg-input);
  border-color: var(--m-border-default);
  box-shadow: none;
}
:deep(.el-input__wrapper:hover) { border-color: var(--m-border-hover); }
:deep(.el-input__wrapper.is-focus) {
  border-color: var(--m-focus-border);
  box-shadow: 0 0 0 2px var(--m-focus-ring);
}
:deep(.el-input__inner) { color: var(--m-text-primary); }
:deep(.el-input__inner::placeholder) { color: var(--m-text-placeholder); }


/* ==================== 表单 label 悬浮提示 ==================== */
.form-label-with-tip {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}
.label-tip-icon {
  color: var(--m-text-tertiary);
  cursor: help;
  transition: color 0.15s;
  flex-shrink: 0;
}
.label-tip-icon:hover {
  color: var(--m-focus-border);
}

.form-item-hint {
  margin: 4px 0 0;
  font-size: 12px;
  color: var(--m-text-tertiary);
}

:deep(.el-switch__label) { color: var(--m-text-tertiary); }

/* input-number */
:deep(.el-input-number__decrease),
:deep(.el-input-number__increase) {
  background: var(--m-bg-header);
  border-color: var(--m-border-default);
  color: var(--m-text-secondary);
}
:deep(.el-input-number__decrease:hover),
:deep(.el-input-number__increase:hover) { color: var(--m-focus-border); }

/* tree-select popper */
:deep(.el-tree-select__popper) {
  background: var(--m-bg-dialog);
  border: 1px solid var(--m-border-default);
}
:deep(.el-tree-select__popper) .el-tree-node__content {
  height: 34px; border-radius: 4px;
  color: var(--m-text-secondary);
}
:deep(.el-tree-select__popper) .el-tree-node__content:hover {
  background: var(--m-bg-hover);
}

/* 弹窗按钮 */
:deep(.el-dialog__footer .el-button) { border-radius: 6px; }
:deep(.el-dialog__footer .el-button--default) {
  background: var(--m-bg-header);
  border-color: var(--m-border-default);
  color: var(--m-text-secondary);
}
:deep(.el-dialog__footer .el-button--default:hover) {
  border-color: var(--m-border-hover);
  color: var(--m-text-primary);
}
</style>
