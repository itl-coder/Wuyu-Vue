<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getOperationLogs, cleanOperationLogs } from '@/api/log'
import type { OperationLog, PageResult } from '@/api/log'

const loading = ref(false)
const list = ref<OperationLog[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const moduleFilter = ref('')
const statusFilter = ref<number | undefined>(undefined)

const moduleOptions = [
  { label: '用户管理', value: '用户管理' },
  { label: '角色管理', value: '角色管理' },
  { label: '菜单管理', value: '菜单管理' },
  { label: '系统配置', value: '系统配置' },
  { label: '字典管理', value: '字典管理' },
  { label: '用户设置', value: '用户设置' },
  { label: '登录日志', value: '登录日志' },
  { label: '操作日志', value: '操作日志' },
  { label: '接口日志', value: '接口日志' },
]

async function fetchList() {
  loading.value = true
  try {
    const data: PageResult<OperationLog> = await getOperationLogs({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: keyword.value || undefined,
      module: moduleFilter.value || undefined,
      status: statusFilter.value,
    })
    list.value = data.records
    total.value = data.total
  } finally { loading.value = false }
}

function handleSearch() { pageNum.value = 1; fetchList() }

async function handleClean() {
  try {
    await ElMessageBox.confirm('确认清空所有操作日志？此操作不可恢复。', '清空确认', {
      type: 'warning',
      confirmButtonText: '确认清空',
      cancelButtonText: '取消',
    })
    await cleanOperationLogs()
    ElMessage.success('操作日志已清空')
    fetchList()
  } catch { /* canceled */ }
}

onMounted(fetchList)
</script>

<template>
  <div class="page-wrap">
    <div class="page-header">
      <div class="header-left">
        <h2 class="header-title">操作日志</h2>
        <p class="header-desc">记录所有业务操作（增删改），由 @Log 注解自动采集</p>
      </div>
      <el-button v-permission="'system:operation-log:delete'" type="danger" plain size="large" @click="handleClean">
        <el-icon>
          <Delete />
        </el-icon> 清空日志
      </el-button>
    </div>

    <div class="content-card">
      <div class="card-toolbar">
        <el-input v-model="keyword" placeholder="搜索操作人或URL..." clearable style="width: 220px"
          @keyup.enter="handleSearch" @clear="handleSearch">
          <template #prefix><el-icon>
              <Search />
            </el-icon></template>
        </el-input>
        <el-select v-model="moduleFilter" placeholder="操作模块" clearable style="width: 150px" @change="handleSearch">
          <el-option v-for="m in moduleOptions" :key="m.value" :label="m.label" :value="m.value" />
        </el-select>
        <el-select v-model="statusFilter" placeholder="执行状态" clearable style="width: 130px" @change="handleSearch">
          <el-option label="成功" :value="1" />
          <el-option label="失败" :value="0" />
        </el-select>
        <el-button type="primary" plain @click="handleSearch">
          <el-icon>
            <Search />
          </el-icon> 搜索
        </el-button>
      </div>

      <el-table :data="list" v-loading="loading" stripe class="data-table" empty-text="暂无操作日志"
        :header-cell-style="{ background: 'var(--color-bg-muted)', color: 'var(--color-text-secondary)', fontWeight: 600 }">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="module" label="模块" width="110" />
        <el-table-column label="操作类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small" effect="light"
              :type="row.businessType === 'DELETE' ? 'danger' : row.businessType === 'INSERT' ? 'success' : row.businessType === 'UPDATE' ? 'warning' : 'info'">
              {{ row.businessType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="operator" label="操作人" width="110" />
        <el-table-column label="请求" min-width="200">
          <template #default="{ row }">
            <span style="font-weight:600;color:var(--color-text-secondary);font-size:12px">{{ row.requestMethod
              }}</span>
            <span style="margin-left:6px;font-size:var(--font-size-sm)">{{ row.requestUrl }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" effect="light" round>
              {{ row.status === 1 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="ipAddress" label="IP" width="140" />
        <el-table-column prop="elapsed" label="耗时" width="80" align="center">
          <template #default="{ row }">{{ row.elapsed }}ms</template>
        </el-table-column>
        <el-table-column prop="operationTime" label="操作时间" width="175" sortable />
      </el-table>

      <div class="card-footer">
        <span class="total-info">共 {{ total }} 条记录</span>
        <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize" :total="total"
          :page-sizes="[10, 20, 50, 100]" layout="sizes, prev, pager, next, jumper" background @change="fetchList" />
      </div>
    </div>
  </div>
</template>

<style scoped>
.page-wrap {
  padding: 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: var(--space-6);
}

.header-left {
  flex: 1;
}

.header-title {
  font-size: var(--font-size-2xl);
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0 0 var(--space-1) 0;
}

.header-desc {
  font-size: var(--font-size-sm);
  color: var(--color-text-tertiary);
  margin: 0;
}

.content-card {
  background: var(--color-bg-elevated);
  border: 1px solid var(--color-border-light);
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-sm);
  overflow: hidden;
}

.card-toolbar {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  padding: var(--space-5) var(--space-6);
  border-bottom: 1px solid var(--color-border-light);
  background: var(--color-bg-subtle);
}

.data-table {
  width: 100%;
}

.data-table :deep(.el-table__body tr:hover > td) {
  background: var(--color-bg-subtle);
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--space-4) var(--space-6);
  border-top: 1px solid var(--color-border-light);
}

.total-info {
  font-size: var(--font-size-sm);
  color: var(--color-text-tertiary);
}
</style>
