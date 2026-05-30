<template>
  <div class="card-container">
    <el-card shadow="never" header="计划变更">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="计划ID">
            <el-input v-model="searchForm.planId" placeholder="筛选" clearable style="width: 120px" />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 120px">
              <el-option label="待审核" value="0" />
              <el-option label="已生效" value="1" />
              <el-option label="已驳回" value="2" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
            <el-button icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="table-actions">
          <el-button type="primary" icon="Plus" @click="openDialog">发起变更</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="changeList" border style="width: 100%">
        <el-table-column prop="changeId" label="变更ID" width="90" align="center" />
        <el-table-column prop="planId" label="计划ID" width="90" align="center" />
        <el-table-column label="计划名称" min-width="140" align="center" show-overflow-tooltip>
          <template #default="scope">
            {{ planNameMap[scope.row.planId] || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="changeReason" label="变更原因" min-width="140" show-overflow-tooltip />
        <el-table-column label="变更内容" min-width="240" show-overflow-tooltip>
          <template #default="scope">
            {{ getChangeSummary(scope.row.changeContent) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="statusTag(scope.row.status)">{{ statusLabel(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" align="center" />
        <el-table-column label="操作" width="160" fixed="right" align="center">
          <template #default="scope">
            <el-button link type="success" v-if="scope.row.status === '0'" @click="patch(scope.row, '1')">生效</el-button>
            <el-button link type="danger" v-if="scope.row.status === '0'" @click="patch(scope.row, '2')">驳回</el-button>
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
          @current-change="handlePage"
          @size-change="handleSizeChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="visible" title="发起计划变更" width="720px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
        <el-form-item label="计划" prop="planId">
          <el-select v-model="form.planId" placeholder="选择执行中的计划" style="width: 100%" filterable @change="handlePlanChange">
            <el-option v-for="p in planOptions" :key="p.planId" :label="`${p.planNo || ''} ${p.planName}`" :value="p.planId" />
          </el-select>
        </el-form-item>

        <el-alert
          v-if="selectedPlan"
          :title="`当前计划：${selectedPlan.planName || ''}，状态：执行中。变更生效后将回写主计划。`"
          type="info"
          :closable="false"
          show-icon
          class="change-alert"
        />

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="计划名称">
              <el-input v-model="form.nextPlanName" placeholder="计划名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="目标地块">
              <el-select v-model="form.nextPlotId" placeholder="不变可保持当前" style="width: 100%" filterable>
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
            <el-form-item label="目标作物">
              <el-select v-model="form.nextCropId" placeholder="不变可保持当前" style="width: 100%" filterable>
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

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="目标面积(亩)">
              <el-input-number v-model="form.nextExpectedArea" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="目标产量(kg)">
              <el-input-number v-model="form.nextExpectedYield" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="目标季次">
              <el-input v-model="form.nextSeason" placeholder="如春季、夏季等" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="目标周期">
              <el-date-picker
                v-model="form.nextDateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始"
                end-placeholder="结束"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="变更原因" prop="changeReason">
          <el-input v-model="form.changeReason" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="备注说明">
          <el-input v-model="form.nextRemark" type="textarea" :rows="3" placeholder="可补充新的备注说明" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="submit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listPlanChange, addPlanChange, updatePlanChange, listPlan, getPlan } from '@/api/plant'
import { listCrop, listPlot } from '@/api/base'

const route = useRoute()

const loading = ref(false)
const total = ref(0)
const changeList = ref<any[]>([])
const planOptions = ref<any[]>([])
const plotOptions = ref<any[]>([])
const cropOptions = ref<any[]>([])
const selectedPlan = ref<any>(null)
const planNameMap = reactive<Record<number, string>>({})

const searchForm = reactive({ planId: '' as string, status: '' })

const queryParams = reactive({ pageNum: 1, pageSize: 10 })

const visible = ref(false)
const formRef = ref()
const form = reactive({
  planId: undefined as number | undefined,
  changeReason: '',
  nextPlanName: '',
  nextPlotId: undefined as number | undefined,
  nextCropId: undefined as number | undefined,
  nextExpectedArea: undefined as number | undefined,
  nextExpectedYield: undefined as number | undefined,
  nextSeason: '',
  nextDateRange: [] as string[],
  nextRemark: ''
})

const rules = {
  planId: [{ required: true, message: '请选择计划', trigger: 'change' }],
  changeReason: [{ required: true, message: '请填写变更原因', trigger: 'blur' }]
}

const statusLabel = (s: string) => {
  if (s === '1') return '已生效'
  if (s === '2') return '已驳回'
  return '待审核'
}

const statusTag = (s: string) => {
  if (s === '1') return 'success'
  if (s === '2') return 'danger'
  return 'warning'
}

const refreshPlanNames = (rows: any[]) => {
  rows.forEach((r) => {
    const id = Number(r.planId)
    if (planNameMap[id]) return
    const hit = planOptions.value.find((p: any) => p.planId === id)
    if (hit) planNameMap[id] = hit.planName
  })
}

const getChangeSummary = (changeContent: string) => {
  if (!changeContent) return '-'
  try {
    const parsed = JSON.parse(changeContent)
    return parsed.summary || changeContent
  } catch (_error) {
    return changeContent
  }
}

const loadPlans = () => {
  return Promise.all([
    listPlan({ status: '2', pageNum: 1, pageSize: 400 }),
    listPlan({ pageNum: 1, pageSize: 500 })
  ]).then(([activeRes, allRes]) => {
    planOptions.value = Array.isArray(activeRes.rows) ? activeRes.rows : []
    const allPlans = Array.isArray(allRes.rows) ? allRes.rows : []
    allPlans.forEach((plan: any) => {
      if (plan.planId != null) {
        planNameMap[Number(plan.planId)] = plan.planName || '-'
      }
    })
  })
}

const loadBaseOptions = () => {
  listPlot({ pageNum: 1, pageSize: 500 }).then((res: any) => {
    plotOptions.value = Array.isArray(res.rows) ? res.rows : []
  })
  listCrop({ cropType: '0', pageNum: 1, pageSize: 500 }).then((res: any) => {
    cropOptions.value = Array.isArray(res.rows) ? res.rows : []
  })
}

const getList = () => {
  loading.value = true
  const q: any = { ...queryParams }
  if (searchForm.planId) q.planId = searchForm.planId
  if (searchForm.status) q.status = searchForm.status
  listPlanChange(q)
    .then((res: any) => {
      const rows = Array.isArray(res.rows) ? res.rows : []
      changeList.value = rows
      total.value = Number(res.total || 0)
      refreshPlanNames(rows)
      loading.value = false
    })
    .catch(() => {
      loading.value = false
    })
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const resetSearch = () => {
  searchForm.planId = ''
  searchForm.status = ''
  handleSearch()
}

const resetForm = () => {
  form.planId = undefined
  form.changeReason = ''
  form.nextPlanName = ''
  form.nextPlotId = undefined
  form.nextCropId = undefined
  form.nextExpectedArea = undefined
  form.nextExpectedYield = undefined
  form.nextSeason = ''
  form.nextDateRange = []
  form.nextRemark = ''
  selectedPlan.value = null
  formRef.value?.clearValidate?.()
}

const openDialog = () => {
  resetForm()
  visible.value = true

  const planId = route.query.planId ? Number(route.query.planId) : undefined
  if (planId) {
    form.planId = planId
    handlePlanChange(planId)
  }
}

const handlePlanChange = async (planId: number) => {
  if (!planId) {
    selectedPlan.value = null
    return
  }
  const data: any = await getPlan(planId)
  selectedPlan.value = data
  form.nextPlanName = data.planName || ''
  form.nextPlotId = data.plotId
  form.nextCropId = data.cropId
  form.nextExpectedArea = data.expectedArea != null ? Number(data.expectedArea) : undefined
  form.nextExpectedYield = data.expectedYield != null ? Number(data.expectedYield) : undefined
  form.nextSeason = data.season || ''
  form.nextDateRange = data.startTime && data.endTime ? [formatDate(data.startTime), formatDate(data.endTime)] : []
  form.nextRemark = data.remark || ''
}

const formatDate = (value: any) => {
  if (!value) return ''
  const text = String(value)
  return text.length >= 10 ? text.slice(0, 10) : text
}

const buildChangePayload = () => {
  if (!selectedPlan.value) return null

  const fields: Record<string, any> = {}
  const summaryParts: string[] = []

  if ((form.nextPlanName || '') !== (selectedPlan.value.planName || '')) {
    fields.planName = form.nextPlanName
    summaryParts.push(`计划名称调整为 ${form.nextPlanName || '空'}`)
  }
  if (form.nextPlotId != null && Number(form.nextPlotId) !== Number(selectedPlan.value.plotId)) {
    fields.plotId = form.nextPlotId
    summaryParts.push('调整地块')
  }
  if (form.nextCropId != null && Number(form.nextCropId) !== Number(selectedPlan.value.cropId)) {
    fields.cropId = form.nextCropId
    summaryParts.push('调整作物')
  }
  if (Number(form.nextExpectedArea ?? 0) !== Number(selectedPlan.value.expectedArea ?? 0)) {
    fields.expectedArea = form.nextExpectedArea
    summaryParts.push(`预计面积调整为 ${form.nextExpectedArea ?? '-'} 亩`)
  }
  if (Number(form.nextExpectedYield ?? 0) !== Number(selectedPlan.value.expectedYield ?? 0)) {
    fields.expectedYield = form.nextExpectedYield
    summaryParts.push(`预计产量调整为 ${form.nextExpectedYield ?? '-'} kg`)
  }
  if ((form.nextSeason || '') !== (selectedPlan.value.season || '')) {
    fields.season = form.nextSeason
    summaryParts.push(`季次调整为 ${form.nextSeason || '空'}`)
  }

  const currentStart = formatDate(selectedPlan.value.startTime)
  const currentEnd = formatDate(selectedPlan.value.endTime)
  const nextStart = form.nextDateRange?.[0] || ''
  const nextEnd = form.nextDateRange?.[1] || ''
  if (nextStart !== currentStart || nextEnd !== currentEnd) {
    fields.startTime = nextStart
    fields.endTime = nextEnd
    summaryParts.push(`周期调整为 ${nextStart || '-'} 至 ${nextEnd || '-'}`)
  }

  if ((form.nextRemark || '') !== (selectedPlan.value.remark || '')) {
    fields.remark = form.nextRemark
    summaryParts.push('更新备注说明')
  }

  if (!Object.keys(fields).length) {
    return null
  }

  return {
    summary: summaryParts.join('；'),
    fields
  }
}

const submit = () => {
  formRef.value?.validate?.((ok: boolean) => {
    if (!ok) return
    const payload = buildChangePayload()
    if (!payload) {
      ElMessage.warning('请至少修改一项计划内容后再提交变更')
      return
    }
    addPlanChange({
      planId: form.planId,
      changeReason: form.changeReason,
      changeContent: JSON.stringify(payload)
    }).then(() => {
      ElMessage.success('变更已提交')
      visible.value = false
      getList()
    })
  })
}

const patch = (row: any, status: string) => {
  const tip = status === '1' ? '确认将该变更生效并回写主计划？' : '确认驳回该变更？'
  ElMessageBox.confirm(tip, '提示', { type: 'warning' }).then(() => {
    updatePlanChange({ changeId: row.changeId, status }).then(() => {
      ElMessage.success(status === '1' ? '已生效并回写主计划' : '已驳回')
      getList()
    })
  })
}

const handlePage = (p: number) => {
  queryParams.pageNum = p
  getList()
}

const handleSizeChange = (size: number) => {
  queryParams.pageSize = size
  queryParams.pageNum = 1
  getList()
}

onMounted(() => {
  loadBaseOptions()
  loadPlans().finally(() => getList())
})
</script>

<style lang="scss" scoped>
.change-alert {
  margin-bottom: 16px;
}
</style>
