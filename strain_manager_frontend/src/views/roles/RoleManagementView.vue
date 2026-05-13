<script setup lang="ts">
import { Plus } from '@element-plus/icons-vue'

import EmptyState from '@/components/common/EmptyState.vue'
import PageHeader from '@/components/common/PageHeader.vue'
</script>

<template>
  <PageHeader title="角色权限" description="配置管理员、研究员和只读用户的操作权限。">
    <template #actions>
      <el-button :icon="Plus" type="primary">新建角色</el-button>
    </template>
  </PageHeader>
  <EmptyState title="暂无角色数据" />
</template>
