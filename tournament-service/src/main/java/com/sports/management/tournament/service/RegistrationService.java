package com.sports.management.tournament.service;
import com.sports.management.tournament.model.Registration;
import com.sports.management.tournament.repository.RegistrationRepository;
import com.sports.management.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class RegistrationService {
    private final RegistrationRepository repository;
    private final TournamentService tournaments;
    public RegistrationService(RegistrationRepository repository,TournamentService tournaments){this.repository=repository;this.tournaments=tournaments;}
    public Registration create(Long tournamentId,String username){
        var tournament=tournaments.getTournamentById(tournamentId);
        if(!"OPEN".equals(tournament.getStatus()))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Tournament not open");
        return repository.save(new Registration(username,tournament));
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
