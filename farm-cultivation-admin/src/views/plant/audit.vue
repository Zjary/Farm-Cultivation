<template>
  <div class="card-container">
    <el-card shadow="never" header="计划审核">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="计划ID">
            <el-input v-model="searchForm.planId" placeholder="筛选" clearable style="width: 120px" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
            <el-button icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="table-actions">
          <el-button type="primary" icon="Plus" @click="openDialog">登记审核</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="auditList" border style="width: 100%">
        <el-table-column prop="auditId" label="审核ID" width="90" align="center" />
        <el-table-column prop="planId" label="计划ID" width="90" align="center" />
        <el-table-column label="计划名称" min-width="140" align="center" show-overflow-tooltip>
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

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handlePage"
        />
      </div>
    </el-card>

    <el-dialog v-model="visible" title="登记审核" width="560px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="计划" prop="planId">
          <el-select v-model="form.planId" placeholder="选择待审核计划" style="width: 100%" filterable>
            <el-option v-for="p in planOptions" :key="p.planId" :label="`${p.planNo || ''} ${p.planName}`" :value="p.planId" />
          </el-select>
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
          <el-input v-model="form.auditOpinion" type="textarea" :rows="3" placeholder="选填" />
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
import { ElMessage } from 'element-plus'
import { listPlanAudit, addPlanAudit, listPlan } from '@/api/plant'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const loading = ref(false)
const total = ref(0)
const auditList = ref<any[]>([])
const planOptions = ref<any[]>([])
const planNameMap = reactive<Record<number, string>>({})

const searchForm = reactive({ planId: '' as string })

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
  planId: [{ required: true, message: '请选择计划', trigger: 'change' }],
  auditUserName: [{ required: true, message: '请填写审核人', trigger: 'blur' }],
  auditStatus: [{ required: true, message: '请选择结论', trigger: 'change' }]
}

const refreshPlanNames = (rows: any[]) => {
  const ids = new Set<number>()
  rows.forEach((r) => {
    if (r.planId != null) ids.add(Number(r.planId))
  })
  ids.forEach((id) => {
    if (planNameMap[id]) return
    const hit = planOptions.value.find((p: any) => p.planId === id)
    if (hit) planNameMap[id] = hit.planName
  })
}

const loadPlansForAudit = () => {
  return listPlan({ status: '1', pageNum: 1, pageSize: 300 }).then((res: any) => {
    const rows = Array.isArray(res.rows) ? res.rows : []
    if (rows.length) {
      planOptions.value = rows
      return
    }
    return listPlan({ pageNum: 1, pageSize: 300 }).then((fallback: any) => {
      planOptions.value = Array.isArray(fallback.rows) ? fallback.rows : []
    })
  })
}

const getList = () => {
  loading.value = true
  const q: any = { ...searchForm, ...queryParams }
  listPlanAudit(q)
    .then((res: any) => {
      const rows = Array.isArray(res.rows) ? res.rows : []
      auditList.value = rows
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
  handleSearch()
}

const openDialog = () => {
  form.planId = undefined
  form.auditUserId = userStore.userId || undefined
  form.auditUserName = userStore.name || ''
  form.auditStatus = '1'
  form.auditOpinion = ''
  visible.value = true
}

const submit = () => {
  formRef.value?.validate?.((ok: boolean) => {
    if (!ok) return
    addPlanAudit({ ...form }).then(() => {
      ElMessage.success('审核已登记')
      visible.value = false
      getList()
      loadPlansForAudit()
    })
  })
}

const handlePage = (p: number) => {
  queryParams.pageNum = p
  getList()
}

const handleSizeChange = () => {
  queryParams.pageNum = 1
  getList()
}

onMounted(() => {
  loadPlansForAudit().finally(() => getList())
})
</script>
