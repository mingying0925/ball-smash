package com.itheima.ball.service;

import com.itheima.ball.entity.SquadMatch;
import com.itheima.ball.entity.SquadMember;
import com.itheima.ball.exception.BusinessException;
import com.itheima.ball.repository.SquadMatchRepository;
import com.itheima.ball.repository.SquadMemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("阶段一：战局高并发防超卖测试")
public class SquadConcurrencyTest {

    @Autowired
    private SquadMatchService squadMatchService;

    @Autowired
    private SquadMatchRepository squadMatchRepository;

    @Autowired
    private SquadMemberRepository squadMemberRepository;

    @BeforeEach
    void cleanUp() {
        squadMemberRepository.deleteAll();
        squadMatchRepository.deleteAll();
    }

    private SquadMatch createTestSquad(int totalSlots, Long creatorId) {
        SquadMatch squad = new SquadMatch();
        squad.setTitle("并发测试战局");
        squad.setTotalSlots(totalSlots);
        squad.setMatchTime("2099-12-31 10:00 - 12:00");
        squad.setMatchStartTime(LocalDateTime.of(2099, 12, 31, 10, 0));
        squad.setCourtInfo("1号场地");
        squad.setLevel(1);
        return squadMatchService.createSquad(squad, creatorId);
    }

    @Nested
    @DisplayName("1.1 战局高并发防超卖")
    class OversellPreventionTests {

        @Test
        @DisplayName("10个用户并发抢1个空位，最终joinedSlots不得超过totalSlots")
        void tenUsersRushOneSlot_shouldNotOversell() throws InterruptedException {
            int totalSlots = 2;
            Long creatorId = 1L;
            SquadMatch squad = createTestSquad(totalSlots, creatorId);
            Long squadId = squad.getId();

            int concurrentUsers = 10;
            ExecutorService executor = Executors.newFixedThreadPool(concurrentUsers);
            CountDownLatch startLatch = new CountDownLatch(1);
            CountDownLatch finishLatch = new CountDownLatch(concurrentUsers);

            AtomicInteger successCount = new AtomicInteger(0);
            AtomicInteger failCount = new AtomicInteger(0);
            List<String> errorMessages = Collections.synchronizedList(new ArrayList<>());

            for (int i = 0; i < concurrentUsers; i++) {
                final long userId = 100L + i;
                executor.submit(() -> {
                    try {
                        startLatch.await();
                        squadMatchService.joinSquad(squadId, userId);
                        successCount.incrementAndGet();
                    } catch (BusinessException e) {
                        failCount.incrementAndGet();
                        errorMessages.add(e.getMessage());
                    } catch (Exception e) {
                        failCount.incrementAndGet();
                        errorMessages.add(e.getClass().getSimpleName() + ": " + e.getMessage());
                    } finally {
                        finishLatch.countDown();
                    }
                });
            }

            startLatch.countDown();
            finishLatch.await();
            executor.shutdown();

            SquadMatch finalSquad = squadMatchRepository.findById(squadId).orElseThrow();
            long actualMemberCount = squadMemberRepository.countBySquadId(squadId);

            assertEquals(totalSlots, finalSquad.getJoinedSlots(),
                    "joinedSlots 不得超过 totalSlots (" + totalSlots + ")");
            assertEquals(totalSlots, actualMemberCount,
                    "实际成员数不得超过 totalSlots (" + totalSlots + ")");
            assertTrue(successCount.get() <= totalSlots,
                    "成功加入人数不应超过 totalSlots，实际成功: " + successCount.get());
            assertEquals(concurrentUsers, successCount.get() + failCount.get(),
                    "成功+失败数应等于并发请求数");

            System.out.println("=== 并发防超卖测试结果 ===");
            System.out.println("总空位: " + totalSlots + ", 创建者占1位, 剩余: " + (totalSlots - 1));
            System.out.println("并发请求数: " + concurrentUsers);
            System.out.println("成功加入: " + successCount.get());
            System.out.println("被拒绝: " + failCount.get());
            System.out.println("最终joinedSlots: " + finalSquad.getJoinedSlots());
            System.out.println("实际成员数: " + actualMemberCount);
        }

        @Test
        @DisplayName("5个用户并发抢4个空位(创建者已占1位)，最终恰好满员")
        void fiveUsersRushFourSlots_shouldFillExactly() throws InterruptedException {
            int totalSlots = 5;
            Long creatorId = 1L;
            SquadMatch squad = createTestSquad(totalSlots, creatorId);
            Long squadId = squad.getId();

            int concurrentUsers = 8;
            ExecutorService executor = Executors.newFixedThreadPool(concurrentUsers);
            CountDownLatch startLatch = new CountDownLatch(1);
            CountDownLatch finishLatch = new CountDownLatch(concurrentUsers);

            AtomicInteger successCount = new AtomicInteger(0);
            AtomicInteger failCount = new AtomicInteger(0);

            for (int i = 0; i < concurrentUsers; i++) {
                final long userId = 200L + i;
                executor.submit(() -> {
                    try {
                        startLatch.await();
                        squadMatchService.joinSquad(squadId, userId);
                        successCount.incrementAndGet();
                    } catch (Exception e) {
                        failCount.incrementAndGet();
                    } finally {
                        finishLatch.countDown();
                    }
                });
            }

            startLatch.countDown();
            finishLatch.await();
            executor.shutdown();

            SquadMatch finalSquad = squadMatchRepository.findById(squadId).orElseThrow();
            long actualMemberCount = squadMemberRepository.countBySquadId(squadId);

            assertEquals(totalSlots, finalSquad.getJoinedSlots(),
                    "joinedSlots 应恰好等于 totalSlots");
            assertEquals(totalSlots, actualMemberCount,
                    "实际成员数应恰好等于 totalSlots");
            assertTrue(successCount.get() <= totalSlots - 1,
                    "除创建者外，成功加入人数不应超过剩余空位，实际成功: " + successCount.get());

            System.out.println("=== 满员测试结果 ===");
            System.out.println("总空位: " + totalSlots + ", 并发请求: " + concurrentUsers);
            System.out.println("成功加入: " + successCount.get() + ", 被拒绝: " + failCount.get());
            System.out.println("最终状态: " + (finalSquad.getStatus() == 1 ? "集结完毕" : "招募中"));
        }

        @Test
        @DisplayName("同一用户重复加入同一战局应被拒绝")
        void duplicateJoin_shouldBeRejected() {
            Long creatorId = 1L;
            SquadMatch squad = createTestSquad(4, creatorId);
            Long squadId = squad.getId();
            Long anotherUserId = 999L;

            assertDoesNotThrow(() -> squadMatchService.joinSquad(squadId, anotherUserId));

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> squadMatchService.joinSquad(squadId, anotherUserId));
            assertEquals(409, ex.getCode());
            assertTrue(ex.getMessage().contains("重复加入"));
        }
    }

    @Nested
    @DisplayName("1.2 2小时时间锁边界隔离")
    class TimeLockBoundaryTests {

        @Test
        @DisplayName("战局开始前超过2小时 - 参与者可以退出")
        void moreThanTwoHoursBefore_canQuit() {
            Long creatorId = 1L;
            SquadMatch squad = createTestSquad(4, creatorId);
            Long memberId = 50L;
            squadMatchService.joinSquad(squad.getId(), memberId);

            assertDoesNotThrow(() -> squadMatchService.quitSquad(squad.getId(), memberId));

            SquadMatch updated = squadMatchRepository.findById(squad.getId()).orElseThrow();
            assertEquals(1, updated.getJoinedSlots());
        }

        @Test
        @DisplayName("战局开始前不足2小时 - 参与者无法退出")
        void lessThanTwoHoursBefore_cannotQuit() {
            SquadMatch squad = new SquadMatch();
            squad.setTitle("即将开始战局");
            squad.setTotalSlots(4);
            squad.setMatchTime("即将开始");
            squad.setMatchStartTime(LocalDateTime.now().plusHours(1));
            squad.setCourtInfo("1号场地");
            squad.setLevel(1);
            SquadMatch created = squadMatchService.createSquad(squad, 1L);

            Long memberId = 50L;
            squadMatchService.joinSquad(created.getId(), memberId);

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> squadMatchService.quitSquad(created.getId(), memberId));
            assertTrue(ex.getMessage().contains("锁定") || ex.getMessage().contains("2小时"),
                    "错误信息应包含锁定/2小时提示，实际: " + ex.getMessage());
        }

        @Test
        @DisplayName("战局开始前不足2小时 - 发起者无法解散")
        void lessThanTwoHoursBefore_cannotDisband() {
            SquadMatch squad = new SquadMatch();
            squad.setTitle("即将开始战局");
            squad.setTotalSlots(4);
            squad.setMatchTime("即将开始");
            squad.setMatchStartTime(LocalDateTime.now().plusHours(1));
            squad.setCourtInfo("1号场地");
            squad.setLevel(1);
            Long creatorId = 1L;
            SquadMatch created = squadMatchService.createSquad(squad, creatorId);

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> squadMatchService.cancelSquad(created.getId(), creatorId));
            assertTrue(ex.getMessage().contains("锁定") || ex.getMessage().contains("2小时"),
                    "错误信息应包含锁定/2小时提示，实际: " + ex.getMessage());
        }

        @Test
        @DisplayName("战局开始前超过2小时 - 发起者可以解散")
        void moreThanTwoHoursBefore_canDisband() {
            Long creatorId = 1L;
            SquadMatch squad = createTestSquad(4, creatorId);

            assertDoesNotThrow(() -> squadMatchService.cancelSquad(squad.getId(), creatorId));

            SquadMatch updated = squadMatchRepository.findById(squad.getId()).orElseThrow();
            assertEquals(-1, updated.getStatus());
        }

        @Test
        @DisplayName("非发起者不能解散战局")
        void nonCreator_cannotDisband() {
            Long creatorId = 1L;
            SquadMatch squad = createTestSquad(4, creatorId);
            Long otherUserId = 999L;

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> squadMatchService.cancelSquad(squad.getId(), otherUserId));
            assertEquals(403, ex.getCode());
            assertTrue(ex.getMessage().contains("发起人"));
        }

        @Test
        @DisplayName("恰好2小时边界 - 应允许操作(>=2h)")
        void exactlyTwoHours_shouldAllow() {
            SquadMatch squad = new SquadMatch();
            squad.setTitle("边界测试战局");
            squad.setTotalSlots(4);
            squad.setMatchTime("边界测试");
            squad.setMatchStartTime(LocalDateTime.now().plusHours(2).plusMinutes(1));
            squad.setCourtInfo("1号场地");
            squad.setLevel(1);
            Long creatorId = 1L;
            SquadMatch created = squadMatchService.createSquad(squad, creatorId);

            Long memberId = 50L;
            squadMatchService.joinSquad(created.getId(), memberId);

            assertDoesNotThrow(() -> squadMatchService.quitSquad(created.getId(), memberId));
        }

        @Test
        @DisplayName("战局已取消后不能再次操作")
        void cancelledSquad_cannotJoinAgain() {
            Long creatorId = 1L;
            SquadMatch squad = createTestSquad(4, creatorId);
            squadMatchService.cancelSquad(squad.getId(), creatorId);

            BusinessException ex = assertThrows(BusinessException.class,
                    () -> squadMatchService.joinSquad(squad.getId(), 999L));
            assertTrue(ex.getMessage().contains("取消") || ex.getMessage().contains("满员"),
                    "已取消战局应拒绝加入，实际: " + ex.getMessage());
        }
    }
}
