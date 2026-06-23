package com.wuyu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wuyu.system.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 角色Mapper
 */
@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {

    /**
     * 根据用户ID查询该用户的角色列表
     */
    List<SysRole> selectRolesByUserId(Long userId);
}
