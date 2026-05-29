package com.itheima.ball.config;

import com.itheima.ball.entity.Admin;
import com.itheima.ball.entity.Court;
import com.itheima.ball.entity.StringMaterial;
import com.itheima.ball.entity.StringingConfig;
import com.itheima.ball.repository.StringMaterialRepository;
import com.itheima.ball.repository.StringingConfigRepository;
import com.itheima.ball.service.AdminService;
import com.itheima.ball.service.CoachService;
import com.itheima.ball.service.CourtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Component
public class DataInitializer implements ApplicationRunner {
    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);
    @Autowired
    private AdminService adminService;

    @Autowired
    private CourtService courtService;

    @Autowired
    private StringMaterialRepository stringMaterialRepository;

    @Autowired
    private StringingConfigRepository stringingConfigRepository;

    @Autowired
    private CoachService coachService;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 初始化管理员账号
        if (!adminService.existsByUsername("admin")) {
            Admin admin = new Admin();
            admin.setUsername("admin");
            // 警告：默认密码仅用于开发环境，生产环境必须修改
            admin.setPassword("123456");
            adminService.saveAdmin(admin);
            logger.warn("==========================================");
            logger.warn("默认管理员账号已创建: admin/123456");
            logger.warn("警告：生产环境必须立即修改密码！");
            logger.warn("==========================================");
        }

        // 初始化场地（增加到10个场地）
        if (courtService.getAllCourts().size() < 10) {
            // 添加足够的场地，确保至少有10个
            int existingCount = courtService.getAllCourts().size();
            for (int i = existingCount + 1; i <= 10; i++) {
                Court court = new Court();
                court.setName(i + "号场");
                court.setStatus(0);
                courtService.saveCourt(court);
            }
        }

        // 初始化穿线服务线材
        if (stringMaterialRepository.count() == 0) {
            List<StringMaterial> materials = Arrays.asList(
                    createStringMaterial("YONEX BG65", "耐用型，适合初学者", BigDecimal.valueOf(40), 50),
                    createStringMaterial("YONEX BG80", "高弹性，适合进攻型选手", BigDecimal.valueOf(50), 30),
                    createStringMaterial("YONEX BG95", "控球型，综合性能好", BigDecimal.valueOf(45), 40),
                    createStringMaterial("VICTOR VS-660", "耐打线，性价比高", BigDecimal.valueOf(35), 60)
            );
            stringMaterialRepository.saveAll(materials);
        }

        // 初始化穿线服务配置
        if (stringingConfigRepository.count() == 0) {
            List<StringingConfig> configs = Arrays.asList(
                    createStringingConfig("base_service_fee", "20", "基础服务费"),
                    createStringingConfig("rush_service_fee", "15", "加急服务费"),
                    createStringingConfig("delivery_fee", "10", "邮寄服务费"),
                    createStringingConfig("processing_days", "2", "标准处理天数")
            );
            stringingConfigRepository.saveAll(configs);
        }

        // 初始化教练数据
        coachService.initDefaultCoaches();
    }

    private StringMaterial createStringMaterial(String name, String description, BigDecimal price, int stock) {
        StringMaterial material = new StringMaterial();
        material.setName(name);
        material.setDescription(description);
        material.setPrice(price);
        material.setStock(stock);
        material.setStatus("active");
        return material;
    }

    private StringingConfig createStringingConfig(String configKey, String configValue, String description) {
        StringingConfig config = new StringingConfig();
        config.setConfigKey(configKey);
        config.setConfigValue(configValue);
        config.setDescription(description);
        return config;
    }
}