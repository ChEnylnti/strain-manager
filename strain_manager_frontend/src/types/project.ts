export type ProjectStatus = 'active' | 'completed' | 'archived' | 'deferred'

export type StageNo = 1 | 2 | 3 | 4 | 5 | 6 | 7

export interface StageConfig {
  no: StageNo
  title: string
  description: string
  color: string
  textColor: string
}

export interface ProjectSummary {
  id: string
  name: string
  currentStage: StageNo
  status: ProjectStatus
  ownerName?: string
  ownerUserId?: string | null
  priority?: number
  remark?: string | null
  createdAt: string
  updatedAt: string
}

export type Project = ProjectSummary

export interface ProjectQueryParams {
  keyword?: string
  status?: ProjectStatus
  currentStage?: number
  page?: number
  size?: number
}

export interface CreateProjectPayload {
  name: string
  currentStage?: number
  status?: ProjectStatus
  ownerUserId?: string
  priority?: number
  remark?: string
}

export interface UpdateProjectPayload {
  name: string
  ownerUserId?: string
  priority?: number
  remark?: string
}

export interface UpdateProjectStagePayload {
  currentStage: number
}

export interface UpdateProjectStatusPayload {
  status: ProjectStatus
}

export interface StageRecord {
  id?: string | null
  projectId?: string
  stageNo: number
  method?: string | null
  description?: string | null
  preservationId?: string | null
  preservationDate?: string | null
  payload?: Record<string, unknown> | null
  createdAt?: string | null
  updatedAt?: string | null
}

export interface StageRecordPayload {
  method?: string
  description?: string
  preservationId?: string
  preservationDate?: string
  payload?: Record<string, unknown>
}

export type StageRecordMap = Record<string, StageRecord | null | undefined>
