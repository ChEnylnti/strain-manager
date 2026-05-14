import { request } from './http'
import type { StatsOverview } from '@/types/stats'

export function getStatsOverviewApi() {
  return request<StatsOverview>('/stats/overview')
}
