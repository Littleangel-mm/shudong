package com.example.treehole.repository;

import com.example.treehole.model.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    
    List<Comment> findByPostIdOrderByCreateTimeAsc(Long postId);
    
    List<Comment> findByArticleIdOrderByCreateTimeAsc(Long articleId);
    
    Page<Comment> findByUserId(Long userId, Pageable pageable);
    
    int countByPostId(Long postId);
    
    int countByArticleId(Long articleId);
    
    // 统计方法
    long countByArticleIsNotNull();
    
    long countByPostIsNotNull();
    
    long countByIsDeletedTrue();
    
    // 添加这个方法，用于加载评论及其关联实体
    @Query(value = "SELECT c FROM Comment c LEFT JOIN FETCH c.user LEFT JOIN FETCH c.article LEFT JOIN FETCH c.post", 
           countQuery = "SELECT COUNT(c) FROM Comment c")
    Page<Comment> findAllWithDetails(Pageable pageable);
}