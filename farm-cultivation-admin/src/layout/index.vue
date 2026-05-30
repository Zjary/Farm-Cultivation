<template>
  <el-container class="layout-container">
    <!-- Sidebar -->
    <el-aside :width="isCollapse ? '64px' : '210px'" class="aside">
      <div class="logo">
        <img src="/faviconv1.png" alt="Logo" />
        <span v-show="!isCollapse">耕种作业管理系统</span>
      </div>
      <el-menu
        :key="userStore.menuRevision"
        :default-active="activeMenu"
        class="el-menu-vertical"
        :collapse="isCollapse"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        router
      >
        <sidebar-item
          v-for="route in routes"
          :key="`${route.meta?.menuId || route.path}-${route.meta?.title}`"
          :item="route"
          :base-path="route.path"
        />
      </el-menu>
    </el-aside>

    <el-container>
      <!-- Header -->
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-icon" @click="toggleSidebar">
            <component :is="isCollapse ? 'Expand' : 'Fold'" />
          </el-icon>
          <breadcrumb />
        </div>
        <div class="header-right">
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png" />
              <span class="username">{{ userStore.name || 'Admin' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <!-- <el-dropdown-item command="profile">个人信息</el-dropdown-item> -->
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- Main Content -->
      <el-main class="main">
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>

      <!-- Footer -->
      <el-footer class="footer">
        Copyright © 2026 农场耕种作业管理系统. All Rights Reserved.
      </el-footer>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/store/user'
import { buildSidebarFromDbMenus } from '@/utils/sidebarMenu'
import SidebarItem from './components/SidebarItem.vue'
import Breadcrumb from './components/Breadcrumb.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)
const processMenuGroups = [
  {
    path: '/process-plan',
    meta: { title: '种植计划', icon: 'Calendar' },
    children: ['PlantManagement', 'PlantPlanAudit', 'PlantPlanChange']
  },
  {
    path: '/process-task',
    meta: { title: '农事任务', icon: 'Checked' },
    children: ['TaskManagement', 'TaskExecution', 'TaskInspection', 'TaskAnomaly']
  },
  {
    path: '/process-input',
    meta: { title: '投入品管理', icon: 'Goods' },
    children: ['InputProductWizard', 'InputCatalog', 'InputCategory', 'InputSupplier', 'InputInventory', 'StockRecord', 'UsageRecord']
  }
]

function normalizeChild(child: RouteRecordRaw, parentPath: string): RouteRecordRaw {
  return {
    ...child,
    path: child.path.startsWith('/') ? child.path : `${parentPath}/${child.path}`
  }
}

function buildSidebarRoutes(sourceRoutes: readonly RouteRecordRaw[]) {
  return sourceRoutes.flatMap((route) => {
    if (route.path === '/') {
      return [{
        path: '/workbench',
        redirect: '/dashboard',
        alwaysShow: true,
        meta: { title: '工作台', icon: 'Odometer' },
        children: (route.children || []).map(child => normalizeChild(child, ''))
      }]
    }

    if (route.path === '/user') {
      const userChildren = route.children || []
      const children = ['PersonManagement', 'UserManagement', 'RoleManagement', 'MenuManagement']
        .map(name => userChildren.find(child => child.name === name))
        .filter(Boolean)
        .map(child => normalizeChild(child as RouteRecordRaw, '/user'))

      return [{
        path: '/system-manage',
        redirect: children[0]?.path,
        meta: { title: '系统管理', icon: 'Setting' },
        children
      }]
    }

    if (route.path !== '/process') {
      return [route]
    }

    const processChildren = route.children || []

    return processMenuGroups.map((group) => {
      const children = processChildren
        .filter(child => group.children.includes(String(child.name)))
        .map(child => normalizeChild(child, '/process'))

      return {
        path: group.path,
        meta: group.meta,
        redirect: children[0]?.path,
        children
      }
    })
  })
}

function hasRoutePermission(route: RouteRecordRaw) {
  const requiredPerms = route.meta?.perms
  if (!requiredPerms) {
    return true
  }

  const userPermissions = userStore.permissions
  if (userPermissions.includes('*:*:*')) {
    return true
  }

  const perms = Array.isArray(requiredPerms) ? requiredPerms : [requiredPerms]
  return perms.some(permission => userPermissions.includes(String(permission)))
}

function filterSidebarRoutes(sourceRoutes: RouteRecordRaw[]): RouteRecordRaw[] {
  return sourceRoutes.reduce<RouteRecordRaw[]>((filteredRoutes, route) => {
    if (route.meta?.hidden) {
      return filteredRoutes
    }

    const children = filterSidebarRoutes(route.children || [])
    const routeAllowed = hasRoutePermission(route)
    const hasOriginalChildren = Boolean(route.children?.length)

    if (children.length) {
      filteredRoutes.push({ ...route, children })
    } else if (!hasOriginalChildren && routeAllowed) {
      filteredRoutes.push(route)
    }

    return filteredRoutes
  }, [])
}

const routes = computed(() => {
  const dbSidebar = buildSidebarFromDbMenus(userStore.menuTree)
  if (dbSidebar.length) {
    return dbSidebar
  }
  return filterSidebarRoutes(buildSidebarRoutes(router.options.routes))
})
const activeMenu = computed(() => route.path)

const toggleSidebar = () => {
  isCollapse.value = !isCollapse.value
}

const handleCommand = (command: string) => {
  if (command === 'logout') {
    userStore.logout().then(() => {
      router.push('/login')
    })
  } else if (command === 'profile') {
    router.push('/profile')
  }
}
</script>

<style lang="scss" scoped>
.layout-container {
  height: 100vh;

  .aside {
    background-color: #304156;
    transition: width 0.3s;
    overflow-x: hidden;

    .logo {
      height: 60px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
      font-weight: bold;
      background-color: #2b2f3a;

      img {
        width: 40px;
        margin-right: 10px;
      }
      span {
        white-space: nowrap;
      }
    }

    .el-menu-vertical {
      border-right: none;
    }
  }

  .header {
    background-color: #fff;
    border-bottom: 1px solid #dcdfe6;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 20px;

    .header-left {
      display: flex;
      align-items: center;

      .collapse-icon {
        font-size: 20px;
        cursor: pointer;
        margin-right: 20px;
      }
    }

    .header-right {
      .user-info {
        display: flex;
        align-items: center;
        cursor: pointer;

        .username {
          margin: 0 8px;
          font-size: 14px;
        }
      }
    }
  }

  .main {
    background-color: #f0f2f5;
    padding: 20px;
  }

  .footer {
    height: 40px !important;
    line-height: 40px;
    text-align: center;
    color: #909399;
    font-size: 12px;
    border-top: 1px solid #dcdfe6;
  }
}

/* fade-transform transition */
.fade-transform-leave-active,
.fade-transform-enter-active {
  transition: all 0.5s;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(30px);
}
</style>