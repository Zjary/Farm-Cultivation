import { useUserStore } from '@/store/user'
import type { App, DirectiveBinding } from 'vue'

/**
 * 按钮级权限控制指令：v-hasPermi="['system:user:add']"
 * 用于判断当前用户是否具有指定的权限标识
 */
export default (app: App) => {
  app.directive('hasPermi', {
    mounted(el: HTMLElement, binding: DirectiveBinding) {
      checkPermission(el, binding)
    },
    updated(el: HTMLElement, binding: DirectiveBinding) {
      checkPermission(el, binding)
    }
  })
}

function checkPermission(el: HTMLElement, binding: DirectiveBinding) {
  const userStore = useUserStore()
  const requiredPermissions = binding.value

  if (!Array.isArray(requiredPermissions) || !requiredPermissions.length) {
    return
  }

  const hasPermission = userStore.permissions.includes('*:*:*') ||
    requiredPermissions.some(permission => userStore.permissions.includes(permission))

  if (!hasPermission) {
    el.parentNode?.removeChild(el)
  }
}