package com.kru.teacher.controller;

import java.util.Collections;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.kru.teacher.entity.User;
import com.kru.teacher.repository.UserRepository;
import com.kru.teacher.security.JwtUtil;
import com.kru.teacher.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {
    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public User register(@RequestBody User user) {
        System.out.println("Hello");
        return userService.register(user);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User loginRequest) {
        // 1. หา user จาก email
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElse(null);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("ไม่พบผู้ใช้นี้");
        }

        // 2. เช็ค password (ใช้ BCrypt/PasswordEncoder)
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("รหัสผ่านไม่ถูกต้อง");
        }

        // 3. ถ้าผ่าน สร้าง JWT ส่งกลับ (ฝัง userId, email)
        String token = JwtUtil.generateToken(user.getId(), user.getEmail());
        return ResponseEntity.ok(Collections.singletonMap("token", token));
    }

}
