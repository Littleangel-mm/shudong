package com.example.treehole.controller;

import com.example.treehole.model.entity.PsychInfo;
import com.example.treehole.model.entity.User;
import com.example.treehole.service.PsychInfoService;
import com.example.treehole.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/admin/teachers")
@RequiredArgsConstructor
public class TeacherManagementController {

    private final UserService userService;
    private final PsychInfoService psychInfoService;

    /**
     * 获取所有脑老师列表（分页）
     */
    @GetMapping
    public ResponseEntity<?> getAllTeachers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "createTime") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        try {
            Sort sort = direction.equalsIgnoreCase("asc") ? 
                    Sort.by(sortBy).ascending() : 
                    Sort.by(sortBy).descending();
            
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<PsychInfo> psychInfos = psychInfoService.findAll(pageable);
            
            return ResponseEntity.ok(psychInfos);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("获取脑老师列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取脑老师详细信息（包括基本信息和咨询师信息）
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getTeacherDetail(@PathVariable Long id) {
        try {
            Optional<User> userOpt = userService.findById(id);
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("用户不存在");
            }
            
            User teacher = userOpt.get();
            
            // 检查用户是否为脑老师
            if (!"teacher".equals(teacher.getRole())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("该用户不是脑老师");
            }
            
            // 获取咨询师信息
            Optional<PsychInfo> psychInfoOpt = psychInfoService.findByUserId(id);
            
            Map<String, Object> result = new HashMap<>();
            teacher.setPassword(null); // 不返回密码
            result.put("userInfo", teacher);
            result.put("psychInfo", psychInfoOpt.orElse(null));
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("获取脑老师详情失败: " + e.getMessage());
        }
    }

    /**
     * 获取待审核的脑老师申请列表
     */
    @GetMapping("/pending-approval")
    public ResponseEntity<?> getPendingApprovalTeachers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
            Page<PsychInfo> allPsychInfos = psychInfoService.findAll(pageable);
            
            // 过滤出未审核的申请
            List<PsychInfo> pendingList = allPsychInfos.getContent().stream()
                    .filter(psychInfo -> psychInfo.getApproved() == null || !psychInfo.getApproved())
                    .collect(Collectors.toList());
            
            // 创建新的Page对象
            Page<PsychInfo> pendingPsychInfos = new PageImpl<>(
                    pendingList, 
                    pageable, 
                    pendingList.size() // 这里简化处理，实际上应该查询总数
            );
            
            return ResponseEntity.ok(pendingPsychInfos);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("获取待审核脑老师列表失败: " + e.getMessage());
        }
    }

    /**
     * 审核脑老师申请
     */
    @PutMapping("/approve/{id}")
    public ResponseEntity<?> approveTeacher(
            @PathVariable Long id,
            @RequestParam boolean approved,
            @RequestParam(required = false) String reason) {
        try {
            Optional<PsychInfo> psychInfoOpt = psychInfoService.findById(id);
            if (psychInfoOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("咨询师信息不存在");
            }
            
            PsychInfo psychInfo = psychInfoOpt.get();
            Long userId = psychInfo.getUserId();
            
            // 更新咨询师信息的审核状态
            boolean psychInfoUpdated = psychInfoService.approve(id, approved);
            
            if (!psychInfoUpdated) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("更新审核状态失败");
            }
            
//            // 如果审核通过，将用户角色更新为teacher，狗屎代码，逻辑大错
//            if (approved) {
//                Optional<User> userOpt = userService.findById(userId);
//                if (userOpt.isPresent()) {
//                    User user = userOpt.get();
//                    user.setRole("teacher");
//                    userService.save(user);
//                }
//            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("message", approved ? "审核通过" : "审核拒绝");
            result.put("reason", reason);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("审核脑老师申请失败: " + e.getMessage());
        }
    }

    /**
     * 启用/禁用脑老师账户
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateTeacherStatus(
            @PathVariable Long id,
            @RequestParam boolean enabled,
            @RequestParam(required = false) String reason) {
        try {
            // 查找心理医生信息
            Optional<PsychInfo> psychInfoOpt = psychInfoService.findById(id);
            if (psychInfoOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("心理医生信息不存在");
            }
            
            PsychInfo psychInfo = psychInfoOpt.get();
            
            // 更新心理医生状态
            psychInfo.setStatus(enabled);
            psychInfo.setUpdateTime(LocalDateTime.now());
            psychInfoService.save(psychInfo);
            
            Map<String, Object> result = new HashMap<>();
            result.put("message", enabled ? "心理医生已设为在职" : "心理医生已设为离职");
            result.put("reason", reason);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("更新心理医生状态失败: " + e.getMessage());
        }
    }

    /**
     * 获取脑老师统计信息
     */
    @GetMapping("/statistics")
    public ResponseEntity<?> getTeacherStatistics() {
        try {
            // 获取所有脑老师
            Pageable pageable = PageRequest.of(0, 1);
            Page<User> teachers = userService.findByRole("teacher", pageable);
            long totalTeachers = teachers.getTotalElements();
            
            // 获取所有待审核的申请
            Page<PsychInfo> allPsychInfos = psychInfoService.findAll(pageable);
            List<PsychInfo> pendingApprovals = allPsychInfos.getContent().stream()
                    .filter(psychInfo -> psychInfo.getApproved() == null || !psychInfo.getApproved())
                    .collect(Collectors.toList());
            long pendingCount = pendingApprovals.size();
            
            // 获取已审核通过的申请
            List<PsychInfo> approvedPsychInfos = psychInfoService.findAllApproved();
            long approvedCount = approvedPsychInfos.size();
            
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalTeachers", totalTeachers);
            statistics.put("pendingApprovalCount", pendingCount);
            statistics.put("approvedCount", approvedCount);
            
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("获取脑老师统计信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 添加心理医生信息
     */
    @PostMapping
    public ResponseEntity<?> addTeacher(@RequestBody PsychInfo psychInfo) {
        try {
            // 验证必填字段
            if (psychInfo.getName() == null || psychInfo.getName().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("心理医生姓名不能为空");
            }
            if (psychInfo.getTitle() == null || psychInfo.getTitle().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("职称不能为空");
            }
            if (psychInfo.getContent() == null || psychInfo.getContent().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("简介不能为空");
            }
            // 验证图片链接
            if (psychInfo.getCoverImage() == null || psychInfo.getCoverImage().trim().isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("图片链接不能为空");
            }
            
            // 设置初始值
            psychInfo.setCreateTime(LocalDateTime.now());
            psychInfo.setUpdateTime(LocalDateTime.now());
            psychInfo.setViewCount(0);
            psychInfo.setIsTop(false);
            psychInfo.setStatus(true);
            psychInfo.setApproved(true); // 管理员添加默认为已审核
            
            // 如果提供了userId，验证用户是否存在
            if (psychInfo.getUserId() != null) {
                Optional<User> userOpt = userService.findById(psychInfo.getUserId());
                if (userOpt.isEmpty()) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("关联的用户不存在");
                }
                
                // 检查该用户是否已经关联了心理医生信息
                Optional<PsychInfo> existingPsychInfo = psychInfoService.findByUserId(psychInfo.getUserId());
                if (existingPsychInfo.isPresent()) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("该用户已关联其他心理医生信息");
                }
                
                // 移除这段代码，不再自动设置用户角色为teacher
                // User user = userOpt.get();
                // user.setRole("teacher");
                // userService.save(user);
            }
            
            // 保存心理咨询师信息
            PsychInfo savedPsychInfo = psychInfoService.save(psychInfo);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedPsychInfo);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("添加心理医生失败: " + e.getMessage());
        }
    }

    /**
     * 更新脑老师信息
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTeacher(@PathVariable Long id, @RequestBody PsychInfo psychInfo) {
        try {
            Optional<PsychInfo> existingPsychInfoOpt = psychInfoService.findById(id);
            if (existingPsychInfoOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("脑老师信息不存在");
            }
            
            PsychInfo existingPsychInfo = existingPsychInfoOpt.get();
            
            // 更新基本信息
            existingPsychInfo.setName(psychInfo.getName());
            existingPsychInfo.setTitle(psychInfo.getTitle());
            existingPsychInfo.setContent(psychInfo.getContent());
            existingPsychInfo.setCoverImage(psychInfo.getCoverImage());
            existingPsychInfo.setStatus(psychInfo.getStatus());
            existingPsychInfo.setUpdateTime(LocalDateTime.now());
            
            // 处理用户关联变更
            Long oldUserId = existingPsychInfo.getUserId();
            Long newUserId = psychInfo.getUserId();
            
            // 如果用户ID发生变化
            if ((oldUserId == null && newUserId != null) || 
                (oldUserId != null && !oldUserId.equals(newUserId))) {
                
                // 如果有新的用户ID，验证用户是否存在
                if (newUserId != null) {
                    Optional<User> newUserOpt = userService.findById(newUserId);
                    if (newUserOpt.isEmpty()) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("关联的用户不存在");
                    }
                    
                    // 检查新用户是否已经关联了脑老师信息
                    Optional<PsychInfo> existingPsychInfoForNewUser = psychInfoService.findByUserId(newUserId);
                    if (existingPsychInfoForNewUser.isPresent() && !existingPsychInfoForNewUser.get().getId().equals(id)) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("该用户已关联其他脑老师信息");
                    }
                    
                    // 注释掉这段代码，不再自动设置用户角色为teacher
                    // User newUser = newUserOpt.get();
                    // newUser.setRole("teacher");
                    // userService.save(newUser);
                }
                
                // 如果有旧的用户ID，可以选择是否重置旧用户的角色
                if (oldUserId != null) {
                    Optional<User> oldUserOpt = userService.findById(oldUserId);
                    if (oldUserOpt.isPresent()) {
                        // 这里可以选择是否重置旧用户的角色，取决于业务需求
                        // 例如：
                        // User oldUser = oldUserOpt.get();
                        // oldUser.setRole("user");
                        // userService.save(oldUser);
                    }
                }
                
                // 更新脑老师信息的用户ID
                existingPsychInfo.setUserId(newUserId);
            }
            
            // 保存更新后的脑老师信息
            PsychInfo updatedPsychInfo = psychInfoService.save(existingPsychInfo);
            return ResponseEntity.ok(updatedPsychInfo);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("更新脑老师失败: " + e.getMessage());
        }
    }
}