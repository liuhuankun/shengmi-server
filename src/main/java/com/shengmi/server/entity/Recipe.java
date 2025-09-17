package com.shengmi.server.entity;

import java.time.LocalDateTime;

/**
 * 菜谱实体类
 * 
 * @author Shengmi Team
 * @version 1.0.0
 */
public class Recipe {
    
    private Long id;
    private String title;
    private String description;
    private String coverImage;
    private String ingredients; // JSON格式存储
    private String steps; // JSON格式存储
    private Integer difficulty; // 难度:1-简单,2-中等,3-困难
    private Integer cookTime; // 制作时间(分钟)
    private Integer servings; // 份数
    private Long categoryId;
    private Long userId;
    private Integer likeCount;
    private Integer collectCount;
    private Integer viewCount;
    private Integer status; // 状态:0-草稿,1-发布,2-下架
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 构造函数
    public Recipe() {}
    
    public Recipe(String title, String description, Long categoryId, Long userId) {
        this.title = title;
        this.description = description;
        this.categoryId = categoryId;
        this.userId = userId;
        this.coverImage = "";
        this.ingredients = "[]";
        this.steps = "[]";
        this.difficulty = 1;
        this.cookTime = 0;
        this.servings = 1;
        this.likeCount = 0;
        this.collectCount = 0;
        this.viewCount = 0;
        this.status = 1;
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }
    
    // Getter和Setter方法
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getCoverImage() {
        return coverImage;
    }
    
    public void setCoverImage(String coverImage) {
        this.coverImage = coverImage;
    }
    
    public String getIngredients() {
        return ingredients;
    }
    
    public void setIngredients(String ingredients) {
        this.ingredients = ingredients;
    }
    
    public String getSteps() {
        return steps;
    }
    
    public void setSteps(String steps) {
        this.steps = steps;
    }
    
    public Integer getDifficulty() {
        return difficulty;
    }
    
    public void setDifficulty(Integer difficulty) {
        this.difficulty = difficulty;
    }
    
    public Integer getCookTime() {
        return cookTime;
    }
    
    public void setCookTime(Integer cookTime) {
        this.cookTime = cookTime;
    }
    
    public Integer getServings() {
        return servings;
    }
    
    public void setServings(Integer servings) {
        this.servings = servings;
    }
    
    public Long getCategoryId() {
        return categoryId;
    }
    
    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public Integer getLikeCount() {
        return likeCount;
    }
    
    public void setLikeCount(Integer likeCount) {
        this.likeCount = likeCount;
    }
    
    public Integer getCollectCount() {
        return collectCount;
    }
    
    public void setCollectCount(Integer collectCount) {
        this.collectCount = collectCount;
    }
    
    public Integer getViewCount() {
        return viewCount;
    }
    
    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }
    
    public Integer getStatus() {
        return status;
    }
    
    public void setStatus(Integer status) {
        this.status = status;
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    public LocalDateTime getUpdateTime() {
        return updateTime;
    }
    
    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
    
    @Override
    public String toString() {
        return "Recipe{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", coverImage='" + coverImage + '\'' +
                ", difficulty=" + difficulty +
                ", cookTime=" + cookTime +
                ", servings=" + servings +
                ", categoryId=" + categoryId +
                ", userId=" + userId +
                ", likeCount=" + likeCount +
                ", collectCount=" + collectCount +
                ", viewCount=" + viewCount +
                ", status=" + status +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                '}';
    }
}