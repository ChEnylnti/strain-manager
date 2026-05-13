import type { RouteRecordRaw } from 'vue-router'

import type { PermissionCode } from './auth'

declare module 'vue-router' {
  interface RouteMeta {
    title?: string
    icon?: string
    public?: boolean
    requiresAuth?: boolean
    hiddenInMenu?: boolean
    permission?: PermissionCode
    status?: 'active' | 'completed' | 'archived' | 'deferred'
  }
}

export type AppRouteRecordRaw = RouteRecordRaw
