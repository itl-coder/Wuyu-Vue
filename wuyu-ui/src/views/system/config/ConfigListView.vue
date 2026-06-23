<script setup lang="ts">
import { ref, onMounted, reactive, computed, watch } from 'vue'
import request from '@/utils/request'
import { useConfigStore } from '@/stores/modules/config'
import { applyDesignTheme } from '@/composables/useDesignTheme'

const configStore = useConfigStore()

// ==================== 配置列表 ====================

const loading = ref(false)
const list = ref<any[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const keyword = ref('')

async function fetchList() {
  loading.value = true
  try {
    const data = await request.get('/system/configs', {
      params: { pageNum: pageNum.value, pageSize: pageSize.value, keyword: keyword.value }
    })
    list.value = data.records
    total.value = data.total
  } finally { loading.value = false }
}

function handleSearch() { pageNum.value = 1; fetchList() }

// ==================== 字典选项缓存 ====================

/** configKey → dict_type 映射 */
const CONFIG_DICT_MAP: Record<string, string> = {
  'sys_login_design': 'sys_login_design',
  'sys_captcha': 'sys_switch',
}

/** 颜色类配置键集合（使用色盘选择器） */
const COLOR_CONFIG_KEYS = new Set([
  'sys_primary_color',
  'sys_success_color',
  'sys_warning_color',
  'sys_danger_color',
])

/** 判断当前编辑的配置是否为颜色类型 */
const isColorConfig = computed(() => {
  return COLOR_CONFIG_KEYS.has(form.configKey)
})

/** dict_type → [{label, value}] */
const dictOptions = ref<Record<string, { label: string; value: string }[]>>({})

async function loadDictOptions(dictType: string) {
  if (dictOptions.value[dictType]) return // 已缓存
  try {
    const data = await request.get(`/system/dicts/data/${dictType}`)
    dictOptions.value[dictType] = (data || []).map((d: any) => ({
      label: d.dictName,
      value: d.dictValue,
    }))
  } catch {
    dictOptions.value[dictType] = []
  }
}

/** 当前编辑的配置是否关联字典 */
const currentDictType = computed(() => {
  return CONFIG_DICT_MAP[form.configKey] || null
})

const currentDictOptions = computed(() => {
  const dt = currentDictType.value
  return dt ? (dictOptions.value[dt] || []) : []
})

// ==================== 表单 ====================

const dialogVisible = ref(false)
const editingItem = ref<any>(null)
const form = reactive({ configName: '', configKey: '', configValue: '', configType: 0, remark: '' })
const saving = ref(false)
const isEdit = computed(() => !!editingItem.value)

function handleAdd() {
  editingItem.value = null
  Object.assign(form, { configName: '', configKey: '', configValue: '', configType: 0, remark: '' })
  dialogVisible.value = true
}

async function handleEdit(row: any) {
  editingItem.value = row
  Object.assign(form, {
    configName: row.configName,
    configKey: row.configKey,
    configValue: row.configValue,
    configType: row.configType,
    remark: row.remark || '',
  })
  // 如果该配置关联字典，预加载选项
  const dt = CONFIG_DICT_MAP[row.configKey]
  if (dt) await loadDictOptions(dt)
  dialogVisible.value = true
}

async function handleDelete(id: number) {
  try {
    await ElMessageBox.confirm('确认删除该配置项？删除后可能影响系统运行。', '删除确认',
      { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' })
    await request.delete(`/system/configs/${id}`)
    ElMessage.success('配置已删除')
    fetchList()
  } catch { /* canceled */ }
}

/** 将配置值同步到 configStore，并重新注入 CSS 变量 */
function syncToConfigStore(key: string, value: string) {
  switch (key) {
    case 'sys_name':
      configStore.systemName = value
      document.title = value || '舞宇开发框架'
      break
    case 'sys_version':
      configStore.systemVersion = value
      break
    case 'sys_login_design':
      configStore.loginDesign = value
      applyDesignTheme(value) // 切换登录页风格 → 自动匹配后台配色
      break
    case 'sys_captcha':
      configStore.captchaEnabled = value === 'true'
      break
    case 'sys_user_init_pwd':
      configStore.userInitPwd = value
      break
    case 'sys_data_panel':
      configStore.dataPanelEnabled = value === 'true'
      break
    case 'sys_primary_color':
      configStore.primaryColor = value
      configStore.injectColors()
      break
    case 'sys_success_color':
      configStore.successColor = value
      configStore.injectColors()
      break
    case 'sys_warning_color':
      configStore.warningColor = value
      configStore.injectColors()
      break
    case 'sys_danger_color':
      configStore.dangerColor = value
      configStore.injectColors()
      break
  }
}

async function handleSubmit() {
  saving.value = true
  try {
    if (isEdit.value) {
      await request.put(`/system/configs/${editingItem.value!.id}`, form)
      ElMessage.success('配置已更新')
    } else {
      await request.post('/system/configs', form)
      ElMessage.success('配置已新增')
    }
    // 同步到 configStore → 全站即时生效
    syncToConfigStore(form.configKey, form.configValue)
    dialogVisible.value = false
    fetchList()
  } finally { saving.value = false }
}

/** 重置单个配置为默认值 */
async function handleReset(id: number, row: any) {
  try {
    await ElMessageBox.confirm(
      `确认将「${row.configName}」重置为默认值「${row.defaultValue}」？`,
      '重置配置',
      { type: 'warning', confirmButtonText: '确认重置', cancelButtonText: '取消' }
    )
    await request.put(`/system/configs/reset/${id}`)
    ElMessage.success('配置已重置为默认值')
    // 同步到 configStore
    syncToConfigStore(row.configKey, row.defaultValue)
    fetchList()
  } catch { /* canceled */ }
}

/** 重置所有配置为默认值 */
async function handleResetAll() {
  try {
    await ElMessageBox.confirm(
      '确认将所有配置重置为默认值？此操作不可撤销。',
      '重置所有配置',
      { type: 'warning', confirmButtonText: '确认重置所有', cancelButtonText: '取消' }
    )
    const result = await request.put('/system/configs/reset-all')
    ElMessage.success(`已将 ${result.count} 项配置重置为默认值`)
    // 强制重新加载 configStore（颜色、名称等全部刷新）
    await configStore.reloadConfigs()
    fetchList()
  } catch { /* canceled */ }
}

/** 根据字典值查找显示名称（表格展示用） */
function getDictLabel(configKey: string, configValue: string): string | null {
  const dt = CONFIG_DICT_MAP[configKey]
  if (!dt) return null
  const opts = dictOptions.value[dt]
  if (!opts) return null
  return opts.find(o => o.value === configValue)?.label || null
}

/** 表格中判断是否为颜色配置 */
function isColorConfigKey(key: string): boolean {
  return COLOR_CONFIG_KEYS.has(key)
}

// ==================== 初始化 ====================

onMounted(async () => {
  // 预加载所有字典选项（用于表格展示）
  for (const dt of Object.values(CONFIG_DICT_MAP)) {
    await loadDictOptions(dt)
  }
  fetchList()
})
</script>

<template>
  <div class="page-wrap">
    <!-- 页头 -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="header-title">系统配置</h2>
        <p class="header-desc">管理系统的全局参数和开关配置，部分配置值关联字典数据</p>
      </div>
      <div class="header-actions">
        <el-button v-permission="'system:config:edit'" type="warning" plain @click="handleResetAll">
          <el-icon><RefreshRight /></el-icon> 重置所有
        </el-button>
        <el-button v-permission="'system:config:add'" type="primary" size="large" @click="handleAdd">
          <el-icon><Plus /></el-icon> 新增配置
        </el-button>
      </div>
    </div>

    <!-- 内容卡片 -->
    <div class="content-card">
      <!-- 搜索栏 -->
      <div class="card-toolbar">
        <el-input v-model="keyword" placeholder="搜索配置名称或配置键..." clearable
          style="width: 320px" @keyup.enter="handleSearch" @clear="handleSearch">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-button type="primary" plain @click="handleSearch">
          <el-icon><Search /></el-icon> 搜索
        </el-button>
      </div>

      <!-- 表格 -->
      <el-table :data="list" v-loading="loading" stripe class="data-table"
        empty-text="暂无配置数据"
        :header-cell-style="{ background: 'var(--color-bg-muted)', color: 'var(--color-text-secondary)', fontWeight: 600 }">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="configName" label="配置名称" width="160">
          <template #default="{ row }">
            <span class="config-name">{{ row.configName }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="configKey" label="配置键" width="200">
          <template #default="{ row }">
            <code class="path-code">{{ row.configKey }}</code>
          </template>
        </el-table-column>
        <el-table-column label="配置值" min-width="200">
          <template #default="{ row }">
            <!-- 字典关联配置：显示 label + tag -->
            <template v-if="getDictLabel(row.configKey, row.configValue)">
              <el-tag size="small" effect="light" type="info">
                {{ getDictLabel(row.configKey, row.configValue) }}
              </el-tag>
            </template>
            <!-- 颜色配置 → 色块 + hex -->
            <template v-else-if="isColorConfigKey(row.configKey)">
              <div class="color-value-cell">
                <span class="color-swatch" :style="{ background: row.configValue }" />
                <code class="config-value">{{ row.configValue }}</code>
              </div>
            </template>
            <!-- 布尔开关 -->
            <template v-else-if="row.configType === 1">
              <el-tag size="small" effect="light" :type="row.configValue === 'true' ? 'success' : 'info'">
                {{ row.configValue === 'true' ? '已开启' : '已关闭' }}
              </el-tag>
            </template>
            <!-- 纯文本 -->
            <span v-else class="config-value">{{ row.configValue }}</span>
          </template>
        </el-table-column>
        <el-table-column label="默认值" width="130">
          <template #default="{ row }">
            <template v-if="row.defaultValue">
              <code class="default-value" :title="row.defaultValue">{{ row.defaultValue }}</code>
            </template>
            <span v-else style="color: var(--color-text-tertiary)">—</span>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="90" align="center">
          <template #default="{ row }">
            <el-tag size="small" effect="plain" :type="row.configType === 1 ? 'warning' : ''">
              {{ row.configType === 1 ? '开关' : '文本' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">
            <span style="color: var(--color-text-tertiary)">{{ row.remark || '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button v-permission="'system:config:edit'" type="primary" link size="small" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon> 编辑
            </el-button>
            <el-button
              v-if="row.defaultValue"
              v-permission="'system:config:edit'"
              type="warning" link size="small"
              @click="handleReset(row.id, row)"
            >
              <el-icon><RefreshRight /></el-icon> 重置
            </el-button>
            <el-button v-permission="'system:config:delete'" type="danger" link size="small" @click="handleDelete(row.id)">
              <el-icon><Delete /></el-icon> 删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="card-footer">
        <span class="total-info">共 {{ total }} 条记录</span>
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="sizes, prev, pager, next, jumper"
          background
          @change="fetchList"
        />
      </div>
    </div>

    <!-- ==================== 表单弹窗 ==================== -->
    <el-dialog :model-value="dialogVisible"
      :title="isEdit ? '编辑配置' : '新增配置'" width="540px" destroy-on-close
      @update:model-value="dialogVisible = $event">
      <el-form :model="form" label-width="80px" class="config-form">
        <el-form-item label="配置名称" prop="configName" :rules="[{ required: true, message: '请输入配置名称' }]">
          <el-input v-model="form.configName" placeholder="如：系统名称" />
        </el-form-item>
        <el-form-item label="配置键" prop="configKey" :rules="[{ required: true, message: '请输入配置键' }]">
          <el-input v-model="form.configKey" :disabled="isEdit" placeholder="如 sys_name">
            <template #prefix><span style="color: var(--color-text-tertiary)">#</span></template>
          </el-input>
        </el-form-item>
        <!-- 配置值：字典关联用 select，否则用 textarea -->
        <el-form-item label="配置值" prop="configValue" :rules="[{ required: true, message: '请选择或输入配置值' }]">
          <!-- 关联字典 → 下拉选择 -->
          <el-select
            v-if="currentDictType"
            v-model="form.configValue"
            placeholder="请选择"
            style="width:100%"
          >
            <el-option
              v-for="opt in currentDictOptions"
              :key="opt.value"
              :label="opt.label"
              :value="opt.value"
            />
          </el-select>
          <!-- 颜色配置 → 色盘选择器 -->
          <div v-else-if="isColorConfig" class="color-picker-row">
            <el-color-picker v-model="form.configValue" />
            <code class="color-hex-preview">{{ form.configValue || '#000000' }}</code>
          </div>
          <!-- 普通配置 → 文本域 -->
          <el-input
            v-else
            v-model="form.configValue"
            type="textarea"
            :rows="3"
            placeholder="输入配置值..."
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" placeholder="配置说明（可选）" />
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

<style scoped>
.page-wrap { padding: 0; }

/* === 页头 === */
.page-header {
  display: flex; justify-content: space-between; align-items: flex-start;
  margin-bottom: var(--space-6);
}
.header-left { flex: 1; }
.header-actions { display: flex; gap: var(--space-3); align-items: center; }
.header-title { font-size: var(--font-size-2xl); font-weight: 700; color: var(--color-text-primary); margin: 0 0 var(--space-1) 0; }
.header-desc { font-size: var(--font-size-sm); color: var(--color-text-tertiary); margin: 0; }

/* === 卡片 === */
.content-card {
  background: var(--color-bg-elevated); border: 1px solid var(--color-border-light);
  border-radius: var(--radius-xl); box-shadow: var(--shadow-sm); overflow: hidden;
}

/* === 工具栏 === */
.card-toolbar {
  display: flex; align-items: center; gap: var(--space-3);
  padding: var(--space-5) var(--space-6); border-bottom: 1px solid var(--color-border-light);
  background: var(--color-bg-subtle);
}

/* === 表格 === */
.data-table { width: 100%; }
.data-table :deep(.el-table__body tr:hover > td) { background: var(--color-bg-subtle); }
.config-name { font-weight: 500; }
.config-value { font-family: var(--font-family-mono); font-size: var(--font-size-sm); color: var(--color-text-primary); }
.default-value { font-family: var(--font-family-mono); font-size: var(--font-size-xs); color: var(--color-text-tertiary); background: var(--color-bg-muted); padding: 1px 6px; border-radius: var(--radius-sm); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; max-width: 110px; display: block; }
.path-code { font-family: var(--font-family-mono); font-size: var(--font-size-xs); background: var(--color-bg-muted); padding: 2px 6px; border-radius: var(--radius-sm); color: var(--color-primary-600); }

/* === 颜色选择器 === */
.color-picker-row {
  display: flex; align-items: center; gap: var(--space-4);
}
.color-hex-preview {
  font-family: var(--font-family-mono); font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  background: var(--color-bg-muted);
  padding: var(--space-1) var(--space-3);
  border-radius: var(--radius-sm);
}

/* === 表格色块 === */
.color-value-cell {
  display: flex; align-items: center; gap: var(--space-2);
}
.color-swatch {
  display: inline-block;
  width: 18px; height: 18px;
  border-radius: var(--radius-sm);
  border: 1px solid var(--color-border-light);
  flex-shrink: 0;
}

/* === 底栏 === */
.card-footer {
  display: flex; justify-content: space-between; align-items: center;
  padding: var(--space-4) var(--space-6); border-top: 1px solid var(--color-border-light);
}
.total-info { font-size: var(--font-size-sm); color: var(--color-text-tertiary); }
</style>
