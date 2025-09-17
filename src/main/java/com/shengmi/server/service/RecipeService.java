package com.shengmi.server.service;

import com.shengmi.server.entity.Recipe;
import com.shengmi.server.mapper.RecipeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 菜谱服务类
 * 
 * @author Shengmi Team
 * @version 1.0.0
 */
@Service
public class RecipeService {
    
    @Autowired
    private RecipeMapper recipeMapper;
    
    /**
     * 根据ID查询菜谱
     * 
     * @param id 菜谱ID
     * @return 菜谱信息
     */
    public Recipe getRecipeById(Long id) {
        Recipe recipe = recipeMapper.selectById(id);
        if (recipe != null) {
            // 增加浏览数
            recipeMapper.increaseViewCount(id);
        }
        return recipe;
    }
    
    /**
     * 获取菜谱列表(分页)
     * 
     * @param page 页码(从1开始)
     * @param size 每页大小
     * @return 菜谱列表
     */
    public List<Recipe> getRecipeList(Integer page, Integer size) {
        int offset = (page - 1) * size;
        return recipeMapper.selectAll(offset, size);
    }
    
    /**
     * 根据分类获取菜谱列表
     * 
     * @param categoryId 分类ID
     * @param page 页码
     * @param size 每页大小
     * @return 菜谱列表
     */
    public List<Recipe> getRecipesByCategory(Long categoryId, Integer page, Integer size) {
        int offset = (page - 1) * size;
        return recipeMapper.selectByCategory(categoryId, offset, size);
    }
    
    /**
     * 根据用户ID获取菜谱列表
     * 
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页大小
     * @return 菜谱列表
     */
    public List<Recipe> getRecipesByUserId(Long userId, Integer page, Integer size) {
        int offset = (page - 1) * size;
        return recipeMapper.selectByUserId(userId, offset, size);
    }
    
    /**
     * 搜索菜谱
     * 
     * @param keyword 关键词
     * @param page 页码
     * @param size 每页大小
     * @return 菜谱列表
     */
    public List<Recipe> searchRecipes(String keyword, Integer page, Integer size) {
        int offset = (page - 1) * size;
        return recipeMapper.searchRecipes(keyword, offset, size);
    }
    
    /**
     * 获取热门菜谱
     * 
     * @param limit 限制数量
     * @return 菜谱列表
     */
    public List<Recipe> getPopularRecipes(Integer limit) {
        return recipeMapper.selectPopular(limit);
    }
    
    /**
     * 创建菜谱
     * 
     * @param recipe 菜谱信息
     * @return 创建的菜谱
     */
    public Recipe createRecipe(Recipe recipe) {
        recipe.setCreateTime(LocalDateTime.now());
        recipe.setUpdateTime(LocalDateTime.now());
        recipe.setLikeCount(0);
        recipe.setCollectCount(0);
        recipe.setViewCount(0);
        recipe.setStatus(1); // 默认发布状态
        
        recipeMapper.insert(recipe);
        return recipe;
    }
    
    /**
     * 更新菜谱信息
     * 
     * @param recipe 菜谱信息
     * @return 更新后的菜谱
     */
    public Recipe updateRecipe(Recipe recipe) {
        recipe.setUpdateTime(LocalDateTime.now());
        recipeMapper.update(recipe);
        return recipeMapper.selectById(recipe.getId());
    }
    
    /**
     * 删除菜谱
     * 
     * @param id 菜谱ID
     * @return 是否删除成功
     */
    public boolean deleteRecipe(Long id) {
        return recipeMapper.deleteById(id) > 0;
    }
    
    /**
     * 点赞菜谱
     * 
     * @param id 菜谱ID
     * @return 是否成功
     */
    public boolean likeRecipe(Long id) {
        return recipeMapper.increaseLikeCount(id) > 0;
    }
    
    /**
     * 取消点赞菜谱
     * 
     * @param id 菜谱ID
     * @return 是否成功
     */
    public boolean unlikeRecipe(Long id) {
        return recipeMapper.decreaseLikeCount(id) > 0;
    }
    
    /**
     * 收藏菜谱
     * 
     * @param id 菜谱ID
     * @return 是否成功
     */
    public boolean collectRecipe(Long id) {
        return recipeMapper.increaseCollectCount(id) > 0;
    }
    
    /**
     * 取消收藏菜谱
     * 
     * @param id 菜谱ID
     * @return 是否成功
     */
    public boolean uncollectRecipe(Long id) {
        return recipeMapper.decreaseCollectCount(id) > 0;
    }
}