package com.sports.management.match.service;

import com.sports.management.match.model.Match;
import com.sports.management.match.model.MatchAudit;
import com.sports.management.match.repository.MatchRepository;
import com.sports.management.match.repository.MatchAuditRepository;
import com.sports.management.match.client.TournamentClient;
import com.sports.management.exception.ResourceNotFoundException;
import com.sports.management.messaging.event.MatchFinishedEvent;
import com.sports.management.messaging.producer.MatchEventProducer;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

@Service
@Transactional
public class MatchService {
    private final TournamentClient tournamentClient;
    private final ObjectProvider<MatchEventProducer> producer;
    private final MatchRepository repository;
    private final MatchAuditRepository audits;

    public MatchService(TournamentClient tournamentClient, ObjectProvider<MatchEventProducer> producer,
                        MatchRepository repository, MatchAuditRepository audits) {
        this.tournamentClient = tournamentClient;
        this.producer = producer;
        this.repository = repository;
        this.audits = audits;
    }

    @Transactional(readOnly = true)
    public List<Match> getAllMatches() { return repository.findAll(); }

    @Transactional(readOnly = true)
    public Match getMatchById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Match not found with id: " + id));
    }

    private void validateTournament(Match match, long delayMs) {
        if (match.getTournamentId() == null || match.getTournamentId() <= 0 ||
                match.getMatchTime() == null || delayMs < 0 || delayMs > 10000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid tournamentId, matchTime or delayMs");
        }
        Map<String,Object> tournament = tournamentClient.getTournamentById(match.getTournamentId(), delayMs);
        if (tournament == null || tournament.get("id") == null || tournament.get("startDate") == null || tournament.get("endDate") == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Incomplete tournament response");
        }
        try {
            LocalDate start = LocalDate.parse(tournament.get("startDate").toString());
            LocalDate end = LocalDate.parse(tournament.get("endDate").toString());
            LocalDate date = match.getMatchTime().toLocalDate();
            if (date.isBefore(start) || date.isAfter(end)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Match time must be within tournament dates");
            }
        } catch (DateTimeParseException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Invalid tournament date response", ex);
        }
    }

    public Match createMatch(Match match, long delayMs) {
        validateTournament(match, delayMs);
        match.setId(null);
        match.setStatus("SCHEDULED");
        Match saved = repository.saveAndFlush(match);
        // Two writes in the same local transaction: a failure here rolls back the match.
        audits.saveAndFlush(new MatchAudit(saved, "CREATED"));
        return saved;
    }

    public Match updateMatch(Long id, Match replacement) {
        Match existing = getMatchById(id);
        if ("FINISHED".equals(existing.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Finished match cannot be rescheduled");
        }
        validateTournament(replacement, 0);
        replacement.setId(id);
        replacement.setStatus(existing.getStatus());
        return repository.save(replacement);
    }

    public void deleteMatch(Long id) {
        Match existing = getMatchById(id);
        audits.deleteByMatchId(id);
        audits.flush();
        repository.delete(existing);
    }

    public Match finishMatch(Long id) {
        Match match = getMatchById(id);
        if ("FINISHED".equals(match.getStatus())) return match;
        MatchEventProducer sender = producer.getIfAvailable();
        if (sender == null) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Messaging profile is not active");
        try {
            sender.publishMatchFinished(new MatchFinishedEvent("MATCH_FINISHED", id, match.getTournamentId(), match.getParticipant1(), match.getParticipant2()));
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "RabbitMQ unavailable", ex);
        }
        // Broker publication is not atomic with the local DB transaction (TH2 behavior).
        match.setStatus("FINISHED");
        return match;
    }
}
