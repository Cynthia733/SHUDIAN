<template>
  <div class="category-management">
    <div class="page-header">
      <h3>分类管理</h3>
      <div class="header-actions">
        <input 
          type="text" 
          v-model="searchKeyword" 
          placeholder="搜索分类名称" 
          class="search-input"
        />
        <button class="btn-primary" @click="showAddCategoryModal = true">添加分类</button>
        <button class="btn-secondary">导出数据</button>
      </div>
    </div>
    <div class="card table-container">
      <table class="table category-table">
        <thead>
        <tr>
          <th>分类名称</th>
          <th>描述</th>
          <th>商品数量</th>
          <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="category in filteredCategories" :key="category.id">
          <td>{{ category.name }}</td>
          <td>{{ category.description }}</td>
          <td>{{ category.productCount }}</td>
          <td>
            <button class="edit-btn" @click="handleEditCategory(category)">编辑</button>
            <button class="delete-btn" @click="handleDeleteCategory(category.id)">删除</button>
          </td>
        </tr>
        </tbody>
      </table>
    </div>

    <!-- 添加分类模态框 -->
    <div v-if="showAddCategoryModal" class="modal-overlay" @click="showAddCategoryModal = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>添加分类</h3>
          <button class="close-button" @click="showAddCategoryModal = false">&times;</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="addCategory">
            <div class="form-group">
              <label for="categoryName">分类名称:</label>
              <input
                  type="text"
                  id="categoryName"
                  v-model="newCategory.name"
                  class="form-control"
                  required
              />
            </div>
            <div class="form-group">
              <label for="categoryDescription">分类描述:</label>
              <textarea
                  id="categoryDescription"
                  v-model="newCategory.description"
                  class="form-control"
                  rows="3"
              ></textarea>
            </div>
            <div class="form-actions">
              <button type="button" class="btn-secondary" @click="showAddCategoryModal = false">取消</button>
              <button type="submit" class="btn-primary">添加</button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- 编辑分类模态框 -->
    <div v-if="showEditCategoryModal" class="modal-overlay" @click="showEditCategoryModal = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>编辑分类</h3>
          <button class="close-button" @click="showEditCategoryModal = false">&times;</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="updateCategory">
            <div class="form-group">
              <label for="editCategoryName">分类名称:</label>
              <input
                  type="text"
                  id="editCategoryName"
                  v-model="editCategory.name"
                  class="form-control"
                  required
              />
            </div>
            <div class="form-group">
              <label for="editCategoryDescription">分类描述:</label>
              <textarea
                  id="editCategoryDescription"
                  v-model="editCategory.description"
                  class="form-control"
                  rows="3"
              ></textarea>
            </div>
            <div class="form-actions">
              <button type="button" class="btn-secondary" @click="showEditCategoryModal = false">取消</button>
              <button type="submit" class="btn-primary">保存</button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useStore } from 'vuex'

const store = useStore()

// 初始化分类数据
onMounted(() => {
  if (!store.state.categories || store.state.categories.length === 0) {
    store.commit('initCategories')
  }
})

// 搜索关键词
const searchKeyword = ref('')

// 获取分类数据
const filteredCategories = computed(() => {
  if (!searchKeyword.value) {
    return store.state.categories || []
  }
  
  const keyword = searchKeyword.value.toLowerCase()
  return (store.state.categories || []).filter(category => 
    category.name.toLowerCase().includes(keyword) ||
    category.description.toLowerCase().includes(keyword)
  )
})

// 控制添加分类模态框显示
const showAddCategoryModal = ref(false)
// 新分类数据
const newCategory = reactive({
  name: '',
  description: ''
})

// 控制编辑分类模态框显示
const showEditCategoryModal = ref(false)
// 编辑分类数据
const editCategory = reactive({
  id: null,
  name: '',
  description: '',
  productCount: 0
})

// 添加分类方法
const addCategory = () => {
  if (newCategory.name) {
    // 生成分类ID
    const nextId = Math.max(...(store.state.categories || []).map(c => c.id), 0) + 1;
    
    const category = {
      ...newCategory,
      id: nextId,
      productCount: 0
    }
    store.commit('addCategory', category)
    
    // 重置表单并关闭模态框
    newCategory.name = ''
    newCategory.description = ''
    showAddCategoryModal.value = false
  }
}

// 处理编辑分类
const handleEditCategory = (category) => {
  // 复制分类数据到编辑对象
  Object.assign(editCategory, { ...category })
  showEditCategoryModal.value = true
}

// 更新分类方法
const updateCategory = () => {
  if (editCategory.name) {
    store.commit('updateCategory', { ...editCategory })
    showEditCategoryModal.value = false
  }
}

// 处理删除分类
const handleDeleteCategory = (categoryId) => {
  if (confirm('确定要删除这个分类吗？')) {
    store.commit('deleteCategory', categoryId)
  }
}
</script>

<style scoped>
.category-management {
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

.header-actions {
  display: flex;
  gap: 10px;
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

.table-container {
  padding: 0;
  border-radius: 8px;
  overflow: hidden;
}

.category-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.category-table th, .category-table td {
  padding: 15px 20px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.category-table th {
  background: #fafafa;
  color: #606266;
  font-weight: 600;
}

.category-table tbody tr:hover {
  background-color: #f5f7fa;
}

.edit-btn {
  padding: 5px 10px;
  background: #e6a23c;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.edit-btn:hover {
  background: #f3b75e;
}

.delete-btn {
  margin-left: 10px;
  padding: 5px 10px;
  background: #f56c6c;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s ease;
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

.search-input {
  padding: 8px 12px;
  font-size: 14px;
  line-height: 1.5;
  color: #606266;
  background-color: #fff;
  background-clip: padding-box;
  border: 1px solid #f8cdda;
  border-radius: 4px;
  transition: all 0.3s ease;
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

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}
</style>