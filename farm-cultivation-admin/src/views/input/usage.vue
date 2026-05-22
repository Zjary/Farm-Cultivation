<template>
  <div class="card-container">
    <el-card shadow="never">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="地块名称">
            <el-input v-model="searchForm.plotName" placeholder="请输入地块名称" clearable />
          </el-form-item>
          <el-form-item label="投入品">
            <el-input v-model="searchForm.catalogName" placeholder="请输入投入品" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
            <el-button icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="table-actions">
          <el-button type="primary" icon="Plus" @click="handleAdd">手动添加使用记录</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="usageList" border style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="plotName" label="地块名称" min-width="150" align="center" />
        <el-table-column prop="cropName" label="作物" width="120" align="center" />
        <el-table-column prop="catalogName" label="投入品" min-width="150" align="center" />
        <el-table-column prop="usageQuantity" label="使用数量" width="120" align="center" />
        <el-table-column prop="unit" label="单位" width="80" align="center" />
        <el-table-column prop="operatorName" label="操作人" width="100" align="center" />
        <el-table-column prop="usageTime" label="使用时间" width="180" align="center" />
        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="scope">
            <el-button link type="primary" icon="Edit" @click="handleEdit(scope.row)">修改</el-button>
            <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)">删除</el-button>
            <el-button link type="success" @click="goAttachments(scope.row)">附件</el-button>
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
      <el-form ref="usageFormRef" :model="usageForm" :rules="usageRules" label-width="100px">
        <el-form-item label="地块" prop="plotId">
          <el-select v-model="usageForm.plotId" placeholder="请选择地块" style="width: 100%" filterable>
            <el-option v-for="item in plotOptions" :key="item.plotId" :label="item.plotName" :value="item.plotId" />
          </el-select>
        </el-form-item>
        <el-form-item label="作物" prop="cropId">
          <el-select v-model="usageForm.cropId" placeholder="请选择作物" style="width: 100%" filterable>
            <el-option v-for="item in cropOptions" :key="item.cropId" :label="item.cropName" :value="item.cropId" />
          </el-select>
        </el-form-item>
        <el-form-item label="种植计划" prop="planId">
          <el-select v-model="usageForm.planId" placeholder="请选择计划" style="width: 100%" filterable>
            <el-option v-for="item in planOptions" :key="item.planId" :label="item.planName" :value="item.planId" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联任务" prop="taskId">
          <el-select v-model="usageForm.taskId" placeholder="请选择任务" style="width: 100%" filterable>
            <el-option v-for="item in taskOptions" :key="item.taskId" :label="item.taskName" :value="item.taskId" />
          </el-select>
        </el-form-item>
        <el-form-item label="投入品" prop="inventoryId">
          <el-select v-model="usageForm.inventoryId" placeholder="请选择投入品" style="width: 100%" filterable>
            <el-option v-for="item in inventoryOptions" :key="item.inventoryId" :label="`${item.catalogName} - ${item.batchNo}`" :value="item.inventoryId" />
          </el-select>
        </el-form-item>
        <el-form-item label="使用数量" prop="usageQuantity">
          <el-input-number v-model="usageForm.usageQuantity" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="使用时间" prop="usageTime">
          <el-date-picker
            v-model="usageForm.usageTime"
            type="datetime"
            placeholder="选择使用时间"
            style="width: 100%"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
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
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listUsageRecord, addUsageRecord, getUsageRecord, updateUsageRecord, delUsageRecord, listInventory } from '@/api/input'
import { listPlot, listCrop } from '@/api/base'
import { listPlan } from '@/api/plant'
import { listTask } from '@/api/task'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const total = ref(0)
const usageList = ref<any[]>([])
const plotOptions = ref<any[]>([])
const cropOptions = ref<any[]>([])
const planOptions = ref<any[]>([])
const taskOptions = ref<any[]>([])
const inventoryOptions = ref<any[]>([])

const searchForm = reactive({
  plotName: '',
  catalogName: ''
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const dialogVisible = ref(false)
const dialogTitle = ref('新增使用记录')
const isEdit = ref(false)
const usageFormRef = ref()
const usageForm = reactive({
  usageId: undefined as number | undefined,
  plotId: undefined as number | undefined,
  cropId: undefined as number | undefined,
  planId: undefined as number | undefined,
  taskId: undefined as number | undefined,
  inventoryId: undefined as number | undefined,
  usageQuantity: 0,
  usageTime: '',
  operatorId: undefined as number | undefined,
  operatorName: ''
})

const usageRules = {
  plotId: [{ required: true, message: '请选择地块', trigger: 'change' }],
  cropId: [{ required: true, message: '请选择作物', trigger: 'change' }],
  planId: [{ required: true, message: '请选择种植计划', trigger: 'change' }],
  taskId: [{ required: true, message: '请选择任务', trigger: 'change' }],
  inventoryId: [{ required: true, message: '请选择投入品', trigger: 'change' }],
  usageQuantity: [{ required: true, message: '请输入使用数量', trigger: 'blur' }]
}

const getList = () => {
  loading.value = true
  listUsageRecord({ ...searchForm, ...queryParams }).then((res: any) => {
    usageList.value = Array.isArray(res.rows) ? res.rows : []
    total.value = Number(res.total || 0)
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

const getOptions = () => {
  listPlot({ pageNum: 1, pageSize: 100 }).then((res: any) => {
    plotOptions.value = Array.isArray(res.rows) ? res.rows : []
  })
  listCrop({ cropType: '0', pageNum: 1, pageSize: 100 }).then((res: any) => {
    cropOptions.value = Array.isArray(res.rows) ? res.rows : []
  })
  listPlan({ pageNum: 1, pageSize: 200 }).then((res: any) => {
    planOptions.value = Array.isArray(res.rows) ? res.rows : []
  })
  listTask({ pageNum: 1, pageSize: 200 }).then((res: any) => {
    taskOptions.value = Array.isArray(res?.rows) ? res.rows : (Array.isArray(res) ? res : [])
  })
  listInventory({ pageNum: 1, pageSize: 100 }).then((res: any) => {
    inventoryOptions.value = Array.isArray(res.rows) ? res.rows : []
  })
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const resetSearch = () => {
  searchForm.plotName = ''
  searchForm.catalogName = ''
  handleSearch()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增使用记录'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  dialogTitle.value = '修改使用记录'
  resetForm()
  getUsageRecord(row.usageId).then((res: any) => {
    Object.assign(usageForm, res || row)
    dialogVisible.value = true
  }).catch(() => {
    Object.assign(usageForm, row)
    dialogVisible.value = true
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm('确定删除该使用记录吗？删除后会同步回补库存数量。', '提示', {
    type: 'warning'
  }).then(() => {
    delUsageRecord(row.usageId).then(() => {
      ElMessage.success('删除成功')
      getList()
      getOptions()
    })
  })
}

const resetForm = () => {
  Object.assign(usageForm, {
    usageId: undefined,
    plotId: undefined,
    cropId: undefined,
    planId: undefined,
    taskId: undefined,
    inventoryId: undefined,
    usageQuantity: 0,
    usageTime: '',
    operatorId: userStore.userId || undefined,
    operatorName: userStore.name || ''
  })
  usageFormRef.value?.clearValidate()
}

const submitForm = () => {
  usageFormRef.value.validate((valid: boolean) => {
    if (valid) {
      const payload = {
        usageId: usageForm.usageId,
        plotId: usageForm.plotId,
        cropId: usageForm.cropId,
        planId: usageForm.planId,
        taskId: usageForm.taskId,
        inventoryId: usageForm.inventoryId,
        usageQuantity: usageForm.usageQuantity,
        usageTime: usageForm.usageTime,
        operatorId: usageForm.operatorId,
        operatorName: usageForm.operatorName
      }
      const request = isEdit.value ? updateUsageRecord(payload) : addUsageRecord(payload)
      request.then(() => {
        ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
        dialogVisible.value = false
        getList()
      })
    }
  })
}

const goAttachments = (row: any) => {
  router.push({
    path: '/process/attachments',
    query: { bizType: 'input_usage', bizId: String(row.usageId) }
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
  getOptions()
})
</script>