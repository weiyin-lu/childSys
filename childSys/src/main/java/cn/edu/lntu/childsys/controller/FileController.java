package cn.edu.lntu.childsys.controller;

import cn.edu.lntu.childsys.common.RequireLogin;
import cn.edu.lntu.childsys.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 文件上传控制器
 */
@RestController
@RequestMapping("/api/file")
@Tag(name = "文件管理", description = "文件上传相关接口")
@RequireLogin
public class FileController {

    @Value("${file.upload.path:./uploads}")
    private String uploadPath;

    @Value("${file.access.url:/uploads}")
    private String accessUrl;

    /**
     * 上传会员头像
     */
    @PostMapping("/avatar")
    @Operation(summary = "上传头像", description = "上传会员头像图片，支持jpg、png格式，最大2MB")
    public Result<String> uploadAvatar(
            @Parameter(description = "头像文件") @RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择文件");
        }
        
        // 检查文件类型
        String contentType = file.getContentType();
        if (contentType == null || !(contentType.equals("image/jpeg") || contentType.equals("image/png"))) {
            return Result.error("仅支持jpg、png格式的图片");
        }
        
        // 检查文件大小 (2MB)
        if (file.getSize() > 2 * 1024 * 1024) {
            return Result.error("文件大小不能超过2MB");
        }
        
        try {
            // 创建上传目录
            Path avatarPath = Paths.get(uploadPath, "avatars");
            if (!Files.exists(avatarPath)) {
                Files.createDirectories(avatarPath);
            }
            
            // 生成文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null ? 
                    originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
            String filename = UUID.randomUUID().toString() + extension;
            
            // 保存文件
            Path targetPath = avatarPath.resolve(filename);
            file.transferTo(targetPath.toFile());
            
            // 返回访问URL
            String fileUrl = accessUrl + "/avatars/" + filename;
            return Result.success("上传成功", fileUrl);
            
        } catch (IOException e) {
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 上传课程封面图
     */
    @PostMapping("/course-cover")
    @Operation(summary = "上传课程封面", description = "上传课程封面图片，支持jpg、png格式，最大5MB")
    public Result<String> uploadCourseCover(
            @Parameter(description = "封面图片") @RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("请选择文件");
        }
        
        String contentType = file.getContentType();
        if (contentType == null || !(contentType.equals("image/jpeg") || contentType.equals("image/png"))) {
            return Result.error("仅支持jpg、png格式的图片");
        }
        
        if (file.getSize() > 5 * 1024 * 1024) {
            return Result.error("文件大小不能超过5MB");
        }
        
        try {
            Path coverPath = Paths.get(uploadPath, "course-covers");
            if (!Files.exists(coverPath)) {
                Files.createDirectories(coverPath);
            }
            
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null ? 
                    originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
            String filename = UUID.randomUUID().toString() + extension;
            
            Path targetPath = coverPath.resolve(filename);
            file.transferTo(targetPath.toFile());
            
            String fileUrl = accessUrl + "/course-covers/" + filename;
            return Result.success("上传成功", fileUrl);
            
        } catch (IOException e) {
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }
}
