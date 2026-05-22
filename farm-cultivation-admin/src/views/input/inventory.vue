<template>
  <div class="card-container">
    <el-card shadow="never">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="投入品名称">
            <el-input v-model="searchForm.catalogName" placeholder="请输入名称" clearable />
          </el-form-item>
          <el-form-item label="供应商">
            <el-input v-model="searchForm.supplierName" placeholder="请输入供应商" clearable />
          </el-form-item>
          <el-form-item label="预警状态">
            <el-select v-model="searchForm.alertStatus" placeholder="全部" clearable style="width: 120px">
              <el-option label="正常" value="0" />
              <el-option label="预警" value="1" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
            <el-button icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="table-actions">
          <el-button type="primary" icon="Plus" @click="handleAdd">入库</el-button>
          <el-button type="warning" icon="Minus" @click="handleOutbound">出库</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="inventoryList" border style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="catalogName" label="投入品名称" min-width="150" align="center" />
        <el-table-column prop="supplierName" label="供应商" width="150" align="center" />
        <el-table-column prop="batchNo" label="批次号" width="120" align="center" />
        <el-table-column prop="quantity" label="库存数量" width="130" align="center">
          <template #default="scope">
            <el-tag :type="isLowStockAlert(scope.row) ? 'danger' : 'success'">
              {{ scope.row.quantity }}
            </el-tag>
            <span v-if="isLowStockAlert(scope.row)" style="color: #F56C6C; font-size: 12px; margin-left: 4px">
              ⚠ 库存不足
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="unit" label="单位" width="80" align="center" />
        <el-table-column prop="unitPrice" label="单价" width="100" align="center" />
        <el-table-column prop="expiryDate" label="过期日期" width="120" align="center" />
        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="scope">
            <el-button link type="primary" icon="Edit" @click="handleEdit(scope.row)">修改</el-button>
            <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" append-to-body>
      <el-form ref="inventoryFormRef" :model="inventoryForm" :rules="inventoryRules" label-width="100px">
        <el-form-item label="投入品" prop="catalogId">
          <el-select v-model="inventoryForm.catalogId" placeholder="请选择投入品" style="width: 100%">
            <el-option v-for="item in catalogOptions" :key="item.catalogId" :label="item.catalogName" :value="item.catalogId" />
          </el-select>
        </el-form-item>
        <el-form-item label="供应商" prop="supplierId">
          <el-select v-model="inventoryForm.supplierId" placeholder="请选择供应商" style="width: 100%">
            <el-option v-for="item in supplierOptions" :key="item.supplierId" :label="item.supplierName" :value="item.supplierId" />
          </el-select>
        </el-form-item>
        <el-row>
          <el-col :span="12">
            <el-form-item label="批次号" prop="batchNo">
              <el-input v-model="inventoryForm.batchNo" placeholder="请输入批次号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="数量" prop="quantity">
              <el-input-number v-model="inventoryForm.quantity" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="单价" prop="unitPrice">
              <el-input-number v-model="inventoryForm.unitPrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="过期日期" prop="expiryDate">
              <el-date-picker
                v-model="inventoryForm.expiryDate"
                type="date"
                placeholder="选择过期日期"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="预警阈值" prop="minStock">
          <el-input-number v-model="inventoryForm.minStock" :min="0" :precision="2" style="width: 100%" />
          <span class="form-tip">库存低于该值时触发预警</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog v-model="stockVisible" :title="stockTitle" width="520px" append-to-body>
      <el-form ref="stockFormRef" :model="stockForm" :rules="stockRules" label-width="80px">
        <el-form-item label="投入品" prop="catalogId">
          <el-select v-model="stockForm.catalogId" placeholder="请选择投入品" style="width: 100%" @change="onStockCatalogChange">
            <el-option v-for="item in catalogOptions" :key="item.catalogId" :label="item.catalogName" :value="item.catalogId" />
          </el-select>
        </el-form-item>
        <el-form-item label="供应商" prop="supplierId">
          <el-select v-model="stockForm.supplierId" placeholder="请选择供应商" style="width: 100%">
            <el-option v-for="item in supplierOptions" :key="item.supplierId" :label="item.supplierName" :value="item.supplierId" />
          </el-select>
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="stockForm.quantity" :min="0.01" :precision="2" style="width: 180px" />
          <span v-if="stockForm.unit" style="margin-left: 8px; color: #606266; font-size: 14px;">{{ stockForm.unit }}</span>
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="批次号">
              <el-input v-model="stockForm.batchNo" placeholder="自动生成或手动输入" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="单价">
              <el-input-number v-model="stockForm.unitPrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="操作人">
          <el-input :model-value="currentOperator" disabled />
        </el-form-item>
        <el-form-item label="用途">
          <el-input v-model="stockForm.usage" type="textarea" :rows="2" placeholder="可选，记录本次出入库用途" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="stockVisible = false">取消</el-button>
          <el-button type="primary" @click="submitStock">确认{{ stockType === '0' ? '入库' : '出库' }}</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listInventory, getInventory, addInventory, updateInventory, delInventory, listCatalog, listSupplier, addStockRecord } from '@/api/input'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const currentOperator = computed(() => userStore.name || `用户${userStore.userId || ''}`)

const loading = ref(false)
const total = ref(0)
const inventoryList = ref<any[]>([])
const catalogUnitMap = reactive<Record<number, string>>({})

const searchForm = reactive({
  catalogName: '',
  supplierName: '',
  alertStatus: ''
})

const catalogOptions = ref<any[]>([])
const supplierOptions = ref<any[]>([])

const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const inventoryFormRef = ref()

const inventoryForm = reactive({
  inventoryId: undefined as number | undefined,
  catalogId: undefined as number | undefined,
  supplierId: undefined as number | undefined,
  batchNo: '',
  quantity: 0,
  unitPrice: 0,
  expiryDate: '',
  minStock: 0 as number | undefined
})

const inventoryRules = {
  catalogId: [{ required: true, message: '请选择投入品', trigger: 'change' }],
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  batchNo: [{ required: true, message: '请输入批次号', trigger: 'blur' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }]
}

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const stockVisible = ref(false)
const stockTitle = ref('入库')
const stockType = ref('0')
const stockFormRef = ref()
const stockForm = reactive({
  catalogId: undefined as number | undefined,
  supplierId: undefined as number | undefined,
  quantity: 0,
  unit: '',
  batchNo: '',
  unitPrice: 0,
  usage: ''
})

const stockRules = {
  catalogId: [{ required: true, message: '请选择投入品', trigger: 'change' }],
  supplierId: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }]
}

const getList = () => {
  loading.value = true
  listInventory({ ...searchForm, ...queryParams }).then((res: any) => {
    const rows = Array.isArray(res.rows) ? res.rows : []
    inventoryList.value = rows.map((item: any) => ({
      ...item,
      unit: item.unit || catalogUnitMap[Number(item.catalogId)] || ''
    }))
    total.value = Number(res.total || 0)
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

const getOptions = () => {
  listCatalog({ status: '0', pageNum: 1, pageSize: 200 }).then((res: any) => {
    catalogOptions.value = Array.isArray(res) ? res : []
    catalogOptions.value.forEach((item: any) => {
      if (item.catalogId != null) {
        catalogUnitMap[Number(item.catalogId)] = item.unit || ''
      }
    })
    if (inventoryList.value.length) {
      inventoryList.value = inventoryList.value.map((item: any) => ({
        ...item,
        unit: item.unit || catalogUnitMap[Number(item.catalogId)] || ''
      }))
    }
  })
  listSupplier({ status: '0', pageNum: 1, pageSize: 200 }).then((res: any) => {
    supplierOptions.value = Array.isArray(res) ? res : []
  })
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const resetSearch = () => {
  searchForm.catalogName = ''
  searchForm.supplierName = ''
  searchForm.alertStatus = ''
  handleSearch()
}

const isLowStockAlert = (row: any) => {
  if (row.isLowStock === true) return true
  const qty = Number(row.quantity)
  const min = Number(row.minStock)
  if (Number.isFinite(min) && min > 0) {
    return qty <= min
  }
  return false
}

const handleAdd = () => {
  stockType.value = '0'
  stockTitle.value = '入库'
  resetStockForm()
  stockVisible.value = true
}

const handleOutbound = () => {
  stockType.value = '1'
  stockTitle.value = '出库'
  resetStockForm()
  stockVisible.value = true
}

const resetStockForm = () => {
  Object.assign(stockForm, {
    catalogId: undefined,
    supplierId: undefined,
    quantity: 0,
    unit: '',
    batchNo: '',
    unitPrice: 0,
    usage: ''
  })
  if (stockFormRef.value) stockFormRef.value.clearValidate()
}

const onStockCatalogChange = (catalogId: number) => {
  stockForm.unit = catalogUnitMap[catalogId] || ''
  stockForm.supplierId = undefined
  stockForm.batchNo = ''
  if (catalogId) {
    listInventory({ catalogId, pageNum: 1, pageSize: 5 }).then((res: any) => {
      const rows = Array.isArray(res.rows) ? res.rows : []
      if (rows.length > 0) {
        const first = rows[0]
        if (first.supplierId != null) {
          stockForm.supplierId = Number(first.supplierId)
        }
        if (first.batchNo) {
          stockForm.batchNo = first.batchNo
        }
        if (first.unitPrice != null) {
          stockForm.unitPrice = Number(first.unitPrice)
        }
        if (!stockForm.unit) {
          stockForm.unit = first.unit || catalogUnitMap[catalogId] || ''
        }
      }
    }).catch(() => {})
  }
}

const submitStock = () => {
  stockFormRef.value.validate((valid: boolean) => {
    if (!valid) return
    const typeDesc = stockType.value === '0' ? '入库' : '出库'
    ElMessageBox.confirm(`确认进行${typeDesc}操作？数量: ${stockForm.quantity} ${stockForm.unit || ''}`, '确认', {
      type: 'warning'
    }).then(() => {
      resolveInventoryAndStock()
    })
  })
}

const resolveInventoryAndStock = () => {
  listInventory({
    catalogId: stockForm.catalogId,
    supplierId: stockForm.supplierId,
    batchNo: stockForm.batchNo || undefined,
    pageNum: 1,
    pageSize: 1
  }).then((res: any) => {
    const rows = Array.isArray(res.rows) ? res.rows : []
    if (rows.length > 0) {
      doStockRecord(rows[0].inventoryId)
    } else if (stockType.value === '0') {
      addInventory({
        catalogId: stockForm.catalogId,
        supplierId: stockForm.supplierId,
        batchNo: stockForm.batchNo || new Date().toISOString().slice(0, 10).replace(/-/g, ''),
        quantity: 0,
        unitPrice: stockForm.unitPrice,
        minStock: 0
      }).then((addRes: any) => {
        const newId = addRes?.data?.inventoryId || addRes?.inventoryId
        if (newId) {
          doStockRecord(newId)
        } else {
          ElMessage.error('创建库存记录失败')
        }
      })
    } else {
      ElMessage.error('未找到匹配的库存记录，无法出库')
    }
  }).catch(() => {
    ElMessage.error('查询库存失败，请重试')
  })
}

const doStockRecord = (inventoryId: number) => {
  addStockRecord({
    inventoryId,
    type: stockType.value,
    quantity: stockForm.quantity,
    purpose: stockForm.usage || undefined,
    operatorId: userStore.userId || undefined,
    operatorName: userStore.name || undefined
  }).then(() => {
    ElMessage.success(`${stockType.value === '0' ? '入库' : '出库'}成功`)
    stockVisible.value = false
    getList()
  })
}

const handleEdit = (row: any) => {
  isEdit.value = true
  dialogTitle.value = '修改库存'
  resetForm()
  getInventory(row.inventoryId).then((res: any) => {
    const inventoryData = Array.isArray(res) ? (res[0] || {}) : (res || {})
    Object.assign(inventoryForm, inventoryData || row)
    dialogVisible.value = true
  }).catch(() => {
    Object.assign(inventoryForm, row)
    dialogVisible.value = true
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm('确定要删除该库存记录吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    delInventory(row.inventoryId).then(() => {
      ElMessage.success('删除成功')
      getList()
    })
  })
}

const handleSizeChange = (val: number) => {
  queryParams.pageSize = val
  queryParams.pageNum = 1
  getList()
}

const handleCurrentChange = (val: number) => {
  queryParams.pageNum = val
  getList()
}

const resetForm = () => {
  Object.assign(inventoryForm, {
    inventoryId: undefined,
    catalogId: undefined,
    supplierId: undefined,
    batchNo: '',
    quantity: 0,
    unitPrice: 0,
    expiryDate: '',
    minStock: 0
  })
  if (inventoryFormRef.value) inventoryFormRef.value.clearValidate()
}

const submitForm = () => {
  inventoryFormRef.value.validate((valid: boolean) => {
    if (valid) {
      const payload = {
        inventoryId: inventoryForm.inventoryId,
        catalogId: inventoryForm.catalogId,
        supplierId: inventoryForm.supplierId,
        batchNo: inventoryForm.batchNo,
        quantity: inventoryForm.quantity,
        unitPrice: inventoryForm.unitPrice,
        expiryDate: inventoryForm.expiryDate,
        minStock: inventoryForm.minStock
      }
      if (isEdit.value) {
        updateInventory(payload).then(() => {
          ElMessage.success('修改成功')
          dialogVisible.value = false
          getList()
        })
      } else {
        addInventory(payload).then(() => {
          ElMessage.success('入库成功')
          dialogVisible.value = false
          getList()
        })
      }
    }
  })
}

onMounted(() => {
  getOptions()
  getList()
})
</script>
