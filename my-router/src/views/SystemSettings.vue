<template>
  <div class="system-settings">
    <div class="page-header">
      <h3>系统设置</h3>
    </div>
    
    <div class="card settings-card">
      <div class="setting-item">
        <h4>网站名称</h4>
        <input type="text" v-model="settings.siteName" class="form-control" />
      </div>
      
      <div class="setting-item">
        <h4>网站描述</h4>
        <textarea v-model="settings.siteDescription" class="form-control" rows="3"></textarea>
      </div>
      
      <div class="setting-item">
        <h4>维护模式</h4>
        <label class="switch">
          <input type="checkbox" v-model="settings.maintenanceMode" />
          <span class="slider round"></span>
        </label>
        <span class="status-text">{{ settings.maintenanceMode ? '开启' : '关闭' }}</span>
      </div>
      
      <div class="setting-item">
        <h4>默认主题</h4>
        <select v-model="settings.theme" class="form-control" @change="applyTheme">
          <option value="light">浅色主题</option>
          <option value="dark">深色主题</option>
        </select>
      </div>
      
      <div class="setting-item">
        <h4>每页显示条目数</h4>
        <select v-model="settings.pageSize" class="form-control">
          <option value="10">10条/页</option>
          <option value="20">20条/页</option>
          <option value="50">50条/页</option>
          <option value="100">100条/页</option>
        </select>
      </div>
      
      <div class="setting-item">
        <h4>自动保存设置</h4>
        <label class="switch">
          <input type="checkbox" v-model="settings.autoSave" />
          <span class="slider round"></span>
        </label>
        <span class="status-text">{{ settings.autoSave ? '开启' : '关闭' }}</span>
      </div>
      
      <div class="setting-item">
        <h4>启用操作日志</h4>
        <label class="switch">
          <input type="checkbox" v-model="settings.enableLog" />
          <span class="slider round"></span>
        </label>
        <span class="status-text">{{ settings.enableLog ? '开启' : '关闭' }}</span>
      </div>
      
      <div class="form-actions">
        <button class="btn-primary" @click="saveSettings">保存设置</button>
        <button class="btn-secondary" @click="resetSettings">重置</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { useStore } from 'vuex'

const store = useStore()

// 设置数据
const settings = reactive({
  siteName: '我的管理系统',
  siteDescription: '一个基于Vue 3和Vuex的企业级管理系统',
  maintenanceMode: false,
  theme: 'light',
  pageSize: 20,
  autoSave: false,
  enableLog: true
})

onMounted(() => {
  // 如果store中有设置数据，则加载它
  if (store.state.settings) {
    Object.assign(settings, store.state.settings)
  }
})

// 监听设置变化，如果启用了自动保存则自动保存
watch(settings, () => {
  if (settings.autoSave) {
    saveSettings()
  }
}, { deep: true })

// 应用主题
const applyTheme = () => {
  if (settings.theme === 'dark') {
    document.body.classList.add('dark-mode')
  } else {
    document.body.classList.remove('dark-mode')
  }
}

// 保存设置
const saveSettings = () => {
  store.commit('updateSettings', { ...settings })
  applyTheme()
  if (!settings.autoSave) {
    alert('设置已保存！')
  }
}

// 重置设置
const resetSettings = () => {
  if (confirm('确定要重置所有设置吗？')) {
    settings.siteName = '我的管理系统'
    settings.siteDescription = '一个基于Vue 3和Vuex的企业级管理系统'
    settings.maintenanceMode = false
    settings.theme = 'light'
    settings.pageSize = 20
    settings.autoSave = false
    settings.enableLog = true
  }
}
</script>

<style scoped>
.system-settings {
  flex: 1;
  padding: 25px;
  background: #f5f7fa;
  overflow-y: auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
}

.page-header h3 {
  margin: 0;
  color: #333;
  font-size: 24px;
}

.settings-card {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 30px;
}

.setting-item {
  margin-bottom: 25px;
}

.setting-item h4 {
  margin: 0 0 10px 0;
  color: #333;
  font-weight: 500;
}

.form-control {
  display: block;
  width: 100%;
  padding: 10px 12px;
  font-size: 14px;
  line-height: 1.5;
  color: #606266;
  background-color: #fff;
  background-clip: padding-box;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  transition: all 0.3s ease;
  box-sizing: border-box;
}

.form-control:focus {
  color: #606266;
  background-color: #fff;
  border-color: #ffb6c1;
  outline: 0;
  box-shadow: 0 0 0 3px rgba(255, 182, 193, 0.3);
}

/* 开关样式 */
.switch {
  position: relative;
  display: inline-block;
  width: 50px;
  height: 24px;
  margin-right: 10px;
}

.switch input {
  opacity: 0;
  width: 0;
  height: 0;
}

.slider {
  position: absolute;
  cursor: pointer;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: #ccc;
  transition: .4s;
}

.slider:before {
  position: absolute;
  content: "";
  height: 18px;
  width: 18px;
  left: 3px;
  bottom: 3px;
  background-color: white;
  transition: .4s;
}

input:checked + .slider {
  background-color: #ffb6c1;
}

input:checked + .slider:before {
  transform: translateX(26px);
}

.slider.round {
  border-radius: 24px;
}

.slider.round:before {
  border-radius: 50%;
}

.status-text {
  font-size: 14px;
  color: #666;
}

.form-actions {
  display: flex;
  gap: 10px;
  margin-top: 30px;
}

.btn-primary, .btn-secondary {
  padding: 10px 20px;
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
</style>