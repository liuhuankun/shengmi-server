package com.shengmi.server.controller;

import com.shengmi.server.entity.Recipe;
import com.shengmi.server.service.UserCollectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户收藏控制器
 * 
 * @author Shengmi Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/user/collections")
public class UserCollectionController {
    
    @Autowired
    private UserCollectionService userCollectionService;
    
    /**
     * 收藏菜谱
     * 
     * @param recipeId 菜谱ID
     * @param userId 用户ID (实际项目中应从JWT token获取)
     * @return 收藏结果
     */
    @PostMapping("/{recipeId}")
    public ResponseEntity<Map<String, Object>> collectRecipe(
            @PathVariable Long recipeId,
            @RequestParam Long userId) { // 简化处理，实际应从token获取
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = userCollectionService.collectRecipe(userId, recipeId);
            if (success) {
                response.put("status", "success");
                response.put("message", "收藏成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "error");
                response.put("message", "已经收藏过了或收藏失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "收藏失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 取消收藏菜谱
     * 
     * @param recipeId 菜谱ID
     * @param userId 用户ID
     * @return 取消收藏结果
     */
    @DeleteMapping("/{recipeId}")
    public ResponseEntity<Map<String, Object>> uncollectRecipe(
            @PathVariable Long recipeId,
            @RequestParam Long userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = userCollectionService.uncollectRecipe(userId, recipeId);
            if (success) {
                response.put("status", "success");
                response.put("message", "取消收藏成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "error");
                response.put("message", "没有收藏过或取消收藏失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "取消收藏失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 检查是否已收藏
     * 
     * @param recipeId 菜谱ID
     * @param userId 用户ID
     * @return 收藏状态
     */
    @GetMapping("/{recipeId}/status")
    public ResponseEntity<Map<String, Object>> getCollectionStatus(
            @PathVariable Long recipeId,
            @RequestParam Long userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean isCollected = userCollectionService.isCollected(userId, recipeId);
            response.put("status", "success");
            response.put("data", Map.of("isCollected", isCollected));
            response.put("message", "获取收藏状态成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "获取收藏状态失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 获取用户收藏的菜谱列表
     * 
     * @param userId 用户ID
     * @param page 页码(默认1)
     * @param size 每页大小(默认10)
     * @return 收藏的菜谱列表
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getUserCollections(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Recipe> recipes = userCollectionService.getUserCollections(userId, page, size);
            int totalCount = userCollectionService.getUserCollectionCount(userId);
            
            response.put("status", "success");
            response.put("data", recipes);
            response.put("message", "获取收藏列表成功");
            response.put("page", page);
            response.put("size", size);
            response.put("total", totalCount);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "获取收藏列表失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}