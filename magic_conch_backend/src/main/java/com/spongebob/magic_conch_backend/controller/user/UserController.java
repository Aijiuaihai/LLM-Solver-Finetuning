package com.spongebob.magic_conch_backend.controller.user;

import com.spongebob.magic_conch_backend.model.User;
import com.spongebob.magic_conch_backend.service.impl.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserDetailsService userDetailsService;

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterDto dto) {
        String result = userService.registerUser(dto.username(), dto.password(), dto.email());
        Map<String, Object> response = new HashMap<>();
        boolean isSuccess = !result.contains("已存在") && !result.contains("已被注册");
        response.put("success", isSuccess);
        response.put("message", isSuccess ? "注册成功" : result);
        return ResponseEntity.status(isSuccess ? 200 : 409).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginDto dto) {
        String result = userService.loginUser(dto.username(), dto.password());
        Map<String, Object> response = new HashMap<>();
        boolean isSuccess = result.startsWith("Bearer ");

        if (isSuccess) {
            String token = result.substring(7);

            UserDetails userDetails = userDetailsService.loadUserByUsername(dto.username());
            String role = userDetails.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .findFirst()
                    .orElse("ROLE_user");

            response.put("success", true);
            response.put("message", result);
            response.put("token", token);
            response.put("role", role);
            return ResponseEntity.ok(response);
        } else {
            response.put("success", false);
            response.put("message", "认证失败");
            response.put("token", null);
            return ResponseEntity.status(401).body(response);
        }
    }

    // 获取当前用户信息接口
    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getUserProfile() {
        // 从 SecurityContext 获取用户名
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        String username;
        if (principal instanceof UserDetails userDetails) {
            username = userDetails.getUsername();
        } else if (principal instanceof String) {
            username = (String) principal;
        } else {
            return ResponseEntity.status(401).body(Map.of("message", "未认证"));
        }

        User user = userService.findByUsername(username);
        if (user == null) {
            return ResponseEntity.status(404).body(Map.of("message", "用户不存在"));
        }

        Map<String, Object> data = new HashMap<>();
        data.put("username", user.getUsername());
        data.put("email", user.getEmail());
        return ResponseEntity.ok(data);
    }
    @PutMapping("/profile")
    public ResponseEntity<Map<String, Object>> updateUserProfile(@RequestBody Map<String, String> payload) {
        // 1. 认证用户
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        String username;
        if (principal instanceof UserDetails userDetails) {
            username = userDetails.getUsername();
        } else if (principal instanceof String) {
            username = (String) principal;
        } else {
            return ResponseEntity.status(401).body(Map.of("message", "未认证"));
        }

        // 2. 获取当前用户
        User user = userService.findByUsername(username);
        if (user == null) {
            return ResponseEntity.status(404).body(Map.of("message", "用户不存在"));
        }

        // 3. 读取前端传来的字段
        String newUsername = payload.get("username");
        String newEmail = payload.get("email");
        String newPassword = payload.get("password");

        if (newUsername != null && !newUsername.equals(user.getUsername())) {
            if (userService.existsByUsername(newUsername)) {
                return ResponseEntity.status(409).body(Map.of("message", "用户名已被使用"));
            }
            user.setUsername(newUsername);
        }

        if (newEmail != null && !newEmail.equals(user.getEmail())) {
            if (userService.existsByEmail(newEmail)) {
                return ResponseEntity.status(409).body(Map.of("message", "邮箱已被使用"));
            }
            user.setEmail(newEmail);
        }

        if (newPassword != null && !newPassword.isBlank()) {
            user.setPassword(userService.encodePassword(newPassword));
        }

        userService.save(user);

        return ResponseEntity.ok(Map.of("message", "更新成功"));
    }
}
