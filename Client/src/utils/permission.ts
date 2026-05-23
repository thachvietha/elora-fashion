import type { AppRoute } from '@/router/types'

/**
 * Kiểm tra user có quyền truy cập route hay không
 */
export function hasPermission(role: string, route: AppRoute.RowRoute) {
  if (!route.roles) {
    return true
  }

  // Không phân biệt hoa/thường để tránh lỗi role (VD: 'ADMIN' vs 'admin')
  return route.roles.some((r) => r.toUpperCase() === role.toUpperCase())
}

/**
 * Lọc route theo role
 */
export function filterRoutesByRole(routes: AppRoute.RowRoute[], role: string): AppRoute.RowRoute[] {
  const res: AppRoute.RowRoute[] = []

  routes.forEach((route) => {
    const tmp = { ...route }

    if (hasPermission(role, tmp)) {
      if (tmp.children) {
        tmp.children = filterRoutesByRole(tmp.children, role)
      }

      res.push(tmp)
    }
  })

  return res
}

/**
 * Lấy menu hiển thị sidebar
 * loại bỏ route hide
 */
export function getMenuRoutes(routes: AppRoute.RowRoute[]) {
  const menus: AppRoute.RowRoute[] = []

  routes.forEach((route) => {
    if (!route.hide) {
      const tmp = { ...route }

      if (tmp.children) {
        tmp.children = getMenuRoutes(tmp.children)
      }

      menus.push(tmp)
    }
  })

  return menus
}

/**
 * Kiểm tra user có quyền vào URL không
 */
export function canAccessRoute(role: string, routes: AppRoute.RowRoute[], path: string): boolean {
  for (const route of routes) {
    if (route.path === path) {
      if (!route.roles) return true

      // Không phân biệt hoa/thường
      return route.roles.some((r) => r.toUpperCase() === role.toUpperCase())
    }

    if (route.children) {
      const result = canAccessRoute(role, route.children, path)

      if (result) return true
    }
  }

  return false
}
