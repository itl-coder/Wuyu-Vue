package com.wuyu.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wuyu.common.annotation.Log;
import com.wuyu.common.result.R;
import com.wuyu.system.entity.SysUser;
import com.wuyu.system.service.SysUserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理控制器
 */
@RestController
@RequestMapping("/api/system/users")
public class UserController {

    private final SysUserService userService;

    public UserController(SysUserService userService) {
        this.userService = userService;
    }

    /**
     * 分页查询用户列表
     */
    @PreAuthorize("hasAuthority('system:user:list')")
    @GetMapping
    public R<Page<SysUser>> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                  @RequestParam(defaultValue = "10") Integer pageSize,
                                  @RequestParam(required = false) String keyword) {
        return R.ok(userService.listUsers(pageNum, pageSize, keyword));
    }

    /**
     * 根据ID查询用户
     */
    @PreAuthorize("hasAuthority('system:user:list')")
    @GetMapping("/{id}")
    public R<SysUser> getById(@PathVariable Long id) {
        return R.ok(userService.getUserById(id));
    }

    /**
     * 新增用户
     */
    @Log(title = "用户管理", businessType = "INSERT")
    @PreAuthorize("hasAuthority('system:user:add')")
    @PostMapping
    public R<Void> add(@RequestBody SysUser user) {
        userService.addUser(user);
        return R.ok();
    }

    /**
     * 更新用户
     */
    @Log(title = "用户管理", businessType = "UPDATE")
    @PreAuthorize("hasAuthority('system:user:edit')")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody SysUser user) {
        user.setId(id);
        userService.updateUser(user);
        return R.ok();
    }

    /**
     * 删除用户（批量）
     */
    @Log(title = "用户管理", businessType = "DELETE")
    @PreAuthorize("hasAuthority('system:user:delete')")
    @DeleteMapping("/{ids}")
    public R<Void> delete(@PathVariable List<Long> ids) {
        userService.deleteUsers(ids);
        return R.ok();
    }

    /**
     * 重置用户密码
     */
    @Log(title = "用户管理", businessType = "UPDATE")
    @PreAuthorize("hasAuthority('system:user:edit')")
    @PutMapping("/{id}/reset-password")
    public R<Void> resetPassword(@PathVariable Long id, @RequestParam String password) {
        userService.resetPassword(id, password);
        return R.ok();
    }
}
