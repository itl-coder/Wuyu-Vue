<script setup lang="ts">
import { ref, computed } from 'vue'
import { UserFilled, Lock, PictureFilled } from '@element-plus/icons-vue'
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
  <div class="login-glass">
    <!-- 背景光晕 -->
    <div class="bg-bokeh">
      <div v-for="i in 5" :key="i" class="bokeh-spot" :style="{
        left: `${15 + i * 16}%`, top: `${20 + (i % 3) * 25}%`,
        width: `${120 + i * 40}px`, height: `${120 + i * 40}px`,
        animationDelay: `${i * 1.2}s`,
        background: i % 2 === 0
          ? 'radial-gradient(circle, rgba(168,130,255,0.18), transparent 70%)'
          : 'radial-gradient(circle, rgba(130,180,255,0.15), transparent 70%)',
      }" />
    </div>

    <!-- 浮动玻璃面板 -->
    <div class="glass-stack">
      <!-- 底层阴影 -->
      <div class="glass-card card-back" />

      <!-- 中层装饰 -->
      <div class="glass-card card-mid">
        <div class="mid-lines">
          <span v-for="i in 8" :key="i" class="mid-line" />
        </div>
      </div>

      <!-- 顶层表单 -->
      <div class="glass-card card-front">
        <!-- 顶部虹彩光 -->
        <div class="card-iridescence" />

        <div class="card-content">
          <div class="glass-header">
            <div class="glass-logo">
              <el-icon :size="24"><PictureFilled /></el-icon>
            </div>
            <h1>{{ configStore.systemName }}</h1>
            <p class="glass-tagline">Precision · Clarity · Depth</p>
          </div>

          <el-form ref="formRef" :model="formModel" :rules="rules" size="large" @keyup.enter="handleSubmit">
            <el-form-item prop="username">
              <el-input v-model="username" placeholder="用户名" :prefix-icon="UserFilled" class="glass-input" />
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="password" type="password" show-password placeholder="密码" :prefix-icon="Lock" class="glass-input" />
            </el-form-item>

            <button type="button" class="glass-btn" :class="{ loading }" @click="handleSubmit">
              <span class="btn-surface" />
              <span class="btn-text">{{ loading ? '验证中...' : '登 录' }}</span>
              <span class="btn-edge-light" />
            </button>
          </el-form>

          <p class="glass-footer">admin / admin123</p>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-glass {
  width: 100%; min-height: 100vh;
  display: flex; align-items: center; justify-content: center;
  background: linear-gradient(160deg, #f8f7fc 0%, #f0edf6 20%, #f5f3fa 40%, #edf2f9 60%, #f4f0f8 80%, #faf8fd 100%);
  position: relative; overflow: hidden;
  font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Hiragino Sans GB', sans-serif;
}

/* ===== 背景光晕 ===== */
.bg-bokeh { position: absolute; inset: 0; pointer-events: none; }
.bokeh-spot {
  position: absolute; border-radius: 50%;
  filter: blur(80px);
  animation: bokehFloat 8s ease-in-out infinite;
  opacity: 0.7;
}
@keyframes bokehFloat {
  0%, 100% { transform: translate(0, 0) scale(1); }
  33% { transform: translate(20px, -15px) scale(1.1); }
  66% { transform: translate(-10px, 10px) scale(0.95); }
}

/* ===== 玻璃堆叠 ===== */
.glass-stack {
  position: relative; z-index: 1;
  width: 440px; height: 520px;
}

.glass-card {
  position: absolute; inset: 0;
  border-radius: 28px;
}

/* 底层阴影 */
.card-back {
  background: rgba(255, 255, 255, 0.35);
  border: 1px solid rgba(180, 170, 200, 0.15);
  box-shadow: 0 24px 80px rgba(100, 80, 140, 0.1);
  transform: rotate(-2deg) translateY(4px);
}

/* 中层装饰 */
.card-mid {
  background: rgba(255, 255, 255, 0.4);
  border: 1px solid rgba(200, 190, 220, 0.12);
  box-shadow: 0 16px 48px rgba(100, 80, 140, 0.06);
  transform: rotate(1deg) translateX(-3px);
  display: flex; align-items: flex-end; padding: 28px;
}
.mid-lines {
  display: flex; gap: 8px; width: 100%; opacity: 0.3;
}
.mid-line {
  flex: 1; height: 3px; border-radius: 2px;
  background: linear-gradient(90deg, rgba(140,120,180,0.2), rgba(140,120,180,0.5), rgba(140,120,180,0.2));
}

/* 顶层 */
.card-front {
  background: rgba(255, 255, 255, 0.55);
  backdrop-filter: blur(40px) saturate(1.4);
  -webkit-backdrop-filter: blur(40px) saturate(1.4);
  border: 1px solid rgba(255, 255, 255, 0.5);
  box-shadow:
    0 4px 24px rgba(100, 80, 140, 0.06),
    0 12px 48px rgba(100, 80, 140, 0.08),
    inset 0 1px 0 rgba(255, 255, 255, 0.6);
  overflow: hidden;
}

/* 虹彩条纹 */
.card-iridescence {
  position: absolute; top: 0; left: 0; right: 0; height: 3px;
  background: linear-gradient(90deg,
    transparent 0%, #c4b5fd 15%, #93c5fd 35%, #a5b4fc 55%, #f9a8d4 75%, transparent 100%);
  opacity: 0.6;
}

.card-content {
  padding: 48px 44px 44px; position: relative; z-index: 1;
}

/* ===== 头部 ===== */
.glass-header {
  text-align: center; margin-bottom: 36px;
}
.glass-logo {
  width: 56px; height: 56px; border-radius: 18px;
  background: rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(200, 190, 220, 0.25);
  display: flex; align-items: center; justify-content: center;
  color: #8b7aaa;
  margin: 0 auto 16px;
  box-shadow: 0 4px 16px rgba(120, 100, 160, 0.08);
}
.glass-header h1 {
  font-size: 26px; font-weight: 700;
  color: #3a3050;
  margin: 0 0 6px; letter-spacing: -0.01em;
}
.glass-tagline {
  font-size: 12px; letter-spacing: 0.2em;
  color: #a094b8;
  margin: 0;
}

/* ===== 输入框 ===== */
.glass-input :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.45) !important;
  backdrop-filter: blur(12px);
  border: 1px solid rgba(180, 170, 200, 0.2) !important;
  box-shadow: none !important;
  border-radius: 14px !important;
  transition: all 0.3s;
}
.glass-input :deep(.el-input__wrapper:hover) {
  background: rgba(255, 255, 255, 0.55) !important;
  border-color: rgba(160, 150, 190, 0.35) !important;
}
.glass-input :deep(.el-input__wrapper.is-focus) {
  background: rgba(255, 255, 255, 0.65) !important;
  border-color: rgba(140, 110, 180, 0.4) !important;
  box-shadow: 0 0 0 4px rgba(140, 110, 180, 0.05), 0 0 20px rgba(140, 110, 180, 0.06) !important;
}
.glass-input :deep(input) { color: #3a3050 !important; font-size: 15px !important; }
.glass-input :deep(.el-input__prefix) { color: #b8aec8; }

/* ===== 按钮 ===== */
.glass-btn {
  width: 100%; height: 50px; position: relative;
  border: 1px solid rgba(180, 170, 200, 0.25);
  border-radius: 16px;
  background: transparent;
  cursor: pointer; overflow: hidden;
  transition: all 0.4s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}
.btn-surface {
  position: absolute; inset: 0;
  background: rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(20px);
  transition: all 0.4s;
}
.btn-text {
  position: relative; z-index: 1;
  font-size: 16px; font-weight: 600;
  color: #5a4a72;
  transition: all 0.3s;
}
.btn-edge-light {
  position: absolute; top: 0; left: 10%; right: 10%; height: 1px;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.6), transparent);
  transition: all 0.4s;
}
.glass-btn:hover {
  transform: translateY(-2px);
  border-color: rgba(160, 140, 190, 0.5);
  box-shadow:
    0 8px 32px rgba(120, 100, 160, 0.12),
    0 2px 8px rgba(120, 100, 160, 0.06);
}
.glass-btn:hover .btn-surface {
  background: rgba(255, 255, 255, 0.65);
}
.glass-btn:hover .btn-text {
  color: #3a2560;
}
.glass-btn:hover .btn-edge-light {
  background: linear-gradient(90deg, transparent, rgba(200,180,230,0.8), transparent);
}
.glass-btn:active { transform: scale(0.97); }
.glass-btn.loading { opacity: 0.6; pointer-events: none; }

/* ===== 底部 ===== */
.glass-footer {
  text-align: center; margin: 22px 0 0;
  font-size: 13px; color: rgba(120, 110, 150, 0.35);
}

/* ===== 暗色模式 ===== */
[data-theme='dark'] .login-glass {
  background: linear-gradient(160deg, #1a1525 0%, #1e1828 20%, #1d1a28 40%, #181f2a 60%, #1c1828 80%, #1a1525 100%);
}
[data-theme='dark'] .card-back {
  background: rgba(40, 35, 55, 0.55);
  border-color: rgba(100, 90, 130, 0.18);
}
[data-theme='dark'] .card-mid {
  background: rgba(45, 40, 60, 0.6);
  border-color: rgba(110, 100, 140, 0.15);
}
[data-theme='dark'] .card-front {
  background: rgba(30, 28, 45, 0.65);
  border-color: rgba(120, 110, 160, 0.35);
  box-shadow:
    0 4px 24px rgba(0, 0, 0, 0.3),
    0 12px 48px rgba(0, 0, 0, 0.4),
    inset 0 1px 0 rgba(255, 255, 255, 0.06);
}
[data-theme='dark'] .glass-header h1 { color: #d4cee8; }
[data-theme='dark'] .glass-tagline { color: #8a7ea8; }
[data-theme='dark'] .glass-logo {
  background: rgba(60, 50, 80, 0.6);
  border-color: rgba(120, 110, 160, 0.3);
  color: #b8aed0;
}
[data-theme='dark'] .glass-input :deep(.el-input__wrapper) {
  background: rgba(40, 35, 55, 0.55) !important;
  border-color: rgba(120, 110, 160, 0.25) !important;
}
[data-theme='dark'] .glass-input :deep(.el-input__wrapper:hover) {
  background: rgba(50, 43, 65, 0.6) !important;
  border-color: rgba(140, 125, 175, 0.35) !important;
}
[data-theme='dark'] .glass-input :deep(.el-input__wrapper.is-focus) {
  background: rgba(55, 48, 70, 0.7) !important;
  border-color: rgba(160, 130, 200, 0.45) !important;
  box-shadow: 0 0 0 4px rgba(140, 110, 180, 0.08), 0 0 20px rgba(140, 110, 180, 0.06) !important;
}
[data-theme='dark'] .glass-input :deep(input) { color: #d4cee8 !important; }
[data-theme='dark'] .glass-input :deep(.el-input__prefix) { color: #7a6e98; }
[data-theme='dark'] .btn-surface { background: rgba(50, 43, 65, 0.6); }
[data-theme='dark'] .btn-text { color: #b8aed0; }
[data-theme='dark'] .glass-btn:hover .btn-text { color: #e0d8f0; }
[data-theme='dark'] .glass-btn:hover .btn-surface { background: rgba(60, 50, 80, 0.7); }
[data-theme='dark'] .glass-footer { color: rgba(140, 120, 170, 0.3); }
[data-theme='dark'] .mid-line { background: linear-gradient(90deg, rgba(140,120,180,0.15), rgba(140,120,180,0.4), rgba(140,120,180,0.15)); }
</style>
