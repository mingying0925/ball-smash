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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.List;

@Component
public class DataInitializer implements ApplicationRunner {
    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final AdminService adminService;
    private final CourtService courtService;
    private final StringMaterialRepository stringMaterialRepository;
    private final StringingConfigRepository stringingConfigRepository;
    private final CoachService coachService;
    private final BCryptPasswordEncoder passwordEncoder;

    @Value("${app.admin.initial-password:}")
    private String adminInitialPassword;

    @Value("${spring.profiles.active:default}")
    private String activeProfile;

    private static final String PASSWORD_CHARS =
            "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789!@#$%^&*";
    private static final SecureRandom RANDOM = new SecureRandom();

    public DataInitializer(AdminService adminService,
                           CourtService courtService,
                           StringMaterialRepository stringMaterialRepository,
                           StringingConfigRepository stringingConfigRepository,
                           CoachService coachService,
                           BCryptPasswordEncoder passwordEncoder) {
        this.adminService = adminService;
        this.courtService = courtService;
        this.stringMaterialRepository = stringMaterialRepository;
        this.stringingConfigRepository = stringingConfigRepository;
        this.coachService = coachService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        initAdmin();

        // 初始化场地（增加到10个场地）
        if (courtService.getAllCourts().size() < 10) {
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

    /**
     * 初始化管理员账号.
     * 优先使用配置项 app.admin.initial-password；未配置则随机生成 16 位强密码并打印日志.
     */
    private void initAdmin() {
        if (adminService.existsByUsername("admin")) {
            return;
        }

        String rawPassword;
        boolean fromConfig = StringUtils.hasText(adminInitialPassword);

        if (fromConfig) {
            rawPassword = adminInitialPassword;
        } else {
            rawPassword = generateRandomPassword(16);
        }

        Admin admin = new Admin();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode(rawPassword));
        adminService.saveAdmin(admin);

        if (fromConfig) {
            logger.warn("==========================================");
            logger.warn("默认管理员账号已创建: admin");
            logger.warn("密码来源: 配置文件 app.admin.initial-password");
            logger.warn("警告：生产环境请通过环境变量 APP_ADMIN_INITIAL_PASSWORD 注入强密码！");
            logger.warn("==========================================");
        } else {
            logger.warn("==========================================");
            logger.warn("默认管理员账号已创建: admin");
            logger.warn("初始密码 (随机生成，请立即记录并修改): {}", rawPassword);
            logger.warn("环境: {}", activeProfile);
            logger.warn("==========================================");
        }
    }

    /**
     * 生成包含大小写字母、数字、符号的强密码.
     * @param length 密码长度
     * @return 随机密码
     */
    private String generateRandomPassword(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(PASSWORD_CHARS.charAt(RANDOM.nextInt(PASSWORD_CHARS.length())));
        }
        return sb.toString();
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
