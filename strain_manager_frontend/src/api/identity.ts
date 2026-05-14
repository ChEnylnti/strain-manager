import { request } from './http'
import type { PermissionSummary, RoleSummary, UserSummary } from '@/types/identity'

export function getUsersApi() {
  return request<UserSummary[]>('/users')
}

export function getRolesApi() {
  return request<RoleSummary[]>('/roles')
}

export function getPermissionsApi() {
  return request<PermissionSummary[]>('/permissions')
}
