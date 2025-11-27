package com.example.backend;

import com.example.backend.entity.User;
import com.example.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;


@RestController
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, String> payload) {
        Map<String, Object> response = new HashMap<>();
        String username = payload.get("username");
        String password = payload.get("password");

        // 1. 校验输入
        if (username == null || username.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {
            response.put("status", "error");
            response.put("message", "信息不完整");
            return response;
        }

        // 2. 关键修正在这里！！！
        // 如果能查到这个用户 (结果 != null)，说明被占用了，这才是“已存在”
        if (userRepository.findByUsername(username) != null) {
            response.put("status", "error");
            response.put("message", "用户名已存在");
            return response;
        }

        // 3. 保存到 MySQL
        // (确保您的 User 实体类有这个构造函数，如果没有，请用 setUsername/setPassword)
        try {
            User newUser = new User();
            newUser.setUsername(username);
            newUser.setPassword(password);
            // 如果您的 User 类有带参构造函数 User(String, String)，也可以保持您原来的写法

            userRepository.save(newUser);

            response.put("status", "success");
            response.put("message", "注册成功");
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "保存失败: " + e.getMessage());
        }

        return response;
    }


    // 登录接口
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User loginUser) {
        // 1. 根据用户名查找用户 (直接返回 User 对象，不再是 Optional)
        User user = userRepository.findByUsername(loginUser.getUsername());

        // 2. 判断用户是否存在
        if (user != null) {
            // 3. 比对密码 (注意：确保 loginUser.getPassword() 不为 null)
            if (loginUser.getPassword() != null && loginUser.getPassword().equals(user.getPassword())) {
                // 登录成功，返回用户信息
                return ResponseEntity.ok(Map.of(
                        "status", "success",
                        "message", "登录成功",
                        "userId", user.getId(),
                        "username", user.getUsername()
                ));
            } else {
                // 密码错误
                return ResponseEntity.status(401).body(Map.of("status", "fail", "message", "密码错误"));
            }
        } else {
            // 用户不存在
            return ResponseEntity.status(404).body(Map.of("status", "fail", "message", "用户不存在"));
        }
    }
    @PostMapping("/user/update")
    public ResponseEntity<?> updateUserProfile(@RequestBody Map<String, String> payload) {
        try {
            String username = payload.get("username");
            String bio = payload.get("bio");
            String avatarBase64 = payload.get("avatar");

            System.out.println(">>> 收到保存请求: " + username);

            if (username == null || username.isEmpty()) {
                return ResponseEntity.badRequest().body("Username is empty");
            }

            // 1. 核心逻辑：先查数据库
            User user = userRepository.findByUsername(username);

            // 2. 补救逻辑：如果查不到（不管是因为没注册，还是表删了），直接新建！
            if (user == null) {
                System.out.println(">>> ⚠️ 注意：数据库没找到 " + username + "，正在自动创建新账号...");
                user = new User();
                user.setUsername(username);
                user.setPassword("123456"); // 默认密码，防止数据库报错
            } else {
                System.out.println(">>> ✅ 找到老用户，准备更新资料...");
            }

            // 3. 无论新老用户，都更新资料
            if (bio != null) user.setBio(bio);
            if (avatarBase64 != null && !avatarBase64.isEmpty()) {
                user.setAvatar(avatarBase64);
            }

            // 4. 强制保存
            userRepository.save(user);
            System.out.println(">>> 💾 数据库保存成功！");

            return ResponseEntity.ok(Map.of("status", "success"));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }
    @GetMapping("/user/{username}")
    public ResponseEntity<?> getUserProfile(@PathVariable("username") String username) {
        System.out.println(">>> [DEBUG] 收到查询请求: " + username);

        // 1. 处理可能的空格或换行符
        if (username != null) {
            username = username.trim();
        }

        // 2. 查数据库
        User user = userRepository.findByUsername(username);

        if (user != null) {
            System.out.println(">>> ✅ 查到用户: " + user.getUsername());

            Map<String, String> response = new HashMap<>();
            response.put("username", user.getUsername());
            response.put("bio", user.getBio() == null ? "暂无简介" : user.getBio());
            response.put("avatar", user.getAvatar() == null ? "" : user.getAvatar());
            // 如果 User 实体里有 email/phone，也可以加在这里
            response.put("email", "暂无");
            response.put("phone", "暂无");

            return ResponseEntity.ok(response);
        } else {
            System.out.println(">>> ❌ 查无此人: " + username);
            return ResponseEntity.status(404).body(Map.of("error", "User not found"));
        }
    }


}