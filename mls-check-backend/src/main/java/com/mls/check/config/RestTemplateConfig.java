package com.mls.check.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * RestTemplate 配置类
 * 用于调用外部 HTTP 服务（如 Docker 特征提取服务）
 *
 * @author MLS
 * @since 2025-11-26
 */
@Configuration
public class RestTemplateConfig {

    @Value("${docker.image-search.connect-timeout:30000}")
    private int connectTimeout;

    @Value("${docker.image-search.read-timeout:60000}")
    private int readTimeout;

    /**
     * 创建 RestTemplate Bean
     * 配置连接超时和读取超时
     *
     * @return RestTemplate 实例
     */
    @Bean
    public RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        // 连接超时
        factory.setConnectTimeout(connectTimeout);
        // 读取超时
        factory.setReadTimeout(readTimeout);
        return new RestTemplate(factory);
    }
}

