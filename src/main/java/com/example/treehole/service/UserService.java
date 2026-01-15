package com.example.treehole.service;

import com.example.treehole.model.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface UserService {
    
    User register(User user);
    
    Optional<User> findById(Long id);
    
    Optional<User> findByUsername(String username);
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByPhone(String phone);
    
    boolean existsByUsername(String username);
    
    User save(User user);
    
    void deleteById(Long id);
    
    Page<User> findAll(Pageable pageable);
    
    Page<User> findByRole(String role, Pageable pageable);
    
    boolean updatePassword(Long userId, String oldPassword, String newPassword);
    
    boolean enableUser(Long userId, boolean enabled);
}