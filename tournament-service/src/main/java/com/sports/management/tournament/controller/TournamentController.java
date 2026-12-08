package com.sports.management.tournament.controller;
import com.sports.management.tournament.model.Tournament;
import com.sports.management.tournament.service.TournamentService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
@RestController
@RequestMapping("/api/tournaments")
public class TournamentController {
    private final TournamentService service;
    public TournamentController(TournamentService service) { this.service = service; }
    @GetMapping public List<Tournament> getAllTournaments() { return service.getAllTournaments(); }
    @GetMapping("/{id}") public Tournament getTournamentById(@PathVariable Long id) { return service.getTournamentById(id); }
    @PostMapping public ResponseEntity<Tournament> createTournament(@Valid @RequestBody Tournament t) { return ResponseEntity.status(HttpStatus.CREATED).body(service.createTournament(t)); }
    @PutMapping("/{id}") public Tournament updateTournament(@PathVariable Long id, @Valid @RequestBody Tournament t) { return service.updateTournament(id, t); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> deleteTournament(@PathVariable Long id) { service.deleteTournament(id); return ResponseEntity.noContent().build(); }
}
