package com.itheima.ball.service;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import com.itheima.ball.entity.Coach;
import com.itheima.ball.repository.CoachRepository;

@SpringBootTest
@Transactional
public class CoachServiceTest {

    @Autowired
    private CoachService coachService;

    @Autowired
    private CoachRepository coachRepository;

    private Coach createTestCoach(String name, int status, int sortOrder) {
        Coach coach = new Coach();
        coach.setName(name);
        coach.setStatus(status);
        coach.setSortOrder(sortOrder);
        coach.setLevel(80);
        coach.setTagline("Test tagline");
        coach.setPrice(30000);
        return coachService.createCoach(coach);
    }

    @Test
    public void testGetVisibleCoaches() {
        createTestCoach("Visible Coach", 0, 1);
        createTestCoach("Hidden Coach", 1, 2);

        List<Coach> visible = coachService.getVisibleCoaches();
        assertNotNull(visible);
        for (Coach c : visible) {
            assertEquals(0, c.getStatus(), "Visible coach should have status 0");
        }
    }

    @Test
    public void testGetAllCoaches() {
        createTestCoach("Coach A", 0, 1);
        createTestCoach("Coach B", 1, 2);

        List<Coach> all = coachService.getAllCoaches();
        assertNotNull(all);
        assertTrue(all.size() >= 2);
    }

    @Test
    public void testGetCoachById() {
        Coach created = createTestCoach("Find Coach", 0, 1);
        Coach found = coachService.getCoachById(created.getId());
        assertNotNull(found);
        assertEquals("Find Coach", found.getName());
    }

    @Test
    public void testGetCoachByIdNotFound() {
        assertThrows(Exception.class, () -> coachService.getCoachById(-1L));
    }

    @Test
    public void testGetVisibleCoachById() {
        Coach created = createTestCoach("Visible Coach", 0, 1);
        Coach found = coachService.getVisibleCoachById(created.getId());
        assertNotNull(found);
        assertEquals("Visible Coach", found.getName());
    }

    @Test
    public void testGetVisibleCoachByIdHidden() {
        Coach created = createTestCoach("Hidden Coach", 1, 1);
        assertThrows(Exception.class, () -> coachService.getVisibleCoachById(created.getId()));
    }

    @Test
    public void testCreateCoach() {
        Coach coach = new Coach();
        coach.setName("Test Coach");
        Coach created = coachService.createCoach(coach);
        assertNotNull(created);
        assertNotNull(created.getId());
        assertEquals("Test Coach", created.getName());
        assertEquals(0, created.getStatus());
        assertEquals(0, created.getSortOrder());
    }

    @Test
    public void testCreateCoachWithDefaults() {
        Coach coach = new Coach();
        coach.setName("Default Coach");
        coach.setStatus(1);
        coach.setSortOrder(5);
        Coach created = coachService.createCoach(coach);
        assertEquals(1, created.getStatus());
        assertEquals(5, created.getSortOrder());
    }

    @Test
    public void testUpdateCoach() {
        Coach created = createTestCoach("Initial", 0, 1);

        Coach updateData = new Coach();
        updateData.setName("Updated");
        updateData.setLevel(99);
        updateData.setTagline("New tagline");
        updateData.setBio("New bio");
        updateData.setPrice(50000);
        updateData.setStatStrength(90);
        updateData.setStatSpeed(85);
        updateData.setStatTactics(80);
        updateData.setStatExperience(75);
        updateData.setStatStamina(70);
        updateData.setStatBurst(95);
        updateData.setSpecialties("杀球;网前");
        updateData.setPhone("13800138000");
        updateData.setStatus(1);
        updateData.setSortOrder(10);

        Coach updated = coachService.updateCoach(created.getId(), updateData);
        assertEquals("Updated", updated.getName());
        assertEquals(99, updated.getLevel());
        assertEquals("New tagline", updated.getTagline());
        assertEquals("New bio", updated.getBio());
        assertEquals(50000, updated.getPrice());
        assertEquals(90, updated.getStatStrength());
        assertEquals(85, updated.getStatSpeed());
        assertEquals(80, updated.getStatTactics());
        assertEquals(75, updated.getStatExperience());
        assertEquals(70, updated.getStatStamina());
        assertEquals(95, updated.getStatBurst());
        assertEquals("杀球;网前", updated.getSpecialties());
        assertEquals("13800138000", updated.getPhone());
        assertEquals(1, updated.getStatus());
        assertEquals(10, updated.getSortOrder());
    }

    @Test
    public void testUpdateCoachPartial() {
        Coach created = createTestCoach("Partial", 0, 1);

        Coach updateData = new Coach();
        updateData.setName("Partial Update");

        Coach updated = coachService.updateCoach(created.getId(), updateData);
        assertEquals("Partial Update", updated.getName());
        assertEquals(0, updated.getStatus());
    }

    @Test
    public void testDeleteCoach() {
        Coach created = createTestCoach("Delete Coach", 0, 1);
        Long id = created.getId();

        coachService.deleteCoach(id);

        assertThrows(Exception.class, () -> coachService.getCoachById(id));
    }

    @Test
    public void testDeleteCoachNotFound() {
        assertThrows(Exception.class, () -> coachService.deleteCoach(-1L));
    }

    @Test
    public void testUpdateStatus() {
        Coach created = createTestCoach("Status Coach", 0, 1);

        Coach updated = coachService.updateStatus(created.getId(), 1);
        assertEquals(1, updated.getStatus());

        Coach back = coachService.updateStatus(created.getId(), 0);
        assertEquals(0, back.getStatus());
    }

    @Test
    public void testUpdateSortOrder() {
        Coach created = createTestCoach("Sort Coach", 0, 1);

        Coach updated = coachService.updateSortOrder(created.getId(), 99);
        assertEquals(99, updated.getSortOrder());
    }

    @Test
    public void testCountVisibleCoaches() {
        long before = coachService.countVisibleCoaches();
        createTestCoach("Count Coach 1", 0, 1);
        createTestCoach("Count Coach 2", 0, 2);
        createTestCoach("Hidden Coach", 1, 3);

        long after = coachService.countVisibleCoaches();
        assertEquals(before + 2, after);
    }

    @Test
    public void testGetCoachesPageable() {
        createTestCoach("Page Coach 1", 0, 1);
        createTestCoach("Page Coach 2", 0, 2);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Coach> page = coachService.getCoaches(pageable);
        assertNotNull(page);
        assertTrue(page.getTotalElements() >= 2);
    }

    @Test
    public void testGetCoachesByStatus() {
        createTestCoach("Active Coach", 0, 1);
        createTestCoach("Inactive Coach", 1, 2);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Coach> activePage = coachService.getCoachesByStatus(0, pageable);
        assertNotNull(activePage);
        for (Coach c : activePage.getContent()) {
            assertEquals(0, c.getStatus());
        }

        Page<Coach> inactivePage = coachService.getCoachesByStatus(1, pageable);
        assertNotNull(inactivePage);
        for (Coach c : inactivePage.getContent()) {
            assertEquals(1, c.getStatus());
        }
    }

    @Test
    public void testClearCache() {
        assertDoesNotThrow(() -> coachService.clearCache());
    }
}
