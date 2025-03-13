import router from './index'
import { useUserStore } from '@/stores/user'
import { hasAccess } from '@/utils/accessUtil'

// 添加全局前置守卫
router.beforeEach(async (to, from, next) => {
  // 获取用户存储
  const userStore = useUserStore()

  // 获取路由是否需要登录
  const needLogin = to.meta.isLogin

  // 获取路由需要的权限
  const accessPermission = to.meta.access as string | undefined
  
  // 检查是否已有用户信息
  let isLoggedIn = !!userStore.userInfo
  
  // 如果没有用户信息，尝试获取
  if (!isLoggedIn) {
    try {
      // 尝试获取用户信息
      const userInfo = await userStore.getUserInfo()
      isLoggedIn = !!userInfo
    } catch (error) {
      console.error('获取用户信息失败', error)
      isLoggedIn = false
    }
  }
  
  // 检查路由是否需要登录
  if (needLogin && !isLoggedIn) {
    // 需要登录但未登录，重定向到首页
    console.warn(`访问${to.path}需要登录`)
    next({ path: '/', replace: true })
    return
  }
  
  // 如果路由需要权限校验且用户已登录
  if (accessPermission && isLoggedIn) {
    // 检查用户是否有该权限
    if (hasAccess(userStore.userInfo, accessPermission)) {
      // 有权限，允许访问
      next()
    } else {
      // 无权限，重定向到首页
      console.warn(`用户没有访问${to.path}的权限: 需要 ${accessPermission}`)
      next({ path: '/', replace: true })
      return
    }
  } else {
    // 不需要权限校验或用户未登录但路由不要求登录，直接放行
    next()
  }
})

export default router