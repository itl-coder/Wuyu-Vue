<script setup lang="ts">
import { ref, computed } from 'vue'
import { UserFilled, Lock, Apple } from '@element-plus/icons-vue'
import { useConfigStore } from '@/stores/modules/config'

const configStore = useConfigStore()

defineProps<{ loading: boolean }>()
const emit = defineEmits<{ login: [data: { username: string; password: string }] }>()

const username = ref('admin')
const password = ref('')
const formModel = computed(() => ({ username: username.value, password: password.value }))
const rules = {
  username: [{ required: true, message: '请输入商户账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}
const formRef = ref()
async function handleSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  emit('login', { username: username.value, password: password.value })
}

const fruits = [
  { emoji: '🍊', color: '#f4842c', x: '8%', y: '22%', size: 42, delay: '0s' },
  { emoji: '🍋', color: '#f5c842', x: '18%', y: '72%', size: 36, delay: '0.8s' },
  { emoji: '🍇', color: '#8b5cf6', x: '80%', y: '18%', size: 44, delay: '1.4s' },
  { emoji: '🍓', color: '#ef4444', x: '90%', y: '68%', size: 38, delay: '0.4s' },
  { emoji: '🥝', color: '#65a30d', x: '42%', y: '85%', size: 40, delay: '1.0s' },
  { emoji: '🍑', color: '#f7a8b8', x: '68%', y: '38%', size: 46, delay: '0.6s' },
]
</script>

<template>
  <div class="login-fruit">
    <!-- 浮动水果 -->
    <div
      v-for="f in fruits" :key="f.emoji"
      class="fruit-float"
      :style="{
        left: f.x, top: f.y,
        fontSize: `${f.size}px`,
        animationDelay: f.delay,
      }"
    >
      {{ f.emoji }}
    </div>

    <!-- 中央卡片 -->
    <div class="fruit-card">
      <div class="fruit-brand-block">
        <div class="fruit-logo">
          <el-icon :size="36"><Apple /></el-icon>
        </div>
        <h1>{{ configStore.systemName }}</h1>
        <div class="fruit-tags">
          <span>果园直采</span>
          <span>当日鲜达</span>
          <span>品质保证</span>
        </div>
      </div>

      <div class="fruit-form-block">
        <div class="form-label">商家管理后台</div>

        <el-form ref="formRef" :model="formModel" :rules="rules" size="large" @keyup.enter="handleSubmit">
          <el-form-item prop="username">
            <el-input v-model="username" placeholder="商户账号" :prefix-icon="UserFilled" class="fruit-input" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="password" type="password" show-password placeholder="登录密码" :prefix-icon="Lock" class="fruit-input" />
          </el-form-item>

          <button type="button" class="fruit-btn" :class="{ loading }" @click="handleSubmit">
            <span class="btn-label">{{ loading ? '验证中...' : '进入后台' }}</span>
            <span class="btn-shine" />
          </button>
        </el-form>

        <p class="fruit-hint">admin / admin123</p>
      </div>
    </div>

    <!-- 底部彩条 -->
    <div class="fruit-rainbow">
      <span v-for="c in ['#f4842c','#f5c842','#65a30d','#22c55e','#ef4444','#8b5cf6']" :key="c"
        class="rainbow-stripe" :style="{ background: c }" />
    </div>
  </div>
</template>

<style scoped>
.login-fruit {
  width: 100%; min-height: 100vh;
  display: flex; align-items: center; justify-content: center;
  background: linear-gradient(165deg, #fef9ee 0%, #fff5e6 30%, #fefce8 60%, #f0fdf4 100%);
  position: relative; overflow: hidden;
  font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Hiragino Sans GB', sans-serif;
}

/* ===== 浮动水果 ===== */
.fruit-float {
  position: absolute;
  animation: fruitBounce 5s ease-in-out infinite;
  filter: drop-shadow(0 8px 16px rgba(0,0,0,0.08));
  pointer-events: none;
  user-select: none;
}
@keyframes fruitBounce {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  25% { transform: translateY(-18px) rotate(5deg); }
  50% { transform: translateY(-6px) rotate(-3deg); }
  75% { transform: translateY(-22px) rotate(2deg); }
}

/* ===== 卡片 ===== */
.fruit-card {
  position: relative; z-index: 1;
  width: 420px;
  background: #ffffff;
  border-radius: 32px;
  box-shadow:
    0 2px 8px rgba(0,0,0,0.04),
    0 16px 48px rgba(0,0,0,0.06),
    0 32px 80px rgba(0,0,0,0.04);
  overflow: hidden;
}

/* ===== 品牌区 ===== */
.fruit-brand-block {
  background: linear-gradient(135deg, #f4842c 0%, #f59e0b 25%, #e07b39 50%, #f97316 100%);
  padding: 36px 32px 28px;
  text-align: center;
  position: relative;
}
.fruit-brand-block::after {
  content: '';
  position: absolute; bottom: -20px; left: 0; right: 0; height: 40px;
  background: #ffffff;
  border-radius: 50% 50% 0 0;
}
.fruit-logo {
  width: 72px; height: 72px; border-radius: 24px;
  background: rgba(255,255,255,0.2);
  backdrop-filter: blur(10px);
  display: flex; align-items: center; justify-content: center;
  color: #ffffff;
  margin: 0 auto 14px;
  border: 2px solid rgba(255,255,255,0.3);
}
.fruit-brand-block h1 {
  font-size: 26px; font-weight: 800; color: #ffffff;
  margin: 0 0 14px;
  text-shadow: 0 2px 8px rgba(0,0,0,0.1);
}
.fruit-tags {
  display: flex; justify-content: center; gap: 10px;
}
.fruit-tags span {
  padding: 4px 12px; border-radius: 20px;
  background: rgba(255,255,255,0.2);
  color: rgba(255,255,255,0.9);
  font-size: 12px; font-weight: 600;
  backdrop-filter: blur(4px);
}

/* ===== 表单区 ===== */
.fruit-form-block {
  padding: 32px 36px 36px;
  position: relative; z-index: 1;
}
.form-label {
  text-align: center;
  font-size: 13px; font-weight: 600;
  color: #a8a29e;
  letter-spacing: 0.08em;
  margin-bottom: 24px;
}

/* ===== 输入框 ===== */
.fruit-input :deep(.el-input__wrapper) {
  background: #fafaf7 !important;
  border: 2px solid #f0ece5 !important;
  box-shadow: none !important;
  border-radius: 16px !important;
  transition: all 0.25s;
}
.fruit-input :deep(.el-input__wrapper:hover) { border-color: #e0d8c8 !important; }
.fruit-input :deep(.el-input__wrapper.is-focus) {
  border-color: #f4842c !important;
  box-shadow: 0 0 0 4px rgba(244, 132, 44, 0.08) !important;
}
.fruit-input :deep(input) { color: #44403c !important; font-size: 15px !important; }
.fruit-input :deep(.el-input__prefix) { color: #d6d3d1; }

/* ===== 按钮 ===== */
.fruit-btn {
  width: 100%; height: 52px; border: none; border-radius: 16px;
  background: linear-gradient(135deg, #f4842c, #f97316);
  color: #ffffff; font-size: 16px; font-weight: 700;
  cursor: pointer; position: relative; overflow: hidden;
  transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
  box-shadow: 0 4px 20px rgba(244, 132, 44, 0.3);
}
.btn-label { position: relative; z-index: 1; }
.btn-shine {
  position: absolute; top: 0; left: -100%; width: 60%; height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255,255,255,0.25), transparent);
  transform: skewX(-20deg);
  animation: shine 4s ease-in-out infinite;
}
@keyframes shine {
  0%, 100% { left: -100%; }
  50% { left: 200%; }
}
.fruit-btn:hover {
  transform: translateY(-2px) scale(1.02);
  box-shadow: 0 8px 32px rgba(244, 132, 44, 0.4);
}
.fruit-btn:active { transform: scale(0.97); }
.fruit-btn.loading { opacity: 0.6; pointer-events: none; }

/* ===== 底部 ===== */
.fruit-hint {
  text-align: center; margin: 20px 0 0;
  font-size: 13px; color: #d6d3d1;
}

/* ===== 底部彩条 ===== */
.fruit-rainbow {
  position: absolute; bottom: 0; left: 0; right: 0;
  height: 5px; display: flex;
}
.rainbow-stripe { flex: 1; }

/* ===== 暗色模式 ===== */
[data-theme='dark'] .login-fruit {
  background: linear-gradient(165deg, #1e1a14 0%, #1e1814 30%, #1d1c12 60%, #121a14 100%);
}
[data-theme='dark'] .fruit-card {
  background: #1e1e22;
  box-shadow: 0 2px 8px rgba(0,0,0,0.3), 0 16px 48px rgba(0,0,0,0.4), 0 32px 80px rgba(0,0,0,0.3);
}
[data-theme='dark'] .fruit-brand-block { background: linear-gradient(135deg, #d4741c 0%, #e08e0a 25%, #c06a28 50%, #e06814 100%); }
[data-theme='dark'] .fruit-brand-block::after { background: #1e1e22; }
[data-theme='dark'] .form-label { color: #8a8a80; }
[data-theme='dark'] .fruit-input :deep(.el-input__wrapper) {
  background: #2a2a2e !important;
  border-color: #3a3a38 !important;
}
[data-theme='dark'] .fruit-input :deep(.el-input__wrapper:hover) {
  border-color: #4a4a44 !important;
}
[data-theme='dark'] .fruit-input :deep(.el-input__wrapper.is-focus) {
  border-color: #f4842c !important;
  box-shadow: 0 0 0 4px rgba(244, 132, 44, 0.12) !important;
}
[data-theme='dark'] .fruit-input :deep(input) { color: var(--color-text-primary) !important; }
[data-theme='dark'] .fruit-input :deep(.el-input__prefix) { color: #6a6a68; }
[data-theme='dark'] .fruit-hint { color: #6a6a68; }
</style>
