import request from '@/utils/request'

/**
 * 分页查询任务列表
 */
export function listTask(query: any) {
  return request({
    url: '/task/info/list',
    method: 'get',
    params: query
  })
}

/**
 * 获取任务详情
 */
export function getTask(taskId: number) {
  return request({
    url: '/task/info/' + taskId,
    method: 'get'
  })
}

/**
 * 发布新任务
 */
export function addTask(data: any) {
  return request({
    url: '/task/info',
    method: 'post',
    data: data
  })
}

/**
 * 修改任务信息
 */
export function updateTask(data: any) {
  return request({
    url: '/task/info',
    method: 'put',
    data: data
  })
}

/**
 * 删除任务
 */
export function delTask(taskId: number | string) {
  return request({
    url: '/task/info/' + taskId,
    method: 'delete'
  })
}

/**
 * 提交任务执行情况（包含图片附件）
 */
export function executeTask(data: any) {
  return request({
    url: '/task/execution',
    method: 'post',
    data: data
  })
}

/**
 * 查询任务执行详情
 */
export function getExecution(executionId: number) {
  return request({
    url: '/task/execution/' + executionId,
    method: 'get'
  })
}

/**
 * 任务巡检/验收
 */
export function inspectTask(data: any) {
  return request({
    url: '/task/inspection',
    method: 'post',
    data: data
  })
}

/**
 * 记录任务异常情况
 */
export function reportAnomaly(data: any) {
  return request({
    url: '/task/anomaly',
    method: 'post',
    data: data
  })
}