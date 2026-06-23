package com.wuyu.system.controller;

import com.wuyu.common.annotation.Log;
import com.wuyu.common.result.R;
import com.wuyu.system.dto.MenuTreeNode;
import com.wuyu.system.entity.SysMenu;
import com.wuyu.system.service.SysMenuService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜单管理控制器
 */
@RestController
@RequestMapping("/api/system/menus")
public class MenuController {

    private final SysMenuService menuService;

    public MenuController(SysMenuService menuService) {
        this.menuService = menuService;
    }

    /**
     * 查询菜单树（管理页面用，包含所有类型）
     */
    @PreAuthorize("hasAuthority('system:menu:list')")
    @GetMapping("/tree")
    public R<List<MenuTreeNode>> tree() {
        return R.ok(menuService.buildMenuTree());
    }

    /**
     * 查询菜单树（管理页面用，包含 M/C/F 所有类型，树形结构）
     */
    @PreAuthorize("hasAuthority('system:menu:list')")
    @GetMapping
    public R<List<SysMenu>> list() {
        return R.ok(menuService.listAllMenusAsTree());
    }

    /**
     * 根据ID查询菜单
     */
    @PreAuthorize("hasAuthority('system:menu:list')")
    @GetMapping("/{id}")
    public R<SysMenu> getById(@PathVariable Long id) {
        return R.ok(menuService.getMenuById(id));
    }

    /**
     * 新增菜单
     */
    @Log(title = "菜单管理", businessType = "INSERT")
    @PreAuthorize("hasAuthority('system:menu:add')")
    @PostMapping
    public R<Void> add(@RequestBody SysMenu menu) {
        menuService.addMenu(menu);
        return R.ok();
    }

    /**
     * 更新菜单
     */
    @Log(title = "菜单管理", businessType = "UPDATE")
    @PreAuthorize("hasAuthority('system:menu:edit')")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody SysMenu menu) {
        menu.setId(id);
        menuService.updateMenu(menu);
        return R.ok();
    }

    /**
     * 删除菜单
     */
    @Log(title = "菜单管理", businessType = "DELETE")
    @PreAuthorize("hasAuthority('system:menu:delete')")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        menuService.deleteMenu(id);
        return R.ok();
    }
}
