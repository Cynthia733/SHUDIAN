import { createStore } from 'vuex'
import api from '../api/index.js'

export default createStore({
  state: {
    isLogin: false, // 登录状态
    users: [],      // 用户数据 - 将从API获取
    orders: [],    // 订单数据 - 将从API获取
    products: [],  // 商品数据 - 将从API获取
    categories: [],// 分类数据 - 将从API获取
    settings: null,  // 系统设置，将在初始化时设置
    darkMode: false // 暗夜模式状态
  },
  mutations: {
    // 登录
    login(state) {
      state.isLogin = true
    },
    // 退出登录
    logout(state) {
      state.isLogin = false
    },
    // 添加用户
    addUser(state, user) {
      // 只有当用户没有ID时才生成新ID
      if (!user.id) {
        const nextId = Math.max(...state.users.map(u => u.id), 0) + 1;
        user.id = nextId;
      }
      state.users.push(user);
    },
    // 编辑用户
    updateUser(state, updatedUser) {
      const index = state.users.findIndex(user => user.id === updatedUser.id);
      if (index !== -1) {
        state.users.splice(index, 1, updatedUser);
      }
    },
    // 删除用户
    deleteUser(state, userId) {
      state.users = state.users.filter(user => user.id !== userId);
    },

    // 初始化订单数据
    async initOrders(state) {
      try {
        const response = await api.get('/orders')
        state.orders = response.data
      } catch (error) {
        console.error('获取订单数据失败:', error)
        // 如果获取失败，使用默认数据
        state.orders = [
          {
            id: 1,
            orderNo: 'ORD202511230001',
            customerName: '小明',
            productName: '智能手机',
            amount: 5999,
            status: '已完成',
            createTime: '2025-12-2 09:30:00'
          },
          {
            id: 2,
            orderNo: 'ORD202511230002',
            customerName: '小红',
            productName: '笔记本电脑',
            amount: 8999,
            status: '已发货',
            createTime: '2025-12-1 10:15:00'
          },
          {
            id: 3,
            orderNo: 'ORD202511230003',
            customerName: '小兰',
            productName: '平板电脑',
            amount: 3299,
            status: '已付款',
            createTime: '2025-12-2 14:20:00'
          },
          {
            id: 4,
            orderNo: 'ORD202511230004',
            customerName: '小芳',
            productName: '智能手表',
            amount: 1599,
            status: '待付款',
            createTime: '2025-12-1 16:45:00'
          }
        ]
      }
    },
    // 添加订单
    async addOrder(state, order) {
      try {
        const response = await api.post('/orders', order)
        state.orders.push(response.data)
      } catch (error) {
        console.error('添加订单失败:', error)
        // 如果添加失败，仍然添加到本地状态
        state.orders.push(order)
      }
    },
    // 更新订单
    async updateOrder(state, updatedOrder) {
      try {
        const response = await api.put(`/orders/${updatedOrder.id}`, updatedOrder)
        const index = state.orders.findIndex(order => order.id === updatedOrder.id)
        if (index !== -1) {
          state.orders.splice(index, 1, response.data)
        }
      } catch (error) {
        console.error('更新订单失败:', error)
        // 如果更新失败，仍然更新本地状态
        const index = state.orders.findIndex(order => order.id === updatedOrder.id)
        if (index !== -1) {
          state.orders.splice(index, 1, updatedOrder)
        }
      }
    },
    // 删除订单
    async deleteOrder(state, orderId) {
      try {
        await api.delete(`/orders/${orderId}`)
        state.orders = state.orders.filter(order => order.id !== orderId)
      } catch (error) {
        console.error('删除订单失败:', error)
        // 如果删除失败，仍然从本地状态移除
        state.orders = state.orders.filter(order => order.id !== orderId)
      }
    },

    // 初始化商品数据
    async initProducts(state) {
      try {
        const response = await api.get('/products')
        state.products = response.data
      } catch (error) {
        console.error('获取商品数据失败:', error)
        // 如果获取失败，使用默认数据
        state.products = [
          {
            id: 1,
            productNo: 'PROD000001',
            name: '智能手机',
            category: '电子产品',
            price: 5999,
            stock: 100,
            status: true,
            description: '高性能智能手机，6.7英寸屏幕，128GB存储',
            image: new URL('../assets/images/sj.jpg', import.meta.url).href
          },
          {
            id: 2,
            productNo: 'PROD000002',
            name: '笔记本电脑',
            category: '电子产品',
            price: 8999,
            stock: 50,
            status: true,
            description: '轻薄笔记本电脑，16GB内存，512GB SSD',
            image: new URL('../assets/images/dn.jpg', import.meta.url).href
          },
          {
            id: 3,
            productNo: 'PROD000003',
            name: '平板电脑',
            category: '电子产品',
            price: 3299,
            stock: 75,
            status: true,
            description: '10.9英寸平板电脑，支持触控笔',
            image: new URL('../assets/images/pb.jpg', import.meta.url).href
          },
          {
            id: 4,
            productNo: 'PROD000004',
            name: '智能手表',
            category: '电子产品',
            price: 1599,
            stock: 30,
            status: true,
            description: '全功能智能手表，支持心率监测、GPS',
            image: new URL('../assets/images/sb.jpg', import.meta.url).href
          },
          {
            id: 5,
            productNo: 'PROD000005',
            name: '男士T恤',
            category: '服装鞋帽',
            price: 199,
            stock: 200,
            status: true,
            description: '纯棉男士T恤，多种颜色可选',
            image: new URL('../assets/images/tx.jpg', import.meta.url).href
          }
        ]
      }
    },
    // 添加商品
    addProduct(state, product) {
      // 只有当商品没有ID时才生成新ID
      if (!product.id) {
        const nextId = Math.max(...state.products.map(p => p.id), 0) + 1;
        const productNo = `PROD${String(nextId).padStart(6, '0')}`;
        product.id = nextId;
        product.productNo = productNo;
      }
      state.products.push(product);
    },
    // 更新商品
    updateProduct(state, updatedProduct) {
      const index = state.products.findIndex(product => product.id === updatedProduct.id);
      if (index !== -1) {
        state.products.splice(index, 1, updatedProduct);
      }
    },
    // 删除商品
    deleteProduct(state, productId) {
      state.products = state.products.filter(product => product.id !== productId);
    },

    // 初始化分类数据
    async initCategories(state) {
      try {
        // 从API获取分类数据，如果API不存在则使用默认数据
        state.categories = [
          { id: 1, name: '电子产品', parentId: 0, sortOrder: 1, status: true },
          { id: 2, name: '手机', parentId: 1, sortOrder: 1, status: true },
          { id: 3, name: '电脑', parentId: 1, sortOrder: 2, status: true },
          { id: 4, name: '服装鞋帽', parentId: 0, sortOrder: 2, status: true },
          { id: 5, name: '男装', parentId: 4, sortOrder: 1, status: true },
          { id: 6, name: '女装', parentId: 4, sortOrder: 2, status: true },
          { id: 7, name: '食品饮料', parentId: 0, sortOrder: 3, status: true },
          { id: 8, name: '家居用品', parentId: 0, sortOrder: 4, status: true },
          { id: 9, name: '图书音像', parentId: 0, sortOrder: 5, status: true }
        ]
      } catch (error) {
        console.error('获取分类数据失败:', error);
        // 如果获取失败，使用默认数据
        state.categories = [
          { id: 1, name: '电子产品', parentId: 0, sortOrder: 1, status: true },
          { id: 2, name: '手机', parentId: 1, sortOrder: 1, status: true },
          { id: 3, name: '电脑', parentId: 1, sortOrder: 2, status: true },
          { id: 4, name: '服装鞋帽', parentId: 0, sortOrder: 2, status: true },
          { id: 5, name: '男装', parentId: 4, sortOrder: 1, status: true },
          { id: 6, name: '女装', parentId: 4, sortOrder: 2, status: true },
          { id: 7, name: '食品饮料', parentId: 0, sortOrder: 3, status: true },
          { id: 8, name: '家居用品', parentId: 0, sortOrder: 4, status: true },
          { id: 9, name: '图书音像', parentId: 0, sortOrder: 5, status: true }
        ]
      }
    },
    // 添加分类
    addCategory(state, category) {
      // 只有当分类没有ID时才生成新ID
      if (!category.id) {
        const nextId = Math.max(...state.categories.map(c => c.id), 0) + 1;
        category.id = nextId;
      }
      state.categories.push(category);
    },
    // 更新分类
    updateCategory(state, updatedCategory) {
      const index = state.categories.findIndex(category => category.id === updatedCategory.id);
      if (index !== -1) {
        state.categories.splice(index, 1, updatedCategory);
      }
    },
    // 删除分类
    deleteCategory(state, categoryId) {
      state.categories = state.categories.filter(category => category.id !== categoryId);
    },

    // 初始化系统设置
    initSettings(state) {
      state.settings = {
        siteName: '商城后台管理系统',
        siteDescription: '一个基于Vue 3和Vuex的企业级商城后台管理系统',
        maintenanceMode: false,
        theme: 'light',
        pageSize: 20,
        autoSave: false,
        enableLog: true
      }
    },
    // 更新系统设置
    updateSettings(state, newSettings) {
      state.settings = { ...newSettings };
    },
    
    // 切换暗夜模式
    toggleDarkMode(state) {
      state.darkMode = !state.darkMode;
    },
    
    // 初始化用户数据
    async initUsers(state) {
      try {
        // 从API获取用户数据，如果API不存在则使用默认数据
        state.users = [
          {
            id: 1,
            name: '张三',
            level: '一级客户',
            phone: '13800138000',
            email: 'xiaoming@example.com',
            address: '北京市朝阳区'
          },
          {
            id: 2,
            name: '李四',
            level: '二级客户',
            phone: '13900139000',
            email: 'xiaohong@example.com',
            address: '上海市浦东新区'
          },
          {
            id: 3,
            name: '王五',
            level: '三级客户',
            phone: '13700137000',
            email: 'xiaolan@example.com',
            address: '广州市天河区'
          },
          {
            id: 4,
            name: '赵六',
            level: '四级客户',
            phone: '13600136000',
            email: 'xiaofang@example.com',
            address: '深圳市南山区'
          }
        ]
      } catch (error) {
        console.error('获取用户数据失败:', error);
        // 如果获取失败，使用默认数据
        state.users = [
          {
            id: 1,
            name: '张三',
            level: '一级客户',
            phone: '13800138000',
            email: 'xiaoming@example.com',
            address: '北京市朝阳区'
          },
          {
            id: 2,
            name: '李四',
            level: '二级客户',
            phone: '13900139000',
            email: 'xiaohong@example.com',
            address: '上海市浦东新区'
          },
          {
            id: 3,
            name: '王五',
            level: '三级客户',
            phone: '13700137000',
            email: 'xiaolan@example.com',
            address: '广州市天河区'
          },
          {
            id: 4,
            name: '赵六',
            level: '四级客户',
            phone: '13600136000',
            email: 'xiaofang@example.com',
            address: '深圳市南山区'
          }
        ]
      }
    }
  }
})