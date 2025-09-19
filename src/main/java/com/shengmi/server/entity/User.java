package com.shengmi.server.entity;

import java.time.LocalDateTime;

/**
 * 用户实体类
 * 
 * @author Shengmi Team
 * @version 1.0.0
 */
public class User {
    
    private Long id;
    private String username;

    private String password;
    private String nickname;
    private String avatar; // 头像url
    private String info; // 个人简介
    private Integer focus; // 关注数
    private Integer follower; // 粉丝数
    private Integer collect; // 收藏菜谱数
    private Integer recipe; // 发布菜谱数

    private String phone;
    private Integer gender; // 性别:0-未知,1-男,2-女
    private Integer status; // 状态:0-禁用,1-启用
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 构造函数
    public User() {}
    
    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.status = 1; // 默认启用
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
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    

    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getNickname() {
        return nickname;
    }
    
    public void setNickname(String nickname) {
        this.nickname = nickname;
    }
    
    public String getAvatar() {
        return avatar;
    }
    
    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }
    
    public String getInfo() {
        return info;
    }
    
    public void setInfo(String info) {
        this.info = info;
    }
    
    public Integer getFocus() {
        return focus;
    }
    
    public void setFocus(Integer focus) {
        this.focus = focus;
    }
    
    public Integer getFollower() {
        return follower;
    }
    
    public void setFollower(Integer follower) {
        this.follower = follower;
    }
    
    public Integer getCollect() {
        return collect;
    }
    
    public void setCollect(Integer collect) {
        this.collect = collect;
    }
    
    public Integer getRecipe() {
        return recipe;
    }
    
    public void setRecipe(Integer recipe) {
        this.recipe = recipe;
    }
    

    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public Integer getGender() {
        return gender;
    }
    
    public void setGender(Integer gender) {
        this.gender = gender;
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
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +

                ", password='" + password + '\'' +
                ", nickname='" + nickname + '\'' +
                ", avatar='" + avatar + '\'' +
                ", info='" + info + '\'' +
                ", focus=" + focus +
                ", follower=" + follower +
                ", collect=" + collect +
                ", recipe=" + recipe +
                ", phone='" + phone + '\'' +
                ", gender=" + gender +
                ", status=" + status +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                '}';
    }
}