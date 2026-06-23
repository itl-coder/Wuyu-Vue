package com.wuyu.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wuyu.common.exception.BusinessException;
import com.wuyu.common.exception.ErrorCode;
import com.wuyu.common.utils.SecurityUtils;
import com.wuyu.common.utils.StringUtils;
import com.wuyu.system.entity.SysConfig;
import com.wuyu.system.mapper.SysConfigMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统配置Service
 */
@Slf4j
@Service
public class SysConfigService {

    private final SysConfigMapper configMapper;

    public SysConfigService(SysConfigMapper configMapper) {
        this.configMapper = configMapper;
    }

    /**
     * 分页查询配置列表
     */
    public Page<SysConfig> listConfigs(int pageNum, int pageSize, String keyword) {
        Page<SysConfig> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotEmpty(keyword)) {
            wrapper.and(w -> w
                    .like(SysConfig::getConfigName, keyword)
                    .or()
                    .like(SysConfig::getConfigKey, keyword));
        }
        wrapper.orderByAsc(SysConfig::getCreateTime);
        return configMapper.selectPage(page, wrapper);
    }

    /**
     * 根据配置Key查询配置值
     */
    public String getConfigValueByKey(String configKey) {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysConfig::getConfigKey, configKey);
        SysConfig config = configMapper.selectOne(wrapper);
        return config != null ? config.getConfigValue() : null;
    }

    /**
     * 根据配置Key更新配置值（用于导航设置面板快速修改）
     */
    public void updateConfigValueByKey(String configKey, String configValue) {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysConfig::getConfigKey, configKey);
        SysConfig config = configMapper.selectOne(wrapper);
        if (config == null) throw new BusinessException(ErrorCode.NOT_FOUND, "配置不存在: " + configKey);
        config.setConfigValue(configValue);
        config.setUpdateBy(SecurityUtils.getUsername());
        configMapper.updateById(config);
    }

    /**
     * 新增配置
     */
    public void addConfig(SysConfig config) {
        checkKeyUnique(config.getConfigKey());
        config.setCreateBy(SecurityUtils.getUsername());
        configMapper.insert(config);
    }

    /**
     * 更新配置
     */
    public void updateConfig(SysConfig config) {
        SysConfig exist = configMapper.selectById(config.getId());
        if (exist == null) throw new BusinessException(ErrorCode.NOT_FOUND, "配置不存在");
        if (!exist.getConfigKey().equals(config.getConfigKey())) {
            checkKeyUnique(config.getConfigKey());
        }
        config.setUpdateBy(SecurityUtils.getUsername());
        configMapper.updateById(config);
    }

    /**
     * 删除配置
     */
    public void deleteConfigs(List<Long> ids) {
        configMapper.deleteBatchIds(ids);
    }

    /**
     * 重置单个配置为默认值
     */
    public void resetConfig(Long id) {
        SysConfig config = configMapper.selectById(id);
        if (config == null) throw new BusinessException(ErrorCode.NOT_FOUND, "配置不存在");
        if (config.getDefaultValue() == null) throw new BusinessException(ErrorCode.BAD_REQUEST, "该配置没有默认值");
        config.setConfigValue(config.getDefaultValue());
        config.setUpdateBy(SecurityUtils.getUsername());
        configMapper.updateById(config);
    }

    /**
     * 重置所有配置为默认值
     */
    public int resetAllConfigs() {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNotNull(SysConfig::getDefaultValue);
        List<SysConfig> configs = configMapper.selectList(wrapper);
        int count = 0;
        for (SysConfig config : configs) {
            config.setConfigValue(config.getDefaultValue());
            config.setUpdateBy(SecurityUtils.getUsername());
            configMapper.updateById(config);
            count++;
        }
        return count;
    }

    private void checkKeyUnique(String configKey) {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysConfig::getConfigKey, configKey);
        if (configMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ErrorCode.CONFIG_KEY_EXISTS);
        }
    }
}
