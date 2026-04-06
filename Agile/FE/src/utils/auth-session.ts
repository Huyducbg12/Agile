import { ACCESS_TOKEN_STORAGE_KEY, REFRESH_TOKEN_STORAGE_KEY, USER_INFO_STORAGE_KEY } from '@/constants/storageKey'
import { local } from './storage'
import { localStorageAction } from './storage.helper'

export function getStoredAccessToken(): string {
  return localStorageAction.get(ACCESS_TOKEN_STORAGE_KEY) || local.get('accessToken') || ''
}

export function getStoredRefreshToken(): string {
  return localStorageAction.get(REFRESH_TOKEN_STORAGE_KEY) || local.get('refreshToken') || ''
}

export function getStoredUserInfo<T = any>(): T | null {
  const userInfo = localStorageAction.get(USER_INFO_STORAGE_KEY)
  if (userInfo) {
    return userInfo as T
  }

  const legacyLoginInfo = local.get('userInfo') as { userInfo?: T } | null
  return legacyLoginInfo?.userInfo || null
}

export function syncAuthSession(accessToken: string, refreshToken: string, userInfo?: any) {
  const currentUserInfo = userInfo || getStoredUserInfo()
  const loginInfo = currentUserInfo
    ? {
        userInfo: currentUserInfo,
        accessToken,
        refreshToken,
      }
    : null

  local.set('accessToken', accessToken)
  local.set('refreshToken', refreshToken)
  localStorageAction.set(ACCESS_TOKEN_STORAGE_KEY, accessToken)
  localStorageAction.set(REFRESH_TOKEN_STORAGE_KEY, refreshToken)

  if (currentUserInfo) {
    localStorageAction.set(USER_INFO_STORAGE_KEY, currentUserInfo)
  }

  if (loginInfo) {
    local.set('userInfo', loginInfo)
  }
}

export function clearStoredAuthSession() {
  local.remove('accessToken')
  local.remove('refreshToken')
  local.remove('userInfo')

  localStorageAction.remove(ACCESS_TOKEN_STORAGE_KEY)
  localStorageAction.remove(REFRESH_TOKEN_STORAGE_KEY)
  localStorageAction.remove(USER_INFO_STORAGE_KEY)
}
