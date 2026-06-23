<script setup lang="ts">
import { ref, computed } from 'vue'
import { UserFilled, Lock, Check } from '@element-plus/icons-vue'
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
  <div class="login-split">
    <!-- 左侧品牌区 -->
    <div class="brand-panel">
      <div class="brand-content">
        <h1 class="brand-title">{{ configStore.systemName }}</h1>
        <p class="brand-desc">
          轻量级前后端分离开发基座，<br />
          SpringBoot + Vue3 技术栈<br />
          极简 · 清晰 · 现代
        </p>
        <div class="feature-list">
          <div class="feature-item">
            <el-icon :size="20"><Check /></el-icon>
            <span>JWT 认证体系</span>
          </div>
          <div class="feature-item">
            <el-icon :size="20"><Check /></el-icon>
            <span>RBAC 权限管理</span>
          </div>
          <div class="feature-item">
            <el-icon :size="20"><Check /></el-icon>
            <span>动态菜单路由</span>
          </div>
          <div class="feature-item">
            <el-icon :size="20"><Check /></el-icon>
            <span>暗黑/明亮主题</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧表单区 -->
    <div class="form-panel">
      <div class="form-content">
        <h2 class="form-title">欢迎回来</h2>
        <p class="form-subtitle">请输入账号密码登录系统</p>

        <el-form ref="formRef" :model="formModel" :rules="rules" size="large" @keyup.enter="handleSubmit">
          <el-form-item prop="username">
            <el-input v-model="username" placeholder="用户名" :prefix-icon="UserFilled" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="password"
              type="password"
              show-password
              placeholder="密码"
              :prefix-icon="Lock"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loading" class="submit-btn" @click="handleSubmit">
              {{ loading ? '登录中...' : '登 录' }}
            </el-button>
          </el-form-item>
        </el-form>

        <p class="hint">管理员: admin / admin123</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-split {
  width: 100%; min-height: 100vh;
  display: flex;
}

/* 左侧品牌区 */
.brand-panel {
  flex: 1;
  background: linear-gradient(135deg, #0f172a 0%, #1e293b 50%, #334155 100%);
  display: flex; align-items: center; justify-content: center;
  padding: var(--space-10);
  color: white;
}

.brand-content { max-width: 440px; }

.brand-title {
  font-size: 42px; font-weight: 800;
  letter-spacing: -0.02em;
  margin-bottom: var(--space-4);
  background: linear-gradient(135deg, #60a5fa, #a78bfa);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.brand-desc {
  font-size: var(--font-size-lg);
  color: #94a3b8;
  line-height: 1.8;
  margin-bottom: var(--space-10);
}

.feature-list { display: flex; flex-direction: column; gap: var(--space-4); }

.feature-item {
  display: flex; align-items: center; gap: var(--space-3);
  color: #cbd5e1; font-size: var(--font-size-base);
}

.feature-item .el-icon { color: #34d399; }

/* 右侧表单区 */
.form-panel {
  flex: 1;
  display: flex; align-items: center; justify-content: center;
  background: var(--color-bg-base);
}

.form-content {
  width: 380px;
  padding: var(--space-10);
}

.form-title {
  font-size: var(--font-size-2xl);
  font-weight: 700;
  margin-bottom: var(--space-2);
}

.form-subtitle {
  color: var(--color-text-tertiary);
  margin-bottom: var(--space-8);
}

.form-title {
  color: var(--color-text-primary);
}

.submit-btn { width: 100%; height: 44px; border-radius: var(--radius-lg); }
.hint { text-align: center; font-size: var(--font-size-xs); color: var(--color-text-tertiary); }

@media (max-width: 768px) {
  .login-split { flex-direction: column; }
  .brand-panel { padding: var(--space-8); }
  .brand-title { font-size: 28px; }
  .form-content { width: 100%; }
}
</style>
