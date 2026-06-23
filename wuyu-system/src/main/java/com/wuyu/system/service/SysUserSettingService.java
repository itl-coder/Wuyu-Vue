package com.wuyu.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wuyu.system.entity.SysUserSetting;
import com.wuyu.system.mapper.SysUserSettingMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户导航设置Service
 */
@Slf4j
@Service
public class SysUserSettingService {

    private final SysUserSettingMapper settingMapper;

    public SysUserSettingService(SysUserSettingMapper settingMapper) {
        this.settingMapper = settingMapper;
    }

    /**
     * 获取用户的所有设置（返回 Map<key, value>）
     */
    public Map<String, String> getUserSettings(Long userId) {
        LambdaQueryWrapper<SysUserSetting> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUserSetting::getUserId, userId);
        List<SysUserSetting> list = settingMapper.selectList(wrapper);
        Map<String, String> map = new HashMap<>();
        for (SysUserSetting s : list) {
            map.put(s.getSettingKey(), s.getSettingValue());
        }
        return map;
    }

    /**
     * 批量保存用户设置（不存在则插入，存在则更新）
     */
    @Transactional
    public void saveUserSettings(Long userId, Map<String, String> settings) {
        for (Map.Entry<String, String> entry : settings.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            // 查询是否存在
            LambdaQueryWrapper<SysUserSetting> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysUserSetting::getUserId, userId)
                   .eq(SysUserSetting::getSettingKey, key);
            SysUserSetting exist = settingMapper.selectOne(wrapper);
            if (exist != null) {
                exist.setSettingValue(value);
                settingMapper.updateById(exist);
            } else {
                SysUserSetting s = new SysUserSetting();
                s.setUserId(userId);
                s.setSettingKey(key);
                s.setSettingValue(value);
                settingMapper.insert(s);
            }
        }
    }

    /**
     * 重置用户设置为默认值（删除所有记录）
     */
    @Transactional
    public void resetUserSettings(Long userId) {
        LambdaQueryWrapper<SysUserSetting> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUserSetting::getUserId, userId);
        settingMapper.delete(wrapper);
    }
}
