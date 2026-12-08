package com.sports.management.match;

import com.sports.management.match.client.TournamentClient;
import com.sports.management.match.model.Match;
import com.sports.management.match.model.MatchAudit;
import com.sports.management.match.repository.MatchRepository;
import com.sports.management.match.repository.MatchAuditRepository;
import com.sports.management.match.service.MatchService;
import com.sports.management.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
class MatchPersistenceIntegrationTest {
    @Autowired MatchService service;
    @Autowired MatchRepository matches;
    @MockitoSpyBean MatchAuditRepository audits;
    @MockitoBean TournamentClient tournamentClient;

    @BeforeEach
    void setup() {
        audits.deleteAll();
        matches.deleteAll();
        when(tournamentClient.getTournamentById(eq(1L), anyLong()))
            .thenReturn(Map.of("id", 1L, "startDate", "2026-12-01", "endDate", "2026-12-31"));
    }

    private Match request(long tournamentId) {
        return new Match(null, tournamentId, "Round 1", LocalDateTime.of(2026, 12, 10, 9, 0),
                "Ha Noi", "Team A", "Team B", null);
    }

    @Test
    void savesMatchAndAuditAndSupportsLocalDeletion() {
        Match result = service.createMatch(request(1), 0);
        assertNotNull(result.getId());
        assertEquals("SCHEDULED", matches.findById(result.getId()).orElseThrow().getStatus());
        assertEquals(1, audits.countByMatchId(result.getId()));
        verify(tournamentClient).getTournamentById(1L, 0L);
        service.deleteMatch(result.getId());
        assertEquals(0, matches.count());
        assertEquals(0, audits.count());
    }

    @Test
    void rollsBackAlreadyFlushedMatchWhenAuditWriteFails() {
        doThrow(new IllegalStateException("Controlled audit persistence failure"))
            .when(audits).saveAndFlush(any(MatchAudit.class));
        assertThrows(IllegalStateException.class, () -> service.createMatch(request(1), 0));
        assertEquals(0, matches.count(), "Flushed INSERT must roll back");
        assertEquals(0, audits.count());
    }

    @Test
    void rejectsInvalidScheduleAndUnavailableOrMissingProviderWithoutWrites() {
        Match outside = request(1);
        outside.setMatchTime(LocalDateTime.of(2027, 1, 1, 9, 0));
        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
            () -> service.createMatch(outside, 0)).getStatusCode());

        when(tournamentClient.getTournamentById(eq(999L), anyLong()))
            .thenThrow(new ResourceNotFoundException("Tournament not found"));
        assertThrows(ResourceNotFoundException.class, () -> service.createMatch(request(999), 0));

        when(tournamentClient.getTournamentById(eq(2L), anyLong()))
            .thenThrow(new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Provider stopped"));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, assertThrows(ResponseStatusException.class,
            () -> service.createMatch(request(2), 0)).getStatusCode());

        assertEquals(0, matches.count());
        assertEquals(0, audits.count());
    }
}
