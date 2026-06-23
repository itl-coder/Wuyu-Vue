<script setup lang="ts">
/**
 * TagsView — 标签页导航（参照 RuoYi）
 *
 * 记录已访问的路由页面，支持：
 * - 点击标签切换路由
 * - 右键菜单：关闭当前 / 关闭其他 / 关闭所有 / 关闭左侧 / 关闭右侧
 * - 固定首页标签不可关闭
 * - 受 appStore.showTagsView 控制显隐
 */
import { ref, watch, onMounted, onUnmounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAppStore } from '@/stores/modules/app'
import { usePermissionStore } from '@/stores/modules/permission'

interface TagItem {
  path: string
  name: string
  title: string
  affix?: boolean // 固定标签，不可关闭
}

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const permissionStore = usePermissionStore()

const tags = ref<TagItem[]>([])

// 右键菜单
const contextVisible = ref(false)
const contextLeft = ref(0)
const contextTop = ref(0)
const contextTag = ref<TagItem | null>(null)

// 滚动容器
const scrollRef = ref<HTMLElement | null>(null)

/** 判断是否为当前激活标签 */
function isActive(tag: TagItem) {
  return route.path === tag.path || route.path.startsWith(tag.path + '/')
}

/** 通过路径从 menuTree 中查找菜单标题 */
function findTitleByPath(path: string): string {
  function search(nodes: any[]): string | null {
    for (const node of nodes) {
      if (node.path === path) {
        return node.meta?.title || node.name
      }
      if (node.children) {
        const found = search(node.children)
        if (found) return found
      }
    }
    return null
  }
  return search(permissionStore.menuTree) || path
}

/** 添加标签 */
function addTag(tag: Omit<TagItem, 'title'> & { title?: string }) {
  const title = tag.title || findTitleByPath(tag.path)
  const exists = tags.value.find(t => t.path === tag.path)
  if (!exists) {
    tags.value.push({ ...tag, title })
  } else if (title !== exists.title) {
    exists.title = title
  }
}

/** 关闭标签 */
function closeTag(tag: TagItem) {
  if (tag.affix) return
  const idx = tags.value.findIndex(t => t.path === tag.path)
  if (idx === -1) return
  tags.value.splice(idx, 1)
  // 如果关闭的是当前标签，跳转到前一个
  if (isActive(tag)) {
    const next = tags.value[Math.min(idx, tags.value.length - 1)]
    if (next) router.push(next.path)
  }
}

/** 关闭其他标签 */
function closeOthers(tag: TagItem) {
  tags.value = tags.value.filter(t => t.affix || t.path === tag.path)
}

/** 关闭所有标签（保留固定标签） */
function closeAll() {
  tags.value = tags.value.filter(t => t.affix)
  const affix = tags.value[0]
  if (affix && route.path !== affix.path) {
    router.push(affix.path)
  }
}

/** 关闭左侧（保留 affix 固定标签） */
function closeLeft(tag: TagItem) {
  const idx = tags.value.findIndex(t => t.path === tag.path)
  if (idx <= 0) return
  const affixes = tags.value.slice(0, idx).filter(t => t.affix)
  const rest = tags.value.slice(idx)
  tags.value = [...affixes, ...rest]
}

/** 关闭右侧 */
function closeRight(tag: TagItem) {
  const idx = tags.value.findIndex(t => t.path === tag.path)
  if (idx < tags.value.length - 1) {
    tags.value.splice(idx + 1, tags.value.length - idx - 1)
  }
}

/** 右键菜单 */
function openContextMenu(e: MouseEvent, tag: TagItem) {
  e.preventDefault()
  contextTag.value = tag
  contextLeft.value = e.clientX
  contextTop.value = e.clientY
  contextVisible.value = true
}

function closeContextMenu() {
  contextVisible.value = false
  contextTag.value = null
}

/** 菜单项点击 */
function handleContextAction(action: string) {
  if (!contextTag.value) return
  switch (action) {
    case 'close': closeTag(contextTag.value); break
    case 'others': closeOthers(contextTag.value); break
    case 'left': closeLeft(contextTag.value); break
    case 'right': closeRight(contextTag.value); break
    case 'all': closeAll(); break
  }
  closeContextMenu()
}

/** 点击页面空白处关闭右键菜单 */
function onBodyClick() { closeContextMenu() }

onMounted(() => {
  document.addEventListener('click', onBodyClick)
  // 初始标签：首页
  addTag({ path: '/dashboard', name: 'Dashboard', title: '首页', affix: true })
  // 当前路由
  const title = (route.meta?.title as string) || findTitleByPath(route.path)
  addTag({ path: route.path, name: route.name as string, title })
})

onUnmounted(() => {
  document.removeEventListener('click', onBodyClick)
})

// 监听路由变化
watch(() => route.path, (path) => {
  const title = (route.meta?.title as string) || findTitleByPath(path)
  addTag({ path, name: route.name as string, title })
  nextTick(() => scrollToActive())
})

/** 滚动到当前激活标签 */
function scrollToActive() {
  if (!scrollRef.value) return
  const activeEl = scrollRef.value.querySelector('.tag-item.active') as HTMLElement
  if (activeEl) {
    activeEl.scrollIntoView({ behavior: 'smooth', block: 'nearest', inline: 'nearest' })
  }
}
</script>

<template>
  <div v-if="appStore.showTagsView" class="tags-view">
    <div ref="scrollRef" class="tags-scroll">
      <div
        v-for="tag in tags"
        :key="tag.path"
        class="tag-item"
        :class="{ active: isActive(tag), affix: tag.affix }"
        @click="router.push(tag.path)"
        @contextmenu.prevent="openContextMenu($event, tag)"
      >
        <span class="tag-dot" />
        <span class="tag-title">{{ tag.title }}</span>
        <span
          v-if="!tag.affix"
          class="tag-close"
          @click.stop="closeTag(tag)"
        >
          <el-icon :size="12"><Close /></el-icon>
        </span>
      </div>
    </div>

    <!-- 右键菜单 -->
    <Teleport to="body">
      <div
        v-if="contextVisible"
        class="context-menu"
        :style="{ left: contextLeft + 'px', top: contextTop + 'px' }"
        @click.stop
      >
        <div class="context-item" @click="handleContextAction('close')">关闭当前</div>
        <div class="context-item" @click="handleContextAction('others')">关闭其他</div>
        <div class="context-item" @click="handleContextAction('left')">关闭左侧</div>
        <div class="context-item" @click="handleContextAction('right')">关闭右侧</div>
        <div class="context-item" @click="handleContextAction('all')">关闭所有</div>
      </div>
    </Teleport>
  </div>
</template>

<style scoped>
.tags-view {
  height: 34px;
  background: var(--color-bg-elevated);
  border-bottom: 1px solid var(--color-border-light);
  flex-shrink: 0;
  display: flex;
  align-items: center;
}

.tags-scroll {
  flex: 1;
  display: flex;
  align-items: center;
  overflow-x: auto;
  overflow-y: hidden;
  padding: 0 var(--space-2);
  gap: 4px;
  scrollbar-width: none; /* Firefox */
}
.tags-scroll::-webkit-scrollbar { display: none; }

/* ===== 标签 ===== */
.tag-item {
  display: flex; align-items: center; gap: 4px;
  padding: 2px 10px;
  height: 26px;
  border-radius: var(--radius-md);
  font-size: var(--font-size-xs);
  color: var(--color-text-tertiary);
  cursor: pointer;
  white-space: nowrap;
  user-select: none;
  border: 1px solid var(--color-border-light);
  background: var(--color-bg-subtle);
  transition: all var(--transition-fast);
}
.tag-item:hover {
  color: var(--color-text-primary);
  border-color: var(--color-border);
}
.tag-item.active {
  color: var(--color-primary-600);
  background: rgba(59, 130, 246, 0.08);
  border-color: var(--color-primary-300);
}
.tag-item.affix .tag-dot {
  width: 6px; height: 6px;
  border-radius: 50%;
  background: var(--color-primary-400);
}
.tag-dot { display: none; }
.tag-close {
  display: flex; align-items: center; justify-content: center;
  width: 14px; height: 14px; border-radius: 50%;
  transition: all var(--transition-fast);
  cursor: pointer;
}
.tag-close:hover {
  background: var(--color-border);
  color: var(--color-text-primary);
}
</style>

<style>
/* 右键菜单（非 scoped，Teleport 到 body） */
.context-menu {
  position: fixed; z-index: 9999;
  min-width: 120px;
  background: var(--color-bg-elevated);
  border: 1px solid var(--color-border-light);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-lg);
  padding: var(--space-1) 0;
}
.context-item {
  padding: var(--space-2) var(--space-4);
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  cursor: pointer; user-select: none;
  transition: all var(--transition-fast);
}
.context-item:hover {
  background: var(--color-bg-subtle);
  color: var(--color-text-primary);
}
</style>
