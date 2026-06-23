<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getLoginLogs, cleanLoginLogs } from '@/api/log'
import type { LoginLog, PageResult } from '@/api/log'

const loading = ref(false)
const list = ref<LoginLog[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const statusFilter = ref<number | undefined>(undefined)

async function fetchList() {
  loading.value = true
  try {
    const data: PageResult<LoginLog> = await getLoginLogs({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      keyword: keyword.value || undefined,
      status: statusFilter.value,
    })
    list.value = data.records
    total.value = data.total
  } finally { loading.value = false }
}

function handleSearch() { pageNum.value = 1; fetchList() }

async function handleClean() {
  try {
    await ElMessageBox.confirm('确认清空所有登录日志？此操作不可恢复。', '清空确认', {
      type: 'warning',
      confirmButtonText: '确认清空',
      cancelButtonText: '取消',
    })
    await cleanLoginLogs()
    ElMessage.success('登录日志已清空')
    fetchList()
  } catch { /* canceled */ }
}

onMounted(fetchList)
</script>

<template>
  <div class="page-wrap">
    <!-- 页头 -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="header-title">登录日志</h2>
        <p class="header-desc">记录所有用户的登录成功/失败历史，包含IP地址和浏览器信息</p>
      </div>
      <el-button v-permission="'system:login-log:delete'" type="danger" plain size="large" @click="handleClean">
        <el-icon>
          <Delete />
        </el-icon> 清空日志
      </el-button>
    </div>

    <!-- 内容卡片 -->
    <div class="content-card">
      <!-- 搜索栏 -->
      <div class="card-toolbar">
        <el-input v-model="keyword" placeholder="搜索用户名..." clearable style="width: 220px" @keyup.enter="handleSearch"
          @clear="handleSearch">
          <template #prefix><el-icon>
              <Search />
            </el-icon></template>
        </el-input>
        <el-select v-model="statusFilter" placeholder="登录状态" clearable style="width: 140px" @change="handleSearch">
          <el-option label="登录成功" :value="1" />
          <el-option label="登录失败" :value="0" />
        </el-select>
        <el-button type="primary" plain @click="handleSearch">
          <el-icon>
            <Search />
          </el-icon> 搜索
        </el-button>
      </div>

      <!-- 表格 -->
      <el-table :data="list" v-loading="loading" stripe class="data-table" empty-text="暂无登录日志"
        :header-cell-style="{ background: 'var(--color-bg-muted)', color: 'var(--color-text-secondary)', fontWeight: 600 }">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="username" label="用户名" width="130" />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" effect="light" round>
              {{ row.status === 1 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="message" label="提示信息" min-width="180" show-overflow-tooltip />
        <el-table-column prop="ipAddress" label="IP地址" width="150" />
        <el-table-column prop="userAgent" label="浏览器" min-width="260" show-overflow-tooltip />
        <el-table-column prop="loginTime" label="登录时间" width="175" sortable />
      </el-table>

      <!-- 分页 -->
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
