import { createRouter, createWebHistory } from 'vue-router'

import MainLayout from '@/layouts/MainLayout.vue'
import { useAuthStore } from '@/stores/auth'
import type { AppRouteRecordRaw } from '@/types/router'

export const appRoutes: AppRouteRecordRaw[] = [
  {
    path: '/',
    component: MainLayout,
    redirect: '/projects',
    meta: {
      requiresAuth: true,
    },
    children: [
      {
        path: 'dashboard',
        name: 'dashboard',
        component: () => import('@/views/dashboard/DashboardView.vue'),
        meta: {
          title: '看板',
          icon: 'Grid',
          permission: 'project:view',
        },
      },
      {
        path: 'projects',
        name: 'projects',
        component: () => import('@/views/projects/ProjectListView.vue'),
        meta: {
          title: '项目',
          icon: 'Document',
          permission: 'project:view',
        },
      },
      {
        path: 'projects/:id',
        name: 'project-detail',
        component: () => import('@/views/projects/ProjectDetailView.vue'),
        meta: {
          title: '项目详情',
          hiddenInMenu: true,
          permission: 'project:view',
        },
      },
      {
        path: 'completed',
        name: 'completed',
        component: () => import('@/views/projects/ProjectStatusView.vue'),
        meta: {
          title: '已完成',
          icon: 'CircleCheck',
          permission: 'project:view',
          status: 'completed',
        },
      },
      {
        path: 'archived',
        name: 'archived',
        component: () => import('@/views/projects/ProjectStatusView.vue'),
        meta: {
          title: '已归档',
          icon: 'Box',
          permission: 'project:view',
          status: 'archived',
        },
      },
      {
        path: 'deferred',
        name: 'deferred',
        component: () => import('@/views/projects/ProjectStatusView.vue'),
        meta: {
          title: '已延期',
          icon: 'Clock',
          permission: 'project:view',
          status: 'deferred',
        },
      },
      {
        path: 'storage',
        name: 'storage',
        component: () => import('@/views/storage/StorageView.vue'),
        meta: {
          title: '菌种库存',
          icon: 'Goods',
          permission: 'storage:manage',
        },
      },
      {
        path: 'statistics',
        name: 'statistics',
        component: () => import('@/views/statistics/StatisticsView.vue'),
        meta: {
          title: '统计',
          icon: 'DataAnalysis',
          permission: 'stats:view',
        },
      },
      {
        path: 'system',
        name: 'system',
        component: () => import('@/views/system/SystemStatusView.vue'),
        meta: {
          title: '状态',
          icon: 'Monitor',
          permission: 'system:view',
        },
      },
      {
        path: 'users',
        name: 'users',
        component: () => import('@/views/users/UserManagementView.vue'),
        meta: {
          title: '用户',
          icon: 'User',
          permission: 'user:manage',
        },
      },
      {
        path: 'roles',
        name: 'roles',
        component: () => import('@/views/roles/RoleManagementView.vue'),
        meta: {
          title: '角色权限',
          icon: 'Lock',
          permission: 'role:manage',
        },
      },
      {
        path: 'settings',
        name: 'settings',
        component: () => import('@/views/settings/SettingsView.vue'),
        meta: {
          title: '设置',
          icon: 'Setting',
        },
      },
    ],
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/login/LoginView.vue'),
    meta: {
      title: '登录',
      public: true,
    },
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard',
  },
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: appRoutes,
  scrollBehavior: () => ({ top: 0 }),
})

router.beforeEach((to) => {
  const authStore = useAuthStore()

  if (to.meta.public) {
    return true
  }

  if (!authStore.isAuthenticated) {
    return {
      path: '/login',
      query: {
        redirect: to.fullPath,
      },
    }
  }

  const permission = to.meta.permission
  if (permission && !authStore.hasPermission(permission)) {
    return '/dashboard'
  }

  return true
})

export default router
