import { router } from '@/router'
import { local } from '@/utils'
import { useRouteStore } from './router'
import { useTabStore } from './tab'
import { clearStoredAuthSession, getStoredAccessToken, getStoredUserInfo, syncAuthSession } from '@/utils/auth-session'
import { defineStore } from 'pinia'
import { unref } from 'vue'

interface AuthStatus {
  userInfo: Api.Login.Info | null
  token: string
  userInfoDatn: Entity.UserInformation | null
}

export const useAuthStore = defineStore('auth-store', {
  state: (): AuthStatus => {
    const legacyUserInfo = local.get('userInfo')
    return {
      userInfo: legacyUserInfo,
      token: getStoredAccessToken(),
      userInfoDatn: getStoredUserInfo() || legacyUserInfo?.userInfo || null,
    }
  },
  getters: {
    isLogin(state) {
      return Boolean(state.token)
    },
  },
  actions: {
    async logout() {
      const route = unref(router.currentRoute)
      const isCustomerRole = this.userInfoDatn?.roleCode === 'KHACH_HANG'
      this.clearAuthStorage()

      const routeStore = useRouteStore()
      routeStore.resetRouteStore()

      const tabStore = useTabStore()
      tabStore.clearAllTabs()

      this.$reset()

      if (route.meta.requiresAuth) {
        router.push({
          name: isCustomerRole ? 'login_customer' : 'login_admin',
        })
      }
    },

    clearAuthStorage() {
      clearStoredAuthSession()
    },

    async login(userInfo: Entity.UserInformation, accessToken: string, refreshToken: string) {
      try {
        const dataStorage: Api.Login.Info = {
          userInfo,
          accessToken,
          refreshToken,
        }

        await this.handleLoginInfo(dataStorage)
      }
      catch (e) {
        console.warn('[Login Error]:', e)
      }
    },

    async handleLoginInfo(data: Api.Login.Info) {
      syncAuthSession(data.accessToken, data.refreshToken, data.userInfo)
      local.set('userInfo', data)

      this.token = data.accessToken
      this.userInfo = data
      this.userInfoDatn = data.userInfo

      const routeStore = useRouteStore()
      await routeStore.initAuthRoute()
    },
  },
})
