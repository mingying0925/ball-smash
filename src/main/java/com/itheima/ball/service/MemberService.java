package com.itheima.ball.service;

import com.itheima.ball.common.Constants;
import com.itheima.ball.entity.MemberUpgradeRecord;
import com.itheima.ball.entity.User;
import com.itheima.ball.exception.BusinessException;
import com.itheima.ball.repository.MemberUpgradeRecordRepository;
import com.itheima.ball.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class MemberService {

    private final UserRepository userRepository;
    private final MemberUpgradeRecordRepository memberUpgradeRecordRepository;

    @Transactional
    public User upgradeToMember(Long userId, Long operatorId, String operatorName,
                                Integer durationDays, Integer discount, String reason) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        MemberSnapshot oldSnapshot = MemberSnapshot.fromUser(user);

        user.setMemberLevel(1);
        user.setMemberStatus(1);
        user.setMemberDiscount(discount);
        user.setMemberStartTime(LocalDateTime.now());
        user.setMemberEndTime(LocalDateTime.now().plusDays(durationDays));

        User updatedUser = userRepository.save(user);

        saveMemberUpgradeRecord(userId, oldSnapshot, MemberSnapshot.fromUser(updatedUser),
                operatorId, operatorName, reason);

        log.info("用户{}已升级为会员，有效期{}天，折扣率{}", userId, durationDays, discount);
        return updatedUser;
    }

    @Transactional
    public User updateMemberStatus(Long userId, Integer memberStatus,
                                   Long operatorId, String operatorName, String reason) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        MemberSnapshot oldSnapshot = MemberSnapshot.fromUser(user);

        user.setMemberStatus(memberStatus);

        User updatedUser = userRepository.save(user);

        saveMemberUpgradeRecord(userId, oldSnapshot, MemberSnapshot.fromUser(updatedUser),
                operatorId, operatorName, reason);

        log.info("用户{}会员状态已更新为{}", userId, memberStatus);
        return updatedUser;
    }

    @Transactional
    public User updateMemberDiscount(Long userId, Integer discount,
                                     Long operatorId, String operatorName, String reason) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        MemberSnapshot oldSnapshot = MemberSnapshot.fromUser(user);

        user.setMemberDiscount(discount);

        User updatedUser = userRepository.save(user);

        saveMemberUpgradeRecord(userId, oldSnapshot, MemberSnapshot.fromUser(updatedUser),
                operatorId, operatorName, reason);

        log.info("用户{}会员折扣率已更新为{}", userId, discount);
        return updatedUser;
    }

    @Transactional
    public void incrementBookingCount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        int newCount = user.getBookingCount() + 1;
        user.setBookingCount(newCount);

        if (user.getMemberLevel() == 0 && newCount >= Constants.MEMBER_UPGRADE_COUNT) {
            MemberSnapshot oldSnapshot = MemberSnapshot.fromUser(user);

            user.setMemberLevel(1);
            user.setMemberStatus(1);
            user.setMemberDiscount(100);
            user.setMemberStartTime(LocalDateTime.now());
            user.setMemberEndTime(LocalDateTime.now().plusDays(30));

            User savedUser = userRepository.save(user);

            saveMemberUpgradeRecord(userId, oldSnapshot, MemberSnapshot.fromUser(savedUser),
                    0L, "系统", "预约次数达到升级条件自动升级");

            log.info("用户{}预约次数达到{}，自动升级为会员", userId, Constants.MEMBER_UPGRADE_COUNT);
        } else {
            userRepository.save(user);
        }
    }

    public Page<MemberUpgradeRecord> getMemberUpgradeRecords(Long userId, Pageable pageable) {
        return memberUpgradeRecordRepository.findByUserId(userId, pageable);
    }

    @Transactional
    public User checkAndUpdateMemberStatus(User user) {
        if (user.getMemberLevel() == 1 && user.getMemberStatus() == 1) {
            LocalDateTime now = LocalDateTime.now();
            if (user.getMemberEndTime() != null && user.getMemberEndTime().isBefore(now)) {
                MemberSnapshot oldSnapshot = MemberSnapshot.fromUser(user);

                user.setMemberStatus(Constants.MEMBER_STATUS_EXPIRED);
                user.setMemberLevel(Constants.USER_LEVEL_NORMAL);
                user.setMemberDiscount(100);

                User savedUser = userRepository.save(user);

                saveMemberUpgradeRecord(user.getId(), oldSnapshot, MemberSnapshot.fromUser(savedUser),
                        0L, "系统", "会员过期自动降级");

                log.info("用户{}会员已过期，自动降级", user.getId());
                return savedUser;
            }
        }
        return user;
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("用户不存在"));
    }

    private void saveMemberUpgradeRecord(Long userId, MemberSnapshot oldSnapshot,
                                         MemberSnapshot newSnapshot, Long operatorId,
                                         String operatorName, String reason) {
        MemberUpgradeRecord record = new MemberUpgradeRecord();
        record.setUserId(userId);
        record.setOldMemberLevel(oldSnapshot.memberLevel);
        record.setNewMemberLevel(newSnapshot.memberLevel);
        record.setOldMemberStatus(oldSnapshot.memberStatus);
        record.setNewMemberStatus(newSnapshot.memberStatus);
        record.setOldDiscount(oldSnapshot.discount);
        record.setNewDiscount(newSnapshot.discount);
        record.setOperatorId(operatorId);
        record.setOperatorName(operatorName);
        record.setReason(reason);
        memberUpgradeRecordRepository.save(record);
    }

    private record MemberSnapshot(Integer memberLevel, Integer memberStatus, Integer discount) {
        static MemberSnapshot fromUser(User user) {
            return new MemberSnapshot(
                    user.getMemberLevel(),
                    user.getMemberStatus(),
                    user.getMemberDiscount()
            );
        }
    }
}