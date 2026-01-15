package com.example.treehole.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@RestController
@RequestMapping("/upload")
public class FileController {

    private static final String UPLOAD_DIR = "uploads";

    @PostMapping
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file, 
                                       @RequestParam(value = "type", required = false, defaultValue = "default") String type) {
        try {
            // 获取当前日期作为子文件夹名
            LocalDate today = LocalDate.now();
            String dateFolder = today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            
            // 构建文件夹路径：uploads/类型/日期
            String folderPath = UPLOAD_DIR + File.separator + type + File.separator + dateFolder;
            
            // 确保上传目录存在
            File uploadDir = new File(folderPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs(); // 创建所有必需但不存在的父目录
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String fileExtension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String newFilename = UUID.randomUUID().toString() + fileExtension;
            
            // 保存文件
            Path filePath = Paths.get(folderPath, newFilename);
            Files.copy(file.getInputStream(), filePath);
            
            // 返回文件URL
            String fileUrl = "/api/api/uploads/" + type + "/" + dateFolder + "/" + newFilename;
            return ResponseEntity.ok().body(fileUrl);
        } catch (IOException e) {
            return ResponseEntity.badRequest().body("文件上传失败: " + e.getMessage());
        }
    }
}