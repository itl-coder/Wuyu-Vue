package com.wuyu.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.wuyu.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统角色实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role")
public class SysRole extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 角色显示名称 */
    private String roleName;

    /** 角色标识（如 admin, user） */
    private String roleKey;

    /** 显示排序 */
    private Integer roleSort;

    /** 状态：0=禁用, 1=启用 */
    private Integer status;

    /** 备注 */
    private String remark;
}
