<script setup lang="ts">
import { computed, reactive, watch } from 'vue'

import type { StageConfig } from '@/types/project'
import type { StageRecord, StageRecordPayload } from '@/types/project'

const props = defineProps<{
  stage: StageConfig
  record?: StageRecord | null
  saving?: boolean
}>()

const emit = defineEmits<{
  save: [payload: StageRecordPayload]
}>()

const form = reactive({
  method: '',
  description: '',
  preservationId: '',
  preservationDate: '',
  payloadText: '{}',
})

const showMethod = computed(() => [1, 2, 3].includes(props.stage.no))
const showDescription = computed(() => [4, 6].includes(props.stage.no))
const showPreservation = computed(() => [5, 7].includes(props.stage.no))

watch(
  () => props.record,
  (record) => {
    form.method = record?.method || ''
    form.description = record?.description || ''
    form.preservationId = record?.preservationId || ''
    form.preservationDate = record?.preservationDate || ''
    form.payloadText = JSON.stringify(record?.payload || {}, null, 2)
  },
  {
    immediate: true,
  },
)

function normalizePayload() {
  if (!form.payloadText.trim()) {
    return {}
  }

  try {
    const parsed = JSON.parse(form.payloadText)
    return parsed && typeof parsed === 'object' && !Array.isArray(parsed) ? parsed : {}
  } catch {
    return {}
  }
}

function submit() {
  emit('save', {
    method: form.method,
    description: form.description,
    preservationId: form.preservationId,
    preservationDate: form.preservationDate,
    payload: normalizePayload(),
  })
}
</script>

<template>
  <el-form class="stage-form" label-position="top">
    <el-form-item v-if="showMethod" label="构建方法">
      <el-input v-model="form.method" :rows="4" type="textarea" />
    </el-form-item>

    <el-form-item v-if="showDescription" label="结果描述">
      <el-input v-model="form.description" :rows="4" type="textarea" />
    </el-form-item>

    <div v-if="showPreservation" class="form-grid">
      <el-form-item label="保种编号">
        <el-input v-model="form.preservationId" />
      </el-form-item>
      <el-form-item label="保种日期">
        <el-date-picker
          v-model="form.preservationDate"
          format="YYYY-MM-DD"
          type="date"
          value-format="YYYY-MM-DD"
        />
      </el-form-item>
    </div>

    <el-form-item label="扩展 JSON">
      <el-input v-model="form.payloadText" :rows="5" type="textarea" />
    </el-form-item>

    <div class="form-actions">
      <el-button :loading="saving" type="primary" @click="submit">保存阶段记录</el-button>
    </div>
  </el-form>
</template>

<style scoped lang="scss">
.stage-form {
  padding-top: 6px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
}

:deep(.el-date-editor.el-input) {
  width: 100%;
}

@media (max-width: 720px) {
  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
