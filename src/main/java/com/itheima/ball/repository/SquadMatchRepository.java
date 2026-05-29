package com.itheima.ball.repository;

import com.itheima.ball.entity.SquadMatch;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SquadMatchRepository extends JpaRepository<SquadMatch, Long> {
    List<SquadMatch> findAllByStatusInOrderByCreatedAtDesc(List<Integer> statuses);
    List<SquadMatch> findAllByOrderByCreatedAtDesc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SquadMatch s WHERE s.id = :id")
    Optional<SquadMatch> findByIdWithLock(@Param("id") Long id);

    /**
     * 查询指定状态且比赛时间晚于指定时间的战局（排除过期战局）.
     * matchStartTime 不为空时用 matchStartTime，否则用 createdAt 兜底.
     */
    @Query("SELECT s FROM SquadMatch s WHERE s.status IN :statuses AND (s.matchStartTime IS NULL OR s.matchStartTime >= :cutoffTime)")
    List<SquadMatch> findActiveAndNotExpired(@Param("statuses") List<Integer> statuses, @Param("cutoffTime") java.time.LocalDateTime cutoffTime);
}
