<script setup lang="ts">
import { Plus } from '@element-plus/icons-vue'

import PageHeader from '@/components/common/PageHeader.vue'
</script>

<template>
  <PageHeader title="菌种库存" description="管理菌种盒、暂存栏和孔位分配。">
    <template #actions>
      <el-button :icon="Plus" type="primary">新建菌种盒</el-button>
    </template>
  </PageHeader>

  <el-row :gutter="16">
    <el-col :lg="6" :xs="24">
      <el-card shadow="never">
        <template #header>暂存栏</template>
        <el-empty description="等待放入待入库项目" />
      </el-card>
    </el-col>
    <el-col :lg="18" :xs="24">
      <el-card shadow="never">
        <template #header>菌种盒网格</template>
        <div class="storage-grid">
          <div v-for="row in 9" :key="row" class="storage-row">
            <button v-for="col in 9" :key="col" class="well-cell">
              {{ String.fromCharCode(64 + row) }}{{ col }}
            </button>
          </div>
        </div>
      </el-card>
    </el-col>
  </el-row>
</template>

<style scoped lang="scss">
.storage-grid {
  display: grid;
  gap: 8px;
  overflow-x: auto;
}

.storage-row {
  display: grid;
  grid-template-columns: repeat(9, 64px);
  gap: 8px;
}

.well-cell {
  width: 64px;
  height: 48px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  background: #ffffff;
  color: #6b7280;
  cursor: pointer;
}
</style>
