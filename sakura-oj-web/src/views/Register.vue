<template>
  <div class="register-container">
    <div class="register-content">
      <div class="register-header">
        <router-link to="/" class="logo-router-link">
          <div class="logo-container">
            <img src="@/assets/images/logo.png" alt="Sakura OJ Logo" class="logo" />
            <h1 class="site-name">Sakura OJ</h1>
          </div>
        </router-link>
        <p class="slogan">在代码的樱花雨中绽放你的才华</p>
      </div>
      
      <div class="register-form-container">
        <h2>注册</h2>
        <a-form
          ref="formRef"
          :model="form"
          layout="vertical"
          @submit="handleSubmit"
          :rules="rules"
        >
          <a-form-item field="userAccount" label="账号">
            <a-input 
              v-model="form.userAccount" 
              placeholder="请输入账号" 
              :style="{ width: '100%' }"
              allow-clear
            >
              <template #prefix>
                <icon-user />
              </template>
            </a-input>
          </a-form-item>
          
          <a-form-item field="userPassword" label="密码">
            <a-input-password 
              v-model="form.userPassword" 
              placeholder="请输入密码" 
              :style="{ width: '100%' }"
              allow-clear
            >
              <template #prefix>
                <icon-lock />
              </template>
            </a-input-password>
          </a-form-item>
          
          <a-form-item field="checkPassword" label="确认密码">
            <a-input-password 
              v-model="form.checkPassword" 
              placeholder="请再次输入密码" 
              :style="{ width: '100%' }"
              allow-clear
            >
              <template #prefix>
                <icon-lock />
              </template>
            </a-input-password>
          </a-form-item>
          
          <a-form-item>
            <a-button 
              type="primary" 
              html-type="submit" 
              long 
              :loading="loading"
              class="register-button"
            >
              注册
            </a-button>
          </a-form-item>
          
          <div class="login-link">
            <span>已有账号？</span>
            <router-link to="/login">
              <a-link>立即登录</a-link>
            </router-link>
          </div>
        </a-form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { Message } from '@arco-design/web-vue'
import { registerApi } from '@/api/auth/auth'

const router = useRouter()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  userAccount: '',
  userPassword: '',
  checkPassword: ''
})

const rules = {
  userAccount: [
    { required: true, message: '请输入账号' },
    { minLength: 4, message: '账号长度不能小于4个字符' }
  ],
  userPassword: [
    { required: true, message: '请输入密码' },
    { minLength: 8, message: '密码长度不能小于8个字符' }
  ],
  checkPassword: [
    { required: true, message: '请再次输入密码' },
    {
      validator: (value: string, callback: (error?: string) => void) => {
        if (value !== form.userPassword) {
          callback('两次输入的密码不一致')
        } else {
          callback()
        }
      }
    }
  ]
}

const handleSubmit = async (data: {
  values: Record<string, any>;
  errors: Record<string, any> | undefined;
}) => {
  if (data.errors) return
  
  try {
    loading.value = true
    const res = await registerApi({
      userAccount: form.userAccount,
      userPassword: form.userPassword,
      checkPassword: form.checkPassword
    })
    
    if (res.code === 0) {
      Message.success('注册成功，请登录')
      router.push('/login')
    } else {
      Message.error(res.message || '注册失败')
    }
  } catch (error: any) {
    console.error('注册失败', error)
    Message.error(error.message || '注册失败，请稍后再试')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-container {
  position: relative;
  display: flex;
  justify-content: center;
  align-items: flex-start;
  height: 100%;
  width: 100%;
  overflow: hidden;
}

.register-content {
  position: relative;
  z-index: 2;
  width: 100%;
  max-width: 420px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  max-height: 95vh;
  margin-top: 10vh;
}

.register-header {
  text-align: center;
  margin-bottom: 20px;
}

.logo-container {
  display: flex;
  align-items: center;
  justify-content: center;
}

.logo-router-link {
  text-decoration: none;
  display: inline-block;
  margin-bottom: 5px;
}

.logo {
  width: 40px;
  height: 40px;
  margin-right: 10px;
}

.site-name {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin: 0;
  background: linear-gradient(45deg, #ff9a9e 0%, #fad0c4 99%, #fad0c4 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.slogan {
  font-size: 14px;
  color: #666;
  margin-top: 3px;
}

.register-form-container {
  background-color: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow-y: auto;
  flex: 1;
}

.register-form-container h2 {
  text-align: center;
  margin-bottom: 16px;
  font-size: 20px;
  color: #333;
}

.register-button {
  background: linear-gradient(45deg, #ff9a9e 0%, #fad0c4 99%, #fad0c4 100%);
  border: none;
  height: 38px;
  font-size: 15px;
  transition: all 0.3s ease;
}

.register-button:hover {
  opacity: 0.9;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(255, 154, 158, 0.4);
}

.login-link {
  text-align: center;
  margin-top: 12px;
  font-size: 13px;
  color: #666;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .register-content {
    padding: 15px 10px;
    max-height: 100vh;
  }
}
</style> 