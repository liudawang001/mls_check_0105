package com.mls.check.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置类
 * 用于配置静态资源映射（图片访问路径）
 * 
 * @author MLS
 * @since 2025-11-26
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * 图片存储根目录（从配置文件读取）
     */
    @Value("${app.upload.base-path}")
    private String uploadBasePath;

    /**
     * 配置静态资源处理器
     * 将 /api/files/image/** 路径映射到本地图片存储目录
     * 
     * @param registry 资源处理器注册器
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 确保路径以斜杠结尾
        String location = uploadBasePath.endsWith("/") ? uploadBasePath : uploadBasePath + "/";
        
        // 将URL路径映射到本地文件系统
        // 访问 /api/files/image/xxx.jpg 将读取 G:/A_Projects/MLS_check/mls_check_pic/xxx.jpg
        registry.addResourceHandler("/api/files/image/**")
                .addResourceLocations("file:" + location);
    }
}

