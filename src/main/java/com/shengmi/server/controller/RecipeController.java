package com.shengmi.server.controller;

import com.shengmi.server.entity.Recipe;
import com.shengmi.server.service.RecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 菜谱控制器
 * 
 * @author Shengmi Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/recipes")
public class RecipeController {
    
    @Autowired
    private RecipeService recipeService;
    
    /**
     * 获取菜谱列表(首页推荐)
     * 
     * @param page 页码(默认1)
     * @param size 每页大小(默认10)
     * @return 菜谱列表
     */
    @GetMapping("/feed")
    public ResponseEntity<Map<String, Object>> getRecipeFeed(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Recipe> recipes = recipeService.getRecipeList(page, size);
            response.put("status", "success");
            response.put("data", recipes);
            response.put("message", "获取菜谱列表成功");
            response.put("page", page);
            response.put("size", size);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "获取菜谱列表失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 获取热门菜谱
     * 
     * @param limit 限制数量(默认20)
     * @return 热门菜谱列表
     */
    @GetMapping("/popular")
    public ResponseEntity<Map<String, Object>> getPopularRecipes(
            @RequestParam(defaultValue = "20") Integer limit) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Recipe> recipes = recipeService.getPopularRecipes(limit);
            response.put("status", "success");
            response.put("data", recipes);
            response.put("message", "获取热门菜谱成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "获取热门菜谱失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 搜索菜谱
     * 
     * @param keyword 搜索关键词
     * @param page 页码(默认1)
     * @param size 每页大小(默认10)
     * @return 搜索结果
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchRecipes(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Recipe> recipes = recipeService.searchRecipes(keyword, page, size);
            response.put("status", "success");
            response.put("data", recipes);
            response.put("message", "搜索菜谱成功");
            response.put("keyword", keyword);
            response.put("page", page);
            response.put("size", size);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "搜索菜谱失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 根据分类获取菜谱
     * 
     * @param categoryId 分类ID
     * @param page 页码(默认1)
     * @param size 每页大小(默认10)
     * @return 菜谱列表
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Map<String, Object>> getRecipesByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Recipe> recipes = recipeService.getRecipesByCategory(categoryId, page, size);
            response.put("status", "success");
            response.put("data", recipes);
            response.put("message", "获取分类菜谱成功");
            response.put("categoryId", categoryId);
            response.put("page", page);
            response.put("size", size);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "获取分类菜谱失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 根据ID获取菜谱详情
     * 
     * @param id 菜谱ID
     * @return 菜谱详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getRecipeById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Recipe recipe = recipeService.getRecipeById(id);
            if (recipe != null) {
                response.put("status", "success");
                response.put("data", recipe);
                response.put("message", "获取菜谱详情成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "error");
                response.put("message", "菜谱不存在");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "获取菜谱详情失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 创建菜谱
     * 
     * @param recipe 菜谱信息
     * @return 创建结果
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createRecipe(@RequestBody Recipe recipe) {
        Map<String, Object> response = new HashMap<>();
        try {
            Recipe createdRecipe = recipeService.createRecipe(recipe);
            response.put("status", "success");
            response.put("data", createdRecipe);
            response.put("message", "创建菜谱成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "创建菜谱失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 更新菜谱信息
     * 
     * @param id 菜谱ID
     * @param recipe 菜谱信息
     * @return 更新结果
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateRecipe(
            @PathVariable Long id, @RequestBody Recipe recipe) {
        Map<String, Object> response = new HashMap<>();
        try {
            recipe.setId(id);
            Recipe updatedRecipe = recipeService.updateRecipe(recipe);
            response.put("status", "success");
            response.put("data", updatedRecipe);
            response.put("message", "更新菜谱成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "更新菜谱失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 删除菜谱
     * 
     * @param id 菜谱ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteRecipe(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean deleted = recipeService.deleteRecipe(id);
            if (deleted) {
                response.put("status", "success");
                response.put("message", "删除菜谱成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "error");
                response.put("message", "菜谱不存在或删除失败");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "删除菜谱失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 点赞菜谱
     * 
     * @param id 菜谱ID
     * @return 点赞结果
     */
    @PostMapping("/{id}/like")
    public ResponseEntity<Map<String, Object>> likeRecipe(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = recipeService.likeRecipe(id);
            if (success) {
                response.put("status", "success");
                response.put("message", "点赞成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "error");
                response.put("message", "点赞失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "点赞失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 取消点赞菜谱
     * 
     * @param id 菜谱ID
     * @return 取消点赞结果
     */
    @DeleteMapping("/{id}/like")
    public ResponseEntity<Map<String, Object>> unlikeRecipe(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = recipeService.unlikeRecipe(id);
            if (success) {
                response.put("status", "success");
                response.put("message", "取消点赞成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "error");
                response.put("message", "取消点赞失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "取消点赞失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 收藏菜谱
     * 
     * @param id 菜谱ID
     * @return 收藏结果
     */
    @PostMapping("/{id}/collect")
    public ResponseEntity<Map<String, Object>> collectRecipe(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = recipeService.collectRecipe(id);
            if (success) {
                response.put("status", "success");
                response.put("message", "收藏成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "error");
                response.put("message", "收藏失败");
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
     * @param id 菜谱ID
     * @return 取消收藏结果
     */
    @DeleteMapping("/{id}/collect")
    public ResponseEntity<Map<String, Object>> uncollectRecipe(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = recipeService.uncollectRecipe(id);
            if (success) {
                response.put("status", "success");
                response.put("message", "取消收藏成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "error");
                response.put("message", "取消收藏失败");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "取消收藏失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}