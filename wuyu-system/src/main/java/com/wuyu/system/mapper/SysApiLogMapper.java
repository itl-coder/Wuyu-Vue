package com.wuyu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wuyu.system.entity.SysApiLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 接口访问日志Mapper
 */
@Mapper
public interface SysApiLogMapper extends BaseMapper<SysApiLog> {
}
