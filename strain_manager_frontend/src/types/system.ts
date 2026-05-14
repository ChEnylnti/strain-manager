export interface ComponentStatus {
  name: string
  status: string
  detail?: string | null
}

export interface SystemStatus {
  backend: string
  database: string
  redis: string
  storage: string
  lastBackup: string
  checkedAt: string
  components: ComponentStatus[]
}
