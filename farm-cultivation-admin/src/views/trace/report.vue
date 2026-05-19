<template>
  <div class="card-container">
    <el-card shadow="never">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="报告名称">
            <el-input v-model="searchForm.reportName" placeholder="请输入报告名称" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
            <el-button icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table v-loading="loading" :data="reportList" border style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="reportName" label="报告名称" min-width="200" align="center" />
        <el-table-column prop="traceNo" label="关联溯源码" width="180" align="center" />
        <el-table-column prop="reportUrl" label="文件状态" width="120" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.reportUrl ? 'success' : 'info'">
              {{ scope.row.reportUrl ? '已生成' : '未归档' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="生成时间" width="180" align="center" />
        <el-table-column label="操作" width="290" fixed="right" align="center">
          <template #default="scope">
            <el-button link type="primary" icon="Edit" @click="handleEdit(scope.row)">修改</el-button>
            <el-button link type="primary" icon="Download" :disabled="!scope.row.reportUrl" @click="handleDownload(scope.row)">下载报告</el-button>
            <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="620px" append-to-body>
      <el-form ref="reportFormRef" :model="reportForm" :rules="reportRules" label-width="110px">
        <el-form-item label="关联溯源记录" prop="traceId">
          <el-select v-model="reportForm.traceId" placeholder="请选择溯源记录" style="width: 100%" filterable>
            <el-option
              v-for="item in traceOptions"
              :key="item.traceId"
              :label="`${item.traceNo} / ${item.cropName || '-'}`"
              :value="item.traceId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="报告名称" prop="reportName">
          <el-input v-model="reportForm.reportName" placeholder="请输入报告名称" />
        </el-form-item>
        <el-form-item label="报告地址" prop="reportUrl">
          <el-input v-model="reportForm.reportUrl" placeholder="请输入报告文件地址" />
        </el-form-item>
        <el-form-item label="创建人" prop="createBy">
          <el-input v-model="reportForm.createBy" placeholder="请输入创建人" />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { delReport, getReport, listReport, listTrace, updateReport } from '@/api/trace'
import { getFileDownloadUrl, listBizFiles } from '@/api/file'
import { normalizePageRows } from '@/utils/tablePaging'

const loading = ref(false)
const total = ref(0)
const reportList = ref<any[]>([])
const traceOptions = ref<any[]>([])

const searchForm = reactive({
  reportName: ''
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const dialogVisible = ref(false)
const dialogTitle = ref('修改溯源报告')
const reportFormRef = ref()
const reportForm = reactive({
  reportId: undefined as number | undefined,
  traceId: undefined as number | undefined,
  reportName: '',
  reportUrl: '',
  createBy: ''
})

const reportRules = {
  traceId: [{ required: true, message: '请选择溯源记录', trigger: 'change' }],
  reportName: [{ required: true, message: '请输入报告名称', trigger: 'blur' }]
}

const getList = () => {
  loading.value = true
  listReport({ ...searchForm, ...queryParams }).then((res: any) => {
    const { rows, total: t } = normalizePageRows(res, queryParams)
    reportList.value = rows
    total.value = t
  }).finally(() => {
    loading.value = false
  })
}

const loadTraceOptions = () => {
  listTrace({ pageNum: 1, pageSize: 500 }).then((res: any) => {
    traceOptions.value = Array.isArray(res) ? res : []
  })
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const resetSearch = () => {
  searchForm.reportName = ''
  handleSearch()
}

const handleDownload = async (row: any) => {
  const archivedFile = await getArchivedReportFile(row)
  const downloadUrl = resolveDownloadUrl(archivedFile?.fileUrl || row.reportUrl)
  if (!downloadUrl) {
    ElMessage.warning('报告文件不存在，无法下载')
    return
  }
  if (/example\.com/i.test(downloadUrl)) {
    ElMessage.warning('当前报告是示例占位数据，请重新生成溯源后再下载真实报告')
    return
  }
  window.open(downloadUrl)
}

const resetForm = () => {
  Object.assign(reportForm, {
    reportId: undefined,
    traceId: undefined,
    reportName: '',
    reportUrl: '',
    createBy: ''
  })
  reportFormRef.value?.clearValidate()
}

const handleEdit = (row: any) => {
  dialogTitle.value = '修改溯源报告'
  resetForm()
  getReport(row.reportId).then((res: any) => {
    Object.assign(reportForm, res || row)
    dialogVisible.value = true
  }).catch(() => {
    Object.assign(reportForm, row)
    dialogVisible.value = true
  })
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定删除溯源报告「${row.reportName}」吗？`, '提示', {
    type: 'warning'
  }).then(() => {
    delReport(row.reportId).then(() => {
      ElMessage.success('删除成功')
      getList()
    })
  })
}

const submitForm = () => {
  reportFormRef.value.validate((valid: boolean) => {
    if (!valid) return
    const payload = {
      reportId: reportForm.reportId,
      traceId: reportForm.traceId,
      reportName: reportForm.reportName,
      reportUrl: reportForm.reportUrl,
      createBy: reportForm.createBy
    }
    updateReport(payload).then(() => {
      ElMessage.success('修改成功')
      dialogVisible.value = false
      getList()
    })
  })
}

const getArchivedReportFile = async (row: any) => {
  const traceId = Number(row?.traceId)
  if (!traceId) return null
  try {
    const res: any = await listBizFiles({ bizType: 'trace_pdf', bizId: traceId })
    const files = Array.isArray(res) ? res : []
    return files[0] || null
  } catch {
    return null
  }
}

const extractFileName = (url?: string) => {
  if (!url) return ''
  return String(url).split('/').filter(Boolean).pop() || ''
}

const resolveDownloadUrl = (url?: string) => {
  const rawUrl = String(url || '').trim()
  if (!rawUrl) return ''
  if (/^https?:\/\//i.test(rawUrl)) {
    return rawUrl
  }
  if (rawUrl.startsWith('/')) {
    if (rawUrl.startsWith('/file/download/') || rawUrl.startsWith('/file/file/download/')) {
      const fileName = extractFileName(rawUrl)
      return fileName ? getFileDownloadUrl(fileName) : ''
    }
    const baseURL = import.meta.env.VITE_APP_BASE_API || '/api'
    return rawUrl.startsWith('/file/')
      ? `${baseURL.replace(/\/$/, '')}${rawUrl}`
      : rawUrl
  }
  const fileName = extractFileName(rawUrl)
  return fileName ? getFileDownloadUrl(fileName) : ''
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
  getList()
  loadTraceOptions()
})
</script>