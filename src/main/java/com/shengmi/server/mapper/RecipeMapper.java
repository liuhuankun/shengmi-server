package com.shengmi.server.mapper;

import com.shengmi.server.entity.Recipe;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜谱Mapper接口
 * 
 * @author Shengmi Team
 * @version 1.0.0
 */
@Mapper
public interface RecipeMapper {
    
    /**
     * 根据ID查询菜谱
     * 
     * @param id 菜谱ID
     * @return 菜谱信息
     */
    Recipe selectById(@Param("id") Long id);
    
    /**
     * 查询所有菜谱(分页)
     * 
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 菜谱列表
     */
    List<Recipe> selectAll(@Param("offset") Integer offset, @Param("limit") Integer limit);
    
    /**
     * 根据分类查询菜谱
     * 
     * @param categoryId 分类ID
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 菜谱列表
     */
    List<Recipe> selectByCategory(@Param("categoryId") Long categoryId, @Param("offset") Integer offset, @Param("limit") Integer limit);
    
    /**
     * 根据用户ID查询菜谱
     * 
     * @param userId 用户ID
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 菜谱列表
     */
    List<Recipe> selectByUserId(@Param("userId") Long userId, @Param("offset") Integer offset, @Param("limit") Integer limit);
    
    /**
     * 搜索菜谱
     * 
     * @param keyword 关键词
     * @param offset 偏移量
     * @param limit 限制数量
     * @return 菜谱列表
     */
    List<Recipe> searchRecipes(@Param("keyword") String keyword, @Param("offset") Integer offset, @Param("limit") Integer limit);
    
    /**
     * 获取热门菜谱(按点赞数排序)
     * 
     * @param limit 限制数量
     * @return 菜谱列表
     */
    List<Recipe> selectPopular(@Param("limit") Integer limit);
    
    /**
     * 插入菜谱
     * 
     * @param recipe 菜谱信息
     * @return 影响行数
     */
    int insert(Recipe recipe);
    
    /**
     * 更新菜谱信息
     * 
     * @param recipe 菜谱信息
     * @return 影响行数
     */
    int update(Recipe recipe);
    
    /**
     * 根据ID删除菜谱
     * 
     * @param id 菜谱ID
     * @return 影响行数
     */
    int deleteById(@Param("id") Long id);
    
    /**
     * 增加点赞数
     * 
     * @param id 菜谱ID
     * @return 影响行数
     */
    int increaseLikeCount(@Param("id") Long id);
    
    /**
     * 减少点赞数
     * 
     * @param id 菜谱ID
     * @return 影响行数
     */
    int decreaseLikeCount(@Param("id") Long id);
    
    /**
     * 增加收藏数
     * 
     * @param id 菜谱ID
     * @return 影响行数
     */
    int increaseCollectCount(@Param("id") Long id);
    
    /**
     * 减少收藏数
     * 
     * @param id 菜谱ID
     * @return 影响行数
     */
    int decreaseCollectCount(@Param("id") Long id);
    
    /**
     * 增加浏览数
     * 
     * @param id 菜谱ID
     * @return 影响行数
     */
    int increaseViewCount(@Param("id") Long id);
}