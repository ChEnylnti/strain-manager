<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  Box,
  CircleCheck,
  Clock,
  DataAnalysis,
  Document,
  Fold,
  Goods,
  Grid,
  Lock,
  Monitor,
  Search,
  Setting,
  SwitchButton,
  User,
} from '@element-plus/icons-vue'

import GlobalSearch from '@/components/common/GlobalSearch.vue'
import { appRoutes } from '@/router'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const iconMap = {
  Box,
  CircleCheck,
  Clock,
  DataAnalysis,
  Document,
  Fold,
  Goods,
  Grid,
  Lock,
  Monitor,
  Setting,
  User,
}

const menuItems = computed(() => {
  const root = appRoutes.find((item) => item.path === '/')

  return (root?.children || []).filter((item) => {
    if (item.meta?.hiddenInMenu) {
      return false
    }

    return authStore.hasPermission(item.meta?.permission)
  })
})

const activeMenu = computed(() => route.path)

function goSearch() {
  window.dispatchEvent(new CustomEvent('strain-manager:search'))
}

async function logout() {
  await authStore.logout()
  router.push('/login')
}
</script>

<template>
  <el-container class="app-shell">
    <el-aside class="app-sidebar" width="248px">
      <div class="brand">
        <div class="brand-mark">SM</div>
        <div>
          <div class="brand-name">Strain Manager</div>
          <div class="brand-subtitle">菌株管理器</div>
        </div>
      </div>

      <el-menu class="app-menu" :default-active="activeMenu" router>
        <el-menu-item
          v-for="item in menuItems"
          :key="item.path"
          :index="`/${String(item.path)}`"
        >
          <el-icon v-if="item.meta?.icon">
            <component :is="iconMap[item.meta.icon as keyof typeof iconMap]" />
          </el-icon>
          <span>{{ item.meta?.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="app-header" height="64px">
        <div class="header-left">
          <el-button :icon="Fold" text />
          <el-button class="search-button" :icon="Search" @click="goSearch">
            搜索项目、保种编号或孔位
          </el-button>
        </div>

        <div class="header-right">
          <span class="user-name">{{ authStore.displayName }}</span>
          <el-button :icon="SwitchButton" text @click="logout">退出</el-button>
        </div>
      </el-header>

      <el-main class="app-main">
        <RouterView />
      </el-main>
    </el-container>

    <GlobalSearch />
  </el-container>
</template>

<style scoped lang="scss">
.app-shell {
  min-height: 100vh;
  background: #f5f7fb;
}

.app-sidebar {
  border-right: 1px solid #e4e7ed;
  background: #ffffff;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  height: 64px;
  padding: 0 20px;
  border-bottom: 1px solid #e4e7ed;
}

.brand-mark {
  display: grid;
  width: 36px;
  height: 36px;
  place-items: center;
  border-radius: 8px;
  background: #14532d;
  color: #ffffff;
  font-size: 13px;
  font-weight: 700;
}

.brand-name {
  color: #111827;
  font-size: 16px;
  font-weight: 700;
  line-height: 1.2;
}

.brand-subtitle {
  margin-top: 2px;
  color: #6b7280;
  font-size: 12px;
}

.app-menu {
  border-right: 0;
  padding: 8px;
}

.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #e4e7ed;
  background: #ffffff;
}

.header-left,
.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.search-button {
  width: 320px;
  justify-content: flex-start;
  color: #6b7280;
}

.user-name {
  color: #374151;
  font-size: 14px;
}

.app-main {
  padding: 24px;
}

@media (max-width: 900px) {
  .app-sidebar {
    display: none;
  }

  .search-button {
    width: auto;
  }

  .app-main {
    padding: 16px;
  }
}
</style>
