<template>
  <div class="data-display">
    <div class="page-header">
      <h3>数据展示</h3>
      <div class="header-actions">
        <button class="btn-secondary" @click="refreshData">刷新数据</button>
      </div>
    </div>
    
    <!-- 统计卡片 -->
    <div class="stats-container">
      <div class="stat-card">
        <div class="stat-icon bg-blue">
          <i class="icon">👥</i>
        </div>
        <div class="stat-info">
          <h4>用户总数</h4>
          <p class="stat-number">{{ stats.userCount }}</p>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon bg-green">
          <i class="icon">📦</i>
        </div>
        <div class="stat-info">
          <h4>订单总数</h4>
          <p class="stat-number">{{ stats.orderCount }}</p>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon bg-red">
          <i class="icon">💰</i>
        </div>
        <div class="stat-info">
          <h4>总销售额</h4>
          <p class="stat-number">¥{{ stats.totalSales.toFixed(2) }}</p>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon bg-orange">
          <i class="icon">🛍️</i>
        </div>
        <div class="stat-info">
          <h4>商品总数</h4>
          <p class="stat-number">{{ stats.productCount }}</p>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon bg-purple">
          <i class="icon">🏷️</i>
        </div>
        <div class="stat-info">
          <h4>分类总数</h4>
          <p class="stat-number">{{ stats.categoryCount }}</p>
        </div>
      </div>
    </div>
    
    <!-- 轮播图式图表区域 -->
    <div class="carousel-container"
         @mouseenter="pauseCarousel"
         @mouseleave="resumeCarousel">
      <div class="carousel-wrapper" ref="carouselWrapper">
        <div class="carousel-slides" :style="{ transform: `translateX(-${currentIndex * 100}%)` }">
          <!-- 销售额趋势图 -->
          <div class="carousel-slide">
            <div class="chart-card">
              <h4>金额趋势</h4>
              <div ref="salesTrendChartContainer" class="chart-wrapper"></div>
            </div>
          </div>
          
          <!-- 商品销售排行 -->
          <div class="carousel-slide">
            <div class="chart-card">
              <h4>商品销售排行</h4>
              <div ref="productRankingChartContainer" class="chart-wrapper"></div>
            </div>
          </div>
          
          <!-- 用户活跃度分析 -->
          <div class="carousel-slide">
            <div class="chart-card">
              <h4>用户活跃度分析</h4>
              <div ref="userActivityChartContainer" class="chart-wrapper"></div>
            </div>
          </div>
          
          <!-- 地区销售热力图 -->
          <div class="carousel-slide">
            <div class="chart-card">
              <h4>地区销售热力图</h4>
              <div ref="regionHeatmapChartContainer" class="chart-wrapper"></div>
            </div>
          </div>
          
          <!-- 用户地区分布 -->
          <div class="carousel-slide">
            <div class="chart-card">
              <h4>用户地区分布</h4>
              <div ref="userChartContainer" class="chart-wrapper"></div>
            </div>
          </div>
          
          <!-- 近一周订单统计 -->
          <div class="carousel-slide">
            <div class="chart-card">
              <h4>近一周订单统计</h4>
              <div ref="orderChartContainer" class="chart-wrapper"></div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 轮播图导航点 -->
      <div class="carousel-indicators">
        <span 
          v-for="(slide, index) in 6" 
          :key="index" 
          :class="['indicator', { active: currentIndex === index }]"
          @click="goToSlide(index)">
        </span>
      </div>
      
      <!-- 轮播图左右箭头 -->
      <button class="carousel-arrow carousel-arrow-left" @click="prevSlide">‹</button>
      <button class="carousel-arrow carousel-arrow-right" @click="nextSlide">›</button>
    </div>
    
    <!-- 热销商品 -->
    <div class="hot-products">
      <h4>热销商品</h4>
      <div class="products-list">
        <div class="product-item" v-for="product in hotProducts" :key="product.id">
          <div class="product-image">
            <img :src="product.image" :alt="product.name" />
          </div>
          <div class="product-info">
            <h5 class="product-name">{{ product.name }}</h5>
            <p class="product-description">{{ product.description }}</p>
            <div class="product-meta">
              <span class="product-price">¥{{ product.price.toFixed(2) }}</span>
              <span class="product-sales">销量: {{ product.sales }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, computed, onBeforeUnmount, watch } from 'vue'
import { useStore } from 'vuex'
import * as echarts from 'echarts'
import api from '../api/index.js'

const store = useStore()

// 统计数据
const stats = reactive({
  userCount: 0,
  orderCount: 0,
  totalSales: 0,
  productCount: 0,
  categoryCount: 0
})

// 图表容器引用
const userChartContainer = ref(null)
const orderChartContainer = ref(null)
const salesTrendChartContainer = ref(null)
const productRankingChartContainer = ref(null)
const userActivityChartContainer = ref(null)
const regionHeatmapChartContainer = ref(null)

// 轮播图相关
const currentIndex = ref(0)
const carouselWrapper = ref(null)
const carouselInterval = ref(null)

// 图表实例
let userChartInstance = null
let orderChartInstance = null
let salesTrendChartInstance = null
let productRankingChartInstance = null
let userActivityChartInstance = null
let regionHeatmapChartInstance = null

// 从后端API获取的数据
const userActivityData = ref({ dates: [], activityCounts: [] })
const salesTrendData = ref({ dates: [], salesAmounts: [] })

onMounted(() => {
  updateStats()
  // 初始化图表前先获取数据
  fetchDataFromAPI().then(() => {
    initCharts()
    startCarousel() // 开始自动轮播
  })
  
  // 监听store中数据的变化，触发数据刷新
  // 监听用户、订单、商品、分类数量的变化
  watch(
    () => [
      store.state.users.length,
      store.state.orders.length,
      store.state.products.length,
      store.state.categories.length
    ],
    () => {
      // 延迟刷新以避免频繁更新
      setTimeout(() => {
        updateStats() // 直接更新统计，而不是从API获取
        updateCharts()
      }, 500)
    },
    { deep: true }
  )
})

onBeforeUnmount(() => {
  // 清除定时器
  if (carouselInterval.value) {
    clearInterval(carouselInterval.value)
  }
  
  // 销毁图表实例
  if (userChartInstance) userChartInstance.dispose()
  if (orderChartInstance) orderChartInstance.dispose()
  if (salesTrendChartInstance) salesTrendChartInstance.dispose()
  if (productRankingChartInstance) productRankingChartInstance.dispose()
  if (userActivityChartInstance) userActivityChartInstance.dispose()
  if (regionHeatmapChartInstance) regionHeatmapChartInstance.dispose()
})

// 从后端API获取数据
const fetchDataFromAPI = async () => {
  try {
    // 获取用户活跃度数据
    const userActivityResponse = await api.getUserActivityData(7)
    userActivityData.value = userActivityResponse.data

    // 获取销售额趋势数据
    const salesTrendResponse = await api.getSalesTrendData(7)
    salesTrendData.value = salesTrendResponse.data

    // 获取统计数据 - 现在改为使用本地store数据
    updateStats()
  } catch (error) {
    console.error('获取数据失败:', error)
  }
}

// 更新统计数据
const updateStats = () => {
  // 直接从store获取数据
  stats.userCount = store.state.users.length
  stats.orderCount = store.state.orders.length
  stats.productCount = store.state.products.length
  stats.categoryCount = store.state.categories.length
  
  // 计算总销售额（已完成订单）
  let totalSales = 0
  if (store.state.orders && Array.isArray(store.state.orders)) {
    store.state.orders.forEach(order => {
      if (order.status === '已完成') {
        totalSales += order.amount || 0
      }
    })
  }
  stats.totalSales = totalSales
}

// 计算热销商品
const hotProducts = computed(() => {
  if (!store.state.products || !store.state.orders) {
    return []
  }

  // 创建商品销量映射
  const salesMap = {}
  store.state.products.forEach(product => {
    salesMap[product.id] = {
      ...product,
      sales: 0
    }
  })

  // 统计每个商品的销量
  store.state.orders.forEach(order => {
    // 这里简化处理，实际项目中可能需要更复杂的逻辑来关联订单和商品
    // 我们假设订单中的productName与商品的name匹配
    const product = store.state.products.find(p => p.name === order.productName)
    if (product) {
      salesMap[product.id].sales += 1
    }
  })

  // 转换为数组并按销量排序
  const productsWithSales = Object.values(salesMap)
  productsWithSales.sort((a, b) => b.sales - a.sales)

  // 返回前5个热销商品
  return productsWithSales.slice(0, 5)
})

// 刷新数据
const refreshData = () => {
  fetchDataFromAPI().then(() => {
    updateCharts()
  })
}

// 初始化图表
const initCharts = async () => {
  // 等待DOM更新
  await nextTick()
  
  // 初始化用户地区分布图表
  if (userChartContainer.value) {
    userChartInstance = echarts.init(userChartContainer.value)
    updateUserChart()
  }
  
  // 初始化订单统计图表
  if (orderChartContainer.value) {
    orderChartInstance = echarts.init(orderChartContainer.value)
    updateOrderChart()
  }
  
  // 初始化销售额趋势图
  if (salesTrendChartContainer.value) {
    salesTrendChartInstance = echarts.init(salesTrendChartContainer.value)
    updateSalesTrendChart()
  }
  
  // 初始化商品销售排行
  if (productRankingChartContainer.value) {
    productRankingChartInstance = echarts.init(productRankingChartContainer.value)
    updateProductRankingChart()
  }
  
  // 初始化用户活跃度分析
  if (userActivityChartContainer.value) {
    userActivityChartInstance = echarts.init(userActivityChartContainer.value)
    updateUserActivityChart()
  }
  
  // 初始化地区销售热力图
  if (regionHeatmapChartContainer.value) {
    regionHeatmapChartInstance = echarts.init(regionHeatmapChartContainer.value)
    updateRegionHeatmapChart()
  }
  
  // 监听窗口大小变化以自适应图表
  window.addEventListener('resize', handleResize)
}

// 处理窗口大小变化
const handleResize = () => {
  if (userChartInstance) userChartInstance.resize()
  if (orderChartInstance) orderChartInstance.resize()
  if (salesTrendChartInstance) salesTrendChartInstance.resize()
  if (productRankingChartInstance) productRankingChartInstance.resize()
  if (userActivityChartInstance) userActivityChartInstance.resize()
  if (regionHeatmapChartInstance) regionHeatmapChartInstance.resize()
}

// 更新所有图表
const updateCharts = () => {
  updateUserChart()
  updateOrderChart()
  updateSalesTrendChart()
  updateProductRankingChart()
  updateUserActivityChart()
  updateRegionHeatmapChart()
}

// 更新用户地区分布图表
const updateUserChart = () => {
  if (!userChartInstance) return
  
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
    tooltip: {
      trigger: 'item'
    },
    legend: {
      orient: 'horizontal',
      bottom: 0
    },
    series: [
      {
        name: '用户数量',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: true,
          formatter: '{b}: {c}人\\n{d}%'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: '14',
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: true
        },
        data: Object.entries(addressData).map(([name, value]) => ({
          name,
          value
        }))
      }
    ]
  }
  
  // 设置配置项
  userChartInstance.setOption(option)
}

// 更新订单统计图表
const updateOrderChart = () => {
  if (!orderChartInstance) return
  
  // 生成近一周的日期
  const dates = []
  const orderCounts = []
  
  // 创建一个映射来存储每天的订单数
  const orderDateMap = {}
  
  // 初始化近7天的数据
  for (let i = 6; i >= 0; i--) {
    const date = new Date()
    date.setDate(date.getDate() - i)
    const dateString = `${date.getMonth() + 1}-${date.getDate()}`
    dates.push(dateString)
    orderDateMap[dateString] = 0
  }
  
  // 统计订单数据
  ;(store.state.orders || []).forEach(order => {
    if (order.createTime) {
      // 解析日期字符串，假设格式为 "YYYY-MM-DD HH:MM:SS"
      const datePart = order.createTime.split(' ')[0]
      const dateObj = new Date(datePart)
      const dateString = `${dateObj.getMonth() + 1}-${dateObj.getDate()}`
      
      // 如果日期在近一周范围内，则增加计数
      if (orderDateMap.hasOwnProperty(dateString)) {
        orderDateMap[dateString]++
      }
    }
  })
  
  // 将统计结果放入数组
  dates.forEach(date => {
    orderCounts.push(orderDateMap[date] || 0)
  })
  
  // 图表配置
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      containLabel: true
    },
    xAxis: [
      {
        type: 'category',
        data: dates,
        axisTick: {
          alignWithLabel: true
        }
      }
    ],
    yAxis: [
      {
        type: 'value'
      }
    ],
    series: [
      {
        name: '订单数量',
        type: 'bar',
        barWidth: '60%',
        data: orderCounts,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#ffb6c1' },
            { offset: 1, color: '#ff6b9a' }
          ])
        }
      }
    ]
  }
  
  // 设置配置项
  orderChartInstance.setOption(option)
}

// 更新销售额趋势图
const updateSalesTrendChart = () => {
  if (!salesTrendChartInstance) return
  
  // 使用从后端API获取的数据
  const dates = salesTrendData.value.dates
  const salesAmounts = salesTrendData.value.salesAmounts
  
  // 图表配置
  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: '{b}<br/>{a}: ¥{c}'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: dates
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        formatter: '¥{value}'
      }
    },
    series: [{
      name: '销售额',
      type: 'line',
      data: salesAmounts,
      smooth: true,
      itemStyle: {
        color: '#ff6b9a'
      },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(255, 107, 154, 0.8)' },
          { offset: 1, color: 'rgba(255, 107, 154, 0.1)' }
        ])
      }
    }]
  }
  
  // 设置配置项
  salesTrendChartInstance.setOption(option)
}

// 更新商品销售排行
const updateProductRankingChart = () => {
  if (!productRankingChartInstance) return
  
  // 统计商品销量
  const productSales = {}
  
  // 初始化商品销量
  ;(store.state.products || []).forEach(product => {
    productSales[product.name] = 0
  })
  
  // 统计每个商品的销量
  ;(store.state.orders || []).forEach(order => {
    if (order.productName && order.status === '已完成') {
      productSales[order.productName] = (productSales[order.productName] || 0) + 1
    }
  })
  
  // 转换为数组并排序
  const productSalesArray = Object.entries(productSales)
    .map(([name, sales]) => ({ name, sales }))
    .sort((a, b) => b.sales - a.sales)
    .slice(0, 10) // 取前10个商品
  
  // 提取数据
  const productNames = productSalesArray.map(item => item.name)
  const salesData = productSalesArray.map(item => item.sales)
  
  // 图表配置
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'value',
      boundaryGap: [0, 0.01]
    },
    yAxis: {
      type: 'category',
      data: productNames
    },
    series: [{
      name: '销量',
      type: 'bar',
      data: salesData,
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#ffb6c1' },
          { offset: 1, color: '#ff6b9a' }
        ])
      }
    }]
  }
  
  // 设置配置项
  productRankingChartInstance.setOption(option)
}

// 更新用户活跃度分析
const updateUserActivityChart = () => {
  if (!userActivityChartInstance) return
  
  // 使用从后端API获取的数据
  const dates = userActivityData.value.dates
  const userActivity = userActivityData.value.activityCounts
  
  // 图表配置
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: dates
    },
    yAxis: {
      type: 'value'
    },
    series: [{
      name: '用户活跃度',
      type: 'line',
      data: userActivity,
      smooth: true,
      itemStyle: {
        color: '#409eff'
      },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(64, 158, 255, 0.8)' },
          { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
        ])
      }
    }]
  }
  
  // 设置配置项
  userActivityChartInstance.setOption(option)
}

// 更新地区销售热力图
const updateRegionHeatmapChart = () => {
  if (!regionHeatmapChartInstance) return
  
  // 统计各地区销售额
  const regionSales = {}
  
  // 遍历用户获取地区信息
  ;(store.state.users || []).forEach(user => {
    if (user.address) {
      const region = user.address.split(/省|市|自治区|特别行政区/)[0]
      regionSales[region] = regionSales[region] || 0
      
      // 查找该用户下的已完成订单
      const userOrders = (store.state.orders || []).filter(
        order => order.customerName === user.name && order.status === '已完成'
      )
      
      // 累加该用户的订单金额
      userOrders.forEach(order => {
        regionSales[region] += order.amount || 0
      })
    }
  })
  
  // 转换为数组并排序
  const regionSalesArray = Object.entries(regionSales)
    .map(([name, sales]) => ({ name, sales: parseFloat(sales.toFixed(2)) }))
    .sort((a, b) => b.sales - a.sales)
  
  // 提取数据
  const regionNames = regionSalesArray.map(item => item.name)
  const salesData = regionSalesArray.map(item => item.sales)
  
  // 图表配置
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      },
      formatter: '{b}<br/>{a}: ¥{c}'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: regionNames
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        formatter: '¥{value}'
      }
    },
    series: [{
      name: '销售额',
      type: 'bar',
      data: salesData,
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#5cdbd3' },
          { offset: 1, color: '#3cb9b3' }
        ])
      }
    }]
  }
  
  // 设置配置项
  regionHeatmapChartInstance.setOption(option)
}

// 轮播图功能
const goToSlide = (index) => {
  currentIndex.value = index
  restartCarousel() // 添加：手动切换后重启轮播
}

const nextSlide = () => {
  currentIndex.value = (currentIndex.value + 1) % 6
  restartCarousel() // 修复：每次切换幻灯片后重启轮播
}

const prevSlide = () => {
  currentIndex.value = (currentIndex.value - 1 + 6) % 6
  restartCarousel() // 修复：每次切换幻灯片后重启轮播
}

const startCarousel = () => {
  // 先清除已存在的定时器，防止重复
  if (carouselInterval.value) {
    clearInterval(carouselInterval.value)
  }
  carouselInterval.value = setInterval(() => {
    nextSlide()
  }, 3000) // 修改为每3秒切换一次
}

// 新增：重启轮播的函数
const restartCarousel = () => {
  if (carouselInterval.value) {
    clearInterval(carouselInterval.value)
  }
  carouselInterval.value = setInterval(() => {
    nextSlide()
  }, 3000) // 修改为每3秒切换一次
}

// 鼠标悬停时暂停轮播
const pauseCarousel = () => {
  if (carouselInterval.value) {
    clearInterval(carouselInterval.value)
  }
}

// 鼠标离开时重新开始轮播
const resumeCarousel = () => {
  startCarousel()
}
</script>

<style scoped>
.data-display {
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

.btn-secondary {
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: 500;
  transition: all 0.3s ease;
  background: #fff;
  color: #606266;
  border: 1px solid #dcdfe6;
}

.btn-secondary:hover {
  background: #f5f7fa;
  transform: translateY(-2px);
}

/* 统计卡片 */
.stats-container {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 20px;
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
  font-size: 24px;
}

.bg-blue {
  background: #e8f4fd;
  color: #2196f3;
}

.bg-green {
  background: #e6f7ee;
  color: #38b000;
}

.bg-red {
  background: #fcebf2;
  color: #ff6b9a;
}

.bg-orange {
  background: #fff7e6;
  color: #ff9800;
}

.bg-purple {
  background: #f5f0ff;
  color: #7e57c2;
}

.stat-info h4 {
  margin: 0 0 5px 0;
  color: #666;
  font-weight: 500;
  font-size: 14px;
}

.stat-number {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
  color: #333;
}

/* 轮播图容器 */
.carousel-container {
  position: relative;
  margin-bottom: 30px;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.carousel-wrapper {
  overflow: hidden;
  border-radius: 8px;
}

.carousel-slides {
  display: flex;
  transition: transform 0.5s ease-in-out;
  height: 400px;
}

.carousel-slide {
  min-width: 100%;
  background: #fff;
}

.chart-card {
  padding: 20px;
  height: 100%;
  box-sizing: border-box;
}

.chart-card h4 {
  margin: 0 0 15px 0;
  color: #333;
  font-weight: 500;
}

.chart-wrapper {
  height: calc(100% - 30px);
  width: 100%;
}

/* 轮播图导航点 */
.carousel-indicators {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 10px;
  z-index: 10;
}

.indicator {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  transition: background 0.3s ease;
}

.indicator.active {
  background: #fff;
}

/* 轮播图箭头 */
.carousel-arrow {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  background: rgba(255, 255, 255, 0.9);
  border: none;
  width: 50px;
  height: 50px;
  border-radius: 50%;
  font-size: 24px;
  cursor: pointer;
  z-index: 10;
  transition: all 0.3s ease;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #333;
  font-weight: bold;
}

.carousel-arrow-left {
  left: 20px; /* 修改：设置左侧位置 */
}

.carousel-arrow-right {
  right: 20px; /* 修改：设置右侧位置 */
}

.carousel-arrow:hover {
  background: #fff;
  transform: translateY(-50%) scale(1.1);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
}

.carousel-arrow:active {
  transform: translateY(-50%) scale(1.05);
}

/* 热销商品 */
.hot-products {
  margin-top: 30px;
}

.hot-products h4 {
  margin: 0 0 20px 0;
  color: #333;
  font-size: 18px;
  font-weight: 600;
  border-bottom: 2px solid #409eff;
  padding-bottom: 10px;
  display: inline-block;
}

.products-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.product-item {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.08);
  padding: 15px;
  display: flex;
  align-items: center;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.product-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.15);
}

.product-image {
  flex-shrink: 0;
  margin-right: 15px;
}

.product-image img {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 8px;
  border: 1px solid #eee;
}

.product-info {
  flex: 1;
  min-width: 0;
}

.product-name {
  margin: 0 0 5px 0;
  font-size: 16px;
  font-weight: 600;
  color: #333;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-description {
  margin: 0 0 10px 0;
  font-size: 13px;
  color: #666;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.product-price {
  font-weight: 600;
  color: #ff6b9a;
  font-size: 16px;
}

.product-sales {
  font-size: 13px;
  color: #999;
  background: #f5f7fa;
  padding: 2px 8px;
  border-radius: 12px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .product-item {
    flex-direction: column;
    text-align: center;
  }
  
  .product-image {
    margin-right: 0;
    margin-bottom: 10px;
  }
  
  .product-meta {
    width: 100%;
  }
}
</style>