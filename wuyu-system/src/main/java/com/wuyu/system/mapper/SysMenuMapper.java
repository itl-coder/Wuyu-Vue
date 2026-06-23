package com.wuyu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wuyu.system.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 菜单Mapper
 * 所有复杂查询定义在对应的XML文件中：mapper/SysMenuMapper.xml
 */
@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {

    /**
     * 根据用户ID查询该用户拥有的所有菜单（通过角色关联）
     */
    List<SysMenu> selectMenusByUserId(Long userId);

    /**
     * 根据角色ID列表查询菜单
     */
    List<SysMenu> selectMenusByRoleIds(List<Long> roleIds);

    /**
     * 查询所有菜单树（管理员用）
     */
    List<SysMenu> selectAllMenus();
}
