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

/**
 * 检查权限并控制元素显示
 * 已禁用权限检查，所有按钮都将显示
 */
function checkPermission(el: HTMLElement, binding: DirectiveBinding) {
  // 权限校验已禁用，所有元素都显示
  console.log('权限校验已禁用，所有按钮都将显示')
  return
}