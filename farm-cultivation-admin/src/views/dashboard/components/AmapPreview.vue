<template>
  <div class="amap-preview">
    <PlotMapCanvas
      class="map-canvas"
      :plots="plots"
      :show-default-marker="true"
      default-marker-title="农场地图预览"
    />
    <div v-if="loading" class="map-mask">
      <el-icon class="is-loading" :size="28"><Loading /></el-icon>
      <p>高德地图加载中...</p>
    </div>
    <div v-else-if="errorMessage" class="map-mask error">
      <el-icon :size="40"><WarningFilled /></el-icon>
      <p>{{ errorMessage }}</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { listPlot } from '@/api/base'
import PlotMapCanvas from '@/components/plot-map/PlotMapCanvas.vue'
import { normalizePlotItem, type PlotMapItem } from '@/components/plot-map/plotMapShared'

const loading = ref(true)
const errorMessage = ref('')
const plots = ref<PlotMapItem[]>([])

const loadPlots = async () => {
  loading.value = true
  errorMessage.value = ''

  try {
    const res: any = await listPlot({ pageNum: 1, pageSize: 200 })
    const records = Array.isArray(res.rows) ? res.rows : []
    plots.value = records.map(normalizePlotItem)
  } catch (error) {
    console.error('加载首页地图地块失败:', error)
    errorMessage.value = error instanceof Error ? error.message : '地块地图数据加载失败。'
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadPlots()
})
</script>

<style lang="scss" scoped>
.amap-preview {
  position: relative;
  width: 100%;
  height: 100%;
  background-color: #f5f7fa;
}

.map-canvas {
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
  max-width: 360px;
}
</style>
