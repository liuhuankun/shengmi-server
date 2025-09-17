package com.shengmi.server.mapper;

import com.shengmi.server.entity.Recipe;
import com.shengmi.server.entity.UserCollection;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户收藏Mapper接口
 * 
 * @author Shengmi Team
 * @version 1.0.0
 */
@Mapper
public interface UserCollectionMapper {
    
    /**
     * 添加收藏
     * 
     * @param userCollection 收藏信息
     * @return 影响行数
     */
    int insert(UserCollection userCollection);
    
    /**
     * 取消收藏
     * 
     * @param userId 用户ID
     * @param recipeId 菜谱ID
     * @return 影响行数
     */
    int delete(@Param("userId") Long userId, @Param("recipeId") Long recipeId);
    
    /**
     * 检查是否已收藏
     * 
     * @param userId 用户ID
     * @param recipeId 菜谱ID
     * @return 收藏记录
     */
    UserCollection selectByUserAndRecipe(@Param("userId") Long userId, @Param("recipeId") Long recipeId);
    
    /**
     * 获取用户收藏的菜谱列表
     * 
     * @param userId 用户ID
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 菜谱列表
     */
    List<Recipe> selectCollectedRecipes(@Param("userId") Long userId, @Param("offset") Integer offset, @Param("limit") Integer limit);
    
    /**
     * 获取用户收藏数量
     * 
     * @param userId 用户ID
     * @return 收藏数量
     */
    int countByUserId(@Param("userId") Long userId);
}