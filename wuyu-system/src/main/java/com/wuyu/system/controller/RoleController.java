package com.wuyu.system.controller;

import com.wuyu.common.annotation.Log;
import com.wuyu.common.result.R;
import com.wuyu.system.entity.SysRole;
import com.wuyu.system.service.SysRoleService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 角色管理控制器
 */
@RestController
@RequestMapping("/api/system/roles")
public class RoleController {

    private final SysRoleService roleService;

    public RoleController(SysRoleService roleService) {
        this.roleService = roleService;
    }

    /**
     * 查询所有角色
     */
    @PreAuthorize("hasAuthority('system:role:list')")
    @GetMapping
    public R<List<SysRole>> list() {
        return R.ok(roleService.listRoles());
    }

    /**
     * 根据ID查询角色
     */
    @PreAuthorize("hasAuthority('system:role:list')")
    @GetMapping("/{id}")
    public R<SysRole> getById(@PathVariable Long id) {
        return R.ok(roleService.getRoleById(id));
    }

    /**
     * 新增角色
     */
    @Log(title = "角色管理", businessType = "INSERT")
    @PreAuthorize("hasAuthority('system:role:add')")
    @PostMapping
    public R<Void> add(@RequestBody SysRole role) {
        roleService.addRole(role);
        return R.ok();
    }

    /**
     * 更新角色
     */
    @Log(title = "角色管理", businessType = "UPDATE")
    @PreAuthorize("hasAuthority('system:role:edit')")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody SysRole role) {
        role.setId(id);
        roleService.updateRole(role);
        return R.ok();
    }

    /**
     * 删除角色
     */
    @Log(title = "角色管理", businessType = "DELETE")
    @PreAuthorize("hasAuthority('system:role:delete')")
    @DeleteMapping("/{ids}")
    public R<Void> delete(@PathVariable List<Long> ids) {
        roleService.deleteRoles(ids);
        return R.ok();
    }

    /**
     * 为角色分配菜单权限
     */
    @Log(title = "角色管理", businessType = "UPDATE")
    @PreAuthorize("hasAuthority('system:role:edit')")
    @PutMapping("/{id}/menus")
    public R<Void> assignMenus(@PathVariable Long id, @RequestBody Map<String, List<Long>> body) {
        roleService.assignMenus(id, body.get("menuIds"));
        return R.ok();
    }

    /**
     * 查询角色的菜单ID列表
     */
    @PreAuthorize("hasAuthority('system:role:list')")
    @GetMapping("/{id}/menus")
    public R<List<Long>> getRoleMenuIds(@PathVariable Long id) {
        return R.ok(roleService.getRoleMenuIds(id));
    }
}
