package com.sports.management.match.controller;
import com.sports.management.match.model.Match;
import com.sports.management.match.service.MatchService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;
@RestController
@RequestMapping("/api/matches")
public class MatchController {
    private final MatchService service;
    public MatchController(MatchService service) { this.service = service; }
    @GetMapping public List<Match> getAllMatches() { return service.getAllMatches(); }
    @GetMapping("/{id}") public Match getMatchById(@PathVariable Long id) { return service.getMatchById(id); }
    @PostMapping public ResponseEntity<Match> createMatch(@Valid @RequestBody Match match, @RequestParam(defaultValue="0") long delayMs) { return ResponseEntity.status(HttpStatus.CREATED).body(service.createMatch(match, delayMs)); }
    @PostMapping("/{id}/finish") public Match finishMatch(@PathVariable Long id, Authentication auth) {
        boolean referee = auth.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_REFEREE"));
        if (referee && !auth.getName().equals(service.getMatchById(id).getReferee()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Referee not assigned to this match");
        return service.finishMatch(id);
    }
    @PutMapping("/{id}") public Match updateMatch(@PathVariable Long id, @Valid @RequestBody Match match) { return service.updateMatch(id, match); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> deleteMatch(@PathVariable Long id) { service.deleteMatch(id); return ResponseEntity.noContent().build(); }
}
