package com.itheima.ball.service;

import com.itheima.ball.common.Constants;
import com.itheima.ball.entity.SquadMatch;
import com.itheima.ball.entity.SquadMember;
import com.itheima.ball.entity.User;
import com.itheima.ball.exception.BusinessException;
import com.itheima.ball.repository.SquadMatchRepository;
import com.itheima.ball.repository.SquadMemberRepository;
import com.itheima.ball.repository.UserRepository;
import com.itheima.ball.websocket.MatchmakingWebSocketHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class SquadMatchService {

    private final SquadMatchRepository squadMatchRepository;
    private final SquadMemberRepository squadMemberRepository;
    private final UserRepository userRepository;
    private final MatchmakingWebSocketHandler webSocketHandler;

    @NonNull
    public List<SquadMatch> getActiveSquads() {
        log.debug("查询所有招募中和已满员的战局列表，自动过滤已过期战局");
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(2);
        return squadMatchRepository.findActiveAndNotExpired(List.of(0, 1), cutoffTime);
    }

    @Transactional
    @NonNull
    public SquadMatch createSquad(@NonNull final SquadMatch squadMatch, @NonNull final Long creatorId) {
        log.info("用户{}发起新战局: {}", creatorId, squadMatch.getTitle());

        squadMatch.setCreatorId(creatorId);
        squadMatch.setJoinedSlots(1);
        squadMatch.setStatus(0);

        if (squadMatch.getTotalSlots() <= 1) {
            squadMatch.setStatus(1);
        }

        SquadMatch saved = squadMatchRepository.save(squadMatch);

        SquadMember member = new SquadMember();
        member.setSquadId(saved.getId());
        member.setUserId(creatorId);
        squadMemberRepository.save(member);

        log.info("战局创建成功: ID={}, 创建者={}", saved.getId(), creatorId);
        webSocketHandler.broadcastSquadUpdate(saved.getId(), saved.getJoinedSlots(), saved.getTotalSlots(), saved.getStatus());
        return saved;
    }

    @Transactional
    @NonNull
    public SquadMatch joinSquad(@NonNull final Long squadId, @NonNull final Long userId) {
        log.info("用户{}请求加入战局{}", userId, squadId);

        SquadMatch squad = squadMatchRepository.findByIdWithLock(squadId)
                .orElseThrow(() -> new BusinessException(Constants.HTTP_NOT_FOUND, "战局不存在"));

        if (squad.getStatus() == -1) {
            log.warn("战局{}已取消，用户{}加入失败", squadId, userId);
            throw new BusinessException(Constants.HTTP_BAD_REQUEST, "该战局已取消");
        }

        if (squad.getStatus() == 1 || squad.getJoinedSlots() >= squad.getTotalSlots()) {
            log.warn("战局{}已满员，用户{}加入失败", squadId, userId);
            throw new BusinessException(Constants.HTTP_CONFLICT, "该战局已满员");
        }

        if (squadMemberRepository.existsBySquadIdAndUserId(squadId, userId)) {
            log.warn("用户{}已加入战局{}，重复加入被拒绝", userId, squadId);
            throw new BusinessException(Constants.HTTP_CONFLICT, "您已加入该战局，请勿重复加入");
        }

        SquadMember member = new SquadMember();
        member.setSquadId(squadId);
        member.setUserId(userId);
        squadMemberRepository.save(member);

        squad.setJoinedSlots(squad.getJoinedSlots() + 1);

        if (squad.getJoinedSlots() >= squad.getTotalSlots()) {
            squad.setStatus(1);
            log.info("战局{}已满员，状态更新为集结完毕", squadId);
        }

        SquadMatch updated = squadMatchRepository.save(squad);

        log.info("用户{}成功加入战局{}，当前人数{}/{}", userId, squadId, updated.getJoinedSlots(), updated.getTotalSlots());
        webSocketHandler.broadcastSquadUpdate(updated.getId(), updated.getJoinedSlots(), updated.getTotalSlots(), updated.getStatus());
        return updated;
    }

    @Transactional
    public SquadMatch leaveSquad(@NonNull final Long squadId, @NonNull final Long userId) {
        log.info("用户{}请求离开战局{}", userId, squadId);

        SquadMatch squad = squadMatchRepository.findByIdWithLock(squadId)
                .orElseThrow(() -> new BusinessException(Constants.HTTP_NOT_FOUND, "战局不存在"));

        if (!squadMemberRepository.existsBySquadIdAndUserId(squadId, userId)) {
            log.warn("用户{}未加入战局{}，无法离开", userId, squadId);
            throw new BusinessException(Constants.HTTP_BAD_REQUEST, "您未加入该战局");
        }

        if (squad.getStatus() == 1) {
            log.warn("战局{}已集结完毕，用户{}无法离开", squadId, userId);
            throw new BusinessException(Constants.HTTP_BAD_REQUEST, "战局已集结完毕，无法退出");
        }

        if (!canLeaveBeforeMatch(squad)) {
            log.warn("战局{}开始时间不足2小时，用户{}无法退出", squadId, userId);
            throw new BusinessException(Constants.HTTP_BAD_REQUEST, "距离战局开始不足2小时，无法退出");
        }

        squadMemberRepository.deleteBySquadIdAndUserId(squadId, userId);

        squad.setJoinedSlots(Math.max(0, squad.getJoinedSlots() - 1));

        SquadMatch updated = squadMatchRepository.save(squad);

        log.info("用户{}成功离开战局{}，当前人数{}/{}", userId, squadId, updated.getJoinedSlots(), updated.getTotalSlots());
        webSocketHandler.broadcastSquadUpdate(updated.getId(), updated.getJoinedSlots(), updated.getTotalSlots(), updated.getStatus());
        return updated;
    }

    private boolean canLeaveBeforeMatch(SquadMatch squad) {
        LocalDateTime matchStart = getMatchStartTime(squad);
        if (matchStart == null) {
            return true;
        }
        LocalDateTime now = LocalDateTime.now();
        return now.plusHours(2).isBefore(matchStart);
    }

    private LocalDateTime getMatchStartTime(SquadMatch squad) {
        if (squad.getMatchStartTime() != null) {
            return squad.getMatchStartTime();
        }
        return parseMatchTimeToLocalDateTime(squad.getMatchTime());
    }

    private LocalDateTime parseMatchTimeToLocalDateTime(String matchTime) {
        if (matchTime == null || matchTime.isEmpty()) {
            return null;
        }
        try {
            Pattern datePattern = Pattern.compile("(\\d{4}-\\d{2}-\\d{2})");
            Matcher dateMatcher = datePattern.matcher(matchTime);
            if (dateMatcher.find()) {
                String dateStr = dateMatcher.group(1);
                Pattern timePattern = Pattern.compile("(\\d{1,2}:\\d{2})");
                Matcher timeMatcher = timePattern.matcher(matchTime);
                if (timeMatcher.find()) {
                    String timeStr = timeMatcher.group(1);
                    return LocalDateTime.parse(dateStr + " " + timeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                }
            }
        } catch (Exception e) {
            log.warn("解析比赛时间失败: {}", matchTime);
        }
        return null;
    }

    public void syncSquadSlots(@NonNull final Long squadId) {
        SquadMatch squad = squadMatchRepository.findById(squadId)
                .orElseThrow(() -> new BusinessException(Constants.HTTP_NOT_FOUND, "战局不存在"));

        long actualCount = squadMemberRepository.countBySquadId(squadId);
        squad.setJoinedSlots((int) actualCount);

        if (actualCount >= squad.getTotalSlots()) {
            squad.setStatus(1);
        } else if (squad.getStatus() == 1) {
            squad.setStatus(0);
        }

        squadMatchRepository.save(squad);
        log.info("战局{}人数同步完成: joinedSlots={}, status={}", squadId, actualCount, squad.getStatus());
    }

    @NonNull
    public Map<String, Object> getSquadById(@NonNull final Long squadId) {
        log.info("查询战局{}详情", squadId);

        SquadMatch squad = squadMatchRepository.findById(squadId)
                .orElseThrow(() -> new BusinessException(Constants.HTTP_NOT_FOUND, "战局不存在"));

        List<SquadMember> members = squadMemberRepository.findBySquadId(squadId);
        List<Map<String, Object>> memberList = new ArrayList<>();

        for (SquadMember member : members) {
            User user = userRepository.findById(member.getUserId())
                    .orElseThrow(() -> new BusinessException(Constants.HTTP_NOT_FOUND, "用户不存在"));

            Map<String, Object> memberInfo = new HashMap<>();
            memberInfo.put("id", user.getId());
            memberInfo.put("username", user.getUsername());
            memberInfo.put("avatar", "https://neeko-copilot.bytedance.net/api/text2image?prompt=cyberpunk%20basketball%20player%20avatar&size=512x512");
            memberInfo.put("isHost", user.getId().equals(squad.getCreatorId()));
            memberList.add(memberInfo);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("squad", squad);
        result.put("members", memberList);
        return result;
    }

    @Transactional
    @NonNull
    public SquadMatch quitSquad(@NonNull final Long squadId, @NonNull final Long userId) {
        log.info("用户{}请求退出战局{}", userId, squadId);

        SquadMatch squad = squadMatchRepository.findByIdWithLock(squadId)
                .orElseThrow(() -> new BusinessException(Constants.HTTP_NOT_FOUND, "战局不存在"));

        if (!squadMemberRepository.existsBySquadIdAndUserId(squadId, userId)) {
            log.warn("用户{}未加入战局{}，无法退出", userId, squadId);
            throw new BusinessException(Constants.HTTP_BAD_REQUEST, "您未加入该战局");
        }

        if (!canLeaveBeforeMatch(squad)) {
            log.warn("战局{}开始时间不足2小时，用户{}无法退出", squadId, userId);
            throw new BusinessException(Constants.HTTP_BAD_REQUEST, "比赛即将开始，已锁定，无法退出");
        }

        squadMemberRepository.deleteBySquadIdAndUserId(squadId, userId);

        squad.setJoinedSlots(Math.max(0, squad.getJoinedSlots() - 1));

        if (squad.getStatus() == 1) {
            squad.setStatus(0);
        }

        SquadMatch updated = squadMatchRepository.save(squad);

        log.info("用户{}成功退出战局{}，当前人数{}/{}", userId, squadId, updated.getJoinedSlots(), updated.getTotalSlots());
        webSocketHandler.broadcastSquadUpdate(updated.getId(), updated.getJoinedSlots(), updated.getTotalSlots(), updated.getStatus());
        return updated;
    }

    @Transactional
    @NonNull
    public SquadMatch cancelSquad(@NonNull final Long squadId, @NonNull final Long userId) {
        log.info("用户{}请求解散战局{}", userId, squadId);

        SquadMatch squad = squadMatchRepository.findByIdWithLock(squadId)
                .orElseThrow(() -> new BusinessException(Constants.HTTP_NOT_FOUND, "战局不存在"));

        if (!userId.equals(squad.getCreatorId())) {
            log.warn("用户{}不是战局{}的发起人，无法解散", userId, squadId);
            throw new BusinessException(Constants.HTTP_FORBIDDEN, "只有发起人可以解散战局");
        }

        if (!canLeaveBeforeMatch(squad)) {
            log.warn("战局{}开始时间不足2小时，用户{}无法解散", userId, squadId);
            throw new BusinessException(Constants.HTTP_BAD_REQUEST, "比赛即将开始，已锁定，无法解散");
        }

        squad.setStatus(-1);

        SquadMatch updated = squadMatchRepository.save(squad);

        log.info("用户{}成功解散战局{}", userId, squadId);
        webSocketHandler.broadcastSquadUpdate(updated.getId(), updated.getJoinedSlots(), updated.getTotalSlots(), updated.getStatus());
        return updated;
    }
}
