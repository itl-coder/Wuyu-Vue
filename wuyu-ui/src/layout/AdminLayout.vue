<script setup lang="ts">
import { useAppStore } from '@/stores/modules/app'
import Sidebar from './components/Sidebar.vue'
import Navbar from './components/Navbar.vue'
import TagsView from './components/TagsView.vue'
import AppMain from './components/AppMain.vue'

const appStore = useAppStore()
</script>

<template>
  <div class="admin-layout" :class="{ collapsed: appStore.sidebarCollapsed, 'fixed-header': appStore.fixedHeader }">
    <!-- 侧边栏 -->
    <Sidebar />
    <!-- 右侧主体 -->
    <div class="main-container">
      <!-- 顶栏 -->
      <Navbar />
      <!-- 标签视图（受 appStore.showTagsView 控制） -->
      <TagsView />
      <!-- 内容区 -->
      <AppMain />
    </div>
  </div>
</template>

<style scoped>
.admin-layout {
  display: flex;
  width: 100%;
  height: 100vh;
  overflow: hidden;
}

.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: var(--color-bg-subtle);
}

/* 固定 Header 时，内容区可滚动 */
.fixed-header .main-container {
  overflow-y: auto;
}
</style>
