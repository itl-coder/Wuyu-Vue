package com.wuyu.system.controller;

import com.wuyu.common.annotation.Log;
import com.wuyu.common.result.R;
import com.wuyu.common.utils.SecurityUtils;
import com.wuyu.system.service.SysUserSettingService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户导航设置控制器
 */
@RestController
@RequestMapping("/api/user/settings")
public class UserSettingController {

    private final SysUserSettingService settingService;

    public UserSettingController(SysUserSettingService settingService) {
        this.settingService = settingService;
    }

    /**
     * 获取当前用户的导航设置
     */
    @GetMapping
    public R<Map<String, String>> getUserSettings() {
        Long userId = SecurityUtils.getLoginUser().getUserId();
        return R.ok(settingService.getUserSettings(userId));
    }

    /**
     * 保存当前用户的导航设置
     */
    @Log(title = "用户设置", businessType = "UPDATE")
    @PostMapping
    public R<Void> saveUserSettings(@RequestBody Map<String, String> settings) {
        Long userId = SecurityUtils.getLoginUser().getUserId();
        settingService.saveUserSettings(userId, settings);
        return R.ok();
    }

    /**
     * 重置当前用户的导航设置为默认值
     */
    @Log(title = "用户设置", businessType = "DELETE")
    @DeleteMapping
    public R<Void> resetUserSettings() {
        Long userId = SecurityUtils.getLoginUser().getUserId();
        settingService.resetUserSettings(userId);
        return R.ok();
    }
}
