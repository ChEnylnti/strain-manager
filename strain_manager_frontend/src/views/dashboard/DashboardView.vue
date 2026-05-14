<script setup lang="ts">
import { Plus } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'

import PageHeader from '@/components/common/PageHeader.vue'
import { stageConfigs } from '@/utils/stage'

const router = useRouter()

function createProject() {
  router.push({
    path: '/projects',
    query: {
      create: '1',
    },
  })
}
</script>

<template>
  <PageHeader title="看板" description="按七个实验阶段跟踪所有进行中的菌株构建项目。">
    <template #actions>
      <el-button :icon="Plus" type="primary" @click="createProject">新建项目</el-button>
    </template>
  </PageHeader>

  <div class="kanban-board">
    <section v-for="stage in stageConfigs" :key="stage.no" class="stage-column">
      <header :style="{ background: stage.color, color: stage.textColor }">
        <strong>{{ stage.title }}</strong>
        <span>阶段 {{ stage.no }}</span>
      </header>
      <p>{{ stage.description }}</p>
      <div class="empty-column">等待接入项目接口</div>
    </section>
  </div>
</template>

<style scoped lang="scss">
.kanban-board {
  display: grid;
  grid-template-columns: repeat(4, minmax(220px, 1fr));
  gap: 16px;
}

.stage-column {
  min-height: 260px;
  overflow: hidden;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #ffffff;
}

header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  padding: 12px 14px;
}

strong {
  font-weight: 700;
}

span {
  font-size: 12px;
}

p {
  margin: 0;
  padding: 12px 14px;
  color: #6b7280;
  font-size: 13px;
}

.empty-column {
  margin: 0 12px 12px;
  padding: 24px 12px;
  border: 1px dashed #dcdfe6;
  border-radius: 8px;
  color: #9ca3af;
  font-size: 13px;
  text-align: center;
}

@media (max-width: 1100px) {
  .kanban-board {
    grid-template-columns: repeat(2, minmax(220px, 1fr));
  }
}

@media (max-width: 720px) {
  .kanban-board {
    grid-template-columns: 1fr;
  }
}
</style>
