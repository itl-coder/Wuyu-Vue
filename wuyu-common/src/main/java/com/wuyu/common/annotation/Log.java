package com.wuyu.common.annotation;

import java.lang.annotation.*;

/**
 * 操作日志注解 —— 标注在需要记录操作日志的方法上
 * <p>
 * 配合 LogAspect 使用，自动记录操作人、操作内容、执行时间、请求参数
 * <p>
 * 使用示例：
 * @Log(title = "用户管理", businessType = "DELETE")
 * public void deleteUser(Long id) { ... }
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Log {

    /** 模块名称（如：用户管理、角色管理） */
    String title() default "";

    /** 业务类型（如：INSERT、UPDATE、DELETE、EXPORT） */
    String businessType() default "OTHER";

    /** 是否保存请求参数 */
    boolean saveRequestData() default true;

    /** 是否保存响应结果 */
    boolean saveResponseData() default false;
}
