import request from '@/utils/request'

/**
 * 分页查询种植计划列表
 */
export function listPlan(query: any) {
  return request({
    url: '/plant/plan/list',
    method: 'get',
    params: query
  })
}

/**
 * 获取种植计划详情
 */
export function getPlan(planId: number) {
  return request({
    url: '/plant/plan/' + planId,
    method: 'get'
  })
}

/**
 * 创建新种植计划
 */
export function addPlan(data: any) {
  return request({
    url: '/plant/plan',
    method: 'post',
    data: data
  })
}

/**
 * 更新种植计划
 */
export function updatePlan(data: any) {
  return request({
    url: '/plant/plan',
    method: 'put',
    data: data
  })
}

/**
 * 删除种植计划
 */
export function delPlan(planId: number | string) {
  return request({
    url: '/plant/plan/' + planId,
    method: 'delete'
  })
}

/**
 * 修改计划状态（启动/中止）
 */
export function changePlanStatus(planId: number, status: string) {
  const data = {
    planId,
    status
  }
  return request({
    url: '/plant/plan/changeStatus',
    method: 'put',
    data: data
  })
}