<template>
  <div class="card-container">
    <el-card shadow="never">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm" class="demo-form-inline">
          <el-form-item label="计划名称">
            <el-input v-model="searchForm.keyword" placeholder="请输入计划名称/编号" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
            <el-button icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="table-actions">
          <el-button icon="Refresh" @click="loadPlans">刷新计划</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="filteredPlans" border>
        <el-table-column type="index" label="序号" width="70" align="center" />
        <el-table-column prop="planNo" label="计划编号" min-width="180" align="center" />
        <el-table-column prop="planName" label="计划名称" min-width="220" align="center" show-overflow-tooltip />
        <el-table-column prop="plotName" label="地块名称" min-width="140" align="center" />
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag>{{ resolvePlanStatus(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" align="center" />
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="scope">
            <el-button
              type="primary"
              link
              icon="Promotion"
              :loading="generatingId === Number(scope.row.planId || scope.row.id)"
              @click="handleGenerate(scope.row)"
            >
              生成溯源
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="filteredPlans.length"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { listPlan } from '@/api/plant'
import { generateTraceData } from '@/api/trace'

const router = useRouter()
const loading = ref(false)
const generatingId = ref<number | null>(null)
const planList = ref<any[]>([])

const searchForm = reactive({
  keyword: ''
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const filteredPlans = computed(() => {
  const keyword = searchForm.keyword.trim().toLowerCase()
  if (!keyword) {
    return planList.value
  }

  return planList.value.filter(item => {
    const code = String(item.planNo || item.planCode || '').toLowerCase()
    const name = String(item.planName || '').toLowerCase()
    return code.includes(keyword) || name.includes(keyword)
  })
})

function resolvePlanStatus(status: string | number) {
  const statusMap: Record<string, string> = {
    '0': '待启动',
    '1': '执行中',
    '2': '已完成',
    '3': '已归档'
  }
  return statusMap[String(status)] || '未知'
}

function handleSearch() {
  queryParams.pageNum = 1
}

function resetSearch() {
  searchForm.keyword = ''
  queryParams.pageNum = 1
}

function handleSizeChange() {
  queryParams.pageNum = 1
}

function handleCurrentChange(val: number) {
  queryParams.pageNum = val
}

async function loadPlans() {
  loading.value = true
  try {
    const res = await listPlan({ pageNum: 1, pageSize: 500 })
    planList.value = (Array.isArray(res.rows) ? res.rows : []).map((item: any) => ({
      ...item,
      planNo: item.planNo || item.planCode || '',
      plotName: item.plotName || item.plot?.location || item.plot?.plotNo || ''
    }))
  } finally {
    loading.value = false
  }
}

async function handleGenerate(row: any) {
  const planId = Number(row.planId || row.id)
  if (!planId) {
    ElMessage.error('计划 ID 无效')
    return
  }

  generatingId.value = planId
  try {
    const result: any = await generateTraceData(planId)
    ElMessage.success(`计划「${row.planName || planId}」已生成溯源码：${result?.traceNo || ''}`)
    router.push('/trace/record')
  } catch (error: any) {
    ElMessage.error(error?.message || '溯源生成失败，请先完成采收并检查后端服务')
  } finally {
    generatingId.value = null
  }
}

onMounted(() => {
  loadPlans()
})
</script>

<style lang="scss" scoped>
</style>
