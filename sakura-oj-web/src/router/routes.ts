import 'vue-router'

// 扩展Vue Router的RouteMeta接口，确保meta.title是必填项
declare module 'vue-router' {
  interface RouteMeta {
    title: string;
    // 路由权限
    access: string; 
  }
}

// 定义路由类型，确保path、name和meta必填
type AppRoute = {
  path: string;
  name: string;
  component: () => Promise<any>;
  meta: {
    title: string;
    access?: string;
  };
  children?: AppRoute[];
};

export const routes: AppRoute[] = [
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
      access: 'admin' // 只有admin权限才能访问
    }
  }
]
