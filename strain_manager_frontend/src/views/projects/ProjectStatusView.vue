<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'

import EmptyState from '@/components/common/EmptyState.vue'
import PageHeader from '@/components/common/PageHeader.vue'

const route = useRoute()

const title = computed(() => {
  const status = route.meta.status

  if (status === 'completed') return '已完成'
  if (status === 'archived') return '已归档'
  if (status === 'deferred') return '已延期'

  return '项目列表'
})
</script>

<template>
  <PageHeader :title="title" description="按生命周期状态查看项目，后续接入分页、筛选和恢复操作。" />
  <EmptyState title="暂无数据" />
</template>
