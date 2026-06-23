import request from '@/utils/request'

interface TableCounts {
  sys_user: number
  sys_role: number
  sys_user_role: number
  sys_menu: number
  sys_role_menu: number
  sys_config: number
  sys_dict: number
}

export interface InitStatus {
  initialized: boolean
  hasData: boolean
  ready: boolean
  tables?: TableCounts
  error?: string
}

interface InitResult {
  success: boolean
  message: string
  elapsed?: string
  statements?: number
  ddl?: number
  dml?: number
}

/** 查询数据库初始化状态（含各表行数） */
export function getInitStatus(): Promise<InitStatus> {
  return request.get('/init/status')
}

/** 一键初始化数据库（建表 + 种子数据）—— 同步版本，降级用 */
export function initDatabase(): Promise<InitResult> {
  return request.post('/init/database')
}

/** 仅重新导入种子数据（不重建表）—— 同步版本，降级用 */
export function reseedData(): Promise<InitResult> {
  return request.post('/init/seed')
}

// ============================================================
// SSE 实时进度
// ============================================================

/** SQL 执行进度事件（SSE 推送的每条消息） */
export interface SqlProgressEvent {
  phase: string       // "schema" | "seed"
  index: number       // 当前语句序号（1-based）
  total: number       // 本阶段总语句数
  statement: string   // SQL 语句预览（前80字符）
  status: 'running' | 'success' | 'error'
  message?: string    // 错误信息（仅 error 时有值）
  elapsed: number     // 本条语句耗时（ms）
  done: boolean       // 最后一条事件为 true
}

/**
 * SSE 实时执行数据库初始化/种子数据
 * @param type 'database'（建表+种子）或 'seed'（仅种子）
 * @param onProgress 每条 SQL 事件回调
 * @param onError SSE 连接失败回调
 * @param onComplete 所有事件完成回调
 * @returns abort 函数，调用可取消执行
 */
export function executeWithProgress(
  type: 'database' | 'seed',
  onProgress: (event: SqlProgressEvent) => void,
  onError: (error: string) => void,
  onComplete: () => void,
): () => void {
  const controller = new AbortController()

  fetch(`/api/init/execute?type=${type}`, {
    signal: controller.signal,
    headers: { Accept: 'text/event-stream' },
  })
    .then(async (response) => {
      if (!response.ok) {
        onError(`服务器错误: ${response.status} ${response.statusText}`)
        return
      }
      const reader = response.body?.getReader()
      if (!reader) {
        onError('浏览器不支持流式读取')
        return
      }

      const decoder = new TextDecoder()
      let buffer = ''

      try {
        while (true) {
          const { done, value } = await reader.read()
          if (done) break

          buffer += decoder.decode(value, { stream: true })

          // SSE 格式: "data: {...}\n\n"
          const parts = buffer.split('\n\n')
          buffer = parts.pop() || ''

          for (const part of parts) {
            const line = part.replace(/^data: /, '').trim()
            if (!line) continue
            try {
              const event: SqlProgressEvent = JSON.parse(line)
              onProgress(event)
              if (event.done) {
                onComplete()
                return
              }
            } catch {
              // JSON 解析失败，跳过（可能是心跳注释行）
            }
          }
        }
        // reader 正常结束（流关闭）
        onComplete()
      } catch (err: any) {
        if (err.name !== 'AbortError') {
          onError(err.message || '流读取失败')
        }
      }
    })
    .catch((err) => {
      if (err.name !== 'AbortError') {
        onError(err.message || '网络连接失败，请检查后端服务')
      }
    })

  return () => controller.abort()
}
