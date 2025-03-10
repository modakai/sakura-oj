import { AccessEnum } from '@/utils/accessUtil'
import 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

// 扩展Vue Router的RouteMeta接口，确保meta.title是必填项
declare module 'vue-router' {
  interface RouteMeta {
    title: string
    // 路由权限
    access?: string
    // 是否显示在菜单中
    hidden?: boolean
  }
}

export const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'home',
    component: () => import('@components/HelloWorld.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/about',
    name: 'about',
    component: () => import('@components/About.vue'),
    meta: {
      title: '关于',
      access: AccessEnum.ADMIN
    }
  }
]
