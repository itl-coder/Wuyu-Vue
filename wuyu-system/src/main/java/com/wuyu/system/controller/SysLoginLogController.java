package com.wuyu.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wuyu.common.annotation.Log;
import com.wuyu.common.result.R;
import com.wuyu.system.entity.SysLoginLog;
import com.wuyu.system.service.SysLoginLogService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 登录日志控制器
 */
@RestController
@RequestMapping("/api/system/login-logs")
public class SysLoginLogController {

    private final SysLoginLogService loginLogService;

    public SysLoginLogController(SysLoginLogService loginLogService) {
        this.loginLogService = loginLogService;
    }

    /**
     * 分页查询登录日志
     */
    @PreAuthorize("hasAuthority('system:log:list')")
    @GetMapping
    public R<Page<SysLoginLog>> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                      @RequestParam(defaultValue = "10") Integer pageSize,
                                      @RequestParam(required = false) String keyword,
                                      @RequestParam(required = false) Integer status) {
        return R.ok(loginLogService.listLoginLogs(pageNum, pageSize, keyword, status));
    }

    /**
     * 清空登录日志
     */
    @Log(title = "登录日志", businessType = "DELETE")
    @PreAuthorize("hasAuthority('system:login-log:delete')")
    @DeleteMapping("/clean")
    public R<Void> clean() {
        loginLogService.cleanLoginLogs();
        return R.ok();
    }
}
