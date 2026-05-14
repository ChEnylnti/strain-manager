export interface StatusCount {
  status: string
  count: number
}

export interface StageCount {
  stageNo: number
  count: number
}

export interface StatsOverview {
  projectTotal: number
  activeProjects: number
  completedProjects: number
  archivedProjects: number
  deferredProjects: number
  stageRecordTotal: number
  storageBoxTotal: number
  occupiedWells: number
  userTotal: number
  projectStatusCounts: StatusCount[]
  stageCounts: StageCount[]
}
