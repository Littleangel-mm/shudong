package com.example.treehole.service.impl;

import com.example.treehole.model.entity.Category;
import com.example.treehole.repository.CategoryRepository;
import com.example.treehole.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
//@Service 是 Spring 框架 中的一个核心注解，用于 标记一个类为业务逻辑层的服务组件（Service 层）
// 并让 Spring 自动管理它的生命周期（如创建实例、依赖注入等）
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    
    private final CategoryRepository categoryRepository;
    
    @Override
    @Transactional
    public Category save(Category category) {
        return categoryRepository.save(category);
    }
    
    @Override
    public Optional<Category> findById(Long id) {
        return categoryRepository.findById(id);
    }
    
    @Override
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }
    
    @Override
    public Page<Category> findAll(Pageable pageable) {
        return categoryRepository.findAll(pageable);
    }
    
    @Override
    public List<Category> findAllSorted() {
        return categoryRepository.findByOrderBySortAsc();
    }
    
    @Override
    @Transactional
    public void deleteById(Long id) {
        categoryRepository.deleteById(id);
    }
    
    @Override
    public boolean existsByName(String name) {
        return categoryRepository.existsByName(name);
    }
}