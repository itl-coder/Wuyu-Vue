<script setup lang="ts">
import { useAppStore } from '@/stores/modules/app'

const appStore = useAppStore()
</script>

<template>
  <el-config-provider :size="appStore.layoutSize as any" :z-index="3000">
    <router-view />
  </el-config-provider>
</template>

<style>
#app {
  width: 100%;
  min-height: 100vh;
  background-color: var(--color-bg-base);
  color: var(--color-text-primary);
}
</style>
