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
@Table(name = "t_message")
public class Message {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    
    @Column(name = "is_public", nullable = false)
    private Boolean isPublic = true;
    
    @Column(name = "is_replied", nullable = false)
    private Boolean isReplied = false;
    
    @Column(columnDefinition = "TEXT")
    private String reply;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reply_user_id")
    private User replyUser;
    
    @Column(name = "reply_time")
    private LocalDateTime replyTime;
    
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;
}


// @JoinColumn 是 JPA（Java Persistence API）中的一个注解，用于 指定实体类之间的关联关系在数据库中的外键列。
// 它的核心作用是定义 如何映射外键字段，通常在 @OneToOne、@OneToMany、@ManyToOne 或 @ManyToMany 关联关系中使用

//@Column 是 JPA（Java Persistence API）中的注解，用于 指定实体类属性与数据库表字段之间的映射关系。
// 它允许你自定义字段在数据库中的名称、约束条件（如是否可为空、长度等）以及其他特性。