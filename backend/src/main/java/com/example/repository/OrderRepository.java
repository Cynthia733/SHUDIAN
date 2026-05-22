package com.example.repository;

import com.example.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByOrderNoContainingIgnoreCaseOrCustomerNameContainingIgnoreCaseOrProductNameContainingIgnoreCaseOrStatusContainingIgnoreCase(
        String orderNoKeyword, String customerNameKeyword, String productNameKeyword, String statusKeyword);

    // 根据创建时间统计订单数量
    @Query("SELECT COUNT(o) FROM Order o WHERE o.createTime LIKE %:date%")
    int countByCreateTimeContaining(@Param("date") String date);

    // 根据创建时间和状态统计销售额
    @Query("SELECT COALESCE(SUM(o.amount), 0) FROM Order o WHERE o.createTime LIKE %:date% AND o.status = :status")
    Double sumAmountByCreateTimeContainingAndStatus(@Param("date") String date, @Param("status") String status);
}