<template>
  <div class="card-container">
    <el-row :gutter="20">
      <!-- 溯源概览统计图：展示不同时间段的溯源查询量 -->
      <el-col :span="24">
        <el-card shadow="never" header="溯源查询趋势分析">
          <div ref="traceChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <!-- 溯源记录列表：展示具体作物的溯源码及生成时间 -->
      <el-col :span="24">
        <el-card shadow="never">
          <div class="table-header">
            <el-form :inline="true" :model="searchForm" class="demo-form-inline">
              <el-form-item label="溯源码">
                <el-input v-model="searchForm.traceCode" placeholder="请输入溯源码" clearable />
              </el-form-item>
              <el-form-item label="作物名称">
                <el-input v-model="searchForm.cropName" placeholder="请输入作物名称" clearable />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
                <el-button icon="Refresh" @click="resetSearch">重置</el-button>
              </el-form-item>
            </el-form>
            <div class="table-actions">
              <el-button type="primary" icon="MagicStick" @click="handleGenerate">生成溯源数据</el-button>
            </div>
          </div>

          <el-table
            v-loading="loading"
            :data="traceList"
            border
            style="width: 100%"
          >
            <el-table-column prop="traceCode" label="溯源码" min-width="150" align="center" />
            <el-table-column prop="cropName" label="关联作物" min-width="150" align="center" />
            <el-table-column prop="batchNo" label="批次号" width="150" align="center" />
            <el-table-column prop="createTime" label="生成时间" width="180" align="center" />
            <el-table-column prop="queryCount" label="查询次数" width="100" align="center">
              <template #default="scope">
                <el-tag :type="scope.row.queryCount > 100 ? 'danger' : 'info'">
                  {{ scope.row.queryCount }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150" fixed="right" align="center">
              <template #default="scope">
                <el-button link type="primary" icon="View" @click="handleDetail(scope.row)">溯源详情</el-button>
                <el-button link type="success" icon="Printer" @click="handlePrint(scope.row)">打印二维码</el-button>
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
      </el-col>
    </el-row>

    <!-- 溯源全链条详情展示对话框 -->
    <el-dialog
      v-model="detailVisible"
      title="农产品全生命周期溯源"
      width="800px"
      append-to-body
    >
      <div class="trace-timeline">
        <el-timeline>
          <el-timeline-item
            v-for="(activity, index) in traceActivities"
            :key="index"
            :timestamp="activity.time"
            :type="activity.type"
            :color="activity.color"
            :hollow="activity.hollow"
          >
            <h4 style="margin: 0 0 10px">{{ activity.title }}</h4>
            <p style="color: #666; font-size: 14px">{{ activity.content }}</p>
            <el-image
              v-if="activity.image"
              style="width: 100px; height: 100px; margin-top: 10px; border-radius: 4px"
              :src="activity.image"
              :preview-src-list="[activity.image]"
            />
          </el-timeline-item>
        </el-timeline>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import * as echarts from 'echarts'
import { listTrace, getTraceDetail, getTraceStats, generateTraceData } from '@/api/trace'
import { listPlan } from '@/api/plant'

const loading = ref(false)
const total = ref(0)
const traceList = ref<any[]>([])
const planOptions = ref<any[]>([])
const traceChartRef = ref<HTMLElement | null>(null)

const searchForm = reactive({
  traceCode: '',
  cropName: ''
})

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10
})

const detailVisible = ref(false)
const traceActivities = ref<any[]>([])

const getList = () => {
  loading.value = true
  listTrace({ ...searchForm, ...queryParams }).then((res: any) => {
    traceList.value = Array.isArray(res) ? res : []
    total.value = traceList.value.length
    loading.value = false
  }).catch(() => {
    loading.value = false
  })
}

const getPlans = () => {
  listPlan({ pageNum: 1, pageSize: 100 }).then((res: any) => {
    planOptions.value = Array.isArray(res) ? res : []
  })
}

const handleGenerate = () => {
  if (planOptions.value.length === 0) {
    ElMessage.warning('暂无可用的种植计划')
    return
  }
  
  // Simplified for demo: just pick the first plan or show a dialog
  const planId = planOptions.value[0].planId
  ElMessageBox.confirm(`确定要为计划 "${planOptions.value[0].planName}" 生成溯源数据吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    generateTraceData(planId).then((res: any) => {
      ElMessage.success(res.msg || '生成成功')
      getList()
    })
  })
}



const initChart = () => {
  if (traceChartRef.value) {
    const chart = echarts.init(traceChartRef.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'] },
      yAxis: { type: 'value' },
      series: [{
        name: '查询次数',
        type: 'line',
        smooth: true,
        data: [120, 200, 150, 80, 70, 110, 130],
        itemStyle: { color: '#409EFF' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0)' }
          ])
        }
      }]
    })
  }
}

const handleDetail = (row: any) => {
  // 获取溯源全链条活动详情
  traceActivities.value = [
    { title: '地块准备', time: '2023-09-01', content: '一号试验田，进行翻土及有机肥施加', type: 'primary', color: '#0bbd87' },
    { title: '播种入地', time: '2023-09-15', content: '选用优质红富士苹果种苗，气温 22℃，湿度 65%', type: 'success' },
    { title: '日常巡检', time: '2023-11-20', content: '作物生长状态良好，进行疏果及叶面肥喷施', image: 'https://images.unsplash.com/photo-1594913785162-e6785633457d?w=200' },
    { title: '成熟采收', time: '2024-03-10', content: '果实糖分达到 15.2%，开始大面积采收', type: 'warning' },
    { title: '检测包装', time: '2024-03-15', content: '通过农残检测，进行 12 枚礼盒装封装，生成溯源码', type: 'danger' }
  ]
  detailVisible.value = true
}

const handlePrint = (row: any) => {
  ElMessage.success('正在准备打印二维码: ' + row.traceCode)
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const resetSearch = () => {
  searchForm.traceCode = ''
  searchForm.cropName = ''
  handleSearch()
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
  getPlans()
  initChart()
})
</script>

<style scoped>
.trace-timeline {
  padding: 20px;
  max-height: 500px;
  overflow-y: auto;
}
</style>