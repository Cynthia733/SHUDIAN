package com.example.controller;

import com.example.model.DataStatistics;
import com.example.service.DataStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/data")
@CrossOrigin(origins = "http://localhost:5173")
public class DataStatisticsController {

    @Autowired
    private DataStatisticsService dataStatisticsService;

    @Autowired
    private com.example.repository.OrderRepository orderRepository;

    @GetMapping("/stats")
    public ResponseEntity<DataStatistics> getStatistics() {
        // 获取基本统计数据
        long userCount = dataStatisticsService.getUserCount();
        long orderCount = dataStatisticsService.getOrderCount();
        long productCount = dataStatisticsService.getProductCount();
        java.math.BigDecimal totalSales = dataStatisticsService.getTotalSales();
        long categoryCount = dataStatisticsService.getCategoryCount();
        
        // 创建完整的统计数据对象
        DataStatistics stats = new DataStatistics(userCount, orderCount, productCount, totalSales, categoryCount);
        return ResponseEntity.ok(stats);
    }

    // 获取用户活跃度数据
    @GetMapping("/user-activity")
    public ResponseEntity<Map<String, Object>> getUserActivityData(
            @RequestParam(defaultValue = "7") int days) {
        Map<String, Object> result = new HashMap<>();
        
        // 生成近N天的日期
        List<String> dates = new ArrayList<>();
        List<Integer> activityCounts = new ArrayList<>();
        
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            String dateString = date.format(DateTimeFormatter.ofPattern("M-d"));
            dates.add(dateString);
            
            // 统计该日期的订单数（作为用户活跃度指标）
            int count = orderRepository.countByCreateTimeContaining(date.toString());
            activityCounts.add(count);
        }
        
        result.put("dates", dates);
        result.put("activityCounts", activityCounts);
        
        return ResponseEntity.ok(result);
    }

    // 获取销售额趋势数据
    @GetMapping("/sales-trend")
    public ResponseEntity<Map<String, Object>> getSalesTrendData(
            @RequestParam(defaultValue = "7") int days) {
        Map<String, Object> result = new HashMap<>();
        
        // 生成近N天的日期
        List<String> dates = new ArrayList<>();
        List<Double> salesAmounts = new ArrayList<>();
        
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            String dateString = date.format(DateTimeFormatter.ofPattern("M-d"));
            dates.add(dateString);
            
            // 统计该日期的销售额（已完成订单）
            double sales = orderRepository.sumAmountByCreateTimeContainingAndStatus(date.toString(), "已完成");
            salesAmounts.add(sales);
        }
        
        result.put("dates", dates);
        result.put("salesAmounts", salesAmounts);
        
        return ResponseEntity.ok(result);
    }
}