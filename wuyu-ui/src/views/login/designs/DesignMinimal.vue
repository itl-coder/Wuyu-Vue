<script setup lang="ts">
import { ref, computed } from 'vue'
import { UserFilled, Lock } from '@element-plus/icons-vue'
import { useConfigStore } from '@/stores/modules/config'

const configStore = useConfigStore()

defineProps<{ loading: boolean }>()
const emit = defineEmits<{ login: [data: { username: string; password: string }] }>()

const username = ref('admin')
const password = ref('')
const formModel = computed(() => ({ username: username.value, password: password.value }))
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}
const formRef = ref()
async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  emit('login', { username: username.value, password: password.value })
}
</script>

<template>
  <div class="login-minimal">
    <!-- Bento Grid 布局 -->
    <div class="bento-container">
      <!-- 左侧品牌卡片 -->
      <div class="bento-brand">
        <div class="brand-gradient" />
        <div class="brand-content">
          <div class="brand-badge">v1.0</div>
          <div class="brand-logo">
            <svg viewBox="0 0 60 60" fill="none">
              <rect x="4" y="4" width="52" height="52" rx="16" stroke="currentColor" stroke-width="1.5" />
              <rect x="16" y="16" width="12" height="12" rx="4" fill="currentColor" opacity="0.8" />
              <rect x="32" y="16" width="12" height="12" rx="4" fill="currentColor" opacity="0.5" />
              <rect x="16" y="32" width="12" height="12" rx="4" fill="currentColor" opacity="0.5" />
              <rect x="32" y="32" width="12" height="12" rx="4" fill="currentColor" opacity="0.3" />
            </svg>
          </div>
          <h1>{{ configStore.systemName }}</h1>
          <p class="brand-desc">
            轻量级企业开发基座<br />
            SpringBoot + Vue3 技术栈
          </p>
          <div class="brand-stats">
            <div class="stat">
              <span class="stat-value">JDK 17</span>
              <span class="stat-label">Runtime</span>
            </div>
            <div class="stat-divider" />
            <div class="stat">
              <span class="stat-value">RBAC</span>
              <span class="stat-label">Auth</span>
            </div>
            <div class="stat-divider" />
            <div class="stat">
              <span class="stat-value">MIT</span>
              <span class="stat-label">License</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧表单卡片 -->
      <div class="bento-form">
        <div class="form-header">
          <span class="form-badge">SIGN IN</span>
          <h2>欢迎回来</h2>
          <p>请输入账号密码登录系统</p>
        </div>

        <el-form ref="formRef" :model="formModel" :rules="rules" size="large" @keyup.enter="handleSubmit">
          <el-form-item prop="username">
            <el-input
              v-model="username"
              placeholder="用户名"
              :prefix-icon="UserFilled"
              class="minimal-input"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="password"
              type="password" show-password
              placeholder="密码"
              :prefix-icon="Lock"
              class="minimal-input"
            />
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              :loading="loading"
              class="minimal-btn"
              @click="handleSubmit"
            >
              {{ loading ? '验证中...' : '登 录' }}
            </el-button>
          </el-form-item>
        </el-form>

        <p class="form-hint">
          <span class="hint-key">⌘</span> admin / admin123
        </p>
      </div>

      <!-- 底部装饰卡片 -->
      <div class="bento-accent bento-accent-1">
        <div class="accent-icon">⚡</div>
        <span>JWT + Redis 认证</span>
      </div>
      <div class="bento-accent bento-accent-2">
        <div class="accent-icon">🔐</div>
        <span>RBAC 权限管理</span>
      </div>
      <div class="bento-accent bento-accent-3">
        <div class="accent-icon">🎨</div>
        <span>7 套登录设计</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-minimal {
  width: 100%; min-height: 100vh;
  display: flex; align-items: center; justify-content: center;
  background: #f5f5f0;
  padding: 24px;
}

/* ===== Bento 容器 ===== */
.bento-container {
  display: grid;
  grid-template-columns: 1fr 1fr;
  grid-template-rows: auto auto;
  gap: 16px;
  max-width: 880px;
  width: 100%;
}

/* ===== 左侧品牌卡片 ===== */
.bento-brand {
  grid-row: 1 / 3;
  position: relative;
  background: #1a1a2e;
  border-radius: 28px;
  overflow: hidden;
  display: flex; align-items: center; justify-content: center;
  padding: 56px 40px;
}
.brand-gradient {
  position: absolute; inset: 0;
  background:
    radial-gradient(circle at 30% 20%, rgba(99, 102, 241, 0.2), transparent 50%),
    radial-gradient(circle at 70% 80%, rgba(168, 85, 247, 0.15), transparent 50%);
}
.brand-content {
  position: relative; z-index: 1;
  text-align: center;
}
.brand-badge {
  display: inline-block;
  padding: 4px 14px;
  border-radius: 20px;
  font-size: 11px; font-weight: 600; letter-spacing: 0.1em;
  background: rgba(255, 255, 255, 0.08);
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 24px;
}
.brand-logo {
  width: 72px; height: 72px; margin: 0 auto 20px;
  color: #818cf8;
  filter: drop-shadow(0 0 20px rgba(99, 102, 241, 0.3));
}
.brand-content h1 {
  font-size: 28px; font-weight: 800; letter-spacing: -0.02em;
  color: #e0e7ff;
  margin: 0 0 12px;
}
.brand-desc {
  font-size: 14px; line-height: 1.7;
  color: rgba(224, 231, 255, 0.5);
  margin: 0 0 40px;
}
.brand-stats {
  display: flex; align-items: center; justify-content: center; gap: 0;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  padding: 16px 24px;
}
.stat {
  flex: 1; text-align: center;
}
.stat-value {
  display: block; font-size: 14px; font-weight: 700;
  color: rgba(255, 255, 255, 0.8); margin-bottom: 2px;
}
.stat-label {
  font-size: 11px; color: rgba(255, 255, 255, 0.35); letter-spacing: 0.05em;
}
.stat-divider {
  width: 1px; height: 24px;
  background: rgba(255, 255, 255, 0.08);
}

/* ===== 右侧表单卡片 ===== */
.bento-form {
  background: #ffffff;
  border-radius: 24px;
  padding: 40px 36px;
  box-shadow:
    0 1px 3px rgba(0,0,0,0.04),
    0 8px 24px rgba(0,0,0,0.04);
}
.form-header { margin-bottom: 32px; }
.form-badge {
  display: inline-block;
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 10px; font-weight: 700; letter-spacing: 0.15em;
  background: #eef2ff; color: #6366f1;
  margin-bottom: 16px;
}
.form-header h2 {
  font-size: 24px; font-weight: 700;
  color: #18181b;
  margin: 0 0 4px;
}
.form-header p {
  font-size: 14px; color: #a1a1aa;
}

/* ===== 输入框 ===== */
.minimal-input :deep(.el-input__wrapper) {
  background: #f8f8f5 !important;
  border: 1px solid #e8e8e0 !important;
  box-shadow: none !important;
  border-radius: 14px !important;
  transition: all 0.25s;
}
.minimal-input :deep(.el-input__wrapper:hover) {
  background: #f4f4f0 !important;
  border-color: #d4d4cc !important;
}
.minimal-input :deep(.el-input__wrapper.is-focus) {
  border-color: #6366f1 !important;
  background: #fafaf8 !important;
  box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.08) !important;
}
.minimal-input :deep(input) { color: #18181b !important; }
.minimal-input :deep(.el-input__prefix) { color: #a1a1aa; }

/* ===== 登录按钮 ===== */
.minimal-btn {
  width: 100% !important; height: 50px !important;
  border-radius: 14px !important;
  font-size: 15px !important; font-weight: 600 !important;
  background: #18181b !important;
  border: none !important;
  transition: all 0.25s !important;
}
.minimal-btn:hover {
  background: #27272a !important;
  transform: translateY(-1px);
  box-shadow: 0 8px 24px rgba(0,0,0,0.12);
}
.minimal-btn:active { transform: translateY(0) scale(0.98) !important; }

/* ===== 提示 ===== */
.form-hint {
  text-align: center; margin: 0;
  font-size: 12px; color: #d4d4d8;
  display: flex; align-items: center; justify-content: center; gap: 6px;
}
.hint-key {
  font-size: 11px; color: #d4d4d8;
}

/* ===== 底部 Bento 小卡片 ===== */
.bento-accent {
  display: flex; align-items: center; gap: 10px;
  padding: 20px;
  border-radius: 18px;
  font-size: 13px; font-weight: 500;
  transition: transform 0.2s;
}
.bento-accent:hover { transform: translateY(-2px); }
.bento-accent-1 { background: #f0f0ff; color: #4f46e5; }
.bento-accent-2 { background: #f0faf0; color: #16a34a; }
.bento-accent-3 { background: #fff8f0; color: #ea580c; }
.accent-icon { font-size: 20px; }

/* ===== 暗色模式 ===== */
[data-theme='dark'] .login-minimal { background: #1a1a18; }
[data-theme='dark'] .bento-form {
  background: #252528;
  box-shadow: 0 1px 3px rgba(0,0,0,0.2), 0 8px 24px rgba(0,0,0,0.3);
}
[data-theme='dark'] .form-header h2 { color: var(--color-text-primary); }
[data-theme='dark'] .form-header p { color: var(--color-text-tertiary); }
[data-theme='dark'] .form-badge { background: #2a2a35; color: #818cf8; }
[data-theme='dark'] .minimal-input :deep(.el-input__wrapper) {
  background: #2a2a2e !important;
  border-color: #3a3a3e !important;
}
[data-theme='dark'] .minimal-input :deep(.el-input__wrapper:hover) {
  background: #333338 !important;
  border-color: #4a4a4e !important;
}
[data-theme='dark'] .minimal-input :deep(.el-input__wrapper.is-focus) {
  border-color: #818cf8 !important;
  background: #2e2e32 !important;
  box-shadow: 0 0 0 3px rgba(99, 102, 241, 0.12) !important;
}
[data-theme='dark'] .minimal-input :deep(input) { color: var(--color-text-primary) !important; }
[data-theme='dark'] .minimal-input :deep(.el-input__prefix) { color: #6a6a6e; }
[data-theme='dark'] .minimal-btn { background: #e4e4e7 !important; color: #18181b !important; }
[data-theme='dark'] .minimal-btn:hover { background: #d4d4d8 !important; box-shadow: 0 8px 24px rgba(0,0,0,0.3); }
[data-theme='dark'] .form-hint { color: #5a5a5e; }
[data-theme='dark'] .hint-key { color: #5a5a5e; }
[data-theme='dark'] .bento-accent-1 { background: #1e1e2a; color: #818cf8; }
[data-theme='dark'] .bento-accent-2 { background: #1a2a1a; color: #22c55e; }
[data-theme='dark'] .bento-accent-3 { background: #2a2018; color: #f59e0b; }

/* ===== 响应式 ===== */
@media (max-width: 768px) {
  .bento-container {
    grid-template-columns: 1fr;
    max-width: 420px;
  }
  .bento-brand { grid-row: auto; padding: 44px 32px; }
  .bento-form { padding: 32px 24px; }
}
</style>
