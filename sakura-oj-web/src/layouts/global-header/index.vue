<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useBreakpoint } from '@/hooks/useBreakpoint'
import { routes } from '@/router/routes'
import { useUserStore } from '@/stores/user'
const { breakpoint, isMobile } = useBreakpoint()
const userStore = useUserStore()


// 计算菜单模式：移动端为垂直模式，其他为水平模式
const menuMode = computed(() => (isMobile() ? 'vertical' : 'horizontal'))

const router = useRouter()
const route = useRoute()

// 使用计算属性来跟踪当前路由路径，确保刷新页面后也能保持当前菜单激活状态
const selectedKeys = computed(() => [route.path])
const handleSelect = (key: string) => {
  router.push({ path: key })
}
</script>

<template>
  <a-row class="global-header" align="center" :wrap="false">
    <a-col  class="logo" flex="100px">
      <!-- Logo移出菜单，放在导航前面 -->
      <img src="@assets/vue.svg" alt="logo" />
    </a-col>
    <a-col flex="auto">
      <!-- 桌面端导航 -->
      <div class="desktop-menu">
        <a-menu :mode="menuMode" :breakpoint="breakpoint" :selected-keys="selectedKeys" @menu-item-click="handleSelect">
          <a-menu-item v-for="route in routes" :key="route.path">
            {{ route.meta.title }}
          </a-menu-item>
        </a-menu>
      </div>
    </a-col>
    <a-col flex="100px">
      <div>
        {{ userStore.userInfo.username }}
      </div>
    </a-col>
  </a-row>
</template>

<style scoped>


.logo {
  height: 32px;
  text-align: center;
}

/* 响应式调整 */
@media (max-width: 576px) {
  .logo {
    height: 28px;
  }
}
</style>
