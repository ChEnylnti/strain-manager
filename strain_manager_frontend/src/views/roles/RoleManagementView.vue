<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'

import { getPermissionsApi, getRolesApi } from '@/api/identity'
import PageHeader from '@/components/common/PageHeader.vue'
import type { PermissionSummary, RoleSummary } from '@/types/identity'

const loading = ref(false)
const roles = ref<RoleSummary[]>([])
const permissions = ref<PermissionSummary[]>([])

async function loadRoles() {
  loading.value = true

  try {
    const [roleData, permissionData] = await Promise.all([getRolesApi(), getPermissionsApi()])
    roles.value = roleData
    permissions.value = permissionData
  } finally {
    loading.value = false
  }
}

onMounted(loadRoles)
</script>

<template>
  <PageHeader title="角色权限" description="查看内置角色和权限编码。">
    <template #actions>
      <el-button :icon="Refresh" @click="loadRoles">刷新</el-button>
    </template>
  </PageHeader>

  <el-row :gutter="16">
    <el-col :lg="14" :xs="24">
      <el-card shadow="never">
        <template #header>角色</template>
        <el-table v-loading="loading" :data="roles">
          <el-table-column label="编码" min-width="130" prop="code" />
          <el-table-column label="名称" min-width="120" prop="name" />
          <el-table-column label="说明" min-width="180" prop="description" />
          <el-table-column label="系统角色" width="110">
            <template #default="{ row }">
              <el-tag :type="row.system ? 'info' : 'success'">
                {{ row.system ? '是' : '否' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="权限数量" width="110">
            <template #default="{ row }">{{ row.permissions.length }}</template>
          </el-table-column>
        </el-table>
      </el-card>
    </el-col>

    <el-col :lg="10" :xs="24">
      <el-card shadow="never">
        <template #header>权限</template>
        <el-table v-loading="loading" :data="permissions" max-height="420">
          <el-table-column label="模块" width="110" prop="module" />
          <el-table-column label="编码" min-width="150" prop="code" />
          <el-table-column label="名称" min-width="120" prop="name" />
        </el-table>
      </el-card>
    </el-col>
  </el-row>
</template>
