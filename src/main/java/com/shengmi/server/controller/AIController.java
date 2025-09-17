package com.shengmi.server.controller;

import com.shengmi.server.entity.Recipe;
import com.shengmi.server.service.RecipeService;
import com.shengmi.server.service.QwenVisionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

/**
 * AI功能控制器
 * 
 * @author Shengmi Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/ai")
public class AIController {
    
    @Autowired
    private RecipeService recipeService;
    
    @Autowired
    private QwenVisionService qwenVisionService;
    
    // 模拟的食材识别数据
    private static final Map<String, List<String>> MOCK_INGREDIENTS = new HashMap<>();
    
    static {
        MOCK_INGREDIENTS.put("tomato", Arrays.asList("番茄", "西红柿"));
        MOCK_INGREDIENTS.put("egg", Arrays.asList("鸡蛋", "蛋类"));
        MOCK_INGREDIENTS.put("chicken", Arrays.asList("鸡肉", "鸡胸肉", "鸡腿肉"));
        MOCK_INGREDIENTS.put("pork", Arrays.asList("猪肉", "五花肉", "瘦肉"));
        MOCK_INGREDIENTS.put("beef", Arrays.asList("牛肉", "牛排"));
        MOCK_INGREDIENTS.put("fish", Arrays.asList("鱼肉", "鱼类"));
        MOCK_INGREDIENTS.put("potato", Arrays.asList("土豆", "马铃薯"));
        MOCK_INGREDIENTS.put("carrot", Arrays.asList("胡萝卜", "红萝卜"));
        MOCK_INGREDIENTS.put("onion", Arrays.asList("洋葱", "圆葱"));
        MOCK_INGREDIENTS.put("garlic", Arrays.asList("大蒜", "蒜"));
        MOCK_INGREDIENTS.put("ginger", Arrays.asList("生姜", "姜"));
        MOCK_INGREDIENTS.put("cabbage", Arrays.asList("白菜", "大白菜"));
        MOCK_INGREDIENTS.put("broccoli", Arrays.asList("西兰花", "花椰菜"));
        MOCK_INGREDIENTS.put("mushroom", Arrays.asList("蘑菇", "香菇"));
        MOCK_INGREDIENTS.put("tofu", Arrays.asList("豆腐", "嫩豆腐"));
    }
    
    /**
     * 模式1：食材到成品 - 识别食材并推荐菜谱
     * 
     * @param file 上传的食材图片文件
     * @param limit 推荐数量限制
     * @return 识别结果和推荐菜谱
     */
    @PostMapping("/ingredient-to-recipe")
    public ResponseEntity<Map<String, Object>> ingredientToRecipe(
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "10") Integer limit) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 验证文件
            if (file.isEmpty()) {
                response.put("status", "error");
                response.put("message", "请上传图片文件");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 步骤1：调用大模型识别食材
            Map<String, Object> recognitionResult = recognizeIngredients(file);
            
            if (!"success".equals(recognitionResult.get("status"))) {
                return ResponseEntity.ok(recognitionResult);
            }
            
            // 步骤2：提取识别出的食材名称
            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) recognitionResult.get("data");
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> ingredients = (List<Map<String, Object>>) data.get("ingredients");
            
            List<String> ingredientNames = new ArrayList<>();
            for (Map<String, Object> ingredient : ingredients) {
                ingredientNames.add((String) ingredient.get("name"));
            }
            
            response.put("status", "success");
            response.put("data", Map.of(
                "mode", "ingredient-to-recipe",
                "recognizedIngredients", ingredients
            ));
            response.put("message", "食材识别成功");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "处理失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 模式2：成品到食材 - 识别成品并推荐相关菜谱
     * 
     * @param file 上传的成品图片文件
     * @param limit 推荐数量限制
     * @return 识别结果和推荐菜谱
     */
    @PostMapping("/dish-to-recipe")
    public ResponseEntity<Map<String, Object>> dishToRecipe(
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "10") Integer limit) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 验证文件
            if (file.isEmpty()) {
                response.put("status", "error");
                response.put("message", "请上传图片文件");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 步骤1：调用大模型识别成品菜名
            Map<String, Object> recognitionResult = recognizeDish(file);
            
            if (!"success".equals(recognitionResult.get("status"))) {
                return ResponseEntity.ok(recognitionResult);
            }
            
            // 步骤2：提取识别出的菜名
            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) recognitionResult.get("data");
            String dishName = (String) data.get("dishName");
            
            response.put("status", "success");
            response.put("data", Map.of(
                "mode", "dish-to-recipe",
                "recognizedDish", data
            ));
            response.put("message", "成品识别成功");
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "处理失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 基于食材推荐菜谱
     * 
     * @param ingredients 食材列表
     * @param limit 推荐数量限制
     * @return 推荐的菜谱
     */
    @PostMapping("/recommend")
    public ResponseEntity<Map<String, Object>> recommendRecipes(
            @RequestBody Map<String, Object> request,
            @RequestParam(defaultValue = "10") Integer limit) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            @SuppressWarnings("unchecked")
            List<String> ingredients = (List<String>) request.get("ingredients");
            
            if (ingredients == null || ingredients.isEmpty()) {
                response.put("status", "error");
                response.put("message", "请提供食材列表");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 模拟AI推荐过程
            Thread.sleep(500);
            
            // 获取推荐菜谱（简单实现：搜索包含这些食材的菜谱）
            List<Recipe> recommendedRecipes = getRecommendedRecipes(ingredients, limit);
            
            // 计算匹配度（模拟）
            List<Map<String, Object>> recipesWithScore = new ArrayList<>();
            for (Recipe recipe : recommendedRecipes) {
                Map<String, Object> recipeData = new HashMap<>();
                recipeData.put("recipe", recipe);
                recipeData.put("matchScore", Math.random() * 0.4 + 0.6); // 0.6-1.0的随机匹配度
                recipeData.put("matchedIngredients", getMatchedIngredients(recipe, ingredients));
                recipesWithScore.add(recipeData);
            }
            
            // 按匹配度排序
            recipesWithScore.sort((a, b) -> 
                Double.compare((Double) b.get("matchScore"), (Double) a.get("matchScore")));
            
            response.put("status", "success");
            response.put("data", Map.of(
                "recommendations", recipesWithScore,
                "totalCount", recipesWithScore.size(),
                "inputIngredients", ingredients,
                "algorithm", "ingredient_matching_v1.0"
            ));
            response.put("message", "菜谱推荐成功");
            
            return ResponseEntity.ok(response);
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            response.put("status", "error");
            response.put("message", "推荐过程被中断");
            return ResponseEntity.internalServerError().body(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "菜谱推荐失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 获取智能推荐菜谱（基于用户行为）
     * 
     * @param userId 用户ID
     * @param limit 推荐数量
     * @return 推荐菜谱
     */
    @GetMapping("/recommend/user/{userId}")
    public ResponseEntity<Map<String, Object>> getPersonalizedRecommendations(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") Integer limit) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 模拟个性化推荐算法
            Thread.sleep(300);
            
            // 简单实现：返回热门菜谱
            List<Recipe> popularRecipes = recipeService.getPopularRecipes(limit);
            
            // 添加推荐理由（模拟）
            List<Map<String, Object>> recommendationsWithReason = new ArrayList<>();
            String[] reasons = {
                "基于您的浏览历史",
                "热门推荐",
                "相似用户喜欢",
                "季节推荐",
                "营养搭配推荐"
            };
            
            Random random = new Random();
            for (Recipe recipe : popularRecipes) {
                Map<String, Object> recommendation = new HashMap<>();
                recommendation.put("recipe", recipe);
                recommendation.put("reason", reasons[random.nextInt(reasons.length)]);
                recommendation.put("score", Math.random() * 0.3 + 0.7); // 0.7-1.0的推荐分数
                recommendationsWithReason.add(recommendation);
            }
            
            response.put("status", "success");
            response.put("data", Map.of(
                "recommendations", recommendationsWithReason,
                "userId", userId,
                "algorithm", "collaborative_filtering_v1.0"
            ));
            response.put("message", "个性化推荐成功");
            
            return ResponseEntity.ok(response);
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            response.put("status", "error");
            response.put("message", "推荐过程被中断");
            return ResponseEntity.internalServerError().body(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "个性化推荐失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
    
    /**
     * 生成模拟的食材识别结果
     */
    /**
     * 调用大模型识别食材
     * 
     * @param file 图片文件
     * @return 识别结果
     */
    private Map<String, Object> recognizeIngredients(MultipartFile file) {
        // 调用千问视觉API识别食材
        return qwenVisionService.recognizeIngredients(file);
    }
    
    /**
     * 调用大模型识别成品菜名
     * 
     * @param file 图片文件
     * @return 识别结果
     */
    private Map<String, Object> recognizeDish(MultipartFile file) {
        // 调用千问视觉API识别成品菜
        return qwenVisionService.recognizeDish(file);
    }
    
    /**
     * 调用算法同学的推荐服务
     * 
     * @param items 食材名称或菜名列表
     * @param mode 模式：ingredient 或 dish
     * @param limit 推荐数量限制
     * @return 推荐的菜谱列表
     */
    private List<Recipe> callRecommendationService(List<String> items, String mode, Integer limit) {
        // 模拟推荐数据，不查询数据库
        List<Recipe> mockRecipes = new ArrayList<>();
        
        if ("ingredient".equals(mode)) {
            // 基于食材推荐菜谱
            mockRecipes = generateMockRecipesByIngredients(items, limit);
        } else if ("dish".equals(mode)) {
            // 基于菜名推荐相关菜谱
            mockRecipes = generateMockRecipesByDish(items.get(0), limit);
        }
        
        return mockRecipes;
    }
    
    /**
     * 计算食材匹配度
     * 
     * @param recipe 菜谱
     * @param ingredientNames 食材名称列表
     * @return 匹配度分数
     */
    private double calculateMatchScore(Recipe recipe, List<String> ingredientNames) {
        List<String> matchedIngredients = getMatchedIngredients(recipe, ingredientNames);
        if (ingredientNames.isEmpty()) {
            return 0.0;
        }
        return (double) matchedIngredients.size() / ingredientNames.size();
    }
    
    /**
     * 计算菜品相似度
     * 
     * @param recipe 菜谱
     * @param dishName 菜名
     * @return 相似度分数
     */
    private double calculateDishSimilarity(Recipe recipe, String dishName) {
        // 简单的相似度计算：标题包含关键词
        if (recipe.getTitle().contains(dishName) || dishName.contains(recipe.getTitle())) {
            return 0.95;
        }
        // 可以添加更复杂的相似度算法
        return 0.6 + Math.random() * 0.3; // 模拟相似度
    }
    
    /**
     * 生成推荐理由
     * 
     * @param recipe 菜谱
     * @param dishName 菜名
     * @return 推荐理由
     */
    private String generateRecommendationReason(Recipe recipe, String dishName) {
        if (recipe.getTitle().contains(dishName)) {
            return "与您识别的菜品完全匹配";
        }
        return "口味相似，制作方法类似";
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
        }
        return "家常菜";
    }
    
    /**
     * 基于菜名推荐相关菜谱
     * 
     * @param dishName 菜名
     * @param limit 推荐数量限制
     * @return 推荐的菜谱列表
     */
    private List<Recipe> getRecommendedRecipesByDish(String dishName, Integer limit) {
        // 模拟基于菜名的推荐逻辑
        List<Recipe> allRecipes = recipeService.getRecipeList(1, 50);
        List<Recipe> recommendedRecipes = new ArrayList<>();
        
        // 优先推荐标题包含关键词的菜谱
        for (Recipe recipe : allRecipes) {
            if (recipe.getTitle().contains(dishName) || dishName.contains(recipe.getTitle())) {
                recommendedRecipes.add(recipe);
                if (recommendedRecipes.size() >= limit) {
                    break;
                }
            }
        }
        
        // 如果不够，添加其他相关菜谱
        if (recommendedRecipes.size() < limit) {
            for (Recipe recipe : allRecipes) {
                if (!recommendedRecipes.contains(recipe)) {
                    recommendedRecipes.add(recipe);
                    if (recommendedRecipes.size() >= limit) {
                        break;
                    }
                }
            }
        }
        
        return recommendedRecipes;
    }
    
    /**
     * 基于食材生成模拟菜谱
     * 
     * @param ingredients 食材列表
     * @param limit 数量限制
     * @return 模拟菜谱列表
     */
    private List<Recipe> generateMockRecipesByIngredients(List<String> ingredients, Integer limit) {
        List<Recipe> mockRecipes = new ArrayList<>();
        
        // 模拟菜谱数据
        String[] recipeNames = {"番茄炒蛋", "宫保鸡丁", "红烧肉", "麻婆豆腐", "糖醋里脊", "鱼香肉丝", "青椒土豆丝", "蒜蓉西兰花"};
        String[] descriptions = {"经典家常菜，简单易做", "川菜经典，麻辣鲜香", "软糯香甜，老少皆宜", "麻辣下饭，口感丰富"};
        
        for (int i = 0; i < Math.min(limit, recipeNames.length); i++) {
            Recipe recipe = new Recipe();
            recipe.setId((long) (i + 1));
            recipe.setTitle(recipeNames[i]);
            recipe.setDescription(descriptions[i % descriptions.length]);
            recipe.setCoverImage("https://example.com/recipe" + (i + 1) + ".jpg");
            recipe.setIngredients("[{\"name\":\"" + String.join("\",\"name\":\"", ingredients) + "\"},{\"name\":\"调料\"}]");
            recipe.setSteps("[{\"step\":1,\"description\":\"准备食材\"},{\"step\":2,\"description\":\"开始制作\"}]");
            recipe.setDifficulty(1 + (i % 3));
            recipe.setCookTime(15 + (i * 5));
            recipe.setServings(2 + (i % 3));
            recipe.setCategoryId(1L);
            recipe.setUserId(1L);
            recipe.setLikeCount(100 + i * 10);
            recipe.setCollectCount(50 + i * 5);
            recipe.setViewCount(500 + i * 50);
            recipe.setStatus(1);
            
            mockRecipes.add(recipe);
        }
        
        return mockRecipes;
    }
    
    /**
     * 基于菜名生成模拟相关菜谱
     * 
     * @param dishName 菜名
     * @param limit 数量限制
     * @return 模拟菜谱列表
     */
    private List<Recipe> generateMockRecipesByDish(String dishName, Integer limit) {
        List<Recipe> mockRecipes = new ArrayList<>();
        
        // 基于菜名生成相关菜谱
        String[] relatedRecipes = {
            dishName + "(经典版)",
            dishName + "(家常版)", 
            dishName + "(川味版)",
            "改良" + dishName,
            "简易" + dishName
        };
        
        for (int i = 0; i < Math.min(limit, relatedRecipes.length); i++) {
            Recipe recipe = new Recipe();
            recipe.setId((long) (i + 1));
            recipe.setTitle(relatedRecipes[i]);
            recipe.setDescription("与" + dishName + "相关的美味菜谱");
            recipe.setCoverImage("https://example.com/dish" + (i + 1) + ".jpg");
            recipe.setIngredients("[{\"name\":\"主料\"},{\"name\":\"调料\"}]");
            recipe.setSteps("[{\"step\":1,\"description\":\"准备食材\"},{\"step\":2,\"description\":\"开始制作\"}]");
            recipe.setDifficulty(1 + (i % 3));
            recipe.setCookTime(20 + (i * 5));
            recipe.setServings(2 + (i % 3));
            recipe.setCategoryId(1L);
            recipe.setUserId(1L);
            recipe.setLikeCount(80 + i * 8);
            recipe.setCollectCount(40 + i * 4);
            recipe.setViewCount(400 + i * 40);
            recipe.setStatus(1);
            
            mockRecipes.add(recipe);
        }
        
        return mockRecipes;
    }
    
    private List<Map<String, Object>> generateMockRecognitionResult() {
        List<Map<String, Object>> result = new ArrayList<>();
        Random random = new Random();
        
        // 随机选择2-4种食材
        List<String> ingredientKeys = new ArrayList<>(MOCK_INGREDIENTS.keySet());
        Collections.shuffle(ingredientKeys);
        
        int count = random.nextInt(3) + 2; // 2-4种食材
        for (int i = 0; i < count && i < ingredientKeys.size(); i++) {
            String key = ingredientKeys.get(i);
            List<String> names = MOCK_INGREDIENTS.get(key);
            
            Map<String, Object> ingredient = new HashMap<>();
            ingredient.put("name", names.get(0)); // 取第一个名称
            ingredient.put("confidence", Math.random() * 0.3 + 0.7); // 0.7-1.0的置信度
            ingredient.put("category", getCategoryByKey(key));
            ingredient.put("alternatives", names.subList(1, names.size()));
            
            result.add(ingredient);
        }
        
        return result;
    }
    
    /**
     * 根据食材获取推荐菜谱
     */
    private List<Recipe> getRecommendedRecipes(List<String> ingredients, Integer limit) {
        // 简单实现：搜索包含这些食材的菜谱
        List<Recipe> allRecommendations = new ArrayList<>();
        
        for (String ingredient : ingredients) {
            List<Recipe> recipes = recipeService.searchRecipes(ingredient, 1, 5);
            allRecommendations.addAll(recipes);
        }
        
        // 去重并限制数量
        Set<Long> seenIds = new HashSet<>();
        List<Recipe> uniqueRecipes = new ArrayList<>();
        
        for (Recipe recipe : allRecommendations) {
            if (!seenIds.contains(recipe.getId()) && uniqueRecipes.size() < limit) {
                seenIds.add(recipe.getId());
                uniqueRecipes.add(recipe);
            }
        }
        
        // 如果推荐数量不够，补充热门菜谱
        if (uniqueRecipes.size() < limit) {
            List<Recipe> popularRecipes = recipeService.getPopularRecipes(limit - uniqueRecipes.size());
            for (Recipe recipe : popularRecipes) {
                if (!seenIds.contains(recipe.getId())) {
                    uniqueRecipes.add(recipe);
                }
            }
        }
        
        return uniqueRecipes;
    }
    
    /**
     * 获取匹配的食材
     */
    private List<String> getMatchedIngredients(Recipe recipe, List<String> inputIngredients) {
        List<String> matched = new ArrayList<>();
        String recipeIngredients = recipe.getIngredients().toLowerCase();
        
        for (String ingredient : inputIngredients) {
            if (recipeIngredients.contains(ingredient.toLowerCase())) {
                matched.add(ingredient);
            }
        }
        
        return matched;
    }
    
    /**
     * 根据食材key获取分类
     */
    private String getCategoryByKey(String key) {
        if (key.contains("meat") || key.equals("chicken") || key.equals("pork") || key.equals("beef") || key.equals("fish")) {
            return "肉类";
        } else if (key.equals("egg")) {
            return "蛋类";
        } else if (key.equals("tofu")) {
            return "豆制品";
        } else {
            return "蔬菜";
        }
    }
}