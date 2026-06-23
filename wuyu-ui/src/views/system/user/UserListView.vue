<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getUserList, deleteUsers } from '@/api/user'
import type { UserInfo } from 'types/user'
import UserFormDialog from './components/UserFormDialog.vue'

const loading = ref(false)
const list = ref<UserInfo[]>([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const dialogVisible = ref(false)
const editingUser = ref<UserInfo | null>(null)

async function fetchList() {
  loading.value = true
  try {
    const data = await getUserList({ pageNum: pageNum.value, pageSize: pageSize.value, keyword: keyword.value })
    list.value = data.records
    total.value = data.total
  } finally { loading.value = false }
}

function handleAdd() { editingUser.value = null; dialogVisible.value = true }

function handleEdit(user: UserInfo) { editingUser.value = user; dialogVisible.value = true }

async function handleDelete(id: number) {
  try {
    await ElMessageBox.confirm('确认删除该用户？', '删除确认', { type: 'warning', confirmButtonText: '确认删除', cancelButtonText: '取消' })
    await deleteUsers([id])
    ElMessage.success('用户已删除')
    fetchList()
  } catch { /* canceled */ }
}

function handleSaved() { dialogVisible.value = false; fetchList() }

function handleSearch() { pageNum.value = 1; fetchList() }

onMounted(fetchList)
</script>

<template>
  <div class="page-wrap">
    <!-- 页头 -->
    <div class="page-header">
      <div class="header-left">
        <h2 class="header-title">用户管理</h2>
        <p class="header-desc">管理系统用户账号，分配角色权限</p>
      </div>
      <el-button v-permission="'system:user:add'" type="primary" size="large" @click="handleAdd">
        <el-icon><Plus /></el-icon> 新增用户
      </el-button>
    </div>

    <!-- 内容卡片 -->
    <div class="content-card">
      <!-- 搜索栏 -->
      <div class="card-toolbar">
        <el-input v-model="keyword" placeholder="搜索用户名、昵称或邮箱..." clearable
          style="width: 320px" @keyup.enter="handleSearch" @clear="handleSearch">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-button type="primary" plain @click="handleSearch">
          <el-icon><Search /></el-icon> 搜索
        </el-button>
      </div>

      <!-- 表格 -->
      <el-table :data="list" v-loading="loading" stripe class="data-table"
        empty-text="暂无用户数据" :header-cell-style="{ background: 'var(--color-bg-muted)', color: 'var(--color-text-secondary)', fontWeight: 600 }">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="username" label="用户名" width="130">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :size="32" class="user-avatar">{{ row.nickname?.charAt(0) || row.username?.charAt(0) }}</el-avatar>
              <span class="user-name">{{ row.username }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="email" label="邮箱" min-width="200" show-overflow-tooltip />
        <el-table-column prop="phone" label="手机号" width="140" />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" effect="light" round>
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="175" />
        <el-table-column label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <el-button v-permission="'system:user:edit'" type="primary" link size="small" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon> 编辑
            </el-button>
            <el-button v-permission="'system:user:delete'" type="danger" link size="small" @click="handleDelete(row.id)">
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
          :page-sizes="[10, 20, 50, 100]"
          layout="sizes, prev, pager, next, jumper"
          background
          @change="fetchList"
        />
      </div>
    </div>

    <UserFormDialog v-model:visible="dialogVisible" :user="editingUser" @saved="handleSaved" />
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
.header-title {
  font-size: var(--font-size-2xl); font-weight: 700;
  color: var(--color-text-primary); margin: 0 0 var(--space-1) 0;
}
.header-desc { font-size: var(--font-size-sm); color: var(--color-text-tertiary); margin: 0; }

/* === 卡片 === */
.content-card {
  background: var(--color-bg-elevated);
  border: 1px solid var(--color-border-light);
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-sm);
  overflow: hidden;
}

/* === 工具栏 === */
.card-toolbar {
  display: flex; align-items: center; gap: var(--space-3);
  padding: var(--space-5) var(--space-6);
  border-bottom: 1px solid var(--color-border-light);
  background: var(--color-bg-subtle);
}

/* === 表格 === */
.data-table { width: 100%; }
.data-table :deep(.el-table__body tr:hover > td) { background: var(--color-bg-subtle); }

/* === 用户信息 === */
.user-cell { display: flex; align-items: center; gap: var(--space-3); }
.user-avatar {
  background: linear-gradient(135deg, var(--color-primary-400), var(--color-primary-600));
  color: white; font-size: var(--font-size-sm); font-weight: 600;
}
.user-name { font-weight: 500; }

/* === 底栏 === */
.card-footer {
  display: flex; justify-content: space-between; align-items: center;
  padding: var(--space-4) var(--space-6);
  border-top: 1px solid var(--color-border-light);
}
.total-info { font-size: var(--font-size-sm); color: var(--color-text-tertiary); }
</style>
