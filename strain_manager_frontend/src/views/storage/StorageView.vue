<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { Plus, Refresh } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import { getProjectsApi } from '@/api/project'
import {
  createStorageBoxApi,
  getStorageBoxesApi,
  placeProjectInWellApi,
  removeWellApi,
} from '@/api/storage'
import PageHeader from '@/components/common/PageHeader.vue'
import type { Project } from '@/types/project'
import type { StorageBox, StorageWell } from '@/types/storage'

const loading = ref(false)
const creating = ref(false)
const placing = ref(false)
const boxes = ref<StorageBox[]>([])
const activeBoxId = ref('')
const activeWellCode = ref('')
const projects = ref<Project[]>([])
const createDialogVisible = ref(false)
const placeDialogVisible = ref(false)

const createForm = reactive({
  name: '',
  type: 'other',
  rowsCount: 9,
  colsCount: 9,
  description: '',
})

const placeForm = reactive({
  projectId: '',
  remark: '',
})

const activeBox = computed(() => boxes.value.find((box) => box.id === activeBoxId.value) || boxes.value[0])
const activeWell = computed(() => findWell(activeWellCode.value))

async function loadBoxes() {
  loading.value = true

  try {
    boxes.value = await getStorageBoxesApi()
    const firstBox = boxes.value[0]
    if (!activeBoxId.value && firstBox) {
      activeBoxId.value = firstBox.id
    }
  } finally {
    loading.value = false
  }
}

async function loadProjects() {
  const data = await getProjectsApi({ page: 1, size: 200 })
  projects.value = data.items
}

function openCreateDialog() {
  createForm.name = ''
  createForm.type = 'other'
  createForm.rowsCount = 9
  createForm.colsCount = 9
  createForm.description = ''
  createDialogVisible.value = true
}

async function createBox() {
  creating.value = true

  try {
    const box = await createStorageBoxApi(createForm)
    boxes.value = [box, ...boxes.value]
    activeBoxId.value = box.id
    createDialogVisible.value = false
    ElMessage.success('菌种盒已创建')
  } finally {
    creating.value = false
  }
}

function wellCode(row: number, col: number) {
  return `${String.fromCharCode(64 + row)}${col}`
}

function findWell(code: string): StorageWell | undefined {
  return activeBox.value?.wells.find((well) => well.wellCode === code)
}

function openPlaceDialog(code: string) {
  activeWellCode.value = code
  placeForm.projectId = ''
  placeForm.remark = ''

  if (activeWell.value) {
    return
  }

  placeDialogVisible.value = true
}

async function placeProject() {
  if (!activeBox.value || !activeWellCode.value) {
    return
  }

  placing.value = true

  try {
    await placeProjectInWellApi(activeBox.value.id, activeWellCode.value, placeForm)
    await loadBoxes()
    placeDialogVisible.value = false
    ElMessage.success('项目已放入孔位')
  } finally {
    placing.value = false
  }
}

async function removeWell(code: string) {
  if (!activeBox.value) {
    return
  }

  try {
    await ElMessageBox.confirm(`确认清空孔位 ${code}？`, '清空孔位', {
      type: 'warning',
    })
  } catch {
    return
  }

  await removeWellApi(activeBox.value.id, code)
  await loadBoxes()
  ElMessage.success('孔位已清空')
}

function typeLabel(type: string) {
  if (type === 'ecoli') return '大肠杆菌'
  if (type === 'aspergillus') return '曲霉'
  return '其他'
}

onMounted(async () => {
  await Promise.all([loadBoxes(), loadProjects()])
})
</script>

<template>
  <PageHeader title="菌种库存" description="管理菌种盒、暂存栏和孔位分配。">
    <template #actions>
      <el-button :icon="Refresh" @click="loadBoxes">刷新</el-button>
      <el-button :icon="Plus" type="primary" @click="openCreateDialog">新建菌种盒</el-button>
    </template>
  </PageHeader>

  <el-row :gutter="16">
    <el-col :lg="6" :xs="24">
      <el-card v-loading="loading" shadow="never">
        <template #header>菌种盒</template>
        <el-empty v-if="boxes.length === 0" description="暂无菌种盒" />
        <el-menu v-else v-model="activeBoxId" class="box-menu" @select="activeBoxId = String($event)">
          <el-menu-item v-for="box in boxes" :key="box.id" :index="box.id">
            <span>{{ box.name }}</span>
            <el-tag class="box-tag" size="small">{{ box.occupiedCount }}</el-tag>
          </el-menu-item>
        </el-menu>
      </el-card>
    </el-col>

    <el-col :lg="18" :xs="24">
      <el-card shadow="never">
        <template #header>
          <div class="card-header">
            <span>{{ activeBox?.name || '菌种盒网格' }}</span>
            <el-tag v-if="activeBox">{{ typeLabel(activeBox.type) }}</el-tag>
          </div>
        </template>

        <el-empty v-if="!activeBox" description="请先创建菌种盒" />
        <div v-else class="storage-grid">
          <div v-for="row in activeBox.rowsCount" :key="row" class="storage-row">
            <button
              v-for="col in activeBox.colsCount"
              :key="col"
              class="well-cell"
              :class="{ occupied: Boolean(findWell(wellCode(row, col))) }"
              @click="openPlaceDialog(wellCode(row, col))"
              @dblclick="findWell(wellCode(row, col)) && removeWell(wellCode(row, col))"
            >
              <span>{{ wellCode(row, col) }}</span>
              <small v-if="findWell(wellCode(row, col))">
                {{ findWell(wellCode(row, col))?.projectName }}
              </small>
            </button>
          </div>
        </div>
      </el-card>
    </el-col>
  </el-row>

  <el-dialog v-model="createDialogVisible" title="新建菌种盒" width="520px">
    <el-form label-position="top">
      <el-form-item label="名称">
        <el-input v-model="createForm.name" />
      </el-form-item>
      <div class="form-grid">
        <el-form-item label="类型">
          <el-select v-model="createForm.type">
            <el-option label="大肠杆菌" value="ecoli" />
            <el-option label="曲霉" value="aspergillus" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="规格">
          <el-input-number v-model="createForm.rowsCount" :min="1" :max="26" />
          <span class="spec-times">x</span>
          <el-input-number v-model="createForm.colsCount" :min="1" :max="24" />
        </el-form-item>
      </div>
      <el-form-item label="说明">
        <el-input v-model="createForm.description" :rows="3" type="textarea" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="createDialogVisible = false">取消</el-button>
      <el-button :disabled="!createForm.name" :loading="creating" type="primary" @click="createBox">
        保存
      </el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="placeDialogVisible" :title="`放入孔位 ${activeWellCode}`" width="520px">
    <el-form label-position="top">
      <el-form-item label="项目">
        <el-select v-model="placeForm.projectId" filterable placeholder="选择项目">
          <el-option v-for="project in projects" :key="project.id" :label="project.name" :value="project.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="placeForm.remark" :rows="3" type="textarea" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="placeDialogVisible = false">取消</el-button>
      <el-button :disabled="!placeForm.projectId" :loading="placing" type="primary" @click="placeProject">
        放入
      </el-button>
    </template>
  </el-dialog>
</template>

<style scoped lang="scss">
.box-menu {
  border-right: 0;
}

.box-tag {
  margin-left: auto;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.storage-grid {
  display: grid;
  gap: 8px;
  overflow-x: auto;
}

.storage-row {
  display: grid;
  grid-template-columns: repeat(var(--cols, 9), 76px);
  gap: 8px;
}

.well-cell {
  display: grid;
  width: 76px;
  height: 58px;
  align-content: center;
  gap: 4px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  background: #ffffff;
  color: #6b7280;
  cursor: pointer;
}

.well-cell.occupied {
  border-color: #67c23a;
  background: #f0f9eb;
  color: #14532d;
}

.well-cell small {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.spec-times {
  margin: 0 8px;
}

@media (max-width: 720px) {
  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
