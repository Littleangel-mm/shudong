package com.example.treehole.controller;

import com.example.treehole.model.entity.Consultation;
import com.example.treehole.model.entity.ConsultationMessage;
import com.example.treehole.model.entity.User;
import com.example.treehole.model.entity.PsychInfo; // 添加这一行
import com.example.treehole.service.ConsultationMessageService;
import com.example.treehole.service.ConsultationService;
import com.example.treehole.service.PsychInfoService; // 添加这一行
import com.example.treehole.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/consultations")
@RequiredArgsConstructor
public class ConsultationController {

    private final ConsultationService consultationService;
    private final ConsultationMessageService consultationMessageService;
    private final UserService userService;
    private final PsychInfoService psychInfoService; // 添加这一行

    /**
     * 创建新咨询会话
     */
    @PostMapping
    public ResponseEntity<?> createConsultation(
            @RequestBody Consultation consultation,
            @RequestParam Long studentId,
            @RequestParam Long teacherId) {
        try {
            // 验证学生是否存在
            Optional<User> studentOpt = userService.findById(studentId);
            if (studentOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("学生不存在");
            }
            
            // 验证学生角色
            User student = studentOpt.get();
            if (!"student".equalsIgnoreCase(student.getRole())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("所选用户不是学生角色");
            }
            
            // 验证心理医生是否存在
            Optional<User> teacherOpt = userService.findById(teacherId);
            if (teacherOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("心理医生不存在");
            }
            
            // 验证是否为已审核的心理医生
            Optional<PsychInfo> psychInfoOpt = psychInfoService.findByUserId(teacherId);
            if (psychInfoOpt.isEmpty() || !psychInfoOpt.get().getApproved()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("所选用户不是已审核的心理医生");
            }
            
            // 设置学生和心理医生
            User teacher = teacherOpt.get();
            consultation.setStudent(student);
            consultation.setStudentName(student.getUsername()); // 设置学生姓名
            consultation.setTeacher(teacher);
            consultation.setTeacherName(psychInfoOpt.get().getName()); // 使用心理医生的name字段
            
            // 保存咨询会话
            Consultation savedConsultation = consultationService.save(consultation);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedConsultation);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("创建咨询会话失败: " + e.getMessage());
        }
    }

    /**
     * 获取咨询会话详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getConsultation(@PathVariable Long id) {
        try {
            Optional<Consultation> consultationOpt = consultationService.findById(id);
            if (consultationOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("咨询会话不存在");
            }
            
            return ResponseEntity.ok(consultationOpt.get());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取咨询会话失败: " + e.getMessage());
        }
    }

    /**
     * 更新咨询会话
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateConsultation(@PathVariable Long id, @RequestBody Consultation updatedConsultation) {
        try {
            Optional<Consultation> consultationOpt = consultationService.findById(id);
            if (consultationOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("咨询会话不存在");
            }
            
            Consultation existingConsultation = consultationOpt.get();
            
            // 更新可修改的字段
            if (updatedConsultation.getTitle() != null) {
                existingConsultation.setTitle(updatedConsultation.getTitle());
            }
            
            // 保存更新后的咨询会话
            Consultation savedConsultation = consultationService.save(existingConsultation);
            return ResponseEntity.ok(savedConsultation);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("更新咨询会话失败: " + e.getMessage());
        }
    }

    /**
     * 关闭咨询会话
     */
    @PutMapping("/{id}/close")
    public ResponseEntity<?> closeConsultation(@PathVariable Long id) {
        try {
            Optional<Consultation> consultationOpt = consultationService.findById(id);
            if (consultationOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("咨询会话不存在");
            }
            
            Consultation closedConsultation = consultationService.closeConsultation(id);
            return ResponseEntity.ok(closedConsultation);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("关闭咨询会话失败: " + e.getMessage());
        }
    }

    /**
     * 更新咨询会话状态
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateConsultationStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            Optional<Consultation> consultationOpt = consultationService.findById(id);
            if (consultationOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("咨询会话不存在");
            }
            
            Consultation updatedConsultation = consultationService.updateStatus(id, status);
            return ResponseEntity.ok(updatedConsultation);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("更新咨询会话状态失败: " + e.getMessage());
        }
    }

    /**
     * 删除咨询会话
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteConsultation(@PathVariable Long id) {
        try {
            Optional<Consultation> consultationOpt = consultationService.findById(id);
            if (consultationOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("咨询会话不存在");
            }
            
            consultationService.deleteById(id);
            return ResponseEntity.ok("咨询会话已删除");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("删除咨询会话失败: " + e.getMessage());
        }
    }

    /**
     * 获取学生的咨询会话列表
     */
    @GetMapping("/student/{studentId}")
    public ResponseEntity<?> getConsultationsByStudentId(
            @PathVariable Long studentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createTime") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        try {
            Sort sort = direction.equalsIgnoreCase("asc") ? 
                    Sort.by(sortBy).ascending() : 
                    Sort.by(sortBy).descending();
            
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<Consultation> consultations = consultationService.findByStudentId(studentId, pageable);
            
            return ResponseEntity.ok(consultations);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取学生咨询会话失败: " + e.getMessage());
        }
    }

    /**
     * 获取教师的咨询会话列表
     */
    @GetMapping("/teacher/{teacherId}")
    public ResponseEntity<?> getConsultationsByTeacherId(
            @PathVariable Long teacherId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createTime") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        try {
            Sort sort = direction.equalsIgnoreCase("asc") ? 
                    Sort.by(sortBy).ascending() : 
                    Sort.by(sortBy).descending();
            
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<Consultation> consultations = consultationService.findByTeacherId(teacherId, pageable);
            
            return ResponseEntity.ok(consultations);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取教师咨询会话失败: " + e.getMessage());
        }
    }

    /**
     * 获取所有咨询会话（分页）
     */
    @GetMapping
    public ResponseEntity<?> getAllConsultations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createTime") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        try {
            Sort sort = direction.equalsIgnoreCase("asc") ? 
                    Sort.by(sortBy).ascending() : 
                    Sort.by(sortBy).descending();
            
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<Consultation> consultations = consultationService.findAll(pageable);
            
            return ResponseEntity.ok(consultations);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取咨询会话列表失败: " + e.getMessage());
        }
    }

    /**
     * 发送咨询消息
     */
    /**
     * 发送咨询消息
     */
    @PostMapping("/{consultationId}/messages")
    public ResponseEntity<?> sendConsultationMessage(
            @PathVariable Long consultationId,
            @RequestBody ConsultationMessage message,
            @RequestParam Long senderId,
            @RequestParam(required = false) Long receiverId) {
        try {
            // 验证咨询会话是否存在
            Optional<Consultation> consultationOpt = consultationService.findById(consultationId);
            if (consultationOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("咨询会话不存在");
            }
            
            Consultation consultation = consultationOpt.get();
            
            // 验证发送者是否存在
            Optional<User> senderOpt = userService.findById(senderId);
            if (senderOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("发送者不存在");
            }
            
            User sender = senderOpt.get();
            
            // 设置咨询会话和发送者
            message.setConsultation(consultation);
            message.setSender(sender);
            message.setSenderName(sender.getUsername()); // 设置发送者名字
            
            // 如果没有指定接收者，则根据发送者自动设置接收者
            if (receiverId == null) {
                // 如果发送者是学生，则接收者是老师
                if (senderId.equals(consultation.getStudent().getId())) {
                    User teacher = consultation.getTeacher();
                    message.setReceiver(teacher);
                    message.setReceiverName(teacher.getUsername()); // 设置接收者名字
                } 
                // 如果发送者是老师，则接收者是学生
                else if (senderId.equals(consultation.getTeacher().getId())) {
                    User student = consultation.getStudent();
                    message.setReceiver(student);
                    message.setReceiverName(student.getUsername()); // 设置接收者名字
                }
            } else {
                // 验证接收者是否存在
                Optional<User> receiverOpt = userService.findById(receiverId);
                if (receiverOpt.isEmpty()) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("接收者不存在");
                }
                User receiver = receiverOpt.get();
                message.setReceiver(receiver);
                message.setReceiverName(receiver.getUsername()); // 确保设置接收者名称
            }
            
            message.setCreateTime(LocalDateTime.now());
            message.setIsRead(false);
            
            // 保存咨询消息
            ConsultationMessage savedMessage = consultationMessageService.save(message);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedMessage);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("发送咨询消息失败: " + e.getMessage());
        }
    }

    /**
     * 获取咨询会话的所有消息
     */
    @GetMapping("/{consultationId}/messages")
    public ResponseEntity<?> getConsultationMessages(@PathVariable Long consultationId) {
        try {
            // 验证咨询会话是否存在
            Optional<Consultation> consultationOpt = consultationService.findById(consultationId);
            if (consultationOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("咨询会话不存在");
            }
            
            List<ConsultationMessage> messages = consultationMessageService.findByConsultationId(consultationId);
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取咨询消息失败: " + e.getMessage());
        }
    }

    /**
     * 标记消息为已读
     */
    @PutMapping("/messages/{messageId}/read")
    public ResponseEntity<?> markMessageAsRead(@PathVariable Long messageId) {
        try {
            Optional<ConsultationMessage> messageOpt = consultationMessageService.findById(messageId);
            if (messageOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("消息不存在");
            }
            
            ConsultationMessage updatedMessage = consultationMessageService.markAsRead(messageId);
            return ResponseEntity.ok(updatedMessage);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("标记消息为已读失败: " + e.getMessage());
        }
    }

    /**
     * 删除咨询消息
     */
    @DeleteMapping("/messages/{messageId}")
    public ResponseEntity<?> deleteConsultationMessage(@PathVariable Long messageId) {
        try {
            Optional<ConsultationMessage> messageOpt = consultationMessageService.findById(messageId);
            if (messageOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("消息不存在");
            }
            
            consultationMessageService.deleteById(messageId);
            return ResponseEntity.ok("消息已删除");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("删除消息失败: " + e.getMessage());
        }
    }

    /**
     * 更新咨询消息
     */
    /**
     * 更新咨询消息
     */
    @PutMapping("/{consultationId}/messages/{messageId}")
    public ResponseEntity<?> updateConsultationMessage(
            @PathVariable Long consultationId,
            @PathVariable Long messageId,
            @RequestBody ConsultationMessage updatedMessage,
            @RequestParam Long senderId) {
        try {
            // 验证咨询会话是否存在
            Optional<Consultation> consultationOpt = consultationService.findById(consultationId);
            if (consultationOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("咨询会话不存在");
            }
            
            // 验证消息是否存在
            Optional<ConsultationMessage> messageOpt = consultationMessageService.findById(messageId);
            if (messageOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("消息不存在");
            }
            
            ConsultationMessage existingMessage = messageOpt.get();
            
            // 验证消息是否属于指定的咨询会话
            if (!existingMessage.getConsultation().getId().equals(consultationId)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("消息不属于指定的咨询会话");
            }
            
            // 更新可修改的字段
            if (updatedMessage.getContent() != null) {
                existingMessage.setContent(updatedMessage.getContent());
            }
            if (updatedMessage.getAttachment() != null) {
                existingMessage.setAttachment(updatedMessage.getAttachment());
            }
            if (updatedMessage.getReceiverName() != null) {
                existingMessage.setReceiverName(updatedMessage.getReceiverName());
            }
            if (updatedMessage.getIsRead() != null) {
                existingMessage.setIsRead(updatedMessage.getIsRead());
            }
            
            // 保存更新后的消息
            ConsultationMessage savedMessage = consultationMessageService.save(existingMessage);
            return ResponseEntity.ok(savedMessage);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("更新消息失败: " + e.getMessage());
        }
    }
}