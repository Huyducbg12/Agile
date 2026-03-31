import request from '@/service/request'
import { API_AUTH_LOGIN, API_AUTH_ME } from '@/constants/url'
import type { DefaultResponse } from '@/typings/api/api.common'
import { mapAuthUser } from '@/utils/token.helper'

interface LoginResponse {
  accessToken: string
  refreshToken: string
  user: any
}

export const postLogin = async (username: string, password: string): Promise<Api.Login.Info> => {
  const res = await request.post<DefaultResponse<LoginResponse>>(API_AUTH_LOGIN, {
    username,
    password,
  })

  return {
    accessToken: res.data.data.accessToken,
    refreshToken: res.data.data.refreshToken,
    userInfo: mapAuthUser(res.data.data.user),
  }
}

export const getCurrentUser = async (): Promise<Entity.UserInformation> => {
  const res = await request.get<DefaultResponse<any>>(API_AUTH_ME)
  return mapAuthUser(res.data.data)
}
