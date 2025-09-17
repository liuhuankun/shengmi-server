package com.shengmi.server.service;

import com.shengmi.server.entity.Recipe;
import com.shengmi.server.entity.UserCollection;
import com.shengmi.server.mapper.RecipeMapper;
import com.shengmi.server.mapper.UserCollectionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户收藏服务类
 * 
 * @author Shengmi Team
 * @version 1.0.0
 */
@Service
public class UserCollectionService {
    
    @Autowired
    private UserCollectionMapper userCollectionMapper;
    
    @Autowired
    private RecipeMapper recipeMapper;
    
    /**
     * 收藏菜谱
     * 
     * @param userId 用户ID
     * @param recipeId 菜谱ID
     * @return 是否成功
     */
    @Transactional
    public boolean collectRecipe(Long userId, Long recipeId) {
        // 检查是否已收藏
        UserCollection existing = userCollectionMapper.selectByUserAndRecipe(userId, recipeId);
        if (existing != null) {
            return false; // 已经收藏过了
        }
        
        // 添加收藏记录
        UserCollection collection = new UserCollection(userId, recipeId);
        int result = userCollectionMapper.insert(collection);
        
        // 增加菜谱收藏数
        if (result > 0) {
            recipeMapper.increaseCollectCount(recipeId);
            return true;
        }
        
        return false;
    }
    
    /**
     * 取消收藏菜谱
     * 
     * @param userId 用户ID
     * @param recipeId 菜谱ID
     * @return 是否成功
     */
    @Transactional
    public boolean uncollectRecipe(Long userId, Long recipeId) {
        // 检查是否已收藏
        UserCollection existing = userCollectionMapper.selectByUserAndRecipe(userId, recipeId);
        if (existing == null) {
            return false; // 没有收藏过
        }
        
        // 删除收藏记录
        int result = userCollectionMapper.delete(userId, recipeId);
        
        // 减少菜谱收藏数
        if (result > 0) {
            recipeMapper.decreaseCollectCount(recipeId);
            return true;
        }
        
        return false;
    }
    
    /**
     * 检查是否已收藏
     * 
     * @param userId 用户ID
     * @param recipeId 菜谱ID
     * @return 是否已收藏
     */
    public boolean isCollected(Long userId, Long recipeId) {
        UserCollection collection = userCollectionMapper.selectByUserAndRecipe(userId, recipeId);
        return collection != null;
    }
    
    /**
     * 获取用户收藏的菜谱列表
     * 
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页大小
     * @return 菜谱列表
     */
    public List<Recipe> getUserCollections(Long userId, Integer page, Integer size) {
        int offset = (page - 1) * size;
        return userCollectionMapper.selectCollectedRecipes(userId, offset, size);
    }
    
    /**
     * 获取用户收藏数量
     * 
     * @param userId 用户ID
     * @return 收藏数量
     */
    public int getUserCollectionCount(Long userId) {
        return userCollectionMapper.countByUserId(userId);
    }
}