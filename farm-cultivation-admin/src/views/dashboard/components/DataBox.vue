<template>
  <div class="data-box" :style="boxStyle">
    <div v-if="isIcon" class="icon-wrapper" :style="{ backgroundColor: backgroundColor }">
      <el-icon :size="24" color="#fff"><component :is="iconComponent" /></el-icon>
    </div>
    <div class="info-wrapper">
      <div class="text">{{ text }}</div>
      <div class="value">{{ value }}</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

const props = withDefaults(defineProps<{
  icon?: string
  backgroundColor?: string
  text?: string
  value?: string | number
  isBorder?: boolean
  isIcon?: boolean
}>(), {
  isBorder: true,
  isIcon: true,
  backgroundColor: '#409EFF'
})

const iconComponent = computed(() => {
  if (!props.icon) return null
  return ElementPlusIconsVue[props.icon as keyof typeof ElementPlusIconsVue]
})

const boxStyle = computed(() => {
  return {
    border: props.isBorder ? '1px solid #f0f2f5' : 'none',
    padding: '10px'
  }
})
</script>

<style lang="scss" scoped>
.data-box {
  display: flex;
  align-items: center;
  border-radius: 4px;
  background-color: #fff;
  transition: all 0.3s;
  height: 100%;
  
  .icon-wrapper {
    width: 40px;
    height: 40px;
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 12px;
  }
  
  .info-wrapper {
    flex: 1;
    
    .text {
      font-size: 13px;
      color: #909399;
      margin-bottom: 4px;
    }
    
    .value {
      font-size: 18px;
      font-weight: bold;
      color: #303133;
    }
  }
}
</style>