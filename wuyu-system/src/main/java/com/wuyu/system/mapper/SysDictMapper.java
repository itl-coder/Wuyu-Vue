package com.wuyu.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wuyu.system.entity.SysDict;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 字典Mapper
 */
@Mapper
public interface SysDictMapper extends BaseMapper<SysDict> {

    /**
     * 根据字典类型查询所有字典数据
     */
    List<SysDict> selectDictByType(String dictType);

    /**
     * 查询所有字典类型（parent_id=0）
     */
    List<SysDict> selectAllDictTypes();
}
