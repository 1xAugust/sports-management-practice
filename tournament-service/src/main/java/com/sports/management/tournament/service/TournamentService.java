package com.sports.management.tournament.service;
import com.sports.management.tournament.model.Tournament;
import com.sports.management.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
@Service
public class TournamentService {
    private final List<Tournament> tournaments = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(2);
    public TournamentService() {
        tournaments.add(new Tournament(1L, "Giai bong da sinh vien", "Giai dau mau", LocalDate.of(2026,12,1), LocalDate.of(2026,12,31), "Ha Noi", LocalDate.of(2026,11,1), LocalDate.of(2026,11,30), "OPEN"));
    }
    public synchronized List<Tournament> getAllTournaments() { return new ArrayList<>(tournaments); }
    public synchronized Tournament getTournamentById(Long id) {
        return tournaments.stream().filter(t -> t.getId().equals(id)).findFirst().orElseThrow(() -> new ResourceNotFoundException("Tournament not found with id: " + id));
    }
    public synchronized Tournament createTournament(Tournament t) {
        t.setId(nextId.getAndIncrement()); tournaments.add(t); return t;
    }
}
