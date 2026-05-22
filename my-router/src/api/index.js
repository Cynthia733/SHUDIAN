import axios from 'axios'

// 创建 axios 实例
const api = axios.create({
  baseURL: 'http://localhost:8081/api',
  timeout: 30000  // 增加超时时间，因为AI请求可能需要较长时间
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  response => {
    return response
  },
  error => {
    if (error.response) {
      switch (error.response.status) {
        case 404:
          console.error('请求的资源不存在')
          break
        case 500:
          console.error('服务器内部错误')
          break
        default:
          console.error(`请求失败: ${error.response.status}`)
      }
    } else {
      console.error('网络错误')
    }
    return Promise.reject(error)
  }
)

// 添加AI相关API方法
api.chat = (message) => {
  return api.post('/ai/chat', { message })
}

// 添加数据统计相关API方法
api.getUserActivityData = (days = 7) => {
  return api.get(`/data/user-activity?days=${days}`)
}

api.getSalesTrendData = (days = 7) => {
  return api.get(`/data/sales-trend?days=${days}`)
}

// 获取统计数据
api.getStats = () => {
  return api.get('/data/stats')
}

// 用户相关API方法
api.getUsers = () => {
  return api.get('/users')
}

api.addUser = (userData) => {
  return api.post('/users', userData)
}

api.updateUser = (userId, userData) => {
  return api.put(`/users/${userId}`, userData)
}

api.deleteUser = (userId) => {
  return api.delete(`/users/${userId}`)
}

// 商品相关API方法
api.getProducts = () => {
  return api.get('/products')
}

api.addProduct = (productData) => {
  return api.post('/products', productData)
}

api.updateProduct = (productId, productData) => {
  return api.put(`/products/${productId}`, productData)
}

api.deleteProduct = (productId) => {
  return api.delete(`/products/${productId}`)
}

// 分类相关API方法
api.getCategories = () => {
  return api.get('/categories')
}

api.addCategory = (categoryData) => {
  return api.post('/categories', categoryData)
}

api.updateCategory = (categoryId, categoryData) => {
  return api.put(`/categories/${categoryId}`, categoryData)
}

api.deleteCategory = (categoryId) => {
  return api.delete(`/categories/${categoryId}`)
}

export default api