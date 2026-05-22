package com.example.repository;

import com.example.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    List<User> findByNameContainingIgnoreCase(String name);
    
    // 根据手机号搜索用户
    User findByPhone(String phone);
    
    // 根据邮箱搜索用户
    User findByEmail(String email);
    
    // 获取所有用户
    List<User> findAll();
}