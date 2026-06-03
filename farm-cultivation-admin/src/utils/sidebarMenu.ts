import type { RouteRecordRaw } from 'vue-router'
import { constantRoutes } from '@/router'

interface FlatRoute {
  path: string
  name?: string
  meta?: Record<string, unknown>
  componentKey?: string
}

const ICON_MAP: Record<string, string> = {
  system: 'Setting',
  user: 'User',
  peoples: 'Avatar',
  'tree-table': 'Menu',
  tree: 'Calendar',
  edit: 'List',
  table: 'DataAnalysis',
  chart: 'Location',
  job: 'Checked',
  list: 'List',
  shopping: 'Goods',
  documentation: 'Memo',
  eye: 'Connection',
  Odometer: 'Odometer',
  DataAnalysis: 'DataAnalysis',
  Setting: 'Setting',
  Menu: 'Menu',
  Calendar: 'Calendar',
  Goods: 'Goods',
  Connection: 'Connection'
}

function mapIcon(icon?: string) {
  if (!icon) {
    return 'Menu'
  }
  return ICON_MAP[icon] || icon
}

function joinPath(parentPath: string, routePath: string) {
  if (!routePath) {
    return parentPath || '/'
  }
  if (routePath.startsWith('/')) {
    return routePath
  }
  const base = parentPath.endsWith('/') ? parentPath.slice(0, -1) : parentPath
  return `${base}/${routePath}`.replace(/\/+/g, '/')
}

function normalizeComponentKey(component?: string) {
  if (!component) {
    return ''
  }
  return component.replace(/\\/g, '/').replace(/^\/+/, '').replace(/\/index$/, '').toLowerCase()
}

function pathToComponentKey(routePath: string) {
  return routePath.replace(/^\/+/, '').toLowerCase()
}

function flattenRoutes(routes: readonly RouteRecordRaw[], parentPath = ''): FlatRoute[] {
  const result: FlatRoute[] = []

  for (const route of routes) {
    if (route.meta?.hidden) {
      continue
    }

    const currentPath = route.path === '/' ? parentPath || '/' : joinPath(parentPath, route.path)

    if (route.children?.length) {
      for (const child of route.children) {
        if (child.meta?.hidden) {
          continue
        }
        const childPath = joinPath(currentPath === '/' ? '' : currentPath, child.path)
        result.push({
          path: childPath,
          name: child.name as string | undefined,
          meta: child.meta || {},
          componentKey: pathToComponentKey(childPath)
        })
      }
      result.push(...flattenRoutes(route.children, currentPath === '/' ? '' : currentPath))
    } else if (!route.redirect && route.meta?.title) {
      result.push({
        path: currentPath,
        name: route.name as string | undefined,
        meta: route.meta || {},
        componentKey: pathToComponentKey(currentPath)
      })
    }
  }

  return result
}

function sortByOrderNum(nodes: RouteRecordRaw[]) {
  nodes.sort((a, b) => Number(a.meta?.orderNum ?? 0) - Number(b.meta?.orderNum ?? 0))
  nodes.forEach((node) => {
    if (node.children?.length) {
      sortByOrderNum(node.children)
    }
  })
}

function isMenuVisible(menu: any) {
  return menu?.status !== '1' && menu?.visible !== '1' && menu?.menuType !== 'F'
}

/**
 * 将数据库菜单树转换为侧边栏路由。
 * 名称、图标、排序、启用/显示状态均以数据库为准。
 */
export function buildSidebarFromDbMenus(
  dbMenus: any[],
  staticRoutes: readonly RouteRecordRaw[] = constantRoutes
): RouteRecordRaw[] {
  if (!dbMenus?.length) {
    return []
  }

  const flatRoutes = flattenRoutes(staticRoutes)
  const permsToRoute = new Map<string, FlatRoute>()
  const componentToRoute = new Map<string, FlatRoute>()
  const pathToRoute = new Map<string, FlatRoute>()

  flatRoutes.forEach((route) => {
    const perms = route.meta?.perms
    if (perms) {
      permsToRoute.set(String(perms), route)
    }
    if (route.componentKey) {
      componentToRoute.set(route.componentKey, route)
    }
    if (route.path) {
      pathToRoute.set(route.path, route)
      pathToRoute.set(pathToComponentKey(route.path), route)
    }
  })

  function matchRoute(menu: any): FlatRoute | undefined {
    if (menu.perms) {
      const byPerms = permsToRoute.get(String(menu.perms))
      if (byPerms) {
        return byPerms
      }
    }

    const componentKey = normalizeComponentKey(menu.component)
    if (componentKey) {
      const byComponent = componentToRoute.get(componentKey)
      if (byComponent) {
        return byComponent
      }
      const suffix = componentKey.split('/').pop()
      if (suffix) {
        for (const [key, route] of componentToRoute.entries()) {
          if (key.endsWith(`/${suffix}`) || key === suffix) {
            return route
          }
        }
      }
    }

    if (menu.path) {
      const rawPath = String(menu.path)
      const normalized = rawPath.startsWith('/') ? rawPath : `/${rawPath}`
      const byPath = pathToRoute.get(normalized) || pathToRoute.get(pathToComponentKey(normalized))
      if (byPath) {
        return byPath
      }
    }

    return undefined
  }

  function convertMenu(menu: any): RouteRecordRaw | null {
    if (!isMenuVisible(menu)) {
      return null
    }

    const childNodes = (menu.children || [])
      .map(convertMenu)
      .filter(Boolean) as RouteRecordRaw[]

    sortByOrderNum(childNodes)

    if (menu.menuType === 'M') {
      if (!childNodes.length) {
        return null
      }
      return {
        path: menu.path && String(menu.path).startsWith('/')
          ? String(menu.path)
          : `/${menu.path || `dir-${menu.menuId}`}`,
        redirect: childNodes[0]?.path,
        meta: {
          menuId: menu.menuId,
          title: menu.menuName,
          icon: mapIcon(menu.icon),
          orderNum: menu.orderNum ?? 0
        },
        alwaysShow: true,
        children: childNodes
      }
    }

    const matched = matchRoute(menu)
    if (!matched) {
      return null
    }

    return {
      path: matched.path,
      name: matched.name,
      meta: {
        ...matched.meta,
        menuId: menu.menuId,
        title: menu.menuName,
        icon: mapIcon(menu.icon) || matched.meta?.icon,
        orderNum: menu.orderNum ?? 0,
        perms: menu.perms || matched.meta?.perms
      }
    }
  }

  const sidebar = dbMenus.map(convertMenu).filter(Boolean) as RouteRecordRaw[]
  sortByOrderNum(sidebar)
  return sidebar
}
