package com.wuyu.system.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wuyu.common.result.R;
import com.wuyu.common.utils.SecurityUtils;
import com.wuyu.system.dto.InitResultResponse;
import com.wuyu.system.dto.InitStatusResponse;
import com.wuyu.system.dto.SqlProgressEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 数据库初始化控制器 —— 一键建表 + 导入种子数据
 * <p>
 * 端点列表（均在 SecurityConfig 中 permitAll）：
 * GET  /api/init/status   — 检查数据库是否已初始化
 * POST /api/init/database — 建表 + 导入种子数据（首次使用）
 * POST /api/init/seed     — 仅重新导入种子数据（数据修复）
 */
@Slf4j
@RestController
@RequestMapping("/api/init")
public class DatabaseInitController {

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;

    public DatabaseInitController(DataSource dataSource, JdbcTemplate jdbcTemplate) {
        this.dataSource = dataSource;
        this.jdbcTemplate = jdbcTemplate;
    }

    // ==================== 状态检查 ====================

    /**
     * 检查数据库是否已初始化，返回各表的数据行数
     */
    @GetMapping("/status")
    public R<InitStatusResponse> checkStatus() {
        try (Connection conn = dataSource.getConnection()) {
            // 检查 sys_user 表是否存在
            boolean tableExists;
            try (ResultSet rs = conn.getMetaData().getTables(
                    conn.getCatalog(), null, "sys_user", new String[]{"TABLE"})) {
                tableExists = rs.next();
            }

            if (!tableExists) {
                return R.ok(InitStatusResponse.notInitialized());
            }

            // 统计各表行数
            String[] tables = {"sys_user", "sys_role", "sys_user_role",
                    "sys_menu", "sys_role_menu", "sys_config", "sys_dict", "sys_user_setting", "sys_ui_theme"};
            Map<String, Integer> counts = new LinkedHashMap<>();
            for (String table : tables) {
                try {
                    Integer count = jdbcTemplate.queryForObject(
                            "SELECT COUNT(*) FROM " + table + " WHERE is_deleted = 0", Integer.class);
                    counts.put(table, count != null ? count : 0);
                } catch (Exception e) {
                    counts.put(table, -1); // 表不存在
                }
            }

            return R.ok(InitStatusResponse.ready(counts));

        } catch (Exception e) {
            log.error("[Init] 数据库连接检查失败", e);
            return R.ok(InitStatusResponse.connectionFailed(e.getMessage()));
        }
    }

    // ==================== 一键初始化 ====================

    /**
     * 一键初始化——建表 + 种子数据
     * <p>
     * 幂等安全：schema.sql 使用 DROP TABLE IF EXISTS，seed.sql 使用 REPLACE INTO。
     * 可重复执行，已存在的数据会被刷新为种子数据。
     * 演示账号禁止执行此操作。
     */
    @Transactional(rollbackFor = Exception.class)
    @PostMapping("/database")
    public R<InitResultResponse> initDatabase() {
        if (SecurityUtils.isDemo()) {
            return R.fail(403, "演示账号不支持数据库初始化操作");
        }
        long startTime = System.currentTimeMillis();

        try {
            // Phase 1: 建表
            log.info("===== [Init] Phase 1: 建表 =====");
            int schemaCount = executeClasspathSql("sql/wuyu-schema.sql");
            log.info("===== [Init] 建表完成，{} 条 DDL =====", schemaCount);

            // Phase 2: 种子数据
            log.info("===== [Init] Phase 2: 种子数据 =====");
            int seedCount = executeClasspathSql("sql/wuyu-seed.sql");
            log.info("===== [Init] 种子数据完成，{} 条 DML =====", seedCount);

            long elapsed = System.currentTimeMillis() - startTime;
            log.info("===== [Init] 初始化完成，耗时 {}ms =====", elapsed);

            InitResultResponse result = InitResultResponse.success(
                    "数据库初始化完成：9张表 + 28条菜单 + 角色/用户/配置/字典/UI主题",
                    elapsed + "ms");
            result.setDdl(schemaCount);
            result.setDml(seedCount);
            return R.ok(result);

        } catch (Exception e) {
            log.error("===== [Init] 初始化失败 =====", e);
            return R.fail(500, "数据库初始化失败: " + e.getMessage());
        }
    }

    // ==================== 仅种子数据 ====================

    /**
     * 仅重新导入种子数据——不重建表
     * <p>
     * 适用于：数据被误删、数据不一致、需要刷新为默认种子数据时。
     * 使用 REPLACE INTO，已存在的数据会被覆盖，新数据直接插入。
     * 演示账号禁止执行此操作。
     */
    @Transactional(rollbackFor = Exception.class)
    @PostMapping("/seed")
    public R<InitResultResponse> reseed() {
        if (SecurityUtils.isDemo()) {
            return R.fail(403, "演示账号不支持数据重置操作");
        }
        long startTime = System.currentTimeMillis();

        try {
            log.info("===== [ReSeed] 开始重新导入种子数据 =====");
            int count = executeClasspathSql("sql/wuyu-seed.sql");
            long elapsed = System.currentTimeMillis() - startTime;
            log.info("===== [ReSeed] 完成，{} 条语句，耗时 {}ms =====", count, elapsed);

            InitResultResponse result = InitResultResponse.success(
                    "种子数据已刷新（用户/角色/菜单/关联/配置/字典）",
                    elapsed + "ms");
            result.setStatements(count);
            return R.ok(result);

        } catch (Exception e) {
            log.error("===== [ReSeed] 失败 =====", e);
            return R.fail(500, "种子数据导入失败: " + e.getMessage());
        }
    }

    // ==================== SSE 实时进度 ====================

    /**
     * SSE 端点 —— 逐条执行 SQL 并实时推送进度
     * <p>
     * 用法：GET /api/init/execute?type=database  （建表 + 种子）
     *      GET /api/init/execute?type=seed       （仅种子）
     * <p>
     * 每条语句产生 2 个事件：running → success/error。最后一条事件 done=true。
     * 异步执行（新线程），不阻塞 Tomcat 线程池。
     * 演示账号禁止执行此操作。
     */
    @GetMapping(value = "/execute", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter execute(@RequestParam String type) {
        if (SecurityUtils.isDemo()) {
            SseEmitter emitter = new SseEmitter();
            emitter.completeWithError(new IllegalAccessException("演示账号不支持数据维护操作"));
            return emitter;
        }
        SseEmitter emitter = new SseEmitter(300_000L); // 5 分钟超时

        new Thread(() -> {
            try {
                if ("database".equals(type)) {
                    executeSqlWithProgress("sql/wuyu-schema.sql", "schema", emitter);
                    executeSqlWithProgress("sql/wuyu-seed.sql", "seed", emitter);
                } else {
                    executeSqlWithProgress("sql/wuyu-seed.sql", "seed", emitter);
                }
                emitter.complete();
            } catch (Exception e) {
                log.error("[SSE] 执行异常", e);
                emitter.completeWithError(e);
            }
        }, "sql-sse-executor").start();

        return emitter;
    }

    /**
     * 带进度推送的 SQL 文件执行 —— 复用 preprocessSql 解析，逐条执行并 SSE 推送
     * <p>
     * 与同步端点不同：本条失败不中断，继续执行后续语句。
     */
    private void executeSqlWithProgress(String path, String phase, SseEmitter emitter) throws Exception {
        ClassPathResource resource = new ClassPathResource(path);
        if (!resource.exists()) {
            log.warn("[SSE] SQL 文件不存在: {}", path);
            return;
        }

        String raw = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
        String processed = preprocessSql(raw);
        String[] statements = processed.split(";");

        // 过滤空语句
        java.util.List<String> validStatements = new java.util.ArrayList<>();
        for (String stmt : statements) {
            String trimmed = stmt.trim();
            if (!trimmed.isEmpty()) validStatements.add(trimmed);
        }

        int total = validStatements.size();
        long phaseStart = System.currentTimeMillis();
        ObjectMapper mapper = new ObjectMapper();

        for (int i = 0; i < total; i++) {
            String stmt = validStatements.get(i);
            int idx = i + 1;
            String preview = stmt.length() > 80 ? stmt.substring(0, 80) + "..." : stmt;

            // 1. running 事件
            SqlProgressEvent running = SqlProgressEvent.running(phase, idx, total, preview);
            emitter.send(SseEmitter.event().data(mapper.writeValueAsString(running)));

            // 2. 执行
            long stmtStart = System.currentTimeMillis();
            try {
                jdbcTemplate.execute(stmt);
                long elapsed = System.currentTimeMillis() - stmtStart;
                SqlProgressEvent success = SqlProgressEvent.success(phase, idx, total, preview, elapsed);
                emitter.send(SseEmitter.event().data(mapper.writeValueAsString(success)));
            } catch (Exception ex) {
                long elapsed = System.currentTimeMillis() - stmtStart;
                String errMsg = ex.getMessage();
                if (errMsg != null && errMsg.length() > 200) errMsg = errMsg.substring(0, 200);
                SqlProgressEvent error = SqlProgressEvent.error(phase, idx, total, preview, errMsg, elapsed);
                emitter.send(SseEmitter.event().data(mapper.writeValueAsString(error)));
                log.warn("[SSE] SQL 执行失败 [{}/{}]: {}", idx, total, errMsg);
            }
        }

        // 3. 阶段完成事件
        long phaseElapsed = System.currentTimeMillis() - phaseStart;
        SqlProgressEvent done = SqlProgressEvent.done(phase, total, phaseElapsed);
        emitter.send(SseEmitter.event().data(mapper.writeValueAsString(done)));
    }

    // ==================== SQL 执行引擎（同步端点用） ====================

    /**
     * 读取 classpath 上的 SQL 文件并逐条执行
     * <p>
     * 处理流程：
     * 1. 从 classpath 读取整个文件
     * 2. 移除 USE database 语句（JDBC 连接已绑定数据库）
     * 3. 移除纯注释行（-- 开头）
     * 4. 按 ; 拆分语句并逐条执行
     */
    private int executeClasspathSql(String path) {
        ClassPathResource resource = new ClassPathResource(path);
        if (!resource.exists()) {
            log.warn("[Init] SQL 文件不存在: {}", path);
            return 0;
        }

        try {
            String raw = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
            String processed = preprocessSql(raw);
            String[] statements = processed.split(";");
            int count = 0;
            for (String stmt : statements) {
                String trimmed = stmt.trim();
                if (trimmed.isEmpty()) continue;
                try {
                    jdbcTemplate.execute(trimmed);
                    count++;
                } catch (Exception e) {
                    log.error("[Init] SQL 执行失败 @ {}: {}",
                            trimmed.substring(0, Math.min(100, trimmed.length())), e.getMessage());
                    throw new RuntimeException("SQL执行失败: " + e.getMessage(), e);
                }
            }
            return count;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("读取SQL文件失败: " + path, e);
        }
    }

    /**
     * 预处理 SQL：移除 JDBC 无法执行的语句和纯注释
     */
    private String preprocessSql(String raw) {
        StringBuilder sb = new StringBuilder();
        for (String line : raw.split("\n")) {
            String trimmed = line.trim();
            // 跳过 USE database（JDBC 连接已绑定数据库）
            if (trimmed.toUpperCase().startsWith("USE ")) {
                continue;
            }
            // 跳过纯注释行
            if (trimmed.startsWith("--")) {
                continue;
            }
            sb.append(line).append("\n");
        }
        return sb.toString();
    }
}
