<template>
  <div class="card-container">
    <el-card shadow="never" header="任务执行反馈">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="任务ID">
            <el-input v-model="searchForm.taskId" placeholder="筛选任务" clearable style="width: 140px" />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 120px">
              <el-option label="执行中" value="0" />
              <el-option label="已完成" value="1" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
            <el-button icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="table-actions">
          <el-button type="primary" icon="Plus" @click="handleAdd">登记反馈</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="list" border style="width: 100%">
        <el-table-column prop="executionId" label="反馈ID" width="90" align="center" />
        <el-table-column prop="taskId" label="任务ID" width="90" align="center" />
        <el-table-column prop="signinTime" label="签到" width="170" align="center" />
        <el-table-column prop="startTime" label="开始" width="170" align="center" />
        <el-table-column prop="endTime" label="结束" width="170" align="center" />
        <el-table-column prop="weather" label="天气" width="100" align="center" />
        <el-table-column prop="content" label="执行内容" min-width="160" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === '1' ? 'success' : 'primary'">
              {{ scope.row.status === '1' ? '已完成' : '执行中' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="scope">
            <el-button link type="primary" @click="handleEdit(scope.row)">修改</el-button>
            <el-button link type="success" @click="handleFinish(scope.row)">完结</el-button>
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
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="620px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="任务" prop="taskId">
          <el-select v-model="form.taskId" placeholder="选择任务" style="width: 100%" filterable :disabled="isEdit">
            <el-option v-for="t in taskOptions" :key="t.taskId" :label="`${t.taskNo} ${t.taskName}`" :value="t.taskId" />
          </el-select>
        </el-form-item>
        <el-row>
          <el-col :span="12">
            <el-form-item label="签到时间" prop="signinTime">
              <el-date-picker v-model="form.signinTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-form-item label="天气" prop="weather">
          <el-input v-model="form.weather" placeholder="如：晴 18℃" />
        </el-form-item>
        <el-form-item label="执行内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="4" placeholder="现场作业描述" />
        </el-form-item>
        <el-form-item label="用量(JSON)" prop="usageData">
          <el-input v-model="form.usageData" type="textarea" :rows="2" placeholder='可选，如 {"化肥":"10kg"}' />
        </el-form-item>
        <el-form-item label="照片URLs" prop="photos">
          <el-input v-model="form.photos" type="textarea" :rows="2" placeholder="多个地址可用 JSON 数组或逗号分隔" />
        </el-form-item>
        <el-form-item label="视频URLs" prop="videos">
          <el-input v-model="form.videos" type="textarea" :rows="2" placeholder="多个地址可用 JSON 数组或逗号分隔" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio value="0">执行中</el-radio>
            <el-radio value="1">已完成</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="finishVisible" title="完结反馈" width="480px" append-to-body>
      <el-form label-width="100px">
        <el-form-item label="结束时间">
          <el-date-picker v-model="finishForm.endTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-form-item label="补充内容">
          <el-input v-model="finishForm.content" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="finishVisible = false">取消</el-button>
        <el-button type="primary" @click="submitFinish">确认完结</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listExecution, getExecution, addExecution, updateExecution, delExecution, listTask } from '@/api/task'
import { normalizePageRows } from '@/utils/tablePaging'

const route = useRoute()

const loading = ref(false)
const total = ref(0)
const list = ref<any[]>([])
const taskOptions = ref<any[]>([])

const searchForm = reactive({
  taskId: '' as string,
  status: ''
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const dialogVisible = ref(false)
const dialogTitle = ref('登记执行反馈')
const isEdit = ref(false)
const formRef = ref()

const form = reactive({
  executionId: undefined as number | undefined,
  taskId: undefined as number | undefined,
  signinTime: '',
  startTime: '',
  endTime: '',
  weather: '',
  content: '',
  usageData: '',
  photos: '',
  videos: '',
  status: '0'
})

const rules = {
  taskId: [{ required: true, message: '请选择任务', trigger: 'change' }],
  content: [{ required: true, message: '请填写执行内容', trigger: 'blur' }]
}

const finishVisible = ref(false)
const finishForm = reactive({
  executionId: undefined as number | undefined,
  endTime: '',
  content: ''
})

const resetForm = () => {
  Object.assign(form, {
    executionId: undefined,
    taskId: route.query.taskId ? Number(route.query.taskId) : undefined,
    signinTime: '',
    startTime: '',
    endTime: '',
    weather: '',
    content: '',
    usageData: '',
    photos: '',
    videos: '',
    status: '0'
  })
}

const loadTasks = () => {
  listTask({ pageNum: 1, pageSize: 500 }).then((res: any) => {
    taskOptions.value = Array.isArray(res) ? res : []
  })
}

const getList = () => {
  loading.value = true
  const q: any = { ...searchForm, ...queryParams }
  listExecution(q).then((res: any) => {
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
  searchForm.status = ''
  handleSearch()
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '登记执行反馈'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  dialogTitle.value = '修改执行反馈'
  resetForm()
  getExecution(row.executionId).then((res: any) => {
    Object.assign(form, res || row)
    dialogVisible.value = true
  }).catch(() => {
    Object.assign(form, row)
    dialogVisible.value = true
  })
}

const handleFinish = (row: any) => {
  finishForm.executionId = row.executionId
  finishForm.endTime = row.endTime || ''
  finishForm.content = row.content || ''
  finishVisible.value = true
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定删除执行反馈「${row.executionId}」吗？`, '提示', {
    type: 'warning'
  }).then(() => {
    delExecution(row.executionId).then(() => {
      ElMessage.success('删除成功')
      getList()
    })
  })
}

const submitFinish = () => {
  if (!finishForm.endTime) {
    ElMessage.warning('请填写结束时间')
    return
  }
  updateExecution({
    executionId: finishForm.executionId,
    endTime: finishForm.endTime,
    content: finishForm.content,
    status: '1'
  }).then(() => {
    ElMessage.success('已标记完成')
    finishVisible.value = false
    getList()
  })
}

const submitForm = () => {
  formRef.value.validate((ok: boolean) => {
    if (!ok) return
    const payload = { ...form }
    const request = isEdit.value ? updateExecution(payload) : addExecution(payload)
    request.then(() => {
      ElMessage.success(isEdit.value ? '已更新' : '已保存')
      dialogVisible.value = false
      getList()
    })
  })
}

const handleCurrentChange = (p: number) => {
  queryParams.pageNum = p
  getList()
}

const handleSizeChange = () => {
  queryParams.pageNum = 1
  getList()
}

onMounted(() => {
  if (route.query.taskId) {
    searchForm.taskId = String(route.query.taskId)
  }
  loadTasks()
  getList()
})
</script>
