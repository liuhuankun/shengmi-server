package com.shengmi.server.controller;

import com.shengmi.server.entity.User;
import com.shengmi.server.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户控制器
 * 
 * @author Shengmi Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/users")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    
    /**
     * 用户登录
     * 
     * @param loginRequest 登录请求（包含用户名和密码）
     * @return 登录结果
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> loginRequest) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            String username = loginRequest.get("username");
            String password = loginRequest.get("password");
            
            // 验证参数
            if (username == null || username.trim().isEmpty()) {
                response.put("status", "error");
                response.put("message", "用户名不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            if (password == null || password.trim().isEmpty()) {
                response.put("status", "error");
                response.put("message", "密码不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 调用用户服务进行登录验证
            User user = userService.login(username, password);
            
            if (user != null) {
                // 登录成功，不返回密码
                user.setPassword(null);
                
                response.put("status", "success");
                response.put("data", Map.of(
                    "user", user,
                    "token", "mock-jwt-token-" + user.getId() // 简化实现，实际项目中应使用JWT
                ));
                response.put("message", "登录成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "error");
                response.put("message", "用户名或密码错误");
                return ResponseEntity.badRequest().body(response);
            }
            
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "登录失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}