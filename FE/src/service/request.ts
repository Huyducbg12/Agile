import axios from 'axios'
import { API_AUTH_REFRESH, VITE_BASE_URL_SERVER } from '@/constants/url'
import { clearStoredAuthSession, getStoredAccessToken, getStoredRefreshToken, getStoredUserInfo, syncAuthSession } from '@/utils/auth-session'
import { mapAuthUser } from '@/utils/token.helper'

const request = axios.create({
  baseURL: VITE_BASE_URL_SERVER,
})

let isRefreshing = false

type FailedRequest = {
  resolve: (token: string) => void
  reject: (error: any) => void
}

let failedQueue: FailedRequest[] = []

function isAuthRequest(url?: string) {
  if (!url) {
    return false
  }

  return url.includes('/api/v1/login') || url.includes('/api/v1/auth/refresh')
}

function isCustomerPath(pathname: string) {
  return (
    pathname === '/'
    || pathname.startsWith('/san-pham')
    || pathname.startsWith('/product-detail')
    || pathname.startsWith('/gioi-thieu')
    || pathname.startsWith('/gio-hang')
    || pathname.startsWith('/thanh-toan')
    || pathname.startsWith('/dang-nhap')
    || pathname.startsWith('/tai-khoan')
    || pathname.startsWith('/tra-cuu-don-hang')
    || pathname.startsWith('/dat-hang-thanh-cong')
  )
}

function resolveLoginPath() {
  const currentUser = getStoredUserInfo<Entity.UserInformation>()
  if (currentUser?.roleCode === 'KHACH_HANG' || isCustomerPath(window.location.pathname)) {
    return '/dang-nhap'
  }

  return '/login-admin'
}

function redirectToLogin() {
  const loginPath = resolveLoginPath()
  if (window.location.pathname !== loginPath) {
    window.location.replace(loginPath)
  }
}

function handleUnauthorizedExit() {
  clearStoredAuthSession()
  redirectToLogin()
}

const processQueue = (error: any, token: string | null = null) => {
  failedQueue.forEach(prom => {
    if (error) {
      prom.reject(error)
    }
    else {
      prom.resolve(token!)
    }
  })

  failedQueue = []
}

const refreshTokenRequest = async (): Promise<string> => {
  const refreshToken = getStoredRefreshToken()
  if (!refreshToken) {
    throw new Error('Missing refresh token')
  }

  const response = await axios.post(API_AUTH_REFRESH, { refreshToken })

  const newAccessToken = response.data.data.accessToken
  const newRefreshToken = response.data.data.refreshToken
  const nextUserInfo = response.data.data.user ? mapAuthUser(response.data.data.user) : undefined

  syncAuthSession(newAccessToken, newRefreshToken, nextUserInfo)

  return newAccessToken
}

request.interceptors.request.use((config) => {
  const accessToken = getStoredAccessToken()
  if (accessToken && !isAuthRequest(config.url)) {
    config.headers.Authorization = `Bearer ${accessToken}`
  }
  return config
})

request.interceptors.response.use(
  response => response,
  async (error) => {
    const originalRequest = error.config
    const requestUrl = originalRequest?.url as string | undefined

    if (error.response?.status === 401 && isAuthRequest(requestUrl)) {
      handleUnauthorizedExit()
      return Promise.reject(error)
    }

    if (
      error.response?.status === 401
      && !originalRequest?._retry
      && window.location.pathname !== '/login-admin'
      && !isAuthRequest(requestUrl)
    ) {
      originalRequest._retry = true

      if (!isRefreshing) {
        isRefreshing = true
        refreshTokenRequest()
          .then((newToken) => {
            processQueue(null, newToken)
            return newToken
          })
          .catch((err) => {
            handleUnauthorizedExit()
            processQueue(err, null)
            throw err
          })
          .finally(() => {
            isRefreshing = false
          })
      }

      return new Promise((resolve, reject) => {
        failedQueue.push({
          resolve: (token: string) => {
            originalRequest.headers.Authorization = `Bearer ${token}`
            resolve(request(originalRequest))
          },
          reject: (err) => {
            reject(err)
          },
        })
      })
    }

    if (error.response?.status === 403 && window.location.pathname !== '/login-admin') {
      window.location.href = '/error/403'
    }

    if (error.response?.status === 401) {
      handleUnauthorizedExit()
    }

    return Promise.reject(error)
  },
)

export default request
