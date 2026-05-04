<template>
  <div class="plot-map-canvas">
    <div ref="mapContainerRef" class="map-surface"></div>
    <div v-if="loading" class="map-mask">
      <el-icon class="is-loading" :size="26"><Loading /></el-icon>
      <p>地图加载中...</p>
    </div>
    <div v-else-if="errorMessage" class="map-mask error">
      <el-icon :size="36"><WarningFilled /></el-icon>
      <p>{{ errorMessage }}</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { loadAMap } from '@/utils/amap'
import { DEFAULT_MAP_CENTER, getPolygonPath, type PlotMapItem } from './plotMapShared'

const props = withDefaults(defineProps<{
  plots: PlotMapItem[]
  activePlotId?: number
  defaultCenter?: [number, number]
  showDefaultMarker?: boolean
  defaultMarkerTitle?: string
}>(), {
  defaultCenter: () => DEFAULT_MAP_CENTER,
  showDefaultMarker: false,
  defaultMarkerTitle: '农场地图预览'
})

const emit = defineEmits<{
  (e: 'plot-click', plot: PlotMapItem): void
}>()

const mapContainerRef = ref<HTMLElement | null>(null)
const loading = ref(true)
const errorMessage = ref('')

let AMapRef: any = null
let mapInstance: any = null
let defaultMarker: any = null
const polygons = new Map<number, any>()

const clearOverlays = () => {
  polygons.forEach((polygon) => mapInstance?.remove(polygon))
  polygons.clear()

  if (defaultMarker) {
    mapInstance?.remove(defaultMarker)
    defaultMarker = null
  }
}

const ensureDefaultMarker = () => {
  if (!mapInstance || !AMapRef || !props.showDefaultMarker) {
    return
  }

  defaultMarker = new AMapRef.Marker({
    position: props.defaultCenter,
    title: props.defaultMarkerTitle,
    label: {
      direction: 'top',
      offset: new AMapRef.Pixel(0, -8),
      content: `<div style="padding: 4px 8px; background: #fff; border-radius: 4px; border: 1px solid #dcdfe6;">${props.defaultMarkerTitle}</div>`
    }
  })

  mapInstance.add(defaultMarker)
}

const highlightActivePlot = () => {
  polygons.forEach((polygon, plotId) => {
    const plot = props.plots.find((item) => item.plotId === plotId)
    if (!plot) return

    polygon.setOptions({
      fillColor: plot.fillColor,
      strokeColor: plot.strokeColor,
      fillOpacity: props.activePlotId === plotId ? Math.min(plot.fillOpacity + 0.15, 0.9) : plot.fillOpacity,
      strokeOpacity: plot.strokeOpacity,
      strokeWeight: props.activePlotId === plotId ? plot.strokeWeight + 1 : plot.strokeWeight
    })
  })
}

const fitAllPlots = () => {
  if (!mapInstance) return

  if (!polygons.size) {
    mapInstance.setCenter(props.defaultCenter)
    mapInstance.setZoom(15)
    return
  }

  mapInstance.setFitView(Array.from(polygons.values()), false, [50, 50, 50, 50])
}

const focusPlot = (plotId?: number) => {
  if (!plotId || !mapInstance) return
  const polygon = polygons.get(plotId)
  if (polygon) {
    mapInstance.setFitView([polygon], false, [80, 80, 80, 80])
  }
}

const resetView = () => {
  if (!mapInstance) return
  if (polygons.size) fitAllPlots()
  else {
    mapInstance.setCenter(props.defaultCenter)
    mapInstance.setZoom(15)
  }
}

const renderOverlays = () => {
  if (!mapInstance || !AMapRef) return

  clearOverlays()

  props.plots.forEach((plot) => {
    if (!plot.plotId || plot.boundaryPoints.length < 3) return

    const polygon = new AMapRef.Polygon({
      path: getPolygonPath(plot.boundaryPoints),
      fillColor: plot.fillColor,
      strokeColor: plot.strokeColor,
      fillOpacity: plot.fillOpacity,
      strokeOpacity: plot.strokeOpacity,
      strokeWeight: plot.strokeWeight,
      bubble: true
    })

    polygon.on('click', () => emit('plot-click', plot))

    mapInstance.add(polygon)
    polygons.set(plot.plotId, polygon)
  })

  if (!polygons.size) {
    ensureDefaultMarker()
  }

  highlightActivePlot()
  fitAllPlots()
}

const initMap = async () => {
  if (!mapContainerRef.value || mapInstance) return

  loading.value = true
  errorMessage.value = ''

  try {
    AMapRef = await loadAMap(['AMap.Scale', 'AMap.ToolBar', 'AMap.MapType'])
    mapInstance = new AMapRef.Map(mapContainerRef.value, {
      center: props.defaultCenter,
      zoom: 15,
      viewMode: '3D',
      resizeEnable: true
    })

    mapInstance.addControl(new AMapRef.Scale())
    mapInstance.addControl(new AMapRef.ToolBar({ position: 'RB' }))
    mapInstance.addControl(new AMapRef.MapType({ position: 'RT' }))

    renderOverlays()
  } catch (error) {
    console.error('初始化地图画布失败:', error)
    errorMessage.value = error instanceof Error ? error.message : '地图初始化失败，请检查高德地图配置。'
  } finally {
    loading.value = false
  }
}

watch(() => props.plots, () => renderOverlays(), { deep: true })
watch(() => props.activePlotId, (plotId) => {
  highlightActivePlot()
  if (plotId) {
    focusPlot(plotId)
  }
})

onMounted(async () => {
  await nextTick()
  initMap()
})

onBeforeUnmount(() => {
  mapInstance?.destroy?.()
  mapInstance = null
})

defineExpose({
  fitAllPlots,
  focusPlot,
  resetView,
  renderOverlays
})
</script>

<style lang="scss" scoped>
.plot-map-canvas {
  position: relative;
  width: 100%;
  height: 100%;
  background-color: #f5f7fa;
}

.map-surface {
  width: 100%;
  height: 100%;
}

.map-mask {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: #606266;
  background: rgba(245, 247, 250, 0.92);
  text-align: center;
  padding: 16px;
}

.map-mask.error {
  color: #f56c6c;
}

.map-mask p {
  margin: 0;
  line-height: 1.6;
}
</style>
