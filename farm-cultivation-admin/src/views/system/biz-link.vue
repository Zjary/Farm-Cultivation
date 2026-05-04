<template>
  <div class="card-container">
    <el-card shadow="never">
      <template #header>
        <div class="page-header">
          <span>业务绑定查询</span>
          <el-button icon="Refresh" @click="handleSearch">刷新</el-button>
        </div>
      </template>

      <el-alert
        title="根据业务类型和业务 ID 查询已绑定附件，方便定位某个计划、任务或溯源对象的资料。"
        type="info"
        :closable="false"
        show-icon
        class="page-alert"
      />

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="业务类型">
          <el-select v-model="searchForm.bizType" placeholder="请选择业务类型" style="width: 220px" clearable>
            <el-option v-for="item in bizTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="业务ID">
          <el-input-number v-model="searchForm.bizId" :min="1" :precision="0" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
          <el-button icon="RefreshLeft" @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-empty
        v-if="showEmpty"
        description="请选择业务类型和业务 ID 后进行查询"
      />

      <el-table v-else v-loading="loading" :data="fileList" border>
        <el-table-column type="index" label="序号" width="70" align="center" />
        <el-table-column prop="originalName" label="原始文件名" min-width="180" align="center" show-overflow-tooltip />
        <el-table-column prop="fileName" label="存储文件名" min-width="180" align="center" show-overflow-tooltip />
        <el-table-column prop="fileExt" label="类型" width="100" align="center" />
        <el-table-column prop="createTime" label="上传时间" width="180" align="center" />
        <el-table-column label="操作" width="220" align="center" fixed="right">
          <template #default="scope">
            <el-button link type="primary" icon="Download" @click="handleDownload(scope.row)">下载</el-button>
            <el-button link type="success" icon="Position" @click="goToBusinessPage()">跳转业务</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getFileDownloadUrl, listBizFiles } from '@/api/file'

const router = useRouter()
const loading = ref(false)
const searched = ref(false)
const fileList = ref<any[]>([])

const searchForm = reactive({
  bizType: '',
  bizId: undefined as number | undefined
})

const bizTypeOptions = [
  { label: '种植计划附件', value: 'plant_plan' },
  { label: '采收记录附件', value: 'harvest_record' },
  { label: '采收图片', value: 'harvest_image' },
  { label: '农事任务附件', value: 'task_info' },
  { label: '投入品使用附件', value: 'input_usage' },
  { label: '任务执行图片', value: 'task_execution_image' },
  { label: '验收附件', value: 'task_acceptance_attachment' },
  { label: '异常附件', value: 'task_anomaly_attachment' },
  { label: '投入品发票', value: 'input_invoice' },
  { label: '投入品合格证', value: 'input_certificate' },
  { label: '入库/出库附件', value: 'input_stock_attachment' },
  { label: '检测报告', value: 'quality_report' },
  { label: '溯源报告 PDF', value: 'trace_pdf' },
  { label: '溯源二维码', value: 'trace_qrcode' },
  { label: '其他附件', value: 'trace_other' }
]

const showEmpty = computed(() => !searched.value && fileList.value.length === 0)

async function handleSearch() {
  if (!searchForm.bizType || !searchForm.bizId) {
    ElMessage.warning('请先选择业务类型并填写业务ID')
    return
  }

  loading.value = true
  searched.value = true
  try {
    const res = await listBizFiles({
      bizType: searchForm.bizType,
      bizId: searchForm.bizId
    })
    fileList.value = Array.isArray(res) ? res : []
  } finally {
    loading.value = false
  }
}

function resetSearch() {
  searchForm.bizType = ''
  searchForm.bizId = undefined
  fileList.value = []
  searched.value = false
}

function handleDownload(row: any) {
  if (!row.fileName) {
    ElMessage.warning('文件名不存在，无法下载')
    return
  }
  window.open(getFileDownloadUrl(row.fileName))
}

function resolveBusinessRoute() {
  const routeMap: Record<string, { path: string; query?: Record<string, string> }> = {
    plant_plan: { path: '/process/plan' },
    harvest_record: { path: '/process/harvest' },
    harvest_image: { path: '/process/harvest' },
    task_info: { path: '/process/task' },
    task_execution_image: { path: '/process/task-execution' },
    task_acceptance_attachment: { path: '/process/task-inspection' },
    task_anomaly_attachment: { path: '/process/task-anomaly' },
    input_usage: { path: '/process/input-usage-record' },
    input_invoice: { path: '/process/input-catalog' },
    input_certificate: { path: '/process/input-catalog' },
    input_stock_attachment: { path: '/process/input-stock-record' },
    quality_report: { path: '/trace/report' },
    trace_pdf: { path: '/trace/report' },
    trace_qrcode: { path: '/trace/record' },
    trace_other: { path: '/system/file' }
  }

  return routeMap[searchForm.bizType]
}

function goToBusinessPage() {
  const target = resolveBusinessRoute()
  if (!target) {
    ElMessage.warning('当前业务类型暂无对应页面入口')
    return
  }

  router.push({
    path: target.path,
    query: {
      ...(target.query || {}),
      bizType: searchForm.bizType,
      bizId: String(searchForm.bizId || '')
    }
  })
}
</script>

<style lang="scss" scoped>
.card-container {
  padding: 20px;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.page-alert,
.search-form {
  margin-bottom: 16px;
}
</style>
