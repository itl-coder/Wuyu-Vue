package com.wuyu.system.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 数据库初始化/种子执行结果响应 —— POST /api/init/database 和 /api/init/seed
 */
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InitResultResponse {

    /** 是否执行成功 */
    private boolean success;

    /** 结果描述信息 */
    private String message;

    /** 执行耗时（格式：Xms） */
    private String elapsed;

    /** DDL 语句执行条数（仅 /database 端点返回） */
    private Integer ddl;

    /** DML 语句执行条数（仅 /database 端点返回） */
    private Integer dml;

    /** 种子数据语句执行条数（仅 /seed 端点返回） */
    private Integer statements;

    // ==================== 工厂方法 ====================

    public static InitResultResponse success(String message, String elapsed) {
        InitResultResponse r = new InitResultResponse();
        r.success = true;
        r.message = message;
        r.elapsed = elapsed;
        return r;
    }

    public static InitResultResponse fail(String message) {
        InitResultResponse r = new InitResultResponse();
        r.success = false;
        r.message = message;
        return r;
    }
}
