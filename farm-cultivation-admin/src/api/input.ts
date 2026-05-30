import request from '@/utils/request'

export function normalizeInputPagedResult(res: any) {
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
  }

  return {
    rows: [],
    total: 0,
    pageNum: 1,
    pageSize: 10
  }
}

export function listCategory(query: any) {
  return request({
    url: 'input/category/list',
    method: 'get',
    params: query
  })
}

export function getCategory(categoryId: number) {
  return request({
    url: 'input/category/' + categoryId,
    method: 'get'
  })
}

export function addCategory(data: any) {
  return request({
    url: 'input/category',
    method: 'post',
    data: data
  })
}

export function updateCategory(data: any) {
  return request({
    url: 'input/category',
    method: 'put',
    data: data
  })
}

export function delCategory(categoryId: number) {
  return request({
    url: 'input/category/' + categoryId,
    method: 'delete'
  })
}

export function listCatalog(query: any) {
  return request({
    url: 'input/catalog/list',
    method: 'get',
    params: query
  })
}

export function getCatalog(catalogId: number) {
  return request({
    url: 'input/catalog/' + catalogId,
    method: 'get'
  })
}

export function addCatalog(data: any) {
  return request({
    url: 'input/catalog',
    method: 'post',
    data: data
  })
}

export function updateCatalog(data: any) {
  return request({
    url: 'input/catalog',
    method: 'put',
    data: data
  })
}

export function delCatalog(catalogId: number) {
  return request({
    url: 'input/catalog/' + catalogId,
    method: 'delete'
  })
}

export function listSupplier(query: any) {
  return request({
    url: 'input/supplier/list',
    method: 'get',
    params: query
  })
}

export function getSupplier(supplierId: number) {
  return request({
    url: 'input/supplier/' + supplierId,
    method: 'get'
  })
}

export function addSupplier(data: any) {
  return request({
    url: 'input/supplier',
    method: 'post',
    data: data
  })
}

export function updateSupplier(data: any) {
  return request({
    url: 'input/supplier',
    method: 'put',
    data: data
  })
}

export function delSupplier(supplierId: number) {
  return request({
    url: 'input/supplier/' + supplierId,
    method: 'delete'
  })
}

export function listInventory(query: any) {
  return request({
    url: 'input/inventory/list',
    method: 'get',
    params: query
  }).then(normalizeInputPagedResult)
}

export function getInventory(inventoryId: number) {
  return request({
    url: 'input/inventory/' + inventoryId,
    method: 'get'
  })
}

export function addInventory(data: any) {
  return request({
    url: 'input/inventory',
    method: 'post',
    data: data
  })
}

export function updateInventory(data: any) {
  return request({
    url: 'input/inventory',
    method: 'put',
    data: data
  })
}

export function delInventory(inventoryId: number) {
  return request({
    url: 'input/inventory/' + inventoryId,
    method: 'delete'
  })
}

export function listStockRecord(query: any) {
  return request({
    url: 'input/stockRecord/list',
    method: 'get',
    params: query
  }).then(normalizeInputPagedResult)
}

export function stockIn(data: any) {
  return request({
    url: 'input/inventory/stockIn',
    method: 'post',
    data: data
  })
}

export function stockOut(data: any) {
  return request({
    url: 'input/inventory/stockOut',
    method: 'post',
    data: data
  })
}

export function addStockRecord(data: any) {
  return data?.type === '1' ? stockOut(data) : stockIn(data)
}

export function getStockRecord(recordId: number) {
  return request({
    url: 'input/stockRecord/' + recordId,
    method: 'get'
  })
}

export function updateStockRecord(data: any) {
  return request({
    url: 'input/stockRecord',
    method: 'put',
    data: data
  })
}

export function delStockRecord(recordId: number | string) {
  return request({
    url: 'input/stockRecord/' + recordId,
    method: 'delete'
  })
}

export function listUsageRecord(query: any) {
  return request({
    url: 'input/usage/list',
    method: 'get',
    params: query
  }).then(normalizeInputPagedResult)
}

export function addUsageRecord(data: any) {
  return request({
    url: 'input/usage',
    method: 'post',
    data: data
  })
}

export function getUsageRecord(usageId: number) {
  return request({
    url: 'input/usage/' + usageId,
    method: 'get'
  })
}

export function updateUsageRecord(data: any) {
  return request({
    url: 'input/usage',
    method: 'put',
    data: data
  })
}

export function delUsageRecord(usageId: number | string) {
  return request({
    url: 'input/usage/' + usageId,
    method: 'delete'
  })
}

// ======== Product Orchestration API ========

export function getProduct(catalogId: number) {
  return request({
    url: 'input/product/' + catalogId,
    method: 'get'
  })
}

export function createProduct(data: any) {
  return request({
    url: 'input/product',
    method: 'post',
    data
  })
}

export function updateProduct(data: any) {
  return request({
    url: 'input/product',
    method: 'put',
    data
  })
}