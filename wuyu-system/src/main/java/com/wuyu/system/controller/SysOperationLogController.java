package com.wuyu.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wuyu.common.annotation.Log;
import com.wuyu.common.result.R;
import com.wuyu.system.entity.SysOperationLog;
import com.wuyu.system.service.SysOperationLogService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 操作日志控制器
 */
@RestController
@RequestMapping("/api/system/operation-logs")
public class SysOperationLogController {

    private final SysOperationLogService operationLogService;

    public SysOperationLogController(SysOperationLogService operationLogService) {
        this.operationLogService = operationLogService;
    }

    /**
     * 分页查询操作日志
     */
    @PreAuthorize("hasAuthority('system:log:list')")
    @GetMapping
    public R<Page<SysOperationLog>> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                          @RequestParam(defaultValue = "10") Integer pageSize,
                                          @RequestParam(required = false) String keyword,
                                          @RequestParam(required = false) String module,
                                          @RequestParam(required = false) Integer status) {
        return R.ok(operationLogService.listOperationLogs(pageNum, pageSize, keyword, module, status));
    }

    /**
     * 清空操作日志
     */
    @Log(title = "操作日志", businessType = "DELETE")
    @PreAuthorize("hasAuthority('system:operation-log:delete')")
    @DeleteMapping("/clean")
    public R<Void> clean() {
        operationLogService.cleanOperationLogs();
        return R.ok();
    }
}
