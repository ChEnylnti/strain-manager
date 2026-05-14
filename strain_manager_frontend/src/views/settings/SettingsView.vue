<script setup lang="ts">
import { ref } from 'vue'
import { Download, Upload } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import type { UploadFile } from 'element-plus'

import { createBackupApi, exportDataApi, importDataApi } from '@/api/data-transfer'
import PageHeader from '@/components/common/PageHeader.vue'
import type { DataExport } from '@/types/data-transfer'

const exporting = ref(false)
const importing = ref(false)
const backingUp = ref(false)

async function exportJson() {
  exporting.value = true

  try {
    const data = await exportDataApi()
    const blob = new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' })
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `strain-manager-export-${Date.now()}.json`
    link.click()
    URL.revokeObjectURL(url)
    ElMessage.success('JSON 已导出')
  } finally {
    exporting.value = false
  }
}

function handleImportFile(file: File) {
  importing.value = true
  const reader = new FileReader()

  reader.onload = async () => {
    try {
      const payload = JSON.parse(String(reader.result)) as DataExport
      const result = await importDataApi(payload)
      ElMessage.success(
        `导入完成：新增 ${result.projectsCreated} 个项目，更新 ${result.projectsUpdated} 个项目，阶段记录 ${result.stageRecordsUpserted} 条`,
      )
    } finally {
      importing.value = false
    }
  }

  reader.onerror = () => {
    importing.value = false
    ElMessage.error('读取文件失败')
  }

  reader.readAsText(file)
}

function handleUploadChange(file: UploadFile) {
  if (file.raw) {
    handleImportFile(file.raw)
  }
}

async function createBackup() {
  backingUp.value = true

  try {
    const record = await createBackupApi()
    ElMessage.success(`备份已创建：${record.fileName}`)
  } finally {
    backingUp.value = false
  }
}
</script>

<template>
  <PageHeader title="设置" description="偏好设置、JSON 导入导出和完整备份。">
    <template #actions>
      <el-button :icon="Download" :loading="exporting" @click="exportJson">导出 JSON</el-button>
      <el-upload
        accept="application/json,.json"
        :auto-upload="false"
        :show-file-list="false"
        :on-change="handleUploadChange"
      >
        <el-button :icon="Upload" :loading="importing" type="primary">导入 JSON</el-button>
      </el-upload>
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
        <el-button :loading="backingUp" type="primary" @click="createBackup">创建完整备份</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>
