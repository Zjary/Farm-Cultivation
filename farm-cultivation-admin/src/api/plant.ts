import request from '@/utils/request'

/** 将列表接口返回值统一为数组，避免非数组导致表格/分页报错 */
export function unwrapPlantList(res: any): any[] {
  if (Array.isArray(res)) return res
  if (res != null && typeof res === 'object') {
    if (Array.isArray(res.records)) return res.records
    if (Array.isArray(res.rows)) return res.rows
    if (Array.isArray(res.data)) return res.data
  }
  return []
}

export function listPlan(query: any) {
  return request({
    url: '/plant/plan/list',
    method: 'get',
    params: query
  }).then(unwrapPlantList)
}

export function getPlan(planId: number) {
  return request({
    url: '/plant/plan/' + planId,
    method: 'get'
  })
}

export function addPlan(data: any) {
  return request({
    url: '/plant/plan',
    method: 'post',
    data: data
  })
}

export function updatePlan(data: any) {
  return request({
    url: '/plant/plan',
    method: 'put',
    data: data
  })
}

export function delPlan(planId: number | string) {
  return request({
    url: '/plant/plan/' + planId,
    method: 'delete'
  })
}

export function changePlanStatus(planId: number, status: string) {
  return request({
    url: '/plant/plan/changeStatus',
    method: 'put',
    data: { planId, status }
  })
}

/** 计划审核记录 */
export function listPlanAudit(query: any) {
  return request({
    url: '/plant/plan/audit/list',
    method: 'get',
    params: query
  }).then(unwrapPlantList)
}

export function addPlanAudit(data: any) {
  return request({
    url: '/plant/plan/audit',
    method: 'post',
    data: data
  })
}

/** 计划变更记录 */
export function listPlanChange(query: any) {
  return request({
    url: '/plant/plan/change/list',
    method: 'get',
    params: query
  }).then(unwrapPlantList)
}

export function addPlanChange(data: any) {
  return request({
    url: '/plant/plan/change',
    method: 'post',
    data: data
  })
}

export function updatePlanChange(data: any) {
  return request({
    url: '/plant/plan/change',
    method: 'put',
    data: data
  })
}
