<template>
  <el-card class="data-panel" shadow="hover" :body-style="{ padding: '15px' }">
    <template v-if="title" #header>
      <div class="panel-header">
        <span class="title">{{ title }}</span>
        <el-link v-if="link" type="primary" class="more" @click.prevent="goMore">{{ more || '更多' }}</el-link>
      </div>
    </template>
    <div class="panel-content">
      <slot />
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

const props = defineProps<{
  title?: string
  more?: string
  link?: string
}>()

const router = useRouter()

const goMore = () => {
  if (props.link) router.push(props.link)
}
</script>

<style lang="scss" scoped>
.data-panel {
  height: 100%;
  display: flex;
  flex-direction: column;
  border-radius: 8px;
  border: 1px solid #ebeef5;

  :deep(.el-card__header) {
    padding: 10px 15px;
    border-bottom: 1px solid #f0f2f5;
  }

  :deep(.el-card__body) {
    flex: 1;
    overflow: hidden;
  }
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;

  .title {
    font-size: 16px;
    font-weight: 700;
    color: #303133;
  }

  .more {
    font-size: 13px;
  }
}

.panel-content {
  height: 100%;
}
</style>
