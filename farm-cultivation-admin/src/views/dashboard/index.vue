<template>
  <div class="dashboard-container">
    <div class="index">
      <el-row :gutter="10">
        <!-- 基地概况 -->
        <el-col :span="8">
          <data-panel title="基地概况">
            <div class="main flex fdc">
              <el-row :gutter="10" class="flex1">
                <el-col :span="8" class="h100 flex aic">
                  <data-box
                    icon="Location"
                    backgroundColor="#5470c6"
                    text="基地面积(亩)"
                    :value="baseInfo.areaCount"
                    class="flex1"
                  ></data-box>
                </el-col>
                <el-col :span="8" class="h100 flex aic">
                  <data-box
                    icon="Grape"
                    backgroundColor="#91cc75"
                    text="种养种类(种)"
                    :value="baseInfo.germplasmCount"
                    class="flex1"
                  ></data-box>
                </el-col>
                <el-col :span="8" class="h100 flex aic">
                  <data-box
                    icon="Grid"
                    backgroundColor="#fac858"
                    text="地块数量(块)"
                    :value="baseInfo.diCount"
                    class="flex1"
                  ></data-box>
                </el-col>
              </el-row>
              <el-row :gutter="10" class="margin-top-10 flex1">
                <el-col :span="8" class="h100 flex aic">
                  <data-box
                    icon="User"
                    backgroundColor="#ee6666"
                    text="人员总数(位)"
                    :value="baseInfo.employeeCount"
                    class="flex1"
                  ></data-box>
                </el-col>
                <el-col :span="8" class="h100 flex aic">
                  <data-box
                    icon="Memo"
                    backgroundColor="#73c0de"
                    text="种植计划(个)"
                    :value="baseInfo.planCount"
                    class="flex1"
                  ></data-box>
                </el-col>
                <el-col :span="8" class="h100 flex aic">
                  <data-box
                    icon="Files"
                    backgroundColor="#3ba272"
                    text="文件数量(个)"
                    :value="baseInfo.fileCount"
                    class="flex1"
                  ></data-box>
                </el-col>
              </el-row>
            </div>
          </data-panel>
        </el-col>

        <!-- 任务统计 -->
        <el-col :span="8">
          <data-panel title="任务协作统计" more="更多任务" link="/process/task">
            <div class="main">
              <el-row class="h100" :gutter="10">
                <el-col :md="12" class="h100">
                  <div ref="taskStatusChart" class="h100"></div>
                </el-col>
                <el-col :md="12" class="h100 flex fdc jcsa">
                  <data-box
                    v-for="item in taskStatusList"
                    :key="item.name"
                    icon="Notification"
                    :backgroundColor="item.color"
                    :text="item.name + '(条)'"
                    :value="item.value"
                    :isBorder="false"
                    :isIcon="false"
                  ></data-box>
                </el-col>
              </el-row>
            </div>
          </data-panel>
        </el-col>

        <!-- 投入品统计 -->
        <el-col :span="8">
          <data-panel title="投入品库存概览" more="库存管理" link="/process/input-inventory">
            <div class="main">
              <el-row class="h100" :gutter="10">
                <el-col :md="12" class="h100">
                  <div ref="inputInventoryChart" class="h100"></div>
                </el-col>
                <el-col :md="12" class="h100 flex fdc jcsa">
                  <data-box
                    v-for="item in inputStatsList"
                    :key="item.name"
                    icon="Box"
                    :backgroundColor="item.color"
                    :text="item.name"
                    :value="item.value"
                    :isBorder="false"
                    :isIcon="false"
                  ></data-box>
                </el-col>
              </el-row>
            </div>
          </data-panel>
        </el-col>
      </el-row>

      <el-row :gutter="10" class="margin-top-10">
        <el-col :span="8" class="overview-stack">
          <!-- 溯源统计 -->
          <data-panel title="溯源分析统计" more="更多溯源" link="/trace/record" class="trace-panel">
            <div class="main">
              <div ref="traceTrendChart" class="h100"></div>
            </div>
          </data-panel>
          <!-- 计划统计 -->
          <data-panel title="种植计划概览" more="更多计划" link="/process/plan" class="plan-panel">
            <div class="main">
              <el-row class="h100" :gutter="10">
                <el-col :md="12" class="h100">
                  <div ref="planStatusChart" class="h100"></div>
                </el-col>
                <el-col :md="12" class="h100 flex fdc jcsa">
                  <data-box
                    v-for="item in planStatusList"
                    :key="item.name"
                    icon="Calendar"
                    :backgroundColor="item.color"
                    :text="item.name"
                    :value="item.value"
                    :isBorder="false"
                    :isIcon="false"
                  ></data-box>
                </el-col>
              </el-row>
            </div>
          </data-panel>
        </el-col>

        <!-- 地图管理 -->
        <el-col :span="16">
          <data-panel title="地图管理" more="地图管理" link="/base/farm">
            <div class="mapMain">
              <AmapPreview />
            </div>
          </data-panel>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import DataPanel from './components/DataPanel.vue'
import DataBox from './components/DataBox.vue'
import AmapPreview from './components/AmapPreview.vue'
import { getPlotStatistics, getCropStatistics, getPersonStatistics, getFileStatistics, getCollaborationTaskStatistics, getInputStatistics, getTraceStatistics, getPlantStatistics } from '@/api/agriculture'

// 基地概况数据
const baseInfo = reactive({
  areaCount: '0.00',
  germplasmCount: 0,
  diCount: 0,
  employeeCount: 0,
  planCount: 0,
  fileCount: 0
})

// 任务统计
const taskStatusList = ref([
  { name: '待执行', value: 0, color: '#909399' },
  { name: '进行中', value: 0, color: '#409EFF' },
  { name: '已完成', value: 0, color: '#67C23A' },
  { name: '异常', value: 0, color: '#F56C6C' }
])

// 投入品统计
const inputStatsList = ref([
  { name: '总库存', value: 0, color: '#409EFF' },
  { name: '预警项', value: 0, color: '#F56C6C' }
])

// 计划统计
const planStatusList = ref([
  { name: '待启动', value: 0, color: '#909399' },
  { name: '进行中', value: 0, color: '#409EFF' },
  { name: '已完成', value: 0, color: '#67C23A' }
])

// 图表引用
const taskStatusChart = ref<HTMLElement | null>(null)
const inputInventoryChart = ref<HTMLElement | null>(null)
const traceTrendChart = ref<HTMLElement | null>(null)
const planStatusChart = ref<HTMLElement | null>(null)

const asList = (res: any): any[] => {
  if (Array.isArray(res)) return res
  if (Array.isArray(res?.data)) return res.data
  if (Array.isArray(res?.rows)) return res.rows
  if (Array.isArray(res?.records)) return res.records
  return []
}

const safeList = (result: PromiseSettledResult<any>) => result.status === 'fulfilled' ? asList(result.value) : []

const countByStatus = (list: any[], status: string) => list.filter(item => String(item.status) === status).length

const isLowStock = (item: any) => {
  if (item.isLowStock === true) return true
  const quantity = Number(item.quantity)
  const minStock = Number(item.minStock)
  if (Number.isFinite(minStock) && minStock > 0) {
    return Number.isFinite(quantity) && quantity <= minStock
  }
  return false
}

const groupByDay = (list: any[]) => {
  return list.reduce((map: Record<string, number>, item: any) => {
    const day = String(item.createTime || item.updateTime || '').slice(0, 10)
    if (day) map[day] = (map[day] || 0) + 1
    return map
  }, {})
}

/**
 * 加载首页数据
 */
const loadDashboardData = async () => {
  const [plotsRes, cropsRes, usersRes, plansRes, filesRes, tasksRes, inputsRes, tracesRes] = await Promise.allSettled([
    getPlotStatistics(),
    getCropStatistics(),
    getPersonStatistics(),
    getPlantStatistics(),
    getFileStatistics(),
    getCollaborationTaskStatistics(),
    getInputStatistics(),
    getTraceStatistics()
  ])

  const plots = safeList(plotsRes)
  const crops = safeList(cropsRes)
  const users = safeList(usersRes)
  const plans = safeList(plansRes)
  const files = safeList(filesRes)
  const tasks = safeList(tasksRes)
  const inputs = safeList(inputsRes)
  const traces = safeList(tracesRes)

  baseInfo.diCount = plots.length
  baseInfo.areaCount = plots.reduce((sum: number, p: any) => sum + (Number(p.area) || 0), 0).toFixed(2)
  baseInfo.germplasmCount = crops.length
  baseInfo.employeeCount = users.length
  baseInfo.planCount = plans.length
  baseInfo.fileCount = files.length

  planStatusList.value[0].value = countByStatus(plans, '0') + countByStatus(plans, '1')
  planStatusList.value[1].value = countByStatus(plans, '2')
  planStatusList.value[2].value = countByStatus(plans, '3')

  taskStatusList.value[0].value = countByStatus(tasks, '0')
  taskStatusList.value[1].value = countByStatus(tasks, '1') + countByStatus(tasks, '4')
  taskStatusList.value[2].value = countByStatus(tasks, '2')
  taskStatusList.value[3].value = countByStatus(tasks, '3') + countByStatus(tasks, '5')

  inputStatsList.value[0].value = inputs.length
  inputStatsList.value[1].value = inputs.filter(isLowStock).length

  nextTick(() => {
    initCharts(inputs, traces)
  })
}

/**
 * 初始化图表
 */
const initCharts = (inputs: any[], traces: any[]) => {
  // 任务状态饼图
  if (taskStatusChart.value) {
    const chart = echarts.init(taskStatusChart.value)
    chart.setOption({
      tooltip: { trigger: 'item' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        label: { show: false },
        data: taskStatusList.value
      }]
    })
  }

  // 投入品库存分布
  if (inputInventoryChart.value) {
    const chart = echarts.init(inputInventoryChart.value)
    chart.setOption({
      tooltip: { trigger: 'item' },
      series: [{
        type: 'pie',
        radius: '70%',
        data: [
          { name: '库存项', value: inputs.length },
          { name: '预警项', value: inputs.filter(isLowStock).length }
        ]
      }]
    })
  }

  // 溯源趋势折线图
  if (traceTrendChart.value) {
    const chart = echarts.init(traceTrendChart.value)
    const byDay = groupByDay(traces)
    const days = Object.keys(byDay).sort()
    chart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: days.length ? days : ['暂无数据'] },
      yAxis: { type: 'value' },
      series: [{
        data: days.length ? days.map(day => byDay[day]) : [0],
        type: 'line',
        smooth: true
      }]
    })
  }

  // 计划状态环形图
  if (planStatusChart.value) {
    const chart = echarts.init(planStatusChart.value)
    chart.setOption({
      tooltip: { trigger: 'item' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        data: planStatusList.value
      }]
    })
  }
}

onMounted(() => {
  loadDashboardData()
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  width: 100%;
  padding: 0;
}

.index {
  .main {
    height: 180px;
  }

  .overview-stack {
    display: flex;
    flex-direction: column;
    justify-content: flex-start;
    gap: 10px;

    .trace-panel,
    .plan-panel {
      flex: 0 0 auto;
      height: 240px;
    }

    .trace-panel .main,
    .plan-panel .main {
      height: 100%;
    }

    .plan-panel {
      margin-top: 0 !important;
    }
  }
  
  .mapMain {
    height: 490px;
    background-color: #fff;
    position: relative;
    border-radius: 8px;
    border: 1px solid #ebeef5;
    overflow: hidden;
  }
}

.flex { display: flex; }
.fdc { flex-direction: column; }
.aic { align-items: center; }
.jcsa { justify-content: space-around; }
.flex1 { flex: 1; }
.h100 { height: 100%; }
.margin-top-10 { margin-top: 10px; }

</style>