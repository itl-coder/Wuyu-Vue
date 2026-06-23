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
  <div class="login-waves">
    <!-- 浮世绘海浪层 -->
    <div class="ukiyo-waves">
      <svg class="ukiyo-wave wv-back" viewBox="0 0 1440 200" preserveAspectRatio="none">
        <path d="M0 120 C120 80,240 40,360 90 C480 140,600 60,720 100 C840 140,960 70,1080 110 C1200 150,1320 90,1440 120 L1440 200 L0 200 Z"
          fill="rgba(30, 58, 95, 0.18)" />
      </svg>
      <svg class="ukiyo-wave wv-mid" viewBox="0 0 1440 220" preserveAspectRatio="none">
        <path d="M0 100 C100 140,200 50,360 90 C520 130,640 60,720 100 C800 140,920 55,1080 95 C1240 135,1340 80,1440 110 L1440 220 L0 220 Z"
          fill="rgba(45, 85, 125, 0.22)" />
        </svg>
        <svg class="ukiyo-wave wv-main" viewBox="0 0 1440 240" preserveAspectRatio="none">
          <path d="M0 130 C80 170,160 90,280 120 C400 150,500 70,620 100 C740 130,860 60,980 110 C1100 160,1200 90,1320 120 C1380 135,1420 110,1440 120 L1440 240 L0 240 Z"
            fill="rgba(56, 103, 153, 0.28)" />
          </svg>
          <svg class="ukiyo-wave wv-foam" viewBox="0 0 1440 120" preserveAspectRatio="none">
            <path d="M0 60 C60 30,120 70,200 45 C280 20,360 65,440 40 C520 15,600 55,680 35 C760 15,840 50,920 30 C1000 10,1080 45,1160 25 C1240 5,1320 40,1400 20 C1420 15,1430 30,1440 40 L1440 120 L0 120 Z"
              fill="rgba(255,255,255,0.45)" />
            </svg>
          </div>

          <!-- 日和圆 -->
          <div class="sun-circle" />

          <!-- 主卡片 -->
          <div class="wave-card">
            <div class="wave-brand">
              <div class="wave-seal">
                <svg viewBox="0 0 48 48" fill="none">
                  <circle cx="24" cy="24" r="20" stroke="currentColor" stroke-width="1.5" />
                  <path d="M18 24 C18 18,30 18,30 24 C30 30,18 30,18 24Z" fill="currentColor" opacity="0.5" />
                  <path d="M24 14 L24 20M24 28 L24 34M14 24 L20 24M28 24 L34 24"
                    stroke="currentColor" stroke-width="1.5" stroke-linecap="round" />
                </svg>
              </div>
              <h1>{{ configStore.systemName }}</h1>
              <p class="wave-verse">— 海 納 百 川 —</p>
            </div>

            <el-form ref="formRef" :model="formModel" :rules="rules" size="large" @keyup.enter="handleSubmit">
              <el-form-item prop="username">
                <el-input v-model="username" placeholder="用户名" :prefix-icon="UserFilled" class="wave-input" />
              </el-form-item>
              <el-form-item prop="password">
                <el-input v-model="password" type="password" show-password placeholder="密码" :prefix-icon="Lock" class="wave-input" />
              </el-form-item>

              <button type="button" class="wave-btn" :class="{ loading }" @click="handleSubmit">
                {{ loading ? '验证中...' : '登 录' }}
              </button>
            </el-form>

            <p class="wave-hint">admin / admin123</p>
          </div>
        </div>
      </template>

      <style scoped>
      .login-waves {
        width: 100%; min-height: 100vh;
        display: flex; align-items: center; justify-content: center;
        background: linear-gradient(180deg, #e8dcc8 0%, #d4c8b0 15%, #c8d8e8 45%, #9ab8d4 75%, #6a8faa 100%);
        position: relative; overflow: hidden;
        font-family: 'Noto Serif SC', 'STSong', 'Songti SC', 'SimSun', serif;
      }

      /* ===== 浮世绘海浪 ===== */
      .ukiyo-waves {
        position: absolute; bottom: 0; left: 0; right: 0; height: 55vh;
        pointer-events: none;
      }
      .ukiyo-wave {
        position: absolute; bottom: 0; width: 200%;
        animation: swell 12s ease-in-out infinite alternate;
      }
      .wv-back { animation-duration: 14s; }
      .wv-mid { animation-duration: 10s; animation-delay: -3s; }
      .wv-main { animation-duration: 8s; animation-delay: -1s; }
      .wv-foam { animation-duration: 6s; }
      @keyframes swell {
        0% { transform: translateX(-5%) translateY(0); }
        100% { transform: translateX(-45%) translateY(-8px); }
      }

      /* ===== 太阳 ===== */
      .sun-circle {
        position: absolute; top: 12%; right: 15%;
        width: 100px; height: 100px; border-radius: 50%;
        background: radial-gradient(circle, rgba(220,180,140,0.5) 0%, rgba(220,160,120,0.2) 40%, transparent 70%);
        pointer-events: none;
      }

      /* ===== 卡片 ===== */
      .wave-card {
        position: relative; z-index: 1;
        width: 400px; padding: 44px 40px 40px;
        background: rgba(255, 252, 245, 0.75);
        backdrop-filter: blur(16px);
        border: 1px solid rgba(180, 160, 140, 0.25);
        border-radius: 8px;
        box-shadow:
          0 8px 32px rgba(50, 60, 80, 0.12),
          0 2px 8px rgba(50, 60, 80, 0.06);
      }

      /* ===== 品牌区 ===== */
      .wave-brand {
        text-align: center; margin-bottom: 32px;
      }
      .wave-seal {
        width: 60px; height: 60px; margin: 0 auto 16px;
        color: #3a5a78;
        filter: drop-shadow(0 2px 4px rgba(30, 58, 95, 0.15));
      }
      .wave-brand h1 {
        font-size: 26px; font-weight: 700; color: #2c4053;
        margin: 0 0 6px; letter-spacing: 0.06em;
      }
      .wave-verse {
        font-size: 14px; color: #7a8a9a;
        letter-spacing: 0.2em; margin: 0;
      }

      /* ===== 输入框 ===== */
      .wave-input :deep(.el-input__wrapper) {
        background: rgba(255, 255, 255, 0.5) !important;
        border: 1px solid rgba(140, 150, 160, 0.25) !important;
        box-shadow: none !important;
        border-radius: 6px !important;
        transition: all 0.3s;
      }
      .wave-input :deep(.el-input__wrapper:hover) {
        border-color: rgba(140, 150, 160, 0.4) !important;
        background: rgba(255, 255, 255, 0.6) !important;
      }
      .wave-input :deep(.el-input__wrapper.is-focus) {
        border-color: #3a5a78 !important;
        background: rgba(255, 255, 255, 0.7) !important;
        box-shadow: 0 0 0 3px rgba(58, 90, 120, 0.08) !important;
      }
      .wave-input :deep(input) { color: #2c4053 !important; font-family: inherit !important; font-size: 15px !important; }
      .wave-input :deep(.el-input__prefix) { color: #9aacbd; }

      /* ===== 按钮 ===== */
      .wave-btn {
        width: 100%; height: 48px; border: none; border-radius: 6px;
        background: linear-gradient(135deg, #3a5a78, #2c4053);
        color: #e8dcc8; font-size: 16px; font-weight: 600;
        cursor: pointer; letter-spacing: 0.3em;
        font-family: inherit;
        transition: all 0.3s;
        box-shadow: 0 4px 16px rgba(44, 64, 83, 0.2);
      }
      .wave-btn:hover {
        background: linear-gradient(135deg, #4a6a88, #3a5a78);
        transform: translateY(-1px);
        box-shadow: 0 8px 24px rgba(44, 64, 83, 0.3);
      }
      .wave-btn:active { transform: scale(0.98); }
      .wave-btn.loading { opacity: 0.7; pointer-events: none; }

      /* ===== 底部 ===== */
      .wave-hint {
        text-align: center; margin: 22px 0 0;
        font-size: 12px; color: rgba(44, 64, 83, 0.3);
        font-family: -apple-system, BlinkMacSystemFont, 'PingFang SC', sans-serif;
      }

/* ===== 暗色模式 ===== */
[data-theme='dark'] .login-waves {
  background: linear-gradient(180deg, #1a2230 0%, #1b2838 15%, #1a2a3a 45%, #15222e 75%, #0f1a24 100%);
}
[data-theme='dark'] .wave-card {
  background: rgba(20, 28, 40, 0.82);
  border-color: rgba(70, 90, 110, 0.3);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3), 0 2px 8px rgba(0, 0, 0, 0.15);
}
[data-theme='dark'] .wave-seal { color: #7a9ab8; }
[data-theme='dark'] .wave-brand h1 { color: #b8cad8; }
[data-theme='dark'] .wave-verse { color: #6a8a9a; }
[data-theme='dark'] .wave-input :deep(.el-input__wrapper) {
  background: rgba(15, 22, 35, 0.55) !important;
  border-color: rgba(70, 90, 110, 0.35) !important;
}
[data-theme='dark'] .wave-input :deep(.el-input__wrapper:hover) {
  background: rgba(20, 28, 42, 0.6) !important;
  border-color: rgba(80, 100, 120, 0.5) !important;
}
[data-theme='dark'] .wave-input :deep(.el-input__wrapper.is-focus) {
  border-color: #7a9ab8 !important;
  background: rgba(20, 30, 45, 0.7) !important;
  box-shadow: 0 0 0 3px rgba(122, 154, 184, 0.1) !important;
}
[data-theme='dark'] .wave-input :deep(input) { color: #b8cad8 !important; }
[data-theme='dark'] .wave-input :deep(.el-input__prefix) { color: #6a8a9a; }
[data-theme='dark'] .wave-btn { background: linear-gradient(135deg, #4a6a8a, #3a5068); color: #d0dce8; }
[data-theme='dark'] .wave-btn:hover { background: linear-gradient(135deg, #5a7a9a, #4a6a88); }
[data-theme='dark'] .wave-hint { color: rgba(160, 180, 200, 0.3); }
[data-theme='dark'] .sun-circle { background: radial-gradient(circle, rgba(120,140,160,0.2) 0%, rgba(80,100,120,0.08) 40%, transparent 70%); }
    </style>
