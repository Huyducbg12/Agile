import type { Router } from 'vue-router'
import { useAppStore, useRouteStore, useTabStore } from '@/store'
import { clearStoredAuthSession, getStoredAccessToken, getStoredUserInfo } from '@/utils/auth-session'
import { staticRoutes } from './routes.static'

const title = import.meta.env.VITE_APP_NAME
const ADMIN_PANEL_ROLES = ['QUAN_LY', 'NHAN_VIEN']
const CUSTOMER_ROLE = 'KHACH_HANG'

function isAdminPanelRole(roleCode?: string | null) {
  return !!roleCode && ADMIN_PANEL_ROLES.includes(roleCode)
}

function isCustomerRole(roleCode?: string | null) {
  return roleCode === CUSTOMER_ROLE
}

function isPublicHost() {
  const hostname = window.location.hostname
  return hostname !== 'localhost' && hostname !== '127.0.0.1'
}

function isLocalAdminHost() {
  return !isPublicHost()
}

function isCustomerRoute(to: any) {
  return to.matched.some((record: any) =>
    ['customer', 'customer-account'].includes(record.meta?.appArea),
  )
}

function isCustomerFacingRoute(to: any) {
  return isCustomerRoute(to) || to.name === 'login_customer'
}

function isCustomerProtectedRoute(to: any) {
  return to.matched.some((record: any) =>
    ['customer-account'].includes(record.meta?.appArea)
    || (record.meta?.appArea === 'customer' && record.meta?.requiresAuth),
  )
}

function isInternalRoute(to: any) {
  return staticRoutes.some((route) => {
    if (route.path === to.path) {
      return true
    }

    return route.path !== '/' && to.path.startsWith(`${route.path}/`)
  })
}

function resolveDefaultInternalPath(userInfo?: Entity.UserInformation | null) {
  const roles = Array.isArray(userInfo?.rolesCodes)
    ? userInfo.rolesCodes
    : userInfo?.rolesCodes
      ? [userInfo.rolesCodes]
      : []

  const preferredHomePath = import.meta.env.VITE_HOME_PATH || '/monitor/stats'
  const hasPreferredAccess = staticRoutes.some(route =>
    route.path === preferredHomePath && (!route.roles || route.roles.some(role => roles.includes(role))),
  )

  if (hasPreferredAccess) {
    return preferredHomePath
  }

  const firstAccessibleRoute = staticRoutes.find(route =>
    route.requiresAuth
    && !route.hide
    && (!route.roles || route.roles.some(role => roles.includes(role))),
  )

  return firstAccessibleRoute?.path || '/monitor/stats'
}

function resolveCustomerRedirectPath(queryRedirect: unknown) {
  return Array.isArray(queryRedirect) ? queryRedirect[0] : queryRedirect
}

export function setupRouterGuard(router: Router) {
  const appStore = useAppStore()
  const routeStore = useRouteStore()
  const tabStore = useTabStore()

  router.beforeEach(async (to, from, next) => {
    if (to.meta.href) {
      window.open(to.meta.href)
      next(false)
      return
    }
    appStore.showProgress && window.$loadingBar?.start()

    const accessToken = getStoredAccessToken()
    const userInfo = getStoredUserInfo<Entity.UserInformation>()
    const roleCode = userInfo?.roleCode || null
    const isLogin = Boolean(accessToken)
    const isCustomer = isCustomerRole(roleCode)
    const isInternalUser = isAdminPanelRole(roleCode)

    if (isLocalAdminHost() && isCustomerFacingRoute(to)) {
      next({
        path: isInternalUser ? resolveDefaultInternalPath(userInfo) : '/login-admin',
        replace: true,
      })
      return
    }

    if (isPublicHost() && (to.name === 'login_admin' || isInternalRoute(to))) {
      next({ path: '/', replace: true })
      return
    }

    if (isPublicHost() && to.path === '/login-admin') {
      next({ path: '/', replace: true })
      return
    }

    if (to.name === 'login_admin' && isInternalUser) {
      next({ path: resolveDefaultInternalPath(userInfo), replace: true })
      return
    }

    if (to.name === 'login_customer' && isCustomer) {
      const redirect = resolveCustomerRedirectPath(to.query.redirect)
      next({ path: (redirect as string) || '/tai-khoan/ho-so', replace: true })
      return
    }

    if (to.meta.requiresAuth === true && !isLogin) {
      const redirect = to.name === 'not-found' ? undefined : to.fullPath
      next({
        path: isCustomerProtectedRoute(to) ? '/dang-nhap' : '/login-admin',
        query: redirect ? { redirect } : undefined,
      })
      return
    }

    const roles = Array.isArray(userInfo?.rolesCodes)
      ? userInfo.rolesCodes
      : userInfo?.rolesCodes
        ? [userInfo.rolesCodes]
        : []

    if (to.meta.roles && !roles.some(role => to.meta.roles?.includes(role))) {
      if (isCustomer && isInternalRoute(to)) {
        next({ path: '/tai-khoan/ho-so', replace: true })
        return
      }

      if (isInternalUser && isCustomerProtectedRoute(to)) {
        next({ path: resolveDefaultInternalPath(userInfo), replace: true })
        return
      }

      next({ name: 'forbidden' })
      return
    }

    if (isLogin && isCustomer && to.path === '/login-admin') {
      next({ path: '/tai-khoan/ho-so', replace: true })
      return
    }

    if (isInternalRoute(to) && isLogin && isInternalUser && !routeStore.isInitAuthRoute) {
      try {
        await routeStore.initAuthRoute()
        if (to.name === 'not-found' || to.name === 'not-found-catch-all') {
          next({
            path: to.fullPath,
            replace: true,
            query: to.query,
            hash: to.hash,
          })
          return
        }
      }
      catch {
        clearStoredAuthSession()
        next({ path: '/login-admin' })
        return
      }
    }

    next()
  })

  router.beforeResolve((to) => {
    if (!to.meta.withoutTab && isInternalRoute(to)) {
      routeStore.setActiveMenu(to.meta.activeMenu ?? to.fullPath)
      tabStore.addTab(to)
      tabStore.setCurrentTab(to.fullPath as string)
    }
  })

  router.afterEach((to) => {
    document.title = `${to.meta.title} - ${title}`
    appStore.showProgress && window.$loadingBar?.finish()
  })
}
