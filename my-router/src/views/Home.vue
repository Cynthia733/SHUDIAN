<template>
  <div class="home-container">
    <!-- 侧边栏 -->
    <Sidebar />
    
    <!-- 主内容区 -->
    <div class="main-content">
      <!-- 头部 -->
      <Header />
      
      <!-- 页面内容 -->
      <div class="content-wrapper">
        <router-view />
      </div>
    </div>
    
    <!-- AI助手组件 -->
    <AiAssistant />
  </div>
</template>

<script setup>
import { onMounted, watch } from 'vue'
import { useStore } from 'vuex'
import { useRouter } from 'vue-router'
import Sidebar from '../components/Sidebar.vue'
import Header from '../components/Header.vue'
import AiAssistant from '../components/AiAssistant.vue'

const store = useStore()
const router = useRouter()

// 检查登录状态
onMounted(() => {
  // 初始化各模块数据
  store.commit('initOrders')
  store.commit('initProducts')
  store.commit('initCategories')
  store.commit('initSettings')
  
  // 检查是否有token
  const token = localStorage.getItem('token')
  if (!token) {
    router.push('/login')
  }
  
  // 根据 settings.theme 初始化 darkMode 状态
  if (store.state.settings && store.state.settings.theme === 'dark') {
    store.commit('toggleDarkMode')
  }
})

// 监听主题设置变化
watch(
  () => store.state.settings?.theme,
  (newTheme) => {
    if (newTheme === 'dark') {
      document.body.classList.add('dark-mode')
    } else {
      document.body.classList.remove('dark-mode')
    }
  },
  { immediate: true }
)

// 监听 darkMode 状态变化
watch(
  () => store.state.darkMode,
  (newDarkMode) => {
    if (newDarkMode) {
      document.body.classList.add('dark-mode')
    } else {
      document.body.classList.remove('dark-mode')
    }
  },
  { immediate: true }
)
</script>

<style scoped>
.home-container {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.content-wrapper {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background-color: #f5f7fa;
}

/* 暗夜模式样式 */
.dark-mode .content-wrapper {
  background-color: #2c2c2c;
}
</style>