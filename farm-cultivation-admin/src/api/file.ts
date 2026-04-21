import request from '@/utils/request'

/**
 * 文件上传接口（通常后端会返回 MinIO 的直连地址或后端转发地址）
 * @param data 包含文件对象的 FormData
 */
export function uploadFile(data: any) {
  return request({
    url: '/file/upload',
    method: 'post',
    data: data,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

/**
 * 分页查询文件上传列表
 */
export function listFile(query: any) {
  return request({
    url: '/file/list',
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
    url: '/file/' + fileId,
    method: 'delete'
  })
}
