package com.wuyu.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wuyu.common.annotation.Log;
import com.wuyu.common.result.R;
import com.wuyu.system.entity.SysConfig;
import com.wuyu.system.service.SysConfigService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统配置控制器
 */
@RestController
@RequestMapping("/api/system/configs")
public class ConfigController {

    private final SysConfigService configService;

    public ConfigController(SysConfigService configService) {
        this.configService = configService;
    }

    /**
     * 根据Key查询单个配置值（公开接口，登录页等无需认证的场景使用）
     */
    @GetMapping("/key/{configKey}")
    public R<String> getValueByKey(@PathVariable String configKey) {
        return R.ok(configService.getConfigValueByKey(configKey));
    }

    /**
     * 根据Key更新配置值（导航设置面板快速改色等场景）
     */
    @Log(title = "系统配置", businessType = "UPDATE")
    @PreAuthorize("hasAuthority('system:config:edit')")
    @PutMapping("/key/{configKey}")
    public R<Void> updateValueByKey(@PathVariable String configKey, @RequestBody java.util.Map<String, String> body) {
        configService.updateConfigValueByKey(configKey, body.get("configValue"));
        return R.ok();
    }

    @PreAuthorize("hasAuthority('system:config:list')")
    @GetMapping
    public R<Page<SysConfig>> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                    @RequestParam(defaultValue = "10") Integer pageSize,
                                    @RequestParam(required = false) String keyword) {
        return R.ok(configService.listConfigs(pageNum, pageSize, keyword));
    }

    @Log(title = "系统配置", businessType = "INSERT")
    @PreAuthorize("hasAuthority('system:config:add')")
    @PostMapping
    public R<Void> add(@RequestBody SysConfig config) {
        configService.addConfig(config);
        return R.ok();
    }

    @Log(title = "系统配置", businessType = "UPDATE")
    @PreAuthorize("hasAuthority('system:config:edit')")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody SysConfig config) {
        config.setId(id);
        configService.updateConfig(config);
        return R.ok();
    }

    @Log(title = "系统配置", businessType = "DELETE")
    @PreAuthorize("hasAuthority('system:config:delete')")
    @DeleteMapping("/{ids}")
    public R<Void> delete(@PathVariable List<Long> ids) {
        configService.deleteConfigs(ids);
        return R.ok();
    }

    /**
     * 重置单个配置为默认值
     */
    @Log(title = "系统配置", businessType = "UPDATE")
    @PreAuthorize("hasAuthority('system:config:edit')")
    @PutMapping("/reset/{id}")
    public R<Void> reset(@PathVariable Long id) {
        configService.resetConfig(id);
        return R.ok();
    }

    /**
     * 重置所有配置为默认值
     */
    @Log(title = "系统配置", businessType = "UPDATE")
    @PreAuthorize("hasAuthority('system:config:edit')")
    @PutMapping("/reset-all")
    public R<java.util.Map<String, Object>> resetAll() {
        int count = configService.resetAllConfigs();
        return R.ok(java.util.Map.of("count", count));
    }
}
