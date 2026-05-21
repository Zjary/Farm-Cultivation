<template>
  <div class="card-container">
    <el-card shadow="never" header="待审核计划">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="计划名称">
            <el-input v-model="searchForm.planName" placeholder="计划名称" clearable />
          </el-form-item>
          <el-form-item label="计划编号">
            <el-input v-model="searchForm.planNo" placeholder="计划编号" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
            <el-button icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table v-loading="pendingLoading" :data="pendingList" border style="width: 100%">
        <el-table-column prop="planNo" label="计划编号" width="150" align="center" show-overflow-tooltip />
        <el-table-column prop="planName" label="计划名称" min-width="180" align="center" show-overflow-tooltip />
        <el-table-column label="年度/季次" width="120" align="center">
          <template #default="scope">
            {{ scope.row.year ?? '-' }} / {{ scope.row.season || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="作物" min-width="140" align="center" show-overflow-tooltip>
          <template #default="scope">
            {{ cropLabel(scope.row) }}
          </template>
        </el-table-column>
        <el-table-column label="地块" min-width="140" align="center" show-overflow-tooltip>
          <template #default="scope">
            {{ plotLabel(scope.row) }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="180" align="center" />
        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="scope">
            <el-button link type="primary" @click="openAudit(scope.row)">审核</el-button>
            <el-button link type="warning" @click="openEdit(scope.row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          :total="pendingTotal"
          @size-change="handleSizeChange"
          @current-change="handlePage"
        />
      </div>
    </el-card>

    <el-card shadow="never" header="审核记录" class="history-card">
      <el-table v-loading="historyLoading" :data="auditList" border style="width: 100%">
        <el-table-column prop="auditId" label="审核ID" width="90" align="center" />
        <el-table-column prop="planId" label="计划ID" width="90" align="center" />
        <el-table-column label="计划名称" min-width="160" align="center" show-overflow-tooltip>
          <template #default="scope">
            {{ planNameMap[scope.row.planId] || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="auditUserName" label="审核人" width="120" align="center" />
        <el-table-column prop="auditStatus" label="结论" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.auditStatus === '1' ? 'success' : 'danger'">
              {{ scope.row.auditStatus === '1' ? '通过' : scope.row.auditStatus === '2' ? '驳回' : '—' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="auditOpinion" label="审核意见" min-width="180" show-overflow-tooltip />
        <el-table-column prop="auditTime" label="审核时间" width="180" align="center" />
      </el-table>
    </el-card>

    <el-dialog v-model="visible" title="审核计划" width="560px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="计划编号">
          <el-input :model-value="currentPlan?.planNo || ''" disabled />
        </el-form-item>
        <el-form-item label="计划名称">
          <el-input :model-value="currentPlan?.planName || ''" disabled />
        </el-form-item>
        <el-form-item label="审核人" prop="auditUserName">
          <el-input v-model="form.auditUserName" placeholder="姓名" />
        </el-form-item>
        <el-form-item label="结论" prop="auditStatus">
          <el-radio-group v-model="form.auditStatus">
            <el-radio value="1">通过</el-radio>
            <el-radio value="2">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核意见" prop="auditOpinion">
          <el-input v-model="form.auditOpinion" type="textarea" :rows="3" placeholder="请填写审核意见" />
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
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listPlanAudit, addPlanAudit, listPlan, delPlan } from '@/api/plant'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const pendingLoading = ref(false)
const historyLoading = ref(false)
const pendingTotal = ref(0)
const pendingList = ref<any[]>([])
const auditList = ref<any[]>([])
const currentPlan = ref<any>(null)
const planNameMap = reactive<Record<number, string>>({})

const searchForm = reactive({
  planName: '',
  planNo: ''
})

const queryParams = reactive({ pageNum: 1, pageSize: 10 })

const visible = ref(false)
const formRef = ref()
const form = reactive({
  planId: undefined as number | undefined,
  auditUserId: undefined as number | undefined,
  auditUserName: '',
  auditStatus: '1',
  auditOpinion: ''
})

const rules = {
  auditUserName: [{ required: true, message: '请填写审核人', trigger: 'blur' }],
  auditStatus: [{ required: true, message: '请选择结论', trigger: 'change' }],
  auditOpinion: [{ required: true, message: '请填写审核意见', trigger: 'blur' }]
}

const cropLabel = (row: any) => {
  if (row.crop && row.crop.cropName) {
    return row.crop.variety ? `${row.crop.cropName}（${row.crop.variety}）` : row.crop.cropName
  }
  return row.cropName || '-'
}

const plotLabel = (row: any) => {
  if (row.plot) {
    const plotNo = row.plot.plotNo || ''
    const location = row.plot.location || ''
    return `${plotNo} ${location}`.trim() || '-'
  }
  return row.plotName || '-'
}

const refreshPlanNames = (plans: any[]) => {
  plans.forEach((plan) => {
    if (plan.planId != null) {
      planNameMap[Number(plan.planId)] = plan.planName || '-'
    }
  })
}

const loadPendingPlans = () => {
  pendingLoading.value = true
  return listPlan({
    status: '1',
    planName: searchForm.planName || undefined,
    planNo: searchForm.planNo || undefined,
    pageNum: queryParams.pageNum,
    pageSize: queryParams.pageSize
  })
    .then((res: any) => {
      const rows = Array.isArray(res.rows) ? res.rows : []
      pendingList.value = rows
      pendingTotal.value = Number(res.total || 0)
      refreshPlanNames(rows)
    })
    .finally(() => {
      pendingLoading.value = false
    })
}

const loadAuditHistory = () => {
  historyLoading.value = true
  return listPlanAudit({ pageNum: 1, pageSize: 20 })
    .then((res: any) => {
      auditList.value = Array.isArray(res.rows) ? res.rows : []
    })
    .finally(() => {
      historyLoading.value = false
    })
}

const handleSearch = () => {
  queryParams.pageNum = 1
  loadPendingPlans()
}

const resetSearch = () => {
  searchForm.planName = ''
  searchForm.planNo = ''
  handleSearch()
}

const openAudit = (row: any) => {
  currentPlan.value = row
  form.planId = row.planId
  form.auditUserId = userStore.userId || undefined
  form.auditUserName = userStore.name || ''
  form.auditStatus = '1'
  form.auditOpinion = ''
  formRef.value?.clearValidate?.()
  visible.value = true
}

const openEdit = (row: any) => {
  router.push({
    path: '/process/plan',
    query: {
      editPlanId: String(row.planId)
    }
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定删除待审核计划「${row.planName}」吗？`, '提示', { type: 'warning' }).then(() => {
    delPlan(row.planId).then(() => {
      ElMessage.success('删除成功')
      loadPendingPlans()
      loadAuditHistory()
    })
  })
}

const submit = () => {
  formRef.value?.validate?.((ok: boolean) => {
    if (!ok) return
    addPlanAudit({ ...form }).then(() => {
      ElMessage.success('审核已完成')
      visible.value = false
      loadPendingPlans()
      loadAuditHistory()
    })
  })
}

const handlePage = (p: number) => {
  queryParams.pageNum = p
  loadPendingPlans()
}

const handleSizeChange = (size: number) => {
  queryParams.pageSize = size
  queryParams.pageNum = 1
  loadPendingPlans()
}

onMounted(() => {
  loadPendingPlans()
  loadAuditHistory()
})
</script>

<style lang="scss" scoped>
.history-card {
  margin-top: 16px;
}
</style>
