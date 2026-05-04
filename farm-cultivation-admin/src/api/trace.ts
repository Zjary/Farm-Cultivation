import request from '@/utils/request'

/**
 * 分页查询溯源记录
 */
export function listTrace(query: any) {
  return request({
    url: '/trace/record/list',
    method: 'get',
    params: query
  })
}

/**
 * 根据溯源编号查询单条溯源详情
 */
export function getTraceDetail(traceNo: number | string) {
  return request({
    url: '/trace/record/no/' + traceNo,
    method: 'get'
  })
}

export function getTraceRecord(traceId: number | string) {
  return request({
    url: '/trace/record/' + traceId,
    method: 'get'
  })
}

export function updateTraceRecord(data: any) {
  return request({
    url: '/trace/record',
    method: 'put',
    data: data
  })
}

export function delTraceRecord(traceId: number | string) {
  return request({
    url: '/trace/record/' + traceId,
    method: 'delete'
  })
}

/**
 * 生成溯源码/二维码
 */
export function generateQRCode(data: any) {
  return request({
    url: '/trace/record/qrcode',
    method: 'post',
    data: data
  })
}

/**
 * 获取溯源统计分析数据
 */
export function getTraceStats() {
  return request({
    url: '/trace/report/stats',
    method: 'get'
  })
}

/**
 * 根据种植计划生成溯源数据
 */
export function generateTraceData(planId: number | string) {
  return request({
    url: '/trace/record/generate/' + planId,
    method: 'post'
  })
}

/**
 * 获取溯源报告列表
 */
export function listReport(query: any) {
  return request({
    url: '/trace/report/list',
    method: 'get',
    params: query
  })
}

export function getReport(reportId: number | string) {
  return request({
    url: '/trace/report/' + reportId,
    method: 'get'
  })
}

export function updateReport(data: any) {
  return request({
    url: '/trace/report',
    method: 'put',
    data: data
  })
}

export function delReport(reportId: number | string) {
  return request({
    url: '/trace/report/' + reportId,
    method: 'delete'
  })
}