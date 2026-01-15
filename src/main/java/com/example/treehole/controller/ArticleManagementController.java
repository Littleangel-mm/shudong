package com.example.treehole.controller;

import com.example.treehole.model.entity.Article;
import com.example.treehole.repository.ArticleRepository;
import com.example.treehole.service.ArticleService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/articles")
@RequiredArgsConstructor
public class ArticleManagementController {

    private final ArticleService articleService;
    private final ArticleRepository articleRepository;
    
    /**
     * 获取文章统计信息
     */
    @GetMapping("/statistics")
    public ResponseEntity<?> getArticleStatistics() {
        try {
            // 获取所有文章数量
            long totalArticles = articleRepository.count();
            
            // 获取已发布文章数量
            long publishedArticles = articleRepository.findAll().stream()
                    .filter(article -> article.getStatus())
                    .count();
            
            // 获取置顶文章数量
            long topArticles = articleRepository.findAll().stream()
                    .filter(article -> article.getIsTop())
                    .count();
            
            // 获取推荐文章数量
            long recommendArticles = articleRepository.findAll().stream()
                    .filter(article -> article.getIsRecommend())
                    .count();
            
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalArticles", totalArticles);
            statistics.put("publishedArticles", publishedArticles);
            statistics.put("topArticles", topArticles);
            statistics.put("recommendArticles", recommendArticles);
            
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("获取文章统计信息失败: " + e.getMessage());
        }
    }
}