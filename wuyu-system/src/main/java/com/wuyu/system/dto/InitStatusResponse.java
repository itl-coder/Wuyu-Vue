package com.wuyu.system.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 数据库初始化状态响应 —— GET /api/init/status
 */
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InitStatusResponse {

    /** sys_user 表是否存在（= 已执行过建表） */
    private boolean initialized;

    /** 是否有业务数据（任意表有记录） */
    private boolean hasData;

    /** 系统是否就绪（initialized && hasData） */
    private boolean ready;

    /** 各表行数统计（表名 → 行数，-1 表示表不存在） */
    private Map<String, Integer> tables;

    /** 错误信息（仅在数据库连接失败时存在） */
    private String error;

    // ==================== 工厂方法 ====================

    public static InitStatusResponse ready(Map<String, Integer> tables) {
        InitStatusResponse r = new InitStatusResponse();
        r.initialized = true;
        r.hasData = tables.values().stream().anyMatch(c -> c > 0);
        r.ready = r.hasData;
        r.tables = tables;
        return r;
    }

    public static InitStatusResponse notInitialized() {
        InitStatusResponse r = new InitStatusResponse();
        r.initialized = false;
        r.hasData = false;
        r.ready = false;
        return r;
    }

    public static InitStatusResponse connectionFailed(String message) {
        InitStatusResponse r = new InitStatusResponse();
        r.initialized = false;
        r.hasData = false;
        r.ready = false;
        r.error = "数据库连接失败: " + message;
        return r;
    }
}
