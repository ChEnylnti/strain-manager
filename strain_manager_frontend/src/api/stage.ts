import { request } from './http'
import type { StageRecord, StageRecordMap, StageRecordPayload } from '@/types/project'

export function getStageRecordsApi(projectId: string) {
  return request<StageRecordMap>(`/projects/${projectId}/stages`)
}

export function getStageRecordApi(projectId: string, stageNo: number) {
  return request<StageRecord | null>(`/projects/${projectId}/stages/${stageNo}`)
}

export function saveStageRecordApi(projectId: string, stageNo: number, payload: StageRecordPayload) {
  return request<StageRecord>(`/projects/${projectId}/stages/${stageNo}`, {
    method: 'PUT',
    body: payload,
  })
}
