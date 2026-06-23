<script setup lang="ts">
import { useRouter } from 'vue-router'
const router = useRouter()
</script>

<template>
  <div class="error-page">
    <h1 class="error-code">404</h1>
    <p class="error-desc">页面未找到</p>
    <el-button type="primary" @click="router.push('/dashboard')">返回首页</el-button>
  </div>
</template>

<style scoped>
.error-page {
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  min-height: 60vh; gap: var(--space-4);
}
.error-code { font-size: 80px; font-weight: 800; color: var(--color-primary-500); }
.error-desc { font-size: var(--font-size-xl); color: var(--color-text-tertiary); }
</style>
