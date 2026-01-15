package com.example.treehole.controller;

import com.example.treehole.model.entity.Article;
import com.example.treehole.model.entity.Comment;
import com.example.treehole.model.entity.Post;
import com.example.treehole.model.entity.User;
import com.example.treehole.repository.ArticleRepository;
import com.example.treehole.repository.CommentRepository;
import com.example.treehole.repository.ConsultationRepository;
import com.example.treehole.repository.PostRepository;
import com.example.treehole.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final UserRepository userRepository;
    private final ArticleRepository articleRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final ConsultationRepository consultationRepository;

    /**
     * 获取内容分布数据
     */
    @GetMapping("/content-distribution")
    public ResponseEntity<?> getContentDistribution() {
        try {
            Map<String, Object> distribution = new HashMap<>();
            
            // 获取各类内容数量
            long articles = articleRepository.count();
            long posts = postRepository.count();
            long comments = commentRepository.count();
            long consultations = consultationRepository.count();
            
            distribution.put("articles", articles);
            distribution.put("posts", posts);
            distribution.put("comments", comments);
            distribution.put("consultations", consultations);
            
            return ResponseEntity.ok(distribution);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("获取内容分布数据失败: " + e.getMessage());
        }
    }

    /**
     * 获取最近活动数据
     */
    @GetMapping("/recent-activities")
    public ResponseEntity<?> getRecentActivities(@RequestParam(defaultValue = "5") int limit) {
        try {
            List<Map<String, Object>> activities = new ArrayList<>();
            
            // 获取最近的文章
            List<Article> recentArticles = articleRepository.findAll()
                    .stream()
                    .sorted((a1, a2) -> a2.getCreateTime().compareTo(a1.getCreateTime()))
                    .limit(limit)
                    .toList();
            
            for (Article article : recentArticles) {
                Map<String, Object> activity = new HashMap<>();
                activity.put("time", article.getCreateTime());
                activity.put("user", article.getAuthor().getUsername());
                activity.put("action", "发布文章");
                activity.put("target", article.getTitle());
                activity.put("status", "成功");
                activities.add(activity);
            }
            
            // 获取最近的帖子
            List<Post> recentPosts = postRepository.findAll()
                    .stream()
                    .sorted((p1, p2) -> p2.getCreateTime().compareTo(p1.getCreateTime()))
                    .limit(limit)
                    .toList();
            
            for (Post post : recentPosts) {
                Map<String, Object> activity = new HashMap<>();
                activity.put("time", post.getCreateTime());
                activity.put("user", post.getUser().getUsername());
                activity.put("action", "发布帖子");
                activity.put("target", post.getTitle());
                activity.put("status", "成功");
                activities.add(activity);
            }
            
            // 获取最近的评论
            List<Comment> recentComments = commentRepository.findAll()
                    .stream()
                    .sorted((c1, c2) -> c2.getCreateTime().compareTo(c1.getCreateTime()))
                    .limit(limit)
                    .toList();
            
            for (Comment comment : recentComments) {
                Map<String, Object> activity = new HashMap<>();
                activity.put("time", comment.getCreateTime());
                activity.put("user", comment.getUser().getUsername());
                activity.put("action", comment.getArticle() != null ? "评论文章" : "评论帖子");
                activity.put("target", comment.getArticle() != null ? 
                        comment.getArticle().getTitle() : comment.getPost().getTitle());
                activity.put("status", "成功");
                activities.add(activity);
            }
            
            // 按时间排序并限制数量
            List<Map<String, Object>> sortedActivities = activities.stream()
                    .sorted((a1, a2) -> ((LocalDateTime) a2.get("time")).compareTo((LocalDateTime) a1.get("time")))
                    .limit(limit)
                    .toList();
            
            Map<String, Object> result = new HashMap<>();
            result.put("data", sortedActivities);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("获取最近活动数据失败: " + e.getMessage());
        }
    }

    /**
     * 获取仪表盘汇总数据
     */
    @GetMapping("/summary")
    public ResponseEntity<?> getDashboardSummary() {
        try {
            Map<String, Object> summary = new HashMap<>();
            
            // 获取用户总数
            long totalUsers = userRepository.count();
            
            // 获取内容总数（文章+帖子+评论）
            long totalContent = articleRepository.count() + postRepository.count() + commentRepository.count();
            
            // 获取今日新增用户
            LocalDateTime today = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
            long newUsersToday = userRepository.findAll().stream()
                    .filter(user -> user.getCreateTime() != null && user.getCreateTime().isAfter(today))
                    .count();
            
            // 获取今日新增内容
            long newArticlesToday = articleRepository.findAll().stream()
                    .filter(article -> article.getCreateTime() != null && article.getCreateTime().isAfter(today))
                    .count();
            
            long newPostsToday = postRepository.findAll().stream()
                    .filter(post -> post.getCreateTime() != null && post.getCreateTime().isAfter(today))
                    .count();
            
            long newCommentsToday = commentRepository.findAll().stream()
                    .filter(comment -> comment.getCreateTime() != null && comment.getCreateTime().isAfter(today))
                    .count();
            
            long newContentToday = newArticlesToday + newPostsToday + newCommentsToday;
            
            summary.put("totalUsers", totalUsers);
            summary.put("totalContent", totalContent);
            summary.put("newUsersToday", newUsersToday);
            summary.put("newContentToday", newContentToday);
            
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("获取仪表盘汇总数据失败: " + e.getMessage());
        }
    }
}