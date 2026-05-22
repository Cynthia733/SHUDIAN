<template>
  <div class="sidebar">
    <ul class="menu">
      <li :class="{ active: $route.path === '/dashboard' || $route.path === '/dashboard/' }">
        <router-link to="/dashboard">
          <i class="menu-icon">📊</i>
          数据显示
        </router-link>
      </li>
      <li :class="{ active: $route.path === '/dashboard/users' || $route.path === '/dashboard/users/' }">
        <router-link to="/dashboard/users">
          <i class="menu-icon">👥</i>
          用户管理
        </router-link>
      </li>
      <li :class="{ active: $route.path === '/dashboard/orders' }">
        <router-link to="/dashboard/orders">
          <i class="menu-icon">📦</i>
          订单管理
        </router-link>
      </li>
      <li :class="{ active: $route.path === '/dashboard/products' }">
        <router-link to="/dashboard/products">
          <i class="menu-icon">🛍️</i>
          商品管理
        </router-link>
      </li>
      <li :class="{ active: $route.path === '/dashboard/categories' }">
        <router-link to="/dashboard/categories">
          <i class="menu-icon">🏷️</i>
          分类管理
        </router-link>
      </li>
      <li :class="{ active: $route.path === '/dashboard/settings' }">
        <router-link to="/dashboard/settings">
          <i class="menu-icon">⚙️</i>
          系统设置
        </router-link>
      </li>
    </ul>
  </div>
</template>

<script setup>
// 侧边栏导航组件
</script>

<style scoped>
/* 保持原有样式不变 */
.sidebar {
  width: 220px;
  background: white;
  border-right: 1px solid #eee;
  height: 100%;
  box-shadow: 2px 0 10px rgba(0, 0, 0, 0.05);
  padding-top: 20px;
}

.menu {
  list-style: none;
  padding: 0;
  margin: 0;
}

.menu li {
  padding: 0 15px;
  margin-bottom: 5px;
}

.menu li a, .menu li router-link {
  display: flex;
  align-items: center;
  padding: 15px;
  color: #606266;
  text-decoration: none;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.menu li.active a, .menu li.active router-link {
  background: #fff0f5;
  color: #ffb6c1;
  font-weight: 500;
}

.menu li a:hover, .menu li router-link:hover {
  background: #fff0f5;
  color: #ffb6c1;
  transform: translateX(5px);
}

.menu-icon {
  margin-right: 12px;
  font-size: 18px;
}
</style>