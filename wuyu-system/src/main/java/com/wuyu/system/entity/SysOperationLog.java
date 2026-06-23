package com.wuyu.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志实体 — 由 @Log 注解 + LogAspect 自动记录
 */
@Data
@TableName("sys_operation_log")
public class SysOperationLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 操作人 */
    private String operator;

    /** 操作模块 */
    private String module;

    /** 业务类型：INSERT/UPDATE/DELETE/EXPORT/LOGIN/OTHER */
    private String businessType;

    /** 请求方法：GET/POST/PUT/DELETE */
    private String requestMethod;

    /** 请求URL */
    private String requestUrl;

    /** 请求参数（JSON） */
    private String requestParams;

    /** 响应结果（JSON，截断） */
    private String responseResult;

    /** IP地址 */
    private String ipAddress;

    /** 状态：0=失败, 1=成功 */
    private Integer status;

    /** 错误信息 */
    private String errorMsg;

    /** 执行耗时（毫秒） */
    private Integer elapsed;

    /** 操作时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime operationTime;
}
