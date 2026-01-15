package com.example.treehole.repository;

import com.example.treehole.model.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    
    List<Category> findByOrderBySortAsc();
    
    boolean existsByName(String name);
}