import type { App } from 'vue'
import { vPermission } from './permission'

/** 注册全局自定义指令 */
export function registerDirectives(app: App) {
  app.directive('permission', vPermission)
}
