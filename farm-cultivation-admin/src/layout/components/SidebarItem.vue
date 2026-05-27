<template>
  <template v-if="!item.hidden && !(item.meta && item.meta.hidden)">
    <!-- Single Menu Item (no children or one hidden child) -->
    <template v-if="hasOneShowingChild(item.children, item) && (!onlyOneChild.children || onlyOneChild.noShowingChildren) && !item.alwaysShow">
      <el-menu-item :index="resolvePath(onlyOneChild.path)" v-if="onlyOneChild.meta">
        <el-icon v-if="onlyOneChild.meta.icon || (item.meta && item.meta.icon)">
          <component :is="onlyOneChild.meta.icon || (item.meta && item.meta.icon)" />
        </el-icon>
        <template #title>{{ onlyOneChild.meta.title }}</template>
      </el-menu-item>
    </template>

    <!-- Submenu Item -->
    <el-sub-menu v-else :index="resolvePath(item.path)" popper-append-to-body>
      <template #title>
        <el-icon v-if="item.meta && item.meta.icon">
          <component :is="item.meta.icon" />
        </el-icon>
        <span v-if="item.meta && item.meta.title">{{ item.meta.title }}</span>
      </template>
      <sidebar-item
        v-for="child in item.children"
        :key="`${child.meta?.menuId || child.path}-${child.meta?.title}`"
        :is-nest="true"
        :item="child"
        :base-path="resolvePath(child.path)"
        class="nest-menu"
      />
    </el-sub-menu>
  </template>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import path from 'path-browserify'

const props = defineProps({
  item: {
    type: Object,
    required: true
  },
  basePath: {
    type: String,
    default: ''
  }
})

const onlyOneChild = ref<any>(null)

function hasOneShowingChild(children = [], parent: any) {
  const showingChildren = children.filter((item: any) => {
    if (item.hidden || (item.meta && item.meta.hidden)) {
      return false
    } else {
      onlyOneChild.value = item
      return true
    }
  })

  if (showingChildren.length === 1) {
    return true
  }

  if (showingChildren.length === 0) {
    onlyOneChild.value = { ...parent, path: '', noShowingChildren: true }
    return true
  }

  return false
}

function resolvePath(routePath: string) {
  if (/^(https?:|mailto:|tel:)/.test(routePath)) {
    return routePath
  }
  if (props.basePath) {
    return path.resolve(props.basePath, routePath)
  }
  if (routePath && !routePath.startsWith('/')) {
    return '/' + routePath
  }
  return routePath
}
</script>