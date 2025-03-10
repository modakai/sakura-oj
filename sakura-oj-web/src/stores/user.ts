import { AccessEnum } from '@/utils/accessUtil'
import { defineStore } from 'pinia'
import { ref } from 'vue'

// 你可以任意命名 `defineStore()` 的返回值，但最好使用 store 的名字，同时以 `use` 开头且以 `Store` 结尾。
// (比如 `useUserStore`，`useCartStore`，`useProductStore`)
// 第一个参数是你的应用中 Store 的唯一 ID。
export const useUserStore = defineStore('user', () =>  {
    // 登录用户信息
    const userInfo = ref({
        username: 'sakura',
        userRole: AccessEnum.ADMIN
    })
    
    // 获取用户信息
    const getUserInfo = () => {
        return userInfo.value
    }
    
    return {
        userInfo,
        getUserInfo,
    }
})