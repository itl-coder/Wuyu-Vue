package com.wuyu.framework.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 系统级配置属性 — Spring Boot @ConfigurationProperties 绑定
 * <p>
 * 从 application.yml 中读取 wuyu 前缀的配置项：
 * <pre>
 * wuyu:
 *   name: 舞宇开发框架
 *   version: 1.0.0
 *   captcha-enabled: false
 * </pre>
 * <p>
 * 兼容 Spring Boot 2.7.x / 3.x，仅使用 Java 17 标准语法。
 */
@Configuration
@ConfigurationProperties(prefix = "wuyu")
public class SysConfig {

    /** 系统名称 */
    private String name = "舞宇开发框架";

    /** 系统版本 */
    private String version = "1.0.0";

    /** 是否开启验证码 */
    private boolean captchaEnabled = false;

    /** 登录页设计方案 */
    private String loginDesign = "default";

    /** 文件上传路径 */
    private String profile;

    /** 静态资源路径 */
    private String staticPath = "/static/**";

    // ===== getter / setter =====

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public boolean isCaptchaEnabled() {
        return captchaEnabled;
    }

    public void setCaptchaEnabled(boolean captchaEnabled) {
        this.captchaEnabled = captchaEnabled;
    }

    public String getLoginDesign() {
        return loginDesign;
    }

    public void setLoginDesign(String loginDesign) {
        this.loginDesign = loginDesign;
    }

    public String getProfile() {
        return profile;
    }

    public void setProfile(String profile) {
        this.profile = profile;
    }

    public String getStaticPath() {
        return staticPath;
    }

    public void setStaticPath(String staticPath) {
        this.staticPath = staticPath;
    }
}
