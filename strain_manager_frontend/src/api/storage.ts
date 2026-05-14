import { request } from './http'
import type { CreateStorageBoxPayload, PlaceWellPayload, StorageBox, StorageWell } from '@/types/storage'

export function getStorageBoxesApi() {
  return request<StorageBox[]>('/storage/boxes')
}

export function createStorageBoxApi(payload: CreateStorageBoxPayload) {
  return request<StorageBox>('/storage/boxes', {
    method: 'POST',
    body: payload,
  })
}

export function placeProjectInWellApi(boxId: string, wellCode: string, payload: PlaceWellPayload) {
  return request<StorageWell>(`/storage/boxes/${boxId}/wells/${wellCode}`, {
    method: 'POST',
    body: payload,
  })
}

export function removeWellApi(boxId: string, wellCode: string) {
  return request<void>(`/storage/boxes/${boxId}/wells/${wellCode}`, {
    method: 'DELETE',
  })
}
