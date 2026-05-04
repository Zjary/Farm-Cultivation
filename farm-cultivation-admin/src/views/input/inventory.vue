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
        <el-table-column prop="quantity" label="库存数量" width="120" align="center">
          <template #default="scope">
            <el-tag :type="Number(scope.row.quantity) < 10 ? 'danger' : 'success'">
              {{ scope.row.quantity }}
            </el-tag>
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
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listInventory, getInventory, addInventory, updateInventory, delInventory, listCatalog, listSupplier } from '@/api/input'

const loading = ref(false)
const total = ref(0)
const inventoryList = ref<any[]>([])
const catalogUnitMap = reactive<Record<number, string>>({})

const searchForm = reactive({
  catalogName: '',
  supplierName: ''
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
  expiryDate: ''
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
  handleSearch()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '入库'
  resetForm()
  dialogVisible.value = true
}

const handleOutbound = () => {
  ElMessageBox.confirm('出库请前往「库存流水」新增出库记录；此处仅维护库存主数据。', '提示', {
    confirmButtonText: '知道了',
    showCancelButton: false,
    type: 'info'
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
    expiryDate: ''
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
        expiryDate: inventoryForm.expiryDate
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
