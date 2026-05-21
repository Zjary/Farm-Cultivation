<template>
  <div class="plot-editor-map">
    <div class="editor-map-toolbar">
      <div class="editor-actions">
        <el-button type="primary" @click="startPolygonDraw">绘制边界</el-button>
        <el-button @click="enablePolygonEdit">编辑边界</el-button>
        <el-button @click="finishPolygonEdit">完成编辑</el-button>
        <el-button type="danger" plain @click="clearPolygon()">清空边界</el-button>
      </div>
    </div>

    <div ref="mapRef" class="dialog-map"></div>

    <el-alert
      class="map-tip"
      title="当前版本使用正式字段保存边界与样式，刷新后可在页面中直接回显。"
      type="info"
      :closable="false"
      show-icon
    />
  </div>
</template>

<script setup lang="ts">
import { ElMessage } from 'element-plus'
import { nextTick, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import { loadAMap } from '@/utils/amap'
import { DEFAULT_MAP_CENTER, getPolygonPath, type BoundaryPoint, type PlotMapItem } from './plotMapShared'

const props = withDefaults(defineProps<{
  modelValue: PlotMapItem
  defaultCenter?: [number, number]
}>(), {
  defaultCenter: () => DEFAULT_MAP_CENTER
})

const emit = defineEmits<{
  (e: 'update:modelValue', value: PlotMapItem): void
}>()

const mapRef = ref<HTMLElement | null>(null)
const localPlot = reactive<PlotMapItem>({
  ...props.modelValue,
  boundaryPoints: [...props.modelValue.boundaryPoints]
})

let updatingFromParent = false
let updatingFromUser = false
let AMapRef: any = null
let mapInstance: any = null
let mouseTool: any = null
let polygon: any = null
let polygonEditor: any = null
let geocoder: any = null

const clonePlot = (source: PlotMapItem): PlotMapItem => ({
  ...source,
  boundaryPoints: [...source.boundaryPoints]
})

const applyPlot = (source: PlotMapItem) => {
  localPlot.plotId = source.plotId
  localPlot.plotNo = source.plotNo
  localPlot.location = source.location
  localPlot.area = source.area
  localPlot.soilType = source.soilType
  localPlot.fertilityLevel = source.fertilityLevel
  localPlot.status = source.status
  localPlot.remark = source.remark
  localPlot.remarkText = source.remarkText
  localPlot.centerLng = source.centerLng
  localPlot.centerLat = source.centerLat
  localPlot.fillColor = source.fillColor
  localPlot.strokeColor = source.strokeColor
  localPlot.fillOpacity = source.fillOpacity
  localPlot.strokeOpacity = source.strokeOpacity
  localPlot.strokeWeight = source.strokeWeight
  localPlot.boundaryPoints = [...source.boundaryPoints]
}

const emitPlotChange = () => {
  updatingFromUser = true
  emit('update:modelValue', clonePlot(localPlot))
  nextTick(() => {
    updatingFromUser = false
  })
}

const closePolygonEditor = () => {
  polygonEditor?.close?.()
  polygonEditor = null
}

const clearPolygon = (shouldEmit = true) => {
  closePolygonEditor()

  if (polygon) {
    mapInstance?.remove(polygon)
    polygon = null
  }

  localPlot.boundaryPoints = []
  localPlot.centerLng = undefined
  localPlot.centerLat = undefined
  localPlot.area = 0

  if (shouldEmit) {
    emitPlotChange()
  }
}

const getMapAreaMu = (points: BoundaryPoint[]) => {
  if (!points.length || !AMapRef?.GeometryUtil) {
    return 0
  }

  const squareMeters = AMapRef.GeometryUtil.ringArea(getPolygonPath(points))
  return squareMeters / 666.6667
}

const getPolygonCenter = (points: BoundaryPoint[]) => {
  if (!points.length) {
    return { centerLng: undefined, centerLat: undefined }
  }

  const lng = points.reduce((sum, item) => sum + item.lng, 0) / points.length
  const lat = points.reduce((sum, item) => sum + item.lat, 0) / points.length

  return {
    centerLng: Number(lng.toFixed(6)),
    centerLat: Number(lat.toFixed(6))
  }
}

const getNormalizedPolygonPoints = () => {
  if (!polygon) {
    return []
  }

  return (polygon.getPath?.() || [])
    .map((item: any) => ({
      lng: Number(item.lng ?? item.getLng?.()),
      lat: Number(item.lat ?? item.getLat?.())
    }))
    .filter((item: BoundaryPoint) => Number.isFinite(item.lng) && Number.isFinite(item.lat))
}

const syncPolygonStyle = () => {
  if (!polygon) return

  polygon.setOptions({
    fillColor: localPlot.fillColor,
    strokeColor: localPlot.strokeColor,
    fillOpacity: localPlot.fillOpacity,
    strokeOpacity: localPlot.strokeOpacity,
    strokeWeight: localPlot.strokeWeight
  })
}

const syncFormByPolygon = () => {
  const points = getNormalizedPolygonPoints()
  localPlot.boundaryPoints = points

  const center = getPolygonCenter(points)
  localPlot.centerLng = center.centerLng
  localPlot.centerLat = center.centerLat

  if (points.length >= 3) {
    localPlot.area = Number(getMapAreaMu(points).toFixed(2))
  }

  if (!updatingFromParent) {
    emitPlotChange()
  }
}

const mountPolygon = (points: BoundaryPoint[], shouldSyncForm = true) => {
  if (!mapInstance || !AMapRef) return

  if (polygon) {
    mapInstance.remove(polygon)
  }

  polygon = new AMapRef.Polygon({
    path: getPolygonPath(points),
    bubble: true
  })

  syncPolygonStyle()
  mapInstance.add(polygon)
  mapInstance.setFitView([polygon], false, [60, 60, 60, 60])

  if (shouldSyncForm) {
    syncFormByPolygon()
  }
}

const locateMapCenter = () => {
  if (!mapInstance) return

  if (localPlot.boundaryPoints.length >= 3) {
    mountPolygon(localPlot.boundaryPoints, false)  // 不同步表单，避免循环更新
  } else if (localPlot.centerLng && localPlot.centerLat) {
    mapInstance.setCenter([localPlot.centerLng, localPlot.centerLat])
    mapInstance.setZoom(17)
  } else {
    mapInstance.setCenter(props.defaultCenter)
    mapInstance.setZoom(15)
  }
}

const startPolygonDraw = () => {
  if (!mapInstance || !AMapRef) return

  closePolygonEditor()
  clearPolygon(false)
  mouseTool = new AMapRef.MouseTool(mapInstance)
  mouseTool.polygon({
    fillColor: localPlot.fillColor,
    strokeColor: localPlot.strokeColor,
    fillOpacity: localPlot.fillOpacity,
    strokeOpacity: localPlot.strokeOpacity,
    strokeWeight: localPlot.strokeWeight
  })

  mouseTool.on('draw', (event: any) => {
    polygon = event.obj
    syncPolygonStyle()
    syncFormByPolygon()
    mapInstance.setFitView([polygon], false, [60, 60, 60, 60])
    mouseTool.close(false)
  })
}

const enablePolygonEdit = () => {
  if (!polygon || !mapInstance || !AMapRef) {
    ElMessage.warning('请先绘制地块边界。')
    return
  }

  closePolygonEditor()
  polygonEditor = new AMapRef.PolygonEditor(mapInstance, polygon)
  polygonEditor.open()
}

const finishPolygonEdit = () => {
  closePolygonEditor()
  syncFormByPolygon()
}

const locateByLocation = () => {
  if (!geocoder || !localPlot.location) {
    ElMessage.warning('请输入位置后再定位。')
    return
  }

  geocoder.getLocation(localPlot.location, (status: string, result: any) => {
    if (status === 'complete' && result.geocodes?.length) {
      const location = result.geocodes[0].location
      const lng = Number(location?.lng ?? location?.getLng?.())
      const lat = Number(location?.lat ?? location?.getLat?.())
      if (Number.isFinite(lng) && Number.isFinite(lat)) {
        localPlot.centerLng = Number(lng.toFixed(6))
        localPlot.centerLat = Number(lat.toFixed(6))
      }
      mapInstance?.setCenter(location)
      mapInstance?.setZoom(17)
      if (!updatingFromParent) {
        emitPlotChange()
      }
      return
    }

    ElMessage.warning('未找到对应位置，请尝试更具体的地点名称。')
  })
}

const initMap = async () => {
  if (!mapRef.value || mapInstance) return

  AMapRef = await loadAMap([
    'AMap.Scale',
    'AMap.ToolBar',
    'AMap.MapType',
    'AMap.Geocoder',
    'AMap.MouseTool',
    'AMap.PolygonEditor',
    'AMap.GeometryUtil'
  ])

  mapInstance = new AMapRef.Map(mapRef.value, {
    center: props.defaultCenter,
    zoom: 15,
    viewMode: '3D',
    resizeEnable: true
  })

  mapInstance.addControl(new AMapRef.Scale())
  mapInstance.addControl(new AMapRef.ToolBar({ position: 'RB' }))
  mapInstance.addControl(new AMapRef.MapType({ position: 'RT' }))
  mouseTool = new AMapRef.MouseTool(mapInstance)
  geocoder = new AMapRef.Geocoder()

  locateMapCenter()
}

watch(
  () => props.modelValue,
  async (value) => {
    if (updatingFromUser) {
      return
    }

    updatingFromParent = true
    applyPlot(value)

    await nextTick()

    if (!mapInstance) {
      updatingFromParent = false
      return
    }

    if (localPlot.boundaryPoints.length >= 3) {
      mountPolygon(localPlot.boundaryPoints, false)
    } else {
      clearPolygon(false)
      locateMapCenter()
    }

    updatingFromParent = false
  },
  { deep: true }
)

watch(
  () => [localPlot.fillColor, localPlot.strokeColor, localPlot.fillOpacity, localPlot.strokeOpacity, localPlot.strokeWeight],
  () => {
    if (updatingFromParent) return

    updatingFromUser = true
    syncPolygonStyle()
    emitPlotChange()
    nextTick(() => {
      updatingFromUser = false
    })
  }
)

onMounted(async () => {
  await nextTick()
  initMap()
})

onBeforeUnmount(() => {
  closePolygonEditor()
  mapInstance?.destroy?.()
  mapInstance = null
})

defineExpose({
  startPolygonDraw,
  enablePolygonEdit,
  finishPolygonEdit,
  clearPolygon,
  locateByLocation
})
</script>

<style lang="scss" scoped>
.plot-editor-map {
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-width: 0;
}

.editor-map-toolbar {
  display: flex;
  gap: 12px;
  align-items: flex-start;
  padding: 14px;
  border: 1px solid #ebeef5;
  border-radius: 14px;
  background: linear-gradient(135deg, #ffffff 0%, #f8fbf7 100%);
}

.editor-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.editor-actions :deep(.el-button) {
  margin-left: 0;
}

.dialog-map {
  flex: 1;
  min-height: 0;
  border: 1px solid #ebeef5;
  border-radius: 14px;
  overflow: hidden;
  box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.35);
}

.map-tip {
  flex: 0 0 auto;
  border-radius: 12px;
}

@media (max-width: 1200px) {
  .editor-map-toolbar {
    flex-direction: column;
  }

  .editor-actions {
    width: 100%;
    justify-content: flex-start;
  }
}

@media (max-width: 980px) {
  .dialog-map {
    min-height: 460px;
  }
}
</style>
