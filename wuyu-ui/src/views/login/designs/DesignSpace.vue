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
  <div class="login-space">
    <!-- 星空层 -->
    <div class="stars-layer">
      <div v-for="i in 120" :key="i" class="star" :style="{
        left: `${Math.random() * 100}%`,
        top: `${Math.random() * 100}%`,
        width: `${1 + Math.random() * 3}px`,
        height: `${1 + Math.random() * 3}px`,
        animationDelay: `${Math.random() * 5}s`,
        animationDuration: `${2 + Math.random() * 4}s`,
      }" />
    </div>

    <!-- 行星装饰 -->
    <div class="planet planet-1" />
    <div class="planet planet-2" />
    <div class="orbit-ring" />

    <!-- 主卡片 -->
    <div class="space-card">
      <!-- 卡片顶部的光晕环 -->
      <div class="card-glow-ring">
        <svg viewBox="0 0 200 60" fill="none">
          <ellipse cx="100" cy="30" rx="90" ry="8"
            stroke="url(#glowGrad)" stroke-width="0.5" opacity="0.5" />
          <defs>
            <linearGradient id="glowGrad" x1="0%" y1="0%" x2="100%" y2="0%">
              <stop offset="0%" stop-color="transparent" />
              <stop offset="20%" stop-color="rgba(168, 85, 247, 0.4)" />
              <stop offset="50%" stop-color="rgba(139, 92, 246, 0.6)" />
              <stop offset="80%" stop-color="rgba(168, 85, 247, 0.4)" />
              <stop offset="100%" stop-color="transparent" />
            </linearGradient>
          </defs>
        </svg>
      </div>

      <div class="card-inner">
        <!-- 头部 -->
        <div class="space-header">
          <div class="logo-orbit">
            <div class="orbit-core">
              <svg viewBox="0 0 32 32" fill="none">
                <circle cx="16" cy="16" r="14" stroke="currentColor" stroke-width="1" opacity="0.3" />
                <circle cx="16" cy="16" r="2" fill="currentColor" />
                <ellipse cx="16" cy="16" rx="10" ry="3" stroke="currentColor" stroke-width="0.5"
                  transform="rotate(-30 16 16)" opacity="0.4" />
              </svg>
            </div>
            <div class="orbit-electron e1" />
            <div class="orbit-electron e2" />
          </div>
          <h1>{{ configStore.systemName }}</h1>
          <p class="space-sub">COSMOS · BEYOND</p>
        </div>

        <el-form ref="formRef" :model="formModel" :rules="rules" size="large" @keyup.enter="handleSubmit">
          <el-form-item prop="username">
            <el-input
              v-model="username"
              placeholder="用户名 / Username"
              :prefix-icon="UserFilled"
              class="space-input"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="password"
              type="password" show-password
              placeholder="密码 / Password"
              :prefix-icon="Lock"
              class="space-input"
            />
          </el-form-item>

          <div class="options-row">
            <el-checkbox class="space-check">记住登录</el-checkbox>
          </div>

          <button type="button" class="space-btn" :class="{ loading }" @click="handleSubmit">
            <span class="btn-ring" />
            <span class="btn-core">{{ loading ? '验证中...' : '启 动' }}</span>
          </button>
        </el-form>

        <p class="credential">admin / admin123</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-space {
  width: 100%; min-height: 100vh;
  display: flex; align-items: center; justify-content: center;
  background: radial-gradient(ellipse at center, #0f0c29 0%, #0a0a1a 40%, #020010 100%);
  position: relative; overflow: hidden;
}

/* ===== 星空 ===== */
.stars-layer {
  position: absolute; inset: 0;
}
.star {
  position: absolute;
  border-radius: 50%;
  background: white;
  animation: twinkle ease-in-out infinite alternate;
}
@keyframes twinkle {
  0% { opacity: 0.2; transform: scale(1); }
  100% { opacity: 1; transform: scale(1.5); }
}

/* ===== 行星装饰 ===== */
.planet {
  position: absolute; border-radius: 50%; pointer-events: none;
}
.planet-1 {
  width: 300px; height: 300px;
  top: -120px; right: -100px;
  background: radial-gradient(circle at 40% 40%, rgba(168, 85, 247, 0.15), rgba(88, 28, 135, 0.08), transparent 70%);
  filter: blur(40px);
  animation: planetFloat 10s ease-in-out infinite;
}
.planet-2 {
  width: 200px; height: 200px;
  bottom: -60px; left: -60px;
  background: radial-gradient(circle at 60% 60%, rgba(59, 130, 246, 0.12), rgba(30, 58, 138, 0.05), transparent 70%);
  filter: blur(30px);
  animation: planetFloat 8s ease-in-out infinite reverse;
}
@keyframes planetFloat {
  0%, 100% { transform: translate(0, 0); }
  50% { transform: translate(20px, -20px); }
}

/* ===== 卡片 ===== */
.space-card {
  position: relative; z-index: 1;
  width: 420px;
  background: rgba(15, 12, 41, 0.7);
  backdrop-filter: blur(30px);
  border: 1px solid rgba(139, 92, 246, 0.15);
  border-radius: 28px;
  box-shadow:
    0 24px 80px rgba(0, 0, 0, 0.5),
    0 0 60px rgba(139, 92, 246, 0.08),
    inset 0 1px 0 rgba(255, 255, 255, 0.03);
}
.card-glow-ring {
  position: absolute; top: -30px; left: 50%; transform: translateX(-50%);
  width: 200px; height: 60px; pointer-events: none;
}
.card-inner {
  padding: 48px 40px 44px;
}

/* ===== 头部 ===== */
.space-header {
  text-align: center; margin-bottom: 36px;
}
.logo-orbit {
  width: 72px; height: 72px; margin: 0 auto 16px;
  position: relative;
  display: flex; align-items: center; justify-content: center;
}
.orbit-core {
  width: 48px; height: 48px;
  color: #a78bfa;
  filter: drop-shadow(0 0 12px rgba(139, 92, 246, 0.5));
  z-index: 1;
}
.orbit-electron {
  position: absolute; border-radius: 50%;
  background: #a78bfa;
  box-shadow: 0 0 8px rgba(139, 92, 246, 0.6);
}
.e1 { width: 8px; height: 8px; animation: orbit1 3s linear infinite; }
.e2 { width: 5px; height: 5px; animation: orbit2 4s linear infinite; }
@keyframes orbit1 {
  0% { transform: rotate(0deg) translateX(28px) rotate(0deg); }
  100% { transform: rotate(360deg) translateX(28px) rotate(-360deg); }
}
@keyframes orbit2 {
  0% { transform: rotate(120deg) translateX(34px) rotate(-120deg); }
  100% { transform: rotate(480deg) translateX(34px) rotate(-480deg); }
}
.space-header h1 {
  font-size: 26px; font-weight: 700;
  background: linear-gradient(135deg, #e9d5ff, #c4b5fd, #a78bfa);
  -webkit-background-clip: text; -webkit-text-fill-color: transparent;
  margin: 0 0 4px;
}
.space-sub {
  font-size: 10px; letter-spacing: 0.5em; font-weight: 600;
  color: rgba(167, 139, 250, 0.4);
  margin: 0;
}

/* ===== 输入框 ===== */
.space-input :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.03) !important;
  border: 1px solid rgba(139, 92, 246, 0.12) !important;
  box-shadow: none !important;
  border-radius: 16px !important;
  transition: all 0.3s;
}
.space-input :deep(.el-input__wrapper:hover) {
  border-color: rgba(139, 92, 246, 0.25) !important;
  background: rgba(255, 255, 255, 0.05) !important;
}
.space-input :deep(.el-input__wrapper.is-focus) {
  border-color: rgba(139, 92, 246, 0.5) !important;
  box-shadow: 0 0 20px rgba(139, 92, 246, 0.1) !important;
}
.space-input :deep(input) { color: #e9d5ff !important; }
.space-input :deep(.el-input__prefix) { color: rgba(167, 139, 250, 0.4); }

/* ===== 复选框 ===== */
.options-row {
  display: flex; justify-content: flex-start;
  margin-bottom: 28px;
}
.space-check :deep(.el-checkbox__label) { color: rgba(255, 255, 255, 0.4); font-size: 13px; }

/* ===== 提交按钮 ===== */
.space-btn {
  width: 100%; height: 52px;
  position: relative;
  border: 1px solid rgba(139, 92, 246, 0.25);
  border-radius: 16px;
  background: transparent;
  cursor: pointer;
  display: flex; align-items: center; justify-content: center;
  transition: all 0.4s;
  overflow: hidden;
}
.btn-ring {
  position: absolute; inset: 0;
  border-radius: 16px;
  background: linear-gradient(135deg, rgba(139, 92, 246, 0.15), rgba(168, 85, 247, 0.08));
  transition: all 0.4s;
}
.btn-core {
  position: relative; z-index: 1;
  color: #c4b5fd; font-size: 16px; font-weight: 600; letter-spacing: 0.3em;
  transition: all 0.3s;
}
.space-btn:hover {
  border-color: rgba(139, 92, 246, 0.5);
  transform: translateY(-2px);
  box-shadow: 0 8px 40px rgba(139, 92, 246, 0.2);
}
.space-btn:hover .btn-ring { background: linear-gradient(135deg, rgba(139, 92, 246, 0.25), rgba(168, 85, 247, 0.15)); }
.space-btn:hover .btn-core { color: #e9d5ff; }
.space-btn:active { transform: scale(0.98); }
.space-btn.loading { opacity: 0.6; pointer-events: none; }

/* ===== 提示 ===== */
.credential {
  text-align: center; margin: 24px 0 0;
  font-size: 12px; color: rgba(255, 255, 255, 0.15);
  letter-spacing: 0.1em;
}
</style>
