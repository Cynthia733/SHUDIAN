<template>
  <div class="login-page">
    <!-- 左侧图片区域 -->
    <div class="login-left">
      <img src="../assets/images/kkk.png" alt="登录背景" class="bg-image">
    </div>

    <!-- 右侧表单区域 -->
    <div class="login-right">
      <!-- 品牌标识 -->
      <div class="brand">
        <div class="logo">
          <!-- 模拟"三十电子商务"logo，实际项目中可替换为图片 -->
          <div class="logo-icon">
            <span class="dot dot1"></span>
            <span class="dot dot2"></span>
            <span class="dot dot3"></span>
            <span class="dot dot4"></span>
            <span class="dot dot5"></span>
          </div>
          <span class="logo-text">kk商务</span>
        </div>
        <h1 class="system-title">欢迎使用kk管理系统</h1>
      </div>

      <!-- 登录表单 -->
      <form v-if="!isRegister" class="login-form" @submit.prevent="handleLogin">
        <div class="form-group">
          <label for="username" class="sr-only">用户名</label>
          <input
              type="text"
              id="username"
              v-model="username"
              placeholder="用户名"
              class="form-control"
              value="admin"
          required
          >
        </div>

        <div class="form-group">
          <label for="password" class="sr-only">密码</label>
          <input
              type="password"
              id="password"
              v-model="password"
              placeholder="请输入密码"
              class="form-control"
              required
          >
        </div>

        <div class="form-group captcha-group">
          <label for="captcha" class="sr-only">验证码</label>
          <input
              type="text"
              id="captcha"
              v-model="captcha"
              placeholder="请输入验证码"
              class="form-control captcha-input"
              required
          >
          <div class="captcha-code">{{ currentCaptcha }}</div>  <!-- 验证码图片/文字 -->
          <button type="button" class="refresh-captcha" @click="refreshCaptcha">
            <i class="icon-refresh"></i>
          </button>
        </div>

        <button type="submit" class="login-btn">登录</button>

        <div class="form-footer">
          <label class="remember-me">
            <input type="checkbox" v-model="rememberMe">
            <span>记住密码</span>
          </label>
          <a href="#" class="forgot-password" @click="switchToRegister">注册账户</a>
        </div>
      </form>

      <!-- 注册表单 -->
      <form v-else class="login-form" @submit.prevent="handleRegister">
        <div class="form-group">
          <label for="reg-username" class="sr-only">用户名</label>
          <input
              type="text"
              id="reg-username"
              v-model="regUsername"
              placeholder="用户名"
              class="form-control"
              required
          >
        </div>

        <div class="form-group">
          <label for="reg-password" class="sr-only">密码</label>
          <input
              type="password"
              id="reg-password"
              v-model="regPassword"
              placeholder="请输入密码"
              class="form-control"
              required
          >
        </div>

        <div class="form-group">
          <label for="reg-confirm-password" class="sr-only">确认密码</label>
          <input
              type="password"
              id="reg-confirm-password"
              v-model="regConfirmPassword"
              placeholder="请确认密码"
              class="form-control"
              required
          >
        </div>

        <div class="form-group captcha-group">
          <label for="reg-captcha" class="sr-only">验证码</label>
          <input
              type="text"
              id="reg-captcha"
              v-model="regCaptcha"
              placeholder="请输入验证码"
              class="form-control captcha-input"
              required
          >
          <div class="captcha-code">{{ currentCaptcha }}</div>  <!-- 验证码图片/文字 -->
          <button type="button" class="refresh-captcha" @click="refreshCaptcha">
            <i class="icon-refresh"></i>
          </button>
        </div>

        <button type="submit" class="login-btn">注册</button>

        <div class="form-footer">
          <a href="#" class="forgot-password" @click="switchToLogin">返回登录</a>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'

// 表单数据
const username = ref('admin')
const password = ref('')
const captcha = ref('')
const rememberMe = ref(false)
const currentCaptcha = ref('')  // 当前验证码

// 注册表单数据
const isRegister = ref(false)
const regUsername = ref('')
const regPassword = ref('')
const regConfirmPassword = ref('')
const regCaptcha = ref('')

// 用户数据存储
const users = ref([])

const router = useRouter()

// 初始化验证码
const initCaptcha = () => {
  refreshCaptcha()

  // 添加默认用户 admin
  const storedUsers = JSON.parse(localStorage.getItem('users') || '[]')
  const defaultUser = {
    id: 1,
    username: 'admin',
    password: '123456'
  }

  if (!storedUsers.some(u => u.username === 'admin')) {
    storedUsers.push(defaultUser)
    localStorage.setItem('users', JSON.stringify(storedUsers))
  }
}

// 刷新验证码
const refreshCaptcha = () => {
  // 实际项目中应调用接口生成新验证码
  const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz0123456789'
  let newCaptcha = ''
  for (let i = 0; i < 4; i++) {
    newCaptcha += chars.charAt(Math.floor(Math.random() * chars.length))
  }
  currentCaptcha.value = newCaptcha
}

// 切换到注册表单
const switchToRegister = (e) => {
  e.preventDefault()
  isRegister.value = true
  refreshCaptcha()
}

// 切换到登录表单
const switchToLogin = (e) => {
  e.preventDefault()
  isRegister.value = false
  refreshCaptcha()
}

// 处理登录
const handleLogin = () => {
  // 简单验证
  if (!password.value) {
    alert('请输入密码')
    return
  }
  if (captcha.value.toLowerCase() !== currentCaptcha.value.toLowerCase()) {
    alert('验证码错误')
    return
  }

  // 检查用户是否存在
  const storedUsers = JSON.parse(localStorage.getItem('users') || '[]')
  const user = storedUsers.find(u => u.username === username.value && u.password === password.value)
  
  if (!user) {
    alert('用户名或密码错误')
    return
  }

  // 登录成功后设置token并跳转至首页
  localStorage.setItem('token', 'fake-jwt-token')
  localStorage.setItem('currentUser', JSON.stringify(user))
  router.push('/dashboard')
}

// 处理注册
const handleRegister = () => {
  // 简单验证
  if (!regUsername.value || !regPassword.value) {
    alert('请输入用户名和密码')
    return
  }
  if (regPassword.value !== regConfirmPassword.value) {
    alert('两次输入的密码不一致')
    return
  }
  if (regCaptcha.value.toLowerCase() !== currentCaptcha.value.toLowerCase()) {
    alert('验证码错误')
    return
  }

  // 检查用户名是否已存在
  const storedUsers = JSON.parse(localStorage.getItem('users') || '[]')
  const existingUser = storedUsers.find(u => u.username === regUsername.value)
  
  if (existingUser) {
    alert('用户名已存在')
    return
  }

  // 注册用户
  const newUser = {
    id: Date.now(),
    username: regUsername.value,
    password: regPassword.value
  }
  
  storedUsers.push(newUser)
  localStorage.setItem('users', JSON.stringify(storedUsers))
  
  alert('注册成功')
  switchToLogin()
}

// 初始化
initCaptcha()
</script>

<style scoped>
/* 基础样式重置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.login-page {
  display: flex;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
}

/* 左侧图片区域 */
.login-left {
  flex: 1;
  height: 100%;
  position: relative;
}

.bg-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center;
}

/* 右侧表单区域 */
.login-right {
  flex: 0 0 450px;
  padding: 0 60px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  background-color: #fff;
}

/* 品牌标识 */
.brand {
  margin-bottom: 60px;
}

.logo {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.logo-icon {
  display: flex;
  flex-wrap: wrap;
  width: 24px;
  height: 24px;
  margin-right: 10px;
}

.dot {
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 2px;
  margin: 0 2px 2px 0;
}

.dot1 { background-color: #4285F4; }
.dot2 { background-color: #EA4335; }
.dot3 { background-color: #FBBC05; }
.dot4 { background-color: #34A853; }
.dot5 { background-color: #4285F4; }

.logo-text {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.system-title {
  font-size: 24px;
  color: #1D2129;
  font-weight: 500;
  line-height: 1.3;
}

/* 表单样式 */
.login-form {
  /* width: 100%; */
}

.form-group {
  margin-bottom: 20px;
}

.sr-only {
  position: absolute;
  width: 1px;
  height: 1px;
  padding: 0;
  margin: -1px;
  overflow: hidden;
  clip: rect(0, 0, 0, 0);
  border: 0;
}

.form-control {
  width: 100%;
  height: 48px;
  padding: 0 15px;
  border: 1px solid #DDD;
  border-radius: 6px;
  font-size: 14px;
  transition: border-color 0.2s;
}

.form-control:focus {
  outline: none;
  border-color: #4E82FF;
  box-shadow: 0 0 0 2px rgba(78, 130, 255, 0.1);
}

/* 验证码区域 */
.captcha-group {
  display: flex;
  gap: 10px;
}

.captcha-input {
  flex: 1;
}

.captcha-code {
  width: 100px;
  height: 48px;
  background-color: #F5F7FA;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  letter-spacing: 2px;
  color: #666;
  user-select: none;
  border: 1px solid #DDD;
}

.refresh-captcha {
  width: 48px;
  height: 48px;
  border: 1px solid #DDD;
  border-radius: 6px;
  background-color: #fff;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
  transition: all 0.2s;
}

.refresh-captcha:hover {
  color: #4E82FF;
  border-color: #4E82FF;
}

.icon-refresh {
  width: 16px;
  height: 16px;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'%3E%3Cpath d='M23 4v6h-6'/%3E%3Cpath d='M1 20v-6h6'/%3E%3Cpath d='M3.51 9a9 9 0 0 1 14.85-3.36L23 10M1 14l4.64 4.36A9 9 0 0 0 20.49 15'/%3E%3C/svg%3E");
}

/* 登录按钮 */
.login-btn {
  width: 100%;
  height: 48px;
  background-color: #4E82FF;
  color: #fff;
  border: none;
  border-radius: 6px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.2s;
  margin-top: 10px;
}

.login-btn:hover {
  background-color: #3A70E0;
}

.login-btn:active {
  background-color: #2D60D0;
}

/* 表单底部 */
.form-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 15px;
  font-size: 14px;
}

.remember-me {
  display: flex;
  align-items: center;
  color: #666;
  cursor: pointer;
}

.remember-me input {
  margin-right: 5px;
  width: 14px;
  height: 14px;
}

.forgot-password {
  color: #4E82FF;
  text-decoration: none;
  transition: color 0.2s;
  cursor: pointer;
}

.forgot-password:hover {
  color: #3A70E0;
  text-decoration: underline;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .login-left {
    display: none;  /* 小屏幕隐藏左侧图片 */
  }

  .login-right {
    flex: 1;
    padding: 0 30px;
  }

  .brand {
    margin-bottom: 40px;
    margin-top: 60px;
  }
}
</style>