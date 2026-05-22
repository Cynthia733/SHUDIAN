<template>
  <div id="app" :class="{ 'dark-mode': isDarkMode }">
    <router-view />
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useStore } from 'vuex'

const store = useStore()

// 获取暗夜模式状态
const isDarkMode = computed(() => {
  // 优先使用store中的设置
  if (store.state.settings && store.state.settings.theme) {
    return store.state.settings.theme === 'dark';
  }
  // 否则使用state中的默认值
  return store.state.darkMode;
});

onMounted(() => {
  // 初始化设置
  if (!store.state.settings) {
    store.commit('initSettings');
  }
  
  // 初始化用户数据
  if (!store.state.users || store.state.users.length === 0) {
    store.commit('initUsers');
  }
  
  // 初始化订单数据
  if (!store.state.orders || store.state.orders.length === 0) {
    store.commit('initOrders');
  }
  
  // 初始化商品数据
  if (!store.state.products || store.state.products.length === 0) {
    store.commit('initProducts');
  }
  
  // 初始化分类数据
  if (!store.state.categories || store.state.categories.length === 0) {
    store.commit('initCategories');
  }
})
</script>

<style>
/* 全局样式重置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', Arial, sans-serif;
  line-height: 1.6;
  color: #333;
  background-color: #f5f7fa;
}

#app {
  height: 100vh;
  overflow: hidden;
}

/* 暗夜模式样式 */
.dark-mode body {
  background-color: #1a1a1a;
  color: #e0e0e0;
}

.dark-mode #app {
  background-color: #1a1a1a;
}
</style>