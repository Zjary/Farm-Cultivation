import request from '@/utils/request'

const STATS_PARAMS = { pageNum: 1, pageSize: 10000 }

/**
 * 基地概况统计信息
 */
//获取地块统计信息 -地块数量
export function getPlotStatistics() {
  return request({
    url: '/base/plot/list',
    method: 'get',
    params: STATS_PARAMS
  })
}

//获取种植作物统计信息 -种植种类
export function getCropStatistics() {
  return request({
    url: '/base/crop/list',
    method: 'get',
    params: {
      cropType: '0',
      ...STATS_PARAMS
    }
  })
}

//获取人员统计信息 -人员总数
export function getPersonStatistics() {
  return request({
    //还存在管理员
    url: '/user/user/list',
    method: 'get',
    params: STATS_PARAMS
  })
}

//获取农事任务统计信息 -任务总数
export function getTaskStatistics() {
  return request({
    url: '/task/info/list',
    method: 'get',
    params: STATS_PARAMS
  })
}

//获取文件统计信息 -文件总数
export function getFileStatistics() {
  return request({
    url: '/file/file/list',
    method: 'get',
    params: STATS_PARAMS
  })
}

/**
 * 协作任务统计信息
 */
export function getCollaborationTaskStatistics() {
  return request({
    url: '/task/info/list',
    method: 'get',
    params: STATS_PARAMS
  })
}


/**
 * 投入品统计信息
 */
export function getInputStatistics() {
  return request({
    url: '/input/inventory/list',
    method: 'get',
    params: STATS_PARAMS
  })
}

/**
 * 溯源分析统计信息
 */
//溯源明细列表
//溯源报告列表
export function getTraceStatistics() {
  return request({
    url: '/trace/record/list',
    method: 'get',
    params: STATS_PARAMS
  })
}

/**
 * 种植计划统计信息
 */
//种植计划列表
export function getPlantStatistics() {
  return request({
    url: '/plant/plan/list',
    method: 'get',
    params: STATS_PARAMS
  })
}