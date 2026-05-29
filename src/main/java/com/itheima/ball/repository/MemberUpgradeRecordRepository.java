package com.itheima.ball.repository;

import com.itheima.ball.entity.MemberUpgradeRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 会员升级记录仓库接口.
 */
public interface MemberUpgradeRecordRepository extends JpaRepository<MemberUpgradeRecord, Long> {

    /**
     * 根据用户ID查询会员升级记录.
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 会员升级记录列表
     */
    Page<MemberUpgradeRecord> findByUserId(Long userId, Pageable pageable);
}