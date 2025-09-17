package com.shengmi.server.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 文件上传控制器
 * 
 * @author Shengmi Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/upload")
public class FileUploadController {
    
    // 上传目录
    private static final String UPLOAD_DIR = "uploads/images/";
    
    // 允许的图片格式
    private static final String[] ALLOWED_EXTENSIONS = {".jpg", ".jpeg", ".png", ".gif", ".webp"};
    
    // 最大文件大小 (5MB)
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;
    
    /**
     * 上传图片
     * 
     * @param file 上传的文件
     * @return 上传结果
     */
    @PostMapping("/image")
    public ResponseEntity<Map<String, Object>> uploadImage(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 验证文件
            String validationError = validateFile(file);
            if (validationError != null) {
                response.put("status", "error");
                response.put("message", validationError);
                return ResponseEntity.badRequest().body(response);
            }
            
            // 创建上传目录
            createUploadDirectory();
            
            // 生成文件名
            String fileName = generateFileName(file.getOriginalFilename());
            
            // 保存文件
            Path filePath = Paths.get(UPLOAD_DIR + fileName);
            Files.write(filePath, file.getBytes());
            
            // 返回文件URL
            String fileUrl = "/api/files/images/" + fileName;
            
            response.put("status", "success");
            response.put("data", Map.of(
                "fileName", fileName,
                "fileUrl", fileUrl,
                "fileSize", file.getSize()
            ));
            response.put("message", "图片上传成功");
            
            return ResponseEntity.ok(response);
            
        } catch (IOException e) {
            response.put("status", "error");
            response.put("message", "文件保存失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "上传失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    

    
    /**
     * 验证上传文件
     * 
     * @param file 文件
     * @return 错误信息，null表示验证通过
     */
    private String validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            return "请选择要上传的文件";
        }
        
        if (file.getSize() > MAX_FILE_SIZE) {
            return "文件大小不能超过5MB";
        }
        
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.trim().isEmpty()) {
            return "文件名不能为空";
        }
        
        // 检查文件扩展名
        String extension = getFileExtension(originalFilename).toLowerCase();
        boolean isValidExtension = false;
        for (String allowedExt : ALLOWED_EXTENSIONS) {
            if (allowedExt.equals(extension)) {
                isValidExtension = true;
                break;
            }
        }
        
        if (!isValidExtension) {
            return "只支持jpg、jpeg、png、gif、webp格式的图片";
        }
        
        return null;
    }
    
    /**
     * 创建上传目录
     */
    private void createUploadDirectory() throws IOException {
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
    }
    
    /**
     * 生成文件名
     * 
     * @param originalFilename 原始文件名
     * @return 新文件名
     */
    private String generateFileName(String originalFilename) {
        String extension = getFileExtension(originalFilename);
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return timestamp + "_" + uuid + extension;
    }
    
    /**
     * 获取文件扩展名
     * 
     * @param filename 文件名
     * @return 扩展名
     */
    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex == -1) {
            return "";
        }
        return filename.substring(lastDotIndex);
    }
}