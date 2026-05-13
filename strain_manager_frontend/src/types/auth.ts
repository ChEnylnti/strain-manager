export type PermissionCode =
  | 'user:manage'
  | 'role:manage'
  | 'project:view'
  | 'project:create'
  | 'project:update'
  | 'project:delete'
  | 'storage:manage'
  | 'attachment:manage'
  | 'backup:export'
  | 'backup:import'
  | 'stats:view'
  | 'system:view'

export type RoleCode = 'ADMIN' | 'RESEARCHER' | 'VIEWER'

export interface CurrentUser {
  id: string
  username: string
  displayName: string
  roles: RoleCode[]
  permissions: PermissionCode[]
}

export interface LoginRequest {
  username: string
  password: string
}

export interface LoginResponse {
  accessToken: string
  refreshToken: string
  expiresIn: number
  user: CurrentUser
}
