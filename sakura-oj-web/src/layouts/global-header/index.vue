<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter, useRoute, type RouteRecordRaw } from 'vue-router'
import { useBreakpoint } from '@/hooks/useBreakpoint'
import { routes } from '@/router/routes'
import { useUserStore } from '@/stores/user'
import { hasAccess } from '@/utils/accessUtil'
const { breakpoint, isMobile } = useBreakpoint()
const userStore = useUserStore()
const router = useRouter()

// 计算菜单模式：移动端为垂直模式，其他为水平模式
const menuMode = computed(() => (isMobile() ? 'vertical' : 'horizontal'))

const route = useRoute()
const visibleRoutes = computed((): RouteRecordRaw[] => routes.filter(item => {
  if (item.meta?.hidden) {
    return false
  }
  if (item.meta?.access) {
    console.log('item.meta?.access', item.meta?.access)
    return hasAccess(userStore.userInfo, item.meta?.access)
  }
  return true
}))

// 使用计算属性来跟踪当前路由路径，确保刷新页面后也能保持当前菜单激活状态
const selectedKeys = computed(() => [route.path])
const handleSelect = (key: string) => {
  router.push({ path: key })
}

// 跳转到登录页
const goToLogin = () => {
  router.push('/login')
}
</script>

<template>
  <a-row class="global-header" align="center" :wrap="false">
    <a-col class="logo-container" flex="100px">
      <!-- Logo移出菜单，放在导航前面 -->
      <router-link to="/" class="logo-link">
        <img src="@assets/images/logo-new.png" alt="Sakura OJ" class="logo-image" />
      </router-link>
    </a-col>
    <a-col flex="auto">
      <!-- 桌面端导航 -->
      <div class="desktop-menu">
        <a-menu :mode="menuMode" :breakpoint="breakpoint" :selected-keys="selectedKeys" @menu-item-click="handleSelect">
          <a-menu-item v-for="item in visibleRoutes" :key="item.path">
            {{ item.meta?.title }}
          </a-menu-item>
        </a-menu>
      </div>
    </a-col>
    <a-col flex="100px">
      <div class="user-info">
        <template v-if="userStore.userInfo">
          {{ userStore.userInfo.userName }}
        </template>
        <a-button v-else type="primary" size="small" @click="goToLogin">
          登录
        </a-button>
      </div>
    </a-col>
  </a-row>
</template>

<style scoped>
.global-header {
  width: 100%;
  height: 100%;
  padding: 0 16px;
}

.logo-container {
  display: flex;
  align-items: center;
  justify-content: space-around;
  height: 100%;
}

.logo-link {
  display: flex;
  align-items: center;
  text-decoration: none;
}

.logo-image {
  height: 36px;
  width: auto;
  object-fit: contain;
  transition: all 0.3s ease;
}

.user-info {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  height: 100%;
  font-weight: 500;
  color: var(--color-text-1);
}

/* 响应式调整 */
@media (max-width: 576px) {
  .global-header {
    padding: 0 10px;
  }
  
  .logo-image {
    height: 28px;
  }
}

@media (min-width: 768px) and (max-width: 1200px) {
  .logo-image {
    height: 32px;
  }
}

@media (min-width: 1200px) {
  .logo-image {
    height: 36px;
  }
}
</style>
