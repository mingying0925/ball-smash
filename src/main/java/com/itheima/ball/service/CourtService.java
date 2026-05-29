package com.itheima.ball.service;

import com.itheima.ball.common.Constants;
import com.itheima.ball.entity.Court;
import com.itheima.ball.exception.BusinessException;
import com.itheima.ball.repository.CourtRepository;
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
 * 场地服务类.
 * 提供场地相关的业务操作.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CourtService {
    
    private final CourtRepository courtRepository;

    /**
     * 获取所有场地列表（带缓存）.
     * 场地信息变化不频繁，适合缓存.
     * @return 场地列表
     */
    @Cacheable(value = Constants.CACHE_COURTS, key = "'all'")
    public List<Court> getAllCourts() {
        log.debug("从数据库加载场地列表");
        return courtRepository.findAll();
    }
    
    /**
     * 获取可用场地列表.
     * @return 可用场地列表
     */
    @Cacheable(value = Constants.CACHE_COURTS, key = "'available'")
    public List<Court> getAvailableCourts() {
        log.debug("查询可用场地列表");
        return courtRepository.findByStatus(Constants.COURT_STATUS_AVAILABLE);
    }
    
    /**
     * 分页查询场地列表.
     * @param pageable 分页参数
     * @return 场地分页数据
     */
    @NonNull
    public Page<Court> getCourts(@NonNull final Pageable pageable) {
        return courtRepository.findAll(pageable);
    }

    /**
     * 根据ID查询场地.
     * @param id 场地ID
     * @return 场地对象
     */
    @NonNull
    public Court getCourtById(@NonNull final Long id) {
        return courtRepository.findById(id)
                .orElseThrow(() -> new BusinessException(Constants.HTTP_NOT_FOUND, "场地不存在"));
    }

    /**
     * 更新场地状态.
     * @param id 场地ID
     * @param status 新状态
     * @return 更新后的场地
     */
    @Transactional
    @CacheEvict(value = Constants.CACHE_COURTS, allEntries = true)
    @NonNull
    public Court updateCourtStatus(@NonNull final Long id, final Integer status) {
        log.info("更新场地状态: ID={}, 状态={}", id, status);
        Court court = getCourtById(id);
        court.setStatus(status);
        Court saved = courtRepository.save(court);
        log.info("场地状态更新成功: ID={}", id);
        return saved;
    }

    /**
     * 保存场地.
     * @param court 场地对象
     * @return 保存后的场地
     */
    @Transactional
    @CacheEvict(value = Constants.CACHE_COURTS, allEntries = true)
    public Court saveCourt(final Court court) {
        log.info("保存场地: {}", court.getName());
        return courtRepository.save(court);
    }
    
    /**
     * 删除场地.
     * @param id 场地ID
     */
    @Transactional
    @CacheEvict(value = Constants.CACHE_COURTS, allEntries = true)
    public void deleteCourt(@NonNull final Long id) {
        log.info("删除场地: ID={}", id);
        if (!courtRepository.existsById(id)) {
            throw new BusinessException(Constants.HTTP_NOT_FOUND, "场地不存在");
        }
        courtRepository.deleteById(id);
        log.info("场地已删除: ID={}", id);
    }

    /**
     * 初始化场地数据.
     * 如果数据库中没有场地数据，则创建默认场地.
     */
    @Transactional
    public void initCourts() {
        if (courtRepository.count() == 0) {
            log.info("初始化场地数据");
            for (int i = 1; i <= 5; i++) {
                Court court = new Court();
                court.setName(i + "号场");
                court.setStatus(Constants.COURT_STATUS_AVAILABLE);
                courtRepository.save(court);
            }
            log.info("场地数据初始化完成");
        }
    }
    
    /**
     * 检查场地是否可用.
     * @param id 场地ID
     * @return 是否可用
     */
    public boolean isCourtAvailable(final Long id) {
        Court court = getCourtById(id);
        return court.getStatus() == Constants.COURT_STATUS_AVAILABLE;
    }
    
    /**
     * 清除场地缓存.
     */
    @CacheEvict(value = Constants.CACHE_COURTS, allEntries = true)
    public void clearCache() {
        log.info("清除场地缓存");
    }
}