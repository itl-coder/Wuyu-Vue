package com.wuyu.system.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * SQL 执行进度事件 —— SSE 推流给前端的单条消息
 * <p>
 * 一条语句产生两条事件：running（开始执行）→ success/error（执行结果）。
 * 最后一条事件的 {@code done} 为 true。
 */
@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SqlProgressEvent {

    /** 阶段：schema（建表）或 seed（种子数据） */
    private String phase;

    /** 当前语句序号（1-based） */
    private int index;

    /** 本阶段总语句数 */
    private int total;

    /** SQL 语句预览（前80字符） */
    private String statement;

    /** 执行状态：running / success / error */
    private String status;

    /** 错误信息（仅 status=error 时有值） */
    private String message;

    /** 本条语句耗时（毫秒） */
    private long elapsed;

    /** 是否为本阶段最后一条事件 */
    private boolean done;

    // ==================== 工厂方法 ====================

    public static SqlProgressEvent running(String phase, int index, int total, String statement) {
        SqlProgressEvent e = new SqlProgressEvent();
        e.phase = phase;
        e.index = index;
        e.total = total;
        e.statement = statement;
        e.status = "running";
        e.done = false;
        return e;
    }

    public static SqlProgressEvent success(String phase, int index, int total, String statement, long elapsed) {
        SqlProgressEvent e = new SqlProgressEvent();
        e.phase = phase;
        e.index = index;
        e.total = total;
        e.statement = statement;
        e.status = "success";
        e.elapsed = elapsed;
        e.done = false;
        return e;
    }

    public static SqlProgressEvent error(String phase, int index, int total, String statement, String message, long elapsed) {
        SqlProgressEvent e = new SqlProgressEvent();
        e.phase = phase;
        e.index = index;
        e.total = total;
        e.statement = statement;
        e.status = "error";
        e.message = message;
        e.elapsed = elapsed;
        e.done = false;
        return e;
    }

    public static SqlProgressEvent done(String phase, int total, long elapsed) {
        SqlProgressEvent e = new SqlProgressEvent();
        e.phase = phase;
        e.index = total;
        e.total = total;
        e.status = "success";
        e.elapsed = elapsed;
        e.done = true;
        return e;
    }
}
