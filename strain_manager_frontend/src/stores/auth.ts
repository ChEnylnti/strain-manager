import { computed, ref } from 'vue'
import { defineStore } from 'pinia'

import { getCurrentUserApi, loginApi } from '@/api/auth'
import type { CurrentUser, LoginRequest, PermissionCode } from '@/types/auth'

const TOKEN_KEY = 'strain_manager_access_token'
const REFRESH_TOKEN_KEY = 'strain_manager_refresh_token'
const USER_KEY = 'strain_manager_current_user'

const DEV_USER: CurrentUser = {
  id: 'dev-admin',
  username: 'admin',
  displayName: '开发管理员',
  roles: ['ADMIN'],
  permissions: [
    'user:manage',
    'role:manage',
    'project:view',
    'project:create',
    'project:update',
    'project:delete',
    'storage:manage',
    'attachment:manage',
    'backup:export',
    'backup:import',
    'stats:view',
    'system:view',
  ],
}

function readStoredUser() {
  const raw = localStorage.getItem(USER_KEY)

  if (!raw) {
    return null
  }

  try {
    return JSON.parse(raw) as CurrentUser
  } catch {
    localStorage.removeItem(USER_KEY)
    return null
  }
}

export const useAuthStore = defineStore('auth', () => {
  const accessToken = ref(localStorage.getItem(TOKEN_KEY) || (import.meta.env.DEV ? 'dev-token' : ''))
  const refreshToken = ref(localStorage.getItem(REFRESH_TOKEN_KEY) || '')
  const currentUser = ref<CurrentUser | null>(readStoredUser() || (import.meta.env.DEV ? DEV_USER : null))

  const isAuthenticated = computed(() => Boolean(accessToken.value))
  const displayName = computed(() => currentUser.value?.displayName || '未登录')

  function persistSession(user: CurrentUser, token: string, refresh: string) {
    currentUser.value = user
    accessToken.value = token
    refreshToken.value = refresh

    localStorage.setItem(TOKEN_KEY, token)
    localStorage.setItem(REFRESH_TOKEN_KEY, refresh)
    localStorage.setItem(USER_KEY, JSON.stringify(user))
  }

  async function login(payload: LoginRequest) {
    const data = await loginApi(payload)
    persistSession(data.user, data.accessToken, data.refreshToken)
  }

  async function loadCurrentUser() {
    currentUser.value = await getCurrentUserApi()
    localStorage.setItem(USER_KEY, JSON.stringify(currentUser.value))
  }

  function logout() {
    accessToken.value = ''
    refreshToken.value = ''
    currentUser.value = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(REFRESH_TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
  }

  function hasPermission(permission?: PermissionCode) {
    if (!permission) {
      return true
    }

    return currentUser.value?.permissions.includes(permission) ?? false
  }

  return {
    accessToken,
    refreshToken,
    currentUser,
    isAuthenticated,
    displayName,
    login,
    loadCurrentUser,
    logout,
    hasPermission,
  }
})
