<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'

import { getUsersApi } from '@/api/identity'
import PageHeader from '@/components/common/PageHeader.vue'
import type { UserSummary } from '@/types/identity'

const loading = ref(false)
const users = ref<UserSummary[]>([])

async function loadUsers() {
  loading.value = true

  try {
    users.value = await getUsersApi()
  } finally {
    loading.value = false
  }
}

function statusLabel(status: string) {
  return status === 'active' ? '启用' : '禁用'
}

onMounted(loadUsers)
</script>

<template>
  <PageHeader title="用户管理" description="查看实验室成员账号、状态和角色。">
    <template #actions>
      <el-button :icon="Refresh" @click="loadUsers">刷新</el-button>
    </template>
  </PageHeader>

  <el-card shadow="never">
    <el-table v-loading="loading" :data="users">
      <el-table-column label="用户名" min-width="140" prop="username" />
      <el-table-column label="显示名称" min-width="140" prop="displayName" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'active' ? 'success' : 'info'">
            {{ statusLabel(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="角色" min-width="180">
        <template #default="{ row }">
          <el-space wrap>
            <el-tag v-for="role in row.roles" :key="role" effect="plain">{{ role }}</el-tag>
          </el-space>
        </template>
      </el-table-column>
      <el-table-column label="最近登录" min-width="180" prop="lastLoginAt" />
      <el-table-column label="创建时间" min-width="180" prop="createdAt" />
    </el-table>
  </el-card>
</template>
