<template>
  <div class="user-detail-container" v-if="route.params.id">
    <div class="page-header">
      <h3>用户管理</h3>
      <div class="header-actions">
        <button class="btn-secondary" @click="goBack">取消</button>
      </div>
    </div>
    
    <div class="card user-info-card">
      <div class="info-row">
        <span class="info-label">用户ID:</span>
        <span class="info-value">{{ user.id }}</span>
      </div>
      <div class="info-row">
        <span class="info-label">姓名:</span>
        <span class="info-value">{{ user.name }}</span>
      </div>
      <div class="info-row">
        <span class="info-label">等级:</span>
        <span class="info-value">
          <span class="level-tag" :class="'level-' + user.level.toLowerCase()">
            {{ user.level }}
          </span>
        </span>
      </div>
      <div class="info-row">
        <span class="info-label">联系方式:</span>
        <span class="info-value">{{ user.phone }}</span>
      </div>
      <div class="info-row">
        <span class="info-label">邮箱:</span>
        <span class="info-value">{{ user.email }}</span>
      </div>
      <div class="info-row">
        <span class="info-label">地址:</span>
        <span class="info-value">{{ user.address || '暂无地址信息' }}</span>
      </div>
    </div>
  </div>
  
  <div class="user-management-container" v-else>
    <div class="page-header">
      <h3>用户管理</h3>
      <div class="header-actions">
        <input 
          type="text" 
          v-model="searchKeyword" 
          placeholder="搜索用户" 
          class="search-input"
        />
        <button class="btn-primary" @click="showAddUserModal = true">添加用户</button>
        <button class="btn-secondary" @click="exportUserData">导出数据</button>
        <button class="btn-secondary" @click="importUserData">导入数据</button>
        <input type="file" ref="userFileInput" @change="handleUserImport" accept=".json" style="display: none;" />
      </div>
    </div>
    <div class="card table-container">
      <table class="table user-table">
        <thead>
          <tr>
            <th>用户ID</th>
            <th>姓名</th>
            <th>等级</th>
            <th>联系方式</th>
            <th>邮箱</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="user in filteredUsers" :key="user.id">
            <td>{{ user.id }}</td>
            <td>{{ user.name }}</td>
            <td>
              <span class="level-tag" :class="'level-' + user.level.toLowerCase()">
                {{ user.level }}
              </span>
            </td>
            <td>{{ user.phone }}</td>
            <td>{{ user.email }}</td>
            <td>
              <router-link :to="`/dashboard/users/${user.id}`" class="detail-link">详情</router-link>
              <button class="edit-btn" @click="editUser(user)">编辑</button>
              <button class="delete-btn" @click="deleteUser(user.id)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
    
    <!-- 添加用户模态框 -->
    <div v-if="showAddUserModal" class="modal-overlay" @click="showAddUserModal = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>添加用户</h3>
          <button class="close-button" @click="showAddUserModal = false">&times;</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="addUser">
            <div class="form-group">
              <label for="userName">姓名:</label>
              <input
                  type="text"
                  id="userName"
                  v-model="newUser.name"
                  class="form-control"
                  required
              />
            </div>
            <div class="form-group">
              <label for="userPhone">联系方式:</label>
              <input
                  type="text"
                  id="userPhone"
                  v-model="newUser.phone"
                  class="form-control"
                  required
              />
            </div>
            <div class="form-group">
              <label for="userEmail">邮箱:</label>
              <input
                  type="email"
                  id="userEmail"
                  v-model="newUser.email"
                  class="form-control"
                  required
              />
            </div>
            <div class="form-group">
              <label for="userLevel">等级:</label>
              <select id="userLevel" v-model="newUser.level" class="form-control" required>
                <option value="">请选择等级</option>
                <option value="一级客户">一级客户</option>
                <option value="二级客户">二级客户</option>
                <option value="三级客户">三级客户</option>
                <option value="四级客户">四级客户</option>
              </select>
            </div>
            <div class="form-group">
              <label for="userAddress">地址:</label>
              <input
                  type="text"
                  id="userAddress"
                  v-model="newUser.address"
                  class="form-control"
              />
            </div>
            <div class="form-actions">
              <button type="button" class="btn-secondary" @click="showAddUserModal = false">取消</button>
              <button type="submit" class="btn-primary">添加</button>
            </div>
          </form>
        </div>
      </div>
    </div>
    
    <!-- 编辑用户模态框 -->
    <div v-if="showEditUserModal" class="modal-overlay" @click="showEditUserModal = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>编辑用户</h3>
          <button class="close-button" @click="showEditUserModal = false">&times;</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="updateUser">
            <div class="form-group">
              <label for="editUserName">姓名:</label>
              <input
                  type="text"
                  id="editUserName"
                  v-model="editUserForm.name"
                  class="form-control"
                  required
              />
            </div>
            <div class="form-group">
              <label for="editUserPhone">联系方式:</label>
              <input
                  type="text"
                  id="editUserPhone"
                  v-model="editUserForm.phone"
                  class="form-control"
                  required
              />
            </div>
            <div class="form-group">
              <label for="editUserEmail">邮箱:</label>
              <input
                  type="email"
                  id="editUserEmail"
                  v-model="editUserForm.email"
                  class="form-control"
                  required
              />
            </div>
            <div class="form-group">
              <label for="editUserLevel">等级:</label>
              <select id="editUserLevel" v-model="editUserForm.level" class="form-control" required>
                <option value="">请选择等级</option>
                <option value="一级客户">一级客户</option>
                <option value="二级客户">二级客户</option>
                <option value="三级客户">三级客户</option>
                <option value="四级客户">四级客户</option>
              </select>
            </div>
            <div class="form-group">
              <label for="editUserAddress">地址:</label>
              <input
                  type="text"
                  id="editUserAddress"
                  v-model="editUserForm.address"
                  class="form-control"
              />
            </div>
            <div class="form-actions">
              <button type="button" class="btn-secondary" @click="showEditUserModal = false">取消</button>
              <button type="submit" class="btn-primary">保存</button>
            </div>
          </form>
        </div>
      </div>
    </div>
    
    <!-- 用户地区分布图 -->
    <div class="card charts-container">
      <div ref="chartContainer" class="chart-wrapper"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, nextTick, watch, reactive } from 'vue'
import { useStore } from 'vuex'
import { useRoute, useRouter } from 'vue-router'
import * as echarts from 'echarts'

const route = useRoute()
const router = useRouter()
const store = useStore()

const user = ref({
  id: '',
  name: '',
  level: '',
  phone: '',
  email: '',
  address: ''
})

const searchKeyword = ref('')
const chartContainer = ref(null)
const userFileInput = ref(null)
let chartInstance = null

// 控制添加用户模态框显示
const showAddUserModal = ref(false)
// 控制编辑用户模态框显示
const showEditUserModal = ref(false)

// 新用户数据
const newUser = reactive({
  name: '',
  phone: '',
  email: '',
  level: '',
  address: ''
})

// 编辑用户数据
const editUserForm = reactive({
  id: null,
  name: '',
  phone: '',
  email: '',
  level: '',
  address: ''
})

// 获取用户数据
const filteredUsers = computed(() => {
  if (!searchKeyword.value) {
    return store.state.users || []
  }
  
  const keyword = searchKeyword.value.toLowerCase()
  return (store.state.users || []).filter(user => 
    user.name.toLowerCase().includes(keyword) ||
    user.phone.includes(keyword)
  )
})

// 初始化图表
const initChart = async () => {
  // 等待DOM更新
  await nextTick()
  
  if (chartContainer.value) {
    // 销毁之前的实例（如果有）
    if (chartInstance) {
      chartInstance.dispose()
    }
    
    // 初始化新的图表实例
    chartInstance = echarts.init(chartContainer.value)
    
    // 准备数据
    const addressData = {}
    ;(store.state.users || []).forEach(user => {
      if (user.address) {
        // 提取地址中的城市信息
        const city = user.address.split(/省|市|自治区|特别行政区/)[0]
        addressData[city] = (addressData[city] || 0) + 1
      }
    })
    
    // 图表配置
    const option = {
      title: {
        text: '用户地区分布图',
        left: 'center'
      },
      tooltip: {
        trigger: 'item'
      },
      legend: {
        orient: 'vertical',
        left: 'left'
      },
      series: [
        {
          name: '用户数量',
          type: 'pie',
          radius: '50%',
          data: Object.entries(addressData).map(([name, value]) => ({
            name,
            value
          })),
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          }
        }
      ]
    }
    
    // 设置配置项
    chartInstance.setOption(option)
    
    // 监听窗口大小变化以自适应图表
    window.addEventListener('resize', () => {
      chartInstance.resize()
    })
  }
}

onMounted(() => {
  if (route.params.id) {
    const userId = route.params.id
    const foundUser = store.state.users.find(u => u.id == userId)
    if (foundUser) {
      user.value = { ...foundUser }
    }
  } else {
    // 如果在用户列表页面，初始化图表
    initChart()
  }
})

// 监听路由变化
watch(() => route.params.id, (newId) => {
  if (newId) {
    const foundUser = store.state.users.find(u => u.id == newId)
    if (foundUser) {
      user.value = { ...foundUser }
    }
  }
})

const goBack = () => {
  router.go(-1)
}

// 添加用户
const addUser = () => {
  if (newUser.name && newUser.phone && newUser.email && newUser.level) {
    // 生成用户ID
    const nextId = Math.max(...(store.state.users || []).map(u => u.id), 0) + 1;
    
    const user = {
      ...newUser,
      id: nextId
    }
    store.commit('addUser', user)
    
    // 重置表单并关闭模态框
    Object.assign(newUser, {
      name: '',
      phone: '',
      email: '',
      level: '',
      address: ''
    })
    showAddUserModal.value = false
  }
}

// 编辑用户
const editUser = (userData) => {
  // 复制用户数据到编辑对象
  Object.assign(editUserForm, { ...userData })
  showEditUserModal.value = true
}

// 更新用户
const updateUser = () => {
  if (editUserForm.name && editUserForm.phone && editUserForm.email && editUserForm.level) {
    store.commit('updateUser', { ...editUserForm })
    showEditUserModal.value = false
  }
}

// 删除用户
const deleteUser = (userId) => {
  if (confirm(`确定要删除用户 ${userId} 吗？`)) {
    store.commit('deleteUser', userId)
  }
}

// 导出用户数据
const exportUserData = () => {
  const dataStr = JSON.stringify(store.state.users, null, 2);
  const dataUri = 'data:application/json;charset=utf-8,'+ encodeURIComponent(dataStr);
  
  const exportFileDefaultName = 'users_data.json';
  
  const linkElement = document.createElement('a');
  linkElement.setAttribute('href', dataUri);
  linkElement.setAttribute('download', exportFileDefaultName);
  linkElement.click();
}

// 导入用户数据
const importUserData = () => {
  userFileInput.value.click();
}

// 处理用户数据导入
const handleUserImport = (event) => {
  const file = event.target.files[0];
  if (!file) return;
  
  const reader = new FileReader();
  reader.onload = (e) => {
    try {
      const userData = JSON.parse(e.target.result);
      if (Array.isArray(userData)) {
        // 清空现有用户
        store.state.users = [];
        // 添加导入的用户
        userData.forEach(user => {
          store.commit('addUser', user);
        });
        alert('用户数据导入成功!');
      } else {
        alert('数据格式不正确!');
      }
    } catch (error) {
      alert('导入失败: ' + error.message);
    }
    // 清空文件输入
    event.target.value = '';
  };
  reader.readAsText(file);
}
</script>

<style scoped>
.user-detail-container,
.user-management-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
}

.page-header h3 {
  margin: 0;
  color: #333;
  font-size: 18px;
  font-weight: 600;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.search-input {
  padding: 8px 12px;
  font-size: 14px;
  line-height: 1.5;
  color: #606266;
  background-color: #fff;
  background-clip: padding-box;
  border: 1px solid #f8cdda;
  border-radius: 4px;
  transition: all 0.2s ease;
  width: 200px;
  margin-right: 10px;
}

.search-input:focus {
  color: #606266;
  background-color: #fff;
  border-color: #ffb6c1;
  outline: 0;
  box-shadow: 0 0 0 3px rgba(255, 182, 193, 0.3);
}

.btn-primary, .btn-secondary {
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.3s ease;
}

.btn-primary {
  background: #ffb6c1;
  color: white;
}

.btn-primary:hover {
  background: #ffaab3;
  transform: translateY(-2px);
}

.btn-secondary {
  background: #fff;
  color: #606266;
  border: 1px solid #dcdfe6;
}

.btn-secondary:hover {
  background: #f5f7fa;
  transform: translateY(-2px);
}

.info-row {
  display: flex;
  padding: 15px 0;
  border-bottom: 1px solid #f0f0f0;
}

.info-row:last-child {
  border-bottom: none;
}

.info-label {
  width: 100px;
  font-weight: 500;
  color: #666;
}

.info-value {
  flex: 1;
  color: #333;
}

.level-tag {
  display: inline-block;
  padding: 3px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.level-一级客户 {
  background: #e8f4fd;
  color: #2196f3;
}

.level-二级客户 {
  background: #e6f7ee;
  color: #38b000;
}

.level-三级客户 {
  background: #fff7e6;
  color: #ff9800;
}

.level-四级客户 {
  background: #ffe8cc;
  color: #fa541c;
}

.user-info-card {
  background: #fff;
  border-radius: 6px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  padding: 20px;
  margin-bottom: 20px;
}

.table-container {
  padding: 0;
  border-radius: 8px;
  overflow: hidden;
}

.user-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.user-table th, .user-table td {
  padding: 15px 20px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.user-table th {
  background: #fafafa;
  color: #606266;
  font-weight: 600;
}

.user-table tbody tr:hover {
  background-color: #f5f7fa;
}

.detail-link {
  color: #ffb6c1;
  text-decoration: none;
  padding: 4px 6px;
  border-radius: 3px;
  transition: background 0.2s;
}

.detail-link:hover {
  background: #ecf5ff;
}

.edit-btn {
  margin-left: 8px;
  padding: 4px 8px;
  background: #e6a23c;
  color: white;
  border: none;
  border-radius: 3px;
  cursor: pointer;
  font-size: 12px;
  transition: all 0.2s ease;
}

.edit-btn:hover {
  background: #f3b75e;
}

.delete-btn {
  margin-left: 8px;
  padding: 4px 8px;
  background: #f56c6c;
  color: white;
  border: none;
  border-radius: 3px;
  cursor: pointer;
  font-size: 12px;
  transition: all 0.2s ease;
}

.delete-btn:hover {
  background: #f78989;
}

/* 模态框样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
  width: 100%;
  max-width: 500px;
  max-height: 90vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #eee;
}

.modal-header h3 {
  margin: 0;
  color: #333;
}

.close-button {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #999;
  padding: 0;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.close-button:hover {
  color: #333;
}

.modal-body {
  padding: 20px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 5px;
  font-weight: 500;
  color: #333;
}

.form-control {
  display: block;
  width: 100%;
  padding: 8px 12px;
  font-size: 14px;
  line-height: 1.5;
  color: #606266;
  background-color: #fff;
  background-clip: padding-box;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.form-control:focus {
  color: #606266;
  background-color: #fff;
  border-color: #ffb6c1;
  outline: 0;
  box-shadow: 0 0 0 3px rgba(255, 182, 193, 0.3);
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}
</style>