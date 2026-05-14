import { request } from './http'
import type { PageResult } from '@/types/api'
import type {
  CreateProjectPayload,
  Project,
  ProjectQueryParams,
  UpdateProjectPayload,
  UpdateProjectStagePayload,
  UpdateProjectStatusPayload,
} from '@/types/project'

export function getProjectsApi(params: ProjectQueryParams) {
  return request<PageResult<Project>>('/projects', {
    query: params,
  })
}

export function getProjectApi(id: string) {
  return request<Project>(`/projects/${id}`)
}

export function createProjectApi(payload: CreateProjectPayload) {
  return request<Project>('/projects', {
    method: 'POST',
    body: payload,
  })
}

export function updateProjectApi(id: string, payload: UpdateProjectPayload) {
  return request<Project>(`/projects/${id}`, {
    method: 'PUT',
    body: payload,
  })
}

export function deleteProjectApi(id: string) {
  return request<void>(`/projects/${id}`, {
    method: 'DELETE',
  })
}

export function updateProjectStageApi(id: string, payload: UpdateProjectStagePayload) {
  return request<Project>(`/projects/${id}/stage`, {
    method: 'PATCH',
    body: payload,
  })
}

export function updateProjectStatusApi(id: string, payload: UpdateProjectStatusPayload) {
  return request<Project>(`/projects/${id}/status`, {
    method: 'PATCH',
    body: payload,
  })
}
