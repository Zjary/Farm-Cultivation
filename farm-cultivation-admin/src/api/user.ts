import request from '@/utils/request'

/**
 * 登录接口：通过用户名和密码登录并获取 JWT Token--using
 * @param data 登录表单数据
 */
export function login(data: any) {
  return request({
    url: '/user/login',
    method: 'post',
    data: data
  })
}

/**
 * 获取当前登录用户信息：包括用户详情、角色和权限标识--using
 */
export function getInfo(params: any) {
  return request({
    url: '/user/user/' + params.userId,
    method: 'get'
  })
}

/**
 * 退出登录接口：请求后端注销当前 Token
 */
export function logout() {
  return request({
    url: '/logout',
    method: 'post'
  })
}

/**
 * 注册接口：新用户注册
 * @param data 注册表单数据
 */
export function register(data: any) {
  return request({
    url: '/user/user/register',
    method: 'post',
    data: data
  })
}

/**
 * 获取验证码：通常为图形验证码
 */
export function getCaptcha() {
  return request({
    url: '/captcha',
    method: 'get'
  })
}

/**
 * 分页查询用户列表--using
 * @param query 查询参数（用户名、手机号、状态、分页等）
 */
export function listUser(query: any) {
  return request({
    url: '/user/user/list',
    method: 'get',
    params: query
  })
}

/**
 * 获取用户详细信息--using
 * @param userId 用户ID
 */
export function getUser(userId: number) {
  return request({
    url: '/user/user/' + userId,
    method: 'get'
  })
}

/**
 * 新增用户--using
 * @param data 用户表单数据
 */
export function addUser(data: any) {
  return request({
    url: '/user/user',
    method: 'post',
    data: data
  })
}

/**
 * 修改用户--using
 * @param data 用户表单数据
 */
export function updateUser(data: any) {
  return request({
    url: '/user/user',
    method: 'put',
    data: data
  })
}

/**
 * 删除用户--using
 * @param userId 用户ID
 */
export function delUser(userId: number | string) {
  return request({
    url: '/user/user/' + userId,
    method: 'delete'
  })
}

/**
 * 重置密码
 * @param userId 用户ID
 * @param password 新密码
 */
export function resetUserPwd(userId: number, password: string) {
  const data = {
    userId,
    password
  }
  return request({
    url: '/user/user/resetPwd',
    method: 'put',
    data: data
  })
}

/**
 * 修改用户状态--using
 * @param userId 用户ID
 * @param status 状态（0正常 1停用）
 */
export function updateUserStatus(userId: number, status: string) {
  const data = {
    userId,
    status
  }
  return request({
    url: '/user/user/',
    method: 'put',
    data: data
  })
}

/**
 * 按菜单 ID 查询菜单详情（后台菜单维护）
 */
export function getMenuById(menuId: number) {
  return request({
    url: '/user/menu/' + menuId,
    method: 'get'
  })
}

/**
 * 用户已勾选菜单 ID 列表（其所有角色在 sys_role_menu 中的并集）
 */
export function getUserCheckedMenuIds(userId: number) {
  return request({
    url: '/user/menu/checkedByUser/' + userId,
    method: 'get'
  })
}

/**
 * 菜单树（treeselect，无 menu:list 也可用于分配权限页）
 */
export function getMenuTreeselect() {
  return request({
    url: '/user/menu/treeselect',
    method: 'get'
  })
}

/**
 * 获取所有可用菜单（需 menu:list）
 */
export function getAllMenus() {
  return request({
    url: '/user/menu/list',
    method: 'get'
  })
}

/**
 * 将菜单权限同步到用户关联的各角色
 */
export function updateUserMenuPermissions(data: { userId: number; menuIds: number[] }) {
  return request({
    url: '/user/menu/assignUser',
    method: 'put',
    data: {
      userId: data.userId,
      menuIds: data.menuIds
    }
  })
}