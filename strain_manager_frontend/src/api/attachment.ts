import { request } from './http'
import { useAuthStore } from '@/stores/auth'
import type { Attachment } from '@/types/attachment'

export function listAttachmentsApi(projectId: string, stageNo?: number) {
  return request<Attachment[]>(`/projects/${projectId}/attachments`, {
    query: stageNo ? { stageNo } : {},
  })
}

export async function uploadAttachmentApi(projectId: string, stageNo: number, file: File) {
  const formData = new FormData()
  formData.append('file', file)

  return request<Attachment>(`/projects/${projectId}/stages/${stageNo}/attachments`, {
    method: 'POST',
    body: formData,
  })
}

export async function downloadAttachmentApi(id: string) {
  const authStore = useAuthStore()
  const headers = new Headers()

  if (authStore.accessToken) {
    headers.set('Authorization', `Bearer ${authStore.accessToken}`)
  }

  const response = await fetch(`/api/attachments/${id}/download`, {
    headers,
  })

  if (!response.ok) {
    throw new Error('附件下载失败')
  }

  return {
    blob: await response.blob(),
    fileName: parseFileName(response.headers.get('Content-Disposition')),
  }
}

function parseFileName(contentDisposition: string | null) {
  if (!contentDisposition) {
    return ''
  }

  const utf8Match = contentDisposition.match(/filename\*=UTF-8''([^;]+)/i)
  if (utf8Match?.[1]) {
    return decodeURIComponent(utf8Match[1])
  }

  const fallbackMatch = contentDisposition.match(/filename="?([^";]+)"?/i)
  return fallbackMatch?.[1] || ''
}
