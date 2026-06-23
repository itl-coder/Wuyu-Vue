package com.wuyu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wuyu.system.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 用户Mapper
 * 所有复杂查询定义在对应的XML文件中：mapper/SysUserMapper.xml
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 根据用户名查询用户（不含逻辑删除的）
     */
    SysUser selectByUsername(String username);

    /**
     * 查询用户拥有的角色Key列表
     */
    List<String> selectRoleKeysByUserId(Long userId);

    /**
     * 查询用户拥有的权限字符串列表
     */
    List<String> selectPermissionsByUserId(Long userId);
}
