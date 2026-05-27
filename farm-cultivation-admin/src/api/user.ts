import request from '@/utils/request'

/**
 * 登录接口：通过用户名和密码登录并获取 JWT Token
 * @param data 登录表单数据
 */
export function login(data: any) {
  return request({
    url: 'user/login',
    method: 'post',
    data: data
  })
}

/**
 * 获取当前登录用户信息：包括用户详情、角色和权限标识
 */
export function getInfo() {
  return request({
    url: 'user/info',
    method: 'get'
  })
}

/**
 * 退出登录接口：请求后端注销当前 Token
 */
export function logout() {
  return request({
    url: 'user/logout',
    method: 'post'
  })
}

/**
 * 注册接口：新用户注册
 * @param data 注册表单数据
 */
export function register(data: any) {
  return request({
    url: 'user/register',
    method: 'post',
    data: data
  })
}

/**
 * 获取验证码：通常为图形验证码
 */
export function getCaptcha() {
  return request({
    url: 'user/captcha',
    method: 'get'
  })
}

/**
 * 分页查询用户列表
 * @param query 查询参数（用户名、手机号、状态、分页等）
 */
export function listUser(query: any) {
  return request({
    url: 'user/user/list',
    method: 'get',
    params: query
  })
}

/**
 * 获取用户详细信息
 * @param userId 用户ID
 */
export function getUser(userId: number) {
  return request({
    url: 'user/user/' + userId,
    method: 'get'
  })
}

/**
 * 新增用户
 * @param data 用户表单数据
 */
export function addUser(data: any) {
  return request({
    url: 'user/user',
    method: 'post',
    data: data
  })
}

/**
 * 修改用户
 * @param data 用户表单数据
 */
export function updateUser(data: any) {
  return request({
    url: 'user/user',
    method: 'put',
    data: data
  })
}

/**
 * 删除用户
 * @param userId 用户ID
 */
export function delUser(userId: number | string) {
  return request({
    url: 'user/user/' + userId,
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
    url: 'user/user/resetPwd',
    method: 'put',
    data: data
  })
}

/**
 * 修改用户状态
 * @param userId 用户ID
 * @param status 状态（0正常 1停用）
 */
/** 后端无单独 status 接口，通过 PUT /user 动态更新 status 字段 */
export function updateUserStatus(userId: number, status: string) {
  return request({
    url: 'user/user',
    method: 'put',
    data: { userId, status }
  })
}

// ---------- 角色（SysRoleController /role） ----------

export function listRole(query?: Record<string, unknown>) {
  return request({
    url: 'user/role/list',
    method: 'get',
    params: query
  })
}

export function getRole(roleId: number) {
  return request({
    url: 'user/role/' + roleId,
    method: 'get'
  })
}

export function addRole(data: Record<string, unknown>) {
  return request({
    url: 'user/role',
    method: 'post',
    data
  })
}

export function updateRole(data: Record<string, unknown>) {
  return request({
    url: 'user/role',
    method: 'put',
    data
  })
}

export function delRole(roleId: number | string) {
  return request({
    url: 'user/role/' + roleId,
    method: 'delete'
  })
}

export function changeRoleStatus(data: { roleId: number; status: string }) {
  return request({
    url: 'user/role/status',
    method: 'put',
    data
  })
}

/** 全量菜单树（勾选分配用） */
export function getMenuTreeselect() {
  return request({
    url: 'user/menu/treeselect',
    method: 'get'
  })
}

/** 某角色已关联菜单树 */
export function getRoleMenuTreeselect(roleId: number) {
  return request({
    url: 'user/menu/roleMenuTreeselect/' + roleId,
    method: 'get'
  })
}

/**
 * 为角色分配菜单；后端为 @RequestParam Long roleId, Long[] menuIds
 */
export function assignRoleMenus(roleId: number, menuIds: number[]) {
  const qs = new URLSearchParams()
  qs.append('roleId', String(roleId))
  for (const id of menuIds || []) {
    qs.append('menuIds', String(id))
  }
  return request({
    url: 'user/role/menu?' + qs.toString(),
    method: 'put'
  })
}

// ---------- 菜单（SysMenuController /menu） ----------

export function getAllMenus(query?: Record<string, unknown>) {
  return request({
    url: 'user/menu/list',
    method: 'get',
    params: query
  })
}

export function getMenuById(menuId: number) {
  return request({
    url: 'user/menu/' + menuId,
    method: 'get'
  })
}

export function addMenu(data: Record<string, unknown>) {
  return request({
    url: 'user/menu',
    method: 'post',
    data
  })
}

export function updateMenu(data: Record<string, unknown>) {
  return request({
    url: 'user/menu',
    method: 'put',
    data
  })
}

export function delMenu(menuId: number | string) {
  return request({
    url: 'user/menu/' + menuId,
    method: 'delete'
  })
}

export function changeMenuStatus(data: { menuId: number; status: string }) {
  return request({
    url: 'user/menu/status',
    method: 'put',
    data
  })
}

// ---------- 按用户配置菜单（写入其各角色） ----------

export function getUserCheckedMenuIds(userId: number) {
  return request({
    url: 'user/menu/checkedByUser/' + userId,
    method: 'get'
  })
}

export function updateUserMenuPermissions(data: { userId: number; menuIds: number[] }) {
  return request({
    url: 'user/menu/assignUser',
    method: 'put',
    data: {
      userId: data.userId,
      menuIds: (data.menuIds || []).map((id) => Number(id))
    }
  })
}

// ---------- 人员统一维护（PersonController /person） ----------

export function listPerson(query?: Record<string, unknown>) {
  return request({
    url: 'user/person/list',
    method: 'get',
    params: query
  })
}

export function getPerson(personId: number) {
  return request({
    url: 'user/person/' + personId,
    method: 'get'
  })
}

export function addPerson(data: Record<string, unknown>) {
  return request({
    url: 'user/person/add',
    method: 'post',
    data
  })
}

export function updatePerson(data: Record<string, unknown>) {
  return request({
    url: 'user/person/edit',
    method: 'put',
    data
  })
}

export function delPerson(personId: number | string) {
  return request({
    url: 'user/person/' + personId,
    method: 'delete'
  })
}

/** 角色下拉（正常状态） */
export function optionSelectRole() {
  return request({
    url: 'user/role/optionSelect',
    method: 'get'
  })
}