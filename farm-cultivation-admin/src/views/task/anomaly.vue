<template>
  <div class="card-container">
    <el-card shadow="never" header="异常上报">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="类型">
            <el-input v-model="searchForm.type" placeholder="异常类型" clearable />
          </el-form-item>
          <el-form-item label="处理状态">
            <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 120px">
              <el-option label="待处理" value="0" />
              <el-option label="处理中" value="1" />
              <el-option label="已处理" value="2" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
            <el-button icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="table-actions">
          <el-button type="primary" icon="Plus" @click="openAdd">上报异常</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="list" border style="width: 100%">
        <el-table-column prop="anomalyId" label="ID" width="70" align="center" />
        <el-table-column prop="type" label="类型" width="120" align="center" />
        <el-table-column prop="plotName" label="地块" width="120" align="center" />
        <el-table-column label="关联任务" width="120" align="center">
          <template #default="scope">
            {{ taskNameMap[Number(scope.row.taskId)] || scope.row.taskId || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="reporterName" label="上报人" width="100" align="center" />
        <el-table-column prop="content" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag>{{ statusLabel(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" width="170" align="center" />
        <el-table-column label="操作" width="280" fixed="right" align="center">
          <template #default="scope">
            <el-button v-if="canEdit(scope.row)" link type="primary" @click="handleEdit(scope.row)">修改</el-button>
            <el-button v-if="canEdit(scope.row) && scope.row.status !== '2'" link type="primary" @click="patchStatus(scope.row, '1')">处理中</el-button>
            <el-button v-if="canEdit(scope.row) && scope.row.status !== '2'" link type="success" @click="patchStatus(scope.row, '2')">已处理</el-button>
            <el-button v-if="canEdit(scope.row)" link type="danger" @click="handleDelete(scope.row)">删除</el-button>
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

    <el-dialog v-model="visible" :title="dialogTitle" width="600px" append-to-body>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="异常类型" prop="type">
          <el-select v-model="form.type" placeholder="选择类型" style="width: 100%">
            <el-option label="病虫害" value="病虫害" />
            <el-option label="灾害" value="灾害" />
            <el-option label="设备故障" value="设备故障" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="地块" prop="plotId">
          <el-select v-model="form.plotId" placeholder="选择地块" style="width: 100%" filterable>
            <el-option v-for="p in plotOptions" :key="p.plotId" :label="p.location || p.plotNo" :value="p.plotId" />
          </el-select>
        </el-form-item>
        <el-form-item label="关联任务">
          <el-select v-model="form.taskId" clearable placeholder="可选" style="width: 100%" filterable>
            <el-option v-for="t in taskOptions" :key="t.taskId" :label="t.taskName" :value="t.taskId" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="4" placeholder="异常详情" />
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
        <el-form-item label="处理状态">
          <el-radio-group v-model="form.status">
            <el-radio value="0">待处理</el-radio>
            <el-radio value="1">处理中</el-radio>
            <el-radio value="2">已处理</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { listAnomaly, getAnomaly, addAnomaly, updateAnomaly, delAnomaly, listTask } from '@/api/task'
import { listPlot } from '@/api/base'
import { uploadFile, bindBizFiles, listBizFiles } from '@/api/file'
import { useUserStore } from '@/store/user'
import { normalizePageRows } from '@/utils/tablePaging'

const userStore = useUserStore()

const isAdmin = computed(() => userStore.roles.includes('admin'))

const canEdit = (row: any) => {
  return isAdmin.value || userStore.userId === Number(row.reporterId)
}

const loading = ref(false)
const total = ref(0)
const list = ref<any[]>([])
const plotOptions = ref<any[]>([])
const taskOptions = ref<any[]>([])
const plotNameMap = reactive<Record<number, string>>({})
const taskNameMap = reactive<Record<number, string>>({})
const photoList = ref<any[]>([])
const uploadedPhotoIds = ref<number[]>([])

const searchForm = reactive({ type: '', status: '' })
const queryParams = reactive({ pageNum: 1, pageSize: 10 })

const visible = ref(false)
const dialogTitle = ref('异常上报')
const isEdit = ref(false)
const formRef = ref()
const form = reactive({
  anomalyId: undefined as number | undefined,
  taskId: undefined as number | undefined,
  type: '',
  plotId: undefined as number | undefined,
  reporterId: undefined as number | undefined,
  reporterName: '',
  content: '',
  photos: '',
  status: '0'
})

const rules = {
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  plotId: [{ required: true, message: '请选择地块', trigger: 'change' }],
  content: [{ required: true, message: '请填写描述', trigger: 'blur' }]
}

const statusLabel = (s: string) => {
  const m: Record<string, string> = { '0': '待处理', '1': '处理中', '2': '已处理' }
  return m[s] || s
}

const resetForm = () => {
  const uid = userStore.userId || Number(localStorage.getItem('userId')) || undefined
  Object.assign(form, {
    anomalyId: undefined,
    taskId: undefined,
    type: '',
    plotId: undefined,
    reporterId: uid,
    reporterName: userStore.name || '',
    content: '',
    photos: '',
    status: '0'
  })
}

const getList = () => {
  loading.value = true
  listAnomaly({ ...searchForm, ...queryParams }).then((res: any) => {
    const { rows, total: t } = normalizePageRows(res, queryParams)
    list.value = rows.map((item: any) => ({
      ...item,
      plotName: item.plotName || plotNameMap[Number(item.plotId)] || ''
    }))
    total.value = t
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

const loadOptions = () => {
  listPlot({ pageNum: 1, pageSize: 200 }).then((res: any) => {
    plotOptions.value = Array.isArray(res.rows) ? res.rows : []
    plotOptions.value.forEach((item: any) => {
      if (item.plotId != null) {
        plotNameMap[Number(item.plotId)] = item.location || item.plotNo || ''
      }
    })
    if (list.value.length) {
      list.value = list.value.map((item: any) => ({
        ...item,
        plotName: item.plotName || plotNameMap[Number(item.plotId)] || ''
      }))
    }
  })
  listTask({ pageNum: 1, pageSize: 500 }).then((res: any) => {
    const tasks = Array.isArray(res) ? res : (Array.isArray(res?.data) ? res.data : [])
    taskOptions.value = tasks
    tasks.forEach((t: any) => {
      if (t.taskId != null) {
        taskNameMap[Number(t.taskId)] = t.taskName || t.taskNo || ''
      }
    })
  })
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const resetSearch = () => {
  searchForm.type = ''
  searchForm.status = ''
  handleSearch()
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

const loadPhotosForRecord = (anomalyId: number) => {
  listBizFiles({ bizType: 'task_anomaly_attachment', bizId: anomalyId }).then((res: any) => {
    const files = Array.isArray(res) ? res : (Array.isArray(res?.data) ? res.data : [])
    photoList.value = files.map((f: any) => ({
      uid: f.fileId,
      fileId: f.fileId,
      name: f.fileName || f.originalName || '',
      url: f.url || f.filePath || ''
    }))
    uploadedPhotoIds.value = files.map((f: any) => Number(f.fileId))
  }).catch(() => {
    photoList.value = []
    uploadedPhotoIds.value = []
  })
}

const bindPhotosToAnomaly = (anomalyId: number) => {
  if (uploadedPhotoIds.value.length === 0) return
  bindBizFiles({
    bizType: 'task_anomaly_attachment',
    bizId: anomalyId,
    fileIds: uploadedPhotoIds.value
  }).catch(() => {})
}

const openAdd = () => {
  isEdit.value = false
  dialogTitle.value = '异常上报'
  resetForm()
  photoList.value = []
  uploadedPhotoIds.value = []
  visible.value = true
}

const handleEdit = (row: any) => {
  isEdit.value = true
  dialogTitle.value = '修改异常信息'
  resetForm()
  getAnomaly(row.anomalyId).then((res: any) => {
    Object.assign(form, res || row)
    loadPhotosForRecord(row.anomalyId)
    visible.value = true
  }).catch(() => {
    Object.assign(form, row)
    photoList.value = []
    uploadedPhotoIds.value = []
    visible.value = true
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定删除异常记录「${row.anomalyId}」吗？`, '提示', {
    type: 'warning'
  }).then(() => {
    delAnomaly(row.anomalyId).then(() => {
      ElMessage.success('删除成功')
      getList()
    })
  })
}

const submitForm = () => {
  formRef.value.validate((ok: boolean) => {
    if (!ok) return
    const payload = { ...form }
    const request = isEdit.value ? updateAnomaly(payload) : addAnomaly(payload)
    request.then((res: any) => {
      const anomalyId = res?.data?.anomalyId || res?.anomalyId || payload.anomalyId
      if (anomalyId) {
        bindPhotosToAnomaly(anomalyId)
      }
      ElMessage.success(isEdit.value ? '已更新' : '已上报')
      visible.value = false
      getList()
    })
  })
}

const patchStatus = (row: any, status: string) => {
  updateAnomaly({ anomalyId: row.anomalyId, status }).then(() => {
    ElMessage.success('已更新')
    getList()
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
  loadOptions()
  getList()
})
</script>
