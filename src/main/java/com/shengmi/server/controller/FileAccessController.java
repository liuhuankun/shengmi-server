package com.shengmi.server.controller;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 文件访问控制器
 * 
 * @author Shengmi Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/files")
public class FileAccessController {
    
    // 上传目录（与FileUploadController保持一致）
    private static final String UPLOAD_DIR = "uploads/images/";
    
    /**
     * 获取图片文件
     * 
     * @param fileName 文件名
     * @return 图片文件
     */
    @GetMapping("/images/{fileName}")
    public ResponseEntity<Resource> getImage(@PathVariable String fileName) {
        try {
            // 构建文件路径
            Path filePath = Paths.get(UPLOAD_DIR + fileName);
            
            // 检查文件是否存在
            if (!Files.exists(filePath)) {
                return ResponseEntity.notFound().build();
            }
            
            // 创建资源对象
            Resource resource = new UrlResource(filePath.toUri());
            
            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }
            
            // 获取文件的MIME类型
            String contentType = Files.probeContentType(filePath);
            if (contentType == null) {
                contentType = "application/octet-stream";
            }
            
            // 返回文件
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                    .body(resource);
                    
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 下载图片文件
     * 
     * @param fileName 文件名
     * @return 图片文件（作为附件下载）
     */
    @GetMapping("/images/{fileName}/download")
    public ResponseEntity<Resource> downloadImage(@PathVariable String fileName) {
        try {
            // 构建文件路径
            Path filePath = Paths.get(UPLOAD_DIR + fileName);
            
            // 检查文件是否存在
            if (!Files.exists(filePath)) {
                return ResponseEntity.notFound().build();
            }
            
            // 创建资源对象
            Resource resource = new UrlResource(filePath.toUri());
            
            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }
            
            // 获取原始文件名（去掉时间戳前缀）
            String originalFileName = getOriginalFileName(fileName);
            
            // 返回文件作为下载
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + originalFileName + "\"")
                    .body(resource);
                    
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 从生成的文件名中提取原始文件名
     * 
     * @param generatedFileName 生成的文件名（格式：20250915_202322_be105afd.webp）
     * @return 原始文件名
     */
    private String getOriginalFileName(String generatedFileName) {
        // 简单处理：如果文件名包含时间戳格式，则提取扩展名部分
        if (generatedFileName.matches("\\d{8}_\\d{6}_[a-f0-9]{8}\\..+")) {
            int lastDotIndex = generatedFileName.lastIndexOf('.');
            if (lastDotIndex != -1) {
                String extension = generatedFileName.substring(lastDotIndex);
                return "image" + extension;
            }
        }
        return generatedFileName;
    }
}
