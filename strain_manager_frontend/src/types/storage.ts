export interface StorageWell {
  id: string
  wellCode: string
  projectId: string
  projectName: string
  stageNo: number
  remark?: string | null
  placedAt: string
}

export interface StorageBox {
  id: string
  name: string
  type: string
  rowsCount: number
  colsCount: number
  description?: string | null
  occupiedCount: number
  createdAt: string
  wells: StorageWell[]
}

export interface CreateStorageBoxPayload {
  name: string
  type?: string
  rowsCount?: number
  colsCount?: number
  description?: string
}

export interface PlaceWellPayload {
  projectId: string
  remark?: string
}
