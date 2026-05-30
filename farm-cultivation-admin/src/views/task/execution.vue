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
          <el-button v-if="isAdmin" type="primary" icon="Plus" @click="handleAdd">登记反馈</el-button>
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
            <el-button v-if="isAdmin" link type="primary" @click="handleEdit(scope.row)">修改</el-button>
            <el-button v-if="isAdmin" link type="success" @click="handleFinish(scope.row)">完结</el-button>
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
        <el-form-item label="投入品用量">
          <div v-for="(item, index) in usageRows" :key="index" style="display: flex; align-items: center; gap: 8px; margin-bottom: 8px;">
            <el-select v-model="item.catalogId" placeholder="选择投入品" style="width: 160px" @change="onUsageCatalogChange(index, $event)">
              <el-option v-for="c in catalogOptions" :key="c.catalogId" :label="c.catalogName" :value="c.catalogId" />
            </el-select>
            <el-input-number v-model="item.quantity" :min="0" :precision="2" placeholder="用量" style="width: 100px" />
            <el-input :model-value="item.unit" disabled style="width: 60px" />
            <el-button v-if="usageRows.length > 1" type="danger" :icon="Delete" circle size="small" @click="removeUsageRow(index)" />
          </div>
          <el-button type="primary" link icon="Plus" @click="addUsageRow">添加用量记录</el-button>
        </el-form-item>
        <el-form-item label="现场照片">
          <el-upload
            action="/api/file/file/upload"
            list-type="picture-card"
            :on-success="handlePhotoSuccess"
            :before-upload="beforePhotoUpload"
            :on-remove="handlePhotoRemove"
            :file-list="photoList"
            multiple
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="现场视频">
          <el-upload
            action="/api/file/file/upload"
            :on-success="handleVideoSuccess"
            :before-upload="beforeVideoUpload"
            :on-remove="handleVideoRemove"
            :file-list="videoList"
            multiple
          >
            <el-button type="primary">选择视频</el-button>
            <template #tip>
              <div class="el-upload__tip">支持 mp4/avi 格式，单个不超过 100MB</div>
            </template>
          </el-upload>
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
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Delete } from '@element-plus/icons-vue'
import { listExecution, getExecution, addExecution, updateExecution, delExecution, listTask } from '@/api/task'
import { uploadFile, bindBizFiles, listBizFiles } from '@/api/file'
import { listCatalog } from '@/api/input'
import { normalizePageRows } from '@/utils/tablePaging'
import { useUserStore } from '@/store/user'

const route = useRoute()
const userStore = useUserStore()

const isAdmin = computed(() => userStore.roles.includes('admin'))

const loading = ref(false)
const total = ref(0)
const list = ref<any[]>([])
const taskOptions = ref<any[]>([])
const catalogOptions = ref<any[]>([])
const catalogUnitMap = reactive<Record<number, string>>({})

const usageRows = ref<{ catalogId: number | undefined; quantity: number; unit: string }[]>([
  { catalogId: undefined, quantity: 0, unit: '' }
])

const photoList = ref<any[]>([])
const videoList = ref<any[]>([])
const uploadedPhotoIds = ref<number[]>([])
const uploadedVideoIds = ref<number[]>([])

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
  usageRows.value = [{ catalogId: undefined, quantity: 0, unit: '' }]
  photoList.value = []
  videoList.value = []
  uploadedPhotoIds.value = []
  uploadedVideoIds.value = []
}

const loadTasks = () => {
  return Promise.all([
    listTask({ pageNum: 1, pageSize: 500 }).then((res: any) => {
      taskOptions.value = Array.isArray(res) ? res : []
    }),
    listCatalog({ status: '0', pageNum: 1, pageSize: 200 }).then((res: any) => {
      const catalogs = Array.isArray(res) ? res : []
      catalogOptions.value = catalogs
      catalogs.forEach((item: any) => {
        if (item.catalogId != null) {
          catalogUnitMap[Number(item.catalogId)] = item.unit || ''
        }
      })
    })
  ])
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
    parseUsageDataToRows(form.usageData)
    loadFilesForRecord(row.executionId)
    dialogVisible.value = true
  }).catch(() => {
    Object.assign(form, row)
    parseUsageDataToRows(form.usageData)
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
    form.usageData = buildUsageDataJson()
    const payload = { ...form }
    const request = isEdit.value ? updateExecution(payload) : addExecution(payload)
    request.then((res: any) => {
      const executionId = res?.data?.executionId || res?.executionId || payload.executionId
      if (executionId) {
        bindFilesToExecution(executionId)
      }
      ElMessage.success(isEdit.value ? '已更新' : '已保存')
      dialogVisible.value = false
      getList()
    })
  })
}

const addUsageRow = () => {
  usageRows.value.push({ catalogId: undefined, quantity: 0, unit: '' })
}

const removeUsageRow = (index: number) => {
  if (usageRows.value.length > 1) {
    usageRows.value.splice(index, 1)
  }
}

const onUsageCatalogChange = (index: number, catalogId: number) => {
  usageRows.value[index].unit = catalogUnitMap[catalogId] || ''
}

const buildUsageDataJson = () => {
  const valid = usageRows.value.filter(r => r.catalogId != null && r.quantity > 0)
  if (valid.length === 0) return ''
  const obj: Record<string, string> = {}
  valid.forEach(r => {
    const name = catalogOptions.value.find(c => c.catalogId === r.catalogId)?.catalogName || `ID:${r.catalogId}`
    obj[name] = `${r.quantity}${r.unit || ''}`
  })
  return JSON.stringify(obj)
}

const beforePhotoUpload = (file: File) => {
  const isImage = file.type.startsWith('image/')
  const isLt10M = file.size / 1024 / 1024 < 10
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过 10MB')
    return false
  }
  return true
}

const handlePhotoSuccess = (response: any) => {
  const fileId = response?.data?.fileId || response?.fileId
  if (fileId) {
    uploadedPhotoIds.value.push(Number(fileId))
  }
}

const handlePhotoRemove = (file: any) => {
  const fileId = file?.response?.data?.fileId || file?.response?.fileId || file?.fileId
  if (fileId) {
    const idx = uploadedPhotoIds.value.indexOf(Number(fileId))
    if (idx >= 0) uploadedPhotoIds.value.splice(idx, 1)
  }
}

const beforeVideoUpload = (file: File) => {
  const isVideo = file.type.startsWith('video/')
  const isLt100M = file.size / 1024 / 1024 < 100
  if (!isVideo) {
    ElMessage.error('只能上传视频文件')
    return false
  }
  if (!isLt100M) {
    ElMessage.error('视频大小不能超过 100MB')
    return false
  }
  return true
}

const handleVideoSuccess = (response: any) => {
  const fileId = response?.data?.fileId || response?.fileId
  if (fileId) {
    uploadedVideoIds.value.push(Number(fileId))
  }
}

const handleVideoRemove = (file: any) => {
  const fileId = file?.response?.data?.fileId || file?.response?.fileId || file?.fileId
  if (fileId) {
    const idx = uploadedVideoIds.value.indexOf(Number(fileId))
    if (idx >= 0) uploadedVideoIds.value.splice(idx, 1)
  }
}

const parseUsageDataToRows = (jsonStr: string) => {
  if (!jsonStr) {
    usageRows.value = [{ catalogId: undefined, quantity: 0, unit: '' }]
    return
  }
  try {
    const obj = JSON.parse(jsonStr)
    const rows: { catalogId: number | undefined; quantity: number; unit: string }[] = []
    Object.entries(obj).forEach(([name, value]) => {
      const match = String(value).match(/^([\d.]+)(.*)$/)
      const quantity = match ? Number(match[1]) : 0
      const unit = match ? match[2] : ''
      const catalog = catalogOptions.value.find(c => c.catalogName === name)
      rows.push({ catalogId: catalog?.catalogId, quantity, unit: unit || (catalog ? catalogUnitMap[catalog.catalogId] || '' : '') })
    })
    usageRows.value = rows.length > 0 ? rows : [{ catalogId: undefined, quantity: 0, unit: '' }]
  } catch {
    usageRows.value = [{ catalogId: undefined, quantity: 0, unit: '' }]
  }
}

const loadFilesForRecord = (executionId: number) => {
  listBizFiles({ bizType: 'task_execution_attachment', bizId: executionId }).then((res: any) => {
    const files = Array.isArray(res) ? res : (Array.isArray(res?.data) ? res.data : [])
    photoList.value = files.filter((f: any) => f.fileName && f.fileName.match(/\.(jpg|jpeg|png|gif|bmp|webp)$/i))
      .map((f: any) => ({
        uid: f.fileId,
        fileId: f.fileId,
        name: f.fileName || f.originalName || '',
        url: f.url || f.filePath || ''
      }))
    videoList.value = files.filter((f: any) => f.fileName && f.fileName.match(/\.(mp4|avi|mov|wmv|flv|mkv)$/i))
      .map((f: any) => ({
        uid: f.fileId,
        fileId: f.fileId,
        name: f.fileName || f.originalName || '',
        url: f.url || f.filePath || ''
      }))
    uploadedPhotoIds.value = photoList.value.map(f => Number(f.fileId))
    uploadedVideoIds.value = videoList.value.map(f => Number(f.fileId))
  }).catch(() => {
    photoList.value = []
    videoList.value = []
    uploadedPhotoIds.value = []
    uploadedVideoIds.value = []
  })
}

const bindFilesToExecution = (executionId: number) => {
  const allFileIds = [...uploadedPhotoIds.value, ...uploadedVideoIds.value]
  if (allFileIds.length === 0) return
  bindBizFiles({
    bizType: 'task_execution_attachment',
    bizId: executionId,
    fileIds: allFileIds
  }).catch(() => {})
}

const handleCurrentChange = (p: number) => {
  queryParams.pageNum = p
  getList()
}

const handleSizeChange = () => {
  queryParams.pageNum = 1
  getList()
}

onMounted(async () => {
  if (route.query.taskId) {
    searchForm.taskId = String(route.query.taskId)
  }
  await loadTasks()
  await getList()
  if (route.query.autoAdd === '1') {
    handleAdd()
  }
})
</script>
