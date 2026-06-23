package com.wuyu.system.dto;

import com.wuyu.system.entity.SysUser;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;

/**
 * 当前用户信息响应DTO（登录后前端获取）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoResponse {

    /** 用户基本信息 */
    private SysUser user;

    /** 角色Key列表 */
    private Set<String> roles;

    /** 权限字符串列表 */
    private Set<String> permissions;
}
