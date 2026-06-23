package com.wuyu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wuyu.system.entity.SysRoleMenu;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 角色-菜单关联Mapper
 */
@Mapper
public interface SysRoleMenuMapper extends BaseMapper<SysRoleMenu> {

    /**
     * 批量插入角色-菜单关联
     */
    int batchInsert(List<SysRoleMenu> list);

    /**
     * 根据角色ID删除所有关联
     */
    int deleteByRoleId(Long roleId);
}
