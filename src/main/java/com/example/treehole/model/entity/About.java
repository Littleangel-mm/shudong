package com.example.treehole.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// 关于我们的实体类
// @JoinColumn 是 JPA（Java Persistence API）中的一个注解，用于 指定实体类之间的关联关系在数据库中的外键列。
// 它的核心作用是定义 如何映射外键字段，通常在 @OneToOne、@OneToMany、@ManyToOne 或 @ManyToMany 关联关系中使用

//@Column 是 JPA（Java Persistence API）中的注解，用于 指定实体类属性与数据库表字段之间的映射关系。
// 它允许你自定义字段在数据库中的名称、约束条件（如是否可为空、长度等）以及其他特性。
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "t_about")
public class About {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 100)
    private String title;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;
    
    @Column(length = 200)
    private String logo;
    
    @Column(length = 100)
    private String email;
    
    @Column(length = 100)
    private String phone;
    
    @Column(length = 200)
    private String address;
    
    @Column(length = 200)
    private String copyright;
    
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;
    
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}