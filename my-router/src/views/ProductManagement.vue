<template>
  <div class="product-management">
    <div class="page-header">
      <h3>商品管理</h3>
      <div class="header-actions">
        <input 
          type="text" 
          v-model="searchKeyword" 
          placeholder="搜索商品名称或描述" 
          class="search-input"
        />
        <button class="btn-primary" @click="showAddProductModal = true">添加商品</button>
        <button class="btn-secondary" @click="exportProductData">导出数据</button>
        <button class="btn-secondary" @click="importProductData">导入数据</button>
        <input type="file" ref="productFileInput" @change="handleProductImport" accept=".json" style="display: none;" />
      </div>
    </div>
    <div class="card table-container">
      <table class="table product-table">
        <thead>
        <tr>
          <th>商品图片</th>
          <th>商品名称</th>
          <th>商品描述</th>
          <th>价格</th>
          <th>库存</th>
          <th>分类</th>
          <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="product in filteredProducts" :key="product.id">
          <td>
            <img :src="product.image" :alt="product.name" class="product-image" />
          </td>
          <td>{{ product.name }}</td>
          <td>{{ product.description }}</td>
          <td>¥{{ product.price.toFixed(2) }}</td>
          <td>{{ product.stock }}</td>
          <td>{{ product.category }}</td>
          <td>
            <button class="edit-btn" @click="handleEditProduct(product)">编辑</button>
            <button class="delete-btn" @click="handleDeleteProduct(product.id)">删除</button>
          </td>
        </tr>
        </tbody>
      </table>
    </div>

    <!-- 添加商品模态框 -->
    <div v-if="showAddProductModal" class="modal-overlay" @click="showAddProductModal = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>添加商品</h3>
          <button class="close-button" @click="showAddProductModal = false">&times;</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="addProduct">
            <div class="form-group">
              <label for="productName">商品名称:</label>
              <input
                  type="text"
                  id="productName"
                  v-model="newProduct.name"
                  class="form-control"
                  required
              />
            </div>
            <div class="form-group">
              <label for="productDescription">商品描述:</label>
              <textarea
                  id="productDescription"
                  v-model="newProduct.description"
                  class="form-control"
                  rows="3"
              ></textarea>
            </div>
            <div class="form-group">
              <label for="productPrice">价格:</label>
              <input
                  type="number"
                  step="0.01"
                  min="0"
                  id="productPrice"
                  v-model="newProduct.price"
                  class="form-control"
                  required
              />
            </div>
            <div class="form-group">
              <label for="productStock">库存:</label>
              <input
                  type="number"
                  min="0"
                  id="productStock"
                  v-model="newProduct.stock"
                  class="form-control"
                  required
              />
            </div>
            <div class="form-group">
              <label for="productCategory">分类:</label>
              <select id="productCategory" v-model="newProduct.category" class="form-control" required>
                <option value="">请选择分类</option>
                <option value="数码产品">数码产品</option>
                <option value="家居用品">家居用品</option>
                <option value="服装配饰">服装配饰</option>
                <option value="食品饮料">食品饮料</option>
              </select>
            </div>
            <div class="form-group">
              <label for="productImage">商品图片:</label>
              <input
                  type="text"
                  id="productImage"
                  v-model="newProduct.image"
                  class="form-control"
                  placeholder="请输入图片链接或上传图片"
              />
              <!-- 隐藏的文件输入 -->
              <input 
                type="file" 
                ref="addImageInput" 
                @change="handleAddImageUpload" 
                accept="image/*" 
                style="display: none;"
              />
              <div class="image-actions">
                <button type="button" @click="triggerAddImageUpload" class="upload-btn">
                  上传图片
                </button>
                <button v-if="newProduct.image && newProduct.image !== 'https://via.placeholder.com/50'" 
                        type="button" 
                        @click="newProduct.image = 'https://via.placeholder.com/50'" 
                        class="remove-btn">
                  移除图片
                </button>
              </div>
              <!-- 图片预览 -->
              <div v-if="newProduct.image && newProduct.image !== 'https://via.placeholder.com/50'" class="image-preview-container">
                <img :src="newProduct.image" alt="预览图片" class="image-preview" />
              </div>
            </div>
            <div class="form-actions">
              <button type="button" class="btn-secondary" @click="showAddProductModal = false">取消</button>
              <button type="submit" class="btn-primary">添加</button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- 编辑商品模态框 -->
    <div v-if="showEditProductModal" class="modal-overlay" @click="showEditProductModal = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>编辑商品</h3>
          <button class="close-button" @click="showEditProductModal = false">&times;</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="updateProduct">
            <div class="form-group">
              <label for="editProductName">商品名称:</label>
              <input
                  type="text"
                  id="editProductName"
                  v-model="editProduct.name"
                  class="form-control"
                  required
              />
            </div>
            <div class="form-group">
              <label for="editProductDescription">商品描述:</label>
              <textarea
                  id="editProductDescription"
                  v-model="editProduct.description"
                  class="form-control"
                  rows="3"
              ></textarea>
            </div>
            <div class="form-group">
              <label for="editProductPrice">价格:</label>
              <input
                  type="number"
                  step="0.01"
                  min="0"
                  id="editProductPrice"
                  v-model="editProduct.price"
                  class="form-control"
                  required
              />
            </div>
            <div class="form-group">
              <label for="editProductStock">库存:</label>
              <input
                  type="number"
                  min="0"
                  id="editProductStock"
                  v-model="editProduct.stock"
                  class="form-control"
                  required
              />
            </div>
            <div class="form-group">
              <label for="editProductCategory">分类:</label>
              <select id="editProductCategory" v-model="editProduct.category" class="form-control" required>
                <option value="">请选择分类</option>
                <option value="数码产品">数码产品</option>
                <option value="家居用品">家居用品</option>
                <option value="服装配饰">服装配饰</option>
                <option value="食品饮料">食品饮料</option>
              </select>
            </div>
            <div class="form-group">
              <label for="editProductImage">商品图片:</label>
              <input
                  type="text"
                  id="editProductImage"
                  v-model="editProduct.image"
                  class="form-control"
                  placeholder="请输入图片链接或上传图片"
              />
              <!-- 隐藏的文件输入 -->
              <input 
                type="file" 
                ref="editImageInput" 
                @change="handleEditImageUpload" 
                accept="image/*" 
                style="display: none;"
              />
              <div class="image-actions">
                <button type="button" @click="triggerEditImageUpload" class="upload-btn">
                  上传图片
                </button>
                <button v-if="editProduct.image" 
                        type="button" 
                        @click="editProduct.image = ''" 
                        class="remove-btn">
                  移除图片
                </button>
              </div>
              <!-- 图片预览 -->
              <div v-if="editProduct.image" class="image-preview-container">
                <img :src="editProduct.image" alt="预览图片" class="image-preview" />
              </div>
            </div>
            <div class="form-actions">
              <button type="button" class="btn-secondary" @click="showEditProductModal = false">取消</button>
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

// 初始化商品数据
onMounted(() => {
  if (!store.state.products || store.state.products.length === 0) {
    store.commit('initProducts')
  }
})

// 搜索关键词
const searchKeyword = ref('')
const productFileInput = ref(null)
const addImageInput = ref(null)
const editImageInput = ref(null)

// 获取商品数据
const filteredProducts = computed(() => {
  if (!searchKeyword.value) {
    return store.state.products || []
  }
  
  const keyword = searchKeyword.value.toLowerCase()
  return (store.state.products || []).filter(product => 
    product.name.toLowerCase().includes(keyword) ||
    product.description.toLowerCase().includes(keyword)
  )
})

// 控制添加商品模态框显示
const showAddProductModal = ref(false)
// 新商品数据
const newProduct = reactive({
  name: '',
  description: '',
  price: 0,
  stock: 0,
  category: '',
  image: 'https://via.placeholder.com/50'
})

// 控制编辑商品模态框显示
const showEditProductModal = ref(false)
// 编辑商品数据
const editProduct = reactive({
  id: null,
  name: '',
  description: '',
  price: 0,
  stock: 0,
  category: '',
  image: ''
})

// 触发添加图片上传
const triggerAddImageUpload = () => {
  addImageInput.value.click()
}

// 触发编辑图片上传
const triggerEditImageUpload = () => {
  editImageInput.value.click()
}

// 处理添加图片上传
const handleAddImageUpload = (event) => {
  const file = event.target.files[0]
  if (file) {
    // 检查文件类型
    if (!file.type.startsWith('image/')) {
      alert('请选择图片文件 (jpg, png, gif等)')
      return
    }
    
    // 检查文件大小 (限制为2MB)
    if (file.size > 2 * 1024 * 1024) {
      alert('图片文件大小不能超过2MB')
      return
    }
    
    // 创建预览URL
    const reader = new FileReader()
    reader.onload = (e) => {
      newProduct.image = e.target.result
    }
    reader.readAsDataURL(file)
  }
}

// 处理编辑图片上传
const handleEditImageUpload = (event) => {
  const file = event.target.files[0]
  if (file) {
    // 检查文件类型
    if (!file.type.startsWith('image/')) {
      alert('请选择图片文件 (jpg, png, gif等)')
      return
    }
    
    // 检查文件大小 (限制为2MB)
    if (file.size > 2 * 1024 * 1024) {
      alert('图片文件大小不能超过2MB')
      return
    }
    
    // 创建预览URL
    const reader = new FileReader()
    reader.onload = (e) => {
      editProduct.image = e.target.result
    }
    reader.readAsDataURL(file)
  }
}

// 添加商品方法
const addProduct = () => {
  if (newProduct.name && newProduct.price >= 0 && newProduct.stock >= 0 && newProduct.category) {
    // 生成商品ID和商品编号
    const nextId = Math.max(...(store.state.products || []).map(p => p.id), 0) + 1;
    const productNo = `PROD${String(nextId).padStart(6, '0')}`;
    
    const product = {
      ...newProduct,
      id: nextId,
      productNo: productNo
    }
    store.commit('addProduct', product)
    
    // 重置表单并关闭模态框
    newProduct.name = ''
    newProduct.description = ''
    newProduct.price = 0
    newProduct.stock = 0
    newProduct.category = ''
    newProduct.image = 'https://via.placeholder.com/50'
    showAddProductModal.value = false
  }
}

// 处理编辑商品
const handleEditProduct = (product) => {
  // 复制商品数据到编辑对象
  Object.assign(editProduct, { ...product })
  showEditProductModal.value = true
}

// 更新商品方法
const updateProduct = () => {
  if (editProduct.name && editProduct.price >= 0 && editProduct.stock >= 0 && editProduct.category) {
    store.commit('updateProduct', { ...editProduct })
    showEditProductModal.value = false
  }
}

// 处理删除商品
const handleDeleteProduct = (productId) => {
  if (confirm('确定要删除这个商品吗？')) {
    store.commit('deleteProduct', productId)
  }
}

// 导出商品数据
const exportProductData = () => {
  const dataStr = JSON.stringify(store.state.products, null, 2);
  const dataUri = 'data:application/json;charset=utf-8,'+ encodeURIComponent(dataStr);
  
  const exportFileDefaultName = 'products_data.json';
  
  const linkElement = document.createElement('a');
  linkElement.setAttribute('href', dataUri);
  linkElement.setAttribute('download', exportFileDefaultName);
  linkElement.click();
}

// 导入商品数据
const importProductData = () => {
  productFileInput.value.click();
}

// 处理商品数据导入
const handleProductImport = (event) => {
  const file = event.target.files[0];
  if (!file) return;
  
  const reader = new FileReader();
  reader.onload = (e) => {
    try {
      const productData = JSON.parse(e.target.result);
      if (Array.isArray(productData)) {
        // 清空现有商品
        store.state.products = [];
        // 添加导入的商品
        productData.forEach(product => {
          store.commit('addProduct', product);
        });
        alert('商品数据导入成功!');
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
.product-management {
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

.product-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.product-table th, .product-table td {
  padding: 15px 20px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.product-table th {
  background: #fafafa;
  color: #606266;
  font-weight: 600;
}

.product-table tbody tr:hover {
  background-color: #f5f7fa;
}

.product-image {
  width: 50px;
  height: 50px;
  object-fit: cover;
  border-radius: 4px;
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

/* 图片上传相关样式 */
.image-actions {
  display: flex;
  gap: 10px;
  margin-top: 10px;
}

.upload-btn, .remove-btn {
  padding: 6px 12px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 13px;
  transition: all 0.3s ease;
}

.upload-btn {
  background: #409eff;
  color: white;
}

.upload-btn:hover {
  background: #337ecc;
}

.remove-btn {
  background: #f56c6c;
  color: white;
}

.remove-btn:hover {
  background: #f78989;
}

.image-preview-container {
  margin-top: 15px;
  text-align: center;
}

.image-preview {
  max-width: 100%;
  max-height: 200px;
  border-radius: 4px;
  border: 1px solid #eee;
  box-shadow: 0 2px 6px rgba(0,0,0,0.1);
}
</style>