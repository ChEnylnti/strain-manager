<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, Download, Refresh, Upload } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import type { UploadFile } from 'element-plus'

import { downloadAttachmentApi, listAttachmentsApi, uploadAttachmentApi } from '@/api/attachment'
import { getProjectApi, updateProjectStageApi, updateProjectStatusApi } from '@/api/project'
import { getStageRecordsApi, saveStageRecordApi } from '@/api/stage'
import PageHeader from '@/components/common/PageHeader.vue'
import StageRecordForm from '@/components/project/StageRecordForm.vue'
import type { Attachment } from '@/types/attachment'
import type { Project, ProjectStatus, StageRecord, StageRecordPayload } from '@/types/project'
import { getStageConfig, stageConfigs } from '@/utils/stage'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const savingStageNo = ref<number | null>(null)
const project = ref<Project | null>(null)
const stageRecords = ref<Record<string, StageRecord | null | undefined>>({})
const activeStages = ref<string[]>([])
const attachments = ref<Attachment[]>([])
const attachmentUploading = ref(false)

const statusForm = reactive({
  status: 'active' as ProjectStatus,
  currentStage: 1,
})

const projectId = computed(() => String(route.params.id))
const currentStage = computed(() => getStageConfig(project.value?.currentStage || 1))

const statusOptions = [
  { label: '进行中', value: 'active' },
  { label: '已完成', value: 'completed' },
  { label: '已归档', value: 'archived' },
  { label: '已延期', value: 'deferred' },
] as const

function statusLabel(status: ProjectStatus) {
  return statusOptions.find((item) => item.value === status)?.label || status
}

function statusType(status: ProjectStatus) {
  if (status === 'active') return 'primary'
  if (status === 'completed') return 'success'
  if (status === 'archived') return 'info'
  return 'warning'
}

function recordSummary(record?: StageRecord | null) {
  if (!record) {
    return '未填写'
  }

  if (record.preservationId) {
    return `保种编号：${record.preservationId}`
  }

  if (record.method) {
    return record.method
  }

  if (record.description) {
    return record.description
  }

  return '已保存'
}

async function loadDetail() {
  loading.value = true

  try {
    const [projectData, recordsData, attachmentData] = await Promise.all([
      getProjectApi(projectId.value),
      getStageRecordsApi(projectId.value),
      listAttachmentsApi(projectId.value),
    ])

    project.value = projectData
    stageRecords.value = recordsData || {}
    attachments.value = attachmentData || []
    statusForm.status = projectData.status
    statusForm.currentStage = projectData.currentStage
    activeStages.value = [String(projectData.currentStage)]
  } finally {
    loading.value = false
  }
}

async function changeStatus() {
  if (!project.value) {
    return
  }

  project.value = await updateProjectStatusApi(project.value.id, {
    status: statusForm.status,
  })
  ElMessage.success('状态已更新')
}

async function changeStage() {
  if (!project.value) {
    return
  }

  project.value = await updateProjectStageApi(project.value.id, {
    currentStage: statusForm.currentStage,
  })
  activeStages.value = [String(statusForm.currentStage)]
  ElMessage.success('当前阶段已更新')
}

async function saveStage(stageNo: number, payload: StageRecordPayload) {
  savingStageNo.value = stageNo

  try {
    const record = await saveStageRecordApi(projectId.value, stageNo, payload)
    stageRecords.value = {
      ...stageRecords.value,
      [String(stageNo)]: record,
    }
    ElMessage.success('阶段记录已保存')
  } finally {
    savingStageNo.value = null
  }
}

async function uploadAttachment(stageNo: number, file?: File) {
  if (!file || !project.value) {
    return
  }

  attachmentUploading.value = true

  try {
    await uploadAttachmentApi(project.value.id, stageNo, file)
    attachments.value = await listAttachmentsApi(projectId.value)
    ElMessage.success('附件已上传')
  } finally {
    attachmentUploading.value = false
  }
}

function stageAttachments(stageNo: number) {
  return attachments.value.filter((item) => item.stageNo === stageNo)
}

function handleAttachmentChange(stageNo: number, file: UploadFile) {
  uploadAttachment(stageNo, file.raw || undefined)
}

function attachmentChangeHandler(stageNo: number) {
  return (file: UploadFile) => handleAttachmentChange(stageNo, file)
}

async function downloadAttachment(item: Attachment) {
  const { blob, fileName } = await downloadAttachmentApi(item.id)
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')

  link.href = url
  link.download = fileName || item.originalName
  link.click()
  URL.revokeObjectURL(url)
}

watch(
  () => route.params.id,
  () => {
    loadDetail()
  },
)

watch(
  () => project.value?.currentStage,
  (stageNo) => {
    if (stageNo) {
      activeStages.value = [String(stageNo)]
    }
  },
)

onMounted(loadDetail)
</script>

<template>
  <PageHeader
    :description="project ? `当前阶段：${currentStage?.title || project.currentStage}` : '加载项目详情中'"
    :title="project?.name || '项目详情'"
  >
    <template #actions>
      <el-button :icon="ArrowLeft" @click="router.push('/projects')">返回列表</el-button>
      <el-button :icon="Refresh" @click="loadDetail">刷新</el-button>
    </template>
  </PageHeader>

  <el-skeleton v-if="loading && !project" :rows="8" animated />

  <template v-else-if="project">
    <section class="summary-panel">
      <div class="summary-item">
        <span>状态</span>
        <el-tag :type="statusType(project.status)">{{ statusLabel(project.status) }}</el-tag>
      </div>
      <div class="summary-item">
        <span>当前阶段</span>
        <strong>{{ project.currentStage }}. {{ currentStage?.title }}</strong>
      </div>
      <div class="summary-item">
        <span>优先级</span>
        <strong>{{ project.priority ?? 0 }}</strong>
      </div>
      <div class="summary-item">
        <span>更新时间</span>
        <strong>{{ project.updatedAt }}</strong>
      </div>
    </section>

    <section class="control-panel">
      <el-form class="control-form" label-position="top">
        <el-form-item label="修改项目状态">
          <div class="inline-control">
            <el-select v-model="statusForm.status">
              <el-option
                v-for="item in statusOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
            <el-button type="primary" @click="changeStatus">保存状态</el-button>
          </div>
        </el-form-item>

        <el-form-item label="修改当前阶段">
          <div class="inline-control">
            <el-select v-model="statusForm.currentStage">
              <el-option
                v-for="stage in stageConfigs"
                :key="stage.no"
                :label="`${stage.no}. ${stage.title}`"
                :value="stage.no"
              />
            </el-select>
            <el-button type="primary" @click="changeStage">保存阶段</el-button>
          </div>
        </el-form-item>
      </el-form>
    </section>

    <el-collapse v-model="activeStages" class="stage-collapse">
      <el-collapse-item v-for="stage in stageConfigs" :key="stage.no" :name="String(stage.no)">
        <template #title>
          <div class="stage-title">
            <el-tag :style="{ background: stage.color, color: stage.textColor }" effect="plain">
              阶段 {{ stage.no }}
            </el-tag>
            <strong>{{ stage.title }}</strong>
            <span>{{ recordSummary(stageRecords[String(stage.no)]) }}</span>
          </div>
        </template>

        <p class="stage-description">{{ stage.description }}</p>
        <StageRecordForm
          :record="stageRecords[String(stage.no)]"
          :saving="savingStageNo === stage.no"
          :stage="stage"
          @save="saveStage(stage.no, $event)"
        />

        <div class="attachment-panel">
          <div class="attachment-header">
            <strong>附件</strong>
            <el-upload
              :auto-upload="false"
              :show-file-list="false"
              :on-change="attachmentChangeHandler(stage.no)"
            >
              <el-button :icon="Upload" :loading="attachmentUploading" size="small" type="primary">
                上传附件
              </el-button>
            </el-upload>
          </div>

          <el-empty v-if="stageAttachments(stage.no).length === 0" description="暂无附件" />
          <el-space v-else wrap>
            <el-tag v-for="item in stageAttachments(stage.no)" :key="item.id" effect="plain">
              {{ item.originalName }}
              <el-button
                :icon="Download"
                link
                size="small"
                @click="downloadAttachment(item)"
              />
            </el-tag>
          </el-space>
        </div>
      </el-collapse-item>
    </el-collapse>
  </template>
</template>

<style scoped lang="scss">
.summary-panel,
.control-panel,
.stage-collapse {
  margin-bottom: 16px;
}

.summary-panel {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
}

.summary-item {
  min-height: 76px;
  padding: 14px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #ffffff;
}

.summary-item span {
  display: block;
  margin-bottom: 8px;
  color: #6b7280;
  font-size: 13px;
}

.summary-item strong {
  color: #111827;
  font-size: 14px;
}

.control-panel {
  padding: 16px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #ffffff;
}

.control-form {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.inline-control {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 12px;
}

.stage-collapse {
  overflow: hidden;
  border-radius: 8px;
  background: #ffffff;
}

.stage-title {
  display: flex;
  min-width: 0;
  align-items: center;
  gap: 10px;
}

.stage-title strong {
  color: #111827;
}

.stage-title span {
  overflow: hidden;
  color: #6b7280;
  font-size: 13px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.stage-description {
  margin: 0 0 12px;
  color: #6b7280;
  font-size: 13px;
}

@media (max-width: 960px) {
  .summary-panel,
  .control-form {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 640px) {
  .summary-panel,
  .control-form,
  .inline-control {
    grid-template-columns: 1fr;
  }
}
</style>
