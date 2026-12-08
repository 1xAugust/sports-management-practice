package com.sports.management.tournament.controller;
import com.sports.management.tournament.model.Tournament;
import com.sports.management.tournament.service.TournamentService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController
@RequestMapping("/api/tournaments")
public class TournamentController {
    private final TournamentService service;
    public TournamentController(TournamentService service) { this.service = service; }
    @GetMapping public List<Tournament> getAllTournaments() { return service.getAllTournaments(); }
    @GetMapping("/{id}") public Tournament getTournamentById(@PathVariable Long id, @RequestParam(defaultValue="0") long delayMs) throws InterruptedException {
        // Tham số thử nghiệm timeout, giới hạn thời gian chờ.
        if (delayMs < 0 || delayMs > 10000) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "delayMs must be 0..10000");
        if (delayMs > 0) Thread.sleep(delayMs);
        return service.getTournamentById(id);
    }
    @PostMapping public ResponseEntity<Tournament> createTournament(@Valid @RequestBody Tournament t) { return ResponseEntity.status(HttpStatus.CREATED).body(service.createTournament(t)); }
    @PutMapping("/{id}") public Tournament updateTournament(@PathVariable Long id, @Valid @RequestBody Tournament t) { return service.updateTournament(id, t); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> deleteTournament(@PathVariable Long id) { service.deleteTournament(id); return ResponseEntity.noContent().build(); }
}
