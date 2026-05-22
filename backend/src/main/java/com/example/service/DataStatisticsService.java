package com.example.service;

import com.example.model.DataStatistics;
import java.math.BigDecimal;

public interface DataStatisticsService {
    
    // 获取用户总数
    long getUserCount();
    
    // 获取订单总数
    long getOrderCount();
    
    // 获取商品总数
    long getProductCount();
    
    // 获取统计数据
    DataStatistics getStatistics();
    
    // 新增：获取总销售额
    BigDecimal getTotalSales();
    
    // 新增：获取分类总数
    long getCategoryCount();
}