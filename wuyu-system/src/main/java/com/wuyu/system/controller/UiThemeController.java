package com.wuyu.system.controller;

import com.wuyu.common.annotation.Log;
import com.wuyu.common.result.R;
import com.wuyu.common.utils.SecurityUtils;
import com.wuyu.system.entity.SysUiTheme;
import com.wuyu.system.service.SysUiThemeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * UI 主题控制器
 */
@RestController
@RequestMapping("/api/system/ui-themes")
public class UiThemeController {

    private final SysUiThemeService uiThemeService;

    public UiThemeController(SysUiThemeService uiThemeService) {
        this.uiThemeService = uiThemeService;
    }

    /** 获取所有 UI 主题 */
    @GetMapping
    public R<List<SysUiTheme>> listAll() {
        return R.ok(uiThemeService.listAll());
    }

    /** 根据设计 Key 获取 UI 主题（公开，登录页用） */
    @GetMapping("/key/{designKey}")
    public R<SysUiTheme> getByDesignKey(@PathVariable String designKey) {
        return R.ok(uiThemeService.getByDesignKey(designKey));
    }

    /** 更新 UI 主题（用户自定义） */
    @Log(title = "UI主题", businessType = "UPDATE")
    @PutMapping
    public R<Void> update(@RequestBody SysUiTheme theme) {
        theme.setUpdateBy(SecurityUtils.getUsername());
        uiThemeService.updateTheme(theme);
        return R.ok();
    }

    /** 重置 UI 主题为系统默认 */
    @Log(title = "UI主题", businessType = "DELETE")
    @DeleteMapping("/reset/{designKey}")
    public R<Void> reset(@PathVariable String designKey) {
        uiThemeService.resetTheme(designKey);
        return R.ok();
    }
}
