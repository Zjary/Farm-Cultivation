<template>
  <div class="card-container">
    <el-card shadow="never" header="任务验收">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="任务ID">
            <el-input v-model="searchForm.taskId" placeholder="筛选" clearable style="width: 120px" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
            <el-button icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="table-actions">
          <el-button v-if="isAdmin" type="primary" icon="Plus" @click="openDialog">提交验收</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="list" border style="width: 100%">
        <el-table-column prop="inspectionId" label="验收ID" width="90" align="center" />
        <el-table-column prop="taskName" label="关联任务" min-width="140" align="center" show-overflow-tooltip />
        <el-table-column prop="inspectorName" label="验收人" width="120" align="center" />
        <el-table-column prop="score" label="评分" width="80" align="center" />
        <el-table-column prop="inspectionOpinion" label="意见" min-width="180" show-overflow-tooltip />
        <el-table-column prop="status" label="结果" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === '0' ? 'success' : scope.row.status === '1' ? 'danger' : 'warning'">
              {{ statusLabel(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="inspectionTime" label="验收时间" width="180" align="center" />
        <el-table-column label="操作" width="240" fixed="right" align="center">
          <template #default="scope">
            <el-button v-if="isAdmin && scope.row.status === '2'" link type="success" @click="review(scope.row, '0')">通过</el-button>
            <el-button v-if="isAdmin && scope.row.status === '2'" link type="danger" @click="review(scope.row, '1')">驳回</el-button>
            <el-button v-if="isAdmin" link type="primary" @click="handleEdit(scope.row)">修改</el-button>
            <el-button v-if="isAdmin" link type="danger" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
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

    <el-dialog v-model="visible" :title="dialogTitle" width="560px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="任务" prop="taskId">
          <el-select v-model="form.taskId" placeholder="选择待验收任务" style="width: 100%" filterable>
            <el-option v-for="t in taskOptions" :key="t.taskId" :label="`${t.taskNo} ${t.taskName}`" :value="t.taskId" />
          </el-select>
        </el-form-item>
        <el-form-item label="验收人" prop="inspectorName">
          <el-input v-model="form.inspectorName" placeholder="姓名" />
        </el-form-item>
        <el-form-item label="评分" prop="score">
          <el-input-number v-model="form.score" :min="0" :max="100" style="width: 100%" />
        </el-form-item>
        <el-form-item label="验收意见" prop="inspectionOpinion">
          <el-input v-model="form.inspectionOpinion" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="结果" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio value="2">待审核</el-radio>
            <el-radio value="0">通过</el-radio>
            <el-radio value="1">不通过</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="验收时间" prop="inspectionTime">
          <el-date-picker v-model="form.inspectionTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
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
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listInspection, getInspection, addInspection, updateInspection, delInspection, listTask } from '@/api/task'
import { normalizePageRows } from '@/utils/tablePaging'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const isAdmin = computed(() => userStore.roles.includes('admin'))

const statusLabel = (s: string) => {
  if (s === '0') return '通过'
  if (s === '1') return '不通过'
  if (s === '2') return '待审核'
  return s || '-'
}

const loading = ref(false)
const total = ref(0)
const list = ref<any[]>([])
const taskOptions = ref<any[]>([])

const searchForm = reactive({ taskId: '' as string })

const queryParams = reactive({ pageNum: 1, pageSize: 10 })

const visible = ref(false)
const dialogTitle = ref('提交验收')
const isEdit = ref(false)
const formRef = ref()
const form = reactive({
  inspectionId: undefined as number | undefined,
  taskId: undefined as number | undefined,
  inspectorId: undefined as number | undefined,
  inspectorName: '',
  score: 80,
  inspectionOpinion: '',
  status: '2',
  inspectionTime: ''
})

const rules = {
  taskId: [{ required: true, message: '请选择任务', trigger: 'change' }],
  inspectorName: [{ required: true, message: '请填写验收人', trigger: 'blur' }],
  score: [{ required: true, message: '请评分', trigger: 'blur' }]
}

const resetForm = () => {
  form.inspectionId = undefined
  form.taskId = undefined
  form.inspectorId = userStore.userId || undefined
  form.inspectorName = userStore.name || ''
  form.score = 80
  form.inspectionOpinion = ''
  form.status = '2'
  form.inspectionTime = ''
}

const loadTasks = () => {
  listTask({ status: '4', pageNum: 1, pageSize: 300 }).then((res: any) => {
    const arr = Array.isArray(res) ? res : []
    if (arr.length) {
      taskOptions.value = arr
    } else {
      listTask({ pageNum: 1, pageSize: 300 }).then((r2: any) => {
        taskOptions.value = Array.isArray(r2) ? r2 : []
      })
    }
  })
}

const getList = () => {
  loading.value = true
  const q: any = { ...searchForm, ...queryParams }
  listInspection(q).then((res: any) => {
    const { rows, total: t } = normalizePageRows(res, queryParams)
    list.value = rows
    total.value = t
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const resetSearch = () => {
  searchForm.taskId = ''
  handleSearch()
}

const openDialog = () => {
  isEdit.value = false
  dialogTitle.value = '提交验收'
  resetForm()
  visible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  dialogTitle.value = '修改验收记录'
  resetForm()
  getInspection(row.inspectionId).then((res: any) => {
    Object.assign(form, res || row)
    visible.value = true
  }).catch(() => {
    Object.assign(form, row)
    visible.value = true
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定删除验收记录「${row.inspectionId}」吗？`, '提示', {
    type: 'warning'
  }).then(() => {
    delInspection(row.inspectionId).then(() => {
      ElMessage.success('删除成功')
      getList()
      loadTasks()
    })
  })
}

const submit = () => {
  formRef.value.validate((ok: boolean) => {
    if (!ok) return
    const payload = { ...form }
    const request = isEdit.value ? updateInspection(payload) : addInspection(payload)
    request.then(() => {
      ElMessage.success(isEdit.value ? '验收已更新' : '验收已提交')
      visible.value = false
      getList()
      loadTasks()
    })
  })
}

const review = (row: any, status: string) => {
  const label = status === '0' ? '通过' : '驳回'
  ElMessageBox.confirm(`确认${label}该验收？`, '审核', {
    type: 'warning'
  }).then(() => {
    updateInspection({ inspectionId: row.inspectionId, status }).then(() => {
      ElMessage.success(`已${label}`)
      getList()
      loadTasks()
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
  loadTasks()
  getList()
})
</script>
