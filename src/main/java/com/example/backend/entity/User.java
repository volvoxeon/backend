package com.example.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    // === 必须添加以下两个字段才能保存资料 ===

    // 1. 简介字段
    private String bio;

    // 2. 头像字段 (必须加 @Lob 和 LONGTEXT，否则无法存储 Base64 图片)
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String avatar;

    // === 构造函数 ===
    public User() {}

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // === Getter 和 Setter (缺一不可) ===
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    // 新增字段的 Getter/Setter
    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
}

