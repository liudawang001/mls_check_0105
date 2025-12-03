package com.mls.check.controller;

import com.mls.check.common.Result;
import com.mls.check.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 文件控制器
 * 提供图片上传接口
 * 注意：图片访问通过 WebMvcConfig 配置的静态资源映射实现
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Slf4j
@RestController
@RequestMapping("/api/files")
public class FileController {

    @Autowired
    private FileService fileService;

    /**
     * 上传图片
     *
     * @param file 图片文件
     * @return 上传结果，包含图片路径和原始文件名
     */
    @PostMapping("/upload")
    public Result<Map<String, String>> uploadImage(@RequestParam("file") MultipartFile file) {
        log.info("上传图片: {}", file.getOriginalFilename());

        // 上传文件并获取存储路径
        String imagePath = fileService.uploadImage(file);
        String imageName = fileService.getOriginalFilename(file);

        // 构建返回结果（对路径进行URL编码，处理#等特殊字符）
        Map<String, String> result = new HashMap<>();
        result.put("imagePath", imagePath);
        result.put("imageName", imageName);
        result.put("imageUrl", "/api/files/image/" + encodeUrlPath(imagePath));

        return Result.success("上传成功", result);
    }

    /**
     * 删除图片
     *
     * @param imagePath 图片相对路径
     * @return 删除结果
     */
    @DeleteMapping("/delete")
    public Result<Void> deleteImage(@RequestParam("imagePath") String imagePath) {
        log.info("删除图片: {}", imagePath);
        boolean deleted = fileService.deleteImage(imagePath);
        if (deleted) {
            return Result.success("删除成功", null);
        } else {
            return Result.error(404, "文件不存在或删除失败");
        }
    }

    /**
     * 对URL路径进行编码
     * 处理文件名中的特殊字符（如 #、%、空格等）
     *
     * @param path 原始路径
     * @return 编码后的路径
     */
    private String encodeUrlPath(String path) {
        if (path == null || path.isEmpty()) {
            return path;
        }
        try {
            // URL编码，然后将 + 替换回空格的编码 %20（URLEncoder会将空格编码为+）
            String encoded = URLEncoder.encode(path, StandardCharsets.UTF_8.name());
            // 将 + 替换为 %20（更标准的空格编码）
            return encoded.replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            log.warn("URL编码失败，使用原始路径: {}", path);
            return path;
        }
    }
}

