import { request } from './http'
import type { CurrentUser, LoginRequest, LoginResponse } from '@/types/auth'

export function loginApi(payload: LoginRequest) {
  return request<LoginResponse>('/auth/login', {
    method: 'POST',
    body: payload,
  })
}

export function getCurrentUserApi() {
  return request<CurrentUser>('/auth/me')
}

export function logoutApi() {
  return request<void>('/auth/logout', {
    method: 'POST',
  })
}
