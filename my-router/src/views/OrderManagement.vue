<template>
  <div class="order-management">
    <div class="page-header">
      <h3>订单管理</h3>
      <div class="header-actions">
        <input 
          type="text" 
          v-model="searchKeyword" 
          placeholder="搜索订单号、客户名、商品名或状态" 
          class="search-input"
        />
        <button class="btn-primary" @click="showAddOrderModal = true">添加订单</button>
        <button class="btn-secondary" @click="exportOrderData">导出数据</button>
        <button class="btn-secondary" @click="importOrderData">导入数据</button>
        <input type="file" ref="orderFileInput" @change="handleOrderImport" accept=".json" style="display: none;" />
      </div>
    </div>
    
    <!-- 订单状态筛选 -->
    <div class="status-filter">
      <button 
        :class="['filter-btn', { active: selectedStatus === '' }]" 
        @click="selectedStatus = ''">
        全部订单
      </button>
      <button 
        :class="['filter-btn', { active: selectedStatus === '待付款' }]" 
        @click="selectedStatus = '待付款'">
        待付款
      </button>
      <button 
        :class="['filter-btn', { active: selectedStatus === '已付款' }]" 
        @click="selectedStatus = '已付款'">
        已付款
      </button>
      <button 
        :class="['filter-btn', { active: selectedStatus === '已发货' }]" 
        @click="selectedStatus = '已发货'">
        已发货
      </button>
      <button 
        :class="['filter-btn', { active: selectedStatus === '已完成' }]" 
        @click="selectedStatus = '已完成'">
        已完成
      </button>
      <button 
        :class="['filter-btn', { active: selectedStatus === '已取消' }]" 
        @click="selectedStatus = '已取消'">
        已取消
      </button>
      <button 
        :class="['filter-btn', { active: selectedStatus === '退货' }]" 
        @click="selectedStatus = '退货'">
        退货
      </button>
    </div>
    
    <div class="card table-container">
      <table class="table order-table">
        <thead>
        <tr>
          <th>订单编号</th>
          <th>客户名称</th>
          <th>商品名称</th>
          <th>订单金额</th>
          <th>订单状态</th>
          <th>创建时间</th>
          <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="order in displayedOrders" :key="order.id">
          <td>{{ order.orderNo }}</td>
          <td>{{ order.customerName }}</td>
          <td>{{ order.productName }}</td>
          <td>¥{{ order.amount.toFixed(2) }}</td>
          <td>
              <span class="status-tag" :class="'status-' + order.status.toLowerCase()">
                {{ order.status }}
              </span>
          </td>
          <td>{{ order.createTime }}</td>
          <td>
            <button class="detail-btn" @click="showOrderDetail(order)">详情</button>
            <button 
              v-if="order.status === '已付款'" 
              class="ship-btn" 
              @click="shipOrder(order.id)">
              发货
            </button>
            <button 
              v-else-if="order.status === '已发货'" 
              class="complete-btn" 
              @click="completeOrder(order.id)">
              完成
            </button>
            <button 
              v-else-if="order.status === '已完成'" 
              class="return-btn" 
              @click="returnOrder(order.id)">
              退货
            </button>
            <button class="edit-btn" @click="handleEditOrder(order)">编辑</button>
            <button class="delete-btn" @click="handleDeleteOrder(order.id)">删除</button>
          </td>
        </tr>
        </tbody>
      </table>
    </div>

    <!-- 添加订单模态框 -->
    <div v-if="showAddOrderModal" class="modal-overlay" @click="showAddOrderModal = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>添加订单</h3>
          <button class="close-button" @click="showAddOrderModal = false">&times;</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="addOrder">
            <div class="form-group">
              <label for="customerName">客户名称:</label>
              <input
                  type="text"
                  id="customerName"
                  v-model="newOrder.customerName"
                  class="form-control"
                  required
              />
            </div>
            <div class="form-group">
              <label for="productName">商品名称:</label>
              <input
                  type="text"
                  id="productName"
                  v-model="newOrder.productName"
                  class="form-control"
                  required
              />
            </div>
            <div class="form-group">
              <label for="amount">订单金额:</label>
              <input
                  type="number"
                  step="0.01"
                  min="0"
                  id="amount"
                  v-model="newOrder.amount"
                  class="form-control"
                  required
              />
            </div>
            <div class="form-group">
              <label for="status">订单状态:</label>
              <select id="status" v-model="newOrder.status" class="form-control" required>
                <option value="">请选择状态</option>
                <option value="待付款">待付款</option>
                <option value="已付款">已付款</option>
                <option value="已发货">已发货</option>
                <option value="已完成">已完成</option>
                <option value="已取消">已取消</option>
                <option value="退货">退货</option>
              </select>
            </div>
            <div class="form-actions">
              <button type="button" class="btn-secondary" @click="showAddOrderModal = false">取消</button>
              <button type="submit" class="btn-primary">添加</button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- 编辑订单模态框 -->
    <div v-if="showEditOrderModal" class="modal-overlay" @click="showEditOrderModal = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>编辑订单</h3>
          <button class="close-button" @click="showEditOrderModal = false">&times;</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="updateOrder">
            <div class="form-group">
              <label for="editCustomerName">客户名称:</label>
              <input
                  type="text"
                  id="editCustomerName"
                  v-model="editOrder.customerName"
                  class="form-control"
                  required
              />
            </div>
            <div class="form-group">
              <label for="editProductName">商品名称:</label>
              <input
                  type="text"
                  id="editProductName"
                  v-model="editOrder.productName"
                  class="form-control"
                  required
              />
            </div>
            <div class="form-group">
              <label for="editAmount">订单金额:</label>
              <input
                  type="number"
                  step="0.01"
                  min="0"
                  id="editAmount"
                  v-model="editOrder.amount"
                  class="form-control"
                  required
              />
            </div>
            <div class="form-group">
              <label for="editStatus">订单状态:</label>
              <select id="editStatus" v-model="editOrder.status" class="form-control" required>
                <option value="">请选择状态</option>
                <option value="待付款">待付款</option>
                <option value="已付款">已付款</option>
                <option value="已发货">已发货</option>
                <option value="已完成">已完成</option>
                <option value="已取消">已取消</option>
                <option value="退货">退货</option>
              </select>
            </div>
            <div class="form-actions">
              <button type="button" class="btn-secondary" @click="showEditOrderModal = false">取消</button>
              <button type="submit" class="btn-primary">保存</button>
            </div>
          </form>
        </div>
      </div>
    </div>
    
    <!-- 订单详情模态框 -->
    <div v-if="showOrderDetailModal" class="modal-overlay" @click="showOrderDetailModal = false">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>订单详情</h3>
          <button class="close-button" @click="showOrderDetailModal = false">&times;</button>
        </div>
        <div class="modal-body">
          <div class="order-detail">
            <div class="detail-row">
              <span class="detail-label">订单编号:</span>
              <span class="detail-value">{{ selectedOrder.orderNo }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">客户名称:</span>
              <span class="detail-value">{{ selectedOrder.customerName }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">商品名称:</span>
              <span class="detail-value">{{ selectedOrder.productName }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">订单金额:</span>
              <span class="detail-value">¥{{ selectedOrder.amount?.toFixed(2) }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">订单状态:</span>
              <span class="detail-value">
                <span class="status-tag" :class="'status-' + selectedOrder.status?.toLowerCase()">
                  {{ selectedOrder.status }}
                </span>
              </span>
            </div>
            <div class="detail-row">
              <span class="detail-label">创建时间:</span>
              <span class="detail-value">{{ selectedOrder.createTime }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useStore } from 'vuex'

const store = useStore()

// 初始化订单数据
onMounted(() => {
  if (!store.state.orders || store.state.orders.length === 0) {
    store.commit('initOrders')
  }
})

// 搜索关键词
const searchKeyword = ref('')
const orderFileInput = ref(null)
const selectedStatus = ref('') // 选中的订单状态

// 控制订单详情模态框显示
const showOrderDetailModal = ref(false)
const selectedOrder = ref({})

// 获取订单数据
const filteredOrders = computed(() => {
  let orders = store.state.orders || []
  
  // 根据状态筛选
  if (selectedStatus.value) {
    orders = orders.filter(order => order.status === selectedStatus.value)
  }
  
  // 根据搜索关键词筛选
  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase()
    orders = orders.filter(order => 
      order.orderNo.toLowerCase().includes(keyword) ||
      order.customerName.toLowerCase().includes(keyword) ||
      order.productName.toLowerCase().includes(keyword) ||
      order.status.toLowerCase().includes(keyword)
    )
  }
  
  return orders
})

// 显示的订单（结合筛选和搜索）
const displayedOrders = computed(() => {
  return filteredOrders.value
})

// 控制添加订单模态框显示
const showAddOrderModal = ref(false)
// 新订单数据
const newOrder = reactive({
  customerName: '',
  productName: '',
  amount: 0,
  status: ''
})

// 控制编辑订单模态框显示
const showEditOrderModal = ref(false)
// 编辑订单数据
const editOrder = reactive({
  id: null,
  orderNo: '',
  customerName: '',
  productName: '',
  amount: 0,
  status: '',
  createTime: ''
})

// 生成订单编号
const generateOrderNo = () => {
  const date = new Date()
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const random = Math.floor(Math.random() * 10000).toString().padStart(4, '0')
  return `ORD${year}${month}${day}${random}`
}

// 添加订单方法
const addOrder = () => {
  if (newOrder.customerName && newOrder.productName && newOrder.amount > 0 && newOrder.status) {
    const order = {
      ...newOrder,
      orderNo: generateOrderNo(),
      createTime: new Date().toLocaleString()
    }
    store.commit('addOrder', order)

    // 重置表单并关闭模态框
    newOrder.customerName = ''
    newOrder.productName = ''
    newOrder.amount = 0
    newOrder.status = ''
    showAddOrderModal.value = false
  }
}

// 处理编辑订单
const handleEditOrder = (order) => {
  // 复制订单数据到编辑对象
  Object.assign(editOrder, { ...order })
  showEditOrderModal.value = true
}

// 更新订单方法
const updateOrder = () => {
  if (editOrder.customerName && editOrder.productName && editOrder.amount > 0 && editOrder.status) {
    store.commit('updateOrder', { ...editOrder })
    showEditOrderModal.value = false
  }
}

// 处理删除订单
const handleDeleteOrder = (orderId) => {
  if (confirm('确定要删除这个订单吗？')) {
    store.commit('deleteOrder', orderId)
  }
}

// 查看订单详情
const showOrderDetail = (order) => {
  selectedOrder.value = { ...order }
  showOrderDetailModal.value = true
}

// 发货订单
const shipOrder = (orderId) => {
  if (confirm('确定要将此订单标记为已发货吗？')) {
    const order = store.state.orders.find(o => o.id === orderId)
    if (order) {
      store.commit('updateOrder', { ...order, status: '已发货' })
      alert('订单已标记为已发货！')
    }
  }
}

// 完成订单
const completeOrder = (orderId) => {
  if (confirm('确定要将此订单标记为已完成吗？')) {
    const order = store.state.orders.find(o => o.id === orderId)
    if (order) {
      store.commit('updateOrder', { ...order, status: '已完成' })
      alert('订单已标记为已完成！')
    }
  }
}

// 退货订单
const returnOrder = (orderId) => {
  if (confirm('确定要将此订单标记为退货吗？')) {
    const order = store.state.orders.find(o => o.id === orderId)
    if (order) {
      store.commit('updateOrder', { ...order, status: '退货' })
      alert('订单已标记为退货！')
    }
  }
}

// 导出订单数据
const exportOrderData = () => {
  const dataStr = JSON.stringify(store.state.orders, null, 2);
  const dataUri = 'data:application/json;charset=utf-8,'+ encodeURIComponent(dataStr);
  
  const exportFileDefaultName = 'orders_data.json';
  
  const linkElement = document.createElement('a');
  linkElement.setAttribute('href', dataUri);
  linkElement.setAttribute('download', exportFileDefaultName);
  linkElement.click();
}

// 导入订单数据
const importOrderData = () => {
  orderFileInput.value.click();
}

// 处理订单数据导入
const handleOrderImport = (event) => {
  const file = event.target.files[0];
  if (!file) return;
  
  const reader = new FileReader();
  reader.onload = (e) => {
    try {
      const orderData = JSON.parse(e.target.result);
      if (Array.isArray(orderData)) {
        // 清空现有订单
        store.state.orders = [];
        // 添加导入的订单
        orderData.forEach(order => {
          store.commit('addOrder', order);
        });
        alert('订单数据导入成功!');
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
.order-management {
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

/* 状态筛选按钮 */
.status-filter {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.filter-btn {
  padding: 8px 16px;
  border: 1px solid #dcdfe6;
  background: #fff;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.filter-btn:hover {
  background: #f5f7fa;
}

.filter-btn.active {
  background: #ffb6c1;
  color: white;
  border-color: #ffb6c1;
}

.table-container {
  padding: 0;
  border-radius: 8px;
  overflow: hidden;
}

.order-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.order-table th, .order-table td {
  padding: 15px 20px;
  text-align: left;
  border-bottom: 1px solid #eee;
}

.order-table th {
  background: #fafafa;
  color: #606266;
  font-weight: 600;
}

.order-table tbody tr:hover {
  background-color: #f5f7fa;
}

.detail-btn {
  padding: 5px 10px;
  background: #ffb6c1;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-right: 5px;
}

.detail-btn:hover {
  background: #ffaab3;
}

.ship-btn {
  padding: 5px 10px;
  background: #409eff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-right: 5px;
}

.ship-btn:hover {
  background: #337ecc;
}

.complete-btn {
  padding: 5px 10px;
  background: #67c23a;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-right: 5px;
}

.complete-btn:hover {
  background: #55a22d;
}

.return-btn {
  padding: 5px 10px;
  background: #e6a23c;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-right: 5px;
}

.return-btn:hover {
  background: #c68a2c;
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

.status-tag {
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.status-待付款 {
  background: #fef0f0;
  color: #f56c6c;
}

.status-已付款 {
  background: #f0f9eb;
  color: #67c23a;
}

.status-已发货 {
  background: #fff7e6;
  color: #e6a23c;
}

.status-已完成 {
  background: #ecf5ff;
  color: #ffb6c1;
}

.status-已取消 {
  background: #f2f2f2;
  color: #909399;
}

.status-退货 {
  background: #fcebf2;
  color: #c65cca;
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

/* 订单详情样式 */
.order-detail {
  padding: 10px 0;
}

.detail-row {
  display: flex;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.detail-row:last-child {
  border-bottom: none;
}

.detail-label {
  width: 100px;
  font-weight: 500;
  color: #666;
}

.detail-value {
  flex: 1;
  color: #333;
}
</style>