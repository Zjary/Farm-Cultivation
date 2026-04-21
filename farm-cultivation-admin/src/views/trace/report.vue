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
        <el-table-column prop="createTime" label="生成时间" width="180" align="center" />
        <el-table-column label="操作" width="150" fixed="right" align="center">
          <template #default="scope">
            <el-button link type="primary" icon="Download" @click="handleDownload(scope.row)">下载报告</el-button>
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listReport } from '@/api/trace'

const loading = ref(false)
const total = ref(0)
const reportList = ref<any[]>([])

const searchForm = reactive({
  reportName: ''
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const getList = () => {
  loading.value = true
  listReport({ ...searchForm, ...queryParams }).then((res: any) => {
    reportList.value = Array.isArray(res) ? res : []
    total.value = reportList.value.length
    loading.value = false
  }).catch(() => {
    mockData()
    loading.value = false
  })
}

const mockData = () => {
  reportList.value = [
    { reportId: 1, reportName: '20240318-红富士苹果质量溯源报告', traceNo: 'TRACE-20240317001', createTime: '2024-03-18 09:00:00' },
    { reportId: 2, reportName: '20240318-阳光玫瑰葡萄生产全过程报告', traceNo: 'TRACE-20240317002', createTime: '2024-03-18 10:30:00' }
  ]
  total.value = reportList.value.length
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const resetSearch = () => {
  searchForm.reportName = ''
  handleSearch()
}

const handleDownload = (row: any) => {
  ElMessage.success('正在下载报告: ' + row.reportName)
}

const handleSizeChange = (val: number) => {
  queryParams.pageSize = val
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