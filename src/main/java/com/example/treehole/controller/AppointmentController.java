package com.example.treehole.controller;

import com.example.treehole.model.entity.Appointment;
import com.example.treehole.model.entity.PsychInfo;
import com.example.treehole.model.entity.User;
import com.example.treehole.service.AppointmentService;
import com.example.treehole.service.PsychInfoService;
import com.example.treehole.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final UserService userService;
    private final PsychInfoService psychInfoService;

    /**
     * 创建预约
     */
    @PostMapping
    public ResponseEntity<?> createAppointment(
            @RequestBody Appointment appointment,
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
            
            // 检查教师在该时间段是否已有预约
            LocalDateTime appointmentTime = appointment.getAppointmentTime();
            LocalDateTime endTime = appointmentTime.plusMinutes(appointment.getDuration());
            List<Appointment> existingAppointments = appointmentService.findByTeacherIdAndTimeBetween(
                    teacherId, appointmentTime, endTime);
            
            if (!existingAppointments.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("该时间段教师已有预约");
            }
            
            // 设置学生和教师
            User teacher = teacherOpt.get();
            appointment.setStudent(student);
            appointment.setTeacher(teacher);
            
            // 保存预约
            Appointment savedAppointment = appointmentService.save(appointment);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedAppointment);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("创建预约失败: " + e.getMessage());
        }
    }

    /**
     * 获取学生的预约列表
     */
    @GetMapping("/student/{studentId}")
    public ResponseEntity<?> getStudentAppointments(
            @PathVariable Long studentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "appointmentTime") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        try {
            // 验证学生是否存在
            Optional<User> studentOpt = userService.findById(studentId);
            if (studentOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("学生不存在");
            }
            
            Sort sort = direction.equalsIgnoreCase("asc") ? 
                    Sort.by(sortBy).ascending() : 
                    Sort.by(sortBy).descending();
            
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<Appointment> appointments = appointmentService.findByStudentId(studentId, pageable);
            
            return ResponseEntity.ok(appointments);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("获取预约列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取预约详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getAppointmentById(@PathVariable Long id) {
        try {
            Optional<Appointment> appointmentOpt = appointmentService.findById(id);
            if (appointmentOpt.isPresent()) {
                return ResponseEntity.ok(appointmentOpt.get());
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("预约不存在");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("获取预约详情失败: " + e.getMessage());
        }
    }

    /**
     * 取消预约
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelAppointment(
            @PathVariable Long id,
            @RequestParam String reason) {
        try {
            Optional<Appointment> appointmentOpt = appointmentService.findById(id);
            if (appointmentOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("预约不存在");
            }
            
            Appointment appointment = appointmentOpt.get();
            if (!"PENDING".equals(appointment.getStatus())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("只能取消待确认的预约");
            }
            
            // 更新预约状态为已取消
            Appointment updatedAppointment = appointmentService.updateStatus(id, "CANCELLED", reason);
            return ResponseEntity.ok(updatedAppointment);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("取消预约失败: " + e.getMessage());
        }
    }
}