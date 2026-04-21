import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import Layout from '@/layout/index.vue'

/**
 * 基础固定路由：不需要权限即可访问
 */
export const constantRoutes: RouteRecordRaw[] = [
  {
    path: '/login',
    component: () => import('@/views/login/index.vue'),
    meta: { hidden: true, title: '登录' }
  },
  {
    path: '/register',
    component: () => import('@/views/login/register.vue'),
    meta: { hidden: true, title: '注册' }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '控制台首页', icon: 'Odometer', affix: true }
      }
    ]
  },
  {
    path: '/user',
    component: Layout,
    children: [
      {
        path: 'index',
        name: 'UserManagement',
        component: () => import('@/views/user/index.vue'),
        meta: { title: '用户与权限管理', icon: 'UserFilled' }
      }
    ]
  },
  {
    path: '/base',
    component: Layout,
    meta: { title: '基础数据管理', icon: 'DataAnalysis' },
    children: [
      {
        path: 'farm',
        name: 'FarmManagement',
        component: () => import('@/views/farm/index.vue'),
        meta: { title: '农场地块管理', icon: 'Location' }
      },
      {
        path: 'crop',
        name: 'CropManagement',
        component: () => import('@/views/farm/crop.vue'),
        meta: { title: '作物种类维护', icon: 'Grape' }
      }
    ]
  },
  {
    path: '/plant',
    component: Layout,
    children: [
      {
        path: 'index',
        name: 'PlantManagement',
        component: () => import('@/views/plant/index.vue'),
        meta: { title: '种植计划管理', icon: 'Calendar' }
      }
    ]
  },
  {
    path: '/input',
    component: Layout,
    meta: { title: '投入品管理', icon: 'Box' },
    children: [
      {
        path: 'catalog',
        name: 'InputCatalog',
        component: () => import('@/views/input/catalog.vue'),
        meta: { title: '投入品目录', icon: 'Memo' }
      },
      {
        path: 'inventory',
        name: 'InputInventory',
        component: () => import('@/views/input/inventory.vue'),
        meta: { title: '库存管理', icon: 'House' }
      },
      {
        path: 'usage',
        name: 'InputUsage',
        component: () => import('@/views/input/usage.vue'),
        meta: { title: '领用记录', icon: 'Notebook' }
      },
      {
        path: 'supplier',
        name: 'InputSupplier',
        component: () => import('@/views/input/supplier.vue'),
        meta: { title: '供应商管理', icon: 'Truck' }
      }
    ]
  },
  {
    path: '/task',
    component: Layout,
    children: [
      {
        path: 'index',
        name: 'TaskManagement',
        component: () => import('@/views/task/index.vue'),
        meta: { title: '任务协作管理', icon: 'Checked' }
      }
    ]
  },
  {
    path: '/trace',
    component: Layout,
    meta: { title: '溯源分析管理', icon: 'Connection' },
    children: [
      {
        path: 'record',
        name: 'TraceRecord',
        component: () => import('@/views/trace/index.vue'),
        meta: { title: '溯源记录', icon: 'Search' }
      },
      {
        path: 'report',
        name: 'TraceReport',
        component: () => import('@/views/trace/report.vue'),
        meta: { title: '溯源报告', icon: 'TrendCharts' }
      }
    ]
  },
  {
    path: '/system',
    component: Layout,
    meta: { title: '系统运维管理', icon: 'Setting' },
    children: [
      {
        path: 'file',
        name: 'FileManagement',
        component: () => import('@/views/system/file.vue'),
        meta: { title: '文件上传管理', icon: 'Files' }
      },
      {
        path: 'logs',
        name: 'SystemLogs',
        component: () => import('@/views/system/logs.vue'),
        meta: { title: '操作日志审计', icon: 'DocumentCopy' }
      },
      {
        path: 'settings',
        name: 'SystemSettings',
        component: () => import('@/views/system/settings.vue'),
        meta: { title: '系统全局配置', icon: 'Tools' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes: constantRoutes,
  scrollBehavior: () => ({ left: 0, top: 0 })
})

/**
 * 路由守卫：实现 JWT 鉴权校验
 */
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path === '/login') {
    // 已登录状态访问登录页，重定向到首页
    if (token) {
      next('/')
    } else {
      next()
    }
  } else {
    // 访问受限资源时，检查是否存在 Token
    if (!token) {
      next(`/login?redirect=${to.fullPath}`)
    } else {
      next()
    }
  }
})

export default router
