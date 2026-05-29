<template>
  <div class="card-container">
    <el-card shadow="never">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="计划名称">
            <el-input v-model="searchForm.planName" placeholder="计划名称" clearable />
          </el-form-item>
          <el-form-item label="计划编号">
            <el-input v-model="searchForm.planNo" placeholder="计划编号" clearable />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 130px">
              <el-option v-for="(label, key) in statusOptions" :key="key" :label="label" :value="key" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
            <el-button icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="table-actions">
          <el-button type="primary" icon="Plus" @click="handleAdd">新建计划</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="planList" border style="width: 100%">
        <el-table-column prop="planNo" label="计划编号" width="150" align="center" show-overflow-tooltip />
        <el-table-column prop="planName" label="计划名称" min-width="160" align="center" show-overflow-tooltip />
        <el-table-column label="年度/季次" width="110" align="center">
          <template #default="scope">
            {{ scope.row.year ?? '-' }} / {{ scope.row.season || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="作物" width="120" align="center" show-overflow-tooltip>
          <template #default="scope">
            {{ cropLabel(scope.row) }}
          </template>
        </el-table-column>
        <el-table-column label="种子档案" min-width="160" align="center" show-overflow-tooltip>
          <template #default="scope">
            {{ seedCropLabel(scope.row) }}
          </template>
        </el-table-column>
        <el-table-column label="地块" width="130" align="center" show-overflow-tooltip>
          <template #default="scope">
            {{ plotLabel(scope.row) }}
          </template>
        </el-table-column>
        <el-table-column label="预计面积(亩)" width="120" align="center">
          <template #default="scope">{{ scope.row.expectedArea ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="预计产量(kg)" width="120" align="center">
          <template #default="scope">{{ scope.row.expectedYield ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="起止日期" width="200" align="center">
          <template #default="scope">
            {{ fmtDate(scope.row.startTime) }} ~ {{ fmtDate(scope.row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusLabel(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="360" fixed="right" align="center">
          <template #default="scope">
            <el-button link type="primary" @click="handleDetail(scope.row)">详情</el-button>
            <el-button link type="warning" @click="goHarvest(scope.row)">采收</el-button>
            <el-button link type="success" @click="handleGenerateTrace(scope.row)">生成溯源</el-button>
            <el-button link type="info" @click="goAttachments(scope.row)">附件</el-button>
            <el-button link type="primary" @click="handleEdit(scope.row)" v-if="canEdit(scope.row)">编辑</el-button>
            <el-button link type="warning" v-if="canChange(scope.row)" @click="handleCreateChange(scope.row)">发起变更</el-button>
            <el-button link type="warning" v-if="scope.row.status === '0' || scope.row.status === '4'" @click="submitAudit(scope.row)">
              {{ scope.row.status === '4' ? '重新提交审核' : '提交审核' }}
            </el-button>
            <el-button link type="success" v-if="scope.row.status === '1'" @click="patchStatus(scope.row, '2')">开始执行</el-button>
            <el-button link type="success" v-if="scope.row.status === '2'" @click="patchStatus(scope.row, '3')">完成</el-button>
            <el-button link type="danger" v-if="scope.row.status === '2'" @click="patchStatus(scope.row, '6')">终止</el-button>
            <el-button link type="info" v-if="scope.row.status === '3'" @click="patchStatus(scope.row, '5')">归档</el-button>
            <el-button link type="danger" v-if="canDelete(scope.row)" @click="handleDelete(scope.row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="680px" append-to-body>
      <el-form ref="planFormRef" :model="planForm" :rules="planRules" label-width="110px">
        <el-form-item label="计划名称" prop="planName">
          <el-input v-model="planForm.planName" placeholder="如：2026 春季小麦种植计划" />
        </el-form-item>
        <el-row>
          <el-col :span="12">
            <el-form-item label="年度" prop="year">
              <el-input-number v-model="planForm.year" :min="2000" :max="2100" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="季次/批次" prop="season">
              <el-input v-model="planForm.season" placeholder="如春播、夏收批次等" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="地块" prop="plotId">
              <el-select v-model="planForm.plotId" placeholder="选择地块" style="width: 100%" filterable @change="onPlotChange">
                <el-option
                  v-for="p in plotOptions"
                  :key="p.plotId"
                  :label="`${p.plotNo || ''} ${p.location || ''}`"
                  :value="p.plotId"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="作物" prop="cropId">
              <el-select v-model="planForm.cropId" placeholder="选择作物" style="width: 100%" filterable @change="onCropChange">
                <el-option
                  v-for="c in cropOptions"
                  :key="c.cropId"
                  :label="`${c.cropName || ''}（${c.variety || ''}）`"
                  :value="c.cropId"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="种子档案" prop="seedCropId">
          <el-select v-model="planForm.seedCropId" placeholder="选择种子档案" style="width: 100%" filterable>
            <el-option
              v-for="c in seedCropOptions"
              :key="c.cropId"
              :label="seedCropOptionLabel(c)"
              :value="c.cropId"
            />
          </el-select>
        </el-form-item>
        <el-row>
          <el-col :span="12">
            <el-form-item label="预计面积(亩)" prop="expectedArea">
              <el-input-number v-model="planForm.expectedArea" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="预计产量(kg)" prop="expectedYield">
              <el-input-number v-model="planForm.expectedYield" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="计划周期" prop="dateRange">
          <el-date-picker
            v-model="planForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始"
            end-placeholder="结束"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="planForm.remark" type="textarea" :rows="3" placeholder="补充说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" title="种植计划全过程详情" width="900px" append-to-body>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="计划编号">{{ currentPlan.planNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="计划名称">{{ currentPlan.planName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="作物">{{ cropLabel(currentPlan) }}</el-descriptions-item>
          <el-descriptions-item label="种子档案">{{ seedCropLabel(currentPlan) }}</el-descriptions-item>
        <el-descriptions-item label="地块">{{ plotLabel(currentPlan) }}</el-descriptions-item>
        <el-descriptions-item label="周期">{{ fmtDate(currentPlan.startTime) }} ~ {{ fmtDate(currentPlan.endTime) }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ getStatusLabel(currentPlan.status) }}</el-descriptions-item>
      </el-descriptions>

      <el-divider content-position="left">关联任务</el-divider>
      <el-table :data="relatedTasks" border size="small">
        <el-table-column prop="taskName" label="任务名称" min-width="150" />
        <el-table-column prop="taskType" label="类型" width="100" />
        <el-table-column prop="executorName" label="执行人" width="100" />
        <el-table-column prop="status" label="状态" width="100" />
      </el-table>

      <el-divider content-position="left">投入品使用记录</el-divider>
      <el-table :data="relatedUsages" border size="small">
        <el-table-column prop="catalogName" label="投入品" min-width="150" />
        <el-table-column prop="usageQuantity" label="使用数量" width="120" />
        <el-table-column prop="operatorName" label="操作人" width="100" />
        <el-table-column prop="usageTime" label="使用时间" width="180" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listPlan, getPlan, addPlan, updatePlan, delPlan, changePlanStatus } from '@/api/plant'
import { listPlot, listCrop } from '@/api/base'
import { listTask } from '@/api/task'
import { listUsageRecord } from '@/api/input'
import { generateTraceData } from '@/api/trace'

const router = useRouter()
const route = useRoute()

const statusOptions: Record<string, string> = {
  '0': '草稿',
  '1': '审核中',
  '2': '执行中',
  '3': '已完成',
  '4': '已驳回',
  '5': '已归档',
  '6': '已终止'
}

const loading = ref(false)
const total = ref(0)
const planList = ref<any[]>([])
const plotOptions = ref<any[]>([])
const cropOptions = ref<any[]>([])
const seedCropOptions = ref<any[]>([])

const searchForm = reactive({
  planName: '',
  planNo: '',
  status: ''
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const dialogVisible = ref(false)
const detailVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const planFormRef = ref()
const currentPlan = ref<any>({})
const relatedTasks = ref<any[]>([])
const relatedUsages = ref<any[]>([])

const planForm = reactive({
  planId: undefined as number | undefined,
  planNo: '',
  planName: '',
  year: new Date().getFullYear(),
  season: '',
  plotId: undefined as number | undefined,
  cropId: undefined as number | undefined,
  seedCropId: undefined as number | undefined,
  expectedArea: undefined as number | undefined,
  expectedYield: undefined as number | undefined,
  dateRange: [] as string[],
  remark: '',
  status: '0'
})

const planRules = {
  planName: [{ required: true, message: '请输入计划名称', trigger: 'blur' }],
  plotId: [{ required: true, message: '请选择地块', trigger: 'change' }],
  cropId: [{ required: true, message: '请选择作物', trigger: 'change' }],
  seedCropId: [{ required: true, message: '请选择种子档案', trigger: 'change' }],
  dateRange: [{ required: true, message: '请选择计划周期', trigger: 'change' }]
}

const fmtDate = (v: any) => {
  if (v == null || v === '') return ''
  const s = typeof v === 'string' ? v : String(v)
  return s.length >= 10 ? s.slice(0, 10) : s
}

const formatDateTime = (v: any) => {
  if (v == null || v === '') return ''
  const date = new Date(v)
  if (Number.isNaN(date.getTime())) {
    const text = String(v)
    return text.length >= 19 ? text.slice(0, 19) : text
  }
  const pad = (value: number) => String(value).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}

const cropLabel = (row: any) => {
  if (row.crop && row.crop.cropName) {
    return row.crop.variety ? `${row.crop.cropName}（${row.crop.variety}）` : row.crop.cropName
  }
  return row.cropName || '-'
}

const seedCropOptionLabel = (row: any) => {
  const name = row.cropName || '未命名种子'
  const variety = row.variety ? `（${row.variety}）` : ''
  const batch = row.seedBatchNo ? ` - ${row.seedBatchNo}` : ''
  return `${name}${variety}${batch}`
}

const seedCropLabel = (row: any) => {
  if (row.seedCrop && row.seedCrop.cropName) {
    return seedCropOptionLabel(row.seedCrop)
  }
  return row.seedCropName || '-'
}

const plotLabel = (row: any) => {
  if (row.plot) {
    const a = row.plot.plotNo || ''
    const b = row.plot.location || ''
    return `${a} ${b}`.trim() || '-'
  }
  return row.plotName || '-'
}

const getStatusLabel = (status: string) => statusOptions[status] || '未知'

const getStatusType = (status: string) => {
  const map: Record<string, string> = {
    '0': 'info',
    '1': 'warning',
    '2': 'success',
    '3': 'primary',
    '4': 'danger',
    '5': '',
    '6': 'danger'
  }
  return map[status] || 'info'
}

const canEdit = (row: any) => ['0', '4'].includes(String(row.status))
const canChange = (row: any) => ['2'].includes(String(row.status))

const canDelete = (row: any) => ['0', '4'].includes(String(row.status))

const getList = () => {
  loading.value = true
  listPlan({ ...searchForm, ...queryParams })
    .then((res: any) => {
      const arr = Array.isArray(res.rows) ? res.rows : []
      planList.value = arr
      total.value = Number(res.total || 0)
      loading.value = false
    })
    .catch(() => {
      loading.value = false
    })
}

const loadOptions = () => {
  // 仅加载空闲状态的地块（status='0'），种植中和休耕的地块不可选
  listPlot({ pageNum: 1, pageSize: 500, status: '0' }).then((res: any) => {
    plotOptions.value = Array.isArray(res.rows) ? res.rows : []
  })
  listCrop({ cropType: '0', pageNum: 1, pageSize: 500 }).then((res: any) => {
    cropOptions.value = Array.isArray(res.rows) ? res.rows : []
  })
  listCrop({ cropType: '1', pageNum: 1, pageSize: 500 }).then((res: any) => {
    seedCropOptions.value = Array.isArray(res.rows) ? res.rows : []
  })
}

/** 选择地块后自动带出预计面积 */
const onPlotChange = (plotId: number | undefined) => {
  if (plotId == null) {
    planForm.expectedArea = undefined
    return
  }
  const selected = plotOptions.value.find((p: any) => p.plotId === plotId)
  if (selected && selected.area != null) {
    planForm.expectedArea = Number(selected.area)
  }
}

/** 选择作物后，若该作物有对应的种子档案，自动带出 */
const onCropChange = (cropId: number | undefined) => {
  if (cropId == null) {
    planForm.seedCropId = undefined
    return
  }
  const selectedCrop = cropOptions.value.find((c: any) => c.cropId === cropId)
  if (!selectedCrop) return
  // 在种子档案中查找同名同品种的种子，找不到则清空
  const matchedSeed = seedCropOptions.value.find(
    (s: any) => s.cropName === selectedCrop.cropName && s.variety === selectedCrop.variety
  )
  planForm.seedCropId = matchedSeed ? matchedSeed.cropId : undefined
}

const resetFormModel = () => {
  Object.assign(planForm, {
    planId: undefined,
    planNo: '',
    planName: '',
    year: new Date().getFullYear(),
    season: '',
    plotId: undefined,
    cropId: undefined,
    seedCropId: undefined,
    expectedArea: undefined,
    expectedYield: undefined,
    dateRange: [],
    remark: '',
    status: '0'
  })
  planFormRef.value?.clearValidate?.()
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const resetSearch = () => {
  searchForm.planName = ''
  searchForm.planNo = ''
  searchForm.status = ''
  handleSearch()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新建种植计划'
  resetFormModel()
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  dialogTitle.value = '修改种植计划'
  resetFormModel()
  getPlan(row.planId)
    .then((res: any) => {
      const data = res && typeof res === 'object' ? res : row
      fillFormFromRow(data)
      dialogVisible.value = true
    })
    .catch(() => {
      fillFormFromRow(row)
      dialogVisible.value = true
    })
}

const handleCreateChange = (row: any) => {
  router.push({
    path: '/process/plan-change',
    query: {
      planId: String(row.planId),
      planName: row.planName || ''
    }
  })
}

const goHarvest = (row: any) => {
  router.push({
    path: '/process/harvest',
    query: {
      planId: String(row.planId)
    }
  })
}

const fillFormFromRow = (data: any) => {
  if (data.plotId && data.plot && !plotOptions.value.some((p: any) => p.plotId === data.plotId)) {
    plotOptions.value = [data.plot, ...plotOptions.value]
  }
  Object.assign(planForm, {
    planId: data.planId,
    planNo: data.planNo || '',
    planName: data.planName || '',
    year: data.year ?? new Date().getFullYear(),
    season: data.season || '',
    plotId: data.plotId,
    cropId: data.cropId,
    seedCropId: data.seedCropId,
    expectedArea: data.expectedArea != null ? Number(data.expectedArea) : undefined,
    expectedYield: data.expectedYield != null ? Number(data.expectedYield) : undefined,
    remark: data.remark || '',
    status: data.status || '0',
    dateRange: data.startTime && data.endTime ? [formatDateTime(data.startTime), formatDateTime(data.endTime)] : []
  })
}

const buildPayload = () => {
  const payload: any = {
    planName: planForm.planName,
    year: planForm.year,
    season: planForm.season || undefined,
    plotId: planForm.plotId,
    cropId: planForm.cropId,
    seedCropId: planForm.seedCropId,
    expectedArea: planForm.expectedArea,
    expectedYield: planForm.expectedYield,
    remark: planForm.remark,
    status: planForm.status  // 添加状态字段
  }
  if (planForm.dateRange && planForm.dateRange.length === 2) {
    payload.startTime = planForm.dateRange[0]
    payload.endTime = planForm.dateRange[1]
  }
  if (isEdit.value && planForm.planId) {
    payload.planId = planForm.planId
    if (planForm.planNo) payload.planNo = planForm.planNo
  }
  return payload
}

const submitForm = () => {
  planFormRef.value.validate((valid: boolean) => {
    if (!valid) return
    const data = buildPayload()
    if (isEdit.value) {
      updatePlan(data).then(() => {
        ElMessage.success('修改成功')
        dialogVisible.value = false
        getList()
      })
    } else {
      addPlan(data).then(() => {
        ElMessage.success('新增成功')
        dialogVisible.value = false
        getList()
      })
    }
  })
}

const patchStatus = (row: any, status: string) => {
  const labels: Record<string, string> = {
    '1': '提交审核',
    '2': '开始执行',
    '3': '标记为已完成',
    '5': '归档该计划',
    '6': '终止该计划'
  }
  ElMessageBox.confirm(labels[status] || '确认更新状态？', '提示', { type: 'warning' }).then(() => {
    changePlanStatus(row.planId, status).then(() => {
      ElMessage.success('状态已更新')
      getList()
    })
  })
}

const submitAudit = (row: any) => {
  ElMessageBox.confirm('提交后计划将进入「审核中」，请在「计划审核」菜单中处理。', '提交审核', { type: 'info' }).then(() => {
    changePlanStatus(row.planId, '1').then(() => {
      ElMessage.success('已提交审核')
      getList()
    })
  })
}

const handleDetail = (row: any) => {
  currentPlan.value = row
  relatedTasks.value = []
  relatedUsages.value = []
  detailVisible.value = true
  listTask({ planId: row.planId }).then((res: any) => {
    relatedTasks.value = Array.isArray(res) ? res : []
  })
  listUsageRecord({ planId: row.planId }).then((res: any) => {
    relatedUsages.value = Array.isArray(res.rows) ? res.rows : []
  })
}

const handleGenerateTrace = (row: any) => {
  ElMessageBox.confirm(`确定要为计划「${row.planName}」生成溯源记录、二维码和报告吗？`, '生成溯源', { type: 'info' }).then(() => {
    generateTraceData(row.planId).then((res: any) => {
      ElMessage.success(`溯源生成成功：${res.traceNo || ''}`)
      router.push('/trace/record')
    })
  })
}

const goAttachments = (row: any) => {
  router.push({
    path: '/process/attachments',
    query: { bizType: 'plant_plan', bizId: String(row.planId) }
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定删除计划「${row.planName}」吗？`, '警告', { type: 'warning' }).then(() => {
    delPlan(row.planId).then(() => {
      ElMessage.success('已删除')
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

const openEditFromQuery = (planId: number | undefined) => {
  if (!planId) return
  handleEdit({ planId })
}

onMounted(() => {
  loadOptions()
  getList()
  const editPlanId = route.query.editPlanId
  if (editPlanId) {
    openEditFromQuery(Number(editPlanId))
    router.replace({ query: {} })
  }
})

watch(
  () => route.query.editPlanId,
  (value) => {
    const planId = value ? Number(value) : undefined
    if (planId && !Number.isNaN(planId)) {
      openEditFromQuery(planId)
    }
  },
  { immediate: true }
)
</script>
