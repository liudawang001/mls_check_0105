package com.mls.check.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * 文件上传配置属性类
 * 映射 application.yml 中的 app.upload 配置项
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Data
@Component
@ConfigurationProperties(prefix = "app.upload")
public class FileUploadProperties {

    /**
     * 图片存储根目录
     * 对应配置: app.upload.base-path
     */
    private String basePath;

    /**
     * 允许的图片格式（逗号分隔的字符串）
     * 对应配置: app.upload.allowed-types
     */
    private String allowedTypes;

    /**
     * 最大文件大小（MB）
     * 对应配置: app.upload.max-size
     */
    private Integer maxSize;

    /**
     * 获取允许的文件类型列表
     * 
     * @return 允许的文件扩展名列表
     */
    public List<String> getAllowedTypeList() {
        if (allowedTypes == null || allowedTypes.isEmpty()) {
            return Arrays.asList("jpg", "jpeg", "png", "gif", "bmp");
        }
        return Arrays.asList(allowedTypes.toLowerCase().split(","));
    }

    /**
     * 检查文件类型是否允许
     * 
     * @param extension 文件扩展名（不含点号）
     * @return true-允许，false-不允许
     */
    public boolean isAllowedType(String extension) {
        if (extension == null || extension.isEmpty()) {
            return false;
        }
        return getAllowedTypeList().contains(extension.toLowerCase().trim());
    }

    /**
     * 获取最大文件大小（字节）
     * 
     * @return 最大文件大小（字节）
     */
    public long getMaxSizeInBytes() {
        return maxSize != null ? maxSize * 1024L * 1024L : 10L * 1024L * 1024L;
    }
}

