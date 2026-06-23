package com.wuyu.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.wuyu.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统字典实体
 * <p>
 * 通过 parent_id 实现字典类型和字典数据在同一张表：
 * - parent_id=0 → 字典类型（如"用户性别"）
 * - parent_id>0 → 字典数据（如"男/0"、"女/1"）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dict")
public class SysDict extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 父ID：0=字典类型, 非0=字典数据 */
    private Long parentId;

    /** 字典标签（如"男"） */
    private String dictName;

    /** 字典类型Key（仅字典类型有值，如 sys_user_gender） */
    private String dictType;

    /** 字典值（仅字典数据有值，如 0） */
    private String dictValue;

    /** 排序 */
    private Integer dictSort;

    /** CSS样式类（用于Element Plus Tag组件） */
    private String cssClass;

    /** 状态：0=禁用, 1=启用 */
    private Integer status;

    /** 备注 */
    private String remark;
}
