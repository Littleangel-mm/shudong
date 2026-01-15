package com.example.treehole.controller;

import com.example.treehole.model.entity.Comment;
import com.example.treehole.repository.CommentRepository;
import com.example.treehole.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/comments")
@RequiredArgsConstructor
public class CommentManagementController {

    private final CommentService commentService;
    private final CommentRepository commentRepository;
    
    /**
     * 获取评论统计信息
     */
    @GetMapping("/statistics")
    public ResponseEntity<?> getCommentStatistics() {
        try {
            // 获取所有评论数量
            long totalComments = commentRepository.count();
            
            // 获取文章评论数量
            long articleComments = commentRepository.findAll().stream()
                    .filter(comment -> comment.getArticle() != null)
                    .count();
            
            // 获取帖子评论数量
            long postComments = commentRepository.findAll().stream()
                    .filter(comment -> comment.getPost() != null)
                    .count();
            
            // 获取已删除评论数量
            long deletedComments = commentRepository.findAll().stream()
                    .filter(comment -> comment.getIsDeleted())
                    .count();
            
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalComments", totalComments);
            statistics.put("articleComments", articleComments);
            statistics.put("postComments", postComments);
            statistics.put("deletedComments", deletedComments);
            
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("获取评论统计信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有评论列表（分页）
     */
    @GetMapping
    public ResponseEntity<Page<Comment>> getAllComments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String content,
            @RequestParam(required = false) String sourceType,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "createTime") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        
        try {
            Sort sort = direction.equalsIgnoreCase("asc") ? 
                    Sort.by(sortBy).ascending() : 
                    Sort.by(sortBy).descending();
            
            Pageable pageable = PageRequest.of(page, size, sort);
            
            // 使用自定义查询方法加载关联实体
            Page<Comment> comments = commentRepository.findAllWithDetails(pageable);
            
            return ResponseEntity.ok(comments);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "获取评论列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 逻辑删除评论（设置 isDeleted 为 true）
     */
    @PutMapping("/{id}/soft-delete")
    public ResponseEntity<?> softDeleteComment(@PathVariable Long id) {
        try {
            Comment deletedComment = commentService.deleteComment(id);
            if (deletedComment != null) {
                return ResponseEntity.ok(Map.of(
                    "message", "评论已标记为删除",
                    "comment", deletedComment
                ));
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "删除评论失败: " + e.getMessage());
        }
    }
    
    /**
     * 物理删除评论（从数据库中彻底删除）
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> hardDeleteComment(@PathVariable Long id) {
        try {
            // 先检查评论是否存在
            Optional<Comment> commentOpt = commentService.findById(id);
            if (commentOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            // 执行物理删除
            commentService.deleteById(id);
            
            return ResponseEntity.ok(Map.of(
                "message", "评论已永久删除",
                "id", id
            ));
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "永久删除评论失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新评论状态
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateCommentStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        try {
            Optional<Comment> commentOpt = commentService.findById(id);
            if (commentOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            Comment comment = commentOpt.get();
            
            // 根据状态参数更新评论
            if ("DELETED".equals(status)) {
                // 逻辑删除
                comment.setIsDeleted(true);
            } else if ("HIDDEN".equals(status)) {
                // 隐藏评论（可以添加一个新字段来表示隐藏状态，这里暂时复用 isDeleted）
                comment.setIsDeleted(true);
            } else if ("NORMAL".equals(status)) {
                // 恢复正常状态
                comment.setIsDeleted(false);
            } else {
                return ResponseEntity.badRequest().body("不支持的状态: " + status);
            }
            
            comment.setUpdateTime(LocalDateTime.now());
            Comment updatedComment = commentService.save(comment);
            
            return ResponseEntity.ok(Map.of(
                "message", "评论状态已更新",
                "comment", updatedComment
            ));
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "更新评论状态失败: " + e.getMessage());
        }
    }
}