<template>
  <div class="card-container">
    <el-card shadow="never">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="任务编号">
            <el-input v-model="searchForm.taskNo" placeholder="任务编号" clearable />
          </el-form-item>
          <el-form-item label="任务名称">
            <el-input v-model="searchForm.taskName" placeholder="任务名称" clearable />
          </el-form-item>
          <el-form-item label="类型">
            <el-select v-model="searchForm.taskType" placeholder="全部" clearable style="width: 140px">
              <el-option v-for="t in taskTypes" :key="t" :label="t" :value="t" />
            </el-select>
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
          <el-button v-if="isAdmin" type="primary" icon="Plus" @click="handleAdd">发布任务</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="taskList" border style="width: 100%">
        <el-table-column prop="taskNo" label="任务编号" width="170" align="center" />
        <el-table-column prop="taskName" label="任务名称" min-width="140" align="center" />
        <el-table-column prop="taskType" label="类型" width="100" align="center" />
        <el-table-column prop="planName" label="种植计划" width="120" align="center" show-overflow-tooltip />
        <el-table-column prop="plotName" label="地块" width="110" align="center" show-overflow-tooltip />
        <el-table-column prop="executorName" label="执行人" width="100" align="center" />
        <el-table-column prop="deadline" label="截止时间" width="170" align="center" />
        <el-table-column prop="status" label="状态" width="110" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusLabel(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="320" fixed="right" align="center">
          <template #default="scope">
            <el-button v-if="canEdit(scope.row)" link type="primary" icon="Edit" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button v-if="canEdit(scope.row) && scope.row.status === '0'" link type="success" @click="patchStatus(scope.row, '1')">领取</el-button>
            <el-button v-if="canEdit(scope.row) && scope.row.status === '1'" link type="warning" @click="submitForInspection(scope.row)">提交验收</el-button>
            <el-button link type="info" @click="goExecution(scope.row)">反馈</el-button>
            <el-button link type="success" @click="goAttachments(scope.row)">附件</el-button>
            <el-button v-if="canEdit(scope.row)" link type="danger" @click="handleDelete(scope.row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="640px" append-to-body>
      <el-form ref="taskFormRef" :model="taskForm" :rules="taskRules" label-width="100px">
        <el-form-item label="任务名称" prop="taskName">
          <el-input v-model="taskForm.taskName" placeholder="任务名称" />
        </el-form-item>
        <el-row>
          <el-col :span="12">
            <el-form-item label="任务类型" prop="taskType">
              <el-select v-model="taskForm.taskType" placeholder="选择类型" style="width: 100%">
                <el-option v-for="t in taskTypes" :key="t" :label="t" :value="t" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="截止时间" prop="deadline">
              <el-date-picker
                v-model="taskForm.deadline"
                type="datetime"
                placeholder="截止时间"
                style="width: 100%"
                value-format="YYYY-MM-DD HH:mm:ss"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="12">
            <el-form-item label="关联计划" prop="planId">
              <el-select v-model="taskForm.planId" placeholder="选择计划" style="width: 100%" filterable @change="onPlanChange">
                <el-option v-for="item in planOptions" :key="item.planId" :label="item.planName || item.planNo" :value="item.planId" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="关联地块" prop="plotId">
              <el-select v-model="taskForm.plotId" placeholder="选择地块" style="width: 100%" filterable>
                <el-option v-for="item in plotOptions" :key="item.plotId" :label="item.location || item.plotNo" :value="item.plotId" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="执行人" prop="executorId">
          <el-select v-model="taskForm.executorId" placeholder="选择执行人" style="width: 100%" filterable @change="onExecutorChange">
            <el-option v-for="item in userOptions" :key="item.userId" :label="item.nickname || item.username" :value="item.userId" />
          </el-select>
        </el-form-item>
        <el-form-item label="质量标准" prop="qualityStandard">
          <el-input v-model="taskForm.qualityStandard" type="textarea" :rows="3" placeholder="作业规范、验收要点等" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="taskForm.remark" type="textarea" placeholder="补充说明" />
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
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listTask, getTask, addTask, updateTask, delTask, addInspection } from '@/api/task'
import { listPlot } from '@/api/base'
import { listUser } from '@/api/user'
import { listPlan } from '@/api/plant'
import { normalizePageRows } from '@/utils/tablePaging'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

const isAdmin = computed(() => userStore.roles.includes('admin'))

const canEdit = (row: any) => {
  return isAdmin.value || userStore.userId === Number(row.executorId)
}

const taskTypes = ['播种', '施肥', '灌溉', '除草', '喷药', '采收']

const statusOptions: Record<string, string> = {
  '0': '待领取',
  '1': '执行中',
  '2': '已完成',
  '3': '已逾期',
  '4': '待验收',
  '5': '验收不通过'
}

const loading = ref(false)
const total = ref(0)
const taskList = ref<any[]>([])
const plotOptions = ref<any[]>([])
const userOptions = ref<any[]>([])
const planOptions = ref<any[]>([])
const plotNameMap = reactive<Record<number, string>>({})
const planNameMap = reactive<Record<number, string>>({})

const searchForm = reactive({
  taskNo: '',
  taskName: '',
  taskType: '',
  status: ''
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const taskFormRef = ref()

const taskForm = reactive({
  taskId: undefined as number | undefined,
  taskNo: '',
  taskName: '',
  taskType: '',
  planId: undefined as number | undefined,
  plotId: undefined as number | undefined,
  executorId: undefined as number | undefined,
  executorName: '',
  deadline: '',
  qualityStandard: '',
  remark: '',
  status: '0'
})

const taskRules = {
  taskName: [{ required: true, message: '请输入任务名称', trigger: 'blur' }],
  taskType: [{ required: true, message: '请选择任务类型', trigger: 'change' }],
  planId: [{ required: true, message: '请选择种植计划', trigger: 'change' }],
  plotId: [{ required: true, message: '请选择地块', trigger: 'change' }],
  executorId: [{ required: true, message: '请选择执行人', trigger: 'change' }],
  deadline: [{ required: true, message: '请选择截止时间', trigger: 'change' }]
}

const getStatusLabel = (status: string) => statusOptions[status] || '未知'

const getStatusType = (status: string) => {
  const map: Record<string, string> = {
    '0': 'info',
    '1': 'primary',
    '2': 'success',
    '3': 'danger',
    '4': 'warning',
    '5': 'danger'
  }
  return map[status] || 'info'
}

const getList = () => {
  loading.value = true
  listTask({ ...searchForm, ...queryParams }).then((res: any) => {
    const { rows, total: t } = normalizePageRows(res, queryParams)
    taskList.value = rows.map((item: any) => ({
      ...item,
      planName: item.planName || planNameMap[Number(item.planId)] || '',
      plotName: item.plotName || plotNameMap[Number(item.plotId)] || ''
    }))
    total.value = t
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

const getOptions = () => {
  listPlot({ pageNum: 1, pageSize: 200 }).then((res: any) => {
    plotOptions.value = Array.isArray(res.rows) ? res.rows : []
    plotOptions.value.forEach((item: any) => {
      if (item.plotId != null) {
        plotNameMap[Number(item.plotId)] = item.location || item.plotNo || ''
      }
    })
    if (taskList.value.length) {
      taskList.value = taskList.value.map((item: any) => ({
        ...item,
        plotName: item.plotName || plotNameMap[Number(item.plotId)] || ''
      }))
    }
  })
  listUser({ pageNum: 1, pageSize: 200 }).then((res: any) => {
    userOptions.value = Array.isArray(res) ? res : []
  })
  listPlan({ pageNum: 1, pageSize: 200 }).then((res: any) => {
    planOptions.value = Array.isArray(res.rows) ? res.rows : []
    planOptions.value.forEach((item: any) => {
      if (item.planId != null) {
        planNameMap[Number(item.planId)] = item.planName || item.planNo || ''
      }
    })
    if (taskList.value.length) {
      taskList.value = taskList.value.map((item: any) => ({
        ...item,
        planName: item.planName || planNameMap[Number(item.planId)] || ''
      }))
    }
  })
}

const onPlanChange = (planId: number) => {
  if (!planId) {
    return
  }
  const plan = planOptions.value.find((p: any) => p.planId === planId)
  if (plan && plan.plotId != null) {
    taskForm.plotId = plan.plotId
  }
}

const onExecutorChange = (userId: number) => {
  const u = userOptions.value.find((x: any) => x.userId === userId)
  taskForm.executorName = u ? (u.nickname || u.username || '') : ''
}

const patchStatus = (row: any, status: string) => {
  const labels: Record<string, string> = { '1': '领取任务并开始执行' }
  ElMessageBox.confirm(labels[status] || '确认操作？', '提示', {
    type: 'warning'
  }).then(() => {
    updateTask({ taskId: row.taskId, status }).then(() => {
      ElMessage.success('状态已更新')
      getList()
    })
  })
}

const submitForInspection = (row: any) => {
  ElMessageBox.confirm('确认提交验收？将创建待审核的验收记录。', '提示', {
    type: 'warning'
  }).then(() => {
    addInspection({
      taskId: row.taskId,
      inspectorId: userStore.userId || undefined,
      inspectorName: userStore.name || '',
      status: '2' // 待审核
    }).then(() => {
      updateTask({ taskId: row.taskId, status: '4' }).then(() => {
        ElMessage.success('已提交验收，等待审核')
        getList()
      })
    })
  })
}

const goExecution = (row: any) => {
  router.push({ path: '/process/task-execution', query: { taskId: String(row.taskId), autoAdd: '1' } })
}

const goAttachments = (row: any) => {
  router.push({
    path: '/process/attachments',
    query: { bizType: 'task_info', bizId: String(row.taskId) }
  })
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const resetSearch = () => {
  searchForm.taskNo = ''
  searchForm.taskName = ''
  searchForm.taskType = ''
  searchForm.status = ''
  handleSearch()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '发布任务'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  dialogTitle.value = '修改任务'
  resetForm()
  getTask(row.taskId).then((res: any) => {
    const data = res && typeof res === 'object' ? res : row
    Object.assign(taskForm, data)
    onExecutorChange(taskForm.executorId as number)
    dialogVisible.value = true
  }).catch(() => {
    Object.assign(taskForm, row)
    dialogVisible.value = true
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定删除任务「${row.taskName}」吗？`, '警告', { type: 'warning' }).then(() => {
    delTask(row.taskId).then(() => {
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

const resetForm = () => {
  Object.assign(taskForm, {
    taskId: undefined,
    taskNo: '',
    taskName: '',
    taskType: '',
    planId: undefined,
    plotId: undefined,
    executorId: undefined,
    executorName: '',
    deadline: '',
    qualityStandard: '',
    remark: '',
    status: '0'
  })
  if (taskFormRef.value) taskFormRef.value.clearValidate()
}

const submitForm = () => {
  taskFormRef.value.validate((valid: boolean) => {
    if (!valid) return
    const data: any = { ...taskForm }
    if (isEdit.value) {
      updateTask(data).then(() => {
        ElMessage.success('修改成功')
        dialogVisible.value = false
        getList()
      })
    } else {
      delete data.taskId
      addTask(data).then(() => {
        ElMessage.success('发布成功')
        dialogVisible.value = false
        getList()
      })
    }
  })
}

onMounted(() => {
  getOptions()
  getList()
})
</script>
