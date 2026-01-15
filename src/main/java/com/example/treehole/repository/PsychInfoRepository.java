package com.example.treehole.repository;

import com.example.treehole.model.entity.PsychInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PsychInfoRepository extends JpaRepository<PsychInfo, Long> {
    
    Optional<PsychInfo> findByUserId(Long userId);
    
    List<PsychInfo> findByApprovedTrue();
}