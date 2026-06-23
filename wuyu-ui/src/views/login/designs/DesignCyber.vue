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

// Pre-computed particle configs — generated once, never re-randomized
const particles = Array.from({ length: 20 }, () => ({
  left: `${2 + Math.random() * 96}%`,
  animDelay: `${Math.random() * 6}s`,
  animDuration: `${3 + Math.random() * 5}s`,
  size: `${1 + Math.random() * 2.5}px`,
}))
</script>

<template>
  <div class="cyber-root">
    <!-- Particle layer — pre-computed, no Math.random() in template -->
    <div class="particle-layer">
      <span
        v-for="(p, i) in particles"
        :key="i"
        class="particle"
        :style="{
          left: p.left,
          animationDelay: p.animDelay,
          animationDuration: p.animDuration,
          width: p.size,
          height: p.size,
        }"
      />
    </div>

    <!-- Main card -->
    <div class="cyber-card">
      <!-- Scan line -->
      <div class="scan-line" />

      <!-- Header -->
      <div class="card-header">
        <h1 class="glitch-title" :data-text="configStore.systemName">
          {{ configStore.systemName }}
        </h1>
        <p class="header-sub">CYBER AUTHENTICATION PROTOCOL</p>
      </div>

      <!-- Form -->
      <el-form
        ref="formRef"
        :model="formModel"
        :rules="rules"
        size="large"
        @keyup.enter="handleSubmit"
      >
        <el-form-item prop="username">
          <el-input
            v-model="username"
            placeholder="用户名"
            :prefix-icon="UserFilled"
            class="cyber-input"
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="password"
            type="password"
            show-password
            placeholder="密码"
            :prefix-icon="Lock"
            class="cyber-input"
          />
        </el-form-item>

        <button
          type="button"
          class="cyber-btn"
          :class="{ loading }"
          @click="handleSubmit"
        >
          <span class="btn-beam" />
          <span class="btn-label">
            {{ loading ? 'AUTHENTICATING...' : 'AUTHORIZE ACCESS' }}
          </span>
        </button>
      </el-form>

      <!-- Hint -->
      <p class="card-hint">admin / admin123</p>

      <!-- Status bar -->
      <div class="status-bar">
        <span class="status-seg">
          <span class="status-dot" /> BPS 3.2k
        </span>
        <span class="status-seg dim">TLS-AES256</span>
        <span class="status-seg">
          <span class="status-dot" /> NODE:ACTIVE
        </span>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* ===================================================================
   ROOT — 深色背景 + 青色网格
   =================================================================== */
.cyber-root {
  width: 100%;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #060b0f;
  background-image:
    linear-gradient(rgba(0, 184, 212, 0.025) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 184, 212, 0.025) 1px, transparent 1px);
  background-size: 60px 60px;
  position: relative;
  overflow: hidden;
}

/* ===================================================================
   PARTICLE LAYER — 20 个上升光粒 (GPU 友好)
   =================================================================== */
.particle-layer {
  position: absolute;
  inset: 0;
  pointer-events: none;
  z-index: 0;
}

.particle {
  position: absolute;
  bottom: -10px;
  border-radius: 50%;
  background: #00b8d4;
  box-shadow: 0 0 6px rgba(0, 184, 212, 0.5);
  opacity: 0;
  animation: particle-rise linear infinite;
}

@keyframes particle-rise {
  0% {
    transform: translateY(0) scale(1);
    opacity: 0;
  }
  10% {
    opacity: 0.8;
  }
  80% {
    opacity: 0.1;
  }
  100% {
    transform: translateY(-110vh) scale(0.3);
    opacity: 0;
  }
}

/* ===================================================================
   CARD — 面板
   =================================================================== */
.cyber-card {
  position: relative;
  z-index: 10;
  width: 440px;
  background: rgba(6, 11, 15, 0.92);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(0, 184, 212, 0.12);
  border-radius: 6px;
  box-shadow:
    0 0 80px rgba(0, 184, 212, 0.04),
    0 24px 64px rgba(0, 0, 0, 0.6),
    inset 0 1px 0 rgba(0, 184, 212, 0.03);
  padding: 48px 44px 40px;
  overflow: hidden;
}

/* ===================================================================
   SCAN LINE — 扫描线
   =================================================================== */
.scan-line {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(
    90deg,
    transparent,
    rgba(0, 184, 212, 0.25),
    transparent
  );
  animation: scan-down 4s linear infinite;
  pointer-events: none;
  z-index: 20;
}

@keyframes scan-down {
  0% {
    transform: translateY(-100%);
  }
  100% {
    transform: translateY(600px);
  }
}

/* ===================================================================
   HEADER — 故障风格标题
   =================================================================== */
.card-header {
  text-align: center;
  margin-bottom: 36px;
}

.glitch-title {
  font-family: var(--font-family-base, 'SF Mono', 'JetBrains Mono', 'Consolas', monospace);
  font-size: 28px;
  font-weight: 900;
  letter-spacing: 0.08em;
  color: #00b8d4;
  text-shadow:
    0 0 30px rgba(0, 184, 212, 0.4),
    0 0 60px rgba(0, 184, 212, 0.15);
  position: relative;
  margin: 0 0 10px;
  line-height: 1.2;
}

.glitch-title::before,
.glitch-title::after {
  content: attr(data-text);
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  color: #00b8d4;
  pointer-events: none;
}

.glitch-title::before {
  animation: glitch-skew 3s infinite linear alternate-reverse;
  clip-path: inset(0 0 60% 0);
}

.glitch-title::after {
  animation: glitch-skew 2.7s 0.3s infinite linear alternate-reverse;
  clip-path: inset(40% 0 0 0);
}

@keyframes glitch-skew {
  0%,
  90%,
  100% {
    transform: none;
    opacity: 0;
  }
  92% {
    transform: translate(-2px, 1px) skew(0.5deg);
    opacity: 0.4;
  }
  94% {
    transform: translate(2px, -1px) skew(-0.5deg);
    opacity: 0.3;
  }
  96% {
    transform: none;
    opacity: 0;
  }
}

.header-sub {
  font-family: var(--font-family-base, 'SF Mono', 'JetBrains Mono', 'Consolas', monospace);
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 0.3em;
  color: rgba(0, 184, 212, 0.25);
  margin: 0;
}

/* ===================================================================
   FORM INPUTS — 输入框 (青色主题)
   =================================================================== */
.cyber-input :deep(.el-input__wrapper) {
  background: rgba(0, 184, 212, 0.02) !important;
  border: 1px solid rgba(0, 184, 212, 0.1) !important;
  box-shadow: none !important;
  border-radius: 4px !important;
  transition: all 0.35s;
}

.cyber-input :deep(.el-input__wrapper:hover) {
  border-color: rgba(0, 184, 212, 0.2) !important;
}

.cyber-input :deep(.el-input__wrapper.is-focus) {
  border-color: rgba(0, 184, 212, 0.4) !important;
  box-shadow:
    0 0 20px rgba(0, 184, 212, 0.06),
    inset 0 0 20px rgba(0, 184, 212, 0.02) !important;
}

.cyber-input :deep(input) {
  color: #c8e6f0 !important;
  font-family: 'PingFang SC', 'Microsoft YaHei', 'Helvetica Neue', sans-serif !important;
  font-size: 14px !important;
}

.cyber-input :deep(.el-input__prefix) {
  color: rgba(0, 184, 212, 0.25);
}

.cyber-input :deep(.el-input__suffix) {
  color: rgba(0, 184, 212, 0.15);
}

/* ===================================================================
   BUTTON — 授权按钮
   =================================================================== */
.cyber-btn {
  width: 100%;
  height: 52px;
  position: relative;
  margin-top: 12px;
  border: 1px solid rgba(0, 184, 212, 0.25);
  border-radius: 4px;
  background: transparent;
  cursor: pointer;
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.btn-beam {
  position: absolute;
  top: 0;
  left: -60%;
  width: 40%;
  height: 100%;
  background: linear-gradient(
    90deg,
    transparent,
    rgba(0, 184, 212, 0.04),
    rgba(0, 184, 212, 0.1),
    rgba(0, 184, 212, 0.04),
    transparent
  );
  animation: beam-sweep 4.5s cubic-bezier(0.4, 0, 0.2, 1) infinite;
  pointer-events: none;
}

@keyframes beam-sweep {
  0% {
    left: -60%;
  }
  100% {
    left: 160%;
  }
}

.btn-label {
  position: relative;
  z-index: 1;
  font-family: var(--font-family-base, 'SF Mono', 'JetBrains Mono', 'Consolas', monospace);
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 0.15em;
  color: rgba(0, 184, 212, 0.55);
  transition: all 0.35s;
}

.cyber-btn:hover {
  border-color: rgba(0, 184, 212, 0.5);
  background: rgba(0, 184, 212, 0.04);
  box-shadow:
    0 0 40px rgba(0, 184, 212, 0.1),
    0 8px 32px rgba(0, 184, 212, 0.04);
  transform: translateY(-2px);
}

.cyber-btn:hover .btn-label {
  color: rgba(0, 184, 212, 0.95);
}

.cyber-btn:active {
  transform: scale(0.97);
}

.cyber-btn.loading {
  opacity: 0.5;
  pointer-events: none;
}

/* ===================================================================
   HINT — 提示文字
   =================================================================== */
.card-hint {
  text-align: center;
  margin: 22px 0 0;
  font-family: 'PingFang SC', 'Microsoft YaHei', 'Helvetica Neue', sans-serif;
  font-size: 11px;
  letter-spacing: 0.06em;
  color: rgba(0, 184, 212, 0.12);
}

/* ===================================================================
   STATUS BAR — 底部状态栏
   =================================================================== */
.status-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 28px;
  padding-top: 16px;
  border-top: 1px solid rgba(0, 184, 212, 0.06);
  font-family: var(--font-family-base, 'SF Mono', 'JetBrains Mono', 'Consolas', monospace);
  font-size: 10px;
  letter-spacing: 0.12em;
  color: rgba(0, 184, 212, 0.25);
}

.status-seg {
  display: inline-flex;
  align-items: center;
  gap: 5px;
}

.status-dot {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: #00e676;
  box-shadow: 0 0 6px rgba(0, 230, 118, 0.5);
  flex-shrink: 0;
}

.dim {
  opacity: 0.45;
}
</style>
