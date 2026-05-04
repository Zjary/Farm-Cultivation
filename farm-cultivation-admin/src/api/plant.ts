import request from '@/utils/request'

export function normalizePlantPagedResult(res: any) {
  if (Array.isArray(res)) {
    return {
      rows: res,
      total: res.length,
      pageNum: 1,
      pageSize: res.length
    }
  }

  if (res != null && typeof res === 'object') {
    if (Array.isArray(res.rows)) {
      return {
        rows: res.rows,
        total: Number(res.total ?? res.rows.length),
        pageNum: Number(res.pageNum ?? 1),
        pageSize: Number(res.pageSize ?? res.rows.length)
      }
    }
    if (Array.isArray(res.records)) {
      return {
        rows: res.records,
        total: Number(res.total ?? res.records.length),
        pageNum: Number(res.pageNum ?? 1),
        pageSize: Number(res.pageSize ?? res.records.length)
      }
    }
    if (Array.isArray(res.data)) {
      return {
        rows: res.data,
        total: Number(res.total ?? res.data.length),
        pageNum: Number(res.pageNum ?? 1),
        pageSize: Number(res.pageSize ?? res.data.length)
      }
    }
  }

  return {
    rows: [],
    total: 0,
    pageNum: 1,
    pageSize: 10
  }
}

export function listPlan(query: any) {
  return request({
    url: '/plant/plan/list',
    method: 'get',
    params: query
  }).then(normalizePlantPagedResult)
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
  }).then(normalizePlantPagedResult)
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
  }).then(normalizePlantPagedResult)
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

export function listHarvest(query: any) {
  return request({
    url: '/plant/harvest/list',
    method: 'get',
    params: query
  }).then(normalizePlantPagedResult)
}

export function getHarvest(harvestId: number) {
  return request({
    url: '/plant/harvest/' + harvestId,
    method: 'get'
  })
}

export function addHarvest(data: any) {
  return request({
    url: '/plant/harvest',
    method: 'post',
    data
  })
}

export function updateHarvest(data: any) {
  return request({
    url: '/plant/harvest',
    method: 'put',
    data
  })
}

export function finishHarvest(harvestId: number | string) {
  return request({
    url: '/plant/harvest/finish/' + harvestId,
    method: 'put'
  })
}

export function delHarvest(harvestId: number | string) {
  return request({
    url: '/plant/harvest/' + harvestId,
    method: 'delete'
  })
}
