<template>
  <div class="card-container">
    <el-card shadow="never">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="计划名称">
            <el-input v-model="searchForm.planName" placeholder="请输入计划名称" clearable />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 140px">
              <el-option label="草稿" value="0" />
              <el-option label="已完成" value="1" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
            <el-button icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="table-actions">
          <el-button type="primary" icon="Plus" @click="handleAdd">登记采收</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="harvestList" border style="width: 100%">
        <el-table-column prop="harvestNo" label="采收单号" width="180" align="center" />
        <el-table-column prop="planName" label="种植计划" min-width="180" align="center" show-overflow-tooltip />
        <el-table-column prop="cropName" label="作物" width="120" align="center" />
        <el-table-column prop="seedBatchNo" label="种子批次" min-width="140" align="center" show-overflow-tooltip />
        <el-table-column prop="harvestDate" label="采收日期" width="170" align="center" />
        <el-table-column prop="harvesterName" label="采收人" width="100" align="center" />
        <el-table-column prop="harvestQuantity" label="采收数量" width="120" align="center">
          <template #default="scope">
            {{ scope.row.harvestQuantity ?? '-' }} {{ scope.row.unit || '' }}
          </template>
        </el-table-column>
        <el-table-column prop="batchNo" label="采收批次" min-width="160" align="center" show-overflow-tooltip />
        <el-table-column prop="qualityStatus" label="质量状态" width="120" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === '1' ? 'success' : 'info'">
              {{ scope.row.status === '1' ? '已完成' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right" align="center">
          <template #default="scope">
            <el-button link type="primary" @click="handleEdit(scope.row)" :disabled="scope.row.status === '1'">编辑</el-button>
            <el-button link type="success" @click="handleFinish(scope.row)" :disabled="scope.row.status === '1'">完成采收</el-button>
            <el-button link type="info" @click="goAttachments(scope.row)">采收图片</el-button>
            <el-button link type="danger" @click="handleDelete(scope.row)" :disabled="scope.row.status === '1'">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="720px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="种植计划" prop="planId">
          <el-select v-model="form.planId" placeholder="请选择种植计划" filterable style="width: 100%" @change="onPlanChange">
            <el-option
              v-for="item in planOptions"
              :key="item.planId"
              :label="item.planName || item.planNo"
              :value="item.planId"
            />
          </el-select>
        </el-form-item>
        <el-row>
          <el-col :span="12">
            <el-form-item label="作物">
              <el-input :model-value="selectedPlan?.crop?.cropName || selectedPlan?.cropName || ''" disabled />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="种子档案">
              <el-input :model-value="seedLabel(selectedPlan)" disabled />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="采收日期" prop="harvestDate">
              <el-date-picker v-model="form.harvestDate" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="采收人" prop="harvesterName">
              <el-input v-model="form.harvesterName" placeholder="请输入采收人" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="采收数量" prop="harvestQuantity">
              <el-input-number v-model="form.harvestQuantity" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="单位" prop="unit">
              <el-input v-model="form.unit" placeholder="默认 kg" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="采收批次">
              <el-input v-model="form.batchNo" placeholder="留空自动生成" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="质量状态">
              <el-select v-model="form.qualityStatus" placeholder="可选" style="width: 100%">
                <el-option label="待检测" value="待检测" />
                <el-option label="合格" value="合格" />
                <el-option label="待复检" value="待复检" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="可填写采收说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { addHarvest, delHarvest, finishHarvest, getHarvest, listHarvest, listPlan, updateHarvest } from '@/api/plant'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const total = ref(0)
const harvestList = ref<any[]>([])
const planOptions = ref<any[]>([])
const selectedPlan = ref<any | null>(null)

const searchForm = reactive({
  planName: '',
  status: ''
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  planId: undefined as number | undefined
})

const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const formRef = ref()

const form = reactive({
  harvestId: undefined as number | undefined,
  planId: undefined as number | undefined,
  harvestDate: '',
  harvesterId: undefined as number | undefined,
  harvesterName: '',
  harvestQuantity: undefined as number | undefined,
  unit: 'kg',
  batchNo: '',
  qualityStatus: '',
  remark: ''
})

const rules = {
  planId: [{ required: true, message: '请选择种植计划', trigger: 'change' }],
  harvestDate: [{ required: true, message: '请选择采收日期', trigger: 'change' }],
  harvesterName: [{ required: true, message: '请输入采收人', trigger: 'blur' }],
  harvestQuantity: [{ required: true, message: '请输入采收数量', trigger: 'blur' }]
}

const seedLabel = (plan: any) => {
  if (!plan) return ''
  const seedCrop = plan.seedCrop || {}
  const name = seedCrop.cropName || plan.seedCropName || ''
  const variety = seedCrop.variety ? `（${seedCrop.variety}）` : ''
  const batch = seedCrop.seedBatchNo || plan.seedBatchNo
  return `${name}${variety}${batch ? ` - ${batch}` : ''}`
}

const getList = () => {
  loading.value = true
  listHarvest({
    ...searchForm,
    ...queryParams,
    planId: queryParams.planId || undefined
  }).then((res: any) => {
    harvestList.value = Array.isArray(res.rows) ? res.rows : []
    total.value = Number(res.total || 0)
  }).finally(() => {
    loading.value = false
  })
}

const loadPlans = () => {
  listPlan({ pageNum: 1, pageSize: 500 }).then((res: any) => {
    planOptions.value = Array.isArray(res.rows) ? res.rows : []
    if (queryParams.planId) {
      selectedPlan.value = planOptions.value.find((item: any) => item.planId === queryParams.planId) || null
    }
  })
}

const resetForm = () => {
  Object.assign(form, {
    harvestId: undefined,
    planId: queryParams.planId,
    harvestDate: '',
    harvesterId: userStore.userId || undefined,
    harvesterName: userStore.name || '',
    harvestQuantity: undefined,
    unit: 'kg',
    batchNo: '',
    qualityStatus: '',
    remark: ''
  })
  selectedPlan.value = planOptions.value.find((item: any) => item.planId === form.planId) || null
  formRef.value?.clearValidate?.()
}

const onPlanChange = (planId: number) => {
  selectedPlan.value = planOptions.value.find((item: any) => item.planId === planId) || null
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const resetSearch = () => {
  searchForm.planName = ''
  searchForm.status = ''
  queryParams.planId = route.query.planId ? Number(route.query.planId) : undefined
  handleSearch()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '登记采收'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  dialogTitle.value = '修改采收记录'
  resetForm()
  getHarvest(row.harvestId).then((res: any) => {
    const data = res && typeof res === 'object' ? res : row
    Object.assign(form, {
      harvestId: data.harvestId,
      planId: data.planId,
      harvestDate: data.harvestDate,
      harvesterId: data.harvesterId,
      harvesterName: data.harvesterName || '',
      harvestQuantity: data.harvestQuantity != null ? Number(data.harvestQuantity) : undefined,
      unit: data.unit || 'kg',
      batchNo: data.batchNo || '',
      qualityStatus: data.qualityStatus || '',
      remark: data.remark || ''
    })
    selectedPlan.value = planOptions.value.find((item: any) => item.planId === form.planId) || null
    dialogVisible.value = true
  })
}

const handleFinish = (row: any) => {
  ElMessageBox.confirm(`确认将采收记录「${row.harvestNo}」标记为已完成吗？`, '提示', { type: 'warning' }).then(() => {
    finishHarvest(row.harvestId).then(() => {
      ElMessage.success('采收已完成')
      getList()
    })
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确认删除采收记录「${row.harvestNo}」吗？`, '警告', { type: 'warning' }).then(() => {
    delHarvest(row.harvestId).then(() => {
      ElMessage.success('删除成功')
      getList()
    })
  })
}

const goAttachments = (row: any) => {
  router.push({
    path: '/process/attachments',
    query: {
      bizType: 'harvest_image',
      bizId: String(row.harvestId)
    }
  })
}

const submitForm = () => {
  formRef.value.validate((valid: boolean) => {
    if (!valid) return
    const payload = {
      harvestId: form.harvestId,
      planId: form.planId,
      harvestDate: form.harvestDate,
      harvesterId: form.harvesterId,
      harvesterName: form.harvesterName,
      harvestQuantity: form.harvestQuantity,
      unit: form.unit,
      batchNo: form.batchNo || undefined,
      qualityStatus: form.qualityStatus || undefined,
      remark: form.remark
    }
    const request = isEdit.value ? updateHarvest(payload) : addHarvest(payload)
    request.then(() => {
      ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
      dialogVisible.value = false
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

onMounted(() => {
  queryParams.planId = route.query.planId ? Number(route.query.planId) : undefined
  loadPlans()
  getList()
})
</script>
