<script setup lang="ts">
import PageHeader from '@/components/common/PageHeader.vue'

const metrics = [
  { label: '项目总数', value: 0 },
  { label: '进行中', value: 0 },
  { label: '已完成', value: 0 },
  { label: '库存占用', value: 0 },
]
</script>

<template>
  <PageHeader title="统计" description="展示项目、阶段、状态和库存占用的核心数量。" />

  <el-row :gutter="16">
    <el-col v-for="item in metrics" :key="item.label" :md="6" :sm="12" :xs="24">
      <el-card shadow="never">
        <div class="metric">
          <span>{{ item.label }}</span>
          <strong>{{ item.value }}</strong>
        </div>
      </el-card>
    </el-col>
  </el-row>
</template>

<style scoped lang="scss">
.metric {
  display: grid;
  gap: 8px;
}

span {
  color: #6b7280;
  font-size: 13px;
}

strong {
  color: #111827;
  font-size: 28px;
  font-weight: 800;
}
</style>
