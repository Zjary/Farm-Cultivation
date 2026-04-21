import request from '@/utils/request'

/**
 * 分页查询投入品（肥料、农药、种子等）列表
 */
export function listInput(query: any) {
  return request({
    url: '/input/catalog/list',
    method: 'get',
    params: query
  })
}

/**
 * 获取投入品详情
 */
export function getInput(inputId: number) {
  return request({
    url: '/input/catalog/' + inputId,
    method: 'get'
  })
}

/**
 * 新增投入品信息
 */
export function addInput(data: any) {
  return request({
    url: '/input/catalog',
    method: 'post',
    data: data
  })
}

/**
 * 修改投入品信息
 */
export function updateInput(data: any) {
  return request({
    url: '/input/catalog',
    method: 'put',
    data: data
  })
}

/**
 * 删除投入品
 */
export function delInput(inputId: number) {
  return request({
    url: '/input/catalog/' + inputId,
    method: 'delete'
  })
}

/**
 * 查询投入品库存情况
 */
export function listInventory(query: any) {
  return request({
    url: '/input/inventory/list',
    method: 'get',
    params: query
  })
}

/**
 * 记录投入品使用记录
 */
export function addUsageRecord(data: any) {
  return request({
    url: '/input/usage/record',
    method: 'post',
    data: data
  })
}

/**
 * 查询供应商列表
 */
export function listSupplier(query: any) {
  return request({
    url: '/input/supplier/list',
    method: 'get',
    params: query
  })
}