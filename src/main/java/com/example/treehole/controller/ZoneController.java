package com.example.treehole.controller;

import com.example.treehole.model.entity.Zone;
import com.example.treehole.service.ZoneService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * 分区公共接口
 */
@RestController
@RequestMapping("/zones")
@RequiredArgsConstructor
public class ZoneController {

    private final ZoneService zoneService;

    /**
     * 获取所有启用的分区（按排序）
     */
    @GetMapping
    public ResponseEntity<?> getAllEnabledZones() {
        try {
            List<Zone> zones = zoneService.findAllSorted();
            // 过滤出启用的分区
            zones = zones.stream()
                    .filter(Zone::getEnabled)
                    .toList();
            return ResponseEntity.ok(zones);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("获取分区列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取分区详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getZoneById(@PathVariable Long id) {
        try {
            Optional<Zone> zoneOpt = zoneService.findById(id);
            if (zoneOpt.isPresent() && zoneOpt.get().getEnabled()) {
                return ResponseEntity.ok(zoneOpt.get());
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("分区不存在或已禁用");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("获取分区详情失败: " + e.getMessage());
        }
    }
}