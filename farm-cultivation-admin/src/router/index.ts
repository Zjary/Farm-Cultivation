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
    meta: { title: '用户与权限管理', icon: 'DataAnalysis' },
    children: [
      {
        path: 'index',
        name: 'UserManagement',
        component: () => import('@/views/user/index.vue'),
        meta: { title: '用户权限管理', icon: 'UserFilled' }
      },
      {
        path: 'menu/:userId',
        name: 'UserMenuPermission',
        component: () => import('@/views/user/menu-permission.vue'),
        meta: { title: '用户菜单权限', icon: 'Menu', hidden: true }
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
        meta: { title: '作物品种维护', icon: 'Grape' }
      },
      {
        path: 'employee',
        name: 'EmployeeManagement',
        component: () => import('@/views/user/index.vue'),
        meta: { title: '员工信息管理', icon: 'User' }
      }
    ]
  },
  {
    path: '/plant',
    component: Layout,
    redirect: '/plant/index',
    meta: { title: '种植计划', icon: 'Calendar' },
    children: [
      {
        path: 'index',
        name: 'PlantManagement',
        component: () => import('@/views/plant/index.vue'),
        meta: { title: '计划编制', icon: 'List' }
      },
      {
        path: 'audit',
        name: 'PlantPlanAudit',
        component: () => import('@/views/plant/audit.vue'),
        meta: { title: '计划审核', icon: 'CircleCheck' }
      },
      {
        path: 'change',
        name: 'PlantPlanChange',
        component: () => import('@/views/plant/change.vue'),
        meta: { title: '计划变更', icon: 'EditPen' }
      }
    ]
  },
  {
    path: '/input',
    component: Layout,
    meta: { title: '投入品管理', icon: 'Box' },
    children: [
      {
        path: 'category',
        name: 'InputCategory',
        component: () => import('@/views/input/category.vue'),
        meta: { title: '投入品分类', icon: 'Folder' }
      },
      {
        path: 'catalog',
        name: 'InputCatalog',
        component: () => import('@/views/input/catalog.vue'),
        meta: { title: '投入品目录', icon: 'Memo' }
      },
      {
        path: 'supplier',
        name: 'InputSupplier',
        component: () => import('@/views/input/supplier.vue'),
        meta: { title: '供应商管理', icon: 'Truck' }
      },
      {
        path: 'inventory',
        name: 'InputInventory',
        component: () => import('@/views/input/inventory.vue'),
        meta: { title: '库存管理', icon: 'House' }
      },
      {
        path: 'stock-record',
        name: 'StockRecord',
        component: () => import('@/views/input/stock-record.vue'),
        meta: { title: '库存流水', icon: 'Document' }
      },
      {
        path: 'usage-record',
        name: 'UsageRecord',
        component: () => import('@/views/input/usage.vue'),
        meta: { title: '使用记录', icon: 'Notebook' }
      }
    ]
  },
  {
    path: '/task',
    component: Layout,
    redirect: '/task/index',
    meta: { title: '任务协作', icon: 'Checked' },
    children: [
      {
        path: 'index',
        name: 'TaskManagement',
        component: () => import('@/views/task/index.vue'),
        meta: { title: '农事任务', icon: 'List' }
      },
      {
        path: 'execution',
        name: 'TaskExecution',
        component: () => import('@/views/task/execution.vue'),
        meta: { title: '执行反馈', icon: 'EditPen' }
      },
      {
        path: 'inspection',
        name: 'TaskInspection',
        component: () => import('@/views/task/inspection.vue'),
        meta: { title: '任务验收', icon: 'CircleCheck' }
      },
      {
        path: 'anomaly',
        name: 'TaskAnomaly',
        component: () => import('@/views/task/anomaly.vue'),
        meta: { title: '异常上报', icon: 'Warning' }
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