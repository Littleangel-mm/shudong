package com.example.treehole.controller;

import com.example.treehole.model.entity.Post;
import com.example.treehole.repository.PostRepository;
import com.example.treehole.service.PostService;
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
@RequestMapping("/api/admin/posts")
@RequiredArgsConstructor
public class PostManagementController {

    private final PostService postService;
    private final PostRepository postRepository;
    
    /**
     * 获取帖子统计信息
     */
    @GetMapping("/statistics")
    public ResponseEntity<?> getPostStatistics() {
        try {
            // 获取所有帖子数量
            long totalPosts = postRepository.count();
            
            // 获取已发布帖子数量
            long publishedPosts = postRepository.findAll().stream()
                    .filter(post -> post.getStatus())
                    .count();
            
            // 获取置顶帖子数量
            long topPosts = postRepository.findAll().stream()
                    .filter(post -> post.getIsTop())
                    .count();
            
            // 获取精华帖子数量
            long essencePosts = postRepository.findAll().stream()
                    .filter(post -> post.getIsEssence())
                    .count();
            
            // 获取匿名帖子数量
            long anonymousPosts = postRepository.findAll().stream()
                    .filter(post -> post.getIsAnonymous())
                    .count();
            
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalPosts", totalPosts);
            statistics.put("publishedPosts", publishedPosts);
            statistics.put("topPosts", topPosts);
            statistics.put("essencePosts", essencePosts);
            statistics.put("anonymousPosts", anonymousPosts);
            
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("获取帖子统计信息失败: " + e.getMessage());
        }
    }
}