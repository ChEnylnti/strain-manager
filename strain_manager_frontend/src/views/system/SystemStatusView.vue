<script setup lang="ts">
import PageHeader from '@/components/common/PageHeader.vue'

const statuses = [
  { label: '后端服务', value: '待接入' },
  { label: 'PostgreSQL', value: '待接入' },
  { label: 'MinIO', value: '待接入' },
  { label: '最近备份', value: '待接入' },
]
</script>

<template>
  <PageHeader title="系统状态" description="集中查看服务、数据库、对象存储和备份状态。" />

  <el-card shadow="never">
    <el-descriptions :column="1" border>
      <el-descriptions-item v-for="item in statuses" :key="item.label" :label="item.label">
        {{ item.value }}
      </el-descriptions-item>
    </el-descriptions>
  </el-card>
</template>
