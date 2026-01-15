package com.example.treehole.service;

import com.example.treehole.model.entity.Consultation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface ConsultationService {
    
    /**
     * 保存咨询会话（新增或更新）
     */
    Consultation save(Consultation consultation);
    
    /**
     * 根据ID查找咨询会话
     */
    Optional<Consultation> findById(Long id);
    
    /**
     * 分页查询所有咨询会话
     */
    Page<Consultation> findAll(Pageable pageable);
    
    /**
     * 根据学生ID查询咨询会话
     */
    Page<Consultation> findByStudentId(Long studentId, Pageable pageable);
    
    /**
     * 根据教师ID查询咨询会话
     */
    Page<Consultation> findByTeacherId(Long teacherId, Pageable pageable);
    
    /**
     * 关闭咨询会话
     */
    Consultation closeConsultation(Long id);
    
    /**
     * 更新咨询会话状态
     */
    Consultation updateStatus(Long id, String status);
    
    /**
     * 删除咨询会话
     */
    void deleteById(Long id);
}