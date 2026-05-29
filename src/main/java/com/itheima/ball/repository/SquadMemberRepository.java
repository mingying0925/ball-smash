package com.itheima.ball.repository;

import com.itheima.ball.entity.SquadMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SquadMemberRepository extends JpaRepository<SquadMember, Long> {
    boolean existsBySquadIdAndUserId(Long squadId, Long userId);
    long countBySquadId(Long squadId);
    void deleteBySquadIdAndUserId(Long squadId, Long userId);
    List<SquadMember> findBySquadId(Long squadId);
}
