<template>
  <div class="board-container">
    <el-row :gutter="16" class="board-row">
      <el-col :xs="24" :md="8">
        <el-card shadow="hover" class="summary-card">
          <template #header>数据看板</template>
          <div class="summary-value">{{ visibleMenuCount }}</div>
          <div class="summary-label">当前账号可访问菜单数</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="8">
        <el-card shadow="hover" class="summary-card">
          <template #header>当前角色</template>
          <div class="summary-value role-list">{{ roleText }}</div>
          <div class="summary-label">根据登录账号自动过滤侧边栏</div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="8">
        <el-card shadow="hover" class="summary-card">
          <template #header>快捷操作</template>
          <div class="summary-value">{{ shortcutMenus.length }}</div>
          <div class="summary-label">推荐入口</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" class="panel-card">
      <template #header>快捷入口</template>
      <div class="shortcut-grid">
        <el-button
          v-for="item in shortcutMenus"
          :key="item.path"
          type="primary"
          plain
          class="shortcut-item"
          @click="router.push(item.path)"
        >
          {{ item.title }}
        </el-button>
      </div>
    </el-card>

    <el-row :gutter="16" class="board-row">
      <el-col :xs="24" :lg="12">
        <el-card shadow="never" class="panel-card">
          <template #header>模块导航</template>
          <el-timeline>
            <el-timeline-item
              v-for="group in menuGroups"
              :key="group.title"
              :timestamp="group.title"
              placement="top"
            >
              <div class="group-tags">
                <el-tag
                  v-for="item in group.children"
                  :key="item.path"
                  class="group-tag"
                  @click="router.push(item.path)"
                >
                  {{ item.title }}
                </el-tag>
              </div>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="12">
        <el-card shadow="never" class="panel-card">
          <template #header>权限说明</template>
          <el-alert
            title="此页面用于集中展示当前账号的模块入口，接口地址与业务页面保持不变。"
            type="info"
            :closable="false"
            show-icon
          />
          <el-descriptions :column="1" border class="permission-desc">
            <el-descriptions-item label="账号名称">{{ userStore.name || '未命名用户' }}</el-descriptions-item>
            <el-descriptions-item label="角色标识">{{ roleText }}</el-descriptions-item>
            <el-descriptions-item label="权限数量">{{ userStore.permissions.length }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

type MenuEntry = {
  title: string
  path: string
}

const menuGroups = computed(() => {
  const groups: Array<{ title: string; children: MenuEntry[] }> = [
    {
      title: '工作台',
      children: [
        { title: '概况首页', path: '/dashboard' },
        { title: '数据看板', path: '/dashboard-board' }
      ]
    },
    {
      title: '基础数据',
      children: [
        { title: '地块管理', path: '/base/farm' },
        { title: '作物品种', path: '/base/crop' },
        { title: '员工档案', path: '/base/employee' }
      ]
    },
    {
      title: '种植计划',
      children: [
        { title: '种植计划', path: '/process/plan' },
        { title: '计划审核', path: '/process/plan-audit' },
        { title: '计划变更', path: '/process/plan-change' }
      ]
    },
    {
      title: '投入品管理',
      children: [
        { title: '投入品目录', path: '/process/input-catalog' },
        { title: '投入品分类', path: '/process/input-category' },
        { title: '供应商管理', path: '/process/input-supplier' },
        { title: '库存管理', path: '/process/input-inventory' },
        { title: '出入库流水', path: '/process/input-stock-record' },
        { title: '使用记录', path: '/process/input-usage-record' }
      ]
    },
    {
      title: '农事任务',
      children: [
        { title: '任务列表', path: '/process/task' },
        { title: '执行反馈', path: '/process/task-execution' },
        { title: '任务验收', path: '/process/task-inspection' },
        { title: '异常上报', path: '/process/task-anomaly' }
      ]
    },
    {
      title: '质量溯源',
      children: [
        { title: '溯源明细', path: '/trace/record' },
        { title: '溯源报告', path: '/trace/report' },
        { title: '溯源生成', path: '/trace/generate' }
      ]
    },
    {
      title: '文件中心',
      children: [
        { title: '附件管理', path: '/system/file' },
        { title: '业务绑定查询', path: '/system/biz-link' }
      ]
    },
    {
      title: '系统管理',
      children: [
        { title: '用户管理', path: '/user/index' },
        { title: '角色管理', path: '/user/role' },
        { title: '菜单权限', path: '/user/menu' },
        { title: '人员统一维护', path: '/user/person' }
      ]
    }
  ]

  if (userStore.permissions.includes('*:*:*')) {
    return groups
  }

  const menuPermissionMap: Record<string, string> = {
    '/dashboard': 'dashboard:overview:list',
    '/dashboard-board': 'dashboard:board:list',
    '/base/farm': 'base:plot:list',
    '/base/crop': 'base:crop:list',
    '/base/employee': 'base:employee:list',
    '/process/plan': 'plant:plan:list',
    '/process/plan-audit': 'plant:audit:list',
    '/process/plan-change': 'plant:change:list',
    '/process/input-catalog': 'input:catalog:list',
    '/process/input-category': 'input:category:list',
    '/process/input-supplier': 'input:supplier:list',
    '/process/input-inventory': 'input:inventory:list',
    '/process/input-stock-record': 'input:stockRecord:list',
    '/process/input-usage-record': 'input:usage:list',
    '/process/task': 'task:info:list',
    '/process/task-execution': 'task:execution:list',
    '/process/task-inspection': 'task:inspection:list',
    '/process/task-anomaly': 'task:anomaly:list',
    '/trace/record': 'trace:record:list',
    '/trace/report': 'trace:report:list',
    '/trace/generate': 'trace:record:generate',
    '/system/file': 'file:file:list',
    '/system/biz-link': 'file:bizLink:list',
    '/user/index': 'system:user:list',
    '/user/role': 'system:role:list',
    '/user/menu': 'system:menu:list',
    '/user/person': 'user:person:list'
  }

  return groups
    .map(group => ({
      ...group,
      children: group.children.filter(item => userStore.permissions.includes(menuPermissionMap[item.path]))
    }))
    .filter(group => group.children.length > 0)
})

const shortcutMenus = computed(() => menuGroups.value.flatMap(group => group.children).slice(0, 8))
const visibleMenuCount = computed(() => menuGroups.value.reduce((count, group) => count + group.children.length, 0))
const roleText = computed(() => userStore.roles.length ? userStore.roles.join(' / ') : '未识别')
</script>

<style lang="scss" scoped>
.board-container {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.board-row {
  margin: 0 !important;
}

.summary-card,
.panel-card {
  height: 100%;
  border-radius: 8px;
  border: 1px solid #ebeef5;
}

.summary-value {
  font-size: 28px;
  font-weight: 600;
  color: #303133;
  line-height: 1.4;
}

.summary-label {
  margin-top: 8px;
  color: #909399;
  font-size: 13px;
}

.role-list {
  font-size: 20px;
}

.shortcut-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: 12px;
}

.shortcut-item {
  width: 100%;
}

.group-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.group-tag {
  cursor: pointer;
}

.permission-desc {
  margin-top: 16px;
}
</style>
