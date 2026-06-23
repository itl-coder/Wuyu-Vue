<script setup lang="ts">
import { ref, computed } from 'vue'
import { UserFilled, Lock, Loading, Platform } from '@element-plus/icons-vue'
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
  <div class="login-default">
    <!-- 背景装饰 -->
    <div class="bg-decoration">
      <div class="orb orb-1" />
      <div class="orb orb-2" />
      <div class="orb orb-3" />
    </div>

    <!-- 登录卡片 -->
    <div class="login-card">
      <div class="card-header">
        <div class="logo-icon">
          <el-icon :size="28"><Platform /></el-icon>
        </div>
        <h1 class="title">{{ configStore.systemName }}</h1>
        <p class="subtitle">轻量级前后端分离开发基座</p>
      </div>

      <el-form ref="formRef" :model="formModel" :rules="rules" size="large" @keyup.enter="handleSubmit">
        <el-form-item prop="username">
          <el-input v-model="username" placeholder="请输入用户名" :prefix-icon="UserFilled" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="password"
            type="password"
            show-password
            placeholder="请输入密码"
            :prefix-icon="Lock"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" class="submit-btn" @click="handleSubmit">
            {{ loading ? '登录中...' : '登 录' }}
          </el-button>
        </el-form-item>
      </el-form>

      <p class="card-footer">
        <span>默认管理员: admin / admin123</span>
      </p>
    </div>
  </div>
</template>

<style scoped>
.login-default {
  width: 100%;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;
  overflow: hidden;
}

/* 装饰光球 */
.bg-decoration { position: absolute; inset: 0; pointer-events: none; }
.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.3;
  animation: float 6s ease-in-out infinite;
}
.orb-1 { width: 400px; height: 400px; background: #a78bfa; top: -100px; left: -100px; animation-delay: 0s; }
.orb-2 { width: 300px; height: 300px; background: #60a5fa; bottom: -80px; right: -80px; animation-delay: 2s; }
.orb-3 { width: 200px; height: 200px; background: #f472b6; top: 50%; left: 50%; animation-delay: 4s; }
@keyframes float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(30px, -20px) scale(1.1); }
}

/* 卡片 */
.login-card {
  position: relative;
  z-index: 1;
  width: 420px;
  padding: var(--space-10) var(--space-8);
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: var(--radius-2xl);
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
}

.card-header {
  text-align: center;
  margin-bottom: var(--space-8);
}

.logo-icon {
  width: 56px; height: 56px;
  margin: 0 auto var(--space-4);
  display: flex; align-items: center; justify-content: center;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: var(--radius-xl);
  color: white;
}

.title {
  font-size: var(--font-size-2xl);
  font-weight: 700;
  color: var(--color-text-primary);
  margin-bottom: var(--space-1);
}

.subtitle {
  font-size: var(--font-size-sm);
  color: var(--color-text-tertiary);
}

.submit-btn {
  width: 100%;
  height: 44px;
  font-size: var(--font-size-lg);
  border-radius: var(--radius-lg);
}

.card-footer {
  text-align: center;
  font-size: var(--font-size-xs);
  color: var(--color-text-tertiary);
  margin-top: var(--space-6);
}

/* ===== 暗色模式 ===== */
[data-theme='dark'] .login-default {
  background: linear-gradient(135deg, #1a1040 0%, #0d0a20 100%);
}
[data-theme='dark'] .login-card {
  background: rgba(30, 27, 50, 0.92);
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.5);
}
</style>
