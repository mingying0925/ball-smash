package com.itheima.ball.service;

import com.itheima.ball.entity.SquadMatch;
import com.itheima.ball.entity.SquadMember;
import com.itheima.ball.repository.SquadMatchRepository;
import com.itheima.ball.repository.SquadMemberRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for SquadMatchService
 */
@SpringBootTest
@Transactional
public class SquadMatchServiceTest {

    @Autowired
    private SquadMatchService squadMatchService;

    @Autowired
    private SquadMatchRepository squadMatchRepository;

    @Autowired
    private SquadMemberRepository squadMemberRepository;

    @Test
    public void testGetActiveSquads() {
        List<SquadMatch> squads = squadMatchService.getActiveSquads();
        assertNotNull(squads);
    }

    @Test
    public void testCreateSquad() {
        SquadMatch squad = new SquadMatch();
        squad.setTitle("Test Squad");
        squad.setTotalSlots(4);
        squad.setMatchTime("2026-04-25 10:00");
        squad.setCourtInfo("1号场");
        squad.setLevel(1);
        
        SquadMatch saved = squadMatchService.createSquad(squad, 1L);
        assertNotNull(saved.getId());
        assertEquals(1, saved.getJoinedSlots());
    }

    @Test
    public void testJoinSquad() {
        SquadMatch squad = new SquadMatch();
        squad.setTitle("Joinable Squad");
        squad.setTotalSlots(4);
        squad.setMatchTime("2026-04-25 10:00");
        squad.setCourtInfo("1号场");
        squad.setLevel(1);
        SquadMatch created = squadMatchService.createSquad(squad, 1L);
        
        SquadMatch joined = squadMatchService.joinSquad(created.getId(), 2L);
        assertEquals(2, joined.getJoinedSlots());
    }

    @Test
    public void testJoinSquadFull() {
        SquadMatch squad = new SquadMatch();
        squad.setTitle("Full Squad");
        squad.setTotalSlots(1);
        squad.setMatchTime("2026-04-25 10:00");
        squad.setCourtInfo("1号场");
        squad.setLevel(1);
        SquadMatch created = squadMatchService.createSquad(squad, 1L);
        
        assertThrows(RuntimeException.class, () -> {
            squadMatchService.joinSquad(created.getId(), 2L);
        });
    }
}