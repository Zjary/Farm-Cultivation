import { defineStore } from 'pinia'
import { ref } from 'vue'
import { constantRoutes } from '@/router'
import type { RouteRecordRaw } from 'vue-router'

/**
 * 权限状态管理：基于后端返回的权限信息生成动态路由菜单
 */
export const usePermissionStore = defineStore('permission', () => {
  // 当前用户可访问的动态路由（包含基础固定路由）
  const routes = ref<RouteRecordRaw[]>([])
  // 后端返回的原始菜单数据
  const addRoutes = ref<RouteRecordRaw[]>([])

  /**
   * 生成路由：通常根据后端返回的角色或权限标识过滤动态路由
   * @param roles 角色列表
   */
  function generateRoutes(_roles: string[]) {
    return new Promise<RouteRecordRaw[]>((resolve) => {
      // 示例演示：如果用户是 admin，则授予所有权限（这里通常需要从后端获取动态路由列表）
      let accessedRoutes: RouteRecordRaw[] = []
      
      // 此处逻辑通常为递归后端返回的菜单树，转换成前端 RouteRecordRaw 格式
      // 这里简化处理，默认所有动态路由均可访问，实际应根据 roles/permissions 过滤
      
      // 合并固定路由和动态路由
      routes.value = constantRoutes.concat(accessedRoutes)
      addRoutes.value = accessedRoutes
      resolve(accessedRoutes)
    })
  }

  return {
    routes,
    addRoutes,
    generateRoutes,
  }
})
