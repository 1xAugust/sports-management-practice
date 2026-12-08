package com.sports.management.athlete.controller;

import com.sports.management.athlete.model.Athlete;
import com.sports.management.athlete.service.AthleteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/athletes")
public class AthleteController {
    private final AthleteService athleteService;
    public AthleteController(AthleteService athleteService) {
        this.athleteService = athleteService;
    }
    // API thông tin dịch vụ
    @GetMapping("/hello")
    public ResponseEntity<Map<String, String>> hello() {
        return ResponseEntity.ok(Map.of(
                "message", "Welcome to Athlete Service"
        ));
    }

    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> info() {
        return ResponseEntity.ok(Map.of(
                "service", "Athlete Service",
                "version", "1.0",
                "status", "UP"
        ));
    }

    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> statistics() {
        return ResponseEntity.ok(athleteService.getStatistics());
    }

    @GetMapping
    public ResponseEntity<List<Athlete>> getAllAthletes() {
        return ResponseEntity.ok(athleteService.getAllAthletes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Athlete> getAthleteById(@PathVariable Long id) {
        Athlete athlete = athleteService.getAthleteById(id);
        if (athlete == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Athlete not found with id: " + id);
        }
        return ResponseEntity.ok(athlete);
    }

    @PostMapping
    public ResponseEntity<Athlete> createAthlete(@Valid @RequestBody Athlete athlete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(athleteService.createAthlete(athlete));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Athlete> updateAthlete(@PathVariable Long id, @Valid @RequestBody Athlete athlete) {
        Athlete updated = athleteService.updateAthlete(id, athlete);
        if (updated == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Athlete not found with id: " + id);
        }
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAthlete(@PathVariable Long id) {
        if (!athleteService.deleteAthlete(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Athlete not found with id: " + id);
        }
        return ResponseEntity.noContent().build();
    }
}
