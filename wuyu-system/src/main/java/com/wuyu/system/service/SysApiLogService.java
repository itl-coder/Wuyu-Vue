package com.wuyu.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wuyu.common.utils.StringUtils;
import com.wuyu.system.entity.SysApiLog;
import com.wuyu.system.mapper.SysApiLogMapper;
import org.springframework.stereotype.Service;

/**
 * 接口访问日志Service
 */
@Service
public class SysApiLogService {

    private final SysApiLogMapper apiLogMapper;

    public SysApiLogService(SysApiLogMapper apiLogMapper) {
        this.apiLogMapper = apiLogMapper;
    }

    /**
     * 分页查询接口访问日志
     */
    public Page<SysApiLog> listApiLogs(int pageNum, int pageSize,
                                        String keyword, String requestMethod, Integer responseCode) {
        Page<SysApiLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysApiLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotEmpty(keyword)) {
            wrapper.and(w -> w
                    .like(SysApiLog::getRequestUrl, keyword)
                    .or()
                    .like(SysApiLog::getOperator, keyword));
        }
        if (StringUtils.isNotEmpty(requestMethod)) {
            wrapper.eq(SysApiLog::getRequestMethod, requestMethod.toUpperCase());
        }
        if (responseCode != null) {
            wrapper.eq(SysApiLog::getResponseCode, responseCode);
        }
        wrapper.orderByDesc(SysApiLog::getAccessTime);
        return apiLogMapper.selectPage(page, wrapper);
    }

    /**
     * 保存接口访问日志
     */
    public void saveApiLog(SysApiLog log) {
        apiLogMapper.insert(log);
    }

    /**
     * 清空所有接口访问日志
     */
    public void cleanApiLogs() {
        apiLogMapper.delete(new LambdaQueryWrapper<>());
    }
}
