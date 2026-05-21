﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿﻿<template>
  <div class="farm-page">
    <el-card shadow="never">
      <div class="table-header">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="地块编号">
            <el-input v-model="searchForm.plotNo" placeholder="请输入地块编号" clearable />
          </el-form-item>
          <el-form-item label="位置">
            <el-input v-model="searchForm.location" placeholder="请输入位置" clearable />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="选择状态" clearable style="width: 150px">
              <el-option label="空闲" value="0" />
              <el-option label="种植中" value="1" />
              <el-option label="休耕" value="2" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="handleSearch">查询</el-button>
            <el-button icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Plus" v-hasPermi="['base:plot:add']" @click="handleAdd">新增地块</el-button>
            <el-button type="success" icon="Download" @click="handleExport">导出数据</el-button>
            <el-button icon="Aim" @click="fitAllPlots">缩放全部</el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="map-layout" v-loading="loading">
        <div class="plot-sidebar">
          <div class="panel-title">
            <span>地块列表</span>
            <el-tag type="info">{{ total }} 块</el-tag>
          </div>

          <el-scrollbar class="plot-scrollbar">
            <div
              v-for="plot in plotList"
              :key="plot.plotId || plot.plotNo"
              class="plot-card"
              :class="{ active: activePlotId === plot.plotId }"
              @click="handlePlotCardClick(plot)"
            >
              <div class="plot-card-head">
                <div>
                  <strong>{{ plot.plotNo || '未命名地块' }}</strong>
                  <p>{{ plot.location || '未填写位置' }}</p>
                </div>
                <el-tag :type="getStatusTagType(plot.status)">{{ getStatusLabel(plot.status) }}</el-tag>
              </div>

              <div class="plot-card-metrics">
                <span>面积 {{ formatArea(plot.area) }} 亩</span>
                <span>{{ plot.boundaryPoints.length ? `已绘制 ${plot.boundaryPoints.length} 个边界点` : '未绘制边界' }}</span>
              </div>

              <div class="plot-card-actions">
                <el-button link type="primary" icon="Aim" @click.stop="focusPlot(plot)">定位</el-button>
                <el-button link type="primary" icon="Edit" v-hasPermi="['base:plot:edit']" @click.stop="handleEdit(plot)">编辑</el-button>
                <el-button link type="danger" icon="Delete" v-hasPermi="['base:plot:remove']" @click.stop="handleDelete(plot)">删除</el-button>
              </div>
            </div>

            <el-empty v-if="!plotList.length" description="暂无地块数据" :image-size="90" />
          </el-scrollbar>
        </div>

        <div class="map-panel">
          <div class="map-toolbar">
            <div>
              <div class="toolbar-title">地块地图    <span class="toolbar-desc">支持地图预览、定位、绘制边界与样式配置</span> </div>
            </div>
            <div class="map-toolbar-right">
              <el-button size="small" icon="Refresh" @click="renderMainMapOverlays">刷新图层</el-button>
              <el-button size="small" icon="Operation" @click="resetMainMapView">重置视角</el-button>
            </div>
          </div>

          <PlotMapCanvas
            ref="mainMapCanvasRef"
            class="main-map"
            :plots="plotList"
            :active-plot-id="activePlotId"
            @plot-click="handlePlotCardClick"
          />

          <div v-if="!hasDrawablePlots" class="map-empty-mask">
            <el-empty description="还没有绘制过地块边界，点击“新增地块”开始绘制。" :image-size="100" />
          </div>
        </div>
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="1180px" append-to-body destroy-on-close>
      <div class="editor-layout">
        <PlotEditorMap
          ref="plotEditorMapRef"
          :model-value="plotForm"
          class="editor-map-panel"
          @update:model-value="syncPlotFromEditor"
        />

        <div class="editor-form-panel">
          <el-form ref="plotFormRef" :model="plotForm" :rules="plotRules" label-width="96px">
            <el-form-item label="地块编号" prop="plotNo">
              <el-input v-model="plotForm.plotNo" placeholder="请输入地块编号" />
            </el-form-item>
            <el-form-item label="位置" prop="location">
              <el-input v-model="plotForm.location" placeholder="请输入位置描述">
                <template #append>
                  <el-button @click="locateByLocation">定位</el-button>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item label="面积(亩)" prop="area">
              <el-input-number v-model="plotForm.area" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
            <el-form-item label="土壤类型" prop="soilType">
              <el-select v-model="plotForm.soilType" placeholder="请选择土壤类型" style="width: 100%">
                <el-option label="黑土" value="黑土" />
                <el-option label="红壤" value="红壤" />
                <el-option label="沙质土" value="沙质土" />
                <el-option label="黏性土" value="黏性土" />
              </el-select>
            </el-form-item>
            <el-form-item label="肥力等级" prop="fertilityLevel">
              <el-select v-model="plotForm.fertilityLevel" placeholder="请选择肥力等级" style="width: 100%">
                <el-option label="一级" value="一级" />
                <el-option label="二级" value="二级" />
                <el-option label="三级" value="三级" />
                <el-option label="四级" value="四级" />
              </el-select>
            </el-form-item>
            <el-form-item label="状态" prop="status">
              <el-select v-model="plotForm.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="空闲" value="0" />
                <el-option label="种植中" value="1" />
                <el-option label="休耕" value="2" />
              </el-select>
            </el-form-item>

            <div class="style-card">
              <div class="style-title">边界样式</div>
              <el-form-item label="填充颜色">
                <el-color-picker v-model="plotForm.fillColor" />
              </el-form-item>
              <el-form-item label="边框颜色">
                <el-color-picker v-model="plotForm.strokeColor" />
              </el-form-item>
              <el-form-item label="填充透明度">
                <el-slider v-model="plotForm.fillOpacity" :min="0.1" :max="1" :step="0.05" show-input />
              </el-form-item>
              <el-form-item label="边框透明度">
                <el-slider v-model="plotForm.strokeOpacity" :min="0.1" :max="1" :step="0.05" show-input />
              </el-form-item>
              <el-form-item label="边框宽度">
                <el-slider v-model="plotForm.strokeWeight" :min="1" :max="8" :step="1" show-input />
              </el-form-item>
            </div>

            <div class="map-metrics">
              <div class="metric-item">
                <span>边界点数</span>
                <strong>{{ plotForm.boundaryPoints.length }}</strong>
              </div>
              <div class="metric-item">
                <span>中心经度</span>
                <strong>{{ formatCoordinate(plotForm.centerLng) }}</strong>
              </div>
              <div class="metric-item">
                <span>中心纬度</span>
                <strong>{{ formatCoordinate(plotForm.centerLat) }}</strong>
              </div>
            </div>

            <el-form-item label="备注说明">
              <el-input v-model="plotForm.remarkText" type="textarea" :rows="4" placeholder="请输入地块相关备注说明" />
            </el-form-item>
          </el-form>
        </div>
      </div>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="cancel">取消</el-button>
          <el-button type="primary" @click="submitForm">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listPlot, getPlot, addPlot, updatePlot, delPlot } from '@/api/base'
import PlotMapCanvas from '@/components/plot-map/PlotMapCanvas.vue'
import PlotEditorMap from '@/components/plot-map/PlotEditorMap.vue'
import {
  buildPlotRemark,
  formatArea,
  formatCoordinate,
  getStatusLabel,
  getStatusStyle,
  getStatusTagType,
  normalizePlotItem,
  type BoundaryPoint,
  type PlotMapItem
} from '@/components/plot-map/plotMapShared'

const loading = ref(false)
const total = ref(0)
const plotList = ref<PlotMapItem[]>([])
const activePlotId = ref<number>()

const mainMapCanvasRef = ref<InstanceType<typeof PlotMapCanvas> | null>(null)

const plotFormRef = ref()

const searchForm = reactive({
  plotNo: '',
  location: '',
  status: ''
})



const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)

const plotForm = reactive<PlotMapItem>({
  plotId: undefined,
  plotNo: '',
  location: '',
  area: 0,
  soilType: '',
  fertilityLevel: '',
  status: '0',
  remark: '',
  remarkText: '',
  boundaryPoints: [],
  centerLng: undefined,
  centerLat: undefined,
  fillColor: '#67C23A',
  strokeColor: '#3B8B1E',
  fillOpacity: 0.45,
  strokeOpacity: 0.9,
  strokeWeight: 2
})

const plotRules = {
  plotNo: [{ required: true, message: '请输入地块编号', trigger: 'blur' }],
  location: [{ required: true, message: '请输入位置', trigger: 'blur' }],
  area: [{ required: true, message: '请输入面积', trigger: 'blur' }],
  soilType: [{ required: true, message: '请选择土壤类型', trigger: 'change' }],
  fertilityLevel: [{ required: true, message: '请选择肥力等级', trigger: 'change' }]
}

const hasDrawablePlots = computed(() => plotList.value.some((item) => item.boundaryPoints.length >= 3))

const buildGeoJson = (points: BoundaryPoint[]) => {
  if (points.length < 3) return ''

  const coordinates = points.map((item) => [item.lng, item.lat])
  const first = coordinates[0]
  const last = coordinates[coordinates.length - 1]

  if (first[0] !== last[0] || first[1] !== last[1]) {
    coordinates.push([...first])
  }

  return JSON.stringify({
    type: 'Polygon',
    coordinates: [coordinates]
  })
}

const getList = async () => {
  loading.value = true
  try {
    const res: any = await listPlot({ ...searchForm })
    // listPlot 已走 normalizePagedResult，结果为 { rows, total, ... }，不能当数组用
    const records = Array.isArray(res?.rows) ? res.rows : Array.isArray(res) ? res : []
    plotList.value = records.map(normalizePlotItem)
    total.value = Number.isFinite(Number(res?.total)) ? Number(res.total) : plotList.value.length

    if (!plotList.value.some((item) => item.plotId === activePlotId.value)) {
      activePlotId.value = plotList.value[0]?.plotId
    }

    nextTick(() => {
      renderMainMapOverlays()
    })
  } catch {
    ElMessage.error('获取地块列表失败')
  } finally {
    loading.value = false
  }
}

const renderMainMapOverlays = () => {
  mainMapCanvasRef.value?.renderOverlays()
}

const fitAllPlots = () => {
  mainMapCanvasRef.value?.fitAllPlots()
}

const resetMainMapView = () => {
  mainMapCanvasRef.value?.resetView()
}

const focusPlot = (plot: PlotMapItem) => {
  if (!plot.plotId) return
  activePlotId.value = plot.plotId
  mainMapCanvasRef.value?.focusPlot(plot.plotId)
}

const handlePlotCardClick = (plot: PlotMapItem) => {
  focusPlot(plot)
}

const handleSearch = () => {
  getList()
}

const resetSearch = () => {
  searchForm.plotNo = ''
  searchForm.location = ''
  searchForm.status = ''
  handleSearch()
}

const fillFormByPlot = (plot: PlotMapItem) => {
  const styles = getStatusStyle(plot.status)
  plotForm.plotId = plot.plotId
  plotForm.plotNo = plot.plotNo
  plotForm.location = plot.location
  plotForm.area = Number(plot.area) || 0
  plotForm.soilType = plot.soilType
  plotForm.fertilityLevel = plot.fertilityLevel
  plotForm.status = plot.status
  plotForm.remark = plot.remark
  plotForm.remarkText = plot.remarkText
  plotForm.boundaryPoints = [...plot.boundaryPoints]
  plotForm.centerLng = plot.centerLng
  plotForm.centerLat = plot.centerLat
  plotForm.fillColor = plot.fillColor || styles.fillColor
  plotForm.strokeColor = plot.strokeColor || styles.strokeColor
  plotForm.fillOpacity = Number(plot.fillOpacity) || 0.45
  plotForm.strokeOpacity = Number(plot.strokeOpacity) || 0.9
  plotForm.strokeWeight = Number(plot.strokeWeight) || 2
}

const syncPlotFromEditor = (value: PlotMapItem) => {
  fillFormByPlot(value)
}

const handleAdd = () => {
  isEdit.value = false
  dialogTitle.value = '新增地块'
  resetForm()
  dialogVisible.value = true
}

const handleEdit = async (row: PlotMapItem) => {
  isEdit.value = true
  dialogTitle.value = '修改地块'
  resetForm()

  try {
    const res: any = await getPlot(row.plotId as number)
    fillFormByPlot(normalizePlotItem(Array.isArray(res) ? res[0] || row : res || row))
  } catch {
    fillFormByPlot(row)
  }

  dialogVisible.value = true
}

const handleDelete = (row: PlotMapItem) => {
  ElMessageBox.confirm(`确定要删除地块 "${row.plotNo}" 吗？`, '系统提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await delPlot(row.plotId as number)
    ElMessage.success('删除成功')
    getList()
  })
}

const handleExport = () => {
  ElMessage.info('当前版本暂未接入导出，后续可在此接入 GeoJSON 或 Excel 导出。')
}

const resetForm = () => {
  const styles = getStatusStyle('0')
  plotForm.plotId = undefined
  plotForm.plotNo = ''
  plotForm.location = ''
  plotForm.area = 0
  plotForm.soilType = ''
  plotForm.fertilityLevel = ''
  plotForm.status = '0'
  plotForm.remark = ''
  plotForm.remarkText = ''
  plotForm.boundaryPoints = []
  plotForm.centerLng = undefined
  plotForm.centerLat = undefined
  plotForm.fillColor = styles.fillColor
  plotForm.strokeColor = styles.strokeColor
  plotForm.fillOpacity = 0.45
  plotForm.strokeOpacity = 0.9
  plotForm.strokeWeight = 2

  plotFormRef.value?.clearValidate?.()
}

const cancel = () => {
  dialogVisible.value = false
  resetForm()
}

const validatePlotBeforeSubmit = () => {
  if (!Number.isFinite(Number(plotForm.area)) || Number(plotForm.area) <= 0) {
    ElMessage.warning('请先确认地块面积，面积必须大于 0。')
    return false
  }

  if (plotForm.boundaryPoints.length < 3) {
    ElMessage.warning('请先在地图中绘制完整地块边界，至少需要 3 个点。')
    return false
  }

  if (!Number.isFinite(Number(plotForm.centerLng)) || !Number.isFinite(Number(plotForm.centerLat))) {
    ElMessage.warning('请先在地图中定位地块中心坐标。')
    return false
  }

  return true
}

const submitForm = () => {
  plotFormRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    if (!validatePlotBeforeSubmit()) return

    const geoJson = buildGeoJson(plotForm.boundaryPoints)
    if (!geoJson) {
      ElMessage.warning('地块边界数据不完整，请重新绘制后再提交。')
      return
    }

    const payload = {
      plotId: plotForm.plotId,
      plotNo: plotForm.plotNo,
      location: plotForm.location,
      area: plotForm.area,
      centerLng: plotForm.centerLng,
      centerLat: plotForm.centerLat,
      boundaryPoints: JSON.stringify(plotForm.boundaryPoints),
      geoJson,
      soilType: plotForm.soilType,
      fertilityLevel: plotForm.fertilityLevel,
      status: plotForm.status,
      fillColor: plotForm.fillColor,
      strokeColor: plotForm.strokeColor,
      fillOpacity: plotForm.fillOpacity,
      strokeOpacity: plotForm.strokeOpacity,
      strokeWeight: plotForm.strokeWeight,
      remark: buildPlotRemark(plotForm.remarkText, plotForm)
    }

    try {
      if (isEdit.value) {
        await updatePlot(payload)
        ElMessage.success('修改成功')
      } else {
        await addPlot(payload)
        ElMessage.success('新增成功')
      }

      dialogVisible.value = false
      getList()
    } catch (error: any) {
      ElMessage.error(error?.message || (isEdit.value ? '修改地块失败' : '新增地块失败'))
    }
  })
}

watch(
  () => plotForm.status,
  (status) => {
    const styles = getStatusStyle(status)
    if (['#67C23A', '#E6A23C', '#909399'].includes(plotForm.fillColor)) {
      plotForm.fillColor = styles.fillColor
    }
    if (['#3B8B1E', '#B87916', '#606266'].includes(plotForm.strokeColor)) {
      plotForm.strokeColor = styles.strokeColor
    }
  }
)



onMounted(async () => {
  await nextTick()
  getList()
})
</script>

<style lang="scss" scoped>
.farm-page {
  width: 100%;
}

.table-header {
  margin-bottom: 20px;
}

.table-header :deep(.el-form) {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
}

.table-header :deep(.el-form-item) {
  margin-bottom: 0;
}

.map-layout {
  display: flex;
  gap: 16px;
  height: 680px;
  max-height: 680px;
}

.plot-sidebar {
  width: 340px;
  display: flex;
  flex-direction: column;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  background: #fff;
  overflow: hidden;
}

.panel-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #ebeef5;
  font-size: 15px;
  font-weight: 600;
}

.plot-scrollbar {
  flex: 1;
  padding: 12px;
}

.plot-card {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 14px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.plot-card:hover,
.plot-card.active {
  border-color: #409eff;
  box-shadow: 0 8px 20px rgba(64, 158, 255, 0.12);
}

.plot-card-head {
  display: flex;
  justify-content: space-between;
  gap: 12px;
}

.plot-card-head p {
  margin: 6px 0 0;
  color: #606266;
  font-size: 13px;
}

.plot-card-metrics {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin: 12px 0;
  color: #606266;
  font-size: 13px;
}

.plot-card-actions {
  display: flex;
  gap: 12px;
}

.map-panel {
  position: relative;
  flex: 1;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
  background: #fff;
}

.map-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  padding: 14px 16px;
  border-bottom: 1px solid #ebeef5;
}

.toolbar-title {
  font-size: 16px;
  font-weight: 600;
}

.toolbar-desc {
  color: #909399;
  font-size: 13px;
  margin-top: 4px;
}

.map-toolbar-right {
  display: flex;
  gap: 8px;
}

.main-map {
  height: 620px;
}

.map-empty-mask {
  position: absolute;
  inset: 53px 0 0 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.88);
  pointer-events: none;
}

.editor-layout {
  display: flex;
  gap: 16px;
  min-height: 620px;
}

.editor-map-panel {
  flex: 1.4;
}

.editor-form-panel {
  width: 360px;
}

.style-card {
  padding: 16px;
  margin: 8px 0 20px;
  border-radius: 8px;
  background: #f8fafc;
  border: 1px solid #ebeef5;
}

.style-title {
  margin-bottom: 12px;
  font-size: 14px;
  font-weight: 600;
}

.map-metrics {
  display: grid;
  grid-template-columns: repeat(1, minmax(0, 1fr));
  gap: 10px;
  margin-bottom: 20px;
}

.metric-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  border-radius: 8px;
  background: #f8fafc;
  border: 1px solid #ebeef5;
}

.metric-item span {
  color: #606266;
}

.metric-item strong {
  color: #303133;
}

@media (max-width: 1200px) {
  .map-layout,
  .editor-layout {
    flex-direction: column;
  }

  .plot-sidebar,
  .editor-form-panel {
    width: 100%;
  }

  .main-map {
    height: 520px;
  }
}
</style>
