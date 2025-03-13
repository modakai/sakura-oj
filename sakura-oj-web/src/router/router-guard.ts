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
  
  // 检查是否需要登录
  if (needLogin) {
    // 如果用户信息不存在，尝试获取用户信息
    if (!userStore.userInfo) {
      try {
        // 调用getUserInfo获取用户信息
        const userInfo = await userStore.getUserInfo()
        if (!userInfo) {
          // 获取用户信息失败，重定向到首页
          console.warn(`访问${to.path}需要登录`)
          next({ path: '/', replace: true })
          return
        }
      } catch (error) {
        console.error('获取用户信息失败', error)
        next({ path: '/', replace: true })
        return
      }
    }
  }

  // 如果路由需要权限校验
  if (accessPermission) {
    // 检查用户是否有该权限
    if (hasAccess(userStore.userInfo, accessPermission)) {
      // 有权限，允许访问
      next()
    } else {
      // 无权限，可以重定向到无权限页面或者首页
      // 也可以根据业务需求进行其他处理，比如弹出提示等
      console.warn(`用户没有访问${to.path}的权限: 需要 ${accessPermission}`)
      next({ path: '/', replace: true })
    }
  } else {
    // 不需要权限校验的路由，直接放行
    next()
  }
})

export default router

