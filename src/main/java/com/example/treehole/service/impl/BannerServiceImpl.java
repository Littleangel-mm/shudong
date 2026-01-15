package com.example.treehole.service.impl;

import com.example.treehole.model.entity.Banner;
import com.example.treehole.repository.BannerRepository;
import com.example.treehole.service.BannerService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

// @RequiredArgsConstructor 是 Lombok 提供的注解，用于 自动生成一个包含所有 final 或 @NonNull 字段的构造方法。
// 它的核心作用是简化代码，避免手动编写样板化的构造方法
@Service
@RequiredArgsConstructor
public class BannerServiceImpl implements BannerService {
    
    private final BannerRepository bannerRepository;
    
    @Override
    @Transactional
    // @Transactional 是 Spring 框架 中用于声明事务的注解，
    // 它的核心作用是 简化数据库事务管理，确保一组数据库操作要么全部成功提交，要么全部回滚（保持数据一致性）
    public Banner save(Banner banner) {
        LocalDateTime now = LocalDateTime.now();
        if (banner.getId() == null) {
            // 新增Banner
            banner.setCreateTime(now);
        }
        banner.setUpdateTime(now);
        return bannerRepository.save(banner);
    }
    
    @Override
    public Optional<Banner> findById(Long id) {
        return bannerRepository.findById(id);
    }
    
    @Override
    public Page<Banner> findAll(Pageable pageable) {
        return bannerRepository.findAll(pageable);
    }
    
    @Override
    public List<Banner> findAllEnabledAndSorted() {
        return bannerRepository.findByEnabledTrueOrderBySortAsc();
    }
    
    @Override
    @Transactional
    public void deleteById(Long id) {
        bannerRepository.deleteById(id);
    }
    
    @Override
    @Transactional

    public Banner updateStatus(Long id, Boolean enabled) {
        Optional<Banner> bannerOpt = bannerRepository.findById(id);
        if (bannerOpt.isPresent()) {
            Banner banner = bannerOpt.get();
            banner.setEnabled(enabled);
            banner.setUpdateTime(LocalDateTime.now());
            return bannerRepository.save(banner);
        }
        return null;
    }
    
    @Override
    @Transactional
    public Banner updateSort(Long id, Integer sort) {
        Optional<Banner> bannerOpt = bannerRepository.findById(id);
        if (bannerOpt.isPresent()) {
            Banner banner = bannerOpt.get();
            banner.setSort(sort);
            banner.setUpdateTime(LocalDateTime.now());
            return bannerRepository.save(banner);
        }
        return null;
    }
}

//Transactional是 Spring 框架 中用于管理数据库事务的核心注解。它的核心作用是 将一组数据库操作作为一个不可分割的单元（事务）来处理，
// 确保这些操作要么全部成功提交，要么全部失败回滚，从而维护数据的一致性