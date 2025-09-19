package com.shengmi.server.service;

import com.shengmi.server.entity.User;
import com.shengmi.server.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户服务类
 * 
 * @author Shengmi Team
 * @version 1.0.0
 */
@Service
public class UserService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    
    @Autowired
    private UserMapper userMapper;
    
    /**
     * 根据ID查询用户
     * 
     * @param id 用户ID
     * @return 用户信息
     */
    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }
    
    /**
     * 根据用户名查询用户
     * 
     * @param username 用户名
     * @return 用户信息
     */
    public User getUserByUsername(String username) {
        return userMapper.selectByUsername(username);
    }
    
    /**
     * 查询所有用户
     * 
     * @return 用户列表
     */
    public List<User> getAllUsers() {
        return userMapper.selectAll();
    }
    
    /**
     * 创建用户
     * 
     * @param user 用户信息
     * @return 创建的用户
     */
    public User createUser(User user) {
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.insert(user);
        return user;
    }
    
    /**
     * 更新用户信息
     * 
     * @param user 用户信息
     * @return 更新后的用户
     */
    public User updateUser(User user) {
        user.setUpdateTime(LocalDateTime.now());
        userMapper.update(user);
        return userMapper.selectById(user.getId());
    }
    
    /**
     * 删除用户
     * 
     * @param id 用户ID
     * @return 是否删除成功
     */
    public boolean deleteUser(Long id) {
        return userMapper.deleteById(id) > 0;
    }
    
    /**
     * 用户登录验证
     * 
     * @param username 用户名
     * @param password 密码
     * @return 用户信息（登录成功）或null（登录失败）
     */
    public User login(String username, String password) {
        try {
            logger.debug("开始用户登录验证，用户名: {}", username);
            
            // 根据用户名查询用户
            User user = userMapper.selectByUsername(username);
            
            if (user != null) {
                logger.debug("找到用户记录，用户ID: {}, 状态: {}", user.getId(), user.getStatus());
                
                // 验证密码（注意：数据库中密码是MD5加密的）
                java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
                byte[] digest = md.digest(password.getBytes());
                StringBuilder sb = new StringBuilder();
                for (byte b : digest) {
                    sb.append(String.format("%02x", b));
                }
                String md5Password = sb.toString();
                
                // 比较密码
                if (user.getPassword().equals(md5Password)) {
                    // 检查用户状态
                    if (user.getStatus() == 1) {
                        logger.info("用户登录验证成功，用户ID: {}, 用户名: {}", user.getId(), user.getUsername());
                        return user;
                    } else {
                        logger.warn("用户账户已禁用，用户名: {}, 状态: {}", username, user.getStatus());
                    }
                } else {
                    logger.warn("密码验证失败，用户名: {}", username);
                }
            } else {
                logger.warn("用户不存在，用户名: {}", username);
            }
        } catch (Exception e) {
            logger.error("用户登录验证异常，用户名: {}, 错误: {}", username, e.getMessage(), e);
            return null;
        }
        
        return null;
    }
    
    /**
     * 用户注册
     * 
     * @param user 用户信息
     * @return 注册的用户信息
     */
    public User register(User user) {
        try {
            logger.info("开始注册用户，用户名: {}", user.getUsername());
            
            // 检查用户名是否已存在
            User existingUser = userMapper.selectByUsername(user.getUsername());
            if (existingUser != null) {
                logger.warn("注册失败：用户名已存在，用户名: {}", user.getUsername());
                throw new RuntimeException("用户名已存在");
            }
            
            // 密码MD5加密
            String originalPassword = user.getPassword();
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(user.getPassword().getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            String encryptedPassword = sb.toString();
            user.setPassword(encryptedPassword);
            

            
            // 设置默认值

            user.setNickname(""); // 设置昵称默认值
            user.setAvatar(""); // 设置头像默认值
            user.setInfo(""); // 设置个人简介默认值
            user.setFocus(0); // 设置关注数默认值
            user.setFollower(0); // 设置粉丝数默认值
            user.setCollect(0); // 设置收藏数默认值
            user.setRecipe(0); // 设置菜谱数默认值
            user.setPhone(""); // 设置手机号默认值
            user.setGender(0); // 设置性别默认值（0-未知）
            user.setStatus(1); // 默认激活状态
            user.setCreateTime(LocalDateTime.now());
            user.setUpdateTime(LocalDateTime.now());
            
            // 插入数据库
            userMapper.insert(user);
            
            logger.info("用户注册成功，用户ID: {}, 用户名: {}", user.getId(), user.getUsername());
            return user;
            
        } catch (Exception e) {
            logger.error("用户注册失败，用户名: {}, 错误: {}", user.getUsername(), e.getMessage(), e);
            throw new RuntimeException("注册失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新用户个人信息
     * 
     * @param userId 用户ID
     * @param nickname 昵称
     * @param info 个人简介
     * @param avatar 头像文件
     * @return 是否更新成功
     */
    public boolean updateUserInfo(Long userId, String nickname, String info, MultipartFile avatar) {
        try {
            logger.info("开始更新用户个人信息，用户ID: {}, 昵称: {}, 头像文件: {}", userId, nickname, avatar != null ? avatar.getOriginalFilename() : "无");
            
            // 检查用户是否存在
            User existingUser = userMapper.selectById(userId);
            if (existingUser == null) {
                logger.warn("更新失败：用户不存在，用户ID: {}", userId);
                return false;
            }
            
            // 更新用户信息
            existingUser.setNickname(nickname);
            existingUser.setInfo(info);
            
            // TODO: 处理头像文件上传到对象存储系统，获取URL后设置
            // if (avatar != null && !avatar.isEmpty()) {
            //     String avatarUrl = uploadToObjectStorage(avatar);
            //     existingUser.setAvatar(avatarUrl);
            // }
            
            existingUser.setUpdateTime(LocalDateTime.now());
            
            // 执行更新
            int updateResult = userMapper.update(existingUser);
            
            if (updateResult > 0) {
                logger.info("用户个人信息更新成功，用户ID: {}", userId);
                return true;
            } else {
                logger.warn("用户个人信息更新失败，用户ID: {}", userId);
                return false;
            }
            
        } catch (Exception e) {
            logger.error("用户个人信息更新异常，用户ID: {}, 错误: {}", userId, e.getMessage(), e);
            return false;
        }
    }
}