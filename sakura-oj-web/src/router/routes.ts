import { AccessEnum } from '@/utils/accessUtil'
import 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

// 扩展Vue Router的RouteMeta接口，确保meta.title是必填项
declare module 'vue-router' {
  interface RouteMeta {
    title: string
    // 是否需要登录
    isLogin: boolean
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
    meta: { title: '首页', isLogin: false }
  },
  {
    path: '/about',
    name: 'about',
    component: () => import('@components/About.vue'),
    meta: {
      title: '关于',
      access: AccessEnum.ADMIN,
      isLogin: false
    }
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', isLogin: false, hidden: true }
  },
  {
    path: '/editor',
    name: 'editor',
    component: () => import('@/views/EditorDemo.vue'),
    meta: { title: '代码编辑器', isLogin: false }
  },
  // 管理员题目管理路由
  {
    path: '/admin/problem',
    name: 'adminProblem',
    component: () => import('@/views/admin/problem/index.vue'),
    meta: { 
      title: '题目管理', 
      isLogin: true, 
      access: AccessEnum.ADMIN
    }
  },
  {
    path: '/admin/problem/add',
    name: 'adminProblemAdd',
    component: () => import('@/views/admin/problem/ProblemEdit.vue'),
    meta: { 
      title: '创建题目', 
      isLogin: true, 
      access: AccessEnum.ADMIN,
      hidden: true
    }
  },
  {
    path: '/admin/problem/edit/:id',
    name: 'adminProblemEdit',
    component: () => import('@/views/admin/problem/ProblemEdit.vue'),
    meta: { 
      title: '编辑题目', 
      isLogin: true, 
      access: AccessEnum.ADMIN,
      hidden: true
    }
  },
  // 用户题库页面路由
  {
    path: '/problem',
    name: 'problemBank',
    component: () => import('@/views/problem/index.vue'),
    meta: { 
      title: '题库', 
      isLogin: false
    }
  },
  {
    path: '/problem/:id',
    name: 'problemDetail',
    component: () => import('@/views/problem/Detail.vue'),
    meta: { 
      title: '题目详情', 
      isLogin: false,
      hidden: true
    }
  },
  // 发布题解页面路由
  {
    path: '/problem/solution/publish',
    name: 'solutionPublish',
    component: () => import('@/views/problem/SolutionPublish.vue'),
    meta: { 
      title: '发布题解', 
      isLogin: true,
      hidden: true
    }
  }
]
