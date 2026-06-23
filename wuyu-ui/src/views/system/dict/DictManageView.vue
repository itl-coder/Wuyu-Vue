<script setup lang="ts">
import { ref, onMounted, reactive, computed } from 'vue'
import { getDictTypes, getDictChildren, addDict, updateDict, deleteDicts } from '@/api/dict'
import type { DictInfo } from '@/api/dict'

const loading = ref(false)
const types = ref<DictInfo[]>([])
const activeType = ref<DictInfo | null>(null)
const children = ref<DictInfo[]>([])

// ==================== 字典类型 表单 ====================
const typeDialogVisible = ref(false)
const editingType = ref<DictInfo | null>(null)
const typeForm = reactive({ dictName: '', dictType: '', dictSort: 0, status: 1 })
const typeSaving = ref(false)
const isTypeEdit = computed(() => !!editingType.value)

// ==================== 字典数据 表单 ====================
const dataDialogVisible = ref(false)
const editingData = ref<DictInfo | null>(null)
const dataForm = reactive({ dictName: '', dictValue: '', dictSort: 0, cssClass: '', status: 1 })
const dataSaving = ref(false)
const isDataEdit = computed(() => !!editingData.value)

// ==================== 数据加载 ====================

async function fetchTypes() {
  loading.value = true
  try {
    types.value = await getDictTypes()
    // 如果之前有选中项，刷新后保持选中
    if (activeType.value) {
      const still = types.value.find(t => t.id === activeType.value!.id)
      if (still) {
        activeType.value = still
        children.value = await getDictChildren(still.id)
      } else if (types.value.length > 0) {
        selectType(types.value[0])
      }
    } else if (types.value.length > 0) {
      selectType(types.value[0])
    }
  } finally { loading.value = false }
}

async function selectType(type: DictInfo) {
  activeType.value = type
  loading.value = true
  try {
    children.value = await getDictChildren(type.id)
  } finally { loading.value = false }
}

// ==================== 字典类型 CRUD ====================

function handleAddType() {
  editingType.value = null
  Object.assign(typeForm, { dictName: '', dictType: '', dictSort: 0, status: 1 })
  typeDialogVisible.value = true
}

function handleEditType(type: DictInfo) {
  editingType.value = type
  Object.assign(typeForm, {
    dictName: type.dictName,
    dictType: type.dictType,
    dictSort: type.dictSort,
    status: type.status,
  })
  typeDialogVisible.value = true
}

async function handleDeleteType(type: DictInfo) {
  try {
    await ElMessageBox.confirm(
      `确认删除字典类型「${type.dictName}」？\n该类型下的所有字典数据也将被删除。`,
      '删除确认',
      { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' }
    )
    await deleteDicts([type.id])
    ElMessage.success('字典类型已删除')
    if (activeType.value?.id === type.id) activeType.value = null
    fetchTypes()
  } catch { /* canceled */ }
}

async function handleTypeSubmit() {
  const valid = await (document.querySelector('#typeFormRef') as any)?.validate?.().catch(() => false)
  if (valid === false) return
  typeSaving.value = true
  try {
    if (isTypeEdit.value) {
      await updateDict(editingType.value!.id, typeForm)
      ElMessage.success('字典类型已更新')
    } else {
      await addDict({ ...typeForm, parentId: 0 })
      ElMessage.success('字典类型已新增')
    }
    typeDialogVisible.value = false
    fetchTypes()
  } finally { typeSaving.value = false }
}

// ==================== 字典数据 CRUD ====================

function handleAddData() {
  if (!activeType.value) return
  editingData.value = null
  Object.assign(dataForm, { dictName: '', dictValue: '', dictSort: 0, cssClass: '', status: 1 })
  dataDialogVisible.value = true
}

function handleEditData(row: DictInfo) {
  editingData.value = row
  Object.assign(dataForm, {
    dictName: row.dictName,
    dictValue: row.dictValue,
    dictSort: row.dictSort,
    cssClass: row.cssClass || '',
    status: row.status,
  })
  dataDialogVisible.value = true
}

async function handleDeleteData(row: DictInfo) {
  try {
    await ElMessageBox.confirm(
      `确认删除字典数据「${row.dictName}」？`,
      '删除确认',
      { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' }
    )
    await deleteDicts([row.id])
    ElMessage.success('字典数据已删除')
    if (activeType.value) selectType(activeType.value)
  } catch { /* canceled */ }
}

async function handleDataSubmit() {
  const valid = await (document.querySelector('#dataFormRef') as any)?.validate?.().catch(() => false)
  if (valid === false) return
  dataSaving.value = true
  try {
    const payload = {
      ...dataForm,
      parentId: activeType.value!.id,
    }
    if (isDataEdit.value) {
      await updateDict(editingData.value!.id, payload)
      ElMessage.success('字典数据已更新')
    } else {
      await addDict(payload)
      ElMessage.success('字典数据已新增')
    }
    dataDialogVisible.value = false
    if (activeType.value) selectType(activeType.value)
  } finally { dataSaving.value = false }
}

onMounted(fetchTypes)
</script>

<template>
  <div class="page-wrap">
    <!-- 页头 -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="header-title">字典管理</h2>
        <p class="header-desc">管理系统中的枚举值、下拉选项和常量数据。字典类型管理键，字典数据管理值。</p>
      </div>
    </div>

    <!-- 双栏布局 -->
    <div class="dict-layout">
      <!-- ========== 左侧：字典类型 ========== -->
      <div class="dict-sidebar">
        <div class="sidebar-header">
          <span class="sidebar-title">字典类型</span>
          <el-button v-permission="'system:dict:add'" type="primary" size="small" @click="handleAddType">
            <el-icon :size="14"><Plus /></el-icon>新增
          </el-button>
        </div>
        <div class="sidebar-list">
          <div
            v-for="type in types"
            :key="type.id"
            class="type-item"
            :class="{ active: activeType?.id === type.id }"
            @click="selectType(type)"
          >
            <div class="type-item-icon">
              <el-icon :size="16"><Collection /></el-icon>
            </div>
            <div class="type-item-text">
              <span class="type-name">{{ type.dictName }}</span>
              <span class="type-key">{{ type.dictType }}</span>
            </div>
            <!-- 操作按钮（悬浮显示） -->
            <div class="type-actions" @click.stop>
              <el-tooltip content="编辑类型" placement="top">
                <el-button
                  v-permission="'system:dict:edit'" type="primary" link size="small"
                  class="type-act-btn" @click="handleEditType(type)"
                >
                  <el-icon :size="14"><Edit /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip content="删除类型" placement="top">
                <el-button
                  v-permission="'system:dict:delete'" type="danger" link size="small"
                  class="type-act-btn" @click="handleDeleteType(type)"
                >
                  <el-icon :size="14"><Delete /></el-icon>
                </el-button>
              </el-tooltip>
            </div>
          </div>
          <div v-if="types.length === 0" class="sidebar-empty">
            <span>暂无字典类型</span>
          </div>
        </div>
      </div>

      <!-- ========== 右侧：字典数据 ========== -->
      <div class="dict-content">
        <div class="content-card" v-if="activeType">
          <div class="card-toolbar">
            <div class="toolbar-left">
              <span class="current-type-label">{{ activeType.dictName }}</span>
              <el-tag size="small" type="info">{{ activeType.dictType }}</el-tag>
              <span class="count-badge">{{ children.length }} 条</span>
            </div>
            <el-button v-permission="'system:dict:add'" type="primary" size="default" @click="handleAddData">
              <el-icon><Plus /></el-icon> 新增数据
            </el-button>
          </div>

          <el-table
            :data="children" v-loading="loading" stripe class="data-table"
            empty-text="该类型下暂无数据"
            :header-cell-style="{ background: 'var(--color-bg-muted)', color: 'var(--color-text-secondary)', fontWeight: 600 }"
          >
            <el-table-column prop="id" label="ID" width="70" align="center" />
            <el-table-column prop="dictName" label="显示名称" min-width="160">
              <template #default="{ row }">
                <span class="dict-label-text">{{ row.dictName }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="dictValue" label="字典值" width="160">
              <template #default="{ row }">
                <code class="path-code">{{ row.dictValue }}</code>
              </template>
            </el-table-column>
            <el-table-column prop="dictSort" label="排序" width="80" align="center" />
            <el-table-column label="样式预览" width="140">
              <template #default="{ row }">
                <span v-if="row.cssClass" class="tag-preview" :class="row.cssClass">
                  {{ row.dictName }}
                </span>
                <span v-else style="color: var(--color-text-tertiary)">—</span>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="80" align="center">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'" effect="light" size="small">
                  {{ row.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="130" fixed="right">
              <template #default="{ row }">
                <el-button v-permission="'system:dict:edit'" type="primary" link size="small" @click="handleEditData(row)">
                  <el-icon><Edit /></el-icon>编辑
                </el-button>
                <el-button v-permission="'system:dict:delete'" type="danger" link size="small" @click="handleDeleteData(row)">
                  <el-icon><Delete /></el-icon>删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="card-footer">
            <span class="total-info">共 {{ children.length }} 条数据</span>
          </div>
        </div>

        <div v-else class="content-empty">
          <el-icon :size="48" style="color: var(--color-text-tertiary)"><Notebook /></el-icon>
          <p>选择一个字典类型查看数据</p>
        </div>
      </div>
    </div>

    <!-- ==================== 字典类型弹窗 ==================== -->
    <el-dialog
      :model-value="typeDialogVisible"
      :title="isTypeEdit ? '编辑字典类型' : '新增字典类型'"
      width="480px" destroy-on-close
      @update:model-value="typeDialogVisible = $event"
    >
      <el-form id="typeFormRef" ref="typeFormRef" :model="typeForm" label-width="80px">
        <el-form-item label="类型名称" prop="dictName" :rules="[{ required: true, message: '请输入类型名称' }]">
          <el-input v-model="typeForm.dictName" placeholder="如：用户性别" maxlength="50" />
        </el-form-item>
        <el-form-item label="类型键" prop="dictType" :rules="[{ required: true, message: '请输入类型键' }]">
          <el-input
            v-model="typeForm.dictType"
            :disabled="isTypeEdit"
            placeholder="如：sys_user_gender（snake_case）"
            maxlength="100"
          >
            <template #prefix><span style="color:var(--color-text-tertiary)">#</span></template>
          </el-input>
          <template #extra>
            <span style="font-size:12px;color:var(--color-text-tertiary)">类型键唯一，创建后不可修改</span>
          </template>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="排序">
              <el-input-number v-model="typeForm.dictSort" :min="0" controls-position="right" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-switch v-model="typeForm.status" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="typeDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="typeSaving" @click="handleTypeSubmit">
          {{ isTypeEdit ? '保存修改' : '确认新增' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- ==================== 字典数据弹窗 ==================== -->
    <el-dialog
      :model-value="dataDialogVisible"
      :title="isDataEdit ? '编辑字典数据' : '新增字典数据'"
      width="500px" destroy-on-close
      @update:model-value="dataDialogVisible = $event"
    >
      <el-form id="dataFormRef" ref="dataFormRef" :model="dataForm" label-width="80px">
        <el-form-item label="所属类型">
          <el-input :model-value="activeType?.dictName" disabled />
        </el-form-item>
        <el-form-item label="显示名称" prop="dictName" :rules="[{ required: true, message: '请输入显示名称' }]">
          <el-input v-model="dataForm.dictName" placeholder="如：男" maxlength="50" />
        </el-form-item>
        <el-form-item label="字典值" prop="dictValue" :rules="[{ required: true, message: '请输入字典值' }]">
          <el-input v-model="dataForm.dictValue" placeholder="如：0" maxlength="100" />
        </el-form-item>
        <el-form-item label="样式类">
          <el-input v-model="dataForm.cssClass" placeholder="Element Plus Tag 样式，如 el-tag--success" maxlength="100" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="排序">
              <el-input-number v-model="dataForm.dictSort" :min="0" controls-position="right" style="width:100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-switch v-model="dataForm.status" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dataDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="dataSaving" @click="handleDataSubmit">
          {{ isDataEdit ? '保存修改' : '确认新增' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.page-wrap { padding: 0; }

/* === 页头 === */
.page-header {
  display: flex; justify-content: space-between; align-items: flex-start;
  margin-bottom: var(--space-6);
}
.header-left { flex: 1; }
.header-title { font-size: var(--font-size-2xl); font-weight: 700; color: var(--color-text-primary); margin: 0 0 var(--space-1) 0; }
.header-desc { font-size: var(--font-size-sm); color: var(--color-text-tertiary); margin: 0; }

/* === 双栏布局 === */
.dict-layout { display: flex; gap: var(--space-5); align-items: flex-start; }

/* === 左侧类型列表 === */
.dict-sidebar {
  width: 280px; flex-shrink: 0;
  background: var(--color-bg-elevated);
  border: 1px solid var(--color-border-light);
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-sm);
  overflow: hidden;
  position: sticky; top: var(--space-6);
}
.sidebar-header {
  display: flex; justify-content: space-between; align-items: center;
  padding: var(--space-4) var(--space-5);
  border-bottom: 1px solid var(--color-border-light);
  background: var(--color-bg-subtle);
}
.sidebar-title { font-weight: 600; font-size: var(--font-size-base); }
.sidebar-list { padding: var(--space-2); }
.sidebar-empty {
  display: flex; align-items: center; justify-content: center;
  padding: var(--space-12) var(--space-4);
  color: var(--color-text-tertiary); font-size: var(--font-size-sm);
}

.type-item {
  display: flex; align-items: center; gap: var(--space-3);
  padding: var(--space-3) var(--space-3);
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all var(--transition-fast);
  position: relative;
}
.type-item:hover { background: var(--color-bg-muted); }
.type-item.active { background: rgba(59,130,246,0.06); border: 1px solid rgba(59,130,246,0.12); padding: calc(var(--space-3) - 1px) calc(var(--space-3) - 1px); }

.type-item-icon {
  width: 32px; height: 32px;
  display: flex; align-items: center; justify-content: center;
  background: var(--color-bg-muted); border-radius: var(--radius-md);
  color: var(--color-primary-500); flex-shrink: 0;
}
.type-item-text { flex: 1; min-width: 0; }
.type-name { display: block; font-weight: 500; font-size: var(--font-size-sm); }
.type-key { display: block; font-size: var(--font-size-xs); color: var(--color-text-tertiary); font-family: var(--font-family-mono); margin-top: 1px; }

/* 操作按钮 — 默认隐藏，hover 显示 */
.type-actions { display: none; gap: 2px; }
.type-item:hover .type-actions { display: flex; }
.type-act-btn { padding: 2px !important; }
.type-act-btn:hover { background: var(--color-bg-muted) !important; }

/* === 右侧内容 === */
.dict-content { flex: 1; min-width: 0; }
.content-card {
  background: var(--color-bg-elevated); border: 1px solid var(--color-border-light);
  border-radius: var(--radius-xl); box-shadow: var(--shadow-sm); overflow: hidden;
}
.card-toolbar {
  display: flex; justify-content: space-between; align-items: center;
  padding: var(--space-4) var(--space-6); border-bottom: 1px solid var(--color-border-light);
  background: var(--color-bg-subtle);
}
.toolbar-left { display: flex; align-items: center; gap: var(--space-3); }
.current-type-label { font-weight: 600; font-size: var(--font-size-base); }
.count-badge { font-size: var(--font-size-xs); color:var(--color-text-tertiary); background:var(--color-bg-muted); padding:2px 8px; border-radius:var(--radius-full); }

/* === 表格 === */
.data-table { width: 100%; }
.data-table :deep(.el-table__body tr:hover > td) { background: var(--color-bg-subtle); }
.dict-label-text { font-weight: 500; }
.path-code { font-family: var(--font-family-mono); font-size: var(--font-size-xs); background: var(--color-bg-muted); padding: 2px 6px; border-radius: var(--radius-sm); color: var(--color-primary-600); }
.tag-preview { display: inline-block; padding: 2px 10px; border-radius: var(--radius-full); font-size: var(--font-size-xs); font-weight: 500; }

/* === 底栏 === */
.card-footer { display: flex; justify-content: space-between; align-items: center; padding: var(--space-4) var(--space-6); border-top: 1px solid var(--color-border-light); }
.total-info { font-size: var(--font-size-sm); color: var(--color-text-tertiary); }

/* === 空状态 === */
.content-empty { display: flex; flex-direction: column; align-items: center; justify-content: center; padding: var(--space-20) var(--space-6); background: var(--color-bg-elevated); border: 1px solid var(--color-border-light); border-radius: var(--radius-xl); color: var(--color-text-tertiary); gap: var(--space-4); }
</style>
