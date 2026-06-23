package com.wuyu.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.wuyu.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统用户实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 登录用户名（唯一） */
    private String username;

    /** BCrypt加密密码 */
    private String password;

    /** 显示昵称 */
    private String nickname;

    /** 邮箱 */
    private String email;

    /** 手机号 */
    private String phone;

    /** 头像URL */
    private String avatar;

    /** 状态：0=禁用, 1=启用 */
    private Integer status;

    /** 性别：0=男, 1=女, 2=未知 */
    private Integer gender;

    /** 备注 */
    private String remark;

    /** 最后登录IP */
    private String lastLoginIp;

    /** 最后登录时间 */
    private java.time.LocalDateTime lastLoginAt;
}
