package com.wuyu.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wuyu.common.exception.BusinessException;
import com.wuyu.common.exception.ErrorCode;
import com.wuyu.common.utils.SecurityUtils;
import com.wuyu.system.entity.SysDict;
import com.wuyu.system.mapper.SysDictMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 字典Service
 */
@Slf4j
@Service
public class SysDictService {

    private final SysDictMapper dictMapper;

    public SysDictService(SysDictMapper dictMapper) {
        this.dictMapper = dictMapper;
    }

    /**
     * 查询所有字典类型
     */
    public List<SysDict> listDictTypes() {
        return dictMapper.selectAllDictTypes();
    }

    /**
     * 根据类型查询字典数据
     */
    public List<SysDict> getDictByType(String dictType) {
        return dictMapper.selectDictByType(dictType);
    }

    /**
     * 查询某类型下的所有子项
     */
    public List<SysDict> getDictChildren(Long parentId) {
        LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDict::getParentId, parentId)
               .orderByAsc(SysDict::getDictSort);
        return dictMapper.selectList(wrapper);
    }

    /**
     * 新增字典
     */
    public void addDict(SysDict dict) {
        checkTypeUnique(dict);
        dict.setCreateBy(SecurityUtils.getUsername());
        dictMapper.insert(dict);
    }

    /**
     * 更新字典
     */
    public void updateDict(SysDict dict) {
        dict.setUpdateBy(SecurityUtils.getUsername());
        dictMapper.updateById(dict);
    }

    /**
     * 删除字典
     */
    public void deleteDicts(List<Long> ids) {
        for (Long id : ids) {
            // 如果是字典类型，同时删除子项
            LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysDict::getParentId, id);
            dictMapper.delete(wrapper);
            dictMapper.deleteById(id);
        }
    }

    private void checkTypeUnique(SysDict dict) {
        if (dict.getParentId() == 0 && dict.getDictType() != null) {
            LambdaQueryWrapper<SysDict> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysDict::getDictType, dict.getDictType())
                   .eq(SysDict::getParentId, 0);
            if (dictMapper.selectCount(wrapper) > 0) {
                throw new BusinessException(ErrorCode.DICT_TYPE_EXISTS);
            }
        }
    }
}
