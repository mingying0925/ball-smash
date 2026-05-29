package com.itheima.ball.service;

import com.itheima.ball.entity.StringingConfig;
import com.itheima.ball.repository.StringingConfigRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for StringingConfigService
 */
@SpringBootTest
@Transactional
public class StringingConfigServiceTest {

    @Autowired
    private StringingConfigService stringingConfigService;

    @Autowired
    private StringingConfigRepository stringingConfigRepository;

    @Test
    public void testGetConfigValue() {
        String value = stringingConfigService.getConfigValue("non_existent_key");
        assertNull(value);
    }

    @Test
    public void testGetConfigIntValue() {
        stringingConfigRepository.deleteAll();
        StringingConfig config = new StringingConfig();
        config.setConfigKey("test_key");
        config.setConfigValue("123");
        stringingConfigRepository.save(config);

        Integer intValue = stringingConfigService.getConfigIntValue("test_key");
        assertNotNull(intValue);
        assertEquals(123, intValue.intValue());
    }
}