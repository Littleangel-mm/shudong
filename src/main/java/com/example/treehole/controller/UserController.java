package com.example.treehole.controller;

import com.example.treehole.model.entity.User;
import com.example.treehole.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

// import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
//import org.springframework.web.servlet.mvc.method.annotation.MvcUriBuilderFactory;

// 在文件顶部添加这些导入
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.stream.Collectors;


// 这里改的可能出错
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        try {
            // 检查用户名是否已存在
            if (userService.existsByUsername(user.getUsername())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("用户名已存在");
            }
            
            // 注册用户
            User registeredUser = userService.register(user);
            
            // 移除密码后返回用户信息
            registeredUser.setPassword(null);
            return ResponseEntity.status(HttpStatus.CREATED).body(registeredUser);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("注册失败: " + e.getMessage());
        }
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestParam String username, @RequestParam String password) {
        try {
            Optional<User> userOpt = userService.findByUsername(username);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("用户名或密码错误");
            }
            
            User user = userOpt.get();
            
            // 检查用户是否被禁用
            if (!user.getEnabled()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("账户已被禁用");
            }
            
            // 验证密码
            if (!passwordEncoder.matches(password, user.getPassword())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("用户名或密码错误");
            }
            
            // 登录成功，返回用户信息（不包含密码）
            Map<String, Object> response = new HashMap<>();
            user.setPassword(null); // 不返回密码
            response.put("user", user);
            response.put("message", "登录成功");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("登录失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户个人资料
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserProfile(@PathVariable Long id) {
        try {
            Optional<User> userOpt = userService.findById(id);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("用户不存在");
            }
            
            User user = userOpt.get();
            user.setPassword(null); // 不返回密码
            
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("获取用户资料失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新用户个人资料
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUserProfile(@PathVariable Long id, @RequestBody User updatedUser) {
        try {
            Optional<User> userOpt = userService.findById(id);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("用户不存在");
            }
            
            User existingUser = userOpt.get();
            
            // 更新可修改的字段
            if (updatedUser.getRealName() != null) {
                existingUser.setRealName(updatedUser.getRealName());
            }
            if (updatedUser.getPhone() != null) {
                existingUser.setPhone(updatedUser.getPhone());
            }
            if (updatedUser.getEmail() != null) {
                existingUser.setEmail(updatedUser.getEmail());
            }
            if (updatedUser.getAvatar() != null) {
                existingUser.setAvatar(updatedUser.getAvatar());
            }
            if (updatedUser.getIntroduction() != null) {
                existingUser.setIntroduction(updatedUser.getIntroduction());
            }
            
            // 保存更新后的用户信息
            User savedUser = userService.save(existingUser);
            savedUser.setPassword(null); // 不返回密码
            
            return ResponseEntity.ok(savedUser);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("更新用户资料失败: " + e.getMessage());
        }
    }
    
    /**
     * 修改密码
     */
    @PutMapping("/{id}/password")
    public ResponseEntity<?> updatePassword(
            @PathVariable Long id,
            @RequestParam String oldPassword,
            @RequestParam String newPassword) {
        try {
            boolean updated = userService.updatePassword(id, oldPassword, newPassword);
            
            if (updated) {
                return ResponseEntity.ok("密码修改成功");
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("原密码错误或用户不存在");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("修改密码失败: " + e.getMessage());
        }
    }

    /**
     * 获取所有教师用户列表
     */
    @GetMapping("/teachers")
    public ResponseEntity<?> getAllTeachers() {
        try {
            // 使用分页查询所有角色为teacher的用户
            Page<User> teachers = userService.findByRole("teacher", Pageable.unpaged());
            
            // 移除密码信息
            List<User> teacherList = teachers.getContent().stream()
                    .peek(user -> user.setPassword(null))
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(teacherList);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("获取教师列表失败: " + e.getMessage());
        }
    }

    /**
     * 用户退出登录
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader("X-User-Id") Long userId) {
        try {
            // 查找用户
            Optional<User> userOpt = userService.findById(userId);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("用户不存在");
            }
            
            User user = userOpt.get();
            
            // 可以在这里记录用户的退出时间或其他操作
            // user.setLastLogoutTime(LocalDateTime.now());
            // userService.save(user);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "退出登录成功");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("退出登录失败: " + e.getMessage());
        }
    }
}