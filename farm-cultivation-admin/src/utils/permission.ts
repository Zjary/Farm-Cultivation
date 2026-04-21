import { useUserStore } from '@/store/user'
import type { App, DirectiveBinding } from 'vue'

/**
 * 按钮级权限控制指令：v-hasPermi="['system:user:add']"
 * 用于判断当前用户是否具有指定的权限标识
 */
export default (app: App) => {
  app.directive('hasPermi', {
    mounted(el: HTMLElement, binding: DirectiveBinding) {
      const { value } = binding
      const userStore = useUserStore()
      const all_permission = "*:*:*" // 万能权限标识
      const permissions = userStore.permissions || []

      if (value && value instanceof Array && value.length > 0) {
        const permissionFlag = value

        // 检查用户是否具有权限：匹配 permissions 列表中的标识
        const hasPermissions = permissions.some(permission => {
          return all_permission === permission || permissionFlag.includes(permission)
        })

        // 如果没有权限，则从 DOM 中移除该元素
        if (!hasPermissions) {
          el.parentNode && el.parentNode.removeChild(el)
        }
      } else {
        throw new Error(`请指定权限标识，如 v-hasPermi="['system:user:add']"`)
      }
    }
  })
}
