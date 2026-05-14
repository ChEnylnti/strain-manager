<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Delete, Edit, Plus, Search, View } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import {
  createProjectApi,
  deleteProjectApi,
  getProjectsApi,
  updateProjectApi,
} from '@/api/project'
import PageHeader from '@/components/common/PageHeader.vue'
import { useAuthStore } from '@/stores/auth'
import type {
  CreateProjectPayload,
  Project,
  ProjectStatus,
  UpdateProjectPayload,
} from '@/types/project'
import { getStageConfig, stageConfigs } from '@/utils/stage'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const loading = ref(false)
const dialogVisible = ref(false)
const submitting = ref(false)
const editingProject = ref<Project | null>(null)

const projects = ref<Project[]>([])
const total = ref(0)

const query = reactive({
  keyword: '',
  status: undefined as ProjectStatus | undefined,
  currentStage: undefined as number | undefined,
  page: 1,
  size: 10,
})

const form = reactive({
  name: '',
  currentStage: 1,
  status: 'active' as ProjectStatus,
  priority: 0,
  remark: '',
})

const title = computed(() => {
  const status = route.meta.status

  if (status === 'completed') return '已完成'
  if (status === 'archived') return '已归档'
  if (status === 'deferred') return '已延期'

  return '项目列表'
})

const description = computed(() => {
  const status = route.meta.status

  if (status === 'completed') return '查看已经完成的菌株构建项目。'
  if (status === 'archived') return '查看已经归档的历史项目。'
  if (status === 'deferred') return '查看延期或暂停推进的项目。'

  return '创建、筛选并进入项目详情维护七个阶段记录。'
})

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

function resetForm() {
  form.name = ''
  form.currentStage = 1
  form.status = 'active'
  form.priority = 0
  form.remark = ''
}

function openCreateDialog() {
  editingProject.value = null
  resetForm()
  dialogVisible.value = true
}

function consumeCreateQuery() {
  if (route.query.create !== '1') {
    return
  }

  const { create, ...rest } = route.query
  router.replace({
    path: route.path,
    query: rest,
  })
}

function openEditDialog(project: Project) {
  editingProject.value = project
  form.name = project.name
  form.currentStage = project.currentStage
  form.status = project.status
  form.priority = project.priority || 0
  form.remark = project.remark || ''
  dialogVisible.value = true
}

async function loadProjects() {
  loading.value = true

  try {
    const data = await getProjectsApi({
      keyword: query.keyword || undefined,
      status: query.status,
      currentStage: query.currentStage,
      page: query.page,
      size: query.size,
    })

    projects.value = data.items
    total.value = data.total
  } finally {
    loading.value = false
  }
}

function searchProjects() {
  query.page = 1
  loadProjects()
}

async function submitProject() {
  submitting.value = true

  try {
    if (editingProject.value) {
      const payload: UpdateProjectPayload = {
        name: form.name,
        ownerUserId: editingProject.value.ownerUserId || undefined,
        priority: form.priority,
        remark: form.remark,
      }
      await updateProjectApi(editingProject.value.id, payload)
      ElMessage.success('项目已更新')
    } else {
      const payload: CreateProjectPayload = {
        name: form.name,
        currentStage: form.currentStage,
        status: form.status,
        ownerUserId: authStore.currentUser?.id || undefined,
        priority: form.priority,
        remark: form.remark,
      }
      await createProjectApi(payload)
      ElMessage.success('项目已创建')
    }

    dialogVisible.value = false
    await loadProjects()
  } finally {
    submitting.value = false
  }
}

async function deleteProject(project: Project) {
  try {
    await ElMessageBox.confirm(`确认删除项目「${project.name}」？`, '删除项目', {
      type: 'warning',
    })
  } catch {
    return
  }

  await deleteProjectApi(project.id)
  ElMessage.success('项目已删除')
  await loadProjects()
}

watch(
  () => route.meta.status,
  (status) => {
    query.status = status as ProjectStatus | undefined
    query.page = 1
    loadProjects()
  },
)

watch(
  () => route.query.create,
  (create) => {
    if (create === '1') {
      openCreateDialog()
      consumeCreateQuery()
    }
  },
  {
    immediate: true,
  },
)

onMounted(() => {
  query.status = route.meta.status as ProjectStatus | undefined
  loadProjects()
})
</script>

<template>
  <PageHeader :description="description" :title="title">
    <template #actions>
      <el-button :icon="Plus" type="primary" @click="openCreateDialog">新建项目</el-button>
    </template>
  </PageHeader>

  <section class="toolbar">
    <el-input
      v-model="query.keyword"
      clearable
      placeholder="搜索项目名称"
      :prefix-icon="Search"
      @clear="searchProjects"
      @keyup.enter="searchProjects"
    />
    <el-select v-if="!route.meta.status" v-model="query.status" clearable placeholder="状态">
      <el-option
        v-for="item in statusOptions"
        :key="item.value"
        :label="item.label"
        :value="item.value"
      />
    </el-select>
    <el-select v-model="query.currentStage" clearable placeholder="阶段">
      <el-option
        v-for="stage in stageConfigs"
        :key="stage.no"
        :label="`${stage.no}. ${stage.title}`"
        :value="stage.no"
      />
    </el-select>
    <el-button type="primary" @click="searchProjects">筛选</el-button>
  </section>

  <section class="table-panel">
    <el-table v-loading="loading" :data="projects" stripe>
      <el-table-column label="项目名称" min-width="220" prop="name">
        <template #default="{ row }">
          <el-button link type="primary" @click="router.push(`/projects/${row.id}`)">
            {{ row.name }}
          </el-button>
        </template>
      </el-table-column>
      <el-table-column label="当前阶段" min-width="180">
        <template #default="{ row }">
          <el-tag effect="plain">
            {{ row.currentStage }}. {{ getStageConfig(row.currentStage)?.title || '未知阶段' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)">
            {{ statusLabel(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="优先级" prop="priority" width="90" />
      <el-table-column label="更新时间" min-width="180" prop="updatedAt" />
      <el-table-column fixed="right" label="操作" width="220">
        <template #default="{ row }">
          <el-button :icon="View" link type="primary" @click="router.push(`/projects/${row.id}`)">
            详情
          </el-button>
          <el-button :icon="Edit" link type="primary" @click="openEditDialog(row)">编辑</el-button>
          <el-button :icon="Delete" link type="danger" @click="deleteProject(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-row">
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        background
        layout="total, sizes, prev, pager, next"
        :page-sizes="[10, 20, 50]"
        :total="total"
        @current-change="loadProjects"
        @size-change="searchProjects"
      />
    </div>
  </section>

  <el-dialog
    v-model="dialogVisible"
    :title="editingProject ? '编辑项目' : '新建项目'"
    width="560px"
  >
    <el-form label-position="top">
      <el-form-item label="项目名称" required>
        <el-input v-model="form.name" />
      </el-form-item>
      <div class="form-grid">
        <el-form-item label="当前阶段">
          <el-select v-model="form.currentStage" :disabled="Boolean(editingProject)">
            <el-option
              v-for="stage in stageConfigs"
              :key="stage.no"
              :label="`${stage.no}. ${stage.title}`"
              :value="stage.no"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" :disabled="Boolean(editingProject)">
            <el-option
              v-for="item in statusOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
      </div>
      <div class="form-grid">
        <el-form-item label="优先级">
          <el-input-number v-model="form.priority" :min="0" />
        </el-form-item>
        <el-form-item label="负责人">
          <el-input :model-value="authStore.displayName" disabled />
        </el-form-item>
      </div>
      <el-form-item label="备注">
        <el-input v-model="form.remark" :rows="3" type="textarea" />
      </el-form-item>
      <el-alert
        :closable="false"
        show-icon
        title="新建项目会自动归属当前登录用户。后续接入用户管理后，可再改为可选负责人。"
        type="info"
      />
    </el-form>

    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button :disabled="!form.name" :loading="submitting" type="primary" @click="submitProject">
        保存
      </el-button>
    </template>
  </el-dialog>
</template>

<style scoped lang="scss">
.toolbar {
  display: grid;
  grid-template-columns: minmax(220px, 1fr) 160px 180px auto;
  gap: 12px;
  margin-bottom: 16px;
}

.table-panel {
  overflow: hidden;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #ffffff;
}

.pagination-row {
  display: flex;
  justify-content: flex-end;
  padding: 16px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

:deep(.el-select),
:deep(.el-input-number) {
  width: 100%;
}

@media (max-width: 900px) {
  .toolbar {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
