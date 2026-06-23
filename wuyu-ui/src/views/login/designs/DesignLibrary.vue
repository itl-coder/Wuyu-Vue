<script setup lang="ts">
import { ref, computed } from 'vue'
import { UserFilled, Lock, Reading, Collection } from '@element-plus/icons-vue'
import { useConfigStore } from '@/stores/modules/config'

const configStore = useConfigStore()

defineProps<{ loading: boolean }>()
const emit = defineEmits<{ login: [data: { username: string; password: string }] }>()

const username = ref('admin')
const password = ref('')
const formModel = computed(() => ({ username: username.value, password: password.value }))
const rules = {
  username: [{ required: true, message: '请输入管理员账号', trigger: 'blur' }],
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
  <div class="login-library">
    <!-- 书架竖线装饰 -->
    <div class="shelf-lines">
      <div v-for="i in 10" :key="i" class="shelf-line" :style="{ left: `${i * 9}%`, animationDelay: `${i * 0.15}s` }" />
    </div>

    <!-- 主内容 -->
    <div class="lib-container">
      <!-- 左侧：索书号 / 借阅卡风格 -->
      <div class="lib-catalog">
        <div class="catalog-card">
          <div class="catalog-header">
            <el-icon :size="18"><Collection /></el-icon>
            <span>OPAC · 馆藏检索</span>
          </div>
          <div class="catalog-body">
            <div class="call-number">
              <span class="call-label">索书号</span>
              <code>TP312 / W986</code>
            </div>
            <div class="book-info">
              <span class="book-title">{{ configStore.systemName }}</span>
              <span class="book-author">舞宇开发框架 v1.0</span>
              <span class="book-isbn">ISBN 978-7-XXXX-XXXX-X</span>
            </div>
            <div class="barcode-strip">
              <span v-for="i in 28" :key="i" class="bar" :style="{ height: `${8 + Math.random() * 28}px` }" />
            </div>
          </div>
        </div>

        <!-- 借阅统计 -->
        <div class="lib-stats">
          <div class="lib-stat">
            <span class="lib-stat-num">128,430</span>
            <span class="lib-stat-lbl">馆藏总量</span>
          </div>
          <div class="lib-stat-div" />
          <div class="lib-stat">
            <span class="lib-stat-num">3,652</span>
            <span class="lib-stat-lbl">本月借阅</span>
          </div>
          <div class="lib-stat-div" />
          <div class="lib-stat">
            <span class="lib-stat-num">24</span>
            <span class="lib-stat-lbl">在馆人数</span>
          </div>
        </div>
      </div>

      <!-- 右侧：登录表单 -->
      <div class="lib-login">
        <div class="lib-login-inner">
          <div class="lib-form-header">
            <div class="lib-stamp">
              <el-icon :size="24"><Reading /></el-icon>
            </div>
            <h2>管理员认证</h2>
            <p>图书馆管理系统</p>
          </div>

          <el-form ref="formRef" :model="formModel" :rules="rules" size="large" @keyup.enter="handleSubmit">
            <el-form-item prop="username">
              <el-input
                v-model="username"
                placeholder="管理员账号"
                :prefix-icon="UserFilled"
                class="lib-input"
              />
            </el-form-item>
            <el-form-item prop="password">
              <el-input
                v-model="password"
                type="password" show-password
                placeholder="登录密码"
                :prefix-icon="Lock"
                class="lib-input"
              />
            </el-form-item>

            <div class="lib-options">
              <span class="lib-remember">
                <input type="checkbox" id="lib-remember" checked />
                <label for="lib-remember">保持登录</label>
              </span>
            </div>

            <button type="button" class="lib-btn" :class="{ loading }" @click="handleSubmit">
              {{ loading ? '验证中...' : '进入系统' }}
            </button>
          </el-form>

          <p class="lib-footer">admin / admin123</p>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-library {
  width: 100%; min-height: 100vh;
  display: flex; align-items: center; justify-content: center;
  background: #f5f0e8;
  position: relative; overflow: hidden;
  font-family: 'Georgia', 'Noto Serif SC', 'STSong', 'Songti SC', 'SimSun', serif;
}

/* ===== 书架竖线 ===== */
.shelf-lines {
  position: absolute; inset: 0; pointer-events: none;
}
.shelf-line {
  position: absolute; top: 0; bottom: 0;
  width: 1px;
  background: linear-gradient(
    to bottom,
    transparent 0%,
    rgba(61, 43, 31, 0.06) 10%,
    rgba(61, 43, 31, 0.1) 50%,
    rgba(61, 43, 31, 0.06) 90%,
    transparent 100%
  );
  animation: shelfAppear 1s ease both;
}
@keyframes shelfAppear {
  from { opacity: 0; transform: scaleY(0.8); }
  to { opacity: 1; transform: scaleY(1); }
}

/* ===== 主容器 ===== */
.lib-container {
  position: relative; z-index: 1;
  display: flex;
  max-width: 900px; width: 100%;
  min-height: 500px;
}

/* ===== 左侧目录卡 ===== */
.lib-catalog {
  width: 48%;
  display: flex; flex-direction: column; justify-content: center; align-items: center;
  padding: 48px 32px;
}
.catalog-card {
  width: 100%; max-width: 340px;
  background: #faf7f0;
  border: 1px solid #e0d8c8;
  border-radius: 6px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(61, 43, 31, 0.06);
  margin-bottom: 32px;
}
.catalog-header {
  display: flex; align-items: center; gap: 8px;
  font-size: 12px; font-weight: 600;
  color: #6b5e4e; letter-spacing: 0.06em;
  padding-bottom: 16px;
  border-bottom: 1px solid #e0d8c8;
  margin-bottom: 16px;
}
.call-number {
  display: flex; align-items: baseline; gap: 8px;
  margin-bottom: 12px;
}
.call-label {
  font-size: 11px; color: #8c7b6b;
  letter-spacing: 0.06em;
}
.call-number code {
  font-size: 14px; font-weight: 600; color: #3d2b1f;
  background: rgba(61, 43, 31, 0.06);
  padding: 2px 8px; border-radius: 2px;
  font-family: 'SF Mono', 'Consolas', monospace;
}
.book-info {
  display: flex; flex-direction: column; gap: 2px;
  margin-bottom: 20px;
}
.book-title {
  font-size: 16px; font-weight: 700; color: #3d2b1f;
}
.book-author {
  font-size: 13px; color: #6b5e4e;
}
.book-isbn {
  font-size: 11px; color: #a09484;
  font-family: 'SF Mono', 'Consolas', monospace;
}
.barcode-strip {
  display: flex; align-items: flex-end; gap: 1px;
  height: 32px; opacity: 0.3;
}
.bar {
  width: 2px; background: #3d2b1f; border-radius: 1px;
}

/* ===== 统计 ===== */
.lib-stats {
  display: flex; align-items: center; gap: 0;
  background: #faf7f0;
  border: 1px solid #e0d8c8;
  border-radius: 6px;
  padding: 16px 24px;
}
.lib-stat { text-align: center; flex: 1; }
.lib-stat-num {
  display: block; font-size: 18px; font-weight: 700;
  color: #3d2b1f; font-family: 'SF Mono', 'Consolas', 'Georgia', monospace;
  font-variant-numeric: tabular-nums;
}
.lib-stat-lbl {
  display: block; font-size: 11px; color: #8c7b6b;
  letter-spacing: 0.04em; margin-top: 2px;
}
.lib-stat-div {
  width: 1px; height: 28px; background: #e0d8c8;
}

/* ===== 右侧登录 ===== */
.lib-login {
  flex: 1;
  display: flex; align-items: center; justify-content: center;
  padding: 48px 32px;
}
.lib-login-inner {
  width: 100%; max-width: 360px;
}
.lib-form-header {
  text-align: center; margin-bottom: 36px;
}
.lib-stamp {
  width: 56px; height: 56px; border-radius: 50%;
  background: #3d2b1f;
  color: #e0d8c8;
  display: flex; align-items: center; justify-content: center;
  margin: 0 auto 16px;
  border: 3px solid #e0d8c8;
  box-shadow: 0 0 0 2px #3d2b1f;
}
.lib-form-header h2 {
  font-size: 22px; font-weight: 700; color: #3d2b1f;
  margin: 0 0 4px;
}
.lib-form-header p {
  font-size: 13px; color: #8c7b6b; letter-spacing: 0.06em;
  margin: 0;
}

/* ===== 输入框 ===== */
.lib-input :deep(.el-input__wrapper) {
  background: #faf7f0 !important;
  border: 1px solid #d8d0c0 !important;
  box-shadow: none !important;
  border-radius: 3px !important;
  transition: all 0.25s;
}
.lib-input :deep(.el-input__wrapper:hover) {
  border-color: #b8a890 !important;
}
.lib-input :deep(.el-input__wrapper.is-focus) {
  border-color: #3d2b1f !important;
  box-shadow: 0 0 0 2px rgba(61, 43, 31, 0.08) !important;
}
.lib-input :deep(input) { color: #3d2b1f !important; font-family: inherit !important; }
.lib-input :deep(.el-input__prefix) { color: #a09484; }

/* ===== 选项 ===== */
.lib-options {
  margin-bottom: 28px;
  padding-left: 2px;
}
.lib-remember {
  display: flex; align-items: center; gap: 8px;
  font-size: 13px; color: #6b5e4e;
}
.lib-remember input[type="checkbox"] {
  width: 16px; height: 16px;
  accent-color: #3d2b1f;
  cursor: pointer;
}
.lib-remember label { cursor: pointer; }

/* ===== 登录按钮 ===== */
.lib-btn {
  width: 100%; height: 48px;
  border: 1px solid #3d2b1f; border-radius: 3px;
  background: #3d2b1f;
  color: #f5f0e8;
  font-size: 15px; font-weight: 600;
  cursor: pointer;
  transition: all 0.25s;
  letter-spacing: 0.06em;
  font-family: inherit;
}
.lib-btn:hover {
  background: #5c4230;
  border-color: #5c4230;
  transform: translateY(-1px);
  box-shadow: 0 6px 20px rgba(61, 43, 31, 0.25);
}
.lib-btn:active { transform: scale(0.98); }
.lib-btn.loading { opacity: 0.7; pointer-events: none; }

/* ===== 底部 ===== */
.lib-footer {
  text-align: center; margin: 28px 0 0;
  font-size: 12px; color: #c4b8a8;
  font-family: 'SF Mono', 'Consolas', monospace;
}

/* ===== 暗色模式 ===== */
[data-theme='dark'] .login-library { background: #1a1612; }
[data-theme='dark'] .shelf-line {
  background: linear-gradient(to bottom, transparent 0%, rgba(180,160,140,0.06) 10%, rgba(180,160,140,0.1) 50%, rgba(180,160,140,0.06) 90%, transparent 100%);
}
[data-theme='dark'] .catalog-card {
  background: #221e18;
  border-color: #3a3228;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
}
[data-theme='dark'] .catalog-header { color: #9a8a78; border-bottom-color: #3a3228; }
[data-theme='dark'] .call-label { color: #8a7a68; }
[data-theme='dark'] .call-number code { color: #c4b8a0; background: rgba(180,160,140,0.1); }
[data-theme='dark'] .book-title { color: #c4b8a0; }
[data-theme='dark'] .book-author { color: #8a7a68; }
[data-theme='dark'] .book-isbn { color: #6a5e50; }
[data-theme='dark'] .barcode-strip { opacity: 0.2; }
[data-theme='dark'] .bar { background: #c4b8a0; }
[data-theme='dark'] .lib-stats { background: #221e18; border-color: #3a3228; }
[data-theme='dark'] .lib-stat-num { color: #c4b8a0; }
[data-theme='dark'] .lib-stat-lbl { color: #8a7a68; }
[data-theme='dark'] .lib-stat-div { background: #3a3228; }
[data-theme='dark'] .lib-form-header h2 { color: #c4b8a0; }
[data-theme='dark'] .lib-form-header p { color: #8a7a68; }
[data-theme='dark'] .lib-stamp { background: #5a4232; border-color: #3a3228; box-shadow: 0 0 0 2px #5a4232; }
[data-theme='dark'] .lib-input :deep(.el-input__wrapper) {
  background: #221e18 !important;
  border-color: #3a3228 !important;
}
[data-theme='dark'] .lib-input :deep(.el-input__wrapper:hover) {
  border-color: #5a4a38 !important;
}
[data-theme='dark'] .lib-input :deep(.el-input__wrapper.is-focus) {
  border-color: #8a6a4a !important;
  box-shadow: 0 0 0 2px rgba(138, 106, 74, 0.12) !important;
}
[data-theme='dark'] .lib-input :deep(input) { color: #c4b8a0 !important; }
[data-theme='dark'] .lib-input :deep(.el-input__prefix) { color: #6a5e50; }
[data-theme='dark'] .lib-remember { color: #8a7a68; }
[data-theme='dark'] .lib-remember input[type="checkbox"] { accent-color: #8a6a4a; }
[data-theme='dark'] .lib-btn { background: #5a4232; border-color: #6a5040; color: #c4b8a0; }
[data-theme='dark'] .lib-btn:hover { background: #6a5040; border-color: #7a5e4a; }
[data-theme='dark'] .lib-footer { color: #4a3e30; }

@media (max-width: 768px) {
  .lib-container { flex-direction: column; max-width: 420px; }
  .lib-catalog { width: 100%; padding: 32px 24px 16px; }
  .lib-login { padding: 16px 24px 48px; }
}
</style>
