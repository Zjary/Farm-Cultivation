import request from '@/utils/request'

/** 分页查询农事任务列表 */
export function listTask(query: any) {
  return request({
    url: '/task/info/list',
    method: 'get',
    params: query
  })
}

/** 任务详情 */
export function getTask(taskId: number) {
  return request({
    url: '/task/info/' + taskId,
    method: 'get'
  })
}

/** 发布任务 */
export function addTask(data: any) {
  return request({
    url: '/task/info',
    method: 'post',
    data: data
  })
}

/** 修改任务 */
export function updateTask(data: any) {
  return request({
    url: '/task/info',
    method: 'put',
    data: data
  })
}

/** 删除任务 */
export function delTask(taskId: number | string) {
  return request({
    url: '/task/info/' + taskId,
    method: 'delete'
  })
}

/** 执行反馈列表 */
export function listExecution(query: any) {
  return request({
    url: '/task/execution/list',
    method: 'get',
    params: query
  })
}

export function getExecution(executionId: number) {
  return request({
    url: '/task/execution/' + executionId,
    method: 'get'
  })
}

/** 新增/更新执行反馈 */
export function addExecution(data: any) {
  return request({
    url: '/task/execution',
    method: 'post',
    data: data
  })
}

export function updateExecution(data: any) {
  return request({
    url: '/task/execution',
    method: 'put',
    data: data
  })
}

export function delExecution(executionId: number | string) {
  return request({
    url: '/task/execution/' + executionId,
    method: 'delete'
  })
}

/** 验收记录列表 */
export function listInspection(query: any) {
  return request({
    url: '/task/inspection/list',
    method: 'get',
    params: query
  })
}

export function getInspection(inspectionId: number) {
  return request({
    url: '/task/inspection/' + inspectionId,
    method: 'get'
  })
}

/** 提交验收（会同步更新任务状态：通过→已完成，不通过→验收不通过） */
export function addInspection(data: any) {
  return request({
    url: '/task/inspection',
    method: 'post',
    data: data
  })
}

export function updateInspection(data: any) {
  return request({
    url: '/task/inspection',
    method: 'put',
    data: data
  })
}

export function delInspection(inspectionId: number | string) {
  return request({
    url: '/task/inspection/' + inspectionId,
    method: 'delete'
  })
}

/** 异常上报列表 */
export function listAnomaly(query: any) {
  return request({
    url: '/task/anomaly/list',
    method: 'get',
    params: query
  })
}

export function getAnomaly(anomalyId: number) {
  return request({
    url: '/task/anomaly/' + anomalyId,
    method: 'get'
  })
}

export function addAnomaly(data: any) {
  return request({
    url: '/task/anomaly',
    method: 'post',
    data: data
  })
}

export function updateAnomaly(data: any) {
  return request({
    url: '/task/anomaly',
    method: 'put',
    data: data
  })
}

export function delAnomaly(anomalyId: number | string) {
  return request({
    url: '/task/anomaly/' + anomalyId,
    method: 'delete'
  })
}
