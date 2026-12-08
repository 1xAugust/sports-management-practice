package com.sports.management.tournament.service;
import com.sports.management.tournament.model.Registration;
import com.sports.management.tournament.repository.RegistrationRepository;
import com.sports.management.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import com.sports.management.tournament.client.AthleteEligibilityClient;
import org.springframework.dao.DataIntegrityViolationException;
import java.time.LocalDate;
import java.util.Objects;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class RegistrationService {
    private final RegistrationRepository repository;
    private final TournamentService tournaments;
    private final AthleteEligibilityClient eligibility;
    public RegistrationService(RegistrationRepository repository,TournamentService tournaments,AthleteEligibilityClient eligibility){
        this.repository=repository;this.tournaments=tournaments;this.eligibility=eligibility;
    }
    public record CreateResult(Registration registration,boolean replay){}
    public CreateResult create(Long tournamentId,Long athleteId,String username,String jwt,String key,long delayMs,boolean malformed){
        if(key==null||!key.matches("[A-Za-z0-9._-]{1,100}"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Idempotency-Key required (1-100 safe characters)");
        var previous=repository.findByOwnerUsernameAndRequestKey(username,key);
        if(previous.isPresent()){
            Registration existing=previous.get();
            if(!Objects.equals(athleteId,existing.getAthleteId())||!Objects.equals(tournamentId,existing.getTournamentId()))
                throw new ResponseStatusException(HttpStatus.CONFLICT,"Idempotency key payload conflict");
            return new CreateResult(existing,true);
        }
        var tournament=tournaments.getTournamentById(tournamentId);
        LocalDate today=LocalDate.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh"));
        if(!"OPEN".equals(tournament.getStatus())||today.isBefore(tournament.getRegistrationStartDate())
                ||today.isAfter(tournament.getRegistrationEndDate()))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Tournament registration not open");
        eligibility.requireEligible(athleteId,username,jwt,delayMs,malformed);
        if(repository.existsByAthleteIdAndTournament_Id(athleteId,tournamentId))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Athlete already registered for tournament");
        try {
            return new CreateResult(repository.saveAndFlush(new Registration(username,tournament,athleteId,key)),false);
        }catch(DataIntegrityViolationException ex){
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Concurrent or conflicting registration");
        }
    }
    private Registration find(Long id){return repository.findById(id).orElseThrow(()->new ResourceNotFoundException("Registration not found"));}
    private void requireOwner(Registration r,String username){
        if(!r.getOwnerUsername().equals(username)) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Not your registration");
    }
    @Transactional(readOnly=true)
    public Registration read(Long id,String username,boolean staff){
        Registration r=find(id); if(!staff)requireOwner(r,username); return r;
    }
    private void requirePending(Registration r){
        if(!"PENDING".equals(r.getStatus())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Registration is not pending");
    }
    public void cancel(Long id,String username){
        Registration r=find(id); requireOwner(r,username); requirePending(r); r.cancel();
    }
    public Registration confirm(Long id){
        Registration r=find(id);requirePending(r);r.confirm();return r;
    }
}
