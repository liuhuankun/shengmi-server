package com.shengmi.server.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

/**
 * 千问视觉API服务
 * 
 * @author Shengmi Team
 * @version 1.0.0
 */
@Service
public class QwenVisionService {
    
    @Value("sk-0ee4424e9ba04d49b8b0ed469c72a8ee")
    private String apiKey;
    
    @Value("${qwen.api.url:https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions}")
    private String apiUrl;
    
    private final RestTemplate restTemplate;
    
    public QwenVisionService() {
        this.restTemplate = new RestTemplate();
    }
    
    /**
     * 识别食材
     * 
     * @param file 图片文件
     * @return 识别结果
     */
    public Map<String, Object> recognizeIngredients(MultipartFile file) {
        String prompt = "请识别图片中的食材，只返回食材名称，用逗号分隔，例如：番茄,鸡蛋,洋葱";
        return callQwenVisionAPI(file, prompt, "ingredient");
    }
    
    /**
     * 识别成品菜
     * 
     * @param file 图片文件
     * @return 识别结果
     */
    public Map<String, Object> recognizeDish(MultipartFile file) {
        String prompt = "请识别图片中的菜品名称，只返回一个最可能的菜名，例如：番茄炒蛋";
        return callQwenVisionAPI(file, prompt, "dish");
    }
    
    /**
     * 调用千问视觉API
     * 
     * @param file 图片文件
     * @param prompt 提示词
     * @param type 识别类型：ingredient 或 dish
     * @return API响应结果
     */
    private Map<String, Object> callQwenVisionAPI(MultipartFile file, String prompt, String type) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 1. 将图片转换为Base64
            String base64Image = convertToBase64(file);
            
            // 2. 构建请求体
            Map<String, Object> requestBody = buildRequestBody(base64Image, prompt);
            
            // 3. 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);
            
            // 4. 发送请求
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<Map> apiResponse = restTemplate.exchange(
                apiUrl, 
                HttpMethod.POST, 
                entity, 
                Map.class
            );
            
            // 5. 处理响应
            if (apiResponse.getStatusCode() == HttpStatus.OK) {
                Map<String, Object> responseBody = apiResponse.getBody();
                return parseQwenResponse(responseBody, type);
            } else {
                response.put("status", "error");
                response.put("message", "API调用失败，状态码: " + apiResponse.getStatusCode());
            }
            
        } catch (IOException e) {
            response.put("status", "error");
            response.put("message", "图片处理失败: " + e.getMessage());
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "API调用异常: " + e.getMessage());
        }
        
        return response;
    }
    
    /**
     * 将图片文件转换为Base64编码
     * 
     * @param file 图片文件
     * @return Base64编码字符串
     * @throws IOException IO异常
     */
    private String convertToBase64(MultipartFile file) throws IOException {
        byte[] fileBytes = file.getBytes();
        return Base64.getEncoder().encodeToString(fileBytes);
    }
    
    /**
     * 构建千问API请求体
     * 
     * @param base64Image Base64编码的图片
     * @param prompt 提示词
     * @return 请求体
     */
    private Map<String, Object> buildRequestBody(String base64Image, String prompt) {
        Map<String, Object> requestBody = new HashMap<>();
        
        // 设置模型
        requestBody.put("model", "qwen-vl-plus");
        
        // 构建消息内容
        List<Map<String, Object>> messages = new ArrayList<>();
        Map<String, Object> message = new HashMap<>();
        message.put("role", "user");
        
        // 构建content数组
        List<Map<String, Object>> content = new ArrayList<>();
        
        // 添加图片
        Map<String, Object> imageContent = new HashMap<>();
        imageContent.put("type", "image_url");
        Map<String, Object> imageUrl = new HashMap<>();
        imageUrl.put("url", "data:image/jpeg;base64," + base64Image);
        imageContent.put("image_url", imageUrl);
        content.add(imageContent);
        
        // 添加文本提示
        Map<String, Object> textContent = new HashMap<>();
        textContent.put("type", "text");
        textContent.put("text", prompt);
        content.add(textContent);
        
        message.put("content", content);
        messages.add(message);
        
        requestBody.put("messages", messages);
        
        return requestBody;
    }
    
    /**
     * 解析千问API响应
     * 
     * @param responseBody API响应体
     * @param type 识别类型
     * @return 解析后的结果
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> parseQwenResponse(Map<String, Object> responseBody, String type) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 根据实际响应格式提取内容
            List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
            if (choices != null && !choices.isEmpty()) {
                Map<String, Object> choice = choices.get(0);
                Map<String, Object> message = (Map<String, Object>) choice.get("message");
                String content = (String) message.get("content");
                
                // 记录API使用情况
                Map<String, Object> usage = (Map<String, Object>) responseBody.get("usage");
                Integer totalTokens = usage != null ? (Integer) usage.get("total_tokens") : 0;
                
                if ("ingredient".equals(type)) {
                    // 解析食材识别结果
                    result = parseIngredientResult(content);
                } else if ("dish".equals(type)) {
                    // 解析菜品识别结果
                    result = parseDishResult(content);
                }
                
                // 添加API调用信息
                @SuppressWarnings("unchecked")
                Map<String, Object> data = (Map<String, Object>) result.get("data");
                if (data != null) {
                    // 创建新的可变Map来避免UnsupportedOperationException
                    Map<String, Object> mutableData = new HashMap<>(data);
                    mutableData.put("totalTokens", totalTokens);
                    mutableData.put("model", responseBody.get("model"));
                    result.put("data", mutableData);
                }
                
                result.put("status", "success");
                result.put("message", "识别成功");
            } else {
                result.put("status", "error");
                result.put("message", "API返回数据格式异常");
            }
            
        } catch (Exception e) {
            result.put("status", "error");
            result.put("message", "响应解析失败: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 解析食材识别结果
     * 
     * @param content API返回的文本内容
     * @return 解析后的食材列表
     */
    private Map<String, Object> parseIngredientResult(String content) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> ingredients = new ArrayList<>();
        
        // 按逗号分割食材名称
        String[] ingredientNames = content.trim().split("[,，]");
        
        for (String name : ingredientNames) {
            name = name.trim();
            if (!name.isEmpty()) {
                Map<String, Object> ingredient = new HashMap<>();
                ingredient.put("name", name);
                ingredients.add(ingredient);
            }
        }
        
        result.put("data", Map.of(
            "ingredients", ingredients,
            "processingTime", "API调用"
        ));
        
        return result;
    }
    
    /**
     * 解析菜品识别结果
     * 
     * @param content API返回的文本内容
     * @return 解析后的菜品信息
     */
    private Map<String, Object> parseDishResult(String content) {
        Map<String, Object> result = new HashMap<>();
        
        String dishName = content.trim();
        
        result.put("data", Map.of(
            "dishName", dishName,
            "processingTime", "API调用",
            "category", getCategoryByDishName(dishName)
        ));
        
        return result;
    }
    
    /**
     * 根据菜名获取分类
     * 
     * @param dishName 菜名
     * @return 分类
     */
    private String getCategoryByDishName(String dishName) {
        if (dishName.contains("炒")) {
            return "炒菜";
        } else if (dishName.contains("红烧")) {
            return "红烧菜";
        } else if (dishName.contains("宫保") || dishName.contains("麻婆")) {
            return "川菜";
        } else if (dishName.contains("汤") || dishName.contains("羹")) {
            return "汤品";
        }
        return "家常菜";
    }
}