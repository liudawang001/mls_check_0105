package com.mls.check.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

/**
 * 跨域配置类
 * 用于解决前后端分离架构下的跨域访问问题
 *
 * 配置说明：
 * - allowed-origins: 设置为 "*" 允许所有来源，或指定具体域名列表
 * - allow-credentials: 当 origins 为 "*" 时必须为 false
 *
 * @author MLS
 * @since 2025-11-26
 */
@Configuration
public class CorsConfig {

    /**
     * 允许的前端来源地址（从配置文件读取）
     * 支持 "*" 表示允许所有来源，或逗号分隔的多个域名
     */
    @Value("${app.cors.allowed-origins}")
    private String allowedOrigins;

    /**
     * 允许的请求方法
     */
    @Value("${app.cors.allowed-methods}")
    private String allowedMethods;

    /**
     * 允许的请求头
     */
    @Value("${app.cors.allowed-headers}")
    private String allowedHeaders;

    /**
     * 是否允许携带凭证（如Cookie）
     * 注意：当 allowedOrigins 为 "*" 时，此项必须为 false
     */
    @Value("${app.cors.allow-credentials}")
    private Boolean allowCredentials;

    /**
     * 配置跨域过滤器
     *
     * @return CorsFilter 跨域过滤器实例
     */
    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();

        // 设置允许的来源
        if ("*".equals(allowedOrigins.trim())) {
            // 允许所有来源
            config.addAllowedOriginPattern("*");
        } else {
            // 指定具体的来源列表
            String[] origins = allowedOrigins.split(",");
            for (String origin : origins) {
                config.addAllowedOrigin(origin.trim());
            }
        }

        // 设置允许的请求方法
        if ("*".equals(allowedMethods.trim())) {
            config.addAllowedMethod("*");
        } else {
            String[] methods = allowedMethods.split(",");
            for (String method : methods) {
                config.addAllowedMethod(method.trim());
            }
        }

        // 设置允许的请求头
        config.addAllowedHeader(allowedHeaders);

        // 设置是否允许携带凭证
        // 注意：使用 addAllowedOriginPattern("*") 时可以设置为 true
        // 但使用 addAllowedOrigin("*") 时必须为 false
        config.setAllowCredentials(allowCredentials);

        // 设置预检请求的有效期（秒）- 1小时
        config.setMaxAge(3600L);

        // 暴露响应头（允许前端访问的响应头）
        config.addExposedHeader("Content-Disposition");

        // 注册跨域配置，应用到所有路径
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsFilter(source);
    }
}

