import request from '@/utils/request'

export function normalizePagedResult(res: any) {
  if (Array.isArray(res)) {
    return {
      rows: res,
      total: res.length,
      pageNum: 1,
      pageSize: res.length
    }
  }

  if (res && Array.isArray(res.rows)) {
    return {
      rows: res.rows,
      total: Number(res.total ?? res.rows.length),
      pageNum: Number(res.pageNum ?? 1),
      pageSize: Number(res.pageSize ?? res.rows.length)
    }
  }

  if (res && Array.isArray(res.data)) {
    return {
      rows: res.data,
      total: Number(res.total ?? res.data.length),
      pageNum: Number(res.pageNum ?? 1),
      pageSize: Number(res.pageSize ?? res.data.length)
    }
  }

  return {
    rows: [],
    total: 0,
    pageNum: 1,
    pageSize: 10
  }
}

/**
 * 获取农场下的所有地块列表
 */
export function listPlot(query: any) {
  return request({
    url: '/base/plot/list',
    method: 'get',
    params: query
  }).then(normalizePagedResult)
}

/**
 * 获取地块详情
 */
export function getPlot(plotId: number) {
  return request({
    url: '/base/plot/' + plotId,
    method: 'get'
  })
}

/**
 * 获取所有基础作物种类列表
 */
export function listCrop(query: any) {
  return request({
    url: '/base/crop/list',
    method: 'get',
    params: query
  }).then(normalizePagedResult)
}

/**
 * 获取作物详情
 */
export function getCrop(cropId: number) {
  return request({
    url: '/base/crop/' + cropId,
    method: 'get'
  })
}

/**
 * 新增地块信息
 */
export function addPlot(data: any) {
  return request({
    url: '/base/plot',
    method: 'post',
    data: data
  })
}

/**
 * 修改地块信息
 */
export function updatePlot(data: any) {
  return request({
    url: '/base/plot',
    method: 'put',
    data: data
  })
}

/**
 * 删除地块
 */
export function delPlot(plotId: number | string) {
  return request({
    url: '/base/plot/' + plotId,
    method: 'delete'
  })
}

/**
 * 新增作物品种
 */
export function addCrop(data: any) {
  return request({
    url: '/base/crop',
    method: 'post',
    data: data
  })
}

/**
 * 修改作物品种
 */
export function updateCrop(data: any) {
  return request({
    url: '/base/crop',
    method: 'put',
    data: data
  })
}

/**
 * 删除作物品种
 */
export function delCrop(cropId: number | string) {
  return request({
    url: '/base/crop/' + cropId,
    method: 'delete'
  })
}

/**
 * 获取员工列表
 */
export function listEmployee(query: any) {
  return request({
    url: '/base/employee/list',
    method: 'get',
    params: query
  }).then(normalizePagedResult)
}

/**
 * 获取员工详情
 */
export function getEmployee(employeeId: number) {
  return request({
    url: '/base/employee/' + employeeId,
    method: 'get'
  })
}

/**
 * 新增员工
 */
export function addEmployee(data: any) {
  return request({
    url: '/base/employee',
    method: 'post',
    data: data
  })
}

/**
 * 修改员工
 */
export function updateEmployee(data: any) {
  return request({
    url: '/base/employee',
    method: 'put',
    data: data
  })
}

/**
 * 删除员工
 */
export function delEmployee(employeeId: number | string) {
  return request({
    url: '/base/employee/' + employeeId,
    method: 'delete'
  })
}