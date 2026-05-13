import { ofetch } from 'ofetch'
import type { FetchOptions } from 'ofetch'
import { ElMessage } from 'element-plus'

import router from '@/router'
import { useAuthStore } from '@/stores/auth'
import type { ApiResponse } from '@/types/api'

export const http = ofetch.create({
  baseURL: '/api',
  timeout: 30_000,
  async onRequest({ options }) {
    const authStore = useAuthStore()

    if (authStore.accessToken) {
      options.headers = {
        ...options.headers,
        Authorization: `Bearer ${authStore.accessToken}`,
      }
    }
  },
  async onResponseError({ response }) {
    if (response.status === 401) {
      const authStore = useAuthStore()
      authStore.logout()
      await router.push('/login')
      ElMessage.error('登录已失效，请重新登录')
      return
    }

    ElMessage.error(response._data?.message || '请求失败')
  },
})

export async function request<T>(url: string, options: FetchOptions = {}) {
  const response = await http<ApiResponse<T>>(url, options)

  if (response.code !== 0) {
    throw new Error(response.message || '请求失败')
  }

  return response.data
}
