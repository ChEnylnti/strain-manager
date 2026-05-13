<script setup lang="ts">
import { useRoute } from 'vue-router'

import PageHeader from '@/components/common/PageHeader.vue'
import { stageConfigs } from '@/utils/stage'

const route = useRoute()
</script>

<template>
  <PageHeader
    title="项目详情"
    :description="`项目 ID：${String(route.params.id)}，后续接入阶段表单、图片上传和状态流转。`"
  />

  <el-collapse model-value="1">
    <el-collapse-item v-for="stage in stageConfigs" :key="stage.no" :name="String(stage.no)">
      <template #title>
        <span class="stage-title">{{ stage.no }}. {{ stage.title }}</span>
      </template>

      <el-form label-position="top">
        <el-form-item label="记录内容">
          <el-input :rows="4" placeholder="后续根据阶段类型渲染具体字段" type="textarea" />
        </el-form-item>
        <el-form-item label="图片附件">
          <el-upload drag multiple action="#">
            <div>拖拽图片到这里，或点击上传</div>
          </el-upload>
        </el-form-item>
      </el-form>
    </el-collapse-item>
  </el-collapse>
</template>

<style scoped>
.stage-title {
  font-weight: 700;
}
</style>
