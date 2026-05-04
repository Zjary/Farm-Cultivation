import request from '@/utils/request'

/**
 * 文件上传接口（通常后端会返回 MinIO 的直连地址或后端转发地址）
 * @param data 包含文件对象的 FormData
 */
export function uploadFile(data: any) {
  return request({
    url: '/file/file/upload',
    method: 'post',
    data: data
  })
}

/**
 * 分页查询文件上传列表
 */
export function listFile(query: any) {
  return request({
    url: '/file/file/list',
    method: 'get',
    params: query
  })
}

/**
 * 删除文件
 * @param fileId 文件ID
 */
export function delFile(fileId: number | string) {
  return request({
    url: '/file/file/' + fileId,
    method: 'delete'
  })
}

/**
 * 查询文件详情
 */
export function getFile(fileId: number | string) {
  return request({
    url: '/file/file/' + fileId,
    method: 'get'
  })
}

/**
 * 按业务对象查询附件
 */
export function listBizFiles(query: { bizType: string; bizId: number | string }) {
  return request({
    url: '/file/file/biz/list',
    method: 'get',
    params: query
  })
}

/**
 * 批量绑定文件到业务对象
 */
export function bindBizFiles(data: any) {
  return request({
    url: '/file/file/biz/bind',
    method: 'post',
    data: data
  })
}

export function getFileDownloadUrl(fileName: string) {
  const baseURL = import.meta.env.VITE_APP_BASE_API || '/api'
  return `${baseURL}/file/file/download/${fileName}`
}
