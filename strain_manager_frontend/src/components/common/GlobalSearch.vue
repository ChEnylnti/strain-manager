<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue'
import { Search } from '@element-plus/icons-vue'

const visible = ref(false)
const keyword = ref('')

function open() {
  visible.value = true
}

function close() {
  visible.value = false
  keyword.value = ''
}

function handleShortcut(event: KeyboardEvent) {
  const isSearchShortcut = (event.ctrlKey || event.metaKey) && event.key.toLowerCase() === 'k'

  if (isSearchShortcut) {
    event.preventDefault()
    open()
  }
}

onMounted(() => {
  window.addEventListener('keydown', handleShortcut)
  window.addEventListener('strain-manager:search', open)
})

onUnmounted(() => {
  window.removeEventListener('keydown', handleShortcut)
  window.removeEventListener('strain-manager:search', open)
})
</script>

<template>
  <el-dialog v-model="visible" title="全局搜索" width="640px" @closed="close">
    <el-input
      v-model="keyword"
      :prefix-icon="Search"
      autofocus
      clearable
      placeholder="搜索项目名称、保种编号、阶段或库存位置"
      size="large"
    />

    <div class="search-placeholder">
      后续接入 <code>/api/search</code> 后，将在这里展示项目和库存位置结果。
    </div>
  </el-dialog>
</template>

<style scoped lang="scss">
.search-placeholder {
  margin-top: 16px;
  padding: 20px;
  border: 1px dashed #dcdfe6;
  border-radius: 8px;
  color: #6b7280;
  font-size: 14px;
  text-align: center;
}
</style>
