package com.shengmi.server.controller;

import com.shengmi.server.entity.User;
import com.shengmi.server.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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
    
    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;
    
    
    /**
     * 用户登录
     * 
     * @param loginRequest 登录请求（包含用户名和密码）
     * @return 登录结果
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @RequestParam String username,
            @RequestParam String password) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            logger.info("用户登录请求开始");
            
            // 参数验证
            
            if (username == null || username.trim().isEmpty()) {
                logger.warn("登录失败：用户名为空");
                response.put("code", 400);
                response.put("result", new HashMap<>());
                response.put("message", "用户名不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            if (password == null || password.trim().isEmpty()) {
                logger.warn("登录失败：密码为空，用户名: {}", username);
                response.put("code", 400);
                response.put("result", new HashMap<>());
                response.put("message", "密码不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            logger.debug("开始验证用户登录，用户名: {}", username);
            
            // 调用service进行登录验证
            User user = userService.login(username.trim(), password);
            
            if (user != null) {
                // 登录成功
                logger.info("用户登录成功，用户ID: {}, 用户名: {}", user.getId(), user.getUsername());
                response.put("code", 200);
                response.put("result", Map.of(
                    "id", user.getId(),
                    "avatar", user.getAvatar() != null ? user.getAvatar() : "",
                    "nickname", user.getNickname() != null ? user.getNickname() : user.getUsername(),
                    "info", user.getInfo() != null ? user.getInfo() : "",
                    "focus", user.getFocus() != null ? user.getFocus() : 0,
                    "follower", user.getFollower() != null ? user.getFollower() : 0,
                    "collect", user.getCollect() != null ? user.getCollect() : 0,
                    "recipe", user.getRecipe() != null ? user.getRecipe() : 0
                ));
                response.put("message", "登录成功");
                return ResponseEntity.ok(response);
            } else {
                // 登录失败
                logger.warn("用户登录失败：用户名或密码错误，用户名: {}", username);
                response.put("code", 401);
                response.put("result", new HashMap<>());
                response.put("message", "用户名或密码错误");
                return ResponseEntity.badRequest().body(response);
            }
            
        } catch (Exception e) {
            logger.error("用户登录异常: {}", e.getMessage(), e);
            response.put("code", 500);
            response.put("result", new HashMap<>());
            response.put("message", "登录失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 用户注册
     * 
     * @param registerRequest 注册请求（包含用户名和密码）
     * @return 注册结果
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(
            @RequestParam String username,
            @RequestParam String password) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 参数验证
            
            logger.info("用户注册请求开始，用户名: {}", username);
            
            if (username == null || username.trim().isEmpty()) {
                logger.warn("注册失败：用户名为空");
                response.put("code", 400);
                response.put("result", new HashMap<>());
                response.put("message", "用户名不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            if (password == null || password.trim().isEmpty()) {
                logger.warn("注册失败：密码为空，用户名: {}", username);
                response.put("code", 400);
                response.put("result", new HashMap<>());
                response.put("message", "密码不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            logger.debug("开始注册用户，用户名: {}", username);
            
            // 创建用户对象
            User user = new User();
            user.setUsername(username.trim());
            user.setPassword(password);
            
            // 调用service进行注册
            User registeredUser = userService.register(user);
            
            if (registeredUser != null) {
                logger.info("用户注册成功，用户ID: {}, 用户名: {}", registeredUser.getId(), registeredUser.getUsername());
                response.put("code", 200);
                response.put("result", Map.of(
                    "id", registeredUser.getId(),
                    "username", registeredUser.getUsername(),
                    "nickname", registeredUser.getNickname() != null ? registeredUser.getNickname() : "",
                    "avatar", registeredUser.getAvatar() != null ? registeredUser.getAvatar() : "",
                    "info", registeredUser.getInfo() != null ? registeredUser.getInfo() : "",
                    "focus", registeredUser.getFocus() != null ? registeredUser.getFocus() : 0,
                    "follower", registeredUser.getFollower() != null ? registeredUser.getFollower() : 0,
                    "collect", registeredUser.getCollect() != null ? registeredUser.getCollect() : 0,
                    "recipe", registeredUser.getRecipe() != null ? registeredUser.getRecipe() : 0
                ));
                response.put("message", "注册成功");
                return ResponseEntity.ok(response);
            } else {
                logger.warn("用户注册失败，用户名: {}", username);
                response.put("code", 500);
                response.put("result", new HashMap<>());
                response.put("message", "注册失败");
                return ResponseEntity.badRequest().body(response);
            }
            
        } catch (Exception e) {
            logger.error("用户注册异常，用户名: {}, 错误: {}", username, e.getMessage(), e);
            response.put("code", 500);
            response.put("result", new HashMap<>());
            response.put("message", "注册失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 用户登出
     * 
     * @param logoutRequest 登出请求（包含用户ID）
     * @return 登出结果
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(@RequestParam Long userId) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 参数验证
            if (userId == null) {
                logger.warn("登出失败：用户ID为空");
                response.put("code", 400);
                response.put("result", new HashMap<>());
                response.put("message", "用户ID不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            logger.info("用户登出请求，用户ID: {}", userId);
            
            // 这里可以添加登出逻辑，比如清除session、token等
            // 目前简单返回成功
            logger.info("用户登出成功，用户ID: {}", userId);
            response.put("code", 200);
            response.put("result", new HashMap<>());
            response.put("message", "登出成功");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("用户登出异常，错误: {}", e.getMessage(), e);
            response.put("code", 500);
            response.put("result", new HashMap<>());
            response.put("message", "登出失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 修改个人信息
     * 
     * @param updateRequest 更新请求（包含用户ID、昵称、个人简介、头像）
     * @return 更新结果
     */
    @PostMapping("/update")
    public ResponseEntity<Map<String, Object>> update(
            @RequestParam Long userId,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) String info,
            @RequestParam(required = false) MultipartFile avatar) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 参数验证
            if (userId == null) {
                logger.warn("更新个人信息失败：用户ID为空");
                response.put("code", 400);
                response.put("result", new HashMap<>());
                response.put("message", "用户ID不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            logger.info("用户更新个人信息请求，用户ID: {}, 昵称: {}, 头像文件: {}", userId, nickname, avatar != null ? avatar.getOriginalFilename() : "无");
            
            // 调用service进行更新
            boolean updateResult = userService.updateUserInfo(userId, nickname, info, avatar);
            
            if (updateResult) {
                logger.info("用户更新个人信息成功，用户ID: {}", userId);
                response.put("code", 200);
                response.put("result", new HashMap<>());
                response.put("message", "更新成功");
                return ResponseEntity.ok(response);
            } else {
                logger.warn("用户更新个人信息失败，用户ID: {}", userId);
                response.put("code", 500);
                response.put("result", new HashMap<>());
                response.put("message", "更新失败");
                return ResponseEntity.badRequest().body(response);
            }
            
        } catch (Exception e) {
            logger.error("用户更新个人信息异常，错误: {}", e.getMessage(), e);
            response.put("code", 500);
            response.put("result", new HashMap<>());
            response.put("message", "更新失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}