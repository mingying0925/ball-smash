package com.itheima.ball.service;

import com.itheima.ball.entity.StringingConfig;
import com.itheima.ball.repository.StringingConfigRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * 穿线服务配置服务实现.
 */
@Service
public class StringingConfigService {
    @Autowired
    private StringingConfigRepository stringingConfigRepository;

    /**
     * 根据配置键获取配置值（带缓存）.
     * @param configKey 配置键
     * @return 配置值
     */
    @Cacheable(value = "stringingConfigs", key = "#configKey")
    public String getConfigValue(String configKey) {
        StringingConfig config = stringingConfigRepository.findByConfigKey(configKey);
        return config != null ? config.getConfigValue() : null;
    }

    /**
     * 根据配置键获取配置值（数字类型）
     */
    public Integer getConfigIntValue(String configKey) {
        String value = getConfigValue(configKey);
        return value != null ? Integer.parseInt(value) : null;
    }
}