<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/modules/user'
import { useConfigStore } from '@/stores/modules/config'
import { getInitStatus, initDatabase, reseedData, executeWithProgress } from '@/api/init'
import type { InitStatus, SqlProgressEvent } from '@/api/init'
import DesignDefault from './designs/DesignDefault.vue'
import DesignSplit from './designs/DesignSplit.vue'
import DesignGlass from './designs/DesignGlass.vue'
import DesignNeon from './designs/DesignNeon.vue'
import DesignWaves from './designs/DesignWaves.vue'
import DesignSpace from './designs/DesignSpace.vue'
import DesignMinimal from './designs/DesignMinimal.vue'
import DesignEdu from './designs/DesignEdu.vue'
import DesignFruit from './designs/DesignFruit.vue'
import DesignGrade from './designs/DesignGrade.vue'
import DesignLibrary from './designs/DesignLibrary.vue'
import DesignCyber from './designs/DesignCyber.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const configStore = useConfigStore()

type DesignKey = 'default' | 'split' | 'glass' | 'neon' | 'waves' | 'space' | 'minimal' | 'edu' | 'fruit' | 'grade' | 'library' | 'cyber'
const VALID_DESIGNS: DesignKey[] = ['default', 'split', 'glass', 'neon', 'waves', 'space', 'minimal', 'edu', 'fruit', 'grade', 'library', 'cyber']

// 登录页设计：响应式跟随 configStore（配置变更即时生效，无需刷新）
const designMode = computed<DesignKey>(() =>
  VALID_DESIGNS.includes(configStore.loginDesign as DesignKey)
    ? (configStore.loginDesign as DesignKey)
    : 'default'
)
const loading = ref(false)

const designComponent = computed(() => {
  const map: Record<DesignKey, any> = {
    default: DesignDefault, split: DesignSplit, glass: DesignGlass,
    neon: DesignNeon, waves: DesignWaves, space: DesignSpace, minimal: DesignMinimal,
    edu: DesignEdu, fruit: DesignFruit, grade: DesignGrade, library: DesignLibrary, cyber: DesignCyber,
  }
  return map[designMode.value]
})

async function handleLogin(data: { username: string; password: string }) {
  loading.value = true
  try {
    const res = await userStore.login(data)
    console.log('登录成功', res)
    const redirect = (route.query.redirect as string) || '/dashboard'
    router.push(redirect)
  } catch {
    // 错误已在request拦截器中处理
  } finally {
    loading.value = false
  }
}

// ============================================================
// 数据库初始化
// ============================================================
const initLoading = ref(false)
const initStatus = ref<InitStatus | null>(null)
const initMessage = ref('')
const initError = ref(false)

async function checkInitStatus() {
  try {
    initStatus.value = await getInitStatus()
  } catch {
    initStatus.value = { initialized: false, error: '无法连接后端服务' }
  }
}

async function handleInit() {
  startExecuting('database')
  initMessage.value = ''
  initError.value = false
  sqlLogs.value = []

  // 优先 SSE 实时推流
  abortFn = executeWithProgress('database',
    (event) => { sqlLogs.value.push(event) },
    async (error) => {
      // SSE 连接失败 → 显示错误日志 → 降级到同步 API
      sqlLogs.value.push({ phase: 'schema', index: 0, total: 0, statement: error, status: 'error', message: error, elapsed: 0, done: false })
      setTimeout(async () => {
        executing.value = false
        initLoading.value = true
        try {
          const res = await initDatabase()
          initMessage.value = res.message || '初始化完成'
          initError.value = !res.success
          await checkInitStatus()
        } catch (e: any) {
          initMessage.value = e?.message || '初始化失败'
          initError.value = true
        } finally {
          initLoading.value = false
        }
      }, 600) // 短暂延迟让用户看到 SSE 失败提示
    },
    async () => {
      executing.value = false
      await checkInitStatus()
    }
  )
}

onMounted(async () => {
  await checkInitStatus()
  // 系统配置开启时自动弹出数据维护面板
  if (configStore.dataPanelEnabled && initStatus.value) {
    showDataPanel.value = true
  }
})

// ============================================================
// 数据维护面板（种子数据重置等）
// ============================================================
const showDataPanel = ref(false)
const reseedLoading = ref(false)
const reseedMessage = ref('')
const reseedError = ref(false)

async function handleReseed() {
  startExecuting('seed')
  reseedMessage.value = ''
  reseedError.value = false
  sqlLogs.value = []

  // 优先 SSE 实时推流
  abortFn = executeWithProgress('seed',
    (event) => { sqlLogs.value.push(event) },
    async (error) => {
      // SSE 连接失败 → 显示错误日志 → 降级到同步 API
      sqlLogs.value.push({ phase: 'seed', index: 0, total: 0, statement: error, status: 'error', message: error, elapsed: 0, done: false })
      setTimeout(async () => {
        executing.value = false
        reseedLoading.value = true
        try {
          const res = await reseedData()
          reseedMessage.value = res.message || '种子数据已重置为默认值'
          reseedError.value = !res.success
          if (res.success) await checkInitStatus()
        } catch (e: any) {
          reseedMessage.value = e?.message || '重置失败'
          reseedError.value = true
        } finally {
          reseedLoading.value = false
        }
      }, 600)
    },
    async () => {
      executing.value = false
      await checkInitStatus()
    }
  )
}

const sqlLogs = ref<SqlProgressEvent[]>([])
const executing = ref(false)
const executingType = ref<'database' | 'seed' | null>(null)
let abortFn: (() => void) | null = null

function startExecuting(type: 'database' | 'seed') {
  // 中止之前的执行
  if (abortFn) { abortFn(); abortFn = null }
  executing.value = true
  executingType.value = type
  sqlLogs.value = []
  initMessage.value = ''
  initError.value = false
  reseedMessage.value = ''
  reseedError.value = false
}

function cancelExecution() {
  if (abortFn) { abortFn(); abortFn = null }
  executing.value = false
}

/** SQL 日志统计 */
const sqlStats = computed(() => {
  const logs = sqlLogs.value
  const success = logs.filter(l => l.status === 'success' && !l.done).length
  const errors = logs.filter(l => l.status === 'error').length
  const doneEvent = logs.find(l => l.done)
  const totalElapsed = doneEvent?.elapsed ?? 0
  return { success, errors, totalElapsed, done: !!doneEvent }
})

/** 当前执行阶段 */
const currentPhase = computed(() => {
  const lastRunning = [...sqlLogs.value].reverse().find(l => l.status === 'running')
  return lastRunning?.phase ?? 'seed'
})

const phaseLabel = computed(() => {
  if (executingType.value === 'seed') return '种子数据'
  if (currentPhase.value === 'schema') return 'Phase 1: 建表'
  return 'Phase 2: 种子数据'
})

function getTableStatusColor(count: number | undefined): string {
  if (count === undefined || count < 0) return '#f87171'
  if (count === 0) return '#fbbf24'
  return '#34d399'
}
</script>

<template>
  <div class="login-page">
    <component :is="designComponent" :loading="loading" @login="handleLogin" />

    <!-- 数据库初始化入口（固定在页面底部） -->
    <div class="init-bar">
      <div v-if="initStatus === null" class="init-item">
        <el-icon class="is-loading">
          <Loading />
        </el-icon>
        <span>检查数据库中...</span>
      </div>
      <div v-else-if="initStatus.initialized" class="init-item ready">
        <el-icon>
          <CircleCheckFilled />
        </el-icon>
        <span>数据库已就绪</span>
      </div>
      <div v-else class="init-item">
        <el-button :loading="initLoading" type="warning" size="small" @click="handleInit">
          初始化数据库
        </el-button>
        <span class="init-hint">首次使用请先初始化</span>
      </div>
      <p v-if="initMessage" class="init-msg" :class="{ 'is-error': initError }">
        {{ initMessage }}
      </p>
    </div>

    <!-- 演示登录入口 — 左下角隐式按钮，hover 显眼 -->
    <button
      v-if="initStatus?.initialized"
      class="demo-login-fab"
      title="演示账号快速登录"
      @click="handleLogin({ username: 'demo', password: 'demo123' })"
    >
      <el-icon :size="16">
        <UserFilled />
      </el-icon>
      <span class="fab-label">演示登录</span>
    </button>

    <!-- 数据维护入口 — 右下角隐式图标，hover 才显眼 -->
    <button
      v-if="initStatus?.initialized"
      class="data-panel-fab"
      title="数据维护"
      @click="showDataPanel = true"
    >
      <el-icon :size="18">
        <Setting />
      </el-icon>
      <span class="fab-label">数据维护</span>
    </button>

    <!-- ============================================================
         数据维护弹窗
         ============================================================ -->
    <Transition name="panel-fade">
      <div v-if="showDataPanel" class="data-panel-overlay" @click.self="showDataPanel = false">
        <div class="data-panel">
          <!-- 头部 -->
          <div class="panel-header">
            <div class="panel-header-icon">
              <el-icon :size="22">
                <Setting />
              </el-icon>
            </div>
            <div class="panel-header-text">
              <h2>数据维护</h2>
              <p>管理数据库种子数据，一键恢复或重新初始化</p>
            </div>
            <button class="panel-close" @click="showDataPanel = false">
              <el-icon :size="18">
                <Close />
              </el-icon>
            </button>
          </div>

          <!-- 连接失败 -->
          <div v-if="initStatus?.error" class="panel-banner banner-error">
            <el-icon :size="20">
              <WarningFilled />
            </el-icon>
            <div>
              <strong>数据库连接失败</strong>
              <p>{{ initStatus.error }}</p>
            </div>
          </div>

          <!-- 未初始化提示 -->
          <div v-else-if="!initStatus?.initialized" class="panel-banner banner-warn">
            <el-icon :size="20">
              <WarningFilled />
            </el-icon>
            <div>
              <strong>数据库未初始化</strong>
              <p>首次使用请先执行数据库初始化，建表并导入种子数据</p>
            </div>
          </div>

          <!-- 数据库状态卡片（已初始化时显示） -->
          <div class="panel-status" v-if="initStatus?.tables">
            <div class="status-title">
              <el-icon>
                <Odometer />
              </el-icon>
              <span>数据库状态</span>
            </div>
            <div class="status-grid">
              <div v-for="(count, table) in initStatus.tables" :key="table" class="status-cell">
                <span class="status-dot" :style="{ background: getTableStatusColor(count) }"></span>
                <span class="status-label">{{ table }}</span>
                <span class="status-count" :style="{ color: getTableStatusColor(count) }">
                  {{ count >= 0 ? count + ' 行' : '缺失' }}
                </span>
              </div>
            </div>
          </div>

          <!-- 操作按钮区 -->
          <div class="panel-actions">
            <!-- 初始化数据库（未初始化时高亮） -->
            <button class="action-card" :class="{ 'action-card-primary': !initStatus?.initialized }"
              :disabled="initLoading || executing" @click="handleInit">
              <div class="action-card-icon init-icon">
                <el-icon :size="24">
                  <UploadFilled />
                </el-icon>
              </div>
              <div class="action-card-info">
                <span class="action-card-title">初始化数据库</span>
                <span class="action-card-desc">
                  建表并导入种子数据（用户、角色、菜单、配置、字典）。首次部署或数据损坏时使用。
                </span>
              </div>
              <el-icon v-if="initLoading" class="is-loading" :size="20">
                <Loading />
              </el-icon>
              <el-icon v-else :size="20" class="action-arrow">
                <ArrowRight />
              </el-icon>
            </button>

            <!-- 重置种子数据（仅数据库已初始化时可用） -->
            <button class="action-card" :disabled="reseedLoading || executing || !initStatus?.initialized" @click="handleReseed">
              <div class="action-card-icon reseed-icon">
                <el-icon :size="24">
                  <RefreshRight />
                </el-icon>
              </div>
              <div class="action-card-info">
                <span class="action-card-title">重置种子数据</span>
                <span class="action-card-desc">
                  将用户、角色、菜单、配置、字典恢复为系统默认值。已有数据会被覆盖。
                </span>
              </div>
              <el-icon v-if="reseedLoading" class="is-loading" :size="20">
                <Loading />
              </el-icon>
              <el-icon v-else :size="20" class="action-arrow">
                <ArrowRight />
              </el-icon>
            </button>
          </div>

          <!-- ===== SQL 执行日志（SSE 实时推流） ===== -->
          <div v-if="executing" class="sql-log-panel">
            <div class="sql-log-header">
              <div class="sql-log-phase">
                <span class="phase-dot" :class="currentPhase === 'schema' ? 'phase-schema' : 'phase-seed'"></span>
                <strong>{{ phaseLabel }}</strong>
              </div>
              <div class="sql-log-progress">
                <span class="progress-count">{{ sqlStats.success + sqlStats.errors }}</span>
                <span v-if="sqlLogs.length > 0"> / {{ sqlLogs.find(l => l.status === 'running')?.total || sqlLogs[sqlLogs.length - 1]?.total || '?' }}</span>
              </div>
              <button class="sql-log-cancel" @click="cancelExecution">
                <el-icon :size="14"><Close /></el-icon> 取消
              </button>
            </div>

            <!-- 连接状态（无事件时） -->
            <div v-if="sqlLogs.length === 0" class="sql-log-connecting">
              <el-icon class="is-loading" :size="14"><Loading /></el-icon>
              <span>正在连接 SSE 实时推流...</span>
            </div>

            <!-- 日志列表 -->
            <div class="sql-log-list" v-else>
              <div v-for="(log, i) in sqlLogs" :key="i"
                class="sql-log-item"
                :class="{ 'is-running': log.status === 'running', 'is-error': log.status === 'error', 'is-done': log.done }"
              >
                <!-- 状态图标 -->
                <span class="sql-log-status">
                  <el-icon v-if="log.status === 'running'" class="is-loading" :size="14"><Loading /></el-icon>
                  <el-icon v-else-if="log.status === 'success'" :size="14" class="status-ok"><CircleCheckFilled /></el-icon>
                  <el-icon v-else-if="log.status === 'error'" :size="14" class="status-err"><CircleCloseFilled /></el-icon>
                </span>

                <!-- 阶段标签 -->
                <span class="sql-log-tag" :class="log.phase === 'schema' ? 'tag-schema' : 'tag-seed'">
                  {{ log.phase === 'schema' ? '建表' : '种子' }}
                </span>

                <!-- SQL 预览 -->
                <code class="sql-log-code">{{ log.statement }}</code>

                <!-- 耗时 -->
                <span v-if="log.elapsed > 0" class="sql-log-time">{{ log.elapsed }}ms</span>
              </div>
            </div>

            <!-- 完成统计 -->
            <div v-if="sqlStats.done" class="sql-log-summary">
              <el-icon :size="16" :style="{ color: sqlStats.errors > 0 ? '#f87171' : '#34d399' }">
                <CircleCheckFilled v-if="sqlStats.errors === 0" />
                <WarningFilled v-else />
              </el-icon>
              <span>
                完成：{{ sqlStats.success }} 成功
                <template v-if="sqlStats.errors > 0">，<span style="color:#f87171">{{ sqlStats.errors }} 失败</span></template>
                ，总耗时 {{ sqlStats.totalElapsed }}ms
              </span>
            </div>
          </div>

          <!-- 操作结果提示 -->
          <Transition name="msg-slide">
            <div v-if="reseedMessage && !executing" class="panel-msg" :class="{ 'is-error': reseedError }">
              <el-icon>
                <CircleCheckFilled v-if="!reseedError" />
                <CircleCloseFilled v-else />
              </el-icon>
              <span>{{ reseedMessage }}</span>
            </div>
          </Transition>

          <Transition name="msg-slide">
            <div v-if="initMessage && !executing" class="panel-msg" :class="{ 'is-error': initError }">
              <el-icon>
                <CircleCheckFilled v-if="!initError" />
                <CircleCloseFilled v-else />
              </el-icon>
              <span>{{ initMessage }}</span>
            </div>
          </Transition>

          <!-- 底部提示 -->
          <div class="panel-footer">
            <el-icon :size="14">
              <WarningFilled />
            </el-icon>
            <span>重置操作会刷新所有种子数据，自定义数据将丢失，请谨慎操作</span>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<style scoped>
.login-page {
  position: relative;
  width: 100%;
  min-height: 100vh;
}

/* 底部初始化栏 */
.init-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  z-index: 100;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--space-3);
  padding: var(--space-3) var(--space-4);
  background: rgba(0, 0, 0, 0.75);
  backdrop-filter: blur(8px);
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.init-item {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  color: rgba(255, 255, 255, 0.85);
  font-size: var(--font-size-sm);
}

.init-item.ready {
  color: #34d399;
}

.init-hint {
  color: rgba(255, 255, 255, 0.5);
  font-size: var(--font-size-xs);
}

.init-msg {
  margin: 0;
  color: #34d399;
  font-size: var(--font-size-xs);
  max-width: 360px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.init-msg.is-error {
  color: #f87171;
}

/* 数据维护浮动按钮 — 右下角隐式图标 */
.data-panel-fab {
  position: fixed;
  bottom: 70px;
  right: 20px;
  z-index: 101;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px;
  border: none;
  border-radius: 8px;
  background: transparent;
  color: rgba(255, 255, 255, 0.15);
  font-size: 11px;
  font-family: inherit;
  cursor: pointer;
  transition: all 0.35s ease;
  white-space: nowrap;
}

.data-panel-fab .fab-label {
  opacity: 0;
  transform: translateX(-4px);
  transition: all 0.35s ease;
  font-size: 11px;
  letter-spacing: 0.04em;
}

.data-panel-fab:hover {
  color: rgba(255, 255, 255, 0.7);
}

.data-panel-fab:hover .fab-label {
  opacity: 1;
  transform: translateX(0);
}

/* 演示登录浮动按钮 — 左下角隐式图标 */
.demo-login-fab {
  position: fixed;
  bottom: 70px;
  left: 20px;
  z-index: 101;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 8px;
  border: none;
  border-radius: 8px;
  background: transparent;
  color: rgba(255, 255, 255, 0.15);
  font-size: 11px;
  font-family: inherit;
  cursor: pointer;
  transition: all 0.35s ease;
  white-space: nowrap;
}

.demo-login-fab .fab-label {
  opacity: 0;
  transform: translateX(-4px);
  transition: all 0.35s ease;
  font-size: 11px;
  letter-spacing: 0.04em;
}

.demo-login-fab:hover {
  color: rgba(52, 211, 153, 0.8);
}

.demo-login-fab:hover .fab-label {
  opacity: 1;
  transform: translateX(0);
}

/* ============================================================
   数据维护弹窗
   ============================================================ */
.data-panel-overlay {
  position: fixed;
  inset: 0;
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.55);
  backdrop-filter: blur(6px);
  -webkit-backdrop-filter: blur(6px);
  padding: var(--space-4);
}

.data-panel {
  width: 100%;
  max-width: 560px;
  max-height: 88vh;
  overflow-y: auto;
  background: linear-gradient(160deg, rgba(255, 255, 255, 0.06) 0%, rgba(255, 255, 255, 0.03) 100%);
  background-color: rgba(18, 20, 24, 0.96);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  box-shadow:
    0 32px 80px rgba(0, 0, 0, 0.45),
    0 0 0 1px rgba(255, 255, 255, 0.04) inset;
  padding: var(--space-6);
  /* 细滚动条 */
  scrollbar-width: thin;
  scrollbar-color: rgba(255, 255, 255, 0.12) transparent;
}

/* Webkit 细滚动条（Chrome/Edge） */
.data-panel::-webkit-scrollbar {
  width: 5px;
}

.data-panel::-webkit-scrollbar-track {
  background: transparent;
  margin: 8px 0;
}

.data-panel::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.12);
  border-radius: 3px;
}

.data-panel::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.22);
}

/* ---- 头部 ---- */
.panel-header {
  display: flex;
  align-items: flex-start;
  gap: var(--space-4);
  margin-bottom: var(--space-6);
}

.panel-header-icon {
  width: 44px;
  height: 44px;
  border-radius: 14px;
  background: linear-gradient(135deg, var(--color-primary-20, rgba(59, 130, 246, 0.2)), var(--color-primary-10, rgba(59, 130, 246, 0.12)));
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-primary, #a8a2ff);
  flex-shrink: 0;
}

.panel-header-text h2 {
  margin: 0 0 2px;
  font-size: var(--font-size-xl);
  font-weight: 700;
  color: rgba(255, 255, 255, 0.92);
  letter-spacing: -0.01em;
}

.panel-header-text p {
  margin: 0;
  font-size: var(--font-size-sm);
  color: rgba(255, 255, 255, 0.45);
}

.panel-close {
  margin-left: auto;
  width: 36px;
  height: 36px;
  border-radius: 10px;
  border: 1px solid rgba(255, 255, 255, 0.08);
  background: rgba(255, 255, 255, 0.04);
  color: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  flex-shrink: 0;
}

.panel-close:hover {
  background: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.9);
}

/* ---- 状态横幅 ---- */
.panel-banner {
  display: flex;
  align-items: flex-start;
  gap: var(--space-3);
  padding: var(--space-4);
  border-radius: 14px;
  margin-bottom: var(--space-5);
  line-height: 1.5;
}

.panel-banner strong {
  display: block;
  font-size: var(--font-size-sm);
  margin-bottom: 2px;
}

.panel-banner p {
  margin: 0;
  font-size: var(--font-size-xs);
  opacity: 0.8;
}

.banner-error {
  background: rgba(248, 113, 113, 0.12);
  border: 1px solid rgba(248, 113, 113, 0.2);
  color: #f87171;
}

.banner-warn {
  background: rgba(251, 191, 36, 0.1);
  border: 1px solid rgba(251, 191, 36, 0.18);
  color: #fbbf24;
}

/* ---- 状态卡片 ---- */
.panel-status {
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 14px;
  padding: var(--space-4);
  margin-bottom: var(--space-5);
}

.status-title {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  font-size: var(--font-size-xs);
  font-weight: 600;
  color: rgba(255, 255, 255, 0.45);
  text-transform: uppercase;
  letter-spacing: 0.06em;
  margin-bottom: var(--space-3);
}

.status-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 6px;
}

.status-cell {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 10px 6px;
  background: rgba(255, 255, 255, 0.03);
  border-radius: 10px;
  border: 1px solid rgba(255, 255, 255, 0.04);
  transition: background 0.2s;
}

.status-cell:hover {
  background: rgba(255, 255, 255, 0.06);
}

.status-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  flex-shrink: 0;
  margin-bottom: 1px;
}

.status-label {
  font-size: 10px;
  color: rgba(255, 255, 255, 0.45);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 100%;
  text-align: center;
}

.status-count {
  font-size: 13px;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
  line-height: 1;
}

/* ---- 操作卡片 ---- */
.panel-actions {
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
  margin-bottom: var(--space-4);
}

.action-card {
  display: flex;
  align-items: center;
  gap: var(--space-4);
  width: 100%;
  padding: var(--space-4);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.03);
  color: inherit;
  cursor: pointer;
  transition: all 0.25s ease;
  text-align: left;
  font-family: inherit;
}

.action-card:hover:not(:disabled) {
  background: rgba(255, 255, 255, 0.06);
  border-color: rgba(255, 255, 255, 0.12);
  transform: translateX(4px);
}

.action-card:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 主操作高亮卡片（未初始化时初始化按钮突出） */
.action-card-primary {
  border-color: var(--color-success-30, rgba(52, 211, 153, 0.3));
  background: var(--color-success-08, rgba(52, 211, 153, 0.08));
}

.action-card-primary:hover:not(:disabled) {
  border-color: var(--color-success-50, rgba(52, 211, 153, 0.5));
  background: var(--color-success-14, rgba(52, 211, 153, 0.14));
}

.action-card-icon {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.reseed-icon {
  background: linear-gradient(135deg, var(--color-warning-20, rgba(251, 191, 36, 0.2)), var(--color-warning-10, rgba(245, 158, 11, 0.1)));
  color: var(--color-warning, #fbbf24);
}

.init-icon {
  background: linear-gradient(135deg, var(--color-success-20, rgba(52, 211, 153, 0.2)), var(--color-success-10, rgba(16, 185, 129, 0.1)));
  color: var(--color-success, #34d399);
}

.action-card-info {
  flex: 1;
  min-width: 0;
}

.action-card-title {
  display: block;
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: rgba(255, 255, 255, 0.88);
  margin-bottom: 2px;
}

.action-card-desc {
  display: block;
  font-size: var(--font-size-xs);
  color: rgba(255, 255, 255, 0.4);
  line-height: 1.5;
}

.action-arrow {
  color: rgba(255, 255, 255, 0.25);
  flex-shrink: 0;
  transition: all 0.2s;
}

.action-card:hover:not(:disabled) .action-arrow {
  color: rgba(255, 255, 255, 0.6);
  transform: translateX(3px);
}

/* ---- 操作结果 ---- */
.panel-msg {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  padding: var(--space-3) var(--space-4);
  border-radius: 10px;
  font-size: var(--font-size-sm);
  background: rgba(52, 211, 153, 0.12);
  color: #34d399;
  margin-bottom: var(--space-4);
}

.panel-msg.is-error {
  background: rgba(248, 113, 113, 0.12);
  color: #f87171;
}

/* ---- 底部警告 ---- */
.panel-footer {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  padding: var(--space-3);
  border-radius: 10px;
  background: var(--color-warning-08, rgba(251, 191, 36, 0.08));
  border: 1px solid var(--color-warning-15, rgba(251, 191, 36, 0.12));
  color: var(--color-warning, #fbbf24);
  font-size: var(--font-size-xs);
  line-height: 1.5;
  opacity: 0.85;
}

/* ---- 过渡动画 ---- */
.panel-fade-enter-active,
.panel-fade-leave-active {
  transition: opacity 0.25s ease;
}

.panel-fade-enter-active .data-panel,
.panel-fade-leave-active .data-panel {
  transition: transform 0.25s ease, opacity 0.25s ease;
}

.panel-fade-enter-from,
.panel-fade-leave-to {
  opacity: 0;
}

.panel-fade-enter-from .data-panel {
  transform: translateY(24px) scale(0.97);
  opacity: 0;
}

.panel-fade-leave-to .data-panel {
  transform: translateY(-12px) scale(0.98);
  opacity: 0;
}

.msg-slide-enter-active,
.msg-slide-leave-active {
  transition: all 0.25s ease;
}

.msg-slide-enter-from,
.msg-slide-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}

/* ============================================================
   SQL 执行日志面板（暗色终端风格）
   ============================================================ */
.sql-log-panel {
  margin-bottom: var(--space-4);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 12px;
  overflow: hidden;
  background: rgba(0, 0, 0, 0.35);
}

/* ---- 头部 ---- */
.sql-log-header {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  padding: var(--space-2) var(--space-4);
  background: rgba(255, 255, 255, 0.03);
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.sql-log-phase {
  display: flex;
  align-items: center;
  gap: 6px;
  flex: 1;
  font-size: var(--font-size-xs);
  color: rgba(255, 255, 255, 0.7);
}

.phase-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  flex-shrink: 0;
}

.phase-dot.phase-schema {
  background: #60a5fa;
  box-shadow: 0 0 6px rgba(96, 165, 250, 0.5);
}

.phase-dot.phase-seed {
  background: #fbbf24;
  box-shadow: 0 0 6px rgba(251, 191, 36, 0.5);
}

.sql-log-progress {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.4);
  font-variant-numeric: tabular-nums;
}

.progress-count {
  color: rgba(255, 255, 255, 0.7);
  font-weight: 600;
}

.sql-log-cancel {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  border: 1px solid rgba(248, 113, 113, 0.25);
  border-radius: 6px;
  background: rgba(248, 113, 113, 0.1);
  color: #f87171;
  font-size: 11px;
  font-family: inherit;
  cursor: pointer;
  transition: all 0.2s;
}

.sql-log-cancel:hover {
  background: rgba(248, 113, 113, 0.2);
  border-color: rgba(248, 113, 113, 0.4);
}

/* ---- 连接状态 ---- */
.sql-log-connecting {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  padding: var(--space-4);
  font-size: var(--font-size-xs);
  color: rgba(255, 255, 255, 0.4);
  justify-content: center;
}
.sql-log-connecting .is-loading {
  color: #60a5fa;
}

/* ---- 日志列表 ---- */
.sql-log-list {
  max-height: 220px;
  overflow-y: auto;
  padding: var(--space-2) 0;
}

.sql-log-list::-webkit-scrollbar {
  width: 4px;
}

.sql-log-list::-webkit-scrollbar-track {
  background: transparent;
}

.sql-log-list::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 2px;
}

.sql-log-item {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  padding: 4px var(--space-4);
  font-size: 11px;
  transition: background 0.15s;
}

.sql-log-item:hover {
  background: rgba(255, 255, 255, 0.02);
}

.sql-log-item.is-running {
  background: rgba(96, 165, 250, 0.06);
}

.sql-log-item.is-error {
  background: rgba(248, 113, 113, 0.08);
}

.sql-log-item.is-done {
  opacity: 0.5;
}

/* ---- 状态图标 ---- */
.sql-log-status {
  width: 16px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.sql-log-status .is-loading {
  color: #60a5fa;
}

.status-ok {
  color: #34d399;
}

.status-err {
  color: #f87171;
}

/* ---- 阶段标签 ---- */
.sql-log-tag {
  flex-shrink: 0;
  padding: 1px 5px;
  border-radius: 3px;
  font-size: 10px;
  font-weight: 600;
  text-transform: uppercase;
}

.tag-schema {
  background: rgba(96, 165, 250, 0.15);
  color: #60a5fa;
}

.tag-seed {
  background: rgba(251, 191, 36, 0.15);
  color: #fbbf24;
}

/* ---- SQL 预览 ---- */
.sql-log-code {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-family: 'SF Mono', 'Fira Code', 'Consolas', monospace;
  font-size: 10px;
  color: rgba(255, 255, 255, 0.5);
}

.is-running .sql-log-code {
  color: rgba(255, 255, 255, 0.65);
}

/* ---- 耗时 ---- */
.sql-log-time {
  flex-shrink: 0;
  width: 44px;
  text-align: right;
  font-size: 10px;
  font-variant-numeric: tabular-nums;
  color: rgba(255, 255, 255, 0.3);
}

/* ---- 完成统计 ---- */
.sql-log-summary {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  padding: var(--space-2) var(--space-4);
  border-top: 1px solid rgba(255, 255, 255, 0.05);
  background: rgba(255, 255, 255, 0.02);
  font-size: var(--font-size-xs);
  color: rgba(255, 255, 255, 0.55);
}
</style>
