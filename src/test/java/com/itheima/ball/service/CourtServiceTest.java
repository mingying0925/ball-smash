package com.itheima.ball.service;

import com.itheima.ball.entity.Court;
import com.itheima.ball.repository.CourtRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class CourtServiceTest {

    @Autowired
    private CourtService courtService;

    @Autowired
    private CourtRepository courtRepository;

    @Test
    public void testGetAllCourts() {
        List<Court> courts = courtService.getAllCourts();
        assertNotNull(courts);
        if (!courts.isEmpty()) {
            assertNotNull(courts.get(0).getId());
        }
    }

    @Test
    public void testGetAvailableCourts() {
        Court court = new Court();
        court.setName("Available Test Court");
        court.setStatus(0);
        courtService.saveCourt(court);

        List<Court> available = courtService.getAvailableCourts();
        assertNotNull(available);
        for (Court c : available) {
            assertEquals(0, c.getStatus());
        }
    }

    @Test
    public void testGetCourtById() {
        Court court = new Court();
        court.setName("Find Court");
        court.setStatus(0);
        Court saved = courtService.saveCourt(court);

        Court found = courtService.getCourtById(saved.getId());
        assertNotNull(found);
        assertEquals("Find Court", found.getName());
    }

    @Test
    public void testGetCourtByIdNotFound() {
        assertThrows(RuntimeException.class, () -> courtService.getCourtById(-1L));
    }

    @Test
    public void testSaveCourt() {
        Court court = new Court();
        court.setName("Test Court");
        court.setStatus(0);
        Court saved = courtService.saveCourt(court);
        assertNotNull(saved.getId());
        assertEquals("Test Court", saved.getName());
    }

    @Test
    public void testUpdateCourtStatus() {
        Court court = new Court();
        court.setName("Status Court");
        court.setStatus(0);
        Court saved = courtService.saveCourt(court);

        Court updated = courtService.updateCourtStatus(saved.getId(), 1);
        assertNotNull(updated);
        assertEquals(1, updated.getStatus());

        Court back = courtService.updateCourtStatus(saved.getId(), 0);
        assertEquals(0, back.getStatus());
    }

    @Test
    public void testDeleteCourt() {
        Court court = new Court();
        court.setName("Delete Court");
        court.setStatus(0);
        Court saved = courtService.saveCourt(court);
        Long id = saved.getId();

        courtService.deleteCourt(id);

        assertThrows(RuntimeException.class, () -> courtService.getCourtById(id));
    }

    @Test
    public void testDeleteCourtNotFound() {
        assertThrows(RuntimeException.class, () -> courtService.deleteCourt(-1L));
    }

    @Test
    public void testIsCourtAvailable() {
        Court court = new Court();
        court.setName("Available Check Court");
        court.setStatus(0);
        Court saved = courtService.saveCourt(court);

        assertTrue(courtService.isCourtAvailable(saved.getId()));

        courtService.updateCourtStatus(saved.getId(), 1);
        assertFalse(courtService.isCourtAvailable(saved.getId()));
    }

    @Test
    public void testGetCourtsPageable() {
        Court court = new Court();
        court.setName("Page Court");
        court.setStatus(0);
        courtService.saveCourt(court);

        Pageable pageable = PageRequest.of(0, 10);
        Page<Court> page = courtService.getCourts(pageable);
        assertNotNull(page);
        assertTrue(page.getTotalElements() >= 1);
    }

    @Test
    public void testInitCourts() {
        assertDoesNotThrow(() -> courtService.initCourts());
    }

    @Test
    public void testClearCache() {
        assertDoesNotThrow(() -> courtService.clearCache());
    }
}
