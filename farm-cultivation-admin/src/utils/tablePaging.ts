/**
 * 将列表接口返回值统一为「当前页 rows + total」。
 * - 若返回 { rows, total }（服务端分页），原样使用。
 * - 若返回数组（全量），按 pageNum/pageSize 在内存中切片。
 */
export interface PageQuery {
  pageNum: number
  pageSize: number
}

export function normalizePageRows(res: any, q: PageQuery): { rows: any[]; total: number } {
  if (res != null && typeof res === 'object' && !Array.isArray(res) && Array.isArray(res.rows)) {
    return {
      rows: res.rows,
      total: Number(res.total ?? res.rows.length)
    }
  }
  const arr = Array.isArray(res) ? res : Array.isArray(res?.data) ? res.data : []
  const total = arr.length
  const start = Math.max(0, (q.pageNum - 1) * q.pageSize)
  return {
    rows: arr.slice(start, start + q.pageSize),
    total
  }
}
