<template>
  <div
    class="data-box"
    :class="{ 'is-plain': !isBorder, 'is-text': !isIcon }"
    :style="accentStyle"
  >
    <div v-if="isIcon" class="icon-wrap" :style="{ backgroundColor: backgroundColor || '#409EFF' }">
      <el-icon :size="20" color="#fff">
        <component :is="iconComponent" />
      </el-icon>
    </div>
    <div class="meta">
      <div class="label">{{ text }}</div>
      <div class="value" :style="!isIcon ? { color: backgroundColor } : undefined">{{ value }}</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

const props = withDefaults(
  defineProps<{
    icon?: string
    backgroundColor?: string
    text?: string
    value?: string | number
    isBorder?: boolean
    isIcon?: boolean
  }>(),
  {
    isBorder: true,
    isIcon: true
  }
)

const iconComponent = computed(() => {
  const name = props.icon
  if (!name) return ElementPlusIconsVue.Box
  return (ElementPlusIconsVue as Record<string, unknown>)[name] ?? ElementPlusIconsVue.Box
})

const accentStyle = computed(() => {
  if (!props.isIcon && props.backgroundColor) {
    return { borderLeftColor: props.backgroundColor }
  }
  return undefined
})
</script>

<style lang="scss" scoped>
.data-box {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  border-radius: 8px;
  background: #fafafa;
  min-height: 56px;
  width: 100%;
  box-sizing: border-box;

  &.is-plain {
    background: transparent;
    padding: 6px 0;
    min-height: auto;
    border-left: 4px solid transparent;
    padding-left: 10px;
    border-radius: 0;
  }

  &.is-text .meta {
    flex-direction: row;
    justify-content: space-between;
    align-items: center;
    width: 100%;
    gap: 8px;
  }
}

.icon-wrap {
  flex-shrink: 0;
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.meta {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.label {
  font-size: 13px;
  color: #909399;
  line-height: 1.2;
}

.value {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  line-height: 1.2;
}
</style>
