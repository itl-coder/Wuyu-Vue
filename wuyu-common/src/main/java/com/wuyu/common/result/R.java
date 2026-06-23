package com.wuyu.common.result;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 统一返回体 —— 所有Controller返回此类或其子类
 * <p>
 * 响应格式：{ code: 200, msg: "操作成功", data: {...}, time: 1718956800000 }
 * <p>
 * 设计决策：
 * - 使用静态工厂方法（R.ok(data)）而非Builder模式，减少样板代码
 * - code遵循HTTP语义：200成功，401未认证，403无权限，500服务器错误
 * - @JsonInclude(NON_NULL) 自动过滤null值，减少响应体积
 * - time 记录服务端时间戳（毫秒），便于排查问题和计算网络时差
 *
 * @param <T> data的类型
 */
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class R<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** HTTP状态码 */
    private int code;

    /** 提示信息 */
    private String msg;

    /** 响应数据 */
    private T data;

    /** 服务端时间戳（毫秒） */
    private long time;

    // ============ 构造器 ============

    public R(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
        this.time = System.currentTimeMillis();
    }

    // ============ 成功响应工厂方法 ============

    public static <T> R<T> ok(T data) {
        return new R<>(200, "操作成功", data);
    }

    public static <T> R<T> ok() {
        return new R<>(200, "操作成功", null);
    }

    public static <T> R<T> ok(String msg, T data) {
        return new R<>(200, msg, data);
    }

    // ============ 失败响应工厂方法 ============

    public static <T> R<T> fail(String msg) {
        return new R<>(500, msg, null);
    }

    public static <T> R<T> fail(int code, String msg) {
        return new R<>(code, msg, null);
    }

    // ============ 常用语义快捷方法 ============

    public static <T> R<T> unauthorized(String msg) {
        return new R<>(401, msg, null);
    }

    public static <T> R<T> forbidden(String msg) {
        return new R<>(403, msg, null);
    }

    public static <T> R<T> notFound(String msg) {
        return new R<>(404, msg, null);
    }
}
