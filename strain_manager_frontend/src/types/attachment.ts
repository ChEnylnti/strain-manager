export interface Attachment {
  id: string
  projectId: string
  stageNo: number
  fileName: string
  originalName: string
  contentType?: string | null
  fileSize: number
  uploadedAt: string
}
