<template>
  <div class="header">
    <div class="logo">
      <div class="v-shape"></div>
      <span>kk商城后台管理系统</span>
    </div>
    <div class="header-actions">
      <button @click="toggleDarkMode" class="theme-toggle">
        {{ isDarkMode ? '浅色模式' : '深色模式' }}
      </button>
      <button @click="handleLogout" class="logout-btn">退出登录</button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { computed } from 'vue'

const router = useRouter()
const store = useStore()

// 获取暗夜模式状态
const isDarkMode = computed(() => store.state.darkMode)

// 切换暗夜模式
const toggleDarkMode = () => {
  store.commit('toggleDarkMode')
  // 同步更新 settings.theme
  const newTheme = store.state.darkMode ? 'dark' : 'light'
  if (store.state.settings) {
    store.commit('updateSettings', { ...store.state.settings, theme: newTheme })
  }
}

// 退出登录
const handleLogout = () => {
  store.commit('logout') // 更新登录状态
  router.push('/login') // 跳转到登录页
}
</script>

<style scoped>
.header {
  height: 70px;
  background: linear-gradient(90deg, #ffb6c1, #ffaab3);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 30px;
  color: white;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

/* 暗夜模式下的头部样式 */
.dark-mode .header {
  background: linear-gradient(90deg, #2c2c2c, #1a1a1a);
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.3);
}

.logo {
  display: flex;
  align-items: center;
}

.logo span {
  margin-left: 15px;
  font-size: 20px;
  font-weight: 600;
}

.v-shape {
  width: 0;
  height: 0;
  border-left: 18px solid transparent;
  border-right: 18px solid transparent;
  border-bottom: 30px solid white;
  transform: rotate(180deg);
  filter: drop-shadow(0 0 2px rgba(0, 0, 0, 0.2));
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 15px;
}

.theme-toggle,
.logout-btn {
  padding: 8px 20px;
  background: transparent;
  color: white;
  border: 1px solid rgba(255, 255, 255, 0.8);
  border-radius: 20px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.3s ease;
}

.theme-toggle:hover,
.logout-btn:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-2px);
}

/* 暗夜模式下的按钮样式 */
.dark-mode .theme-toggle,
.dark-mode .logout-btn {
  color: #e0e0e0;
  border: 1px solid rgba(224, 224, 224, 0.3);
}

.dark-mode .theme-toggle:hover,
.dark-mode .logout-btn:hover {
  background: rgba(224, 224, 224, 0.1);
}
</style>