import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, getInfo as getInfoApi, getUser } from '@/api/user'

/**
 * 用户状态存储仓库，管理登录 Token 和用户信息
 */
export const useUserStore = defineStore('user', () => {
  // 从本地存储中初始化 Token，实现刷新页面后依然保持登录状态
  const token = ref<string>(localStorage.getItem('token') || '')
  const userId = ref<number>(0)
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
      console.log('登录接口返回数据:', response)
      console.log('response类型:', typeof response)
      console.log('response.data:', response.data)
      
      // 成功登录后保存 Token 到内存和本地存储
      const newToken = response.token || response.data?.token || response.data?.data?.token || ''
      token.value = newToken
      localStorage.setItem('token', newToken)
      console.log('保存token:', newToken)
      
      // 保存用户ID，支持多种数据结构
      const userData = response.data || response.data?.data || response
      console.log('userData:', userData)
      const tokenUserId = /^mock_token_(\d+)$/.exec(newToken)?.[1]
      const savedUserId = userData.userId || userData.user_id || userData.id || userData.data?.userId || tokenUserId
      console.log('尝试保存userId:', savedUserId)
      
      if (savedUserId) {
        userId.value = savedUserId
        localStorage.setItem('userId', savedUserId.toString())
        console.log('成功保存用户ID:', savedUserId)
      } else {
        console.warn('无法从登录响应中获取userId，将在getInfo中获取')
      }
      
      return response
    } catch (error) {
      console.error('登录失败:', error)
      return Promise.reject(error)
    }
  }

  /**
   * 获取用户信息：获取当前登录用户的姓名、角色和权限标识
   */
  async function getInfo() {
    try {
      // 如果 userId 为 0，说明登录时没有保存 userId，需要从 localStorage 获取
      if (userId.value === 0) {
        const storedUserId = localStorage.getItem('userId')
        if (storedUserId) {
          userId.value = parseInt(storedUserId)
        }
      }
      
      if (!userId.value) {
        const currentUser: any = await getInfoApi()
        const current = currentUser?.user || currentUser?.data?.user || currentUser || {}
        const currentUserId = current.userId || current.user_id || current.id
        if (currentUserId) {
          userId.value = Number(currentUserId)
          localStorage.setItem('userId', String(currentUserId))
        } else {
          throw new Error('缺少用户ID，无法获取用户信息')
        }
      }

      const res: any = await getUser(userId.value)
      const user = res.user || res || {}
      name.value = user.username || user.userName || ''
      avatar.value = user.avatar || ''
      
      // 保存 userId
      if (user.userId) {
        userId.value = user.userId
        localStorage.setItem('userId', user.userId.toString())
      }
      
      // 解析角色数据
      let roleData = res.roles || []
      
      // 如果 API 没有返回角色数据，根据用户名或备注判断角色
      if (roleData.length === 0) {
        const username = user.username || ''
        const remark = user.remark || ''
        
        // 优先使用用户名判断角色，避免备注误判
        if (username === 'admin' || username === 'admin' || remark.includes('超级管理员')) {
          roleData = ['admin']
        } else if (remark.includes('农场主')) {
          roleData = ['owner']
        } else if (remark.includes('农事员')) {
          roleData = ['worker']
        } else if (remark.includes('质检员')) {
          roleData = ['inspector']
        } else {
          roleData = ['worker'] // 默认为农事员
        }
      } else {
        roleData = roleData.map((r: any) => r.roleKey || r.role_name || r)
      }
      
      roles.value = roleData
      
      // 根据角色生成菜单权限列表，侧边栏会按这些权限过滤目录和页面
      permissions.value = generatePermissionsByRole(roles.value)
      
      console.log('用户信息:', { name: name.value, roles: roles.value, permissions: permissions.value })
      return res
    } catch (error) {
      return Promise.reject(error)
    }
  }
  
  /**
   * 根据角色生成权限列表
   */
  function generatePermissionsByRole(roleList: string[]) {
    const rolePermissionMap: Record<string, string[]> = {
      admin: ['*:*:*'],
      owner: [
        'dashboard:overview:list',
        'dashboard:board:list',
        'base:plot:list',
        'base:plot:add',
        'base:plot:edit',
        'base:plot:remove',
        'base:crop:list',
        'base:crop:add',
        'base:crop:edit',
        'base:crop:remove',
        'base:employee:list',
        'plant:plan:list',
        'plant:audit:list',
        'plant:change:list',
        'input:catalog:list',
        'input:category:list',
        'input:supplier:list',
        'input:inventory:list',
        'input:stockRecord:list',
        'input:usage:list',
        'task:info:list',
        'task:execution:list',
        'task:inspection:list',
        'task:anomaly:list',
        'trace:record:list',
        'trace:report:list',
        'trace:record:generate',
        'file:file:list',
        'file:bizLink:list'
      ],
      worker: [
        'dashboard:overview:list',
        'dashboard:board:list',
        'plant:plan:list',
        'input:catalog:list',
        'input:inventory:list',
        'input:stockRecord:list',
        'input:usage:list',
        'task:info:list',
        'task:execution:list',
        'task:anomaly:list',
        'file:file:list'
      ],
      inspector: [
        'dashboard:overview:list',
        'dashboard:board:list',
        'plant:plan:list',
        'task:info:list',
        'task:execution:list',
        'task:inspection:list',
        'task:anomaly:list',
        'trace:record:list',
        'trace:report:list',
        'trace:record:generate',
        'file:file:list'
      ]
    }

    const permissionSet = new Set<string>()
    roleList.forEach((role) => {
      const roleKey = String(role)
      const rolePermissions = rolePermissionMap[roleKey] || []
      rolePermissions.forEach((permission) => permissionSet.add(permission))
    })

    return Array.from(permissionSet)
  }

  /**
   * 退出登录：清除本地存储和内存中的 Token
   */
  async function logout() {
    // 清除本地存储和内存中的 Token 信息
    token.value = ''
    userId.value = 0
    roles.value = []
    permissions.value = []
    localStorage.removeItem('token')
    localStorage.removeItem('userId')
  }

  /**
   * 重置 Token：用于处理鉴权失败后的强制登出
   */
  function resetToken() {
    token.value = ''
    userId.value = 0
    roles.value = []
    permissions.value = []
    localStorage.removeItem('token')
  }

  return {
    token,
    userId,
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
