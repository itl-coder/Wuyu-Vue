<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getApiLogs, cleanApiLogs } from '@/api/log'
import type { ApiLog, PageResult } from '@/api/log'

const loading = ref(false)
const list = ref<ApiLog[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const methodFilter = ref('')
const codeFilter = ref<number | undefined>(undefined)

const methodOptions = [
  { label: 'GET', value: 'GET' },
  { label: 'POST', value: 'POST' },
  { label: 'PUT', value: 'PUT' },
  { label: 'DELETE', value: 'DELETE' },
]

const codeOptions = [
  { label: '200 OK', value: 200 },
  { label: '400 Bad Request', value: 400 },
  { label: '401 Unauthorized', value: 401 },
  { label: '403 Forbidden', value: 403 },
  { label: '404 Not Found', value: 404 },
  { label: '500 Server Error', value: 500 },
]

async function fetchList() {
  loading.value = true
  try {
    const data: PageResult<ApiLog> = await getApiLogs({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: keyword.value || undefined,
      requestMethod: methodFilter.value || undefined,
      responseCode: codeFilter.value,
    })
    list.value = data.records
    total.value = data.total
  } finally { loading.value = false }
}

function handleSearch() { pageNum.value = 1; fetchList() }

async function handleClean() {
  try {
    await ElMessageBox.confirm('确认清空所有接口访问日志？此操作不可恢复。', '清空确认', {
      type: 'warning',
      confirmButtonText: '确认清空',
      cancelButtonText: '取消',
    })
    await cleanApiLogs()
    ElMessage.success('接口访问日志已清空')
    fetchList()
  } catch { /* canceled */ }
}

onMounted(fetchList)
</script>

<template>
  <div class="page-wrap">
    <div class="page-header">
      <div class="header-left">
        <h2 class="header-title">接口日志</h2>
        <p class="header-desc">记录所有 /api/** 接口的访问情况，包含请求方法、URL、响应码、耗时</p>
      </div>
      <el-button v-permission="'system:api-log:delete'" type="danger" plain size="large" @click="handleClean">
        <el-icon>
          <Delete />
        </el-icon> 清空日志
      </el-button>
    </div>

    <div class="content-card">
      <div class="card-toolbar">
        <el-input v-model="keyword" placeholder="搜索URL或操作人..." clearable style="width: 240px"
          @keyup.enter="handleSearch" @clear="handleSearch">
          <template #prefix><el-icon>
              <Search />
            </el-icon></template>
        </el-input>
        <el-select v-model="methodFilter" placeholder="请求方法" clearable style="width: 130px" @change="handleSearch">
          <el-option v-for="m in methodOptions" :key="m.value" :label="m.label" :value="m.value" />
        </el-select>
        <el-select v-model="codeFilter" placeholder="响应码" clearable style="width: 160px" @change="handleSearch">
          <el-option v-for="c in codeOptions" :key="c.value" :label="c.label" :value="c.value" />
        </el-select>
        <el-button type="primary" plain @click="handleSearch">
          <el-icon>
            <Search />
          </el-icon> 搜索
        </el-button>
      </div>

      <el-table :data="list" v-loading="loading" stripe class="data-table" empty-text="暂无接口访问日志"
        :header-cell-style="{ background: 'var(--color-bg-muted)', color: 'var(--color-text-secondary)', fontWeight: 600 }">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column label="方法" width="80" align="center">
          <template #default="{ row }">
            <el-tag size="small"
              :type="row.requestMethod === 'GET' ? 'success' : row.requestMethod === 'POST' ? 'primary' : row.requestMethod === 'PUT' ? 'warning' : 'danger'"
              effect="light">
              {{ row.requestMethod }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="requestUrl" label="请求URL" min-width="240" show-overflow-tooltip />
        <el-table-column label="响应码" width="90" align="center">
          <template #default="{ row }">
            <el-tag size="small" effect="light"
              :type="row.responseCode >= 200 && row.responseCode < 300 ? 'success' : row.responseCode >= 400 && row.responseCode < 500 ? 'warning' : 'danger'">
              {{ row.responseCode }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="ipAddress" label="IP" width="140" />
        <el-table-column prop="operator" label="操作人" width="110">
          <template #default="{ row }">
            <span v-if="row.operator" style="color: var(--color-text-secondary)">{{ row.operator }}</span>
            <span v-else style="color: var(--color-text-tertiary);font-size:12px">匿名</span>
          </template>
        </el-table-column>
        <el-table-column prop="elapsed" label="耗时" width="80" align="center">
          <template #default="{ row }">{{ row.elapsed }}ms</template>
        </el-table-column>
        <el-table-column prop="accessTime" label="访问时间" width="175" sortable />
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
