package com.sports.management.match.service;
import com.sports.management.match.model.Match;
import com.sports.management.match.client.TournamentClient;
import com.sports.management.exception.ResourceNotFoundException;
import com.sports.management.messaging.event.MatchFinishedEvent;
import com.sports.management.messaging.producer.MatchEventProducer;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
@Service
public class MatchService {
    private final TournamentClient tournamentClient;
    private final ObjectProvider<MatchEventProducer> producer;
    private final List<Match> matches = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);
    public MatchService(TournamentClient tournamentClient, ObjectProvider<MatchEventProducer> producer) { this.tournamentClient = tournamentClient; this.producer = producer; }
    public synchronized List<Match> getAllMatches() { return new ArrayList<>(matches); }
    public synchronized Match getMatchById(Long id) { return matches.stream().filter(m -> m.getId().equals(id)).findFirst().orElseThrow(() -> new ResourceNotFoundException("Match not found with id: " + id)); }
    public Match createMatch(Match match, long delayMs) {
        if (match.getTournamentId() <= 0 || delayMs < 0 || delayMs > 10000) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid tournamentId or delayMs");
        Map<String,Object> tournament = tournamentClient.getTournamentById(match.getTournamentId(), delayMs);
        if (tournament == null || tournament.get("id") == null) throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Empty tournament response");
        synchronized (this) { match.setId(nextId.getAndIncrement()); match.setStatus("SCHEDULED"); matches.add(match); }
        return match;
    }
    public synchronized Match finishMatch(Long id) {
        Match match = getMatchById(id);
        if ("FINISHED".equals(match.getStatus())) return match;
        MatchEventProducer sender = producer.getIfAvailable();
        if (sender == null) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Messaging profile is not active");
        try {
            sender.publishMatchFinished(new MatchFinishedEvent("MATCH_FINISHED", id, match.getTournamentId(), match.getParticipant1(), match.getParticipant2()));
        } catch (Exception ex) { throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "RabbitMQ unavailable", ex); }
        match.setStatus("FINISHED"); return match;
    }
}
