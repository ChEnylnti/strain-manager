<script setup lang="ts">
import { Download, Upload } from '@element-plus/icons-vue'

import PageHeader from '@/components/common/PageHeader.vue'
</script>

<template>
  <PageHeader title="设置" description="偏好设置、JSON 导入导出和完整备份。">
    <template #actions>
      <el-button :icon="Download">导出 JSON</el-button>
      <el-button :icon="Upload" type="primary">导入 JSON</el-button>
    </template>
  </PageHeader>

  <el-card shadow="never">
    <el-form label-width="120px">
      <el-form-item label="默认视图">
        <el-select model-value="dashboard" style="width: 240px">
          <el-option label="看板" value="dashboard" />
          <el-option label="库存" value="storage" />
        </el-select>
      </el-form-item>
      <el-form-item label="备份">
        <el-button type="primary">创建完整备份</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>
