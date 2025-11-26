package com.mls.check;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 设计部工作量考核系统 - 启动类
 *
 * @author MLS
 * @since 2025-11-26
 */
@SpringBootApplication
@MapperScan("com.mls.check.mapper")
@EnableAsync
public class MlsCheckApplication {

    public static void main(String[] args) {
        SpringApplication.run(MlsCheckApplication.class, args);
        System.out.println("======================================");
        System.out.println("  设计部工作量考核系统启动成功！");
        System.out.println("  服务端口: 8082");
        System.out.println("======================================");
    }
}

