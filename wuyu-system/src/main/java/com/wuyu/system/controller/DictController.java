package com.wuyu.system.controller;

import com.wuyu.common.annotation.Log;
import com.wuyu.common.result.R;
import com.wuyu.system.entity.SysDict;
import com.wuyu.system.service.SysDictService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 字典管理控制器
 */
@RestController
@RequestMapping("/api/system/dicts")
public class DictController {

    private final SysDictService dictService;

    public DictController(SysDictService dictService) {
        this.dictService = dictService;
    }

    /**
     * 查询所有字典类型
     */
    @PreAuthorize("hasAuthority('system:dict:list')")
    @GetMapping("/types")
    public R<List<SysDict>> listTypes() {
        return R.ok(dictService.listDictTypes());
    }

    /**
     * 根据字典类型查询字典数据（供前台下拉框等使用）
     */
    @GetMapping("/data/{dictType}")
    public R<List<SysDict>> getDataByType(@PathVariable String dictType) {
        return R.ok(dictService.getDictByType(dictType));
    }

    /**
     * 查询某类型下的所有子项
     */
    @PreAuthorize("hasAuthority('system:dict:list')")
    @GetMapping("/{parentId}/children")
    public R<List<SysDict>> getChildren(@PathVariable Long parentId) {
        return R.ok(dictService.getDictChildren(parentId));
    }

    @Log(title = "字典管理", businessType = "INSERT")
    @PreAuthorize("hasAuthority('system:dict:add')")
    @PostMapping
    public R<Void> add(@RequestBody SysDict dict) {
        dictService.addDict(dict);
        return R.ok();
    }

    @Log(title = "字典管理", businessType = "UPDATE")
    @PreAuthorize("hasAuthority('system:dict:edit')")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody SysDict dict) {
        dict.setId(id);
        dictService.updateDict(dict);
        return R.ok();
    }

    @Log(title = "字典管理", businessType = "DELETE")
    @PreAuthorize("hasAuthority('system:dict:delete')")
    @DeleteMapping("/{ids}")
    public R<Void> delete(@PathVariable List<Long> ids) {
        dictService.deleteDicts(ids);
        return R.ok();
    }
}
