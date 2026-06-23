package com.wuyu.framework.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Knife4j 静态资源配置 — Spring Boot 3.x 兼容
 * <p>
 * Knife4j 4.x 的 doc.html 位于 jar 内 META-INF/resources/ 目录。
 * Spring Boot 3.x 默认不自动映射该路径，需显式添加资源处理器。
 */
@Configuration
public class Knife4jConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("doc.html")
                .addResourceLocations("classpath:/META-INF/resources/");
    }
}
