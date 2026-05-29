package com.itheima.ball.repository;

import com.itheima.ball.entity.StringingConfig;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 穿线服务配置仓库接口.
 */
public interface StringingConfigRepository extends JpaRepository<StringingConfig, Long> {
    /**
     * 根据配置键查询配置.
     */
    StringingConfig findByConfigKey(String configKey);
}