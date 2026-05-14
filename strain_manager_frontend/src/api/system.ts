import { request } from './http'
import type { SystemStatus } from '@/types/system'

export function getSystemStatusApi() {
  return request<SystemStatus>('/system/status')
}
