package com.example.treehole.controller;

import com.example.treehole.model.entity.User;
import com.example.treehole.repository.UserRepository;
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
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class UserManagementController {

    private final UserService userService;
    private final UserRepository userRepository;
    
    /**
     * 获取用户统计信息
     */
    @GetMapping("/statistics")
    public ResponseEntity<?> getUserStatistics() {
        try {
            // 获取所有用户数量
            long totalUsers = userRepository.count();
            
            // 获取活跃用户数量（最近30天有登录记录的用户）
            // 注意：User实体中没有lastLoginTime字段，暂时设置为总用户数的80%作为示例
            long activeUsers = Math.round(totalUsers * 0.8);
            
            // 获取新注册用户数量（最近30天注册的用户）
            LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
            long newUsers = userRepository.findAll().stream()
                    .filter(user -> user.getCreateTime() != null && user.getCreateTime().isAfter(thirtyDaysAgo))
                    .count();
            
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalUsers", totalUsers);
            statistics.put("activeUsers", activeUsers);
            statistics.put("newUsers", newUsers);
            
            return ResponseEntity.ok(statistics);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("获取用户统计信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取用户增长趋势数据
     */
    @GetMapping("/growth-trend")
    public ResponseEntity<?> getUserGrowthTrend(@RequestParam(defaultValue = "month") String period) {
        try {
            Map<String, Object> result = new HashMap<>();
            List<String> timeLabels = new ArrayList<>();
            List<Long> counts = new ArrayList<>();
            
            List<User> allUsers = userRepository.findAll();
            
            if ("month".equals(period)) {
                // 按月统计用户增长
                Map<YearMonth, Long> monthlyGrowth = new LinkedHashMap<>();
                
                // 获取最近12个月的标签
                YearMonth currentMonth = YearMonth.now();
                for (int i = 11; i >= 0; i--) {
                    YearMonth month = currentMonth.minusMonths(i);
                    monthlyGrowth.put(month, 0L);
                    timeLabels.add(month.format(DateTimeFormatter.ofPattern("yyyy-MM")));
                }
                
                // 统计每月新增用户数
                for (User user : allUsers) {
                    if (user.getCreateTime() != null) {
                        YearMonth userMonth = YearMonth.from(user.getCreateTime());
                        if (monthlyGrowth.containsKey(userMonth)) {
                            monthlyGrowth.put(userMonth, monthlyGrowth.get(userMonth) + 1);
                        }
                    }
                }
                
                // 转换为列表
                for (YearMonth month : monthlyGrowth.keySet()) {
                    counts.add(monthlyGrowth.get(month));
                }
            } else if ("week".equals(period)) {
                // 按周统计用户增长（简化实现，实际可能需要更复杂的逻辑）
                // 这里简单实现为最近7天的数据
                for (int i = 6; i >= 0; i--) {
                    LocalDateTime day = LocalDateTime.now().minusDays(i).toLocalDate().atStartOfDay();
                    LocalDateTime nextDay = day.plusDays(1);
                    
                    timeLabels.add(day.format(DateTimeFormatter.ofPattern("MM-dd")));
                    
                    long count = allUsers.stream()
                            .filter(user -> user.getCreateTime() != null && 
                                    user.getCreateTime().isAfter(day) && 
                                    user.getCreateTime().isBefore(nextDay))
                            .count();
                    
                    counts.add(count);
                }
            }
            
            result.put("months", timeLabels);
            result.put("counts", counts);
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("获取用户增长趋势数据失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有用户
     */
    @GetMapping
    public ResponseEntity<?> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Boolean enabled,
            @RequestParam(defaultValue = "createTime") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        try {
            Sort sort = direction.equalsIgnoreCase("asc") ? 
                    Sort.by(sortBy).ascending() : 
                    Sort.by(sortBy).descending();
            
            Pageable pageable = PageRequest.of(page, size, sort);
            Page<User> users;
            
            if (role != null && !role.isEmpty()) {
                users = userService.findByRole(role, pageable);
            } else {
                users = userService.findAll(pageable);
            }
            
            // 移除密码信息
            users.getContent().forEach(user -> user.setPassword(null));
            
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("获取用户列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户详细信息
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserDetail(@PathVariable Long id) {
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
                    .body("获取用户详情失败: " + e.getMessage());
        }
    }

    /**
     * 添加新用户
     */
    @PostMapping
    public ResponseEntity<?> addUser(@RequestBody User user) {
        try {
            // 检查用户名是否已存在
            if (userService.existsByUsername(user.getUsername())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("用户名已存在");
            }
            
            // 注册用户
            User savedUser = userService.register(user);
            
            // 移除密码后返回用户信息
            savedUser.setPassword(null);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedUser);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("添加用户失败: " + e.getMessage());
        }
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody User updatedUser) {
        try {
            Optional<User> userOpt = userService.findById(id);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("用户不存在");
            }
            
            User existingUser = userOpt.get();
            
            // 更新可修改的字段
            if (updatedUser.getUsername() != null) {
                existingUser.setUsername(updatedUser.getUsername());
            }
            if (updatedUser.getRole() != null) {
                existingUser.setRole(updatedUser.getRole());
            }
            if (updatedUser.getEnabled() != null) {
                existingUser.setEnabled(updatedUser.getEnabled());
            }
            if (updatedUser.getRealName() != null) {
                existingUser.setRealName(updatedUser.getRealName());
            }
            if (updatedUser.getPhone() != null) {
                existingUser.setPhone(updatedUser.getPhone());
            }
            if (updatedUser.getEmail() != null) {
                existingUser.setEmail(updatedUser.getEmail());
            }
            // 添加对头像字段的更新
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
                    .body("更新用户信息失败: " + e.getMessage());
        }
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            Optional<User> userOpt = userService.findById(id);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("用户不存在");
            }
            
            userService.deleteById(id);
            return ResponseEntity.ok("用户删除成功");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("删除用户失败: " + e.getMessage());
        }
    }

    /**
     * 启用/禁用用户
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<?> toggleUserStatus(@PathVariable Long id, @RequestParam boolean enabled) {
        try {
            boolean updated = userService.enableUser(id, enabled);
            
            if (updated) {
                return ResponseEntity.ok(enabled ? "用户已启用" : "用户已禁用");
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("用户不存在");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("更新用户状态失败: " + e.getMessage());
        }
    }
}