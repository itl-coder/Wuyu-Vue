package com.wuyu.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wuyu.common.utils.StringUtils;
import com.wuyu.system.entity.SysLoginLog;
import com.wuyu.system.mapper.SysLoginLogMapper;
import org.springframework.stereotype.Service;

/**
 * 登录日志Service
 */
@Service
public class SysLoginLogService {

    private final SysLoginLogMapper loginLogMapper;

    public SysLoginLogService(SysLoginLogMapper loginLogMapper) {
        this.loginLogMapper = loginLogMapper;
    }

    /**
     * 分页查询登录日志
     */
    public Page<SysLoginLog> listLoginLogs(int pageNum, int pageSize, String keyword, Integer status) {
        Page<SysLoginLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysLoginLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotEmpty(keyword)) {
            wrapper.like(SysLoginLog::getUsername, keyword);
        }
        if (status != null) {
            wrapper.eq(SysLoginLog::getStatus, status);
        }
        wrapper.orderByDesc(SysLoginLog::getLoginTime);
        return loginLogMapper.selectPage(page, wrapper);
    }

    /**
     * 保存登录日志
     */
    public void saveLoginLog(SysLoginLog log) {
        loginLogMapper.insert(log);
    }

    /**
     * 清空所有登录日志
     */
    public void cleanLoginLogs() {
        loginLogMapper.delete(new LambdaQueryWrapper<>());
    }
}
