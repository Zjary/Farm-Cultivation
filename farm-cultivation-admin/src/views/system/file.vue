<template>
  <div class="card-container">
    <el-card shadow="never">
      <!-- 文件上传操作栏 -->
      <div class="table-header">
        <el-upload
          class="upload-demo"
          :action="uploadAction"
          name="file"
          :headers="headers"
          :on-success="handleUploadSuccess"
          :on-error="handleUploadError"
          :show-file-list="false"
        >
          <el-button type="primary" icon="Upload">本地上传</el-button>
          <template #tip>
            <div class="el-upload__tip">
              支持任意格式文件，单个文件不超过 100MB
            </div>
          </template>
        </el-upload>
        <div class="table-actions">
          <el-button type="danger" icon="Delete" :disabled="!selectedRows.length" @click="handleBatchDelete">批量删除</el-button>
        </div>
      </div>

      <!-- 文件列表展示 -->
      <el-table
        v-loading="loading"
        :data="fileList"
        @selection-change="handleSelectionChange"
        border
        style="width: 100%"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column label="文件名" min-width="200" align="center" show-overflow-tooltip>
          <template #default="scope">
            {{ scope.row.originalName || scope.row.fileName }}
          </template>
        </el-table-column>
        <el-table-column prop="fileSize" label="大小" width="120" align="center">
          <template #default="scope">
            {{ formatFileSize(scope.row.fileSize) }}
          </template>
        </el-table-column>
        <el-table-column prop="fileType" label="类型" width="120" align="center">
          <template #default="scope">
            <el-tag size="small">{{ scope.row.fileExt || scope.row.fileType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="上传时间" width="180" align="center" />
        <el-table-column label="操作" width="150" fixed="right" align="center">
          <template #default="scope">
            <el-button link type="primary" icon="Download" @click="handleDownload(scope.row)">下载</el-button>
            <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页组件 -->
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listFile, delFile, getFileDownloadUrl } from '@/api/file'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const uploadAction = computed(
  () => `${import.meta.env.VITE_APP_BASE_API || '/api'}/file/file/upload`
)
const loading = ref(false)
const total = ref(0)
const fileList = ref<any[]>([])
const selectedRows = ref<any[]>([])

// 设置上传组件的鉴权头
const headers = {
  Authorization: `Bearer ${userStore.token}`
}

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

/**
 * 获取文件列表
 */
const getList = () => {
  loading.value = true
  listFile(queryParams)
    .then((res: any) => {
      if (Array.isArray(res)) {
        total.value = res.length
        const start = (queryParams.pageNum - 1) * queryParams.pageSize
        fileList.value = res.slice(start, start + queryParams.pageSize)
      } else {
        fileList.value = res?.rows ?? []
        total.value = res?.total ?? 0
      }
      loading.value = false
    })
    .catch(() => {
      mockFileData()
      loading.value = false
    })
}

const mockFileData = () => {
  fileList.value = [
    { fileId: 1, fileName: '2024年一号试验田巡检报告.pdf', fileSize: 2560000, fileType: 'PDF', createTime: '2024-03-17 10:00:00', url: '#' },
    { fileId: 2, fileName: '苹果成熟采收实拍.jpg', fileSize: 1520000, fileType: 'JPG', createTime: '2024-03-17 11:30:00', url: '#' },
    { fileId: 3, fileName: '农资投入明细表.xlsx', fileSize: 45000, fileType: 'XLSX', createTime: '2024-03-17 09:15:00', url: '#' }
  ]
  total.value = fileList.value.length
}

/**
 * 格式化文件大小 (B -> KB/MB)
 */
const formatFileSize = (size: number) => {
  if (size < 1024) return size + ' B'
  if (size < 1024 * 1024) return (size / 1024).toFixed(2) + ' KB'
  return (size / (1024 * 1024)).toFixed(2) + ' MB'
}

const handleUploadSuccess = (res: any) => {
  if (res && typeof res.code === 'number' && res.code !== 200) {
    ElMessage.error(res.msg || res.message || '上传失败')
    return
  }
  ElMessage.success('上传成功')
  getList()
}

const handleUploadError = (_err: any) => {
  ElMessage.error('上传失败，请检查网络或权限')
}

const handleDownload = (row: any) => {
  const name = row.fileName
  if (!name) {
    ElMessage.warning('无法下载：缺少存储文件名')
    return
  }
  window.open(getFileDownloadUrl(name))
}

const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定要删除文件 "${row.fileName}" 吗？`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    delFile(row.fileId).then(() => {
      ElMessage.success('删除成功')
      getList()
    }).catch(() => {})
  }).catch(() => {})
}

const handleBatchDelete = () => {
  ElMessageBox.confirm('确定要批量删除选中的文件吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    Promise.all(selectedRows.value.map((row) => delFile(row.fileId)))
      .then(() => {
        ElMessage.success('批量删除成功')
        selectedRows.value = []
        getList()
      })
      .catch(() => {})
  }).catch(() => {})
}

const handleSelectionChange = (selection: any[]) => {
  selectedRows.value = selection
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
})
</script>
