import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, getInfo as getInfoApi } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem('token') || '')
  const userId = ref<number>(0)
  const name = ref<string>('')
  const avatar = ref<string>('')
  const roles = ref<string[]>([])
  const permissions = ref<string[]>([])
  const menuTree = ref<any[]>([])
  /** 菜单版本号，变更后强制侧边栏重新渲染 */
  const menuRevision = ref(0)

  async function login(loginForm: any) {
    try {
      const response: any = await loginApi(loginForm)
      const newToken = response.token || response.data?.token || ''
      token.value = newToken
      localStorage.setItem('token', newToken)

      const tokenUserId = /^mock_token_(\d+)$/.exec(newToken)?.[1]
      const savedUserId = response.userId || tokenUserId
      if (savedUserId) {
        userId.value = Number(savedUserId)
        localStorage.setItem('userId', String(savedUserId))
      }

      return response
    } catch (error) {
      return Promise.reject(error)
    }
  }

  function applyUserInfo(res: any) {
    const user = res?.user || res || {}
    name.value = user.username || user.userName || ''
    avatar.value = user.avatar || ''

    if (user.userId) {
      userId.value = Number(user.userId)
      localStorage.setItem('userId', String(user.userId))
    }

    const roleData = Array.isArray(res?.roles) ? res.roles : []
    roles.value = roleData.map((r: any) => (typeof r === 'string' ? r : r.roleKey || r.role_name || r))

    const permData = Array.isArray(res?.permissions) ? res.permissions : []
    permissions.value = permData.length > 0 ? permData : generatePermissionsByRole(roles.value)

    menuTree.value = Array.isArray(res?.menus) ? JSON.parse(JSON.stringify(res.menus)) : []
    menuRevision.value += 1
  }

  async function getInfo(force = false) {
    try {
      if (!force && roles.value.length > 0 && menuTree.value.length > 0) {
        return {
          user: { userId: userId.value, username: name.value },
          roles: roles.value,
          permissions: permissions.value,
          menus: menuTree.value
        }
      }

      const res: any = await getInfoApi()
      applyUserInfo(res)
      return res
    } catch (error) {
      return Promise.reject(error)
    }
  }

  async function refreshPermissions() {
    roles.value = []
    permissions.value = []
    menuTree.value = []
    return getInfo(true)
  }

  function generatePermissionsByRole(roleList: string[]) {
    const rolePermissionMap: Record<string, string[]> = {
      admin: ['*:*:*'],
      owner: [
        'dashboard:overview:list',
        'dashboard:board:list',
        'base:plot:list',
        'base:crop:list',
        'base:employee:list',
        'plant:plan:list',
        'plant:audit:list',
        'plant:change:list',
        'plant:harvest:list',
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
        'file:bizLink:list',
        'system:user:list',
        'system:role:list',
        'system:menu:list'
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
      const rolePermissions = rolePermissionMap[String(role)] || []
      rolePermissions.forEach((permission) => permissionSet.add(permission))
    })
    return Array.from(permissionSet)
  }

  async function logout() {
    token.value = ''
    userId.value = 0
    roles.value = []
    permissions.value = []
    menuTree.value = []
    menuRevision.value = 0
    localStorage.removeItem('token')
    localStorage.removeItem('userId')
  }

  function resetToken() {
    token.value = ''
    userId.value = 0
    roles.value = []
    permissions.value = []
    menuTree.value = []
    menuRevision.value = 0
    localStorage.removeItem('token')
  }

  return {
    token,
    userId,
    name,
    avatar,
    roles,
    permissions,
    menuTree,
    menuRevision,
    login,
    getInfo,
    refreshPermissions,
    logout,
    resetToken,
  }
})
