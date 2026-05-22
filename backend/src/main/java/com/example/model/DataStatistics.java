package com.example.model;

import java.math.BigDecimal;

public class DataStatistics {
    private long userCount;
    private long orderCount;
    private long productCount;
    private BigDecimal totalSales;  // 新增：总销售额
    private long categoryCount;     // 新增：分类总数

    public DataStatistics() {
    }

    public DataStatistics(long userCount, long orderCount, long productCount) {
        this.userCount = userCount;
        this.orderCount = orderCount;
        this.productCount = productCount;
    }
    
    // 新增带全部参数的构造函数
    public DataStatistics(long userCount, long orderCount, long productCount, BigDecimal totalSales, long categoryCount) {
        this.userCount = userCount;
        this.orderCount = orderCount;
        this.productCount = productCount;
        this.totalSales = totalSales;
        this.categoryCount = categoryCount;
    }

    // Getter和Setter方法
    public long getUserCount() {
        return userCount;
    }

    public void setUserCount(long userCount) {
        this.userCount = userCount;
    }

    public long getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(long orderCount) {
        this.orderCount = orderCount;
    }

    public long getProductCount() {
        return productCount;
    }

    public void setProductCount(long productCount) {
        this.productCount = productCount;
    }
    
    // 新增：总销售额的getter和setter
    public BigDecimal getTotalSales() {
        return totalSales;
    }
    
    public void setTotalSales(BigDecimal totalSales) {
        this.totalSales = totalSales;
    }
    
    // 新增：分类总数的getter和setter
    public long getCategoryCount() {
        return categoryCount;
    }
    
    public void setCategoryCount(long categoryCount) {
        this.categoryCount = categoryCount;
    }
}