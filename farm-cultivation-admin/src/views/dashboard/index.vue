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
          <data-panel title="任务协作统计" more="更多任务" link="/task/index">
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
          <data-panel title="投入品库存概览" more="库存管理" link="/input/inventory">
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
        <el-col :span="8">
          <!-- 溯源统计 -->
          <data-panel title="溯源分析统计" more="更多溯源" link="/trace/record">
            <div class="main">
              <div ref="traceTrendChart" class="h100"></div>
            </div>
          </data-panel>
          <!-- 计划统计 -->
          <data-panel title="种植计划概览" more="更多计划" link="/plant/index" class="margin-top-10">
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
              <div id="indexMap" class="h100">
                <!-- 模拟地图占位 -->
                <div class="map-placeholder">
                  <el-icon :size="64" color="#909399"><MapLocation /></el-icon>
                  <p>地图组件加载中...</p>
                </div>
              </div>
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
import { getPlotStatistics, getCropStatistics, getPersonStatistics, getTaskStatistics, getFileStatistics, getCollaborationTaskStatistics, getInputStatistics, getTraceStatistics, getPlantStatistics } from '@/api/agriculture'

// 基地概况数据
const baseInfo = reactive({
  areaCount: 0,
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

/**
 * 加载首页数据
 */
const loadDashboardData = async () => {
  try {
    // 1. 加载基地概况
    const plotsRes: any = await getPlotStatistics()
    // 从控制台输出看，API直接返回数组，而不是包含data属性的对象
    const plots = Array.isArray(plotsRes) ? plotsRes : (plotsRes.data || plotsRes.rows || [])
    baseInfo.diCount = plots.length
    baseInfo.areaCount = plots.reduce((sum: number, p: any) => sum + (Number(p.area) || 0), 0).toFixed(2)

    const cropsRes: any = await getCropStatistics()
    const crops = Array.isArray(cropsRes) ? cropsRes : (cropsRes.data || cropsRes.rows || [])
    baseInfo.germplasmCount = crops.length

    const usersRes: any = await getPersonStatistics()
    const users = Array.isArray(usersRes) ? usersRes : (usersRes.data || usersRes.rows || [])
    baseInfo.employeeCount = users.length

    const plansRes: any = await getPlantStatistics()
    const plans = Array.isArray(plansRes) ? plansRes : (plansRes.data || plansRes.rows || [])
    baseInfo.planCount = plans.length
    
    // 更新计划状态分布
    // 检查status的实际类型，可能是数字而不是字符串
    planStatusList.value[0].value = plans.filter((p: any) => p.status === 0 || p.status === '0').length
    planStatusList.value[1].value = plans.filter((p: any) => p.status === 1 || p.status === '1').length
    planStatusList.value[2].value = plans.filter((p: any) => p.status === 2 || p.status === '2').length

    const filesRes: any = await getFileStatistics()
    const files = Array.isArray(filesRes) ? filesRes : (filesRes.data || filesRes.rows || [])
    baseInfo.fileCount = files.length

    // 2. 加载任务统计
    const tasksRes: any = await getCollaborationTaskStatistics()
    const tasks = Array.isArray(tasksRes) ? tasksRes : (tasksRes.data || tasksRes.rows || [])
    taskStatusList.value[0].value = tasks.filter((t: any) => t.status === 0 || t.status === '0').length
    taskStatusList.value[1].value = tasks.filter((t: any) => t.status === 1 || t.status === '1').length
    taskStatusList.value[2].value = tasks.filter((t: any) => t.status === 3 || t.status === '3').length
    taskStatusList.value[3].value = tasks.filter((t: any) => t.status === 4 || t.status === '4').length

    // 3. 加载投入品统计
    const inventoryRes: any = await getInputStatistics()
    const inventory = Array.isArray(inventoryRes) ? inventoryRes : (inventoryRes.data || inventoryRes.rows || [])
    inputStatsList.value[0].value = inventory.length
    inputStatsList.value[1].value = inventory.filter((i: any) => Number(i.quantity) < 10).length

    // 4. 加载溯源趋势
    const traceRes: any = await getTraceStatistics()
    const traces = Array.isArray(traceRes) ? traceRes : (traceRes.data || traceRes.rows || [])
    
    // 初始化图表
    nextTick(() => {
      initCharts(plans, tasks, inventory, traces)
    })
  } catch (error) {
    console.error('加载首页数据失败:', error)
  }
}

/**
 * 初始化图表
 */
const initCharts = (plans: any[], tasks: any[], inventory: any[], traces: any[]) => {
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
        data: inventory.slice(0, 5).map(item => ({
          name: item.inputName,
          value: item.quantity
        }))
      }]
    })
  }

  // 溯源趋势折线图
  if (traceTrendChart.value) {
    const chart = echarts.init(traceTrendChart.value)
    chart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'] },
      yAxis: { type: 'value' },
      series: [{
        data: [120, 200, 150, 80, 70, 110, 130],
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
.container {
  padding: 10px;
  background-color: #f0f2f5;
  min-height: calc(100vh - 84px);
}

.index {
  .main {
    height: 180px;
  }
  
  .mapMain {
    height: 410px;
    background-color: #fff;
    position: relative;
  }
}

.flex { display: flex; }
.fdc { flex-direction: column; }
.aic { align-items: center; }
.jcsa { justify-content: space-around; }
.flex1 { flex: 1; }
.h100 { height: 100%; }
.margin-top-10 { margin-top: 10px; }

.map-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  background-color: #f5f7fa;
  color: #909399;
  border: 1px dashed #dcdfe6;
}
</style>