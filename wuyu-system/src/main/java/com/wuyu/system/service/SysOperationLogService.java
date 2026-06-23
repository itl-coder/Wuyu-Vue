package com.wuyu.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wuyu.common.utils.StringUtils;
import com.wuyu.system.entity.SysOperationLog;
import com.wuyu.system.mapper.SysOperationLogMapper;
import org.springframework.stereotype.Service;

/**
 * 操作日志Service
 */
@Service
public class SysOperationLogService {

    private final SysOperationLogMapper operationLogMapper;

    public SysOperationLogService(SysOperationLogMapper operationLogMapper) {
        this.operationLogMapper = operationLogMapper;
    }

    /**
     * 分页查询操作日志
     */
    public Page<SysOperationLog> listOperationLogs(int pageNum, int pageSize,
                                                   String keyword, String module, Integer status) {
        Page<SysOperationLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysOperationLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotEmpty(keyword)) {
            wrapper.and(w -> w
                    .like(SysOperationLog::getOperator, keyword)
                    .or()
                    .like(SysOperationLog::getRequestUrl, keyword));
        }
        if (StringUtils.isNotEmpty(module)) {
            wrapper.eq(SysOperationLog::getModule, module);
        }
        if (status != null) {
            wrapper.eq(SysOperationLog::getStatus, status);
        }
        wrapper.orderByDesc(SysOperationLog::getOperationTime);
        return operationLogMapper.selectPage(page, wrapper);
    }

    /**
     * 保存操作日志
     */
    public void saveOperationLog(SysOperationLog log) {
        operationLogMapper.insert(log);
    }

    /**
     * 清空所有操作日志
     */
    public void cleanOperationLogs() {
        operationLogMapper.delete(new LambdaQueryWrapper<>());
    }
}
