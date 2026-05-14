import type { Project, StageRecord } from '@/types/project'

export interface DataExport {
  app: string
  version: string
  exportedAt: string
  projects: Project[]
  stageRecords: StageRecord[]
}

export interface DataImportResult {
  projectsCreated: number
  projectsUpdated: number
  stageRecordsUpserted: number
}

export interface BackupRecord {
  id: string
  fileName: string
  filePath: string
  status: string
  fileSize: number
  createdBy?: string | null
  createdAt: string
  finishedAt?: string | null
  message?: string | null
}
