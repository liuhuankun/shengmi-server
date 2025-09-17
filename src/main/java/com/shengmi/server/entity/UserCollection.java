package com.shengmi.server.entity;

import java.time.LocalDateTime;

/**
 * 用户收藏实体类
 * 
 * @author Shengmi Team
 * @version 1.0.0
 */
public class UserCollection {
    
    private Long id;
    private Long userId;
    private Long recipeId;
    private LocalDateTime createTime;
    
    // 构造函数
    public UserCollection() {}
    
    public UserCollection(Long userId, Long recipeId) {
        this.userId = userId;
        this.recipeId = recipeId;
        this.createTime = LocalDateTime.now();
    }
    
    // Getter和Setter方法
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public Long getRecipeId() {
        return recipeId;
    }
    
    public void setRecipeId(Long recipeId) {
        this.recipeId = recipeId;
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    @Override
    public String toString() {
        return "UserCollection{" +
                "id=" + id +
                ", userId=" + userId +
                ", recipeId=" + recipeId +
                ", createTime=" + createTime +
                '}';
    }
}