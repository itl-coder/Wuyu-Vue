<script setup lang="ts">
import { ref, computed } from 'vue'
import { UserFilled, Lock, Timer, Notebook } from '@element-plus/icons-vue'
import { useConfigStore } from '@/stores/modules/config'

const configStore = useConfigStore()

defineProps<{ loading: boolean }>()
const emit = defineEmits<{ login: [data: { username: string; password: string }] }>()

const username = ref('admin')
const password = ref('')
const formModel = computed(() => ({ username: username.value, password: password.value }))
const rules = {
  username: [{ required: true, message: '请输入工号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}
const formRef = ref()
async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  emit('login', { username: username.value, password: password.value })
}

const now = new Date()
const semesterLabel = now.getMonth() >= 8 || now.getMonth() <= 1 ? '第一学期' : '第二学期'
const academicYear = now.getMonth() >= 8 ? `${now.getFullYear()}-${now.getFullYear() + 1}` : `${now.getFullYear() - 1}-${now.getFullYear()}`
</script>

<template>
  <div class="login-edu">
    <!-- 背景网格线（课程表风格） -->
    <div class="edu-grid-bg">
      <div v-for="i in 20" :key="'v'+i" class="grid-line-v" :style="{ left: `${i * 5}%` }" />
      <div v-for="i in 12" :key="'h'+i" class="grid-line-h" :style="{ top: `${i * 8.33}%` }" />
    </div>

    <!-- 左侧信息面板 -->
    <div class="edu-info-panel">
      <div class="edu-crest">
        <svg viewBox="0 0 64 64" fill="none">
          <rect x="8" y="8" width="48" height="48" rx="8" stroke="currentColor" stroke-width="1.5" />
          <path d="M22 22L42 22M22 32L42 32M22 42L32 42" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" />
          <circle cx="48" cy="16" r="6" stroke="currentColor" stroke-width="1.5" />
        </svg>
      </div>
      <h2>{{ configStore.systemName }}</h2>
      <p class="edu-dept">教务综合管理平台</p>

      <div class="edu-schedule">
        <div class="schedule-item">
          <el-icon :size="16"><Timer /></el-icon>
          <div>
            <span class="schedule-label">当前学期</span>
            <span class="schedule-value">{{ academicYear }} {{ semesterLabel }}</span>
          </div>
        </div>
        <div class="schedule-item">
          <el-icon :size="16"><Notebook /></el-icon>
          <div>
            <span class="schedule-label">教学周</span>
            <span class="schedule-value">第 {{ Math.ceil((now.getTime() - new Date(now.getFullYear(), now.getMonth() >= 8 ? 8 : 1, 1).getTime()) / (7*86400000)) }} 周</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧登录卡片 -->
    <div class="edu-login-card">
      <div class="edu-card-header">
        <span class="edu-badge">IDENTITY</span>
        <h3>统一身份认证</h3>
        <p>请使用教务系统工号登录</p>
      </div>

      <el-form ref="formRef" :model="formModel" :rules="rules" size="large" @keyup.enter="handleSubmit">
        <el-form-item prop="username">
          <el-input
            v-model="username"
            placeholder="工号"
            :prefix-icon="UserFilled"
            class="edu-input"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="password"
            type="password" show-password
            placeholder="密码"
            :prefix-icon="Lock"
            class="edu-input"
          />
        </el-form-item>

        <div class="edu-options">
          <el-checkbox class="edu-check">保持登录</el-checkbox>
          <a class="edu-link" href="#">忘记密码</a>
        </div>

        <el-button
          type="primary"
          :loading="loading"
          class="edu-btn"
          @click="handleSubmit"
        >
          {{ loading ? '验证中...' : '登 录' }}
        </el-button>
      </el-form>

      <p class="edu-footer">默认管理员: admin / admin123</p>
    </div>
  </div>
</template>

<style scoped>
.login-edu {
  width: 100%; min-height: 100vh;
  display: flex;
  background: #f3f4f6;
  position: relative; overflow: hidden;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', sans-serif;
}

/* ===== 网格线背景（课程表风格） ===== */
.edu-grid-bg {
  position: absolute; inset: 0; pointer-events: none;
}
.grid-line-v {
  position: absolute; top: 0; bottom: 0; width: 1px;
  background: rgba(30, 58, 95, 0.04);
}
.grid-line-h {
  position: absolute; left: 0; right: 0; height: 1px;
  background: rgba(30, 58, 95, 0.04);
}

/* ===== 左侧信息面板 ===== */
.edu-info-panel {
  width: 44%;
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  background: #1e3a5f;
  color: #e8d8a0;
  padding: 60px;
  position: relative; z-index: 1;
  /* 顶部金色细线 */
  border-top: 3px solid #c9a84c;
}
.edu-crest {
  width: 80px; height: 80px; margin-bottom: 24px;
  color: #c9a84c;
  filter: drop-shadow(0 2px 8px rgba(201, 168, 76, 0.2));
}
.edu-info-panel h2 {
  font-size: 28px; font-weight: 700; letter-spacing: 0.04em;
  color: #ffffff;
  margin: 0 0 8px;
}
.edu-dept {
  font-size: 14px; color: rgba(232, 216, 160, 0.7);
  letter-spacing: 0.12em;
  margin: 0 0 48px;
}

.edu-schedule {
  display: flex; flex-direction: column; gap: 16px;
  width: 100%; max-width: 280px;
}
.schedule-item {
  display: flex; align-items: center; gap: 12px;
  padding: 14px 16px;
  background: rgba(255, 255, 255, 0.04);
  border-radius: 10px;
  border-left: 2px solid #c9a84c;
}
.schedule-item .el-icon {
  color: #c9a84c;
  flex-shrink: 0;
}
.schedule-label {
  display: block; font-size: 11px;
  color: rgba(232, 216, 160, 0.5);
  letter-spacing: 0.06em; text-transform: uppercase;
}
.schedule-value {
  display: block; font-size: 14px; font-weight: 600;
  color: rgba(255, 255, 255, 0.85);
  margin-top: 2px;
}

/* ===== 右侧登录卡片 ===== */
.edu-login-card {
  flex: 1;
  display: flex; flex-direction: column; justify-content: center;
  padding: 60px 64px;
  max-width: 500px;
  position: relative; z-index: 1;
}
.edu-card-header {
  margin-bottom: 36px;
}
.edu-badge {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 4px;
  font-size: 10px; font-weight: 700; letter-spacing: 0.15em;
  background: #e8eaf0; color: #5a6c7d;
  margin-bottom: 16px;
}
.edu-card-header h3 {
  font-size: 22px; font-weight: 700;
  color: #1e3a5f;
  margin: 0 0 4px;
}
.edu-card-header p {
  font-size: 14px; color: #8291a5;
  margin: 0;
}

/* ===== 输入框 ===== */
.edu-input :deep(.el-input__wrapper) {
  background: #ffffff !important;
  border: 1px solid #dce1e8 !important;
  box-shadow: none !important;
  border-radius: 8px !important;
  transition: all 0.25s;
}
.edu-input :deep(.el-input__wrapper:hover) {
  border-color: #b0bac8 !important;
}
.edu-input :deep(.el-input__wrapper.is-focus) {
  border-color: #1e3a5f !important;
  box-shadow: 0 0 0 3px rgba(30, 58, 95, 0.06) !important;
}
.edu-input :deep(input) { color: #1e3a5f !important; }
.edu-input :deep(.el-input__prefix) { color: #8291a5; }

/* ===== 选项行 ===== */
.edu-options {
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 28px;
}
.edu-check :deep(.el-checkbox__label) { color: #5a6c7d; font-size: 13px; }
.edu-link {
  font-size: 13px; color: #5a6c7d; text-decoration: none;
  transition: color 0.2s;
}
.edu-link:hover { color: #1e3a5f; }

/* ===== 登录按钮 ===== */
.edu-btn {
  width: 100% !important; height: 48px !important;
  border-radius: 8px !important;
  font-size: 15px !important; font-weight: 600 !important;
  background: #1e3a5f !important;
  border: none !important;
  letter-spacing: 0.08em;
  transition: all 0.25s !important;
}
.edu-btn:hover {
  background: #2c5282 !important;
  transform: translateY(-1px);
  box-shadow: 0 6px 20px rgba(30, 58, 95, 0.25);
}
.edu-btn:active { transform: scale(0.98) !important; }

/* ===== 底部 ===== */
.edu-footer {
  text-align: center; margin: 32px 0 0;
  font-size: 12px; color: #b0bac8;
}

/* ===== 暗色模式 ===== */
[data-theme='dark'] .login-edu { background: #1a1d22; }
[data-theme='dark'] .edu-info-panel { background: #0d1825; }
[data-theme='dark'] .edu-card-header h3 { color: var(--color-text-primary); }
[data-theme='dark'] .edu-card-header p { color: var(--color-text-tertiary); }
[data-theme='dark'] .edu-badge { background: #2a3040; color: #8899aa; }
[data-theme='dark'] .edu-input :deep(.el-input__wrapper) {
  background: var(--color-bg-base) !important;
  border-color: var(--color-border-light) !important;
}
[data-theme='dark'] .edu-input :deep(.el-input__wrapper:hover) {
  border-color: var(--color-border) !important;
}
[data-theme='dark'] .edu-input :deep(.el-input__wrapper.is-focus) {
  border-color: #c9a84c !important;
  box-shadow: 0 0 0 3px rgba(201, 168, 76, 0.08) !important;
}
[data-theme='dark'] .edu-input :deep(input) { color: var(--color-text-primary) !important; }
[data-theme='dark'] .edu-input :deep(.el-input__prefix) { color: var(--color-text-tertiary); }
[data-theme='dark'] .edu-check :deep(.el-checkbox__label) { color: var(--color-text-secondary); }
[data-theme='dark'] .edu-link { color: var(--color-text-secondary); }
[data-theme='dark'] .edu-link:hover { color: #c9a84c; }
[data-theme='dark'] .edu-btn { background: #c9a84c !important; color: #0d1825 !important; }
[data-theme='dark'] .edu-btn:hover { background: #d4b86c !important; }
[data-theme='dark'] .edu-footer { color: var(--color-text-tertiary); }
[data-theme='dark'] .grid-line-v, [data-theme='dark'] .grid-line-h { background: rgba(200,200,210,0.04); }

@media (max-width: 768px) {
  .login-edu { flex-direction: column; }
  .edu-info-panel { width: 100%; padding: 40px 24px; }
  .edu-login-card { padding: 40px 24px; max-width: none; }
}
</style>
