package com.itheima.ball.service;

import com.itheima.ball.common.Constants;
import com.itheima.ball.entity.Coach;
import com.itheima.ball.exception.BusinessException;
import com.itheima.ball.repository.CoachRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 教练服务类.
 * 提供教练相关的业务操作.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CoachService {
    
    private static final String CACHE_COACHES = "coaches";
    
    private final CoachRepository coachRepository;
    
    /**
     * 获取所有可见教练列表（带缓存）.
     * 用于前端展示页面.
     * @return 教练列表
     */
    @Cacheable(value = CACHE_COACHES, key = "'visible'")
    public List<Coach> getVisibleCoaches() {
        log.debug("查询可见教练列表");
        return coachRepository.findByStatusOrderBySortOrderAscIdAsc(0);
    }
    
    /**
     * 获取所有教练列表（管理端使用）.
     * @return 教练列表
     */
    public List<Coach> getAllCoaches() {
        log.debug("查询所有教练列表");
        return coachRepository.findAllByOrderBySortOrderAscIdAsc();
    }
    
    /**
     * 分页查询教练列表.
     * @param pageable 分页参数
     * @return 教练分页数据
     */
    @NonNull
    public Page<Coach> getCoaches(@NonNull final Pageable pageable) {
        return coachRepository.findAll(pageable);
    }
    
    /**
     * 根据状态分页查询.
     * @param status 状态
     * @param pageable 分页参数
     * @return 教练分页数据
     */
    public Page<Coach> getCoachesByStatus(final Integer status, final Pageable pageable) {
        return coachRepository.findByStatus(status, pageable);
    }
    
    /**
     * 根据ID查询教练.
     * @param id 教练ID
     * @return 教练对象
     */
    @NonNull
    public Coach getCoachById(@NonNull final Long id) {
        return coachRepository.findById(id)
                .orElseThrow(() -> new BusinessException(Constants.HTTP_NOT_FOUND, "教练不存在"));
    }
    
    /**
     * 获取可见教练详情（用于前端）.
     * @param id 教练ID
     * @return 教练对象
     */
    public Coach getVisibleCoachById(final Long id) {
        Coach coach = getCoachById(id);
        if (coach.getStatus() != 0) {
            throw new BusinessException(Constants.HTTP_NOT_FOUND, "教练不存在");
        }
        return coach;
    }
    
    /**
     * 创建教练.
     * @param coach 教练信息
     * @return 创建后的教练
     */
    @Transactional
    @CacheEvict(value = CACHE_COACHES, allEntries = true)
    public Coach createCoach(final Coach coach) {
        log.info("创建教练: {}", coach.getName());
        
        // 设置默认值
        if (coach.getStatus() == null) {
            coach.setStatus(0);
        }
        if (coach.getSortOrder() == null) {
            coach.setSortOrder(0);
        }
        
        Coach saved = coachRepository.save(coach);
        log.info("教练创建成功: ID={}", saved.getId());
        return saved;
    }
    
    /**
     * 更新教练信息.
     * @param id 教练ID
     * @param updatedCoach 更新后的教练信息
     * @return 更新后的教练
     */
    @Transactional
    @CacheEvict(value = CACHE_COACHES, allEntries = true)
    public Coach updateCoach(final Long id, final Coach updatedCoach) {
        log.info("更新教练: ID={}", id);
        Coach coach = getCoachById(id);
        
        // 更新字段
        if (updatedCoach.getName() != null) {
            coach.setName(updatedCoach.getName());
        }
        if (updatedCoach.getLevel() != null) {
            coach.setLevel(updatedCoach.getLevel());
        }
        if (updatedCoach.getTagline() != null) {
            coach.setTagline(updatedCoach.getTagline());
        }
        if (updatedCoach.getImage() != null) {
            coach.setImage(updatedCoach.getImage());
        }
        if (updatedCoach.getBio() != null) {
            coach.setBio(updatedCoach.getBio());
        }
        if (updatedCoach.getPrice() != null) {
            coach.setPrice(updatedCoach.getPrice());
        }
        if (updatedCoach.getStatStrength() != null) {
            coach.setStatStrength(updatedCoach.getStatStrength());
        }
        if (updatedCoach.getStatSpeed() != null) {
            coach.setStatSpeed(updatedCoach.getStatSpeed());
        }
        if (updatedCoach.getStatTactics() != null) {
            coach.setStatTactics(updatedCoach.getStatTactics());
        }
        if (updatedCoach.getStatExperience() != null) {
            coach.setStatExperience(updatedCoach.getStatExperience());
        }
        if (updatedCoach.getStatStamina() != null) {
            coach.setStatStamina(updatedCoach.getStatStamina());
        }
        if (updatedCoach.getStatBurst() != null) {
            coach.setStatBurst(updatedCoach.getStatBurst());
        }
        if (updatedCoach.getSpecialties() != null) {
            coach.setSpecialties(updatedCoach.getSpecialties());
        }
        if (updatedCoach.getPhone() != null) {
            coach.setPhone(updatedCoach.getPhone());
        }
        if (updatedCoach.getStatus() != null) {
            coach.setStatus(updatedCoach.getStatus());
        }
        if (updatedCoach.getSortOrder() != null) {
            coach.setSortOrder(updatedCoach.getSortOrder());
        }
        
        Coach saved = coachRepository.save(coach);
        log.info("教练更新成功: ID={}", id);
        return saved;
    }
    
    /**
     * 删除教练.
     * @param id 教练ID
     */
    @Transactional
    @CacheEvict(value = CACHE_COACHES, allEntries = true)
    public void deleteCoach(@NonNull final Long id) {
        log.info("删除教练: ID={}", id);
        if (!coachRepository.existsById(id)) {
            throw new BusinessException(Constants.HTTP_NOT_FOUND, "教练不存在");
        }
        coachRepository.deleteById(id);
        log.info("教练已删除: ID={}", id);
    }
    
    /**
     * 更新教练状态.
     * @param id 教练ID
     * @param status 新状态
     * @return 更新后的教练
     */
    @Transactional
    @CacheEvict(value = CACHE_COACHES, allEntries = true)
    public Coach updateStatus(final Long id, final Integer status) {
        log.info("更新教练状态: ID={}, 状态={}", id, status);
        Coach coach = getCoachById(id);
        coach.setStatus(status);
        return coachRepository.save(coach);
    }
    
    /**
     * 更新教练排序.
     * @param id 教练ID
     * @param sortOrder 排序值
     * @return 更新后的教练
     */
    @Transactional
    @CacheEvict(value = CACHE_COACHES, allEntries = true)
    public Coach updateSortOrder(final Long id, final Integer sortOrder) {
        log.info("更新教练排序: ID={}, 排序={}", id, sortOrder);
        Coach coach = getCoachById(id);
        coach.setSortOrder(sortOrder);
        return coachRepository.save(coach);
    }
    
    /**
     * 统计可见教练数量.
     * @return 数量
     */
    public long countVisibleCoaches() {
        return coachRepository.countByStatus(0);
    }
    
    /**
     * 初始化默认教练数据.
     */
    @Transactional
    @CacheEvict(value = CACHE_COACHES, allEntries = true)
    public void initDefaultCoaches() {
        if (coachRepository.count() == 0) {
            log.info("初始化默认教练数据");
            
            // 教练1
            Coach coach1 = new Coach();
            coach1.setName("Blade Chen");
            coach1.setLevel(99);
            coach1.setTagline("速度是唯一的真理");
            coach1.setImage("https://images.unsplash.com/photo-1534438327276-14e5300c3a48?q=80&w=1470&auto=format&fit=crop");
            coach1.setStatStrength(70);
            coach1.setStatSpeed(95);
            coach1.setStatTactics(60);
            coach1.setStatExperience(80);
            coach1.setStatStamina(85);
            coach1.setStatBurst(90);
            coach1.setPrice(40000);
            coach1.setBio("前国家青年队核心成员。像手术刀一样精准的网前小球，像闪电一样的后场突击。擅长针对性速度训练。");
            coach1.setSortOrder(1);
            coachRepository.save(coach1);
            
            // 教练2
            Coach coach2 = new Coach();
            coach2.setName("Viper Lin");
            coach2.setLevel(85);
            coach2.setTagline("在我的领域，我是主宰");
            coach2.setImage("https://images.unsplash.com/photo-1594381898411-846e7d193883?q=80&w=1287&auto=format&fit=crop");
            coach2.setStatStrength(60);
            coach2.setStatSpeed(80);
            coach2.setStatTactics(95);
            coach2.setStatExperience(70);
            coach2.setStatStamina(75);
            coach2.setStatBurst(60);
            coach2.setPrice(35000);
            coach2.setBio("战术大师。她不教你如何用力，只教你如何用脑。如果你想在球场上掌控雷电，选她没错。");
            coach2.setSortOrder(2);
            coachRepository.save(coach2);
            
            // 教练3
            Coach coach3 = new Coach();
            coach3.setName("Titan Zhang");
            coach3.setLevel(92);
            coach3.setTagline("绝对力量，绝对压制");
            coach3.setImage("https://images.unsplash.com/photo-1583454110551-21f2fa2afe61?q=80&w=1287&auto=format&fit=crop");
            coach3.setStatStrength(98);
            coach3.setStatSpeed(60);
            coach3.setStatTactics(70);
            coach3.setStatExperience(90);
            coach3.setStatStamina(80);
            coach3.setStatBurst(95);
            coach3.setPrice(45000);
            coach3.setBio("一力降十会。如果你想练就一拍杀球定音的本领，Titan 会把你的身体改造成完美的杀球机器。");
            coach3.setSortOrder(3);
            coachRepository.save(coach3);
            
            log.info("默认教练数据初始化完成");
        }
    }
    
    /**
     * 清除缓存.
     */
    @CacheEvict(value = CACHE_COACHES, allEntries = true)
    public void clearCache() {
        log.info("清除教练缓存");
    }
}

