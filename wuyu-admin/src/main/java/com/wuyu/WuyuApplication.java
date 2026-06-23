package com.wuyu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 舞宇 (Wuyu) 框架启动类
 * <p>
 * scanBasePackages = "com.wuyu" 确保扫描到：
 * - com.wuyu.framework（SecurityConfig, JWT过滤器, 全局异常处理）
 * - com.wuyu.system（Entity, Mapper, Service, Controller）
 */
@SpringBootApplication(scanBasePackages = "com.wuyu")
public class WuyuApplication {

    public static void main(String[] args) {
        SpringApplication.run(WuyuApplication.class, args);
        System.out.println("""

                ╔══════════════════════════════════════════════════╗
                ║          舞宇 (Wuyu) 开发框架 v1.0.0             ║
                ║          Spring Boot 3.3.7 + JDK 17            ║
                ║          http://localhost:8080                   ║
                ║          API文档: http://localhost:8080/doc.html ║
                ╚══════════════════════════════════════════════════╝
                """);
    }
}
