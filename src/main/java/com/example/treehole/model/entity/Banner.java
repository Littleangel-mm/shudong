package com.example.treehole.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


// 轮播图的实体类
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "t_banner")
public class Banner {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 100)
    private String title;
    
    @Column(name = "image_url", nullable = false, length = 200)
    private String imageUrl;
    
    @Column(name = "link_url", length = 200)
    private String linkUrl;
    
    @Column(length = 200)
    private String description;
    
    @Column(nullable = false)
    private Integer sort = 0;
    
    @Column(nullable = false)
    private Boolean enabled = true;
    
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;
    
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}