<script setup lang="ts">
import { ref, computed } from 'vue'
import { UserFilled, Lock, Edit, DataAnalysis } from '@element-plus/icons-vue'
import { useConfigStore } from '@/stores/modules/config'

const configStore = useConfigStore()

defineProps<{ loading: boolean }>()
const emit = defineEmits<{ login: [data: { username: string; password: string }] }>()

const username = ref('admin')
const password = ref('')
const formModel = computed(() => ({ username: username.value, password: password.value }))
const rules = {
  username: [{ required: true, message: '请输入教师工号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}
const formRef = ref()
async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  emit('login', { username: username.value, password: password.value })
}

const stats = [
  { label: '课程数', value: '48' },
  { label: '学生数', value: '3,260' },
  { label: '教师数', value: '126' },
]
</script>

<template>
  <div class="login-grade">
    <!-- 坐标纸背景 -->
    <div class="graph-paper-bg" />

    <!-- 左侧数据面板 -->
    <div class="grade-side">
      <div class="grade-side-header">
        <div class="grade-emblem">
          <el-icon :size="26"><DataAnalysis /></el-icon>
        </div>
        <h2>{{ configStore.systemName }}</h2>
        <p class="side-subtitle">学业成绩管理系统</p>
      </div>

      <div class="grade-table-preview">
        <div class="table-header-row">
          <span>学号</span><span>姓名</span><span class="col-grade">成绩</span><span class="col-rank">等第</span>
        </div>
        <div v-for="(row, i) in ['20240101,张三,92,A', '20240102,李四,85,B', '20240103,王五,78,B', '20240104,赵六,95,A']" :key="i" class="table-data-row" :style="{ animationDelay: `${i * 0.1}s` }">
          <template v-for="(cell, j) in row.split(',')" :key="j">
            <span :class="{ 'col-grade': j === 2, 'col-rank': j === 3 }">{{ cell }}</span>
          </template>
        </div>
      </div>

      <div class="grade-stats">
        <div v-for="s in stats" :key="s.label" class="stat-block">
          <span class="stat-num">{{ s.value }}</span>
          <span class="stat-lbl">{{ s.label }}</span>
        </div>
      </div>
    </div>

    <!-- 右侧登录区 -->
    <div class="grade-main">
      <div class="grade-form-wrap">
        <div class="form-label-row">
          <el-icon :size="16"><Edit /></el-icon>
          <span>教师 / 管理员登录</span>
        </div>

        <el-form ref="formRef" :model="formModel" :rules="rules" size="large" @keyup.enter="handleSubmit">
          <el-form-item prop="username">
            <el-input
              v-model="username"
              placeholder="教师工号"
              :prefix-icon="UserFilled"
              class="grade-input"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="password"
              type="password" show-password
              placeholder="登录密码"
              :prefix-icon="Lock"
              class="grade-input"
            />
          </el-form-item>

          <button type="button" class="grade-btn" :class="{ loading }" @click="handleSubmit">
            {{ loading ? '验证中...' : '进入系统' }}
          </button>
        </el-form>

        <p class="grade-hint">初始账号: admin / admin123</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-grade {
  width: 100%; min-height: 100vh;
  display: flex;
  background: #fefefe;
  position: relative; overflow: hidden;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', sans-serif;
}

/* ===== 坐标纸背景 ===== */
.graph-paper-bg {
  position: absolute; inset: 0; pointer-events: none;
  background-image:
    linear-gradient(rgba(0,0,0,0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0,0,0,0.03) 1px, transparent 1px);
  background-size: 24px 24px;
}

/* ===== 左侧面板 ===== */
.grade-side {
  width: 46%;
  background: #f8f8f8;
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  padding: 56px 40px;
  position: relative; z-index: 1;
  border-right: 1px solid #ebebeb;
}
.grade-side-header {
  text-align: center; margin-bottom: 40px;
}
.grade-emblem {
  width: 60px; height: 60px; border-radius: 14px;
  background: #c1292e;
  color: #ffffff;
  display: flex; align-items: center; justify-content: center;
  margin: 0 auto 16px;
  box-shadow: 0 6px 20px rgba(193, 41, 46, 0.2);
}
.grade-side h2 {
  font-size: 24px; font-weight: 700; color: #2d2d2d; margin: 0 0 6px;
}
.side-subtitle {
  font-size: 13px; color: #999; letter-spacing: 0.06em; margin: 0;
}

/* ===== 成绩预览表 ===== */
.grade-table-preview {
  width: 100%; max-width: 340px;
  background: #ffffff;
  border: 1px solid #ebebeb;
  border-radius: 10px;
  overflow: hidden;
  margin-bottom: 32px;
}
.table-header-row {
  display: grid; grid-template-columns: 1fr 0.8fr 0.6fr 0.5fr;
  gap: 4px; padding: 10px 16px;
  background: #f5f5f5;
  font-size: 11px; font-weight: 600; color: #888;
  letter-spacing: 0.04em;
}
.table-data-row {
  display: grid; grid-template-columns: 1fr 0.8fr 0.6fr 0.5fr;
  gap: 4px; padding: 9px 16px;
  font-size: 12px; color: #555;
  border-bottom: 1px solid #f5f5f5;
  animation: rowFade 0.5s ease both;
}
.table-data-row:last-child { border-bottom: none; }
@keyframes rowFade {
  from { opacity: 0; transform: translateX(-6px); }
  to { opacity: 1; transform: translateX(0); }
}
.col-grade { text-align: right; font-weight: 600; color: #c1292e; }
.col-rank { text-align: center; font-weight: 700; color: #2d2d2d; }

/* ===== 统计数据 ===== */
.grade-stats {
  display: flex; gap: 24px;
}
.stat-block { text-align: center; }
.stat-num {
  display: block; font-size: 22px; font-weight: 700;
  color: #2d2d2d; font-variant-numeric: tabular-nums;
}
.stat-lbl {
  display: block; font-size: 11px; color: #999;
  letter-spacing: 0.04em; margin-top: 2px;
}

/* ===== 右侧登录区 ===== */
.grade-main {
  flex: 1;
  display: flex; align-items: center; justify-content: center;
  padding: 48px;
  position: relative; z-index: 1;
}
.grade-form-wrap {
  width: 100%; max-width: 380px;
}
.form-label-row {
  display: flex; align-items: center; gap: 8px;
  font-size: 13px; font-weight: 600; color: #888;
  letter-spacing: 0.04em;
  margin-bottom: 28px;
  padding-left: 4px;
}
.form-label-row .el-icon { color: #c1292e; }

/* ===== 输入框 ===== */
.grade-input :deep(.el-input__wrapper) {
  background: #fafafa !important;
  border: 1px solid #e5e5e5 !important;
  box-shadow: none !important;
  border-radius: 8px !important;
  transition: all 0.25s;
}
.grade-input :deep(.el-input__wrapper:hover) {
  border-color: #d0d0d0 !important;
}
.grade-input :deep(.el-input__wrapper.is-focus) {
  border-color: #c1292e !important;
  box-shadow: 0 0 0 3px rgba(193, 41, 46, 0.06) !important;
}
.grade-input :deep(input) { color: #2d2d2d !important; }
.grade-input :deep(.el-input__prefix) { color: #aaaaaa; }

/* ===== 登录按钮 ===== */
.grade-btn {
  width: 100%; height: 48px;
  border: none; border-radius: 8px;
  background: #c1292e;
  color: #ffffff;
  font-size: 15px; font-weight: 600;
  cursor: pointer;
  transition: all 0.25s;
  letter-spacing: 0.06em;
}
.grade-btn:hover {
  background: #a31d22;
  transform: translateY(-1px);
  box-shadow: 0 6px 20px rgba(193, 41, 46, 0.3);
}
.grade-btn:active { transform: scale(0.98); }
.grade-btn.loading { opacity: 0.7; pointer-events: none; }

/* ===== 提示 ===== */
.grade-hint {
  text-align: center; margin: 28px 0 0;
  font-size: 12px; color: #d0d0d0;
}

/* ===== 暗色模式 ===== */
[data-theme='dark'] .login-grade { background: #1a1a1c; }
[data-theme='dark'] .grade-side { background: #1e1e22; border-right-color: #2a2a2e; }
[data-theme='dark'] .grade-side h2 { color: var(--color-text-primary); }
[data-theme='dark'] .side-subtitle { color: var(--color-text-tertiary); }
[data-theme='dark'] .grade-table-preview { background: #222228; border-color: #2a2a2e; }
[data-theme='dark'] .table-header-row { background: #282830; color: #888; }
[data-theme='dark'] .table-data-row { color: #aaa; border-bottom-color: #2a2a2e; }
[data-theme='dark'] .col-rank { color: var(--color-text-primary); }
[data-theme='dark'] .stat-num { color: var(--color-text-primary); }
[data-theme='dark'] .stat-lbl { color: var(--color-text-tertiary); }
[data-theme='dark'] .form-label-row { color: var(--color-text-tertiary); }
[data-theme='dark'] .grade-input :deep(.el-input__wrapper) {
  background: #222228 !important;
  border-color: #2a2a2e !important;
}
[data-theme='dark'] .grade-input :deep(.el-input__wrapper:hover) {
  border-color: #3a3a3e !important;
}
[data-theme='dark'] .grade-input :deep(.el-input__wrapper.is-focus) {
  border-color: #c1292e !important;
  box-shadow: 0 0 0 3px rgba(193, 41, 46, 0.1) !important;
}
[data-theme='dark'] .grade-input :deep(input) { color: var(--color-text-primary) !important; }
[data-theme='dark'] .grade-input :deep(.el-input__prefix) { color: #666; }
[data-theme='dark'] .grade-hint { color: #444; }
[data-theme='dark'] .graph-paper-bg {
  background-image:
    linear-gradient(rgba(255,255,255,0.03) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255,255,255,0.03) 1px, transparent 1px);
}

@media (max-width: 768px) {
  .login-grade { flex-direction: column; }
  .grade-side { width: 100%; padding: 36px 24px; border-right: none; border-bottom: 1px solid #ebebeb; }
  [data-theme='dark'] .grade-side { border-bottom-color: #2a2a2e; }
  .grade-main { padding: 40px 24px; }
}
</style>
