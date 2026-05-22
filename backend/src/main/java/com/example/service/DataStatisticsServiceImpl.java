package com.example.service;

import com.example.model.DataStatistics;
import com.example.repository.OrderRepository;
import com.example.repository.ProductRepository;
import com.example.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class DataStatisticsServiceImpl implements DataStatisticsService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private UserRepository userRepository;

    @Override
    public long getUserCount() {
        return userRepository.count();
    }

    @Override
    public long getOrderCount() {
        return orderRepository.count();
    }

    
    @Override
    public long getProductCount() {
        return productRepository.count();
    }

    @Override
    public DataStatistics getStatistics() {
        long userCount = userRepository.count();
        long orderCount = orderRepository.count();
        long productCount = productRepository.count();
        
        return new DataStatistics(userCount, orderCount, productCount);
    }
    
    // 新增：获取总销售额
    public BigDecimal getTotalSales() {
        // 获取所有已完成订单的总金额
        List<com.example.model.Order> orders = orderRepository.findAll();
        BigDecimal totalSales = BigDecimal.ZERO;
        for (com.example.model.Order order : orders) {
            if ("已完成".equals(order.getStatus())) {
                totalSales = totalSales.add(order.getAmount());
            }
        }
        return totalSales;
    }
    
    // 新增：获取分类总数
    public long getCategoryCount() {
        // 由于没有分类实体，我们暂时返回一个估算值
        // 在实际实现中，这里应该查询分类表
        return 9; // 根据store/index.js中的初始化数据，有9个分类
    }
}