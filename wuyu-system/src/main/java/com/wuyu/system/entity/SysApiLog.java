package com.wuyu.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 接口访问日志实体 — 由 ApiAccessLogFilter 自动记录
 */
@Data
@TableName("sys_api_log")
public class SysApiLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 请求方法 */
    private String requestMethod;

    /** 请求URL */
    private String requestUrl;

    /** 请求参数 */
    private String requestParams;

    /** IP地址 */
    private String ipAddress;

    /** HTTP响应码 */
    private Integer responseCode;

    /** 执行耗时（毫秒） */
    private Integer elapsed;

    /** 操作人（已认证则为用户名） */
    private String operator;

    /** 浏览器User-Agent */
    private String userAgent;

    /** 访问时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime accessTime;
}
