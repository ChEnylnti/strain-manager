export interface UserSummary {
  id: string
  username: string
  displayName: string
  status: string
  roles: string[]
  lastLoginAt?: string | null
  createdAt: string
}

export interface RoleSummary {
  id: string
  code: string
  name: string
  description?: string | null
  system: boolean
  permissions: string[]
  createdAt: string
}

export interface PermissionSummary {
  code: string
  name: string
  module: string
  description?: string | null
  createdAt: string
}
