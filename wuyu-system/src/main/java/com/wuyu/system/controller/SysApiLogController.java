package com.wuyu.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wuyu.common.annotation.Log;
import com.wuyu.common.result.R;
import com.wuyu.system.entity.SysApiLog;
import com.wuyu.system.service.SysApiLogService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 接口访问日志控制器
 */
@RestController
@RequestMapping("/api/system/api-logs")
public class SysApiLogController {

    private final SysApiLogService apiLogService;

    public SysApiLogController(SysApiLogService apiLogService) {
        this.apiLogService = apiLogService;
    }

    /**
     * 分页查询接口访问日志
     */
    @PreAuthorize("hasAuthority('system:log:list')")
    @GetMapping
    public R<Page<SysApiLog>> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                    @RequestParam(defaultValue = "10") Integer pageSize,
                                    @RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) String requestMethod,
                                    @RequestParam(required = false) Integer responseCode) {
        return R.ok(apiLogService.listApiLogs(pageNum, pageSize, keyword, requestMethod, responseCode));
    }

    /**
     * 清空接口访问日志
     */
    @Log(title = "接口日志", businessType = "DELETE")
    @PreAuthorize("hasAuthority('system:api-log:delete')")
    @DeleteMapping("/clean")
    public R<Void> clean() {
        apiLogService.cleanApiLogs();
        return R.ok();
    }
}
