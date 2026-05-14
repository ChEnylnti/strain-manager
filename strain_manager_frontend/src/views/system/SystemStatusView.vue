<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'

import { getSystemStatusApi } from '@/api/system'
import PageHeader from '@/components/common/PageHeader.vue'
import type { SystemStatus } from '@/types/system'

const loading = ref(false)
const status = ref<SystemStatus | null>(null)

const statuses = computed(() => [
  { label: '后端服务', value: status.value?.backend || 'UNKNOWN' },
  { label: 'PostgreSQL', value: status.value?.database || 'UNKNOWN' },
  { label: 'Redis', value: status.value?.redis || 'UNKNOWN' },
  { label: 'MinIO', value: status.value?.storage || 'UNKNOWN' },
  { label: '最近备份', value: status.value?.lastBackup || '暂无备份记录' },
  { label: '检查时间', value: status.value?.checkedAt || '-' },
])

async function loadStatus() {
  loading.value = true

  try {
    status.value = await getSystemStatusApi()
  } finally {
    loading.value = false
  }
}

function tagType(value: string) {
  if (value === 'UP') return 'success'
  if (value === 'DOWN') return 'danger'
  return 'info'
}

onMounted(loadStatus)
</script>

<template>
  <PageHeader title="系统状态" description="集中查看服务、数据库、缓存、对象存储和备份状态。">
    <template #actions>
      <el-button :icon="Refresh" @click="loadStatus">刷新</el-button>
    </template>
  </PageHeader>

  <el-card v-loading="loading" shadow="never">
    <el-descriptions :column="1" border>
      <el-descriptions-item v-for="item in statuses" :key="item.label" :label="item.label">
        <el-tag v-if="['UP', 'DOWN', 'UNKNOWN'].includes(item.value)" :type="tagType(item.value)">
          {{ item.value }}
        </el-tag>
        <span v-else>{{ item.value }}</span>
      </el-descriptions-item>
    </el-descriptions>
  </el-card>

  <el-card class="component-card" shadow="never">
    <template #header>组件详情</template>
    <el-table :data="status?.components || []">
      <el-table-column label="组件" min-width="160" prop="name" />
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag :type="tagType(row.status)">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="详情" min-width="240" prop="detail" />
    </el-table>
  </el-card>
</template>

<style scoped lang="scss">
.component-card {
  margin-top: 16px;
}
</style>
