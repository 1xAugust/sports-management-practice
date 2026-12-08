package com.sports.management.tournament.service;

import com.sports.management.tournament.model.Tournament;
import com.sports.management.tournament.repository.TournamentRepository;
import com.sports.management.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@Transactional
public class TournamentService {
    private final TournamentRepository repository;
    private final com.sports.management.tournament.repository.RegistrationRepository registrations;
    public TournamentService(TournamentRepository repository, com.sports.management.tournament.repository.RegistrationRepository registrations) { this.repository = repository; this.registrations=registrations; }

    @Transactional(readOnly = true)
    public List<Tournament> getAllTournaments() { return repository.findAll(); }

    @Transactional(readOnly = true)
    public Tournament getTournamentById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Tournament not found with id: " + id));
    }

    private void validate(Tournament t) {
        if (t.getStartDate() == null || t.getEndDate() == null ||
                t.getRegistrationStartDate() == null || t.getRegistrationEndDate() == null ||
                t.getEndDate().isBefore(t.getStartDate()) ||
                t.getRegistrationEndDate().isBefore(t.getRegistrationStartDate()) ||
                t.getRegistrationEndDate().isAfter(t.getStartDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid tournament or registration dates");
        }
    }

    public Tournament createTournament(Tournament t) {
        validate(t);
        t.setId(null);
        return repository.save(t);
    }

    public Tournament updateTournament(Long id, Tournament t) {
        getTournamentById(id);
        validate(t);
        t.setId(id);
        return repository.save(t);
    }

    public void deleteTournament(Long id) {
        if(registrations.existsByTournament_Id(id)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Tournament has registrations");
        repository.delete(getTournamentById(id));
    }
}
