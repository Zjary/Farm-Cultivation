<template>
  <div class="card-container">
    <el-card shadow="never">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="投入品名称">
            <el-input v-model="searchForm.catalogName" placeholder="请输入名称" clearable />
          </el-form-item>
          <el-form-item label="类型">
            <el-select v-model="searchForm.type" placeholder="选择类型" clearable style="width: 120px">
              <el-option label="入库" value="0" />
              <el-option label="出库" value="1" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
            <el-button icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="table-actions">
          <el-button type="primary" icon="Plus" @click="handleAdd">新增记录</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="recordList" border style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="catalogName" label="投入品名称" min-width="150" align="center" />
        <el-table-column prop="type" label="类型" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.type === '0' ? 'success' : 'warning'">
              {{ scope.row.type === '0' ? '入库' : '出库' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="数量" width="120" align="center" />
        <el-table-column prop="unit" label="单位" width="80" align="center" />
        <el-table-column prop="operatorName" label="操作人" width="100" align="center" />
        <el-table-column prop="purpose" label="用途" min-width="150" align="center" show-overflow-tooltip />
        <el-table-column prop="createTime" label="操作时间" width="180" align="center" />
        <el-table-column label="操作" width="220" fixed="right" align="center">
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
      <el-form ref="recordFormRef" :model="recordForm" :rules="recordRules" label-width="100px">
        <el-form-item label="库存记录" prop="inventoryId">
          <el-select v-model="recordForm.inventoryId" placeholder="请选择库存记录" style="width: 100%" filterable>
            <el-option v-for="item in inventoryOptions" :key="item.inventoryId" :label="`${item.catalogName} - ${item.batchNo}`" :value="item.inventoryId" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="recordForm.type">
            <el-radio value="0">入库</el-radio>
            <el-radio value="1">出库</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="recordForm.quantity" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="关联任务" prop="taskId">
          <el-select v-model="recordForm.taskId" placeholder="请选择任务" style="width: 100%" filterable clearable>
            <el-option v-for="item in taskOptions" :key="item.taskId" :label="item.taskName" :value="item.taskId" />
          </el-select>
        </el-form-item>
        <el-form-item label="用途" prop="purpose">
          <el-input v-model="recordForm.purpose" type="textarea" placeholder="请输入用途" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="recordForm.remark" type="textarea" placeholder="请输入备注" />
        </el-form-item>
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
import { listStockRecord, addStockRecord, getStockRecord, updateStockRecord, delStockRecord, listInventory } from '@/api/input'
import { listTask } from '@/api/task'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const loading = ref(false)
const total = ref(0)
const recordList = ref<any[]>([])
const inventoryOptions = ref<any[]>([])
const taskOptions = ref<any[]>([])

const searchForm = reactive({
  catalogName: '',
  type: ''
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const dialogVisible = ref(false)
const dialogTitle = ref('新增库存记录')
const isEdit = ref(false)
const recordFormRef = ref()
const recordForm = reactive({
  recordId: undefined as number | undefined,
  inventoryId: undefined,
  type: '0',
  quantity: 0,
  operatorId: undefined as number | undefined,
  operatorName: '',
  purpose: '',
  taskId: undefined as number | undefined,
  remark: ''
})

const recordRules = {
  inventoryId: [{ required: true, message: '请选择库存记录', trigger: 'change' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }]
}

const getList = () => {
  loading.value = true
  listStockRecord({ ...searchForm, ...queryParams }).then((res: any) => {
    recordList.value = Array.isArray(res.rows) ? res.rows : []
    total.value = Number(res.total || 0)
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

const getInventoryOptions = () => {
  listInventory({ pageNum: 1, pageSize: 100 }).then((res: any) => {
    inventoryOptions.value = Array.isArray(res.rows) ? res.rows : []
  })
}

const getTaskOptions = () => {
  listTask({ pageNum: 1, pageSize: 200 }).then((res: any) => {
    taskOptions.value = Array.isArray(res?.rows) ? res.rows : (Array.isArray(res) ? res : [])
  })
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const resetSearch = () => {
  searchForm.catalogName = ''
  searchForm.type = ''
  handleSearch()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增库存记录'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  dialogTitle.value = '修改库存记录'
  resetForm()
  getStockRecord(row.recordId).then((res: any) => {
    Object.assign(recordForm, res || row)
    dialogVisible.value = true
  }).catch(() => {
    Object.assign(recordForm, row)
    dialogVisible.value = true
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm('确定删除该库存流水吗？删除后会同步回滚库存数量。', '提示', {
    type: 'warning'
  }).then(() => {
    delStockRecord(row.recordId).then(() => {
      ElMessage.success('删除成功')
      getList()
      getInventoryOptions()
    })
  })
}

const resetForm = () => {
  Object.assign(recordForm, {
    recordId: undefined,
    inventoryId: undefined,
    type: '0',
    quantity: 0,
    operatorId: userStore.userId || undefined,
    operatorName: userStore.name || '',
    purpose: '',
    taskId: undefined,
    remark: ''
  })
  recordFormRef.value?.clearValidate()
}

const submitForm = () => {
  recordFormRef.value.validate((valid: boolean) => {
    if (valid) {
      const payload = {
        recordId: recordForm.recordId,
        inventoryId: recordForm.inventoryId,
        type: recordForm.type,
        quantity: recordForm.quantity,
        operatorId: recordForm.operatorId,
        operatorName: recordForm.operatorName,
        purpose: recordForm.purpose,
        taskId: recordForm.taskId,
        remark: recordForm.remark
      }
      const request = isEdit.value ? updateStockRecord(payload) : addStockRecord(payload)
      request.then(() => {
        ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
        dialogVisible.value = false
        getList()
      })
    }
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

onMounted(() => {
  getList()
  getInventoryOptions()
  getTaskOptions()
})
</script>