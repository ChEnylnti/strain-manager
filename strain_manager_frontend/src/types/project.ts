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
  createdAt: string
  updatedAt: string
}
