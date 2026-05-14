import { request } from './http'
import type { BackupRecord, DataExport, DataImportResult } from '@/types/data-transfer'

export function exportDataApi() {
  return request<DataExport>('/data/export')
}

export function importDataApi(payload: DataExport) {
  return request<DataImportResult>('/data/import', {
    method: 'POST',
    body: payload,
  })
}

export function createBackupApi() {
  return request<BackupRecord>('/backups', {
    method: 'POST',
  })
}
