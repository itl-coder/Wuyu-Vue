import type { Directive, DirectiveBinding } from 'vue'
import { useUserStore } from '@/stores/modules/user'

/**
 * v-permission 按钮级权限指令
 * 用法: <el-button v-permission="'system:user:add'">新增</el-button>
 */
export const vPermission: Directive = {
  mounted(el: HTMLElement, binding: DirectiveBinding<string>) {
    const required = binding.value
    if (!required) return

    const userStore = useUserStore()
    const permissions = userStore.permissions as string[]

    // 超级管理员通配符：拥有所有权限，跳过删除
    if (permissions.includes('*') || permissions.includes('*:*:*')) return

    if (!permissions.includes(required)) {
      el.parentNode?.removeChild(el)
    }
  },
}
