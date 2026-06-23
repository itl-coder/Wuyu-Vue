package com.wuyu.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * UI 主题配置 — sys_ui_theme 表
 * <p>
 * 每个登录页设计对应一套页面元素风格（圆角/字体/阴影/输入框）。
 * 切换登录页风格时自动应用匹配的 UI 主题。
 */
@Data
@NoArgsConstructor
@TableName("sys_ui_theme")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SysUiTheme {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 登录页设计 Key（default/neon/cyber...） */
    private String designKey;

    /** 圆角风格: sharp(直角) / rounded(圆角) / pill(胶囊) */
    private String borderRadius;

    /** 字体风格: sans(无衬线) / serif(衬线) / mono(等宽) */
    private String fontFamily;

    /** 阴影风格: flat(无阴影) / subtle(微妙) / elevated(高浮) */
    private String shadowStyle;

    /** 输入框风格: outline(边框) / filled(填充) / underline(下划线) */
    private String inputStyle;

    /** 系统内置: 1=内置(不可删) / 0=用户自定义 */
    private Integer isSystem;

    @TableField(fill = FieldFill.INSERT)
    private String createBy;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.UPDATE)
    private String updateBy;

    @TableField(fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;
}
