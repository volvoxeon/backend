package com.example.backend.repository;

import com.example.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import com.example.backend.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
    // 只需要定义方法名，JPA 自动生成 SQL：SELECT * FROM users WHERE username = ?
    User findByUsername(String username);
}
