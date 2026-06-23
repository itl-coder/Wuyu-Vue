<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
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

// Canvas 霓虹雨滴
const canvasRef = ref<HTMLCanvasElement>()
let animId = 0
onMounted(() => {
  const canvas = canvasRef.value
  if (!canvas) return
  const ctx = canvas.getContext('2d')!
  const w = (canvas.width = canvas.offsetWidth)
  const h = (canvas.height = canvas.offsetHeight)

  const drops: { x: number; y: number; len: number; speed: number; hue: number; alpha: number }[] = []
  const hues = [320, 195, 280, 45, 160] // pink, cyan, purple, amber, teal
  for (let i = 0; i < 60; i++) {
    drops.push({
      x: Math.random() * w,
      y: Math.random() * h,
      len: 60 + Math.random() * 160,
      speed: 1 + Math.random() * 3,
      hue: hues[Math.floor(Math.random() * hues.length)],
      alpha: 0.15 + Math.random() * 0.25,
    })
  }

  function draw() {
    ctx.clearRect(0, 0, w, h)
    for (const d of drops) {
      const grad = ctx.createLinearGradient(d.x, d.y, d.x, d.y + d.len)
      grad.addColorStop(0, `hsla(${d.hue}, 100%, 65%, ${d.alpha})`)
      grad.addColorStop(1, `hsla(${d.hue}, 100%, 65%, 0)`)
      ctx.strokeStyle = grad
      ctx.lineWidth = 1.5
      ctx.beginPath()
      ctx.moveTo(d.x, d.y)
      ctx.lineTo(d.x, d.y + d.len)
      ctx.stroke()
      d.y += d.speed
      if (d.y > h + d.len) { d.y = -d.len; d.x = Math.random() * w }
    }
    animId = requestAnimationFrame(draw)
  }
  draw()
})
onUnmounted(() => cancelAnimationFrame(animId))
</script>

<template>
  <div class="login-neon">
    <canvas ref="canvasRef" class="neon-rain" />

    <!-- 主卡片 -->
    <div class="neon-card">
      <!-- 多色边框发光 -->
      <div class="neon-border border-top" />
      <div class="neon-border border-right" />
      <div class="neon-border border-bottom" />
      <div class="neon-border border-left" />

      <div class="neon-inner">
        <div class="neon-header">
          <div class="neon-sign">
            <span class="sign-char" v-for="(ch, i) in configStore.systemName.split('')" :key="i"
              :style="{ animationDelay: `${i * 0.06}s`, color: i % 2 === 0 ? '#ff2d95' : '#00e5ff' }">
              {{ ch }}
            </span>
          </div>
          <div class="sign-sub">
            <span class="sub-glow sub-pink">◆</span>
            <span class="sub-text">NEON DISTRICT</span>
            <span class="sub-glow sub-cyan">◆</span>
          </div>
        </div>

        <el-form ref="formRef" :model="formModel" :rules="rules" size="large" @keyup.enter="handleSubmit">
          <el-form-item prop="username">
            <el-input v-model="username" placeholder="用户名" :prefix-icon="UserFilled" class="neon-input" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="password" type="password" show-password placeholder="密码" :prefix-icon="Lock" class="neon-input" />
          </el-form-item>

          <button type="button" class="neon-btn" :class="{ loading }" @click="handleSubmit">
            <span class="btn-bg" />
            <span class="btn-label">{{ loading ? '验证中...' : '进 入 系 统' }}</span>
            <span class="btn-edge top-edge" />
            <span class="btn-edge bottom-edge" />
          </button>
        </el-form>

        <p class="neon-hint">admin / admin123</p>
      </div>
    </div>

    <!-- 底部灯牌 -->
    <div class="neon-footer">
      <span class="footer-pipe" />
      <span class="footer-text">V1.0</span>
      <span class="footer-dot" />
      <span class="footer-text">RBAC</span>
      <span class="footer-dot" />
      <span class="footer-text blink-text">SYS_OK</span>
    </div>
  </div>
</template>

<style scoped>
.login-neon {
  width: 100%; min-height: 100vh;
  display: flex; align-items: center; justify-content: center;
  background: #0a0a0f;
  position: relative; overflow: hidden;
  font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Hiragino Sans GB', sans-serif;
}

/* ===== Canvas 霓虹雨滴 ===== */
.neon-rain {
  position: absolute; inset: 0; width: 100%; height: 100%; pointer-events: none;
}

/* ===== 卡片 ===== */
.neon-card {
  position: relative; z-index: 1;
  width: 440px;
  background: rgba(12, 12, 20, 0.92);
  border-radius: 4px;
  border: 1px solid rgba(255, 255, 255, 0.06);
  box-shadow:
    0 0 60px rgba(255, 45, 149, 0.08),
    0 0 120px rgba(0, 229, 255, 0.05),
    0 32px 80px rgba(0, 0, 0, 0.6);
  overflow: hidden;
}
.neon-border {
  position: absolute; pointer-events: none; z-index: 2;
}
.border-top {
  top: 0; left: 0; right: 0; height: 1px;
  background: linear-gradient(90deg, transparent, #ff2d95 15%, #00e5ff 50%, #b44dff 85%, transparent);
}
.border-right {
  top: 0; bottom: 0; right: 0; width: 1px;
  background: linear-gradient(180deg, transparent, #00e5ff 20%, #ff2d95 60%, transparent);
}
.border-bottom {
  bottom: 0; left: 0; right: 0; height: 1px;
  background: linear-gradient(90deg, transparent, #b44dff 10%, #ff2d95 50%, #00e5ff 90%, transparent);
}
.border-left {
  top: 0; bottom: 0; left: 0; width: 1px;
  background: linear-gradient(180deg, transparent, #ff2d95 25%, #00e5ff 70%, transparent);
}

.neon-inner {
  padding: 52px 44px 44px; position: relative; z-index: 1;
}

/* ===== 头部霓虹字 ===== */
.neon-header {
  text-align: center; margin-bottom: 40px;
}
.neon-sign {
  display: flex; justify-content: center; gap: 4px;
  margin-bottom: 10px;
}
.sign-char {
  font-size: 32px; font-weight: 900;
  text-shadow: 0 0 20px currentColor, 0 0 60px currentColor;
  animation: charFlicker 3s ease-in-out infinite;
}
@keyframes charFlicker {
  0%, 100% { opacity: 1; }
  92% { opacity: 1; }
  93% { opacity: 0.6; }
  94% { opacity: 1; }
  96% { opacity: 0.7; }
  97% { opacity: 1; }
}
.sign-sub {
  display: flex; align-items: center; justify-content: center; gap: 10px;
}
.sub-glow { font-size: 10px; }
.sub-pink { color: #ff2d95; text-shadow: 0 0 10px #ff2d95; }
.sub-cyan { color: #00e5ff; text-shadow: 0 0 10px #00e5ff; }
.sub-text {
  font-size: 11px; font-weight: 700; letter-spacing: 0.5em;
  color: rgba(255, 255, 255, 0.4);
}

/* ===== 输入框 ===== */
.neon-input :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.03) !important;
  border: 1px solid rgba(255, 255, 255, 0.08) !important;
  box-shadow: none !important;
  border-radius: 2px !important;
  transition: all 0.3s;
}
.neon-input :deep(.el-input__wrapper:hover) {
  border-color: rgba(255, 255, 255, 0.15) !important;
}
.neon-input :deep(.el-input__wrapper.is-focus) {
  border-color: #ff2d95 !important;
  box-shadow: 0 0 14px rgba(255, 45, 149, 0.15), inset 0 0 14px rgba(255, 45, 149, 0.03) !important;
}
.neon-input :deep(input) { color: #e8e8f0 !important; font-size: 15px !important; }
.neon-input :deep(.el-input__prefix) { color: rgba(255, 255, 255, 0.25); }

/* ===== 按钮 ===== */
.neon-btn {
  width: 100%; height: 52px; position: relative;
  border: 1px solid rgba(255, 45, 149, 0.4);
  border-radius: 2px;
  background: transparent;
  cursor: pointer; overflow: hidden;
  transition: all 0.35s;
}
.btn-bg {
  position: absolute; inset: 0;
  background: linear-gradient(135deg, rgba(255, 45, 149, 0.08), rgba(0, 229, 255, 0.04));
  transition: all 0.35s;
}
.btn-label {
  position: relative; z-index: 1;
  font-size: 15px; font-weight: 700; letter-spacing: 0.35em;
  color: #e0d0e8;
  transition: all 0.3s;
}
.btn-edge {
  position: absolute; left: 0; right: 0; height: 1px;
  transition: all 0.35s;
}
.top-edge { top: 0; background: linear-gradient(90deg, transparent, rgba(255,45,149,0.6), transparent); }
.bottom-edge { bottom: 0; background: linear-gradient(90deg, transparent, rgba(0,229,255,0.6), transparent); }
.neon-btn:hover {
  border-color: rgba(255, 45, 149, 0.8);
  box-shadow:
    0 0 30px rgba(255, 45, 149, 0.2),
    0 0 60px rgba(0, 229, 255, 0.1),
    inset 0 0 40px rgba(255, 45, 149, 0.05);
  transform: translateY(-1px);
}
.neon-btn:hover .btn-bg { background: linear-gradient(135deg, rgba(255, 45, 149, 0.14), rgba(0, 229, 255, 0.08)); }
.neon-btn:hover .btn-label { color: #ffffff; text-shadow: 0 0 20px rgba(255, 45, 149, 0.5); }
.neon-btn:active { transform: scale(0.98); }
.neon-btn.loading { opacity: 0.6; pointer-events: none; }

/* ===== 底部 ===== */
.neon-hint {
  text-align: center; margin: 24px 0 0;
  font-size: 12px; color: rgba(255, 255, 255, 0.15);
  letter-spacing: 0.05em;
}

.neon-footer {
  position: absolute; bottom: 36px; left: 50%; transform: translateX(-50%);
  display: flex; align-items: center; gap: 14px; z-index: 1;
  font-size: 11px; letter-spacing: 0.2em; color: rgba(255, 255, 255, 0.15);
}
.footer-dot { width: 3px; height: 3px; border-radius: 50%; background: rgba(255, 45, 149, 0.4); }
.footer-pipe { width: 20px; height: 1px; background: rgba(0, 229, 255, 0.3); }
.blink-text { animation: textBlink 3s step-end infinite; }
@keyframes textBlink {
  0%, 100% { opacity: 0.15; }
  50% { opacity: 0.5; }
}
</style>
