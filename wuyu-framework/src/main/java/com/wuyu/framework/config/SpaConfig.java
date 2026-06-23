package com.wuyu.framework.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;

/**
 * SPA (Single Page Application) History 模式路由支持
 *
 * <p>
 * Vue Router 使用 HTML5 History 模式（无 # 号），在前端路由之间导航时
 * 浏览器地址栏变化但不发起 HTTP 请求。但当用户刷新页面（F5）或直接访问
 * 某个前端路由（如 /system/user）时，浏览器会向服务端发起 GET 请求。
 * 服务端没有这个路径的 Controller，默认返回 404。
 *
 * <p>
 * 此配置拦截所有未命中 API/静态资源的请求，返回 index.html，
 * 由 Vue Router 接管并渲染正确的页面。
 *
 * <p>
 * 涉及文件:
 * - Spring Boot 自动配置的静态资源处理顺序在 Controller 之后
 * - /api/** 由 RestController 处理，不会被此配置拦截
 * - /static/** /profile/** 等静态资源由默认 handler 处理
 */
@Configuration
public class SpaConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 所有非 API 请求，如果找不到对应文件，回退到 index.html
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String resourcePath, Resource location) throws IOException {
                        // 1. 尝试查找实际文件（如 /static/js/app.xxx.js）
                        Resource resource = location.createRelative(resourcePath);
                        if (resource.exists() && resource.isReadable()) {
                            return resource;
                        }

                        // 2. 查不到 → SPA fallback: 返回 index.html
                        //    Vue Router 会根据浏览器 URL 在前端渲染对应页面
                        Resource indexHtml = location.createRelative("index.html");
                        if (indexHtml.exists() && indexHtml.isReadable()) {
                            return indexHtml;
                        }

                        // 3. index.html 也不存在（如纯后端部署）→ 返回 null（404）
                        return null;
                    }
                });
    }
}
