import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import Layout from '@/layout/index.vue'
import { useUserStore } from '@/store/user'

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
    path: '/trace/public',
    component: () => import('@/views/trace/public.vue'),
    meta: { hidden: true, title: '溯源公开详情' }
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
        meta: { title: '概况首页', icon: 'Odometer', affix: true, perms: 'dashboard:overview:list' }
      },
      {
        path: 'dashboard-board',
        name: 'DashboardBoard',
        component: () => import('@/views/dashboard/board.vue'),
        meta: { title: '数据看板', icon: 'DataAnalysis', perms: 'dashboard:board:list' }
      }
    ]
  },
  {
    path: '/user',
    component: Layout,
    meta: { title: '系统管理', icon: 'Setting' },
    children: [
      {
        path: 'person',
        name: 'PersonManagement',
        component: () => import('@/views/user/person.vue'),
        meta: { title: '人员统一维护', icon: 'User', perms: 'user:person:list' }
      },
      {
        path: 'index',
        name: 'UserManagement',
        component: () => import('@/views/user/index.vue'),
        meta: { title: '用户管理', icon: 'UserFilled', perms: 'system:user:list' }
      },
      {
        path: 'role',
        name: 'RoleManagement',
        component: () => import('@/views/user/role.vue'),
        meta: { title: '角色管理', icon: 'Avatar', perms: 'system:role:list' }
      },
      {
        path: 'menu',
        name: 'MenuManagement',
        component: () => import('@/views/user/menu.vue'),
        meta: { title: '菜单权限', icon: 'Menu', perms: 'system:menu:list' }
      },
      {
        path: 'menu/:userId',
        name: 'UserMenuPermission',
        component: () => import('@/views/user/menu-permission.vue'),
        meta: { title: '菜单权限', icon: 'Menu', hidden: true, perms: 'system:menu:list' }
      }
    ]
  },
  {
    path: '/base',
    component: Layout,
    meta: { title: '基础数据', icon: 'DataAnalysis' },
    children: [
      {
        path: 'farm',
        name: 'FarmManagement',
        component: () => import('@/views/farm/index.vue'),
        meta: { title: '地块管理', icon: 'Location', perms: 'base:plot:list' }
      },
      {
        path: 'crop',
        name: 'CropManagement',
        component: () => import('@/views/farm/crop.vue'),
        meta: { title: '作物品种', icon: 'Grape', perms: 'base:crop:list' }
      },
      {
        path: 'employee',
        name: 'EmployeeManagement',
        component: () => import('@/views/base/employee.vue'),
        meta: { title: '员工档案', icon: 'User', perms: 'base:employee:list' }
      }
    ]
  },
  {
    path: '/process',
    component: Layout,
    redirect: '/process/plan',
    meta: { title: '种植过程', icon: 'Calendar' },
    children: [
      {
        path: 'plan',
        name: 'PlantManagement',
        component: () => import('@/views/plant/index.vue'),
        meta: { title: '种植计划', icon: 'List', perms: 'plant:plan:list' }
      },
      {
        path: 'plan-audit',
        name: 'PlantPlanAudit',
        component: () => import('@/views/plant/audit.vue'),
        meta: { title: '计划审核', icon: 'CircleCheck', perms: 'plant:audit:list' }
      },
      {
        path: 'plan-change',
        name: 'PlantPlanChange',
        component: () => import('@/views/plant/change.vue'),
        meta: { title: '计划变更', icon: 'EditPen', perms: 'plant:change:list' }
      },
      {
        path: 'harvest',
        name: 'HarvestManagement',
        component: () => import('@/views/plant/harvest.vue'),
        meta: { title: '采收记录', icon: 'Box', perms: 'plant:harvest:list' }
      },
      {
        path: 'task',
        name: 'TaskManagement',
        component: () => import('@/views/task/index.vue'),
        meta: { title: '任务列表', icon: 'Checked', perms: 'task:info:list' }
      },
      {
        path: 'task-execution',
        name: 'TaskExecution',
        component: () => import('@/views/task/execution.vue'),
        meta: { title: '执行反馈', icon: 'EditPen', perms: 'task:execution:list' }
      },
      {
        path: 'task-inspection',
        name: 'TaskInspection',
        component: () => import('@/views/task/inspection.vue'),
        meta: { title: '任务验收', icon: 'CircleCheck', perms: 'task:inspection:list' }
      },
      {
        path: 'task-anomaly',
        name: 'TaskAnomaly',
        component: () => import('@/views/task/anomaly.vue'),
        meta: { title: '异常上报', icon: 'Warning', perms: 'task:anomaly:list' }
      },
      {
        path: 'input-product',
        name: 'InputProductWizard',
        component: () => import('@/views/input/product-wizard.vue'),
        meta: { title: '投入品快速录入', icon: 'Plus', perms: 'input:catalog:add' }
      },
      {
        path: 'input-catalog',
        name: 'InputCatalog',
        component: () => import('@/views/input/catalog.vue'),
        meta: { title: '投入品目录', icon: 'Memo', perms: 'input:catalog:list' }
      },
      {
        path: 'input-category',
        name: 'InputCategory',
        component: () => import('@/views/input/category.vue'),
        meta: { title: '投入品分类', icon: 'Menu', perms: 'input:category:list' }
      },
      {
        path: 'input-supplier',
        name: 'InputSupplier',
        component: () => import('@/views/input/supplier.vue'),
        meta: { title: '供应商管理', icon: 'Shop', perms: 'input:supplier:list' }
      },
      {
        path: 'input-inventory',
        name: 'InputInventory',
        component: () => import('@/views/input/inventory.vue'),
        meta: { title: '库存管理', icon: 'House', perms: 'input:inventory:list' }
      },
      {
        path: 'input-stock-record',
        name: 'StockRecord',
        component: () => import('@/views/input/stock-record.vue'),
        meta: { title: '出入库流水', icon: 'Document', perms: 'input:stockRecord:list' }
      },
      {
        path: 'input-usage-record',
        name: 'UsageRecord',
        component: () => import('@/views/input/usage.vue'),
        meta: { title: '使用记录', icon: 'Notebook', perms: 'input:usage:list' }
      },
      {
        path: 'attachments',
        name: 'ProcessAttachment',
        component: () => import('@/views/system/file.vue'),
        meta: { title: '附件管理', icon: 'Files', perms: 'file:file:list' }
      }
    ]
  },
  {
    path: '/trace',
    component: Layout,
    meta: { title: '质量溯源', icon: 'Connection' },
    children: [
      {
        path: 'generate',
        name: 'TraceGenerate',
        component: () => import('@/views/trace/generate.vue'),
        meta: { title: '溯源生成', icon: 'Connection', perms: 'trace:record:generate' }
      },
      {
        path: 'record',
        name: 'TraceRecord',
        component: () => import('@/views/trace/index.vue'),
        meta: { title: '溯源明细', icon: 'Search', perms: 'trace:record:list' }
      },
      {
        path: 'report',
        name: 'TraceReport',
        component: () => import('@/views/trace/report.vue'),
        meta: { title: '溯源报告', icon: 'TrendCharts', perms: 'trace:report:list' }
      }
    ]
  },
  {
    path: '/agent',
    component: Layout,
    meta: { title: 'AI助手', icon: 'ChatDotSquare' },
    children: [
      {
        path: 'chat',
        name: 'AgentChat',
        component: () => import('@/views/agent/index.vue'),
        meta: { title: '农小智对话', icon: 'ChatDotSquare', perms: 'agent:chat' }
      }
    ]
  },
  {
    path: '/system',
    component: Layout,
    meta: { title: '文件中心', icon: 'Files' },
    children: [
      {
        path: 'file',
        name: 'FileManagement',
        component: () => import('@/views/system/file.vue'),
        meta: { title: '附件管理', icon: 'Files', perms: 'file:file:list' }
      },
      {
        path: 'biz-link',
        name: 'BizLinkManagement',
        component: () => import('@/views/system/biz-link.vue'),
        meta: { title: '业务绑定查询', icon: 'Link', perms: 'file:bizLink:list' }
      },
      {
        path: 'logs',
        name: 'SystemLogs',
        component: () => import('@/views/system/logs.vue'),
        meta: { title: '操作日志审计', icon: 'DocumentCopy', hidden: true, perms: 'system:logs:list' }
      },
      {
        path: 'settings',
        name: 'SystemSettings',
        component: () => import('@/views/system/settings.vue'),
        meta: { title: '系统全局配置', icon: 'Tools', hidden: true, perms: 'system:settings:list' }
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
router.beforeEach(async (to, _from, next) => {
  if (to.path === '/trace/public') {
    next()
    return
  }
  const token = localStorage.getItem('token')
  if (to.path === '/login' || to.path === '/register') {
    if (token && to.path === '/login') {
      next('/')
    } else {
      next()
    }
  } else {
    // 访问受限资源时，检查是否存在 Token
    if (!token) {
      next(`/login?redirect=${to.fullPath}`)
    } else {
      const userStore = useUserStore()
      if (!userStore.roles.length) {
        try {
          await userStore.getInfo()
        } catch (error) {
          userStore.resetToken()
          next(`/login?redirect=${to.fullPath}`)
          return
        }
      }
      next()
    }
  }
})

export default router