package com.wuyu.common.base;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 实体基类 —— 所有数据库实体继承此类
 * <p>
 * 设计决策：
 * - 逻辑删除字段使用 @TableLogic 注解，MyBatis-Plus自动在CRUD中附加 is_deleted=0 条件
 * - 自动填充字段（createTime/updateTime）由 MyBatisPlusConfig 的 MetaObjectHandler 处理
 * - @JsonIgnore 在序列化时隐藏 isDeleted（前端不需要此字段）
 *
 * 扩展说明：
 * - 子类如需额外审计字段（如租户ID），可在子类中追加，不修改此处
 */
@Data
public abstract class BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 创建者 */
    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新者 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除标记：0=未删除，1=已删除 */
    @TableLogic
    @JsonIgnore
    private Integer isDeleted;
}
