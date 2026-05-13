<script setup lang="ts">
import { Plus } from '@element-plus/icons-vue'

import EmptyState from '@/components/common/EmptyState.vue'
import PageHeader from '@/components/common/PageHeader.vue'
</script>

<template>
  <PageHeader title="用户管理" description="管理实验室成员账号、状态和角色。">
    <template #actions>
      <el-button :icon="Plus" type="primary">新建用户</el-button>
    </template>
  </PageHeader>
  <EmptyState title="暂无用户数据" />
</template>
