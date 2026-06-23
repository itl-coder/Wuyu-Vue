package com.wuyu.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wuyu.common.exception.BusinessException;
import com.wuyu.common.exception.ErrorCode;
import com.wuyu.system.entity.SysUiTheme;
import com.wuyu.system.mapper.SysUiThemeMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class SysUiThemeService {

    private final SysUiThemeMapper uiThemeMapper;

    public SysUiThemeService(SysUiThemeMapper uiThemeMapper) {
        this.uiThemeMapper = uiThemeMapper;
    }

    /** 根据登录页设计 Key 获取 UI 主题 */
    public SysUiTheme getByDesignKey(String designKey) {
        LambdaQueryWrapper<SysUiTheme> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUiTheme::getDesignKey, designKey);
        return uiThemeMapper.selectOne(wrapper);
    }

    /** 获取所有 UI 主题 */
    public List<SysUiTheme> listAll() {
        return uiThemeMapper.selectList(null);
    }

    /** 更新 UI 主题（用户自定义） */
    public void updateTheme(SysUiTheme theme) {
        SysUiTheme exist = getByDesignKey(theme.getDesignKey());
        if (exist == null) {
            // 新建自定义主题
            theme.setIsSystem(0);
            theme.setId(null);
            uiThemeMapper.insert(theme);
        } else {
            theme.setId(exist.getId());
            uiThemeMapper.updateById(theme);
        }
    }

    /** 重置为系统默认 */
    public void resetTheme(String designKey) {
        SysUiTheme exist = getByDesignKey(designKey);
        if (exist == null) throw new BusinessException(ErrorCode.NOT_FOUND, "主题不存在: " + designKey);
        // 删除用户自定义主题，下次加载时使用硬编码默认值
        if (exist.getIsSystem() == 0) {
            uiThemeMapper.deleteById(exist.getId());
        }
    }
}
