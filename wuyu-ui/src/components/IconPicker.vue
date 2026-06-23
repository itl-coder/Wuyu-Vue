<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { ICON_REGISTRY, ICON_PAGE_SIZE, getIconComponent } from '@/utils/iconRegistry'

// ==================== v-model ====================
const TRIGGER_MANUAL: any = 'manual'

const props = defineProps<{
  modelValue: string
}>()

const emit = defineEmits<{
  'update:modelValue': [value: string]
}>()

// ==================== 弹出状态 ====================
const visible = ref(false)
const search = ref('')
const page = ref(0)
const pickerRef = ref<HTMLElement>()

// 点击面板外部关闭（trigger="manual" 需手动处理）
function onDocumentClick(e: MouseEvent) {
  if (!visible.value) return
  const target = e.target as HTMLElement
  // 点击触发器或面板内部不关闭
  if (pickerRef.value?.contains(target)) return
  // 点击 popover popper（挂载在 body 上）内部不关闭
  if (target.closest('.icon-picker-popper')) return
  visible.value = false
  search.value = ''
  page.value = 0
}

onMounted(() => document.addEventListener('click', onDocumentClick, true))
onBeforeUnmount(() => document.removeEventListener('click', onDocumentClick, true))

// ==================== 过滤与分页 ====================
const filteredIcons = computed(() => {
  const kw = search.value.trim().toLowerCase()
  if (!kw) return ICON_REGISTRY
  return ICON_REGISTRY.filter((icon) => icon.name.toLowerCase().includes(kw))
})

const totalPages = computed(() => Math.ceil(filteredIcons.value.length / ICON_PAGE_SIZE))

const pagedIcons = computed(() => {
  const start = page.value * ICON_PAGE_SIZE
  return filteredIcons.value.slice(start, start + ICON_PAGE_SIZE)
})

// ==================== 选择逻辑 ====================
function select(name: string) {
  emit('update:modelValue', name)
  visible.value = false
  search.value = ''
  page.value = 0
}

function clearIcon() {
  emit('update:modelValue', '')
  visible.value = false
}

function openPanel() {
  search.value = ''
  if (props.modelValue) {
    const idx = ICON_REGISTRY.findIndex((i) => i.name === props.modelValue)
    page.value = idx >= 0 ? Math.floor(idx / ICON_PAGE_SIZE) : 0
  } else {
    page.value = 0
  }
  visible.value = true
}

defineExpose({ openPanel })
</script>

<template>
  <div class="icon-picker">
    <el-popover
      :visible="visible"
      placement="bottom-start"
      :fallback-placements="['top-start', 'bottom', 'top']"
      :width="320"
      :trigger="TRIGGER_MANUAL"
      :show-arrow="false"
      :offset="4"
      popper-class="icon-picker-popper"
    >
      <!-- ====== 弹出面板 ====== -->
      <template #default>
        <div ref="pickerRef" class="picker-panel">
          <!-- 搜索 -->
          <el-input
            v-model="search"
            placeholder="搜索图标名称…"
            clearable
            size="small"
            class="picker-search"
          />

          <!-- 5×5 网格 -->
          <div class="icon-grid" :class="{ empty: pagedIcons.length === 0 }">
            <template v-if="pagedIcons.length > 0">
              <div
                v-for="icon in pagedIcons"
                :key="icon.name"
                class="icon-cell"
                :class="{ active: modelValue === icon.name }"
                :title="icon.name"
                @click="select(icon.name)"
              >
                <el-icon :size="20">
                  <component :is="icon.component" />
                </el-icon>
              </div>
            </template>
            <div v-else class="grid-empty">无匹配图标</div>
          </div>

          <!-- 底栏：页数 + 清除 -->
          <div class="picker-footer">
            <div class="footer-pager">
              <el-button
                size="small"
                :disabled="page <= 0"
                @click.stop="page--"
              >
                <el-icon :size="12"><ArrowLeft /></el-icon>
              </el-button>
              <span class="page-info">{{ page + 1 }} / {{ totalPages || 1 }}</span>
              <el-button
                size="small"
                :disabled="page >= totalPages - 1"
                @click.stop="page++"
              >
                <el-icon :size="12"><ArrowRight /></el-icon>
              </el-button>
            </div>
            <el-button v-if="modelValue" size="small" type="danger" text @click="clearIcon">
              清除
            </el-button>
          </div>
        </div>
      </template>

      <!-- ====== 触发器 ====== -->
      <template #reference>
        <div class="icon-trigger" :class="{ empty: !modelValue }" @click="openPanel">
          <el-icon v-if="modelValue" :size="18">
            <component :is="getIconComponent(modelValue)" />
          </el-icon>
          <span v-if="!modelValue" class="trigger-placeholder">
            <el-icon :size="14" style="margin-right:4px"><Plus /></el-icon>选择图标
          </span>
        </div>
      </template>
    </el-popover>
  </div>
</template>

<!-- ===== 主题变量 (unscoped) ===== -->
<style>
:root {
  --ip-bg-trigger:      #ffffff;
  --ip-bg-panel:        #ffffff;
  --ip-bg-cell:         #f7f8fa;
  --ip-bg-cell-hover:   #e8f3ff;
  --ip-bg-cell-active:  #e8f3ff;
  --ip-bg-pager-btn:    #ffffff;
  --ip-border-trigger:  #dcdfe6;
  --ip-border-hover:    #165dff;
  --ip-border-cell-hover: #b3d8ff;
  --ip-border-cell-active: #165dff;
  --ip-text-placeholder: #a8abb2;
  --ip-text-cell:       #4e5969;
  --ip-text-cell-hover: #165dff;
  --ip-text-cell-active:#165dff;
  --ip-text-page:       #86909c;
  --ip-text-search:     #1d2129;
  --ip-text-search-placeholder: #a8abb2;
  --ip-cell-ring:       rgba(22,93,255,0.12);
  --ip-shadow:          0 6px 24px rgba(0,0,0,0.08);
}

html.dark,
[data-theme='dark'] {
  --ip-bg-trigger:      #111827;
  --ip-bg-panel:        #1E293B;
  --ip-bg-cell:         #111827;
  --ip-bg-cell-hover:   #243244;
  --ip-bg-cell-active:  rgba(96,165,250,0.15);
  --ip-bg-pager-btn:    #1E293B;
  --ip-border-trigger:  #475569;
  --ip-border-hover:    #64748B;
  --ip-border-cell-hover: #334155;
  --ip-border-cell-active: #60A5FA;
  --ip-text-placeholder: #64748B;
  --ip-text-cell:       #94A3B8;
  --ip-text-cell-hover: #93C5FD;
  --ip-text-cell-active:#60A5FA;
  --ip-text-page:       #94A3B8;
  --ip-text-search:     #F8FAFC;
  --ip-text-search-placeholder: #64748B;
  --ip-cell-ring:       rgba(96,165,250,0.15);
  --ip-shadow:          0 8px 32px rgba(0,0,0,0.4);
}
</style>

<style scoped>
/* ==================== 触发器 ==================== */
.icon-trigger {
  display: flex;
  align-items: center;
  height: 34px;
  padding: 0 10px;
  border: 1px solid var(--ip-border-trigger);
  border-radius: 6px;
  background: var(--ip-bg-trigger);
  cursor: pointer;
  transition: border-color 0.2s, box-shadow 0.2s;
  min-width: 100px;
}
.icon-trigger:hover { border-color: var(--ip-border-hover); }
.icon-trigger.empty { justify-content: center; }
.trigger-placeholder {
  display: flex; align-items: center;
  font-size: 13px; color: var(--ip-text-placeholder);
}

/* ==================== 弹出面板 ==================== */
.picker-panel { display: flex; flex-direction: column; gap: 10px; }
.picker-search { width: 100%; }
.picker-search :deep(.el-input__wrapper) {
  background: var(--ip-bg-trigger);
  border-color: var(--ip-border-trigger);
  box-shadow: none;
}
.picker-search :deep(.el-input__wrapper:hover) { border-color: var(--ip-border-hover); }
.picker-search :deep(.el-input__inner) { color: var(--ip-text-search); }
.picker-search :deep(.el-input__inner::placeholder) { color: var(--ip-text-search-placeholder); }

/* ==================== 5×5 图标网格 ==================== */
.icon-grid {
  display: grid; grid-template-columns: repeat(5, 48px);
  gap: 8px; justify-content: center;
  min-height: 272px;   /* 5×48 + 4×8 = 272, 各分页高度一致 */
}
.icon-grid.empty {
  display: flex; align-items: center; justify-content: center; min-height: 120px;
}
.grid-empty { color: var(--ip-text-placeholder); font-size: 13px; }

.icon-cell {
  display: flex; align-items: center; justify-content: center;
  width: 48px; height: 48px;
  border-radius: 8px;
  border: 1.5px solid transparent;
  background: var(--ip-bg-cell);
  cursor: pointer;
  transition: all 0.15s;
  color: var(--ip-text-cell);
}
.icon-cell:hover {
  background: var(--ip-bg-cell-hover);
  color: var(--ip-text-cell-hover);
  border-color: var(--ip-border-cell-hover);
}
.icon-cell.active {
  background: var(--ip-bg-cell-active);
  color: var(--ip-text-cell-active);
  border-color: var(--ip-border-cell-active);
  box-shadow: 0 0 0 2px var(--ip-cell-ring);
}

/* ==================== 底栏 ==================== */
.picker-footer { display: flex; align-items: center; justify-content: space-between; }
.footer-pager { display: flex; align-items: center; gap: 6px; }
.footer-pager :deep(.el-button) {
  background: var(--ip-bg-pager-btn);
  border-color: var(--ip-border-trigger);
  color: var(--ip-text-cell);
}
.footer-pager :deep(.el-button:hover) {
  border-color: var(--ip-border-hover);
  color: var(--ip-text-search);
}
.page-info {
  font-size: 12px; color: var(--ip-text-page);
  min-width: 40px; text-align: center;
}
</style>

<!-- 全局弹出层样式（非 scoped，popper 挂载到 body） -->
<style>
.icon-picker-popper {
  padding: 10px !important;
  border-radius: 10px !important;
  background: var(--ip-bg-panel) !important;
  border: 1px solid var(--ip-border-trigger) !important;
  box-shadow: var(--ip-shadow) !important;
}
</style>
