import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, logout as logoutApi, getInfo as getInfoApi } from '@/api/user'

/**
 * 用户状态存储仓库，管理登录 Token 和用户信息
 */
export const useUserStore = defineStore('user', () => {
  // 从本地存储中初始化 Token，实现刷新页面后依然保持登录状态
  const token = ref<string>(localStorage.getItem('token') || '')
  const name = ref<string>('')
  const avatar = ref<string>('')
  const roles = ref<string[]>([])
  const permissions = ref<string[]>([])

  /**
   * 登录逻辑：调用后端接口并保存 JWT Token
   * @param loginForm 登录表单数据
   */
  async function login(loginForm: any) {
    try {
      // 调用后端登录接口，后端应返回包含 token 的数据
      const response: any = await loginApi(loginForm)
      // 成功登录后保存 Token 到内存和本地存储
      const newToken = response.token || response.data?.token || ''
      token.value = newToken
      localStorage.setItem('token', newToken)
      return response
    } catch (error) {
      return Promise.reject(error)
    }
  }

  /**
   * 获取用户信息：获取当前登录用户的姓名、角色和权限标识
   */
  async function getInfo() {
    try {
      const res: any = await getInfoApi()
      const user = res.user || {}
      name.value = user.username || user.userName || ''
      avatar.value = user.avatar || ''
      roles.value = res.roles || []
      permissions.value = res.permissions || []
      return res
    } catch (error) {
      return Promise.reject(error)
    }
  }

  /**
   * 退出登录：清除本地存储和内存中的 Token
   */
  async function logout() {
    try {
      // 通知后端注销 Token（如有必要）
      await logoutApi()
    } finally {
      // 无论后端是否成功注销，前端都应清除本地 Token 信息
      token.value = ''
      roles.value = []
      permissions.value = []
      localStorage.removeItem('token')
    }
  }

  /**
   * 重置 Token：用于处理鉴权失败后的强制登出
   */
  function resetToken() {
    token.value = ''
    roles.value = []
    permissions.value = []
    localStorage.removeItem('token')
  }

  return {
    token,
    name,
    avatar,
    roles,
    permissions,
    login,
    getInfo,
    logout,
    resetToken,
  }
})
