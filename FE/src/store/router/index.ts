import type { MenuOption } from 'naive-ui'
import { USER_INFO_STORAGE_KEY } from '@/constants/storageKey'
import { router } from '@/router'
import { staticRoutes } from '@/router/routes.static'
import { localStorageAction } from '@/utils'
import { $t } from '@/utils'
import { createMenus, createRoutes, generateCacheRoutes } from './helper'

interface RoutesStatus {
  isInitAuthRoute: boolean
  menus: MenuOption[]
  rowRoutes: AppRoute.RowRoute[]
  activeMenu: string | null
  cacheRoutes: string[]
}

function filterRoutesByRoles(routes: AppRoute.RowRoute[], rolesCodes: string[] = []) {
  if (rolesCodes.includes('QUAN_LY')) {
    return routes
  }

  return routes.filter((route) => {
    if (!route.roles || route.roles.length === 0) {
      return true
    }

    return route.roles.some(role => rolesCodes.includes(role))
  })
}

export const useRouteStore = defineStore('route-store', {
  state: (): RoutesStatus => {
    return {
      isInitAuthRoute: false,
      activeMenu: null,
      menus: [],
      rowRoutes: [],
      cacheRoutes: [],
    }
  },
  actions: {
    resetRouteStore() {
      this.resetRoutes()
      this.$reset()
    },
    resetRoutes() {
      if (router.hasRoute('appRoot'))
        router.removeRoute('appRoot')
    },
    setActiveMenu(key: string) {
      this.activeMenu = key
    },

    async initRouteInfo() {
      this.rowRoutes = staticRoutes

      const userInfo = localStorageAction.get(USER_INFO_STORAGE_KEY)
      const rolesCodes = Array.isArray(userInfo?.rolesCodes) ? userInfo.rolesCodes : []

      return filterRoutesByRoles(staticRoutes, rolesCodes)
    },
    async initAuthRoute() {
      this.isInitAuthRoute = false

      try {
        const rowRoutes = await this.initRouteInfo()
        if (!rowRoutes) {
          const error = new Error('Failed to get route information')
          window.$message.error($t('app.getRouteError'))
          throw error
        }

        this.rowRoutes = rowRoutes

        if (router.hasRoute('appRoot')) {
          router.removeRoute('appRoot')
        }

        const routes = createRoutes(rowRoutes)
        router.addRoute(routes)

        this.menus = createMenus(rowRoutes)
        this.cacheRoutes = generateCacheRoutes(rowRoutes)
        this.isInitAuthRoute = true
      }
      catch (error) {
        this.isInitAuthRoute = false
        throw error
      }
    },
  },
})
