package com.example.treehole.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "t_psych_info")
public class PsychInfo {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 100)
    private String title;
    
    @Column(nullable = false, length = 100)
    private String name;  // 添加name字段
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    
    @Column(name = "cover_image", length = 200)
    private String coverImage;
    
    @Column(name = "user_id", nullable = true) // 修改为允许null
    private Long userId;
    
    @Column(name = "view_count", nullable = false)
    private Integer viewCount = 0;
    
    @Column(name = "is_top", nullable = false)
    private Boolean isTop = false;
    
    @Column(nullable = false)
    private Boolean status = true;
    
    @Column(nullable = false)
    private Boolean approved = false;
    
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;
    
    @Column(name = "update_time")
    private LocalDateTime updateTime;
    
    @Column(name = "publish_time")
    private LocalDateTime publishTime;
}