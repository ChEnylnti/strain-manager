<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'

import { getStatsOverviewApi } from '@/api/stats'
import PageHeader from '@/components/common/PageHeader.vue'
import type { StatsOverview } from '@/types/stats'
import { stageConfigs } from '@/utils/stage'

const loading = ref(false)
const overview = ref<StatsOverview | null>(null)

const metrics = computed(() => [
  { label: '项目总数', value: overview.value?.projectTotal ?? 0 },
  { label: '进行中', value: overview.value?.activeProjects ?? 0 },
  { label: '已完成', value: overview.value?.completedProjects ?? 0 },
  { label: '阶段记录', value: overview.value?.stageRecordTotal ?? 0 },
  { label: '库存盒', value: overview.value?.storageBoxTotal ?? 0 },
  { label: '已占孔位', value: overview.value?.occupiedWells ?? 0 },
  { label: '用户数', value: overview.value?.userTotal ?? 0 },
])

const stageRows = computed(() =>
  stageConfigs.map((stage) => ({
    ...stage,
    count: overview.value?.stageCounts.find((item) => item.stageNo === stage.no)?.count ?? 0,
  })),
)

async function loadOverview() {
  loading.value = true

  try {
    overview.value = await getStatsOverviewApi()
  } finally {
    loading.value = false
  }
}

onMounted(loadOverview)
</script>

<template>
  <PageHeader title="统计" description="展示项目、阶段、状态和库存占用的核心数量。">
    <template #actions>
      <el-button :icon="Refresh" @click="loadOverview">刷新</el-button>
    </template>
  </PageHeader>

  <el-row v-loading="loading" :gutter="16">
    <el-col v-for="item in metrics" :key="item.label" :lg="6" :md="8" :sm="12" :xs="24">
      <el-card shadow="never">
        <div class="metric">
          <span>{{ item.label }}</span>
          <strong>{{ item.value }}</strong>
        </div>
      </el-card>
    </el-col>
  </el-row>

  <el-row class="detail-row" :gutter="16">
    <el-col :lg="12" :xs="24">
      <el-card shadow="never">
        <template #header>阶段分布</template>
        <el-table :data="stageRows">
          <el-table-column label="阶段" min-width="180">
            <template #default="{ row }">{{ row.no }}. {{ row.title }}</template>
          </el-table-column>
          <el-table-column label="项目数" width="120" prop="count" />
        </el-table>
      </el-card>
    </el-col>

    <el-col :lg="12" :xs="24">
      <el-card shadow="never">
        <template #header>状态分布</template>
        <el-table :data="overview?.projectStatusCounts || []">
          <el-table-column label="状态" min-width="160" prop="status" />
          <el-table-column label="项目数" width="120" prop="count" />
        </el-table>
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

.detail-row {
  margin-top: 16px;
}
</style>
