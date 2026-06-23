package com.wuyu.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.wuyu.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统配置实体（Key-Value存储）
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_config")
public class SysConfig extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 配置名称（中文描述） */
    private String configName;

    /** 配置键名（唯一） */
    private String configKey;

    /** 配置值 */
    private String configValue;

    /** 默认值（用于一键重置） */
    private String defaultValue;

    /** 配置类型：0=文本, 1=布尔, 2=数字, 3=JSON */
    private Integer configType;

    /** 备注 */
    private String remark;
}
