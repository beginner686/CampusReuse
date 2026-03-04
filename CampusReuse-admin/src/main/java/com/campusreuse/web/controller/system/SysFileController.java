package com.campusreuse.web.controller.system;

import java.io.File;
import java.nio.file.Files;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.campusreuse.common.config.RuoYiConfig;
import org.springframework.http.HttpHeaders;

/**
 * 文件服务控制器
 * 提供头像和其他文件的直接下载接口
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/system/file")
public class SysFileController {

    /**
     * 获取头像文件
     * 接口路径: /system/file/avatar/{year}/{month}/{day}/{filename}
     * 
     * @param year 年份
     * @param month 月份
     * @param day 日期
     * @param filename 文件名
     * @return 图片文件
     */
    @GetMapping("/avatar/{year}/{month}/{day}/{filename}")
    public ResponseEntity<byte[]> getAvatar(
            @PathVariable String year,
            @PathVariable String month,
            @PathVariable String day,
            @PathVariable String filename) {
        try {
            String filePath = RuoYiConfig.getAvatarPath() + File.separator + year + 
                            File.separator + month + File.separator + day + 
                            File.separator + filename;
            
            File file = new File(filePath);
            if (!file.exists()) {
                // 文件不存在，返回404
                return ResponseEntity.notFound().build();
            }

            byte[] fileContent = Files.readAllBytes(file.toPath());
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=" + filename)
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(fileContent);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 获取任意上传文件（通用接口）
     * 接口路径: /system/file/download/{filePath}
     * 
     * @param filePath 文件相对路径
     * @return 文件内容
     */
    @GetMapping("/download/**")
    public ResponseEntity<byte[]> downloadFile(javax.servlet.http.HttpServletRequest request) {
        try {
            String requestUri = request.getRequestURI();
            String filePath = requestUri.substring(requestUri.indexOf("/download/") + 10);
            
            String fullPath = RuoYiConfig.getProfile() + File.separator + filePath;
            File file = new File(fullPath);
            
            if (!file.exists()) {
                return ResponseEntity.notFound().build();
            }

            byte[] fileContent = Files.readAllBytes(file.toPath());
            String filename = file.getName();
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                    .body(fileContent);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
