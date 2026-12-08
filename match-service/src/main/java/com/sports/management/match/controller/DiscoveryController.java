package com.sports.management.match.controller;
import com.sports.management.match.client.TournamentClient;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
@RestController
public class DiscoveryController {
    private final TournamentClient client;
    public DiscoveryController(TournamentClient client){this.client=client;}
    @GetMapping("/api/v1/matches/discovery/tournament-instance")
    public Map<String,Object> probe(@RequestParam Long tournamentId){return client.probe(tournamentId);}
}