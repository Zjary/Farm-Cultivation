<template>
  <div class="login-container">
    <el-form
      ref="loginFormRef"
      :model="loginForm"
      :rules="loginRules"
      class="login-form"
      auto-complete="on"
      label-position="left"
    >
      <div class="title-container">
        <h3 class="title">农业种植溯源系统</h3>
      </div>

      <el-form-item prop="username">
        <el-input
          v-model="loginForm.username"
          placeholder="用户名"
          name="username"
          type="text"
          tabindex="1"
          auto-complete="on"
          prefix-icon="User"
        />
      </el-form-item>

      <el-form-item prop="password">
        <el-input
          v-model="loginForm.password"
          placeholder="密码"
          name="password"
          :type="passwordType"
          tabindex="2"
          auto-complete="on"
          prefix-icon="Lock"
          show-password
          @keyup.enter="handleLogin"
        />
      </el-form-item>

      <div class="options">
        <el-checkbox v-model="rememberMe">记住我</el-checkbox>
        <el-link type="primary" :underline="false">忘记密码？</el-link>
      </div>

      <el-button
        :loading="loading"
        type="primary"
        style="width: 100%; margin-bottom: 30px"
        @click.prevent="handleLogin"
      >
        登录
      </el-button>

      <div class="register-link">
        还没有账号？<el-link type="primary" :underline="false" @click="goToRegister">立即注册</el-link>
      </div>
    </el-form>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loginForm = reactive({
  username: '',
  password: '',
})

const loginRules = {
  username: [{ required: true, trigger: 'blur', message: '请输入用户名' }],
  password: [{ required: true, trigger: 'blur', message: '请输入密码' }],
}

const passwordType = ref('password')
const loading = ref(false)
const rememberMe = ref(false)

const handleLogin = async () => {
  loading.value = true
  try {
    const response = await userStore.login({
      username: loginForm.username,
      password: loginForm.password
    })
    
    console.log('登录成功，完整响应:', JSON.stringify(response, null, 2))
    console.log('userStore.userId:', userStore.userId)
    console.log('localStorage userId:', localStorage.getItem('userId'))
    
    // 获取用户信息和权限
    try {
      await userStore.getInfo()
      console.log('getInfo后userStore.userId:', userStore.userId)
    } catch (error) {
      console.error('获取用户信息失败:', error)
      // 即使获取用户信息失败，也允许登录
    }
    
    ElMessage.success('登录成功')
    const redirect = route.query.redirect as string || '/'
    router.push(redirect)
  } catch (error: any) {
    console.error('Login error:', error)
    ElMessage.error(error.message || '登录失败')
  } finally {
    loading.value = false
  }
}

const goToRegister = () => {
  router.push('/register')
}
</script>

<style lang="scss" scoped>
.login-container {
  min-height: 100vh;
  width: 100%;
  background-color: #2d3a4b;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;

  .login-form {
    position: relative;
    width: 400px;
    max-width: 100%;
    padding: 35px 35px 15px 35px;
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);

    .title-container {
      position: relative;
      .title {
        font-size: 26px;
        color: #333;
        margin: 0px auto 40px auto;
        text-align: center;
        font-weight: bold;
      }
    }

    .options {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;
    }

    .register-link {
      text-align: center;
      font-size: 14px;
      color: #666;
    }
  }
}
</style>