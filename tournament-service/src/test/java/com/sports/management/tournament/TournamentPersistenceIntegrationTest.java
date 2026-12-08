package com.sports.management.tournament;

import com.sports.management.tournament.model.Tournament;
import com.sports.management.tournament.repository.TournamentRepository;
import com.sports.management.tournament.service.TournamentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class TournamentPersistenceIntegrationTest {
    @Autowired TournamentService service;
    @Autowired TournamentRepository repository;

    @Test
    void persistsUpdatesAndDeletesTournamentAndRejectsInvalidDates() {
        Tournament t = new Tournament(null, "Student Cup", "TH4", LocalDate.of(2026,12,1),
            LocalDate.of(2026,12,31), "Ha Noi", LocalDate.of(2026,11,1),
            LocalDate.of(2026,11,30), "OPEN");
        Tournament saved = service.createTournament(t);
        Long id = saved.getId();
        assertNotNull(id);
        assertEquals("Student Cup", repository.findById(id).orElseThrow().getName());
        saved.setName("Student Cup Updated");
        service.updateTournament(id, saved);
        assertEquals("Student Cup Updated", repository.findById(id).orElseThrow().getName());
        saved.setEndDate(LocalDate.of(2026,11,1));
        assertThrows(ResponseStatusException.class, () -> service.updateTournament(id, saved));
        assertEquals(LocalDate.of(2026,12,31), repository.findById(id).orElseThrow().getEndDate());
        service.deleteTournament(id);
        assertTrue(repository.findById(id).isEmpty());
    }
}
