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
 * 获取单条溯源详情（包含生长、投入、采收全链条）
 */
export function getTraceDetail(traceCode: string) {
  return request({
    url: '/trace/record/' + traceCode,
    method: 'get'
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